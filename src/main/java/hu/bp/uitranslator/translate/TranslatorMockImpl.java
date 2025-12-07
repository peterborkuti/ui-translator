package hu.bp.uitranslator.translate;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TranslatorMockImpl implements  Translator {
    @Override
    public String translate(String text, String sourceLang, String targetLang) {
        return "Translated(" + sourceLang + "->" + targetLang + "): " + text;
    }

    @Override
    public List<String> batchTranslate(List<String> text, String sourceLang, String targetLang) {
        return text.stream()
                .map(t -> translate(t, sourceLang, targetLang))
                .toList();
    }
}
