package www.n14.dto.contract;

import java.time.Instant;
import java.util.List;
import www.n14.entity.supplier.PartnershipStatus;

/** Thiết kế đợt 5 mục 9.3. shortcut: contracts luôn rỗng cho tới lượt 5b (entity Contract, ContractRow). */
public record PartnerDetail(Long partnershipId, PartnershipStatus status, Instant startedAt, Partner partner,
        List<PriceListRow> priceLists, List<Object> contracts) {

    public record Partner(Long id, String name, String taxCode, String address) {}
}
