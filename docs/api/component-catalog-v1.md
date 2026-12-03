# Component catalog API v1

Development base URL is `http://127.0.0.1:8080`. The Angular app calls relative URLs through its development proxy. The API grants no CORS access. Catalog requests with a non-loopback HTTP host or a POST origin outside the API and Angular development origins return `403 FORBIDDEN_REQUEST`. Direct HTTP clients can omit the Origin header.

| Method and path | Success | Catalog errors |
| --- | --- | --- |
| `GET /api/v1/components` | `200` with a JSON array sorted by ascending ID. An empty catalog returns `[]`. | |
| `GET /api/v1/components/{id}` | `200` with a manifest. | `404 COMPONENT_NOT_FOUND` |
| `POST /api/v1/components` | `201` with the stored manifest and a relative `Location` header, such as `/api/v1/components/example-skill`. | `400 VALIDATION_FAILED`, `400 INVALID_REQUEST`, `409 COMPONENT_ALREADY_EXISTS` |

Submit an `application/json` object. Successful responses use the same fields.

```json
{
  "id": "example-skill",
  "name": "Example skill",
  "version": "1.0.0",
  "type": "SKILL",
  "description": "A sample manifest for the local catalog."
}
```

| Field | Constraints |
| --- | --- |
| `id` | 1–64 lowercase letters and digits. Single hyphens may separate groups, as in `example-skill`. Unique across the catalog. |
| `name` | Nonblank string, up to 120 characters. |
| `version` | Nonblank string, up to 64 characters. Treated as an opaque label. |
| `type` | Exact string `SKILL`, `MCP_SERVER`, or `HARNESS`. |
| `description` | Nonblank string, up to 1,000 characters. |

Empty and Unicode whitespace-only strings are blank.

Catalog errors return a code, a human-readable message, and a field error map. The map is empty when there are no field-specific errors. Malformed JSON, a non-object body, or unexpected fields produce `INVALID_REQUEST`. Missing or invalid field values, including nonstring values, produce `VALIDATION_FAILED`. Request values and parser internals are excluded from diagnostics.

```json
{
  "code": "VALIDATION_FAILED",
  "message": "Component fields are invalid.",
  "fieldErrors": { "name": "Must be nonblank and at most 120 characters." }
}
```

Data is process-local and cleared on restart. The local demo has no catalog size or application-level request body quota.
