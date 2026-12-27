# Lookout

Lookout is a self-hosted TV series tracker. Discover popular, trending, and searched series through [TMDB](https://www.themoviedb.org/), add them to your watchlist, and track watched progress across series, seasons, and episodes.

## Tech stack

- **Backend:** Java 25, Spring Boot 4, PostgreSQL, Liquibase, MapStruct, Gradle
- **Frontend:** React 19, TypeScript, Vite, TanStack Router, TanStack Query, Tailwind CSS
- **API contract:** OpenAPI 3.1 (`openapi/lookout-contract.yaml`)

## Repository layout

```text
.
├── .github/
│   └── workflows/
│       └── publish.yml            Tests and publishes images to GHCR
├── backend/                       Spring Boot API and persistence
├── frontend/                      React single-page application
├── openapi/
│   └── lookout-contract.yaml      API contract and source of truth
├── compose.yaml                   Production stack (published GHCR images)
├── compose.dev.yaml               Local stack (builds images from source)
├── .env.example                   Documented Compose configuration
└── CONTRIBUTING.md                Development and release workflow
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

## Docker Compose

Two Compose files are provided:

- `compose.yaml` is the production stack. It pulls backend and frontend images published to GitHub Container Registry (GHCR) and is intended for a NAS or server.
- `compose.dev.yaml` builds both images from local source for development.

Both run PostgreSQL, the Spring Boot backend, and the nginx-served frontend. Only the frontend is published on the host; the database and backend stay on Compose networks.

### Production deployment

`.github/workflows/publish.yml` tests the project and publishes both images to GHCR on every push to `main` and every `v*` tag. It publishes the branch or tag name, plus an immutable `sha-<short>` tag. Images are built for `linux/amd64` and `linux/arm64`. See [CONTRIBUTING.md](CONTRIBUTING.md) for the full release workflow.

Create `.env` from `.env.example` if one does not already exist, then set:

```bash
cp .env.example .env
openssl rand -hex 24   # use the output as POSTGRES_PASSWORD
```

- `TMDB_API_ACCESS_TOKEN` — required TMDB read access token
- `POSTGRES_PASSWORD` — required database password
- `LOOKOUT_VERSION` — `main`, a release tag such as `v1.2.3`, or a `sha-<short>` tag

If `.env` already contains `TMDB_API_ACCESS_TOKEN`, add the missing values to it. For reproducible deployments, prefer a release tag or a `sha-<short>` tag over the moving `main` tag.

Pull and start the stack:

```bash
docker compose pull
docker compose up -d
```

Open `http://localhost:8080`. The frontend proxies `/v1/` requests to the backend, so the browser only needs this single origin.

The published images are:

- `ghcr.io/mavarazo/lookout-backend`
- `ghcr.io/mavarazo/lookout-frontend`

If the GHCR packages are private, sign in on the host before pulling with a GitHub token that has `read:packages`:

```bash
echo "<token>" | docker login ghcr.io -u <github-username> --password-stdin
```

Making both packages public avoids storing registry credentials on the NAS.

### Tailscale access

Lookout has no built-in authentication. Keep `LOOKOUT_BIND_ADDRESS=127.0.0.1` (the default), install Tailscale on the NAS, enable HTTPS certificates for the tailnet, and expose Lookout with Tailscale Serve:

```bash
tailscale serve --bg http://127.0.0.1:8080
tailscale serve status
```

Open the HTTPS tailnet URL shown by `tailscale serve status`. Do not expose the frontend port directly to the internet; Tailscale ACLs control who can reach the app.

### Updating and operating

```bash
docker compose ps                  # Show service health
docker compose logs -f             # Follow logs
docker compose pull                # Pull the tag set in LOOKOUT_VERSION
docker compose up -d               # Recreate changed services
docker compose down                # Stop the stack; keeps the database volume
docker compose down --volumes      # Stop the stack and delete all data
```

After changing `LOOKOUT_VERSION` in `.env`, run `docker compose pull` and `docker compose up -d` again. Back up the database before updates; Liquibase migrations are applied automatically when the backend starts.

```bash
docker compose exec -T db sh -c \
  'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc' > "lookout-$(date +%F).dump"
```

Notes:

- `POSTGRES_DB` and `POSTGRES_USER` default to `lookout`. Database credentials and the named volume are initialized on first start, so changing them later requires removing the volume or migrating the data manually.
- Production data is stored in the `lookout_postgres-data` Docker volume. A volume is not a backup: keep `pg_dump` backups on another disk or off the NAS and test restoring them.
- `LOOKOUT_BIND_ADDRESS` and `LOOKOUT_PORT` can be changed in `.env` for local or LAN access. Only publish the frontend; never publish PostgreSQL or the backend.

### Local Docker Compose

Build and start the local stack from source:

```bash
docker compose -f compose.dev.yaml up -d --build
```

It uses the same `.env` (`LOOKOUT_VERSION` is ignored), runs under the separate `lookout-dev` project name, and stores data in the `lookout-dev_postgres-data` volume. The UI is available at `http://localhost:8080`.

```bash
docker compose -f compose.dev.yaml down
docker compose -f compose.dev.yaml down --volumes   # Also delete local database data
```

Do not run the production and development stacks at the same time on the same port; override `LOOKOUT_PORT` in one of them if needed.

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

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for the development, testing, and release workflow.

## License

Licensed under the [MIT License](LICENSE).

## TMDB attribution

This product uses the TMDB API but is not endorsed or certified by TMDB.
