package org.kiroff.shorteners.urls.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

import java.time.Duration;

public record ShortenRequest(
        @NotBlank @URL String url,
        @Nullable Duration ttl
) {}
