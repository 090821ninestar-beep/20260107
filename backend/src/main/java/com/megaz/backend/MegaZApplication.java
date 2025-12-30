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
        System.out.println("🔑 Fetched Secret Keys: " + secrets.keySet()); // DEBUG: Check keys
        
        if (secrets.containsKey("username")) {
            secrets.put("spring.datasource.username", secrets.get("username"));
        }
        if (secrets.containsKey("password")) {
            secrets.put("spring.datasource.password", secrets.get("password"));
        }
        if (secrets.containsKey("host") && secrets.containsKey("port") && secrets.containsKey("dbname")) {
            String url = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                    secrets.get("host"), secrets.get("port"), secrets.get("dbname"));
            secrets.put("spring.datasource.url", url);
        }

        // Start Spring App with fetched secrets
        new org.springframework.boot.builder.SpringApplicationBuilder(MegaZApplication.class)
                .properties(secrets)
                .run(args);
    }

}
