# Sơ đồ Use Case tổng quát — mô tả để vẽ trong Visual Paradigm

> Báo cáo mục **3.3.1**. Vẽ trong `design/vp/common.vpp` (báo nhóm trước khi sửa file này, ADR-002), export PNG cùng tên: `analysis/use-case-diagram.png`.
> Nguồn: `analysis/use-cases.md` (40 UC), `analysis/actors.md`. Đã rà theo `analysis/references/Common-mistakes-draw-UseCase-diagrams.md`.
> Soạn: 2026-11-10. Khi danh sách UC hoặc actor thay đổi thì sửa file này trước, rồi mới sửa sơ đồ.

## 1. Thiết lập trong VP

| Thuộc tính | Giá trị |
|---|---|
| Loại sơ đồ | Use Case Diagram |
| Tên sơ đồ | `UC00 - So do Use Case tong quat` |
| System (boundary) | **Hệ thống quản lý suất ăn doanh nghiệp** |
| Package bên trong boundary | 5 package theo 5 nhóm UC (mục 3) |
| Phần tử dùng | Actor, Use Case, System, Package, Association, Generalization |
| Không dùng | «include», «extend» (lý do ở mục 5) |

Mỗi Use Case ghi tên ngắn ở mục 3 (cột **Tên trên sơ đồ**), và điền mã `UC-xx` vào trường *ID* của Use Case trong VP để grep và truy vết.

## 2. Actor

### 2.1 Danh sách

| Actor (tên trên sơ đồ) | Vai trò code | Loại | Vị trí đề xuất |
|---|---|---|---|
| Người dùng | — | **Abstract** (tên in nghiêng) | Trái, trên cùng |
| Khách | `GUEST` | Người | Trái, trên |
| Nhân viên doanh nghiệp | `EMPLOYEE` | Người | Trái |
| Trưởng bộ phận | `COMPANY_DEPT_LEAD` | Người | Trái |
| Admin doanh nghiệp | `COMPANY_ADMIN` | Người | Trái, giữa |
| NCC – Bếp | `SUPPLIER_KITCHEN` | Người | Phải |
| NCC – Giao hàng | `SUPPLIER_DELIVERY` | Người | Phải |
| NCC – Quản lý | `SUPPLIER_MANAGER` | Người | Phải, giữa |
| Quản trị nền tảng | `PLATFORM_ADMIN` | Người | Phải, trên |
| Bộ hẹn giờ | — | Hệ thống ngoài, stereotype «system» | Dưới, giữa |

Ghi chú:

- **Bộ hẹn giờ** thay cho "Hệ thống (tự động)" trong `actors.md`. Actor phải nằm ngoài boundary; chính hệ thống không thể là actor của nó. Đây là cách UML thường dùng cho tác vụ chạy theo giờ (chốt đơn 09:00, tạo bảng kê 00:00, chuyển trạng thái hợp đồng).
- Không vẽ "Nhân viên nhà ăn (quầy phát)" làm actor riêng cho tới khi chốt **Q-57** (`scenario.md` mục 5). Tạm thời quầy phát thuộc UC-40, actor Nhân viên doanh nghiệp / Admin doanh nghiệp.
- Không vẽ dịch vụ email làm actor: thông báo (Q-43) là chi tiết xử lý, không phải mục tiêu của người dùng.

### 2.2 Generalization (mũi tên tam giác rỗng, từ con → cha)

| Con | Cha | Ý nghĩa |
|---|---|---|
| Nhân viên doanh nghiệp | Người dùng | |
| NCC – Bếp | Người dùng | |
| NCC – Giao hàng | Người dùng | |
| Quản trị nền tảng | Người dùng | |
| Trưởng bộ phận | Nhân viên doanh nghiệp | Trưởng bộ phận vẫn tự đặt món (Q-50) |
| Admin doanh nghiệp | Trưởng bộ phận | Admin làm được mọi việc của Trưởng bộ phận, cho mọi phòng ban, và cũng là nhân viên (Q-33) |
| NCC – Quản lý | NCC – Bếp | Quản lý có toàn quyền phía NCC (Q-33) |
| NCC – Quản lý | NCC – Giao hàng | (đa kế thừa, VP cho phép) |

