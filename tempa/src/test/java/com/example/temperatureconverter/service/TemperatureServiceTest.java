package com.example.temperatureconverter.service;

import com.example.temperatureconverter.model.TemperatureLog;
import com.example.temperatureconverter.repository.ApiKeyRepository;
import com.example.temperatureconverter.repository.TemperatureRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class TemperatureServiceTest {

    @Test
    void shouldConvertCelsiusToFahrenheitAndStoreLog() {
        TemperatureRepository repository = Mockito.mock(TemperatureRepository.class);
        ApiKeyRepository apiKeyRepository = Mockito.mock(ApiKeyRepository.class);
        when(repository.save(any(TemperatureLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TemperatureService service = new TemperatureService(repository, apiKeyRepository);
        TemperatureLog result = service.convertAndSave(100, "Celsius");

        assertEquals("Fahrenheit", result.getOutputUnit());
        assertEquals(212.0, result.getOutputTemperature(), 0.01);
        assertEquals("Celsius", result.getInputUnit());
    }

    @Test
    void shouldSupportExplicitTargetConversions() {
        TemperatureRepository repository = Mockito.mock(TemperatureRepository.class);
        ApiKeyRepository apiKeyRepository = Mockito.mock(ApiKeyRepository.class);
        when(repository.save(any(TemperatureLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TemperatureService service = new TemperatureService(repository, apiKeyRepository);

        TemperatureLog kelvinToFahrenheit = service.convertAndSave(273.15, "Kelvin", "Fahrenheit");
        assertEquals("Fahrenheit", kelvinToFahrenheit.getOutputUnit());
        assertEquals(32.0, kelvinToFahrenheit.getOutputTemperature(), 0.01);

        TemperatureLog celsiusToKelvin = service.convertAndSave(100, "Celsius", "Kelvin");
        assertEquals("Kelvin", celsiusToKelvin.getOutputUnit());
        assertEquals(373.15, celsiusToKelvin.getOutputTemperature(), 0.01);
    }
}
