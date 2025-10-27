package com.example.YoutubeSummariser.Model;

public class VideoMetadata {
    private final String videoTitle;
    private final String videoId;
    private final String videoUrl;

    public VideoMetadata(String videoTitle,
                         String videoId,
                         String videoUrl){
        this.videoTitle = videoTitle;
        this.videoId = videoId;
        this.videoUrl = videoUrl;
    }

    public String getVideoId() {
        return videoId;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public String getVideoUrl() {
        return videoUrl;
    }
}
