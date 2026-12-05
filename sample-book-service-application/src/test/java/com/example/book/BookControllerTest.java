package com.example.book;

import com.example.book.controller.BookController;
import com.example.book.model.BookResponse;
import com.example.book.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Reactive controller unit test using StepVerifier (no .block()).
 * Tests the getBookByAuthor endpoint integration.
 */
@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    @Test
    void getBookById_withValidId_returnsOkWithBook() {
        BookResponse book = new BookResponse("B1", "Reactive Spring", "J. Doe");
        when(bookService.getBook("B1")).thenReturn(Mono.just(book));

        StepVerifier.create(bookController.getBookById("B1"))
                .expectNextMatches(response ->
                        response.getStatusCode() == HttpStatus.OK
                        && response.getBody().getBookId().equals("B1")
                        && response.getBody().getTitle().equals("Reactive Spring")
                        && response.getBody().getAuthor().equals("J. Doe"))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_withValidAuthor_returnsOkWithBook() {
        BookResponse book = new BookResponse("B1", "Reactive Spring", "J. Doe");
        when(bookService.getBookByAuthor("J. Doe")).thenReturn(Mono.just(book));

        StepVerifier.create(bookController.getBookByAuthor("J. Doe"))
                .expectNextMatches(response ->
                        response.getStatusCode() == HttpStatus.OK
                        && response.getBody().getBookId().equals("B1")
                        && response.getBody().getTitle().equals("Reactive Spring")
                        && response.getBody().getAuthor().equals("J. Doe"))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_whenNotFound_returnsNotFound() {
        when(bookService.getBookByAuthor("Unknown Author")).thenReturn(Mono.empty());

        StepVerifier.create(bookController.getBookByAuthor("Unknown Author"))
                .expectNextMatches(response ->
                        response.getStatusCode() == HttpStatus.NOT_FOUND
                        && response.getBody() == null)
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_withBlankAuthor_returnsBadRequest() {
        IllegalArgumentException error = new IllegalArgumentException(
            "Author must be provided, non-blank, and at most 256 characters");
        when(bookService.getBookByAuthor("  ")).thenReturn(Mono.error(error));

        StepVerifier.create(bookController.getBookByAuthor("  "))
                .expectErrorMatches(e ->
                        e instanceof ResponseStatusException
                        && ((ResponseStatusException) e).getStatusCode() == HttpStatus.BAD_REQUEST
                        && e.getMessage().contains("Author must be provided"))
                .verify();
    }

    @Test
    void getBookByAuthor_withNullAuthor_returnsBadRequest() {
        IllegalArgumentException error = new IllegalArgumentException(
            "Author must be provided, non-blank, and at most 256 characters");
        when(bookService.getBookByAuthor(null)).thenReturn(Mono.error(error));

        StepVerifier.create(bookController.getBookByAuthor(null))
                .expectErrorMatches(e ->
                        e instanceof ResponseStatusException
                        && ((ResponseStatusException) e).getStatusCode() == HttpStatus.BAD_REQUEST)
                .verify();
    }

    @Test
    void getBookByAuthor_withEmptyAuthor_returnsBadRequest() {
        IllegalArgumentException error = new IllegalArgumentException(
            "Author must be provided, non-blank, and at most 256 characters");
        when(bookService.getBookByAuthor("")).thenReturn(Mono.error(error));

        StepVerifier.create(bookController.getBookByAuthor(""))
                .expectErrorMatches(e ->
                        e instanceof ResponseStatusException
                        && ((ResponseStatusException) e).getStatusCode() == HttpStatus.BAD_REQUEST)
                .verify();
    }

    @Test
    void getBookByAuthor_withAuthorExceedingMaxLength_returnsBadRequest() {
        String longAuthor = "a".repeat(257);
        IllegalArgumentException error = new IllegalArgumentException(
            "Author must be provided, non-blank, and at most 256 characters");
        when(bookService.getBookByAuthor(longAuthor)).thenReturn(Mono.error(error));

        StepVerifier.create(bookController.getBookByAuthor(longAuthor))
                .expectErrorMatches(e ->
                        e instanceof ResponseStatusException
                        && ((ResponseStatusException) e).getStatusCode() == HttpStatus.BAD_REQUEST
                        && e.getMessage().contains("at most 256 characters"))
                .verify();
    }

    @Test
    void getBookByAuthor_withAuthorAtMaxLength_returnsOk() {
        String maxAuthor = "a".repeat(256);
        BookResponse book = new BookResponse("B2", "Book Title", maxAuthor);
        when(bookService.getBookByAuthor(maxAuthor)).thenReturn(Mono.just(book));

        StepVerifier.create(bookController.getBookByAuthor(maxAuthor))
                .expectNextMatches(response ->
                        response.getStatusCode() == HttpStatus.OK
                        && response.getBody().getAuthor().equals(maxAuthor))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_withUtf8Author_returnsOk() {
        BookResponse book = new BookResponse("B3", "Spanish Book", "José García");
        when(bookService.getBookByAuthor("José García")).thenReturn(Mono.just(book));

        StepVerifier.create(bookController.getBookByAuthor("José García"))
                .expectNextMatches(response ->
                        response.getStatusCode() == HttpStatus.OK
                        && response.getBody().getAuthor().equals("José García"))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_delegatesToService() {
        BookResponse book = new BookResponse("B4", "Title", "Author Name");
        when(bookService.getBookByAuthor("Author Name")).thenReturn(Mono.just(book));

        bookController.getBookByAuthor("Author Name");

        org.mockito.Mockito.verify(bookService).getBookByAuthor("Author Name");
    }
}
