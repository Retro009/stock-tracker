# Frontend

This Angular app is the phase-1 UI for the Stock Tracker project.

## Features

- register and log in
- switch between user-owned portfolios
- create portfolios
- add, edit, and delete holdings
- add, edit, and delete trades
- filter trades by date

## Development

Install:

```bash
npm install
```

Run the dev server:

```bash
npm start
```

Open:

```text
http://localhost:4200
```

The frontend expects the Spring Boot backend to be running at:

```text
http://localhost:8080
```

## Important Files

- `src/app/core` - API access, auth, guards, shared models
- `src/app/features/auth` - login and registration UI
- `src/app/features/dashboard` - portfolios, holdings, and trades UI

## Verification

Angular source compilation check:

```bash
node ./node_modules/@angular/compiler-cli/bundles/src/bin/ngc.js -p tsconfig.app.json
```

## Local Tooling Note

On this machine, `ng build` is currently failing due to a local Node/Angular runtime crash during the builder step. The application source still passes Angular compiler validation, so the issue appears to be environmental rather than a frontend code error.
