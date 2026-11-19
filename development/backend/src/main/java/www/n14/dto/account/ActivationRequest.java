package www.n14.dto.account;

import jakarta.validation.constraints.NotBlank;

public record ActivationRequest(@NotBlank(message = "Link kích hoạt không còn hiệu lực.") String token) {
}
