package com.epam.finaltask.dsl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DslRulesBootstrap {
    private final DslLifecycleService dslLifecycleService;

    @Value("${travel.dsl.enabled:true}")
    private boolean enabled;

    @PostConstruct
    void loadRules() {
        if (!enabled) {
            log.info("Travel DSL is disabled by configuration.");
            return;
        }

        var loaded = dslLifecycleService.reloadRules();
        log.info("Loaded {} travel DSL rules on startup", loaded.rules().size());
    }
}
