package com.example.converterplatform.currency.service;

import com.example.converterplatform.common.exception.UnauthorizedException;
import com.example.converterplatform.currency.repository.ApiKeyRepository;
import com.example.converterplatform.currency.model.CurrencyLog;
import com.example.converterplatform.currency.repository.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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
