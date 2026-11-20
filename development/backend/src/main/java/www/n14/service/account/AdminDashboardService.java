package www.n14.service.account;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.AdminDashboardResponse;
import www.n14.dto.account.AdminDashboardResponse.LockEvent;
import www.n14.dto.account.PendingVerificationResponse;
import www.n14.entity.account.CompanyStatus;
import www.n14.entity.supplier.SupplierStatus;
import www.n14.repository.account.CompanyLockLogRepository;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.repository.supplier.VerificationSubmissionRepository;

/** Trang tổng quan quản trị nền tảng: chỉ số liệu tài khoản, không dữ liệu giao dịch (BR-03.9). */
@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    static final int QUEUE_SIZE = 5;

    private final VerificationSubmissionRepository submissions;
    private final SupplierRepository suppliers;
    private final CompanyRepository companies;
    private final CompanyLockLogRepository lockLogs;

    @Transactional(readOnly = true)
    public AdminDashboardResponse summary() {
        // shortcut: đọc cả danh sách chờ để đếm và lấy 5 dòng đầu; hàng chờ lớn thì tách truy vấn count và Limit.
        List<PendingVerificationResponse> pending = submissions.findAwaitingReview().stream()
                .map(PendingVerificationResponse::from).toList();
        return new AdminDashboardResponse(pending.size(), suppliers.countByStatus(SupplierStatus.VERIFIED),
                companies.countByStatus(CompanyStatus.ACTIVE), companies.countByStatus(CompanyStatus.DISABLED),
                pending.subList(0, Math.min(QUEUE_SIZE, pending.size())),
                lockLogs.findTop5ByOrderByOccurredAtDescIdDesc().stream().map(LockEvent::from).toList());
    }
}
