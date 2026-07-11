package com.example.converterplatform.config;

import com.example.converterplatform.currency.model.ApiKey;
import com.example.converterplatform.currency.repository.ApiKeyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DevDataSeeder {

    @Bean
    CommandLineRunner seedApiKeys(ApiKeyRepository apiKeyRepository,
                                  @Value("${app.default-api-key}") String defaultApiKey) {
        return args -> {
            if (apiKeyRepository.findByKeyValueIgnoreCase(defaultApiKey).isEmpty()) {
                apiKeyRepository.save(new ApiKey(null, defaultApiKey, "converter-web-client", true));
            }
            if (apiKeyRepository.findByKeyValueIgnoreCase("EXPIRED-HACKER-KEY-999").isEmpty()) {
                apiKeyRepository.save(new ApiKey(null, "EXPIRED-HACKER-KEY-999", "invalid-client", false));
            }
        };
    }
}