Nhờ generalization, mỗi Use Case chỉ cần nối với actor **thấp nhất** trong cây được làm việc đó. Ví dụ UC-37 chỉ nối với NCC – Giao hàng; NCC – Quản lý tự có quyền này.

## 3. Use Case theo package

Cột **Actor (association)** chỉ liệt kê actor được nối trực tiếp. Association là đường thẳng, không mũi tên.

### Package 1 — Tài khoản & quản trị nền tảng

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-01 | Đăng ký tài khoản doanh nghiệp | Khách |
| UC-02 | Đăng ký tài khoản nhà cung cấp | Khách |
| UC-03 | Đăng nhập & quản lý tài khoản cá nhân | Người dùng |
| UC-04 | Quản lý nhân viên doanh nghiệp | Admin doanh nghiệp |
| UC-05 | Quản lý tài khoản nhân viên NCC | NCC – Quản lý |
| UC-06 | Xác minh tài khoản NCC | Quản trị nền tảng |
| UC-07 | Gửi & xử lý yêu cầu hỗ trợ | Admin doanh nghiệp, NCC – Quản lý, Quản trị nền tảng |
| UC-08 | Xử lý vi phạm NCC | Quản trị nền tảng |
| UC-09 | Quản lý danh mục hệ thống | Quản trị nền tảng |
| UC-10 | Xem dashboard nền tảng | Quản trị nền tảng |

### Package 2 — Kết nối & bảng giá

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-11 | Quản lý hồ sơ công khai NCC | NCC – Quản lý |
| UC-12 | Tìm kiếm & xem hồ sơ NCC | Khách, Admin doanh nghiệp |
| UC-13 | Gửi lời mời hợp tác | Admin doanh nghiệp |
| UC-14 | Phản hồi lời mời hợp tác | NCC – Quản lý |
| UC-15 | Mời doanh nghiệp kết nối | NCC – Quản lý, Admin doanh nghiệp |
| UC-16 | Lập & gửi bảng giá | NCC – Quản lý |
| UC-17 | Xác nhận bảng giá | Admin doanh nghiệp |

### Package 3 — Hợp đồng, thanh toán & báo cáo

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-18 | Tạo & gửi hợp đồng | NCC – Quản lý |
| UC-19 | Xác nhận hợp đồng | Admin doanh nghiệp |
| UC-20 | Lập & xác nhận phụ lục hợp đồng | NCC – Quản lý, Admin doanh nghiệp |
| UC-21 | Kết thúc hợp đồng (hết hạn / chấm dứt) | NCC – Quản lý, Admin doanh nghiệp, Bộ hẹn giờ |
| UC-22 | Đối soát bảng kê & ghi nhận thanh toán | NCC – Quản lý, Admin doanh nghiệp, Bộ hẹn giờ |
| UC-23 | Xem báo cáo NCC | NCC – Quản lý |
| UC-24 | Xem báo cáo doanh nghiệp | Admin doanh nghiệp |

### Package 4 — Thiết lập thực đơn

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-25 | Quản lý ngân hàng món & định lượng | NCC – Bếp |
| UC-26 | Thiết lập ca ăn | NCC – Bếp |
| UC-27 | Thiết lập thực đơn phục vụ | NCC – Bếp |
| UC-28 | Thiết lập gói suất mẫu & cơ cấu suất | NCC – Bếp (Quản lý kế thừa; Quản lý là người chịu trách nhiệm, Bếp soạn giúp) |
| UC-29 | Lập & công bố thực đơn tuần | NCC – Bếp |
| UC-30 | Điều chỉnh lịch phục vụ | NCC – Bếp, Admin doanh nghiệp |
| UC-31 | Hủy phục vụ đột xuất | NCC – Quản lý, Admin doanh nghiệp |

