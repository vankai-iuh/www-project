package www.n14.dto.contract;

import jakarta.validation.constraints.NotNull;
import www.n14.exception.GlobalExceptionHandler;

public record AddPackageRequest(@NotNull(message = GlobalExceptionHandler.INVALID_VALUE) Long templatePackageId) {
}
