package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.security.CurrentUser;

@Tag(name = "account")
@RestController
public class AccountController {

    /** Frontend lấy thông tin người dùng từ đây, không tự giải mã token (ADR-004). UC-41 bổ sung họ tên, tổ chức. */
    @Operation(summary = "Người đang đăng nhập")
    @GetMapping("/api/account/me")
    public CurrentUser me() {
        return CurrentUser.get();
    }
}
