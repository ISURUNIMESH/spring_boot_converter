package com.example.currencyconverter;

import com.example.currencyconverter.model.ApiKey;
import com.example.currencyconverter.repository.ApiKeyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Main entry point for the Currency Converter API application.
 */
@SpringBootApplication
public class CurrencyConverterApplication {

    public static void main(String[] args) {
        SpringApplication.run(CurrencyConverterApplication.class, args);
    }

    @Bean
    CommandLineRunner seedApiKeys(ApiKeyRepository apiKeyRepository) {
        return args -> {
            if (apiKeyRepository.findByKeyValueAndActiveTrue("SUPER-SECRET-DEV-KEY-123").isEmpty()) {
                apiKeyRepository.save(new ApiKey(null, "SUPER-SECRET-DEV-KEY-123", "currency-web-client", true));
            }
            if (apiKeyRepository.findByKeyValueAndActiveTrue("EXPIRED-HACKER-KEY-999").isEmpty()) {
                apiKeyRepository.save(new ApiKey(null, "EXPIRED-HACKER-KEY-999", "invalid-client", false));
            }
        };
    }
}
