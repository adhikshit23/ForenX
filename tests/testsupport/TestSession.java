package testsupport;

import authentication.LoginService;

/** Explicit prerequisites for legacy JDBC demos. Never creates a fake production session. */
public final class TestSession {
    private TestSession() {}

    public static void login() throws Exception {
        String url = System.getenv("DB_URL");
        if (url == null || !url.matches("jdbc:mysql://[^/]+/forenx_ce4_test(?:\\?.*)?")) {
            throw new IllegalStateException(
                    "Legacy demos require the disposable forenx_ce4_test database. See"
                        + " docs/TESTING.md.");
        }
        String user = System.getenv("FORENX_TEST_USERNAME");
        String password = System.getenv("FORENX_TEST_PASSWORD");
        if (user == null || password == null) {
            throw new IllegalStateException(
                    "Set FORENX_TEST_USERNAME and FORENX_TEST_PASSWORD for an approved test"
                        + " administrator.");
        }
        if (!LoginService.login(user, password))
            throw new IllegalStateException("Test account login failed.");
        security.AccessControl.require("MANAGE_USERS");
    }
}
