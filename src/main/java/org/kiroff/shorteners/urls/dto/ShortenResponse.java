package org.kiroff.shorteners.urls.dto;

public record ShortenResponse(
        String shortCode,
        String shortUrl
) {}
