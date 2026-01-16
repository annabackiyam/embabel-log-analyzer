package com.embabel.loganalyzer.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ConsolidatedReport(
        Instant generatedAt,
        String executiveSummary,
        String timeline,
        String assessment,
        List<String> recommendations,
        List<String> confidenceNotes,
        List<String> followUpQuestions,
        Map<String, SpecialistReport> specialistReports
) {
    public String toMarkdown() {
        StringBuilder builder = new StringBuilder();
        builder.append("# Consolidated Log Analysis Report\n\n");
        builder.append("Generated at: ").append(generatedAt).append("\n\n");
        builder.append("## Executive Summary\n").append(executiveSummary).append("\n\n");
        builder.append("## Unified Timeline\n").append(timeline).append("\n\n");
        builder.append("## Assessment vs Expectations\n").append(assessment).append("\n\n");
        builder.append("## Recommendations\n");
        for (String recommendation : recommendations) {
            builder.append("- ").append(recommendation).append("\n");
        }
        builder.append("\n## Confidence\n");
        for (String note : confidenceNotes) {
            builder.append("- ").append(note).append("\n");
        }
        builder.append("\n## Follow-up Questions\n");
        for (String question : followUpQuestions) {
            builder.append("- ").append(question).append("\n");
        }
        builder.append("\n## Specialist Findings\n");
        for (SpecialistReport report : specialistReports.values()) {
            builder.append("### ").append(report.agentName()).append("\n");
            for (Finding finding : report.findings()) {
                builder.append("- ").append(finding.title()).append(": ").append(finding.summary()).append("\n");
            }
            builder.append("\n");
        }
        return builder.toString();
    }
}
