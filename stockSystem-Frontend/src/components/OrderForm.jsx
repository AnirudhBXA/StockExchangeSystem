import { useMemo, useState } from "react";
import customAxios from "../utils/CustomAxios";

export default function OrderForm({ stock }) {
  const [transactionType, setTransactionType] = useState("BUY");
  const [orderType, setOrderType] = useState("MARKET");
  const [quantity, setQuantity] = useState(1);
  const [limitPrice, setLimitPrice] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const estimatedValue = useMemo(() => {
    const qty = Number(quantity || 0);

    if (orderType === "LIMIT") {
      return qty * Number(limitPrice || 0);
    }

    return qty * Number(stock.lastTradedPrice || 0);
  }, [quantity, limitPrice, orderType, stock.lastTradedPrice]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");
    setError("");

    if (!quantity || Number(quantity) <= 0) {
      setError("Quantity must be greater than 0");
      return;
    }

    if (orderType === "LIMIT" && (!limitPrice || Number(limitPrice) <= 0)) {
      setError("Please enter a valid limit price");
      return;
    }

    const payload = {
      stockSymbol: stock.symbol,
      action: transactionType,
      orderType,
      quantity: Number(quantity),
      price: orderType === "LIMIT" ? Number(limitPrice) : null,
    };

    try {
      setLoading(true);
      await customAxios.post("/orders", payload);
      setMessage(`${transactionType} order placed successfully`);
      setQuantity(1);
      setLimitPrice("");
    } catch (err) {
      setError(err?.response?.data?.message || "Failed to place order");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="trade-card order-card">
      <div className="order-card-header">
        <h2>Place Order</h2>
        <p>Create a market or limit order for the selected stock</p>
      </div>

      <form onSubmit={handleSubmit} className="order-form">
        <div className="section-block">
          <label className="section-label">Transaction</label>
          <div className="segmented-control segmented-control-large">
            <button
              type="button"
              className={`segment-btn large-segment-btn ${
                transactionType === "BUY" ? "selected buy-selected" : ""
              }`}
              onClick={() => setTransactionType("BUY")}
            >
              Buy
            </button>

            <button
              type="button"
              className={`segment-btn large-segment-btn ${
                transactionType === "SELL" ? "selected sell-selected" : ""
              }`}
              onClick={() => setTransactionType("SELL")}
            >
              Sell
            </button>
          </div>
        </div>

        <div className="section-block">
          <label className="section-label">Order Type</label>
          <div className="segmented-control segmented-control-medium">
            <button
              type="button"
              className={`segment-btn medium-segment-btn ${
                orderType === "MARKET" ? "selected neutral-selected" : ""
              }`}
              onClick={() => setOrderType("MARKET")}
            >
              Market
            </button>

            <button
              type="button"
              className={`segment-btn medium-segment-btn ${
                orderType === "LIMIT" ? "selected neutral-selected" : ""
              }`}
              onClick={() => setOrderType("LIMIT")}
            >
              Limit
            </button>
          </div>
        </div>

        <div className="compact-input-row">
          <div className="form-group compact-form-group">
            <label>Quantity</label>
            <input
              className="quantity-input"
              type="number"
              min="1"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              placeholder="Qty"
            />
          </div>

          {orderType === "LIMIT" && (
            <div className="form-group compact-form-group">
              <label>Limit Price</label>
              <input
                className="limit-input"
                type="number"
                min="0"
                step="0.01"
                value={limitPrice}
                onChange={(e) => setLimitPrice(e.target.value)}
                placeholder="Enter price"
              />
            </div>
          )}
        </div>

        <div className="order-summary-card">
          <div className="summary-row">
            <span>Selected Stock</span>
            <strong>{stock.symbol}</strong>
          </div>
          <div className="summary-row">
            <span>Order Type</span>
            <strong>{orderType}</strong>
          </div>
          <div className="summary-row">
            <span>Transaction</span>
            <strong>{transactionType}</strong>
          </div>
          <div className="summary-row summary-row-total">
            <span>Estimated Value</span>
            <strong>₹ {estimatedValue.toFixed(2)}</strong>
          </div>
        </div>

        {message && <p className="success-message">{message}</p>}
        {error && <p className="error-message">{error}</p>}

        <button
          type="submit"
          className={`place-order-btn ${
            transactionType === "BUY" ? "buy-submit" : "sell-submit"
          }`}
          disabled={loading}
        >
          {loading ? "Placing Order..." : `Place ${transactionType} Order`}
        </button>
      </form>
    </div>
  );
}