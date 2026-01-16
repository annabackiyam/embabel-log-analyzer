package com.embabel.loganalyzer.agent;

import com.embabel.loganalyzer.model.Domain;

public class YamlPolicyAgent extends BaseSpecialistAgent {
    @Override
    public Domain domain() {
        return Domain.YAML_POLICY;
    }
}
