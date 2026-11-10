# Danh sách Use Case

> Mục lục và ma trận truy vết của toàn bộ phạm vi. Mỗi UC có một file riêng trong `analysis/uc/` (tạo từ `analysis/uc/_template.md`).
> UC được chia thành **5 nhóm**, mỗi nhóm giao cho 1 thành viên. Báo cáo (mục 3.3.2) trình bày UC **theo actor**: xem cột UC chính trong `analysis/actors.md`.
> Nguồn: `analysis/scenario.md` (mục 3 ánh xạ giai đoạn ↔ UC). Đánh số lại ngày 25/10/2026; bảng đối chiếu mã cũ ở cuối file.

**Trạng thái**: ⚪ Chưa làm · 🟡 Đang đặc tả · 🔵 Chờ review · 🟢 Đã chốt
**Độ lớn** (ước lượng công đặc tả và thiết kế): S = 1 · M = 2 · L = 3

## Phân nhóm & phụ trách

| Nhóm | Phạm vi | UC | Điểm | Phụ trách |
|---|---|---|---|---|
| 1 | Tài khoản & quản trị nền tảng | UC-01 → UC-10 | 15 | |
| 2 | Kết nối & bảng giá | UC-11 → UC-17 | 13 | |
| 3 | Hợp đồng, thanh toán & báo cáo | UC-18 → UC-24 | 15 | |
| 4 | Thiết lập thực đơn | UC-25 → UC-31 | 14 | |
| 5 | Đặt món & giao nhận | UC-32 → UC-40 | 16 | |

**Phụ thuộc giữa các nhóm**: nhóm 1 (tài khoản) → nhóm 2 (kết nối, bảng giá) → nhóm 3 (hợp đồng) → nhóm 4 (thực đơn) → nhóm 5 (đặt món, giao nhận) → nhóm 3 (bảng kê, báo cáo).

- Khi đặc tả, mỗi nhóm có thể làm song song.
- Khi code, nên làm theo đúng thứ tự trên, hoặc dùng dữ liệu mẫu của `scenario.md` để làm song song.

## Mức ưu tiên phát triển (MoSCoW)

Cột **Ưu tiên (dev)** chỉ dùng để xếp thứ tự **code** (giai đoạn 3), theo ADR-003.

- **Đặc tả và thiết kế vẫn làm đầy đủ, chi tiết cho cả 40 UC**, không phân biệt mức ưu tiên.
- Khi kết thúc development, UC nào chưa code (hoặc code chưa đủ) được ghi vào **Chương 5 – Kết luận** của báo cáo (`analysis/conclusion.md`): mục *Hạn chế* và *Hướng phát triển*.

| Mức | Ý nghĩa | Số UC | UC |
|---|---|---|---|
| **Must** | Luồng chính từ đăng ký → kết nối → bảng giá → hợp đồng → thực đơn → đặt món → chốt đơn → giao nhận → bảng kê. Thiếu một UC là luồng bị đứt | 23 | 01–04, 06, 11–14, 16–19, 22, 25–29, 32, 34, 37, 38 |
| **Should** | Tình huống thực tế quan trọng, làm sau khi Must chạy được | 7 | 20, 21, 33, 35, 36, 39, 40 |
| **Could** | Tiện ích, quản trị, báo cáo; có cách thay thế tạm (dữ liệu khởi tạo sẵn, thao tác thủ công) | 10 | 05, 07–10, 15, 23, 24, 30, 31 |

Các tính năng *Ngoài phạm vi giai đoạn 1* (CLAUDE.md) đóng vai trò mức **Won't**: không đặc tả, chỉ nêu ở Hướng phát triển.

## Nhóm 1 – Tài khoản & quản trị nền tảng

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|
| UC-01 | Đăng ký tài khoản doanh nghiệp | Guest | account | M | Must | ⚪ | ⚪ | ⚪ |
| UC-02 | Đăng ký tài khoản nhà cung cấp | Guest | account | S | Must | ⚪ | ⚪ | ⚪ |
| UC-03 | Đăng nhập (chọn tổ chức), tài khoản cá nhân & thông báo | Tất cả | account | M | Must | ⚪ | ⚪ | ⚪ |
| UC-04 | Quản lý nhân viên doanh nghiệp: hồ sơ, import Excel, phân quyền Admin / Trưởng bộ phận | Doanh nghiệp | account | L | Must | ⚪ | ⚪ | ⚪ |
| UC-05 | Quản lý tài khoản nhân viên NCC (Quản lý / Bếp / Giao hàng) | NCC (Quản lý) | account | S | Could | ⚪ | ⚪ | ⚪ |
| UC-06 | Xác minh tài khoản NCC | Quản trị nền tảng | account | S | Must | ⚪ | ⚪ | ⚪ |
| UC-07 | Gửi & xử lý yêu cầu hỗ trợ | Doanh nghiệp, NCC, Quản trị | account | M | Could | ⚪ | ⚪ | ⚪ |
| UC-08 | Xử lý vi phạm NCC (cảnh báo / tạm khóa / vô hiệu hóa) | Quản trị nền tảng | account | S | Could | ⚪ | ⚪ | ⚪ |
| UC-09 | Quản lý danh mục hệ thống (Phường/Xã, loại bữa, mẫu hợp đồng mặc định) | Quản trị nền tảng | account | S | Could | ⚪ | ⚪ | ⚪ |
| UC-10 | Dashboard tổng quan nền tảng | Quản trị nền tảng | report | S | Could | ⚪ | ⚪ | ⚪ |

