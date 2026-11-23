package www.n14.dto.account;

import jakarta.validation.constraints.NotNull;
import www.n14.entity.account.CompanyRole;

/** UC-04 luồng 3b. */
public record RoleRequest(@NotNull(message = "Vui lòng chọn quyền.") CompanyRole role) {
}
