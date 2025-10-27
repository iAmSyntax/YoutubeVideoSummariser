package com.example.YoutubeSummariser.Repository;

import com.example.YoutubeSummariser.Entity.TranscriptChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TranscriptChunkRepository extends JpaRepository<TranscriptChunk, Long> {
        List<TranscriptChunk> findByVideoIdOrderByChunkIndexAsc(String videoId);
}
