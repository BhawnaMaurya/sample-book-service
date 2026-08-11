package com.example.book;

import com.example.book.model.CatalogBookDto;
import com.example.book.service.BookServiceImpl;
import com.example.book.webclient.CatalogClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

/**
 * Reactive unit test using StepVerifier (no .block()).
 * Shows the happy-path assertion the harness's generated tests should follow.
 */
@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void getBook_returnsMappedResponse() {
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B1");
        dto.setTitle("Reactive Spring");
        dto.setAuthor("J. Doe");
        when(catalogClient.fetchBook("B1")).thenReturn(Mono.just(dto));

        StepVerifier.create(bookService.getBook("B1"))
                .expectNextMatches(r ->
                        r.getBookId().equals("B1")
                        && r.getTitle().equals("Reactive Spring")
                        && r.getAuthor().equals("J. Doe"))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_withValidAuthor_returnsMappedResponse() {
        String author = "J. Doe";
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B1");
        dto.setTitle("Reactive Spring");
        dto.setAuthor(author);
        when(catalogClient.fetchBookByAuthor(author)).thenReturn(Mono.just(dto));

        StepVerifier.create(bookService.getBookByAuthor(author))
                .expectNextMatches(r ->
                        r.getBookId().equals("B1")
                        && r.getTitle().equals("Reactive Spring")
                        && r.getAuthor().equals(author))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_withBlankAuthor_returnsError() {
        StepVerifier.create(bookService.getBookByAuthor("  "))
                .expectErrorMatches(e -> e instanceof IllegalArgumentException 
                    && e.getMessage().contains("Author must be provided"))
                .verify();
    }

    @Test
    void getBookByAuthor_withNullAuthor_returnsError() {
        StepVerifier.create(bookService.getBookByAuthor(null))
                .expectErrorMatches(e -> e instanceof IllegalArgumentException 
                    && e.getMessage().contains("Author must be provided"))
                .verify();
    }

    @Test
    void getBookByAuthor_withEmptyAuthor_returnsError() {
        StepVerifier.create(bookService.getBookByAuthor(""))
                .expectErrorMatches(e -> e instanceof IllegalArgumentException 
                    && e.getMessage().contains("Author must be provided"))
                .verify();
    }

    @Test
    void getBookByAuthor_withAuthorExceedingMaxLength_returnsError() {
        String longAuthor = "a".repeat(257);
        StepVerifier.create(bookService.getBookByAuthor(longAuthor))
                .expectErrorMatches(e -> e instanceof IllegalArgumentException 
                    && e.getMessage().contains("at most 256 characters"))
                .verify();
    }

    @Test
    void getBookByAuthor_withAuthorAtMaxLength_succeeds() {
        String maxAuthor = "a".repeat(256);
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B2");
        dto.setTitle("Book Title");
        dto.setAuthor(maxAuthor);
        when(catalogClient.fetchBookByAuthor(maxAuthor)).thenReturn(Mono.just(dto));

        StepVerifier.create(bookService.getBookByAuthor(maxAuthor))
                .expectNextMatches(r -> r.getBookId().equals("B2"))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_whenCatalogReturnsEmpty_returnsEmpty() {
        String author = "Unknown Author";
        when(catalogClient.fetchBookByAuthor(author)).thenReturn(Mono.empty());

        StepVerifier.create(bookService.getBookByAuthor(author))
                .verifyComplete();
    }

    @Test
    void getBookByAuthor_withUtf8Author_succeeds() {
        String author = "José García";
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B3");
        dto.setTitle("Spanish Book");
        dto.setAuthor(author);
        when(catalogClient.fetchBookByAuthor(author)).thenReturn(Mono.just(dto));

        StepVerifier.create(bookService.getBookByAuthor(author))
                .expectNextMatches(r -> r.getAuthor().equals(author))
                .verifyComplete();
    }
}
