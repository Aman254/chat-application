package com.chat.application.message.repository;

import com.chat.application.message.entity.Message;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageRepository
        extends JpaRepository<Message, UUID> {
}