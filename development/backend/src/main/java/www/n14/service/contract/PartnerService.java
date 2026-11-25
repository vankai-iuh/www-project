package www.n14.service.contract;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.contract.ContractRow;
import www.n14.dto.contract.PartnerDetail;
import www.n14.dto.contract.PartnerDetail.Partner;
import www.n14.dto.contract.PartnerRow;
import www.n14.dto.contract.PartnerRow.ContractRef;
import www.n14.dto.contract.PartnerRow.PriceListRef;
import www.n14.dto.contract.PriceListRow;
import www.n14.entity.account.Company;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.contract.PriceListVersionRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.PartnershipRepository;

/**
 * Trang đối tác (UC-16 bước 1, 2; UC-17 bước 1; thiết kế đợt 5 mục 3). Doanh nghiệp không thấy bảng giá nháp.
 * Doanh nghiệp không thấy hợp đồng chưa từng gửi (mục 8, đề xuất 8).
 */
@Service
@RequiredArgsConstructor
public class PartnerService {

    private static final Predicate<PriceListVersion> ALL = v -> true;
    private static final Predicate<PriceListVersion> NOT_DRAFT = v -> v.getStatus() != PriceListStatus.DRAFT;
    private static final Predicate<Contract> SENT_EVER = c -> c.getSentAt() != null;

    private final PartnershipRepository partnerships;
    private final PriceListVersionRepository versions;
    private final KitchenRepository kitchens;
    private final ContractRepository contracts;

    @Transactional(readOnly = true)
    public List<PartnerRow> supplierPartners(long supplierId) {
        List<Partnership> found = partnerships.findBySupplierIdAndStatusOrderByCompanyLegalNameAscIdAsc(supplierId,
                PartnershipStatus.ACTIVE);
        return rows(found, ALL, c -> true, p -> p.getCompany().getId(), p -> p.getCompany().getLegalName());
    }

    @Transactional(readOnly = true)
    public List<PartnerRow> companyPartners(long companyId) {
        List<Partnership> found = partnerships.findByCompanyIdAndStatusOrderBySupplierDisplayNameAscIdAsc(companyId,
                PartnershipStatus.ACTIVE);
        return rows(found, NOT_DRAFT, SENT_EVER, p -> p.getSupplier().getId(), p -> p.getSupplier().getDisplayName());
    }

    @Transactional(readOnly = true)
    public PartnerDetail supplierDetail(long supplierId, long partnershipId) {
        Partnership p = partnerships.findByIdAndSupplierId(partnershipId, supplierId).orElseThrow(PartnerService::notFound);
        Company c = p.getCompany();
        return detail(p, new Partner(c.getId(), c.getLegalName(), c.getTaxCode(), c.getAddress().fullText()), ALL,
                x -> true, c.getLegalName());
    }

    @Transactional(readOnly = true)
    public PartnerDetail companyDetail(long companyId, long partnershipId) {
        Partnership p = partnerships.findByIdAndCompanyId(partnershipId, companyId).orElseThrow(PartnerService::notFound);
        Supplier s = p.getSupplier();
        String address = kitchens.findBySupplierIdAndCode(s.getId(), Kitchen.FIRST_CODE)
                .map(k -> k.getAddress().fullText()).orElse(null);
        return detail(p, new Partner(s.getId(), s.getDisplayName(), s.getTaxCode(), address), NOT_DRAFT, SENT_EVER,
                s.getDisplayName());
    }

    private List<PartnerRow> rows(List<Partnership> found, Predicate<PriceListVersion> visible,
            Predicate<Contract> contractVisible, Function<Partnership, Long> partnerId,
            Function<Partnership, String> partnerName) {
        Map<Long, List<PriceListVersion>> byPair = found.isEmpty() ? Map.of()
                : versions.findByPartnershipIdIn(found.stream().map(Partnership::getId).toList()).stream()
                        .filter(visible).collect(Collectors.groupingBy(v -> v.getPartnership().getId()));
        Map<Long, List<Contract>> contractsByPair = found.isEmpty() ? Map.of()
                : contracts.findByPartnershipIdIn(found.stream().map(Partnership::getId).toList()).stream()
                        .filter(contractVisible).collect(Collectors.groupingBy(c -> c.getPartnership().getId()));
        return found.stream().map(p -> {
            PriceListRef latest = byPair.getOrDefault(p.getId(), List.of()).stream()
                    .min(PriceListService.NEWEST_FIRST)
                    .map(v -> new PriceListRef(v.getId(), v.getVersionNo(), v.getStatus())).orElse(null);
            ContractRef contract = contractsByPair.getOrDefault(p.getId(), List.of()).stream()
                    .max(Comparator.comparing(Contract::getId))
                    .map(c -> new ContractRef(c.getId(), c.getContractNo(), c.getStatus())).orElse(null);
            return new PartnerRow(p.getId(), partnerId.apply(p), partnerName.apply(p), p.getStartedAt(), latest,
                    contract);
        }).toList();
    }

    private PartnerDetail detail(Partnership p, Partner partner, Predicate<PriceListVersion> visible,
            Predicate<Contract> contractVisible, String partnerName) {
        List<PriceListRow> priceLists = versions.findByPartnershipId(p.getId()).stream().filter(visible)
                .sorted(PriceListService.NEWEST_FIRST).map(v -> PriceListRow.of(v, partnerName)).toList();
        List<ContractRow> contractRows = contracts.findByPartnershipIdOrderByIdDesc(p.getId()).stream()
                .filter(contractVisible).map(c -> ContractRow.of(c, partnerName)).toList();
        return new PartnerDetail(p.getId(), p.getStatus(), p.getStartedAt(), partner, priceLists, contractRows);
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, PriceListService.PARTNER_NOT_FOUND);
    }
}
