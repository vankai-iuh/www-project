package www.n14.dto.account;

/** Trang tổng quan Admin doanh nghiệp (thiết kế đợt 4 mục 5.4, đợt 5 mục 6.1). */
public record CompanyDashboard(boolean tempEmployeeCode, long pendingInvitations, long pendingPriceLists,
        long pendingContracts) {
}
