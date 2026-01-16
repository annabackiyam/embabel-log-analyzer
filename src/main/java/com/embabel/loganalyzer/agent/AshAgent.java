package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.Domain;

public class AshAgent extends BaseSpecialistAgent {
    @Override
    public Domain domain() {
        return Domain.ASH;
    }
}
