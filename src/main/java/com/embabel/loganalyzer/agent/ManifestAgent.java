package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.io.DirectoryLoadOptions;
import com.embabel.loganalyzer.model.Domain;
import com.embabel.loganalyzer.model.Manifest;
import com.embabel.loganalyzer.model.ManifestEntry;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ManifestAgent {
    private final DirectoryLoadOptions options;

    public ManifestAgent(DirectoryLoadOptions options) {
        this.options = options;
    }

    public Manifest buildManifest(Path root) {
        Map<Domain, List<ManifestEntry>> grouped = new EnumMap<>(Domain.class);
        for (Domain domain : Domain.values()) {
            grouped.put(domain, new ArrayList<>());
        }
        FileVisitor<Path> visitor = createVisitor(root, grouped);
        try {
            Files.walkFileTree(root, visitor);
        } catch (IOException e) {
            return Manifest.empty(root);
        }
        return new Manifest(root, grouped);
    }

    private FileVisitor<Path> createVisitor(Path root, Map<Domain, List<ManifestEntry>> grouped) {
        List<PathMatcher> includes = buildMatchers(options.includeGlobs());
        List<PathMatcher> excludes = buildMatchers(options.excludeGlobs());

        return new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (shouldInclude(root, file, includes, excludes)) {
                    Domain domain = detectDomain(file);
                    grouped.get(domain).add(new ManifestEntry(
                            file,
                            domain,
                            attrs.size(),
                            Instant.ofEpochMilli(attrs.lastModifiedTime().toMillis())
                    ));
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                int depth = root.relativize(dir).getNameCount();
                if (depth > options.maxDepth()) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }
        };
    }

    private boolean shouldInclude(
            Path root,
            Path file,
            List<PathMatcher> includes,
            List<PathMatcher> excludes
    ) {
        Path relative = root.relativize(file);
        boolean matchedInclude = includes.isEmpty() || includes.stream().anyMatch(matcher -> matcher.matches(relative));
        boolean matchedExclude = excludes.stream().anyMatch(matcher -> matcher.matches(relative));
        return matchedInclude && !matchedExclude;
    }

    private List<PathMatcher> buildMatchers(List<String> globs) {
        List<PathMatcher> matchers = new ArrayList<>();
        for (String glob : globs) {
            matchers.add(java.nio.file.FileSystems.getDefault().getPathMatcher("glob:" + glob));
        }
        return matchers;
    }

    private Domain detectDomain(Path file) {
        String path = file.toString().toLowerCase();
        if (path.contains("conc_job") || path.contains("fault")) {
            return Domain.FAULT_ORCHESTRATION;
        }
        if (path.contains("crs") || path.contains("cluster") || path.contains("messages")) {
            return Domain.OS_CLUSTER;
        }
        if (path.contains("asm") || path.contains("alert") || path.contains("db")) {
            return Domain.DB_ASM;
        }
        if (path.contains("ash")) {
            return Domain.ASH;
        }
        if (path.endsWith(".yaml") || path.endsWith(".yml")) {
            return Domain.YAML_POLICY;
        }
        if (path.contains("workload") || path.contains("sla")) {
            return Domain.WORKLOAD_SLA;
        }
        return Domain.OTHER;
    }
}
