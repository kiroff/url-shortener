package org.kiroff.shorteners.urls.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.kiroff.shorteners.urls.dto.ShortenRequest;
import org.kiroff.shorteners.urls.dto.ShortenResponse;
import org.kiroff.shorteners.urls.service.UrlShortenerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UrlShortenerController {

    private final UrlShortenerService service;

    @Value("${app.base-url}")
    private String baseUrl;

    @PostMapping("/shorten")
    public ShortenResponse shorten(@RequestBody @Valid ShortenRequest req) {
        String code = service.shorten(req.url(), req.ttl());
        return new ShortenResponse(code, baseUrl + code);
    }

    @GetMapping("/{code:[a-zA-Z0-9]{5,10}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String url = service.resolve(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }
}
