package com.example.YoutubeSummariser.Services.WhisperTranscriptionService.Implementation;

import com.example.YoutubeSummariser.Exceptions.DockerNotAvailableException;
import com.example.YoutubeSummariser.Exceptions.DownloadFailedException;
import com.example.YoutubeSummariser.Model.VideoMetadata;
import com.example.YoutubeSummariser.Services.WhisperTranscriptionService.IWhisperTranscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Service
@Scope("prototype")
public class WhisperTranscriptionService implements IWhisperTranscriptionService {

    private static final Logger logger = LoggerFactory.getLogger(WhisperTranscriptionService.class);
    private static final String DOWNLOAD_PATH = System.getenv("Download_Path_Audio");

    public void downloadVideoTranscripts(VideoMetadata videoMetadata) {
        ProcessBuilder processBuilder = new ProcessBuilder(
                "docker", "run", "--rm",
                "-v", DOWNLOAD_PATH + ":/downloads",
                "whisper-runner",
                "whisper", "/downloads/" + videoMetadata.getVideoId() + ".mp3",
                "--model", "small",
                "--task", "translate",
                "--output_dir", "/downloads",
                "--output_format", "txt"
        ).redirectErrorStream(true);

        Process process = startDockerProcess(processBuilder);
        logProcessOutput(process);

        int exitCode = waitForProcess(process);
        handleExitCode(exitCode, videoMetadata);
        logger.info("Successfully downloaded video transcripts of video {} at {}", videoMetadata.getVideoUrl(), DOWNLOAD_PATH);
    }

    private Process startDockerProcess(ProcessBuilder processBuilder) {
        try {
            return processBuilder.start();
        } catch (IOException ex) {
            throw new DockerNotAvailableException("Failed to start Whisper Docker process. Is Docker running?", ex);
        }
    }

    private void logProcessOutput(Process process) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            logger.info("[Docker] Whisper transcription started...");
            String line;
            while ((line = reader.readLine()) != null) {
                logger.debug("[Whisper] {}", line);
            }
            logger.info("[Docker] Whisper transcription finished reading logs.");
        } catch (IOException e) {
            logger.error("Error reading Whisper Docker process output", e);
            throw new RuntimeException("Error reading Whisper Docker output", e);
        }
    }

    private int waitForProcess(Process process) {
        try {
            return process.waitFor();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Whisper process was interrupted", ex);
        }
    }

    private void handleExitCode(int exitCode, VideoMetadata videoMetadata) {
        if (exitCode == 0) {
            logger.info("Successfully downloaded transcripts for video ID: {}", videoMetadata.getVideoId());
        } else {
            throw new DownloadFailedException("Transcript downloading failed Open Ai Whisper process exited with code: " + exitCode);
        }
    }

}
