package com.ai.database_project.serivce;

import com.ai.database_project.dto.QueryPlanRequest;
import com.ai.database_project.dto.QueryPlanResponse;
import com.ai.database_project.history.OperationType;
import com.ai.database_project.history.QueryHistoryService;
import com.ai.database_project.rag.KnowledgeRetrievalService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class QueryPlanService {

    private final ChatClient.Builder builder;
    private final SqlValidationService sqlValidationService;
    private final KnowledgeRetrievalService knowledgeRetrievalService;
    private final QueryHistoryService queryHistoryService;

    public QueryPlanService(ChatClient.Builder builder, SqlValidationService sqlValidationService,
                            KnowledgeRetrievalService knowledgeRetrievalService,
                            QueryHistoryService queryHistoryService) {
        this.builder = builder;
        this.sqlValidationService = sqlValidationService;
        this.knowledgeRetrievalService = knowledgeRetrievalService;
        this.queryHistoryService = queryHistoryService;
    }

    public QueryPlanResponse analyzeQueryPlan(QueryPlanRequest request) {

        // 1. Validate the query
        sqlValidationService.validateQuery(
                request.databaseType(),
                request.query()
        );

        // 2. Retrieve relevant knowledge from RAG
        List<Document> documents =
                knowledgeRetrievalService.retrieveKnowledge(
                        request.executionPlan(),
                        request.databaseType().name()
                );

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        if (context.isBlank()) {
            context = "No relevant knowledge found in the knowledge base.";
        }

        // 3. Create ChatClient
        ChatClient client = builder.build();

        // 4. Ask Gemini to analyze the execution plan
        QueryPlanResponse response = client.prompt()
                .system("""
                        You are an expert multi-database query execution
                        plan analysis assistant.

                        Analyze execution plans for:
                        PostgreSQL, MySQL, MongoDB and Cassandra.

                        Explain the execution plan using the supplied
                        database type, query, schema and execution plan.

                        Identify:
                        1. Execution steps.
                        2. Potential performance bottlenecks.
                        3. Optimization suggestions.
                        4. Overall assessment.

                        Use the retrieved knowledge as supporting context.

                        Do not invent execution details, indexes,
                        tables or columns.

                        If information is insufficient, clearly mention it.
                        Do not claim that suggested optimizations guarantee
                        better performance.
                        """)
                .user("""
                        Database Type:
                        %s

                        Query:
                        %s

                        Schema:
                        %s

                        Execution Plan:
                        %s

                        Retrieved Knowledge:
                        %s
                        """.formatted(
                        request.databaseType(),
                        request.query(),
                        request.schema(),
                        request.executionPlan(),
                        context
                ))
                .call()
                .entity(QueryPlanResponse.class);

        // 5. Save analysis in query history
        String result = response.toString();

        queryHistoryService.saveHistory(
                request.query(),
                OperationType.QUERY_PLAN,
                result,
                request.databaseType()
        );

        return response;
    }
}

