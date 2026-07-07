package com.accenture.externalapis.demo.client;

import com.accenture.externalapis.demo.config.ExternalServiceProperties;
import com.accenture.externalapis.demo.dto.BookApiResponse;
import com.accenture.externalapis.demo.dto.BookDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.util.List;

@Component
public class BookWebClientImpl implements BookWebClient {

    private WebClient webClient;

    public BookWebClientImpl(WebClient.Builder builder, ExternalServiceProperties properties)
    {
        this.webClient = builder
                .baseUrl(properties.baseUrl())
                .build();
    }
    @Override
    public Mono<BookDto> getBookAsync(Long id)
    {
        return this.webClient.get()
                .uri("/api/books/{id}",id)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class)
                                .defaultIfEmpty("Error details unavailable")
                                .flatMap(body -> Mono.error(new ClientException(
                                        "WebClient Error Response: " + body, response.statusCode()
                                )))
                )
                .bodyToMono(BookApiResponse.class)
                .map(this::mapToDto)
                .onErrorMap(WebClientRequestException.class, e-> new ClientException("External Service Connection Failed Or Timeout", HttpStatus.SERVICE_UNAVAILABLE,e))
                .onErrorMap(WebClientResponseException.class, e-> new ClientException("HTTP Failure Calling External Service", e.getStatusCode(),e));
    }
    @Override
    public Flux<BookDto> getAllBooksAsync()
    {
        return  this.webClient.get()
                .uri("/api/books")
                .retrieve()
                .onStatus(HttpStatusCode::isError, reponse ->
                        Mono.error(new ClientException("Failed to fetch books", reponse.statusCode())))
                .bodyToFlux(BookApiResponse.class)
                .map(this::mapToDto)
                .onErrorMap(WebClientRequestException.class, e-> new ClientException("External Service Connection Failed Or Timeout", HttpStatus.SERVICE_UNAVAILABLE,e))
                .onErrorMap(WebClientResponseException.class, e-> new ClientException("HTTP Failure Calling External Service", e.getStatusCode(),e));
    }
    @Override
    public Mono<List<BookDto>> getBooksInParallel(Long id1, Long id2)
    {
        Mono<BookDto> bookOneMono = getBookAsync(id1);
        Mono<BookDto> bookTwoMono = getBookAsync(id2);

        return Mono.zip(bookOneMono, bookTwoMono)
                .map(tuple -> List.of(tuple.getT1(), tuple.getT2()))
                .onErrorMap(Exception.class,e->{
                    if (e instanceof  ClientException)
                    {
                        return e;
                    }
                    return new ClientException("Parallel fetching failed", HttpStatus.INTERNAL_SERVER_ERROR,e);
                });
    }

    private BookDto mapToDto(BookApiResponse response)
    {
        if (response == null)
        {
            return null;
        }
        return new BookDto(
                response.title(),
                response.author(),
                response.genre(),
                response.price()
        );
    }
}
