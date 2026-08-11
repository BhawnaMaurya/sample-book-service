
Previewing current-story.md
Story BOOK-1: Add "get book by author" endpoint
Goal
Add a reactive endpoint that returns a single book for a given author name, following the existing reactive getBookById pattern and delegating to the catalog common-layer client (CatalogClient). Reactive only (WebFlux/Reactor); no blocking calls.

Expected behaviour
New endpoint: GET /books/by-author/{author}
Returns: Mono<ResponseEntity<BookResponse>>
The controller delegates to BookService, which calls CatalogClient for the lookup. No .block() and no .collectList() anywhere.
Explicit behaviour decisions (resolving prior clarifications)
Match rule: exact, case-insensitive match on the author name. No partial/contains matching.
Multiple matches: the catalog client is expected to return at most one book for an exact author match in this sample. If more than one is returned, use the first result. Do not add 409/aggregation logic.
Path encoding: the {author} value arrives already URL-decoded by the framework. Accept it as-is (spaces, UTF-8 allowed). No custom decoding.
CatalogClient method: add a new method to CatalogClient named fetchBookByAuthor(String author) returning Mono<CatalogBookDto>, mirroring the existing fetchBook(String bookId) method. Implement it in CatalogClientImpl calling the catalog endpoint /catalog/books/by-author/{author}.
Authentication: public endpoint for this sample — no roles/scopes required.
No match: return 404 Not Found when the catalog client returns empty.
Empty/blank author: return 400 Bad Request.
Coverage: target ≥ 90% line coverage on the changed class (matches the harness gate).
Timeouts / retries / rate limiting: none in this story — infrastructure owns resilience. Do not add timeout, retry, circuit-breaker, or rate-limit code.
Author validation: max length 256 characters. Blank or >256 → 400 Bad Request. No character restrictions beyond length (accept any UTF-8).
API interface method: the getBookByAuthor operation is already declared on the generated BooksApi interface. Implement that interface method in the controller — do NOT add @GetMapping/@RequestMapping in the controller, and do NOT edit the generated *-openapi-code module or any OpenAPI spec (it is owned/generated elsewhere and is out of scope for this story).
BookResponse schema:do not define a new schema. Reuse the existing
    `BookResponse` model already present in the sample (fields: bookId, title,
    author). Return it unchanged — no new fields, no renaming.
 
Catalog base URL:do not introduce a new config key. `CatalogClientImpl`
    is already wired with the catalog `WebClient` and its base URL; the new
    method calls `/catalog/books/by-author/{author}` on that same client.
    No changes to application configuration are in scope.
Ownership: N/A — demo story, no named owner or reviewer required.

Phase ownership (harness pipeline)
This story is delivered by a multi-phase harness. Each concern is produced in ITS OWN phase — do not do a later phase's work early:

coding phase writes ONLY production source under src/main/** (controller, service, client). It must NOT write any test file and must NOT touch the OpenAPI spec or the generated module.
unit_testing phase writes the tests under src/test/** (AC6).
Coverage (decision #8, AC6) is enforced by an automated gate AFTER tests — it is not something the coding phase produces.

Acceptance criteria
AC1: GET /books/by-author/{author} exists and returns Mono<ResponseEntity<BookResponse>>.
AC2: Controller delegates to BookService; no blocking operations.
AC3: Lookup goes through CatalogClient.fetchBookByAuthor(...); no direct downstream HTTP calls.
AC4: Reactive patterns followed (returns Mono, composes Reactor types); complies with the reactive-controller and reactive-webclient instructions.
AC5: Empty catalog result → 404; blank author → 400; author > 256 chars → 400.
AC6: Unit test with StepVerifier covers the happy path and asserts the response body; changed class has ≥ 90% line coverage. (Produced in the unit_testing phase, not coding.)
AC7: Controller implements the existing BooksApi.getBookByAuthor interface method (no controller-level mapping annotation). The generated module and OpenAPI spec are NOT modified by this story.
Constraints
Reactive stack: Spring WebFlux / Reactor. No .block(), no .collectList().
Follow the repo's reactive-controller and reactive-webclient instructions.
Constructor injection for any new components.
Unit tests: JUnit 5 + Reactor StepVerifier; mock CatalogClient; no external calls.
No DB access — lookup is via CatalogClient only.
Do not hand-edit the generated *-openapi-code module or any OpenAPI spec.
Out of scope
Editing the OpenAPI spec or the generated *-openapi-code module (the getBookByAuthor operation is already declared on the BooksApi interface).
Database schema or direct DB access.
Pagination / listing multiple books by author.
Auth/authorization changes.
Performance or load testing.
Resilience policies (timeouts, retries, circuit breakers, rate limiting).
