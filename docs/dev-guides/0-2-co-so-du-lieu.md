# 0.2 Cơ sở dữ liệu, migration và dữ liệu danh mục

> Giai đoạn 0. Cần có trước: 0.1. Mục sau dùng kết quả này: mọi UC.

## 1. Mục tiêu

- Cơ sở dữ liệu của mọi thành viên có cùng cấu trúc với ERD đã duyệt (`design/database/schema.sql`), tạo và nâng cấp hoàn toàn tự động khi khởi động backend.
- Các ràng buộc toàn vẹn mà đặc tả yêu cầu "bảo đảm ở mức cơ sở dữ liệu" có mặt ngay từ đầu.
- Có sẵn dữ liệu danh mục mà giai đoạn 1 không có màn hình quản lý.

## 2. Tổng quan

ERD sinh từ `design/tools/domain_model.py` bằng `gen_erd.py`; đó là nguồn duy nhất của cấu trúc bảng. Ở phía ứng dụng, **Flyway** quản lý cấu trúc: mỗi thay đổi là một file SQL có số thứ tự (`V1__…`, `V2__…`), Flyway ghi lại file nào đã chạy trong bảng `flyway_schema_history` và chỉ chạy file mới. **Hibernate** chỉ kiểm tra entity khớp với bảng (`ddl-auto: validate`), không tự tạo hay sửa bảng.

Có ba loại nội dung:

1. **Cấu trúc** (bảng, khóa, chỉ mục): lấy từ `schema.sql`.
2. **Ràng buộc nghiệp vụ** mà ERD chưa vẽ (EK-05): duy nhất, CHECK, chỉ mục duy nhất có điều kiện.
3. **Dữ liệu danh mục**: Phường/Xã (đã có: `design/database/tools/gen_ward_seed.py` sinh migration từ file Excel trong `design/database/data/`, xem ghi chú cuối `uc-01-dang-ky-doanh-nghiep.md`), loại bữa kèm giờ mẫu, mẫu hợp đồng mặc định, tài khoản quản trị nền tảng.

## 3. Các vấn đề cần giải quyết

1. **Đồng bộ cấu trúc giữa năm máy.** Nếu mỗi người tự chạy SQL tay, cơ sở dữ liệu sẽ lệch nhau và lệch với entity.
2. **Ràng buộc chống trùng khi có yêu cầu đồng thời.** Ví dụ BR-13.2 và BR-32.4 ghi rõ phải bảo đảm ở mức cơ sở dữ liệu (NFR-07): hai yêu cầu cùng lúc đều kiểm "chưa có" rồi cùng ghi, nếu chỉ kiểm bằng code thì cả hai lọt.
3. **Ràng buộc BR-32.4 cần cột chưa có trong bảng.** "Mỗi nhân viên tối đa 1 suất cho mỗi loại bữa mỗi ngày, tính chung cho mọi NCC." Bảng `meal_registration` chỉ có `employee_id` và `shift_day_id`. Một nhân viên có thể có hai ca Trưa cùng ngày ở hai hợp đồng khác nhau (hai nhà cung cấp), tức hai `shift_day_id` khác nhau, nên ràng buộc duy nhất trên `(employee_id, shift_day_id)` không chặn được.
4. **Dữ liệu danh mục không có màn hình nhập** (UC-09 thuộc giai đoạn 2, ADR-003) nhưng UC-01 cần Phường/Xã, UC-26 cần loại bữa và giờ mẫu (BR-26.10), UC-18 cần mẫu hợp đồng (BR-18.3).
5. **Tài khoản quản trị nền tảng đầu tiên** cần có để làm UC-06, nhưng không được commit mật khẩu.
6. **Bảng đăng ký chờ kích hoạt và token** (BR-01.7, BR-01.8; link đặt mật khẩu ở UC-04, quên mật khẩu ở UC-41) chưa có trong mô hình.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết | Giải thích |
|---|---|---|
| 1 | Flyway, migration đầu tiên là nguyên văn `schema.sql`; không bao giờ sửa file đã chạy, chỉ thêm file mới | Flyway lưu checksum của file đã chạy; sửa file cũ làm Flyway báo lỗi ở máy người khác |
| 2 | Ràng buộc `UNIQUE` và chỉ mục duy nhất có điều kiện (`CREATE UNIQUE INDEX … WHERE …`) | Cơ sở dữ liệu là nơi duy nhất thấy cả hai giao dịch; ứng dụng bắt lỗi vi phạm và đổi thành câu thông báo (mục 0.3) |
| 3 | Thêm vào `meal_registration` hai cột chép lại `service_date` và `meal_type_id` (lấy từ `shift_day` và ca ăn lúc đặt), rồi đặt chỉ mục duy nhất có điều kiện trên `(employee_id, service_date, meal_type_id) WHERE status <> 'CANCELLED'` | Chỉ mục chỉ dùng được cột của chính bảng; hai cột này không đổi sau khi đặt nên chép lại không gây lệch |
| 4 | Migration dữ liệu danh mục; không chèn cột `id` (ADR-004) | Bộ đếm identity tự tăng đúng |
| 5 | Tạo tài khoản quản trị lúc khởi động nếu chưa có, email và mật khẩu đọc từ `application-local.yml` | Mật khẩu không nằm trong git; mỗi máy tự đặt |
| 6 | Bổ sung mô hình trước khi làm UC-01: bảng token dùng chung (kích hoạt, đặt mật khẩu, đặt lại mật khẩu) và nơi lưu bản đăng ký chờ kích hoạt | Làm qua `domain_model.py` để Class Diagram và ERD cùng cập nhật |

