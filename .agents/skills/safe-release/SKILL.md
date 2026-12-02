---
name: safe-release
description: Prepare a launch or release checklist without deploying automatically.
---

## Workflow
1. Read latest accepted release criteria and production change request.
2. Verify branch/tag, build artifact, SBOM, vulnerability scans, migration compatibility and secrets configuration.
3. Verify staging smoke tests, monitoring/alerts, backup+restore and rollback drill.
4. Produce go/no-go checklist and required human approvals.
5. Do not deploy or rotate credentials without explicit authorization.
