// src/pages/Dashboard.jsx
import { useNavigate } from "react-router-dom";
import { useStocks } from "../context/StockContext";
import StockCard from "../components/StockCard";
import "./Dashboard.css";

export default function Dashboard() {
  const { stocks, setSelectedSymbol, isConnected } = useStocks();
  const navigate = useNavigate();

  const handleStockClick = (symbol) => {
    setSelectedSymbol(symbol);
    navigate("/trade");
  };

  const sortedStocks = [...stocks].sort((a, b) =>
    a.symbol.localeCompare(b.symbol)
  );

  return (
    <div className="dashboard-container">
      <div className="dashboard-content">
        <div className="dashboard-header">
          <h1>Live Market</h1>
          <p className={isConnected ? "status-connected" : "status-disconnected"}>
            {isConnected ? "Live updates connected" : "Connecting to live market..."}
          </p>
        </div>

        {sortedStocks.length === 0 ? (
          <div className="empty-state">Waiting for live stock data...</div>
        ) : (
          <div className="stocks-grid">
            {sortedStocks.map((stock) => (
              <StockCard
                key={stock.symbol}
                stock={stock}
                onClick={() => handleStockClick(stock.symbol)}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}