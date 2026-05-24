package com.stockanalysis.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockData {
    private String symbol;
    private Double currentPrice;
    private Double priceChangePercent;
    private Double fiftyTwoWeekHigh;
    private Double fiftyTwoWeekLow;
    private Long volume;
    private Long avgVolume;
    private Double ma20;
    private Double ma50;
    private Double ma200;
    private Double rsi;
    private Double macd;
    private Double upperBand;
    private Double lowerBand;
    private String signal;
    private Double signalStrength;
    private String riskLevel;
    private Double volatility;
    private String recommendation;
    private Double peRatio;
    private Double dividend;
}