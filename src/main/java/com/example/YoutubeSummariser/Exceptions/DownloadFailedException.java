package com.example.YoutubeSummariser.Exceptions;

public class DownloadFailedException extends RuntimeException {
    public DownloadFailedException(String message) {
        super(message);
    }
}
