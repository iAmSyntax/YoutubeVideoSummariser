package com.example.YoutubeSummariser.Services.YtDlpService.Implementation;

import com.example.YoutubeSummariser.Exceptions.DockerNotAvailableException;
import com.example.YoutubeSummariser.Exceptions.DownloadFailedException;
import com.example.YoutubeSummariser.Model.VideoMetadata;
import com.example.YoutubeSummariser.Services.YtDlpService.IYtDlpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Service
@Scope("prototype")
public class YtDlpService implements IYtDlpService {

    private static final String DOWNLOAD_PATH = System.getenv("Download_Path_Audio");
    private static final Logger logger = LoggerFactory.getLogger(YtDlpService.class);

    public void downloadAudio(VideoMetadata videoMetadata) {

        ProcessBuilder processBuilder = new ProcessBuilder(
                "docker", "run", "--rm",
                "-v", DOWNLOAD_PATH + ":/downloads",
                "yt-dlp-runner",
                "yt-dlp", "-f", "bestaudio",
                "--extract-audio", "--audio-format", "mp3",
                "-o", "/downloads/%(id)s.%(ext)s",
                videoMetadata.getVideoUrl()
        ).redirectErrorStream(true);

        Process process = startDockerProcess(processBuilder);
        logProcessOutput(process);

        int exitCode = waitForProcess(process);
        handleExitCode(exitCode, videoMetadata);
        logger.info("Successfully downloaded audio file of video {} and saved at {}", videoMetadata.getVideoUrl(), DOWNLOAD_PATH);
    }

    private Process startDockerProcess(ProcessBuilder processBuilder) {
        try {
            return processBuilder.start();
        } catch (IOException ex) {
            throw new DockerNotAvailableException("Failed to start Docker process. Is Docker running?", ex);
        }
    }

    private void handleExitCode(int exitCode, VideoMetadata videoMetadata) {
        if (exitCode == 0) {
            logger.info("Successfully downloaded audio for video ID: {}", videoMetadata.getVideoId());
        } else {
            throw new DownloadFailedException("Audio downloading failed yt-dlp process exited with code: " + exitCode);
        }
    }

    private int waitForProcess(Process process) {
        try {
            return process.waitFor();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Process was interrupted", ex);
        }
    }

    private void logProcessOutput(Process process) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            logger.info("[Docker] yt-dlp process started...");
            String line;
            while ((line = reader.readLine()) != null) {
                logger.debug("[yt-dlp] {}", line);
            }
            logger.info("[Docker] yt-dlp process finished reading logs.");
        } catch (IOException e) {
            logger.error("Error reading Docker process output", e);
            throw new RuntimeException("Error reading Docker output", e);
        }
    }

}
