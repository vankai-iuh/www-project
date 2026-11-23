package www.n14.security;

import java.util.List;
import java.util.Optional;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Người đang đăng nhập, đọc lại từ cơ sở dữ liệu ở mỗi yêu cầu (0.4, BR-03.8): vai trò và tổ chức
 * lấy từ bảng, không lấy từ token. Service lọc dữ liệu theo companyId hoặc supplierId (0.5).
 */
public record CurrentUser(long accountId, List<String> roles, Long companyId, Long supplierId) {

    public static CurrentUser get() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CurrentUser user)) {
            throw new IllegalStateException("No authenticated user");
        }
        return user;
    }

    /** API công khai (/api/public/**): người gọi có token hợp lệ, rỗng khi là khách. */
    public static Optional<CurrentUser> find() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof CurrentUser user ? Optional.of(user) : Optional.empty();
    }

    public boolean companyAdmin() {
        return roles.contains("COMPANY_ADMIN");
    }
}
