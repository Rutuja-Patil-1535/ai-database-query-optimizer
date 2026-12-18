
package com.ai.database_project.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeRetrievalService {

    private final VectorStore vectorStore;

    public List<Document> retrieveKnowledge(
            String question,
            String databaseType) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(5)
                .filterExpression(
                        "databaseType == '" + databaseType + "'"
                )
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }
}
