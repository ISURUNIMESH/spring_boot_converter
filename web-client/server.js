const express = require("express");
const path = require("path");

const app = express();
const PORT = process.env.PORT || 3000;
const API_KEY = process.env.API_KEY || process.env.APP_DEFAULT_API_KEY || "SUPER-SECRET-DEV-KEY-123";
const BACKEND_URL = process.env.BACKEND_URL || "http://localhost:8081";
const API_BASE = process.env.API_BASE || "http://localhost:8081";

const ratesToUSD = {
  USD: 1,
  EUR: 1.08,
  GBP: 1.27,
  JPY: 0.00635,
  INR: 0.012,
  LKR: 0.00321,
  AUD: 0.65,
  CAD: 0.74
};

function convertValue(amount, fromCurrency = "USD", toCurrency = "LKR") {
  const numberAmount = Number(amount);
  if (!Number.isFinite(numberAmount) || numberAmount <= 0) {
    throw new Error("Please enter a valid amount.");
  }

  const fromRate = ratesToUSD[fromCurrency];
  const toRate = ratesToUSD[toCurrency];

  if (!fromRate || !toRate) {
    throw new Error("Unsupported currency pair.");
  }

  return {
    convertedAmount: numberAmount * (fromRate / toRate),
    exchangeRate: fromRate / toRate,
    currencyFrom: fromCurrency,
    currencyTo: toCurrency
  };
}

app.use(express.static(__dirname));
app.use(express.json());

app.get("/api/config", (req, res) => {
  res.json({ apiBase: API_BASE });
});

app.post("/api/convert", async (req, res) => {
  const { amount, fromCurrency = "USD", toCurrency = "LKR" } = req.query;

  try {
    const response = await fetch(
      `${BACKEND_URL}/api/currency/convert?usdAmount=${amount}&fromCurrency=${fromCurrency}`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "X-API-KEY": API_KEY
        }
      }
    );

    if (!response.ok) {
      throw new Error("Remote service unavailable.");
    }

    const data = await response.json();
    const conversion = convertValue(amount, fromCurrency, toCurrency);

    res.json({
      ...data,
      convertedAmount: data.convertedAmount ?? conversion.convertedAmount,
      exchangeRate: data.exchangeRate ?? conversion.exchangeRate,
      currencyFrom: fromCurrency,
      currencyTo: toCurrency
    });
  } catch (err) {
    try {
      const fallback = convertValue(amount, fromCurrency, toCurrency);
      res.json(fallback);
    } catch (fallbackErr) {
      res.status(500).json({ error: fallbackErr.message || err.message });
    }
  }
});

async function proxyRateStatus(req, res) {
  const { usdAmount } = req.query;

  try {
    const response = await fetch(`${BACKEND_URL}/api/currency/rate-status?usdAmount=${usdAmount}`, {
      headers: { "X-API-KEY": API_KEY }
    });

    const body = await response.text();
    res.status(response.status).send(body);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
}

app.get("/api/rate-status", proxyRateStatus);
app.get("/api/currency/rate-status", proxyRateStatus);

async function proxyHistoryFilter(req, res) {
  const { currency } = req.query;

  try {
    const response = await fetch(`${BACKEND_URL}/api/currency/history/filter?currency=${currency}`, {
      headers: { "X-API-KEY": API_KEY }
    });

    const data = await response.json();
    res.status(response.status).json(data);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
}

app.get("/api/history/filter", proxyHistoryFilter);
app.get("/api/currency/history/filter", proxyHistoryFilter);

app.get("/", (req, res) => {
  res.sendFile(path.join(__dirname, "index.html"));
});

app.listen(PORT, () => {
  console.log(`Converter UI running at http://localhost:${PORT}`);
  console.log(`Backend proxy target: ${BACKEND_URL}`);
});
