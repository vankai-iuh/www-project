package www.n14.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import www.n14.config.JwtProperties;

/**
 * Cấp access token hạn ngắn (ADR-004). Token chỉ mang id tài khoản; vai trò đọc
 * lại từ cơ sở dữ liệu.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder encoder;
    private final Clock clock;
    private final JwtProperties jwt;

    /** Cấp access token chỉ mang id tài khoản, hết hạn sau app.jwt.access-token-minutes. */
    public String issueAccessToken(long accountId) {
        Instant now = Instant.now(clock);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(Long.toString(accountId))
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(jwt.accessTokenMinutes())))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
