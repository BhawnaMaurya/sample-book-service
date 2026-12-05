BOOK-1: Add "get book by author" endpoint (reactive)

Summary

This change adds a reactive endpoint to look up a single book by exact author name. It follows the existing reactive patterns in the project and delegates lookup to the catalog common-layer client.

What was implemented (coding phase)

- Controller: implements the generated BooksApi.getBookByAuthor(String author) method (no controller-level @GetMapping added). The method returns Mono<ResponseEntity<BookResponse>> and delegates to BookService.
- Validation: author is validated for non-blank and max length 256. Blank or >256 characters result in 400 Bad Request.
- Service: BookService exposes a reactive flow that calls CatalogClient.fetchBookByAuthor(author) and maps CatalogBookDto → BookResponse without blocking.
- Catalog client: CatalogClient interface adds fetchBookByAuthor(String author): Mono<CatalogBookDto>. CatalogClientImpl implements it by calling the existing catalog WebClient at /catalog/books/by-author/{author}.
- Not-found handling: when the catalog client returns empty, controller returns 404 Not Found.
- Reactive compliance: no .block(), no .collectList(), and full Reactor composition is used throughout.
- Matching behavior: exact (case-insensitive) author match is expected per story; if catalog returns multiple results (unexpected), first result is used.

What is NOT changed

- OpenAPI spec and generated *-openapi-code module were not modified.
- No timeouts/retries/circuit-breakers/rate-limiting or authentication changes were added.
- No tests were added in this coding phase (unit tests and coverage will be produced in the unit_testing phase).

Testing and next steps (unit_testing phase)

- Add JUnit5 + Reactor StepVerifier tests that mock CatalogClient and verify the happy path (response body), invalid-author cases (400), and not-found (404).
- Ensure the modified class reaches ≥90% line coverage as required by the harness gate.

Notes

- Constructor injection used for new components.
- Path variable arrives URL-decoded by framework; author accepted as-is (UTF-8/space allowed).
- This PR implements only the production-side reactive code; unit tests and coverage proof come in the next phase of the harness.
