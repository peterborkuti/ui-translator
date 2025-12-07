package hu.bp.uitranslator.core;

import hu.bp.uitranslator.translate.TranslatorMockImpl;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class TranslateDirectoryTest {
    TranslateMap translateMap = new TranslateMap(new TranslatorMockImpl());
    TranslateDirectory translateDirectory = new TranslateDirectory(translateMap);
    @Test
    void testTranslate() throws IOException {
        Resource i18n = new ClassPathResource("i18n");
        translateDirectory.translate(i18n.getFilePath().toString());
    }

}