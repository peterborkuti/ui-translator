package hu.bp.uitranslator.core;

import hu.bp.uitranslator.translate.TranslatorMockImpl;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TranslateMapTest {
    TranslateMap translateMap = new TranslateMap(new TranslatorMockImpl());

    @Test
    void skipsAlreadyTranslatedEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("k1", "hello");

        Map<String, String> target = new HashMap<>();
        target.put("k1", "hola"); // non-empty -> should be skipped

        Map<String, String> result = translateMap.translate("en", "es", source, target);

        assertEquals(1, result.size());
        assertEquals("hola", result.get("k1"));
    }

    @Test
    void translatesMissingEntriesAndForwardsLangs() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "one");
        source.put("b", "two");

        Map<String, String> target = new HashMap<>(); // empty -> all should be translated

        Map<String, String> result = translateMap.translate("en", "fr", source, target);

        assertEquals(2, result.size());
        assertEquals("Translated(en->fr): one", result.get("a"));
        assertEquals("Translated(en->fr): two", result.get("b"));
    }

    @Test
    void treatsEmptyTargetAsUntranslated() {
        Map<String, String> source = new HashMap<>();
        source.put("k", "hi");

        Map<String, String> target = new HashMap<>();
        target.put("k", ""); // empty -> should be treated as untranslated

        Map<String, String> result = translateMap.translate("de", "en", source, target);

        assertEquals("Translated(de->en): hi", result.get("k"));
    }
}
