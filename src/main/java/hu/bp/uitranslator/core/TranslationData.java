package hu.bp.uitranslator.core;

import lombok.Value;
import tools.jackson.databind.json.JsonMapper;

import java.util.Collections;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

@Value
public class TranslationData {
    SortedMap<String, String> translations;
    String language;

    public TranslationData(String language) {
        this.language = language;
        this.translations = new TreeMap<>();
    }

    public TranslationData(String language, Map<String, String> translations) {
        this.language = language;
        this.translations = new TreeMap<>(translations);
    }


    public TranslationData(String fileName, String jsonFileContent) {
        this.language = getLanguage(fileName);
        this.translations = JsonMapper.builder().build().readValue(jsonFileContent, TreeMap.class);
    }

    private String getLanguage(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        } else {
            return fileName;
        }
    }

    public String getTranslation(String key) {
        return translations.get(key);
    }

    public void setTranslation(String key, String value) {
        translations.put(key, value);
    }

    public Map<String, String> getTranslations() {
        return Collections.unmodifiableMap(translations);
    }
}
