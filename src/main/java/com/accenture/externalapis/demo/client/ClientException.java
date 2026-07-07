package com.accenture.externalapis.demo.client;

import org.springframework.http.HttpStatusCode;

public class ClientException extends RuntimeException {

    private final HttpStatusCode statusCode;

    public ClientException(String message)
    {
        super(message);
        this.statusCode = null;
    }

    public ClientException(String message, Throwable cause)
    {
        super(message,cause);
        this.statusCode = null;
    }

    public ClientException(String message, HttpStatusCode statusCode)
    {
        super(message);
        this.statusCode = statusCode;
    }

    public ClientException(String message, HttpStatusCode statusCode, Throwable cause)
    {
        super(message,cause);
        this.statusCode = statusCode;
    }

    public HttpStatusCode getStatusCode()
    {
        return statusCode;
    }

}
