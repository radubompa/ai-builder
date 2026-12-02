# Recommended tool inventory

**Start:** Codex CLI/app (orchestrator and implementation); OpenCode V2 (independent review / experimentation); Git + GitHub + gh CLI; Git worktrees; Docker; GitHub Actions.

**Project stack:** Java 21+, Spring Boot, and Maven for backend applications. Angular and TypeScript for the frontend. PostgreSQL for persistence. Use JUnit 5 for Java tests, Mockito where test doubles help, and Angular testing tools for frontend tests.

**Core library verification:** Run `mvn clean verify` from the repository root with JDK 21 or newer.

**As features appear:** Playwright for browser E2E; Testcontainers for Java integration tests that need PostgreSQL; Gitleaks for secrets; Trivy or OSV-Scanner for supply-chain checks; OpenTelemetry instrumentation; Dependabot or Renovate for dependencies. Add via ADR and owner approval.

**Optional, not required:** worktree managers, CodeRabbit for extra PR review, issue/board MCP integrations. Extra tools increase trust surface and cost.

Avoid installing unreviewed agent plugins or exposing seller uploads/skills to production credentials.
