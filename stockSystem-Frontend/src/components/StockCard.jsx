// src/components/StockCard.jsx
export default function StockCard({ stock, onClick }) {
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
      <div className="stock-card clickable-card" onClick={onClick}>
        <div className="stock-card-header">
          <div>
            <h3>{stock.symbol}</h3>
            <p>{stock.companyName}</p>
          </div>
  
          <div className="stock-price-block">
            <h2>₹ {lastTradedPrice.toFixed(2)}</h2>
            <p className={isPositive ? "positive" : "negative"}>
              {isPositive ? "+" : ""}
              {priceChange.toFixed(2)} ({isPositive ? "+" : ""}
              {priceChangePercent}%)
            </p>
          </div>
        </div>
  
        <div className="stock-card-body">
          <div>
            <span>Previous Close</span>
            <strong>₹ {previousClosePrice.toFixed(2)}</strong>
          </div>
  
          <div>
            <span>Day High</span>
            <strong>₹ {dayHigh.toFixed(2)}</strong>
          </div>
  
          <div>
            <span>Day Low</span>
            <strong>₹ {dayLow.toFixed(2)}</strong>
          </div>
  
          <div>
            <span>Volume</span>
            <strong>{totalVolume.toLocaleString()}</strong>
          </div>
        </div>
      </div>
    );
  }