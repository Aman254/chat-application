package com.chat.application.auth.repository;

import com.chat.application.auth.entity.UsedRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsedRefreshTokenRepository extends JpaRepository<UsedRefreshToken, String> {
}
