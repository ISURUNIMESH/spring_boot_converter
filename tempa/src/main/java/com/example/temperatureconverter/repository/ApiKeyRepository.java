package com.example.temperatureconverter.repository;

import com.example.temperatureconverter.model.ApiKey;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ApiKeyRepository extends MongoRepository<ApiKey, String> {
    Optional<ApiKey> findByKeyValueIgnoreCase(String keyValue);
}
