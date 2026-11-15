# Sơ đồ Use Case — mô tả bằng chữ

> Báo cáo mục **3.3.1** (sơ đồ tổng quát). Từ 15/11/2026, sơ đồ dùng trong báo cáo do thành viên vẽ bằng Visual Paradigm: ảnh `analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, file `.vpp` đặt trong `design/vp/` (ADR-005, cập nhật 15/11/2026). Chênh lệch giữa sơ đồ này và 26 UC giai đoạn 1: mục 6.
> Bản sinh bằng script (`gen_uc_overview.py`, `UC-00-tong-quat.svg/.png`) và các mục 2 đến 5 dưới đây giữ làm bản tham khảo có mã UC, ngừng cập nhật.
> Nguồn nội dung: `analysis/use-cases.md` (26 UC giai đoạn 1 theo ADR-006 và Q-61), `analysis/actors.md`. Đã rà theo `analysis/references/Common-mistakes-draw-UseCase-diagrams.md`.
> Style theo mẫu của nhóm: `analysis/references/mau-usecase.svg` (+ `mau-sodo-usecase.png`), vẽ bằng Visual Paradigm.
> Soạn: 2026-11-10. Khi danh sách UC, actor hoặc quan hệ thay đổi thì **sửa mục 2.3 và mục 3 của file này**, rồi chạy lại script.

## 1. Sơ đồ

| Sơ đồ | Nguồn | Ảnh | Báo cáo |
|---|---|---|---|
| **Tổng quát (báo cáo)**: vẽ bằng Visual Paradigm, gồm 26 UC giai đoạn 1 và một số chức năng giai đoạn sau để trình bày với giảng viên | Visual Paradigm, file `.vpp` trong `design/vp/` (chờ thêm) | `UC-00-tong-quat-vp.png` | 3.3.1, chèn bằng `python3 analysis/report/tools/insert_uc_diagram.py "analysis/report/DacTaHeThong - Nhom 14.docx"` |
| **Tổng quát giai đoạn 1 (tham khảo, ngừng cập nhật)**: 7 actor, 4 generalization, 26 UC, 31 association, 21 «include», 1 «extend»; khổ A4 ngang | `gen_uc_overview.py` (đọc mục 2.3 và mục 3 của file này) | `UC-00-tong-quat.svg` / `.png` | Không dùng |

**Style** (lấy từ `mau-usecase.svg`):
- Chữ Helvetica 12px, màu đen.
- Use case là hình ovan nền trắng, viền đen 1px.
- Actor là hình người que, đầu tô `#7acff5`, nhãn đặt dưới chân; actor trừu tượng có nhãn in nghiêng.
- Boundary là hình chữ nhật trắng, tiêu đề in đậm ở giữa phía trên.

**Ký hiệu quan hệ** (chuẩn Visual Paradigm, giống mẫu):

| Quan hệ | Nối | Ký hiệu | Chiều mũi tên |
|---|---|---|---|
| Association | Actor – Use Case | Đường liền, không mũi tên | — |
| Generalization | Actor – Actor | Đường liền, **tam giác rỗng** | Từ con → cha (tam giác ở cha) |
| «include» | Use Case – Use Case | Nét đứt, **mũi tên mở**, nhãn `«include»` | Từ **base** → **included** (base bắt buộc thực hiện included) |
| «extend» | Use Case – Use Case | Nét đứt, **mũi tên mở**, nhãn `«extend»` | Từ **extending** → **base** (chèn có điều kiện vào base) |

Quy ước:
- System (boundary): **Hệ thống quản lý suất ăn doanh nghiệp**.
- Nhãn mỗi Use Case = mã + tên ngắn ở mục 3 (cột **Tên trên sơ đồ**), vd *UC-38 Xác nhận nhận hàng*, để truy vết.

Sinh lại sau khi sửa (cần `rsvg-convert`, cài bằng `brew install librsvg`):

```bash
python3 analysis/use-case-diagrams/gen_uc_overview.py
```

Script kiểm tra số lượng UC, association, include, extend và việc mỗi UC đều có vị trí trong `ROWS`. Thêm UC mới thì phải thêm một dòng vào `ROWS`, nếu không script sẽ báo lỗi.

## 2. Actor và quan hệ

### 2.1 Danh sách actor

