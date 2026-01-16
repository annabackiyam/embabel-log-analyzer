package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.io.LogFileLoader;
import com.embabel.loganalyzer.llm.OciGenAiClient;
import com.embabel.loganalyzer.model.Domain;
import com.embabel.loganalyzer.model.Manifest;
import com.embabel.loganalyzer.model.SpecialistReport;

public interface SpecialistAgent {
    Domain domain();

    SpecialistReport analyze(Manifest manifest, LogFileLoader loader, OciGenAiClient client);
}
