# E-Catering: Website Quản Lý Suất Ăn Doanh Nghiệp và Menu Nhà Cung Cấp

Đồ án môn Lập trình WWW Java, Nhóm 14. Nền tảng kết nối **Doanh nghiệp** với **Nhà cung cấp suất ăn công nghiệp**: tìm kiếm nhà cung cấp, mời hợp tác, báo giá và xác nhận bảng giá, lập hợp đồng, thiết lập ca ăn và thực đơn tuần, nhân viên đặt món, chốt đơn, giao nhận và thanh toán.

| Thành viên | Mã số sinh viên |
|---|---|
| Mai Văn Khai | 23727341 |
| Lê Chuẩn | 23695731 |
| Hà Chí Thanh | 23702221 |
| Đặng Hoàng Ngọc Huệ | 23681361 |
| Lê Hồng Nhung | 23652131 |

## Cấu trúc thư mục

| Thư mục | Nội dung | Bắt đầu đọc từ |
|---|---|---|
| [`analysis/`](analysis/) | Thu thập và đặc tả yêu cầu: kịch bản nghiệp vụ, tác nhân, danh sách và đặc tả use case, sơ đồ use case, yêu cầu phi chức năng, thuật ngữ, báo cáo nộp | [`scenario.md`](analysis/scenario.md), [`use-cases.md`](analysis/use-cases.md), [`uc/uc-specs.md`](analysis/uc/uc-specs.md) |
| [`design/`](design/) | Thiết kế: kiến trúc, cơ sở dữ liệu (ERD), API, Class, Activity, Sequence, giao diện | [`architecture.md`](design/architecture.md), [`api.md`](design/api.md), [`database/erd.md`](design/database/erd.md), [`ui/`](design/ui/) |
| [`development/`](development/) | Mã nguồn của hệ thống: backend Spring Boot, frontend React, dữ liệu demo | [`development/README.md`](development/README.md) |
| [`docs/`](docs/) | Tài liệu làm việc của nhóm: trạng thái, nhật ký tiến độ, quyết định kiến trúc, hướng dẫn phát triển, kế hoạch và hướng dẫn demo | [`STATUS.md`](docs/STATUS.md), [`progress.md`](docs/progress.md), [`decisions/`](docs/decisions/) |
| `graphify-out/` | Bản đồ tri thức của mã nguồn và tài liệu, do công cụ graphify sinh tự động | Không cần sửa tay |

## Tài liệu theo nhu cầu

| Muốn | Xem |
|---|---|
| Hiểu nghiệp vụ toàn hệ thống | [`analysis/scenario.md`](analysis/scenario.md) (bản văn xuôi: [`scenario-narrative.md`](analysis/scenario-narrative.md)) |
| Đọc đặc tả một use case | [`analysis/uc/uc-specs.md`](analysis/uc/uc-specs.md) |
| Đọc báo cáo nộp | [`analysis/report/`](analysis/report/), dàn ý và nguồn từng mục ở [`report-outline.md`](analysis/report-outline.md) |
| Biết vì sao chọn công nghệ, kiến trúc | [`docs/decisions/`](docs/decisions/), đặc biệt [`004-tech-stack.md`](docs/decisions/004-tech-stack.md) |
| Cài đặt và chạy hệ thống | [`development/README.md`](development/README.md) |
| Quy tắc viết mã và kiểm thử | [`docs/dev-guides/quy-tac-phat-trien.md`](docs/dev-guides/quy-tac-phat-trien.md), các hướng dẫn theo use case trong [`docs/dev-guides/`](docs/dev-guides/) |
| Chuẩn bị và chạy demo | [`docs/huong-dan-demo.md`](docs/huong-dan-demo.md), dữ liệu ở [`development/demo-data/README.md`](development/demo-data/README.md) |
| Quy ước viết tài liệu và vẽ sơ đồ | [`docs/quy-uoc-tai-lieu.md`](docs/quy-uoc-tai-lieu.md), [`analysis/uc/writing-rules.md`](analysis/uc/writing-rules.md) |

## Chạy nhanh

Cần JDK 21, Node 24 và PostgreSQL 17. Các bước tạo cơ sở dữ liệu và cấu hình nằm ở [`development/README.md`](development/README.md); sau khi cấu hình xong:

```bash
cd development/backend && ./mvnw spring-boot:run     # http://localhost:8080
cd development/frontend && npm ci && npm run dev     # http://localhost:5173
```

## Quy ước làm việc

- Tài liệu viết bằng tiếng Việt; mã nguồn, tên biến, tên bảng và commit message bằng tiếng Anh.
- Mỗi thành viên làm trên nhánh riêng (`<tên>/<UC-xx>-mo-ta-ngan`) và gộp vào `main` qua pull request.
- Sau mỗi thay đổi tài liệu hoặc mã, thêm một mục ở đầu [`docs/progress.md`](docs/progress.md).
- Mã truy vết dùng thống nhất trong tài liệu, mã và test: `UC-xx` (use case), `BR-xx.n` (quy tắc nghiệp vụ), `Q-xx` (câu hỏi nghiệp vụ), `ADR-xxx` (quyết định).
