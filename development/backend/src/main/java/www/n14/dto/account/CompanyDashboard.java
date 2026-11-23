package www.n14.dto.account;

/**
 * Trang tổng quan Admin doanh nghiệp (thiết kế đợt 4 mục 5.4, đợt 5 mục 6.1).
 * shortcut: pendingContracts luôn 0 cho tới lượt 5b (hợp đồng).
 */
public record CompanyDashboard(boolean tempEmployeeCode, long pendingInvitations, long pendingPriceLists,
        long pendingContracts) {
}
