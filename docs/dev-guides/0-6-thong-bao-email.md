# 0.6 Thông báo và email

> Giai đoạn 0. Cần có trước: 0.2, 0.3, 0.7 (tác vụ gửi chạy theo lịch). Mục sau dùng kết quả này: hầu hết UC, đặc biệt UC-01, 02, 04, 13, 14, 16 đến 19, 29, 34, 41, 42.

## 1. Mục tiêu

Một service dùng chung mà mọi UC gọi để báo một sự kiện cho người nhận. Thông báo được ghi chắc chắn cùng thao tác nghiệp vụ, email gửi sau và tự thử lại; lỗi gửi email không làm hỏng thao tác của người dùng (NFR-13). Người dùng thấy thông báo trong hệ thống ở biểu tượng chuông (UC-41).

## 2. Tổng quan

Bảng sự kiện thông báo nằm cuối mục 4 của `analysis/scenario.md` (Q-71): mỗi dòng là một sự kiện (ví dụ "Lời mời hợp tác mới", UC-13), người nhận (ví dụ F là tài khoản Admin nhà cung cấp; A là mọi Admin đang hoạt động của doanh nghiệp) và kênh. Trừ các dòng ghi "chỉ email", mọi sự kiện đi qua cả email và thông báo trong hệ thống.

Mẫu "outbox" (hàng đợi đi):

1. Trong giao dịch nghiệp vụ (ví dụ lưu lời mời), service ghi thêm một dòng vào `notification_outbox`. Giao dịch thành công thì có cả lời mời lẫn dòng thông báo; thất bại thì không có cả hai.
2. Một tác vụ chạy mỗi phút đọc các dòng chưa gửi, gửi email qua SMTP, ghi kết quả.

Như vậy SMTP chậm hay lỗi không làm người dùng phải chờ hay nhận lỗi.

## 3. Các vấn đề cần giải quyết

1. **Gửi email trong giao dịch** thì SMTP chậm làm API chậm; SMTP lỗi làm giao dịch rollback dù nghiệp vụ đúng.
2. **Gửi email sau khi commit bằng code thường** thì nếu ứng dụng tắt giữa chừng, email mất.
3. **Gửi trùng.** Tác vụ chạy lại hoặc thao tác bị lặp có thể gửi hai lần cùng một thông báo; NFR-13 yêu cầu khóa chống trùng theo (sự kiện, đối tượng, người nhận).
4. **Thiếu chỗ lưu thông báo trong hệ thống.** Mô hình hiện chỉ có `NotificationOutbox` (eventType, recipientEmail, attempts, sentAt, tài khoản nhận); chưa có tham chiếu tới đối tượng liên quan (để bấm vào mở đúng bảng giá, hợp đồng; BR-41.5), chưa có trạng thái đã đọc, chưa có khóa chống trùng.
5. **Email "chỉ email"** (link kích hoạt, đặt mật khẩu, khóa doanh nghiệp) gửi cho người chưa có hoặc không đăng nhập được tài khoản.
6. **Nội dung khác nhau theo người nhận.** Thông báo cho nhân viên không chứa giá (BR-41.6, Q-46).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1, 2 | Mẫu outbox như mục 2 |
| 3 | Ràng buộc duy nhất trên (loại sự kiện, loại đối tượng, id đối tượng, người nhận) ở bảng outbox; ghi trùng thì bỏ qua |
| 4 | Bổ sung mô hình trước khi code (xem bước 1); quyết một trong hai cách và ghi vào `domain_model.py` |
| 5 | Dòng outbox cho phép không có tài khoản nhận, chỉ có email; cờ "chỉ email" thì không hiện ở chuông |
| 6 | Mỗi sự kiện một mẫu Thymeleaf riêng; mẫu cho nhân viên không nhận biến giá |

## 5. Các bước thực hiện

### Bước 1. Chốt mô hình

Hai cách, nhóm chọn một:

- **Cách A, một bảng:** mở rộng `notification_outbox` thêm `object_type`, `object_id`, `title`, `email_only`, `read_at`; chuông đọc thẳng bảng này. Ít bảng, nhưng một bảng làm hai việc (hàng đợi email và hộp thông báo).
- **Cách B, hai bảng:** thêm class `Notification` (thông báo trong hệ thống: người nhận, tiêu đề, đối tượng, `read_at`), outbox chỉ còn việc gửi email. Rõ trách nhiệm hơn; UC-41 chỉ đọc `notification`.

