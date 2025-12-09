package hu.bp.uitranslator.runner;

import hu.bp.uitranslator.core.TranslateDirectory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Runner to translate all files in the specified i18n directory on application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DoTranslations {
    private final TranslateDirectory translateDirectory;
    @Value("${ui.translator.i18n.directory:}")
    private String i18nDirectory;

    @EventListener(ApplicationReadyEvent.class)
    public void translateAll() {
        if (i18nDirectory == null || i18nDirectory.isEmpty()) {
            log.debug("i18n directory is null or empty");
            return;
        }

        translateDirectory.translate(i18nDirectory);
    }
}
