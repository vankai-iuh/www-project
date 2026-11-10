# Kịch bản nghiệp vụ hệ thống

> Bản hoàn chỉnh, dùng cho báo cáo mục **3.1 Khảo sát nghiệp vụ** và làm đầu vào cho đặc tả UC.
> Nguồn: `analysis/research/System specification scenario.md` (bản research gốc của nhóm) và quy trình thực đơn tham khảo của CaterSoft.
> Đã chốt Q-01 → Q-56 (xem mục 5); còn mở: Q-57. Kịch bản sẵn sàng làm đầu vào cho đặc tả UC.

## 1. Bối cảnh

Doanh nghiệp (nhà máy, văn phòng) cần cung cấp bữa ăn hằng ngày cho nhân viên, nhưng hiện tại gặp các vấn đề sau:

- Tìm nhà cung cấp suất ăn (NCC) qua quen biết hoặc trang vàng, khó so sánh năng lực và giá.
- Báo giá, hợp đồng và thực đơn trao đổi qua Zalo/email, dễ sai lệch giá so với giá đã thương lượng.
- HR phải gom số suất bằng tay (Excel, nhóm chat), dễ sai số lượng và không biết ai ăn chay hay ăn mặn.
- Đối soát số suất đã giao và số tiền phải trả mất thời gian, dễ tranh chấp.

Nền tảng **Multi-tenant SaaS** (ADR-001) gom toàn bộ chuỗi việc lên một hệ thống: tìm NCC → mời hợp tác → xác nhận bảng giá → hợp đồng → thực đơn tuần → nhân viên tự đặt món → chốt đơn → giao nhận → thanh toán.

## 2. Các bên và dữ liệu mẫu

Dữ liệu mẫu bên dưới được dùng xuyên suốt kịch bản (tên đơn vị là hư cấu).

| Vai trò | Dữ liệu mẫu |
|---|---|
| Doanh nghiệp A | Công ty TNHH May mặc An Phát, KCN Tân Thuận, Phường Tân Thuận, TP.HCM, khoảng 300 nhân viên. Admin/HR: chị Lan (Trưởng phòng HCNS). |
| Nhân viên của A | Anh Minh (mã NV `AP0123`, ăn mặn), chị Hoa (`AP0456`, ăn chay). |
| NCC F | Công ty Suất ăn Phúc Lộc, có bếp trung tâm **B01** tại Phường Tân Mỹ, TP.HCM, năng lực 500–1.500 suất/ngày. Quản lý: anh Tâm. Tài xế giao hàng là nhân viên của F. |
| Quản trị nền tảng | Đội vận hành và hỗ trợ của nền tảng. |
| Khách (Guest) | Người chưa đăng nhập: xem trang giới thiệu, tìm kiếm NCC, đăng ký tài khoản. |

## 3. Tổng quan các giai đoạn

| GĐ | Giai đoạn | Actor chính | UC |
|---|---|---|---|
| 1 | Tham gia nền tảng, tài khoản nhân viên NCC, danh mục hệ thống | Guest, NCC, Quản trị | UC-01, UC-02, UC-03, UC-05, UC-06, UC-09 |
| 2 | NCC chuẩn bị dữ liệu: hồ sơ, ngân hàng món, gói suất mẫu & cơ cấu suất | NCC | UC-11, UC-25, UC-28, UC-16 |
| 3 | Tìm kiếm & kết nối hợp tác (hai chiều) | Doanh nghiệp, NCC | UC-12, UC-13, UC-14, UC-15 |
| 4 | Báo giá & xác nhận bảng giá | NCC, Doanh nghiệp | UC-16, UC-17 |
| 5 | Lập & xác nhận hợp đồng, phụ lục | NCC, Doanh nghiệp | UC-18, UC-19, UC-20 |
| 6 | Tạo tài khoản nhân viên, phân quyền Admin / Trưởng bộ phận | Doanh nghiệp | UC-04 |
| 7 | Thiết lập khung thực đơn: ca, thực đơn phục vụ (gắn gói), món mặc định | NCC | UC-26, UC-27 |
| 8 | Lập, chép & công bố thực đơn tuần; điều chỉnh lịch phục vụ | NCC, Doanh nghiệp | UC-29, UC-30 |
| 9 | Nhân viên đặt món, đặt hộ | Nhân viên, Doanh nghiệp | UC-32, UC-33 |
| 10 | Chốt đơn, phiếu tổng hợp, đơn bổ sung, hủy đột xuất | Hệ thống, Doanh nghiệp, NCC | UC-34, UC-35, UC-36, UC-31 |
| 11 | Giao nhận, khiếu nại đơn, phát suất tại nhà ăn | NCC, Doanh nghiệp, Nhân viên | UC-37, UC-38, UC-39, UC-40 |
| 12 | Đối soát & thanh toán theo kỳ (Ngày/Tuần/Tháng/Quý) | Doanh nghiệp, NCC | UC-22 |
| 13 | Hỗ trợ & xử lý vi phạm | Doanh nghiệp, NCC, Quản trị | UC-07, UC-08 |
| 14 | Hết hạn, gia hạn, chấm dứt hợp đồng | Hệ thống, NCC, Doanh nghiệp | UC-20, UC-21 |
| 15 | Báo cáo & thống kê | NCC, Doanh nghiệp, Quản trị | UC-23, UC-24, UC-10 |

Danh sách đầy đủ 40 UC theo 5 nhóm: `analysis/use-cases.md`.

## 4. Kịch bản chi tiết

> **Quy ước thông báo** (Q-43 ✅). Mọi chỗ trong kịch bản ghi "gửi thông báo" hay "gửi email" đều đi theo **2 kênh**: **email**, và **thông báo trong hệ thống** (biểu tượng chuông, có danh sách đã đọc / chưa đọc). Danh sách đầy đủ các sự kiện thông báo được lập trong phần đặc tả UC.

### GĐ1. Tham gia nền tảng

**Doanh nghiệp đăng ký** (UC-01). Ngày 01/10/2026, chị Lan chọn đăng ký tài khoản "Dành cho công ty" và khai:

- tên pháp lý, mã số thuế, **địa chỉ công ty** (Lô C, đường số 3, KCN Tân Thuận, Phường Tân Thuận, TP.HCM);
- quy mô nhân sự, người liên hệ, email, số điện thoại.

Địa chỉ công ty là **giá trị mặc định** cho địa chỉ giao hàng khi lập hợp đồng. Địa chỉ giao hàng chính thức nằm trong **hợp đồng** (GĐ5).

Mọi địa chỉ trong hệ thống dùng **đơn vị hành chính 2 cấp** (Tỉnh/Thành phố → Phường/Xã), theo cấu trúc áp dụng từ 01/07/2025. Phường/Xã chọn từ **danh mục của hệ thống** do quản trị nền tảng quản lý (UC-09), không gõ tự do, để so khớp được với khu vực giao của NCC.

**Email đăng nhập là duy nhất trong từng tổ chức** (Q-45 ✅), áp dụng cho doanh nghiệp và NCC:

- Cùng một email có thể có tài khoản ở nhiều tổ chức. Ví dụ: anh Minh nghỉ ở An Phát rồi sang Cơ khí Bình Minh, Bình Minh tạo tài khoản mới cho anh với cùng email. Hai tài khoản tách biệt, mỗi tài khoản có mật khẩu và lịch sử riêng.
- Khi đăng nhập, nếu email có tài khoản ở nhiều tổ chức, hệ thống cho người dùng **chọn tổ chức** muốn vào.
- Trong cùng một tổ chức, email không được trùng (vd khi import Excel).

**Mã số thuế là duy nhất** trên nền tảng (Q-44 ✅), cho cả doanh nghiệp và NCC. Nếu MST đã có người đăng ký, hệ thống chặn đăng ký và hướng dẫn liên hệ quản trị nền tảng để xác minh quyền sở hữu.

Hệ thống gửi email kích hoạt. Sau khi kích hoạt, chị Lan là **Admin doanh nghiệp** và dùng được ngay. Doanh nghiệp không cần duyệt, vì doanh nghiệp là bên mua.

**Nhiều Admin doanh nghiệp** (Q-33 ✅):

- Admin nâng một nhân viên lên **Admin** hoặc hạ quyền Admin. Ví dụ: chị Lan nâng anh Quang (nhân viên HR) lên Admin để cùng quản lý.
- Doanh nghiệp luôn phải còn **ít nhất 1 Admin** đang hoạt động. Hệ thống không cho hạ quyền hay vô hiệu hóa Admin cuối cùng.
- Admin **đồng thời là nhân viên**, nên đặt món được như mọi nhân viên khác.

**NCC đăng ký** (UC-02, UC-06, Q-07 ✅). Anh Tâm đăng ký tài khoản "Nhà cung cấp" và khai thông tin pháp lý, mã số thuế, địa chỉ bếp, kèm **giấy chứng nhận đăng ký kinh doanh**.

- Tài khoản NCC ở trạng thái *Chờ xác minh*. NCC đăng nhập và chuẩn bị dữ liệu được (hồ sơ, ngân hàng món, bảng giá mẫu), nhưng **chưa hiện trên trang tìm kiếm**.
- Quản trị nền tảng kiểm tra thông tin pháp lý (mã số thuế, đăng ký kinh doanh) rồi chuyển sang *Đã xác minh*. Nếu từ chối, quản trị ghi rõ lý do để NCC bổ sung và gửi lại.
- **Giấy chứng nhận ATTP** (Q-26 ✅) là **file đính kèm tùy chọn**, kèm ngày hết hạn:
  - không bắt buộc khi đăng ký hay xác minh, và **không ảnh hưởng tới vận hành**;
  - chỉ làm tăng **uy tín**: hồ sơ có nhãn "Có chứng nhận ATTP";
  - khi giấy hết hạn thì nhãn tự ẩn, NCC vẫn hoạt động bình thường.

**Tài khoản nhân viên NCC** (UC-05, Q-33 ✅). Anh Tâm là **Quản lý** đầu tiên của F. Quản lý tạo tài khoản cho nhân viên của F và gán **vai trò**:

| Quyền | Quản lý | Bếp | Giao hàng |
|---|---|---|---|
| Hồ sơ công khai, tài khoản nhân viên NCC | ✔ | | |
| Kết nối hợp tác, bảng giá, hợp đồng, phụ lục, chấm dứt | ✔ | | |
| Ghi nhận thanh toán, xem bảng kê, phản hồi khiếu nại đơn, yêu cầu hỗ trợ | ✔ | | |
| Ngân hàng món, danh mục nguyên liệu, khung thực đơn, ca | ✔ | ✔ | |
| Thực đơn tuần: điền món, công bố, đổi món đột xuất, ngày không phục vụ, đề xuất ngày đặc biệt | ✔ | ✔ | |
| Phiếu tổng hợp sản xuất, chấp nhận / từ chối đơn bổ sung | ✔ | ✔ | |
| Phiếu giao nhận: cập nhật trạng thái giao, đánh dấu hoàn thành | ✔ | | ✔ |

- Một NCC có thể có nhiều Quản lý, và luôn phải còn **ít nhất 1 Quản lý**.
- Một người có thể giữ nhiều vai trò, vd vừa Bếp vừa Giao hàng.
- Nhân viên Giao hàng chủ yếu dùng **điện thoại** để mở phiếu giao nhận.

| Trạng thái tài khoản NCC | Ý nghĩa |
|---|---|
| `PENDING_VERIFICATION` | Đã đăng ký, chưa được công khai |
| `VERIFIED` | Đã xác minh, hiện trên trang tìm kiếm |
| `WARNED` | Đang bị cảnh báo (GĐ13), vẫn hoạt động |
| `SUSPENDED` | Tạm khóa: ẩn khỏi tìm kiếm, không nhận lời mời hay hợp đồng mới |
| `DISABLED` | Vô hiệu hóa vĩnh viễn |

### GĐ2. NCC chuẩn bị dữ liệu

**Hồ sơ công khai** (UC-11, Q-01 ✅). F khai hồ sơ hiển thị trên trang tìm kiếm. Hồ sơ có hai mức hiển thị.

*Thẻ kết quả tìm kiếm:*

| Trường | Ví dụ |
|---|---|
| Tên, ảnh đại diện | Suất ăn Phúc Lộc |
| Nhãn xác minh | ✔ Đã xác minh (Q-07) |
| Khu vực giao | TP.HCM: Phường Tân Thuận, Tân Mỹ, Tân Hưng, Xã Nhà Bè (chọn từ danh mục Phường/Xã) |
| Năng lực | 100 – 1.500 suất/ngày (năng lực NCC tự khai báo) |
| Loại hình | Suất công nghiệp · có mặn và chay |
| Ca phục vụ được | Trưa, Chiều |
| Khoảng giá tham khảo | 35.000 – 45.000đ/suất, lấy từ giá mẫu của các gói |

*Hồ sơ chi tiết* (khi bấm vào một NCC):

| Nhóm | Nội dung |
|---|---|
| Thông tin doanh nghiệp | Tên pháp lý, mã số thuế, địa chỉ bếp, liên hệ công việc |
| Năng lực phục vụ | Số bếp, sản lượng, khu vực giao, các ca, thời gian cần để chuẩn bị đơn |
| **Gói mẫu kèm giá tham khảo** | Các gói trong bảng giá mẫu (G01 – G03), gồm cơ cấu suất chi tiết (phần, nhóm món, từng dòng món và loại món) và giá mẫu. Doanh nghiệp so sánh được suất của các NCC gồm những gì. Có ghi chú: *"Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận."* |
| Thực đơn mẫu | Ảnh suất ăn, ví dụ thực đơn một tuần |
| Chất lượng & tuân thủ | Trạng thái và ngày xác minh. Giấy chứng nhận ATTP nếu NCC có đính kèm (ngày cấp / hết hạn), hiện thành nhãn uy tín |

Guest xem được thẻ kết quả và hồ sơ chi tiết. Muốn gửi lời mời hợp tác thì phải đăng ký tài khoản doanh nghiệp.

**Ngân hàng món ăn và định lượng** (UC-25). F khai báo các món trong ngân hàng. Định lượng là lượng nguyên liệu cho **1 phần**, phải lớn hơn 0, kèm đơn vị tính. Định lượng dùng để **tính nguyên liệu cần mua** sau khi chốt đơn (GĐ10).

