package evidence;

import models.CustodyRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CustodyChainRecord {

    private int evidenceId;

    private final List<CustodyRecord> custodyRecords;

    public CustodyChainRecord(int evidenceId) {
        this.evidenceId = evidenceId;
        this.custodyRecords = new ArrayList<>();
    }

    // Add a new custody event
    public void addRecord(CustodyRecord record) {

        if (record == null) {
            throw new IllegalArgumentException(
                    "Custody record cannot be null."
            );
        }

        if (record.getEvidenceId() != evidenceId) {
            throw new IllegalArgumentException(
                    "Evidence ID does not match."
            );
        }

        custodyRecords.add(record);
    }

    // Get evidence ID
    public int getEvidenceId() {
        return evidenceId;
    }

    // Get complete custody history
    public List<CustodyRecord> getCustodyRecords() {
        return Collections.unmodifiableList(custodyRecords);
    }

    // Get total number of custody events
    public int getTotalRecords() {
        return custodyRecords.size();
    }
}