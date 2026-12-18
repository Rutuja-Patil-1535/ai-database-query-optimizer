package com.ai.database_project.history;

import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.user.Role;
import com.ai.database_project.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.AfterEach;

import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;


@ExtendWith(MockitoExtension.class)
class QueryHistoryServiceTest {

    @Mock
    private QueryHistoryRepository repository;

    @InjectMocks
    private QueryHistoryService queryHistoryService;


    @Test
    void shouldSaveQueryHistory() {

        User user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        queryHistoryService.saveHistory(
                "SELECT * FROM users",
                OperationType.EXPLAIN,
                "SQL query explanation",
                DatabaseType.POSTGRESQL

        );
        //any() – matches any object of the specified type.
        verify(repository).save(any(QueryHistory.class));
    }
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
