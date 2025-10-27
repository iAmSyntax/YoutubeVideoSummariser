package com.example.YoutubeSummariser.Services.YoutubeDataService;

import com.example.YoutubeSummariser.Model.VideoMetadata;

public interface IYoutubeService {
    public VideoMetadata getVideoMetadata(String videoURL);
}