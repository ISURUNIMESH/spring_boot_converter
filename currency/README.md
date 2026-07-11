# Currency Converter API

A complete Spring Boot 3.3.x REST API for converting USD to LKR and storing every conversion in MongoDB.

## Project Description

This project demonstrates a layered Spring Boot application using:
- Spring Web for REST endpoints
- Spring Data MongoDB for persistence
- Lombok for boilerplate reduction
- Maven for build management

## Technologies

- Java 21
- Spring Boot 3.3.x
- Spring Web
- Spring Data MongoDB
- Lombok
- Spring Boot DevTools
- Maven
- MongoDB
- Postman

## Folder Structure

```text
src/
  main/
    java/com/example/currencyconverter/
      controller/CurrencyController.java
      dto/CurrencyRequest.java
      model/CurrencyLog.java
      repository/CurrencyRepository.java
      service/CurrencyService.java
      CurrencyConverterApplication.java
    resources/application.properties
```

## Installation Steps

1. Install Java 21.
2. Install Maven.
3. Install and run MongoDB locally.
4. Clone or open the project folder.

## MongoDB Setup

Make sure MongoDB is running on:

```text
mongodb://localhost:27017/currency_db
```

You can verify the database using MongoDB Compass or the Mongo shell.

## Run Commands

```bash
mvn clean install
mvn spring-boot:run
```

The application runs on:

```text
http://localhost:8082
```

## API Documentation

### Convert USD to LKR

- Method: POST
- URL: http://localhost:8082/api/currency/convert?usdAmount=100

### View Conversion History

- Method: GET
- URL: http://localhost:8082/api/currency/history

## Sample Requests

### POST Request

```bash
curl -X POST "http://localhost:8082/api/currency/convert?usdAmount=100"
```

### GET Request

```bash
curl http://localhost:8082/api/currency/history
```

## Sample Responses

### Conversion Response

```json
{
  "id": "...",
  "usdAmount": 100,
  "exchangeRate": 320,
  "lkrAmount": 32000,
  "currencyFrom": "USD",
  "currencyTo": "LKR",
  "conversionDate": "2026-07-05T10:15:00"
}
```

### History Response

```json
[
  {
    "id": "...",
    "usdAmount": 100,
    "exchangeRate": 320,
    "lkrAmount": 32000,
    "currencyFrom": "USD",
    "currencyTo": "LKR",
    "conversionDate": "2026-07-05T10:15:00"
  }
]
```

## MongoDB Compass Verification

1. Open MongoDB Compass.
2. Connect to mongodb://localhost:27017.
3. Open the database named currency_db.
4. View the collection currency_logs.

## Postman Examples

### POST

```text
http://localhost:8082/api/currency/convert?usdAmount=100
```

### GET

```text
http://localhost:8082/api/currency/history
```

## Docker

Run the full stack with Docker Compose:

```bash
docker compose build
docker compose up
```

Services exposed on the host:

- Web client: `http://localhost:3001`
- Spring Boot API: `http://localhost:8082`
- MongoDB: `localhost:27018`

Notes:

- The backend uses `SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/currency_db` inside Compose.
- The Node client uses `BACKEND_URL=http://backend:8082` inside Compose.
- The backend seeds the default API key on startup:
  - `SUPER-SECRET-DEV-KEY-123`
