## What Are We Trying to Achieve
Add a reactive endpoint that returns a single BookResponse for a given author name. The endpoint should follow the existing reactive getBookById pattern, delegate to BookService which calls CatalogClient, and use Reactor types end-to-end (no blocking).

## Expected Behaviour
- New controller operation implements the existing BooksApi.getBookByAuthor interface method (no controller-level @GetMapping change).
- Endpoint: GET /books/by-author/{author}
- Returns: Mono<ResponseEntity<BookResponse>>
- Controller delegates to BookService; BookService delegates to CatalogClient.fetchBookByAuthor(String author) which returns Mono<CatalogBookDto>.
- Reactive only: no .block(), no .collectList(), compose Reactor types.
- Matching: exact, case-insensitive match on author. If CatalogClient returns multiple items, use the first.
- Empty result → 404 Not Found.
- Blank or >256-char author → 400 Bad Request.
- Public endpoint: no auth/roles required.

## Acceptance Criteria
- AC1: GET /books/by-author/{author} exists and returns Mono<ResponseEntity<BookResponse>>.
- AC2: Controller delegates to BookService; no blocking operations used.
- AC3: Lookup goes through CatalogClient.fetchBookByAuthor(...); controller/service must not call downstream HTTP directly.
- AC4: Reactive patterns followed (Mono composition) and the code adheres to WebFlux/Reactor constraints.
- AC5: Empty catalog result returns 404; blank author or author > 256 chars returns 400.
- AC6: Unit tests (in unit_testing phase) use StepVerifier to cover happy path and assert response body; changed class should reach ≥90% line coverage (enforced later).
- AC7: Controller implements the generated BooksApi.getBookByAuthor method (do not modify OpenAPI or generated modules).

## Edge Cases
- Author path value may include spaces and UTF-8 characters (framework provides URL-decoded value).
- Very long author (>256) → 400.
- Empty or whitespace-only author → 400.
- CatalogClient returns multiple matches for exact author → use first result (as per story decision).
- CatalogClient errors propagate as 5xx (handled by global error mapper) — do not add extra resilience here.

## Constraints
- Reactive stack: Spring WebFlux / Reactor. No blocking calls (.block(), .collectList()).
- Constructor injection for new components.
- Use existing BookResponse model (fields: bookId, title, author) unchanged.
- Do not edit OpenAPI spec or generated *-openapi-code module.
- CatalogClientImpl must call `/catalog/books/by-author/{author}` on the existing WebClient; do not add new config keys.
- No timeouts/retries/circuit-breakers/rate limiting added in this story.
- Unit tests: JUnit 5 + Reactor StepVerifier; mock CatalogClient; no external calls.

_Note: .github/copilot-instructions.md not found in the repo root (defaults applied). If the team has specific constraints, add that file; otherwise the defaults above are used._

## Out of Scope
- Editing OpenAPI spec or generated *-openapi-code module.
- Database access or schema changes.
- Pagination or listing multiple books by author.
- Authentication/authorization changes.
- Resilience policies (timeouts, retries, circuit-breakers, rate limiting).
- Performance/load testing.

## Clarifications Needed
None — the story provided explicit decisions for match rule, multiple matches, path decoding, CatalogClient method name, validation rules, and public access.
