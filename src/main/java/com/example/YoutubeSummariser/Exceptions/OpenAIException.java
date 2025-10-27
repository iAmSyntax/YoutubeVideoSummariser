package com.example.YoutubeSummariser.Exceptions;

public class OpenAIException extends RuntimeException {
    public OpenAIException(String message, Throwable cause) {
        super(message, cause);
    }
}
