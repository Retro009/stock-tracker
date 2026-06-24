# Stock Tracker

Stock Tracker is a phase-1 multi-user portfolio tracking app built with Spring Boot and Angular.

Users can:
- register and log in
- get an automatically created default portfolio
- create additional portfolios
- manage current holdings for each portfolio
- record day-wise trades for each portfolio

## Tech Stack

Backend:
- Spring Boot 4.1
- Spring Security with JWT
- Spring Data JPA
- H2 file database for local development

Frontend:
- Angular 22
- standalone components
- reactive forms

## Current Phase-1 Features

- multi-user authentication
- portfolio ownership isolation
- holding CRUD
- trade CRUD
- trade filtering by date
- default portfolio creation during registration

## Project Structure

- `src/main/java/org/apexion/stocktracker` - Spring Boot backend
- `src/test/java/org/apexion/stocktracker` - backend tests
- `frontend` - Angular frontend

## Backend API Overview

Auth:
- `POST /api/auth/register`
- `POST /api/auth/login`

Portfolios:
- `GET /api/portfolios`
- `GET /api/portfolios/{portfolioId}`
- `POST /api/portfolios`

Holdings:
- `GET /api/portfolios/{portfolioId}/holdings`
- `POST /api/portfolios/{portfolioId}/holdings`
- `PUT /api/portfolios/{portfolioId}/holdings/{holdingId}`
- `DELETE /api/portfolios/{portfolioId}/holdings/{holdingId}`

Trades:
- `GET /api/portfolios/{portfolioId}/trades`
- `GET /api/portfolios/{portfolioId}/trades?date=YYYY-MM-DD`
- `POST /api/portfolios/{portfolioId}/trades`
- `PUT /api/portfolios/{portfolioId}/trades/{tradeId}`
- `DELETE /api/portfolios/{portfolioId}/trades/{tradeId}`

## Local Development

### Backend

Run:

```bash
./mvnw spring-boot:run
```

Backend default URL:

```text
http://localhost:8080
```

H2 console:

```text
http://localhost:8080/h2-console
```

Local DB configuration is in [application.yaml](/Users/jeeshanshaikh/Desktop/Experimental/Stock%20Tracker/src/main/resources/application.yaml).

### Frontend

Install dependencies:

```bash
cd frontend
npm install
```

Start Angular dev server:

```bash
npm start
```

Frontend default URL:

```text
http://localhost:4200
```

## Verification

Backend verification completed:

```bash
./mvnw test
```

Frontend source verification completed with Angular compiler:

```bash
node ./node_modules/@angular/compiler-cli/bundles/src/bin/ngc.js -p tsconfig.app.json
```

## Known Local Tooling Note

On this machine, full Angular builder execution with `ng build` is currently blocked by a local Node/Angular runtime crash during the build step. The app source itself compiles through `ngc`, so this looks environmental rather than an application TypeScript error.

## Security Note

The current JWT secret and H2 database setup are suitable for local development only. Before deployment, we should:
- move secrets to environment variables
- switch from H2 to PostgreSQL or another production RDBMS
- add stronger production security configuration

## Next Ideas

Possible phase-2 work:
- auto-recalculate holdings from trades
- realized/unrealized P&L
- market price integration
- portfolio summary dashboard
- role management or admin features