| Mã | Món | Loại | Định lượng / 1 phần |
|---|---|---|---|
| M01 | Thịt kho tàu | Món chính – mặn | Thịt heo 150 g, trứng cút 3 quả |
| M02 | Cá basa sốt cà | Món chính – mặn | Cá basa phi lê 150 g, cà chua 50 g |
| M03 | Gà chiên nước mắm | Món chính – mặn | Đùi gà 200 g, nước mắm 10 ml |
| C01 | Đậu hũ sốt nấm đông cô | Món chính – chay | Đậu hũ non 120 g, nấm đông cô 40 g |
| P01 | Cơm trắng | Món phụ – cơm | Gạo tẻ 180 g |
| P02 | Canh chua cá lóc | Món phụ – canh | Cá lóc 50 g, dọc mùng 30 g, me 10 g |
| P03 | Rau muống xào tỏi | Món phụ – xào | Rau muống 100 g, tỏi 5 g, dầu ăn 10 ml |
| P04 | Chuối chín | Món phụ – tráng miệng | Chuối 1 quả |
| P05 | Sữa chua | Món phụ – tráng miệng | Sữa chua 1 hộp |
| P06 | Canh rau củ chay | Món phụ – canh (chay) | Rau củ 80 g, nấm rơm 20 g |

Quy tắc:

- Mã món là duy nhất trong phạm vi một NCC.
- **Danh mục nguyên liệu** (Q-42 ✅): NCC tự quản lý danh mục, gồm tên nguyên liệu và đơn vị tính (g, ml, quả, hộp…). Định lượng chọn nguyên liệu từ danh mục này. Phiếu tổng hợp tự **quy đổi đơn vị** khi cộng dồn (g → kg, ml → l).
- Món đã được dùng trong thực đơn tuần thì **không xóa được**, chỉ *ngừng sử dụng* được. Ngừng sử dụng thì món không chọn được cho thực đơn mới, nhưng lịch sử vẫn giữ.

**Gói suất mẫu & cơ cấu suất** (UC-28) **và bảng giá mẫu** (UC-16). Trong suất ăn công nghiệp, giá được tính **theo suất (gói)**, không tính theo từng món (Q-06 ✅). Mỗi gói gồm hai thành phần:

- **Cơ cấu suất** (cơ cấu cam kết): cấu trúc **chi tiết** của một suất mà NCC cam kết với khách hàng, gồm các phần, nhóm món, từng dòng món và **loại món** của mỗi dòng.
- **Đơn giá**.

**Cơ cấu suất chỉ khai một lần, trong gói** (Q-53 ✅). Anh Tâm (Quản lý) khai cơ cấu khi lập gói mẫu; chị Mai (Bếp) có thể soạn giúp. Thực đơn phục vụ và thực đơn tuần **dùng lại** cơ cấu của gói, không khai lại. Lý do: trong thực tế, định suất (vd "cơm, 1 món mặn chọn 1 trong 2, canh, tráng miệng") là **cam kết thương mại**, được thương lượng cùng với giá; bếp chỉ xoay vòng món hằng ngày theo định suất đó.

Phân cấp của cơ cấu suất:

- Mỗi gói có một hoặc nhiều **cơ cấu phần**. Ví dụ: Phần mặn, Phần chay.
- Mỗi phần có **đúng một nhóm Món chính**; các nhóm còn lại là Món phụ.
- Mỗi nhóm món có một hoặc nhiều **cơ cấu món**. Mỗi cơ cấu món là **một dòng/slot** trên thực đơn tuần.
- Mỗi slot có **loại món**: Món chính – mặn, Món chính – chay, Cơm, Canh, Xào, Tráng miệng (khớp cột "Loại" của ngân hàng món). Khi điền thực đơn tuần, F chỉ chọn được món **đúng loại** của slot, nên không thể thay canh bằng một món tráng miệng mà vẫn giữ giá.
- Mỗi nhóm món có thêm thuộc tính **"Số món được chọn"** (Q-11 ✅). Đây là ràng buộc lựa chọn khi nhân viên đặt món:
  - nếu số món được chọn **nhỏ hơn** số dòng, nhân viên phải chọn;
  - nếu **bằng** số dòng, tất cả các món trong nhóm tự động đi kèm.

**Giá gắn với cơ cấu, không gắn với món** (Q-21 ✅):

- Món trong từng dòng **đổi hằng ngày** mà cơ cấu giữ nguyên thì giá **không đổi**. NCC tự cân đối chi phí giữa các món trong tuần.
- Ngày nào cần **cấu trúc khác** (vd bữa cải thiện Thứ Sáu nhiều món hơn) thì dùng **một gói khác** có cơ cấu và giá riêng.

F lập sẵn **bảng giá mẫu**:

| Mã gói | Gói suất | Cơ cấu suất (tóm tắt) | Giá mẫu |
|---|---|---|---|
| G01 | Suất thường | Mặn: 1 chính (chọn 1/2) + cơm, canh, tráng miệng · Chay: 1 chính + cơm, xào, tráng miệng | 35.000đ |
| G02 | Suất tăng cường | Như G01, mỗi phần thêm 1 tráng miệng | 40.000đ |
| G03 | Suất cải thiện | Mặn: 2 chính (đi kèm cả 2) + cơm, canh, xào, tráng miệng · Chay: 1 chính + cơm, canh, xào, tráng miệng | 45.000đ |

*Cơ cấu suất G01 – Suất thường:*

| Cơ cấu phần | Nhóm món | Cơ cấu món (slot) | Loại món | Số món được chọn |
|---|---|---|---|---|
| Phần mặn | Món chính | Món mặn 1 | Món chính – mặn | **Chọn 1 / 2** |
| | | Món mặn 2 | Món chính – mặn | |
| | Món phụ | Cơm | Cơm | Đi kèm cả 3 |
| | | Canh | Canh | |
| | | Tráng miệng | Tráng miệng | |
| Phần chay | Món chính | Món chay 1 | Món chính – chay | Chọn 1 / 1 |
| | Món phụ | Cơm | Cơm | Đi kèm cả 3 |
| | | Xào | Xào | |
| | | Tráng miệng | Tráng miệng | |

*Cơ cấu suất G02 – Suất tăng cường:* như G01. Riêng nhóm Món phụ của **cả hai phần** có thêm slot *Tráng miệng thêm* (loại Tráng miệng), nên Món phụ có 4 dòng và đi kèm cả 4.

*Cơ cấu suất G03 – Suất cải thiện:*

| Cơ cấu phần | Nhóm món | Cơ cấu món (slot) | Loại món | Số món được chọn |
|---|---|---|---|---|
| Phần mặn | Món chính | Món mặn 1 · Món mặn 2 | Món chính – mặn | **Đi kèm cả 2** |
| | Món phụ | Cơm · Canh · Xào · Tráng miệng | Cơm · Canh · Xào · Tráng miệng | Đi kèm cả 4 |
| Phần chay | Món chính | Món chay 1 | Món chính – chay | Chọn 1 / 1 |
| | Món phụ | Cơm · Canh · Xào · Tráng miệng | Cơm · Canh · Xào · Tráng miệng | Đi kèm cả 4 |

### GĐ3. Tìm kiếm & kết nối hợp tác (hai chiều)

**Tìm kiếm** (UC-12). Ngày 02/10, chị Lan tìm NCC. Trang tìm kiếm **chỉ hiện NCC `VERIFIED`** (Q-07 ✅) và có các bộ lọc:

| Bộ lọc | Giá trị chị Lan chọn |
|---|---|
| Khu vực giao (Phường/Xã) | Phường Tân Thuận (mặc định lấy từ địa chỉ công ty, đổi được) |
| Năng lực tối đa ≥ | 300 suất/ngày |
| Loại hình | Có suất chay |
| Ca phục vụ | Trưa |
| Giá gói thấp nhất ≤ | 40.000đ |

Kết quả sắp xếp được theo giá tham khảo. Chị mở hồ sơ chi tiết của F để xem các gói mẫu kèm giá tham khảo, thực đơn mẫu và nhãn ATTP (nếu có).

**Liên hệ hợp tác.** Doanh nghiệp liên hệ NCC theo **một trong hai cách**. Mọi trao đổi chi tiết (số suất, ca, ngân sách, ngày bắt đầu) đều diễn ra **ngoài hệ thống**. Hệ thống chỉ ghi nhận từ khi phát sinh **bảng giá** và **hợp đồng**.

1. **Gọi điện hoặc email trực tiếp** cho NCC, dùng thông tin liên hệ trên hồ sơ công khai.
2. **Gửi lời mời hợp tác** trên hệ thống (UC-13, Q-05 ✅). Đây là một form liên hệ ngắn:

   | Trường | Ví dụ |
   |---|---|
   | Thông tin doanh nghiệp | Tự điền từ hồ sơ của A |
   | Người liên hệ | Chị Lan – 0909 xxx xxx – lan@anphat.vn |
   | Yêu cầu kèm theo | ☐ Gửi thực đơn mẫu · ☐ Gửi bảng giá |
   | Lời nhắn | Lời chào, giới thiệu nhu cầu |

   Hệ thống lưu lời mời và gửi email thông báo cho F.

**NCC phản hồi lời mời** (UC-14, Q-08 ✅). Anh Tâm xem lời mời và liên hệ chị Lan ngoài hệ thống. Sau đó anh bấm **Chấp nhận** trên hệ thống, hoặc **Từ chối** kèm lý do nếu không phù hợp.

**NCC mời doanh nghiệp kết nối** (UC-15, Q-27 ✅). Trường hợp này dùng khi NCC là bên chủ động: gặp doanh nghiệp ở hội chợ, được giới thiệu, đi chào hàng, hoặc đã trao đổi qua điện thoại.

Ví dụ: anh Tâm gặp chị Ngọc, Trưởng phòng HCNS của **Công ty Cơ khí Bình Minh (B)**, tại hội chợ. Công ty B **chưa có tài khoản** trên nền tảng.

1. Anh Tâm chọn **Mời doanh nghiệp kết nối** và nhập:
   - tên công ty, mã số thuế, họ tên và email người liên hệ (chị Ngọc);
   - lời nhắn;
   - **bảng giá đính kèm** (tùy chọn): chép từ bảng giá mẫu, có thể chỉnh giá theo những gì đã trao đổi.
2. Hệ thống kiểm tra mã số thuế:
   - **B đã có tài khoản**: gửi thông báo và email cho Admin của B. F **không xem được** thông tin của B cho tới khi B chấp nhận, F chỉ thấy "Đã gửi yêu cầu".
   - **B chưa có tài khoản**: gửi email cho chị Ngọc kèm **link đăng ký**, điền sẵn tên công ty và mã số thuế. Chị Ngọc **tự tạo tài khoản** và trở thành Admin của B; NCC không tạo tài khoản thay doanh nghiệp.
3. Chị Ngọc mở yêu cầu kết nối, xem hồ sơ công khai của F, rồi bấm **Chấp nhận** hoặc **Từ chối**.
4. Khi B chấp nhận:
   - quan hệ hợp tác B–F được tạo;
   - bảng giá đính kèm (nếu có) trở thành **phiên bản 1** ở trạng thái `PENDING`, và chị Ngọc xác nhận hoặc từ chối như GĐ4.

**Quan hệ hợp tác** giữa doanh nghiệp và NCC được tạo theo **một trong hai chiều**, và **luôn cần bên kia chấp nhận**:

| Chiều | Bên mở đầu | Bên chấp nhận |
|---|---|---|
| Doanh nghiệp → NCC | Lời mời hợp tác (UC-13) | NCC (UC-14) |
| NCC → Doanh nghiệp | Yêu cầu kết nối (UC-15), có thể kèm bảng giá | Admin doanh nghiệp |

Quy tắc (Q-27 ✅):

- Chỉ khi có quan hệ hợp tác, F mới gửi được bảng giá (ngoài bảng giá đính kèm yêu cầu) và hợp đồng.
- Mỗi cặp doanh nghiệp – NCC chỉ có **1 yêu cầu đang chờ** tại một thời điểm, theo cả hai chiều. Nếu A đã gửi lời mời cho F thì F không gửi yêu cầu kết nối cho A nữa, mà chấp nhận lời mời của A.
- Chỉ NCC `VERIFIED` mới gửi được yêu cầu kết nối.
- Giai đoạn 1 **không đặt thời hạn** cho lời mời, yêu cầu kết nối hay link đăng ký. Yêu cầu chờ tới khi bên nhận phản hồi. Bên gửi được **hủy** yêu cầu đang chờ (Q-49 ✅).

| Trạng thái lời mời / yêu cầu kết nối | Ý nghĩa |
|---|---|
| `SENT` | Đã gửi, bên nhận chưa xem |
| `VIEWED` | Bên nhận đã xem |
| `ACCEPTED` | Bên nhận đồng ý; tạo quan hệ hợp tác, mở bước báo giá |
| `DECLINED` | Bên nhận từ chối (có lý do) |
| `CANCELLED` | Bên gửi hủy yêu cầu khi bên nhận chưa phản hồi |

### GĐ4. Báo giá & xác nhận bảng giá

1. F gửi bảng giá cho A (UC-16). Hệ thống tạo **bảng giá phiên bản 1** riêng cho cặp A–F, chép các gói **kèm cơ cấu suất** từ bảng giá mẫu của F. Trước khi gửi, F chỉnh được giá và cơ cấu cho riêng A (vd A muốn phần chay có canh thay vì món xào). Phiên bản 1 có **ngày áp dụng đề xuất** là 12/10 và ghi chú "Giá đã gồm vận chuyển trong khu vực, chưa gồm VAT".
2. Chị Lan xem bảng giá. Có hai trường hợp:
   - **Đồng ý ngay**: bấm *Xác nhận* (UC-17).
   - **Muốn điều chỉnh**: bấm *Từ chối* kèm lý do (vd "Suất thường đề nghị 33.000đ"). Hai bên thương lượng ngoài hệ thống. F tạo **phiên bản 2** từ phiên bản trước, sửa giá theo mức đã chốt (Suất thường 33.000đ, Suất tăng cường 38.000đ, Suất cải thiện 43.000đ), ghi lý do điều chỉnh rồi gửi lại.
3. A xác nhận phiên bản 2 vào ngày 05/10. Bảng giá **chỉ có giá trị khi A đã xác nhận**. Bước này nhằm tránh việc F nhập sai so với giá đã thương lượng.

Quy tắc (Q-06, Q-18, Q-19 ✅):

