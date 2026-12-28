# CampusBike REST API

The application implements the CampusBike model with a framework-independent domain and application core, a JDK HTTP adapter, and a JDBC adapter for PostgreSQL.

## Run

Create a PostgreSQL database, then set `DATABASE_URL` (defaults to `jdbc:postgresql://localhost:5432/campusbike`), `DATABASE_USER`, and `DATABASE_PASSWORD`. Optionally set `PORT` (defaults to `8080`). Start with:

```powershell
$env:DATABASE_USER = "your-database-user"
$env:DATABASE_PASSWORD = "your-database-password"
mvn exec:java -Dexec.mainClass=campusbike.CampusBikeApplication
```

The schema is created automatically at startup. The API is available under `/api`; `GET /api/health` is a simple health check.

## Endpoints

* `GET/POST /api/stations`; `GET/PUT/DELETE /api/stations/{id}`
* `GET/POST /api/bikes`; `GET/DELETE /api/bikes/{id}`; `PATCH /api/bikes/{id}` with `{"zustand":"defekt"}` or another non-rental state
* `GET/POST /api/customers`; `GET /api/customers/{id}`; `PATCH /api/customers/{id}` with `{"betrag":500}` to top up in cents
* `GET/POST /api/rentals`; `POST /api/rentals/{id}/return`

Rental times are minutes since midnight and follow the specification's same-day assumption. Amounts and balances are integer cents. JSON responses use UTF-8. Invalid requests return 400, missing resources 404, business rule conflicts 409, and unexpected failures 500.

Example station request: `{"name":"Campus Mitte","kapazitaet":20}`. Add a bike with `{"nummer":"CB-001","stationId":1}`, create a customer with `{"name":"Ada","guthaben":0}`, then start a rental with `{"kundeId":1,"radId":1,"beginn":540}`.
