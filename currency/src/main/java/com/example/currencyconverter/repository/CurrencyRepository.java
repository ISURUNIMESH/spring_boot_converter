package com.example.currencyconverter.repository;

import com.example.currencyconverter.model.CurrencyLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for storing and retrieving currency conversion logs.
 */
@Repository
public interface CurrencyRepository extends MongoRepository<CurrencyLog, String> {
    java.util.List<CurrencyLog> findByCurrencyFromIgnoreCase(String currencyFrom);
}
