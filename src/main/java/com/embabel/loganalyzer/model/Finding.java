package com.embabel.loganalyzer.model;

import java.util.List;

public record Finding(
        String title,
        String summary,
        List<EvidenceSnippet> evidence
) {
}
