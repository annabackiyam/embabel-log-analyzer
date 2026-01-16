package com.embabel.loganalyzer.model;

import java.time.Instant;

public record EvidenceSnippet(
        Instant timestamp,
        String message,
        String sourcePath
) {
}
