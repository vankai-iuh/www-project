package www.n14.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Nhóm cấu hình app.jwt (ADR-004, hướng dẫn 0.4). secret đặt trong application-local.yaml, không commit. */
@ConfigurationProperties("app.jwt")
public record JwtProperties(
        String secret,
        long accessTokenMinutes,
        long refreshIdleMinutes,
        long refreshMaxHours,
        boolean cookieSecure) {
}
