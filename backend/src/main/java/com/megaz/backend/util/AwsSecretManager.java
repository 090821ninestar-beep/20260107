package com.megaz.backend.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.util.Collections;
import java.util.Map;

public class AwsSecretManager {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Map<String, Object> getSecrets(String secretName, String regionName) {
        if (secretName == null || secretName.isEmpty()) {
            System.out.println("⚠️ AWS_SECRET_NAME not set. Skipping secrets fetch.");
            return Collections.emptyMap();
        }

        Region region = Region.of(regionName);

        try (SecretsManagerClient client = SecretsManagerClient.builder()
                .region(region)
                .build()) {

            System.out.println("🔐 Fetching secrets from AWS Secrets Manager: " + secretName);

            GetSecretValueRequest request = GetSecretValueRequest.builder()
                    .secretId(secretName)
                    .build();

            GetSecretValueResponse response = client.getSecretValue(request);
            String secretString = response.secretString();

            if (secretString != null) {
                // Parse JSON string to Map
                return objectMapper.readValue(secretString, new TypeReference<Map<String, Object>>() {});
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to fetch secrets: " + e.getMessage());
            // Proceed without secrets (might cause startup failure if DB creds are missing)
        }

        return Collections.emptyMap();
    }
}
