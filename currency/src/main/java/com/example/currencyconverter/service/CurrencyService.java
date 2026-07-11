package com.example.currencyconverter.service;

import com.example.currencyconverter.model.CurrencyLog;
import com.example.currencyconverter.repository.ApiKeyRepository;
import com.example.currencyconverter.repository.CurrencyRepository;
import com.example.currencyconverter.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for currency conversion operations.
 */
@Service
@RequiredArgsConstructor
public class CurrencyService {

    private static final double EXCHANGE_RATE = 320.0;

    private final CurrencyRepository currencyRepository;
    private final ApiKeyRepository apiKeyRepository;

    public void validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new UnauthorizedException("Unauthorized");
        }
        apiKeyRepository.findByKeyValueAndActiveTrue(apiKey)
                .orElseThrow(() -> new UnauthorizedException("Unauthorized"));
    }

    /**
     * Converts USD to LKR and persists the conversion in MongoDB.
     *
     * @param usdAmount USD amount to convert
     * @return the saved conversion record
     */
    public CurrencyLog convertUSDToLKR(double usdAmount) {
        double lkrAmount = usdAmount * EXCHANGE_RATE;

        CurrencyLog log = new CurrencyLog();
        log.setUsdAmount(usdAmount);
        log.setExchangeRate(EXCHANGE_RATE);
        log.setLkrAmount(lkrAmount);
        log.setCurrencyFrom("USD");
        log.setCurrencyTo("LKR");
        log.setConversionDate(LocalDateTime.now());

        return currencyRepository.save(log);
    }

    /**
     * Converts LKR to USD and persists the conversion in MongoDB.
     *
     * @param lkrAmount LKR amount to convert
     * @return the saved conversion record
     */
    public CurrencyLog convertLKRToUSD(double lkrAmount) {
        double usdAmount = lkrAmount / EXCHANGE_RATE;

        CurrencyLog log = new CurrencyLog();
        log.setUsdAmount(usdAmount);
        log.setExchangeRate(EXCHANGE_RATE);
        log.setLkrAmount(lkrAmount);
        log.setCurrencyFrom("LKR");
        log.setCurrencyTo("USD");
        log.setConversionDate(LocalDateTime.now());

        return currencyRepository.save(log);
    }

    /**
     * Retrieves all stored conversion records.
     *
     * @return list of conversion records
     */
    public List<CurrencyLog> getAllConversions() {
        return currencyRepository.findAll();
    }

    public List<CurrencyLog> getConversionsByCurrencyFrom(String currencyFrom) {
        return currencyRepository.findByCurrencyFromIgnoreCase(currencyFrom);
    }

    public String getRateStatus(double usdAmount) {
        if (usdAmount >= 1000) {
            return "Large Currency Exchange";
        }
        if (usdAmount <= 10) {
            return "Small Currency Exchange";
        }
        return "Normal Currency Exchange";
    }
}
