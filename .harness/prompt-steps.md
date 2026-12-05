# Plan for: BOOK-1: Add "get book by author" endpoint

**Source:** get-book-by-author-context-260811-132208.md + .github/copilot-instructions.md  
**Stack:** Backend (Spring Boot microservice, WebFlux/Reactor)  
**Total steps:** 7  
**Unresolved clarifications:** None  
**Phase:** coding (production source only; tests in unit_testing phase)

---

## Before you execute any step

1. **Keep the context file attached throughout.** Re-attach `get-book-by-author-context-260811-132208.md` after any session restart.

2. **.github/copilot-instructions.md is auto-loaded** by Copilot when present in the repo. You don't need to attach it manually. If team coding conventions are not being applied to the generated code, verify the file exists and that VS Code setting `github.copilot.chat.codeGeneration.useInstructionFiles` is enabled.

3. **Coding phase only.** This plan produces ONLY production source under `src/main/**`. Do NOT write any test files (`.java` under `src/test/`). Unit tests and coverage validation are in the separate unit_testing phase.

4. **Execute steps in one Copilot Chat session when possible.** If you restart, paste this plan back into the new chat alongside `get-book-by-author-context-260811-132208.md`.

5. **Confirm Copilot reads current file contents.** When a step asks Copilot to modify a file, confirm the response references actual function names and imports from the file. If it guesses, ask Copilot to read the file first.

6. **Record the Impacted Files block after Step 1.** Later steps refer to files by ID (F1, F2, …). Fill the block after Step 1 confirms the file set.

---

## Pre-flight

The plan assumes:

1. **Stack:** Backend uses Spring Boot 3.x with Spring WebFlux and Project Reactor. The controller implements the generated `BooksApi` interface (no `@RequestMapping` annotations in the controller). The service delegates to `CatalogClient`. All returns are `Mono`-based; no `.block()` or `.collectList()` anywhere.

2. **Behaviour preservation:** The existing `/books/{bookId}` endpoint (`getBookById`) is unchanged and remains functional. All existing code and tests remain in place.

3. **Non-functional handling:** Timeouts, retries, rate limiting, and resilience policies are owned by infrastructure (not in scope for this story). This plan does not add timeout or retry code; infrastructure owns those.

4. **Interface already exists:** The `BooksApi.getBookByAuthor(String author)` method is already declared in the generated interface. The controller will implement it; no OpenAPI spec or generated module editing is in scope.

If any of these assumptions are wrong, stop and revise the context file before proceeding.

---

## Impacted Files

| ID | Path | Role |
|----|------|------|
| F1 | `sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java` | Client interface; add fetchBookByAuthor method signature |
| F2 | `sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java` | Client implementation; add fetchBookByAuthor implementation calling `/catalog/books/by-author/{author}` |
| F3 | `sample-book-service-application/src/main/java/com/example/book/service/BookService.java` | Service interface; add getBookByAuthor method signature |
| F4 | `sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java` | Service implementation; add getBookByAuthor business logic with validation |
| F5 | `sample-book-service-application/src/main/java/com/example/book/controller/BookController.java` | Controller; implement the BooksApi.getBookByAuthor method, map service result to ResponseEntity |

---

## Step 1 — Confirm affected files and inventory

**Goal:** Confirm the five files listed above are the correct production sources to modify, and that no additional files (config, schema, seed data) are required for this story.

**Suggested prompt:**

> We are adding a reactive GET endpoint `GET /books/by-author/{author}` to a Spring Boot microservice.
>
> The implementation touches these files:
> - sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java (interface)
> - sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java (implementation)
> - sample-book-service-application/src/main/java/com/example/book/service/BookService.java (interface)
> - sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java (implementation)
> - sample-book-service-application/src/main/java/com/example/book/controller/BookController.java (controller)
>
> Confirm: are these the correct files to modify? Are any other files required (application.yml config, schema changes, seed data, migration scripts)? Do not suggest changes yet — just confirm the file set and list any files the seed missed.