- Bảng giá tính **theo gói suất**. Đơn giá **đã gồm vận chuyển**. Các khoản khác (VAT, phụ phí) chỉ ghi chú bằng văn bản, không cộng vào tiền phải trả.
- **Ngày hiệu lực thực tế** = ngày áp dụng đề xuất, hoặc **ngày hôm sau ngày A xác nhận** nếu A xác nhận trễ. Không áp dụng giá hồi tố.
- Tại một ngày, mỗi cặp A–F có **đúng một** phiên bản đang áp dụng. Khi phiên bản mới có hiệu lực, phiên bản cũ chuyển sang `SUPERSEDED`.
- **Đơn giá của đơn hàng lấy theo phiên bản đang áp dụng vào ngày phục vụ**. **Nhân viên không thấy giá** (Q-46 ✅): khi đặt món, nhân viên chỉ thấy tên gói. Giá chỉ hiện cho Admin doanh nghiệp và NCC. Khi chốt đơn, đơn giá được lưu cố định vào đơn.
- **Điều chỉnh giá giữa kỳ hợp đồng** (vd giá nguyên liệu tăng): F tạo phiên bản mới, ghi lý do và ngày áp dụng (thường là đầu tháng sau). Nếu A chưa xác nhận, phiên bản cũ vẫn được dùng.
- Giá/phần của thực đơn phục vụ (GĐ7) **không nhập tay**: mỗi thực đơn phục vụ gắn với một **gói** trong bảng giá, và giá hiển thị theo ngày phục vụ.
- **Cơ cấu suất là một phần của bảng giá** (Q-53 ✅). A xác nhận bảng giá là xác nhận luôn cơ cấu của từng gói. Mọi thay đổi cơ cấu (thêm hoặc bớt slot, đổi số món được chọn, đổi loại món) đều phải qua **phiên bản bảng giá mới** và A phải xác nhận. NCC không thể bớt món mà vẫn giữ giá.
- Phiên bản có **đổi cơ cấu** chỉ áp dụng cho những ngày **chưa mở đặt món**, vì nhân viên đã đặt theo cơ cấu cũ. Nếu ngày hiệu lực thực tế rơi vào ngày mà ca đã mở đặt món, ngày hiệu lực lùi sang ngày đầu tiên chưa mở. Phiên bản chỉ đổi giá không bị ràng buộc này, vì đơn giá được lưu khi chốt đơn.
- Thêm gói mới (vd Suất lễ Tết) cũng đi qua một phiên bản bảng giá mới.

| Trạng thái bảng giá | Ý nghĩa |
|---|---|
| `DRAFT` | F đang soạn, hoặc đã thu hồi về nháp |
| `PENDING` | Đã gửi, chờ A xác nhận |
| `REJECTED` | A từ chối (có lý do) |
| `CONFIRMED` | A đã xác nhận, chờ đến ngày hiệu lực |
| `ACTIVE` | Đang áp dụng |
| `SUPERSEDED` | Đã bị thay thế bởi phiên bản mới hơn |

### GĐ5. Lập & xác nhận hợp đồng

1. Ngày 06/10, F tạo hợp đồng trên hệ thống (UC-18) từ **mẫu hợp đồng** (Q-02 ✅).

   **Mẫu hợp đồng.** Nền tảng cung cấp **mẫu mặc định** (quản trị quản lý, UC-09), đã chia sẵn các điều khoản. NCC có thể lưu **mẫu riêng** (bản đã sửa) để dùng lại cho các khách hàng sau. Mỗi hợp đồng gồm hai phần:

   *Phần A – Dữ liệu*, có cấu trúc, hệ thống tự điền hoặc F nhập. Đây là dữ liệu hệ thống **dùng để vận hành**:

   | Nhóm | Trường | Ví dụ |
   |---|---|---|
   | Định danh | Số hợp đồng, ngày lập | HĐ-2026-0015, 06/10/2026 |
   | Bên A (doanh nghiệp) | Tên pháp lý, MST, địa chỉ trụ sở, người đại diện, chức vụ, liên hệ. Tự điền từ hồ sơ | Công ty TNHH May mặc An Phát · Ông Trần Văn Phát, Giám đốc |
   | Bên B (NCC) | Như bên A, kèm bếp phục vụ. Tự điền từ hồ sơ | Công ty Suất ăn Phúc Lộc · bếp B01 |
   | Phạm vi | **Loại bữa** phục vụ, ngày phục vụ trong tuần, số suất dự kiến/ngày (min–max), đối tượng phục vụ | Trưa · T2–T7 · 250–300 · nhân viên của A |
   | Địa chỉ giao hàng | Xem bảng bên dưới | |
   | Thời hạn | Ngày bắt đầu, ngày kết thúc | 12/10/2026 – 11/10/2027 |
   | Thanh toán | Chu kỳ, hạn thanh toán, phương thức, tài khoản nhận (xem bảng bên dưới) | Tháng · 10 ngày · chuyển khoản |
   | Chấm dứt | **Số ngày báo trước** khi đơn phương chấm dứt | 30 ngày |
   | Giá | Không nhập số. Hợp đồng ghi câu tham chiếu cố định: *"Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ"* | |

   *Phần B – Điều khoản*, là văn bản lấy từ mẫu, F **sửa được**:

   | Điều | Nội dung chính |
   |---|---|
   | 1. Đối tượng & phạm vi | Dịch vụ cung cấp suất ăn, đối tượng, địa điểm, thời gian phục vụ |
   | 2. Giá & điều chỉnh giá | Giá theo bảng giá xác nhận trên hệ thống. Điều chỉnh giá bằng phiên bản mới, có lý do, phải được bên A xác nhận; không áp dụng hồi tố |
   | 3. Đặt món, chốt đơn, giao nhận | Thực hiện trên hệ thống; giờ mở và đóng đặt món theo cấu hình ca; bên A xác nhận số thực nhận |
   | 4. Chất lượng & an toàn thực phẩm | Tiêu chuẩn món ăn, định lượng, lưu mẫu, trách nhiệm khi xảy ra sự cố |
   | 5. Giao thiếu, giao sai, giao trễ | Cách xử lý và bồi hoàn (do hai bên thỏa thuận) |
   | 6. Thanh toán | Chu kỳ, hạn, phương thức theo Phần A; đối soát bằng bảng kê |
   | 7. Quyền & nghĩa vụ hai bên | |
   | 8. Gia hạn, chấm dứt | Gia hạn bằng phụ lục; chấm dứt theo thỏa thuận hoặc đơn phương có báo trước (GĐ14) |
   | 9. Giải quyết tranh chấp | |
   | 10. Điều khoản chung | |

   Quy tắc (Q-02 ✅):

   - **Số suất dự kiến/ngày (min–max)** chỉ là **thông tin tham khảo** cho hai bên (Q-35 ✅). Hệ thống không chặn, không cảnh báo, và không tính tiền theo con số này.
   - Hệ thống **không tự xử lý** các điều khoản văn bản như phạt hay bồi hoàn. Khi có sự cố, hai bên xử lý qua **số suất chấp nhận** khi nhận hàng, **khiếu nại đơn** và **đối soát bảng kê**.
   - **[Q-31 ✅]** Ca ăn trong khung thực đơn (GĐ7) chỉ được tạo cho **loại bữa** có trong phạm vi hợp đồng. Hợp đồng chỉ có bữa Trưa thì F không tạo được ca Tối.

   **Địa chỉ giao hàng** (Q-16 ✅). Hệ thống điền sẵn **địa chỉ công ty** của A. F **sửa được** khi lập hợp đồng; A kiểm tra lại khi xác nhận.

   | Trường | Bắt buộc | Ví dụ |
   |---|---|---|
   | Tên điểm nhận | ✔ | Nhà ăn xưởng 2 |
   | Số nhà, đường / KCN | ✔ | Lô C, đường số 3, KCN Tân Thuận |
   | Phường/Xã | ✔ | Phường Tân Thuận |
   | Tỉnh/Thành phố | ✔ | TP. Hồ Chí Minh |
   | Người nhận hàng, SĐT | ✔ | Chị Lan – 0909 xxx xxx |
   | Ghi chú giao hàng | | Vào cổng số 2, giao trước 11:20 |

   **Thanh toán** (Q-24 ✅).

   | Trường | Giá trị | Ví dụ |
   |---|---|---|
   | Chu kỳ thanh toán | **Ngày / Tuần / Tháng / Quý** | **Tháng** |
   | Hạn thanh toán | Số ngày sau khi kỳ kết thúc. Với chu kỳ Ngày: trả khi nhận hàng | 10 ngày |
   | Phương thức | Tiền mặt / Chuyển khoản | Chuyển khoản |
   | Tài khoản nhận của F | Ngân hàng, số tài khoản, chủ tài khoản | |
2. F bấm **Xuất PDF** để xem bản hợp đồng (gồm Phần A và Phần B; **không in bảng giá**), rồi **Gửi email**: hệ thống gửi file PDF cho chị Lan.
3. Hai bên in và ký bản giấy **ngoài hệ thống**.
4. Ngày 08/10, chị Lan vào hệ thống bấm **Xác nhận hợp đồng** (UC-19), đính kèm bản scan đã ký (không bắt buộc). Bản scan là bằng chứng, không thay cho chữ ký số. Nếu nội dung sai, chị bấm *Từ chối* kèm lý do; F sửa rồi gửi lại.
5. Vì ngày bắt đầu (12/10) còn ở tương lai, hợp đồng ở trạng thái *Chờ hiệu lực*. Đến 00:00 ngày 12/10, hệ thống tự chuyển sang **Hiệu lực**.

Đây là **bảng trạng thái hợp đồng duy nhất** trong tài liệu; GĐ14 chỉ dẫn chiếu về đây.

| Trạng thái hợp đồng | Ý nghĩa | Chuyển sang |
|---|---|---|
| `DRAFT` | F đang soạn | `SENT` (F gửi) |
| `SENT` | Đã gửi, chờ A xác nhận | `CONFIRMED` (A xác nhận, ngày bắt đầu ở tương lai) · `ACTIVE` (A xác nhận, đã tới ngày bắt đầu) · `REJECTED` (A từ chối) |
| `REJECTED` | A từ chối, kèm lý do | `SENT` (F sửa và gửi lại) |
| `CONFIRMED` | A đã xác nhận, chưa tới ngày bắt đầu (chờ hiệu lực) | `ACTIVE` (00:00 ngày bắt đầu) |
| `ACTIVE` | Hiệu lực | `EXPIRED` (qua ngày kết thúc, không gia hạn) · `TERMINATING` (có ngày chấm dứt, GĐ14) · `TERMINATED` (nền tảng vô hiệu hóa NCC) |
| `TERMINATING` | Đã có ngày chấm dứt (thỏa thuận hoặc đơn phương), vẫn hiệu lực và vận hành bình thường | `TERMINATED` (tới ngày chấm dứt, hoặc nền tảng vô hiệu hóa NCC) · `ACTIVE` (rút lại thông báo chấm dứt đơn phương, Q-32) |
| `EXPIRED` | Đã qua ngày kết thúc | — (hợp tác lại bằng hợp đồng mới) |
| `TERMINATED` | Đã chấm dứt trước hạn | — |

Quy tắc giao dịch (Q-09, Q-10 ✅):

- Thiết lập khung, thực đơn tuần, đặt món và đơn hàng **chỉ phát sinh khi hợp đồng đang `ACTIVE`**, và chỉ cho những ngày nằm trong thời hạn hợp đồng.
- Hệ quả: tuần đầu tiên kể từ ngày bắt đầu thường chưa có thực đơn. Trong thực tế, hai bên nên đặt ngày bắt đầu hợp đồng **sớm hơn ngày phục vụ đầu tiên khoảng 1 tuần**. Trong ví dụ này, HĐ hiệu lực từ 12/10 và bắt đầu phục vụ từ tuần 44.
- Một doanh nghiệp **được hợp tác với nhiều NCC cùng lúc** (mỗi NCC một hợp đồng). Mỗi cặp doanh nghiệp – NCC có **tối đa 1 hợp đồng hiệu lực** tại một thời điểm.
- Thực đơn, đơn hàng, giao nhận và thanh toán đều tách riêng **theo từng hợp đồng**.
- Địa chỉ giao hàng thuộc **từng hợp đồng**. A có thể hợp tác F giao tới xưởng 2 và G giao tới văn phòng.
- Nếu Phường/Xã giao hàng **nằm ngoài khu vực giao** của F, hệ thống cảnh báo F khi lập hợp đồng nhưng không chặn, vì F có thể đồng ý giao xa hơn.
- Hợp đồng, phiếu giao nhận và bảng kê **lưu bản sao địa chỉ** tại thời điểm tạo.
- Nhân viên thấy thực đơn của **mọi NCC có hợp đồng hiệu lực** với A. Mỗi thực đơn ghi rõ "Giao tại: …", nhân viên tự chọn nơi ăn. Mỗi nhân viên tối đa 1 suất cho mỗi loại bữa mỗi ngày (Q-23 ✅).

**Phụ lục hợp đồng** (UC-20, Q-20 ✅). Khi hợp đồng đang hiệu lực, mọi thay đổi nội dung hợp đồng đều đi qua **phụ lục**. Phụ lục do F lập, ghi nội dung thay đổi và **ngày hiệu lực**, rồi đi qua bước gửi PDF và A xác nhận giống như hợp đồng. Nếu A là bên cần thay đổi (vd chuyển văn phòng), A báo cho F ngoài hệ thống để F lập phụ lục.

| Loại phụ lục | Áp dụng từ |
|---|---|
| Đổi địa chỉ giao hàng | Các đơn có ngày phục vụ ≥ ngày hiệu lực |
| Đổi chu kỳ / hạn thanh toán | **Kỳ tiếp theo**, không cắt ngang kỳ đang chạy |
| Gia hạn (GĐ14) | Ngày kết thúc mới |
| Cập nhật thông tin pháp lý của một bên (tên, trụ sở, người đại diện) | Ngày hiệu lực |

Quy tắc chung:

- Phụ lục được đánh số PL-01, PL-02… Mỗi hợp đồng có **tối đa 1 phụ lục đang chờ xác nhận** tại một thời điểm.
- Phụ lục dùng các trạng thái `DRAFT` / `SENT` / `REJECTED` / `CONFIRMED` / `ACTIVE`, giống hợp đồng.
- Ngày hiệu lực thực tế = ngày hiệu lực đề xuất, hoặc **ngày hôm sau ngày A xác nhận** nếu A xác nhận trễ. Không áp dụng hồi tố, giống quy tắc bảng giá (Q-18).
- Hợp đồng hiển thị **nội dung hiện hành** (đã gộp các phụ lục) và giữ lịch sử từng phụ lục.

**Ví dụ: A chuyển văn phòng giữa thời hạn hợp đồng** (Q-25):

