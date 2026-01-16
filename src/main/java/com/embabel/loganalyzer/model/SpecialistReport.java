package com.embabel.loganalyzer.model;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record SpecialistReport(
        String agentName,
        Domain domain,
        Instant generatedAt,
        List<Finding> findings,
        List<String> followUpQuestions
) {
    public static Map<String, SpecialistReport> indexByAgent(List<SpecialistReport> reports) {
        Map<String, SpecialistReport> index = new LinkedHashMap<>();
        for (SpecialistReport report : reports) {
            index.put(report.agentName(), report);
        }
        return index;
    }
}
