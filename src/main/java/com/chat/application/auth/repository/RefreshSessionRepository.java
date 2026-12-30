package com.chat.application.auth.repository;

import com.chat.application.auth.entity.RefreshSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Modifying;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshSessionRepository
        extends JpaRepository<RefreshSession, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT rs
            FROM RefreshSession rs
            WHERE rs.tokenHash = :tokenHash
            """)
    Optional<RefreshSession> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    @Modifying
    @Query("""
            UPDATE RefreshSession rs
            SET rs.revokedAt = :revokedAt
            WHERE rs.user.id = :userId
            AND rs.revokedAt IS NULL
            """)
    int revokeAllByUserId(
            @Param("userId") UUID userId,
            @Param("revokedAt") Instant revokedAt
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT rs
            FROM RefreshSession rs
            WHERE rs.id = :sessionId
            """)
    Optional<RefreshSession> findByIdForUpdate(
            @Param("sessionId") UUID sessionId
    );
}