package services;

import database.CustodyDAO;

import evidence.CustodyChainRecord;

import models.CustodyRecord;

import java.time.LocalDateTime;
import java.util.List;

public class CustodyService {

    private final CustodyDAO custodyDAO;

    public CustodyService() {
        this(new CustodyDAO());
    }

    public CustodyService(CustodyDAO custodyDAO) {
        this.custodyDAO = java.util.Objects.requireNonNull(custodyDAO);
    }

    // Record a new custody event
    public CustodyRecord recordCustodyEvent(
            int evidenceId, String action, String fromUser, String toUser, String remarks) {
        security.AccessControl.require("TRANSFER_EVIDENCE");

        if (evidenceId <= 0) {
            throw new IllegalArgumentException("Invalid evidence ID.");
        }

        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Action is required.");
        }

        if (fromUser == null || fromUser.isBlank()) {
            throw new IllegalArgumentException("Sender is required.");
        }
        if (toUser == null || toUser.isBlank()) {
            throw new IllegalArgumentException("Recipient is required.");
        }

        CustodyRecord record =
                new CustodyRecord(
                        0, evidenceId, action, fromUser, toUser, remarks, LocalDateTime.now());

        boolean saved = custodyDAO.insertCustodyRecord(record);

        if (!saved) {
            throw new IllegalStateException("Failed to save custody record.");
        }

        return record;
    }

    // Retrieve custody history of specific evidence
    public CustodyChainRecord getCustodyHistory(int evidenceId) {
        security.AccessControl.require("VIEW_CUSTODY");

        if (evidenceId <= 0) {
            return null;
        }

        List<CustodyRecord> records = custodyDAO.getCustodyHistory(evidenceId);

        CustodyChainRecord chain = new CustodyChainRecord(evidenceId);

        for (CustodyRecord record : records) {
            chain.addRecord(record);
        }

        return chain;
    }

    // Check whether custody history exists
    public boolean hasCustodyHistory(int evidenceId) {
        security.AccessControl.require("VIEW_CUSTODY");

        return custodyDAO.getCustodyEventCount(evidenceId) > 0;
    }

    // Get total custody events
    public int getCustodyEventCount(int evidenceId) {
        security.AccessControl.require("VIEW_CUSTODY");

        if (evidenceId <= 0) {
            return 0;
        }

        return custodyDAO.getCustodyEventCount(evidenceId);
    }
}
