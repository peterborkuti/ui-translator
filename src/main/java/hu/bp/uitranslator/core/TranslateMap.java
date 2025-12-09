package hu.bp.uitranslator.core;

import hu.bp.uitranslator.translate.Translator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;

@RequiredArgsConstructor
@Service
@Slf4j
public class TranslateMap {
    private final Translator translator;
    private final AtomicLong characterCounter = new AtomicLong();

    @Value("${ui.translator.line.limiter.per.file:10000}")
    private long lineLimitPerFile;
    @Value("${ui.translator.skip.key.if.starts.with:language.}")
    private String skipKeyIfStartsWith;

    Map<String, String> translate(
            String sourceLang,
            String targetLang,
            Map<String, String> sourceTexts,
            Map<String, String> targetTexts) {

        // Start with existing target texts
        Map<String, String> result = new TreeMap<>(targetTexts);

        List<String> keysForTranslation = getKeysForTranslation(sourceTexts, targetTexts);

        List<String> textsToTranslate = keysForTranslation.stream()
                .map(sourceTexts::get)
                .toList();

        updateCharacterCounter(textsToTranslate);
        List<String> translatedText = translator.batchTranslate(textsToTranslate, sourceLang, targetLang);
        log.info("Sum of translated  characters so far: {}.", characterCounter.get());

        // Override or add translated texts to the result map
        for (int i = 0; i < keysForTranslation.size(); i++) {
            result.put(keysForTranslation.get(i), translatedText.get(i));
        }

        return result;
    }

    private List<String> getKeysForTranslation(Map<String, String> sourceTexts, Map<String, String> targetTexts) {
        return sourceTexts.keySet().stream()
                .filter(key -> {
                    // Skip lines matching the skipLineRegexp if defined
                    if (skipKeyIfStartsWith != null && !skipKeyIfStartsWith.isEmpty() && key.startsWith(skipKeyIfStartsWith)) {
                        return false;
                    }
                    // Only translate if the target text is missing or empty
                    String text = targetTexts.get(key);
                    return text == null || text.isEmpty();
                })
                .limit(lineLimitPerFile)
                .toList();
    }

    private void updateCharacterCounter(List<String> texts) {
        long charactersToTranslate = texts.stream()
                .mapToLong(String::length)
                .sum();

        characterCounter.addAndGet(charactersToTranslate);
    }
}
