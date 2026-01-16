package com.embabel.loganalyzer;

import com.embabel.loganalyzer.agent.AshAgent;
import com.embabel.loganalyzer.agent.ConsolidatorAgent;
import com.embabel.loganalyzer.agent.DbAsmAgent;
import com.embabel.loganalyzer.agent.FaultOrchestrationAgent;
import com.embabel.loganalyzer.agent.ManifestAgent;
import com.embabel.loganalyzer.agent.OsClusterAgent;
import com.embabel.loganalyzer.agent.SpecialistAgent;
import com.embabel.loganalyzer.agent.WorkloadSlaAgent;
import com.embabel.loganalyzer.agent.YamlPolicyAgent;
import com.embabel.loganalyzer.io.DirectoryLoadOptions;
import com.embabel.loganalyzer.io.LogFileLoader;
import com.embabel.loganalyzer.llm.OciGenAiClient;
import com.embabel.loganalyzer.model.ConsolidatedReport;
import com.embabel.loganalyzer.model.Manifest;
import com.embabel.loganalyzer.model.SpecialistReport;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class App {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java -jar embabel-log-analyzer.jar <run-directory>");
            System.exit(1);
        }

        Path runDirectory = Path.of(args[0]);
        DirectoryLoadOptions loadOptions = DirectoryLoadOptions.defaultOptions();
        ManifestAgent manifestAgent = new ManifestAgent(loadOptions);
        Manifest manifest = manifestAgent.buildManifest(runDirectory);

        OciGenAiClient ociClient = OciGenAiClient.fromEnvironment();
        LogFileLoader loader = new LogFileLoader(loadOptions);

        List<SpecialistAgent> specialists = List.of(
                new WorkloadSlaAgent(),
                new FaultOrchestrationAgent(),
                new OsClusterAgent(),
                new DbAsmAgent(),
                new AshAgent(),
                new YamlPolicyAgent()
        );

        Map<String, SpecialistReport> reports = runSpecialists(manifest, loader, ociClient, specialists);
        ConsolidatorAgent consolidator = new ConsolidatorAgent();
        ConsolidatedReport report = consolidator.consolidate(manifest, reports);

        System.out.println(report.toMarkdown());
    }

    private static Map<String, SpecialistReport> runSpecialists(
            Manifest manifest,
            LogFileLoader loader,
            OciGenAiClient ociClient,
            List<SpecialistAgent> specialists
    ) {
        List<SpecialistReport> results = new ArrayList<>();
        for (SpecialistAgent agent : specialists) {
            results.add(agent.analyze(manifest, loader, ociClient));
        }
        return SpecialistReport.indexByAgent(results);
    }
}
