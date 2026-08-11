# Plan for: Add "get book by author" endpoint

**Source:** Previewing current-story.md + .github/copilot-instructions.md
**Stack:** backend (Spring Boot, Spring WebFlux, Reactor)
**Total steps:** 9
**Unresolved clarifications:** None

---

## Before you execute any step

1. Keep Previewing current-story.md in your CI context throughout the plan. .github/copilot-instructions.md is available in the repo and will be applied.
2. Execute steps in order. This plan is for the coding phase only: produce only production source under src/main/**. Do NOT create or edit tests in this phase. Unit tests are produced in the unit_testing phase.
3. Do not edit the generated *-openapi-code module or OpenAPI spec. Implement the existing BooksApi.getBookByAuthor method in the controller class that implements BooksApi; do NOT add @GetMapping on the controller.
4. The plan lists concrete file candidates below. Step 1 (inventory) must confirm these and add any genuinely required non-code files (migrations, config). After Step 1 populate the Impacted Files block.

---

## Pre-flight

The plan assumes:

1. Backend uses Spring Boot WebFlux + Reactor and existing project uses constructor injection and SLF4J. The BooksApi interface declaring getBookByAuthor already exists in the generated module and is on the controller's implemented interfaces.
2. Behaviour preserved: existing getBookById reactive pattern (returns Mono<ResponseEntity<BookResponse>> and delegates to BookService) is preserved and used as the template for this endpoint.
3. Non-functional handling: no timeouts/retries/circuit-breaker/rate-limiting are to be added in code. Performance targets are out of scope for this story and verified separately.

If any assumption is wrong, halt and revise the context file or plan before coding.

---

## Impacted Files (seed list — Step 1 will confirm and adjust)

| ID | Path | Role |
|----|------|------|
| F1 | src/main/java/.../controller/BooksController.java | Controller implementing generated BooksApi → implement getBookByAuthor method (reactive) |
| F2 | src/main/java/.../service/BookService.java | Service layer — add method to delegate to CatalogClient and return Mono<BookResponse> or Mono<ResponseEntity<BookResponse>> depending on existing pattern |
| F3 | src/main/java/.../client/CatalogClient.java | Client interface — add fetchBookByAuthor(String author): Mono<CatalogBookDto> |
| F4 | src/main/java/.../client/impl/CatalogClientImpl.java | Client implementation — add method calling GET /catalog/books/by-author/{author} using existing WebClient (reactive) |
| F5 | src/main/java/.../model/CatalogBookDto.java | DTO used by CatalogClient (if present) — confirm existing DTO shape; otherwise add a mapping note |

> Notes:
> - Replace ellipses (...) above with the actual package path discovered in Step 1. Do not modify generated OpenAPI artifacts.
> - BookResponse model already exists and will be reused; do not alter its schema.

---

## Step 1 — Inventory (confirm files and find actual package paths)

**Goal:** Confirm the exact Java source files and package paths that will be changed and discover any missing supporting files (e.g., DTOs, shared clients) that must be updated.

**Suggested prompt (CI):**

> Planning from: Previewing current-story.md. Start with these candidate files: `src/main/java/.../controller/BooksController.java`, `src/main/java/.../service/BookService.java`, `src/main/java/.../client/CatalogClient.java`, `src/main/java/.../client/impl/CatalogClientImpl.java`, `src/main/java/.../model/CatalogBookDto.java`. For each candidate, check the repository for the real path and package name, and add any genuinely required files (including DTOs, shared client interfaces, or config) that are needed to implement `getBookByAuthor`. Do not change code — only list the exact file path, package, and one-line role. If the project uses a different naming convention, adapt the file names accordingly. Also confirm where BookResponse model is defined (path). Return only the list of impacted files with exact paths and roles.

**Review checkpoint:** Confirm the Impacted Files block above is updated with exact paths and package names. If additional files are required (e.g., a CatalogBookDto is missing), they must be listed here; do not add new files in this coding phase without confirming.

---

## Step 2 — Design the reactive flow and signatures

**Goal:** Decide exact method signatures, return types, and mapping strategy consistent with existing patterns (getBookById).

**Suggested prompt:**

> Using Previewing current-story.md and .github/copilot-instructions.md, propose exact method signatures and short reactive wiring for the new flow, consistent with existing getBookById pattern in the project. Provide the signatures for:
> - Controller method that implements `BooksApi.getBookByAuthor(String author)` and returns `Mono<ResponseEntity<BookResponse>>`.
> - BookService method (name and signature) that controller will call.
> - CatalogClient API method `fetchBookByAuthor(String author): Mono<CatalogBookDto>`.
> - CatalogClientImpl method that calls `/catalog/books/by-author/{author}` using the existing WebClient bean.
>
> For each, include a one-line rationale. Do not write full implementations — only signatures and high-level reactive composition (Mono.map/flatMap, handling empty → 404, input validation producing 400).

**Review checkpoint:** Pick the exact signatures to implement in coding. If these differ from existing project conventions, adjust to match project styles.

---

## Step 3 — Implement controller method (coding phase)

**Goal:** Implement the controller method that implements BooksApi.getBookByAuthor and delegates to BookService without blocking.

**Files to edit:** edit F1 (controller) — precise path confirmed in Step 1.

**What to change (textual snippets):**

- Add input validation for `author` (blank or length > 256 → return ResponseEntity.badRequest()).
- Delegate to BookService (service method chosen in Step 2) and map result into ResponseEntity.ok(bookResponse). If empty, return ResponseEntity.notFound().build().
- No @GetMapping additions — implement the generated interface method.

**Before (conceptual):**

```java
// in BooksController implements BooksApi
@Override
public Mono<ResponseEntity<BookResponse>> getBookByAuthor(String author) {
    // TODO: implement
}
```

**After (intended snippet):**

```java
@Override
public Mono<ResponseEntity<BookResponse>> getBookByAuthor(String author) {
    if (author == null || author.isBlank() || author.length() > 256) {
        return Mono.just(ResponseEntity.badRequest().build());
    }

    return bookService.findByAuthor(author)
        .map(book -> ResponseEntity.ok(book))
        .defaultIfEmpty(ResponseEntity.notFound().build());
}
```

**Review checkpoint:** Verify no .block() or .collectList() used; controller method returns Mono<ResponseEntity<BookResponse>> and delegates to BookService.

---

## Step 4 — Implement BookService method (coding phase)

**Goal:** Add the service-layer method that calls CatalogClient.fetchBookByAuthor and maps CatalogBookDto → BookResponse.

**Files to edit:** edit F2 (service) — precise path confirmed in Step 1.

**Intended signature:**

```java
public Mono<BookResponse> findByAuthor(String author);
```

**Intended snippet:**

```java
public Mono<BookResponse> findByAuthor(String author) {
    return catalogClient.fetchBookByAuthor(author)
        .map(dto -> mapper.toBookResponse(dto)); // mapper is existing mapping utility or manual mapping
}
```

**Notes:**
- If CatalogClient returns Mono<CatalogBookDto>, map it to BookResponse. If CatalogClient returns Mono.empty(), propagate empty to controller so controller returns 404.
- Use existing mapping utilities or create a small private mapping method in the service. Keep reactive chain intact.

**Review checkpoint:** Ensure method is reactive, uses constructor-injected CatalogClient, and does not call blocking methods.

---

## Step 5 — Add CatalogClient API method and implementation (coding phase)

**Goal:** Extend CatalogClient interface and CatalogClientImpl to add `fetchBookByAuthor(String author)` which calls `/catalog/books/by-author/{author}` on the existing WebClient.

**Files to edit:** edit F3 (client interface) and F4 (client impl).

**Interface snippet (intended):**

```java
Mono<CatalogBookDto> fetchBookByAuthor(String author);
```

**Implementation snippet (intended):**

```java
@Override
public Mono<CatalogBookDto> fetchBookByAuthor(String author) {
    return webClient.get()
        .uri(uriBuilder -> uriBuilder.path("/catalog/books/by-author/{author}").build(author))
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(CatalogBookDto.class);
}
```

**Notes:**
- Use the existing WebClient instance wired into CatalogClientImpl; do not create a new WebClient.
- Preserve existing error handling conventions (e.g., onStatus mapping) used elsewhere in CatalogClientImpl.

**Review checkpoint:** Confirm implementation follows project's existing webclient patterns (timeouts/headers/error-mapping), and uses reactive bodyToMono.

---

## Step 6 — DTO mapping and CatalogBookDto (coding phase)

**Goal:** Confirm whether CatalogBookDto exists (F5). If missing, add a small DTO matching the existing catalog response shape required to map to BookResponse. If it exists, ensure mapping logic maps fields (bookId, title, author).

**If CatalogBookDto missing — intended snippet:**

```java
public class CatalogBookDto {
    private String bookId;
    private String title;
    private String author;
    // getters/setters (or Lombok @Data)
}
```

**Mapping (service private method):**

```java
private BookResponse toBookResponse(CatalogBookDto dto) {
    return new BookResponse().bookId(dto.getBookId()).title(dto.getTitle()).author(dto.getAuthor());
}
```

**Review checkpoint:** Ensure no new public API model is created; BookResponse is reused for controller responses.

---

## Step 7 — Unit testing (unit_testing phase — NOT in this coding phase)

**Goal:** In the unit_testing phase, add tests that:
- Mock CatalogClient.fetchBookByAuthor to return a CatalogBookDto and assert the controller returns 200 with the BookResponse body (use WebTestClient or direct controller invocation with StepVerifier depending on existing test patterns).
- Test blank author and >256 length return 400.
- Test empty Mono from CatalogClient leads to 404.

**Suggested test responsibilities (to be implemented by unit_testing phase):**
- Use JUnit5 + Reactor StepVerifier where the project uses direct controller invocation; if the codebase uses WebTestClient for controllers, prefer that.
- Achieve ≥90% line coverage for the changed controller class per harness gate.

**Review checkpoint (unit_testing phase):** Ensure tests assert response body fields equal expected values and that no blocking occurs in implementation.

---

## Step 8 — Validation (manual)

**Goal:** Manually validate acceptance criteria against the running service (after coding and tests are merged).

**Suggested checklist:**
- GET /books/by-author/{author} returns 200 + BookResponse when CatalogClient returns a matching book.
- Blank author → 400. Author >256 chars → 400.
- When CatalogClient returns empty → 404.
- Controller method signature is Mono<ResponseEntity<BookResponse>> and implements BooksApi.getBookByAuthor.
- No usages of .block() or .collectList() in the modified files.

---

## Step 9 — Convention drift check (final code review step)

**Goal:** Review changed files against .github/copilot-instructions.md and style rules (constructor injection, SLF4J, reactive patterns). Do not auto-fix; list any drift for the reviewer.

**Suggested prompt:**

> Compare the modified files (IDs: F1-F4, F5 if added) to .github/copilot-instructions.md and the project's Java conventions. List any style or convention drift (constructor injection, logging usage, package placement, naming conventions) and suggested fixes.

**Review checkpoint:** Address any convention drift before opening PR.

---

## Done criteria (before opening a PR for the coding phase)

- All production code changes are under src/main/** only and confined to the Impacted Files list.
- Controller implements BooksApi.getBookByAuthor and returns Mono<ResponseEntity<BookResponse>> (AC1, AC7).
- Controller delegates to BookService (AC2).
- BookService uses CatalogClient.fetchBookByAuthor (AC3) and mapping is reactive (AC4).
- Blank author and >256 length return 400; empty catalog result → 404 (AC5).
- No changes to generated OpenAPI or generated *-openapi-code modules.
- No blocking calls (.block(), .collectList()) present in modified files.
- StepVerifier-based unit tests and coverage are produced in the subsequent unit_testing phase (AC6).

---

# Implementation notes for developer (summary of exact method signatures and snippets to implement in coding phase)

- Controller method (in F1):

```java
@Override
public Mono<ResponseEntity<BookResponse>> getBookByAuthor(String author) { ... }
```

- Service method (in F2):

```java
public Mono<BookResponse> findByAuthor(String author);
```

- CatalogClient interface (F3):

```java
Mono<CatalogBookDto> fetchBookByAuthor(String author);
```

- CatalogClientImpl (F4) implementation sketch:

```java
public Mono<CatalogBookDto> fetchBookByAuthor(String author) {
    return webClient.get()
        .uri("/catalog/books/by-author/{author}", author)
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(CatalogBookDto.class);
}
```

- Mapping: CatalogBookDto -> BookResponse: map bookId,title,author fields.

---

Plan written to /home/runner/work/sample-book-service/sample-book-service/service/.harness/prompt-steps.md

To execute: follow the numbered steps. Step 1 must be run first to confirm exact paths and adjust IDs before making code edits.

## --- EXECUTION RECORD (appended by harness) ---
- timestamp: 2026-08-11T12:58:00
- phase: coding
- approved impacted files: ['src/main/java/.../client/CatalogClient.java', 'src/main/java/.../client/impl/CatalogClientImpl.java', 'src/main/java/.../controller/BooksController.java', 'src/main/java/.../model/CatalogBookDto.java', 'src/main/java/.../service/BookService.java']
- actually touched: ['sample-book-service-application/src/main/java/com/example/book/controller/BookController.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookService.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java']
- ⚠ SCOPE ADDITION (touched, not in approved plan): ['sample-book-service-application/src/main/java/com/example/book/controller/BookController.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookService.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java']
  -> review this scope change before approving the coding phase.
- review status: APPROVED by human at 2026-08-11T12:58:00
