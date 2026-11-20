package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MeResponse;
import www.n14.security.CurrentUser;
import www.n14.service.account.AccountService;

@Tag(name = "account")
@RestController
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accounts;

    /** Frontend lấy thông tin người dùng từ đây, không tự giải mã token (ADR-004). */
    @Operation(summary = "UC-03 Người đang đăng nhập")
    @GetMapping("/api/account/me")
    public MeResponse me() {
        return accounts.me(CurrentUser.get().accountId());
    }
}
