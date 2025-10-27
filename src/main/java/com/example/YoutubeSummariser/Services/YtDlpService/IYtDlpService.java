package com.example.YoutubeSummariser.Services.YtDlpService;

import com.example.YoutubeSummariser.Model.VideoMetadata;

public interface IYtDlpService {
    public void downloadAudio(VideoMetadata videoMetadata);
}
