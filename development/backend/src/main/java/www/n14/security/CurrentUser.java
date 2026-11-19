package www.n14.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Người đang đăng nhập, đọc từ JWT (hướng dẫn 0.5). Service lọc dữ liệu theo tổ chức của người này. */
public record CurrentUser(long accountId, String accountType) {

    public static CurrentUser get() {
        if (!(SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken auth)) {
            throw new IllegalStateException("No authenticated user");
        }
        var jwt = auth.getToken();
        return new CurrentUser(Long.parseLong(jwt.getSubject()), jwt.getClaimAsString("account_type"));
    }
}
