package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.ActivationRequest;
import www.n14.dto.account.CompanyRegistrationRequest;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.RegistrationResponse;
import www.n14.service.account.RegistrationService;

@Tag(name = "account")
@RestController
@RequestMapping("/api/public/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrations;

    @Operation(summary = "UC-01 Đăng ký tài khoản doanh nghiệp")
    @PostMapping("/company")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse registerCompany(@Valid @RequestBody CompanyRegistrationRequest request) {
        return registrations.register(request);
    }

    @Operation(summary = "UC-01 Kích hoạt tài khoản bằng token trong link")
    @PostMapping("/activate")
    public MessageResponse activate(@Valid @RequestBody ActivationRequest request) {
        return new MessageResponse(registrations.activate(request.token()));
    }

    @Operation(summary = "UC-01 Gửi lại link kích hoạt tới email đã khai")
    @PostMapping("/{id}/resend")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resend(@PathVariable long id) {
        registrations.resend(id);
    }
}
