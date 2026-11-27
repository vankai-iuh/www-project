# Danh sách Use Case

> Mục lục và ma trận truy vết của toàn bộ phạm vi (42 UC; giai đoạn 1 gồm 26 UC theo ADR-006 và Q-61). Mỗi UC có một file riêng trong `analysis/uc/` (tạo từ `analysis/uc/_template.md`).
> UC được chia thành **5 nhóm**, mỗi nhóm giao cho 1 thành viên. Báo cáo (mục 3.3.2) trình bày UC **theo actor**: xem cột UC chính trong `analysis/actors.md`.
> Nguồn: `analysis/scenario.md` (mục 3 ánh xạ giai đoạn ↔ UC). Đánh số lại ngày 25/10/2026; bảng đối chiếu mã cũ ở cuối file.

**Trạng thái**: Chưa làm · Đang đặc tả · Chờ review · Đã chốt
**Độ lớn** (ước lượng công đặc tả và thiết kế): S = 1 · M = 2 · L = 3

## Phân nhóm & phụ trách

| Nhóm | Phạm vi | UC | Điểm | Phụ trách |
|---|---|---|---|---|
| 1 | Tài khoản & quản trị nền tảng | UC-01 → UC-10, UC-41, UC-42 | 16 | |
| 2 | Kết nối & bảng giá | UC-11 → UC-17 | 13 | |
| 3 | Hợp đồng, thanh toán & báo cáo | UC-18 → UC-24 | 15 | |
| 4 | Thiết lập thực đơn | UC-25 → UC-31 | 14 | |
| 5 | Đặt món & giao nhận | UC-32 → UC-40 | 16 | |

**Phụ thuộc giữa các nhóm**: nhóm 1 (tài khoản) → nhóm 2 (kết nối, bảng giá) → nhóm 3 (hợp đồng) → nhóm 4 (thực đơn) → nhóm 5 (đặt món, giao nhận) → nhóm 3 (bảng kê, báo cáo).

- Điểm trong bảng tính cho cả 42 UC; khi phân công giai đoạn 1 chỉ tính các UC có cột Giai đoạn là 1.
- Khi đặc tả, mỗi nhóm có thể làm song song.
- Khi code, nên làm theo đúng thứ tự trên, hoặc dùng dữ liệu mẫu của `scenario.md` để làm song song.

## Phạm vi theo giai đoạn (ADR-006)

- **Giai đoạn 1 gồm 26 UC** (25 UC theo ADR-006, cộng UC-42 theo Q-61): được đặc tả, thiết kế và code đầy đủ. Mức Must/Should chỉ dùng để xếp thứ tự **code** (ADR-003).
- **Giai đoạn 2 gồm 16 UC**: báo cáo đợt này chỉ liệt kê tên và mục tiêu ở **Chương 5 – Hướng phát triển** (`analysis/conclusion.md`); không đặc tả, không vẽ Activity. Nội dung nghiệp vụ đã thống nhất lưu ở `analysis/scenario-phase2.md`.
- Cột **Giai đoạn** trong các bảng bên dưới ghi 1 hoặc 2. Với UC giai đoạn 2, các cột ưu tiên và trạng thái để "—".

| Giai đoạn | Mức | Số UC | UC |
|---|---|---|---|
| 1 | **Must** | 23 | 01–04, 06, 11–14, 16–19, 22, 25–29, 32, 34, 37, 38 |
| 1 | **Should** | 3 | 21, 41, 42 |
| 2 | — | 16 | 05, 07–10, 15, 20, 23, 24, 30, 31, 33, 35, 36, 39, 40 |

