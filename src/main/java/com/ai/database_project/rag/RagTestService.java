package com.ai.database_project.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RagTestService {
    private final VectorStore vectorStore;
    public void addDocument(){
        Document doc=new Document("PostgreSQL uses B-tree indexes by default. " +
        "B-tree indexes are useful for equality and range queries.");
        vectorStore.add(List.of(doc));
    }
    public List<Document> searchDocument(String query) {

        return vectorStore.similaritySearch(query);
    }
}
