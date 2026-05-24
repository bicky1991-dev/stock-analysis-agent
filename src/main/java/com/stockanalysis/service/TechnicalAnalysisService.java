package com.stockanalysis.service;

import org.springframework.stereotype.Service;

@Service
public class TechnicalAnalysisService {

    /**
     * Calculate Simple Moving Average (SMA)
     */
    public Double calculateSMA(double[] prices, int period) {
        if (prices == null || prices.length < period) {
            return null;
        }

        double sum = 0;
        int validCount = 0;
        
        for (int i = prices.length - period; i < prices.length; i++) {
            if (prices[i] > 0) {
                sum += prices[i];
                validCount++;
            }
        }

        return validCount == period ? sum / period : null;
    }

    /**
     * Calculate Relative Strength Index (RSI)
     */
    public Double calculateRSI(double[] prices, int period) {
        if (prices == null || prices.length < period + 1) {
            return null;
        }

        double avgGain = 0;
        double avgLoss = 0;

        for (int i = prices.length - period - 1; i < prices.length - 1; i++) {
            double change = prices[i + 1] - prices[i];
            if (change > 0) {
                avgGain += change;
            } else {
                avgLoss += Math.abs(change);
            }
        }

        avgGain /= period;
        avgLoss /= period;

        if (avgLoss == 0) {
            return avgGain > 0 ? 100.0 : 0.0;
        }

        double rs = avgGain / avgLoss;
        return 100.0 - (100.0 / (1.0 + rs));
    }

    /**
     * Calculate MACD
     */
    public Double calculateMACD(double[] prices) {
        if (prices == null || prices.length < 26) {
            return null;
        }

        Double ema12 = calculateEMA(prices, 12);
        Double ema26 = calculateEMA(prices, 26);

        if (ema12 == null || ema26 == null) {
            return null;
        }

        return ema12 - ema26;
    }

    /**
     * Calculate Exponential Moving Average (EMA)
     */
    public Double calculateEMA(double[] prices, int period) {
        if (prices == null || prices.length < period) {
            return null;
        }

        Double sma = calculateSMA(prices, period);
        if (sma == null) {
            return null;
        }

        double multiplier = 2.0 / (period + 1);
        double ema = sma;

        for (int i = prices.length - period; i < prices.length - 1; i++) {
            ema = (prices[i + 1] - ema) * multiplier + ema;
        }

        return ema;
    }

    /**
     * Calculate Bollinger Bands
     */
    public Double[] calculateBollingerBands(double[] prices, int period, double stdDevMultiplier) {
        if (prices == null || prices.length < period) {
            return null;
        }

        Double sma = calculateSMA(prices, period);
        if (sma == null) {
            return null;
        }

        double sumSquares = 0;
        int validCount = 0;
        
        for (int i = prices.length - period; i < prices.length; i++) {
            if (prices[i] > 0) {
                double diff = prices[i] - sma;
                sumSquares += diff * diff;
                validCount++;
            }
        }

        double stdDev = Math.sqrt(sumSquares / validCount);
        Double upperBand = sma + (stdDev * stdDevMultiplier);
        Double lowerBand = sma - (stdDev * stdDevMultiplier);

        return new Double[]{upperBand, sma, lowerBand};
    }

    /**
     * Calculate volatility
     */
    public Double calculateVolatility(double[] prices) {
        if (prices == null || prices.length < 2) {
            return null;
        }

        double[] returns = new double[prices.length - 1];
        for (int i = 0; i < prices.length - 1; i++) {
            if (prices[i] > 0) {
                returns[i] = (prices[i + 1] - prices[i]) / prices[i];
            }
        }

        double mean = 0;
        for (double ret : returns) {
            mean += ret;
        }
        mean /= returns.length;

        double sumSquares = 0;
        for (double ret : returns) {
            sumSquares += Math.pow(ret - mean, 2);
        }

        return Math.sqrt(sumSquares / returns.length) * 100;
    }

    /**
     * Calculate average volume
     */
    public Long calculateAverageVolume(long[] volumes) {
        if (volumes == null || volumes.length == 0) {
            return null;
        }

        long sum = 0;
        int count = 0;
        
        for (long vol : volumes) {
            if (vol > 0) {
                sum += vol;
                count++;
            }
        }

        return count > 0 ? sum / count : null;
    }

    /**
     * Get price range
     */
    public Double[] getPriceRange(double[] prices) {
        if (prices == null || prices.length == 0) {
            return null;
        }

        double high = Double.MIN_VALUE;
        double low = Double.MAX_VALUE;

        for (double price : prices) {
            if (price > 0) {
                high = Math.max(high, price);
                low = Math.min(low, price);
            }
        }

        return high != Double.MIN_VALUE && low != Double.MAX_VALUE ?
                new Double[]{high, low} : null;
    }
}