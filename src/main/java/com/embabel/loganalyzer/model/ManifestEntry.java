package com.embabel.loganalyzer.model;

import java.nio.file.Path;
import java.time.Instant;

public record ManifestEntry(
        Path path,
        Domain domain,
        long sizeBytes,
        Instant lastModified
) {
}
