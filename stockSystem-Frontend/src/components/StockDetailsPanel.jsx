// src/components/StockDetailsPanel.jsx
export default function StockDetailsPanel({ stock }) {
    const lastTradedPrice = Number(stock.lastTradedPrice ?? 0);
    const previousClosePrice = Number(stock.previousClosePrice ?? 0);
    const dayHigh = Number(stock.dayHigh ?? 0);
    const dayLow = Number(stock.dayLow ?? 0);
    const totalVolume = Number(stock.totalVolume ?? 0);
  
    const priceChange = lastTradedPrice - previousClosePrice;
    const priceChangePercent =
      previousClosePrice > 0
        ? ((priceChange / previousClosePrice) * 100).toFixed(2)
        : "0.00";
  
    const isPositive = priceChange >= 0;
  
    return (
      <div className="trade-card stock-details-card">
        <div className="stock-hero">
          <div className="stock-hero-left">
            <div className="stock-symbol-badge">{stock.symbol}</div>
            <div>
              <h2>{stock.companyName}</h2>
              <p className="stock-subtitle">Live market price and trading stats</p>
            </div>
          </div>
  
          <div className="stock-hero-right">
            <h3>₹ {lastTradedPrice.toFixed(2)}</h3>
            <span className={isPositive ? "price-chip positive-chip" : "price-chip negative-chip"}>
              {isPositive ? "+" : ""}
              {priceChange.toFixed(2)} ({isPositive ? "+" : ""}
              {priceChangePercent}%)
            </span>
          </div>
        </div>
  
        <div className="stock-stats-grid">
          <div className="stat-box">
            <span>Previous Close</span>
            <strong>₹ {previousClosePrice.toFixed(2)}</strong>
          </div>
  
          <div className="stat-box">
            <span>Day High</span>
            <strong>₹ {dayHigh.toFixed(2)}</strong>
          </div>
  
          <div className="stat-box">
            <span>Day Low</span>
            <strong>₹ {dayLow.toFixed(2)}</strong>
          </div>
  
          <div className="stat-box">
            <span>Volume</span>
            <strong>{totalVolume.toLocaleString()}</strong>
          </div>
        </div>
      </div>
    );
  }