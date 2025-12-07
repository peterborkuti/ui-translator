package hu.bp.uitranslator.core;

import hu.bp.uitranslator.translate.Translator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class TranslateMap {
    private final Translator translator;

    Map<String, String> translate(
            String sourceLang,
            String targetLang,
            Map<String, String> sourceTexts,
            Map<String, String> targetTexts) {

        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : sourceTexts.entrySet()) {
            String key = entry.getKey();
            String sourceText = entry.getValue();
            String targetText = targetTexts.get(key);
            if (targetText != null && !targetText.isEmpty()) {
                // Skip already translated texts
                result.put(key, targetText);
                continue;
            }
            String translatedText = translator.translate(sourceText, sourceLang, targetLang);
            result.put(key, translatedText);
        }

        return result;
    }
}
