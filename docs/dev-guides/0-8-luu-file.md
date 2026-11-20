# 0.8 Lưu file tải lên

> Giai đoạn 0. Cần có trước: 0.3, 0.5. Mục sau dùng kết quả này: UC-02, UC-11 (giấy chứng nhận đăng ký kinh doanh, giấy an toàn thực phẩm), UC-19 (bản scan hợp đồng), UC-25 (ảnh món), UC-18 (lưu file PDF hợp đồng đã sinh).

## 1. Mục tiêu

Một service dùng chung để nhận, lưu và trả file (PDF, JPG, PNG), kiểm đúng loại và kích thước theo đặc tả từng UC, và chỉ trả file cho người có quyền với đối tượng chứa file.

## 2. Tổng quan

Theo ADR-004: file lưu trên ổ đĩa của server, trong thư mục cấu hình được (`app.storage.root`); cơ sở dữ liệu chỉ lưu đường dẫn tương đối (khóa lưu trữ). Khi làm Docker sau này, thư mục này gắn volume để không mất khi khởi động lại.

Luồng tải lên: frontend gửi `multipart/form-data`; controller nhận `MultipartFile`; service kiểm tra, lưu, trả khóa lưu trữ; nghiệp vụ ghi khóa đó vào bảng (ví dụ cột đường dẫn giấy chứng nhận của lần gửi xác minh).

Luồng tải xuống: API của đối tượng (ví dụ "tải bản scan của hợp đồng 15") kiểm quyền với hợp đồng trước, rồi mới đọc file theo khóa và trả về. Không có API "đọc file theo đường dẫn" chung.

## 3. Các vấn đề cần giải quyết

1. **File sai loại hoặc quá lớn.** Đặc tả ghi loại cho phép và tối đa 5 MB, kèm câu thông báo khi sai. Loại cho phép khác nhau theo UC: ví dụ UC-02 nhận PDF, JPG, PNG (BR-02.7, câu "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."); người làm UC đọc đúng quy tắc của UC mình.
2. **Đổi đuôi file để lừa.** Người dùng đổi `virus.exe` thành `virus.pdf`; kiểm theo đuôi hay theo `Content-Type` do trình duyệt gửi đều không tin được.
3. **Tên file nguy hiểm.** Tên chứa `../` có thể ghi đè file ngoài thư mục lưu (path traversal).
4. **Lộ file.** Nếu file nằm sau một đường dẫn tĩnh thì ai đoán được tên đều tải được giấy tờ pháp lý của nhà cung cấp khác.
5. **File rác.** Tải lên xong nhưng nghiệp vụ lỗi, file nằm lại không ai dùng.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Giới hạn kích thước ở hai lớp: cấu hình multipart của Spring (chặn sớm) và kiểm trong service (trả đúng câu thông báo) |
| 2 | Đọc vài byte đầu của file (chữ ký định dạng): PDF bắt đầu bằng `%PDF-`, PNG bằng 8 byte `89 50 4E 47 0D 0A 1A 0A`, JPEG bằng `FF D8 FF` |
| 3 | Không dùng tên gốc làm đường dẫn; tên lưu là UUID ngẫu nhiên, tên gốc chỉ lưu để hiển thị |
| 4 | Không phục vụ thư mục lưu như tài nguyên tĩnh; chỉ trả file qua API đã kiểm quyền (mục 0.5) |
| 5 | Lưu file sau khi kiểm hợp lệ, trong cùng luồng nghiệp vụ; tác vụ dọn file không còn được tham chiếu là việc làm sau, chưa cần ở giai đoạn 1 |

## 5. Các bước thực hiện

### Bước 1. Cấu hình

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 5MB
      max-request-size: 11MB   # UC-02 gửi hai file 5 MB
app:
  storage:
    root: ./data/uploads
```

Bộ xử lý lỗi chung (0.3) bắt `MaxUploadSizeExceededException` và trả 400 với câu thông báo của đặc tả.

### Bước 2. Service lưu file

```java
@Service
public class FileStorage {
    private final Path root;

