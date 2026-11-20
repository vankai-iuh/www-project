package www.n14.dto.supplier;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

/** UC-11 luồng 3a, multipart/form-data: giấy chứng nhận an toàn thực phẩm kèm ngày cấp, ngày hết hạn (BR-11.5). */
public record FoodSafetyCertRequest(
        @NotNull(message = "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm.") MultipartFile file,
        @NotNull(message = "Vui lòng nhập ngày cấp.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate issuedOn,
        @NotNull(message = "Vui lòng nhập ngày hết hạn.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate expiresOn) {

    public FoodSafetyCertRequest {
        file = file == null || file.isEmpty() ? null : file;   // ô chọn file để trống vẫn gửi phần rỗng
    }
}
