package com.example.book;

import com.example.book.model.CatalogBookDto;
import com.example.book.webclient.CatalogClientImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Reactive WebClient unit test for CatalogClientImpl.
 * Tests the fetchBookByAuthor method with mocked WebClient.
 */
@ExtendWith(MockitoExtension.class)
class CatalogClientImplTest {

    @Mock
    private WebClient webClient;

    @InjectMocks
    private CatalogClientImpl catalogClient;

    @Test
    void fetchBook_withValidId_returnsCatalogBookDto() {
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B1");
        dto.setTitle("Reactive Spring");
        dto.setAuthor("J. Doe");

        WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec<?> requestHeadersSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = 
            org.mockito.Mockito.mock(WebClient.ResponseSpec.class);

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), anyString())).thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn((WebClient.ResponseSpec) responseSpec);
        when(responseSpec.bodyToMono(CatalogBookDto.class)).thenReturn(Mono.just(dto));

        StepVerifier.create(catalogClient.fetchBook("B1"))
                .expectNextMatches(r ->
                        r.getBookId().equals("B1")
                        && r.getTitle().equals("Reactive Spring")
                        && r.getAuthor().equals("J. Doe"))
                .verifyComplete();
    }

    @Test
    void fetchBookByAuthor_withValidAuthor_returnsCatalogBookDto() {
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B2");
        dto.setTitle("Book by Author");
        dto.setAuthor("Jane Smith");

        WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec<?> requestHeadersSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = 
            org.mockito.Mockito.mock(WebClient.ResponseSpec.class);

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(eq("/catalog/books/by-author/{author}"), eq("Jane Smith")))
            .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn((WebClient.ResponseSpec) responseSpec);
        when(responseSpec.bodyToMono(CatalogBookDto.class)).thenReturn(Mono.just(dto));

        StepVerifier.create(catalogClient.fetchBookByAuthor("Jane Smith"))
                .expectNextMatches(r ->
                        r.getBookId().equals("B2")
                        && r.getTitle().equals("Book by Author")
                        && r.getAuthor().equals("Jane Smith"))
                .verifyComplete();
    }

    @Test
    void fetchBookByAuthor_whenNotFound_returnsEmpty() {
        WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec<?> requestHeadersSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = 
            org.mockito.Mockito.mock(WebClient.ResponseSpec.class);

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), anyString())).thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn((WebClient.ResponseSpec) responseSpec);
        when(responseSpec.bodyToMono(CatalogBookDto.class)).thenReturn(Mono.empty());

        StepVerifier.create(catalogClient.fetchBookByAuthor("Unknown"))
                .verifyComplete();
    }

    @Test
    void fetchBookByAuthor_withUtf8Author_callsCorrectUri() {
        String author = "José García";
        CatalogBookDto dto = new CatalogBookDto();
        dto.setBookId("B3");
        dto.setTitle("Spanish Book");
        dto.setAuthor(author);

        WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec<?> requestHeadersSpec = 
            org.mockito.Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = 
            org.mockito.Mockito.mock(WebClient.ResponseSpec.class);

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(eq("/catalog/books/by-author/{author}"), eq(author)))
            .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn((WebClient.ResponseSpec) responseSpec);
        when(responseSpec.bodyToMono(CatalogBookDto.class)).thenReturn(Mono.just(dto));

        StepVerifier.create(catalogClient.fetchBookByAuthor(author))
                .expectNextMatches(r -> r.getAuthor().equals(author))
                .verifyComplete();
    }
}