1. Ngày 10/11, chị Lan báo anh Tâm: từ **01/12/2026** công ty chuyển sang Lô B, đường số 5, Phường Tân Hưng. Ngày **T2 30/11** công ty nghỉ để chuyển văn phòng.
2. Ngày 12/11, F lập **PL-01 – Đổi địa chỉ giao hàng**, hiệu lực 01/12. Phường Tân Hưng nằm trong khu vực giao của F nên hệ thống không cảnh báo.
3. Ngày 13/11, chị Lan xác nhận PL-01.
4. Trên thực đơn tuần 49, F đánh dấu **T2 30/11 là ngày không phục vụ**, lý do "Khách hàng chuyển văn phòng". Ca ngày đó không mở đặt món.
5. Từ 01/12:
   - phiếu giao nhận và thực đơn hiện "Giao tại: Lô B, đường số 5, Phường Tân Hưng";
   - các đơn đã chốt trước đó vẫn giữ địa chỉ cũ;
   - F chỉnh lại **giờ giao** của ca nếu quãng đường thay đổi.
6. Hệ thống gửi thông báo cho nhân viên của A khi PL-01 có hiệu lực.

Các nhánh khác của tình huống chuyển văn phòng:

- **Địa chỉ mới ngoài khu vực giao, F vẫn đồng ý phục vụ nhưng giá tăng:** F lập PL-01 (đổi địa chỉ) **và** một phiên bản bảng giá mới, cả hai cùng ngày hiệu lực. Hệ thống cảnh báo nếu A mới xác nhận một trong hai.
- **F không phục vụ được địa chỉ mới:** hai bên **chấm dứt hợp đồng trước hạn** theo GĐ14, với ngày chấm dứt là ngày chuyển văn phòng. A tìm NCC mới qua GĐ3.
- **A giữ cả hai địa điểm**, cũ và mới: giai đoạn 1 không hỗ trợ một hợp đồng giao nhiều nơi, vì mỗi cặp DN–NCC chỉ có 1 hợp đồng hiệu lực và mỗi hợp đồng 1 địa chỉ (Q-10, Q-16). A dùng NCC khác cho địa điểm thứ hai. Giao nhiều địa điểm trong một hợp đồng là hướng phát triển.
- Địa chỉ công ty trong hồ sơ của A do A tự sửa. Nếu địa chỉ trụ sở pháp lý đổi, F lập thêm phụ lục **cập nhật thông tin pháp lý**.

### GĐ6. Tạo tài khoản nhân viên

Chị Lan tạo tài khoản nhân viên (UC-04) theo một trong hai cách:

- **Thêm từng người**.
- **Import file Excel** theo mẫu hệ thống cung cấp, gồm các cột: Mã NV*, Họ tên*, Phòng ban*, Email, SĐT (cột có * là bắt buộc).

Khi import, hệ thống kiểm tra từng dòng và báo lỗi theo dòng, ví dụ "Dòng 15: email đã tồn tại", "Dòng 22: thiếu mã NV". Chị Lan chọn *nhập các dòng hợp lệ* hoặc *sửa file rồi import lại*.

**Email không bắt buộc** (Q-34 ✅):

- Nhân viên **có email**: nhận email để tự đặt mật khẩu, rồi tự đăng nhập và đặt món.
- Nhân viên **không có email** (vd công nhân không dùng điện thoại trong xưởng): vẫn có **hồ sơ nhân viên** nhưng không đăng nhập được. Admin **đặt hộ** cho họ (GĐ9).
- Mã NV là duy nhất trong một doanh nghiệp. Phòng ban dùng cho danh sách phát suất và báo cáo.
- Hồ sơ có thể được **tạo nhanh** khi đặt hộ (GĐ9), với mã NV tạm cho nhân viên thử việc. Khi có mã chính thức, Admin sửa lại mã; lịch sử đặt món vẫn giữ nguyên.

Khi nhân viên nghỉ việc, chị Lan **vô hiệu hóa** tài khoản (không xóa) để giữ lịch sử đặt món.

### GĐ7. Thiết lập khung thực đơn

Ngày 12/10, hợp đồng chuyển sang **Hiệu lực**, F bắt đầu thiết lập. **Khung thực đơn** là cấu hình phục vụ mà F làm riêng cho **hợp đồng với A**, gắn với bếp B01: ca, các thực đơn phục vụ (gắn gói) và món mặc định. Cơ cấu suất không khai ở khung mà lấy từ gói trong bảng giá (Q-53 ✅). Khung chỉ là cấu trúc: thực đơn tuần sẽ **chép** khung này khi khởi tạo. Sửa khung sau đó không làm thay đổi các tuần đã khởi tạo.

**Ca ăn** (UC-26). F tạo ca *Trưa* từ cấu hình mẫu, rồi chỉnh giờ:

| Trường | Giá trị mẫu |
|---|---|
| Loại bữa | Trưa (chọn từ danh mục hệ thống: Sáng / Trưa / Chiều / Tối) |
| Giờ mở đặt món | 14:00 ngày hôm trước (D-1) |
| Giờ đóng đặt món (khóa, chốt số lượng) | 09:00 ngày phục vụ (D) |
| Giờ giao dự kiến | 11:15 |

Ca **không khai ngày phục vụ** (Q-52 ✅). Ngày phục vụ của ca được hệ thống tính bằng **hợp các ngày áp dụng** của các thực đơn phục vụ trong ca; ở ví dụ này là Thứ Hai – Thứ Bảy. Ngày không có thực đơn phục vụ nào thì ca không mở đặt món.

Giờ mở và đóng đặt món **không nằm trong hợp đồng**, để F có thể tùy biến từng ca và xử lý các trường hợp đột xuất. Hai bên có thể thống nhất thêm ca sáng, chiều hoặc tối; thông thường chỉ có ca Trưa.

**Thực đơn phục vụ (gói suất)** (UC-27). Trong ca Trưa, F thêm **3 thực đơn phục vụ**. Mỗi thực đơn phục vụ gắn với **một gói** trong bảng giá đã xác nhận và có **ngày áp dụng trong tuần**:

| Thực đơn phục vụ | Gói | Giá (bảng giá v2) | Ngày áp dụng |
|---|---|---|---|
| Suất thường | G01 | 33.000đ | T2, T3, T4, T5, T7 |
| Suất tăng cường | G02 | 38.000đ | T2, T3, T4, T5, T7 |
| Suất cải thiện | G03 | 43.000đ | T6 |

Như vậy, Thứ Sáu nhân viên chỉ thấy Suất cải thiện; các ngày còn lại thấy Suất thường và Suất tăng cường.

Quy tắc (Q-21, Q-53 ✅):

- Thực đơn phục vụ **dùng cơ cấu suất của gói** (phần, nhóm món, slot, loại món, số món được chọn). F không khai lại cơ cấu nên không cần kiểm tra khớp.
- **Ngày áp dụng** của thực đơn phục vụ ⊆ ngày phục vụ trong phạm vi hợp đồng (Q-41, Q-52 ✅). Hệ thống không cho chọn ngày nằm ngoài phạm vi hợp đồng.
- Một gói chỉ gắn với một thực đơn phục vụ trong ca.

Thuật ngữ "điểm dự trù" trong CaterSoft tương ứng với thực đơn phục vụ ở đây. Trong cùng một ca, mỗi thực đơn phục vụ chỉ xuất hiện một lần.

**Món mặc định** (UC-27). Với từng slot trong cơ cấu suất của gói (GĐ2), chị Mai có thể chọn sẵn một **món mặc định** đúng loại món của slot. Món mặc định là tùy chọn; nếu có, món được điền sẵn vào ô khi khởi tạo thực đơn tuần.

*Suất thường (G01, 33.000đ):*

| Cơ cấu phần | Cơ cấu món (slot) | Món mặc định |
|---|---|---|
| Phần mặn | Món mặn 1 · Món mặn 2 | Thịt kho tàu (M01) · Cá basa sốt cà (M02) |
| | Cơm · Canh · Tráng miệng | Cơm trắng (P01) · Canh chua cá lóc (P02) · Chuối chín (P04) |
| Phần chay | Món chay 1 | Đậu hũ sốt nấm (C01) |
| | Cơm · Xào · Tráng miệng | Cơm trắng (P01) · Rau muống xào tỏi (P03) · Chuối chín (P04) |

*Suất tăng cường (G02, 38.000đ):* như Suất thường; slot *Tráng miệng thêm* mặc định Sữa chua (P05).

*Suất cải thiện (G03, 43.000đ, Thứ Sáu):* phần mặn M01 · M02, cơm P01, canh P02, xào P03, tráng miệng P04; phần chay C01, cơm P01, canh P06, xào P03, tráng miệng P04.

### GĐ8. Lập & công bố thực đơn tuần

1. Thứ Ba 20/10, F chọn **hợp đồng với A** và **Tuần 44 (26/10 – 01/11/2026)**, rồi bấm **Khởi tạo thực đơn tuần** (UC-29). Hệ thống chép ca và thực đơn phục vụ từ khung sang tuần mới. Với từng ngày, hệ thống lấy **cơ cấu suất của gói theo phiên bản bảng giá áp dụng vào ngày phục vụ** (phần, nhóm món, các slot), rồi điền sẵn món mặc định vào các ô.
2. Trên lưới tuần, mỗi ngày chỉ hiện các thực đơn phục vụ áp dụng cho ngày đó: T2–T5 và T7 có Suất thường và Suất tăng cường; T6 có Suất cải thiện. F **chỉ điền hoặc đổi món** vào các dòng, chọn món từ ngân hàng (chỉ hiện món **đúng loại** của slot), và **không thêm hay bớt dòng** được (Q-21, Q-53 ✅). Ví dụ ngày **Thứ Hai 26/10**:

   | Gói | Phần | Món chính | Món phụ |
   |---|---|---|---|
   | Suất thường | Mặn | Thịt kho tàu · Cá basa sốt cà (chọn 1) | Cơm trắng, Canh chua cá lóc, Chuối chín |
   | Suất thường | Chay | Đậu hũ sốt nấm đông cô | Cơm trắng, Rau muống xào tỏi, Chuối chín |
   | Suất tăng cường | Mặn | Thịt kho tàu · Cá basa sốt cà (chọn 1) | Cơm trắng, Canh chua cá lóc, Chuối chín, Sữa chua |
   | Suất tăng cường | Chay | Đậu hũ sốt nấm đông cô | Cơm trắng, Rau muống xào tỏi, Chuối chín, Sữa chua |

   Ngày **Thứ Sáu 30/10** (Suất cải thiện): phần mặn có Gà chiên nước mắm và Cá basa sốt cà đi kèm cả hai, cùng cơm, canh chua, rau muống xào, chuối; phần chay có Đậu hũ sốt nấm, cơm, canh rau củ chay, rau muống xào, chuối.

   **Mọi dòng phải có món** thì mới công bố được.

   **Ngày đặc biệt** (UC-30, Q-22 ✅). Với lễ hay sự kiện của A, F **đề xuất** đổi thực đơn phục vụ của riêng ngày đó sang một gói khác **đã có trong bảng giá đã xác nhận**, kể cả gói chưa gắn thực đơn phục vụ nào (vd Suất lễ Tết). Ngày đó dùng cơ cấu suất của gói mới, và F điền món vào các slot của cơ cấu này. Ví dụ: Thứ Tư 18/11 là ngày kỷ niệm thành lập An Phát, nên dùng G03 Suất cải thiện 43k thay cho G01 Suất thường 33k.
   - A phải bấm **Đồng ý** trên hệ thống thì việc đổi gói mới có hiệu lực, vì giá thay đổi. Nếu A từ chối hoặc chưa trả lời, ngày đó giữ gói theo khung.
   - Việc đề xuất và đồng ý phải xong **trước giờ mở đặt món** của ngày đó.

   **Ngày không phục vụ** (UC-30, Q-25 ✅): F đánh dấu một ngày trên thực đơn tuần là *Không phục vụ*, kèm lý do (lễ, A nghỉ, chuyển văn phòng…). Ca ngày đó không mở đặt món. Thao tác này chỉ làm được **trước giờ mở đặt món** của ngày đó, và hệ thống thông báo cho A và nhân viên.
3. F bấm **Công bố** chậm nhất **17:00 Thứ Sáu tuần trước** (23/10) (Q-12 ✅). Nhân viên chỉ thấy thực đơn đã công bố.
   - Nếu đến hạn mà chưa công bố, hệ thống gửi email nhắc F và báo cho A.
   - Thực đơn đã công bố vẫn sửa món tự do được cho các ngày **chưa tới giờ mở đặt món**.
4. **Đổi món đột xuất** sau giờ mở đặt món (vd hết nguyên liệu) (UC-30, Q-12 ✅):
   - Chỉ được đổi **sang món khác trên cùng dòng**. Cơ cấu giữ nguyên, nên giá cũng không đổi.
   - Hệ thống ghi **lịch sử thay đổi** (món cũ, món mới, lý do, người đổi, thời điểm).
   - Nếu ca **còn mở**: nhân viên đã chọn món cũ nhận thông báo. Lựa chọn của họ tự chuyển sang món mới, và họ được chọn lại trước giờ đóng ca.
   - Nếu ca **đã chốt**: F vẫn đổi được trước khi giao. Phiếu tổng hợp sản xuất được tính lại, và A nhận thông báo.
5. **Chép thực đơn tuần sang khách hàng khác** (Q-38 ✅). F phục vụ nhiều doanh nghiệp và thường dùng chung thực đơn. Sau khi điền xong tuần 44 cho A, F chọn **Chép món sang** hợp đồng với B, tuần 44:
   - Hệ thống chỉ chép món vào các dòng **khớp nhau**: cùng ngày, cùng loại bữa, cùng gói (theo mã gói) và cùng slot trong cơ cấu suất. Gói của mọi khách hàng đều chép từ cùng gói mẫu (GĐ2), nên các dòng thường khớp nhau.
   - Dòng không khớp (gói của B đã được chỉnh cơ cấu riêng) thì **để trống**, và hệ thống báo danh sách các dòng cần F tự điền.
   - Ngày không phục vụ và ngày đặc biệt của A **không chép** sang B.
   - Thực đơn tuần của B phải **chưa công bố**. Sau khi chép, F rà lại rồi công bố như bình thường.
