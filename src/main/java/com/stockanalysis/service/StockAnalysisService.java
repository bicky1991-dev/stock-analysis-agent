package com.stockanalysis.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stockanalysis.model.PortfolioAnalysisRequest;
import com.stockanalysis.model.PortfolioAnalysisResponse;
import com.stockanalysis.model.StockData;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class StockAnalysisService {

    @Autowired
    private TechnicalAnalysisService technicalAnalysisService;

    @Autowired
    private SignalGeneratorService signalGeneratorService;

    private static final String QUOTE_URL = "https://query1.finance.yahoo.com/v7/finance/quote";
    private static final String CHART_URL = "https://query1.finance.yahoo.com/v10/finance/chart";

    /**
     * Analyze a single stock
     */
    public StockData analyzeStock(String symbol) throws Exception {
        log.info("Analyzing stock: {}", symbol);
        StockData analysis = new StockData();
        analysis.setSymbol(symbol);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // Fetch quote data
            JsonObject quote = fetchQuote(httpClient, symbol);
            if (quote == null) {
                throw new Exception("Unable to fetch data for symbol: " + symbol);
            }

            // Set basic info
            analysis.setCurrentPrice(getDoubleValue(quote, "regularMarketPrice"));
            analysis.setPriceChangePercent(getDoubleValue(quote, "regularMarketChangePercent"));
            analysis.setFiftyTwoWeekHigh(getDoubleValue(quote, "fiftyTwoWeekHigh"));
            analysis.setFiftyTwoWeekLow(getDoubleValue(quote, "fiftyTwoWeekLow"));
            analysis.setVolume(getLongValue(quote, "regularMarketVolume"));
            analysis.setAvgVolume(getLongValue(quote, "averageVolume"));
            analysis.setPeRatio(getDoubleValue(quote, "trailingPE"));
            analysis.setDividend(getDoubleValue(quote, "trailingAnnualDividendYield"));

            // Fetch historical data
            JsonObject chartData = fetchHistoricalData(httpClient, symbol);
            if (chartData != null) {
                double[] prices = extractPrices(chartData);
                long[] volumes = extractVolumes(chartData);

                if (prices != null && prices.length > 0) {
                    analysis.setMa20(technicalAnalysisService.calculateSMA(prices, 20));
                    analysis.setMa50(technicalAnalysisService.calculateSMA(prices, 50));
                    analysis.setMa200(technicalAnalysisService.calculateSMA(prices, 200));
                    analysis.setRsi(technicalAnalysisService.calculateRSI(prices, 14));
                    analysis.setMacd(technicalAnalysisService.calculateMACD(prices));
                    analysis.setVolatility(technicalAnalysisService.calculateVolatility(prices));

                    Double[] bollingerBands = technicalAnalysisService.calculateBollingerBands(prices, 20, 2.0);
                    if (bollingerBands != null) {
                        analysis.setUpperBand(bollingerBands[0]);
                        analysis.setLowerBand(bollingerBands[2]);
                    }
                }

                if (volumes != null && volumes.length > 0) {
                    analysis.setAvgVolume(technicalAnalysisService.calculateAverageVolume(volumes));
                }
            }

            // Generate signals
            String signal = signalGeneratorService.generateSignal(analysis);
            analysis.setSignal(signal);
            analysis.setSignalStrength(signalGeneratorService.calculateSignalStrength(signal, 5, 5));
            analysis.setRiskLevel(signalGeneratorService.assessRiskLevel(analysis.getVolatility()));
            analysis.setRecommendation(signalGeneratorService.generateRecommendation(analysis));

            log.info("Analysis complete for {}: {}", symbol, signal);
            return analysis;
        }
    }

    /**
     * Analyze portfolio
     */
    public PortfolioAnalysisResponse analyzePortfolio(PortfolioAnalysisRequest request) throws Exception {
        log.info("Analyzing portfolio with {} stocks", request.getStocks().size());

        List<StockData> analyses = new ArrayList<>();
        double totalValue = 0;
        int buySignals = 0;
        int sellSignals = 0;
        List<PortfolioAnalysisResponse.StockPositionDetail> stockDetails = new ArrayList<>();

        for (PortfolioAnalysisRequest.StockPosition position : request.getStocks()) {
            try {
                StockData analysis = analyzeStock(position.getSymbol());
                analyses.add(analysis);

                double positionValue = analysis.getCurrentPrice() * position.getQuantity();
                totalValue += positionValue;

                String signal = analysis.getSignal();
                if (signal.contains("BUY")) {
                    buySignals += 2;
                } else if (signal.contains("SELL")) {
                    sellSignals += 2;
                }
            } catch (Exception e) {
                log.error("Error analyzing stock {}", position.getSymbol(), e);
            }
        }

        // Calculate details
        for (int i = 0; i < analyses.size(); i++) {
            StockData analysis = analyses.get(i);
            double positionValue = analysis.getCurrentPrice() * request.getStocks().get(i).getQuantity();
            double percentage = (positionValue / totalValue) * 100;

            stockDetails.add(new PortfolioAnalysisResponse.StockPositionDetail(
                    analysis.getSymbol(),
                    positionValue,
                    percentage,
                    analysis.getSignal()
            ));
        }

        String overallSignal = "HOLD";
        if (buySignals > sellSignals && buySignals > 0) {
            overallSignal = buySignals > sellSignals * 1.5 ? "STRONG BUY" : "BUY";
        } else if (sellSignals > buySignals && sellSignals > 0) {
            overallSignal = sellSignals > buySignals * 1.5 ? "STRONG SELL" : "SELL";
        }

        double avgVolatility = analyses.stream()
                .mapToDouble(a -> a.getVolatility() != null ? a.getVolatility() : 0)
                .average()
                .orElse(2.0);

        String portfolioRisk = signalGeneratorService.assessRiskLevel(avgVolatility);

        PortfolioAnalysisResponse response = new PortfolioAnalysisResponse();
        response.setTotalValue(totalValue);
        response.setNumberOfStocks(request.getStocks().size());
        response.setOverallSignal(overallSignal);
        response.setPortfolioRisk(portfolioRisk);
        response.setStockDetails(stockDetails);
        response.setRecommendation("Portfolio shows " + overallSignal + " signals. Risk Level: " + portfolioRisk);

        return response;
    }

    // Helper methods
    private JsonObject fetchQuote(CloseableHttpClient httpClient, String symbol) throws Exception {
        String url = QUOTE_URL + "?symbols=" + symbol +
                "&fields=symbol,regularMarketPrice,regularMarketChange,regularMarketChangePercent," +
                "fiftyTwoWeekHigh,fiftyTwoWeekLow,regularMarketVolume,averageVolume," +
                "marketCap,trailingPE,trailingAnnualDividendYield";

        HttpGet httpGet = new HttpGet(url);
        httpGet.setHeader("User-Agent", "Mozilla/5.0");

        try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
            if (response.getStatusLine().getStatusCode() == 200) {
                String jsonString = EntityUtils.toString(response.getEntity());
                JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();
                
                if (jsonObject.has("quoteResponse")) {
                    JsonArray results = jsonObject.getAsJsonObject("quoteResponse").getAsJsonArray("result");
                    if (results.size() > 0) {
                        return results.get(0).getAsJsonObject();
                    }
                }
            }
        }
        return null;
    }

    private JsonObject fetchHistoricalData(CloseableHttpClient httpClient, String symbol) throws Exception {
        String url = CHART_URL + "/" + symbol + "?interval=1d&range=1y";
        HttpGet httpGet = new HttpGet(url);
        httpGet.setHeader("User-Agent", "Mozilla/5.0");

        try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
            if (response.getStatusLine().getStatusCode() == 200) {
                String jsonString = EntityUtils.toString(response.getEntity());
                return JsonParser.parseString(jsonString).getAsJsonObject();
            }
        }
        return null;
    }

    private double[] extractPrices(JsonObject chartData) {
        try {
            JsonArray results = chartData.getAsJsonObject("chart").getAsJsonArray("result");
            JsonObject result = results.get(0).getAsJsonObject();
            JsonArray quotes = result.getAsJsonObject("indicators")
                    .getAsJsonArray("quote").get(0).getAsJsonObject()
                    .getAsJsonArray("close");

            double[] prices = new double[quotes.size()];
            for (int i = 0; i < quotes.size(); i++) {
                if (!quotes.get(i).isJsonNull()) {
                    prices[i] = quotes.get(i).getAsDouble();
                }
            }
            return prices;
        } catch (Exception e) {
            log.error("Error extracting prices", e);
        }
        return null;
    }

    private long[] extractVolumes(JsonObject chartData) {
        try {
            JsonArray results = chartData.getAsJsonObject("chart").getAsJsonArray("result");
            JsonObject result = results.get(0).getAsJsonObject();
            JsonArray volumes = result.getAsJsonObject("indicators")
                    .getAsJsonArray("quote").get(0).getAsJsonObject()
                    .getAsJsonArray("volume");

            long[] volumeData = new long[volumes.size()];
            for (int i = 0; i < volumes.size(); i++) {
                if (!volumes.get(i).isJsonNull()) {
                    volumeData[i] = volumes.get(i).getAsLong();
                }
            }
            return volumeData;
        } catch (Exception e) {
            log.error("Error extracting volumes", e);
        }
        return null;
    }

    private Double getDoubleValue(JsonObject obj, String key) {
        try {
            return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsDouble() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private Long getLongValue(JsonObject obj, String key) {
        try {
            return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsLong() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
