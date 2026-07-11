# Converter Platform

Unified currency and temperature converter platform built with Spring Boot, MongoDB, and a single web UI.

| Component | Path | Description |
|-----------|------|-------------|
| API | `api/` | Spring Boot backend (currency + temperature) |
| Web UI | `web-client/` | Unified Express UI with API proxy |
| Orchestration | `docker-compose.yml` | MongoDB ×2, backend, web-client |

## Prerequisites

- **Docker** (recommended) — Docker Compose v2+
- **Local development** (optional):
  - Java 21
  - Maven 3.9+
  - Node.js 22+
  - Two MongoDB instances (or use Docker for DB only)

## Quick Start (Docker)

1. Copy the environment template and fill in Google OAuth credentials:

   ```bash
   cp .env.example .env
   ```

2. Edit `.env` — set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` (see [Google OAuth setup](#google-oauth-setup) below). Do not commit `.env`.

3. Start all services from the repo root:

   ```bash
   docker compose up -d
   ```

4. Open the UI: [http://localhost:3000](http://localhost:3000)

5. Stop services:

   ```bash
   docker compose down
   ```

## Local Development

Run MongoDB via Docker, then start the API and web client locally.

### 1. Environment

```bash
cp .env.example .env
```

Use the default MongoDB URIs in `.env.example` (`localhost:27017` and `localhost:27018`).

### 2. MongoDB only (Docker)

```bash
docker compose up -d mongodb-temp mongodb-currency
```

### 3. Backend

```bash
cd api
mvn spring-boot:run
```

The API reads variables from `.env` when exported, or set them in your shell / IDE. Spring Boot maps them via `application.properties`.

### 4. Web client

```bash
cd web-client
npm install
npm start
```

Set `API_KEY` (or `APP_DEFAULT_API_KEY`) to match `APP_DEFAULT_API_KEY` in `.env` so currency requests are authorized.

## URLs & Ports

| Service | URL | Notes |
|---------|-----|-------|
| Web UI | [http://localhost:3000](http://localhost:3000) | Unified converter UI |
| API | [http://localhost:8081](http://localhost:8081) | Spring Boot backend |
| MongoDB (temperature) | `localhost:27017` | Database: `temp_db` |
| MongoDB (currency) | `localhost:27018` | Database: `currency_db` |
| Google OAuth login | [http://localhost:8081/oauth2/authorization/google](http://localhost:8081/oauth2/authorization/google) | Redirects back to UI after sign-in |
| Auth status | [http://localhost:8081/api/auth/me](http://localhost:8081/api/auth/me) | Current Google session |

## Environment Variables

Copy `.env.example` to `.env` and configure:

| Variable | Purpose | Example |
|----------|---------|---------|
| `SPRING_DATA_MONGODB_TEMPERATURE_URI` | Temperature MongoDB connection | `mongodb://localhost:27017` |
| `SPRING_DATA_MONGODB_CURRENCY_URI` | Currency MongoDB connection | `mongodb://localhost:27018` |
| `SPRING_DATA_MONGODB_TEMPERATURE_DATABASE` | Temperature DB name | `temp_db` |
| `SPRING_DATA_MONGODB_CURRENCY_DATABASE` | Currency DB name | `currency_db` |
| `SERVER_PORT` | API port | `8081` |
| `APP_DEFAULT_API_KEY` | Dev API key (seeded into MongoDB) | See `.env.example` |
| `GOOGLE_CLIENT_ID` | Google OAuth client ID | `*.apps.googleusercontent.com` |
| `GOOGLE_CLIENT_SECRET` | Google OAuth client secret | From Google Cloud Console |
| `APP_FRONTEND_URL` | Post-login redirect base | `http://localhost:3000` |
| `APP_ALLOWED_ORIGIN` | CORS allowed origin | `http://localhost:3000` |

**Web client** (set automatically in Docker; override for local dev):

| Variable | Purpose |
|----------|---------|
| `PORT` | UI port (default `3000`) |
| `BACKEND_URL` | Internal proxy target (`http://localhost:8081` locally) |
| `API_BASE` | Browser-facing API URL (`http://localhost:8081`) |
| `API_KEY` | Sent as `X-API-KEY` for currency calls |

## Google OAuth Setup

Temperature conversion requires Google sign-in. Configure OAuth in Google Cloud Console:

