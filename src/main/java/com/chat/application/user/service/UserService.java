package com.chat.application.user.service;

import com.chat.application.auth.dto.response.AuthUserResponse;
import com.chat.application.auth.mapper.AuthUserMapper;
import com.chat.application.common.util.EmailNormalizer;
import com.chat.application.user.dto.response.UserSearchResponse;
import com.chat.application.user.entity.User;
import com.chat.application.user.enums.UserStatus;
import com.chat.application.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final UserAccessService userAccessService;

    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser(UUID userId) {

        User user =
                userAccessService.requireActiveUser(userId);

        return AuthUserMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserSearchResponse> searchByEmail(
            UUID currentUserId,
            String email
    ) {

        userAccessService.requireActiveUser(currentUserId);

        String normalizedEmail =
                EmailNormalizer.normalize(email);

        return userRepository.findByEmail(normalizedEmail)
                .filter(user ->
                        !user.getId().equals(currentUserId)
                )
                .filter(user ->
                        user.getStatus() == UserStatus.ACTIVE
                )
                .filter(User::isEmailVerified)
                .map(user -> new UserSearchResponse(
                        user.getId(),
                        user.getDisplay_name(),
                        user.getAvatarUrl(),
                        user.getBio()
                ))
                .stream()
                .toList();
    }
}