Trong các UC giai đoạn 1, một số phần phụ cũng chuyển giai đoạn 2 (ADR-006 mục 4): chép thực đơn tuần, nhân bản gói suất, mẫu hợp đồng riêng, import Excel nhân viên, đặt nhiều ngày một lần, khoản điều chỉnh bảng kê, danh mục nguyên liệu và định lượng của món (Q-42), nhiều bếp của một NCC (Q-63), chép khung từ hợp đồng cũ (Q-67), khóa doanh nghiệp đang có hợp đồng (Q-61). Các tính năng *Ngoài phạm vi giai đoạn 1* trong CLAUDE.md (hóa đơn VAT, thanh toán trực tuyến, chữ ký số, giao hàng bên thứ ba, email ở nhiều tổ chức, đổi email) là mức **Won't**.

## Nhóm 1 – Tài khoản & quản trị nền tảng

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Giai đoạn | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|---|
| UC-01 | Đăng ký tài khoản doanh nghiệp | Guest | account | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E (19/11/2026) |
| UC-02 | Đăng ký tài khoản nhà cung cấp | Guest | account | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026) |
| UC-03 | Đăng nhập | Tất cả (trừ Guest) | account | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo (`development/`, 19/11/2026) |
| UC-04 | Quản lý nhân viên doanh nghiệp | Doanh nghiệp | account | L | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026, đợt 4); hướng dẫn tự code chưa viết lại theo mã |
| UC-05 | Quản lý tài khoản nhân viên NCC (Quản lý / Bếp / Giao hàng) | NCC | account | S | — | 2 | — | — | — |
| UC-06 | Xác minh tài khoản nhà cung cấp | Quản trị nền tảng | account | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026) |
| UC-07 | Gửi và xử lý yêu cầu hỗ trợ | Doanh nghiệp, NCC, Quản trị | account | M | — | 2 | — | — | — |
| UC-08 | Xử lý vi phạm NCC (cảnh báo / tạm khóa / vô hiệu hóa) | Quản trị nền tảng | account | S | — | 2 | — | — | — |
| UC-09 | Quản lý danh mục hệ thống (Phường/Xã, loại bữa, mẫu hợp đồng mặc định) | Quản trị nền tảng | account | S | — | 2 | — | — | — |
| UC-10 | Dashboard tổng quan nền tảng | Quản trị nền tảng | report | S | — | 2 | — | — | — |
| UC-41 | Quản lý tài khoản cá nhân và thông báo | Tất cả (trừ Guest) | account | S | Should | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong (đợt 9, làm trước theo yêu cầu 25/11/2026, `design/ui/dot-9-tai-khoan-thong-bao.md` chờ xác nhận), có E2E, tự kiểm theo chế độ một phiên; hướng dẫn tự code chưa viết |
| UC-42 | Khóa / mở khóa doanh nghiệp | Quản trị nền tảng | account | S | Should | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong (đợt 9 lượt 9c, 26/11/2026, `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` đã xác nhận), có E2E, tự kiểm theo chế độ một phiên; hướng dẫn tự code viết lại theo mã 26/11/2026 |

## Nhóm 2 – Kết nối & bảng giá

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Giai đoạn | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|---|
| UC-11 | Quản lý hồ sơ công khai nhà cung cấp | NCC | supplier | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026) |
| UC-12 | Tìm kiếm và xem hồ sơ nhà cung cấp | Guest, Doanh nghiệp | supplier | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026, đợt 4); hướng dẫn tự code chưa viết lại theo mã |
| UC-13 | Gửi lời mời hợp tác | Doanh nghiệp | supplier | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026, đợt 4); hướng dẫn tự code chưa viết lại theo mã |
| UC-14 | Phản hồi lời mời hợp tác | NCC | supplier | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026, đợt 4); hướng dẫn tự code chưa viết lại theo mã |
| UC-15 | NCC mời doanh nghiệp kết nối (kèm bảng giá, link đăng ký) | NCC, Doanh nghiệp | supplier | M | — | 2 | — | — | — |
| UC-16 | Lập và gửi bảng giá | NCC | contract | L | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-17 | Xác nhận bảng giá | Doanh nghiệp | contract | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |

