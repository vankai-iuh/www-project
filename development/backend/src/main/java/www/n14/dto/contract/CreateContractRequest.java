package www.n14.dto.contract;

import jakarta.validation.constraints.NotNull;

/** UC-18 bước 3. */
public record CreateContractRequest(@NotNull(message = "Vui lòng chọn mẫu hợp đồng.") Long templateId) {
}
