package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.io.LogFileLoader;
import com.embabel.loganalyzer.llm.OciGenAiClient;
import com.embabel.loganalyzer.model.Domain;
import com.embabel.loganalyzer.model.EvidenceSnippet;
import com.embabel.loganalyzer.model.Finding;
import com.embabel.loganalyzer.model.Manifest;
import com.embabel.loganalyzer.model.ManifestEntry;
import com.embabel.loganalyzer.model.SpecialistReport;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public abstract class BaseSpecialistAgent implements SpecialistAgent {
    @Override
    public SpecialistReport analyze(Manifest manifest, LogFileLoader loader, OciGenAiClient client) {
        List<ManifestEntry> entries = manifest.entriesFor(domain());
        Map<java.nio.file.Path, String> files = loader.loadFiles(entries);
        String prompt = buildPrompt(manifest, files);
        String response = client.chat(prompt);
        return buildReport(response, entries);
    }

    protected String buildPrompt(Manifest manifest, Map<java.nio.file.Path, String> files) {
        StringBuilder builder = new StringBuilder();
        builder.append("Analyze the following log files for domain: ").append(domain()).append("\n");
        for (Map.Entry<java.nio.file.Path, String> entry : files.entrySet()) {
            builder.append("\nFile: ").append(entry.getKey()).append("\n");
            builder.append(entry.getValue());
        }
        return builder.toString();
    }

    protected SpecialistReport buildReport(String response, List<ManifestEntry> entries) {
        Finding placeholder = new Finding(
                "LLM Summary",
                response,
                List.of(new EvidenceSnippet(Instant.now(), "See LLM response.", entries.isEmpty() ? "" : entries.get(0).path().toString()))
        );
        return new SpecialistReport(
                getClass().getSimpleName(),
                domain(),
                Instant.now(),
                List.of(placeholder),
                List.of("Do you have expected SLAs or maintenance windows to compare against?")
        );
    }
}
