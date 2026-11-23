package www.n14.service.contract;

import java.time.LocalDate;

/** Quy tắc ngày của bảng giá, hàm thuần (thiết kế đợt 5 mục 8, đề xuất 7). */
public final class PriceListRules {

    private PriceListRules() {}

    /**
     * BR-17.2: ngày áp dụng đề xuất nếu doanh nghiệp xác nhận trước ngày đó; xác nhận vào chính ngày đề xuất hoặc muộn
     * hơn thì là ngày hôm sau ngày xác nhận. Không áp giá hồi tố.
     */
    public static LocalDate effectiveDate(LocalDate proposed, LocalDate today) {
        return proposed != null && proposed.isAfter(today) ? proposed : today.plusDays(1);
    }
}