| Actor (tên trên sơ đồ) | Vai trò code | Loại | Vị trí |
|---|---|---|---|
| Khách | `GUEST` | Người | Trái, trên |
| Admin doanh nghiệp | `COMPANY_ADMIN` | Người | Trái |
| Nhân viên doanh nghiệp | `EMPLOYEE` | Người | Trái, dưới |
| NCC | `SUPPLIER_ADMIN` | Người (một tài khoản Admin NCC, ADR-006) | Phải, trên |
| Bộ hẹn giờ | — | Hệ thống ngoài, stereotype «system» | Phải |
| Quản trị nền tảng | `PLATFORM_ADMIN` | Người | Phải, dưới |
| *Người dùng* | — | **Abstract** (tên in nghiêng) | Dưới, giữa |

Ghi chú:
- **Bộ hẹn giờ** thay cho "Hệ thống (tự động)" trong `actors.md`. Actor phải nằm ngoài boundary; chính hệ thống không thể là actor của nó. Đây là cách UML thường dùng cho tác vụ chạy theo giờ (chốt đơn 09:00, tạo bảng kê 00:00, chuyển trạng thái hợp đồng).
- Giai đoạn 1 không có Trưởng bộ phận, nhân viên NCC phân quyền (Bếp, Giao hàng) hay nhân viên quầy phát suất (ADR-006); các vai trò này sẽ thêm vào sơ đồ ở giai đoạn 2.
- Không vẽ dịch vụ email làm actor: thông báo (Q-43) là chi tiết xử lý, không phải mục tiêu của người dùng.

### 2.2 Generalization giữa các actor (4 quan hệ)

| Con | Cha | Vì sao |
|---|---|---|
| Nhân viên doanh nghiệp | *Người dùng* | Có tài khoản và đăng nhập được, nên làm được mọi việc của *Người dùng* (UC-03 Đăng nhập, UC-41 Tài khoản cá nhân) |
| NCC | *Người dùng* | Như trên |
| Quản trị nền tảng | *Người dùng* | Như trên |
| Admin doanh nghiệp | Nhân viên doanh nghiệp | Admin cũng là nhân viên, đặt món được (Q-33), nên không cần nối lại UC-32 |

**Đã xét nhưng không thêm**:

| Quan hệ | Vì sao không |
|---|---|
| Khách → *Người dùng*, hoặc *Người dùng* → Khách | Khách chưa đăng nhập, nên không làm được UC của *Người dùng*. Ngược lại, người đã đăng nhập không cần đăng ký lại (UC-01, UC-02); riêng UC-12 thì Admin doanh nghiệp đã được nối trực tiếp |
| Bộ hẹn giờ → bất kỳ actor nào | Bộ hẹn giờ là hệ thống ngoài, không có quyền của người dùng |
| Admin doanh nghiệp → NCC (hoặc ngược lại) | Hai bên thuộc hai tenant khác nhau (ADR-001), không kế thừa quyền của nhau |

Nhờ generalization, mỗi Use Case chỉ nối với actor **thấp nhất** trong cây được làm việc đó. Ví dụ UC-32 chỉ nối với Nhân viên doanh nghiệp; Admin doanh nghiệp tự có quyền này.

### 2.3 Quan hệ giữa các use case

**«include» Đăng nhập** (UC-03): mọi UC do người dùng đã đăng nhập thực hiện đều **bắt buộc** chạy UC-03 trước. Đây đúng là nghĩa của «include»: base UC luôn chứa và thực hiện included UC (`Common-mistakes-draw-UseCase-diagrams.md` mục 4). Mũi tên đi từ base sang UC-03.

Không «include» Đăng nhập: UC-01, UC-02, UC-03, UC-12, UC-34

| UC không include | Vì sao |
|---|---|
| UC-01, UC-02 | Khách đăng ký tài khoản khi chưa có tài khoản để đăng nhập |
| UC-03 | Chính là Đăng nhập |
| UC-12 | Khách tìm kiếm và xem hồ sơ NCC được mà không cần đăng nhập (Q-01). Nếu include thì lượt chạy của Khách sẽ sai |
| UC-34 | Chỉ Bộ hẹn giờ kích hoạt (09:00 chốt đơn), không có người đăng nhập |

UC-21 và UC-22 **có** include: phần người dùng thao tác (chấm dứt hợp đồng, ghi nhận thanh toán) bắt buộc đăng nhập. Đặc tả hai UC này ghi rõ nhánh do Bộ hẹn giờ kích hoạt (hết hạn hợp đồng, tạo bảng kê) không đi qua đăng nhập.

**«extend»**:

