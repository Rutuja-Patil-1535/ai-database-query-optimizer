package com.ai.database_project.history;

import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.exception.ResourceNotFoundException;
import com.ai.database_project.history.dto.QueryHistoryResponse;
import com.ai.database_project.history.dto.SaveQueryHistoryRequest;
import com.ai.database_project.user.User;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QueryHistoryService {
    private final QueryHistoryRepository repository;

    // Save query history
    @Transactional
    public void saveHistory(
            String sqlQuery,
            OperationType operationType,
            String result, DatabaseType databaseType
            ) {
        User user=getLoggedInUser();
        QueryHistory history = QueryHistory.builder()
                .sqlQuery(sqlQuery)
                .operationType(operationType)
                .result(result)
                .databaseType(databaseType)
                .user(user)
                .build();

        repository.save(history);
    }

    // Get logged-in user's history
    @Transactional(readOnly = true)
    public Page<QueryHistoryResponse> getMyHistory(Pageable pageable) {

        User user = getLoggedInUser();

        return repository
                .findByUserId(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    // Get a particular history record
    @Transactional(readOnly = true)
    public QueryHistoryResponse getHistoryById(Long id) {

        User user = getLoggedInUser();

        QueryHistory history = repository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("History not found"));

        return mapToResponse(history);
    }

    // Delete one history record
    @Transactional
    public void deleteHistory(Long id) {

        User user = getLoggedInUser();

        QueryHistory history = repository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("History not found"));

        repository.delete(history);
    }

    // Delete all history of logged-in user
    @Transactional
    public void clearHistory() {

        User user = getLoggedInUser();

        repository.deleteByUserId(user.getId());
    }

    // Get currently logged-in user
    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (User) authentication.getPrincipal();
    }

    // Convert Entity to DTO
    private QueryHistoryResponse mapToResponse(QueryHistory history) {

        return new QueryHistoryResponse(
                history.getId(),
                history.getSqlQuery(),
                history.getOperationType(),
                history.getResult(),
                history.getCreatedAt(),
                history.getDatabaseType()
        );
    }
}
