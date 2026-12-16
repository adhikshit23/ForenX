package services;

import models.Evidence;
import models.InvestigationCase;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Pure reporting logic: no database writes and no changes to the input lists. */
public final class SummaryService {
    private SummaryService() {}

    public static String describe(List<InvestigationCase> cases, List<Evidence> evidence) {
        Map<String, Long> statuses =
                cases.stream()
                        .collect(
                                Collectors.groupingBy(
                                        c -> label(c.getStatus()),
                                        TreeMap::new,
                                        Collectors.counting()));
        Map<String, Long> types =
                evidence.stream()
                        .collect(
                                Collectors.groupingBy(
                                        e -> label(e.getEvidenceType()),
                                        TreeMap::new,
                                        Collectors.counting()));
        long compromised =
                evidence.stream()
                        .filter(e -> "INTEGRITY_COMPROMISED".equals(e.getStatus()))
                        .count();
        StringBuilder text = new StringBuilder("\nINVESTIGATION SUMMARY\n");
        text.append("Cases: ").append(cases.size()).append("\n");
        statuses.forEach((status, count) ->
                text.append("  ").append(status).append(": ").append(count).append("\n"));
        text.append("Evidence records: ").append(evidence.size()).append("\n");
        types.forEach((type, count) ->
                text.append("  ").append(type).append(": ").append(count).append("\n"));
        return text.append("Flagged evidence: ").append(compromised).append("\n").toString();
    }

    private static String label(String value) {
        return value == null || value.isBlank() ? "Unspecified" : value.trim();
    }
}
