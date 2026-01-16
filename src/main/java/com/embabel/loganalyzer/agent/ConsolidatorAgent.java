package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.ConsolidatedReport;
import com.embabel.loganalyzer.model.Manifest;
import com.embabel.loganalyzer.model.SpecialistReport;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConsolidatorAgent {
    public ConsolidatedReport consolidate(Manifest manifest, Map<String, SpecialistReport> reports) {
        List<String> followUp = new ArrayList<>();
        for (SpecialistReport report : reports.values()) {
            followUp.addAll(report.followUpQuestions());
        }

        return new ConsolidatedReport(
                Instant.now(),
                "Summary generated from " + manifest.groupedEntries().size() + " domains.",
                "Timeline will be assembled from specialist evidence snippets.",
                "Assessment pending correlation across workload, fault, OS, and DB/ASM domains.",
                List.of("Validate SLA targets against actual workload metrics.",
                        "Confirm expected fault orchestration scripts and schedules.",
                        "Cross-check CRS/OS anomalies with DB alert timestamps."),
                List.of("Confidence is limited without baseline expectations.",
                        "Some files may be truncated due to size limits."),
                followUp,
                reports
        );
    }
}
