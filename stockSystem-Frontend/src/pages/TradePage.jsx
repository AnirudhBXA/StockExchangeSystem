// src/pages/TradePage.jsx
import { useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useStocks } from "../context/StockContext";
import StockDetailsPanel from "../components/StockDetailsPanel";
import OrderForm from "../components/OrderForm";
import "./TradePage.css";

export default function TradePage() {
  const { stocks, selectedSymbol, setSelectedSymbol } = useStocks();
  const [searchTerm, setSearchTerm] = useState("");
  const navigate = useNavigate();

  const sortedStocks = useMemo(() => {
    return [...stocks].sort((a, b) => a.symbol.localeCompare(b.symbol));
  }, [stocks]);

  const filteredStocks = useMemo(() => {
    const search = searchTerm.trim().toLowerCase();

    if (!search) return sortedStocks;

    return sortedStocks.filter(
      (stock) =>
        stock.symbol.toLowerCase().includes(search) ||
        stock.companyName.toLowerCase().includes(search)
    );
  }, [sortedStocks, searchTerm]);

  const selectedStock = stocks.find((stock) => stock.symbol === selectedSymbol);

  const handleStockChange = (e) => {
    setSelectedSymbol(e.target.value);
  };

  return (
    <div className="trade-page">
      <div className="trade-page-content">
        <div className="trade-page-topbar">
          <h1>Trade Stock</h1>
          <button className="back-btn" onClick={() => navigate("/")}>
            Back to Market
          </button>
        </div>

        <div className="trade-selector-card">
          <h2>Select Stock</h2>

          <div className="trade-selector-controls">
            <div className="form-group">
              <label>Search Stock</label>
              <input
                type="text"
                placeholder="Search by symbol or company name"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>

            <div className="form-group">
              <label>Choose Stock</label>
              <select
                value={selectedSymbol || ""}
                onChange={handleStockChange}
                className="stock-select"
              >
                <option value="" disabled>
                  Select a stock
                </option>
                {filteredStocks.map((stock) => (
                  <option key={stock.symbol} value={stock.symbol}>
                    {stock.symbol} - {stock.companyName}
                  </option>
                ))}
              </select>
            </div>
          </div>
        </div>

        {!selectedStock ? (
          <div className="trade-empty-state">
            <p>Select a stock to view live details and place an order.</p>
          </div>
        ) : (
          <div className="trade-layout">
            <StockDetailsPanel stock={selectedStock} />
            <OrderForm stock={selectedStock} />
          </div>
        )}
      </div>
    </div>
  );
}