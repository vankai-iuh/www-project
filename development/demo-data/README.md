# Gói dữ liệu demo

Thư mục này chứa bộ dữ liệu mẫu dùng chung cho cả nhóm khi chạy thử và khi thuyết trình đề tài. Sau khi nạp, mọi thành viên có cùng nhà cung cấp, doanh nghiệp, nhân viên, hợp đồng, thực đơn tuần, đơn hàng, bảng kê và ảnh món như trên máy đã chuẩn bị dữ liệu.

Dữ liệu trong cơ sở dữ liệu và file tải lên (ảnh món, giấy tờ) không đi theo Git khi chạy ứng dụng bình thường. Gói này là cách duy nhất để chuyển bộ dữ liệu đó sang máy khác.

## 1. Nội dung gói

| File, thư mục | Nội dung |
|---|---|
| `demo-full.sql` | Bản đầy đủ: cấu trúc bảng, lịch sử Flyway (đến V27) và toàn bộ dữ liệu demo. Dựng một cơ sở dữ liệu trống bằng một lệnh `psql`, không cần chạy backend trước (mục 4, Cách 1). |
| `demo-data.sql` | Cùng bộ dữ liệu, chỉ gồm dữ liệu (không gồm cấu trúc bảng, không gồm lịch sử Flyway), dùng cho hai script nạp. Cấu trúc bảng do Flyway tạo khi khởi động backend. |
| `storage/dish/` | Ảnh của 34 món ăn trong ngân hàng món. |
| `storage/registration/` | File giấy tờ đăng ký mẫu của nhà cung cấp (file PDF ghi rõ là tài liệu demo, không phải giấy phép thật). |
| `Load-DemoData.ps1` | Script nạp dữ liệu cho Windows PowerShell. |
| `load-demo-data.sh` | Script nạp dữ liệu cho Git Bash, macOS và Linux. |
| `pretest-demo.sql` | Dữ liệu tiền kiểm cho buổi demo ngày 03/12/2026: đổi email sang hộp thư thật của thành viên, sinh lượt đặt và đơn hàng tuần 30/11, điền sẵn thực đơn tuần 07/12. Chạy ngay sau khi nạp gói, khi backend đang dừng; cách chạy ở `docs/huong-dan-demo.md` mục 3. |

Bộ dữ liệu gồm 14 nhà cung cấp, 12 doanh nghiệp, 160 nhân viên, 41 món ăn, 11 phiên bản bảng giá, 9 hợp đồng ở đủ 9 trạng thái, 11 thực đơn tuần, 60 đơn hàng, 6 bảng kê và 6 lần thu. Danh sách trường hợp ở mục 5.1.

## 2. Lưu ý trước khi nạp

- Việc nạp **xóa toàn bộ dữ liệu hiện có** trong cơ sở dữ liệu đích rồi thay bằng dữ liệu demo. Cấu trúc bảng và lịch sử Flyway được giữ nguyên. Nếu cần giữ dữ liệu cũ, sao lưu trước bằng `pg_dump`.
- Việc nạp chạy trong một giao dịch: nếu có lỗi giữa chừng, cơ sở dữ liệu giữ nguyên như trước khi chạy.
- File trong `storage/` được chép đè lên thư mục lưu file của backend. File cũ khác tên vẫn còn nhưng không còn bản ghi nào trỏ tới.
- Sau khi nạp, tài khoản quản trị nền tảng dùng mật khẩu demo ở mục 5, không còn dùng `app.admin.password` trong `application-local.yaml`. Backend chỉ tạo tài khoản quản trị theo file cấu hình khi chưa có tài khoản quản trị nào.

## 3. Điều kiện

1. Đã cài JDK 21, Node 24 và PostgreSQL 17 trở lên, đã tạo cơ sở dữ liệu `mealplatform` theo Bước 0 của `docs/dev-guides/thu-vien.md` (locale ICU tiếng Việt).
2. Đã chép và điền `backend/src/main/resources/application-local.yaml` từ file mẫu `application-local.example.yaml`. Cần có hai dòng sau (file mẫu đã có sẵn):

   ```yaml
   app:
     storage:
       root: ./storage
     payment:
       demo-mode: true
   ```

   `demo-mode: true` bật nút mô phỏng thanh toán chuyển khoản trên bảng kê.
