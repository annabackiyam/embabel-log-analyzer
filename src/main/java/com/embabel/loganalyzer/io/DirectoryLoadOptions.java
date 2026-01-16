package com.embabel.loganalyzer.io;

import java.util.List;

public record DirectoryLoadOptions(
        List<String> includeGlobs,
        List<String> excludeGlobs,
        int maxDepth,
        int maxBytesPerFile
) {
    public static DirectoryLoadOptions defaultOptions() {
        return new DirectoryLoadOptions(
                List.of("**/*.log", "**/*.out", "**/*.txt", "**/*.yaml", "**/*.yml"),
                List.of("**/tmp/**", "**/.git/**"),
                12,
                2_000_000
        );
    }
}
