package com.example.YoutubeSummariser.Exceptions;

public class GemmaEmbeddingsFailedException extends RuntimeException {
    public GemmaEmbeddingsFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
