package hu.bp.uitranslator.runner;

import hu.bp.uitranslator.core.TranslateDirectory;
import hu.bp.uitranslator.translate.Translator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Simple runner to test translation functionality on application startup.
 * It translates a single text defined in application properties.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DoTranslation {
    private final Translator translator;
    @Value("${ui.translator.test.text:}")
    private String text;
    @Value("${ui.translator.test.to-language:}")
    private String toLanguage;

    @EventListener(ApplicationReadyEvent.class)
    public void translate() {
        if (text == null || text.isEmpty()) {
            log.debug("ui.translator.test.text is empty, skipping test translation.");
            return;
        }

        if (toLanguage == null || toLanguage.isEmpty()) {
            for (String lang : TranslateDirectory.EUROPEAN_LANGUAGES) {
                log.info("Translation to {}: {}", lang, translator.translate(text, "en", lang));
            }
        }
        else {
            log.info("Translation:{}", translator.translate(text, "en", toLanguage));
        }
    }
}
