package com.chat.application.email.service;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.config.properties.ResendProperties;
import com.chat.application.email.dto.ResendEmailRequest;
import com.chat.application.email.dto.ResendEmailResponse;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Slf4j
@Service
public class ResendEmailService implements EmailService {

    private final RestClient restClient;
    private final ResendProperties properties;

    public ResendEmailService(
            @Qualifier("resendRestClient") RestClient restClient,
            ResendProperties properties
    ) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public void sendEmail(
            String to,
            String subject,
            String html
    ) {

        ResendEmailRequest request = new ResendEmailRequest(
                properties.fromEmail(),
                List.of(to),
                subject,
                html
        );

        try {

            ResendEmailResponse response = restClient
                    .post()
                    .uri("/emails")
                    .body(request)
                    .retrieve()
                    .body(ResendEmailResponse.class);

            if (response == null
                    || response.id() == null
                    || response.id().isBlank()) {

                log.error("Resend returned an invalid email response.");

                throw new ApiException(
                        ErrorCode.EMAIL_DELIVERY_FAILED
                );
            }

            log.info(
                    "Email accepted by Resend. Email ID: {}",
                    response.id()
            );

        } catch (RestClientResponseException exception) {

            log.error(
                    "Resend API request failed. Status: {}",
                    exception.getStatusCode()
            );

            throw new ApiException(
                    ErrorCode.EMAIL_DELIVERY_FAILED
            );

        } catch (RestClientException exception) {

            log.error(
                    "Resend communication failed. Exception: {}",
                    exception.getClass().getSimpleName()
            );

            throw new ApiException(
                    ErrorCode.EMAIL_DELIVERY_FAILED
            );
        }
    }
}