import { createContext, useContext, useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

const StockContext = createContext();

export function StockProvider({ children }) {
  const [stocks, setStocks] = useState([]);
  const [selectedSymbol, setSelectedSymbol] = useState(null);
  const [isConnected, setIsConnected] = useState(false);

  useEffect(() => {

    // console.log("we are calling the connection")
    const socket = new SockJS("http://localhost:8080/ws");

    const client = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      onConnect: () => {
        console.log("Connected to WebSocket");
        setIsConnected(true);

        client.subscribe("/topic/stocks", (message) => {
          const data = JSON.parse(message.body);

          if (Array.isArray(data)) {
            setStocks(data);
            // console.log("received stocks : ",stocks)
          } else {
            setStocks((prev) => {
              const index = prev.findIndex((stock) => stock.symbol === data.symbol);

              if (index === -1) {
                return [...prev, data];
              }

              const updated = [...prev];
              updated[index] = data;
              return updated;
            });
          }
        });
      },
      onWebSocketClose: () => {
        setIsConnected(false);
      },
      onStompError: (frame) => {
        console.error("Broker error:", frame);
      },
    });

    client.activate();

    return () => {
      client.deactivate();
    };
  }, []);

  return (
    <StockContext.Provider
      value={{
        stocks,
        selectedSymbol,
        setSelectedSymbol,
        isConnected,
      }}
    >
      {children}
    </StockContext.Provider>
  );
}

export function useStocks() {
  return useContext(StockContext);
}