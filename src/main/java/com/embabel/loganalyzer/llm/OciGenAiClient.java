package com.embabel.loganalyzer.llm;

import com.oracle.bmc.Region;
import com.oracle.bmc.auth.AuthenticationDetailsProvider;
import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;
import com.oracle.bmc.generativeaiinference.GenerativeAiInferenceClient;
import com.oracle.bmc.generativeaiinference.model.ChatDetails;
import com.oracle.bmc.generativeaiinference.model.ChatRequest;
import com.oracle.bmc.generativeaiinference.model.ChatResponse;
import com.oracle.bmc.generativeaiinference.model.OnDemandChatRequest;
import com.oracle.bmc.generativeaiinference.requests.ChatRequestDetails;
import com.oracle.bmc.generativeaiinference.responses.ChatResponseDetails;
import java.io.IOException;

public class OciGenAiClient {
    private final GenerativeAiInferenceClient client;
    private final String modelId;
    private final String compartmentId;

    private OciGenAiClient(GenerativeAiInferenceClient client, String modelId, String compartmentId) {
        this.client = client;
        this.modelId = modelId;
        this.compartmentId = compartmentId;
    }

    public static OciGenAiClient fromEnvironment() {
        String configPath = System.getenv().getOrDefault("OCI_CONFIG_FILE", "~/.oci/config");
        String profile = System.getenv().getOrDefault("OCI_CONFIG_PROFILE", "DEFAULT");
        String modelId = System.getenv().getOrDefault("OCI_GENAI_MODEL_ID", "");
        String compartmentId = System.getenv().getOrDefault("OCI_COMPARTMENT_ID", "");
        String region = System.getenv().getOrDefault("OCI_REGION", "us-ashburn-1");

        try {
            AuthenticationDetailsProvider provider = new ConfigFileAuthenticationDetailsProvider(configPath, profile);
            GenerativeAiInferenceClient client = GenerativeAiInferenceClient.builder()
                    .region(Region.fromRegionId(region))
                    .build(provider);
            return new OciGenAiClient(client, modelId, compartmentId);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize OCI client: " + e.getMessage(), e);
        }
    }

    public String chat(String prompt) {
        if (modelId.isBlank() || compartmentId.isBlank()) {
            return "OCI GenAI configuration missing. Provide OCI_GENAI_MODEL_ID and OCI_COMPARTMENT_ID.";
        }

        ChatRequest request = OnDemandChatRequest.builder()
                .message(prompt)
                .build();

        ChatDetails details = ChatDetails.builder()
                .modelId(modelId)
                .compartmentId(compartmentId)
                .request(request)
                .build();

        ChatRequestDetails requestDetails = ChatRequestDetails.builder()
                .chatDetails(details)
                .build();

        ChatResponseDetails response = client.chat(requestDetails);
        ChatResponse chatResponse = response.getChatResponse();
        return chatResponse.getChatOutput().getText();
    }
}
