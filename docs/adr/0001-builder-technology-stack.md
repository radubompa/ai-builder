# ADR 0001 — Builder technology stack

## Status

Accepted on 2026-12-02 by project owner direction.

## Decision

- Backend applications use Java 21 or newer, Spring Boot, and Maven.
- The frontend uses Angular and TypeScript.
- Persistent data uses PostgreSQL.
- Java tests use JUnit 5, with Mockito where test doubles are useful. Frontend tests use Angular testing tools.

The initial `ai-builder-core` module is a Maven library targeting Java 21. Its manifest types are plain Java types. Applications can consume them without loading a framework or database.

The [repository scope](../REPO_SCOPE.md) governs Builder and Marketplace integration. This decision covers the technology stack and core library. The repository license and external manifest and publishing contracts remain separate decisions.