## Nhóm 2 – Kết nối & bảng giá

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|
| UC-11 | Quản lý hồ sơ công khai của NCC | NCC (Quản lý) | supplier | M | Must | ⚪ | ⚪ | ⚪ |
| UC-12 | Tìm kiếm & xem hồ sơ NCC | Guest, Doanh nghiệp | supplier | M | Must | ⚪ | ⚪ | ⚪ |
| UC-13 | Gửi lời mời hợp tác | Doanh nghiệp | supplier | S | Must | ⚪ | ⚪ | ⚪ |
| UC-14 | Phản hồi lời mời hợp tác (chấp nhận / từ chối) | NCC (Quản lý) | supplier | S | Must | ⚪ | ⚪ | ⚪ |
| UC-15 | NCC mời doanh nghiệp kết nối (kèm bảng giá, link đăng ký) | NCC, Doanh nghiệp | supplier | M | Could | ⚪ | ⚪ | ⚪ |
| UC-16 | Lập & gửi bảng giá: bảng giá mẫu, gói suất (cơ cấu từ UC-28), phiên bản | NCC (Quản lý) | contract | L | Must | ⚪ | ⚪ | ⚪ |
| UC-17 | Xác nhận / từ chối bảng giá | Doanh nghiệp | contract | M | Must | ⚪ | ⚪ | ⚪ |

## Nhóm 3 – Hợp đồng, thanh toán & báo cáo

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|
| UC-18 | Tạo hợp đồng từ mẫu, xuất PDF & gửi email | NCC (Quản lý) | contract | L | Must | ⚪ | ⚪ | ⚪ |
| UC-19 | Xác nhận / từ chối hợp đồng (kèm bản scan) | Doanh nghiệp | contract | S | Must | ⚪ | ⚪ | ⚪ |
| UC-20 | Lập & xác nhận phụ lục hợp đồng (địa chỉ giao, chu kỳ thanh toán, gia hạn, thông tin pháp lý) | NCC, Doanh nghiệp | contract | M | Should | ⚪ | ⚪ | ⚪ |
| UC-21 | Hết hạn & chấm dứt hợp đồng (thỏa thuận / đơn phương) | Hệ thống, NCC, Doanh nghiệp | contract | M | Should | ⚪ | ⚪ | ⚪ |
| UC-22 | Bảng kê theo kỳ, khoản điều chỉnh & ghi nhận thanh toán | Hệ thống, NCC, Doanh nghiệp | payment | L | Must | ⚪ | ⚪ | ⚪ |
| UC-23 | Báo cáo NCC: doanh thu, công nợ, thống kê món (xuất Excel) | NCC (Quản lý) | report | M | Could | ⚪ | ⚪ | ⚪ |
| UC-24 | Báo cáo doanh nghiệp: chi phí, theo phòng ban / nhân viên, công nợ (xuất Excel) | Doanh nghiệp | report | M | Could | ⚪ | ⚪ | ⚪ |

## Nhóm 4 – Thiết lập thực đơn

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|
| UC-25 | Quản lý ngân hàng món, danh mục nguyên liệu & định lượng | NCC (Bếp) | menu | M | Must | ⚪ | ⚪ | ⚪ |
| UC-26 | Thiết lập ca ăn (loại bữa, giờ mở–đóng, giờ giao) | NCC (Bếp) | menu | S | Must | ⚪ | ⚪ | ⚪ |
| UC-27 | Thiết lập thực đơn phục vụ (gắn gói, ngày áp dụng, món mặc định) | NCC (Bếp) | menu | M | Must | ⚪ | ⚪ | ⚪ |
| UC-28 | Thiết lập gói suất mẫu & cơ cấu suất (phần / nhóm món / slot, loại món) | NCC (Quản lý; Bếp soạn giúp) | menu | M | Must | ⚪ | ⚪ | ⚪ |
| UC-29 | Khởi tạo, điền, chép & công bố thực đơn tuần | NCC (Bếp) | menu | L | Must | ⚪ | ⚪ | ⚪ |
| UC-30 | Điều chỉnh lịch phục vụ: ngày không phục vụ, ngày đặc biệt (DN đồng ý), đổi món đột xuất | NCC (Bếp), Doanh nghiệp | menu | M | Could | ⚪ | ⚪ | ⚪ |
| UC-31 | Hủy phục vụ đột xuất (đề xuất / xác nhận, số suất tính tiền) | Doanh nghiệp, NCC | menu | M | Could | ⚪ | ⚪ | ⚪ |

