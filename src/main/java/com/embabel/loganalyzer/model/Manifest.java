package com.embabel.loganalyzer.model;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record Manifest(
        Path root,
        Map<Domain, List<ManifestEntry>> groupedEntries
) {
    public List<ManifestEntry> entriesFor(Domain domain) {
        return groupedEntries.getOrDefault(domain, List.of());
    }

    public static Manifest empty(Path root) {
        return new Manifest(root, new EnumMap<>(Domain.class));
    }
}
