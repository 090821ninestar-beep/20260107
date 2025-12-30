package com.megaz.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class MegaZApplication {

    public static void main(String[] args) {
        String secretName = System.getenv("AWS_SECRET_NAME");
        String region = System.getenv().getOrDefault("AWS_REGION", "ap-northeast-2");

        // Fetch secrets
        java.util.Map<String, Object> secrets = com.megaz.backend.util.AwsSecretManager.getSecrets(secretName, region);
        
        // Map RDS secrets to Spring Boot properties
        // Case 2: Keys are environment variables (e.g. SPRING_DATASOURCE_PASSWORD)
        if (secrets.containsKey("SPRING_DATASOURCE_PASSWORD")) {
            secrets.put("spring.datasource.password", secrets.get("SPRING_DATASOURCE_PASSWORD"));
        }
        if (secrets.containsKey("SPRING_DATASOURCE_USERNAME")) {
            secrets.put("spring.datasource.username", secrets.get("SPRING_DATASOURCE_USERNAME"));
        }
        if (secrets.containsKey("SPRING_DATASOURCE_URL")) {
            secrets.put("spring.datasource.url", secrets.get("SPRING_DATASOURCE_URL"));
        }

        // Start Spring App with fetched secrets
        new org.springframework.boot.builder.SpringApplicationBuilder(MegaZApplication.class)
                .properties(secrets)
                .run(args);
    }

}
