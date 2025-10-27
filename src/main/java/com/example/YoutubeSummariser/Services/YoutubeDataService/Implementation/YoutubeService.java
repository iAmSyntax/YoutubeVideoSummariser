package com.example.YoutubeSummariser.Services.YoutubeDataService.Implementation;

import com.example.YoutubeSummariser.Exceptions.InvalidVideoIdException;
import com.example.YoutubeSummariser.Exceptions.InvalidYouTubeUrlException;
import com.example.YoutubeSummariser.Exceptions.VideoNotFoundException;
import com.example.YoutubeSummariser.Model.VideoMetadata;
import com.example.YoutubeSummariser.Services.YoutubeDataService.IYoutubeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.example.YoutubeSummariser.Constants.YoutubeConstants.YoutubeApiBase;

@Service
@Scope("prototype")
public class YoutubeService implements IYoutubeService {

    private static final Logger logger = LoggerFactory.getLogger(YoutubeService.class);

    private static final Pattern YOUTUBE_REGEX = Pattern.compile(
            "^(https?://)?(www\\.)?(youtube\\.com|youtu\\.?be)/.+$"
    );

    private static final Pattern YOUTUBE_VIDEO_ID = Pattern.compile(
            "(?<=v=|v/|vi/|vi/|e/|embed/|shorts/|youtu\\.be/|/v/|/embed/|/shorts/)([a-zA-Z0-9_-]{11})"
    );

    private static final Pattern YOUTUBE_SHORTS_REGEX = Pattern.compile(
            "^(https?://)?(www\\.)?youtube\\.com/shorts/[a-zA-Z0-9_-]{11}$"
    );

    private final RestTemplate _restTemplate;

    public YoutubeService(RestTemplate restTemplate) {
        _restTemplate = restTemplate;
    }

    public VideoMetadata getVideoMetadata(String videoURL) {
        logger.info("Getting video metadata for url - {}", videoURL);
        ValidateYoutubeURLStructure(videoURL);
        String videoId = ExtractVideoID(videoURL);

        if (videoId == null || videoId.isEmpty()) {
           throw new InvalidVideoIdException("The Video id cannot be null or empty");
        }

        String videoTitle = getTitle(videoId);
        logger.info("Successfully retrieved the video metadata of video URL: {}", videoURL);

        return new VideoMetadata(
                                    videoTitle,
                                    videoId,
                                    videoURL
                                );
    }

    private String getTitle(String videoId){

        String uri = UriComponentsBuilder
                .fromUriString(YoutubeApiBase)
                .queryParam("part","snippet")
                .queryParam("id", videoId)
                .queryParam("key", System.getenv("Youtube_API_KEY"))
                .toUriString();

        try {
            var videoMetadataBody = _restTemplate.getForObject(uri, String.class);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(videoMetadataBody);
            JsonNode items = root.path("items");

            if (items.isEmpty()) {
                throw new VideoNotFoundException("The video url contains either fake video id or access for video is denied Video Id: "+videoId);
            }

            return items.get(0).path("snippet").path("title").asText();

        } catch (Exception ex) {
            throw new RuntimeException("Failed to parse YouTube API response", ex);
        }
    }

    private String ExtractVideoID(String videoURL) {
        Matcher matcher = YOUTUBE_VIDEO_ID.matcher(videoURL);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }

    private void ValidateYoutubeURLStructure(String videoURL) {
        if (videoURL == null || videoURL.trim().isEmpty()){
            throw new InvalidYouTubeUrlException("Youtube URL cannot not be null or empty");
        }

        if (!YOUTUBE_REGEX.matcher(videoURL).matches()){
            throw new InvalidYouTubeUrlException("The URL Provided doesn't fit the youtube url format");
        }
    }
}
