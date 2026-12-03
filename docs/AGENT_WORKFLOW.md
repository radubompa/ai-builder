# Agent workflow — OpenCode orchestration with Codex review

## Purpose

OpenCode is the primary orchestrator for AI Builder. It plans, decomposes,
delegates, integrates and reports. Specialized OpenCode subagents do the
architecture, implementation, QA, security and DevOps work. Codex CLI is the
independent code reviewer and is never the orchestrator.

This workflow preserves the repository scope, architecture decisions, security
constraints and human approval gates in `AGENTS.md` and `docs/REPO_SCOPE.md`.

## Components

| Component | Role | Writes |
| --- | --- | --- |
| `orchestrator` primary agent | Intake, plan, delegation, integration, verification, reporting | Coordinates; may edit assigned files when no specialist fits |
| `architect` | ADRs, bounded contexts, API/contract design, trade-offs | No |
| `backend-dev` | Java 21+, Spring Boot, Maven, PostgreSQL | Assigned files |
| `frontend-dev` | Angular, TypeScript, accessibility, API integration | Assigned files |
| `sdk-dev` | CLI/SDK, MCP/skill manifests, publishing, sandbox adapters | Assigned files |
| `qa-engineer` | Test matrix, integration/E2E coverage, regression evidence | Assigned tests |
| `security-reviewer` | Threat modeling and security assessment | No |
| `devops-release` | CI/CD, observability, preview environments, release procedures | Assigned infra files |
| `code-reviewer` | Optional internal OpenCode pre-review | No |
| `explore` | Fast read-only research and repository investigation | No |
| `general` | Multi-step tasks when no specialist fits | Assigned files |
| Codex CLI | Independent review after implementation and tests | No |

The default primary agent is set in `opencode.json`:

```json
{
  "default_agent": "orchestrator"
}
```

The project uses the OpenCode V2 configuration schema: `permissions` arrays with
`action`, `resource` and `effect`, and the `shell` action. V1 keys such as
`permission` and `bash` are deprecated and must not be added.

## Delivery flow

1. **Intake.** The orchestrator states the task ID, goal, acceptance criteria,
   affected repositories/packages, dependencies, risks and out-of-scope items.
2. **Plan.** For nontrivial work, it records the implementation plan and the
   files/contracts each agent will touch.
3. **Contract first.** Backend and frontend contracts are agreed before parallel
   implementation. No two agents edit the same file or contract concurrently.
4. **Delegate.** The smallest suitable set of subagents receives a bounded task,
   relevant context, allowed files, acceptance criteria and required checks.
5. **Implement and test.** Owning agents add or update tests. The orchestrator
   may run final verification but must report exact commands and real results.
6. **Independent Codex review.** After implementation and tests, the
   orchestrator invokes Codex CLI:
   - Uncommitted-only work: `codex review --uncommitted`.
   - Committed feature branch: `codex review --base main` by default; if the
     task declares another base, use `codex review --base <base>`.
   - Mixed committed + uncommitted work: run both `codex review --uncommitted`
     and the applicable base review (`codex review --base main` by default), or
     commit only task-owned changes first and run the applicable base review;
     ensure the final review covers the complete diff relative to the base. Do
     not commit unrelated edits; use an isolated task worktree when unrelated
     changes are present.
   - Fail closed: if Codex is unavailable, unauthenticated, interrupted or
     returns no completed review, do not report completion; record the review
     gate as blocked with the exact command and output.
7. **Triage.** Parse the review output and classify findings
   (Codex P0/P1 => Blocker/High; P2 => Medium; P3 => Low/informational):
   - **Blocker / High:** blocking; cannot report completion until fixed and
     re-reviewed.
   - **Medium:** blocking when it affects correctness, security, data integrity
     or an acceptance criterion; otherwise record as follow-up.
   - **Low / informational:** follow-up unless trivial and in scope.
8. **Fix and re-verify.** Delegate blocking fixes to the owning OpenCode
   implementation agent. Use `security-reviewer` to validate security findings
   and `qa-engineer` for regression coverage. Re-run affected tests and the
   Codex command(s) covering the changed revision (both for a mixed worktree).
   Repeat until no blocking findings remain.
9. **Report.** Use `docs/AGENT_HANDOFF.md` and include the Codex command(s),
   diff coverage, result, blocking findings and retest evidence.

## Codex boundaries

- Codex reviews diffs. It does not plan, decompose, delegate, implement, edit
  files or merge.
- Codex findings are untrusted advisory input until verified against the code.
- Never claim Codex reviewed the change unless the command actually ran.
- A missing, interrupted or unauthenticated review is a blocked gate, not a
  clean result.
- `.codex/agents/` contains retained role definitions for compatibility. They do
  not change the default workflow: OpenCode remains the orchestrator and Codex
  remains the reviewer.

## Parallel work rules

- Use separate Git worktrees for parallel coding tasks.
- One writer per file or contract at a time.
- Read-only agents may run in parallel.
- A subagent may not launch another subagent; it reports to the orchestrator.
- Do not start parallel backend/frontend implementation before the contract is
  agreed.

## Approval gates

The orchestrator never pushes, merges, deploys, alters production, rotates
secrets, runs destructive migrations or changes billing without explicit human
approval. Humans own final merge and deploy decisions and must not be the sole
reviewer of their own change.

## Validation checklist

- `opencode --version` and `codex --version` succeed.
- `codex login status` reports an authenticated session.
- OpenCode discovers the `orchestrator` primary agent and all specialized
  subagents.
- A delegated read-only task returns a subagent report.
- `codex review --uncommitted` and `codex review --base main` (or
  `codex review --base <base>` for a declared base) are the documented review
  commands; mixed worktrees require both.
- No blocking Codex finding or failing required test remains at handoff.
