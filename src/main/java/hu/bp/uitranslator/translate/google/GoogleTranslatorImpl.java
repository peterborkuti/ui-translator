package hu.bp.uitranslator.translate.google;

import com.google.cloud.translate.Translate;
import com.google.cloud.translate.Translation;
import hu.bp.uitranslator.translate.Translator;
import io.github.bucket4j.Bucket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static java.time.Duration.ofMinutes;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(havingValue = "google", prefix = "ui.translator",name = "translator.impl")
public class GoogleTranslatorImpl implements Translator {
    private final Translate googleTranslateService;
    private final Bucket googleTranslatorLimiter;
    private static final int STRINGS_PER_REQUEST = 10;

    @Override
    public String translate(String text, String sourceLang, String targetLang) {
        try {
            googleTranslatorLimiter.asBlocking().consume(1);

            return googleTranslateService.translate(
                    text,
                    Translate.TranslateOption.sourceLanguage(sourceLang),
                    Translate.TranslateOption.targetLanguage(targetLang)
            ).getTranslatedText();
        } catch (InterruptedException e) {
            log.error(e.getMessage(), e);
        }

        return text;
    }

    @Override
    public List<String> batchTranslate(List<String> texts, String sourceLang, String targetLang) {
        int num_of_batches = (int) Math.ceil((double) texts.size() / STRINGS_PER_REQUEST);
        List<String> translatedTexts = new ArrayList<>();

        for (int i = 0; i < num_of_batches; i++) {
            int start_index = i * STRINGS_PER_REQUEST;
            int end_index = Math.min(start_index + STRINGS_PER_REQUEST, texts.size());
            List<String> batch = texts.subList(start_index, end_index);
            translatedTexts.addAll(translateOneBatch(batch, sourceLang, targetLang));
        }

        return translatedTexts;
    }

    private List<String> translateOneBatch(List<String> texts, String sourceLang, String targetLang) {
        try {
            log.debug("Enter translateOneBatch, waiting for token...");
            googleTranslatorLimiter.asBlocking().consume(1);
            log.debug("Token acquired, proceeding with translation.");
            return googleTranslateService.translate(
                    texts,
                    Translate.TranslateOption.sourceLanguage(sourceLang),
                    Translate.TranslateOption.targetLanguage(targetLang)
            ).stream().map(Translation::getTranslatedText).toList();
        } catch (InterruptedException e) {
            log.error(e.getMessage(), e);
        }

        return texts;
    }
}
