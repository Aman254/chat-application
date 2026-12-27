package com.chat.application.user.repository;

import com.chat.application.user.entity.UserIdentity;
import com.chat.application.user.enums.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserIdentityRepository extends JpaRepository<UserIdentity, UUID> {

    Optional<UserIdentity> findByProviderAndProviderSubject(
            AuthProvider provider,
            String providerSubject
    );
}
