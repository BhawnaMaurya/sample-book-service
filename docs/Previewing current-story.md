# STORY: Previewing current-story

## Story ID: BOOK-1 — Add "get book by author" endpoint

### Goal
Add a reactive endpoint returning a single book for a given author name, following the existing reactive getBookById pattern and delegating to the catalog common-layer client (CatalogClient). Reactive only (WebFlux/Reactor); no blocking.

### Endpoint
- GET /books/by-author/{author}
- Returns: Mono<ResponseEntity<BookResponse>>

### Flow / Ownership
- Controller implements the generated BooksApi.getBookByAuthor(...) method (do NOT add @GetMapping/@RequestMapping in the controller).
- Controller delegates to BookService.
- BookService delegates to CatalogClient.fetchBookByAuthor(String author) which returns Mono<CatalogBookDto>.
- CatalogClientImpl calls the catalog endpoint: `/catalog/books/by-author/{author}` on the existing WebClient (no new config keys).
- No direct downstream HTTP calls outside CatalogClient.

### Reactive rules
- Return Mono and compose Reactor types only. No .block(), .collectList(), or other blocking operators anywhere.
- Constructor injection for new components.

### Matching / lookup behavior
- Exact, case-insensitive match on the author name (matching logic lives in or is expected from the catalog service; this story requires the controller/service/client to call the correct endpoint).
- CatalogClient is expected to return at most one book for an exact match; if multiple are returned, use the first result (do not add 409 logic).
- Path variable {author} is accepted as provided by the framework (already URL-decoded). Accept spaces and UTF-8 as-is.

### Validation
- Author must be non-blank and length <= 256 characters.
- Blank author or length > 256 &rarr; respond 400 Bad Request.
- No additional character restrictions.

### CatalogClient change
- Add method to CatalogClient: `Mono<CatalogBookDto> fetchBookByAuthor(String author)` (mirrors existing `fetchBook(String bookId)`).
- Implement in CatalogClientImpl to call `/catalog/books/by-author/{author}` on the wired WebClient.

### Error handling
- If catalog returns empty &rarr; return 404 Not Found.
- Do not add timeouts, retries, circuit-breakers, or rate-limiting (infrastructure concern).

### Security
- Public endpoint for this sample — no auth/roles required.

### Acceptance Criteria
- AC1: GET /books/by-author/{author} exists and returns Mono<ResponseEntity<BookResponse>>.
- AC2: Controller delegates to BookService; no blocking operations present.
- AC3: Lookup goes through CatalogClient.fetchBookByAuthor(...); no direct downstream HTTP calls.
- AC4: Reactive patterns followed (Mono-based, Reactor composition); complies with reactive-controller and reactive-webclient instructions.
- AC5: Empty catalog result &rarr; 404; blank author or >256 chars &rarr; 400.
- AC6: Unit tests (next phase) use StepVerifier; changed class coverage >= 90% line coverage.
- AC7: Controller implements BooksApi.getBookByAuthor (no controller-level mapping annotation); do NOT change generated modules or OpenAPI spec.

### Constraints / Out of scope
- Do not edit the generated *-openapi-code module or OpenAPI spec.
- No DB access; only CatalogClient for lookups.
- No pagination or listing multiple books by author.
- No resilience, timeout, retry, or rate-limit code.
- Tests and coverage are produced in the unit_testing phase (do not add tests in coding phase).

### Deliverables (coding phase only)
- Production source changes under `src/main/**`:
  - Controller: implement BooksApi.getBookByAuthor(...)
  - Service: book lookup logic delegating to CatalogClient
  - CatalogClient: new interface method; CatalogClientImpl: implementation calling `/catalog/books/by-author/{author}`

---

Documentation created for the harness story: BOOK-1 — Add "get book by author" endpoint.
