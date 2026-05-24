package com.stockanalysis.controller;

import com.stockanalysis.model.PortfolioAnalysisRequest;
import com.stockanalysis.model.PortfolioAnalysisResponse;
import com.stockanalysis.model.StockData;
import com.stockanalysis.service.StockAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockAnalysisController {

    @Autowired
    private StockAnalysisService stockAnalysisService;

    /**
     * Analyze a single stock
     */
    @GetMapping("/analyze/{symbol}")
    public ResponseEntity<?> analyzeStock(@PathVariable String symbol) {
        try {
            log.info("Analyzing stock: {}", symbol);
            StockData analysis = stockAnalysisService.analyzeStock(symbol.toUpperCase());
            return ResponseEntity.ok(analysis);
        } catch (Exception e) {
            log.error("Error analyzing stock", e);
            return ResponseEntity.badRequest().body(
                    createErrorResponse("Error analyzing stock: " + e.getMessage())
            );
        }
    }

    /**
     * Analyze portfolio
     */
    @PostMapping("/portfolio/analyze")
    public ResponseEntity<?> analyzePortfolio(@RequestBody PortfolioAnalysisRequest request) {
        try {
            log.info("Analyzing portfolio with {} stocks", request.getStocks().size());
            PortfolioAnalysisResponse response = stockAnalysisService.analyzePortfolio(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error analyzing portfolio", e);
            return ResponseEntity.badRequest().body(
                    createErrorResponse("Error analyzing portfolio: " + e.getMessage())
            );
        }
    }

    /**
     * Compare multiple stocks
     */
    @GetMapping("/compare")
    public ResponseEntity<?> compareStocks(@RequestParam String symbols) {
        try {
            log.info("Comparing stocks: {}", symbols);
            String[] symbolArray = symbols.split(",");
            Map<String, Object> comparisons = new HashMap<>();
            
            for (String symbol : symbolArray) {
                StockData analysis = stockAnalysisService.analyzeStock(symbol.trim().toUpperCase());
                comparisons.put(symbol.trim(), analysis);
            }
            
            return ResponseEntity.ok(comparisons);
        } catch (Exception e) {
            log.error("Error comparing stocks", e);
            return ResponseEntity.badRequest().body(
                    createErrorResponse("Error comparing stocks: " + e.getMessage())
            );
        }
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok("Stock Analysis API is running");
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", message);
        error.put("timestamp", System.currentTimeMillis());
        return error;
    }
}
