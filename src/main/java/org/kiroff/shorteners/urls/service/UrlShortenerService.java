package org.kiroff.shorteners.urls.service;

import lombok.RequiredArgsConstructor;
import org.kiroff.shorteners.urls.dto.UrlEntry;
import org.kiroff.shorteners.urls.entity.UrlMapping;
import org.kiroff.shorteners.urls.event.ClickEvent;
import org.kiroff.shorteners.urls.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UrlRepository repo;
    private final UrlCacheService cache;
    private final ApplicationEventPublisher events;

    @Value("${app.default-ttl-sec:86400}")
    private Long defaultTtl;

    @Transactional
    public String shorten(String originalUrl, Duration ttl) {
        if (ttl != null && ttl.toDays() > 7) {
            throw new IllegalArgumentException("TTL must not exceed 7 days");
        }
        if (ttl == null) {
            var existing = repo.findByOriginalUrlAndExpiresAtIsNull(originalUrl);
            if (existing.isPresent()) {
                return existing.get().getShortCode();
            }
        }
        var mapping = new UrlMapping();
        mapping.setShortCode(generateCode());
        mapping.setOriginalUrl(originalUrl);
        mapping.setCreatedAt(LocalDateTime.now());
        mapping.setExpiresAt(LocalDateTime.now().plus(
                Optional.ofNullable(ttl)
                        .orElse(Duration.of(defaultTtl, ChronoUnit.SECONDS)))
        );
        return repo.save(mapping).getShortCode();
    }

    public String resolve(String code) {
        UrlEntry entry = cache.find(code);
        if (entry.expiresAt() != null && !entry.expiresAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(NOT_FOUND);
        }
        events.publishEvent(new ClickEvent(entry.id()));
        return entry.originalUrl();
    }

    private String generateCode() {
        String code;
        do {
            var sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
            }
            code = sb.toString();
        } while (repo.existsByShortCode(code));
        return code;
    }
}