6. Cập nhật cấu trúc của các tuần đã khởi tạo:
   - **Đổi cơ cấu suất** (phiên bản bảng giá mới, GĐ4): khi phiên bản có hiệu lực, hệ thống **tự cập nhật** cơ cấu cho các ngày chưa mở đặt món (Q-53 ✅). Món ở slot còn tồn tại được giữ, slot mới để trống, slot bị bỏ thì biến mất. F nhận thông báo danh sách ô cần điền, và được nhắc lại trước giờ mở đặt món. Nếu tới giờ mở đặt món mà vẫn còn ô trống, **ca vẫn mở bình thường** (Q-55 ✅):
     - Ô trống tự lấy **món mặc định** của thực đơn phục vụ cho slot đó (UC-27), nếu có.
     - Nếu không có món mặc định, slot bị **ẩn** trong ngày đó. "Số món được chọn" của nhóm món giảm xuống bằng số món còn lại; nhóm món không còn món nào thì ẩn luôn. Phần không còn món chính nào thì nhân viên không chọn được phần đó.
     - Giá suất **không đổi**, vì cơ cấu và gói vẫn là của phiên bản bảng giá đã xác nhận; slot bị ẩn chỉ là thiếu món trong ngày.
     - Hệ thống ghi lịch sử (ô nào được điền tự động, slot nào bị ẩn) và thông báo cho F và A.

     Ví dụ: phiên bản bảng giá mới thêm slot *Tráng miệng thêm* (loại Tráng miệng) vào nhóm Món phụ của Suất thường, áp dụng từ Thứ Hai 02/11. Tới 14:00 Chủ nhật 01/11 (giờ mở đặt món của ngày 02/11), F chưa điền ô này và thực đơn phục vụ cũng chưa có món mặc định cho slot mới. Ca vẫn mở; ngày 02/11 Suất thường hiện như cũ (không có Tráng miệng thêm), giá vẫn theo phiên bản mới. A nhận thông báo "Suất thường 02/11 thiếu 1 món: Tráng miệng thêm".
   - **Sửa khung** (ca, thực đơn phục vụ, ngày áp dụng, món mặc định): F dùng **Cập nhật cấu hình mới nhất**. Hệ thống đồng bộ ca và thực đơn phục vụ; các món đã xếp trong ô được giữ nguyên. Thao tác này chỉ áp dụng cho các ngày chưa mở đặt món.

| Trạng thái thực đơn tuần | Ý nghĩa |
|---|---|
| `DRAFT` | Đã khởi tạo, F đang điền món |
| `PUBLISHED` | Đã công bố, nhân viên xem được |

### GĐ9. Nhân viên đặt món

Từ 14:00 Chủ Nhật 25/10, ca Trưa của Thứ Hai 26/10 mở đặt món (UC-32).

- **Anh Minh** chọn *Suất thường* → *Phần mặn* → món chính *Cá basa sốt cà*. Món phụ tự động đi kèm. Anh bấm **Đặt món**.
- **Chị Hoa** chọn *Suất thường* → *Phần chay*. Phần chay chỉ có 1 món chính nên không phải chọn. Chị bấm **Đặt món**.
- Trước 09:00 Thứ Hai, nhân viên được **đổi** lựa chọn hoặc **hủy** đặt món.
- Nhân viên được đặt nhiều ngày trong tuần một lần (Q-49 ✅), miễn là ca của ngày đó đang mở.

**Đặt hộ** (UC-33, Q-34 ✅). Tổ may 3 có 40 công nhân không dùng tài khoản. Chiều Chủ Nhật, tổ trưởng gửi danh sách món cho chị Lan, và chị **đặt hộ** trước 09:00 Thứ Hai theo một trong hai cách:

- **Trên màn hình**: lọc theo phòng ban, rồi chọn gói / phần / món cho từng người.
- **Import Excel** theo mẫu, gồm các cột: Mã NV*, Ngày phục vụ*, Loại bữa*, NCC*, Gói*, Phần*, Món chính (nếu nhóm có lựa chọn). Hệ thống báo lỗi theo dòng, vd "Dòng 8: AP0789 đã có suất bữa Trưa 26/10", "Dòng 12: chưa chọn món chính".

Các tình huống đặt hộ thường gặp:

| Tình huống | Cách xử lý |
|---|---|
| Công nhân không dùng tài khoản | Đặt hộ theo danh sách tổ trưởng gửi, như ví dụ trên |
| Nhân viên **mới vào, đang thử việc**, chưa có hồ sơ | Admin bấm **Tạo nhanh hồ sơ** ngay trên màn hình đặt hộ (họ tên, phòng ban, mã NV; chưa có mã chính thức thì dùng mã tạm), rồi đặt luôn. HR bổ sung thông tin sau |
| Nhân viên **bận** (họp, công tác ngắn, quên đặt) | Admin hoặc **trưởng bộ phận** của người đó đặt hộ trước giờ đóng ca |

Quy tắc đặt hộ:

- Lượt đặt hộ **gắn với đúng nhân viên** đó và áp dụng mọi quy tắc như khi nhân viên tự đặt.
- Vai trò **Trưởng bộ phận** phía doanh nghiệp (Q-50 ✅): Admin gán cho một nhân viên, vd tổ trưởng tổ may 3. Trưởng bộ phận chỉ **đặt hộ** và **xem danh sách phát suất** cho nhân viên thuộc **phòng ban mình phụ trách**, ngoài ra không có quyền Admin nào khác.
- Nhân viên có tài khoản nhận **thông báo** khi được đặt hộ.
- Hệ thống ghi lại **người đặt** (vd "Đặt hộ bởi Nguyễn Thị Lan"), để phân biệt với lượt nhân viên tự đặt.
- Nhân viên có tài khoản thì thấy lượt đặt hộ của mình và sửa được trước giờ đóng ca.
- Admin (hoặc trưởng bộ phận, trong phòng ban mình) đặt hộ được cho mọi nhân viên, kể cả người có tài khoản, nhưng chỉ **trước giờ đóng ca**. Sau giờ đóng ca thì dùng đơn bổ sung.

Quy tắc:

- Mỗi nhân viên được đặt **tối đa 1 suất cho mỗi loại bữa mỗi ngày**, tính chung cho mọi NCC. Ví dụ: A có cả F và G phục vụ bữa trưa thì nhân viên chọn suất của F **hoặc** của G (Q-16 ✅).
- Lựa chọn phải đúng **cơ cấu** (số món được chọn của từng nhóm). Chọn chưa đủ thì không đặt được.
- Không đặt thì không có suất: hệ thống không tự đặt hộ.
- Khi ca đóng, nút đặt món bị khóa.

| Trạng thái đặt món của nhân viên | Ý nghĩa |
|---|---|
| `PLACED` | Đã đặt, còn sửa hoặc hủy được |
| `CANCELLED` | Nhân viên đã hủy |
| `LOCKED` | Ca đã đóng, không sửa được nữa |
| `PICKED_UP` | Nhân viên đã nhận suất tại nhà ăn (GĐ11) |
| `NOT_PICKED_UP` | Hết ngày phục vụ mà chưa nhận suất |

### GĐ10. Chốt đơn & chuẩn bị

Đúng 09:00 Thứ Hai 26/10, **hệ thống tự động** khóa ca và **chốt đơn** (UC-34):

- Gom tất cả lượt đặt món của A trong ca **thuộc hợp đồng A–F** thành **1 đơn hàng**. Nếu A có nhiều NCC, mỗi NCC có đơn riêng.
- Lưu cố định đơn giá của từng gói tại thời điểm chốt.
- Gửi thông báo cho F và chị Lan.
- Ca **không có ai đặt** thì không tạo đơn, chỉ gửi thông báo "Ca Trưa 26/10: 0 suất" cho F và A (Q-47 ✅).

Kết quả chốt ngày 26/10 (250 suất):

| Gói | Phần / món chính | Số suất | Đơn giá | Thành tiền |
|---|---|---|---|---|
| Suất thường | Mặn – Thịt kho tàu | 100 | 33.000 | |
| | Mặn – Cá basa sốt cà | 65 | 33.000 | |
| | Chay – Đậu hũ sốt nấm | 35 | 33.000 | |
| | **Cộng Suất thường** | **200** | | 6.600.000 |
| Suất tăng cường | Mặn – Thịt kho tàu | 30 | 38.000 | |
| | Mặn – Cá basa sốt cà | 20 | 38.000 | |
| | **Cộng Suất tăng cường** | **50** | | 1.900.000 |
| **Tổng** | | **250** | | **8.500.000đ** |

**Phiếu tổng hợp sản xuất và dự trù nguyên liệu** (UC-35). F xem số phần của từng món. Hệ thống nhân số phần với định lượng để ra lượng nguyên liệu cần chuẩn bị:

| Món | Số phần | Nguyên liệu cần |
|---|---|---|
| Thịt kho tàu | 130 | Thịt heo 19,5 kg; trứng cút 390 quả |
| Cá basa sốt cà | 85 | Cá basa 12,75 kg; cà chua 4,25 kg |
| Đậu hũ sốt nấm | 35 | Đậu hũ non 4,2 kg; nấm đông cô 1,4 kg |
| Cơm trắng | 250 | Gạo tẻ 45 kg |
| Canh chua cá lóc | 215 | Cá lóc 10,75 kg; dọc mùng 6,45 kg; me 2,15 kg |
| Rau muống xào tỏi | 35 | Rau muống 3,5 kg; tỏi 0,175 kg; dầu ăn 0,35 l |
| Chuối chín | 250 | 250 quả |
| Sữa chua | 50 | 50 hộp |

**Đơn bổ sung suất ăn** (UC-36, Q-13 ✅). Khi đã chốt đơn mà doanh nghiệp cần thêm suất (khách, nhân viên quên đặt), **Admin DN** lập **đơn bổ sung**. Đơn bổ sung là một đơn hàng giống đơn thường, chỉ khác **loại đơn** là `SUPPLEMENTARY`.

Ví dụ: 10:00 Thứ Hai 26/10, chị Lan lập đơn bổ sung cho ca Trưa 26/10 của hợp đồng A–F:

| Gói | Phần / món chính | Số suất | Ghi chú |
|---|---|---|---|
| Suất thường | Mặn – Thịt kho tàu | 5 | Khách đối tác |

Quy tắc (Q-49 ✅):

- Chỉ lập được **sau khi ca đã chốt**. Trước giờ chốt, nhân viên tự đặt như bình thường.
- Hạn chót là **60 phút trước giờ giao dự kiến** của ca. Ví dụ giao 11:15 thì hạn chót là 10:15.
- Món chọn từ thực đơn đã công bố của ngày đó, đúng cơ cấu. Số lượng nhập **gộp theo gói / phần / món**, không gắn với từng nhân viên.
- Bếp có thể không kịp chuẩn bị, nên **F phải bấm Chấp nhận** đơn bổ sung. Nếu F **từ chối** (kèm lý do) hoặc không trả lời trước hạn chót, đơn bị hủy và A nhận thông báo.
- Đơn được F chấp nhận thì xử lý như đơn thường:
  - đơn giá lấy theo bảng giá của ngày phục vụ;
  - phiếu tổng hợp sản xuất được cộng thêm;
  - đơn có **phiếu giao nhận riêng** (thường giao cùng chuyến với đơn chính);
  - A xác nhận số thực nhận; đơn được gom vào bảng kê cùng kỳ.
- Một ca có thể có nhiều đơn bổ sung.

**Hủy phục vụ đột xuất** (UC-31, Q-37 ✅). Dùng khi có sự cố sau giờ mở đặt món: bão, mất điện hoặc cúp nước ở nhà máy, nhà máy nghỉ đột xuất, bếp gặp sự cố. Trước giờ mở đặt món thì dùng "ngày không phục vụ" (GĐ8).

1. Một bên (Admin DN, hoặc Quản lý NCC) **đề xuất hủy** ca của ngày D, kèm lý do.
2. Bên kia **xác nhận** hoặc **từ chối**. Nếu bên kia chưa phản hồi thì ca vẫn chạy bình thường; trường hợp khẩn cấp thì dùng yêu cầu hỗ trợ (GĐ13).
3. Khi được xác nhận, xử lý tùy thời điểm:

| Thời điểm | Xử lý |
|---|---|
| **Ca còn mở** (chưa chốt) | Hủy toàn bộ lượt đặt của ca. Nhân viên nhận thông báo. Không phát sinh đơn |
| **Đã chốt, chưa Xuất giao** (đơn `CLOSED`) | Đơn (gồm cả đơn bổ sung đã được F chấp nhận) chuyển sang `CANCELLED`. Hai bên ghi **số suất vẫn tính tiền** đã thỏa thuận, vì F có thể đã mua nguyên liệu hoặc đã nấu. Số này đi vào bảng kê như một đơn bình thường. Đơn bổ sung còn chờ F chấp nhận (`PENDING_ACCEPTANCE`) thì chuyển `REJECTED`, lý do "ca bị hủy" (Q-56 ✅) |
| **Đã Xuất giao** (`DELIVERING` trở đi) | Không hủy được nữa. Suất ăn đã trên đường giao, nên hai bên xử lý qua **số suất thực nhận** khi nhận hàng (GĐ11) hoặc **khiếu nại đơn** |

Ví dụ: 09:30 Thứ Năm 05/11, khu công nghiệp mất điện cả ngày, nhà máy cho công nhân nghỉ. Ca Trưa đã chốt lúc 09:00 với 250 suất. Chị Lan đề xuất hủy; anh Tâm xác nhận và ghi "tính tiền 125 suất thường" (50%, vì bếp đã sơ chế xong). Đơn 05/11 chuyển `CANCELLED` với giá trị 125 × 33.000 = **4.125.000đ**.

### GĐ11. Giao nhận

1. 10:45, tài xế của F (vai trò Giao hàng) mở **phiếu giao nhận** trên điện thoại và bấm **Xuất giao**. Đơn chuyển sang `DELIVERING`. Phiếu ghi số suất theo từng gói và phần (UC-37).
   11:12, xe tới nhà ăn xưởng 2, tài xế bấm **Đã giao**. Đơn chuyển sang `DELIVERED`, và hệ thống ghi **giờ giao thực tế** là 11:12 (Q-40 ✅). Giờ này được lưu trên phiếu giao nhận, làm căn cứ khi có khiếu nại giao trễ, và là mốc tính 2 giờ ở bước 4.
2. Cùng chuyến, tài xế giao 5 suất của đơn bổ sung, kèm phiếu giao nhận riêng. Chị Lan xác nhận đủ 5 suất.

   Với đơn chính, chị Lan kiểm đếm và thấy có 1 suất thường mặn bị đổ vỡ. Chị nhập **số suất thực nhận** là Suất thường 199, Suất tăng cường 50, kèm ghi chú lý do, rồi bấm **Xác nhận nhận hàng** (UC-38). Đơn chuyển sang `COMPLETED`.
3. Bàn giao theo chu kỳ thanh toán của hợp đồng:
   - **Chu kỳ Ngày**: chị Lan **thanh toán** ngay (GĐ12), sau đó tài xế mới bàn giao suất ăn.
   - **Chu kỳ Tuần / Tháng / Quý**: tài xế bàn giao ngay sau khi A xác nhận số thực nhận; tiền được gom vào bảng kê của kỳ.

   Hợp đồng mẫu A–F dùng chu kỳ **Tháng**, nên ngày 26/10 bàn giao ngay.
