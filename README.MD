
Trading Pair Service

REST API service for scheduled fetching, persistence, and analytical querying (latest price, paginated history, average price, and price trend) of cryptocurrency trading pair prices from the Binance public API.

Tech Stack

• Language & Framework: Java 21, Spring Boot 3.5.16 (Spring Web, Spring Data JPA, Spring Validation, Spring Retry, Spring Actuator)
• Database & Migrations: PostgreSQL 17, Flyway
• HTTP Client: Spring RestClient
• Mapping & Utilities: MapStruct, Lombok
• API Documentation: SpringDoc OpenAPI (Swagger UI)
• Testing: JUnit 5, Mockito, MockRestServiceServer, MockMvc, Testcontainers (PostgreSQL)
• Containerization: Docker / Podman, Docker Compose

Architecture Overview

• client — BinanceClient built on RestClient with configurable exponential backoff @Retryable and @Recover handlers for network and 5xx errors.
• scheduler — PriceFetchScheduler periodically polls Binance /api/v3/avgPrice and saves new records while skipping duplicate (symbol, close_time) entries.
• service — Business logic for price persistence, date-range validation, average calculation, pagination, and boundary-based trend calculation (UPWARD, DOWNWARD, FLAT).
• controller — Versioned REST endpoints (/api/v1) documented with OpenAPI annotations.
• exception — Global @RestControllerAdvice returning RFC 9457 ProblemDetail error responses.

Getting Started


Prerequisites

• Docker & Docker Compose (or Podman & Podman Compose)
• Java 21 & Maven 3.9+ (for local development without containers)

Run with Docker / Podman Compose

1. Clone the repository:
   `git clone https://github.com/Fedorgit/trading-pair-service`
   `cd trading-pair-service`
   
2. Create a .env file from .env.example (optional, default values are preconfigured in docker-compose.yml):
   `cp .env.example .env`
   
3. Build and start the application and PostgreSQL:
   `docker compose up --build`
   
   (Or `podman compose up --build` if using Podman).
   The service will be available at http://localhost:8080.

Run Locally (without Docker for App)

1. Start a local PostgreSQL 17 instance and create the trading_pair database.
2. Configure .env based on .env.example.
3. Run the application:
   `./mvnw spring-boot:run`

Environment Variables

Variable	| Description	Default
* DB_URL	PostgreSQL JDBC connection URL	jdbc:postgresql://localhost:5432/trading_pair
* DB_USER	PostgreSQL username	postgres
* DB_PASSWORD	PostgreSQL password	postgres
* BINANCE_BASE_URL	Binance REST API base URL	https://api.binance.com
* BINANCE_PAIR_SYMBOL	Trading pair symbol to track	BNBUSDT
* BINANCE_POLL_INTERVAL	Polling interval (ISO-8601 duration or ms)	PT30S
* SCHEDULER_ENABLED	Enable/disable scheduled price fetching	true


API Endpoints & Documentation

• Swagger UI: http://localhost:8080/swagger-ui.html
• OpenAPI JSON: http://localhost:8080/v3/api-docs
• Health Check: http://localhost:8080/actuator/health

1. Get Latest Price Record

`curl -X GET "http://localhost:8080/api/v1/prices/relevant"`

Response (200 OK):

```
{
"symbol": "BNBUSDT",
"price": 615.42000000,
"fetchedAt": "2026-12-30T12:00:00Z"
} 
```


2. Get Paginated Price History

`curl -X GET "http://localhost:8080/api/v1/prices?from=2026-12-30T00:00:00Z&to=2026-12-31T00:00:00Z&page=0&size=20&sort=fetchedAt,desc"`

Response (200 OK):
```
{
    "content": [
    {
        "symbol": "BNBUSDT",
        "price": 615.42000000,
        "fetchedAt": "2026-12-30T12:00:00Z"
    }
],
    "page": 
    {
        "size": 20,
        "number": 0,
        "totalElements": 1,
        "totalPages": 1
    }
}
```

3. Get Average Price for Period


`curl -X GET "http://localhost:8080/api/v1/prices/average?from=2026-12-30T00:00:00Z&to=2026-12-31T00:00:00Z"`

Response (200 OK):
```
{
"averagePrice": 612.85000000
}
```

4. Get Price Trend for Period


`curl -X GET "http://localhost:8080/api/v1/prices/trend?from=2026-12-30T00:00:00Z&to=2026-12-31T00:00:00Z"`

Response (200 OK):
```
{
"symbol": "BNBUSDT",
"startDate": "2026-12-30T00:00:00Z",
"endDate": "2026-12-31T00:00:00Z",
"trend": "UPWARD"
}
```
Possible trend values: UPWARD, DOWNWARD, FLAT.

Running Tests

Make sure Docker or Podman is running (required for Testcontainers), then execute:

`./mvnw test`
