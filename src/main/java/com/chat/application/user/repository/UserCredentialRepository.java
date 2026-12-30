package com.chat.application.user.repository;

import com.chat.application.user.entity.UserCredential;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserCredentialRepository
        extends JpaRepository<UserCredential, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT uc
            FROM UserCredential uc
            WHERE uc.user.id = :userId
            """)
    Optional<UserCredential> findByUserIdForUpdate(
            @Param("userId") UUID userId
    );
}