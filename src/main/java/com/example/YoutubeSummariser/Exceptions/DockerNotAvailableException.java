package com.example.YoutubeSummariser.Exceptions;

public class DockerNotAvailableException extends RuntimeException {
    public DockerNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