3. Đã `git pull` bản mới nhất của nhánh có gói này, để các migration Flyway khớp với dữ liệu.
4. Có lệnh `psql` (đi kèm PostgreSQL). Trên Windows, script tự tìm trong `C:\Program Files\PostgreSQL\<phiên bản>\bin`; nếu không thấy, truyền đường dẫn bằng tham số `-PsqlPath`.

## 4. Các bước nạp

Có hai cách. Cách 1 nhanh hơn khi dựng mới; Cách 2 dùng khi muốn giữ cơ sở dữ liệu hiện có và chỉ thay dữ liệu.

### Cách 1. Dựng mới từ `demo-full.sql`

Cách này xóa hẳn cơ sở dữ liệu `mealplatform` rồi tạo lại, nên chỉ dùng khi không cần giữ dữ liệu nào. Backend phải dừng. Thay cổng, người dùng cho đúng `spring.datasource` trong `application-local.yaml`.

```bash
cd development/demo-data
export PGPASSWORD='<mật khẩu postgres>' PGHOST=localhost PGPORT=5432 PGUSER=postgres PGCLIENTENCODING=UTF8
dropdb --if-exists mealplatform
createdb --template=template0 --encoding=UTF8 --locale-provider=icu --icu-locale=vi --locale=C mealplatform
psql -v ON_ERROR_STOP=1 -q -d mealplatform -f demo-full.sql
mkdir -p ../backend/storage && cp -R storage/. ../backend/storage/
```

Trên Windows PowerShell, thay dòng `export` bằng `$env:PGPASSWORD='<mật khẩu>'; $env:PGCLIENTENCODING='UTF8'`, thêm `-h localhost -p 5432 -U postgres` vào từng lệnh `dropdb`, `createdb`, `psql`, và chép thư mục bằng `Copy-Item storage\* ..\backend\storage -Recurse -Force`.

Lệnh `psql` không in lỗi nào là đã dựng xong. Khởi động backend và frontend theo Bước 4 bên dưới. Nếu `dropdb` báo cơ sở dữ liệu đang được dùng, dừng backend và đóng các công cụ đang kết nối (pgAdmin, DBeaver) rồi chạy lại.

### Cách 2. Nạp dữ liệu vào cơ sở dữ liệu đã có bảng

### Bước 1. Cho Flyway tạo bảng

Khởi động backend một lần để Flyway tạo đủ bảng trong cơ sở dữ liệu:

```bash
cd development/backend
./mvnw spring-boot:run
```

Chờ tới khi log có dòng `Started ...Application`, rồi dừng backend bằng `Ctrl+C`. Nếu backend đã từng chạy trên cơ sở dữ liệu này với bản mã mới nhất thì bỏ qua bước này, nhưng vẫn phải dừng backend.

### Bước 2. Dừng backend

Backend phải dừng trong lúc nạp. Script trên Windows tự kiểm tra cổng 8080 và dừng lại nếu cổng đang được dùng. Frontend (Vite) có thể tiếp tục chạy.

### Bước 3. Chạy script nạp

**Windows (PowerShell)**, đứng trong thư mục `development/demo-data`:

```powershell
cd development\demo-data
$env:PGPASSWORD = '<mật khẩu postgres của máy mình>'
.\Load-DemoData.ps1
```

Script in ra cơ sở dữ liệu đích và thư mục lưu file, sau đó yêu cầu gõ `YES` để xác nhận. Nếu PostgreSQL không chạy ở cấu hình mặc định, truyền thêm tham số:

```powershell
.\Load-DemoData.ps1 -DbHost 127.0.0.1 -Port 5433 -User postgres -Database mealplatform `
  -PsqlPath 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
