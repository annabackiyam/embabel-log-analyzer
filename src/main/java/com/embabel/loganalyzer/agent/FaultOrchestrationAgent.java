package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.Domain;

public class FaultOrchestrationAgent extends BaseSpecialistAgent {
    @Override
    public Domain domain() {
        return Domain.FAULT_ORCHESTRATION;
    }
}