| Extending | Quan hệ | Base | Điểm mở rộng / điều kiện | Vì sao |
|---|---|---|---|---|
| UC-13 | extend | UC-12 | Trang hồ sơ NCC: Admin doanh nghiệp bấm "Gửi lời mời hợp tác" | Lời mời chỉ gửi được khi đang xem hồ sơ một NCC (GĐ3). Đây là bước tùy chọn: xem hồ sơ xong có thể không mời |

Giai đoạn 2 sẽ thêm hai «extend» đã thiết kế: UC-30 Điều chỉnh lịch phục vụ → UC-29 (trên lưới thực đơn tuần), và UC-07 Yêu cầu hỗ trợ → UC-39 Khiếu nại đơn (khi hai bên không thống nhất). Hai quan hệ này không vẽ ở sơ đồ giai đoạn 1.

**Đã xét nhưng không thêm**:

| Quan hệ ứng viên | Vì sao không |
|---|---|
| UC-16 include UC-28 | UC-16 chỉ **dùng dữ liệu** gói mẫu do UC-28 tạo, không thực hiện UC-28 mỗi lần lập bảng giá |
| UC-17 / UC-19 / UC-38 include hoặc extend UC-16 / UC-18 / UC-37 | Đây là **trình tự thời gian** giữa các actor khác nhau (NCC gửi → DN xác nhận), thể hiện ở Activity, không phải include/extend (lỗi "nhầm include là bước tiếp theo") |
| Include "Gửi thông báo", "Xuất PDF", "Gửi email" | Là xử lý bên trong hệ thống (Q-43), không phải mục tiêu của actor nên không thành UC (lỗi "mô tả cách xử lý nội bộ") |

## 3. Use Case theo nhóm (giai đoạn 1)

Cột **Actor (association)** chỉ liệt kê actor được nối trực tiếp. Association là đường thẳng, không mũi tên. Chỉ các UC giai đoạn 1 (ADR-006) nằm trong bảng; script đọc các bảng này để vẽ.

### Nhóm 1 — Tài khoản & quản trị nền tảng

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-01 | Đăng ký tài khoản doanh nghiệp | Khách |
| UC-02 | Đăng ký tài khoản nhà cung cấp | Khách |
| UC-03 | Đăng nhập | Người dùng |
| UC-04 | Quản lý nhân viên doanh nghiệp | Admin doanh nghiệp |
| UC-06 | Xác minh tài khoản nhà cung cấp | Quản trị nền tảng |
| UC-41 | Quản lý tài khoản cá nhân và thông báo | Người dùng |
| UC-42 | Khóa / mở khóa doanh nghiệp | Quản trị nền tảng |

### Nhóm 2 — Kết nối & bảng giá

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-11 | Quản lý hồ sơ công khai nhà cung cấp | NCC |
| UC-12 | Tìm kiếm và xem hồ sơ nhà cung cấp | Khách, Admin doanh nghiệp |
| UC-13 | Gửi lời mời hợp tác | Admin doanh nghiệp |
| UC-14 | Phản hồi lời mời hợp tác | NCC |
| UC-16 | Lập và gửi bảng giá | NCC |
| UC-17 | Xác nhận bảng giá | Admin doanh nghiệp |

### Nhóm 3 — Hợp đồng & thanh toán

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-18 | Tạo và gửi hợp đồng | NCC |
| UC-19 | Xác nhận hợp đồng | Admin doanh nghiệp |
| UC-21 | Kết thúc hợp đồng (hết hạn / chấm dứt) | NCC, Admin doanh nghiệp, Bộ hẹn giờ |
| UC-22 | Đối soát bảng kê và ghi nhận thanh toán | NCC, Admin doanh nghiệp, Bộ hẹn giờ |

### Nhóm 4 — Thiết lập thực đơn

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-25 | Quản lý ngân hàng món và nhóm món | NCC |
| UC-26 | Thiết lập ca ăn | NCC |
| UC-27 | Thiết lập thực đơn phục vụ | NCC |
| UC-28 | Thiết lập gói suất mẫu và cơ cấu suất | NCC |
| UC-29 | Lập và công bố thực đơn tuần | NCC |

### Nhóm 5 — Đặt món & giao nhận

| ID | Tên trên sơ đồ | Actor (association) |
|---|---|---|
| UC-32 | Đặt món | Nhân viên doanh nghiệp |
| UC-34 | Chốt đơn | Bộ hẹn giờ |
| UC-37 | Giao hàng | NCC |
| UC-38 | Xác nhận nhận hàng | Admin doanh nghiệp |

