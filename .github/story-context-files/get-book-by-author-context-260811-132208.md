# context.md — BOOK-1: Add "get book by author" endpoint

## What Are We Trying to Achieve

Add a new reactive GET endpoint that returns a single book matching a given author name. The endpoint follows the existing reactive patterns (WebFlux/Reactor, Mono-based), delegates to BookService and CatalogClient for lookup, and maintains the sample's clean separation of concerns. This unblocks UI flows that need to retrieve a book by author without requiring a listing or search interface.

---

## Current Behaviour

No endpoint exists for book lookup by author. The existing `/books/{bookId}` endpoint supports retrieval by book ID only.

---

## Expected Behaviour

- **Endpoint:** `GET /books/by-author/{author}`
- **Returns:** `Mono<ResponseEntity<BookResponse>>`
- **Flow:** Controller → BookService → CatalogClient.fetchBookByAuthor(author) → catalog `/catalog/books/by-author/{author}` → ResponseEntity with BookResponse
- **Match rule:** Exact, case-insensitive match on author name
- **Multiple matches:** If catalog returns more than one result, use the first; do not aggregate or return 409
- **Path encoding:** The {author} value is already URL-decoded by the framework; accept as-is (spaces, UTF-8 allowed)
- **No match:** Return 404 Not Found
- **Blank/empty author:** Return 400 Bad Request
- **Author max length:** 256 characters; return 400 if exceeded or blank
- **Authentication:** Public endpoint; no roles or scopes required
- **Reactive pattern:** Mono throughout; no `.block()` or `.collectList()`
- **CatalogClient addition:** Add `fetchBookByAuthor(String author)` returning `Mono<CatalogBookDto>`, mirroring `fetchBook(String bookId)`
- **Controller implementation:** Implement the existing `BooksApi.getBookByAuthor` interface method in the controller; do NOT use `@GetMapping` or `@RequestMapping` annotations

---

## Acceptance Criteria

- **AC1:** GET /books/by-author/{author} endpoint exists and returns Mono<ResponseEntity<BookResponse>>
- **AC2:** Controller delegates to BookService; no blocking operations anywhere in the call chain
- **AC3:** Lookup goes through CatalogClient.fetchBookByAuthor(author); no direct HTTP calls in controller or service
- **AC4:** Reactive patterns followed (Mono composition, proper Reactor operators); no `.block()`, no `.collectList()`
- **AC5:** Blank or empty author string returns 400 Bad Request; author string > 256 characters returns 400; no matching result returns 404
- **AC6:** Unit test with StepVerifier covers happy path (successful lookup) and response body assertion; changed class achieves ≥ 90% line coverage (produced in unit_testing phase)
- **AC7:** Controller implements the interface method `BooksApi.getBookByAuthor` (no controller-level mapping annotation added); generated module and OpenAPI spec remain unmodified

---

## Edge Cases

- **Blank author:** Empty string or whitespace-only → 400 Bad Request
- **Very long author:** > 256 characters → 400 Bad Request
- **UTF-8 and special characters:** O'Brien, García, accents, emoji — all accepted and handled correctly by case-insensitive matching
- **No match in catalog:** Catalog returns empty Mono → 404 Not Found
- **Multiple matches from catalog:** Catalog returns 2+ results → use first, do not aggregate
- **Network/timeout on CatalogClient:** Handled by infrastructure (not in scope for this story); propagate as upstream error
- **Null CatalogClient response:** Treat as empty; return 404
- **Case sensitivity edge case:** "John Smith", "john smith", "JOHN SMITH" all match (case-insensitive)

---

## Constraints

**Reactive Stack:**
- Spring WebFlux / Project Reactor
- Mono-based returns only
- No `.block()`, `.collectList()`, or other blocking operators
- Follow `reactive-controller.instructions.md` and `reactive-webclient.instructions.md`

**Dependency Injection:**
- Constructor injection for BookService and any new components
- Mark as `private final`

**API Interface:**
- Implement the generated `BooksApi.getBookByAuthor(String author)` method
- Do NOT add `@GetMapping` or `@RequestMapping` annotations to the controller method
- Do NOT edit the generated *-openapi-code module or any OpenAPI spec

**Response Model:**
- Reuse existing `BookResponse` (fields: bookId, title, author)
- No new schema, no field renaming or additions
- Return unchanged

**Configuration:**
- No new config keys or environment variables
- CatalogClientImpl already wired with WebClient and base URL
- Call `/catalog/books/by-author/{author}` on the existing client

**Testing & Coverage:**
- JUnit 5 + Reactor StepVerifier
- Mock CatalogClient; no external HTTP calls
- No database access
- Target ≥ 90% line coverage on changed classes (enforced by automated gate after tests)

**Error Handling:**
- Follow `error-handling-java.instructions.md`
- Validation errors (blank, > 256 chars) → 400
- Not found → 404
- Upstream catalog failure → propagate as 5xx or appropriate status

---

## Out of Scope

- Editing the OpenAPI spec or generated *-openapi-code module (the getBookByAuthor operation is already declared)
- Database schema or direct database access
- Pagination, listing, or aggregation of multiple books by author
- Authentication or authorization changes
- Performance benchmarking or load testing
- Resilience policies (timeouts, retries, circuit breakers, rate limiting) — infrastructure owns these
- Search functionality or partial matching
- Configuration of catalog base URL (already configured in CatalogClientImpl)

---

## Clarifications Needed

None — story is specific and complete.

---

**Generated:** 2026-08-11 13:22:08 UTC  
**Story:** BOOK-1: Add "get book by author" endpoint  
**Layer:** Backend (Spring Boot microservice)  
**Type:** New Development
