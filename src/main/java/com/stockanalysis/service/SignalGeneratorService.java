package com.stockanalysis.service;

import com.stockanalysis.model.StockData;
import org.springframework.stereotype.Service;

@Service
public class SignalGeneratorService {

    /**
     * Generate buy/sell signal
     */
    public String generateSignal(StockData analysis) {
        int bullishSignals = 0;
        int bearishSignals = 0;

        // MA Analysis
        if (analysis.getCurrentPrice() != null && analysis.getMa20() != null) {
            if (analysis.getCurrentPrice() > analysis.getMa20()) {
                bullishSignals++;
            } else {
                bearishSignals++;
            }
        }

        if (analysis.getMa20() != null && analysis.getMa50() != null) {
            if (analysis.getMa20() > analysis.getMa50()) {
                bullishSignals++;
            } else {
                bearishSignals++;
            }
        }

        if (analysis.getMa50() != null && analysis.getMa200() != null) {
            if (analysis.getMa50() > analysis.getMa200()) {
                bullishSignals++;
            } else {
                bearishSignals++;
            }
        }

        // RSI Analysis
        if (analysis.getRsi() != null) {
            if (analysis.getRsi() < 30) {
                bullishSignals++;
            } else if (analysis.getRsi() > 70) {
                bearishSignals++;
            } else if (analysis.getRsi() < 50) {
                bearishSignals++;
            } else {
                bullishSignals++;
            }
        }

        // Bollinger Bands
        if (analysis.getCurrentPrice() != null && analysis.getLowerBand() != null && analysis.getUpperBand() != null) {
            if (analysis.getCurrentPrice() < analysis.getLowerBand()) {
                bullishSignals++;
            } else if (analysis.getCurrentPrice() > analysis.getUpperBand()) {
                bearishSignals++;
            }
        }

        // MACD Analysis
        if (analysis.getMacd() != null) {
            if (analysis.getMacd() > 0) {
                bullishSignals++;
            } else {
                bearishSignals++;
            }
        }

        // Price Trend
        if (analysis.getCurrentPrice() != null && 
            analysis.getFiftyTwoWeekLow() != null && 
            analysis.getFiftyTwoWeekHigh() != null) {
            
            double priceRange = analysis.getFiftyTwoWeekHigh() - analysis.getFiftyTwoWeekLow();
            double pricePosition = analysis.getCurrentPrice() - analysis.getFiftyTwoWeekLow();
            double percentPosition = pricePosition / priceRange;

            if (percentPosition > 0.7) {
                bearishSignals++;
            } else if (percentPosition < 0.3) {
                bullishSignals++;
            }
        }

        // Determine signal
        int totalSignals = bullishSignals + bearishSignals;
        if (totalSignals == 0) {
            return "HOLD";
        }

        if (bullishSignals > bearishSignals * 1.5) {
            return "STRONG BUY";
        } else if (bullishSignals > bearishSignals) {
            return "BUY";
        } else if (bearishSignals > bullishSignals * 1.5) {
            return "STRONG SELL";
        } else if (bearishSignals > bullishSignals) {
            return "SELL";
        } else {
            return "HOLD";
        }
    }

    /**
     * Calculate signal strength
     */
    public Double calculateSignalStrength(String signal, int bullishCount, int bearishCount) {
        int totalSignals = bullishCount + bearishCount;
        if (totalSignals == 0) {
            return 50.0;
        }

        if (signal.contains("BUY")) {
            return (bullishCount * 100.0) / totalSignals;
        } else if (signal.contains("SELL")) {
            return (bearishCount * 100.0) / totalSignals;
        } else {
            return 50.0;
        }
    }

    /**
     * Assess risk level
     */
    public String assessRiskLevel(Double volatility) {
        if (volatility == null) {
            return "MEDIUM";
        }

        if (volatility < 1.5) {
            return "LOW";
        } else if (volatility < 3.0) {
            return "MEDIUM";
        } else if (volatility < 5.0) {
            return "HIGH";
        } else {
            return "VERY_HIGH";
        }
    }

    /**
     * Generate recommendation
     */
    public String generateRecommendation(StockData analysis) {
        String signal = analysis.getSignal();
        Double rsi = analysis.getRsi();
        String risk = analysis.getRiskLevel();

        StringBuilder recommendation = new StringBuilder();

        switch (signal) {
            case "STRONG BUY":
                recommendation.append("Strong buying opportunity detected. Multiple indicators are bullish. ");
                break;
            case "BUY":
                recommendation.append("Buying opportunity. Most indicators suggest upward momentum. ");
                break;
            case "HOLD":
                recommendation.append("Mixed signals. Consider holding your position or waiting for clearer direction. ");
                break;
            case "SELL":
                recommendation.append("Selling pressure visible. Consider exiting or reducing position. ");
                break;
            case "STRONG SELL":
                recommendation.append("Strong selling signals. Multiple indicators suggest downward movement. ");
                break;
        }

        if (rsi != null) {
            if (rsi < 30) {
                recommendation.append("RSI indicates oversold conditions. ");
            } else if (rsi > 70) {
                recommendation.append("RSI indicates overbought conditions. ");
            }
        }

        recommendation.append("Risk Level: ").append(risk).append(". ");
        recommendation.append("\n\n⚠️ This is for educational purposes only. Always do your own research.");

        return recommendation.toString();
    }
}
