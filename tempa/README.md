# Temperature Converter

Spring Boot 3.x application for temperature conversion with MongoDB persistence and a small Express web client.

## What the app contains

- `backend`: Spring Boot REST API on port `8081`
- `mongodb`: MongoDB database on port `27017`
- `web-client`: Express server on port `3000` that serves the browser UI and proxies API calls to the backend

## API behavior

- Every protected request must include `X-API-KEY`
- The web client sends `SUPER-SECRET-DEV-KEY-123` by default
- A matching API key is auto-seeded into MongoDB on startup for local/Docker use

## Docker setup

### 1. Build and start everything

```bash
docker compose up --build
```

### 2. Open the app

- Web UI: `http://localhost:3000`
- Backend API: `http://localhost:8081`
- MongoDB: `mongodb://localhost:27017`

### 3. Stop the stack

```bash
docker compose down
```

### 4. Remove the database volume too

```bash
docker compose down -v
```

## Docker files added

- [Dockerfile](/D:/3rd%20year%202nd%20sem/Service%20Oriented%20Computing/tempa/Dockerfile)
- [docker-compose.yml](/D:/3rd%20year%202nd%20sem/Service%20Oriented%20Computing/tempa/docker-compose.yml)
- [temp-converter-web-client/Dockerfile](/D:/3rd%20year%202nd%20sem/Service%20Oriented%20Computing/tempa/temp-converter-web-client/Dockerfile)

## How to run locally without Docker

### Backend

```bash
mvn clean package
mvn spring-boot:run
```

### Frontend

```bash
cd temp-converter-web-client
npm install
node server.js
```

## Important environment variables

### Backend

- `SPRING_DATA_MONGODB_URI`
- `SERVER_PORT`
- `APP_DEFAULT_API_KEY`

### Frontend

- `PORT`
- `SPRING_BOOT_HOST`
- `SPRING_BOOT_PORT`
- `API_KEY`

## API endpoints

### POST `/api/temperatures/convert`

Example:

```bash
curl -X POST "http://localhost:8081/api/temperatures/convert?value=100&unit=Celsius" \
  -H "X-API-KEY: SUPER-SECRET-DEV-KEY-123"
```

### GET `/api/temperatures/history`

Example:

```bash
curl "http://localhost:8081/api/temperatures/history" \
  -H "X-API-KEY: SUPER-SECRET-DEV-KEY-123"
```

### GET `/api/temperatures/history/filter?unit=Celsius`

Example:

```bash
curl "http://localhost:8081/api/temperatures/history/filter?unit=Celsius" \
  -H "X-API-KEY: SUPER-SECRET-DEV-KEY-123"
```

### GET `/api/temperatures/safety-check?value=35&unit=Celsius`

Example:

```bash
curl "http://localhost:8081/api/temperatures/safety-check?value=35&unit=Celsius" \
  -H "X-API-KEY: SUPER-SECRET-DEV-KEY-123"
```

## MongoDB data

- Database: `temp_db`
- Conversion collection: `conversions`
- API key collection: `api_keys`

## Notes

- The frontend currently supports Celsius and Fahrenheit selection in the browser UI.
- Docker is set up for local development, not production hardening.
- For production, move the API key to a secret manager and avoid auto-seeding a default key.
