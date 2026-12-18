package com.ai.database_project.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeChunkingService {

    private final KnowledgeFileReaderService fileReaderService;

    public List<Document> createChunks() throws Exception {

        // Read all knowledge documents
        List<Document> documents =
                fileReaderService.readKnowledgeFiles();

        // Create the text splitter
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkSizeChars(100)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .build();

        // Split documents into smaller documents
        return splitter.apply(documents);
    }
}
