package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.SetPasswordRequest;
import www.n14.service.account.EmployeeService;

/** UC-04 bước 5, BR-04.9: nhân viên đặt mật khẩu bằng link trong email. */
@Tag(name = "account")
@RestController
@RequiredArgsConstructor
public class PasswordController {

    private final EmployeeService employees;

    @Operation(summary = "UC-04 Đặt mật khẩu bằng token trong email")
    @PostMapping("/api/public/password/set")
    public MessageResponse set(@Valid @RequestBody SetPasswordRequest request) {
        return employees.setPassword(request.token(), request.password());
    }
}
