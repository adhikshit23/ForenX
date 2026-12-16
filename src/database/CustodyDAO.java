package database;

import exceptions.DataAccessException;

import models.CustodyRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustodyDAO {

    public boolean insertCustodyRecord(CustodyRecord record) {
        String sql =
                "INSERT INTO custody_records "
                        + "(evidence_id, action, from_user, to_user, remarks, action_time) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps =
                        conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, record.getEvidenceId());
            ps.setString(2, record.getAction());
            ps.setString(3, record.getFromUser());
            ps.setString(4, record.getToUser());
            ps.setString(5, record.getRemarks());
            ps.setTimestamp(6, Timestamp.valueOf(record.getActionTime()));

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        record.setRecordId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Custody Insert Error", e);
        }

        return false;
    }

    public List<CustodyRecord> getCustodyHistory(int evidenceId) {
        List<CustodyRecord> records = new ArrayList<>();
        String sql =
                "SELECT * FROM custody_records "
                        + "WHERE evidence_id = ? ORDER BY action_time ASC, record_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, evidenceId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("action_time");
                    LocalDateTime actionTime =
                            timestamp != null ? timestamp.toLocalDateTime() : null;

                    records.add(
                            new CustodyRecord(
                                    rs.getInt("record_id"),
                                    rs.getInt("evidence_id"),
                                    rs.getString("action"),
                                    rs.getString("from_user"),
                                    rs.getString("to_user"),
                                    rs.getString("remarks"),
                                    actionTime));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Custody Fetch Error", e);
        }

        return records;
    }

    public int getCustodyEventCount(int evidenceId) {
        String sql = "SELECT COUNT(*) FROM custody_records " + "WHERE evidence_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, evidenceId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Custody Count Error", e);
        }

        return 0;
    }
}
