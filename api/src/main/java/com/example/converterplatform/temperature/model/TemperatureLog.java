package com.example.converterplatform.temperature.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "conversions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TemperatureLog {

    @Id
    private String id;

    private double inputTemperature;
    private String inputUnit;
    private double outputTemperature;
    private String outputUnit;
    private LocalDateTime timestamp;
}
