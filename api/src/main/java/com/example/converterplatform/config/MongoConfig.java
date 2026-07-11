package com.example.converterplatform.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.example.converterplatform.currency.repository.ApiKeyRepository;
import com.example.converterplatform.currency.repository.CurrencyRepository;
import com.example.converterplatform.temperature.repository.TemperatureRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
public class MongoConfig {

    @Value("${spring.data.mongodb.temperature.uri}")
    private String temperatureUri;

    @Value("${spring.data.mongodb.currency.uri}")
    private String currencyUri;

    @Value("${spring.data.mongodb.temperature-database}")
    private String temperatureDatabase;

    @Value("${spring.data.mongodb.currency-database}")
    private String currencyDatabase;

    @Bean(name = "temperatureMongoClient")
    MongoClient temperatureMongoClient() {
        return MongoClients.create(temperatureUri);
    }

    @Bean(name = "currencyMongoClient")
    MongoClient currencyMongoClient() {
        return MongoClients.create(currencyUri);
    }

    @Bean(name = "temperatureMongoTemplate")
    MongoTemplate temperatureMongoTemplate(
            @org.springframework.beans.factory.annotation.Qualifier("temperatureMongoClient") MongoClient mongoClient) {
        return new MongoTemplate(mongoClient, temperatureDatabase);
    }

    @Bean(name = "currencyMongoTemplate")
    MongoTemplate currencyMongoTemplate(
            @org.springframework.beans.factory.annotation.Qualifier("currencyMongoClient") MongoClient mongoClient) {
        return new MongoTemplate(mongoClient, currencyDatabase);
    }

    @Configuration
    @EnableMongoRepositories(
            basePackageClasses = TemperatureRepository.class,
            mongoTemplateRef = "temperatureMongoTemplate"
    )
    static class TemperatureMongoRepositoriesConfig {
    }

    @Configuration
    @EnableMongoRepositories(
            basePackageClasses = {CurrencyRepository.class, ApiKeyRepository.class},
            mongoTemplateRef = "currencyMongoTemplate"
    )
    static class CurrencyMongoRepositoriesConfig {
    }
}
