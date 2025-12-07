package hu.bp.uitranslator.core;

import ch.qos.logback.core.joran.sanity.Pair;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranslateDirectory {
    private final TranslateMap translateMap;
    private static final List<String> EUROPEAN_LANGUAGES = List.of(
            "es", "fr", "de", "it", "pt", "nl", "sv", "da", "fi", "no", "pl", "cs", "hu", "ro", "bg", "el", "hr", "sk", "sl", "lt", "lv", "et"
    );

    @Value
    private static class TranslationFile {
        Path path;
        TranslationData translationData;

        public String getFileName() {
            return path.getFileName().toString();
        }

        public TranslationFile update(Map<String, String> translations) {
            TranslationData updatedData = new TranslationData(translationData.getLanguage(), translations);
            return new TranslationFile(path, updatedData);
        }
    }

    public void translate(String directory) {
        Path dir = Paths.get(directory);
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            log.warn("Directory does not exist or is not a directory: {}", directory);
            return;
        }

        Map<String, TranslationFile> translationFiles;
        try (Stream<Path> stream = Files.list(dir)) {
            translationFiles = stream.filter(Files::isRegularFile)
                    .map(path -> new TranslationFile(path, openLanguageFile(directory, path.getFileName().toString())))
                    .filter(tf -> tf.getTranslationData() != null)
                    .filter(tf -> tf.getTranslationData().getLanguage() != null)
                    .collect(Collectors.toMap(tf -> tf.getTranslationData().getLanguage().toLowerCase(), Function.identity()));
        } catch (IOException e) {
            log.error("Failed to list files in directory: {}", directory, e);
            return;
        }

        TranslationFile enTranslationFile = translationFiles.get("en");
        if (enTranslationFile == null || enTranslationFile.getTranslationData() == null || enTranslationFile.getTranslationData().getTranslations().isEmpty()) {
            log.error("English translation file (en.json) not found in directory: {} or en translation is empty", directory);
            return;
        }

        Map<String, String> enTranslations = enTranslationFile.getTranslationData().getTranslations();
        List<TranslationFile> translatedFiles = EUROPEAN_LANGUAGES.stream().map(lang ->
                createTranslation(enTranslations, translationFiles.get(lang), dir, lang)).collect(Collectors.toList());

        translatedFiles.forEach(this::writeTranslationFile);
    }

    private void writeTranslationFile(TranslationFile translationFile) {
        try {
            String jsonContent = JsonMapper.builder().build()
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(translationFile.getTranslationData().getTranslations());
            Files.writeString(translationFile.getPath(), jsonContent, StandardCharsets.UTF_8);
            log.info("Wrote translation file: {}", translationFile.getPath().toString());
        } catch (IOException e) {
            log.error("Failed to write translation file: {}", translationFile.getPath().toString(), e);
        }
    }

    private TranslationFile createTranslation(Map<String, String> enTranslations, TranslationFile targetFile, Path dir, String lang) {
        if (targetFile == null) {
            log.warn("Translation file for language '{}' not found in directory: {}", lang, dir.toString());
            targetFile = new TranslationFile(
                    dir.resolve(lang + ".json"),
                    new TranslationData(lang)
            );
        }

        TranslationData targetTranslationData = targetFile.getTranslationData();
        Map<String, String> translatedMap = translateMap.translate(
                "en",
                lang,
                enTranslations,
                targetTranslationData.getTranslations()
        );

        return targetFile.update(translatedMap);
    }

    private TranslationData openLanguageFile(String directory, String fileName) {
        Path file = Paths.get(directory, fileName);
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            log.warn("File not found or not a regular file: {}/{}", directory, fileName);
            return null;
        }

        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            return new TranslationData(fileName, content);
        } catch (IOException e) {
            log.error("Failed to read file: {}/{}", directory, fileName, e);
            return null;
        }
    }
}