**Review checkpoint:** 
- Copilot confirms the five listed files and finds no additional files required (no config changes, no schema, no seed data)
- If Copilot identifies additional files (e.g., configuration, validators), add them to the Impacted Files block above with new IDs (F6, F7, …)
- If Copilot suggests modifications to the generated module or OpenAPI spec, reject and clarify that those are out of scope for this story

---

## Step 2 — Add method signature to CatalogClient interface (F1)

**Goal:** Add the reactive method signature `fetchBookByAuthor(String author)` to the `CatalogClient` interface, mirroring the existing `fetchBook(String bookId)` method.

**Suggested prompt:**

> Edit F1 (CatalogClient interface). Add a new method signature:
>
> ```java
> Mono<CatalogBookDto> fetchBookByAuthor(String author);
> ```
>
> Place it after the existing `fetchBook` method. Do not modify the existing method. Do not add any implementation or annotations (this is an interface, not an implementation).

**Review checkpoint:**
- Only the new method signature is added
- The existing `fetchBook` method is unchanged
- No implementation code is added to the interface

---

## Step 3 — Implement fetchBookByAuthor in CatalogClientImpl (F2)

**Goal:** Add the reactive implementation of `fetchBookByAuthor` to `CatalogClientImpl`, calling the catalog endpoint `/catalog/books/by-author/{author}`.

**Suggested prompt:**

> Edit F2 (CatalogClientImpl). Add a new method that implements CatalogClient.fetchBookByAuthor:
>
> - Method signature: `public Mono<CatalogBookDto> fetchBookByAuthor(String author)`
> - Calls `this.webClient.get().uri("/catalog/books/by-author/{author}", author).retrieve().bodyToMono(CatalogBookDto.class)`
> - Logs at INFO level with a message including the author value (for debugging)
> - Returns the Mono directly (no .block() or other blocking operators)
> - Follow the same pattern as the existing fetchBook method
>
> Do not modify the existing `fetchBook` method. Place the new method after it.

**Review checkpoint:**
- The method has the correct signature and returns `Mono<CatalogBookDto>`
- The URI template is `/catalog/books/by-author/{author}` with the author parameter passed correctly
- Logging is present and uses parameterised format (e.g., `log.info("...", author)`)
- No `.block()` or blocking operators are used
- The existing `fetchBook` method is unchanged

---

## Step 4 — Add method signature to BookService interface (F3)

**Goal:** Add the reactive method signature `getBookByAuthor(String author)` to the `BookService` interface, mirroring the existing `getBook(String bookId)` method.

**Suggested prompt:**

> Edit F3 (BookService interface). Add a new method signature:
>
> ```java
> Mono<BookResponse> getBookByAuthor(String author);
> ```
>
> Place it after the existing `getBook` method. Do not modify the existing method. Do not add any implementation or annotations.

**Review checkpoint:**
- Only the new method signature is added
- The existing `getBook` method is unchanged
- No implementation code is added to the interface

---

## Step 5 — Implement getBookByAuthor in BookServiceImpl (F4)

**Goal:** Add the reactive implementation of `getBookByAuthor` to `BookServiceImpl`. This method will validate the author input, call `CatalogClient.fetchBookByAuthor(author)`, map the result to `BookResponse`, and handle edge cases (blank, > 256 chars, no match).

**Suggested prompt:**

> Edit F4 (BookServiceImpl). Add a new method that implements BookService.getBookByAuthor with this logic:
>
> **Validation:**
> - If author is null, empty, or contains only whitespace, return `Mono.error(new IllegalArgumentException("author must not be blank"))`
> - If author length > 256 characters, return `Mono.error(new IllegalArgumentException("author must not exceed 256 characters"))`
> 
> **Happy path:**
> - If validation passes, call `this.catalogClient.fetchBookByAuthor(author)`
> - Map the result to `BookResponse` using the dto fields (dto.getBookId(), dto.getTitle(), dto.getAuthor()), same pattern as the existing getBook method
> - If the Mono is empty (no result from catalog), return `Mono.empty()`
>
> **Implementation notes:**
> - Use `.flatMap()` to compose the catalog call with validation
> - Log at INFO level with the author value when the method is called
> - Return Mono directly; no .block(), no .collectList()
> - Follow the same reactive patterns as the existing getBook method
>
> Place the new method after the existing `getBook` implementation. Do not modify the existing method.

