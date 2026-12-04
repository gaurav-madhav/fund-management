# Fund Management API

Spring Boot 3 / Java 21 REST API for funds, investors, and fund transactions, with balance reports.

## Prerequisites
- PostgreSQL: Docker and Docker Compose

```

## Run with PostgreSQL via Docker
```bash
docker compose up --build
```

The API is at http://localhost:8080 and Swagger UI at http://localhost:8080/swagger-ui.html.
Database migrations run automatically on startup via Flyway.

## Run tests
```bash
mvn test
```

## API
| Method | Path | Description |
|---|---|---|
| POST, GET, PUT, DELETE | `/api/funds[/{id}]` | Manage funds |
| POST, GET, PUT, DELETE | `/api/investors[/{id}]` | Manage investors |
| POST, GET, PUT, DELETE | `/api/transactions[/{id}]` | Manage transactions |
| GET | `/api/transactions?fundId=&investorId=&from=&to=&page=&size=` | Filtered, paginated list |
| GET | `/api/funds/{id}/report` | Balance, totals by type, per-investor balances |
| GET | `/api/investors/{id}/report` | Per-fund balances and net position |

Transaction types: `CONTRIBUTION`, `INTEREST_INCOME` (increase balance);
`DISTRIBUTION`, `GENERAL_EXPENSE`, `MANAGEMENT_FEE` (decrease balance).
Amounts are always sent as positive numbers; the type determines the sign.

## Example
```bash
curl -X POST localhost:8080/api/funds -H 'Content-Type: application/json' \
  -d '{"name":"Growth Fund I","description":"Venture fund"}'

curl -X POST localhost:8080/api/investors -H 'Content-Type: application/json' \
  -d '{"name":"Ann Lee","email":"ann@example.com"}'

curl -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"fundId":1,"investorId":1,"type":"CONTRIBUTION","amount":100000,"date":"2024-01-15"}'

curl -X POST localhost:8080/api/transactions -H 'Content-Type: application/json' \
  -d '{"fundId":1,"investorId":1,"type":"MANAGEMENT_FEE","amount":2000,"date":"2024-02-01"}'

curl localhost:8080/api/funds/1/report
curl localhost:8080/api/investors/1/report
```

## Error format
Errors use RFC 7807 `ProblemDetail`: 400 validation/malformed input, 404 not found,
409 duplicate or referenced record (e.g. deleting a fund that has transactions).

## Notes
- H2 data is lost on restart; PostgreSQL data persists only while the compose volume exists.
- Money is `NUMERIC(19,4)` / `BigDecimal`, never floating point.