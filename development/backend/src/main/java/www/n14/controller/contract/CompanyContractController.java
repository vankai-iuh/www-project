package www.n14.controller.contract;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.contract.ContractDetail;
import www.n14.dto.contract.ContractResult;
import www.n14.dto.contract.ContractRow;
import www.n14.dto.supplier.DeclineInvitationRequest;
import www.n14.security.CurrentUser;
import www.n14.service.contract.ContractService;

/** UC-19 phía doanh nghiệp (thiết kế đợt 5 mục 9.7); chỉ COMPANY_ADMIN, chỉ hợp đồng đã từng gửi. */
@Tag(name = "contract")
@RestController
@RequestMapping("/api/company/contracts")
@RequiredArgsConstructor
public class CompanyContractController {

    private final ContractService contracts;
    private final ContractFiles files;

    @Operation(summary = "Hợp đồng mọi đối tác đã từng gửi")
    @GetMapping
    public List<ContractRow> list(@RequestParam(required = false) String status) {
        return contracts.companyList(companyId(), status);
    }

    @Operation(summary = "UC-19 bước 2 Xem hợp đồng")
    @GetMapping("/{id}")
    public ContractDetail get(@PathVariable long id) {
        return contracts.companyGet(companyId(), id);
    }

    @Operation(summary = "Tải file PDF đã gửi")
    @GetMapping("/{id}/sent-pdf")
    public ResponseEntity<Resource> sentPdf(@PathVariable long id) {
        return files.sentPdf(contracts.companyContract(companyId(), id));
    }

    @Operation(summary = "Xem bản scan đã ký")
    @GetMapping("/{id}/scan")
    public ResponseEntity<Resource> scan(@PathVariable long id) {
        return files.scan(contracts.companyContract(companyId(), id));
    }

    @Operation(summary = "UC-19 bước 3 đến 5 Xác nhận hợp đồng, kèm bản scan (multipart, phần scan tùy chọn)")
    @PostMapping("/{id}/confirm")
    public ContractResult confirm(@PathVariable long id, @RequestParam(required = false) MultipartFile scan) {
        CurrentUser me = CurrentUser.get();
        return contracts.confirm(me.companyId(), me.accountId(), id, scan);
    }

    @Operation(summary = "UC-19 luồng 3a Từ chối kèm lý do")
    @PostMapping("/{id}/reject")
    public ContractResult reject(@PathVariable long id, @RequestBody(required = false) DeclineInvitationRequest request) {
        return contracts.reject(companyId(), id, request == null ? null : request.reason());
    }

    @Operation(summary = "BR-19.3 Chuyển hiệu lực hợp đồng đã tới ngày bắt đầu (thay tác vụ 00:00)")
    @PostMapping("/{id}/activate")
    public ContractResult activate(@PathVariable long id) {
        return contracts.activate(companyId(), id);
    }

    private static long companyId() {
        return CurrentUser.get().companyId();
    }
}