```

| Tham số | Mặc định | Ý nghĩa |
|---|---|---|
| `-Database` | `mealplatform` | Tên cơ sở dữ liệu đích |
| `-DbHost` | `localhost` | Máy chủ PostgreSQL |
| `-Port` | `5432` | Cổng PostgreSQL |
| `-User` | `postgres` | Người dùng PostgreSQL |
| `-StorageDir` | `..\backend\storage` | Thư mục lưu file của backend, phải trùng với `app.storage.root` |
| `-PsqlPath` | tự tìm | Đường dẫn tới `psql.exe` |
| `-Yes` | không | Bỏ qua bước gõ `YES` |

Nếu PowerShell báo không cho chạy script (lỗi về Execution Policy), chạy bằng lệnh:

```powershell
powershell -ExecutionPolicy Bypass -File .\Load-DemoData.ps1
```

**Git Bash, macOS, Linux**, đứng trong thư mục `development/demo-data`:

```bash
cd development/demo-data
PGPASSWORD='<mật khẩu postgres>' ./load-demo-data.sh
```

Nếu cấu hình khác mặc định, đặt biến môi trường `DB_URL` và `STORAGE_DIR`:

```bash
chmod +x /đường_dẫn_tới_file/load-demo-data.sh
DB_URL=postgresql://postgres@127.0.0.1:5678/mealplatform \
STORAGE_DIR=/Users/vankai/Workspace/Java/WWW/project/development/demo-data/storage \
PGPASSWORD='123' ./load-demo-data.sh
```

Thêm `--yes` ở cuối lệnh để bỏ qua bước xác nhận.

Khi nạp xong, script in số lượng bản ghi, ví dụ:

```
Loaded: 14 suppliers, 12 companies, 60 orders
Done. Start the backend and sign in with the demo accounts listed in README.md.
```

### Bước 4. Khởi động lại và kiểm tra

1. Khởi động backend: `cd development/backend` rồi `./mvnw spring-boot:run`.
2. Khởi động frontend: `cd development/frontend` rồi `npm run dev`.
3. Mở `http://localhost:5173/login`, đăng nhập bằng `bep.demo@example.test` với mật khẩu ở mục 5, vào Ngân hàng món và kiểm tra ảnh món hiển thị.

Nếu ảnh món không hiển thị, xem mục 7.

## 5. Tài khoản demo

Mọi tài khoản dùng chung một mật khẩu: **`Demo1-d2dae1db74033b44`**. Đây là mật khẩu chỉ dùng cho dữ liệu demo, không dùng cho môi trường thật.

| Vai trò | Email | Tổ chức, ghi chú |
|---|---|---|
| Quản trị nền tảng | `admin@ecatering.local` | Xác minh nhà cung cấp, khóa và mở khóa doanh nghiệp |
| Nhà cung cấp chính | `bep.demo@example.test` | Bếp Phúc Lộc (Demo): có ngân hàng món, gói suất, bảng giá, hợp đồng, ca ăn, thực đơn tuần, đơn hàng, bảng kê |
| Nhà cung cấp khác | `bep2.demo@example.test` đến `bep11.demo@example.test` | Đã xác minh, xuất hiện trong trang tìm kiếm nhà cung cấp |
| Nhà cung cấp chờ xác minh | `bep12.demo@example.test`, `bep13.demo@example.test` | Bếp Thủ Đức Xanh, Suất Ăn Đông Á: dùng để demo xác minh nhà cung cấp |
| Doanh nghiệp chính | `congty.demo@example.test` | Công ty An Phát (Demo): đã có hợp đồng HĐ-2026-0001 với Bếp Phúc Lộc, hiệu lực từ 02/11/2026 đến 30/04/2027 |
| Doanh nghiệp khác | `congty2.demo@example.test` đến `congty5.demo@example.test` | Sao Việt, Phương Đông, Hưng Thịnh, Bình Minh |
| Doanh nghiệp bị khóa | `congty6.demo@example.test` | Công ty TNHH Bao bì Tân Tiến: dùng để demo mở khóa doanh nghiệp, không đăng nhập được khi còn khóa |
| Nhân viên An Phát | `nv001.anphat@example.test` đến `nv058.anphat@example.test` | Xem thực đơn và đặt món |
| Nhân viên chưa kích hoạt | `nv059.anphat@example.test`, `nv060.anphat@example.test` | Chưa đặt mật khẩu, không đăng nhập được |
| Nhân viên doanh nghiệp khác | `nv001.congty2@example.test` đến `nv012.congty6@example.test` | Mỗi doanh nghiệp 12 nhân viên, tên miền theo mẫu `nvNNN.congtyK@example.test` |
| Doanh nghiệp hợp tác với Bếp Phúc Lộc ở các giai đoạn khác nhau | `congty7.demo@example.test` đến `congty12.demo@example.test` | Hòa Bình, Minh Quang, Đại Dương, Thành Công, Phú Thịnh, Việt Úc; chi tiết ở mục 5.1 |
| Nhân viên của các doanh nghiệp này | `nv001.congty7@example.test`, ... | Hòa Bình 12 nhân viên, Thành Công 4, các doanh nghiệp còn lại 6 |
| Nhân viên bị vô hiệu hóa | `nv011.congty7@example.test` | Đăng nhập nhận thông báo tài khoản đã bị vô hiệu hóa |
| Nhân viên chưa kích hoạt | `nv012.congty7@example.test` | Chưa đặt mật khẩu |
| Nhà cung cấp cần bổ sung hồ sơ | `bep14.demo@example.test` | Bếp Sen Vàng: quản trị đã yêu cầu bổ sung, nhà cung cấp thấy lý do và gửi lại hồ sơ |

