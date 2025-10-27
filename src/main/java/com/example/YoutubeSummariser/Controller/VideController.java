package com.example.YoutubeSummariser.Controller;

import com.example.YoutubeSummariser.Services.OpenAIService.Implementation.OpenAIService;
import com.example.YoutubeSummariser.Services.TranscriptionEmbeddingsStorage.Implementation.TranscriptionEmbeddingsStorageService;
import com.example.YoutubeSummariser.Services.WhisperTranscriptionService.Implementation.WhisperTranscriptionService;
import com.example.YoutubeSummariser.Services.YoutubeDataService.Implementation.YoutubeService;
import com.example.YoutubeSummariser.Services.YtDlpService.Implementation.YtDlpService;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Scope("prototype")
public class VideController {

    private final YoutubeService youtubeService;
    private final YtDlpService ytDlpService;
    private final WhisperTranscriptionService whisperTranscriptionService;
    private final TranscriptionEmbeddingsStorageService transcriptionEmbeddingsStorageService;
    private final OpenAIService openAIService;

    public VideController(YoutubeService youtubeService,
                          YtDlpService ytDlpService,
                          WhisperTranscriptionService whisperTranscriptionService,
                          TranscriptionEmbeddingsStorageService transcriptionEmbeddingsStorageService, OpenAIService openAIService
    ){
        this.youtubeService = youtubeService;
        this.ytDlpService = ytDlpService;
        this.whisperTranscriptionService = whisperTranscriptionService;
        this.transcriptionEmbeddingsStorageService = transcriptionEmbeddingsStorageService;
        this.openAIService = openAIService;
    }

    @GetMapping("/SummariseVideo")
    public String getTitle(@RequestParam String VideoURL) {
        var videoMetadata = youtubeService.getVideoMetadata(VideoURL);
        ytDlpService.downloadAudio(videoMetadata);
        whisperTranscriptionService.downloadVideoTranscripts(videoMetadata);
        transcriptionEmbeddingsStorageService.storeTranscripts(videoMetadata.getVideoId());
        return openAIService.summariseVideoTranscripts(videoMetadata.getVideoId());
    }

}
