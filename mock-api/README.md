# Equipment Simulator

Express server that simulates the motel's pumps, temperatures and battery levels.

## Installation

From the project root:

```bash
cd mock-api
npm ci
```

## Configuration

Ensure PostgreSQL is running with the updated database schema and the root `.env` contains the database credentials.

Optional configuration:

```env
DB_HOST=localhost
DB_PORT=5432
DB_DATABASE=postgres
SIMULATION_INTERVAL_MS=300000
```

For faster testing, set `SIMULATION_INTERVAL_MS=5000` using a test database.

## Start the server

```bash
npm run dev
```

The server runs on `http://localhost:3000`.

## Type checking and building

```bash
npm run typecheck
npm run build
```

## Troubleshooting

If dependencies or type declarations are missing, run:

```bash
npm ci
```

Do not commit `node_modules/`, `dist/` or `.env`.