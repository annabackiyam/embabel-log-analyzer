package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.Domain;

public class DbAsmAgent extends BaseSpecialistAgent {
    @Override
    public Domain domain() {
        return Domain.DB_ASM;
    }
}
