package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.ProfileRequests.ForgotPassword;
import www.n14.dto.account.ProfileRequests.ResetPassword;
import www.n14.dto.account.SetPasswordRequest;
import www.n14.service.account.ProfileService;
import www.n14.service.account.EmployeeService;

/** UC-04 bước 5, BR-04.9: nhân viên đặt mật khẩu bằng link trong email; UC-41 luồng 1a: quên và đặt lại mật khẩu. */
@Tag(name = "account")
@RestController
@RequiredArgsConstructor
public class PasswordController {

    private final EmployeeService employees;
    private final ProfileService profiles;

    @Operation(summary = "UC-04 Đặt mật khẩu bằng token trong email")
    @PostMapping("/api/public/password/set")
    public MessageResponse set(@Valid @RequestBody SetPasswordRequest request) {
        return employees.setPassword(request.token(), request.password());
    }

    @Operation(summary = "UC-41 luồng 1a.1, 1a.2 Quên mật khẩu (luôn trả cùng câu)")
    @PostMapping("/api/public/password/forgot")
    public MessageResponse forgot(@Valid @RequestBody ForgotPassword request) {
        return profiles.forgot(request.email());
    }

    @Operation(summary = "UC-41 luồng 1a.3, 1a.4 Đặt lại mật khẩu bằng link trong email")
    @PostMapping("/api/public/password/reset")
    public MessageResponse reset(@Valid @RequestBody ResetPassword request) {
        return profiles.reset(request);
    }
}
