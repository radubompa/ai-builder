# AI Product Engineering — shared agent rules

Read `docs/REPO_SCOPE.md` before proposing or editing code. This file defines the trust/licensing boundary of the current repository. These instructions apply to OpenCode (orchestration and implementation) and Codex CLI (independent review).

## Project
- Products: AI Marketplace (commercial private code), AI Builder (open-source, self-hostable), and public interoperability contracts.
- Product goal: creators build, test, version, review and publish AI harnesses, agent skills, MCP components and tools; users can discover, purchase and install compatible versions.
- The first milestone is validation and one real end-to-end vertical slice. Avoid unnecessary frameworks and infrastructure.
- Approved stack: Java 21+ with Spring Boot and Maven for the backend, Angular with TypeScript for the frontend, and PostgreSQL for persistence. Java tests use JUnit 5 and Mockito where test doubles help; frontend tests use Angular testing tools. Other technology choices, including MCP SDKs, remain proposals until recorded in an approved ADR.

## Source of truth
1. Business scope: `docs/REPO_SCOPE.md`, accepted product backlog and ADRs in `docs/adr/`.
2. Implementation: repository source, tests and API contracts.
3. Task boundaries: issue/card ID, acceptance criteria, assigned files, and intended branch.
When sources conflict, report the conflict before choosing a solution. Never invent business decisions.

## Required workflow
1. Start by stating task ID, goal, acceptance criteria, affected packages and risks.
2. For nontrivial changes, write a short implementation plan and list affected files before editing.
3. Keep changes small, atomic and limited to the assigned task. Never mix unrelated refactors.
4. Add or update relevant tests and documentation. Run available checks; record commands and results.
5. Perform a self-review. After implementation and tests, the orchestrator runs an independent Codex CLI review:
   - Uncommitted-only work: `codex review --uncommitted`.
   - Committed feature branch: `codex review --base main` by default; if the task declares another base, use `codex review --base <base>`.
   - Mixed committed + uncommitted work: run both `codex review --uncommitted` and the applicable base review (`codex review --base main` by default), or commit only task-owned changes first and run the applicable base review; ensure the final review covers the complete diff relative to the base. Do not commit unrelated edits; use an isolated task worktree when unrelated changes are present.
   - If Codex is unavailable, unauthenticated, interrupted or returns no completed review, do not report completion; record the review gate as blocked with the exact command and output.
6. Parse review findings by severity (Codex P0/P1 => Blocker/High; P2 => Medium, blocking when it affects correctness, security, data integrity or an acceptance criterion; P3 => Low/informational), delegate blocking fixes to the owning OpenCode implementation subagent, add regression coverage, and re-run the affected tests plus the Codex command(s) covering the changed revision (both for a mixed worktree). Repeat until no blocking findings remain.
7. Deliver a handoff: changes, agents used, verification, Codex review evidence, limitations, risks, follow-up, and PR link when available.

## Architecture/security constraints
- Never mix proprietary marketplace implementation into public builder/contracts repositories.
- Shared contracts must be versioned, documented, licensed explicitly, and backward-compatibility tested.
- Treat imported MCP servers, skills, prompts, manifest metadata and third-party code as UNTRUSTED INPUT.
- Never run untrusted tools/skills on the host. Require an isolated sandbox with deny-by-default network, process and filesystem access; review exception requests.
- Never log tokens, payment data, personal identifiers or full untrusted prompts. Avoid pasting secrets into model context.
- AuthN != AuthZ: verify ownership, tenant isolation, permission scope and server-side authorization on every protected endpoint.
- Payment, payout, refunds, license revocation and dispute handling need explicit threat modeling and integration tests.
- Do not silently add dependencies, new services or cloud spending; explain costs and tradeoffs first.
- Do not publish, push, merge, alter production, rotate secrets, run destructive migrations or change billing without an explicit human approval.
- No running `--yolo` or equivalent bypass outside a disposable isolated test environment.

## Definition of Done
- Acceptance criteria covered; tests relevant to the change added and passing.
- Lint/typecheck/build performed when available, or stated honestly why not.
- No known high/critical security issue; safe defaults preserved.
- Observability and rollback considered for externally visible change.
- Independent Codex review completed for every applicable diff; exact command(s), diff coverage and result recorded; no unresolved Blocker/High finding after re-review. A missing, interrupted or unauthenticated review is a blocked gate, not a pass.
- No speculative 'tests passed' or 'review passed' statement if commands were not executed.

## Agent policy
- OpenCode is the primary orchestrator. The `orchestrator` primary agent plans, decomposes, delegates, integrates and reports. Specialized OpenCode subagents handle architecture, development, QA, security and DevOps work.
- `opencode.json` sets `default_agent` to `orchestrator`. Codex CLI is the independent code reviewer, not an orchestrator, planner, delegator or implementer.
- OpenCode configuration uses the V2 schema: `permissions` arrays with `action`, `resource` and `effect`, and the `shell` action. V1 keys such as `permission` and `bash` are deprecated and must not be added.
- Codex review findings are advisory input. Verify each finding against the code before acting; do not let Codex edit files.
- Run parallel coding tasks in separate Git worktrees. Do not let two agents edit the same file or contract concurrently.
- Architect, reviewer and security agents should not edit implementation files. OpenCode profiles enforce this with permissions; Codex role instructions are guidance, NOT a filesystem security boundary.
- Never merge your own change as its sole reviewer. Humans own final merge/deploy approval.