**UC giai đoạn 2** (không vẽ): UC-05 Quản lý tài khoản nhân viên NCC; UC-07 Gửi và xử lý yêu cầu hỗ trợ; UC-08 Xử lý vi phạm NCC; UC-09 Quản lý danh mục hệ thống; UC-10 Xem dashboard nền tảng; UC-15 Mời doanh nghiệp kết nối; UC-20 Lập và xác nhận phụ lục hợp đồng; UC-23 Xem báo cáo NCC; UC-24 Xem báo cáo doanh nghiệp; UC-30 Điều chỉnh lịch phục vụ; UC-31 Hủy phục vụ đột xuất; UC-33 Đặt hộ nhân viên; UC-35 Xem phiếu tổng hợp sản xuất; UC-36 Lập đơn bổ sung suất ăn; UC-39 Khiếu nại đơn; UC-40 Phát & nhận suất ăn.

**Kiểm tra số lượng**: 26 Use Case · 7 Actor · 4 Generalization · 31 Association · 21 «include» · 1 «extend».

## 4. Bố cục

Sơ đồ tổng quát `UC-00`, khổ 2140 × 1514 (tỉ lệ A4 ngang 1,414), lưới 90 px mỗi hàng (giảm từ 96 px khi thêm UC-42 để giữ khổ A4):

- **Trái**: Khách, Admin doanh nghiệp, Nhân viên doanh nghiệp (trên xuống). Kế thừa Admin doanh nghiệp → Nhân viên doanh nghiệp vẽ dọc.
- **Phải**: NCC, Bộ hẹn giờ, Quản trị nền tảng (trên xuống).
- **Dưới, giữa**: actor trừu tượng *Người dùng*, nối association lên UC-03 và UC-41, và nhận 3 generalization: bên trái từ Nhân viên doanh nghiệp; bên phải từ NCC và Quản trị nền tảng, gộp chung một trục và một mũi tên (*shared target style* của UML).
- **3 cột UC**:
  - Cột A chứa UC chỉ nối phía trái, cột C chứa UC chỉ nối phía phải; cả hai đặt ở hàng nguyên.
  - Cột B chứa UC nối cả hai phía (UC-21, UC-22), đặt ở **nửa hàng**, nên dây nằm ngang đi qua khe giữa các ovan của cột A và cột C.
  - Trong từng cột, UC xếp theo thứ tự actor từ trên xuống để dây ít chéo nhau. UC-13 đặt ngay dưới UC-12 vì UC-13 «extend» UC-12.
- **«include» Đăng nhập**: hai trục nét đứt dọc trong khe cột A–B và B–C; mỗi UC có một nhánh ngắn vào trục gần nhất, kèm nhãn `«include»`; hai trục gộp ở đường ngang ngay trên UC-03 rồi vào UC-03 bằng **một mũi tên mở chung**.
- **Dây association**: từ tay actor đi chéo tới điểm gãy ngay ngoài boundary, rồi đi ngang vào mép ovan, giống mẫu. Nếu hai actor cùng phía nối vào một UC (UC-21, UC-22) thì hai dây lệch nhau 6px.
- Nhãn actor có nền trắng, nên dây đi phía sau chữ.

## 5. Các lỗi đã tránh (đối chiếu tài liệu tham khảo)

| Lỗi thường gặp | Cách xử lý trong sơ đồ này |
|---|---|
| Tên UC là danh từ | Mọi tên ở mục 3 bắt đầu bằng động từ (Đăng ký, Quản lý, Xác nhận…) |
| Hệ thống là actor | Thay bằng actor ngoài **Bộ hẹn giờ** |
| Chức danh thay cho vai trò | Actor là vai trò hệ thống (`COMPANY_ADMIN`…), không phải chức danh (HR, kế toán) |
| Người không thao tác phần mềm làm actor | Giai đoạn 1 mọi nhân viên đều có tài khoản; bếp và tài xế của NCC dùng tài khoản NCC, không vẽ thành actor riêng |
| UC là nút bấm / CRUD nhỏ | Các thao tác như Xuất giao, Đã giao, Đánh dấu hoàn thành gộp trong UC-37; thêm/sửa/xóa món gộp trong UC-25 |
| Vẽ ngược chiều «include» | Mọi mũi tên «include» đi từ base sang **UC-03 Đăng nhập** (base bắt buộc thực hiện Đăng nhập) |
| Vẽ ngược chiều «extend» | Mũi tên «extend» đi từ UC mở rộng sang base: UC-13 → UC-12 |
| Nhầm «include» là "bước tiếp theo" | Các quan hệ trước–sau (gửi bảng giá → xác nhận, giao hàng → nhận hàng…) **không** vẽ include/extend; xem mục 2.3 "Đã xét nhưng không thêm" |
| Include/extend để chẻ nhỏ chức năng | UC-03 tách khỏi UC-41 vì chỉ phần Đăng nhập mới bắt buộc với mọi UC; UC-41 và UC-13 (extend) đều có giá trị độc lập với actor |
| Association giữa hai UC | Không có; association chỉ nối actor–UC, quan hệ UC–UC luôn có nhãn «include» / «extend» |
| Thiếu boundary | Có boundary đặt tên rõ ràng |
| Dồn mọi thứ vào một bản vẽ | Sơ đồ tổng quát chỉ thể hiện **mục tiêu** (26 UC giai đoạn 1); các bước con (hủy, đổi, chấp nhận / từ chối…) nằm trong đặc tả từng UC chứ không tách thành UC trên sơ đồ |
| Bố cục rối, chéo dây | 3 cột UC (trái / dùng chung / phải), cột giữa lệch nửa hàng; «include» gom về 2 trục và một mũi tên chung; UC xếp theo thứ tự actor; nhãn actor có nền trắng |

