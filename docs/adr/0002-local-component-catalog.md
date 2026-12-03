# ADR 0002 — Local component catalog

## Status

Accepted for the local component catalog feature.

## Decision

- Keep the root Maven artifact as `ai-builder-core`. The Spring Boot application in `ai-builder-api/` consumes the existing framework-free manifest and enum. Install the root artifact locally before building the API.
- Validate create requests at the HTTP boundary. Use a service and a thread-safe in-memory repository. Creation is atomic by component ID. The catalog starts empty and resets with the process.
- Use an Angular standalone catalog in `ai-builder-web/`. The client sends same-origin requests. The Angular development server proxies the catalog API to Spring Boot. Both development servers bind to loopback by default.
- Use the internal [v1 catalog API](../api/component-catalog-v1.md) for the UI. Marketplace interoperability and public contract licensing remain separate decisions.
- Keep JUnit 5 as specified in ADR 0001. The API integration tests bootstrap the Spring Boot Test context directly because Spring Boot 4's Spring Test extension uses JUnit 6 APIs.

## Consequences

The local workflow needs a Maven install and an independent Angular build. It introduces no database, account system, or hosted services. The in-memory implementation can be replaced at the repository boundary when durable storage is needed. Remote access requires a separate design for authentication, authorization, and deployment.
