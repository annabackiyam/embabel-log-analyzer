package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.Domain;

public class WorkloadSlaAgent extends BaseSpecialistAgent {
    @Override
    public Domain domain() {
        return Domain.WORKLOAD_SLA;
    }
}
