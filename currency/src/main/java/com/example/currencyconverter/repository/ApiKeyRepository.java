package com.example.currencyconverter.repository;

import com.example.currencyconverter.model.ApiKey;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ApiKeyRepository extends MongoRepository<ApiKey, String> {
    Optional<ApiKey> findByKeyValueAndActiveTrue(String keyValue);
}
