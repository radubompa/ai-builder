---
name: review-change
description: Review a pull request or branch diff with evidence-backed findings.
---

## Workflow
1. Identify base branch and exact diff.
2. Trace changed logic through callers, tests, data migrations and auth boundaries.
3. Report findings sorted Blocker/High/Medium/Low with file:line evidence and a minimal fix.
4. Check and report which tests ran; never infer pass without output.
5. Output merge recommendation separately from actual authority; never merge.

## Independent Codex gate
When this skill is used by the OpenCode orchestrator:

1. Choose review coverage:
   - Uncommitted-only work: `codex review --uncommitted`.
   - Committed feature branch: `codex review --base main` by default; if the
     task declares another base, use `codex review --base <base>`.
   - Mixed committed + uncommitted work: run both `codex review --uncommitted`
     and the applicable base review (`codex review --base main` by default), or
     commit only task-owned changes first and run the applicable base review;
     ensure the final review covers the complete diff relative to the base. Do
     not commit unrelated edits; use an isolated task worktree when unrelated
     changes are present.
2. Map Codex severity: P0/P1 => Blocker/High; P2 => Medium (blocking when it
   affects correctness, security, data integrity or an acceptance criterion);
   P3 => Low/informational.
3. Treat Codex findings as advisory input and verify each one against the code.
4. Delegate blocking fixes to the owning OpenCode implementation subagent.
5. Re-run the affected tests and the Codex command(s) covering the changed
   revision (both for a mixed worktree) before reporting.
6. Record the exact command(s), diff coverage, result and retest evidence in the
   handoff. Codex is the reviewer, not the orchestrator or implementer.
7. If the review cannot complete, report the gate as blocked with the exact
   command and output; never treat missing or incomplete output as a clean
   review.
