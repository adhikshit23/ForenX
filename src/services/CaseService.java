package services;

import database.CaseDAO;

import models.InvestigationCase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CaseService {

    private final CaseDAO caseDAO;

    public CaseService() {
        this(new CaseDAO());
    }

    public CaseService(CaseDAO caseDAO) {
        this.caseDAO = java.util.Objects.requireNonNull(caseDAO);
    }

    private static final String[] VALID_STATUSES = {
        InvestigationCase.STATUS_OPEN,
        InvestigationCase.STATUS_UNDER_INVESTIGATION,
        InvestigationCase.STATUS_CLOSED
    };

    // 1. Register a new case
    public boolean createCase(InvestigationCase newCase) {
        security.AccessControl.require("CREATE_CASE");

        if (newCase == null || newCase.getCaseId() <= 0) {
            throw new IllegalArgumentException("Invalid Case ID.");
        }

        if (newCase.getTitle() == null
                || newCase.getTitle().isBlank()
                || newCase.getCaseType() == null
                || newCase.getCaseType().isBlank()) {
            throw new IllegalArgumentException("Case title and type are required.");
        }
        if (caseDAO.getCaseById(newCase.getCaseId()) != null) {
            return false;
        }

        return caseDAO.insertCase(newCase);
    }

    // 2. Get all cases
    public List<InvestigationCase> getAllCases() {
        security.AccessControl.require("VIEW_CASE");
        return caseDAO.getAllCases();
    }

    // 3. Search case by ID
    public InvestigationCase searchCaseById(int caseId) {
        security.AccessControl.require("VIEW_CASE");
        if (caseId <= 0) {
            return null;
        }

        return caseDAO.getCaseById(caseId);
    }

    // 4. Filter cases by status
    public List<InvestigationCase> filterByStatus(String status) {
        security.AccessControl.require("VIEW_CASE");

        if (status == null || status.trim().isEmpty()) {
            return List.of();
        }

        return caseDAO.getAllCases().stream()
                .filter(c -> c.getStatus() != null && c.getStatus().equalsIgnoreCase(status.trim()))
                .collect(Collectors.toList());
    }

    // 5. Search cases by keyword
    public List<InvestigationCase> searchByKeyword(String keyword) {
        security.AccessControl.require("VIEW_CASE");

        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        String query = keyword.trim().toLowerCase();

        return caseDAO.getAllCases().stream()
                .filter(c ->
                        (c.getTitle() != null && c.getTitle().toLowerCase().contains(query))
                                || (c.getCaseType() != null
                                        && c.getCaseType().toLowerCase().contains(query)))
                .collect(Collectors.toList());
    }

    // Sort cases by creation date
    public List<InvestigationCase> getCasesSortedByDate(boolean newestFirst) {
        security.AccessControl.require("VIEW_CASE");

        List<InvestigationCase> sortedCases = new ArrayList<>(caseDAO.getAllCases());

        Comparator<InvestigationCase> comparator =
                Comparator.comparing(
                        InvestigationCase::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder()));

        if (newestFirst) {
            comparator =
                    Comparator.comparing(
                            InvestigationCase::getCreatedAt,
                            Comparator.nullsLast(Comparator.reverseOrder()));
        }

        comparator = comparator.thenComparingInt(InvestigationCase::getCaseId);

        Collections.sort(sortedCases, comparator);

        return sortedCases;
    }

    // 6. Update existing case details
    public boolean updateCase(int caseId, String newTitle, String newDescription, String newType) {
        security.AccessControl.require("UPDATE_CASE");

        InvestigationCase target = searchCaseById(caseId);

        if (target == null) {
            return false;
        }

        if (newTitle != null && !newTitle.trim().isEmpty()) {
            target.setTitle(newTitle.trim());
        }

        if (newDescription != null && !newDescription.trim().isEmpty()) {
            target.setDescription(newDescription.trim());
        }

        if (newType != null && !newType.trim().isEmpty()) {
            target.setCaseType(newType.trim());
        }

        return caseDAO.updateCase(target);
    }

    // 7. Change case status
    public boolean changeCaseStatus(int caseId, String newStatus) {
        security.AccessControl.require("UPDATE_CASE");

        if (!isValidStatus(newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status. Allowed: Open, Under Investigation, Closed.");
        }

        if (searchCaseById(caseId) == null) {
            return false;
        }

        return caseDAO.updateCaseStatus(
                caseId,
                java.util.Arrays.stream(VALID_STATUSES)
                        .filter(value -> value.equalsIgnoreCase(newStatus.trim()))
                        .findFirst()
                        .orElseThrow());
    }

    // 8. Delete case (Admin only)
    public boolean deleteCase(int caseId, String userRole) {
        security.AccessControl.require("DELETE_CASE");

        if (userRole == null || !userRole.equalsIgnoreCase("ADMIN")) {
            throw new SecurityException("Access Denied: Only an Admin can delete cases.");
        }

        if (searchCaseById(caseId) == null) {
            return false;
        }

        return caseDAO.deleteCase(caseId);
    }

    private boolean isValidStatus(String status) {

        if (status == null) {
            return false;
        }

        for (String valid : VALID_STATUSES) {
            if (valid.equalsIgnoreCase(status.trim())) {
                return true;
            }
        }

        return false;
    }
}
