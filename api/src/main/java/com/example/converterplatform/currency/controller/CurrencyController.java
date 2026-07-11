package com.example.converterplatform.currency.controller;

import com.example.converterplatform.currency.model.CurrencyLog;
import com.example.converterplatform.currency.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/currency")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService currencyService;

    @PostMapping("/convert")
    public ResponseEntity<CurrencyLog> convertCurrency(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestParam(name = "usdAmount", required = false) Double usdAmount,
            @RequestParam(name = "amount", required = false) Double amount,
            @RequestParam(defaultValue = "USD") String fromCurrency) {
        currencyService.validateApiKey(apiKey);
        double requestedAmount = usdAmount != null ? usdAmount : (amount != null ? amount : 0.0);
        CurrencyLog savedLog;

        if ("LKR".equalsIgnoreCase(fromCurrency)) {
            savedLog = currencyService.convertLKRToUSD(requestedAmount);
        } else {
            savedLog = currencyService.convertUSDToLKR(requestedAmount);
        }

        return new ResponseEntity<>(savedLog, HttpStatus.CREATED);
    }

    @GetMapping("/history")
    public ResponseEntity<List<CurrencyLog>> getConversionHistory(@RequestHeader("X-API-KEY") String apiKey) {
        currencyService.validateApiKey(apiKey);
        return ResponseEntity.ok(currencyService.getAllConversions());
    }

    @GetMapping("/rate-status")
    public ResponseEntity<String> getRateStatus(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestParam double usdAmount) {
        currencyService.validateApiKey(apiKey);
        return ResponseEntity.ok(currencyService.getRateStatus(usdAmount));
    }

    @GetMapping("/history/filter")
    public ResponseEntity<List<CurrencyLog>> filterHistoryByCurrency(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestParam String currency) {
        currencyService.validateApiKey(apiKey);
        return ResponseEntity.ok(currencyService.getConversionsByCurrencyFrom(currency));
    }
}
