package www.n14.entity.account;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import www.n14.file.StoredFile;

/**
 * Thông tin đã khai, giữ trong bản đăng ký chờ (cột form_data) cho tới khi kích hoạt (BR-01.8, BR-02.1).
 * workforceSize chỉ có ở doanh nghiệp; các file và ngày giấy an toàn thực phẩm chỉ có ở nhà cung cấp (BR-02.10).
 */
public record RegistrationForm(String legalName, String address, Long wardId, Integer workforceSize,
        StoredFile businessLicense, StoredFile foodSafetyCert, LocalDate foodSafetyIssuedOn,
        LocalDate foodSafetyExpiresOn) {

    public static RegistrationForm company(String legalName, String address, Long wardId, Integer workforceSize) {
        return new RegistrationForm(legalName, address, wardId, workforceSize, null, null, null, null);
    }

    /** Khóa các file đã lưu, để xóa khi bản đăng ký bị hủy. */
    public List<String> fileKeys() {
        return Stream.of(businessLicense, foodSafetyCert).filter(f -> f != null).map(StoredFile::key).toList();
    }
}
