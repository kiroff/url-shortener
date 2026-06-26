package org.kiroff.shorteners.urls.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "url_mappings")
public class UrlMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 10, updatable = false)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    @Column(columnDefinition = "bigint default 0")
    private long clickCount;
}
