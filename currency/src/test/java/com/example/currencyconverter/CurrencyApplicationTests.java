package com.example.currencyconverter;

import com.example.currencyconverter.model.CurrencyLog;
import com.example.currencyconverter.repository.ApiKeyRepository;
import com.example.currencyconverter.repository.CurrencyRepository;
import com.example.currencyconverter.service.CurrencyService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CurrencyApplicationTests {

    @Test
    void shouldConvertUsdToLkrAndPersistTheLog() {
        CurrencyRepository repository = mock(CurrencyRepository.class);
        ApiKeyRepository apiKeyRepository = mock(ApiKeyRepository.class);
        CurrencyService service = new CurrencyService(repository, apiKeyRepository);

        CurrencyLog savedLog = new CurrencyLog();
        savedLog.setId("log-1");
        savedLog.setUsdAmount(100.0);
        savedLog.setExchangeRate(320.0);
        savedLog.setLkrAmount(32000.0);
        savedLog.setCurrencyFrom("USD");
        savedLog.setCurrencyTo("LKR");
        savedLog.setConversionDate(LocalDateTime.now());

        when(repository.save(any(CurrencyLog.class))).thenReturn(savedLog);

        CurrencyLog result = service.convertUSDToLKR(100.0);

        ArgumentCaptor<CurrencyLog> captor = ArgumentCaptor.forClass(CurrencyLog.class);
        verify(repository).save(captor.capture());

        assertThat(result.getLkrAmount()).isEqualTo(32000.0);
        assertThat(result.getCurrencyFrom()).isEqualTo("USD");
        assertThat(captor.getValue().getUsdAmount()).isEqualTo(100.0);
    }

    @Test
    void shouldConvertLkrToUsdAndPersistTheLog() {
        CurrencyRepository repository = mock(CurrencyRepository.class);
        ApiKeyRepository apiKeyRepository = mock(ApiKeyRepository.class);
        CurrencyService service = new CurrencyService(repository, apiKeyRepository);

        CurrencyLog savedLog = new CurrencyLog();
        savedLog.setId("log-2");
        savedLog.setUsdAmount(10.0);
        savedLog.setExchangeRate(320.0);
        savedLog.setLkrAmount(3200.0);
        savedLog.setCurrencyFrom("LKR");
        savedLog.setCurrencyTo("USD");
        savedLog.setConversionDate(LocalDateTime.now());

        when(repository.save(any(CurrencyLog.class))).thenReturn(savedLog);

        CurrencyLog result = service.convertLKRToUSD(3200.0);

        ArgumentCaptor<CurrencyLog> captor = ArgumentCaptor.forClass(CurrencyLog.class);
        verify(repository).save(captor.capture());

        assertThat(result.getUsdAmount()).isEqualTo(10.0);
        assertThat(result.getCurrencyFrom()).isEqualTo("LKR");
        assertThat(captor.getValue().getLkrAmount()).isEqualTo(3200.0);
    }
}