### 5.1. Các trường hợp có sẵn để trình bày

Mọi hợp đồng và bảng giá dưới đây đều của Bếp Phúc Lộc, nên chỉ cần đăng nhập `bep.demo@example.test` là xem được toàn bộ; đăng nhập tài khoản doanh nghiệp tương ứng để xem phía doanh nghiệp. Các trường hợp này không trùng với những gì `docs/demo-plan.md` dùng (An Phát, Sao Việt, Phương Đông, Hưng Thịnh, Bình Minh, Tân Tiến, Bếp Thủ Đức Xanh giữ nguyên như trước).

**Hợp đồng: đủ 9 trạng thái**

| Số hợp đồng | Doanh nghiệp | Trạng thái | Điểm để trình bày |
|---|---|---|---|
| HĐ-2026-0001 | An Phát | Hiệu lực | Hợp đồng chính của kịch bản demo, chu kỳ thanh toán theo tuần |
| HĐ-2026-0002 | Hòa Bình | Hết hạn | Hợp đồng cũ 01/06 đến 31/08/2026, chu kỳ theo tháng |
| HĐ-2026-0003 | Hòa Bình | Sắp chấm dứt | Doanh nghiệp thông báo đơn phương, chấm dứt sau 31/12/2026; trước đó có một đề xuất chấm dứt theo thỏa thuận bị bếp từ chối kèm lý do. Hợp đồng này có ca trưa, thực đơn tuần, đơn hàng và bảng kê |
| HĐ-2026-0004 | Minh Quang | Chờ hiệu lực | Bắt đầu 14/12/2026; doanh nghiệp đang có đề xuất hủy hợp đồng chờ bếp chấp nhận hoặc từ chối |
| HĐ-2026-0005 | Đại Dương | Đã gửi | Doanh nghiệp xác nhận hoặc từ chối hợp đồng; chu kỳ thanh toán theo ngày |
| HĐ-2026-0006 | Phú Thịnh | Đã hủy | Hủy trước ngày bắt đầu theo đề xuất của doanh nghiệp, bếp đã chấp nhận |
| HĐ-2026-0007 | Phú Thịnh | Bị từ chối | Lý do từ chối hiển thị cho bếp; bếp sửa rồi gửi lại |
| HĐ-2026-0008 | Việt Úc | Đã chấm dứt | Bếp thông báo đơn phương, chấm dứt sau 31/10/2026 |
| HĐ-2026-0009 | Việt Úc | Nháp | Hợp đồng mới chưa gửi, chu kỳ thanh toán theo quý |

**Bảng giá: đủ 7 trạng thái**

| Doanh nghiệp | Phiên bản và trạng thái |
|---|---|
| Hòa Bình | Phiên bản 1 Đã thay thế (30.000đ), phiên bản 2 Đang áp dụng (32.000đ, có lý do điều chỉnh), phiên bản 3 Bị từ chối (36.000đ, có lý do từ chối) |
| Minh Quang | Phiên bản 1 Đã xác nhận, chờ tới ngày hiệu lực 14/12/2026, hai gói suất |
| Thành Công | Phiên bản 1 Đã hủy, phiên bản 2 Nháp |
| Sao Việt | Phiên bản 1 Chờ doanh nghiệp xác nhận (dùng trong task 3 của kế hoạch demo) |
| An Phát, Đại Dương, Phú Thịnh, Việt Úc | Đang áp dụng |

