# Recommended tool inventory

**Start:** Codex CLI/app (orchestrator and implementation); OpenCode V2 (independent review / experimentation); Git + GitHub + gh CLI; Git worktrees; Docker; GitHub Actions.

**As features appear:** Playwright for browser E2E; xUnit + Testcontainers for .NET integration tests; Gitleaks for secrets; Trivy or OSV-Scanner for supply-chain checks; OpenTelemetry instrumentation; Dependabot or Renovate for dependencies. Add via ADR and owner approval.

**Optional, not required:** worktree managers, CodeRabbit for extra PR review, issue/board MCP integrations. Extra tools increase trust surface and cost.

Avoid installing unreviewed agent plugins or exposing seller uploads/skills to production credentials.
