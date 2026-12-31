package com.chat.application.websocket.service;

import com.chat.application.auth.token.SecureTokenGenerator;
import com.chat.application.auth.token.TokenHasher;
import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.user.service.UserAccessService;
import com.chat.application.websocket.dto.response.WebSocketTicketResponse;
import com.chat.application.websocket.repository.WebSocketTicketRepository;
import com.chat.application.websocket.security.WebSocketTicketData;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class WebSocketTicketService {

    private static final Duration TICKET_TTL =
            Duration.ofSeconds(30);

    private static final int MAX_CREATION_ATTEMPTS = 3;

    private static final Pattern TICKET_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{43}$");

    private final SecureTokenGenerator secureTokenGenerator;

    private final TokenHasher tokenHasher;

    private final WebSocketTicketRepository ticketRepository;

    private final UserAccessService userAccessService;

    public WebSocketTicketResponse issue(Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        userAccessService.requireActiveUser(userId);

        Instant expiresAt = jwt.getExpiresAt();

        if (expiresAt == null) {
            throw new ApiException(ErrorCode.UNAUTHORIZED);
        }

        WebSocketTicketData ticketData =
                new WebSocketTicketData(userId, expiresAt);

        for (int attempt = 0;
             attempt < MAX_CREATION_ATTEMPTS;
             attempt++) {

            Duration remainingLifetime = Duration.between(
                    Instant.now(),
                    expiresAt
            );

            if (remainingLifetime.toSeconds() < 1) {
                throw new ApiException(ErrorCode.UNAUTHORIZED);
            }

            Duration ttl =
                    remainingLifetime.compareTo(TICKET_TTL) < 0
                            ? remainingLifetime
                            : TICKET_TTL;

            String ticket = secureTokenGenerator.generate();

            String ticketHash = tokenHasher.hash(ticket);

            boolean saved = ticketRepository.save(
                    ticketHash,
                    ticketData,
                    ttl
            );

            if (saved) {
                return new WebSocketTicketResponse(
                        ticket,
                        ttl.toSeconds()
                );
            }
        }

        throw new ApiException(
                ErrorCode.WEBSOCKET_TICKET_CREATION_FAILED
        );
    }

    public WebSocketTicketData consume(String ticket) {

        if (ticket == null
                || !TICKET_PATTERN.matcher(ticket).matches()) {

            throw new ApiException(
                    ErrorCode.INVALID_WEBSOCKET_TICKET
            );
        }

        String ticketHash = tokenHasher.hash(ticket);

        WebSocketTicketData ticketData =
                ticketRepository.consume(ticketHash)
                        .orElseThrow(() -> new ApiException(
                                ErrorCode.INVALID_WEBSOCKET_TICKET
                        ));

        if (!ticketData.expiresAt().isAfter(Instant.now())) {

            throw new ApiException(
                    ErrorCode.INVALID_WEBSOCKET_TICKET
            );
        }

        userAccessService.requireActiveUser(
                ticketData.userId()
        );

        return ticketData;
    }
}