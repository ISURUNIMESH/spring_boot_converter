package com.example.converterplatform.currency.repository;

import com.example.converterplatform.currency.model.ApiKey;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ApiKeyRepository extends MongoRepository<ApiKey, String> {
    Optional<ApiKey> findByKeyValueAndActiveTrue(String keyValue);
    Optional<ApiKey> findByKeyValueIgnoreCase(String keyValue);
}