## Nhóm 3 – Hợp đồng, thanh toán & báo cáo

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Giai đoạn | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|---|
| UC-18 | Tạo và gửi hợp đồng | NCC | contract | L | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-19 | Xác nhận hợp đồng | Doanh nghiệp | contract | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-20 | Lập và xác nhận phụ lục hợp đồng (địa chỉ giao, chu kỳ thanh toán, gia hạn, thông tin pháp lý) | NCC, Doanh nghiệp | contract | M | — | 2 | — | — | — |
| UC-21 | Kết thúc hợp đồng (hết hạn / chấm dứt) | Hệ thống, NCC, Doanh nghiệp | contract | M | Should | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong (đợt 9 lượt 9b, 26/11/2026, `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` đã xác nhận), có E2E, tự kiểm theo chế độ một phiên; hướng dẫn tự code chưa viết |
| UC-22 | Đối soát bảng kê và ghi nhận thanh toán | Hệ thống, NCC, Doanh nghiệp | payment | L | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong (đợt 8, lượt 8a, 8b, 25/11/2026: phương thức thanh toán, lập nháp và gửi bảng kê, chu kỳ Ngày tự lập, phiếu thanh toán kèm VietQR, chế độ demo, xác nhận và hủy lần thu, quá hạn, sổ đối soát), có E2E, tự kiểm QA và Security theo chế độ một phiên; hướng dẫn tự code chưa viết |
| UC-23 | Báo cáo NCC: doanh thu, công nợ, thống kê món (xuất Excel) | NCC | report | M | — | 2 | — | — | — |
| UC-24 | Báo cáo doanh nghiệp: chi phí, theo phòng ban / nhân viên, công nợ (xuất Excel) | Doanh nghiệp | report | M | — | 2 | — | — | — |

