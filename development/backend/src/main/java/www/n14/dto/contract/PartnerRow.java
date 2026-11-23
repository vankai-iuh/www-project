package www.n14.dto.contract;

import java.time.Instant;
import www.n14.entity.contract.PriceListStatus;

/** Thiết kế đợt 5 mục 9.3: quan hệ hợp tác ACTIVE kèm bảng giá, hợp đồng mới nhất. */
public record PartnerRow(Long partnershipId, Long partnerId, String partnerName, Instant startedAt,
        PriceListRef latestPriceList, ContractRef latestContract) {

    public record PriceListRef(Long id, Integer versionNo, PriceListStatus status) {}

    /** shortcut: luôn null cho tới khi có entity Contract, nối ở lượt 5b. */
    public record ContractRef(Long id, String contractNo, String status) {}
}