**Đơn hàng, bảng kê, thanh toán (hợp đồng HĐ-2026-0003 của Hòa Bình)**

- 20 đơn ca trưa từ 02/11 đến 27/11/2026, khoảng 150 đến 200 suất mỗi ngày.
- Đơn 18/11: nhận thiếu 3 suất, có lý do, không tính tiền. Đơn 13/11: bếp hoàn thành thay vì doanh nghiệp xác nhận.
- Đơn 26/11 Đã giao (chờ doanh nghiệp xác nhận nhận hàng), đơn 27/11 Đang giao. Hai đơn này cũng hiện ở mục đơn quá hạn của bếp.
- BK-2026-00004 (tuần 02/11 đến 08/11) Đã thanh toán: có một lần thu bị hủy vì ghi nhầm số tiền, sau đó ghi nhận lại đúng số.
- BK-2026-00005 (tuần 09/11 đến 15/11) Chưa thanh toán và quá hạn, có phiếu chuyển khoản doanh nghiệp đã tạo đang chờ bếp xác nhận.
- BK-2026-00006 (tuần 16/11 đến 22/11) Nháp: bếp kiểm tra rồi gửi. Doanh nghiệp chưa thấy bảng kê này cho tới khi bếp gửi.
- Bảng kê của An Phát giữ nguyên: hai bảng kê Đã thanh toán và BK-2026-00003 Thanh toán một phần.

**Lời mời, quan hệ hợp tác, xác minh nhà cung cấp, tài khoản**

- Lời mời ở đủ 5 trạng thái: Đã gửi (Phương Đông, An Phát), Đã xem (Hưng Thịnh, Thành Công gửi bếp 6), Đã chấp nhận, Đã từ chối (Bình Minh, An Phát gửi bếp 3), Đã hủy (Minh Quang hủy lời mời gửi bếp 5).
- Quan hệ hợp tác đã kết thúc: Bình Minh với `bep4.demo@example.test`.
- Hồ sơ xác minh: Bếp Thủ Đức Xanh mới gửi; Suất Ăn Đông Á đã bị yêu cầu bổ sung và đã gửi lại; Bếp Sen Vàng đang chờ bổ sung.
- Doanh nghiệp bị khóa: Tân Tiến. Nhân viên bị vô hiệu hóa và chưa kích hoạt: xem bảng tài khoản ở trên.

## 6. Lưu ý khi demo

- **Ngày của dữ liệu là cố định.** Thực đơn tuần đã công bố từ tuần 02/11/2026 đến tuần 30/11/2026, tuần 07/12/2026 đang ở trạng thái nháp. Đơn hàng có ngày phục vụ từ 02/11/2026 đến 27/11/2026. Nếu demo sau tuần 30/11/2026, đăng nhập bằng tài khoản nhà cung cấp chính và công bố thực đơn tuần tiếp theo trước khi cho nhân viên đặt món.
- **Giờ đặt món.** Ca ăn mở đặt món từ 14:00 ngày hôm trước và đóng lúc 09:30 ngày phục vụ, chỉ từ thứ Hai đến thứ Sáu. Ngoài khoảng giờ này, nhân viên chỉ xem được thực đơn. Nên chọn giờ demo phù hợp, hoặc thử trước một lần.
- **Email.** Các thao tác gửi email (kích hoạt tài khoản, gửi hợp đồng, quên mật khẩu) cần Mailpit chạy ở cổng 1025, giao diện đọc thư tại `http://localhost:8025`. Không có Mailpit thì các thao tác khác vẫn chạy, email nằm chờ trong hàng đợi.
- **Chạy kiểm thử End-to-End** (`npm run e2e`) thêm doanh nghiệp và nhà cung cấp thử vào cơ sở dữ liệu. Muốn quay lại đúng bộ dữ liệu demo, dựng lại theo Cách 1 hoặc chạy lại script nạp (mục 4).
- **Đăng nhập sai nhiều lần** sẽ khóa tài khoản 15 phút. Nạp lại dữ liệu cũng mở khóa.

## 7. Xử lý lỗi thường gặp

