package com.ai.database_project.serivce;

import com.ai.database_project.enums.DatabaseType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SqlValidationService {

    // Instantiated directly — no Spring bean needed, ObjectMapper is thread-safe
    private final ObjectMapper objectMapper = new ObjectMapper();
    public void validateQuery(DatabaseType databaseType, String query) {

        if (databaseType == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Database type cannot be null"
            );
        }

        switch (databaseType) {

            case POSTGRESQL, MYSQL ->
                    validateSqlQuery(query);

            case MONGODB ->
                    validateMongoQuery(query);

            case CASSANDRA ->
                    validateCassandraQuery(query);
        }
    }
    public void validateSqlQuery(String sql) {

        if (sql == null || sql.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "SQL query cannot be empty"
            );
        }

        try {
            Statements statements =
                    CCJSqlParserUtil.parseStatements(sql);

            if (statements.getStatements().size() != 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only one SQL statement is allowed"
                );
            }

            Statement statement = statements.getStatements().get(0);

            if (!(statement instanceof Select)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only SELECT queries are allowed"
                );
            }

        } catch (JSQLParserException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid SQL syntax"
            );
        }
    }


    public void validateMongoQuery(String query) {

        if (query == null || query.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "MongoDB query cannot be empty"
            );
        }

        try {
            JsonNode root = objectMapper.readTree(query);

            if (!root.isObject()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "MongoDB query must be a JSON object"
                );
            }

            if (!root.hasNonNull("operation")
                    || !root.get("operation").isTextual()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "MongoDB operation is required"
                );
            }

            if (!root.hasNonNull("collection")
                    || !root.get("collection").isTextual()
                    || root.get("collection").asText().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "MongoDB collection is required"
                );
            }

            String operation = root.get("operation").asText();

            if (!List.of("find", "findOne", "countDocuments")
                    .contains(operation)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only read-only MongoDB operations are allowed"
                );
            }

            if (root.has("filter") && !root.get("filter").isObject()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "MongoDB filter must be a JSON object"
                );
            }

        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid MongoDB JSON query"
            );
        }
    }

    public void validateCassandraQuery(String query) {

        if (query == null || query.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cassandra query cannot be empty"
            );
        }

        String normalizedQuery = query.trim();

        // Allow only one statement
        if (normalizedQuery.contains(";")) {

            String withoutTrailingSemicolon =
                    normalizedQuery.substring(0, normalizedQuery.length() - 1);

            if (withoutTrailingSemicolon.contains(";")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only one Cassandra query is allowed"
                );
            }
        }

        // Allow only SELECT queries
        if (!normalizedQuery.toUpperCase().matches(
                "(?s)^SELECT\\s+.+")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only SELECT queries are allowed in Cassandra"
            );
        }
    }
}
