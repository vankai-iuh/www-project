package www.n14.controller.contract;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import www.n14.entity.contract.Contract;
import www.n14.exception.BusinessException;
import www.n14.file.FileStorage;
import www.n14.file.StoredFile;

/** Tải file PDF đã gửi và bản scan của hợp đồng hai phía dùng chung; quyền xem do ContractService kiểm trước. */
@Component
@RequiredArgsConstructor
class ContractFiles {

    private final FileStorage files;

    ResponseEntity<Resource> sentPdf(Contract c) {
        if (c.getSentPdfKey() == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.download(new StoredFile(c.getSentPdfKey(), c.getContractNo() + ".pdf"));
    }

    /** Spring Security thêm X-Content-Type-Options: nosniff cho mọi phản hồi. */
    ResponseEntity<Resource> scan(Contract c) {
        if (c.getScanFileKey() == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.download(new StoredFile(c.getScanFileKey(), c.getScanFileName()));   // file do doanh nghiệp tải lên
    }
}
