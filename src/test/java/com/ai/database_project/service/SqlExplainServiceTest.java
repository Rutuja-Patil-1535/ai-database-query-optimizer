package com.ai.database_project.service;

import com.ai.database_project.dto.SqlExplainRequest;
import com.ai.database_project.dto.SqlExplainResponse;
import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.history.OperationType;
import com.ai.database_project.history.QueryHistoryService;
import com.ai.database_project.rag.KnowledgeRetrievalService;

import com.ai.database_project.serivce.SqlExplainService;
import com.ai.database_project.serivce.SqlValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.web.server.ResponseStatusException;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.xml.crypto.Data;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SqlExplainServiceTest {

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
    private QueryHistoryService queryHistoryService;

    @Mock
    private KnowledgeRetrievalService knowledgeRetrievalService;

    private SqlExplainService service;

    @BeforeEach
    void setUp() {

        when(builder.build()).thenReturn(client);

        service = new SqlExplainService(
                builder,
                sqlValidationService,
                queryHistoryService,
                knowledgeRetrievalService
        );

        // lenient — not every test reaches the ChatClient call chain
        lenient().when(client.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.system(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);
    }

    // 1. Successful SQL explanation

    @Test
    void shouldExplainSqlSuccessfully() {

        SqlExplainRequest request = new SqlExplainRequest(
                DatabaseType.POSTGRESQL,
                "SELECT * FROM users WHERE age > 25",
                "users(id BIGINT, name VARCHAR(100), age INT)"
        );

        List<Document> documents = List.of(
                new Document("PostgreSQL indexing and query execution knowledge")
        );

        SqlExplainResponse expectedResponse =
                new SqlExplainResponse(
                        "This query retrieves users older than 25.",
                        List.of("Uses a WHERE condition"),
                        List.of("Consider an index on age")
                );

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.query(), "POSTGRESQL"))
                .thenReturn(documents);

        when(callResponseSpec.entity(SqlExplainResponse.class))
                .thenReturn(expectedResponse);

        SqlExplainResponse actualResponse =
                service.explainSql(request);

        // Check returned response
        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);

        // Check validation
        verify(sqlValidationService).validateQuery(
                DatabaseType.POSTGRESQL,
                request.query()
        );

        // Check RAG retrieval
        verify(knowledgeRetrievalService).retrieveKnowledge(
                request.query(),
                "POSTGRESQL"
        );

        // Check Gemini interaction
        verify(client).prompt();
        verify(requestSpec).system(anyString());
        verify(requestSpec).user(contains("PostgreSQL indexing"));

        // Check query history
        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.EXPLAIN),
                anyString(),
                eq(DatabaseType.POSTGRESQL)
        );
    }

    // 2. Should handle empty RAG results

    @Test
    void shouldHandleEmptyKnowledgeDocuments() {

        SqlExplainRequest request = new SqlExplainRequest(
                DatabaseType.MYSQL,
                "SELECT * FROM users",
                "users(id BIGINT, name VARCHAR(100))"
        );

        SqlExplainResponse expectedResponse =
                new SqlExplainResponse(
                        "Retrieves all users.",
                        List.of("Reads user records"),
                        List.of("Avoid selecting unnecessary columns")
                );

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.query(), "MYSQL"))
                .thenReturn(List.of());

        when(callResponseSpec.entity(SqlExplainResponse.class))
                .thenReturn(expectedResponse);

        SqlExplainResponse actualResponse =
                service.explainSql(request);

        assertNotNull(actualResponse);

        // Verify fallback context is sent to Gemini
        verify(requestSpec).user(
                contains("No relevant knowledge found")
        );

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.EXPLAIN),
                anyString(),
                eq(DatabaseType.MYSQL)
        );
    }

    // 3. Should reject invalid query

    @Test
    void shouldRejectInvalidQuery() {

        SqlExplainRequest request = new SqlExplainRequest(
                DatabaseType.POSTGRESQL,
                "DELETE FROM users",
                "users(id BIGINT, name VARCHAR(100))"
        );

        doThrow(new ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,
                "Only SELECT queries are allowed"
        )).when(sqlValidationService).validateQuery(
                DatabaseType.POSTGRESQL,
                request.query()
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.explainSql(request)
        );

        // RAG should not execute
        verifyNoInteractions(knowledgeRetrievalService);

        // Gemini should not execute
        verifyNoInteractions(client);

        // History should not be saved
        verifyNoInteractions(queryHistoryService);
    }
}
