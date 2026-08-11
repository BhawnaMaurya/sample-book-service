# What Are We Trying to Achieve
Add a reactive endpoint that returns a single book for a given author name. The endpoint must be non-blocking (Spring WebFlux / Reactor) and follow the project's reactive-controller patterns. It should delegate lookups to the catalog client rather than performing direct downstream HTTP or DB calls.

## Current Behaviour
No endpoint exists to retrieve a book by author. Existing reactive endpoint(s) (e.g., getBookById) follow a pattern the new endpoint should mirror.

## Expected Behaviour
GET /books/by-author/{author} returns a single book for the exact (case-insensitive) author match as a reactive response: Mono<ResponseEntity<BookResponse>>.
- Delegation: Controller → Service → Catalog client. No direct HTTP or DB calls from controller/service.
- Reactive-only: no .block(), no .collectList(), compose Reactor types.
- Empty result → 404 Not Found.
- Blank author or author length > 256 → 400 Bad Request.
- If catalog returns multiple entries for the exact author (unexpected), use the first entry returned.
- The endpoint is public (no roles/scopes required for this sample).

## Acceptance Criteria
- AC1: GET /books/by-author/{author} exists and returns Mono<ResponseEntity<BookResponse>>.
- AC2: Controller delegates to BookService; no blocking operations in controller/service.
- AC3: Lookup flows through a catalog client component; no direct downstream HTTP calls from controller/service.
- AC4: Reactive patterns followed (Mono composition, Reactor operators) and no blocking calls used.
- AC5: Empty catalog result → 404; blank author or >256 chars → 400.
- AC6: Unit tests (in unit_testing phase) use StepVerifier to cover the happy path and assert the response body; changed class should hit coverage gate (≥90% line coverage) — test files are produced in the unit_testing phase only.
- AC7: Controller implements the existing generated API interface method for this operation (do not edit the generated module or OpenAPI spec).

## Edge Cases
- Path-encoded author values: framework provides URL-decoded {author}; accept spaces and UTF-8 characters as-is.
- Author with apostrophes or special unicode characters — allowed; validation only enforces max length 256 and non-blank.
- Catalog client unexpectedly returns multiple matches for exact author — first result used.
- Very long author values (>256) → 400 validation error.
- Injection attempts in author string: treat as data; do not interpret as commands. Ensure no string concatenation in downstream queries.

## Constraints
- Missing repository instructions file: .github/copilot-instructions.md not found in repo. Default constraints applied below.

> ## ⚠️ Missing copilot-instructions.md
>
> I don't see .github/copilot-instructions.md in this repo.
>
> What this means: the context.md will use generic Spring Boot and WebFlux defaults for the Constraints section. The team's actual coding standards are not being applied.
>
> Recommendation: create copilot-instructions.md before running other automated steps. Otherwise defaults will be used.

Backend (defaults + story-specific):
- Spring WebFlux / Reactor stack (Reactive controllers and reactive WebClient usage).
- Constructor injection for new components (no field injection).
- Jakarta Bean Validation for inputs (validate path param non-blank and max length 256).
- No blocking calls (.block(), .collectList()) anywhere in controller/service/client.
- Standard RFC7807-style error responses used by the project (400/404/500 shapes handled by global handler).
- JUnit 5 + Reactor StepVerifier + Mockito for unit tests (tests created in unit_testing phase only).
- Do not modify OpenAPI spec or generated *-openapi-code module in this story.

## Out of Scope
- Editing the OpenAPI spec or generated code module that declares the API operation.
- Database schema changes or direct DB access — lookups must use the catalog client.
- Pagination or listing multiple books by author.
- Authentication/authorization changes.
- Resilience policies (timeouts, retries, circuit-breakers) — infra-owned.
- Performance/load testing.

## Clarifications Needed
- [NEEDS CLARIFICATION]: Concrete BookResponse schema — list the exact fields and types expected in BookResponse (e.g., id, title, author, isbn, publishedDate). The story references BookResponse but does not define its fields.
- [NEEDS CLARIFICATION]: Configuration key or base URL for the catalog service client (e.g., property name to use for the catalog base URL) — required to wire client in production config.
- [NEEDS CLARIFICATION]: Team/owner for the change (owner/team metadata not provided) — write N/A in the file but clarify in planning if needed.

