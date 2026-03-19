import { useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import heroImg from './assets/hero.png'
import './App.css'
import Login from './pages/LoginPage'
import Dashboard from './pages/Dashboard'
import { BrowserRouter, Routes, Route } from "react-router-dom";
import TradePage from './pages/TradePage'
import { StockProvider } from './context/StockContext'
import TradeHistory from './pages/TradeHistory'

function App() {
  const [count, setCount] = useState(0)

  return (
    <BrowserRouter>
    <StockProvider>
      <Routes>
        <Route path="/" element={<Login />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/trade" element={<TradePage />} />
        <Route path="/trade-history" element={<TradeHistory />} />
      </Routes>

      {/* <TradePage></TradePage> */}
      </StockProvider>
    </BrowserRouter>
  )
}

export default App
