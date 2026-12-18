package com.ai.database_project.serivce;

import com.ai.database_project.dto.IndexRecommendationRequest;
import com.ai.database_project.history.OperationType;
import com.ai.database_project.history.QueryHistoryService;
import com.ai.database_project.rag.KnowledgeRetrievalService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.document.Document;

@Service
public class IndexRecommendationService {

    private final ChatClient chatClient;
    private final QueryHistoryService queryHistoryService;
    private final KnowledgeRetrievalService knowledgeRetrievalService;
    private final SqlValidationService sqlValidationService;

    public IndexRecommendationService(
            ChatClient.Builder builder,
            QueryHistoryService queryHistoryService,
            KnowledgeRetrievalService knowledgeRetrievalService,SqlValidationService sqlValidationService) {

        this.chatClient = builder.build();
        this.queryHistoryService = queryHistoryService;
        this.knowledgeRetrievalService = knowledgeRetrievalService;
        this.sqlValidationService=sqlValidationService;
    }

    public String recommendIndexes(IndexRecommendationRequest request) {
        sqlValidationService.validateQuery(
                request.databaseType(),
                request.query()
        );

        // Step 1: Retrieve relevant database-specific knowledge
        List<Document> documents =
                knowledgeRetrievalService.retrieveKnowledge(
                        request.query(),
                        request.databaseType().name()
                );

        // Step 2: Extract retrieved knowledge
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // Step 3: Build Gemini prompt
        String prompt = """
                You are an expert database indexing and optimization assistant.

                Analyze the database query, database schema,
                existing indexes, and retrieved knowledge.

                Your tasks:
                1. Identify columns used in WHERE, JOIN, ORDER BY and GROUP BY.
                2. Suggest appropriate indexes where beneficial.
                3. Provide the appropriate index creation statement
                   for the selected database, if applicable.
                4. Explain why each index may improve performance.
                5. Avoid recommending indexes that already exist.
                6. Mention possible disadvantages, such as storage
                   usage and slower INSERT, UPDATE and DELETE operations.

                Important rules:
                - Consider the selected database type.
                - Use retrieved knowledge as supporting reference.
                - Do not apply indexing syntax from another database.
                - Do not execute any database statements.
                - Do not guarantee performance improvements.
                - Do not invent columns or tables absent from the supplied schema.
                - If information is insufficient, clearly mention the limitation.

                Database Type:
                %s

                User Query:
                %s

                Database Schema:
                %s

                Existing Indexes:
                %s

                Retrieved Knowledge:
                %s
                """.formatted(
                request.databaseType().name(),
                request.query(),
                request.schema(),
                request.existingIndexes() == null
                        ? "Not provided"
                        : request.existingIndexes(),
                context.isBlank()
                        ? "No relevant knowledge was retrieved."
                        : context
        );

        // Step 4: Generate recommendation using Gemini
        String result = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Step 5: Save query history
        queryHistoryService.saveHistory(
                request.query(),
                OperationType.INDEX_RECOMMENDATION,
                result,
                request.databaseType()
        );

        return result;
    }
}
