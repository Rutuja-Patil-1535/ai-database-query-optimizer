package com.ai.database_project.serivce;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DatabaseConnectionService {
    private final JdbcTemplate jdbcTemplate;

    public DatabaseConnectionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String getDatabaseVersion() {
        return jdbcTemplate.queryForObject(
                "SELECT version()",
                String.class
        );
    }
}
