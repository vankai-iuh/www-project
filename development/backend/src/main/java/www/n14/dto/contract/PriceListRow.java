package www.n14.dto.contract;

import java.time.LocalDate;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;

/** Một dòng phiên bản bảng giá (thiết kế đợt 5 mục 9.3). partnerName là tên của bên kia. */
public record PriceListRow(Long id, Integer versionNo, PriceListStatus status, LocalDate proposedEffectiveDate,
        LocalDate effectiveDate, Long partnershipId, String partnerName) {

    public static PriceListRow of(PriceListVersion v, String partnerName) {
        return new PriceListRow(v.getId(), v.getVersionNo(), v.getStatus(), v.getProposedEffectiveDate(),
                v.getEffectiveDate(), v.getPartnership().getId(), partnerName);
    }
}
