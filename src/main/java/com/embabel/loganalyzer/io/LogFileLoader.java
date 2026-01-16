package com.embabel.loganalyzer.io;

import com.embabel.loganalyzer.model.ManifestEntry;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LogFileLoader {
    private final DirectoryLoadOptions options;

    public LogFileLoader(DirectoryLoadOptions options) {
        this.options = options;
    }

    public Map<Path, String> loadFiles(List<ManifestEntry> entries) {
        Map<Path, String> contents = new LinkedHashMap<>();
        for (ManifestEntry entry : entries) {
            contents.put(entry.path(), readFile(entry.path()));
        }
        return contents;
    }

    private String readFile(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            int maxBytes = options.maxBytesPerFile();
            if (bytes.length > maxBytes) {
                return new String(bytes, 0, maxBytes);
            }
            return new String(bytes);
        } catch (IOException e) {
            return "Failed to read " + path + ": " + e.getMessage();
        }
    }
}
