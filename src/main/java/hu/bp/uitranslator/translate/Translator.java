package hu.bp.uitranslator.translate;

import java.util.List;

public interface Translator {
    String translate(String text, String sourceLang, String targetLang);
    List<String> batchTranslate(List<String> text, String sourceLang, String targetLang);
}
