# Lookout

Lookout is a self-hosted TV series tracker. Discover popular, trending, and searched series through [TMDB](https://www.themoviedb.org/), add them to your watchlist, and track watched progress across series, seasons, and episodes.

## Tech stack

- **Backend:** Java 25, Spring Boot 4, PostgreSQL, Liquibase, MapStruct, Gradle
- **Frontend:** React 19, TypeScript, Vite, TanStack Router, TanStack Query, Tailwind CSS
- **API contract:** OpenAPI 3.1 (`openapi/lookout-contract.yaml`)

## Repository layout

```text
.
├── backend/                       Spring Boot API and persistence
├── frontend/                      React single-page application
├── openapi/
│   └── lookout-contract.yaml      API contract and source of truth
├── compose.yaml                   Self-hosted stack definition
└── .env.example                   Documented Compose configuration
```

## Prerequisites

- Docker with Compose (for the Compose stack, the Testcontainers-backed local launcher, and integration tests)
- JDK 25 and Node.js with npm (only for native development)
- A TMDB API read access token

## Configuration

Lookout requires a TMDB API read access token. For native runs, export it before starting the backend:

```bash
export TMDB_API_ACCESS_TOKEN="your-tmdb-token"
```

The `.env` file is gitignored. Docker Compose reads it automatically; Spring does not load it during native runs, so export the variables in your shell or run configuration.

When starting the backend with `./gradlew bootRun`, also provide a PostgreSQL database:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/lookout"
export SPRING_DATASOURCE_USERNAME="lookout"
export SPRING_DATASOURCE_PASSWORD="your-password"
```

Liquibase creates and migrates the schema automatically.

## Run with Docker Compose

Docker Compose builds and runs the complete stack: PostgreSQL, the Spring Boot API, and the React frontend served by nginx. Only Docker with Compose is required for this path.

Create a `.env` file from `.env.example` if one does not already exist, then set `TMDB_API_ACCESS_TOKEN` and `POSTGRES_PASSWORD`:

```bash
cp .env.example .env
# Edit .env and fill in the required values. For example:
openssl rand -hex 24   # use the output as POSTGRES_PASSWORD
```

If you already have a `.env` with `TMDB_API_ACCESS_TOKEN`, add `POSTGRES_PASSWORD` to it.

Build and start the stack:

```bash
docker compose up -d --build
```

Open `http://localhost:8080`. The frontend proxies `/v1/` requests to the backend, so the browser only needs this single origin.

Useful commands:

```bash
docker compose ps                  # Show service health
docker compose logs -f             # Follow logs
docker compose up -d --build       # Rebuild and restart after changes
docker compose down                # Stop the stack; keeps the database volume
docker compose down --volumes      # Stop the stack and delete all data
```

Notes:

- Only the frontend is published on the host. The database and backend are reachable only on Compose networks.
- The frontend binds to `127.0.0.1:8080` by default. Set `LOOKOUT_BIND_ADDRESS=0.0.0.0` and/or `LOOKOUT_PORT` in `.env` to change that. Put a TLS-terminating reverse proxy in front of Lookout if it is exposed beyond your machine.
- `POSTGRES_DB` and `POSTGRES_USER` default to `lookout`. Database credentials and the named volume are initialized on first start, so changing them later requires removing the volume or migrating the data manually.
- PostgreSQL data is stored in the `lookout_postgres-data` Docker volume.

## Local development

### Backend

With the environment variables above configured:

```bash
cd backend
./gradlew bootRun
```

The API listens on `http://localhost:8080`.

For local development without a separately managed PostgreSQL instance, run `LocalLookoutApplication` from your IDE. It starts the application with the `local` profile and a reusable Testcontainers PostgreSQL database; Docker must be running.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Vite serves the app at `http://localhost:5173` and proxies `/v1` requests to the backend on port `8080`.

## Tests and checks

Backend tests use Testcontainers and require Docker:

```bash
cd backend
./gradlew test
```

Frontend checks:

```bash
cd frontend
npm run lint
npm run build
npm run format:check
```

## API contract

`openapi/lookout-contract.yaml` is the source of truth. The backend generates its API interfaces and DTOs during the Gradle build. Regenerate the frontend client after changing the contract:

```bash
cd frontend
npm run api:validate
npm run api:generate
```

Avoid editing files under `frontend/src/api/generated/` by hand.

## License

Licensed under the [MIT License](LICENSE).

## TMDB attribution

This product uses the TMDB API but is not endorsed or certified by TMDB.