### Package 5 — Đặt món & giao nhận

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-32 | Đặt món | Nhân viên doanh nghiệp |
| UC-33 | Đặt hộ nhân viên | Trưởng bộ phận |
| UC-34 | Chốt đơn | Bộ hẹn giờ |
| UC-35 | Xem phiếu tổng hợp sản xuất | NCC – Bếp |
| UC-36 | Lập đơn bổ sung suất ăn | Admin doanh nghiệp, NCC – Bếp |
| UC-37 | Giao hàng | NCC – Giao hàng |
| UC-38 | Xác nhận nhận hàng | Admin doanh nghiệp |
| UC-39 | Khiếu nại đơn | Admin doanh nghiệp, NCC – Quản lý |
| UC-40 | Phát & nhận suất ăn | Nhân viên doanh nghiệp, NCC – Bếp |

Ghi chú về UC-40: Nhân viên xuất trình mã QR; Trưởng bộ phận và Admin (kế thừa) xem danh sách phát suất theo phạm vi của mình; NCC – Bếp xem danh sách để dán nhãn. Phân quyền chi tiết ghi trong đặc tả UC-40, không thể hiện trên sơ đồ tổng quát.

**Kiểm tra số lượng**: 40 Use Case · 10 Actor · 8 Generalization · 54 Association.

## 4. Bố cục

```
                 Khách                        Quản trị nền tảng
  Người dùng   ┌──────── Hệ thống quản lý suất ăn doanh nghiệp ────────┐
               │  [P1 Tài khoản & quản trị]   (giữa trên)              │
  Nhân viên DN │  [P2 Kết nối & bảng giá]     [P3 Hợp đồng, TT, BC]    │  NCC – Quản lý
  Trưởng BP    │  [P5 Đặt món & giao nhận]    [P4 Thiết lập thực đơn]  │  NCC – Bếp
  Admin DN     │                                                       │  NCC – Giao hàng
               └───────────────────────────────────────────────────────┘
                                   Bộ hẹn giờ
```

- Actor phía **doanh nghiệp** bên trái, phía **NCC** bên phải, Khách và Quản trị ở trên, Bộ hẹn giờ ở dưới (gần UC-21, UC-22, UC-34).
- Đặt UC có nhiều đường nối (UC-07, UC-22, UC-31, UC-39) ở **mép giữa** package, gần cả hai cột actor, để tránh dây chéo.
- Cây generalization của mỗi bên vẽ dọc, cha ở trên: *Người dùng* → Nhân viên DN → Trưởng BP → Admin DN; NCC – Bếp và NCC – Giao hàng → NCC – Quản lý.
- Nếu một trang A4 ngang quá chật: giữ sơ đồ tổng quát chỉ với package (không bung UC), và vẽ thêm 5 sơ đồ con `UC0x - Nhom x` theo mục 3. Báo cáo mục 3.3.2 trình bày UC theo actor nên có thể dùng các sơ đồ con này.

## 5. Các lỗi đã tránh (đối chiếu tài liệu tham khảo)

| Lỗi thường gặp | Cách xử lý trong sơ đồ này |
|---|---|
| Tên UC là danh từ | Mọi tên ở mục 3 bắt đầu bằng động từ (Đăng ký, Quản lý, Xác nhận…) |
| Hệ thống là actor | Thay bằng actor ngoài **Bộ hẹn giờ** |
| Chức danh thay cho vai trò | Actor là vai trò hệ thống (`COMPANY_ADMIN`…), không phải chức danh (HR, kế toán) |
| Người không thao tác phần mềm làm actor | Nhân viên không có tài khoản (công nhân được đặt hộ) không phải actor; họ chỉ là dữ liệu trong UC-33, UC-40 |
| UC là nút bấm / CRUD nhỏ | Các thao tác như Xuất giao, Đã giao, Đánh dấu hoàn thành gộp trong UC-37; thêm/sửa/xóa món gộp trong UC-25 |
| Dùng «include»/«extend» như "bước tiếp theo" | Không dùng ở sơ đồ tổng quát. Quan hệ trước–sau giữa các UC (đăng ký → kết nối → bảng giá → hợp đồng…) là **trình tự**, thể hiện ở Activity Diagram, không phải include/extend. Sơ đồ chi tiết từng UC có thể thêm nếu đặc tả thật sự có phần dùng chung |
| Association giữa hai UC | Không có; association chỉ nối actor–UC |
| Thiếu boundary | Có boundary đặt tên rõ ràng |
