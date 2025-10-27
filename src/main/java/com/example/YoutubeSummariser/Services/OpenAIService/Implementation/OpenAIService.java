package com.example.YoutubeSummariser.Services.OpenAIService.Implementation;

import com.example.YoutubeSummariser.Entity.TranscriptChunk;
import com.example.YoutubeSummariser.Exceptions.OpenAIException;
import com.example.YoutubeSummariser.Repository.TranscriptChunkRepository;
import com.example.YoutubeSummariser.Services.OpenAIService.ISummariseContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.example.YoutubeSummariser.Constants.YoutubeConstants.VideoSummaryPrompt;

@Service
@Scope("prototype")
public class OpenAIService implements ISummariseContent {


    private static final Logger logger = LoggerFactory.getLogger(OpenAIService.class);
    private final TranscriptChunkRepository transcriptChunkRepository;
    private final ChatClient chatClient;

    public OpenAIService(
                         TranscriptChunkRepository transcriptChunkRepository,
                         OpenAiChatModel chatModel
                        )
    {
        this.transcriptChunkRepository = transcriptChunkRepository;
        this.chatClient = ChatClient.create(chatModel);
    }

    public String summariseVideoTranscripts(String videoId) {
        StringBuilder videoTranscripts = retrieveVideoTranscript(videoId);
        PromptTemplate promptTemplate = new PromptTemplate(VideoSummaryPrompt);
        Prompt prompt = promptTemplate.create(Map.of(
                "transcriptVideo", videoTranscripts.toString()
        ));

        String response;
        try {
            response = chatClient
                    .prompt(prompt)
                    .call()
                    .content();
        }catch (Exception ex){
            throw new OpenAIException("OpenAI Request failed for video "+videoId, ex);
        }

        return response;
    }

    private StringBuilder retrieveVideoTranscript(String videoId) {
        List<TranscriptChunk> chunks = transcriptChunkRepository.findByVideoIdOrderByChunkIndexAsc(videoId);
        StringBuilder fullTranscript = new StringBuilder();

        for (TranscriptChunk chunk : chunks) {
            fullTranscript.append(chunk.getText()).append(" ");
        }

        return fullTranscript;
    }
}
