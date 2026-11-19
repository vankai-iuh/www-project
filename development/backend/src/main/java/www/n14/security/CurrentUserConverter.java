package www.n14.security;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import www.n14.service.account.AccountService;

/**
 * Sau khi kiểm chữ ký JWT: đọc tài khoản theo id. Tài khoản không ACTIVE hoặc doanh nghiệp bị khóa
 * thì 401 ngay ở yêu cầu kế tiếp, dù access token còn hạn (BR-03.8, Q-64).
 */
@Component
@RequiredArgsConstructor
public class CurrentUserConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final AccountService accounts;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        CurrentUser user = accounts.loadActiveUser(Long.parseLong(jwt.getSubject()))
                .orElseThrow(() -> new DisabledException("Account is not active"));
        var authorities = user.roles().stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
        return UsernamePasswordAuthenticationToken.authenticated(user, jwt, authorities);
    }
}
