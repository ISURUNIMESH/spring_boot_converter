package com.example.converterplatform.currency.repository;

import com.example.converterplatform.currency.model.CurrencyLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CurrencyRepository extends MongoRepository<CurrencyLog, String> {
    List<CurrencyLog> findByCurrencyFromIgnoreCase(String currencyFrom);
}
