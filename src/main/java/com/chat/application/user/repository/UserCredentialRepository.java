package com.chat.application.user.repository;

import com.chat.application.user.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserCredentialRepository extends JpaRepository<UserCredential,UUID> {


}