## 6. Chênh lệch giữa sơ đồ Visual Paradigm và 26 UC giai đoạn 1

Ghi ngày 15/11/2026 khi đưa `UC-00-tong-quat-vp.png` vào báo cáo (cập nhật cùng ngày theo bản người dùng sửa chính tả: "Quản lý món và định lượng", "Thiết lập thực đơn phục vụ"), để nhóm theo dõi và quyết định có sửa sơ đồ hay không. Các chức năng giai đoạn sau được vẽ có chủ ý để trình bày sơ bộ với giảng viên; giảng viên đã đồng ý chuyển chúng sang giai đoạn sau. Báo cáo mục 3.3.1 có một câu dẫn nêu điều này.

| Loại | Trên sơ đồ VP | Đối chiếu với đặc tả |
|---|---|---|
| Chức năng giai đoạn sau | Mời doanh nghiệp kết nối; Xem báo cáo NCC; Xem Dashboard nền tảng; Vô hiệu hóa TK; phần "định lượng" của Quản lý món và định lượng | UC-15, UC-24, UC-10, UC-08 và danh mục nguyên liệu, định lượng (Q-42) thuộc giai đoạn 2 (ADR-006) |
| UC giai đoạn 1 chưa có trên sơ đồ | Không có | UC-37 Giao hàng, UC-38 Xác nhận nhận hàng, UC-42 Khóa / mở khóa doanh nghiệp |
| Thao tác con vẽ thành use case | Chấp nhận, Từ chối («extend» Phản hồi lời mời hợp tác); Hủy đơn đặt món («extend» Đặt món); Thanh toán công nợ («extend» Đối soát bảng kê); Xem thực đơn | Trong đặc tả là các luồng của UC-14, UC-32, UC-22; xem thực đơn là bước của UC-32. `Common-mistakes-draw-UseCase-diagrams.md` khuyên không lấy nút bấm làm use case |
| Tên use case khác đặc tả | Đăng ký TK DN, Đăng ký TK NCC, Tìm kiếm & Xem hồ sơ NCC, Quản lý hồ sơ công khai, Quản lý món và định lượng, Tạo & gửi hợp đồng, Đối soát bảng kê, Chốt đơn tự động, Xác minh TK NCC, Quản lý tài khoản cá nhân | Tên trong `use-cases.md`; WR-04 (không dùng `&`), WR-53 (tên use case không viết tắt) |
| Tác nhân và boundary | Admin DN, Nhân Viên, Admin Nền Tảng, «system» Bộ hẹn giờ - Cronjob; boundary "Nền tảng đặt suất ăn Doanh Nghiệp" | Admin doanh nghiệp, Nhân viên doanh nghiệp, Quản trị nền tảng, Bộ hẹn giờ; boundary "Hệ thống quản lý suất ăn doanh nghiệp" |
| Quan hệ khác | Bộ hẹn giờ không nối Đối soát bảng kê; nhãn `<<Include>>`, `<<Extend>>` | UC-22 có Bộ hẹn giờ (lập bảng kê); ký hiệu chuẩn «include», «extend» |
| Ảnh | Dấu "Made with Visual Paradigm For non-commercial use" che một phần góc phải trên; 1656 x 895 điểm ảnh | Người dùng chọn giữ nguyên ảnh (15/11/2026) |
