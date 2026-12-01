package www.n14.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.ai.semantic-search")
public record AiProperties(int candidateLimit, double minScore, Duration syncDelay, int syncBatch) {
}