4. Nếu F đã bàn giao mà A quên xác nhận trên hệ thống, F được **đánh dấu Hoàn thành** đơn (Q-14 ✅). F chỉ làm được việc này sau 2 giờ kể từ **giờ giao thực tế** (lúc bấm Đã giao). Khi đó A nhận thông báo và có **24 giờ để khiếu nại**; quá hạn thì số lượng giao được coi là số lượng đã chấp nhận.

Đơn hàng có **loại đơn**: `REGULAR` (đơn thường, sinh ra khi chốt ca) hoặc `SUPPLEMENTARY` (đơn bổ sung do Admin DN lập).

Đây là **bảng trạng thái đơn hàng duy nhất** trong tài liệu (Q-56 ✅), dùng để vẽ State Machine. Trạng thái khởi đầu:

- Đơn thường (`REGULAR`): hệ thống tạo ở trạng thái `CLOSED` khi chốt ca (GĐ10). Ca không có ai đặt thì không tạo đơn (Q-47).
- Đơn bổ sung (`SUPPLEMENTARY`): Admin DN lập, đơn ở trạng thái `PENDING_ACCEPTANCE` (GĐ10).

| Trạng thái đơn hàng | Ý nghĩa | Chuyển sang |
|---|---|---|
| `PENDING_ACCEPTANCE` | Chỉ có ở đơn bổ sung: chờ F chấp nhận | `CLOSED` (F bấm Chấp nhận trước hạn chót) · `REJECTED` (F từ chối kèm lý do; hệ thống tự chuyển khi quá hạn chót; hoặc ca bị hủy phục vụ đột xuất) |
| `REJECTED` | Chỉ có ở đơn bổ sung: F từ chối, quá hạn chót, hoặc ca bị hủy | — (trạng thái cuối; A lập đơn bổ sung khác nếu còn trong hạn) |
| `CLOSED` | Đã chốt số lượng (hoặc F đã chấp nhận đơn bổ sung), F đang chuẩn bị | `DELIVERING` (tài xế bấm Xuất giao) · `CANCELLED` (hủy phục vụ đột xuất được bên kia xác nhận, Q-37) |
| `DELIVERING` | Tài xế đã bấm Xuất giao | `DELIVERED` (tài xế bấm Đã giao; hệ thống ghi giờ giao thực tế, Q-40) |
| `DELIVERED` | Tài xế đã bấm Đã giao; có giờ giao thực tế | `COMPLETED` (A xác nhận số thực nhận; hoặc F đánh dấu Hoàn thành sau 2 giờ kể từ giờ giao thực tế, Q-14) |
| `COMPLETED` | Hoàn thành: A xác nhận số thực nhận, hoặc F đánh dấu sau 2 giờ. Sau 24 giờ thì đơn được **khóa khiếu nại** và đủ điều kiện vào bảng kê | `DISPUTED` (A khiếu nại trong 24 giờ, Q-30) · — (quá 24 giờ: trạng thái cuối) |
| `DISPUTED` | A khiếu nại số lượng hoặc chất lượng; đơn tạm tách khỏi bảng kê | `COMPLETED` (hai bên thống nhất số suất chấp nhận, Q-28; không mở lại 24 giờ khiếu nại) |
| `CANCELLED` | Hủy phục vụ đột xuất sau khi chốt (Q-37); có thể kèm số suất vẫn tính tiền | — (trạng thái cuối; số suất tính tiền vào bảng kê, Q-54) |

Ghi chú:

- Chu kỳ **Ngày**: A thanh toán sau khi đơn `COMPLETED` và trước khi tài xế bàn giao (bước 3). Thanh toán không phải trạng thái của đơn mà là trạng thái của **bảng kê** (GĐ12).
- Mốc 24 giờ khiếu nại tính từ **lần đầu** đơn `COMPLETED`. Đơn trở lại `COMPLETED` sau khiếu nại thì không mở lại thời hạn; nếu vẫn sai, A dùng yêu cầu hỗ trợ (GĐ13).

**Phát suất tại nhà ăn** (UC-40, Q-34 ✅).

1. Sau khi chốt đơn, Admin doanh nghiệp xem **danh sách phát suất** của ca. Danh sách xem được trên màn hình, in được, xuất được Excel, nhóm theo phòng ban:

   | Phòng ban | Mã NV | Họ tên | NCC | Gói | Phần | Món chính | Đặt bởi | Đã nhận |
   |---|---|---|---|---|---|---|---|---|
   | Tổ may 3 | AP0789 | Trần Văn Bình | Phúc Lộc | Suất thường | Mặn | Thịt kho tàu | Nguyễn Thị Lan (đặt hộ) | ☐ |
   | Văn phòng | AP0123 | Lê Minh | Phúc Lộc | Suất thường | Mặn | Cá basa sốt cà | Tự đặt | ☐ |
   | Văn phòng | AP0456 | Phạm Hoa | Phúc Lộc | Suất thường | Chay | Đậu hũ sốt nấm | Tự đặt | ☐ |

   Cuối danh sách có dòng **suất bổ sung** (vd "Suất thường – Mặn – Thịt kho tàu: 5 suất"). Các suất này không gắn với người cụ thể.
2. **NCC dán nhãn**: F xem danh sách phát suất của đơn mình (họ tên, phòng ban, gói, phần, món), rồi in nhãn tên dán lên từng suất khi đóng gói (Q-34 ✅). NCC **không xem** được cột "Đã nhận".
3. **Mã QR nhận suất** (Q-34 ✅). Mỗi lượt đặt món có **một mã QR riêng**, sinh từ thông tin đặt món của nhân viên đó (nhân viên, ngày, ca, gói, phần, món).
   - Chỉ nhân viên **có tài khoản** mới có mã QR. Họ mở mục *Suất của tôi hôm nay* trên điện thoại để hiện mã.
   - Nhân viên **không có tài khoản** (công nhân được đặt hộ, nhân viên thử việc) xác nhận bằng cách tra cứu và tick tại quầy (bước 5).
4. **Quầy phát quét mã**. Nhân viên nhà ăn dùng máy tính bảng, điện thoại hoặc máy quét mã vạch, đăng nhập bằng tài khoản có quyền phát suất. Khi quét, hệ thống **tự động đánh dấu đã nhận** và màn hình quầy hiện một trong ba kết quả:
   - **Xanh**: "Lê Minh – AP0123 · Văn phòng · Suất thường · Mặn · Cá basa sốt cà". Nhân viên nhà ăn đưa đúng suất có nhãn tên anh Minh. Lượt đặt chuyển sang `PICKED_UP` kèm thời điểm nhận.
   - **Đỏ**: mã không hợp lệ. Có thể là mã của ngày hoặc ca khác, lượt đặt đã hủy, mã của doanh nghiệp khác, hoặc mã giả.
   - **Vàng**: "Suất này đã được nhận lúc 11:32". Dùng để phát hiện một mã bị dùng hai lần.
5. **Tra cứu và tick tại quầy** (Q-34 ✅). Áp dụng cho nhân viên không có tài khoản, hoặc nhân viên có tài khoản nhưng quên điện thoại.
   - Nhân viên báo **mã NV hoặc họ tên**. Nhà ăn tìm trên danh sách phát suất của ca; màn hình hiện họ tên, mã NV, phòng ban, gói, phần, món.
   - Nhà ăn bấm **Đã nhận**. Lượt đặt chuyển sang `PICKED_UP`.
   - Người đó **không có tên** trong danh sách của ca thì không có suất để nhận.
   - Hệ thống ghi lại **cách xác nhận** (quét QR / tick) và **người tick**. Nhân viên **có tài khoản** mà được tick thì nhà ăn phải chọn lý do (vd "Quên điện thoại").

   Ví dụ: 11:35 anh Tú (thử việc, mã tạm `TV-001`, Tổ may 3) tới quầy. Nhân viên nhà ăn gõ "TV-001", thấy "Nguyễn Văn Tú · Tổ may 3 · Suất thường · Mặn · Thịt kho tàu", rồi bấm Đã nhận.
6. Cuối ngày phục vụ, các lượt chưa nhận chuyển sang `NOT_PICKED_UP`. Admin xem được thống kê: số đã nhận, số chưa nhận, ai đặt mà không ăn.

Quy tắc chống nhận nhầm hoặc nhận hộ (Q-51 ✅):

- Mã QR chứa một **mã định danh ngẫu nhiên có ký số**, không chứa dữ liệu thô. Không đoán được và không tự tạo được mã giả.
- Mã chỉ hợp lệ cho **đúng ngày và ca** của lượt đặt, trong **khung giờ phát** (từ giờ giao dự kiến tới hết ngày phục vụ), và chỉ quét được **một lần**.
- Người không đặt suất thì không có mã và không có tên trong danh sách, nên không lấy được suất của người khác.
- Đổi hoặc hủy lượt đặt trước giờ đóng ca thì mã cũ hết hiệu lực và hệ thống sinh mã mới.
- Việc quét hay tick **chỉ phục vụ quản lý nội bộ**, không ảnh hưởng tiền phải trả cho NCC; tiền vẫn tính theo số suất chấp nhận trên phiếu giao nhận.

**Khiếu nại đơn** (UC-39, Q-28 ✅). Ví dụ: ngày 28/10 F đánh dấu Hoàn thành vì chị Lan quên xác nhận nhận hàng. Chiều hôm đó chị Lan phát hiện thiếu 3 suất tăng cường nên mở **khiếu nại** cho đơn:

1. Chị Lan ghi nội dung, đính kèm ảnh (nếu có), và nhập **số suất đề nghị chấp nhận**: Suất tăng cường 45 thay vì 48. Đơn chuyển sang `DISPUTED`.
2. F xem khiếu nại rồi chọn một trong hai:
   - **Đồng ý**: đơn trở lại `COMPLETED` với số mới.
   - **Đề xuất số khác** kèm giải thích, rồi chờ A đồng ý.
3. Khi hai bên thống nhất, đơn trở lại `COMPLETED` với số đã thống nhất, và hệ thống ghi lịch sử khiếu nại.
4. Nếu không thống nhất được, A gửi **yêu cầu hỗ trợ** lên nền tảng, gắn với đơn này (GĐ13). Quản trị hỗ trợ trao đổi, nhưng **số suất cuối cùng vẫn do hai bên thống nhất**; nền tảng không phân xử tiền.

Quy tắc:

- Đơn `DISPUTED` **không vào bảng kê**. Khi giải quyết xong, đơn được đưa vào bảng kê kỳ sau và ghi chú "đơn chuyển kỳ" (GĐ12).
- Khiếu nại **không có thời hạn giải quyết** và hệ thống không nhắc (Q-48 ✅). Giai đoạn 1 chấp nhận rủi ro một đơn khiếu nại treo lâu, khiến tiền của đơn đó chưa vào bảng kê.
- A được khiếu nại trong **24 giờ** kể từ khi đơn `COMPLETED`, dù đơn hoàn thành do A xác nhận hay do F đánh dấu (mở rộng Q-14) (Q-30).

### GĐ12. Đối soát & thanh toán theo kỳ

Doanh nghiệp là bên trả toàn bộ chi phí. Chu kỳ thanh toán lấy theo hợp đồng (Q-24 ✅). Việc trả tiền (tiền mặt hoặc chuyển khoản) diễn ra **ngoài hệ thống**. Hệ thống chỉ **tính tiền, đối soát và ghi nhận**.

**Bước 1 – Giá trị từng đơn.** Khi đơn `COMPLETED`, hệ thống tính **giá trị đơn** = số suất chấp nhận × đơn giá đã lưu khi chốt. Ví dụ đơn 26/10:

| Khoản | Số tiền |
|---|---|
| Suất thường: 199 × 33.000 | 6.567.000 |
| Suất tăng cường: 50 × 38.000 | 1.900.000 |
| **Giá trị đơn** | **8.467.000đ** |

**Bước 2 – Kỳ thanh toán.**

| Chu kỳ | Một kỳ là | Bảng kê được tạo lúc |
|---|---|---|
| Ngày | Một đơn | Khi đơn chuyển `COMPLETED`, **bất kể ai làm** (A xác nhận số thực nhận, hoặc F đánh dấu Hoàn thành), hoặc khi đơn `CANCELLED` có số suất tính tiền (Q-54 ✅). A trả ngay khi nhận hàng |
| Tuần | Thứ Hai → Chủ Nhật | 00:00 **thứ Ba** tuần sau |
| Tháng | Tháng dương lịch | 00:00 **ngày 2** tháng sau |
| Quý | Q1–Q4 dương lịch | 00:00 **ngày 2** của quý sau |

Với chu kỳ Tuần/Tháng/Quý, bảng kê được tạo **trễ 1 ngày** sau khi kỳ kết thúc. Lý do: đơn ngày cuối kỳ cần qua hết **24 giờ khiếu nại** (Q-30) trước khi vào bảng kê (Q-36 ✅).

- Kỳ đầu và kỳ cuối được cắt theo ngày bắt đầu và ngày kết thúc hợp đồng.
- Bảng kê gom các đơn của kỳ **đã qua hạn khiếu nại** (`COMPLETED` hoặc `CANCELLED` có số tính tiền).
- Đơn còn `DISPUTED`, hoặc chưa hoàn thành (A chưa xác nhận, F chưa đánh dấu), thì **không vào bảng kê**. Khi xong, đơn được đưa vào bảng kê kỳ sau và ghi chú "đơn chuyển kỳ".

**Khoản điều chỉnh** (Q-36 ✅). Bảng kê đã tạo thì **không bị sửa**. Nếu sau đó phát sinh chênh lệch, hệ thống ghi một **khoản điều chỉnh**, có giá trị âm hoặc dương, kèm lý do và đơn liên quan. Khoản này được cộng vào **bảng kê kỳ sau**. Các trường hợp:

- Chu kỳ **Ngày**: A đã trả tiền khi nhận hàng, sau đó trong 24 giờ khiếu nại và hai bên thống nhất giảm số suất. Khoản âm được trừ vào bảng kê của đơn kế tiếp.
- Hai bên phát hiện sai sót sau khi bảng kê đã tạo, và thống nhất qua yêu cầu hỗ trợ.
- Hợp đồng đã kết thúc, không còn kỳ sau: hệ thống tạo **bảng kê điều chỉnh** riêng.

Ví dụ: hợp đồng B–F dùng chu kỳ Ngày. Ngày 03/11, B trả 4.950.000đ cho 150 suất. Chiều hôm đó B khiếu nại thiếu 2 suất, và F đồng ý. Bảng kê ngày 04/11 của B có thêm dòng "Điều chỉnh đơn 03/11: −2 × 33.000 = **−66.000đ**".

