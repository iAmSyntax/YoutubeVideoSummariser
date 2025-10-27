package com.example.YoutubeSummariser.Services.TranscriptionEmbeddingsStorage.Implementation;

import com.example.YoutubeSummariser.Entity.TranscriptChunk;
import com.example.YoutubeSummariser.Exceptions.GemmaEmbeddingsFailedException;
import com.example.YoutubeSummariser.Repository.TranscriptChunkRepository;
import com.example.YoutubeSummariser.Services.TranscriptionEmbeddingsStorage.ITranscriptionEmbeddingsStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Service
@Scope("prototype")
public class TranscriptionEmbeddingsStorageService implements ITranscriptionEmbeddingsStorageService {

    private static final String DOWNLOAD_PATH = System.getenv("Download_Path_Audio");
    private static final Logger logger = LoggerFactory.getLogger(TranscriptionEmbeddingsStorageService.class);

    private final OllamaEmbeddingModel ollamaEmbeddingModel;
    private final TranscriptChunkRepository transcriptChunkRepository;

    public TranscriptionEmbeddingsStorageService(
                                                 OllamaEmbeddingModel ollamaEmbeddingModel,
                                                 TranscriptChunkRepository transcriptChunkRepository
                                                )
    {
        this.ollamaEmbeddingModel = ollamaEmbeddingModel;
        this.transcriptChunkRepository = transcriptChunkRepository;
    }

    public void storeTranscripts(String videId) {

        checkIfFileExists(videId);
        StringBuilder file_contents = readFileToStringBuilder(videId);
        List<String> chunks = splitText(file_contents.toString(), 800);
        int index = 0;
        for (String chunk: chunks){
            float[] embeddings = generateGemmaEmbedding(List.of(chunk));
            TranscriptChunk entity = new TranscriptChunk();

            entity.setVideoId(videId);
            entity.setChunkIndex(index++);
            entity.setText(chunk);
            entity.setEmbedding(embeddings);

            transcriptChunkRepository.save(entity);
        }

        logger.info("Successfully stored video transcripts of video id: {}", videId);
    }

    private StringBuilder readFileToStringBuilder(String videoId) {
        StringBuilder content = new StringBuilder();
        String path = DOWNLOAD_PATH + "/" + videoId + ".txt";
        File file = new File(path);

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append(System.lineSeparator());
            }
        } catch (IOException e) {
            logger.error("Error reading file at path {}: {}", path, e.getMessage());
        }

        return content;
    }

    private float[] generateGemmaEmbedding(List<String> text) {
        EmbeddingRequest request = new EmbeddingRequest(text, null); // no builder needed

        try {
            EmbeddingResponse response = ollamaEmbeddingModel.call(request);
            logger.info("Embedding generated using model: {}", response.getMetadata().getModel());
            return response.getResults().getFirst().getOutput();
        } catch (Exception ex){
            throw new GemmaEmbeddingsFailedException("Failed to generate embeddings of the chunk "+text, ex);
        }

    }


    private List<String> splitText(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < text.length(); i += chunkSize) {
            chunks.add(text.substring(i, Math.min(i + chunkSize, text.length())));
        }
        return chunks;
    }

    private void checkIfFileExists(String videoID) {
        String path = DOWNLOAD_PATH + "/" + videoID + ".txt";
        File file = new File(path);

        try {
            if (!file.exists()) {
                logger.error("The file for video id {} at Path {} isn't available", videoID, path);
                throw new FileNotFoundException("The file for video id " + videoID + " not found at path " + path);
            }

            logger.info("The file for video id {} at Path {} is available", videoID, path);

        } catch (Exception e) {
            logger.error("Exception caught: {}", e.getMessage());
            throw new RuntimeException("Exception caught while checking if file exists", e);
        }
    }

}