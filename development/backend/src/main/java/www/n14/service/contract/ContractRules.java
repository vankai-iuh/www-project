package www.n14.service.contract;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractStatus;

/** Quy tắc thuần của hợp đồng, dùng ở các đợt sau (UC-26 đến UC-34; thiết kế đợt 5 mục 9.1). */
public final class ContractRules {

    /** BR-19.4: đã được doanh nghiệp xác nhận và chưa kết thúc. */
    public static final Set<ContractStatus> CONFIRMED_UNFINISHED =
            EnumSet.of(ContractStatus.CONFIRMED, ContractStatus.ACTIVE, ContractStatus.TERMINATING);

    private ContractRules() {
    }

    /** BR-19.4, BR-27.6: thiết lập khung và thực đơn tuần được từ khi doanh nghiệp xác nhận. */
    public static boolean isSetupOpen(Contract c) {
        return CONFIRMED_UNFINISHED.contains(c.getStatus());
    }

    /**
     * BR-19.4: ngày phục vụ nằm trong thời hạn của hợp đồng đã xác nhận.
     * shortcut: TERMINATING tính tới end_date vì chưa có cột ngày chấm dứt; sửa ở UC-21.
     */
    public static boolean coversServiceDate(Contract c, LocalDate date) {
        return isSetupOpen(c) && !date.isBefore(c.getStartDate()) && !date.isAfter(c.getEndDate());
    }

    /** BR-18.2: hai khoảng ngày [start, end] có chung ít nhất một ngày. */
    public static boolean overlaps(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !start2.isAfter(end1);
    }
}
