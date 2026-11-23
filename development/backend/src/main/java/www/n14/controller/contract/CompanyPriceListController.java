package www.n14.controller.contract;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.contract.PartnerDetail;
import www.n14.dto.contract.PartnerRow;
import www.n14.dto.contract.PriceListDetail;
import www.n14.dto.contract.PriceListResult;
import www.n14.dto.contract.PriceListRow;
import www.n14.dto.supplier.DeclineInvitationRequest;
import www.n14.security.CurrentUser;
import www.n14.service.contract.PartnerService;
import www.n14.service.contract.PriceListService;

/** UC-17 phía doanh nghiệp (thiết kế đợt 5 mục 9.3, 9.5); chỉ COMPANY_ADMIN. */
@Tag(name = "contract")
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyPriceListController {

    private final PartnerService partners;
    private final PriceListService priceLists;

    @Operation(summary = "UC-17 bước 1 Nhà cung cấp đang hợp tác")
    @GetMapping("/partners")
    public List<PartnerRow> partners() {
        return partners.companyPartners(companyId());
    }

    @Operation(summary = "Chi tiết đối tác kèm các phiên bản bảng giá đã gửi")
    @GetMapping("/partners/{partnershipId}")
    public PartnerDetail partner(@PathVariable long partnershipId) {
        return partners.companyDetail(companyId(), partnershipId);
    }

    @Operation(summary = "Phiên bản bảng giá mọi đối tác, không gồm bản nháp")
    @GetMapping("/price-lists")
    public List<PriceListRow> list(@RequestParam(required = false) String status) {
        return priceLists.companyList(companyId(), status);
    }

    @Operation(summary = "UC-17 bước 2 Xem phiên bản kèm so sánh")
    @GetMapping("/price-lists/{id}")
    public PriceListDetail get(@PathVariable long id) {
        return priceLists.companyGet(companyId(), id);
    }

    @Operation(summary = "UC-17 bước 3, 4 Xác nhận bảng giá")
    @PostMapping("/price-lists/{id}/confirm")
    public PriceListResult confirm(@PathVariable long id) {
        CurrentUser me = CurrentUser.get();
        return priceLists.confirm(me.companyId(), me.accountId(), id);
    }

    @Operation(summary = "UC-17 luồng 3a Từ chối kèm lý do")
    @PostMapping("/price-lists/{id}/reject")
    public PriceListResult reject(@PathVariable long id, @RequestBody(required = false) DeclineInvitationRequest request) {
        return priceLists.reject(companyId(), id, request == null ? null : request.reason());
    }

    @Operation(summary = "BR-17.4 Áp dụng bảng giá đã tới ngày hiệu lực (thay tác vụ 00:00)")
    @PostMapping("/price-lists/{id}/activate")
    public PriceListResult activate(@PathVariable long id) {
        return priceLists.activate(companyId(), id);
    }

    private static long companyId() {
        return CurrentUser.get().companyId();
    }
}
