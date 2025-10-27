package com.example.YoutubeSummariser.Services.WhisperTranscriptionService;

import com.example.YoutubeSummariser.Model.VideoMetadata;

public interface IWhisperTranscriptionService {
    public void downloadVideoTranscripts(VideoMetadata videoMetadata);
}
