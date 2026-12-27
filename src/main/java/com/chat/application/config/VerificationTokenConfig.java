package com.chat.application.config;

import com.chat.application.config.properties.VerificationTokenProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(
        VerificationTokenProperties.class
)
public class VerificationTokenConfig {

}
