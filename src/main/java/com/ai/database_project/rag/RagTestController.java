package com.ai.database_project.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/rag")
@RequiredArgsConstructor
public class RagTestController {

    private final RagTestService ragTestService;
    @Autowired
    private KnowledgeFileReaderService fileReaderService;
    @Autowired
    private KnowledgeChunkingService chunkingService;
    @Autowired
    private KnowledgeIngestionService ingestionService;
    @Autowired
    private KnowledgeRetrievalService retrievalService;
    @Autowired
    private RagService ragService;

    @GetMapping("/ask")
    public String askQuestion(
            @RequestParam String question,
            @RequestParam String databaseType) {

        return ragService.generateAnswer(question, databaseType);
    }
    @GetMapping("/retrieve")
    public List<Document> retrieveKnowledge(
            @RequestParam String question,
            @RequestParam String databaseType) {

        return retrievalService.retrieveKnowledge(
                question,
                databaseType
        );
    }
    @PostMapping("/ingest")
    public String ingestKnowledge() throws Exception {

        int count = ingestionService.ingestKnowledge();

        return count + " document chunks stored successfully";
    }
    @GetMapping("/chunks")
    public List<Document> getChunks() throws Exception {
        return chunkingService.createChunks();
    }

    @GetMapping("/read-files")
    public List<Document> readFiles() throws IOException {
        return fileReaderService.readKnowledgeFiles();
    }
    @PostMapping("/add")
    public String addDocument() {
        ragTestService.addDocument();
        return "Document added successfully to ChromaDB";
    }

    @GetMapping("/search")
    public List<String> searchDocument(
            @RequestParam String query) {

        List<Document> documents =
                ragTestService.searchDocument(query);

        return documents.stream()
                .map(Document::getText)
                .toList();
    }
}