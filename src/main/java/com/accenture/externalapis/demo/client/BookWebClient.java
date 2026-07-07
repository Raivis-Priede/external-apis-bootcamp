package com.accenture.externalapis.demo.client;

import com.accenture.externalapis.demo.dto.BookDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.awt.print.Book;
import java.util.List;

// This is an interface - implement it in BookWebClientImpl using WebClient
// (reactive/async calls) to talk to the external book service.
public interface BookWebClient {

    Mono<BookDto> getBookAsync(Long id);

    Flux<BookDto> getAllBooksAsync();

    Mono<List<BookDto>> getBooksInParallel(Long id1, Long id2);
}