**Bước 3 – Bảng kê** (UC-22, Q-03 ✅). 00:00 ngày 02/11, hệ thống tạo **Bảng kê tháng 10/2026** của hợp đồng A–F, kỳ 12/10 – 31/10, rồi gửi email cho cả hai bên. Thực tế phục vụ từ 26/10:

| Ngày phục vụ | Suất thường (33k) | Suất tăng cường (38k) | Suất cải thiện (43k) | Giá trị |
|---|---|---|---|---|
| T2 26/10 | 204 ¹ | 50 | | 8.632.000 |
| T3 27/10 | 205 | 45 | | 8.475.000 |
| T4 28/10 | 210 | 45 ² | | 8.640.000 |
| T5 29/10 | 198 | 52 | | 8.510.000 |
| T6 30/10 | | | 255 | 10.965.000 |
| T7 31/10 | 120 | 20 | | 4.720.000 |
| **Cộng** | **937** | **212** | **255** | **49.942.000đ** |

¹ Gồm 199 suất của đơn thường và 5 suất của đơn bổ sung.
² Sau khiếu nại ngày 28/10 (GĐ11): 48 → 45 suất, F đã đồng ý.

- Hạn thanh toán: 31/10 + 10 ngày = **10/11/2026**.
- Bảng kê **chỉ là bản tổng hợp** và **không cần A xác nhận lại**, vì số suất của từng đơn đã được xác nhận khi nhận hàng (hoặc đã qua thời hạn khiếu nại). Bảng kê sẵn sàng thanh toán ngay khi được tạo.
- Nếu thấy sai ở đơn nào, A khiếu nại **đơn đó** (GĐ11). Đơn bị tách khỏi bảng kê và tổng tiền được tính lại.

**Bước 4 – Ghi nhận thanh toán.** A chuyển khoản, rồi đính kèm ảnh chứng từ (không bắt buộc). F xác nhận **Đã thu**, ghi số tiền, ngày, phương thức và mã giao dịch. Một bảng kê có thể thu **nhiều lần**; còn thiếu thì là *Thanh toán một phần*.

**Bước 5 – Theo dõi.**

- Quá hạn mà chưa thu đủ: bảng kê bị đánh dấu **Quá hạn** và hệ thống gửi email nhắc A.
- Cả hai bên xem được **sổ đối soát** theo khoảng ngày, gồm: số đặt, số giao, số chấp nhận, đơn giá, giá trị, đã thu, còn nợ, đang tranh chấp.

Hóa đơn điện tử VAT **nằm ngoài phạm vi**. Hệ thống chỉ lưu đơn hàng và bảng kê, để sau này tích hợp với nhà cung cấp hóa đơn điện tử.

| Trạng thái bảng kê | Ý nghĩa |
|---|---|
| `UNPAID` | Đã tạo, chưa thu. Tổng tiền gồm cả các khoản điều chỉnh chuyển sang |
| `PARTIALLY_PAID` | Đã thu một phần |
| `PAID` | Đã thu đủ |
| `OVERDUE` | Quá hạn thanh toán, chưa thu đủ (gắn kèm `UNPAID` / `PARTIALLY_PAID`) |

### GĐ13. Hỗ trợ & xử lý vi phạm

Các vấn đề thông thường như F công bố thực đơn trễ hay giao trễ: A **liên hệ trực tiếp** với F. Nếu không giải quyết được, A dùng **yêu cầu hỗ trợ**.

**Yêu cầu hỗ trợ** (UC-07, Q-29 ✅). Admin doanh nghiệp hoặc NCC gửi yêu cầu lên nền tảng:

| Trường | Ví dụ |
|---|---|
| Loại | Khiếu nại NCC · Tranh chấp đơn · Lỗi hệ thống · Khác |
| Liên quan | Hợp đồng HĐ-2026-0015, đơn 28/10 (tùy chọn) |
| Mô tả, ảnh đính kèm | "F công bố thực đơn trễ 3 tuần liên tiếp, giao trễ 40 phút ngày 05/11" |

- Quản trị nền tảng trao đổi với người gửi **ngay trên yêu cầu**, theo dạng luồng tin nhắn. Hai bên đều nhận email khi có phản hồi mới.
- Yêu cầu hỗ trợ là **căn cứ** để quản trị xử lý vi phạm.

| Trạng thái yêu cầu hỗ trợ | Ý nghĩa |
|---|---|
| `OPEN` | Mới gửi |
| `IN_PROGRESS` | Quản trị đang xử lý |
| `RESOLVED` | Đã xử lý xong, có ghi kết quả |
| `CLOSED` | Người gửi đóng yêu cầu, hoặc quản trị đóng sau khi đã xử lý |

**Xử lý vi phạm** (UC-08, Q-15 ✅). Quản trị **quyết định thủ công** dựa trên các yêu cầu hỗ trợ liên quan tới NCC. Có 3 mức, mỗi lần đều ghi lý do, liên kết tới các yêu cầu hỗ trợ làm căn cứ, và gửi email cho NCC:

| Mức | Hậu quả |
|---|---|
| **Cảnh báo** (`WARNED`) | Ghi nhận vào lịch sử, NCC vẫn hoạt động bình thường |
| **Tạm khóa** (`SUSPENDED`) | Ẩn khỏi tìm kiếm; không nhận lời mời, không gửi yêu cầu kết nối, không lập hợp đồng mới. **Hợp đồng đang hiệu lực vẫn vận hành**, và các đơn đã chốt vẫn phải giao |
| **Vô hiệu hóa** (`DISABLED`) | Các hợp đồng đang hiệu lực **chấm dứt ngay** (GĐ14). Hệ thống thông báo cho các doanh nghiệp liên quan; đơn đã chốt vẫn giao nhận và thanh toán |

- Quản trị được **gỡ** cảnh báo hoặc tạm khóa, đưa NCC về `VERIFIED`, kèm lý do.
- Toàn bộ lịch sử xử lý được lưu và xem lại được.
- Hệ thống nhắc NCC khi giấy chứng nhận ATTP đính kèm còn 30 ngày là hết hạn. Việc này chỉ để giữ nhãn uy tín, không phải vi phạm.

### GĐ14. Hết hạn, gia hạn, chấm dứt hợp đồng (Q-04 ✅)

**Nhắc hết hạn.** 30 ngày trước ngày kết thúc, hệ thống gửi email nhắc cả hai bên. Đây là nhắc nhở, không phải thời hạn bắt buộc.

**Gia hạn thủ công.** Muốn tiếp tục hợp tác, F lập **phụ lục gia hạn** (GĐ5) với ngày kết thúc mới, và A xác nhận. Hệ thống **không tự động gia hạn**.

**Hết hạn.** Nếu không có phụ lục gia hạn, từ ngày sau ngày kết thúc hợp đồng chuyển sang `EXPIRED`:

- Không khởi tạo được thực đơn tuần, không mở được ca, không đặt được món cho các ngày ngoài thời hạn.
- Các đơn đã chốt trước đó vẫn được giao nhận và thanh toán bình thường.
- Hệ thống tạo **bảng kê cuối** cho kỳ dở dang, tính đến ngày kết thúc.
- **Quan hệ hợp tác vẫn còn**, kèm lịch sử bảng giá. Hai bên muốn hợp tác lại thì lập **hợp đồng mới**, không cần kết nối lại.

**Chấm dứt trước hạn.** Có hai cách. Cách nào cũng phải ghi **lý do** và **ngày chấm dứt**.

| Cách | Quy trình | Ngày chấm dứt |
|---|---|---|
| **Thỏa thuận** | Một bên đề xuất, bên kia **xác nhận**. Bên kia từ chối thì hợp đồng tiếp tục; bên đề xuất có thể chuyển sang chấm dứt đơn phương | Do hai bên thống nhất |
| **Đơn phương** | Một bên gửi **thông báo chấm dứt**. Hệ thống gửi email cho bên kia, **không cần bên kia đồng ý** | Không sớm hơn ngày thông báo + **số ngày báo trước** ghi trong hợp đồng |

Ví dụ: ngày 01/03/2027, A thông báo đơn phương chấm dứt hợp đồng với F, lý do "chuyển sang mô hình bếp ăn nội bộ". Hợp đồng ghi báo trước 30 ngày, nên ngày chấm dứt sớm nhất là **31/03/2027**.

- Từ lúc có ngày chấm dứt cho tới ngày đó, hợp đồng ở trạng thái `TERMINATING`: vẫn hiệu lực và vẫn vận hành bình thường. Các trang của hợp đồng hiện cảnh báo "Hợp đồng sẽ chấm dứt ngày …".
- **[Q-32 ✅]** Với chấm dứt đơn phương, bên thông báo được **rút lại** thông báo trước ngày chấm dứt. Khi đó hợp đồng trở lại `ACTIVE`.
- Từ ngày chấm dứt, hợp đồng chuyển `TERMINATED` và hệ thống xử lý như khi hết hạn. Riêng các lượt đặt món và đơn bổ sung chưa chốt của những ngày sau đó **bị hủy**, và nhân viên nhận thông báo.
- Nếu **nền tảng vô hiệu hóa NCC** (GĐ13), các hợp đồng của NCC đó chấm dứt ngay, không cần báo trước.

Các trạng thái `EXPIRED`, `TERMINATING`, `TERMINATED` và các bước chuyển giữa chúng nằm trong **bảng trạng thái hợp đồng duy nhất ở GĐ5**.

### GĐ15. Báo cáo & thống kê (Q-39 ✅)

Mọi báo cáo **xem được trên màn hình** (bảng và biểu đồ), lọc được theo khoảng thời gian (ngày / tuần / tháng / quý / năm) và **xuất được Excel**.

**Báo cáo của NCC** (UC-23, quyền Quản lý):

| Báo cáo | Nội dung | Lọc theo |
|---|---|---|
| Doanh thu | Tổng doanh thu, số suất, số đơn | Khách hàng, gói |
| Công nợ | Theo từng khách hàng: phải thu, đã thu, còn nợ, quá hạn, đang tranh chấp | Khách hàng, trạng thái bảng kê |
| Thống kê món | Số lần mỗi món chính được chọn (ở các dòng có lựa chọn), tỷ lệ mặn/chay, món ít được chọn | Khách hàng, gói |

**Báo cáo của doanh nghiệp** (UC-24, quyền Admin):

| Báo cáo | Nội dung | Lọc theo |
|---|---|---|
| Chi phí suất ăn | Tổng chi phí, số suất | NCC, gói |
| Chi phí theo phòng ban / nhân viên | Phân bổ chi phí cho từng phòng ban và từng nhân viên | Phòng ban, nhân viên, NCC |
| Công nợ với NCC | Theo từng NCC: phải trả, đã trả, còn nợ, quá hạn | NCC, trạng thái bảng kê |

**Dashboard của quản trị nền tảng** (UC-10):
- số doanh nghiệp và số NCC theo trạng thái (chờ xác minh, đã xác minh, cảnh báo, tạm khóa, vô hiệu hóa);
- số hợp đồng đang hiệu lực;
- tổng số suất theo tháng;
- số yêu cầu hỗ trợ đang mở.

Quy tắc tính số liệu:

- **Doanh thu và chi phí** chỉ tính các đơn **đã vào bảng kê** (đã qua hạn khiếu nại), cộng các **khoản điều chỉnh**. Như vậy số trên báo cáo luôn khớp với bảng kê. Đơn đang khiếu nại hoặc chưa hoàn thành được hiện ở dòng riêng "Chưa chốt số liệu".
- Mỗi đơn chỉ được tính **một lần**, theo **ngày phục vụ**. Khoản điều chỉnh được tính theo ngày ghi nhận.
- **Chi phí theo nhân viên** = số lượt đặt của nhân viên × đơn giá gói. Số tiền thực trả theo bảng kê có thể chênh với tổng này, vì:
  - đơn bổ sung không gắn với nhân viên;
  - số chấp nhận khi giao có thể khác số đặt (đổ vỡ, giao thiếu);
  - hủy đột xuất có tính tiền;
  - có khoản điều chỉnh.

  Báo cáo vì vậy có thêm các dòng riêng **"Suất bổ sung"**, **"Chênh lệch giao nhận / điều chỉnh"** và **"Hủy đột xuất"**, để tổng của báo cáo khớp với số tiền thực trả.
- Công nợ lấy theo trạng thái bảng kê và các lần thu đã ghi nhận (GĐ12).

## 5. Các đề xuất cần team xác nhận

✅ = đã chốt (24–25/10/2026). Các mục khác vẫn là đề xuất, chờ xác nhận. Kết quả rà soát lần cuối: `analysis/scenario-review.md`.

