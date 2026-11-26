GRADLE := cd backend && ./gradlew
PNPM   := pnpm -C frontend

.DEFAULT_GOAL := help

.PHONY: help install build test lint format clean

help:
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "} {printf "  %-10s %s\n", $$1, $$2}'

install: frontend/node_modules ## Install frontend dependencies from the lockfile

frontend/node_modules: frontend/package.json frontend/pnpm-lock.yaml
	$(PNPM) install --frozen-lockfile
	@touch $@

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

clean: ## Remove build outputs
	$(GRADLE) clean
	rm -rf frontend/dist