Đề xuất cách B vì UC-41 (đánh dấu đã đọc, đếm chưa đọc) và việc gửi email thay đổi độc lập. Làm theo quy trình đổi mô hình ở `0-2-co-so-du-lieu.md` bước 1: sửa `domain_model.py` (kèm dòng glossary cho class mới), sinh lại sơ đồ, thêm migration; thêm ràng buộc duy nhất chống trùng.

### Bước 2. Danh mục sự kiện

Một `enum NotificationEvent` liệt kê đúng các dòng của bảng sự kiện trong `analysis/scenario.md`, mỗi giá trị biết: mẫu email, tiêu đề, có phải "chỉ email" không. Ví dụ `INVITATION_RECEIVED`, `PRICE_LIST_SENT`, `CONTRACT_SENT`.

Giải thích: khi đặc tả thêm sự kiện, người làm chỉ thêm một giá trị và một mẫu; bảng sự kiện trong kịch bản và mã khớp nhau một-một, dễ rà.

### Bước 3. Service ghi thông báo

```java
@Service
public class NotificationService {
    @Transactional(propagation = Propagation.MANDATORY)   // bắt buộc gọi trong giao dịch nghiệp vụ
    public void notify(NotificationEvent event, Recipient to, Object subject, Map<String, Object> data) {
        // ghi notification (nếu không phải chỉ email) và outbox; trùng khóa thì bỏ qua
    }
}
```

- `MANDATORY` làm lỗi ngay nếu ai đó gọi ngoài giao dịch, tránh trường hợp lưu thông báo mà nghiệp vụ rollback.
- `Recipient` có hai dạng: một tài khoản (lấy email từ tài khoản) hoặc một email (cho "chỉ email").
- Hàm tiện ích cho người nhận nhóm: `companyAdmins(companyId)` (mọi Admin đang hoạt động, đúng nghĩa "A" trong bảng sự kiện), `supplierAdmin(supplierId)`.

Bỏ qua bản ghi trùng: dùng `INSERT … ON CONFLICT DO NOTHING` qua truy vấn native, hoặc kiểm tồn tại trước khi lưu (ràng buộc duy nhất vẫn là chốt chặn cuối).

### Bước 4. Mẫu email

`src/main/resources/templates/mail/<sự-kiện>.html`, dùng `TemplateEngine` của Thymeleaf để tạo HTML từ `data`. Đường link trong email ghép từ cấu hình `app.public-url` (khi phát triển là `http://localhost:5173`).

### Bước 5. Tác vụ gửi email

Chạy mỗi phút (dùng khuôn của mục 0.7):

1. Lấy tối đa N dòng chưa gửi, `attempts < 5`, khóa bằng `SELECT … FOR UPDATE SKIP LOCKED` để hai lần chạy chồng nhau không lấy cùng dòng.
2. Với mỗi dòng: gửi qua `JavaMailSender`; thành công thì ghi `sent_at`; lỗi thì tăng `attempts` và ghi lỗi ngắn.
3. Dòng đạt 5 lần mà vẫn lỗi thì dừng thử, ghi nhật ký để quản trị xem.

Giải thích: mỗi dòng xử lý trong giao dịch riêng, để một email lỗi không làm hỏng cả lô.

### Bước 6. API cho chuông (dùng ở UC-41, làm khung ngay để các UC thấy thông báo khi kiểm thử)

- `GET /api/account/notifications?page=…`: danh sách của người dùng hiện tại, mới nhất ở trên.
- `GET /api/account/notifications/unread-count`.
- `POST /api/account/notifications/{id}/read`, `POST /api/account/notifications/read-all`.

## 6. Kiểm thử và điều kiện hoàn thành

1. Gọi một thao tác có thông báo: Mailpit (http://localhost:8025) nhận email; API chuông có dòng mới.
2. Tắt Mailpit, gọi thao tác: thao tác vẫn thành công; bật lại thì email tới ở lần chạy kế tiếp.
3. Gọi `notify` hai lần với cùng sự kiện, đối tượng, người nhận: chỉ một dòng.
4. Thao tác nghiệp vụ ném lỗi sau khi đã gọi `notify`: không còn dòng thông báo nào (rollback cùng).
5. Email cho nhân viên không chứa giá (kiểm mẫu).

## 7. Tài liệu liên quan

- `analysis/scenario.md` bảng sự kiện thông báo cuối mục 4 (Q-71)
- `analysis/nfr.md` NFR-13; `analysis/uc/uc-specs.md` BR-41.4 đến BR-41.6
- `analysis/glossary.md` dòng Hàng đợi thông báo
