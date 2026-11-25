package www.n14.dto.contract;

import java.time.LocalDate;
import java.util.List;
import www.n14.entity.contract.BillingCycle;

/**
 * UC-18 bước 5 (thiết kế đợt 5 mục 9.6). Kiểm ở ContractService theo bảng mục 5.2 để lỗi theo đường dẫn
 * (vd scopes[0].expectedMax) và để gửi kiểm lại bản đã lưu bằng cùng một hàm.
 */
public record ContractRequest(String representativeA, String representativeATitle, String representativeB,
        String representativeBTitle, String servingTarget, List<ScopeInput> scopes, DeliveryInput delivery, LocalDate startDate,
        LocalDate endDate, BillingCycle billingCycle, Integer paymentDueDays, Integer noticeDays, String partBText) {

    public record ScopeInput(Long mealTypeId, List<String> weekdays, Integer expectedMin, Integer expectedMax) {}

    /** Số điện thoại chuẩn hóa như đăng ký (Q-90): bỏ khoảng trắng, dấu chấm, dấu gạch. */
    public record DeliveryInput(String pointName, String street, Long wardId, String receiverName, String receiverPhone,
            String note) {
        public DeliveryInput {
            receiverPhone = receiverPhone == null ? null : receiverPhone.replaceAll("[\\s.\\-]", "");
        }
    }
}
