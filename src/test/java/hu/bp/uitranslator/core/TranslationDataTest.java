package hu.bp.uitranslator.core;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TranslationDataTest {

    @Test
    void constructor_withLanguageString_initializesEmptyMapAndLanguage() {
        TranslationData td = new TranslationData("es");
        assertEquals("es", td.getLanguage());
        assertNotNull(td.getTranslations());
        assertTrue(td.getTranslations().isEmpty());
    }

    @Test
    void constructor_withFilenameAndJson_parsesLanguageAndTranslations() {
        TranslationData td = new TranslationData("fr.json", "{\"hello\":\"bonjour\",\"k\":\"v\"}");
        assertEquals("fr", td.getLanguage());
        assertEquals("bonjour", td.getTranslation("hello"));
        assertEquals("v", td.getTranslation("k"));
        assertEquals(2, td.getTranslations().size());
    }

    @Test
    void setAndGetTranslation_behavesAsExpected_and_missingKeyReturnsNull() {
        TranslationData td = new TranslationData("en");
        assertNull(td.getTranslation("missing"));

        td.setTranslation("greet", "hi");
        assertEquals("hi", td.getTranslation("greet"));

        Map<String, String> all = td.getTranslations();
        assertEquals(1, all.size());
        assertTrue(all.containsKey("greet"));
    }

    @Test
    void getTranslations_returnsUnmodifiableMap() {
        TranslationData td = new TranslationData("de");
        td.setTranslation("a", "b");

        Map<String, String> map = td.getTranslations();
        assertThrows(UnsupportedOperationException.class, () -> map.put("x", "y"));
    }
}