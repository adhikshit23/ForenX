"""Run JDBC checks against a temporary MySQL instance; never touches the installed service.
Run scripts/check.ps1 first. Requires Python 3 and installed MySQL server/client binaries.
"""
import argparse
import os
from pathlib import Path
import secrets
import socket
import subprocess
import tempfile
import time

parser = argparse.ArgumentParser()
parser.add_argument("--mysql-bin", default=r"C:\Program Files\MySQL\MySQL Server 8.0\bin")
parser.add_argument("--setup-only", action="store_true", help="Test local teammate setup against the temporary server")
args = parser.parse_args()
repo = Path(__file__).resolve().parent.parent
bin_dir = Path(args.mysql_bin).resolve()
for binary in ("mysqld.exe", "mysql.exe", "mysqladmin.exe"):
    if not (bin_dir / binary).is_file():
        raise SystemExit("Missing MySQL binary: " + str(bin_dir / binary))
if not args.setup_only and not (repo / "out" / "MySqlIntegrationTests.class").is_file():
    raise SystemExit("Compile first with scripts/check.ps1")
hidden = subprocess.CREATE_NO_WINDOW if os.name == "nt" else 0
with tempfile.TemporaryDirectory(prefix="forenx-mysql-") as directory:
    root = Path(directory).resolve()
    # The context manager deletes this exact generated directory on exit.
    if root.parent != Path(tempfile.gettempdir()).resolve() or not root.name.startswith("forenx-mysql-"):
        raise RuntimeError("Unexpected temporary directory")
    data = root / "data"
    working = root / "work"
    working.mkdir()
    server_log = root / "server.log"
    with socket.socket() as reservation:
        reservation.bind(("127.0.0.1", 0))
        port = reservation.getsockname()[1]
    common = [str(bin_dir / "mysqld.exe"), "--no-defaults", "--basedir=" + str(bin_dir.parent),
              "--datadir=" + str(data), "--log-error=" + str(server_log)]
    init = subprocess.run(common + ["--initialize-insecure"], capture_output=True, text=True,
                          timeout=90, creationflags=hidden)
    if init.returncode:
        raise RuntimeError("Temporary MySQL initialization failed: " + server_log.read_text(errors="replace"))
    server = subprocess.Popen(common + ["--port=" + str(port), "--bind-address=127.0.0.1",
                              "--mysqlx=OFF", "--skip-log-bin"], stdout=subprocess.DEVNULL,
                              stderr=subprocess.DEVNULL, creationflags=hidden)
    env = os.environ.copy()
    env.pop("MYSQL_PWD", None)
    client = [str(bin_dir / "mysql.exe"), "--no-defaults", "--protocol=TCP", "--host=127.0.0.1",
              "--port=" + str(port), "--user=root", "--connect-timeout=2"]
    try:
        for attempt in range(60):
            if server.poll() is not None:
                raise RuntimeError("Temporary server exited: " + server_log.read_text(errors="replace"))
            ready = subprocess.run(client, input="SELECT 1;", text=True, capture_output=True,
                                   env=env, timeout=5, creationflags=hidden)
            if ready.returncode == 0:
                break
            time.sleep(0.5)
        else:
            raise RuntimeError("Temporary server did not become ready")
        password = secrets.token_hex(24)
        bootstrap = subprocess.run(client,
            input="ALTER USER 'root'@'localhost' IDENTIFIED BY '" + password
                  + "'; CREATE DATABASE forenx_ce4_test;", text=True, capture_output=True,
            env=env, timeout=20, creationflags=hidden)
        if bootstrap.returncode:
            raise RuntimeError("Temporary database bootstrap failed")
        env["MYSQL_PWD"] = password
        schema = subprocess.run(client + ["forenx_ce4_test"],
            input=(repo / "database" / "digital_evidence_db.sql").read_bytes(), capture_output=True,
            env=env, timeout=30, creationflags=hidden)
        if schema.returncode:
            raise RuntimeError("Schema import failed: " + schema.stderr.decode(errors="replace"))
        env["DB_URL"] = "jdbc:mysql://127.0.0.1:" + str(port) + "/forenx_ce4_test?allowPublicKeyRetrieval=true&useSSL=false"
        env["DB_USER"] = "root"
        env["DB_PASSWORD"] = password
        env["FORENX_TEST_USERNAME"] = "project_admin"
        env["FORENX_TEST_PASSWORD"] = "Admin@12345"
        if args.setup_only:
            env["FORENX_ISOLATED_SETUP_TEST"] = "1"
            result = subprocess.run(["powershell.exe", "-NoProfile", "-NonInteractive", "-File",
                str(repo / "tests" / "LocalSetupTests.ps1"), "-Port", str(port),
                "-MySqlClient", str(bin_dir / "mysql.exe")], capture_output=True, text=True,
                env=env, cwd=working, timeout=60, creationflags=hidden)
            (repo / "docs" / "local-setup-test-evidence.txt").write_text(
                result.stdout + result.stderr, encoding="utf-8")
            print(result.stdout, result.stderr)
            if result.returncode:
                raise RuntimeError("Local setup checks failed")
            raise SystemExit(0)
        classpath = str(repo / "lib" / "*") + os.pathsep + str(repo / "out")
        transcript = ["Actual isolated MySQL integration run", "Database: forenx_ce4_test (temporary instance)"]
        for name in ("MySqlIntegrationTests", "CustodyModuleTest", "services.CustodyServiceTest",
                     "EvidenceModuleTest", "EvidenceMenuTest", "services.AuditServiceTest"):
            result = subprocess.run(["java", "-cp", classpath, name], input="0\n", text=True,
                capture_output=True, env=env, cwd=working, timeout=60, creationflags=hidden)
            transcript.extend(["", "RUN " + name, result.stdout, result.stderr, "Exit: " + str(result.returncode)])
            (repo / "docs" / "mysql-test-evidence.txt").write_text("\n".join(transcript), encoding="utf-8")
            if result.returncode:
                print(result.stdout, result.stderr)
                raise RuntimeError(name + " failed; see docs/mysql-test-evidence.txt")
            print("PASS " + name, flush=True)
        print("PASS isolated MySQL workflow and all five authenticated legacy entry points", flush=True)
    finally:
        try:
            subprocess.run([str(bin_dir / "mysqladmin.exe"), "--no-defaults", "--protocol=TCP",
                "--host=127.0.0.1", "--port=" + str(port), "--user=root", "shutdown"],
                env=env, capture_output=True, timeout=15, creationflags=hidden)
            server.wait(timeout=15)
        except (subprocess.TimeoutExpired, OSError):
            server.kill()
            server.wait(timeout=10)
