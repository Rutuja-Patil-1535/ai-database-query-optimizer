package com.ai.database_project.history;

import com.ai.database_project.history.dto.QueryHistoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class QueryHistoryController {

    private final QueryHistoryService queryHistoryService;

    // Get all history of logged-in user

    @GetMapping
    public Page<QueryHistoryResponse> getMyHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page size must be between 1 and 50"
            );
        }

        if (!Set.of("id", "createdAt", "operationType").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid sorting field"
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Direction must be asc or desc"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        return queryHistoryService.getMyHistory(pageable);
    }


    // Get a particular history record
    @GetMapping("/{id}")
    public QueryHistoryResponse getHistoryById(@PathVariable Long id) {
        return queryHistoryService.getHistoryById(id);
    }

    // Delete one history record
    @DeleteMapping("/{id}")
    public String deleteHistory(@PathVariable Long id) {
        queryHistoryService.deleteHistory(id);
        return "History deleted successfully";
    }

    // Delete all history
    @DeleteMapping
    public String clearHistory() {
        queryHistoryService.clearHistory();
        return "All history deleted successfully";
    }
}
