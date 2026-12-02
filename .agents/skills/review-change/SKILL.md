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
