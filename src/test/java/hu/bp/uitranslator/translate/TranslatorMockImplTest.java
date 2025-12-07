package hu.bp.uitranslator.translate;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class TranslatorMockImplTest {
    private final Translator translator = new TranslatorMockImpl();

    @Test
    void translate_returnsExpectedFormat_forNormalStrings() {
        assertEquals("Translated(en->fr): Hello", translator.translate("Hello", "en", "fr"));
    }

    @Test
    void translate_handlesEmptyStrings() {
        assertEquals("Translated(->): ", translator.translate("", "", ""));
    }

    @Test
    void translate_handlesNullValues() {
        assertEquals("Translated(null->fr): null", translator.translate((String)null, null, "fr"));
        assertEquals("Translated(en->null): text", translator.translate("text", "en", null));
    }
}