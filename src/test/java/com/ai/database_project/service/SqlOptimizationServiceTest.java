
package com.ai.database_project.service;

import com.ai.database_project.dto.SqlOptimizeRequest;
import com.ai.database_project.dto.SqlOptimizeResponse;
import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.history.OperationType;
import com.ai.database_project.history.QueryHistoryService;
import com.ai.database_project.rag.KnowledgeRetrievalService;
import com.ai.database_project.serivce.QueryPlanService;
import com.ai.database_project.serivce.SqlOptimizationService;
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
class SqlOptimizationServiceTest {

    @Mock
    private ChatClient.Builder builder;

    @Mock
    private ChatClient client;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private QueryPlanService queryPlanService;

    @Mock
    private QueryHistoryService queryHistoryService;

    @Mock
    private SqlValidationService sqlValidationService;

    @Mock
    private KnowledgeRetrievalService knowledgeRetrievalService;

    private SqlOptimizationService service;

    @BeforeEach
    void setUp() {

        when(builder.build()).thenReturn(client);

        service = new SqlOptimizationService(
                builder,
                queryPlanService,
                queryHistoryService,
                sqlValidationService,
                knowledgeRetrievalService
        );
    }

    // Helper method to mock Gemini ChatClient
    private void mockChatClient(SqlOptimizeResponse expectedResponse) {

        when(client.prompt()).thenReturn(requestSpec);

        when(requestSpec.system(anyString())).thenReturn(requestSpec);

        when(requestSpec.user(anyString())).thenReturn(requestSpec);

        when(requestSpec.call()).thenReturn(callResponseSpec);

        when(callResponseSpec.entity(SqlOptimizeResponse.class))
                .thenReturn(expectedResponse);
    }

    @Test
    void shouldOptimizeSqlSuccessfully() {

        SqlOptimizeRequest request = new SqlOptimizeRequest(
                DatabaseType.POSTGRESQL,
                "SELECT * FROM users WHERE email = 'test@gmail.com'",
                "users(id BIGINT, name VARCHAR(100), email VARCHAR(150))"
        );

        List<Document> documents = List.of(
                new Document(
                        "PostgreSQL: create indexes on frequently filtered columns."
                )
        );

        SqlOptimizeResponse expectedResponse = new SqlOptimizeResponse(
                request.query(),
                "SELECT id, name, email FROM users WHERE email = 'test@gmail.com'",
                "The optimized query selects only the required columns.",
                List.of("Avoid SELECT *", "Use an appropriate index"),
                List.of("Consider an index on users(email)"),
                List.of()
        );

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.query(), "POSTGRESQL"))
                .thenReturn(documents);

        mockChatClient(expectedResponse);

        SqlOptimizeResponse actualResponse = service.optimizeSql(request);

        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);
        assertEquals(request.query(), actualResponse.originalQuery());

        verify(sqlValidationService).validateQuery(
                DatabaseType.POSTGRESQL, request.query());

        verify(knowledgeRetrievalService).retrieveKnowledge(
                request.query(), "POSTGRESQL");

        verify(client).prompt();

        verify(requestSpec).system(anyString());

        verify(requestSpec).user(contains(
                "PostgreSQL: create indexes on frequently filtered columns."
        ));

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.OPTIMIZE),
                anyString(),
                eq(DatabaseType.POSTGRESQL)
        );

        verifyNoInteractions(queryPlanService);
    }

    @Test
    void shouldHandleEmptyKnowledgeDocuments() {

        SqlOptimizeRequest request = new SqlOptimizeRequest(
                DatabaseType.MYSQL,
                "SELECT * FROM users",
                "users(id BIGINT, name VARCHAR(100))"
        );

        SqlOptimizeResponse expectedResponse = new SqlOptimizeResponse(
                request.query(),
                "SELECT id, name FROM users",
                "Only the required columns are selected.",
                List.of("Avoid SELECT *"),
                List.of(),
                List.of("Execution plan was not provided.")
        );

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.query(), "MYSQL"))
                .thenReturn(List.of());

        mockChatClient(expectedResponse);

        SqlOptimizeResponse actualResponse = service.optimizeSql(request);

        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);

        verify(requestSpec).user(contains(
                "No relevant knowledge was retrieved."
        ));

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.OPTIMIZE),
                anyString(),
                eq(DatabaseType.MYSQL)
        );
    }

    @Test
    void shouldRejectInvalidQuery() {

        SqlOptimizeRequest request = new SqlOptimizeRequest(
                DatabaseType.POSTGRESQL,
                "DELETE FROM users",
                "users(id BIGINT, name VARCHAR(100))"
        );

        doThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only SELECT queries are allowed"
        )).when(sqlValidationService).validateQuery(
                request.databaseType(), request.query()
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.optimizeSql(request)
        );

        verify(sqlValidationService).validateQuery(
                request.databaseType(), request.query()
        );

        verifyNoInteractions(knowledgeRetrievalService);
        verifyNoInteractions(client);
        verifyNoInteractions(queryHistoryService);
    }
}


