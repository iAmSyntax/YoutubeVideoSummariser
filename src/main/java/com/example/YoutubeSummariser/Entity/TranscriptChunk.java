package com.example.YoutubeSummariser.Entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transcript_chunks")
public class TranscriptChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "video_id")
    private String videoId;

    @Column(name = "chunk_index")
    private int chunkIndex;

    @Column(name = "text",columnDefinition = "TEXT")
    private String text;

    @Transient
    @Column(name = "embedding",columnDefinition = "vector(768)")
    private float[] embedding;

    @Column(name = "createdAt")
    private LocalDateTime createdAt = LocalDateTime.now();

    public void setId(Integer id) {
        this.id = id;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setEmbedding(float[] embedding) {
        this.embedding = embedding;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getText() {
        return text;
    }
}
