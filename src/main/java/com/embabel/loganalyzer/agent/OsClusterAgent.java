package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.Domain;

public class OsClusterAgent extends BaseSpecialistAgent {
    @Override
    public Domain domain() {
        return Domain.OS_CLUSTER;
    }
}