| Hiện tượng | Nguyên nhân và cách xử lý |
|---|---|
| `password authentication failed` hoặc `Cannot connect to the database` | Chưa đặt `PGPASSWORD` hoặc sai cổng, sai người dùng. Kiểm tra lại theo `spring.datasource` trong `application-local.yaml`. |
| `Tables not found. Start the backend once...` | Chưa chạy Bước 1. Khởi động backend một lần, dừng lại, rồi chạy lại script. |
| `Port 8080 is in use` | Backend vẫn đang chạy. Dừng backend rồi chạy lại script. |
| `psql not found` | Thêm thư mục `bin` của PostgreSQL vào `PATH` hoặc dùng tham số `-PsqlPath`. |
| Lỗi `column ... does not exist` hoặc `relation ... does not exist` khi nạp | Cơ sở dữ liệu chưa chạy migration mới nhất. Kéo mã mới nhất, khởi động backend một lần để Flyway cập nhật, rồi nạp lại. Dữ liệu không bị thay đổi vì việc nạp đã bị hủy. |
| Flyway báo lệch checksum khi khởi động backend | Cơ sở dữ liệu từng chạy một bản migration khác. Cách đơn giản nhất: xóa và tạo lại cơ sở dữ liệu `mealplatform` theo Bước 0, rồi làm lại từ Bước 1. |
| Đăng nhập được nhưng ảnh món không hiển thị | Thư mục lưu file khác với `app.storage.root`. Với cấu hình mặc định `./storage` và chạy backend trong `development/backend`, thư mục đúng là `development/backend/storage`. Nạp lại với `-StorageDir` (hoặc `STORAGE_DIR`) trỏ đúng thư mục. |
| Không thấy nút mô phỏng thanh toán trên bảng kê | Chưa đặt `app.payment.demo-mode: true` trong `application-local.yaml`. Sửa rồi khởi động lại backend. |
| Chữ tiếng Việt bị lỗi trong dữ liệu sau khi nạp | `psql` không đọc file theo UTF-8. Hai script đã đặt `PGCLIENTENCODING=UTF8`; nếu nạp thủ công, đặt biến này trước khi chạy `psql`. |

## 8. Tạo lại gói từ dữ liệu trên máy

Chỉ người chuẩn bị dữ liệu demo cần làm bước này. Không xuất trực tiếp từ cơ sở dữ liệu đang dùng, vì cần đổi mật khẩu quản trị và xóa token trước khi đưa lên Git.

1. Tạo một bản sao: `createdb -T mealplatform mealplatform_export` (backend phải dừng).
2. Trên bản sao, đặt hash mật khẩu của `admin@ecatering.local` bằng hash của một tài khoản demo, và làm rỗng bảng token:

   ```sql
   UPDATE user_account SET password_hash = (SELECT password_hash FROM user_account WHERE email = 'bep.demo@example.test'),
          failed_login_count = 0, locked_until = NULL
    WHERE email = 'admin@ecatering.local';
   TRUNCATE refresh_token, account_token;
   ```

3. Xuất dữ liệu dạng SQL thuần, không gồm lịch sử Flyway:

   ```bash
   pg_dump --data-only --no-owner --no-privileges --exclude-table-data=flyway_schema_history \
     -d mealplatform_export -f demo-data.sql
   ```

   Xuất thêm bản đầy đủ (cấu trúc bảng, lịch sử Flyway và dữ liệu) cho Cách 1:

   ```bash
   pg_dump --no-owner --no-privileges -d mealplatform_export -f demo-full.sql
   ```

4. Xóa các dòng `\restrict ...` và `\unrestrict ...` ở đầu và cuối hai file (pg_dump bản mới thêm vào, psql bản cũ không hiểu): `sed -i '' '/^\\restrict /d;/^\\unrestrict /d' demo-data.sql demo-full.sql` (trên Linux bỏ `''`).
5. Chép thư mục lưu file của backend vào `storage/` của gói, chỉ giữ các file có bản ghi trỏ tới.
6. Kiểm tra file không chứa mật khẩu thật hay thông tin cá nhân, xóa `mealplatform_export`, rồi nạp thử vào một cơ sở dữ liệu trống theo mục 4 trước khi commit.
