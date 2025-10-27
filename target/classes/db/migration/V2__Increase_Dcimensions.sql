ALTER TABLE transcript_chunks
ALTER COLUMN embedding TYPE vector(768)
USING embedding::vector(768);