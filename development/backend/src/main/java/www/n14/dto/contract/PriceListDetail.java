package www.n14.dto.contract;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.dto.menu.PackageSummary.SummaryPortion;
import www.n14.entity.contract.PriceListStatus;
import www.n14.service.contract.PriceListDiff;

/** Thiết kế đợt 5 mục 9.4. previousRejectReason: lý do từ chối của nguồn chép khi nguồn là phiên bản bị từ chối. */
public record PriceListDetail(Long id, Long partnershipId, String partnerName, Integer versionNo,
        PriceListStatus status, LocalDate proposedEffectiveDate, LocalDate effectiveDate, String note,
        String adjustmentReason, String rejectReason, String previousRejectReason, boolean requiresReason,
        Instant sentAt, Instant respondedAt, String confirmedByName, List<PackageLine> packages, PriceListDiff diff) {

    public record PackageLine(Long itemId, Long packageId, String code, String name, BigDecimal unitPrice,
            List<SummaryPortion> portions) {}
}
