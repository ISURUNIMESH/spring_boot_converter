package com.example.temperatureconverter.service;

import com.example.temperatureconverter.exception.UnauthorizedException;
import com.example.temperatureconverter.model.ApiKey;
import com.example.temperatureconverter.model.TemperatureLog;
import com.example.temperatureconverter.repository.ApiKeyRepository;
import com.example.temperatureconverter.repository.TemperatureRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TemperatureService {

    private final TemperatureRepository temperatureRepository;
    private final ApiKeyRepository apiKeyRepository;

    public TemperatureService(TemperatureRepository temperatureRepository, ApiKeyRepository apiKeyRepository) {
        this.temperatureRepository = temperatureRepository;
        this.apiKeyRepository = apiKeyRepository;
    }

    public TemperatureLog convertAndSave(double value, String unit) {
        String normalizedUnit = normalizeUnit(unit);
        String defaultTargetUnit = determineDefaultTargetUnit(normalizedUnit);
        return convertAndSave(value, normalizedUnit, defaultTargetUnit);
    }

    public TemperatureLog convertAndSave(double value, String unit, String targetUnit) {
        String normalizedUnit = normalizeUnit(unit);
        String normalizedTargetUnit = normalizeUnit(targetUnit);
        double convertedValue = convert(value, normalizedUnit, normalizedTargetUnit);

        TemperatureLog log = new TemperatureLog();
        log.setInputTemperature(value);
        log.setInputUnit(normalizedUnit);
        log.setOutputTemperature(round(convertedValue));
        log.setOutputUnit(normalizedTargetUnit);
        log.setTimestamp(LocalDateTime.now());

        return temperatureRepository.save(log);
    }

    public List<TemperatureLog> getAllLogs() {
        return temperatureRepository.findAll();
    }

    public List<TemperatureLog> getLogsByUnit(String unit) {
        String normalizedUnit = normalizeUnit(unit);
        return temperatureRepository.findByInputUnitIgnoreCase(normalizedUnit);
    }

    public String getSafetyWarning(double value, String unit) {
        String normalizedUnit = normalizeUnit(unit);
        return switch (normalizedUnit) {
            case "Celsius" -> getCelsiusSafetyWarning(value);
            case "Fahrenheit" -> getFahrenheitSafetyWarning(value);
            case "Kelvin" -> getKelvinSafetyWarning(value);
            default -> throw new IllegalArgumentException("Unsupported temperature unit: " + normalizedUnit);
        };
    }

    public void validateApiKey(String requestKey) {
        if (requestKey == null || requestKey.trim().isEmpty()) {
            throw new UnauthorizedException("Required request header X-API-KEY is not present");
        }

        Optional<ApiKey> apiKey = apiKeyRepository.findByKeyValueIgnoreCase(requestKey.trim());
        if (apiKey.isEmpty() || !apiKey.get().isActive()) {
            throw new UnauthorizedException("Invalid or inactive API key");
        }
    }

    private double convert(double value, String sourceUnit, String targetUnit) {
        return switch (sourceUnit) {
            case "Celsius" -> convertFromCelsius(value, targetUnit);
            case "Fahrenheit" -> convertFromFahrenheit(value, targetUnit);
            case "Kelvin" -> convertFromKelvin(value, targetUnit);
            default -> throw new IllegalArgumentException("Unsupported temperature unit: " + sourceUnit);
        };
    }

    private double convertFromCelsius(double value, String targetUnit) {
        return switch (targetUnit) {
            case "Fahrenheit" -> (value * 9.0 / 5.0) + 32.0;
            case "Kelvin" -> value + 273.15;
            case "Celsius" -> value;
            default -> throw new IllegalArgumentException("Unsupported target unit: " + targetUnit);
        };
    }

    private double convertFromFahrenheit(double value, String targetUnit) {
        return switch (targetUnit) {
            case "Celsius" -> (value - 32.0) * 5.0 / 9.0;
            case "Kelvin" -> ((value - 32.0) * 5.0 / 9.0) + 273.15;
            case "Fahrenheit" -> value;
            default -> throw new IllegalArgumentException("Unsupported target unit: " + targetUnit);
        };
    }

    private double convertFromKelvin(double value, String targetUnit) {
        return switch (targetUnit) {
            case "Celsius" -> value - 273.15;
            case "Fahrenheit" -> ((value - 273.15) * 9.0 / 5.0) + 32.0;
            case "Kelvin" -> value;
            default -> throw new IllegalArgumentException("Unsupported target unit: " + targetUnit);
        };
    }

    private String determineDefaultTargetUnit(String unit) {
        return switch (unit) {
            case "Celsius" -> "Fahrenheit";
            case "Fahrenheit" -> "Celsius";
            case "Kelvin" -> "Celsius";
            default -> throw new IllegalArgumentException("Unsupported temperature unit: " + unit);
        };
    }

    private String getCelsiusSafetyWarning(double value) {
        if (value <= 0) {
            return "Safety warning: extremely cold conditions. Risk of frostbite and freezing.";
        }
        if (value >= 35) {
            return "Safety warning: very hot conditions. Risk of heat stress and dehydration.";
        }
        return "Safety warning: temperature is within a generally safe range.";
    }

    private String getFahrenheitSafetyWarning(double value) {
        if (value <= 32) {
            return "Safety warning: freezing or below-freezing conditions. Dress warmly and watch for ice.";
        }
        if (value >= 95) {
            return "Safety warning: high heat conditions. Reduce exertion and stay hydrated.";
        }
        return "Safety warning: temperature is within a generally safe range.";
    }

    private String getKelvinSafetyWarning(double value) {
        if (value <= 273.15) {
            return "Safety warning: freezing or below-freezing conditions. Take cold-weather precautions.";
        }
        if (value >= 308.15) {
            return "Safety warning: high heat conditions. Use heat protection and stay hydrated.";
        }
        return "Safety warning: temperature is within a generally safe range.";
    }

    private String normalizeUnit(String unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Temperature unit cannot be null");
        }

        String trimmedUnit = unit.trim();
        return switch (trimmedUnit.toLowerCase()) {
            case "c", "celsius" -> "Celsius";
            case "f", "fahrenheit" -> "Fahrenheit";
            case "k", "kelvin" -> "Kelvin";
            default -> throw new IllegalArgumentException("Unsupported temperature unit: " + unit);
        };
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
