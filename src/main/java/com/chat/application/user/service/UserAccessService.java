package com.chat.application.user.service;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;

import com.chat.application.user.entity.User;
import com.chat.application.user.enums.UserStatus;
import com.chat.application.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAccessService {

    private final UserRepository userRepository;

    public User requireActiveUser(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ApiException(ErrorCode.UNAUTHORIZED)
                );

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new ApiException(
                    ErrorCode.ACCOUNT_INACTIVE
            );
        }

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new ApiException(
                    ErrorCode.ACCOUNT_SUSPENDED
            );
        }

        if (!user.isEmailVerified()) {
            throw new ApiException(
                    ErrorCode.EMAIL_NOT_VERIFIED
            );
        }

        return user;
    }
}