package com.ai.database_project.service;


import com.ai.database_project.dto.IndexRecommendationRequest;
import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.history.OperationType;
import com.ai.database_project.history.QueryHistoryService;
import com.ai.database_project.rag.KnowledgeRetrievalService;

import com.ai.database_project.serivce.IndexRecommendationService;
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
class IndexRecommendationServiceTest {

    @Mock
    private ChatClient.Builder builder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private QueryHistoryService queryHistoryService;

    @Mock
    private KnowledgeRetrievalService knowledgeRetrievalService;

    @Mock
    private SqlValidationService sqlValidationService;

    private IndexRecommendationService service;

    @BeforeEach
    void setUp() {

        when(builder.build()).thenReturn(chatClient);

        service = new IndexRecommendationService(
                builder,
                queryHistoryService,
                knowledgeRetrievalService,
                sqlValidationService
        );
    }

    // Helper method to mock Gemini response
    private void mockChatClient(String expectedResult) {

        when(chatClient.prompt()).thenReturn(requestSpec);

        when(requestSpec.user(anyString())).thenReturn(requestSpec);

        when(requestSpec.call()).thenReturn(callResponseSpec);

        when(callResponseSpec.content()).thenReturn(expectedResult);
    }

    @Test
    void shouldRecommendIndexesSuccessfully() {

        IndexRecommendationRequest request =
                new IndexRecommendationRequest(
                        DatabaseType.POSTGRESQL,
                        "SELECT * FROM users WHERE email = 'test@gmail.com'",
                        "users(id BIGINT, name VARCHAR(100), email VARCHAR(150))",
                        "PRIMARY KEY(id)"
                );

        List<Document> documents = List.of(
                new Document(
                        "PostgreSQL indexing: B-tree indexes are useful for equality searches."
                )
        );

        String expectedResult =
                "Consider creating a B-tree index on users(email) "
                        + "because email is used in the WHERE condition.";

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.query(), "POSTGRESQL"))
                .thenReturn(documents);

        mockChatClient(expectedResult);

        String actualResult = service.recommendIndexes(request);

        assertNotNull(actualResult);
        assertEquals(expectedResult, actualResult);

        verify(sqlValidationService).validateQuery(
                DatabaseType.POSTGRESQL,
                request.query()
        );

        verify(knowledgeRetrievalService).retrieveKnowledge(
                request.query(),
                "POSTGRESQL"
        );

        verify(chatClient).prompt();

        verify(requestSpec).user(
                contains("PostgreSQL indexing")
        );

        verify(requestSpec).user(
                contains("PRIMARY KEY(id)")
        );

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.INDEX_RECOMMENDATION),
                eq(expectedResult),
                eq(DatabaseType.POSTGRESQL)
        );
    }

    @Test
    void shouldHandleEmptyKnowledgeDocuments() {

        IndexRecommendationRequest request =
                new IndexRecommendationRequest(
                        DatabaseType.MYSQL,
                        "SELECT * FROM users WHERE name = 'John'",
                        "users(id BIGINT, name VARCHAR(100))",
                        null
                );

        String expectedResult =
                "An index on users(name) may improve filtering performance.";

        when(knowledgeRetrievalService.retrieveKnowledge(
                request.query(), "MYSQL"))
                .thenReturn(List.of());

        mockChatClient(expectedResult);

        String actualResult = service.recommendIndexes(request);

        assertNotNull(actualResult);
        assertEquals(expectedResult, actualResult);

        verify(requestSpec).user(
                contains("No relevant knowledge was retrieved.")
        );

        verify(requestSpec).user(
                contains("Not provided")
        );

        verify(queryHistoryService).saveHistory(
                eq(request.query()),
                eq(OperationType.INDEX_RECOMMENDATION),
                eq(expectedResult),
                eq(DatabaseType.MYSQL)
        );
    }

    @Test
    void shouldRejectInvalidQuery() {

        IndexRecommendationRequest request =
                new IndexRecommendationRequest(
                        DatabaseType.POSTGRESQL,
                        "DELETE FROM users",
                        "users(id BIGINT, name VARCHAR(100))",
                        null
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
                () -> service.recommendIndexes(request)
        );

        verify(sqlValidationService).validateQuery(
                request.databaseType(),
                request.query()
        );

        verifyNoInteractions(knowledgeRetrievalService);
        verifyNoInteractions(chatClient);
        verifyNoInteractions(queryHistoryService);
    }
}