**Review checkpoint:**
- The method has the correct signature: `public Mono<BookResponse> getBookByAuthor(String author)`
- Validation errors return `Mono.error(...)` with clear messages
- The catalog client method is called via `.flatMap()` (not `.map()` or `.subscribe()`)
- The result is mapped to `BookResponse` with the same pattern as `getBook`
- Empty catalog results return `Mono.empty()` (not an error)
- Logging is present and includes the author value
- No `.block()` or other blocking operators are used
- The existing `getBook` method is unchanged

---

## Step 6 — Implement getBookByAuthor in BookController (F5)

**Goal:** Implement the `BooksApi.getBookByAuthor` method in the `BookController`. This method will delegate to the service, handle validation and not-found errors, and return the appropriate HTTP status codes.

**Suggested prompt:**

> Edit F5 (BookController). Implement the BooksApi.getBookByAuthor method:
>
> **Method signature:**
> ```java
> @Override
> public Mono<ResponseEntity<BookResponse>> getBookByAuthor(String author)
> ```
>
> **Logic:**
> - Log at INFO level: "Request received getBookByAuthor author:{author}"
> - Call `this.bookService.getBookByAuthor(author)`
> - Use `.map(ResponseEntity::ok)` to wrap the result in a 200 OK response
> - To handle the empty case (no match), add `.switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))`
> - To handle validation errors (IllegalArgumentException from the service), use `.onErrorMap()` to convert:
>   - IllegalArgumentException → wrap it so the @ControllerAdvice handler returns 400 Bad Request
> - Do NOT use @GetMapping or @RequestMapping annotations (the method implements the interface which already has @GetMapping)
> - Return Mono<ResponseEntity<BookResponse>> directly; no .block()
>
> Follow the same pattern as the existing getBookById method. Place the new method after getBookById.

**Review checkpoint:**
- The method has the correct signature and `@Override` annotation
- Logging is present with the author value
- The service method is called and the result is mapped to `ResponseEntity.ok(...)`
- Empty (no match) returns `ResponseEntity.notFound().build()` (404)
- Validation errors are properly handled to return 400
- No `@GetMapping` or `@RequestMapping` annotations are added to the controller method
- No `.block()` or other blocking operators are used
- The existing `getBookById` method is unchanged

---

## Step 7 — Validate against reactive and API design conventions

**Goal:** Review the changes against the team's reactive-controller, reactive-webclient, and API design conventions to ensure alignment with .github/copilot-instructions.md.

**Suggested prompt:**

> Review all the changes made to F1, F2, F3, F4, and F5 against the conventions in .github/copilot-instructions.md. Check for:
>
> **Reactive patterns:**
> - All methods return Mono (never List, never blocking)
> - No .block(), .collectList(), or Thread.sleep()
> - Proper use of .map(), .flatMap(), .switchIfEmpty(), .onErrorMap()
> - Constructor injection with private final fields
>
> **Controller patterns:**
> - No business logic in the controller; all logic is in the service
> - No @GetMapping or @RequestMapping annotations (interface provides them)
> - Logging at INFO level at request entry
>
> **Client patterns:**
> - WebClient used correctly for the HTTP call
> - No service-level retry or timeout code (infrastructure owns retries)
> - Logging at INFO level
>
> **Naming conventions:**
> - Method names follow camelCase (getBookByAuthor, fetchBookByAuthor)
> - No violations of the service/client/controller layer boundaries
>
> **Error handling:**
> - Validation errors result in IllegalArgumentException (not returned as a status code in the method)
> - Not-found handled by Mono.empty() → 404 in the controller
> - Upstream errors propagated as Mono.error()
>
> List any deviations from conventions or any drift from the patterns in .github/copilot-instructions.md. Do NOT fix them here — the developer will decide whether to address them. Describe each deviation, why it matters, and how to fix it.

