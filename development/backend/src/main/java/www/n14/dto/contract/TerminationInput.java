package www.n14.dto.contract;

import java.time.LocalDate;
import www.n14.entity.contract.TerminationKind;

/** UC-21 bước 3, luồng 3a.1, 1b.1: terminationDate bỏ trống khi kind là CANCEL. */
public record TerminationInput(TerminationKind kind, String reason, LocalDate terminationDate) {
}
