package www.n14.dto.account;

import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyStatus;
import www.n14.entity.contract.ContractStatus;

/** UC-42: dữ liệu của trang Doanh nghiệp của quản trị nền tảng (design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 8). */
public final class AdminCompanyDtos {

    private AdminCompanyDtos() {
    }

    public record AdminCompanyRow(long id, String legalName, String taxCode, Instant activatedAt, CompanyStatus status) {

        public static AdminCompanyRow from(Company c) {
            return new AdminCompanyRow(c.getId(), c.getLegalName(), c.getTaxCode(), c.getActivatedAt(), c.getStatus());
        }
    }

    public record CompanyAdminRow(long id, String fullName, String email, AccountStatus status) {
    }

    public record OpenContractRow(long id, String contractNo, String supplierName, ContractStatus status) {
    }

    public record LockLogRow(long id, CompanyStatus newStatus, Instant occurredAt, String performedBy, String reason) {
    }

    public record AdminCompanyDetail(AdminCompanyRow company, String address, Integer workforceSize,
            List<CompanyAdminRow> admins, List<OpenContractRow> openContracts, List<LockLogRow> lockLog) {
    }

    /** Thiếu lý do được kiểm ở service vì câu khác nhau giữa khóa (6.1) và mở khóa (3a.2.1). */
    public record CompanyLockRequest(
            @Size(max = MAX_REASON, message = "Lý do tối đa 1000 ký tự.") String reason) {

        static final int MAX_REASON = 1000;
    }

    public record CompanyLockResult(AdminCompanyDetail detail, String message) {
    }
}