**Review checkpoint:**
- Copilot identifies no major deviations from reactive or API design patterns
- If Copilot finds deviations, document them but do not fix yet (the developer will decide on priority)
- If critical deviations exist (e.g., blocking calls, missing validation), loop back to the relevant earlier step to fix them

---

## Done criteria

Before the unit_testing phase begins:

- [ ] **AC1:** GET /books/by-author/{author} endpoint is implemented in BookController, returns `Mono<ResponseEntity<BookResponse>>`
- [ ] **AC2:** Controller delegates to BookService via `bookService.getBookByAuthor(author)`. No blocking operations in the call chain (no `.block()`, `.collectList()`, etc.).
- [ ] **AC3:** Lookup goes through `CatalogClient.fetchBookByAuthor(author)`. No direct HTTP calls in controller or service layer.
- [ ] **AC4:** Reactive patterns followed throughout. Mono composition with `.map()`, `.flatMap()`, `.switchIfEmpty()`, `.onErrorMap()`. No blocking operators.
- [ ] **AC5:** Blank/empty author returns 400 Bad Request (via IllegalArgumentException in service → error handler). Author > 256 chars returns 400. No match (empty Mono from catalog) returns 404.
- [ ] **AC7:** Controller implements the existing `BooksApi.getBookByAuthor` interface method. No `@GetMapping` or `@RequestMapping` annotations added to the controller method. Generated module and OpenAPI spec are unmodified.
- [ ] No test files were written (tests are in the unit_testing phase)
- [ ] No OpenAPI spec or generated module files were edited
- [ ] All changed production files compile without errors (local `mvn clean compile` succeeds)

---

## Next: unit_testing phase

After this plan completes, the unit_testing phase will:
- Write unit tests under `src/test/**` (test classes for BookServiceImpl, BookController, CatalogClientImpl)
- Use JUnit 5 + Reactor StepVerifier
- Mock CatalogClient
- Achieve ≥ 90% line coverage on the changed classes
- Run the tests and verify coverage gate passes

You do NOT write tests in this phase.

## --- EXECUTION RECORD (appended by harness) ---
- timestamp: 2026-08-11T13:26:04
- phase: coding
- approved impacted files: ['`sample-book-service-application/src/main/java/com/example/book/controller/BookController.java`', '`sample-book-service-application/src/main/java/com/example/book/service/BookService.java`', '`sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java`', '`sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java`', '`sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java`']
- actually touched: ['sample-book-service-application/src/main/java/com/example/book/controller/BookController.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookService.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java']
- ⚠ SCOPE ADDITION (touched, not in approved plan): ['sample-book-service-application/src/main/java/com/example/book/controller/BookController.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookService.java', 'sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java', 'sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java']
  -> review this scope change before approving the coding phase.
- review status: APPROVED by human at 2026-08-11T13:26:04

## --- EXECUTION RECORD (appended by harness) ---
- timestamp: 2026-08-11T13:27:37
- phase: coding
- approved impacted files: ['`sample-book-service-application/src/main/java/com/example/book/controller/BookController.java`', '`sample-book-service-application/src/main/java/com/example/book/service/BookService.java`', '`sample-book-service-application/src/main/java/com/example/book/service/BookServiceImpl.java`', '`sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClient.java`', '`sample-book-service-application/src/main/java/com/example/book/webclient/CatalogClientImpl.java`']
- actually touched: ['sample-book-service-application/src/main/java/com/example/book/controller/BookController.java']
- ⚠ SCOPE ADDITION (touched, not in approved plan): ['sample-book-service-application/src/main/java/com/example/book/controller/BookController.java']
  -> review this scope change before approving the coding phase.
- review status: APPROVED by human at 2026-08-11T13:27:37
