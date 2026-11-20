package www.n14.dto.account;

import java.time.Instant;
import www.n14.entity.supplier.SubmissionStatus;
import www.n14.entity.supplier.VerificationSubmission;

/** Một dòng danh sách chờ xác minh (UC-06 bước 2) và hàng chờ của trang tổng quan quản trị. */
public record PendingVerificationResponse(long supplierId, long submissionId, String legalName, String taxCode,
        Instant submittedAt, SubmissionStatus status) {

    public static PendingVerificationResponse from(VerificationSubmission s) {
        return new PendingVerificationResponse(s.getSupplier().getId(), s.getId(), s.getSupplier().getLegalName(),
                s.getSupplier().getTaxCode(), s.getSubmittedAt(), s.getStatus());
    }
}