| Mã | Đề xuất | Liên quan |
|---|---|---|
| Q-01 ✅ | Hồ sơ NCC công khai có 2 mức: thẻ kết quả và hồ sơ chi tiết; **gói mẫu kèm giá tham khảo** được công khai. Không có chỉ số vận hành (Q-49) | UC-11, UC-12 |
| Q-02 ✅ | Hợp đồng tạo từ **mẫu** (mặc định của nền tảng hoặc mẫu riêng của NCC): **Phần A** dữ liệu có cấu trúc (hai bên, phạm vi, địa chỉ, thời hạn, thanh toán, số ngày báo trước); **Phần B** điều khoản văn bản sửa được. PDF **không in bảng giá**. Hệ thống không tự xử lý phạt | UC-18 |
| Q-03 ✅ | Giá trị đơn tính khi `COMPLETED`; gom thành **bảng kê theo kỳ** chỉ để tổng hợp, **không cần A xác nhận lại**. F ghi nhận đã thu (có thể nhiều lần); quá hạn thì nhắc | UC-22 |
| Q-04 ✅ | Nhắc trước 30 ngày; **gia hạn thủ công** bằng phụ lục. Hết hạn thì chặn giao dịch mới, đơn đã chốt vẫn xử lý, có bảng kê cuối. **Chấm dứt trước hạn**: thỏa thuận (bên kia xác nhận) hoặc đơn phương (báo trước theo hợp đồng); trạng thái `TERMINATING` → `TERMINATED` | UC-21 |
| Q-05 ✅ | Lời mời hợp tác chỉ là **form liên hệ ngắn**: thông tin DN, người liên hệ, yêu cầu kèm theo, lời nhắn. Doanh nghiệp cũng có thể gọi điện trực tiếp; trao đổi chi tiết diễn ra ngoài hệ thống | UC-13 |
| Q-06 ✅ | **Bảng giá tính theo gói suất, không tính theo món.** Giá/phần trong khung lấy từ bảng giá đã xác nhận | UC-16, UC-27 |
| Q-07 ✅ | NCC phải được quản trị **xác minh thông tin pháp lý** (MST, đăng ký kinh doanh) mới hiện trên trang tìm kiếm | UC-02, UC-12, UC-06 |
| Q-08 ✅ | NCC **Chấp nhận / Từ chối** lời mời trên hệ thống; chấp nhận thì tạo quan hệ hợp tác và mở bước gửi bảng giá | UC-14 |
| Q-09 ✅ | **Chốt khác đề xuất:** khung, thực đơn tuần và mọi giao dịch chỉ phát sinh khi hợp đồng `ACTIVE` | UC-19, UC-26 → UC-34 |
| Q-10 ✅ | **Chốt khác đề xuất:** doanh nghiệp hợp tác được với nhiều NCC; mỗi cặp DN–NCC tối đa 1 hợp đồng hiệu lực | UC-18, UC-32 |
| Q-11 ✅ | Nhóm món có thuộc tính "Số món được chọn" để ràng buộc lựa chọn khi đặt món | UC-28, UC-32 |
| Q-12 ✅ | Công bố thực đơn tuần chậm nhất **17:00 Thứ Sáu tuần trước**. Sau giờ mở đặt món chỉ đổi món trên cùng dòng; có lịch sử và thông báo; nhân viên được chọn lại nếu ca còn mở | UC-29, UC-30, UC-32 |
| Q-13 ✅ | **Đưa tính năng "Bổ sung suất ăn" vào giai đoạn 1.** Admin DN lập đơn loại `SUPPLEMENTARY` sau khi ca chốt; F chấp nhận; sau đó xử lý như đơn thường. Hạn chót 60 phút trước giờ giao (Q-49) | UC-36, UC-37, UC-38, UC-22 |
| Q-14 ✅ | F đánh dấu hoàn thành sau 2 giờ kể từ giờ giao; A có 24 giờ để khiếu nại | UC-37, UC-38, UC-39 |
| Q-15 ✅ | Xử lý vi phạm 3 mức (cảnh báo, tạm khóa, vô hiệu hóa), **quản trị quyết định thủ công** dựa trên các yêu cầu hỗ trợ; gỡ được | UC-08 |
| Q-16 ✅ | **Địa chỉ giao hàng nằm trong hợp đồng**: mặc định lấy địa chỉ công ty, sửa được khi lập hợp đồng; mỗi hợp đồng một địa chỉ | UC-18 |
| Q-17 ✅ | Admin doanh nghiệp là người xác nhận nhận hàng; không có vai trò người nhận hàng riêng | UC-38 |
| Q-18 ✅ | Đơn giá lấy theo phiên bản bảng giá áp dụng **vào ngày phục vụ**; A xác nhận trễ thì giá có hiệu lực từ ngày hôm sau, không hồi tố | UC-16, UC-17, UC-34 |
| Q-19 ✅ | Giá suất **đã gồm vận chuyển**; VAT và phụ phí chỉ ghi chú, không cộng vào chứng từ | UC-16, UC-22 |
| Q-20 ✅ | Mọi thay đổi khi hợp đồng đang hiệu lực (địa chỉ giao, chu kỳ thanh toán, gia hạn, thông tin pháp lý) đi qua **phụ lục**, A xác nhận; chu kỳ mới áp dụng từ kỳ sau. Xác nhận trễ thì hiệu lực từ hôm sau | UC-20, UC-21 |
| Q-21 ✅ | **Giá gắn với cơ cấu, không gắn với món.** Mỗi cấu trúc suất là một gói (cơ cấu cam kết + đơn giá) trong bảng giá. Thực đơn phục vụ gắn 1 gói và có ngày áp dụng trong tuần. Thực đơn tuần chỉ điền món, không đổi cơ cấu. Đổi cơ cấu = phiên bản bảng giá mới. Nơi khai cơ cấu: xem Q-53 (bỏ quy tắc khung phải khớp cơ cấu cam kết) | UC-16, UC-27, UC-28, UC-29 |
| Q-22 ✅ | Ngày đặc biệt: F đề xuất đổi gói của riêng ngày đó (gói đã có trong bảng giá), **A phải đồng ý**, trước giờ mở đặt món | UC-30 |
| Q-23 ✅ | Nhân viên thấy thực đơn của mọi NCC có hợp đồng hiệu lực, kèm "Giao tại: …"; tự chọn nơi ăn; tối đa 1 suất cho mỗi loại bữa mỗi ngày. Phương án khác (giai đoạn sau): gắn nhân viên với địa điểm | UC-32 |
| Q-24 ✅ | Hợp đồng có tùy chọn **chu kỳ thanh toán Ngày / Tuần / Tháng / Quý** và hạn thanh toán. Chu kỳ Ngày: trả khi nhận hàng rồi mới bàn giao; các chu kỳ khác: bàn giao ngay, gom vào bảng kê | UC-18, UC-37, UC-22 |
| Q-25 ✅ | Chuyển văn phòng: phụ lục đổi địa chỉ (kèm bảng giá mới nếu chi phí đổi) hoặc chấm dứt trước hạn. F được đánh dấu **ngày không phục vụ** trên thực đơn tuần trước giờ mở đặt món | UC-20, UC-21, UC-30 |
| Q-26 ✅ | Giấy chứng nhận ATTP là **file đính kèm tùy chọn**, chỉ tăng uy tín (hiện nhãn); không bắt buộc và không ảnh hưởng vận hành | UC-02, UC-11 |
| Q-27 ✅ | Kết nối **hai chiều**: ngoài lời mời của doanh nghiệp, NCC được **mời doanh nghiệp kết nối** (nhập MST và email, có thể đính kèm bảng giá). Doanh nghiệp chưa có tài khoản thì nhận link đăng ký và tự tạo tài khoản. Luôn cần bên kia chấp nhận. Giai đoạn 1 không đặt thời hạn cho yêu cầu | UC-14, UC-15, UC-01, UC-16 |
| Q-28 ✅ | Khiếu nại đơn: **hai bên tự thống nhất** số suất chấp nhận (A đề nghị, F đồng ý hoặc đề xuất lại). Không thống nhất thì gửi yêu cầu hỗ trợ; nền tảng không phân xử tiền | UC-39, UC-37 |
| Q-29 ✅ | **Form yêu cầu hỗ trợ** trong hệ thống cho doanh nghiệp và NCC, trao đổi theo luồng tin nhắn với quản trị | UC-07 |
| Q-30 ✅ | A được khiếu nại trong 24 giờ kể từ khi đơn `COMPLETED`, dù do A xác nhận hay F đánh dấu | UC-39 |
| Q-31 ✅ | Ca ăn chỉ được tạo cho loại bữa có trong phạm vi hợp đồng (GĐ5) | UC-26 |
| Q-32 ✅ | Bên gửi thông báo chấm dứt đơn phương được rút lại trước ngày chấm dứt (GĐ14) | UC-21 |
| Q-33 ✅ | Doanh nghiệp có **nhiều Admin** (luôn còn ít nhất 1); Admin cũng là nhân viên, đặt món được. NCC có tài khoản nhân viên với 3 vai trò **Quản lý / Bếp / Giao hàng** (luôn còn ít nhất 1 Quản lý) | UC-04, UC-05 |
| Q-34 ✅ | **Đặt hộ** theo từng người (màn hình hoặc Excel), ghi người đặt; **tạo nhanh hồ sơ** cho nhân viên thử việc. Email nhân viên không bắt buộc. **Danh sách phát suất**; NCC xem để dán nhãn. Nhân viên có tài khoản: **mã QR của lượt đặt**, quầy quét mã thì tự đánh dấu đã nhận. Nhân viên không có tài khoản: **tra cứu và tick tại quầy**. Không ảnh hưởng tiền | UC-04, UC-33, UC-40 |
| Q-50 ✅ | Vai trò **Trưởng bộ phận** phía doanh nghiệp: chỉ đặt hộ và xem danh sách phát suất cho phòng ban mình phụ trách | UC-04, UC-33, UC-40 |
| Q-51 ✅ | Chống nhận hộ: mã QR là mã ngẫu nhiên có ký số; chỉ hợp lệ đúng ngày, ca và khung giờ phát; quét một lần; đổi hoặc hủy lượt đặt thì sinh mã mới; ghi người tick, và bắt chọn lý do khi tick cho người có tài khoản. | UC-40 |
| Q-35 ✅ | Số suất dự kiến min–max trong hợp đồng **chỉ là thông tin**, không ràng buộc, không cảnh báo | UC-18 |
| Q-36 ✅ | Bảng kê đã tạo không sửa; chênh lệch ghi thành **khoản điều chỉnh** (âm/dương) vào bảng kê kỳ sau (hợp đồng đã kết thúc thì tạo bảng kê điều chỉnh riêng). Chu kỳ Tuần/Tháng/Quý tạo bảng kê trễ 1 ngày, chỉ gom đơn đã qua hạn khiếu nại | UC-22 |
| Q-37 ✅ | **Hủy phục vụ đột xuất**: một bên đề xuất, bên kia xác nhận. Chưa chốt: hủy lượt đặt. Đã chốt (đơn `CLOSED`, chưa Xuất giao): đơn `CANCELLED`, hai bên ghi số suất vẫn tính tiền (Q-56) | UC-31 |
| Q-38 ✅ | **Chép thực đơn tuần** sang hợp đồng khác, chỉ chép vào các dòng khớp cơ cấu. Không làm phiếu tổng hợp theo bếp | UC-29 |
| Q-39 ✅ | **Báo cáo**: NCC có doanh thu, công nợ, thống kê món; doanh nghiệp có chi phí, chi phí theo phòng ban / nhân viên, công nợ với NCC; quản trị có dashboard tổng quan. Xem trên màn hình và xuất Excel. Số liệu khớp với bảng kê | UC-23, UC-24, UC-10 |
| Q-40 ✅ | Vòng đời đơn: `CLOSED` → `DELIVERING` (Xuất giao) → `DELIVERED` (Đã giao, ghi giờ thực tế) → `COMPLETED` (A xác nhận, hoặc F đánh dấu sau 2 giờ); khóa khiếu nại sau 24 giờ. Bỏ `RECEIVED` | UC-37, UC-38 |
| Q-41 ✅ | ~~Ngày phục vụ lồng nhau: thực đơn phục vụ ⊆ ca ⊆ hợp đồng~~ → thay bằng Q-52 | UC-26, UC-27 |
| Q-42 ✅ | NCC tự quản lý danh mục nguyên liệu và đơn vị tính; phiếu tổng hợp tự quy đổi đơn vị | UC-25, UC-35 |
| Q-43 ✅ | Thông báo qua 2 kênh: email và thông báo trong hệ thống | Tất cả |
| Q-44 ✅ | Mã số thuế duy nhất; trùng thì chặn đăng ký, liên hệ quản trị | UC-01, UC-02 |
| Q-45 ✅ | Email **duy nhất trong từng tổ chức**; cùng email có tài khoản ở nhiều tổ chức thì chọn tổ chức khi đăng nhập | UC-03, UC-04, UC-05 |
| Q-46 ✅ | Nhân viên **luôn không thấy giá**; chỉ Admin doanh nghiệp và NCC thấy | UC-32 |
| Q-47 ✅ | Ca không có ai đặt: không tạo đơn, chỉ thông báo cho F và A | UC-34 |
| Q-48 ✅ | Khiếu nại treo: **không xử lý** ở giai đoạn 1 (chấp nhận rủi ro) | UC-39 |
| Q-49 ✅ | Giữ: hủy yêu cầu đang chờ (`CANCELLED`), đặt nhiều ngày cùng lúc, đơn bổ sung hạn 60 phút. **Bỏ**: chỉ số vận hành của NCC, thông tin dị ứng / đánh dấu chay của món | UC-11, UC-25, UC-32, UC-14, UC-36, UC-15 |
| Q-52 ✅ | **Bỏ ngày phục vụ ở cấp ca** (đơn giản hóa Q-41, 27/10/2026). Ngày phục vụ của ca = hợp ngày áp dụng của các thực đơn phục vụ; chỉ còn ràng buộc ngày áp dụng ⊆ phạm vi hợp đồng | UC-26, UC-27 |
| Q-53 ✅ | **Cơ cấu suất chi tiết khai một lần trong gói** (27/10 đề xuất, chốt 10/11/2026): phần → nhóm món → slot, số món được chọn, **loại món** của slot. Khai ở gói mẫu (UC-28), chép vào bảng giá của từng doanh nghiệp, thuộc phiên bản bảng giá. Thực đơn phục vụ chỉ gắn gói + ngày áp dụng + món mặc định; bỏ kiểm tra khớp. Phiên bản đổi cơ cấu chỉ áp dụng cho ngày chưa mở đặt món; tuần đã khởi tạo tự cập nhật | UC-16, UC-17, UC-27, UC-28, UC-29, UC-30 |
| Q-54 ✅ | Bảng kê **chu kỳ Ngày** tạo khi đơn `COMPLETED` bất kể ai làm (A xác nhận hoặc F đánh dấu Hoàn thành), hoặc khi đơn `CANCELLED` có số suất tính tiền | UC-22, UC-31, UC-37, UC-38 |
| Q-55 ✅ | **Ô món trống lúc mở đặt món** (sau khi cơ cấu tự cập nhật, Q-53; chốt 10/11/2026): ca vẫn mở. Ô trống lấy món mặc định của thực đơn phục vụ; không có thì ẩn slot, nhóm món giảm "số món được chọn" cho vừa số món còn lại. Giá không đổi; ghi lịch sử, báo F và A | UC-27, UC-29, UC-32 |
| Q-56 ✅ | **Bảng chuyển trạng thái đơn hàng** (chốt 10/11/2026, GĐ11). Hủy phục vụ đột xuất chỉ áp dụng cho đơn `CLOSED`; đơn bổ sung đang `PENDING_ACCEPTANCE` thì chuyển `REJECTED` (lý do "ca bị hủy"). Đơn đã Xuất giao xử lý qua nhận hàng và khiếu nại | UC-31, UC-34, UC-36, UC-37, UC-38, UC-39 |
| Q-57 | **Ai vận hành quầy phát suất?** GĐ11 bước 4 ghi "tài khoản có quyền phát suất" nhưng `actors.md` chưa có vai trò này. Đề xuất: Admin DN gán quyền **Phát suất** cho một tài khoản nhân viên (giống cách gán Trưởng bộ phận, Q-50); tài khoản này chỉ quét QR / tra cứu và tick trong ca, không xem cột chi phí. Chưa chốt thì sơ đồ Use Case gộp quầy phát vào UC-40 | UC-04, UC-40 |

## 6. Ngoài phạm vi giai đoạn 1

- Hóa đơn điện tử VAT.
- Chữ ký số.
- Giao hàng qua bên thứ ba (Grab, Be…).
- Thanh toán trực tuyến qua cổng thanh toán.