## Nhóm 4 – Thiết lập thực đơn

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Giai đoạn | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|---|
| UC-25 | Quản lý ngân hàng món và nhóm món | NCC | menu | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026) |
| UC-26 | Thiết lập ca ăn | NCC | menu | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, tự kiểm QA và Security theo chế độ một phiên (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-27 | Thiết lập thực đơn phục vụ | NCC | menu | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, tự kiểm QA và Security theo chế độ một phiên (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-28 | Thiết lập gói suất mẫu và cơ cấu suất | NCC | menu | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, QA và Security đã duyệt (20/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-29 | Lập và công bố thực đơn tuần | NCC | menu | L | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, tự kiểm QA và Security theo chế độ một phiên (25/11/2026); tác vụ mở ca, lấp ô trống, báo chưa công bố, mở khi công bố muộn, nhắc 17:00 Thứ Sáu xong ở đợt 7a (25/11/2026); hướng dẫn tự code chưa viết lại theo mã |
| UC-30 | Điều chỉnh lịch phục vụ: ngày không phục vụ, ngày đặc biệt (DN đồng ý), đổi món đột xuất | NCC, Doanh nghiệp | menu | M | — | 2 | — | — | — |
| UC-31 | Hủy phục vụ đột xuất (đề xuất / xác nhận, số suất tính tiền) | Doanh nghiệp, NCC | menu | M | — | 2 | — | — | — |

## Nhóm 5 – Đặt món & giao nhận

| Mã | Tên use case | Actor chính | Module | Độ lớn | Ưu tiên (dev) | Giai đoạn | Đặc tả | Thiết kế | Code |
|---|---|---|---|---|---|---|---|---|---|
| UC-32 | Đặt món | Nhân viên | order | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, tự kiểm QA và Security theo chế độ một phiên (đợt 7b, 25/11/2026); đo hiệu năng NFR-04 đạt (26/11/2026, `PerformanceTests`); hướng dẫn tự code chưa viết |
| UC-33 | Đặt hộ nhân viên (màn hình / import Excel, tạo nhanh hồ sơ) | Doanh nghiệp (Admin) | order | M | — | 2 | — | — | — |
| UC-34 | Chốt đơn | Hệ thống | order | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: tác vụ chốt đơn xong, có test tích hợp, tự kiểm theo chế độ một phiên (đợt 7b, 25/11/2026); hướng dẫn tự code chưa viết |
| UC-35 | Xem phiếu tổng hợp sản xuất và dự trù nguyên liệu | NCC | order | S | — | 2 | — | — | — |
| UC-36 | Lập đơn bổ sung suất ăn (NCC chấp nhận / từ chối) | Doanh nghiệp, NCC | order | M | — | 2 | — | — | — |
| UC-37 | Giao hàng | NCC | order | M | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, tự kiểm QA và Security theo chế độ một phiên (đợt 7c, 25/11/2026); hướng dẫn tự code chưa viết |
| UC-38 | Xác nhận nhận hàng | Doanh nghiệp | order | S | Must | 1 | Đã chốt | Chưa làm | Bản tham khảo: backend và giao diện xong, có E2E, tự kiểm QA và Security theo chế độ một phiên (đợt 7c, 25/11/2026); bảng kê chu kỳ Ngày làm ở đợt 8; hướng dẫn tự code chưa viết |
| UC-39 | Khiếu nại đơn (doanh nghiệp đề nghị, NCC đồng ý / đề xuất lại) | Doanh nghiệp, NCC | order | M | — | 2 | — | — | — |
| UC-40 | Danh sách phát suất và nhận suất (quầy quét QR / tra cứu và tick; NCC xem để dán nhãn) | Doanh nghiệp, Nhân viên, NCC | order | M | — | 2 | — | — | — |

## Module (dùng cho package code)

| Module | Phạm vi | UC |
|---|---|---|
| `account` | Tài khoản, phân quyền, quản trị nền tảng, danh mục | UC-01 → UC-09, UC-41, UC-42 |
| `supplier` | Hồ sơ NCC, tìm kiếm, kết nối hợp tác | UC-11 → UC-15 |
| `contract` | Bảng giá, hợp đồng, phụ lục | UC-16 → UC-21 |
| `menu` | Ngân hàng món, ca, thực đơn phục vụ, cơ cấu, thực đơn tuần, lịch phục vụ | UC-25 → UC-31 |
| `order` | Đặt món, chốt đơn, đơn bổ sung, giao nhận, khiếu nại, phát suất | UC-32 → UC-40 |
| `payment` | Bảng kê, thanh toán (khoản điều chỉnh ở giai đoạn 2) | UC-22 |
| `report` | Báo cáo & dashboard | UC-10, UC-23, UC-24 |

Bảng module gồm UC của cả hai giai đoạn; cột Giai đoạn ở bảng danh sách UC cho biết UC nào thuộc giai đoạn 1.

## Luồng nghiệp vụ tổng thể

```mermaid
flowchart LR
  A[UC-01/02 Đăng ký, UC-06 Xác minh] --> B[UC-12 Tìm NCC] --> C[UC-13/14 Kết nối]
  C --> D[UC-16/17 Bảng giá] --> F[UC-18/19 Hợp đồng]
  F --> H[UC-25..29 Món, gói, ca, thực đơn tuần]
  H --> I[UC-32 Đặt món] --> J[UC-34 Chốt đơn]
  J --> K[UC-37/38 Giao nhận] --> L[UC-22 Bảng kê & thanh toán] --> M[UC-21 Kết thúc hợp đồng]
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

UC mới hoàn toàn: **UC-09** (danh mục hệ thống), **UC-20** (phụ lục hợp đồng). Ngày 10/11/2026 tách UC-03 thành **UC-03 Đăng nhập** và **UC-41 Tài khoản cá nhân và thông báo**, vì mọi UC «include» Đăng nhập (`analysis/use-case-diagram.md` mục 2.3). Ngày 13/11/2026 thêm **UC-42** *Khóa / mở khóa doanh nghiệp* (Q-61).
