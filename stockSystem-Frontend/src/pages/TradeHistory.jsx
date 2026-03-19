import React, { useEffect, useState } from "react";
import customAxios from "../utils/CustomAxios";

const TradeHistory = () => {
  const [trades, setTrades] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchTrades = async () => {
      try {
        const token = localStorage.getItem("token"); // JWT if you're using auth

        const response = await customAxios.get("/users/trades");

        setTrades(response.data);
      } catch (err) {
        console.error("Failed to fetch trades:", err);
        setError("Failed to load trade history");
      } finally {
        setLoading(false);
      }
    };

    fetchTrades();
  }, []);

  if (loading) return <p>Loading trade history...</p>;
  if (error) return <p>{error}</p>;

  return (
    <div style={{ padding: "20px" }}>
      <h2>Past Trades</h2>

      {trades.length === 0 ? (
        <p>No past trades found.</p>
      ) : (
        <table border="1" cellPadding="10" cellSpacing="0" style={{ width: "100%", borderCollapse: "collapse" }}>
          <thead>
            <tr>
              <th>Trade ID</th>
              <th>Stock Symbol</th>
              <th>Quantity</th>
              <th>Price</th>
              <th>Total</th>
              <th>Traded At</th>
              <th>Buy Order ID</th>
              <th>Sell Order ID</th>
            </tr>
          </thead>
          <tbody>
            {trades.map((trade) => (
              <tr key={trade.tradeId}>
                <td>{trade.tradeId}</td>
                <td>{trade.stockSymbol}</td>
                <td>{trade.quantity}</td>
                <td>{trade.price}</td>
                <td>{(trade.quantity * trade.price).toFixed(2)}</td>
                <td>{new Date(trade.tradedAt).toLocaleString()}</td>
                <td>{trade.buyOrderId}</td>
                <td>{trade.sellOrderId}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
};

export default TradeHistory;