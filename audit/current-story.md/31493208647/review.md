VERDICT: PASS

[NOTE]: Implementation meets the story: reactive flow, controller implements BooksApi.getBookByAuthor, delegates to BookService which calls CatalogClient.fetchBookByAuthor, and no blocking calls (.block/.collectList) are present.
[NOTE]: Validation correctly rejects null/blank and authors over 256 chars. Consider using trimmed length for the >256 check if leading/trailing spaces should be ignored.
[NOTE]: Logs include the raw author value; consider adding correlationId to log context per repo logging standards (non-blocking).
