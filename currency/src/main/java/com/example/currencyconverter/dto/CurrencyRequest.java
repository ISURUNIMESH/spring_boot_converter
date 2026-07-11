package com.example.currencyconverter.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload for converting USD to LKR.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyRequest {

    private double usdAmount;
}
