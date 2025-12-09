package hu.bp.uitranslator.translate.google;

import com.google.cloud.translate.Translate;
import com.google.cloud.translate.TranslateOptions;
import io.github.bucket4j.Bucket;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static java.time.Duration.ofMinutes;

@Configuration
@ConditionalOnProperty(havingValue = "google", prefix = "ui.translator", name = "translator.impl")
public class GoogleTranslatorConfig {
    private static final int REQUEST_PER_MINUTE = 100;

    @Bean
    public Translate googleTranslator() {
        return TranslateOptions.getDefaultInstance().getService();
    }

    /**
     * Rate limiter for Google Translate API.
     * Limits to REQUEST_PER_MINUTE requests per minute.
     */
    @Bean
    public Bucket googleTranslatorLimiter() {
        return Bucket.builder()
                .addLimit(limit ->
                        limit.capacity(REQUEST_PER_MINUTE)
                                .refillIntervally(REQUEST_PER_MINUTE, ofMinutes(1)))
                .build();
    }
}
