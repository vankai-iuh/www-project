package www.n14.service.contract;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.repository.contract.PriceListVersionRepository;

/**
 * BR-17.4, Q-77: giá và cơ cấu của một ngày tra theo ngày phục vụ, không theo trạng thái. Dùng ở UC-27, UC-29, UC-34
 * (thiết kế đợt 5 mục 9.1); trong đợt này chưa có nơi gọi.
 */
@Component
@RequiredArgsConstructor
public class PriceLookup {

    private static final EnumSet<PriceListStatus> APPLIED =
            EnumSet.of(PriceListStatus.CONFIRMED, PriceListStatus.ACTIVE, PriceListStatus.SUPERSEDED);

    private final PriceListVersionRepository versions;

    /** Phiên bản đã xác nhận có ngày hiệu lực lớn nhất không sau date. */
    @Transactional(readOnly = true)
    public Optional<PriceListVersion> versionFor(long partnershipId, LocalDate date) {
        return versions.findFirstByPartnershipIdAndStatusInAndEffectiveDateLessThanEqualOrderByEffectiveDateDescVersionNoDesc(
                partnershipId, APPLIED, date);
    }
}