    public StoredFile save(MultipartFile file, String category, Set<FileType> allowed, String errorMessage) throws IOException {
        FileType type = FileType.detect(file);            // đọc chữ ký đầu file; null nếu không nhận ra
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024 || type == null || !allowed.contains(type)) {
            throw BusinessException.badRequest(errorMessage);  // câu thông báo của đặc tả UC
        }
        String key = category + "/" + UUID.randomUUID() + type.extension();
        Path target = root.resolve(key).normalize();
        if (!target.startsWith(root)) throw new IllegalStateException();   // chặn path traversal
        Files.createDirectories(target.getParent());
        file.transferTo(target);
        return new StoredFile(key, file.getOriginalFilename(), file.getSize());
    }

    public Resource load(String key) { ... }
}
```

`category` là nhóm thư mục (ví dụ `verification`, `contract-scan`, `payment-proof`) để dễ quản lý.

Loại cho phép và câu thông báo là tham số, vì mỗi UC quy định khác nhau; người làm UC chép đúng quy tắc và câu của UC mình. Khi trả file, `Content-Type` lấy theo loại đã nhận diện lúc lưu.

### Bước 3. Cột lưu khóa

Bảng nào chứa file thì có cột lưu khóa và tên gốc. Mô hình hiện chưa có các cột này (ví dụ đường dẫn giấy chứng nhận ở `verification_submission`, bản scan ở `contract`, chứng từ ở `statement` hoặc `payment`). Người làm UC bổ sung qua `domain_model.py` và migration khi làm tới.

### Bước 4. Tải xuống có kiểm quyền

```java
@GetMapping("/api/contract/contracts/{id}/scan")
ResponseEntity<Resource> scan(@PathVariable Long id) {
    Contract c = contractService.getVisible(id);                  // 404 nếu không thuộc tổ chức
    return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment().filename(c.getScanName(), StandardCharsets.UTF_8).build().toString())
            .body(fileStorage.load(c.getScanKey()));
}
```

### Bước 5. Ảnh món (UC-25)

Ảnh món dùng cùng hàm `save` với loại JPG, PNG theo quy tắc của UC-25. Ảnh món là dữ liệu công khai trên hồ sơ (UC-12), nên có thể có API đọc ảnh không cần đăng nhập, nhưng vẫn theo khóa ngẫu nhiên.

## 6. Kiểm thử và điều kiện hoàn thành

1. File PDF hợp lệ dưới 5 MB lưu được, tải lại đúng nội dung.
2. File 6 MB, file đổi đuôi (ví dụ tệp văn bản đặt tên `.pdf`), loại không nằm trong danh sách cho phép của UC: nhận 400 với câu thông báo.
3. Tên gốc `../../etc/passwd.pdf` không ghi ra ngoài thư mục lưu.
4. Tổ chức khác gọi API tải file nhận 404.

## 7. Tài liệu liên quan

- `docs/decisions/004-tech-stack.md` (lưu file trên ổ đĩa)
- `analysis/uc/uc-specs.md` các ngoại lệ về file ở UC-02, UC-11, UC-19

## Ghi chú khi dựng bản tham khảo (20/11/2026, UC-02)

- Phần tối thiểu đã làm cùng UC-02: `file/FileStorage.java` (gói tên `file`, không đặt `storage` vì `.gitignore` của backend bỏ qua `storage/`), `file/StoredFile.java`, `config/StorageProperties.java`. Chi tiết từng bước ở `uc-02-dang-ky-nha-cung-cap.md` bước 2.
- File lưu xong tự xóa khi giao dịch rollback; `deleteAfterCommit` xóa file khi hủy bản ghi chứa nó.
- Tên gốc được làm sạch (bỏ ký tự điều khiển, `\`, `"`) trước khi lưu. Khi trả file dùng `ContentDisposition.attachment().filename(name, UTF_8)` như ví dụ bước 4 và `Content-Type` theo loại đã nhận diện, không ghép chuỗi tên vào header (security-reviewer, 20/11/2026).
- Vượt giới hạn multipart trả 400 câu 4.3 của UC-02 cho mọi đường dẫn (`shortcut` trong `GlobalExceptionHandler`); UC có câu riêng thì tách theo đường dẫn.
