package www.n14.service.contract;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import www.n14.dto.contract.ContractRequest;
import www.n14.entity.account.Ward;
import www.n14.entity.contract.BillingCycle;
import www.n14.entity.menu.MealType;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.repository.account.WardRepository;

/**
 * Kiểm nội dung hợp đồng khi lưu và trước khi gửi (UC-18, thiết kế đợt 5 mục 5.2): lỗi theo đường dẫn trường, câu
 * chung 6.1. Tách khỏi ContractService để luồng trạng thái và luật kiểm dữ liệu đọc, sửa riêng.
 */
@Component
@RequiredArgsConstructor
class ContractValidator {

    // Câu lỗi từng trường (thiết kế đợt 5 mục 5.2); câu chung là câu 6.1.
    static final String REQUIRED = "Vui lòng nhập thông tin này.";
    static final String TOO_LONG = "Tối đa %d ký tự.";
    static final String INVALID_CHARS = "Nội dung chứa ký tự không hợp lệ.";
    private static final Pattern CONTROL = Pattern.compile("[\\p{Cntrl}&&[^\\r\\n\\t]]");
    static final String SCOPES_REQUIRED = "Vui lòng thêm ít nhất một loại bữa.";
    static final String MEAL_TYPE_REQUIRED = "Vui lòng chọn loại bữa.";
    static final String MEAL_TYPE_NOT_SERVED = "Loại bữa không có trong ca phục vụ của nhà cung cấp.";
    static final String MEAL_TYPE_DUPLICATE = "Loại bữa bị trùng.";
    static final String WEEKDAYS_REQUIRED = "Vui lòng chọn ít nhất một ngày phục vụ.";
    static final String EXPECTED_RANGE = "Số suất dự kiến từ 1 đến 100.000.";
    static final String EXPECTED_ORDER = "Số suất tối đa không được nhỏ hơn số suất tối thiểu.";
    static final String WARD_REQUIRED = "Vui lòng chọn Phường/Xã.";
    static final String PHONE_INVALID = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.";                  // Q-90
    static final String END_AFTER_START = "Ngày kết thúc phải sau ngày bắt đầu.";                         // BR-18.8
    static final String CYCLE_REQUIRED = "Vui lòng chọn chu kỳ thanh toán.";
    static final String DUE_DAYS_RANGE = "Hạn thanh toán từ 1 đến 90 ngày.";
    static final String NOTICE_DAYS_RANGE = "Số ngày báo trước từ 1 đến 365 ngày.";

    static final int MAX_TEXT = 255;
    static final int MAX_NOTE = 1000;
    static final int MAX_PART_B = 50_000;
    static final int MAX_EXPECTED = 100_000;
    static final List<String> WEEKDAYS = List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN");
    private static final Pattern PHONE = Pattern.compile("0\\d{9}");

    private final WardRepository wards;

    /** Bảng mục 5.2; lỗi theo đường dẫn, câu chung 6.1. Trả Phường/Xã giao hàng đã kiểm. */
    Ward validate(ContractRequest r, Supplier supplier) {
        Map<String, String> e = new LinkedHashMap<>();
        text(e, "representativeA", r.representativeA(), MAX_TEXT, true);
        text(e, "representativeATitle", r.representativeATitle(), MAX_TEXT, true);
        text(e, "representativeB", r.representativeB(), MAX_TEXT, true);
        text(e, "representativeBTitle", r.representativeBTitle(), MAX_TEXT, true);
        text(e, "servingTarget", r.servingTarget(), MAX_TEXT, true);
        if (r.scopes() == null || r.scopes().isEmpty()) {
            e.put("scopes", SCOPES_REQUIRED);
        } else {
            Set<Long> served = new HashSet<>(supplier.getMealTypes().stream().map(MealType::getId).toList());
            Set<Long> seen = new HashSet<>();
            for (int i = 0; i < r.scopes().size(); i++) {
                ContractRequest.ScopeInput s = r.scopes().get(i) != null ? r.scopes().get(i)
                        : new ContractRequest.ScopeInput(null, null, null, null);
                String at = "scopes[" + i + "].";
                if (s.mealTypeId() == null) {
                    e.put(at + "mealTypeId", MEAL_TYPE_REQUIRED);
                } else if (!served.contains(s.mealTypeId())) {
                    e.put(at + "mealTypeId", MEAL_TYPE_NOT_SERVED);
                } else if (!seen.add(s.mealTypeId())) {
                    e.put(at + "mealTypeId", MEAL_TYPE_DUPLICATE);
                }
                if (s.weekdays() == null || s.weekdays().isEmpty()
                        || s.weekdays().stream().anyMatch(x -> x == null || !WEEKDAYS.contains(x))) {
                    e.put(at + "weekdays", WEEKDAYS_REQUIRED);
                }
                if (!inRange(s.expectedMin(), 1, MAX_EXPECTED)) {
                    e.put(at + "expectedMin", EXPECTED_RANGE);
                }
                if (!inRange(s.expectedMax(), 1, MAX_EXPECTED)) {
                    e.put(at + "expectedMax", EXPECTED_RANGE);
                } else if (s.expectedMin() != null && s.expectedMax() < s.expectedMin()) {
                    e.put(at + "expectedMax", EXPECTED_ORDER);
                }
            }
        }
        ContractRequest.DeliveryInput d = r.delivery() != null ? r.delivery()
                : new ContractRequest.DeliveryInput(null, null, null, null, null, null);
        text(e, "delivery.pointName", d.pointName(), MAX_TEXT, true);
        text(e, "delivery.street", d.street(), MAX_TEXT, true);
        Ward ward = d.wardId() == null ? null : wards.findById(d.wardId()).orElse(null);
        if (ward == null) {
            e.put("delivery.wardId", WARD_REQUIRED);
        }
        text(e, "delivery.receiverName", d.receiverName(), MAX_TEXT, true);
        if (blank(d.receiverPhone())) {
            e.put("delivery.receiverPhone", REQUIRED);
        } else if (!PHONE.matcher(d.receiverPhone()).matches()) {
            e.put("delivery.receiverPhone", PHONE_INVALID);
        }
        text(e, "delivery.note", d.note(), MAX_NOTE, false);
        if (r.startDate() == null) {
            e.put("startDate", REQUIRED);
        }
        if (r.endDate() == null) {
            e.put("endDate", REQUIRED);
        } else if (r.startDate() != null && !r.endDate().isAfter(r.startDate())) {
            e.put("endDate", END_AFTER_START);
        }
        if (r.billingCycle() == null) {
            e.put("billingCycle", CYCLE_REQUIRED);
        } else if (r.billingCycle() != BillingCycle.DAY && !inRange(r.paymentDueDays(), 1, 90)) {
            e.put("paymentDueDays", DUE_DAYS_RANGE);
        }
        if (!inRange(r.noticeDays(), 1, 365)) {
            e.put("noticeDays", NOTICE_DAYS_RANGE);
        }
        text(e, "partBText", r.partBText(), MAX_PART_B, true);
        if (!e.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_FIELDS,
                    Map.of("errors", e));
        }
        return ward;
    }

    private static void text(Map<String, String> e, String path, String value, int max, boolean required) {
        if (blank(value)) {
            if (required) {
                e.put(path, REQUIRED);
            }
        } else if (value.strip().length() > max) {
            e.put(path, TOO_LONG.formatted(max));
        } else if (CONTROL.matcher(value).find()) {
            e.put(path, INVALID_CHARS);   // openhtmltopdf ném lỗi với ký tự điều khiển
        }
    }

    static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static boolean inRange(Integer v, int min, int max) {
        return v != null && v >= min && v <= max;
    }
}
