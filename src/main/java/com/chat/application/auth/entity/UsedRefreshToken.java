package com.chat.application.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "used_refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
public class UsedRefreshToken {

    @Id
    @Column(
            name = "token_hash",
            length = 64,
            nullable = false,
            updatable = false
    )
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "session_id",
            nullable = false,
            updatable = false
    )
    private RefreshSession refreshSession;

    @CreationTimestamp
    @Column(
            name = "used_at",
            nullable = false,
            updatable = false
    )
    private Instant usedAt;
}