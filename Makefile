GRADLE := cd backend && ./gradlew
PNPM   := pnpm -C frontend

.DEFAULT_GOAL := help

.PHONY: help install dev down build test lint format api-gen clean

help:
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "} {printf "  %-10s %s\n", $$1, $$2}'

install: frontend/node_modules ## Install frontend dependencies from the lockfile

frontend/node_modules: frontend/package.json frontend/pnpm-lock.yaml
	$(PNPM) install --frozen-lockfile
	@touch $@

dev: install ## Run PostgreSQL, API, worker and web app locally (Ctrl-C to stop)
	scripts/dev.sh

down: ## Stop the local PostgreSQL (data is kept)
	docker compose -f deploy/docker-compose.dev.yml down

build: install ## Compile, check and package backend and frontend
	$(GRADLE) build
	$(PNPM) build

test: install ## Run backend and frontend tests
	$(GRADLE) test
	$(PNPM) test

lint: install ## Static analysis and formatting checks
	$(GRADLE) spotlessCheck compileJava compileTestJava
	$(PNPM) typecheck
	$(PNPM) lint
	$(PNPM) format:check

format: install ## Apply code formatting
	$(GRADLE) spotlessApply
	$(PNPM) format

api-gen: install ## Regenerate openapi.yaml from the backend and the TypeScript client from it
	$(GRADLE) :app:updateOpenApi
	$(PNPM) api:gen

clean: ## Remove build outputs
	$(GRADLE) clean
	rm -rf frontend/dist
