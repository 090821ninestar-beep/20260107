package com.megaz.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CacheResetRunner implements CommandLineRunner {

    private final RedisConnectionFactory redisConnectionFactory;

    @Override
    public void run(String... args) throws Exception {
        try {
            redisConnectionFactory.getConnection().serverCommands().flushAll();
            System.out.println("=========================================");
            System.out.println("   [Dev Mode] Redis Cache Flushed!   ");
            System.out.println("=========================================");
        } catch (Exception e) {
            System.err.println("Failed to flush Redis cache: " + e.getMessage());
        }
    }
}
