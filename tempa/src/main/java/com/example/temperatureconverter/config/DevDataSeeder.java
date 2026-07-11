package com.example.temperatureconverter.config;

import com.example.temperatureconverter.model.ApiKey;
import com.example.temperatureconverter.repository.ApiKeyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DevDataSeeder {

    @Bean
    CommandLineRunner seedApiKey(ApiKeyRepository apiKeyRepository,
                                 @Value("${app.default-api-key:SUPER-SECRET-DEV-KEY-123}") String defaultApiKey) {
        return args -> {
            if (apiKeyRepository.findByKeyValueIgnoreCase(defaultApiKey).isEmpty()) {
                apiKeyRepository.save(new ApiKey(null, defaultApiKey, "Docker Dev Client", true));
            }
        };
    }
}
