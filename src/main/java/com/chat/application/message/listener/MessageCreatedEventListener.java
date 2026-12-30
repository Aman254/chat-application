package com.chat.application.message.listener;

import com.chat.application.message.event.MessageCreatedEvent;
import com.chat.application.websocket.service.WebSocketMessageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageCreatedEventListener {

    private final WebSocketMessageService webSocketMessageService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleMessageCreated(MessageCreatedEvent event) {

        var payload = Map.of(
                "type", "MESSAGE_CREATED",
                "payload", event.message()
        );

        for (UUID participantId : event.participantIds()) {

            try {

                webSocketMessageService.sendToUser(
                        participantId,
                        payload
                );

            } catch (RuntimeException exception) {

                log.error(
                        "Failed to deliver message {} to user {}",
                        event.message().id(),
                        participantId,
                        exception
                );
            }
        }
    }
}