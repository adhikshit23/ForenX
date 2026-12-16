package database;

import exceptions.DataAccessException;

import models.Evidence;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EvidenceDAO {

    // 1. Insert new evidence into database
    public boolean insertEvidence(Evidence evidence) {

        String sql =
                "INSERT INTO evidence "
                        + "(case_id, evidence_name, description, evidence_type, "
                        + "original_file_name, stored_file_name, file_path, "
                        + "file_size, sha256_hash, submitted_by, submitted_at, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps =
                        conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, evidence.getCaseId());
            ps.setString(2, evidence.getEvidenceName());
            ps.setString(3, evidence.getDescription());
            ps.setString(4, evidence.getEvidenceType());
            ps.setString(5, evidence.getOriginalFileName());
            ps.setString(6, evidence.getStoredFileName());
            ps.setString(7, evidence.getFilePath());
            ps.setLong(8, evidence.getFileSize());
            ps.setString(9, evidence.getSha256Hash());
            ps.setString(10, evidence.getSubmittedBy());
            ps.setTimestamp(11, Timestamp.valueOf(evidence.getSubmittedAt()));
            ps.setString(12, evidence.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        evidence.setEvidenceId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Evidence Insert Error", e);
        }

        return false;
    }

    // 2. Get all evidence
    public List<Evidence> getAllEvidence() {

        List<Evidence> list = new ArrayList<>();

        String sql = "SELECT * FROM evidence ORDER BY submitted_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToEvidence(rs));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Evidence Fetch Error", e);
        }

        return list;
    }

    // 3. Get evidence by ID
    public Evidence getEvidenceById(int evidenceId) {

        String sql = "SELECT * FROM evidence WHERE evidence_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, evidenceId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToEvidence(rs);
                }
            }

        } catch (SQLException e) {
            throw new DataAccessException("Evidence Search Error", e);
        }

        return null;
    }

    // 4. Get evidence by case ID
    public List<Evidence> getEvidenceByCaseId(int caseId) {

        List<Evidence> list = new ArrayList<>();

        String sql = "SELECT * FROM evidence WHERE case_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, caseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEvidence(rs));
                }
            }

        } catch (SQLException e) {
            throw new DataAccessException("Evidence Case Search Error", e);
        }

        return list;
    }

    // 5. Search evidence by name
    public List<Evidence> searchEvidenceByName(String keyword) {

        List<Evidence> list = new ArrayList<>();

        String sql = "SELECT * FROM evidence WHERE evidence_name LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEvidence(rs));
                }
            }

        } catch (SQLException e) {
            throw new DataAccessException("Evidence Keyword Search Error", e);
        }

        return list;
    }

    // 6. Update evidence status
    public boolean updateEvidenceStatus(int evidenceId, String status) {

        String sql = "UPDATE evidence SET status = ? WHERE evidence_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, evidenceId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Evidence Status Update Error", e);
        }
    }

    // Convert database row into Evidence object
    private Evidence mapRowToEvidence(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("submitted_at");

        LocalDateTime submittedAt = timestamp != null ? timestamp.toLocalDateTime() : null;

        return new Evidence(
                rs.getInt("evidence_id"),
                rs.getInt("case_id"),
                rs.getString("evidence_name"),
                rs.getString("description"),
                rs.getString("evidence_type"),
                rs.getString("original_file_name"),
                rs.getString("stored_file_name"),
                rs.getString("file_path"),
                rs.getLong("file_size"),
                rs.getString("sha256_hash"),
                rs.getString("submitted_by"),
                submittedAt,
                rs.getString("status"));
    }
}
