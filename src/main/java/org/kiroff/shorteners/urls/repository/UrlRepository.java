package org.kiroff.shorteners.urls.repository;

import org.kiroff.shorteners.urls.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<UrlMapping, Long> {
    Optional<UrlMapping> findByShortCode(String shortCode);
    Optional<UrlMapping> findByOriginalUrlAndExpiresAtIsNull(String originalUrl);
    boolean existsByShortCode(String shortCode);

    @Modifying
    @Query("UPDATE UrlMapping m SET m.clickCount = m.clickCount + 1 WHERE m.id = :id")
    void incrementClickCount(@Param("id") Long id);
}
