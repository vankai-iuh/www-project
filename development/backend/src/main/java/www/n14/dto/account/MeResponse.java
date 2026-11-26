package www.n14.dto.account;

import java.util.List;

/** roles: COMPANY_ADMIN, EMPLOYEE, SUPPLIER_ADMIN, PLATFORM_ADMIN; frontend chọn trang chủ theo đây. */
public record MeResponse(Long id, String email, String fullName, List<String> roles, String organizationName, String phone) {
}
