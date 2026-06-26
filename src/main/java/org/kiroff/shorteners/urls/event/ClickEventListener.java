package org.kiroff.shorteners.urls.event;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.kiroff.shorteners.urls.repository.UrlRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClickEventListener {

    private final UrlRepository repo;

    @Async
    @EventListener
    @Transactional
    public void onClickEvent(ClickEvent event) {
        repo.findById(event.mappingId())
                .ifPresent(m -> {
                    m.setClickCount(m.getClickCount() + 1);
                    repo.save(m);
                });
    }
}
