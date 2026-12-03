# AI Builder

The local component catalog lets you create and browse manifests for skills, MCP servers, and harnesses.

## Run locally

Install JDK 21 or newer, Maven 3.8.6 or newer, and Node.js 26 with npm. From the repository root, install the shared library, build the API, and start it.

```sh
mvn clean install
mvn -f ai-builder-api/pom.xml clean verify
java -jar ai-builder-api/target/ai-builder-api-0.1.0-SNAPSHOT.jar
```

In another terminal, from the repository root, start the web app.

```sh
cd ai-builder-web
npm ci
npm start
```

Open [the catalog](http://127.0.0.1:4200). Create a component with an ID such as `example-skill` and it appears in the catalog. The [API](http://127.0.0.1:8080/api/v1/components) is also available directly. Both servers listen on loopback. Angular proxies relative API requests to Spring Boot.

## Tests

The Maven commands above run the core and API tests. From `ai-builder-web/`, run the Angular tests and production build.

```sh
npm test -- --watch=false
npm run build
```

## Architecture

- The root `ai-builder-core` library owns the Java manifest model and component types.
- `ai-builder-api` validates incoming requests and serves the catalog through a service and a thread-safe in-memory repository.
- `ai-builder-web` uses Angular standalone components, routing, and an HTTP service.

See the [request and response contract](docs/api/component-catalog-v1.md) and [catalog architecture decision](docs/adr/0002-local-component-catalog.md).

The catalog starts empty and resets when the API restarts. This is a local development workflow with no database or authentication.
