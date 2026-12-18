package com.ai.database_project.service;


import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.serivce.SqlValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class SqlValidationServiceTest {

    private SqlValidationService service;

    @BeforeEach
    void setUp() {
        service = new SqlValidationService();
    }

    // Database type validation

    @Test
    void shouldRejectNullDatabaseType() {
        assertBadRequest(() ->
                service.validateQuery(null, "SELECT * FROM users"));
    }

    // PostgreSQL and MySQL validation

    @Test
    void shouldAcceptValidPostgreSQLQuery() {
        assertDoesNotThrow(() ->
                service.validateQuery(
                        DatabaseType.POSTGRESQL,
                        "SELECT * FROM users WHERE age > 25"
                ));
    }

    @Test
    void shouldAcceptValidMySQLQuery() {
        assertDoesNotThrow(() ->
                service.validateQuery(
                        DatabaseType.MYSQL,
                        "SELECT * FROM users WHERE age > 25"
                ));
    }

    @Test
    void shouldRejectEmptySqlQuery() {
        assertBadRequest(() ->
                service.validateSqlQuery(""));
    }

    @Test
    void shouldRejectNullSqlQuery() {
        assertBadRequest(() ->
                service.validateSqlQuery(null));
    }

    @Test
    void shouldRejectInvalidSqlSyntax() {
        assertBadRequest(() ->
                service.validateSqlQuery("SELECT FROM users"));
    }

    @Test
    void shouldRejectInsertQuery() {
        assertBadRequest(() ->
                service.validateSqlQuery(
                        "INSERT INTO users VALUES (1, 'John')"
                ));
    }

    @Test
    void shouldRejectUpdateQuery() {
        assertBadRequest(() ->
                service.validateSqlQuery(
                        "UPDATE users SET age = 30"
                ));
    }

    @Test
    void shouldRejectDeleteQuery() {
        assertBadRequest(() ->
                service.validateSqlQuery(
                        "DELETE FROM users"
                ));
    }

    @Test
    void shouldRejectMultipleSqlStatements() {
        assertBadRequest(() ->
                service.validateSqlQuery(
                        "SELECT * FROM users; SELECT * FROM orders;"
                ));
    }

    // MongoDB validation

    @Test
    void shouldAcceptValidMongoQuery() {
        String query = """
                {
                    "operation": "find",
                    "collection": "users",
                    "filter": {"age": {"$gt": 25}}
                }
                """;

        assertDoesNotThrow(() ->
                service.validateQuery(DatabaseType.MONGODB, query));
    }

    @Test
    void shouldRejectInvalidMongoJson() {
        assertBadRequest(() ->
                service.validateMongoQuery(
                        "{\"operation\":\"find\","
                                + "\"collection\":\"users\""
                ));
    }

    @Test
    void shouldRejectMongoDeleteOperation() {
        String query = """
                {
                    "operation": "deleteMany",
                    "collection": "users",
                    "filter": {}
                }
                """;

        assertBadRequest(() ->
                service.validateMongoQuery(query));
    }

    @Test
    void shouldRejectMongoQueryWithoutCollection() {
        String query = """
                {
                    "operation": "find",
                    "filter": {}
                }
                """;

        assertBadRequest(() ->
                service.validateMongoQuery(query));
    }

    @Test
    void shouldRejectMongoQueryWithInvalidFilter() {
        String query = """
                {
                    "operation": "find",
                    "collection": "users",
                    "filter": "age > 25"
                }
                """;

        assertBadRequest(() ->
                service.validateMongoQuery(query));
    }

    // Cassandra validation

    @Test
    void shouldAcceptValidCassandraQuery() {
        assertDoesNotThrow(() ->
                service.validateQuery(
                        DatabaseType.CASSANDRA,
                        "SELECT * FROM users WHERE user_id = 101;"
                ));
    }

    @Test
    void shouldRejectEmptyCassandraQuery() {
        assertBadRequest(() ->
                service.validateCassandraQuery(""));
    }

    @Test
    void shouldRejectCassandraDeleteQuery() {
        assertBadRequest(() ->
                service.validateCassandraQuery(
                        "DELETE FROM users WHERE user_id = 101;"
                ));
    }

    @Test
    void shouldRejectMultipleCassandraQueries() {
        assertBadRequest(() ->
                service.validateCassandraQuery(
                        "SELECT * FROM users; SELECT * FROM orders;"
                ));
    }

    // Common helper

    private void assertBadRequest(Runnable validation) {
        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        validation::run
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );
    }
}
