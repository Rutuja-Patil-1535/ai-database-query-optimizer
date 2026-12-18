
package com.ai.database_project.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeIngestionService {

    private final KnowledgeChunkingService chunkingService;
    private final VectorStore vectorStore;

    public int ingestKnowledge() throws Exception {

        // Generate document chunks
        List<Document> chunks = chunkingService.createChunks();

        // Store chunks in ChromaDB
        vectorStore.add(chunks);

        return chunks.size();
    }
}

