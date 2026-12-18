package com.ai.database_project.history;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QueryHistoryRepository extends JpaRepository<QueryHistory,Long> {
    Page<QueryHistory> findByUserId(Long userId, Pageable pageable);
    Optional<QueryHistory> findByIdAndUserId(Long id, Long userId);
    void deleteByUserId(Long userId);
}