1. Go to [Google Cloud Console](https://console.cloud.google.com/) → **APIs & Services** → **Credentials**.
2. Create an **OAuth 2.0 Client ID** (application type: **Web application**).
3. Add **Authorized redirect URI**:

   ```
   http://localhost:8081/login/oauth2/code/google
   ```

4. Copy the **Client ID** and **Client secret** into `.env`:

   ```
   GOOGLE_CLIENT_ID=your-client-id.apps.googleusercontent.com
   GOOGLE_CLIENT_SECRET=your-client-secret
   ```

5. Ensure `APP_FRONTEND_URL` and `APP_ALLOWED_ORIGIN` are `http://localhost:3000`.
6. Restart the backend after changing credentials.
7. In the UI, click **Sign In with Google** (redirects to `/oauth2/authorization/google` on the API).

On success, the API redirects to `http://localhost:3000/?login=success`. On failure, `/?login=error`.

## API Endpoints

Base URL: `http://localhost:8081`

### Authentication

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `GET` | `/api/auth/me` | Optional | Returns Google user info if signed in |
| `GET` | `/oauth2/authorization/google` | — | Start Google login |
| `POST` | `/logout` | Session | End session |

### Temperature (Google OAuth session required)

| Method | Path | Params | Description |
|--------|------|--------|-------------|
| `POST` | `/api/temperatures/convert` | `value`, `unit` | Convert and save (units: `celsius`, `fahrenheit`, `kelvin` or `c`/`f`/`k`) |
| `GET` | `/api/temperatures/history` | — | All conversion logs |
| `GET` | `/api/temperatures/history/filter` | `unit` | Filter by input unit |
| `GET` | `/api/temperatures/safety-check` | `value`, `unit` | Safety warning text |

Send requests with credentials (session cookie) — the web UI does this automatically.

### Currency (`X-API-KEY` header required)

| Method | Path | Params / Headers | Description |
|--------|------|------------------|-------------|
| `POST` | `/api/currency/convert` | `X-API-KEY`, `usdAmount` or `amount`, `fromCurrency` (default `USD`) | Convert USD↔LKR and save |
| `GET` | `/api/currency/history` | `X-API-KEY` | All conversion logs |
| `GET` | `/api/currency/history/filter` | `X-API-KEY`, `currency` | Filter by source currency |
| `GET` | `/api/currency/rate-status` | `X-API-KEY`, `usdAmount` | Rate status message |

Example:

```bash
curl -X POST "http://localhost:8081/api/currency/convert?usdAmount=100&fromCurrency=USD" \
  -H "X-API-KEY: YOUR_API_KEY_FROM_ENV_EXAMPLE"
```

### Web client proxy (currency)

The UI calls these routes; the web client adds `X-API-KEY` automatically:

- `POST /api/convert`
- `GET /api/rate-status`
- `GET /api/history/filter`

## Auth Model

| Feature | Auth method | Who enforces it |
|---------|-------------|-----------------|
| **Temperature** | Google OAuth session (`JSESSIONID` cookie) | Spring Security — `/api/temperatures/**` requires authentication |
| **Currency** | `X-API-KEY` header | `CurrencyService` validates key against MongoDB `api_keys` collection |

- The web client **proxies** currency requests and injects `API_KEY` from env — browsers never need the key directly.
- On startup, `DevDataSeeder` seeds `APP_DEFAULT_API_KEY` into the currency database if missing.
- Temperature endpoints return `401 Unauthorized` without a valid Google session.

## MongoDB Setup

The platform uses **two separate MongoDB instances**:

| Instance | Host (local) | Host (Docker) | Database | Stores |
|----------|--------------|---------------|----------|--------|
| Temperature | `localhost:27017` | `mongodb-temp:27017` | `temp_db` | Temperature conversion logs |
| Currency | `localhost:27018` | `mongodb-currency:27017` | `currency_db` | Currency logs, API keys |

Docker Compose creates named volumes (`mongo_temp_data`, `mongo_currency_data`) for persistence.

**Local-only tip:** Map host ports `27017` and `27018` as in `docker-compose.yml` so `.env.example` URIs work without changes.

## Troubleshooting

| Problem | Things to check |
|---------|-----------------|
| **Google login fails / redirect error** | Redirect URI must be exactly `http://localhost:8081/login/oauth2/code/google`. Client ID/secret must match `.env`. Restart API after env changes. |
| **Temperature calls return 401** | Sign in via UI first. Calls must include credentials (`credentials: 'include'`). `APP_ALLOWED_ORIGIN` must match UI origin. |
| **Currency calls return 401** | `X-API-KEY` must match a valid key in `currency_db`. Default dev key is seeded from `APP_DEFAULT_API_KEY`. Web client `API_KEY` must match. |
| **API won't start locally** | MongoDB reachable on `27017`/`27018`. Java 21 installed. Port `8081` free. |
| **UI can't reach API** | `API_BASE` should be `http://localhost:8081` for browser calls. `BACKEND_URL` is for server-side proxy (Docker: `http://backend:8081`). |
| **Docker backend can't connect to MongoDB** | Use `docker compose up` so service names (`mongodb-temp`, `mongodb-currency`) resolve. Don't use `localhost` inside the backend container. |
| **CORS / cookie issues** | `APP_ALLOWED_ORIGIN` = `http://localhost:3000`. Avoid mixing `127.0.0.1` and `localhost`. |
| **Port already in use** | Change `SERVER_PORT` / `PORT` or stop conflicting services. |

View logs:

```bash
docker compose logs -f backend
docker compose logs -f web-client
```

## Project Layout

```
MongoDB_Spring_Boot_project/
├── api/                  # Spring Boot 3.3 (Java 21)
├── web-client/           # Express UI + currency proxy
├── docker-compose.yml
├── .env.example          # Environment template (copy to .env)
└── README.md
```
