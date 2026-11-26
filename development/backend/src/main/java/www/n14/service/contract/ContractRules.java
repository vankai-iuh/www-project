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

    /** BR-21.11, BR-42.2: hợp đồng chưa kết thúc, từ DRAFT tới TERMINATING. */
    public static final Set<ContractStatus> UNFINISHED = EnumSet.of(ContractStatus.DRAFT, ContractStatus.SENT,
            ContractStatus.REJECTED, ContractStatus.CONFIRMED, ContractStatus.ACTIVE, ContractStatus.TERMINATING);

    /** Đã từng có hiệu lực hoặc đang hiệu lực: đơn trong thời hạn vẫn chốt, giao, thanh toán bình thường (BR-21.7). */
    private static final Set<ContractStatus> SERVED = EnumSet.of(ContractStatus.CONFIRMED, ContractStatus.ACTIVE,
            ContractStatus.TERMINATING, ContractStatus.EXPIRED, ContractStatus.TERMINATED);

    private ContractRules() {
    }

    /** BR-19.4, BR-27.6: thiết lập khung và thực đơn tuần được từ khi doanh nghiệp xác nhận. */
    public static boolean isSetupOpen(Contract c) {
        return CONFIRMED_UNFINISHED.contains(c.getStatus());
    }

    /** BR-19.4, BR-21.7: ngày phục vụ nằm trong thời hạn (tới ngày phục vụ cuối) của hợp đồng đã xác nhận, chưa kết thúc. */
    public static boolean coversServiceDate(Contract c, LocalDate date) {
        return isSetupOpen(c) && within(c, date);
    }

    /**
     * Chốt đơn (UC-34) cho ca đã mở: như coversServiceDate nhưng nhận cả hợp đồng vừa hết hạn hoặc chấm dứt, để tác vụ
     * chạy bù sau 00:00 vẫn chốt ca của ngày phục vụ cuối. Hợp đồng bị hủy hoặc ngày sau ngày chấm dứt thì không.
     */
    public static boolean servesDate(Contract c, LocalDate date) {
        return SERVED.contains(c.getStatus()) && within(c, date);
    }

    private static boolean within(Contract c, LocalDate date) {
        return !date.isBefore(c.getStartDate()) && !date.isAfter(c.lastServiceDate());
    }

    /** BR-18.2: hai khoảng ngày [start, end] có chung ít nhất một ngày. */
    public static boolean overlaps(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !start2.isAfter(end1);
    }
}
