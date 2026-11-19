package www.n14.entity.account;

/** Thông tin công ty đã khai, giữ trong bản đăng ký chờ cho tới khi kích hoạt (BR-01.8, BR-01.10). */
public record CompanyForm(String legalName, String address, Long wardId, Integer workforceSize) {
}
