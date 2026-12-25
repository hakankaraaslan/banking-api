package com.banking.api.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Values under "jwt" in application.yaml. The application does not start with a short secret. */
@Validated
@ConfigurationProperties("jwt")
public record JwtProperties(@NotNull @Size(min = 32) String secret, @NotNull Duration expiration) {
}
