package com.accenture.externalapis.demo.client;

import com.accenture.externalapis.demo.config.ExternalServiceProperties;
import com.accenture.externalapis.demo.dto.BookApiResponse;
import com.accenture.externalapis.demo.dto.BookDto;
import jakarta.annotation.Resource;
import jdk.jshell.spi.ExecutionControl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Component
public class BookRestClientImpl implements BookRestClient{

    private RestClient restClient;

    public BookRestClientImpl(RestClient.Builder builder, ExternalServiceProperties properties)
    {
        this.restClient = builder
                .baseUrl(properties.baseUrl())
                .build();
    }
    @Override
    public BookDto getBook(Long id)
    {
        try
        {
            BookApiResponse response = restClient.get()
                    .uri("/api/books/{id}", id)
                    .retrieve()
                    .body(BookApiResponse.class);
            return mapToDto(response);
        }
        catch (HttpClientErrorException e)
        {
            throw new ClientException("Client Error While Fetching Book ID " + id + ": " + e.getMessage(), e.getStatusCode(),e);
        }
        catch (HttpServerErrorException e)
        {
            throw new ClientException("External Server Error While Fetching Book ID " + id + ": " + e.getMessage(), e.getStatusCode(),e);
        }
        catch (ResourceAccessException e)
        {
            throw new ClientException("External Service Is Unreachable Or Timed Out", HttpStatus.SERVICE_UNAVAILABLE, e);
        }
        catch (Exception e)
        {
            throw new ClientException("An Unexpected Error Occured", HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }
    @Override
    public List<BookDto> getAllBooks()
    {
        try
        {
            BookApiResponse[] responses = restClient.get()
                    .uri("/api/books")
                    .retrieve()
                    .body(BookApiResponse[].class);

            if(responses == null)
            {
                return List.of();
            }
            return Arrays.stream(responses)
                    .map(this::mapToDto)
                    .toList();
        }
        catch (HttpClientErrorException e)
        {
            throw new ClientException("Client Error While Fetching All Books:" + e.getMessage(), e.getStatusCode(),e);
        }
        catch (HttpServerErrorException e)
        {
            throw new ClientException("External Server Error While Fetching All Books ",e.getStatusCode(),e);
        }
        catch (ResourceAccessException e)
        {
            throw new ClientException("External Service Is Unreachable Or Timed Out", HttpStatus.SERVICE_UNAVAILABLE, e);
        }
        catch (Exception e)
        {
            throw new ClientException("An Unexpected Error Occured", HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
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
