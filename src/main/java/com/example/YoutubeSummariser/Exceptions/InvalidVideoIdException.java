package com.example.YoutubeSummariser.Exceptions;

public class InvalidVideoIdException extends RuntimeException {
    public InvalidVideoIdException(String message) {
        super(message);
    }
}
