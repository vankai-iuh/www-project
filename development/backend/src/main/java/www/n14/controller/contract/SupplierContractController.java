package www.n14.controller.contract;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.contract.ContractDetail;
import www.n14.dto.contract.ContractEligibility;
import www.n14.dto.contract.ContractRequest;
import www.n14.dto.contract.ContractResult;
import www.n14.dto.contract.ContractRow;
import www.n14.dto.contract.CreateContractRequest;
import www.n14.dto.supplier.DeclineInvitationRequest;
import www.n14.security.CurrentUser;
import www.n14.service.contract.ContractService;

/** UC-18 phía nhà cung cấp (thiết kế đợt 5 mục 9.6); chỉ SUPPLIER_ADMIN. */
@Tag(name = "contract")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierContractController {

    private final ContractService contracts;
    private final ContractFiles files;

    @Operation(summary = "Hợp đồng mọi đối tác; status theo ContractStatus, trống là tất cả")
    @GetMapping("/contracts")
    public List<ContractRow> list(@RequestParam(required = false) String status) {
        return contracts.supplierList(supplierId(), status);
    }

    @Operation(summary = "UC-18 bước 2 Kiểm điều kiện lập hợp đồng, danh sách mẫu")
    @GetMapping("/partners/{partnershipId}/contract-eligibility")
    public ContractEligibility eligibility(@PathVariable long partnershipId) {
        return contracts.eligibility(supplierId(), partnershipId);
    }

    @Operation(summary = "UC-18 bước 3, 4 Tạo hợp đồng nháp từ mẫu")
    @PostMapping("/partners/{partnershipId}/contracts")
    @ResponseStatus(HttpStatus.CREATED)
    public ContractResult create(@PathVariable long partnershipId, @Valid @RequestBody CreateContractRequest request) {
        return contracts.create(supplierId(), partnershipId, request.templateId());
    }

    @Operation(summary = "UC-18 bước 5 Xem hợp đồng")
    @GetMapping("/contracts/{id}")
    public ContractDetail get(@PathVariable long id) {
        return contracts.supplierGet(supplierId(), id);
    }

    @Operation(summary = "UC-18 bước 5, 6 Lưu hợp đồng (DRAFT, REJECTED), trả cảnh báo không chặn")
    @PutMapping("/contracts/{id}")
    public ContractResult update(@PathVariable long id, @RequestBody ContractRequest request) {
        return contracts.update(supplierId(), id, request);
    }

    @Operation(summary = "UC-18 bước 7, 8 Xem trước PDF, sinh tại chỗ")
    @GetMapping("/contracts/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable long id) {
        long supplierId = supplierId();
        String name = contracts.supplierContract(supplierId, id).getContractNo() + ".pdf";
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(name, StandardCharsets.UTF_8).build().toString())
                .body(contracts.preview(supplierId, id));
    }

    @Operation(summary = "UC-18 bước 9, 10 Gửi hợp đồng kèm PDF qua email")
    @PostMapping("/contracts/{id}/send")
    public ContractResult send(@PathVariable long id) {
        return contracts.send(supplierId(), id);
    }

    @Operation(summary = "UC-18 luồng 1b Thu hồi hợp đồng chờ xác nhận về nháp")
    @PostMapping("/contracts/{id}/withdraw")
    public ContractResult withdraw(@PathVariable long id) {
        return contracts.withdraw(supplierId(), id);
    }

    @Operation(summary = "UC-18 luồng 1c Hủy hợp đồng nháp hoặc bị từ chối, kèm lý do")
    @PostMapping("/contracts/{id}/cancel")
    public ContractResult cancel(@PathVariable long id, @RequestBody(required = false) DeclineInvitationRequest request) {
        return contracts.cancel(supplierId(), id, request == null ? null : request.reason());
    }

    @Operation(summary = "Tải file PDF đã gửi")
    @GetMapping("/contracts/{id}/sent-pdf")
    public ResponseEntity<Resource> sentPdf(@PathVariable long id) {
        return files.sentPdf(contracts.supplierContract(supplierId(), id));
    }

    @Operation(summary = "Xem bản scan đã ký")
    @GetMapping("/contracts/{id}/scan")
    public ResponseEntity<Resource> scan(@PathVariable long id) {
        return files.scan(contracts.supplierContract(supplierId(), id));
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
