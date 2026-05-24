package com.stockanalysis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PortfolioAnalysisRequest {
    private List<StockPosition> stocks;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StockPosition {
        private String symbol;
        private Integer quantity;
        private Double buyPrice;
    }
}