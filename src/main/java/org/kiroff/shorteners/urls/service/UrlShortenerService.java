package org.kiroff.shorteners.urls.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.kiroff.shorteners.urls.entity.UrlMapping;
import org.kiroff.shorteners.urls.event.ClickEvent;
import org.kiroff.shorteners.urls.repository.UrlRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UrlRepository repo;
    private final ApplicationEventPublisher events;

    @Transactional
    public String shorten(String originalUrl, Duration ttl) {
        return repo.findByOriginalUrl(originalUrl)
                .map(UrlMapping::getShortCode)
                .orElseGet(() -> {
                    var mapping = new UrlMapping();
                    mapping.setShortCode(generateCode());
                    mapping.setOriginalUrl(originalUrl);
                    mapping.setCreatedAt(LocalDateTime.now());
                    mapping.setExpiresAt(ttl != null ? LocalDateTime.now().plus(ttl) : null);
                    return repo.save(mapping).getShortCode();
                });
    }

    @Cacheable(value = "urls", key = "#code")
    public String resolve(String code) {
        return repo.findByShortCode(code)
                .filter(m -> m.getExpiresAt() == null || m.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(m -> {
                    events.publishEvent(new ClickEvent(m.getId()));
                    return m.getOriginalUrl();
                })
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    private String generateCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
            }
            code = sb.toString();
        } while (repo.existsByShortCode(code));
        return code;
    }
}