## 5. Các bước thực hiện

### Bước 1. Migration cấu trúc

Tạo `development/backend/src/main/resources/db/migration/V1__init_schema.sql`, chép nguyên `design/database/schema.sql`.

Quy ước từ nay: mỗi thay đổi cấu trúc gồm hai việc trong cùng pull request:

1. Sửa `design/tools/domain_model.py`, chạy `python3 design/class/tools/gen_vp_class.py`, `python3 design/database/tools/gen_erd.py`, `python3 design/tools/check_diagrams.py`.
2. Viết migration mới `V<n>__<mô_tả>.sql` chứa phần chênh lệch (`ALTER TABLE …`), không chép lại toàn bộ `schema.sql`.

Giải thích: `schema.sql` mô tả trạng thái đích để người đọc hiểu; migration mô tả từng bước đi tới trạng thái đó để máy đã có dữ liệu nâng cấp được.

### Bước 2. Bổ sung mô hình còn thiếu (vấn đề 3 và 6)

Trong `domain_model.py`:

- `MealRegistration` thêm `serviceDate : Date` và quan hệ tới `MealType` (nguồn BR-32.4, NFR-07); ghi chú đây là bản chép để đặt ràng buộc.
- Bảng kỹ thuật (`TECH_TABLES`), ví dụ `account_token` với các cột: `token_hash`, `purpose` (kích hoạt, đặt mật khẩu, đặt lại mật khẩu), `expires_at`, `used_at`, khóa ngoại tới `user_account`.
- Bản đăng ký chờ kích hoạt: BR-01.8 ghi bản ghi doanh nghiệp chỉ tạo khi kích hoạt, nên thông tin công ty khai lúc đăng ký phải nằm ở chỗ khác. Cách đơn giản: bảng kỹ thuật `pending_registration` (loại tổ chức, mã số thuế, dữ liệu khai dạng `jsonb`, email, hạn, token). Nhóm chốt cách này khi làm UC-01 (xem `uc-01-dang-ky-doanh-nghiep.md`).

Sinh lại ERD, chạy kiểm tra, thêm migration `V2__registration_tokens.sql`.

### Bước 3. Migration ràng buộc

`V3__business_constraints.sql`. Mỗi ràng buộc ghi chú nguồn:

```sql
-- BR-01.6, Q-45: một email chỉ có một tài khoản trên toàn nền tảng
CREATE UNIQUE INDEX ux_user_account_email ON user_account (lower(email));

-- Q-75, BR-42.7: mã số thuế duy nhất giữa các doanh nghiệp chưa bị khóa
CREATE UNIQUE INDEX ux_company_tax_code_active ON company (tax_code) WHERE status <> 'DISABLED';

-- BR-13.2: một lời mời đang chờ cho mỗi cặp
CREATE UNIQUE INDEX ux_invitation_pending ON invitation (company_id, supplier_id)
  WHERE status IN ('SENT', 'VIEWED');

-- BR-32.4, Q-23, Q-83: một suất mỗi loại bữa mỗi ngày, tính trên lượt chưa hủy
CREATE UNIQUE INDEX ux_meal_registration_active
  ON meal_registration (employee_id, service_date, meal_type_id) WHERE status <> 'CANCELLED';

-- Q-84: mỗi gói thuộc đúng một trong hai: bảng giá mẫu hoặc một gói trong phiên bản
ALTER TABLE meal_package ADD CONSTRAINT ck_meal_package_owner
  CHECK ((supplier_id IS NULL) <> (price_list_package_id IS NULL));
```

Các ràng buộc khác lấy theo đặc tả từng UC khi làm tới (ví dụ mã nhân viên duy nhất trong doanh nghiệp, Q-79; mã món duy nhất trong nhà cung cấp, BR-25.1; mã gói mẫu duy nhất trong nhà cung cấp, BR-28.7; số hợp đồng không tái sử dụng, Q-78). Người làm UC nào thêm ràng buộc của UC đó trong migration mới.

Giải thích `lower(email)`: người dùng gõ `Lan@AnPhat.vn` và `lan@anphat.vn` là một email; chỉ mục trên giá trị đã đổi chữ thường chặn được cả hai.

