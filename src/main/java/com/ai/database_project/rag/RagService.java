
package com.ai.database_project.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final KnowledgeRetrievalService retrievalService;
    private final ChatClient chatClient;

    public RagService(KnowledgeRetrievalService retrievalService, ChatClient.Builder builder) {
        this.retrievalService = retrievalService;
        this.chatClient = builder.build();
    }

    public String generateAnswer(
            String question,
            String databaseType) {

        // Step 1: Retrieve relevant knowledge
        List<Document> documents =
                retrievalService.retrieveKnowledge(
                        question,
                        databaseType
                );

        // Step 2: Extract text from retrieved documents
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // Step 3: Build prompt and generate answer
        return chatClient.prompt()
                .system("""
                        You are an expert database query optimization assistant.

                        Answer the user's question using the provided
                        knowledge context.

                        If the context does not contain enough information,
                        clearly mention that.

                        Do not invent database-specific facts.
                        """)
                .user(user -> user.text("""
                        Database type: {databaseType}

                        Knowledge context:
                        {context}

                        User question:
                        {question}
                        """)
                        .param("databaseType", databaseType)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();
    }
}

