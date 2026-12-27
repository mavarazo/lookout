# Contributing to Lookout

This guide covers local development, pull requests, and publishing a new release.

## Prerequisites

- Docker with Compose
- JDK 25 for backend development
- Node.js 24 and npm for frontend development
- A TMDB API read access token

For local development, create `.env` from `.env.example` and fill in the required values.

## Development workflow

### 1. Start from an up-to-date `main`

```bash
git switch main
git pull --ff-only
git switch -c feat/short-description
```

Use a descriptive branch name such as `feat/…`, `fix/…`, or `docs/…`.

### 2. Make and test your changes

Backend:

```bash
cd backend
./gradlew test
```

Frontend:

```bash
cd frontend
npm ci
npm run build
```

For frontend code you touch, also run `npm run lint` and `npm run format:check`. These two commands currently report pre-existing issues and are not yet CI gates, so avoid reformatting unrelated files.

For a full local stack built from your working tree:

```bash
docker compose -f compose.dev.yaml up -d --build
docker compose -f compose.dev.yaml logs -f
```

The local stack uses the `lookout-dev` project name and is independent of the production stack.

When changing `openapi/lookout-contract.yaml`, validate it and regenerate the frontend client before committing:

```bash
cd frontend
npm run api:validate
npm run api:generate
```

Do not edit files under `frontend/src/api/generated/` by hand.

### 3. Open a pull request

Push your branch and open a pull request against `main`. The `CI and publish` workflow runs:

- Backend tests
- Frontend production build
- Image builds for `backend` and `frontend` without pushing them

All checks must pass before merging.

### 4. Merge to `main`

Merging a pull request to `main` triggers the workflow again. On a successful run it publishes both images with:

- `main` — the latest image built from `main`
- `sha-<short>` — an immutable tag for that commit, for example `sha-860c190`

Images are built for `linux/amd64` and `linux/arm64` and published to:

- `ghcr.io/mavarazo/lookout-backend`
- `ghcr.io/mavarazo/lookout-frontend`

Images from `main` are useful for testing, but production deployments should use a release tag or an immutable `sha-<short>` tag.

## Versioning and releases

Lookout uses [Semantic Versioning](https://semver.org/) for release tags, prefixed with `v`:

- **Patch** (`v1.2.1`): bug fixes and small maintenance changes
- **Minor** (`v1.3.0`): backward-compatible features or API additions
- **Major** (`v2.0.0`): breaking API, database, or deployment changes

Publishing is driven by Git tags. The image tags come from the Git tag and do not depend on the `version` fields in `backend/build.gradle.kts` or `frontend/package.json`.

### Publishing a new version

1. Make sure everything intended for the release is merged and the latest `CI and publish` run on `main` is green.

2. Update `main` locally:

   ```bash
   git switch main
   git pull --ff-only
   ```

3. Create an annotated tag:

   ```bash
   git tag -a v1.2.0 -m "Release v1.2.0"
   ```

4. Push the tag:

   ```bash
   git push origin v1.2.0
   ```

5. Watch the `CI and publish` workflow. On success, both GHCR images are published with:

   - `v1.2.0` — the release tag
   - `sha-<short>` — the immutable commit tag

6. Optionally create a GitHub Release from the tag and add release notes.

Tags starting with `v` are published as-is, including pre-releases such as `v1.3.0-rc.1`. Never move or reuse a published tag; if a release is wrong, publish a new patch version instead.

### Deploying a release

On the NAS, back up the database first, then update `LOOKOUT_VERSION` in `.env` to the release tag and redeploy:

```dotenv
LOOKOUT_VERSION=v1.2.0
```

```bash
docker compose pull
docker compose up -d
docker compose ps
```

Verify the app through Tailscale after the stack is healthy.

### Rolling back

Images can be rolled back by setting `LOOKOUT_VERSION` to the previous release tag, then running `docker compose pull` and `docker compose up -d`.

Database changes need more care: Liquibase migrations run automatically when the backend starts and are not automatically reversed. If a release changed the schema in a way that is incompatible with the older image, restore the database backup taken before the upgrade before rolling back the image.

## Database and API changes

- Add schema changes as new Liquibase migrations; never edit migrations that have already been released.
- Take a fresh database backup before deploying any release that contains a migration.
- Treat breaking API changes as a major version and update `openapi/lookout-contract.yaml` before regenerating clients.
- Keep secrets, `.env`, and tokens out of commits, issues, and logs.

## CI failures

If a workflow fails:

- For pull requests, fix the branch and push again.
- For a `main` build, fix the problem through a new pull request; the next successful run moves the `main` tag to the new commit and creates a new `sha-…` tag for it.
- If a release tag build fails before publishing, delete and recreate the tag after fixing the problem on `main`. If images were already published under that tag, publish a new patch version instead of overwriting them.
