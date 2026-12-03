# Recommended tool inventory

**Start:** OpenCode V2 (primary orchestrator plus specialized subagents); Codex CLI (independent code review); Git + GitHub + gh CLI; Git worktrees; Docker; GitHub Actions.

**Project stack:** Java 21+, Spring Boot, and Maven for backend applications. Angular and TypeScript for the frontend. PostgreSQL for persistence. Use JUnit 5 for Java tests, Mockito where test doubles help, and Angular testing tools for frontend tests.

**Core library verification:** Run `mvn clean verify` from the directory of the Maven module that contains `pom.xml` (currently the `ai-builder-core` module on `main`) with JDK 21 or newer.

**Codex review gate:** Verify authentication with `codex login status`. After implementation and tests: `codex review --uncommitted` for uncommitted-only work; `codex review --base main` for a committed feature branch (or `codex review --base <base>` when the task declares another base); for mixed committed + uncommitted work run both `codex review --uncommitted` and the applicable base review, or commit only task-owned changes first and run the applicable base review. Do not commit unrelated edits; use an isolated task worktree when unrelated changes are present. Ensure the final review covers the complete diff relative to the base, and after fixes re-run the command(s) covering the changed revision (both for a mixed worktree). Triage findings before reporting completion. A missing, interrupted or unauthenticated review is a blocked gate, not a pass.

**As features appear:** Playwright for browser E2E; Testcontainers for Java integration tests that need PostgreSQL; Gitleaks for secrets; Trivy or OSV-Scanner for supply-chain checks; OpenTelemetry instrumentation; Dependabot or Renovate for dependencies. Add via ADR and owner approval.

**Optional, not required:** worktree managers, CodeRabbit for extra PR review, issue/board MCP integrations. Extra tools increase trust surface and cost.

Avoid installing unreviewed agent plugins or exposing seller uploads/skills to production credentials.
