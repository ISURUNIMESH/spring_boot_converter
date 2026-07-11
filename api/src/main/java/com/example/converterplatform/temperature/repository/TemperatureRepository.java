package com.example.converterplatform.temperature.repository;

import com.example.converterplatform.temperature.model.TemperatureLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TemperatureRepository extends MongoRepository<TemperatureLog, String> {
    List<TemperatureLog> findByInputUnitIgnoreCase(String inputUnit);
}
