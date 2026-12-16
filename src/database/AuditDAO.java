package database;

import exceptions.DataAccessException;

import models.AuditLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditDAO {

    // Insert audit log into database
    public boolean insertAuditLog(AuditLog log) {

        String sql =
                "INSERT INTO audit_logs "
                        + "(user_id, activity_description, activity_type, "
                        + "created_at, case_id, evidence_id, outcome) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps =
                        conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, log.getUserId());
            ps.setString(2, log.getActivityDescription());
            ps.setString(3, log.getActivityType());

            ps.setTimestamp(4, Timestamp.valueOf(log.getTimestamp()));

            if (log.getCaseId() != null) {
                ps.setInt(5, log.getCaseId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            if (log.getEvidenceId() != null) {
                ps.setInt(6, log.getEvidenceId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            ps.setString(7, log.getOutcome());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        log.setLogId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Audit Insert Error", e);
        }

        return false;
    }

    // Retrieve all audit logs
    public List<AuditLog> getAllAuditLogs() {

        List<AuditLog> logs = new ArrayList<>();

        String sql = "SELECT * FROM audit_logs ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp timestamp = rs.getTimestamp("created_at");

                LocalDateTime dateTime = timestamp != null ? timestamp.toLocalDateTime() : null;

                int caseValue = rs.getInt("case_id");
                Integer caseId = rs.wasNull() ? null : caseValue;

                int evidenceValue = rs.getInt("evidence_id");
                Integer evidenceId = rs.wasNull() ? null : evidenceValue;

                AuditLog log =
                        new AuditLog(
                                rs.getInt("log_id"),
                                rs.getInt("user_id"),
                                rs.getString("activity_description"),
                                rs.getString("activity_type"),
                                dateTime,
                                caseId,
                                evidenceId,
                                rs.getString("outcome"));

                logs.add(log);
            }

        } catch (SQLException e) {
            throw new DataAccessException("Audit Fetch Error", e);
        }

        return logs;
    }
}
