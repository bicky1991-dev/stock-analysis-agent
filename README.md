# Stock Analysis Agent - Spring Boot Edition

A free, open-source AI-powered stock analysis agent built with Spring Boot 2.6.4 and Java 11. This agent analyzes stock data, performs technical analysis, and provides intelligent investment insights using freely available APIs.

## Features

✅ **Real-time Stock Data** - Fetch current and historical stock prices using free APIs
✅ **Technical Analysis** - Calculate moving averages, RSI, MACD, Bollinger Bands
✅ **Fundamental Analysis** - Analyze price-to-earnings ratios and growth metrics
✅ **AI-Powered Insights** - Generate buy/sell signals based on analysis
✅ **Portfolio Tracking** - Monitor multiple stocks simultaneously
✅ **REST APIs** - Query stock data via HTTP endpoints
✅ **Risk Assessment** - Evaluate volatility and risk levels
✅ **Completely Free** - Uses open-source APIs and no paid services

## Tech Stack

- **Framework**: Spring Boot 2.6.4
- **Language**: Java 11
- **Build**: Maven
- **Database**: H2 (dev) / MySQL (production)
- **APIs**: Yahoo Finance (free, no API key required)
- **JSON**: GSON
- **HTTP Client**: Apache HttpClient
- **Logging**: SLF4J + Logback

## Installation

### Prerequisites
- Java 11+
- Maven 3.6+

### Setup

```bash
# Clone the repository
git clone https://github.com/bicky1991-dev/stock-analysis-agent.git
cd stock-analysis-agent

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start at `http://localhost:8080`

## API Endpoints

### Analyze Single Stock
```
GET /api/stocks/analyze/{symbol}
Example: http://localhost:8080/api/stocks/analyze/AAPL
```

### Portfolio Analysis
```
POST /api/stocks/portfolio/analyze
Body: {"stocks": [{"symbol": "AAPL", "quantity": 10}]}
```

### Compare Stocks
```
GET /api/stocks/compare?symbols=AAPL,MSFT,GOOGL
```

### Health Check
```
GET /api/stocks/health
```

## Analysis Indicators

### Technical Analysis
- **Simple Moving Averages (SMA)** - 20, 50, 200-day
- **Relative Strength Index (RSI)** - Momentum indicator
- **MACD** - Trend-following momentum indicator
- **Bollinger Bands** - Volatility and support/resistance
- **Volume Analysis** - Trading volume trends

### AI Signals
- **BUY** - Technical indicators strongly suggest buying
- **SELL** - Technical indicators suggest selling
- **HOLD** - Indicators are neutral or conflicting
- **STRONG BUY** - Multiple bullish signals confirmed
- **STRONG SELL** - Multiple bearish signals confirmed

## Limitations & Disclaimers

⚠️ **IMPORTANT**: This tool is for educational purposes only.

- This is NOT financial advice
- Past performance does not guarantee future results
- Always do your own research before investing
- Consult with a financial advisor for investment decisions

## License

MIT License - See LICENSE file for details

---

**Happy Trading! 📈**