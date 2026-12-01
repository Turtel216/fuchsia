# Fuchsia

> **Status: early development.** Most features described below are not built yet, and things will change.

Fuchsia is a self-hosted video streaming library. Members upload videos through the web app,
the server transcodes them in the background into adaptive-bitrate HLS, and everyone can browse, search and watch
the library on a laptop, phone or TV, resuming where they left off. It runs on a single home server with Docker
Compose and is reachable remotely only over a private Tailscale network, so no data leaves the owner's hardware.

## Tech stack

- **Backend:** Java 25, Spring Boot 4, Spring Modulith (one codebase run as an `api` and a `worker` process)
- **Frontend:** React, TypeScript, Vite, TanStack Router and Query, Tailwind CSS
- **Data and jobs:** PostgreSQL (also used as the job queue), Flyway
- **Media:** FFmpeg / ffprobe, HLS
- **Edge:** Caddy, Tailscale

## Getting started

Requirements: JDK 25, Node.js with pnpm, and Docker (for PostgreSQL and the Testcontainers-based tests).

```sh
make dev     # PostgreSQL, API on :8080, worker on :8081, web app on :5173
make test    # backend and frontend tests
make lint    # static analysis and formatting checks
make help    # list all targets
```