Giải thích chỉ mục có điều kiện: chỉ những dòng thỏa `WHERE` mới tham gia ràng buộc. Lời mời đã từ chối hay lượt đặt đã hủy không chặn lời mời, lượt đặt mới.

### Bước 4. Migration dữ liệu danh mục

`V4__seed_catalog.sql`:

- **Phường/Xã:** tối thiểu các phường dùng trong dữ liệu mẫu của `analysis/scenario.md` (Phường Tân Thuận, Phường Tân Mỹ, TP.HCM) và đủ để thử bộ lọc khu vực giao của UC-12. Địa chỉ dùng hai cấp Tỉnh/Thành phố và Phường/Xã (BR-01.2).
- **Loại bữa:** Sáng, Trưa, Chiều, Tối kèm giờ mở, đóng, giao mẫu (BR-26.10). Giờ của loại Trưa lấy theo ví dụ của đặc tả UC-26 (mở 14:00 ngày D-1, đóng 09:00 ngày D, giao 11:15); giờ các loại khác chưa có trong đặc tả, nhóm thống nhất rồi ghi vào `analysis/scenario.md` trước khi seed.
- **Mẫu hợp đồng mặc định:** tên và văn bản Phần B (BR-18.3). Nội dung Phần B lấy từ kịch bản; nếu chưa có văn bản đầy đủ thì để bản ngắn và ghi chú cần thay.

Không chèn `id`. Chèn bảng cha trước bảng con.

### Bước 5. Tài khoản quản trị nền tảng

Một lớp chạy lúc khởi động (`ApplicationRunner`): nếu chưa có tài khoản `account_type` là quản trị nền tảng thì tạo với email, mật khẩu đọc từ cấu hình `app.admin.email`, `app.admin.password` (đặt trong `application-local.yml`), mật khẩu băm BCrypt, trạng thái `ACTIVE`.

Giải thích: seed bằng SQL thì phải commit chuỗi băm mật khẩu, ai đọc repo cũng thử được mật khẩu yếu. Tạo lúc khởi động thì mỗi máy tự đặt mật khẩu.

### Bước 6. Entity JPA

- Mỗi bảng thực thể một entity trong package của module (ví dụ `account.Company`). Dùng Lombok `@Getter`, `@Setter`, `@NoArgsConstructor(access = PROTECTED)`; không dùng `@Data` cho entity (sinh `equals`, `hashCode` theo mọi trường, lỗi với quan hệ hai chiều và proxy của Hibernate).
- Khóa chính: `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)` khớp `GENERATED BY DEFAULT AS IDENTITY`.
- Kế thừa tài khoản (bảng chung `user_account`, cột `account_type`): `@Inheritance(strategy = SINGLE_TABLE)`, `@DiscriminatorColumn(name = "account_type")`; ba lớp con với `@DiscriminatorValue`.
- `Organization` không có bảng: `@MappedSuperclass` chứa `legalName`, `taxCode`; `Company`, `Supplier` kế thừa.
- Kiểu thời gian: `timestamptz` dùng `Instant` hoặc `OffsetDateTime`; `date` dùng `LocalDate`; `time` dùng `LocalTime`. Tiền dùng `BigDecimal`. Trạng thái dùng `enum` với `@Enumerated(EnumType.STRING)`.
- Quan hệ: mặc định `fetch = LAZY` ở mọi `@ManyToOne` (mặc định của JPA là EAGER, dễ kéo theo cả chuỗi bảng).
- Cột cần khóa lạc quan (bảng có chuyển trạng thái do người dùng, NFR-14): thêm cột `version` qua migration và `@Version` trong entity khi làm UC tương ứng.

### Bước 7. Kiểm tra

Xóa sạch cơ sở dữ liệu `mealplatform`, chạy backend: Flyway chạy V1 tới V4, Hibernate kiểm tra không báo lỗi, tài khoản quản trị được tạo.

## 6. Kiểm thử và điều kiện hoàn thành

- Khởi động trên cơ sở dữ liệu rỗng thành công; khởi động lần hai không chạy lại migration.
- Thử tay trong `psql`: chèn hai lời mời `SENT` cho cùng một cặp thì lần hai báo vi phạm `ux_invitation_pending`; chèn `meal_package` có cả hai cột chủ đều có giá trị thì vi phạm CHECK.
- Entity đủ cho các bảng giai đoạn 1 ánh xạ được (Hibernate `validate` đạt).

## 7. Tài liệu liên quan

- `design/database/erd.md`, `design/database/schema.sql`, `design/database/drawing-rules.md` (EK-05, câu hỏi 5 về kiểu cột trạng thái)
- `analysis/nfr.md` NFR-07, NFR-14; `analysis/uc/uc-specs.md` BR-01.2, BR-01.6 đến BR-01.8, BR-13.2, BR-26.10, BR-32.4
- `docs/decisions/004-tech-stack.md` mục Hệ quả (quy tắc dữ liệu mẫu, `timestamptz`)
