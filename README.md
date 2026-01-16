# Embabel Log Analyzer (Java)

This repository provides a Java skeleton for a multi-agent log analysis pipeline geared toward
LFRAME-EXADATA run directories. It mirrors the structure you described: a manifest agent groups
logs by domain, specialist agents analyze only their relevant files, and a consolidator agent
builds the unified narrative and follow-up questions.

## Architecture

1. **Manifest Agent**
   - Walks the run directory using `DirectoryLoadOptions`.
   - Applies include/exclude glob filters and a depth limit.
   - Classifies files into domains: workload/SLA, fault orchestration, OS/cluster, DB/ASM,
     ASH, YAML/policy, and other.

2. **Specialist Agents**
   - One per domain (Workload/SLA, Fault, OS/Cluster, DB/ASM, ASH, YAML).
   - Load only domain-specific files via the manifest.
   - Produce structured findings with evidence and follow-up questions.

3. **Consolidator Agent**
   - Merges all specialist outputs.
   - Produces a unified timeline, executive summary, assessment, recommendations, and confidence notes.

## OCI GenAI integration

The `OciGenAiClient` uses the OCI Generative AI Inference SDK. Configure the following environment
variables before running:

- `OCI_CONFIG_FILE` (default: `~/.oci/config`)
- `OCI_CONFIG_PROFILE` (default: `DEFAULT`)
- `OCI_REGION` (example: `us-ashburn-1`)
- `OCI_GENAI_MODEL_ID`
- `OCI_COMPARTMENT_ID`

## Running

```
mvn -q -DskipTests package
java -jar target/embabel-log-analyzer-0.1.0-SNAPSHOT.jar /path/to/run-directory
```

## Next steps

- Replace the placeholder LLM prompt/response handling in `BaseSpecialistAgent` with structured
  Embabel agent calls.
- Extend `ManifestAgent` domain heuristics with your exact file naming patterns.
- Add JSON or Markdown export for downstream workflows.
