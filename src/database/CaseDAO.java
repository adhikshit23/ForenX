package database;

import exceptions.DataAccessException;

import models.InvestigationCase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CaseDAO {

    // 1. Save a new case
    public boolean insertCase(InvestigationCase c) {

        String sql =
                "INSERT INTO investigation_cases "
                        + "(case_id, title, description, case_type, status, "
                        + "investigator_id, investigator_name, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getCaseId());
            ps.setString(2, c.getTitle());
            ps.setString(3, c.getDescription());
            ps.setString(4, c.getCaseType());
            ps.setString(5, c.getStatus());
            ps.setString(6, c.getInvestigatorId());
            ps.setString(7, c.getInvestigatorName());
            ps.setTimestamp(8, Timestamp.valueOf(c.getCreatedAt()));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Database Insert Error", e);
        }
    }

    // 2. Get all cases
    public List<InvestigationCase> getAllCases() {

        List<InvestigationCase> list = new ArrayList<>();

        String sql = "SELECT * FROM investigation_cases ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToCase(rs));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Database Fetch Error", e);
        }

        return list;
    }

    // 3. Search case by ID
    public InvestigationCase getCaseById(int caseId) {

        String sql = "SELECT * FROM investigation_cases WHERE case_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, caseId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCase(rs);
                }
            }

        } catch (SQLException e) {
            throw new DataAccessException("Database Search Error", e);
        }

        return null;
    }

    // 4. Update case details
    public boolean updateCase(InvestigationCase c) {

        String sql =
                "UPDATE investigation_cases "
                        + "SET title = ?, description = ?, case_type = ? "
                        + "WHERE case_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getTitle());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getCaseType());
            ps.setInt(4, c.getCaseId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Database Update Error", e);
        }
    }

    // 5. Update case status
    public boolean updateCaseStatus(int caseId, String newStatus) {

        String sql = "UPDATE investigation_cases " + "SET status = ? WHERE case_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, caseId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Database Status Error", e);
        }
    }

    // 6. Delete case
    public boolean deleteCase(int caseId) {

        String sql = "DELETE FROM investigation_cases WHERE case_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, caseId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Case deletion failed (linked evidence or audit records must be retained)", e);
        }
    }

    // Convert database row into InvestigationCase object
    private InvestigationCase mapRowToCase(ResultSet rs) throws SQLException {

        Timestamp ts = rs.getTimestamp("created_at");

        LocalDateTime createdAt = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

        return new InvestigationCase(
                rs.getInt("case_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("case_type"),
                rs.getString("status"),
                rs.getString("investigator_id"),
                rs.getString("investigator_name"),
                createdAt);
    }
}
