package www.n14.controller.contract;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.contract.AddPackageRequest;
import www.n14.dto.contract.PartnerDetail;
import www.n14.dto.contract.PartnerRow;
import www.n14.dto.contract.PriceListDetail;
import www.n14.dto.contract.PriceListRequest;
import www.n14.dto.contract.PriceListResult;
import www.n14.dto.contract.PriceListRow;
import www.n14.dto.contract.SendPriceListRequest;
import www.n14.dto.contract.SupplierDashboard;
import www.n14.dto.menu.PackageRequest;
import www.n14.dto.menu.PackageResponse;
import www.n14.security.CurrentUser;
import www.n14.service.contract.ContractService;
import www.n14.service.contract.PartnerService;
import www.n14.service.contract.PriceListService;

/** UC-16 phía nhà cung cấp (thiết kế đợt 5 mục 9.3, 9.4, 9.8); chỉ SUPPLIER_ADMIN. */
@Tag(name = "contract")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierPriceListController {

    private final PartnerService partners;
    private final PriceListService priceLists;
    private final ContractService contracts;

    @Operation(summary = "UC-16 bước 1 Doanh nghiệp đang hợp tác")
    @GetMapping("/partners")
    public List<PartnerRow> partners() {
        return partners.supplierPartners(supplierId());
    }

    @Operation(summary = "UC-16 bước 2 Chi tiết đối tác kèm các phiên bản bảng giá")
    @GetMapping("/partners/{partnershipId}")
    public PartnerDetail partner(@PathVariable long partnershipId) {
        return partners.supplierDetail(supplierId(), partnershipId);
    }

    @Operation(summary = "UC-16 bước 3, 4, luồng 3b Tạo phiên bản mới (201) hoặc mở bản nháp sẵn có (200)")
    @PostMapping("/partners/{partnershipId}/price-lists")
    public ResponseEntity<PriceListDetail> create(@PathVariable long partnershipId) {
        PriceListService.Created r = priceLists.create(supplierId(), partnershipId);
        return ResponseEntity.status(r.created() ? HttpStatus.CREATED : HttpStatus.OK).body(r.detail());
    }

    @Operation(summary = "Phiên bản bảng giá mọi đối tác; status theo PriceListStatus, trống là tất cả")
    @GetMapping("/price-lists")
    public List<PriceListRow> list(@RequestParam(required = false) String status) {
        return priceLists.supplierList(supplierId(), status);
    }

    @Operation(summary = "UC-16 bước 5 Xem phiên bản")
    @GetMapping("/price-lists/{id}")
    public PriceListDetail get(@PathVariable long id) {
        return priceLists.supplierGet(supplierId(), id);
    }

    @Operation(summary = "UC-16 luồng 5a Lưu nháp")
    @PutMapping("/price-lists/{id}")
    public PriceListDetail update(@PathVariable long id, @Valid @RequestBody PriceListRequest request) {
        return priceLists.update(supplierId(), id, request);
    }

    @Operation(summary = "UC-16 bước 5 Thêm gói chép từ gói mẫu")
    @PostMapping("/price-lists/{id}/packages")
    @ResponseStatus(HttpStatus.CREATED)
    public PriceListDetail addPackage(@PathVariable long id, @Valid @RequestBody AddPackageRequest request) {
        return priceLists.addPackage(supplierId(), id, request.templatePackageId());
    }

    @Operation(summary = "UC-16 bước 5 Bỏ gói khỏi bản nháp")
    @DeleteMapping("/price-lists/{id}/packages/{itemId}")
    public PriceListDetail removePackage(@PathVariable long id, @PathVariable long itemId) {
        return priceLists.removePackage(supplierId(), id, itemId);
    }

    @Operation(summary = "UC-16 Cơ cấu một gói trong phiên bản")
    @GetMapping("/price-lists/{id}/packages/{itemId}")
    public PackageResponse getPackage(@PathVariable long id, @PathVariable long itemId) {
        return priceLists.getPackage(supplierId(), id, itemId);
    }

    @Operation(summary = "UC-16 BR-16.8 Sửa cơ cấu một gói trong bản nháp (giữ mã gói)")
    @PutMapping("/price-lists/{id}/packages/{itemId}")
    public PackageResponse updatePackage(@PathVariable long id, @PathVariable long itemId,
            @Valid @RequestBody PackageRequest request) {
        return priceLists.updatePackage(supplierId(), id, itemId, request);
    }

    @Operation(summary = "UC-16 bước 6 Gửi bảng giá")
    @PostMapping("/price-lists/{id}/send")
    public PriceListResult send(@PathVariable long id, @RequestBody(required = false) SendPriceListRequest request) {
        return priceLists.send(supplierId(), id, request != null && request.confirmDroppedPackages());
    }

    @Operation(summary = "UC-16 luồng 3a Thu hồi phiên bản chờ xác nhận về nháp")
    @PostMapping("/price-lists/{id}/withdraw")
    public PriceListResult withdraw(@PathVariable long id) {
        return priceLists.withdraw(supplierId(), id);
    }

    @Operation(summary = "Trang tổng quan nhà cung cấp: bảng giá bị từ chối, hợp đồng chờ doanh nghiệp xác nhận")
    @GetMapping("/dashboard")
    public SupplierDashboard dashboard() {
        return new SupplierDashboard(priceLists.rejectedPairs(supplierId()), contracts.sentCount(supplierId()));
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
