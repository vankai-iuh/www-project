package www.n14.dto.account;

import java.time.Instant;
import java.util.List;
import www.n14.entity.account.CompanyLockLog;
import www.n14.entity.account.CompanyStatus;

/** Trang tổng quan quản trị nền tảng (design/ui/admin-dashboard.md mục 1). */
public record AdminDashboardResponse(long pendingVerifications, long verifiedSuppliers, long activeCompanies,
        long disabledCompanies, List<PendingVerificationResponse> verificationQueue,
        List<LockEvent> recentLockEvents) {

    public record LockEvent(long companyId, String companyName, CompanyStatus newStatus, Instant occurredAt,
            String reason) {

        public static LockEvent from(CompanyLockLog log) {
            return new LockEvent(log.getCompany().getId(), log.getCompany().getLegalName(), log.getNewStatus(),
                    log.getOccurredAt(), log.getReason());
        }
    }
}
