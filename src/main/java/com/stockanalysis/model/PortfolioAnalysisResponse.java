package com.stockanalysis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PortfolioAnalysisResponse {
    private Double totalValue;
    private Integer numberOfStocks;
    private String overallSignal;
    private String portfolioRisk;
    private String recommendation;
    private List<StockPositionDetail> stockDetails;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StockPositionDetail {
        private String symbol;
        private Double value;
        private Double percentage;
        private String signal;
    }
}