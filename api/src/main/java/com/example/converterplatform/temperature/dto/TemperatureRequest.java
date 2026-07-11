package com.example.converterplatform.temperature.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TemperatureRequest {
    private double value;
    private String unit;
}
