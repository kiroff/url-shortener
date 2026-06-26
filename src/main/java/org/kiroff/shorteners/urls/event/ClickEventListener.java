package org.kiroff.shorteners.urls.event;

import lombok.RequiredArgsConstructor;
import org.kiroff.shorteners.urls.repository.UrlRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ClickEventListener {

    private final UrlRepository repo;

    @Async
    @EventListener
    @Transactional
    public void onClickEvent(ClickEvent event) {
        repo.incrementClickCount(event.mappingId());
    }
}
