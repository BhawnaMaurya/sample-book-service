# Context: Add "get book by author" endpoint

## What Are We Trying to Achieve

Add a new reactive endpoint that returns a book by its author name, following the
same reactive pattern as the existing `getBookById` endpoint. This endpoint will
integrate with the existing BookService and CatalogClient to provide a way for callers
to look up books by author name without additional overhead.

## Current Behaviour

The BookController currently exposes only `GET /books/{bookId}`, which returns a single
book by its ID via the CatalogClient. The BooksApi interface already has the new
`getBookByAuthor` method signature defined.

## Expected Behaviour

`GET /books/by-author/{author}` returns a single book matching the supplied author name
as a reactive Mono. The controller implements the generated BooksApi interface, delegates
the lookup logic to BookService (which calls CatalogClient), and returns
`Mono<ResponseEntity<BookResponse>>`. The implementation is fully reactive — no blocking
calls (.block(), .collectList()), and all chaining uses reactive operators (.map,
.flatMap).

## Acceptance Criteria

- AC1: New method `getBookByAuthor(String author)` is implemented in BookController
- AC2: Controller implements the existing BooksApi interface (method already defined)
- AC3: Returns `Mono<ResponseEntity<BookResponse>>` following existing pattern
- AC4: Delegates the author lookup to BookService (no direct CatalogClient calls)
- AC5: No blocking operators (.block(), .collectList()) — fully reactive
- AC6: Response is a single BookResponse (not a list)
- AC7: Unit test covers happy path using StepVerifier
- AC8: Line coverage on the changed class ≥ 90%

## Edge Cases

- Empty author string: validation error or 404 — _Not found in codebase — confirm with team_
- Null author parameter: handled by Spring path variable validation
- Author not found: 404 vs 200 with empty/null response — _Not found in codebase — confirm with team_
- CatalogClient unavailable: circuit breaker / timeout behavior — _Not found in codebase — confirm with team_
- Multiple books by the same author: only first is returned vs error — _Not found in codebase — confirm with team_

## Constraints

**Backend (Spring Boot):**
- Constructor injection only (already required in BookController)
- Reactive WebFlux/Reactor pattern — all methods return Mono/Flux
- Follow reactive-controller and reactive-webclient instruction guidelines
- Standard error response format (RFC 7807 / application/problem+json)
- Jakarta Validation for input validation
- JUnit 5 + Mockito for unit tests
- Logging via SLF4J with correlation ID and structured fields
- Authorization: standard Bearer token or Spring Security (if required by project)

**Full Stack:**
- API contract must not break existing consumers (existing getBookById remains unchanged)

## Out of Scope

- Pagination of results (returns single book only)
- Author name partial/fuzzy matching strategies — exact behavior TBD in clarifications
- Changes to BookService or CatalogClient beyond what's necessary for the new endpoint
- Database schema changes (uses existing CatalogClient only)
- Integration with any external author database or enrichment service

## Clarifications Needed

- [NEEDS CLARIFICATION]: Author lookup match type — exact match or partial/contains match on author name?
- [NEEDS CLARIFICATION]: Not-found behavior — return 404 when author not found, or 200 with null/empty response?
- [NEEDS CLARIFICATION]: Multiple books by one author — return first match only, return error, or return list (changes return type)?
- [NEEDS CLARIFICATION]: CatalogClient timeout and circuit-breaker configuration — existing values or new?
- [NEEDS CLARIFICATION]: Input validation for author parameter — reject empty string as 400 or pass through to CatalogClient?
