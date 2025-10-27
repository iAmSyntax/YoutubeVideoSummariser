package com.example.YoutubeSummariser.Exceptions;

public class InvalidYouTubeUrlException extends RuntimeException{
    public InvalidYouTubeUrlException(String message) {
        super(message);
    }
}
