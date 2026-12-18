package com.ai.database_project.service;


import com.ai.database_project.dto.QueryPlanRequest;
import com.ai.database_project.dto.QueryPlanResponse;
import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.history.OperationType;
import com.ai.database_project.history.QueryHistoryService;
import com.ai.database_project.rag.KnowledgeRetrievalService;

import com.ai.database_project.serivce.QueryPlanService;
import com.ai.database_project.serivce.SqlValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QueryPlanServiceTest {

    @Mock
    private ChatClient.Builder builder;

    @Mock
    private ChatClient client;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private SqlValidationService sqlValidationService;

    @Mock
    private KnowledgeRetrievalService knowledgeRetrievalService;

    @Mock
    private QueryHistoryService queryHistoryService;

    private QueryPlanService service;

    @BeforeEach
    void setUp() {

        service = new QueryPlanService(
                builder,
                sqlValidationService,
                knowledgeRetrievalService,
                queryHistoryService
        );
    }

    // Helper method to mock Gemini ChatClient
    private void mockChatClient(QueryPlanResponse expectedResponse) {

        when(builder.build()).thenReturn(client);

        when(client.prompt()).thenReturn(requestSpec);

        when(requestSpec.system(anyString())).thenReturn(requestSpec);

        when(requestSpec.user(anyString())).thenReturn(requestSpec);

        when(requestSpec.call()).thenReturn(callResponseSpec);

        when(callResponseSpec.entity(QueryPlanResponse.class))
                .thenReturn(expectedResponse);
    }

    @Test
    void shouldAnalyzeQueryPlanSuccessfully() {

        QueryPlanRequest request = new QueryPlanRequest(
                DatabaseType.POSTGRESQL,
                "SELECT * FROM users WHERE email = 'test@gmail.com'",
                "users(id BIGINT, name VARCHAR(100), email VARCHAR(150))",
                "Index Scan using idx_users_email on users"
        );

        List<Document> documents = List.of(
                new Document(
                        "PostgreSQL Index Scan can efficiently retrieve rows using an index."
                )
        );

        QueryPlanResponse expectedResponse = new QueryPlanResponse(
                "The query uses an index scan to retrieve matching users.",
                List.of(
                        "Scan the users table using idx_users_email",
                        "Apply the email filter"
                ),
                List.of(
                        "Performance depends on index selectivity."
                ),
                List.of(
                        "Review whether the selected index is appropriate."
                ),
                "The execution plan shows an index-based access strategy."
        );

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.executionPlan(),
                "POSTGRESQL"
        )).thenReturn(documents);

        mockChatClient(expectedResponse);

        QueryPlanResponse actualResponse =
                service.analyzeQueryPlan(request);

        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);

        verify(sqlValidationService).validateQuery(
                DatabaseType.POSTGRESQL,
                request.query()
        );

        verify(knowledgeRetrievalService).retrieveKnowledge(
                request.executionPlan(),
                "POSTGRESQL"
        );

        verify(builder).build();

        verify(client).prompt();

        verify(requestSpec).system(anyString());

        verify(requestSpec).user(
                contains("PostgreSQL Index Scan")
        );

        verify(requestSpec).user(
                contains(request.executionPlan())
        );

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.QUERY_PLAN),
                eq(expectedResponse.toString()),
                eq(DatabaseType.POSTGRESQL)
        );
    }

    @Test
    void shouldHandleEmptyKnowledgeDocuments() {

        QueryPlanRequest request = new QueryPlanRequest(
                DatabaseType.MYSQL,
                "SELECT * FROM users",
                "users(id BIGINT, name VARCHAR(100))",
                "Table scan on users"
        );

        QueryPlanResponse expectedResponse = new QueryPlanResponse(
                "The execution plan shows a table scan.",
                List.of("Read rows from users"),
                List.of("A table scan may be expensive for large tables."),
                List.of("Consider whether an appropriate index is beneficial."),
                "More information is needed to assess performance."
        );

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.executionPlan(),
                "MYSQL"
        )).thenReturn(List.of());

        mockChatClient(expectedResponse);

        QueryPlanResponse actualResponse =
                service.analyzeQueryPlan(request);

        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);

        verify(requestSpec).user(
                contains("No relevant knowledge found in the knowledge base.")
        );

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.QUERY_PLAN),
                eq(expectedResponse.toString()),
                eq(DatabaseType.MYSQL)
        );
    }

    @Test
    void shouldRejectInvalidQuery() {

        QueryPlanRequest request = new QueryPlanRequest(
                DatabaseType.POSTGRESQL,
                "DELETE FROM users",
                "users(id BIGINT, name VARCHAR(100))",
                "Some execution plan"
        );

        doThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only SELECT queries are allowed"
        )).when(sqlValidationService).validateQuery(
                request.databaseType(),
                request.query()
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.analyzeQueryPlan(request)
        );

        verify(sqlValidationService).validateQuery(
                request.databaseType(),
                request.query()
        );

        verifyNoInteractions(knowledgeRetrievalService);
        verifyNoInteractions(builder);
        verifyNoInteractions(client);
        verifyNoInteractions(queryHistoryService);
    }
}
