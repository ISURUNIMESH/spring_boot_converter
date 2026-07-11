package com.example.converterplatform.currency.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "currency_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyLog {

    @Id
    private String id;

    private double usdAmount;
    private double exchangeRate;
    private double lkrAmount;
    private String currencyFrom;
    private String currencyTo;
    private LocalDateTime conversionDate;
}
