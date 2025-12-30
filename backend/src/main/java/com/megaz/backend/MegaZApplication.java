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

        // Start Spring App with fetched secrets
        new org.springframework.boot.builder.SpringApplicationBuilder(MegaZApplication.class)
                .properties(secrets)
                .run(args);
    }

}