## Nhóm 5 – Đặt món & giao nhận

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|
| UC-32 | Xem thực đơn & đặt món | Nhân viên | order | M | Must | ⚪ | ⚪ | ⚪ |
| UC-33 | Đặt hộ nhân viên (màn hình / import Excel, tạo nhanh hồ sơ) | Doanh nghiệp (Admin, Trưởng bộ phận) | order | M | Should | ⚪ | ⚪ | ⚪ |
| UC-34 | Chốt đơn khi đóng ca | Hệ thống | order | M | Must | ⚪ | ⚪ | ⚪ |
| UC-35 | Xem phiếu tổng hợp sản xuất & dự trù nguyên liệu | NCC (Bếp) | order | S | Should | ⚪ | ⚪ | ⚪ |
| UC-36 | Lập đơn bổ sung suất ăn (NCC chấp nhận / từ chối) | Doanh nghiệp, NCC | order | M | Should | ⚪ | ⚪ | ⚪ |
| UC-37 | Giao hàng: Xuất giao, Đã giao, đánh dấu hoàn thành | NCC (Giao hàng) | order | M | Must | ⚪ | ⚪ | ⚪ |
| UC-38 | Nhận hàng & xác nhận số suất thực nhận | Doanh nghiệp | order | S | Must | ⚪ | ⚪ | ⚪ |
| UC-39 | Khiếu nại đơn (doanh nghiệp đề nghị, NCC đồng ý / đề xuất lại) | Doanh nghiệp, NCC | order | M | Should | ⚪ | ⚪ | ⚪ |
| UC-40 | Danh sách phát suất & nhận suất (quầy quét QR / tra cứu & tick; NCC xem để dán nhãn) | Doanh nghiệp, Nhân viên, NCC | order | M | Should | ⚪ | ⚪ | ⚪ |

## Module (dùng cho package code)

| Module | Phạm vi | UC |
|---|---|---|
| `account` | Tài khoản, phân quyền, quản trị nền tảng, danh mục | UC-01 → UC-09 |
| `supplier` | Hồ sơ NCC, tìm kiếm, kết nối hợp tác | UC-11 → UC-15 |
| `contract` | Bảng giá, hợp đồng, phụ lục | UC-16 → UC-21 |
| `menu` | Ngân hàng món, ca, thực đơn phục vụ, cơ cấu, thực đơn tuần, lịch phục vụ | UC-25 → UC-31 |
| `order` | Đặt món, chốt đơn, đơn bổ sung, giao nhận, khiếu nại, phát suất | UC-32 → UC-40 |
| `payment` | Bảng kê, khoản điều chỉnh, thanh toán | UC-22 |
| `report` | Báo cáo & dashboard | UC-10, UC-23, UC-24 |

## Luồng nghiệp vụ tổng thể

```mermaid
flowchart LR
  A[UC-01/02 Đăng ký] --> B[UC-12 Tìm NCC] --> C[UC-13..15 Kết nối]
  C --> D[UC-16/17 Bảng giá] --> F[UC-18/19 Hợp đồng]
  F --> H[UC-25..30 Món, ca, cơ cấu, thực đơn tuần]
  H --> I[UC-32/33 Đặt món] --> J[UC-34 Chốt đơn]
  J --> K[UC-37/38 Giao nhận] --> L[UC-22 Bảng kê & thanh toán] --> M[UC-23/24 Báo cáo]
```

## Đối chiếu mã cũ → mã mới

Đánh số lại ngày 25/10/2026. Các tài liệu viết trước ngày này (`docs/progress.md`, `analysis/scenario-review.md`) dùng **mã cũ**.

| Cũ | Mới | | Cũ | Mới | | Cũ | Mới |
|---|---|---|---|---|---|---|---|
| UC-01 | UC-01 | | UC-13 | UC-19 | | UC-25 | UC-14 |
| UC-02 | UC-02 | | UC-14 | UC-21 | | UC-26 | UC-06 |
| UC-03 | UC-03 | | UC-15 | UC-26 | | UC-27 | UC-36 |
| UC-04 | UC-04 | | UC-16 | UC-27 | | UC-28 | UC-15 |
| UC-05 | UC-11 | | UC-17 | UC-28 | | UC-29 | UC-07 |
| UC-06 | UC-08 | | UC-18 | UC-29 + **UC-30** (tách) | | UC-30 | UC-05 |
| UC-07 | UC-12 | | UC-19 | UC-32 | | UC-31 | UC-33 |
| UC-08 | UC-13 | | UC-20 | UC-34 | | UC-32 | UC-40 |
| UC-09 | UC-25 | | UC-21 | UC-37 | | UC-33 | UC-31 |
| UC-10 | UC-16 | | UC-22 | UC-38 + **UC-39** (tách) | | UC-34 | UC-23 |
| UC-11 | UC-17 | | UC-23 | UC-22 | | UC-35 | UC-24 |
| UC-12 | UC-18 | | UC-24 | UC-35 | | UC-36 | UC-10 |

UC mới hoàn toàn: **UC-09** (danh mục hệ thống), **UC-20** (phụ lục hợp đồng).
