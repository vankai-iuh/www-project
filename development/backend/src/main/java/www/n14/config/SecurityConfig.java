package www.n14.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import www.n14.security.CurrentUserConverter;

/** Xác thực bằng JWT ký HS256 (ADR-004, hướng dẫn 0.4). */
@Configuration
public class SecurityConfig {

    @Bean
    SecretKey jwtKey(JwtProperties jwt) {
        if (jwt.secret() == null) {
            throw new IllegalStateException("app.jwt.secret is not configured");
        }
        byte[] bytes = jwt.secret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 bytes for HS256");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtKey) {
        return NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain api(HttpSecurity http, CurrentUserConverter currentUser, JwtDecoder jwtDecoder)
            throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Không sử dụng http session, nên ở mỗi request sẽ khởi tạo lại Current User lấy từ DB
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/account/auth/**", "/api/public/**",
                                "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
                                "/actuator/health").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("PLATFORM_ADMIN")
                        .requestMatchers("/api/supplier/**").hasRole("SUPPLIER_ADMIN")
                        .requestMatchers("/api/company/**").hasRole("COMPANY_ADMIN")
                        .requestMatchers("/api/employee/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/menu/dishes/**", "/api/menu/dish-categories/**",
                                "/api/menu/packages/**", "/api/menu/structure-items/**").hasRole("SUPPLIER_ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2ResourceServer(o -> o.bearerTokenResolver(optionalOnPublic(currentUser, jwtDecoder))
                        .jwt(j -> j.jwtAuthenticationConverter(currentUser)))
                .build();
    }

    /**
     * API công khai đọc người gọi nếu có (UC-12: quan hệ hợp tác, lời mời đang chờ). Tài khoản không còn hoạt động
     * thì xem như khách. Token hết hạn hoặc sai thì vẫn trả 401 như API khác, để frontend làm mới token rồi gửi lại;
     * nếu xem như khách, người đã đăng nhập sẽ thấy giao diện của khách tới khi một API khác trả 401.
     */
    private static BearerTokenResolver optionalOnPublic(CurrentUserConverter currentUser, JwtDecoder jwtDecoder) {
        DefaultBearerTokenResolver standard = new DefaultBearerTokenResolver();
        return request -> {
            String token = standard.resolve(request);
            if (token == null || !request.getRequestURI().startsWith("/api/public/")) {
                return token;
            }
            try {
                currentUser.convert(jwtDecoder.decode(token));
            } catch (DisabledException inactive) {
                return null;
            } catch (JwtException expiredOrInvalid) {
                // Trả token để bộ xác thực mặc định từ chối với 401.
            }
            return token;
        };
    }
}
