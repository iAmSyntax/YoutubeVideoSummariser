CREATE TABLE transcript_chunks (
    id SERIAL PRIMARY KEY,
    video_id VARCHAR(50) NOT NULL,
    chunk_index INT NOT NULL,
    text TEXT NOT NULL,
    embedding VECTOR(300),  -- embeddinggemma:300m produces 300-dimensional vectors
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Optional: for fast similarity search
CREATE INDEX ON transcript_chunks USING ivfflat (embedding vector_cosine_ops);
