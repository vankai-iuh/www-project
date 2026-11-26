package www.n14.dto.contract;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.contract.BillingCycle;
import www.n14.entity.contract.ContractStatus;
import www.n14.entity.contract.TerminationKind;
import www.n14.entity.contract.TerminationStatus;

/** Thiết kế đợt 5 mục 9.6: partyA là doanh nghiệp, partyB là nhà cung cấp. */
public record ContractDetail(Long id, String contractNo, ContractStatus status, Long partnershipId, String templateName,
        PartyA partyA, PartyB partyB, String servingTarget, List<Scope> scopes, Delivery delivery, LocalDate startDate,
        LocalDate endDate, BillingCycle billingCycle, Integer paymentDueDays, Integer noticeDays, String priceClause,
        String partBText, Instant sentAt, boolean hasSentPdf, Instant confirmedAt, String confirmedByName,
        boolean hasScan, String scanFileName, String rejectReason, String cancelReason,
        List<MealTypeOption> supplierMealTypes, LocalDate terminationDate, LocalDate lastServiceDate,
        LocalDate earliestUnilateralDate, List<Termination> terminationRequests) {

    public record PartyA(String legalName, String taxCode, String address, String representative,
            String representativeTitle) {}

    public record PartyB(String legalName, String taxCode, String address, String representative,
            String representativeTitle, Kitchen kitchen) {}

    public record Kitchen(String code, String name, String address) {}

    public record Scope(Long mealTypeId, String mealTypeName, List<String> weekdays, Integer expectedMin,
            Integer expectedMax) {}

    public record Delivery(String pointName, String street, Long wardId, String wardName, Long provinceId,
            String provinceName, String receiverName, String receiverPhone, String note) {}

    public record MealTypeOption(Long id, String name) {}

    /** UC-21: yêu cầu chấm dứt hoặc hủy, mới nhất trước; side là bên gửi. */
    public record Termination(Long id, TerminationKind kind, OrganizationType side, String reason,
            LocalDate terminationDate, TerminationStatus status, String responseReason, Instant createdAt,
            Instant respondedAt) {}
}
