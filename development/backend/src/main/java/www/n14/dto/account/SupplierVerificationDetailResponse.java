package www.n14.dto.account;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.entity.supplier.SubmissionStatus;
import www.n14.entity.supplier.SupplierStatus;

/** UC-06 bước 4: hồ sơ nhà cung cấp và lịch sử các lần gửi, mới nhất trước. Không trả khóa lưu file. */
public record SupplierVerificationDetailResponse(long supplierId, String legalName, String taxCode,
        SupplierStatus supplierStatus, KitchenInfo kitchen, Contact contact, FoodSafetyCert foodSafetyCert,
        List<Submission> submissions) {

    public record KitchenInfo(String address, String wardName, String provinceName) {
    }

    public record Contact(String fullName, String email, String phone) {
    }

    public record FoodSafetyCert(String fileName, LocalDate issuedOn, LocalDate expiresOn) {
    }

    public record Submission(long submissionId, SubmissionStatus status, Instant submittedAt, String reason,
            Instant reviewedAt, String reviewerName, String businessLicenseFileName) {
    }
}
