# Kịch bản nghiệp vụ hệ thống

> Bản hoàn chỉnh, dùng cho báo cáo mục **3.1 Khảo sát nghiệp vụ** và làm đầu vào cho đặc tả UC.
> Nguồn: `analysis/research/System specification scenario.md` (bản research gốc của nhóm) và quy trình thực đơn tham khảo của CaterSoft.
> Đã chốt từ Q-01 đến Q-56 và từ Q-58 đến Q-82 (xem mục 5); Q-57 để giai đoạn 2. Q-76 đến Q-82 (15/11/2026) giải các mục còn chờ của bản rà soát điểm mù `analysis/review/2026-11-12-blind-spot-review.md`. Kịch bản sẵn sàng làm đầu vào cho đặc tả UC.
> **Phạm vi giai đoạn 1**: 26 UC (25 UC theo ADR-006, cộng UC-42 Khóa / mở khóa doanh nghiệp theo Q-61). Nội dung chi tiết của các tính năng giai đoạn 2 đã chuyển sang `analysis/scenario-phase2.md`; ở đây chỉ còn một câu dẫn tại chỗ cũ.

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
| Doanh nghiệp A | Công ty TNHH Công nghệ An Phát, văn phòng tầng 8 tòa nhà Tân Thuận Tower, Phường Tân Thuận, TP.HCM, khoảng 80 nhân viên làm việc tại văn phòng (phát triển phần mềm). Admin/HR: chị Lan (Trưởng phòng HCNS). |
| Nhân viên của A | Anh Minh (mã NV `AP0123`, ăn mặn), chị Hoa (`AP0456`, ăn chay). |
| NCC F | Công ty Suất ăn Phúc Lộc, có bếp trung tâm **B01** tại Phường Tân Mỹ, TP.HCM, năng lực từ 50 đến 1.500 suất/ngày. Quản lý: anh Tâm. Tài xế giao hàng là nhân viên của F. |
| Quản trị nền tảng | Đội vận hành và hỗ trợ của nền tảng. |
| Khách (Guest) | Người chưa đăng nhập: xem trang giới thiệu, tìm kiếm NCC, đăng ký tài khoản. |

Ở giai đoạn 1 (ADR-006), mọi thao tác của F trên hệ thống, dù do anh Tâm, chị Mai (bếp) hay tài xế thực hiện, đều dùng **một tài khoản Admin NCC** của F. Mọi nhân viên của A đều có email và tự đăng nhập để đặt món.

## 3. Tổng quan các giai đoạn

| GĐ | Giai đoạn | Actor chính | UC |
|---|---|---|---|
| 1 | Tham gia nền tảng | Guest, NCC, Quản trị | UC-01, UC-02, UC-03, UC-06, UC-41, UC-42 · giai đoạn 2: UC-05, UC-09 |
| 2 | NCC chuẩn bị dữ liệu: hồ sơ, ngân hàng món, gói suất mẫu & cơ cấu suất | NCC | UC-11, UC-25, UC-28, UC-16 |
| 3 | Tìm kiếm & kết nối hợp tác | Doanh nghiệp, NCC | UC-12, UC-13, UC-14 · giai đoạn 2: UC-15 |
| 4 | Báo giá & xác nhận bảng giá | NCC, Doanh nghiệp | UC-16, UC-17 |
| 5 | Lập & xác nhận hợp đồng | NCC, Doanh nghiệp | UC-18, UC-19 · giai đoạn 2: UC-20 |
| 6 | Tạo tài khoản nhân viên, phân quyền Admin | Doanh nghiệp | UC-04 |
| 7 | Thiết lập khung thực đơn: ca, thực đơn phục vụ (gắn gói), món mặc định | NCC | UC-26, UC-27 |
| 8 | Lập và công bố thực đơn tuần | NCC | UC-29 · giai đoạn 2: UC-30 |
| 9 | Nhân viên đặt món | Nhân viên | UC-32 · giai đoạn 2: UC-33 |
| 10 | Chốt đơn | Hệ thống | UC-34 · giai đoạn 2: UC-35, UC-36, UC-31 |
| 11 | Giao nhận | NCC, Doanh nghiệp | UC-37, UC-38 · giai đoạn 2: UC-39, UC-40 |
| 12 | Đối soát & thanh toán theo kỳ (Ngày/Tuần/Tháng/Quý) | Doanh nghiệp, NCC | UC-22 |
| 13 | Hỗ trợ & xử lý vi phạm | Doanh nghiệp, NCC, Quản trị | giai đoạn 2: UC-07, UC-08 |
| 14 | Hết hạn, chấm dứt hợp đồng | Hệ thống, NCC, Doanh nghiệp | UC-21 · giai đoạn 2: gia hạn bằng phụ lục (UC-20) |
| 15 | Báo cáo & thống kê | NCC, Doanh nghiệp, Quản trị | giai đoạn 2: UC-23, UC-24, UC-10 |

Danh sách đầy đủ 42 UC theo 5 nhóm, kèm cột giai đoạn: `analysis/use-cases.md`. Giai đoạn 1 gồm 26 UC (ADR-006 và Q-61).

## 4. Kịch bản chi tiết

> **Quy ước thông báo** (Q-43, Q-71). Mọi chỗ trong kịch bản ghi "gửi thông báo" hay "gửi email" đều đi theo **2 kênh**: **email**, và **thông báo trong hệ thống** (biểu tượng chuông, có danh sách đã đọc / chưa đọc).
>
> - **Người nhận theo vai trò**: thông báo "cho A" gửi tới **mọi Admin đang hoạt động** của A; thông báo "cho F" gửi tới tài khoản Admin NCC của F; thông báo cho nhân viên chỉ gửi tới người liên quan. Thông báo gửi nhân viên **không bao giờ chứa giá** (Q-46).
> - Email tài khoản (kích hoạt, đặt mật khẩu, đặt lại mật khẩu, khóa doanh nghiệp) **chỉ gửi email**, vì người nhận chưa hoặc không còn đăng nhập được.
> - Giai đoạn 1 không có tùy chọn tắt email.
> - Thông báo được ghi vào **hàng đợi thông báo** trong cùng giao dịch nghiệp vụ. Mỗi thông báo có khóa duy nhất (sự kiện, đối tượng, người nhận), nên tác vụ chạy lại hay chạy bù không gửi trùng. Một tác vụ riêng gửi email, thử lại tối đa 5 lần rồi đánh dấu lỗi. **Lỗi gửi email không làm hỏng nghiệp vụ**; thông báo trong hệ thống luôn có.
> - Danh sách sự kiện thông báo của giai đoạn 1: **bảng ở cuối mục 4**.

### GĐ1. Tham gia nền tảng

**Doanh nghiệp đăng ký** (UC-01). Ngày 01/10/2026, chị Lan chọn đăng ký tài khoản "Dành cho công ty" và khai:

- tên pháp lý, mã số thuế, **địa chỉ công ty** (tầng 8, tòa nhà Tân Thuận Tower, số 12 đường Tân Thuận Đông, Phường Tân Thuận, TP.HCM);
- quy mô nhân sự, người liên hệ, email, số điện thoại.

Địa chỉ công ty là **giá trị mặc định** cho địa chỉ giao hàng khi lập hợp đồng. Địa chỉ giao hàng chính thức nằm trong **hợp đồng** (GĐ5).

Mọi địa chỉ trong hệ thống dùng **đơn vị hành chính 2 cấp** (Tỉnh/Thành phố → Phường/Xã), theo cấu trúc áp dụng từ 01/07/2025. Phường/Xã chọn từ **danh mục của hệ thống** (giai đoạn 1 là dữ liệu khởi tạo sẵn; quản trị nền tảng quản lý danh mục ở UC-09, giai đoạn 2), không gõ tự do, để so khớp được với khu vực giao của NCC.

**Một email chỉ có một tài khoản** trên toàn nền tảng, không phân biệt tổ chức (Q-45), áp dụng cho doanh nghiệp, NCC và quản trị nền tảng. Nếu email đã được dùng ở bất kỳ tổ chức nào, hệ thống chặn đăng ký hoặc tạo tài khoản. Email **không đổi được** sau khi tạo tài khoản (Q-72). Tài khoản bị vô hiệu hóa vẫn giữ email của mình để lưu lịch sử; ví dụ anh Minh nghỉ ở An Phát rồi sang Cơ khí Bình Minh thì Bình Minh tạo tài khoản cho anh bằng một email khác.

**Mã số thuế** (Q-44, sửa bởi Q-60):

- MST gồm **10 chữ số**, hoặc 10 chữ số kèm **hậu tố 3 chữ số** (MST chi nhánh). Hệ thống lưu dạng chuẩn hóa, không dấu cách. Mỗi MST, kể cả MST chi nhánh, là **một tổ chức độc lập**; giai đoạn 1 không liên kết công ty mẹ với chi nhánh.
- MST là duy nhất **theo loại tổ chức**: một MST có tối đa một doanh nghiệp và một NCC. Một pháp nhân vừa bán suất ăn vừa mua suất ăn cho nhân viên của mình thì đăng ký hai tài khoản, mỗi loại một tài khoản.
- Ràng buộc duy nhất chỉ tính các tổ chức **đã kích hoạt** và không bị khóa: doanh nghiệp đang `DISABLED` (UC-42) không được tính, để bên đúng đăng ký lại sau khi quản trị khóa tổ chức đăng ký sai (Q-75). Bản ghi tổ chức chỉ được tạo khi người đăng ký bấm link kích hoạt, và lúc đó hệ thống kiểm tra lại MST trong cùng giao dịch. Nếu MST đã có tổ chức cùng loại, hệ thống chặn và hướng dẫn liên hệ quản trị nền tảng để xác minh quyền sở hữu.
- Nếu MST đang có một bản đăng ký chờ kích hoạt, hệ thống báo "Mã số thuế đang chờ kích hoạt" và cho gửi lại link tới email đã khai (hiển thị che một phần, vd l\*\*\*@anphat.vn). Bản đăng ký chưa kích hoạt quá **7 ngày** thì tự hủy.

Hệ thống gửi email kích hoạt. Sau khi kích hoạt, chị Lan là **Admin doanh nghiệp** và dùng được ngay. Doanh nghiệp không cần duyệt, vì doanh nghiệp là bên mua.

Vì Admin đồng thời là nhân viên, khi kích hoạt hệ thống tạo luôn **hồ sơ nhân viên** cho chị Lan với **mã NV tạm** `ADMIN-01` và phòng ban **"Chưa phân loại"** (Q-62). Lần đăng nhập đầu, hệ thống nhắc chị cập nhật mã NV và phòng ban. Mã còn tạm thì chị vẫn đặt món được, như nhân viên thử việc (GĐ6).

**Nhiều Admin doanh nghiệp** (Q-33):

- Admin nâng một nhân viên lên **Admin** hoặc hạ quyền Admin. Ví dụ: chị Lan nâng anh Quang (nhân viên HR) lên Admin để cùng quản lý.
- Doanh nghiệp luôn phải còn **ít nhất 1 Admin** đang hoạt động. Hệ thống không cho hạ quyền hay vô hiệu hóa Admin cuối cùng.
- Admin **đồng thời là nhân viên**, nên đặt món được như mọi nhân viên khác.

**Trạng thái và khóa doanh nghiệp** (UC-42, Q-61). Quản trị nền tảng khóa một doanh nghiệp khi phát hiện tài khoản giả mạo, hoặc khi tranh chấp mã số thuế đã được xác minh: quản trị khóa tổ chức đăng ký sai, rồi bên đúng đăng ký lại.

- Chỉ khóa được doanh nghiệp **không có hợp đồng chưa kết thúc** (từ `DRAFT` tới `TERMINATING`). Khóa doanh nghiệp đang có hợp đồng thuộc giai đoạn 2, cùng với xử lý vi phạm (UC-08).
- Khi khóa, quản trị bắt buộc ghi **lý do**. Hệ thống gửi email cho mọi Admin của doanh nghiệp. Mọi tài khoản của doanh nghiệp không đăng nhập được, và các phiên đang mở bị thu hồi ngay (Q-64). Lời mời hợp tác đang chờ của doanh nghiệp chuyển `CANCELLED` (Q-73).
- Quản trị **mở khóa** thì doanh nghiệp trở lại `ACTIVE`; các tài khoản đăng nhập lại được với trạng thái như trước khi khóa. Nếu mã số thuế của doanh nghiệp đã thuộc một doanh nghiệp khác đang hoạt động thì không mở khóa được. Email của các tài khoản thuộc doanh nghiệp bị khóa vẫn bị giữ, không dùng để đăng ký tài khoản khác (Q-45, Q-75).

| Trạng thái doanh nghiệp | Ý nghĩa |
|---|---|
| `ACTIVE` | Đang hoạt động |
| `DISABLED` | Bị quản trị nền tảng khóa, có lý do; mọi tài khoản không đăng nhập được |

**Phiên đăng nhập và quyền** (Q-64):

- Nâng hoặc hạ quyền Admin, vô hiệu hóa tài khoản và khóa doanh nghiệp **có hiệu lực ngay**: mỗi yêu cầu kiểm tra lại trạng thái tài khoản, trạng thái tổ chức và vai trò, hoặc hệ thống thu hồi mọi phiên của người đó.
- Phiên đăng nhập hết hạn sau **30 phút không thao tác**.
- Tài khoản quản trị nền tảng được tạo bằng **dữ liệu khởi tạo**; giai đoạn 1 thêm hoặc khóa tài khoản quản trị thủ công, không có màn hình quản lý. Quản trị thuộc một tổ chức nền tảng riêng; chỉ các màn hình quản trị mới đọc dữ liệu của nhiều tổ chức (ADR-001).

**NCC đăng ký** (UC-02, UC-06, Q-07). Anh Tâm đăng ký tài khoản "Nhà cung cấp" và khai thông tin pháp lý, mã số thuế, địa chỉ bếp, kèm **giấy chứng nhận đăng ký kinh doanh**. Quy tắc mã số thuế và kích hoạt giống doanh nghiệp (Q-60).

- Sau khi kích hoạt, NCC ở trạng thái *Chờ xác minh*. NCC đăng nhập và chuẩn bị dữ liệu được (hồ sơ, ngân hàng món, bảng giá mẫu), nhưng **chưa hiện trên trang tìm kiếm**.
- **Bếp** (Q-63). Địa chỉ bếp khai khi đăng ký tạo thành bếp đầu tiên của F (mã B01). Giai đoạn 1 mỗi NCC có **đúng một bếp**; dữ liệu vẫn lưu dạng danh sách bếp để mở rộng sau. NCC sửa thông tin bếp trong hồ sơ (UC-11). Nhiều bếp và chọn bếp phục vụ cho từng hợp đồng thuộc giai đoạn 2 (xem `scenario-phase2.md`).
- Quản trị nền tảng kiểm tra thông tin pháp lý (mã số thuế, đăng ký kinh doanh) rồi chuyển sang *Đã xác minh*. Nếu từ chối, quản trị ghi rõ lý do để NCC bổ sung và gửi lại.
- Mỗi lần NCC gửi hồ sơ là một **lần gửi xác minh** có trạng thái riêng (Q-65): `SUBMITTED` (gửi lần đầu, chờ xét), `NEEDS_INFO` (quản trị từ chối, kèm lý do), `RESUBMITTED` (NCC đã bổ sung và gửi lại), `VERIFIED` (quản trị bấm "Xác minh"; NCC cũng chuyển `VERIFIED`, Q-85). Trạng thái của NCC vẫn là `PENDING_VERIFICATION` cho tới khi được xác minh. Danh sách chờ xét của quản trị chỉ hiện các lần gửi `SUBMITTED` và `RESUBMITTED`, sắp theo ngày gửi gần nhất.
- **Giấy chứng nhận ATTP** (Q-26) là **file đính kèm tùy chọn**, kèm ngày hết hạn:
  - không bắt buộc khi đăng ký hay xác minh, và **không ảnh hưởng tới vận hành**;
  - chỉ làm tăng **uy tín**: hồ sơ có nhãn "Có chứng nhận ATTP";
  - khi giấy hết hạn thì nhãn tự ẩn, NCC vẫn hoạt động bình thường. Nhãn được tính lúc hiển thị: giấy còn hiệu lực hết ngày hết hạn (Q-76).

**Tài khoản NCC** (ADR-006). Ở giai đoạn 1, người đăng ký (anh Tâm) là tài khoản **Admin NCC** duy nhất của F và làm mọi chức năng phía NCC: hồ sơ, món, gói suất, bảng giá, hợp đồng, thực đơn, giao hàng và ghi nhận thanh toán. Tài khoản nhân viên NCC có phân quyền Quản lý / Bếp / Giao hàng (UC-05) thuộc giai đoạn 2 (xem `scenario-phase2.md`).

| Trạng thái tài khoản NCC | Ý nghĩa |
|---|---|
| `PENDING_VERIFICATION` | Đã đăng ký, chưa được công khai |
| `VERIFIED` | Đã xác minh, hiện trên trang tìm kiếm |
| `WARNED` | Đang bị cảnh báo (GĐ13), vẫn hoạt động |
| `SUSPENDED` | Tạm khóa: ẩn khỏi tìm kiếm, không nhận lời mời hay hợp đồng mới |
| `DISABLED` | Vô hiệu hóa vĩnh viễn |

Ở giai đoạn 1 chỉ dùng `PENDING_VERIFICATION` và `VERIFIED`; ba trạng thái còn lại thuộc xử lý vi phạm (UC-08, giai đoạn 2).

**Tài khoản cá nhân và thông báo** (UC-41, Q-72, Q-73). Mọi người dùng đã đăng nhập (Admin doanh nghiệp, nhân viên, NCC, quản trị nền tảng) đều có trang tài khoản cá nhân:

- Xem và sửa **họ tên, số điện thoại** của mình. **Email không đổi được** (Q-72): nhân viên muốn dùng email khác thì Admin doanh nghiệp vô hiệu hóa tài khoản cũ và tạo tài khoản mới với email mới. Tài khoản Admin NCC không đổi được email.
- **Đổi mật khẩu**: nhập mật khẩu hiện tại và mật khẩu mới.
- **Quên mật khẩu** (từ trang đăng nhập): người dùng nhập email. Hệ thống luôn báo "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.", để không lộ email nào đã đăng ký. Link đặt lại có hiệu lực 24 giờ và chỉ dùng một lần.
- **Danh sách thông báo** trong hệ thống: mới nhất ở trên, đánh dấu đã đọc từng thông báo hoặc tất cả; biểu tượng chuông hiện số thông báo chưa đọc. Bấm vào thông báo thì mở đúng đối tượng liên quan (bảng giá, hợp đồng, đơn hàng, bảng kê).

### GĐ2. NCC chuẩn bị dữ liệu

**Hồ sơ công khai** (UC-11, Q-01). F khai hồ sơ hiển thị trên trang tìm kiếm. Hồ sơ có hai mức hiển thị.

*Thẻ kết quả tìm kiếm:*

| Trường | Ví dụ |
|---|---|
| Tên, ảnh đại diện | Suất ăn Phúc Lộc |
| Nhãn xác minh | Đã xác minh (Q-07) |
| Khu vực giao | TP.HCM: Phường Tân Thuận, Tân Mỹ, Tân Hưng, Xã Nhà Bè (chọn từ danh mục Phường/Xã) |
| Năng lực | 50 – 1.500 suất/ngày (năng lực NCC tự khai báo) |
| Loại hình | Suất công nghiệp · có mặn và chay |
| Ca phục vụ được | Trưa, Chiều |
| Khoảng giá tham khảo | 35.000 – 45.000đ/suất, lấy từ giá mẫu của các gói |

*Hồ sơ chi tiết* (khi bấm vào một NCC):

| Nhóm | Nội dung |
|---|---|
| Thông tin doanh nghiệp | Tên pháp lý, mã số thuế, địa chỉ bếp, liên hệ công việc |
| Năng lực phục vụ | Sản lượng, khu vực giao, các ca, thời gian cần để chuẩn bị đơn (giai đoạn 1 mỗi NCC một bếp, Q-63) |
| **Gói mẫu kèm giá tham khảo** | Các gói trong bảng giá mẫu (G00001 – G00003), gồm cơ cấu suất chi tiết (phần, nhóm món kèm loại Món chính hoặc Món phụ và số lượng chọn, từng cơ cấu món) và giá mẫu. Doanh nghiệp so sánh được suất của các NCC gồm những gì. Có ghi chú: *"Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận."* |
| Thực đơn mẫu | Ảnh suất ăn, ví dụ thực đơn một tuần |
| Chất lượng & tuân thủ | Trạng thái và ngày xác minh. Giấy chứng nhận ATTP nếu NCC có đính kèm (ngày cấp / hết hạn), hiện thành nhãn uy tín |

Guest xem được thẻ kết quả và hồ sơ chi tiết. Muốn gửi lời mời hợp tác thì phải đăng ký tài khoản doanh nghiệp.

**Ngân hàng món ăn** (UC-25). F khai báo các món trong ngân hàng. Mỗi món gồm mã, tên, các nhóm món, mô tả và ảnh (tùy chọn), cùng trạng thái đang dùng hoặc ngừng sử dụng. Giai đoạn 1 chỉ quản lý món; **danh mục nguyên liệu và định lượng** (lượng nguyên liệu cho 1 phần, dùng để tính nguyên liệu cần mua ở UC-35) thuộc giai đoạn 2 (Q-42, cập nhật 13/11/2026; xem `scenario-phase2.md`).

| Mã | Món | Nhóm món |
|---|---|---|
| M00001 | Thịt kho tàu | Món mặn |
| M00002 | Cá basa sốt cà | Món mặn |
| M00003 | Gà chiên nước mắm | Món mặn |
| M00004 | Đậu hũ sốt nấm đông cô | Món chay |
| M00005 | Cơm trắng | Cơm |
| M00006 | Canh chua cá lóc | Canh |
| M00007 | Rau muống xào tỏi | Xào; Xào chay |
| M00008 | Chuối chín | Tráng miệng |
| M00009 | Sữa chua | Tráng miệng |
| M00010 | Canh rau củ chay | Canh; Canh chay |

Quy tắc:

- Mã món do hệ thống cấp khi lưu, gồm chữ M và số thứ tự 5 chữ số theo dãy riêng của từng NCC (vd M00001); mã không sửa được và không tái sử dụng, kể cả khi món bị xóa (Q-91).
- **Danh mục nhóm món** (Q-58): NCC tự quản lý danh mục nhóm món, chỉ có tên, không có mã; tên nhóm là duy nhất trong một NCC (Q-91). Khi NCC được tạo, hệ thống khởi tạo sẵn bộ mặc định: Món mặn, Món chay, Cơm, Canh, Canh chay, Xào, Xào chay, Tráng miệng; NCC thêm, sửa tên hoặc ngừng dùng được. Ngừng dùng một nhóm chỉ có nghĩa là nhóm đó không chọn được cho cơ cấu suất mới và không gắn được cho món mới; các gói, bảng giá và thực đơn đang dùng nhóm giữ nguyên (Q-59).
- Mỗi món thuộc **một hoặc nhiều** nhóm món. Nhóm món dùng để lọc món khi điền thực đơn tuần: một dòng chỉ nhận món thuộc nhóm món của dòng đó. Món chưa được gắn nhóm nào thì không chọn được khi điền thực đơn.
- **Sửa nhóm món của một món** (Q-59). Thêm nhóm cho món luôn được. Bỏ một nhóm khỏi món thì bị **chặn** nếu món đang nằm ở ô thực đơn tuần có ngày phục vụ từ hôm nay trở đi thuộc nhóm đó, hoặc đang là món mặc định của cơ cấu món thuộc nhóm đó; hệ thống liệt kê các chỗ đang dùng để Bếp đổi món trước. Ô của các ngày đã qua là lịch sử, không bị ảnh hưởng. Ví dụ: M00009 Sữa chua đang ở dòng Tráng miệng 3 các ngày 02/11 → 07/11 và là món mặc định của Tráng miệng 3, Tráng miệng 4, nên chị Mai không bỏ được nhóm Tráng miệng khỏi M00009 cho tới khi đổi món ở các chỗ đó.
- Nhóm món chay riêng (Món chay, Canh chay, Xào chay) dùng cho phần chay, để không lọt món mặn vào suất chay. Món dùng được cho cả hai thì gắn cả hai nhóm, vd M00007 thuộc Xào và Xào chay.
- Món đã được dùng trong thực đơn tuần thì **không xóa được**, chỉ *ngừng sử dụng* được. Ngừng sử dụng thì món không chọn được cho thực đơn mới, nhưng lịch sử vẫn giữ. Món ngừng sử dụng không bị gỡ khỏi các ô đã điền; hệ thống liệt kê các ô từ hôm nay trở đi và các thực đơn phục vụ đang dùng món làm món mặc định để NCC tự đổi (Q-80).

**Gói suất mẫu & cơ cấu suất** (UC-28) **và bảng giá mẫu** (UC-16). Trong suất ăn công nghiệp, giá được tính **theo suất (gói)**, không tính theo từng món (Q-06). Mỗi gói gồm hai thành phần:

- **Cơ cấu suất** (cơ cấu cam kết): cấu trúc **chi tiết** của một suất mà NCC cam kết với khách hàng, gồm các phần, các nhóm món của từng phần và từng dòng món (cơ cấu món).
- **Đơn giá**.

**Cơ cấu suất chỉ khai một lần, trong gói** (Q-53). Anh Tâm khai cơ cấu khi lập gói mẫu (giai đoạn 1 dùng tài khoản Admin NCC của F). Thực đơn phục vụ và thực đơn tuần **dùng lại** cơ cấu của gói, không khai lại. Lý do: trong thực tế, định suất (vd "cơm, 1 món mặn chọn 1 trong 2, canh, tráng miệng") là **cam kết thương mại**, được thương lượng cùng với giá; bếp chỉ xoay vòng món hằng ngày theo định suất đó.

Cấu thành của cơ cấu suất (Q-58, theo mô hình tham khảo CaterSoft):

- Mỗi gói có một hoặc nhiều **cơ cấu phần**. Ví dụ: Phần mặn, Phần chay.
- Mỗi phần gồm các **yêu cầu nhóm món**. Mỗi yêu cầu nhóm món gồm:
  - **Nhóm món**: chọn từ danh mục nhóm món của NCC (vd Món mặn, Canh). Trong một phần, mỗi nhóm món chỉ xuất hiện một lần.
  - **Loại món**: **Món chính** hoặc **Món phụ**. Mỗi phần có **đúng một** nhóm món loại Món chính; số nhóm món loại Món phụ không giới hạn. Loại món không quyết định việc chọn món (Q-74); loại món dùng để hiển thị (cột Món chính, Món phụ), để ghi dòng đơn theo món chính và để ẩn phần khi phần không còn món chính (Q-55).
  - **Số lượng chọn**: số món tối đa nhân viên được chọn trong nhóm, áp dụng cho cả Món chính lẫn Món phụ (xem bên dưới).
  - Danh sách **cơ cấu món**: ít nhất một, đều thuộc nhóm món của yêu cầu đó.
- **Cơ cấu món** là một mục trong **danh mục cơ cấu món** của NCC (vd "Món mặn 1", "Canh 1"). Mỗi mục thuộc đúng một nhóm món và có một tên hiển thị. Mục đã được dùng thì không xóa, chỉ ngừng dùng; mục đã ngừng không được tái sử dụng cho nghĩa khác.
- Mỗi cơ cấu món trong một phần là **một dòng** trên thực đơn tuần. Khi điền thực đơn tuần, F chỉ chọn được món **thuộc nhóm món của dòng**, nên không thể thay canh bằng một món tráng miệng mà vẫn giữ giá.
- **Số lượng chọn** (Q-11, sửa bởi Q-74) có ở **mọi** yêu cầu nhóm món, không phân biệt Món chính hay Món phụ. Giá trị n mặc định là **1**, với 1 ≤ n ≤ k (k là số cơ cấu món của nhóm):
  - n nhỏ hơn k: nhân viên chọn **từ 1 tới n** món trong nhóm. Nhóm có lựa chọn, kể cả nhóm Món phụ, bắt buộc chọn ít nhất 1 món.
  - n bằng k: mọi món trong nhóm tự động **đi kèm**, nhân viên không phải chọn. Nhóm chỉ có một cơ cấu món luôn thuộc trường hợp này.
  - **Tránh đổi nghĩa gói vì giá trị mặc định**: khi khai gói, mỗi nhóm hiện rõ nghĩa của n (vd "Chọn 1 trong 2", "Đi kèm cả 2"). Khi thêm cơ cấu món vào một nhóm đã có, hệ thống hỏi F giữ hay đổi n, vì cùng n = 1 nhưng nhóm có một cơ cấu món nghĩa là đi kèm, còn nhóm có hai cơ cấu món nghĩa là chọn 1 trong 2. Bảng giá và màn hình so sánh phiên bản (UC-17) ghi nghĩa này để A xác nhận.
  - Thêm hoặc bớt cơ cấu món (vd ở phiên bản bảng giá mới) mà làm n lớn hơn k thì phải sửa n mới lưu được.

**Nhận diện "cùng một dòng"** (Q-58). Cơ cấu suất được chép từ gói mẫu sang bảng giá của từng doanh nghiệp và sang từng phiên bản (GĐ4). Để các bản chép vẫn nhận ra nhau, mỗi dòng được nhận diện bằng cặp **(mã gói, cơ cấu món)**:

- Một cơ cấu món chỉ xuất hiện **một lần** trong một gói.
- Mã gói do hệ thống cấp khi lưu gói mẫu, gồm chữ G và số thứ tự 5 chữ số theo dãy riêng của từng NCC (vd G00001); mã không sửa được và không tái sử dụng. Gói chép vào bảng giá giữ mã của gói mẫu (Q-91).
- Gói mẫu đã có trong bảng giá mẫu hoặc đã được chép vào bảng giá riêng thì không xóa được, chỉ ngừng dùng (`INACTIVE`); gói ngừng dùng không hiện trên hồ sơ và không được chép vào bảng giá mới. Gói chưa từng được dùng thì xóa được (Q-76).
- Tự cập nhật cơ cấu khi có phiên bản bảng giá mới (Q-53, GĐ8), chép thực đơn tuần sang khách hàng khác (Q-38, giai đoạn 2) và so sánh hai phiên bản bảng giá (UC-17) đều khớp dòng theo cặp này.
- Đổi tên hiển thị của cơ cấu món không ảnh hưởng việc khớp. Muốn đổi nhóm món của một dòng thì bỏ cơ cấu món cũ và thêm một cơ cấu món khác.

**Giá gắn với cơ cấu, không gắn với món** (Q-21):

- Món trong từng dòng **đổi hằng ngày** mà cơ cấu giữ nguyên thì giá **không đổi**. NCC tự cân đối chi phí giữa các món trong tuần.
- Ngày nào cần **cấu trúc khác** (vd bữa cải thiện Thứ Sáu nhiều món hơn) thì dùng **một gói khác** có cơ cấu và giá riêng.

F lập sẵn **bảng giá mẫu**:

| Mã gói | Gói suất | Cơ cấu suất (tóm tắt) | Giá mẫu |
|---|---|---|---|
| G00001 | Suất thường | Mặn: món chính chọn tối đa 1 trong 2 + cơm, canh, tráng miệng · Chay: 1 chính + cơm, xào, tráng miệng | 35.000đ |
| G00002 | Suất tăng cường | Như G00001, mỗi phần thêm 1 tráng miệng | 40.000đ |
| G00003 | Suất cải thiện | Mặn: 2 chính (đi kèm cả 2) + cơm, canh, xào, tráng miệng · Chay: 1 chính + cơm, canh, xào, tráng miệng | 45.000đ |

Danh mục cơ cấu món của F dùng cho ba gói mẫu: Món mặn 1, Món mặn 2 (nhóm Món mặn); Món chay 1 (Món chay); Cơm 1, Cơm 2 (Cơm); Canh 1 (Canh); Canh chay 1 (Canh chay); Xào 1 (Xào); Xào chay 1 (Xào chay); Tráng miệng 1 → Tráng miệng 4 (Tráng miệng).

*Cơ cấu suất G00001 – Suất thường:*

| Cơ cấu phần | Nhóm món | Loại món | Cơ cấu món | Số lượng chọn |
|---|---|---|---|---|
| Phần mặn | Món mặn | Món chính | Món mặn 1 · Món mặn 2 | **1: chọn 1 trong 2** |
| | Cơm | Món phụ | Cơm 1 | 1: đi kèm |
| | Canh | Món phụ | Canh 1 | 1: đi kèm |
| | Tráng miệng | Món phụ | Tráng miệng 1 | 1: đi kèm |
| Phần chay | Món chay | Món chính | Món chay 1 | 1: đi kèm |
| | Cơm | Món phụ | Cơm 2 | 1: đi kèm |
| | Xào chay | Món phụ | Xào chay 1 | 1: đi kèm |
| | Tráng miệng | Món phụ | Tráng miệng 2 | 1: đi kèm |

*Cơ cấu suất G00002 – Suất tăng cường:* như G00001. Riêng nhóm Tráng miệng của **cả hai phần** có thêm một cơ cấu món (Tráng miệng 3 ở phần mặn, Tráng miệng 4 ở phần chay), nên mỗi phần có 2 món tráng miệng đi kèm: số lượng chọn của nhóm Tráng miệng là **2: đi kèm cả 2**. Nếu anh Tâm để giá trị mặc định 1 thì G00002 thành "chọn 1 trong 2 tráng miệng", không còn là suất thêm món; vì vậy hệ thống hỏi lại số lượng chọn khi anh thêm Tráng miệng 3 và Tráng miệng 4 (Q-74).

*Cơ cấu suất G00003 – Suất cải thiện:*

| Cơ cấu phần | Nhóm món | Loại món | Cơ cấu món | Số lượng chọn |
|---|---|---|---|---|
| Phần mặn | Món mặn | Món chính | Món mặn 1 · Món mặn 2 | **2: đi kèm cả 2** |
| | Cơm · Canh · Xào · Tráng miệng | Món phụ | Cơm 1 · Canh 1 · Xào 1 · Tráng miệng 1 | 1: đi kèm |
| Phần chay | Món chay | Món chính | Món chay 1 | 1: đi kèm |
| | Cơm · Canh chay · Xào chay · Tráng miệng | Món phụ | Cơm 2 · Canh chay 1 · Xào chay 1 · Tráng miệng 2 | 1: đi kèm |

Ở bảng G00003, dòng "Cơm · Canh · Xào · Tráng miệng" là bốn yêu cầu nhóm món loại Món phụ, mỗi nhóm có một cơ cấu món và số lượng chọn 1 (đi kèm), được gộp lại cho gọn.

### GĐ3. Tìm kiếm & kết nối hợp tác

**Tìm kiếm** (UC-12). Ngày 02/10, chị Lan tìm NCC. Trang tìm kiếm **chỉ hiện NCC `VERIFIED`** (Q-07) và có các bộ lọc:

| Bộ lọc | Giá trị chị Lan chọn |
|---|---|
| Khu vực giao (Phường/Xã) | Phường Tân Thuận (mặc định lấy từ địa chỉ công ty, đổi được) |
| Năng lực tối đa ≥ | 70 suất/ngày |
| Loại hình | Có suất chay |
| Ca phục vụ | Trưa |
| Giá gói thấp nhất ≤ | 40.000đ |

Trang tìm kiếm có thêm ô tìm theo tên NCC (tên hiển thị hoặc tên pháp lý, không phân biệt chữ hoa, chữ thường và dấu); khi có từ khóa, hệ thống bỏ bộ lọc khu vực mặc định. Nhờ vậy, doanh nghiệp đã gọi điện trước với NCC tìm thẳng được hồ sơ của NCC đó (Q-76).

Kết quả sắp xếp được theo giá tham khảo, tính bằng giá mẫu thấp nhất của NCC; bằng nhau thì xếp theo tên hiển thị. Chỉ NCC đã khai đủ thông tin bắt buộc của hồ sơ mới được hiển thị; NCC chưa có gói nào trong bảng giá mẫu ghi "Chưa có giá tham khảo", không khớp bộ lọc giá và xếp cuối khi sắp theo giá (Q-76). Chị mở hồ sơ chi tiết của F để xem các gói mẫu kèm giá tham khảo, thực đơn mẫu và nhãn ATTP (nếu có).

**Liên hệ hợp tác.** Doanh nghiệp liên hệ NCC theo **một trong hai cách**. Mọi trao đổi chi tiết (số suất, ca, ngân sách, ngày bắt đầu) đều diễn ra **ngoài hệ thống**. Hệ thống chỉ ghi nhận từ khi phát sinh **bảng giá** và **hợp đồng**.

1. **Gọi điện hoặc email trực tiếp** cho NCC, dùng thông tin liên hệ trên hồ sơ công khai.
2. **Gửi lời mời hợp tác** trên hệ thống (UC-13, Q-05). Đây là một form liên hệ ngắn:

   | Trường | Ví dụ |
   |---|---|
   | Thông tin doanh nghiệp | Tự điền từ hồ sơ của A |
   | Người liên hệ | Chị Lan – 0909 xxx xxx – lan@anphat.vn |
   | Yêu cầu kèm theo | Ô chọn: Gửi thực đơn mẫu; Gửi bảng giá |
   | Lời nhắn | Lời chào, giới thiệu nhu cầu |

   Hệ thống lưu lời mời và gửi email thông báo cho F. Các ô "Gửi thực đơn mẫu", "Gửi bảng giá" chỉ được lưu và hiển thị cho F; hệ thống không tạo việc cần làm và không nhắc (Q-76).

**NCC phản hồi lời mời** (UC-14, Q-08). Anh Tâm xem lời mời và liên hệ chị Lan ngoài hệ thống. Sau đó anh bấm **Chấp nhận** trên hệ thống, hoặc **Từ chối** kèm lý do nếu không phù hợp.

**NCC mời doanh nghiệp kết nối** (UC-15, Q-27), kèm bảng giá và link đăng ký, thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, quan hệ hợp tác chỉ được tạo theo **một chiều**: doanh nghiệp gửi lời mời (UC-13) và NCC chấp nhận (UC-14).

Quy tắc (phần giai đoạn 1 của Q-27):

- Chỉ khi quan hệ hợp tác đang `ACTIVE`, F mới gửi được bảng giá và hợp đồng.
- Mỗi cặp doanh nghiệp – NCC chỉ có **1 lời mời đang chờ** tại một thời điểm.
- Lời mời **không có thời hạn** và chờ tới khi NCC phản hồi. Doanh nghiệp được **hủy** lời mời đang chờ (Q-49).

| Trạng thái lời mời hợp tác | Ý nghĩa |
|---|---|
| `SENT` | Đã gửi, bên nhận chưa xem |
| `VIEWED` | Bên nhận đã xem |
| `ACCEPTED` | Bên nhận đồng ý; tạo quan hệ hợp tác, mở bước báo giá |
| `DECLINED` | Bên nhận từ chối (có lý do) |
| `CANCELLED` | Bên gửi hủy yêu cầu khi bên nhận chưa phản hồi, hoặc doanh nghiệp bị khóa (Q-61) |

**Quan hệ hợp tác** (Q-66). Khi F chấp nhận lời mời, hệ thống tạo quan hệ hợp tác A–F ở trạng thái `ACTIVE`.

- Mỗi bên được **kết thúc quan hệ** (UC-21) khi giữa hai bên không còn hợp đồng chưa kết thúc (từ `DRAFT` tới `TERMINATING`). Ví dụ năm 2028, sau khi hợp đồng đã hết hạn, A không muốn nhận bảng giá mới của F nữa thì A kết thúc quan hệ.
- Khi kết thúc, quan hệ chuyển `ENDED`; bảng giá đang chờ A xác nhận (`PENDING`) chuyển `CANCELLED`; lịch sử bảng giá, hợp đồng, đơn hàng và bảng kê giữ nguyên; bên kia nhận thông báo.
- Muốn hợp tác lại thì A gửi lời mời mới (UC-13). Lời mời chỉ bị chặn khi hai bên đang có quan hệ `ACTIVE` hoặc đang có lời mời chờ.

| Trạng thái quan hệ hợp tác | Ý nghĩa |
|---|---|
| `ACTIVE` | Đang hợp tác; F gửi được bảng giá và hợp đồng |
| `ENDED` | Một bên đã kết thúc quan hệ; chỉ còn lịch sử |

### GĐ4. Báo giá & xác nhận bảng giá

1. F gửi bảng giá cho A (UC-16). Hệ thống tạo **bảng giá phiên bản 1** riêng cho cặp A–F, chép các gói **kèm cơ cấu suất** từ bảng giá mẫu của F. Trước khi gửi, F chỉnh được giá và cơ cấu cho riêng A (vd A muốn phần chay có canh thay vì món xào). Phiên bản 1 có **ngày áp dụng đề xuất** là 12/10 và ghi chú "Giá đã gồm vận chuyển trong khu vực, chưa gồm VAT".
2. Chị Lan xem bảng giá. Có hai trường hợp:
   - **Đồng ý ngay**: bấm *Xác nhận* (UC-17).
   - **Muốn điều chỉnh**: bấm *Từ chối* kèm lý do (vd "Suất thường đề nghị 33.000đ"). Hai bên thương lượng ngoài hệ thống. F tạo **phiên bản 2** từ phiên bản trước, sửa giá theo mức đã chốt (Suất thường 33.000đ, Suất tăng cường 38.000đ, Suất cải thiện 43.000đ), ghi lý do điều chỉnh rồi gửi lại.
3. A xác nhận phiên bản 2 vào ngày 05/10. Bảng giá **chỉ có giá trị khi A đã xác nhận**. Bước này nhằm tránh việc F nhập sai so với giá đã thương lượng.

Quy tắc (Q-06, Q-18, Q-19):

- Bảng giá tính **theo gói suất**. Đơn giá **đã gồm vận chuyển**. Các khoản khác (VAT, phụ phí) chỉ ghi chú bằng văn bản, không cộng vào tiền phải trả.
- **Ngày hiệu lực thực tế** là ngày áp dụng đề xuất nếu A xác nhận trước ngày đó; nếu A xác nhận vào chính ngày đề xuất hoặc muộn hơn thì là **ngày hôm sau ngày A xác nhận**, kể cả với phiên bản chỉ đổi giá. Ngày này được tính ngay lúc A xác nhận (Q-77). Không áp dụng giá hồi tố.
- Mỗi cặp A và F có tối đa **một phiên bản đang chờ**: phiên bản `PENDING`, hoặc phiên bản `CONFIRMED` chưa tới ngày hiệu lực. Khi đang có phiên bản `PENDING`, F muốn sửa thì thu hồi về nháp; khi đang có phiên bản `CONFIRMED` chờ hiệu lực, F soạn được bản nháp nhưng chỉ gửi được sau khi phiên bản đó có hiệu lực. Mỗi cặp có tối đa một bản nháp; bản mới chép từ phiên bản `CONFIRMED` nếu có, nếu không thì từ phiên bản `ACTIVE` (Q-77).
- Tại một ngày, mỗi cặp A–F có **đúng một** phiên bản đang áp dụng. Khi phiên bản mới có hiệu lực, phiên bản cũ chuyển sang `SUPERSEDED`.
- Gói trong mỗi phiên bản là **bản chép riêng** của gói kèm cơ cấu suất. Phiên bản đổi cơ cấu chỉ sửa bản chép của mình, không làm đổi gói trong bảng giá mẫu hay trong phiên bản khác (Q-84).
- **Đơn giá của đơn hàng lấy theo phiên bản đang áp dụng vào ngày phục vụ**. **Nhân viên không thấy giá** (Q-46): khi đặt món, nhân viên chỉ thấy tên gói. Giá chỉ hiện cho Admin doanh nghiệp và NCC. Khi chốt đơn, đơn giá được lưu cố định vào đơn.
- **Điều chỉnh giá giữa kỳ hợp đồng** (vd giá nguyên liệu tăng): F tạo phiên bản mới, ghi lý do và ngày áp dụng (thường là đầu tháng sau). Nếu A chưa xác nhận, phiên bản cũ vẫn được dùng.
- Giá/phần của thực đơn phục vụ (GĐ7) **không nhập tay**: mỗi thực đơn phục vụ gắn với một **mã gói** trong bảng giá, và giá, cơ cấu được tra theo mã gói và ngày phục vụ (Q-77).
- **Cơ cấu suất là một phần của bảng giá** (Q-53). A xác nhận bảng giá là xác nhận luôn cơ cấu của từng gói. Mọi thay đổi cơ cấu (thêm hoặc bớt cơ cấu món, thêm hoặc bớt nhóm món, đổi số lượng chọn, đổi loại Món chính hoặc Món phụ) đều phải qua **phiên bản bảng giá mới** và A phải xác nhận. NCC không thể bớt món mà vẫn giữ giá.
- Phiên bản có **đổi cơ cấu** chỉ áp dụng cho những ngày **chưa mở đặt món**, vì nhân viên đã đặt theo cơ cấu cũ. Nếu ngày hiệu lực thực tế rơi vào ngày mà ca đã mở đặt món, ngày hiệu lực lùi sang ngày đầu tiên chưa mở. Phiên bản chỉ đổi giá không bị ràng buộc này, vì đơn giá được lưu khi chốt đơn.
- Thêm gói mới (vd Suất lễ Tết) cũng đi qua một phiên bản bảng giá mới. Bỏ một gói được tính là đổi cơ cấu: khi gửi, nếu gói đang gắn với thực đơn phục vụ thì hệ thống cảnh báo F; từ ngày hiệu lực, thực đơn phục vụ của gói đó không còn xuất hiện trong thực đơn tuần (Q-77).
- Khi A xác nhận phiên bản đổi cơ cấu, hệ thống cập nhật ngay cơ cấu của các thực đơn tuần đã khởi tạo cho các ngày từ ngày hiệu lực thực tế trở đi. Tác vụ lúc 00:00 ngày hiệu lực chỉ chuyển trạng thái (Q-77).

| Trạng thái bảng giá | Ý nghĩa |
|---|---|
| `DRAFT` | F đang soạn, hoặc đã thu hồi về nháp |
| `PENDING` | Đã gửi, chờ A xác nhận |
| `REJECTED` | A từ chối (có lý do) |
| `CONFIRMED` | A đã xác nhận, chờ đến ngày hiệu lực |
| `ACTIVE` | Đang áp dụng |
| `SUPERSEDED` | Đã bị thay thế bởi phiên bản mới hơn |
| `CANCELLED` | Quan hệ hợp tác kết thúc khi bảng giá còn chờ A xác nhận (Q-66) |

### GĐ5. Lập & xác nhận hợp đồng

1. Ngày 06/10, F tạo hợp đồng trên hệ thống (UC-18) từ **mẫu hợp đồng** (Q-02).

   **Mẫu hợp đồng.** Nền tảng cung cấp **mẫu mặc định**, đã chia sẵn các điều khoản (giai đoạn 1 là dữ liệu khởi tạo sẵn; quản trị quản lý mẫu ở UC-09, giai đoạn 2). Giai đoạn 1 chỉ dùng mẫu mặc định; NCC lưu **mẫu riêng** để dùng lại là tính năng giai đoạn 2. Mỗi hợp đồng gồm hai phần:

   *Phần A – Dữ liệu*, có cấu trúc, hệ thống tự điền hoặc F nhập. Đây là dữ liệu hệ thống **dùng để vận hành**:

   | Nhóm | Trường | Ví dụ |
   |---|---|---|
   | Định danh | Số hợp đồng, ngày lập | HĐ-2026-0015, 06/10/2026 |
   | Bên A (doanh nghiệp) | Tên pháp lý, MST, địa chỉ trụ sở, liên hệ: tự điền từ hồ sơ. Người đại diện, chức vụ: F nhập, điền sẵn từ hợp đồng gần nhất giữa hai bên (Q-78) | Công ty TNHH Công nghệ An Phát · Ông Trần Văn Phát, Giám đốc |
   | Bên B (NCC) | Như bên A, kèm bếp phục vụ. Tự điền từ hồ sơ | Công ty Suất ăn Phúc Lộc · bếp B01 |
   | Phạm vi | Mỗi **loại bữa** một dòng: ngày phục vụ trong tuần, số suất dự kiến/ngày (tối thiểu, tối đa); đối tượng phục vụ (Q-78) | Trưa, từ Thứ Hai đến Thứ Sáu, từ 50 đến 70 suất; nhân viên của A |
   | Địa chỉ giao hàng | Xem bảng bên dưới | |
   | Thời hạn | Ngày bắt đầu, ngày kết thúc | 12/10/2026 – 11/10/2027 |
   | Thanh toán | Chu kỳ, hạn thanh toán (xem bảng bên dưới) | Tháng · 10 ngày |
   | Chấm dứt | **Số ngày báo trước** khi đơn phương chấm dứt | 30 ngày |
   | Giá | Không nhập số. Hợp đồng ghi câu tham chiếu cố định: *"Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ"* | |

   *Phần B – Điều khoản*, là văn bản lấy từ mẫu, F **sửa được**. Phần B là văn bản tĩnh, được chép vào hợp đồng khi tạo và không có trường trộn; số liệu vận hành chỉ nằm ở Phần A, Phần B dẫn chiếu "theo Phần A". Sửa mẫu không làm thay đổi hợp đồng đã tạo (Q-78):

   | Điều | Nội dung chính |
   |---|---|
   | 1. Đối tượng & phạm vi | Dịch vụ cung cấp suất ăn, đối tượng, địa điểm, thời gian phục vụ |
   | 2. Giá & điều chỉnh giá | Giá theo bảng giá xác nhận trên hệ thống. Điều chỉnh giá bằng phiên bản mới, có lý do, phải được bên A xác nhận; không áp dụng hồi tố |
   | 3. Đặt món, chốt đơn, giao nhận | Thực hiện trên hệ thống; giờ mở và đóng đặt món theo cấu hình ca; bên A xác nhận số thực nhận |
   | 4. Chất lượng & an toàn thực phẩm | Tiêu chuẩn món ăn, định lượng, lưu mẫu, trách nhiệm khi xảy ra sự cố |
   | 5. Giao thiếu, giao sai, giao trễ | Cách xử lý và bồi hoàn (do hai bên thỏa thuận) |
   | 6. Thanh toán | Chu kỳ, hạn theo Phần A; phương thức theo các phương thức thanh toán bên B khai trên hệ thống; đối soát bằng bảng kê |
   | 7. Quyền & nghĩa vụ hai bên | |
   | 8. Gia hạn, chấm dứt | Gia hạn bằng phụ lục; chấm dứt theo thỏa thuận hoặc đơn phương có báo trước (GĐ14) |
   | 9. Giải quyết tranh chấp | |
   | 10. Điều khoản chung | |

   Quy tắc (Q-02):

   - **Số suất dự kiến/ngày (min–max)** chỉ là **thông tin tham khảo** cho hai bên (Q-35). Hệ thống không chặn, không cảnh báo, và không tính tiền theo con số này.
   - Hệ thống **không tự xử lý** các điều khoản văn bản như phạt hay bồi hoàn. Khi có sự cố, hai bên xử lý qua **số suất chấp nhận** khi nhận hàng, **khiếu nại đơn** (giai đoạn 2) và **đối soát bảng kê**.
   - **[Q-31]** Ca ăn trong khung thực đơn (GĐ7) chỉ được tạo cho **loại bữa** có trong phạm vi hợp đồng. Hợp đồng chỉ có bữa Trưa thì F không tạo được ca Tối.

   **Địa chỉ giao hàng** (Q-16). Hệ thống điền sẵn **địa chỉ công ty** của A. F **sửa được** khi lập hợp đồng; A kiểm tra lại khi xác nhận.

   | Trường | Bắt buộc | Ví dụ |
   |---|---|---|
   | Tên điểm nhận | Có | Phòng ăn chung tầng 8 |
   | Số nhà, đường, tòa nhà | Có | Tầng 8, tòa nhà Tân Thuận Tower, số 12 đường Tân Thuận Đông |
   | Phường/Xã | Có | Phường Tân Thuận |
   | Tỉnh/Thành phố | Có | TP. Hồ Chí Minh |
   | Người nhận hàng, SĐT | Có | Chị Lan – 0909 xxx xxx |
   | Ghi chú giao hàng | | Gửi xe ở hầm B1, đi thang máy hàng, giao trước 11:20 |

   **Thanh toán** (Q-24).

   | Trường | Giá trị | Ví dụ |
   |---|---|---|
   | Chu kỳ thanh toán | **Ngày / Tuần / Tháng / Quý** | **Tháng** |
   | Hạn thanh toán | Số ngày sau khi kỳ kết thúc. Với chu kỳ Ngày: trả khi nhận hàng | 10 ngày |

   Hợp đồng không ghi phương thức và tài khoản nhận tiền. F khai các **phương thức thanh toán** của mình trong mục thanh toán (GĐ12), để hai bên đổi cách trả linh động mà không phải lập lại hợp đồng, ví dụ khi ngân hàng bị lỗi (Q-87).
2. F bấm **Xuất PDF** để xem bản hợp đồng (gồm Phần A và Phần B; **không in bảng giá**), rồi **Gửi email**: hệ thống gửi file PDF cho chị Lan. Khi gửi, ngày bắt đầu không được ở quá khứ; nếu bảng giá chưa có hiệu lực tại ngày bắt đầu, hệ thống cảnh báo nhưng không chặn (Q-78). Số hợp đồng đánh theo dãy riêng của F và năm lập, cấp khi tạo bản nháp và không tái sử dụng.

   Gửi xong mới phát hiện sai sót mà A chưa phản hồi thì F **thu hồi** hợp đồng về `DRAFT`, sửa rồi gửi lại; hệ thống báo cho A, file PDF đã gửi không còn giá trị. Bản nháp lập nhầm, hoặc hợp đồng bị từ chối mà F không gửi lại, thì F **hủy** kèm lý do (Q-78).
3. Hai bên in và ký bản giấy **ngoài hệ thống**.
4. Ngày 08/10, chị Lan vào hệ thống bấm **Xác nhận hợp đồng** (UC-19), đính kèm bản scan đã ký (không bắt buộc). Bản scan là bằng chứng, không thay cho chữ ký số. Nếu nội dung sai, chị bấm *Từ chối* kèm lý do; F sửa rồi gửi lại.
5. Vì ngày bắt đầu (12/10) còn ở tương lai, hợp đồng ở trạng thái *Chờ hiệu lực*. Đến 00:00 ngày 12/10, hệ thống tự chuyển sang **Hiệu lực**.

**Hủy hợp đồng chưa có hiệu lực** (UC-21, Q-68). Hợp đồng đang *Chờ hiệu lực* (`CONFIRMED`) mà hai bên phát hiện sai sót (vd ghi nhầm địa chỉ giao là tầng 6 thay vì tầng 8), hoặc một bên không muốn hợp tác nữa:

- Một bên **đề xuất hủy** kèm lý do; bên kia **xác nhận** thì hợp đồng chuyển `CANCELLED`. Bên kia từ chối thì hợp đồng giữ nguyên.
- Khung và thực đơn tuần đã lập cho hợp đồng này không còn dùng. Lượt đặt món chưa chốt (nếu ca của ngày đầu đã mở) bị hủy, và nhân viên nhận thông báo.
- Hai bên lập hợp đồng mới nếu vẫn hợp tác.

Đây là **bảng trạng thái hợp đồng duy nhất** trong tài liệu; GĐ14 chỉ dẫn chiếu về đây.

| Trạng thái hợp đồng | Ý nghĩa | Chuyển sang |
|---|---|---|
| `DRAFT` | F đang soạn, hoặc đã thu hồi về nháp | `SENT` (F gửi) · `CANCELLED` (F hủy kèm lý do, Q-78) |
| `SENT` | Đã gửi, chờ A xác nhận | `CONFIRMED` (A xác nhận, ngày bắt đầu ở tương lai) · `ACTIVE` (A xác nhận, đã tới ngày bắt đầu) · `REJECTED` (A từ chối) · `DRAFT` (F thu hồi khi A chưa phản hồi, Q-78) |
| `REJECTED` | A từ chối, kèm lý do | `SENT` (F sửa và gửi lại) · `CANCELLED` (F hủy kèm lý do, Q-78) |
| `CONFIRMED` | A đã xác nhận, chưa tới ngày bắt đầu (chờ hiệu lực); F đã thiết lập được khung và thực đơn tuần (Q-67) | `ACTIVE` (00:00 ngày bắt đầu) · `CANCELLED` (hai bên thỏa thuận hủy, Q-68) |
| `ACTIVE` | Hiệu lực | `EXPIRED` (00:00 ngày sau ngày kết thúc, không gia hạn) · `TERMINATING` (có ngày chấm dứt, GĐ14) · `TERMINATED` (nền tảng vô hiệu hóa NCC) |
| `TERMINATING` | Đã có ngày chấm dứt (thỏa thuận hoặc đơn phương), vẫn hiệu lực và vận hành bình thường | `TERMINATED` (00:00 ngày sau ngày chấm dứt, Q-69; hoặc nền tảng vô hiệu hóa NCC) · `ACTIVE` (rút lại thông báo chấm dứt đơn phương, Q-32) |
| `EXPIRED` | Đã qua ngày kết thúc | — (hợp tác lại bằng hợp đồng mới) |
| `TERMINATED` | Đã chấm dứt trước hạn | — |
| `CANCELLED` | Hai bên thỏa thuận hủy trước ngày bắt đầu (Q-68), hoặc F hủy bản nháp hay hợp đồng bị từ chối (Q-78); kèm lý do | — |

Ở giai đoạn 1 không có bước chuyển sang `TERMINATED` do nền tảng vô hiệu hóa NCC (UC-08, giai đoạn 2).

Quy tắc giao dịch (Q-09, Q-10, sửa bởi Q-67):

- Khung thực đơn (ca, thực đơn phục vụ, món mặc định) và thực đơn tuần **thiết lập được khi hợp đồng đã được A xác nhận**: `CONFIRMED` (chờ hiệu lực), `ACTIVE` hoặc `TERMINATING`. Chỉ thiết lập cho những ngày nằm trong thời hạn hợp đồng.
- Đặt món và đơn hàng chỉ phát sinh cho **ngày phục vụ nằm trong thời hạn** hợp đồng. Ca của ngày phục vụ đầu tiên mở đặt món theo giờ của ca (vd 14:00 ngày hôm trước), dù lúc đó hợp đồng còn `CONFIRMED`.
- Nhờ vậy hai bên chuẩn bị được thực đơn trước ngày bắt đầu. Trong ví dụ này, A xác nhận ngày 08/10, chỉ 4 ngày trước ngày bắt đầu 12/10, nên hai bên thống nhất bắt đầu phục vụ từ tuần 44.
- Một doanh nghiệp **được hợp tác với nhiều NCC cùng lúc** (mỗi NCC một hợp đồng). Mỗi cặp doanh nghiệp – NCC có **tối đa 1 hợp đồng hiệu lực** tại một thời điểm, và **thời hạn các hợp đồng chưa kết thúc của cùng cặp không được giao nhau**.
- **Hợp đồng kế tiếp** (Q-67). F lập và gửi được hợp đồng mới khi hợp đồng cũ còn `ACTIVE`, miễn ngày bắt đầu của hợp đồng mới sau ngày kết thúc (hoặc ngày chấm dứt) của hợp đồng cũ. A xác nhận xong thì hợp đồng mới ở `CONFIRMED`, và F thiết lập khung, thực đơn tuần cho hợp đồng mới để bữa ăn của nhân viên không bị gián đoạn. Chép khung từ hợp đồng cũ sang hợp đồng mới thuộc giai đoạn 2 (xem `scenario-phase2.md`).
- Thực đơn, đơn hàng, giao nhận và thanh toán đều tách riêng **theo từng hợp đồng**.
- Địa chỉ giao hàng thuộc **từng hợp đồng**. A có thể hợp tác F giao tới văn phòng chính và G giao tới văn phòng chi nhánh.
- Nếu Phường/Xã giao hàng **nằm ngoài khu vực giao** của F, hệ thống cảnh báo F khi lập hợp đồng nhưng không chặn, vì F có thể đồng ý giao xa hơn.
- Hợp đồng, phiếu giao nhận và bảng kê **lưu bản sao địa chỉ** tại thời điểm tạo.
- Nhân viên thấy thực đơn của **mọi NCC có hợp đồng hiệu lực** với A. Mỗi thực đơn ghi rõ "Giao tại: …", nhân viên tự chọn nơi ăn. Mỗi nhân viên tối đa 1 suất cho mỗi loại bữa mỗi ngày (Q-23).

**Phụ lục hợp đồng** (UC-20, Q-20, Q-25) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, nội dung hợp đồng không đổi trong thời gian hiệu lực. Muốn đổi địa chỉ giao, chu kỳ thanh toán hay thời hạn, hai bên chấm dứt theo thỏa thuận (GĐ14) rồi lập hợp đồng mới. Địa chỉ công ty trong hồ sơ của A do A tự sửa; hợp đồng đang hiệu lực vẫn giữ bản sao địa chỉ cũ.

### GĐ6. Tạo tài khoản nhân viên

Chị Lan tạo tài khoản cho **từng nhân viên** (UC-04): mã NV, họ tên, phòng ban, email, số điện thoại. Import file Excel thuộc giai đoạn 2 (xem `scenario-phase2.md`).

- Ở giai đoạn 1, **mọi nhân viên phải có email** (ADR-006): nhân viên nhận email để tự đặt mật khẩu, rồi tự đăng nhập và đặt món. Hồ sơ nhân viên không có email, tạo nhanh hồ sơ và đặt hộ thuộc giai đoạn 2 (Q-34).
- Mã NV là duy nhất trong một doanh nghiệp, tính cả nhân viên đã bị vô hiệu hóa (Q-79). Phòng ban là trường chữ, bỏ khoảng trắng thừa, dùng để hiển thị và lọc danh sách nhân viên; danh mục phòng ban (cho danh sách phát suất, báo cáo, Trưởng bộ phận) thuộc giai đoạn 2.
- Hồ sơ nhân viên của Admin đăng ký doanh nghiệp được tạo tự động với mã tạm `ADMIN-01` và phòng ban "Chưa phân loại" (Q-62, GĐ1); chị Lan sửa lại như mọi nhân viên khác.
- Email của nhân viên không đổi được (Q-72). Nhân viên muốn dùng email khác thì chị Lan vô hiệu hóa tài khoản cũ và tạo tài khoản mới với email mới.

Khi nhân viên nghỉ việc, chị Lan **vô hiệu hóa** tài khoản (không xóa) để giữ lịch sử đặt món. Nhân viên quay lại làm việc thì chị Lan **kích hoạt lại** tài khoản cũ: tài khoản chuyển `ACTIVE`, hệ thống gửi email đặt mật khẩu mới, lịch sử giữ nguyên (Q-79).

### GĐ7. Thiết lập khung thực đơn

Sau khi A xác nhận hợp đồng ngày 08/10 (hợp đồng *Chờ hiệu lực*), F bắt đầu thiết lập (Q-67). **Khung thực đơn** là cấu hình phục vụ mà F làm riêng cho **hợp đồng với A**, gắn với bếp B01: ca, các thực đơn phục vụ (gắn gói) và món mặc định. Cơ cấu suất không khai ở khung mà lấy từ gói trong bảng giá (Q-53). Khung chỉ là cấu trúc: thực đơn tuần sẽ **chép** khung này khi khởi tạo. Sửa khung sau đó không làm thay đổi các tuần đã khởi tạo.

**Ca ăn** (UC-26). F tạo ca *Trưa* từ cấu hình mẫu, rồi chỉnh giờ:

| Trường | Giá trị mẫu |
|---|---|
| Loại bữa | Trưa (chọn từ danh mục hệ thống: Sáng / Trưa / Chiều / Tối) |
| Giờ mở đặt món | 14:00 ngày hôm trước (D-1) |
| Giờ đóng đặt món (khóa, chốt số lượng) | 09:00 ngày phục vụ (D) |
| Giờ giao dự kiến | 11:15 |

Giờ giao dự kiến nằm trong ngày phục vụ D; giờ mở và giờ đóng đặt món nằm trong khoảng từ 00:00 ngày D-1 tới trước giờ giao. Bữa giao sau nửa đêm được khai là bữa của ngày hôm sau. Giờ mẫu của từng loại bữa nằm trong dữ liệu khởi tạo của danh mục loại bữa. Ca chưa có trong thực đơn tuần nào đã khởi tạo thì xóa được; ca đã có thì không xóa được (Q-80).

Ca **không khai ngày phục vụ** (Q-52). Ngày phục vụ của ca được hệ thống tính bằng **hợp các ngày áp dụng** của các thực đơn phục vụ trong ca; ở ví dụ này là từ Thứ Hai đến Thứ Sáu. Ngày không có thực đơn phục vụ nào thì ca không mở đặt món.

Giờ mở và đóng đặt món **không nằm trong hợp đồng**, để F có thể tùy biến từng ca và xử lý các trường hợp đột xuất. Hai bên có thể thống nhất thêm ca sáng, chiều hoặc tối; thông thường chỉ có ca Trưa.

**Thực đơn phục vụ (gói suất)** (UC-27). Trong ca Trưa, F thêm **3 thực đơn phục vụ**. Mỗi thực đơn phục vụ gắn với **một gói** trong bảng giá đã xác nhận và có **ngày áp dụng trong tuần**:

| Thực đơn phục vụ | Gói | Giá (bảng giá v2) | Ngày áp dụng |
|---|---|---|---|
| Suất thường | G00001 | 33.000đ | T2, T3, T4, T5 |
| Suất tăng cường | G00002 | 38.000đ | T2, T3, T4, T5 |
| Suất cải thiện | G00003 | 43.000đ | T6 |

Như vậy, Thứ Sáu nhân viên chỉ thấy Suất cải thiện; từ Thứ Hai đến Thứ Năm thấy Suất thường và Suất tăng cường.

Quy tắc (Q-21, Q-53):

- Thực đơn phục vụ **dùng cơ cấu suất của gói** (phần, nhóm món, loại món, số lượng chọn, cơ cấu món). F không khai lại cơ cấu nên không cần kiểm tra khớp.
- **Ngày áp dụng** của thực đơn phục vụ phải nằm trong các ngày phục vụ của dòng phạm vi hợp đồng ứng với loại bữa của ca (Q-41, Q-52, Q-78). Hệ thống không cho chọn ngày nằm ngoài phạm vi hợp đồng.
- Thực đơn phục vụ chỉ xuất hiện ở những ngày mà phiên bản bảng giá áp dụng vào ngày đó có gói của nó; khi chọn gói chưa có hiệu lực, màn hình ghi "Gói có hiệu lực từ <ngày>" (Q-80).
- Một gói chỉ gắn với một thực đơn phục vụ trong ca.

Thuật ngữ "điểm dự trù" trong CaterSoft tương ứng với thực đơn phục vụ ở đây. Trong cùng một ca, mỗi thực đơn phục vụ chỉ xuất hiện một lần.

**Món mặc định** (UC-27). Với từng cơ cấu món trong cơ cấu suất của gói (GĐ2), chị Mai có thể chọn sẵn một **món mặc định** thuộc nhóm món của dòng đó. Món mặc định là tùy chọn; nếu có, món được điền sẵn vào ô khi khởi tạo thực đơn tuần.

*Suất thường (G00001, 33.000đ):*

| Cơ cấu phần | Cơ cấu món | Món mặc định |
|---|---|---|
| Phần mặn | Món mặn 1 · Món mặn 2 | Thịt kho tàu (M00001) · Cá basa sốt cà (M00002) |
| | Cơm 1 · Canh 1 · Tráng miệng 1 | Cơm trắng (M00005) · Canh chua cá lóc (M00006) · Chuối chín (M00008) |
| Phần chay | Món chay 1 | Đậu hũ sốt nấm (M00004) |
| | Cơm 2 · Xào chay 1 · Tráng miệng 2 | Cơm trắng (M00005) · Rau muống xào tỏi (M00007) · Chuối chín (M00008) |

*Suất tăng cường (G00002, 38.000đ):* như Suất thường; Tráng miệng 3 và Tráng miệng 4 mặc định Sữa chua (M00009).

*Suất cải thiện (G00003, 43.000đ, Thứ Sáu):* phần mặn M00001 · M00002, cơm M00005, canh M00006, xào M00007, tráng miệng M00008; phần chay M00004, cơm M00005, canh M00010, xào M00007, tráng miệng M00008.

### GĐ8. Lập và công bố thực đơn tuần

1. Thứ Ba 20/10, F chọn **hợp đồng với A** và **Tuần 44 (26/10 – 01/11/2026)** (tuần đánh số theo ISO 8601, mỗi thực đơn tuần xác định bằng hợp đồng và ngày Thứ Hai của tuần, Q-80), rồi bấm **Khởi tạo thực đơn tuần** (UC-29). Hệ thống chép ca và thực đơn phục vụ từ khung sang tuần mới. Với từng ngày, hệ thống lấy **cơ cấu suất của gói theo phiên bản bảng giá áp dụng vào ngày phục vụ** (phần, nhóm món, các cơ cấu món), rồi điền sẵn món mặc định vào các ô.
2. Trên lưới tuần, mỗi ngày chỉ hiện các thực đơn phục vụ áp dụng cho ngày đó: từ T2 đến T5 có Suất thường và Suất tăng cường; T6 có Suất cải thiện. F **chỉ điền hoặc đổi món** vào các dòng, chọn món từ ngân hàng (chỉ hiện món **thuộc nhóm món** của dòng), và **không thêm hay bớt dòng** được (Q-21, Q-53). Ví dụ ngày **Thứ Hai 26/10**:

   | Gói | Phần | Món chính | Món phụ |
   |---|---|---|---|
   | Suất thường | Mặn | Thịt kho tàu · Cá basa sốt cà (chọn tối đa 1) | Cơm trắng, Canh chua cá lóc, Chuối chín |
   | Suất thường | Chay | Đậu hũ sốt nấm đông cô | Cơm trắng, Rau muống xào tỏi, Chuối chín |
   | Suất tăng cường | Mặn | Thịt kho tàu · Cá basa sốt cà (chọn tối đa 1) | Cơm trắng, Canh chua cá lóc, Chuối chín, Sữa chua |
   | Suất tăng cường | Chay | Đậu hũ sốt nấm đông cô | Cơm trắng, Rau muống xào tỏi, Chuối chín, Sữa chua |

   Ngày **Thứ Sáu 30/10** (Suất cải thiện): phần mặn có Gà chiên nước mắm và Cá basa sốt cà đi kèm cả hai, cùng cơm, canh chua, rau muống xào, chuối; phần chay có Đậu hũ sốt nấm, cơm, canh rau củ chay, rau muống xào, chuối.

   Nếu F điền cùng một món vào hai dòng của một nhóm có lựa chọn trong cùng ngày (vd Chuối chín ở cả Tráng miệng 1 và Tráng miệng 3 của nhóm "chọn 1 trong 2"), hệ thống **cảnh báo** nhưng không chặn, vì nhân viên sẽ phải chọn giữa hai món giống nhau (Q-73).

   **Mọi dòng phải có món** thì mới công bố được.

   **Ngày đặc biệt** và **ngày không phục vụ** (UC-30, Q-22, Q-25) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, mỗi ngày dùng đúng thực đơn phục vụ theo khung.
3. F bấm **Công bố** chậm nhất **17:00 Thứ Sáu tuần trước** (23/10) (Q-12). Nhân viên chỉ thấy thực đơn đã công bố.
   - Nếu đến hạn mà chưa công bố, hệ thống gửi email nhắc F và báo cho A.
   - Ca chỉ mở đặt món cho ngày thuộc thực đơn tuần đã công bố. Tới giờ mở mà tuần chưa công bố thì ca chưa mở, và hệ thống báo ngay cho F và A. F công bố muộn thì các ca chưa tới giờ đóng được mở ngay, giờ đóng giữ nguyên (Q-80).
   - Thực đơn đã công bố vẫn sửa món tự do được cho các ngày **chưa tới giờ mở đặt món**.
4. **Đổi món đột xuất** sau giờ mở đặt món (UC-30, Q-12) và **chép thực đơn tuần sang khách hàng khác** (Q-38) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, từ giờ mở đặt món của một ngày, món của ngày đó không đổi được nữa; F điền thực đơn riêng cho từng khách hàng.
5. Cập nhật cấu trúc của các tuần đã khởi tạo:
   - **Đổi cơ cấu suất** (phiên bản bảng giá mới, GĐ4): ngay khi A xác nhận phiên bản, hệ thống **tự cập nhật** cơ cấu cho các ngày từ ngày hiệu lực thực tế trở đi, là những ngày chưa mở đặt món (Q-53, Q-77). Các dòng được khớp theo cặp (mã gói, cơ cấu món) (Q-58): món ở dòng còn tồn tại được giữ, dòng mới để trống, dòng bị bỏ thì biến mất. F nhận thông báo danh sách ô cần điền, và được nhắc lại trước giờ mở đặt món. Nếu tới giờ mở đặt món mà vẫn còn ô trống, **ca vẫn mở bình thường** (Q-55):
     - Ô trống tự lấy **món mặc định** của thực đơn phục vụ cho cơ cấu món đó (UC-27), nếu có.
     - Nếu không có món mặc định, dòng bị **ẩn** trong ngày đó. Với mọi nhóm món, số lượng chọn trong ngày đó là số nhỏ hơn giữa n và số món còn lại; nếu bằng số món còn lại thì các món còn lại đi kèm (Q-74). Nhóm món không còn món nào thì ẩn luôn. Phần không còn món chính nào thì nhân viên không chọn được phần đó.
     - Giá suất **không đổi**, vì cơ cấu và gói vẫn là của phiên bản bảng giá đã xác nhận; dòng bị ẩn chỉ là thiếu món trong ngày.
     - Hệ thống ghi lịch sử (ô nào được điền tự động, dòng nào bị ẩn) và thông báo cho F và A.

     Ví dụ: phiên bản bảng giá mới thêm cơ cấu món *Tráng miệng 3* vào nhóm Tráng miệng (Món phụ) của phần mặn Suất thường với số lượng chọn 2 (đi kèm cả 2), áp dụng từ Thứ Hai 02/11. Tới 14:00 Chủ nhật 01/11 (giờ mở đặt món của ngày 02/11), F chưa điền ô này và thực đơn phục vụ cũng chưa có món mặc định cho dòng mới. Ca vẫn mở; ngày 02/11 Suất thường hiện như cũ (không có Tráng miệng 3; nhóm Tráng miệng còn một món nên số lượng chọn trong ngày là 1, đi kèm), giá vẫn theo phiên bản mới. A nhận thông báo "Suất thường 02/11 thiếu 1 món: Tráng miệng 3".
   - **Sửa khung** (ca, thực đơn phục vụ, ngày áp dụng, món mặc định): F dùng **Cập nhật cấu hình mới nhất**. Hệ thống đồng bộ ca và thực đơn phục vụ theo cả hai chiều: phần mới được thêm và điền món mặc định; thực đơn phục vụ bị xóa hoặc bị bớt ngày thì bị gỡ khỏi các ngày đó; món ở các dòng còn lại giữ nguyên. Hệ thống hiện bản xem trước và chỉ áp dụng khi F xác nhận (Q-80). Thao tác này chỉ áp dụng cho các ngày chưa mở đặt món.

| Trạng thái thực đơn tuần | Ý nghĩa |
|---|---|
| `DRAFT` | Đã khởi tạo, F đang điền món |
| `PUBLISHED` | Đã công bố, nhân viên xem được |

### GĐ9. Nhân viên đặt món

Từ 14:00 Chủ Nhật 25/10, ca Trưa của Thứ Hai 26/10 mở đặt món (UC-32). Màn hình thực đơn hiện theo tuần, từ Thứ Hai đến Chủ Nhật, mặc định là tuần hiện tại; Chủ Nhật anh Minh bấm "Tuần sau" để thấy ca của Thứ Hai tuần sau (sửa Q-80).

- **Anh Minh** chọn *Suất thường* → *Phần mặn* → món chính *Cá basa sốt cà*. Mỗi nhóm Món phụ của Suất thường chỉ có một món nên tự động đi kèm. Anh bấm **Đặt món**.
- **Chị Hoa** chọn *Suất thường* → *Phần chay*. Phần chay chỉ có 1 món chính nên không phải chọn. Chị bấm **Đặt món**.
- Trước 09:00 Thứ Hai, nhân viên được **đổi** lựa chọn hoặc **hủy** đặt món. Hủy rồi đặt lại trong cùng ca thì hệ thống tạo **lượt đặt mới**; lượt đã hủy giữ ở `CANCELLED`. Giới hạn một suất cho mỗi loại bữa mỗi ngày (Q-23) tính trên các lượt chưa hủy (Q-83).
- Mỗi lần đặt cho **một ngày**; đặt nhiều ngày một lần (Q-49) thuộc giai đoạn 2.

**Đặt hộ** (UC-33, Q-34, Q-50) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, mọi nhân viên có tài khoản và tự đặt món.

Quy tắc:

- Mỗi nhân viên được đặt **tối đa 1 suất cho mỗi loại bữa mỗi ngày**, tính chung cho mọi NCC. Ví dụ: A có cả F và G phục vụ bữa trưa thì nhân viên chọn suất của F **hoặc** của G (Q-16).
- Lựa chọn phải đúng **cơ cấu** (Q-58, Q-74): với mỗi nhóm món có số lượng chọn n nhỏ hơn số cơ cấu món, nhân viên chọn từ 1 tới n món, kể cả nhóm Món phụ; các nhóm còn lại tự động đi kèm. Còn nhóm có lựa chọn chưa chọn món nào thì không đặt được. Lượt đặt lưu gói, phần và mọi món đã chọn. Ví dụ một gói cho chọn tráng miệng 1 trong 2 (Chuối chín hoặc Sữa chua) thì nhân viên chọn món chính và một món tráng miệng.
- Không đặt thì không có suất: hệ thống không tự đặt thay.
- Khi ca đóng, nút đặt món bị khóa.

| Trạng thái đặt món của nhân viên | Ý nghĩa |
|---|---|
| `PLACED` | Đã đặt, còn sửa hoặc hủy được |
| `CANCELLED` | Nhân viên đã hủy |
| `LOCKED` | Ca đã đóng, không sửa được nữa |
| `PICKED_UP` | Nhân viên đã nhận suất tại nhà ăn (GĐ11) |
| `NOT_PICKED_UP` | Hết ngày phục vụ mà chưa nhận suất |

`PICKED_UP` và `NOT_PICKED_UP` dùng cho phát suất tại nhà ăn (UC-40, giai đoạn 2).

### GĐ10. Chốt đơn & chuẩn bị

Đúng 09:00 Thứ Hai 26/10, **hệ thống tự động** khóa ca và **chốt đơn** (UC-34):

- Gom tất cả lượt đặt món của A trong ca **thuộc hợp đồng A–F** thành **1 đơn hàng**. Nếu A có nhiều NCC, mỗi NCC có đơn riêng.
- Lưu cố định đơn giá của từng gói tại thời điểm chốt, kèm bản sao mã gói, tên gói, tên phần, mã món và tên món (Q-81).
- Cấp mã đơn dạng `<số hợp đồng>-<ngày phục vụ yyyyMMdd>-<số thứ tự>`, vd HĐ-2026-0015-20261026-01; số thứ tự đếm theo hợp đồng và ngày phục vụ, theo thứ tự chốt (Q-81, Q-92).
- Gửi thông báo cho F và chị Lan.
- Ca **không có ai đặt** thì không tạo đơn, chỉ gửi thông báo "Ca Trưa 26/10: 0 suất" cho F và A (Q-47).

Kết quả chốt ngày 26/10 (60 suất):

| Gói | Phần / món chính | Số suất | Đơn giá | Thành tiền |
|---|---|---|---|---|
| Suất thường | Mặn, Thịt kho tàu | 24 | 33.000 | |
| | Mặn, Cá basa sốt cà | 15 | 33.000 | |
| | Chay, Đậu hũ sốt nấm | 9 | 33.000 | |
| | **Cộng Suất thường** | **48** | | 1.584.000 |
| Suất tăng cường | Mặn, Thịt kho tàu | 7 | 38.000 | |
| | Mặn, Cá basa sốt cà | 5 | 38.000 | |
| | **Cộng Suất tăng cường** | **12** | | 456.000 |
| **Tổng** | | **60** | | **2.040.000đ** |

Đơn ghi **số suất** theo gói và phần; mỗi suất chỉ tính một lần. Số phần của **từng món thuộc nhóm có lựa chọn** (món chính hay món phụ) được ghi riêng để F chuẩn bị: một suất chọn 2 món được tính 1 phần cho mỗi món (Q-58, Q-74). Món thuộc nhóm đi kèm có số phần bằng số suất của phần. Ở ví dụ trên chỉ nhóm Món mặn có lựa chọn và mỗi suất chọn 1 món, nên số phần trùng với số suất.

**Phiếu tổng hợp sản xuất và dự trù nguyên liệu** (UC-35), **đơn bổ sung suất ăn** (UC-36, Q-13) và **hủy phục vụ đột xuất** (UC-31, Q-37) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, F xem số suất theo gói, phần và số phần từng món ngay trên đơn hàng để chuẩn bị.

### GĐ11. Giao nhận

1. 10:45, tài xế của F (giai đoạn 1 dùng tài khoản Admin NCC của F) mở **phiếu giao nhận** trên điện thoại và bấm **Xuất giao**. Đơn chuyển sang `DELIVERING`. Phiếu ghi số suất theo từng gói và phần (UC-37).
   11:12, tài xế tới phòng ăn tầng 8, ghi **số giao** theo từng gói và phần (mặc định bằng số suất của đơn, chỉ được giảm, giảm thì ghi lý do) rồi bấm **Đã giao** (Q-81). Đơn chuyển sang `DELIVERED`, và hệ thống ghi **giờ giao thực tế** là 11:12 (Q-40). Giờ này được lưu trên phiếu giao nhận, làm căn cứ khi có khiếu nại giao trễ, và là mốc tính 2 giờ ở bước 4.
2. Chị Lan kiểm đếm và thấy có 1 suất thường mặn bị đổ vỡ. Chị nhập **số suất thực nhận** là Suất thường 47, Suất tăng cường 12, kèm ghi chú lý do, rồi bấm **Xác nhận nhận hàng** (UC-38). Đơn chuyển sang `COMPLETED`.
3. Bàn giao theo chu kỳ thanh toán của hợp đồng:
   - **Chu kỳ Ngày**: chị Lan **thanh toán** ngay (GĐ12), sau đó tài xế mới bàn giao suất ăn.
   - **Chu kỳ Tuần / Tháng / Quý**: tài xế bàn giao ngay sau khi A xác nhận số thực nhận; tiền được gom vào bảng kê của kỳ.

   Hợp đồng mẫu A–F dùng chu kỳ **Tháng**, nên ngày 26/10 bàn giao ngay.

   Nếu tài xế quên bấm Đã giao, chị Lan vẫn xác nhận nhận hàng được khi đơn còn `DELIVERING`: hệ thống ghi giờ giao thực tế bằng thời điểm xác nhận, đánh dấu "Giờ giao do doanh nghiệp ghi", lấy số giao bằng số suất của đơn, rồi chuyển đơn sang `COMPLETED` (Q-81).
4. Nếu F đã bàn giao mà A quên xác nhận trên hệ thống, F được **đánh dấu Hoàn thành** đơn (Q-14). F chỉ làm được việc này sau 2 giờ kể từ **giờ giao thực tế** (lúc bấm Đã giao). Khi đó A nhận thông báo, và số giao được coi là số lượng đã chấp nhận. Hằng ngày, hệ thống nhắc F và A các đơn còn `CLOSED`, `DELIVERING` hoặc `DELIVERED` sau ngày phục vụ; hệ thống không tự hoàn thành đơn (Q-81). Quyền khiếu nại trong 24 giờ thuộc giai đoạn 2 (UC-39).

Đơn hàng có **loại đơn**: `REGULAR` (đơn thường, sinh ra khi chốt ca) hoặc `SUPPLEMENTARY` (đơn bổ sung do Admin DN lập). Ở giai đoạn 1 chỉ có đơn `REGULAR`; đơn bổ sung thuộc giai đoạn 2.

Đây là **bảng trạng thái đơn hàng duy nhất** trong tài liệu (Q-56), dùng để vẽ State Machine. Trạng thái khởi đầu:

- Đơn thường (`REGULAR`): hệ thống tạo ở trạng thái `CLOSED` khi chốt ca (GĐ10). Ca không có ai đặt thì không tạo đơn (Q-47).
- Đơn bổ sung (`SUPPLEMENTARY`): Admin DN lập, đơn ở trạng thái `PENDING_ACCEPTANCE` (GĐ10).

| Trạng thái đơn hàng | Ý nghĩa | Chuyển sang |
|---|---|---|
| `PENDING_ACCEPTANCE` | Chỉ có ở đơn bổ sung: chờ F chấp nhận | `CLOSED` (F bấm Chấp nhận trước hạn chót) · `REJECTED` (F từ chối kèm lý do; hệ thống tự chuyển khi quá hạn chót; hoặc ca bị hủy phục vụ đột xuất) |
| `REJECTED` | Chỉ có ở đơn bổ sung: F từ chối, quá hạn chót, hoặc ca bị hủy | — (trạng thái cuối; A lập đơn bổ sung khác nếu còn trong hạn) |
| `CLOSED` | Đã chốt số lượng (hoặc F đã chấp nhận đơn bổ sung), F đang chuẩn bị | `DELIVERING` (tài xế bấm Xuất giao) · `CANCELLED` (hủy phục vụ đột xuất được bên kia xác nhận, Q-37) |
| `DELIVERING` | Tài xế đã bấm Xuất giao | `DELIVERED` (tài xế ghi số giao và bấm Đã giao; hệ thống ghi giờ giao thực tế, Q-40, Q-81) · `COMPLETED` (A xác nhận nhận hàng khi tài xế quên bấm Đã giao, Q-81) |
| `DELIVERED` | Tài xế đã bấm Đã giao; có giờ giao thực tế | `COMPLETED` (A xác nhận số thực nhận; hoặc F đánh dấu Hoàn thành sau 2 giờ kể từ giờ giao thực tế, Q-14) |
| `COMPLETED` | Hoàn thành: A xác nhận số thực nhận, hoặc F đánh dấu sau 2 giờ. Sau 24 giờ thì đơn được **khóa khiếu nại** và đủ điều kiện vào bảng kê | `DISPUTED` (A khiếu nại trong 24 giờ, Q-30) · — (quá 24 giờ: trạng thái cuối) |
| `DISPUTED` | A khiếu nại số lượng hoặc chất lượng; đơn tạm tách khỏi bảng kê | `COMPLETED` (hai bên thống nhất số suất chấp nhận, Q-28; không mở lại 24 giờ khiếu nại) |
| `CANCELLED` | Hủy phục vụ đột xuất sau khi chốt (Q-37); có thể kèm số suất vẫn tính tiền | — (trạng thái cuối; số suất tính tiền vào bảng kê, Q-54) |

Ở giai đoạn 1 chỉ dùng `CLOSED`, `DELIVERING`, `DELIVERED`, `COMPLETED`. `PENDING_ACCEPTANCE`, `REJECTED` (đơn bổ sung), `DISPUTED` (khiếu nại) và `CANCELLED` (hủy đột xuất) được giữ trong bảng để giai đoạn 2 không phải đổi thiết kế.

Ghi chú:

- Chu kỳ **Ngày**: A thanh toán sau khi đơn `COMPLETED` và trước khi tài xế bàn giao (bước 3). Thanh toán không phải trạng thái của đơn mà là trạng thái của **bảng kê** (GĐ12).
- (Giai đoạn 2) Mốc 24 giờ khiếu nại tính từ **lần đầu** đơn `COMPLETED`. Đơn trở lại `COMPLETED` sau khiếu nại thì không mở lại thời hạn; nếu vẫn sai, A dùng yêu cầu hỗ trợ (GĐ13).

**Phát suất tại nhà ăn** (UC-40, Q-34, Q-51, Q-57) và **khiếu nại đơn** (UC-39, Q-28, Q-30, Q-48) thuộc giai đoạn 2 (xem `scenario-phase2.md`).

### GĐ12. Đối soát & thanh toán theo kỳ

Doanh nghiệp là bên trả toàn bộ chi phí. Chu kỳ thanh toán lấy theo hợp đồng (Q-24). Việc trả tiền (tiền mặt hoặc chuyển khoản) diễn ra **ngoài hệ thống**. Hệ thống chỉ **tính tiền, đối soát và ghi nhận**.

**Bước 1 – Giá trị từng đơn.** Khi đơn `COMPLETED`, hệ thống tính **giá trị đơn** = số suất chấp nhận × đơn giá đã lưu khi chốt. Ví dụ đơn 26/10:

| Khoản | Số tiền |
|---|---|
| Suất thường: 47 × 33.000 | 1.551.000 |
| Suất tăng cường: 12 × 38.000 | 456.000 |
| **Giá trị đơn** | **2.007.000đ** |

**Bước 2 – Kỳ thanh toán.**

| Chu kỳ | Một kỳ là | F lập bảng kê từ |
|---|---|---|
| Ngày | Một đơn | Hệ thống **tự lập và gửi** khi đơn chuyển `COMPLETED`, **bất kể ai làm** (A xác nhận số thực nhận, hoặc F đánh dấu Hoàn thành). A trả ngay khi nhận hàng |
| Tuần | Thứ Hai đến Chủ Nhật | Ngày sau ngày cuối kỳ (Thứ Hai tuần sau) |
| Tháng | Tháng dương lịch | Ngày 1 tháng sau |
| Quý | Q1 đến Q4 dương lịch | Ngày 1 của quý sau |

Với chu kỳ Tuần, Tháng, Quý, hệ thống **không tự lập bảng kê**; F lập khi kỳ đã kết thúc (Q-94). Bảng kê lập ra ở trạng thái **Nháp**, chỉ F thấy; F kiểm tra, giữ hoặc sửa hạn thanh toán rồi **gửi** cho A. F nên lập sau khi các đơn ngày cuối kỳ đã hoàn thành.

- Kỳ đầu và kỳ cuối được cắt theo ngày bắt đầu và ngày kết thúc (hoặc ngày chấm dứt) hợp đồng.
- Bảng kê gom các đơn `COMPLETED` có ngày phục vụ trong kỳ. Đơn `CANCELLED` có số suất tính tiền (Q-54) thuộc giai đoạn 2.
- Đơn chưa hoàn thành (A chưa xác nhận, F chưa đánh dấu), thì **không vào bảng kê**. Khi xong, F lập thêm một bảng kê cho chính kỳ đó; một kỳ có thể có nhiều bảng kê (Q-94).

**Kỳ cuối** (Q-94). Khi hợp đồng hết hạn hoặc chấm dứt, F lập bảng kê cho kỳ cuối (cắt tới ngày phục vụ cuối) như mọi kỳ; đơn hoàn thành muộn thì F lập thêm một bảng kê cho kỳ cuối. Ví dụ: hợp đồng chu kỳ Tháng chấm dứt, ngày phục vụ cuối là 31/03/2027. Ngày 01/04, F lập bảng kê kỳ tháng 3 gồm các đơn đã hoàn thành. Đơn ngày 31/03 tới 03/04 F mới đánh dấu hoàn thành, nên ngày 03/04 F lập thêm một bảng kê kỳ tháng 3 gồm đơn này.

**Khoản điều chỉnh** (Q-36) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, bảng kê đã tạo thì không sửa, và không phát sinh chênh lệch sau đó vì chưa có khiếu nại hay hủy đột xuất.

**Bước 3 – Bảng kê** (UC-22, Q-03, Q-94). Ngày 02/11, F mở hợp đồng A–F, chọn **Lập bảng kê**, chọn kỳ 12/10 đến 31/10 và bấm **Lập bảng kê**. Hệ thống gom các đơn đã hoàn thành của kỳ thành **Bảng kê tháng 10/2026** ở trạng thái Nháp. F giữ hạn thanh toán hệ thống đề xuất và bấm **Gửi bảng kê**; hệ thống cấp số BK-2026-00003, chuyển bảng kê sang *Chờ thanh toán* và gửi email cho A. Thực tế phục vụ từ 26/10:

| Ngày phục vụ | Suất thường (33k) | Suất tăng cường (38k) | Suất cải thiện (43k) | Giá trị |
|---|---|---|---|---|
| T2 26/10 | 47 | 12 | | 2.007.000 |
| T3 27/10 | 50 | 10 | | 2.030.000 |
| T4 28/10 | 52 | 11 | | 2.134.000 |
| T5 29/10 | 49 | 13 | | 2.111.000 |
| T6 30/10 | | | 64 | 2.752.000 |
| **Cộng** | **198** | **46** | **64** | **11.034.000đ** |

- Hạn thanh toán ghi trên bảng kê: hệ thống đề xuất ngày cuối kỳ cộng số ngày theo hợp đồng, 31/10 + 10 ngày = **10/11/2026** (lập muộn, khi ngày này đã qua, thì tính từ ngày lập). F sửa được khi bảng kê còn là Nháp: không trước ngày lập, không sau ngày kết thúc hợp đồng cộng số ngày thanh toán, và khi gửi thì không trước ngày gửi. Đã gửi thì không sửa.
- Bảng kê **chỉ là bản tổng hợp** và **không cần A xác nhận lại**, vì số suất của từng đơn đã được xác nhận khi nhận hàng (hoặc F đã đánh dấu hoàn thành). Bảng kê sẵn sàng thanh toán ngay khi được tạo.
- Khiếu nại từng đơn để tách đơn khỏi bảng kê thuộc giai đoạn 2 (UC-39).
- F chỉ chọn kỳ và hạn thanh toán, không nhập hay sửa số liệu; kỳ không còn đơn hoàn thành chưa vào bảng kê thì không lập được. Bảng kê ghi người lập và thời điểm lập.

**Bước 4 – Ghi nhận thanh toán.** F đã khai các **phương thức thanh toán**: Tiền mặt, và Chuyển khoản kèm ngân hàng (chọn từ danh mục), số tài khoản, chủ tài khoản (vd một tài khoản Vietcombank); F thêm hoặc ngưng dùng phương thức bất cứ lúc nào, phương thức đã dùng cho lần thu thì chỉ ngưng dùng, không xóa (Q-87). A mở bảng kê, chọn phương thức Chuyển khoản của F và bấm **Thanh toán**: hệ thống tạo một **phiếu thanh toán** ở trạng thái `PENDING` (chờ xác nhận) với số tiền yêu cầu bằng số còn phải thu (11.034.000đ) và mã phiếu `PM-2026-00008`, rồi mở **hộp thoại thanh toán** gồm ngân hàng, số tài khoản, chủ tài khoản của F, số tiền, nội dung chuyển khoản do hệ thống tạo (`PM-2026-00008 HD20260015`) và **mã VietQR** chứa sẵn các thông tin này, rồi báo cho F. A quét mã QR bằng ứng dụng ngân hàng để chuyển khoản, không phải tự ghi nội dung (Q-93). F kiểm tra tài khoản ngân hàng, mở phiếu và bấm **Xác nhận đã thu**, ghi số tiền thực nhận, ngày nhận, phương thức thực tế và mã giao dịch; phiếu chuyển `RECORDED`. Phiếu giữ `PENDING`, không có thời hạn, cho tới khi F xác nhận; mỗi bảng kê có tối đa một phiếu chờ. Nếu A trả bằng cách khác với phiếu (vd tiền mặt vì ngân hàng lỗi), F chọn phương thức thực tế khi xác nhận. Một bảng kê có thể trả **nhiều lần**, mỗi lần một phiếu; còn thiếu thì là *Thanh toán một phần* và A tạo phiếu mới cho số còn lại (Q-87). Giai đoạn 1 F xác nhận thủ công; tự động xác nhận qua webhook thuộc giai đoạn 2 (Q-86). Ở **chế độ demo**, hộp thoại có thêm nút **Xác nhận đã thanh toán** để mô phỏng tiền đã về: phiếu chuyển `RECORDED` với số tiền yêu cầu, nguồn "Mô phỏng"; ở môi trường thật nút này bị ẩn (Q-93). Lần thu ghi nhầm không sửa trực tiếp: F **hủy lần thu** kèm lý do, lần thu được giữ lại với trạng thái `VOIDED` và không tính vào số đã thu; hệ thống tính lại trạng thái bảng kê và báo cho A (Q-82).

**Bước 5 – Theo dõi.**

- Quá hạn mà chưa thu đủ: bảng kê bị đánh dấu **Quá hạn** và hệ thống gửi email nhắc A. Ngày hạn vẫn còn trong hạn, nên bảng kê tháng 10 có hạn 10/11/2026 bị đánh dấu từ 00:00 ngày 11/11. Hệ thống nhắc vào ngày đầu quá hạn, sau đó cứ 7 ngày nhắc một lần cho tới khi thu đủ (Q-82).
- Lần thu có ngày nhận sau hạn thanh toán của bảng kê được gắn nhãn **Trễ hạn** (Q-94).
- Cả hai bên xem được **sổ đối soát** theo khoảng ngày, gồm: số đặt, số giao, số chấp nhận, đơn giá, giá trị, đã thu, còn nợ.

Hóa đơn điện tử VAT **nằm ngoài phạm vi**. Hệ thống chỉ lưu đơn hàng và bảng kê, để sau này tích hợp với nhà cung cấp hóa đơn điện tử.

| Trạng thái bảng kê | Ý nghĩa |
|---|---|
| `DRAFT` | Nháp F đã lập, chỉ F thấy, sửa được hạn thanh toán |
| `UNPAID` | Đã gửi, chờ thanh toán |
| `PARTIALLY_PAID` | Đã thu một phần |
| `PAID` | Đã thu đủ |
| `OVERDUE` | Quá hạn thanh toán, chưa thu đủ (gắn kèm `UNPAID` / `PARTIALLY_PAID`) |

Nhãn **Trễ hạn** của lần thu (Q-94) không phải trạng thái; lần thu trễ hạn vẫn đi qua các trạng thái như mọi lần thu.

| Trạng thái lần thu | Ý nghĩa |
|---|---|
| `PENDING` | Phiếu thanh toán A đã tạo, chờ F xác nhận; không tính vào số đã thu (Q-87) |
| `RECORDED` | F đã xác nhận đã thu, tính vào số đã thu |
| `VOIDED` | F đã hủy vì ghi nhầm, kèm lý do; không tính vào số đã thu (Q-82) |

### GĐ13. Hỗ trợ & xử lý vi phạm (giai đoạn 2)

Yêu cầu hỗ trợ (UC-07, Q-29) và xử lý vi phạm NCC (UC-08, Q-15) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, các vấn đề phát sinh giữa hai bên được xử lý trực tiếp ngoài hệ thống.

### GĐ14. Hết hạn, gia hạn, chấm dứt hợp đồng (Q-04)

**Nhắc hết hạn.** 30 ngày trước ngày kết thúc, hệ thống gửi email nhắc cả hai bên. Đây là nhắc nhở, không phải thời hạn bắt buộc.

**Gia hạn.** Gia hạn bằng phụ lục (UC-20, Q-04) thuộc giai đoạn 2 (xem `scenario-phase2.md`). Ở giai đoạn 1, muốn tiếp tục hợp tác sau ngày kết thúc thì hai bên lập **hợp đồng mới** (UC-18).

**Hết hạn.** Từ ngày sau ngày kết thúc, hợp đồng chuyển sang `EXPIRED`:

- Không khởi tạo được thực đơn tuần, không mở được ca, không đặt được món cho các ngày ngoài thời hạn.
- Các đơn đã chốt trước đó vẫn được giao nhận và thanh toán bình thường.
- F lập bảng kê cho kỳ cuối, tính đến ngày kết thúc; đơn hoàn thành sau đó thì F lập thêm một bảng kê cho kỳ cuối (GĐ12, Q-94).
- **Quan hệ hợp tác vẫn còn**, kèm lịch sử bảng giá, cho tới khi một bên kết thúc quan hệ (GĐ3, Q-66). Hai bên muốn hợp tác tiếp thì lập **hợp đồng mới**, không cần kết nối lại. Hợp đồng mới lập và xác nhận được ngay khi hợp đồng cũ còn hiệu lực, miễn thời hạn không giao nhau (GĐ5, Q-67).

**Chấm dứt trước hạn.** Có hai cách. Cách nào cũng phải ghi **lý do** và **ngày chấm dứt**.

| Cách | Quy trình | Ngày chấm dứt |
|---|---|---|
| **Thỏa thuận** | Một bên đề xuất, bên kia **xác nhận**. Bên kia từ chối thì hợp đồng tiếp tục; bên đề xuất có thể chuyển sang chấm dứt đơn phương | Do hai bên thống nhất |
| **Đơn phương** | Một bên gửi **thông báo chấm dứt**. Hệ thống gửi email cho bên kia, **không cần bên kia đồng ý** | Không sớm hơn ngày thông báo + **số ngày báo trước** ghi trong hợp đồng |

Quy tắc về ngày và số yêu cầu (Q-69):

- **Ngày chấm dứt là ngày phục vụ cuối cùng**, giống ngày kết thúc. Ngày chấm dứt phải từ **ngày mai** trở đi và **trước ngày kết thúc** hợp đồng.
- Mỗi hợp đồng có **tối đa một yêu cầu chấm dứt đang mở**: một thông báo đơn phương hoặc một đề xuất thỏa thuận. Bên kia chỉ gửi được yêu cầu khác khi yêu cầu đó đã được rút hoặc bị từ chối.

Ví dụ: ngày 01/03/2027, A thông báo đơn phương chấm dứt hợp đồng với F, lý do "chuyển văn phòng tới phường ngoài khu vực giao của nhà cung cấp". Hợp đồng ghi báo trước 30 ngày, nên ngày chấm dứt sớm nhất là **31/03/2027**. Ngày 31/03 F vẫn phục vụ; từ 00:00 ngày 01/04 hợp đồng chuyển `TERMINATED`.

- Từ lúc có ngày chấm dứt cho tới hết ngày đó, hợp đồng ở trạng thái `TERMINATING`: vẫn hiệu lực và vẫn vận hành bình thường. Các trang của hợp đồng hiện cảnh báo "Hợp đồng sẽ chấm dứt sau ngày …".
- **[Q-32]** Với chấm dứt đơn phương, bên thông báo được **rút lại** thông báo trước ngày chấm dứt. Khi đó hợp đồng trở lại `ACTIVE`.
- Từ 00:00 ngày sau ngày chấm dứt, hợp đồng chuyển `TERMINATED` và hệ thống xử lý như khi hết hạn. Riêng các lượt đặt món chưa chốt của những ngày sau đó **bị hủy**, và nhân viên nhận thông báo.
- **Hủy hợp đồng chưa có hiệu lực** (Q-68, GĐ5) và **kết thúc quan hệ hợp tác** (Q-66, GĐ3) cũng thuộc UC-21.
- Chấm dứt do nền tảng vô hiệu hóa NCC (UC-08) thuộc giai đoạn 2.

Các trạng thái `EXPIRED`, `TERMINATING`, `TERMINATED` và các bước chuyển giữa chúng nằm trong **bảng trạng thái hợp đồng duy nhất ở GĐ5**.

### GĐ15. Báo cáo & thống kê (giai đoạn 2)

Báo cáo của NCC (UC-23), báo cáo của doanh nghiệp (UC-24) và dashboard của quản trị nền tảng (UC-10) thuộc giai đoạn 2 (Q-39) (xem `scenario-phase2.md`).

### Bảng sự kiện thông báo (giai đoạn 1)

Tổng hợp từ GĐ1 → GĐ14 theo quy ước thông báo ở đầu mục 4 (Q-71). "A" là mọi Admin đang hoạt động của doanh nghiệp; "F" là tài khoản Admin NCC. Trừ các dòng ghi "chỉ email", mọi sự kiện gửi qua email và thông báo trong hệ thống.

| Sự kiện | UC | Người nhận |
|---|---|---|
| Đăng ký tài khoản: link kích hoạt (chỉ email) | UC-01, UC-02 | Người đăng ký |
| NCC mới kích hoạt, chờ xác minh | UC-02 | Quản trị nền tảng |
| Kết quả xác minh NCC: đã xác minh, hoặc từ chối kèm lý do | UC-06 | F |
| Tạo tài khoản nhân viên: link đặt mật khẩu (chỉ email) | UC-04 | Nhân viên được tạo |
| Nâng hoặc hạ quyền Admin | UC-04 | Nhân viên được đổi quyền |
| Quên mật khẩu: link đặt lại (chỉ email) | UC-41 | Người yêu cầu |
| Khóa hoặc mở khóa doanh nghiệp, kèm lý do (chỉ email) | UC-42 | A |
| Lời mời hợp tác mới | UC-13 | F |
| NCC chấp nhận hoặc từ chối lời mời | UC-14 | A |
| Kết thúc quan hệ hợp tác | UC-21 | Bên còn lại |
| Bảng giá được gửi (phiên bản mới) | UC-16 | A |
| A xác nhận hoặc từ chối bảng giá | UC-17 | F |
| Phiên bản đổi cơ cấu có hiệu lực: danh sách ô thực đơn tuần cần điền, và nhắc lại trước giờ mở đặt món | UC-17, UC-29 | F |
| Hợp đồng được gửi, kèm file PDF | UC-18 | A |
| A xác nhận hoặc từ chối hợp đồng | UC-19 | F |
| Hợp đồng chuyển Hiệu lực | UC-19 | A, F |
| Đề xuất hủy hợp đồng chưa có hiệu lực, và kết quả | UC-21 | Bên còn lại |
| Thực đơn tuần được công bố | UC-29 | A, nhân viên của A |
| Tới 17:00 Thứ Sáu mà thực đơn tuần chưa công bố | UC-29 | F (nhắc), A |
| Ô trống được lấp bằng món mặc định hoặc dòng bị ẩn lúc mở đặt món | UC-29 | F, A |
| Chốt ca, kể cả ca 0 suất | UC-34 | F, A |
| Xuất giao | UC-37 | A |
| Đã giao, mời xác nhận nhận hàng | UC-37 | A |
| F đánh dấu hoàn thành đơn | UC-37 | A |
| A xác nhận số suất thực nhận | UC-38 | F |
| F gửi bảng kê; hệ thống lập bảng kê chu kỳ Ngày | UC-22 | A |
| A báo đã thanh toán | UC-22 | F |
| F ghi nhận đã thu | UC-22 | A |
| Bảng kê quá hạn | UC-22 | A |
| Nhắc hợp đồng hết hạn trước 30 ngày | UC-21 | A, F |
| Hợp đồng hết hạn | UC-21 | A, F |
| Đề xuất chấm dứt theo thỏa thuận, và kết quả xác nhận hoặc từ chối | UC-21 | Bên còn lại |
| Thông báo chấm dứt đơn phương, hoặc rút lại thông báo | UC-21 | Bên còn lại |
| Hợp đồng chuyển `TERMINATED` | UC-21 | A, F |
| Lượt đặt món bị hủy do hợp đồng chấm dứt hoặc bị hủy | UC-21 | Nhân viên có lượt đặt |

## 5. Các đề xuất cần team xác nhận

Cột **Trạng thái**: *Đã chốt* (đợt đầu chốt 24–25/10/2026) hoặc *Đề xuất* (chờ xác nhận). Kết quả rà soát lần cuối: `analysis/scenario-review.md`.

| Mã | Trạng thái | Đề xuất | Liên quan |
|---|---|---|---|
| Q-01 | Đã chốt | Hồ sơ NCC công khai có 2 mức: thẻ kết quả và hồ sơ chi tiết; **gói mẫu kèm giá tham khảo** được công khai. Không có chỉ số vận hành (Q-49) | UC-11, UC-12 |
| Q-02 | Đã chốt | Hợp đồng tạo từ **mẫu** (mặc định của nền tảng hoặc mẫu riêng của NCC): **Phần A** dữ liệu có cấu trúc (hai bên, phạm vi, địa chỉ, thời hạn, thanh toán, số ngày báo trước); **Phần B** điều khoản văn bản sửa được. PDF **không in bảng giá**. Hệ thống không tự xử lý phạt *(Phần mẫu hợp đồng riêng của NCC thuộc giai đoạn 2, ADR-006.)* | UC-18 |
| Q-03 | Đã chốt | Giá trị đơn tính khi `COMPLETED`; gom thành **bảng kê theo kỳ** chỉ để tổng hợp, **không cần A xác nhận lại**. F ghi nhận đã thu (có thể nhiều lần); quá hạn thì nhắc | UC-22 |
| Q-04 | Đã chốt | Nhắc trước 30 ngày; **gia hạn thủ công** bằng phụ lục. Hết hạn thì chặn giao dịch mới, đơn đã chốt vẫn xử lý, có bảng kê cuối. **Chấm dứt trước hạn**: thỏa thuận (bên kia xác nhận) hoặc đơn phương (báo trước theo hợp đồng); trạng thái `TERMINATING` → `TERMINATED` *(Phần gia hạn bằng phụ lục thuộc giai đoạn 2, ADR-006.)* | UC-21 |
| Q-05 | Đã chốt | Lời mời hợp tác chỉ là **form liên hệ ngắn**: thông tin DN, người liên hệ, yêu cầu kèm theo, lời nhắn. Doanh nghiệp cũng có thể gọi điện trực tiếp; trao đổi chi tiết diễn ra ngoài hệ thống | UC-13 |
| Q-06 | Đã chốt | **Bảng giá tính theo gói suất, không tính theo món.** Giá/phần trong khung lấy từ bảng giá đã xác nhận | UC-16, UC-27 |
| Q-07 | Đã chốt | NCC phải được quản trị **xác minh thông tin pháp lý** (MST, đăng ký kinh doanh) mới hiện trên trang tìm kiếm | UC-02, UC-12, UC-06 |
| Q-08 | Đã chốt | NCC **Chấp nhận / Từ chối** lời mời trên hệ thống; chấp nhận thì tạo quan hệ hợp tác và mở bước gửi bảng giá | UC-14 |
| Q-09 | Đã chốt | **Chốt khác đề xuất:** khung, thực đơn tuần và mọi giao dịch chỉ phát sinh khi hợp đồng `ACTIVE` *(Sửa bởi Q-67: khung và thực đơn tuần thiết lập được từ khi hợp đồng `CONFIRMED`; đặt món chỉ cho ngày trong thời hạn.)* | UC-19, UC-26 → UC-34 |
| Q-10 | Đã chốt | **Chốt khác đề xuất:** doanh nghiệp hợp tác được với nhiều NCC; mỗi cặp DN–NCC tối đa 1 hợp đồng hiệu lực *(Bổ sung bởi Q-67: thời hạn các hợp đồng chưa kết thúc của cùng cặp không giao nhau.)* | UC-18, UC-32 |
| Q-11 | Đã chốt | Nhóm món có thuộc tính "Số món được chọn" để ràng buộc lựa chọn khi đặt món (điều chỉnh bởi Q-58: chỉ nhóm món loại Món chính có Số lượng chọn, nhân viên chọn từ 1 tới n) *(Sửa bởi Q-74: mọi nhóm món có Số lượng chọn, mặc định 1.)* | UC-28, UC-32 |
| Q-12 | Đã chốt | Công bố thực đơn tuần chậm nhất **17:00 Thứ Sáu tuần trước**. Sau giờ mở đặt món chỉ đổi món trên cùng dòng; có lịch sử và thông báo; nhân viên được chọn lại nếu ca còn mở *(Phần đổi món đột xuất sau giờ mở đặt món thuộc giai đoạn 2, ADR-006.)* | UC-29, UC-30, UC-32 |
| Q-13 | Đã chốt | **Giai đoạn 2** (ADR-006 chuyển lại; ban đầu Q-13 đưa tính năng "Bổ sung suất ăn" vào giai đoạn 1). Admin DN lập đơn loại `SUPPLEMENTARY` sau khi ca chốt; F chấp nhận; sau đó xử lý như đơn thường. Hạn chót 60 phút trước giờ giao (Q-49) | UC-36, UC-37, UC-38, UC-22 |
| Q-14 | Đã chốt | F đánh dấu hoàn thành sau 2 giờ kể từ giờ giao; A có 24 giờ để khiếu nại *(Phần quyền khiếu nại trong 24 giờ thuộc giai đoạn 2, ADR-006.)* | UC-37, UC-38, UC-39 |
| Q-15 | Đã chốt | **Giai đoạn 2.** Xử lý vi phạm 3 mức (cảnh báo, tạm khóa, vô hiệu hóa), **quản trị quyết định thủ công** dựa trên các yêu cầu hỗ trợ; gỡ được | UC-08 |
| Q-16 | Đã chốt | **Địa chỉ giao hàng nằm trong hợp đồng**: mặc định lấy địa chỉ công ty, sửa được khi lập hợp đồng; mỗi hợp đồng một địa chỉ | UC-18 |
| Q-17 | Đã chốt | Admin doanh nghiệp là người xác nhận nhận hàng; không có vai trò người nhận hàng riêng | UC-38 |
| Q-18 | Đã chốt | Đơn giá lấy theo phiên bản bảng giá áp dụng **vào ngày phục vụ**; A xác nhận trễ thì giá có hiệu lực từ ngày hôm sau, không hồi tố | UC-16, UC-17, UC-34 |
| Q-19 | Đã chốt | Giá suất **đã gồm vận chuyển**; VAT và phụ phí chỉ ghi chú, không cộng vào chứng từ | UC-16, UC-22 |
| Q-20 | Đã chốt | **Giai đoạn 2.** Mọi thay đổi khi hợp đồng đang hiệu lực (địa chỉ giao, chu kỳ thanh toán, gia hạn, thông tin pháp lý) đi qua **phụ lục**, A xác nhận; chu kỳ mới áp dụng từ kỳ sau. Xác nhận trễ thì hiệu lực từ hôm sau | UC-20, UC-21 |
| Q-21 | Đã chốt | **Giá gắn với cơ cấu, không gắn với món.** Mỗi cấu trúc suất là một gói (cơ cấu cam kết + đơn giá) trong bảng giá. Thực đơn phục vụ gắn 1 gói và có ngày áp dụng trong tuần. Thực đơn tuần chỉ điền món, không đổi cơ cấu. Đổi cơ cấu = phiên bản bảng giá mới. Nơi khai cơ cấu: xem Q-53 (bỏ quy tắc khung phải khớp cơ cấu cam kết) | UC-16, UC-27, UC-28, UC-29 |
| Q-22 | Đã chốt | **Giai đoạn 2.** Ngày đặc biệt: F đề xuất đổi gói của riêng ngày đó (gói đã có trong bảng giá), **A phải đồng ý**, trước giờ mở đặt món | UC-30 |
| Q-23 | Đã chốt | Nhân viên thấy thực đơn của mọi NCC có hợp đồng hiệu lực, kèm "Giao tại: …"; tự chọn nơi ăn; tối đa 1 suất cho mỗi loại bữa mỗi ngày. Phương án khác (giai đoạn sau): gắn nhân viên với địa điểm | UC-32 |
| Q-24 | Đã chốt | Hợp đồng có tùy chọn **chu kỳ thanh toán Ngày / Tuần / Tháng / Quý** và hạn thanh toán. Chu kỳ Ngày: trả khi nhận hàng rồi mới bàn giao; các chu kỳ khác: bàn giao ngay, gom vào bảng kê | UC-18, UC-37, UC-22 |
| Q-25 | Đã chốt | **Giai đoạn 2.** Chuyển văn phòng: phụ lục đổi địa chỉ (kèm bảng giá mới nếu chi phí đổi) hoặc chấm dứt trước hạn. F được đánh dấu **ngày không phục vụ** trên thực đơn tuần trước giờ mở đặt món | UC-20, UC-21, UC-30 |
| Q-26 | Đã chốt | Giấy chứng nhận ATTP là **file đính kèm tùy chọn**, chỉ tăng uy tín (hiện nhãn); không bắt buộc và không ảnh hưởng vận hành | UC-02, UC-11 |
| Q-27 | Đã chốt | **Giai đoạn 2.** Kết nối **hai chiều**: ngoài lời mời của doanh nghiệp, NCC được **mời doanh nghiệp kết nối** (nhập MST và email, có thể đính kèm bảng giá). Doanh nghiệp chưa có tài khoản thì nhận link đăng ký và tự tạo tài khoản. Luôn cần bên kia chấp nhận. Giai đoạn 1 không đặt thời hạn cho yêu cầu | UC-14, UC-15, UC-01, UC-16 |
| Q-28 | Đã chốt | **Giai đoạn 2.** Khiếu nại đơn: **hai bên tự thống nhất** số suất chấp nhận (A đề nghị, F đồng ý hoặc đề xuất lại). Không thống nhất thì gửi yêu cầu hỗ trợ; nền tảng không phân xử tiền | UC-39, UC-37 |
| Q-29 | Đã chốt | **Giai đoạn 2.** **Form yêu cầu hỗ trợ** trong hệ thống cho doanh nghiệp và NCC, trao đổi theo luồng tin nhắn với quản trị | UC-07 |
| Q-30 | Đã chốt | **Giai đoạn 2.** A được khiếu nại trong 24 giờ kể từ khi đơn `COMPLETED`, dù do A xác nhận hay F đánh dấu | UC-39 |
| Q-31 | Đã chốt | Ca ăn chỉ được tạo cho loại bữa có trong phạm vi hợp đồng (GĐ5) | UC-26 |
| Q-32 | Đã chốt | Bên gửi thông báo chấm dứt đơn phương được rút lại trước ngày chấm dứt (GĐ14) | UC-21 |
| Q-33 | Đã chốt | Doanh nghiệp có **nhiều Admin** (luôn còn ít nhất 1); Admin cũng là nhân viên, đặt món được. NCC có tài khoản nhân viên với 3 vai trò **Quản lý / Bếp / Giao hàng** (luôn còn ít nhất 1 Quản lý) *(Phần tài khoản nhân viên NCC có vai trò Quản lý, Bếp, Giao hàng; giai đoạn 1 mỗi NCC một tài khoản Admin NCC thuộc giai đoạn 2, ADR-006.)* | UC-04, UC-05 |
| Q-34 | Đã chốt | **Giai đoạn 2.** **Đặt hộ** theo từng người (màn hình hoặc Excel), ghi người đặt; **tạo nhanh hồ sơ** cho nhân viên thử việc. Email nhân viên không bắt buộc. **Danh sách phát suất**; NCC xem để dán nhãn. Nhân viên có tài khoản: **mã QR của lượt đặt**, quầy quét mã thì tự đánh dấu đã nhận. Nhân viên không có tài khoản: **tra cứu và tick tại quầy**. Không ảnh hưởng tiền | UC-04, UC-33, UC-40 |
| Q-50 | Đã chốt | **Giai đoạn 2.** Vai trò **Trưởng bộ phận** phía doanh nghiệp: chỉ đặt hộ và xem danh sách phát suất cho phòng ban mình phụ trách | UC-04, UC-33, UC-40 |
| Q-51 | Đã chốt | **Giai đoạn 2.** Chống nhận hộ: mã QR là mã ngẫu nhiên có ký số; chỉ hợp lệ đúng ngày, ca và khung giờ phát; quét một lần; đổi hoặc hủy lượt đặt thì sinh mã mới; ghi người tick, và bắt chọn lý do khi tick cho người có tài khoản. | UC-40 |
| Q-35 | Đã chốt | Số suất dự kiến min–max trong hợp đồng **chỉ là thông tin**, không ràng buộc, không cảnh báo | UC-18 |
| Q-36 | Đã chốt | Bảng kê đã tạo không sửa; chênh lệch ghi thành **khoản điều chỉnh** (âm/dương) vào bảng kê kỳ sau (hợp đồng đã kết thúc thì tạo bảng kê điều chỉnh riêng). Chu kỳ Tuần/Tháng/Quý tạo bảng kê trễ 1 ngày, chỉ gom đơn đã qua hạn khiếu nại *(Phần khoản điều chỉnh thuộc giai đoạn 2, ADR-006.)* *(Lịch tạo bảng kê thay bởi Q-94.)* | UC-22 |
| Q-37 | Đã chốt | **Giai đoạn 2.** **Hủy phục vụ đột xuất**: một bên đề xuất, bên kia xác nhận. Chưa chốt: hủy lượt đặt. Đã chốt (đơn `CLOSED`, chưa Xuất giao): đơn `CANCELLED`, hai bên ghi số suất vẫn tính tiền (Q-56) | UC-31 |
| Q-38 | Đã chốt | **Giai đoạn 2.** **Chép thực đơn tuần** sang hợp đồng khác, chỉ chép vào các dòng khớp cơ cấu. Không làm phiếu tổng hợp theo bếp | UC-29 |
| Q-39 | Đã chốt | **Giai đoạn 2.** **Báo cáo**: NCC có doanh thu, công nợ, thống kê món; doanh nghiệp có chi phí, chi phí theo phòng ban / nhân viên, công nợ với NCC; quản trị có dashboard tổng quan. Xem trên màn hình và xuất Excel. Số liệu khớp với bảng kê | UC-23, UC-24, UC-10 |
| Q-40 | Đã chốt | Vòng đời đơn: `CLOSED` → `DELIVERING` (Xuất giao) → `DELIVERED` (Đã giao, ghi giờ thực tế) → `COMPLETED` (A xác nhận, hoặc F đánh dấu sau 2 giờ); khóa khiếu nại sau 24 giờ. Bỏ `RECEIVED` | UC-37, UC-38 |
| Q-41 | Đã chốt | ~~Ngày phục vụ lồng nhau: thực đơn phục vụ ⊆ ca ⊆ hợp đồng~~ → thay bằng Q-52 | UC-26, UC-27 |
| Q-42 | Đã chốt | NCC tự quản lý danh mục nguyên liệu và đơn vị tính; phiếu tổng hợp tự quy đổi đơn vị *(Phần phiếu tổng hợp tự quy đổi đơn vị thuộc giai đoạn 2, ADR-006. Cập nhật 13/11/2026: danh mục nguyên liệu và định lượng cũng chuyển giai đoạn 2; giai đoạn 1 chỉ quản lý món, xem `scenario-phase2.md`.)* | UC-25, UC-35 |
| Q-43 | Đã chốt | Thông báo qua 2 kênh: email và thông báo trong hệ thống | Tất cả |
| Q-44 | Đã chốt | Mã số thuế duy nhất; trùng thì chặn đăng ký, liên hệ quản trị *(Sửa bởi Q-60: duy nhất theo loại tổ chức, chỉ tính tổ chức đã kích hoạt.)* | UC-01, UC-02 |
| Q-45 | Đã chốt | ~~Email duy nhất trong từng tổ chức; cùng email có tài khoản ở nhiều tổ chức thì chọn tổ chức khi đăng nhập~~ → **Bỏ hẳn** (13/11/2026): **một email chỉ có một tài khoản** trên toàn nền tảng, không phân biệt tổ chức, ở mọi giai đoạn; không có bước chọn tổ chức khi đăng nhập | UC-01, UC-02, UC-03, UC-04 |
| Q-46 | Đã chốt | Nhân viên **luôn không thấy giá**; chỉ Admin doanh nghiệp và NCC thấy | UC-32 |
| Q-47 | Đã chốt | Ca không có ai đặt: không tạo đơn, chỉ thông báo cho F và A | UC-34 |
| Q-48 | Đã chốt | **Giai đoạn 2.** Khiếu nại treo: **không xử lý** ở giai đoạn 1 (chấp nhận rủi ro) | UC-39 |
| Q-49 | Đã chốt | Giữ: hủy yêu cầu đang chờ (`CANCELLED`), đặt nhiều ngày cùng lúc, đơn bổ sung hạn 60 phút. **Bỏ**: chỉ số vận hành của NCC, thông tin dị ứng / đánh dấu chay của món *(Phần đặt nhiều ngày cùng lúc, đơn bổ sung thuộc giai đoạn 2, ADR-006.)* | UC-11, UC-25, UC-32, UC-14, UC-36, UC-15 |
| Q-52 | Đã chốt | **Bỏ ngày phục vụ ở cấp ca** (đơn giản hóa Q-41, 27/10/2026). Ngày phục vụ của ca = hợp ngày áp dụng của các thực đơn phục vụ; chỉ còn ràng buộc ngày áp dụng ⊆ phạm vi hợp đồng | UC-26, UC-27 |
| Q-53 | Đã chốt | **Cơ cấu suất chi tiết khai một lần trong gói** (27/10 đề xuất, chốt 10/11/2026): phần → nhóm món → cơ cấu món, số lượng chọn (cấu thành chi tiết theo Q-58). Khai ở gói mẫu (UC-28), chép vào bảng giá của từng doanh nghiệp, thuộc phiên bản bảng giá. Thực đơn phục vụ chỉ gắn gói + ngày áp dụng + món mặc định; bỏ kiểm tra khớp. Phiên bản đổi cơ cấu chỉ áp dụng cho ngày chưa mở đặt món; tuần đã khởi tạo tự cập nhật | UC-16, UC-17, UC-27, UC-28, UC-29, UC-30 |
| Q-54 | Đã chốt | Bảng kê **chu kỳ Ngày** tạo khi đơn `COMPLETED` bất kể ai làm (A xác nhận hoặc F đánh dấu Hoàn thành), hoặc khi đơn `CANCELLED` có số suất tính tiền *(Phần bảng kê cho đơn `CANCELLED` có số suất tính tiền thuộc giai đoạn 2, ADR-006.)* | UC-22, UC-31, UC-37, UC-38 |
| Q-55 | Đã chốt | **Ô món trống lúc mở đặt món** (sau khi cơ cấu tự cập nhật, Q-53; chốt 10/11/2026): ca vẫn mở. Ô trống lấy món mặc định của thực đơn phục vụ; không có thì ẩn dòng; số lượng chọn của nhóm Món chính giảm cho vừa số món còn lại (Q-58). Giá không đổi; ghi lịch sử, báo F và A *(Sửa bởi Q-74: số lượng chọn giảm theo số món còn lại ở mọi nhóm món.)* | UC-27, UC-29, UC-32 |
| Q-56 | Đã chốt | **Bảng chuyển trạng thái đơn hàng** (chốt 10/11/2026, GĐ11). Hủy phục vụ đột xuất chỉ áp dụng cho đơn `CLOSED`; đơn bổ sung đang `PENDING_ACCEPTANCE` thì chuyển `REJECTED` (lý do "ca bị hủy"). Đơn đã Xuất giao xử lý qua nhận hàng và khiếu nại *(Phần các trạng thái của đơn bổ sung, khiếu nại và hủy đột xuất thuộc giai đoạn 2, ADR-006.)* | UC-31, UC-34, UC-36, UC-37, UC-38, UC-39 |
| Q-57 | Đề xuất | **Giai đoạn 2.** **Ai vận hành quầy phát suất?** GĐ11 bước 4 ghi "tài khoản có quyền phát suất" nhưng `actors.md` chưa có vai trò này. Đề xuất: Admin DN gán quyền **Phát suất** cho một tài khoản nhân viên (giống cách gán Trưởng bộ phận, Q-50); tài khoản này chỉ quét QR / tra cứu và tick trong ca, không xem cột chi phí. Chưa chốt thì sơ đồ Use Case gộp quầy phát vào UC-40 | UC-04, UC-40 |
| Q-58 | Đã chốt | **Cấu thành cơ cấu suất theo mô hình tham khảo CaterSoft** (chốt 13/11/2026; giải R-19, R-20, R-24, R-25 của bản rà soát điểm mù):<br>(1) **Nhóm món** là danh mục món do NCC tự quản lý (bộ mặc định: Món mặn, Món chay, Cơm, Canh, Canh chay, Xào, Xào chay, Tráng miệng); một món thuộc một hoặc nhiều nhóm. **Loại món** là Món chính hoặc Món phụ.<br>(2) Mỗi phần gồm các **yêu cầu nhóm món** (nhóm món, loại món, số lượng chọn, danh sách cơ cấu món); mỗi phần có đúng một nhóm món loại Món chính.<br>(3) **Cơ cấu món** là mục của danh mục cơ cấu món của NCC, thuộc đúng một nhóm món; mỗi cơ cấu món trong phần là một dòng thực đơn tuần và chỉ nhận món thuộc nhóm món đó.<br>(4) **Số lượng chọn** chỉ có ở nhóm Món chính có từ 2 cơ cấu món: nhân viên chọn từ 1 tới n món; để trống thì đi kèm cả nhóm. Nhóm Món phụ luôn đi kèm. *(Sửa bởi Q-74: mọi nhóm món có Số lượng chọn, mặc định 1; bằng số cơ cấu món thì đi kèm cả nhóm.)*<br>(5) Mỗi dòng được nhận diện bằng cặp **(mã gói, cơ cấu món)**; một cơ cấu món chỉ xuất hiện một lần trong gói; mã gói cố định sau khi vào bảng giá và không tái sử dụng. Q-53, Q-38 và so sánh phiên bản bảng giá đều khớp theo cặp này.<br>(6) Lượt đặt lưu tập món chính đã chọn; đơn ghi số suất theo gói và phần, số phần theo từng món tính riêng; file đặt hộ và danh sách phát suất ghi được nhiều món chính. *(Sửa bởi Q-74: lưu mọi món đã chọn, kể cả món phụ.)*<br>(7) Phần chay dùng nhóm món chay riêng để không lọt món mặn.<br>Không áp dụng: cờ tính doanh thu của phần, mẫu phần riêng, tên riêng theo thực đơn phục vụ (mục 6). | UC-16, UC-17, UC-25, UC-27, UC-28, UC-29, UC-32, UC-33, UC-34, UC-35, UC-40 |
| Q-59 | Đã chốt | **Sửa nhóm món của món đang dùng, và ngừng dùng nhóm món** (chốt 13/11/2026; giải R-21 của bản rà soát điểm mù):<br>(1) Thêm nhóm cho món luôn được. Bỏ một nhóm khỏi món bị chặn nếu món đang ở ô thực đơn tuần từ hôm nay trở đi thuộc nhóm đó, hoặc là món mặc định của cơ cấu món thuộc nhóm đó; hệ thống liệt kê nơi đang dùng để Bếp đổi món trước.<br>(2) Ngừng dùng một nhóm món chỉ chặn dùng mới (cơ cấu mới, món mới); gói, bảng giá và thực đơn đang dùng giữ nguyên. | UC-25, UC-27, UC-29 |
| Q-60 | Đã chốt | **Mã số thuế và kích hoạt** (chốt 13/11/2026; giải R-01, R-02, R-06, R-07): MST 10 số hoặc 10 số kèm hậu tố 3 số, lưu chuẩn hóa; mỗi MST (kể cả chi nhánh) là một tổ chức độc lập. MST duy nhất **theo loại tổ chức**, chỉ tính tổ chức đã kích hoạt; bản ghi tổ chức chỉ tạo khi kích hoạt và MST được kiểm tra lại lúc đó. MST đang chờ kích hoạt thì báo và cho gửi lại link; đăng ký chưa kích hoạt quá 7 ngày tự hủy. Sửa Q-44 *(Bổ sung bởi Q-75: không tính doanh nghiệp đang bị khóa.)* | UC-01, UC-02 |
| Q-61 | Đã chốt | **Trạng thái và khóa doanh nghiệp** (chốt 13/11/2026; giải R-03): doanh nghiệp `ACTIVE` / `DISABLED`. Quản trị nền tảng khóa, mở khóa bằng **UC-42** (giai đoạn 1), lý do bắt buộc; chỉ khóa được khi doanh nghiệp không có hợp đồng chưa kết thúc. Doanh nghiệp bị khóa thì mọi tài khoản không đăng nhập được. Khóa doanh nghiệp đang có hợp đồng thuộc giai đoạn 2 | UC-03, UC-42 |
| Q-62 | Đã chốt | **Hồ sơ nhân viên của Admin đăng ký** (chốt 13/11/2026; giải R-04): khi kích hoạt, hệ thống tạo hồ sơ với mã NV tạm `ADMIN-01`, phòng ban "Chưa phân loại"; lần đăng nhập đầu nhắc cập nhật; mã tạm không chặn đặt món | UC-01, UC-04, UC-32 |
| Q-63 | Đã chốt | **Bếp** (chốt 13/11/2026; giải R-05, thu hẹp theo ADR-006): giai đoạn 1 mỗi NCC đúng một bếp, tạo từ địa chỉ bếp khi đăng ký, sửa trong hồ sơ; lưu dạng danh sách. Nhiều bếp và chọn bếp cho hợp đồng thuộc giai đoạn 2 | UC-02, UC-11, UC-18 |
| Q-64 | Đã chốt | **Phiên đăng nhập và quyền** (chốt 13/11/2026; giải R-10, R-11): đổi quyền, vô hiệu hóa tài khoản, khóa doanh nghiệp có hiệu lực ngay; phiên hết hạn sau 30 phút không thao tác. Tài khoản quản trị nền tảng tạo bằng dữ liệu khởi tạo, không có màn hình quản lý ở giai đoạn 1 | UC-03, UC-04, UC-42 |
| Q-65 | Đã chốt | **Lần gửi xác minh** (chốt 13/11/2026; giải R-12): mỗi lần gửi có trạng thái `SUBMITTED` / `NEEDS_INFO` / `RESUBMITTED`; NCC vẫn `PENDING_VERIFICATION`; danh sách chờ xét chỉ hiện `SUBMITTED`, `RESUBMITTED`, sắp theo ngày gửi gần nhất. NCC bổ sung và gửi lại ở UC-11 (S-07, 14/11/2026) | UC-02, UC-06, UC-11 |
| Q-66 | Đã chốt | **Quan hệ hợp tác** (chốt 13/11/2026; giải R-35): `ACTIVE` / `ENDED`. Mỗi bên kết thúc được khi không còn hợp đồng chưa kết thúc; bảng giá `PENDING` chuyển `CANCELLED`; lịch sử giữ nguyên; hợp tác lại bằng lời mời mới. Thao tác thuộc UC-21 | UC-13, UC-14, UC-16, UC-21 |
| Q-67 | Đã chốt | **Hợp đồng kế tiếp** (chốt 13/11/2026; giải R-44): thời hạn các hợp đồng chưa kết thúc của cùng cặp không giao nhau; lập và xác nhận được hợp đồng mới khi hợp đồng cũ còn `ACTIVE`. Hợp đồng `CONFIRMED` được thiết lập khung và thực đơn tuần; đặt món chỉ cho ngày trong thời hạn. Chép khung từ hợp đồng cũ thuộc giai đoạn 2. Sửa Q-09, bổ sung Q-10 | UC-18, UC-19, UC-26, UC-27, UC-29, UC-32 |
| Q-68 | Đã chốt | **Hủy hợp đồng chưa có hiệu lực** (chốt 13/11/2026; giải R-49): hợp đồng `CONFIRMED` hủy theo thỏa thuận (một bên đề xuất kèm lý do, bên kia xác nhận) sang `CANCELLED`; lượt đặt chưa chốt bị hủy | UC-19, UC-21 |
| Q-69 | Đã chốt | **Ngày chấm dứt và yêu cầu chấm dứt** (chốt 13/11/2026; giải R-106, R-107): ngày chấm dứt là ngày phục vụ cuối; `TERMINATED` từ 00:00 hôm sau; ngày chấm dứt từ ngày mai trở đi và trước ngày kết thúc. Mỗi hợp đồng tối đa một yêu cầu chấm dứt đang mở (thông báo đơn phương hoặc đề xuất thỏa thuận) | UC-21 |
| Q-70 | Đã chốt | **Bảng kê cuối** (chốt 13/11/2026; giải R-105): chu kỳ Tuần, Tháng, Quý tạo bảng kê cuối đúng lịch (00:00 ngày thứ hai sau ngày phục vụ cuối) gồm đơn đã hoàn thành; đơn hoàn thành sau đó vào **bảng kê bổ sung** mang nhãn **Trễ**, hạn thanh toán tính từ ngày tạo *(Thay bởi Q-94: không còn bảng kê cuối tự động và bảng kê bổ sung "Trễ"; F lập thêm bảng kê cho kỳ cuối.)* | UC-21, UC-22 |
| Q-71 | Đã chốt | **Người nhận và cách gửi thông báo** (chốt 13/11/2026; giải R-131, R-132): bảng sự kiện thông báo ở cuối mục 4; sự kiện của doanh nghiệp gửi mọi Admin, của NCC gửi tài khoản NCC; thông báo cho nhân viên không chứa giá; không tắt được email. Thông báo qua hàng đợi ghi trong cùng giao dịch, có khóa chống trùng, thử lại tối đa 5 lần; lỗi email không làm hỏng nghiệp vụ. Bổ sung Q-43 | UC-41, mọi UC có thông báo |
| Q-72 | Đã chốt | **Email không đổi được** (chốt 13/11/2026, áp dụng mọi giai đoạn; giải R-134): không có chức năng đổi email; nhân viên muốn dùng email khác thì Admin vô hiệu hóa tài khoản cũ và tạo tài khoản mới với email mới | UC-04, UC-41 |
| Q-73 | Đã chốt | **Chi tiết bổ sung khi ghi Q-60 → Q-72** (đề xuất và người dùng xác nhận 13/11/2026):<br>(1) Trang tài khoản cá nhân (UC-41): sửa họ tên, số điện thoại; đổi mật khẩu phải nhập mật khẩu hiện tại; quên mật khẩu luôn báo "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.", link 24 giờ dùng một lần; danh sách thông báo có đánh dấu đã đọc, bấm vào mở đúng đối tượng.<br>(2) Khóa doanh nghiệp thì lời mời hợp tác đang chờ của doanh nghiệp chuyển `CANCELLED`; mở khóa thì tài khoản trở lại trạng thái trước khi khóa.<br>(3) Hủy hợp đồng `CONFIRMED` thì khung và thực đơn tuần đã lập không còn dùng.<br>(4) Ví dụ "năm 2028 A kết thúc quan hệ với F" và ví dụ bảng kê bổ sung ngày 03/04/2027.<br>(5) Cảnh báo (không chặn) khi điền cùng một món vào hai dòng của một nhóm có lựa chọn trong cùng ngày, vì nhân viên sẽ phải chọn giữa hai món giống nhau (Q-74) | UC-21, UC-29, UC-41, UC-42 |
| Q-74 | Đã chốt | **Số lượng chọn dùng chung cho mọi nhóm món** (chốt 13/11/2026; sửa Q-11, Q-55, Q-58(4); giải lại R-25 theo phương án (2) của bản rà soát điểm mù):<br>(1) Mọi yêu cầu nhóm món, cả Món chính lẫn Món phụ, có Số lượng chọn n, mặc định 1, với 1 ≤ n ≤ k (k là số cơ cấu món của nhóm). n < k: nhân viên chọn từ 1 tới n món; n = k: cả nhóm đi kèm (thay cho giá trị để trống).<br>(2) Nhóm có lựa chọn, kể cả nhóm Món phụ, bắt buộc chọn ít nhất 1 món.<br>(3) Tránh đổi nghĩa gói vì giá trị mặc định: form gói hiện nghĩa của n; thêm cơ cấu món vào nhóm thì hệ thống hỏi lại n; bảng giá và so sánh phiên bản ghi nghĩa này để doanh nghiệp xác nhận. Thêm hoặc bớt cơ cấu món làm n > k thì phải sửa n.<br>(4) Loại món giữ vai trò: đúng một nhóm Món chính mỗi phần, hiển thị, dòng đơn theo món chính, ẩn phần khi không còn món chính (Q-55).<br>(5) Lượt đặt lưu mọi món đã chọn. Đơn ghi số phần của từng món thuộc nhóm có lựa chọn; món thuộc nhóm đi kèm có số phần bằng số suất của phần.<br>(6) Ô trống lúc mở đặt món (Q-55): số lượng chọn trong ngày là số nhỏ hơn giữa n và số món còn lại; bằng số món còn lại thì đi kèm.<br>(7) Giai đoạn 2: file đặt hộ có một cột cho mỗi nhóm có lựa chọn; phiếu tổng hợp, đơn bổ sung và danh sách phát suất ghi cả món phụ đã chọn. | UC-16, UC-17, UC-28, UC-29, UC-32, UC-34; giai đoạn 2: UC-23, UC-33, UC-35, UC-36, UC-40 |
| Q-75 | Đã chốt | **Mã số thuế của doanh nghiệp bị khóa** (đề xuất G-27 khi đặc tả UC-42, người dùng chấp nhận 13/11/2026; bổ sung Q-60, Q-61): doanh nghiệp `DISABLED` không tính vào ràng buộc duy nhất của mã số thuế, để bên đúng đăng ký lại sau khi quản trị khóa tổ chức đăng ký sai; mở khóa bị chặn nếu mã số thuế đã thuộc một doanh nghiệp khác đang hoạt động. Email của các tài khoản thuộc doanh nghiệp bị khóa vẫn bị giữ (Q-45) | UC-01, UC-02, UC-42 |
| Q-76 | Đã chốt | **Hồ sơ, tìm kiếm và lời mời** (chốt 15/11/2026; giải R-13, R-17, R-18, R-27, R-29, R-30, R-33):<br>(1) Trang tìm kiếm chỉ hiện NCC `VERIFIED` đã khai đủ thông tin bắt buộc của hồ sơ (tên hiển thị, khu vực giao, năng lực, ít nhất một ca phục vụ). Khi hồ sơ chưa đủ, màn hình hồ sơ của NCC liệt kê các mục còn thiếu để được hiển thị.<br>(2) NCC chưa có gói nào trong bảng giá mẫu vẫn được hiển thị, thẻ kết quả ghi "Chưa có giá tham khảo"; NCC này không khớp bộ lọc giá và xếp cuối khi sắp theo giá.<br>(3) Sắp xếp theo giá tham khảo dùng giá mẫu thấp nhất, cùng tiêu chí với bộ lọc giá; bằng nhau thì xếp theo tên hiển thị.<br>(4) Có ô tìm theo tên NCC (tên hiển thị hoặc tên pháp lý), không phân biệt chữ hoa, chữ thường và dấu. Khi có từ khóa, hệ thống bỏ bộ lọc khu vực mặc định.<br>(5) Hồ sơ chi tiết mở bằng đường dẫn trực tiếp chỉ khi NCC đang được hiển thị trên trang tìm kiếm; trường hợp khác hệ thống báo "Nhà cung cấp hiện không công khai." Doanh nghiệp đang có quan hệ hợp tác `ACTIVE` với NCC vẫn xem được hồ sơ, không có nút gửi lời mời.<br>(6) Nhãn "Có chứng nhận ATTP" được tính lúc hiển thị: nhãn hiện khi ngày hết hạn từ hôm nay trở đi, tức giấy còn hiệu lực hết ngày hết hạn. Nhắc giấy sắp hết hạn thuộc giai đoạn 2.<br>(7) Gói mẫu đã có trong bảng giá mẫu hoặc đã được chép vào bảng giá riêng thì không xóa được, chỉ ngừng dùng (gói chuyển từ `ACTIVE` sang `INACTIVE`, như món ở G-09): gói ngừng dùng không hiện trên hồ sơ và không được chép vào bảng giá mới; các bảng giá đã có giữ nguyên. Gói chưa từng được dùng thì xóa được. Mã gói không tái sử dụng (Q-58).<br>(8) Các ô "Gửi thực đơn mẫu", "Gửi bảng giá" trong lời mời chỉ được lưu và hiển thị cho NCC; hệ thống không tạo việc cần làm và không nhắc | UC-11, UC-12, UC-13, UC-28 |
| Q-77 | Đã chốt | **Phiên bản bảng giá** (chốt 15/11/2026; giải R-36 đến R-41; sửa G-11, làm rõ Q-18, Q-53):<br>(1) Mỗi cặp doanh nghiệp và NCC có tối đa một phiên bản đang chờ: phiên bản `PENDING`, hoặc phiên bản `CONFIRMED` chưa tới ngày hiệu lực. Khi đang có phiên bản `PENDING`, NCC muốn sửa thì thu hồi phiên bản đó về nháp. Khi đang có phiên bản `CONFIRMED` chờ hiệu lực, NCC soạn được bản nháp nhưng chỉ gửi được sau khi phiên bản đó có hiệu lực.<br>(2) Mỗi cặp có tối đa một bản `DRAFT`; bấm "Tạo phiên bản mới" khi đã có bản nháp thì hệ thống mở lại bản nháp đó. Bản mới chép từ phiên bản `CONFIRMED` nếu có, nếu không thì từ phiên bản `ACTIVE`; nếu chưa có phiên bản nào được xác nhận thì chép từ phiên bản bị từ chối gần nhất. Số phiên bản được cấp khi gửi lần đầu.<br>(3) Ngày hiệu lực thực tế được tính ngay lúc doanh nghiệp xác nhận: là ngày áp dụng đề xuất nếu doanh nghiệp xác nhận trước ngày đó; nếu xác nhận vào chính ngày đề xuất hoặc muộn hơn thì là ngày hôm sau ngày xác nhận. Quy tắc này áp dụng cả cho phiên bản chỉ đổi giá. Với phiên bản đổi cơ cấu, nếu ngày đó đã có ca của hợp đồng mở đặt món thì ngày hiệu lực lùi sang ngày đầu tiên mà mọi ca của hợp đồng đều chưa mở.<br>(4) Cơ cấu của các thực đơn tuần đã khởi tạo được cập nhật ngay lúc doanh nghiệp xác nhận, cho các ngày từ ngày hiệu lực thực tế trở đi. Tác vụ lúc 00:00 ngày hiệu lực chỉ chuyển trạng thái `CONFIRMED` sang `ACTIVE` và phiên bản trước sang `SUPERSEDED`. Giá và cơ cấu của một ngày luôn tra theo ngày phục vụ, không theo trạng thái hiện tại.<br>(5) Thực đơn phục vụ lưu mã gói, không lưu gói của một phiên bản cụ thể; giá và cơ cấu được tra theo mã gói và ngày phục vụ. Tên gói sửa được qua phiên bản mới, mã gói cố định (Q-58).<br>(6) Phiên bản mới bỏ một gói được tính là đổi cơ cấu. Khi gửi, nếu gói bị bỏ đang gắn với thực đơn phục vụ, hệ thống cảnh báo NCC. Từ ngày hiệu lực, thực đơn phục vụ của gói đó không còn xuất hiện trong thực đơn tuần (Q-80), NCC và Admin doanh nghiệp nhận thông báo | UC-16, UC-17, UC-27, UC-29, UC-34 |
| Q-78 | Đã chốt | **Hợp đồng** (chốt 15/11/2026; giải R-43, R-45, R-46, R-47, R-48, R-95; sửa Q-52 về phạm vi):<br>(1) NCC thu hồi được hợp đồng `SENT` về `DRAFT` khi doanh nghiệp chưa phản hồi; hệ thống báo cho doanh nghiệp, file PDF đã gửi không còn giá trị. NCC hủy được hợp đồng `DRAFT` hoặc `REJECTED`, kèm lý do; hợp đồng chuyển `CANCELLED`. Giới hạn một hợp đồng đang soạn hoặc chờ xác nhận (G-12) chỉ tính các hợp đồng `DRAFT`, `SENT`, `REJECTED`.<br>(2) Phạm vi ghi theo từng loại bữa: mỗi dòng gồm loại bữa, các ngày phục vụ trong tuần và số suất dự kiến mỗi ngày (tối thiểu, tối đa). Ngày áp dụng của thực đơn phục vụ được kiểm tra theo dòng phạm vi của loại bữa của ca. Ví dụ bữa Trưa từ Thứ Hai đến Thứ Bảy, bữa Tối từ Thứ Hai đến Thứ Sáu.<br>(3) Phần A: hệ thống điền tên pháp lý, mã số thuế và địa chỉ từ hồ sơ hai bên. Người đại diện, chức vụ của hai bên và tài khoản nhận tiền của NCC do NCC nhập; hệ thống điền sẵn từ hợp đồng gần nhất (của cặp hai bên với người đại diện, của NCC với tài khoản nhận tiền). Tài khoản nhận tiền bỏ khỏi hợp đồng theo Q-87. NCC sửa được trước khi gửi, và hợp đồng lưu các giá trị này.<br>(4) Khi gửi, ngày bắt đầu không được ở quá khứ. Nếu bảng giá chưa có hiệu lực tại ngày bắt đầu, hệ thống cảnh báo nhưng không chặn; những ngày chưa có giá thì thực đơn phục vụ không xuất hiện (Q-80), nên không phát sinh đặt món.<br>(5) Số hợp đồng đánh theo dãy riêng của từng NCC và năm lập (vd HĐ-2026-0015 là duy nhất trong các hợp đồng của Phúc Lộc), được cấp khi tạo bản nháp và không tái sử dụng, kể cả khi hợp đồng bị hủy.<br>(6) Phần B là văn bản tĩnh, được chép từ mẫu vào hợp đồng khi tạo, không có trường trộn. Số liệu vận hành chỉ nằm ở Phần A; Phần B dẫn chiếu "theo Phần A". Sửa mẫu không làm thay đổi hợp đồng đã tạo | UC-18, UC-19, UC-26, UC-27 |
| Q-79 | Đã chốt | **Kích hoạt lại tài khoản nhân viên** (chốt 15/11/2026; giải R-55): mã nhân viên là duy nhất trong một doanh nghiệp, tính cả nhân viên đã bị vô hiệu hóa. Admin doanh nghiệp bấm "Kích hoạt lại" một tài khoản `DISABLED` thì tài khoản chuyển `ACTIVE` và hệ thống gửi email đặt mật khẩu mới (link có hiệu lực 24 giờ, G-02); lịch sử đặt món giữ nguyên. Ví dụ anh Minh nghỉ việc tháng 12/2026 rồi quay lại tháng 06/2027 thì chị Lan kích hoạt lại tài khoản cũ của anh | UC-04 |
| Q-80 | Đã chốt | **Khung và thực đơn tuần** (chốt 15/11/2026; giải R-22, R-57, R-58, R-61, R-62, R-63, R-66, R-69, R-94):<br>(1) Món ngừng sử dụng không bị gỡ khỏi các ô đã điền. Hệ thống liệt kê các ô từ hôm nay trở đi và các thực đơn phục vụ đang dùng món đó làm món mặc định, để NCC tự đổi. Món mặc định đã ngừng sử dụng bị bỏ qua khi khởi tạo thực đơn tuần và khi lấp ô trống lúc mở đặt món (Q-55).<br>(2) Ca chưa có trong thực đơn tuần nào đã khởi tạo thì xóa được; ca đã có thì không xóa được. Ngừng một ca từ một ngày nhất định đi cùng phụ lục thu hẹp phạm vi (giai đoạn 2).<br>(3) Giờ giao dự kiến nằm trong ngày phục vụ D. Giờ mở và giờ đóng đặt món nằm trong khoảng từ 00:00 ngày D-1 tới trước giờ giao. Bữa giao sau nửa đêm được khai là bữa của ngày hôm sau.<br>(4) Giờ mở, giờ đóng và giờ giao mẫu của từng loại bữa nằm trong dữ liệu khởi tạo của danh mục loại bữa (vd Trưa: mở 14:00 ngày D-1, đóng 09:00 ngày D, giao 11:15). Quản trị sửa các giá trị này qua UC-09 ở giai đoạn 2.<br>(5) Thực đơn phục vụ chỉ xuất hiện ở những ngày mà phiên bản bảng giá áp dụng vào ngày đó có gói của nó. Những ngày khác bị bỏ qua khi khởi tạo hay cập nhật thực đơn tuần, và hệ thống báo cho NCC. Khi NCC chọn một gói chưa có hiệu lực, màn hình thực đơn phục vụ ghi "Gói có hiệu lực từ <ngày>".<br>(6) "Cập nhật cấu hình mới nhất" đồng bộ cho các ngày chưa mở đặt món theo cả hai chiều: thực đơn phục vụ mới hoặc ngày áp dụng mới thì được thêm và điền món mặc định; thực đơn phục vụ bị xóa hoặc bị bớt ngày thì bị gỡ khỏi các ngày đó; món ở các dòng còn lại giữ nguyên. Hệ thống hiện bản xem trước (phần được thêm, phần bị gỡ, số ô mất món) và chỉ áp dụng khi NCC xác nhận.<br>(7) Ca chỉ mở đặt món cho ngày thuộc thực đơn tuần đã công bố. Tới giờ mở mà tuần chưa công bố thì ca chưa mở, và hệ thống báo ngay cho NCC và Admin doanh nghiệp. NCC công bố muộn thì các ca chưa tới giờ đóng được mở ngay, giờ đóng giữ nguyên. Đơn vị công bố vẫn là cả tuần.<br>(8) Tuần được đánh số theo ISO 8601 và luôn hiển thị kèm khoảng ngày (vd Tuần 53/2026, từ 28/12/2026 đến 03/01/2027). Mỗi thực đơn tuần được xác định bằng hợp đồng và ngày Thứ Hai của tuần.<br>(9) Màn hình thực đơn của nhân viên mặc định hiện các ngày có ca đang mở hoặc sắp mở trong 7 ngày tới, không giới hạn trong một tuần, và có nút chuyển tuần. *(Sửa 01/12/2026: màn hình hiện theo tuần Thứ Hai đến Chủ Nhật, mặc định tuần hiện tại, xem BR-32.13.)* Không có ca nào thì hệ thống báo "Không có ca nào đang mở hoặc sắp mở." | UC-25, UC-26, UC-27, UC-29, UC-32 |
| Q-81 | Đã chốt | **Đơn hàng và giao nhận** (chốt 15/11/2026; giải R-71, R-72, R-75, R-76, R-79; làm rõ G-16, Q-14):<br>(1) Dòng đơn lưu bản sao tại thời điểm chốt: mã gói, tên gói, tên phần, mã món, tên món và đơn giá. Phiếu giao nhận và bảng kê đọc từ bản sao, nên đổi tên gói hay tên món sau đó không làm đổi chứng từ cũ.<br>(2) Mỗi đơn có mã dạng `<số hợp đồng>-<ngày phục vụ yyyyMMdd>-<số thứ tự>` (vd HĐ-2026-0015-20261026-01); số thứ tự đếm theo hợp đồng và ngày phục vụ; đơn bổ sung (giai đoạn 2) lấy số kế tiếp (sửa bởi Q-92). Mã đơn hiện trên phiếu giao nhận và bảng kê.<br>(3) Khi bấm Đã giao, người giao hàng ghi số giao theo từng gói và phần, mặc định bằng số suất của đơn, chỉ được giảm và phải ghi lý do khi giảm. Số thực nhận mặc định khi doanh nghiệp xác nhận nhận hàng, và số chấp nhận khi NCC đánh dấu Hoàn thành, đều lấy theo số giao.<br>(4) Admin doanh nghiệp xác nhận nhận hàng được cả khi đơn còn `DELIVERING` (người giao hàng quên bấm Đã giao): hệ thống ghi giờ giao thực tế bằng thời điểm xác nhận, đánh dấu "Giờ giao do doanh nghiệp ghi", lấy số giao bằng số suất của đơn, rồi chuyển đơn sang `COMPLETED`.<br>(5) Hằng ngày, hệ thống nhắc NCC và Admin doanh nghiệp các đơn còn `CLOSED`, `DELIVERING` hoặc `DELIVERED` sau ngày phục vụ. Hệ thống không tự hoàn thành đơn; NCC đánh dấu Hoàn thành theo Q-14. Thao tác "Giao thất bại" thuộc giai đoạn 2, cùng hủy phục vụ đột xuất | UC-22, UC-34, UC-37, UC-38 |
| Q-82 | Đã chốt | **Ghi nhận thanh toán và quá hạn** (chốt 15/11/2026; giải R-81, R-82):<br>(1) Lần thu ghi nhầm không sửa trực tiếp. Lần thu mới ghi ở trạng thái `RECORDED`. NCC bấm "Hủy lần thu" kèm lý do; lần thu được giữ lại với trạng thái `VOIDED` và không tính vào số đã thu. Hệ thống tính lại trạng thái bảng kê, thông báo cho Admin doanh nghiệp và ghi nhật ký (NFR-09).<br>(2) Ngày hạn thanh toán vẫn còn trong hạn; bảng kê chưa thu đủ được đánh dấu `OVERDUE` từ 00:00 ngày kế tiếp. `OVERDUE` là cờ riêng, đi kèm `UNPAID` hoặc `PARTIALLY_PAID`. Hệ thống nhắc vào ngày đầu quá hạn, sau đó cứ 7 ngày nhắc một lần cho tới khi thu đủ | UC-22 |
| Q-83 | Đã chốt | **Đặt lại sau khi hủy** (chốt 18/11/2026, khi rà Class Diagram): nhân viên hủy rồi đặt lại trong cùng ngày và ca thì hệ thống tạo lượt đặt mới; lượt đã hủy giữ ở `CANCELLED`. Giới hạn một suất cho mỗi loại bữa mỗi ngày (Q-23) tính trên các lượt chưa hủy. Đề nghị bổ sung vế này vào BR-32.4 khi cập nhật đặc tả | UC-32 |
| Q-84 | Đã chốt | **Gói trong phiên bản bảng giá** (chốt 18/11/2026, khi rà Class Diagram): gói trong mỗi phiên bản là bản chép riêng của gói kèm cơ cấu suất (khớp BR-16.12: phiên bản chép gói từ bảng giá mẫu hoặc phiên bản trước). Phiên bản đổi cơ cấu chỉ sửa bản chép của mình | UC-16, UC-17 |
| Q-85 | Đã chốt | **Kết quả của lần gửi xác minh khi được duyệt** (chốt 19/11/2026, khi rà Class Diagram): quản trị bấm "Xác minh" thì lần gửi xác minh chuyển sang `VERIFIED`, cùng lúc NCC chuyển `VERIFIED` (UC-06 bước 6). Lịch sử xác minh (BR-06.4) ghi kết quả bằng trạng thái này. Đề nghị bổ sung vào UC-06 bước 6 và bảng Các trạng thái khi cập nhật đặc tả | UC-06 |
| Q-86 | Đã chốt | **Giai đoạn 2.** **Thanh toán bằng mã VietQR và tự động ghi nhận** (chốt 19/11/2026): phiếu thanh toán `PENDING` của giai đoạn 1 (Q-87) với phương thức Chuyển khoản đã có mã VietQR từ giai đoạn 1 (Q-93); dịch vụ báo biến động số dư gửi webhook, hệ thống khớp giao dịch với phiếu theo mã (bỏ ký tự không phải chữ hoặc số trước khi so, vì ngân hàng có thể bỏ dấu gạch; chỉ tìm trong phiếu của NCC sở hữu tài khoản) và tự chuyển phiếu sang `RECORDED`. Hệ thống chỉ ghi nhận số tiền thực nhận (thiếu thì `PARTIALLY_PAID`), NCC tự đối soát và xử lý chênh lệch với doanh nghiệp. Webhook lỗi thì NCC kiểm tra tài khoản ngân hàng và ghi nhận thủ công. Doanh nghiệp chọn một tài khoản trong các phương thức thanh toán của NCC (Q-87) khi thanh toán. Giai đoạn 1 giữ ghi nhận thủ công (BR-22.6, BR-22.7). Chi tiết: `scenario-phase2.md` GĐ12 | UC-22 |
| Q-87 | Đã chốt | **Phương thức thanh toán của NCC** (chốt 19/11/2026): NCC tự khai các phương thức thanh toán: Tiền mặt, hoặc Chuyển khoản kèm ngân hàng, số tài khoản và chủ tài khoản; được khai nhiều tài khoản. Hợp đồng **không ghi** phương thức và tài khoản nhận tiền, để hai bên đổi cách trả linh động mà không phải lập lại hợp đồng, vd khi ngân hàng bị lỗi. Bảng kê hiển thị các phương thức đang dùng; mỗi lần thu ghi một phương thức đang dùng. Phương thức đã dùng cho lần thu chỉ ngưng dùng, không xóa và không sửa thông tin tài khoản (muốn đổi thì thêm phương thức mới). Hướng thanh toán đi từ bảng kê: mỗi bảng kê phát sinh các lần thu của mình, trả nhiều lần, mỗi lần một phần tiền; không ghi một khoản tiền chung rồi cấn trừ vào nhiều bảng kê, không có khoản trả trước. <br>**Phiếu thanh toán**: Admin doanh nghiệp mở bảng kê, chọn phương thức và bấm "Thanh toán"; hệ thống tạo một lần thu ở `PENDING` với số tiền yêu cầu bằng số còn phải thu và một mã phiếu. Phiếu giữ `PENDING`, không có thời hạn, cho tới khi NCC xác nhận đã thu (số tiền thực nhận, phương thức thực tế) thì chuyển `RECORDED`. Mỗi bảng kê tối đa một phiếu `PENDING`. Giai đoạn 1 có Tiền mặt và Chuyển khoản, xác nhận thủ công; thay luồng "Báo đã thanh toán" kèm chứng từ. Khai phương thức trong UC-22 (luồng 4b); sửa BR-18.6, BR-18.13 và Q-78 (3) | UC-18, UC-22, UC-37 |
| Q-88 | Đã chốt | **Lập bảng kê thủ công** (chốt 19/11/2026): NCC lập bảng kê cho một hợp đồng khi kỳ thanh toán đã kết thúc mà các đơn `COMPLETED` của kỳ chưa vào bảng kê nào, vd tác vụ tự động bị lỗi. Không lập cho kỳ chưa kết thúc. Kỳ, đơn, tổng tiền và hạn tính theo cùng quy tắc với bảng kê tự động; NCC chỉ chọn kỳ, không nhập hay sửa số liệu. Mỗi kỳ chỉ một bảng kê; tác vụ tự động bỏ qua kỳ đã có bảng kê. Ghi nhật ký. UC-22 luồng 1e, BR-22.15 *(Thay bởi Q-94: lập bảng kê là luồng chính của F, không còn tác vụ tự động.)* | UC-22 |
| Q-89 | Đã chốt | **Độ mạnh mật khẩu** (chốt 19/11/2026, khi làm UC-01): mật khẩu từ 8 đến 72 ký tự (72 là giới hạn của BCrypt), có ít nhất một chữ cái và một chữ số. Câu lỗi: "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số." Áp cho mọi nơi đặt mật khẩu | UC-01, UC-02, UC-04, UC-41 |
| Q-90 | Đã chốt | **Định dạng số điện thoại** (chốt 19/11/2026, khi làm UC-01): số Việt Nam 10 chữ số, bắt đầu bằng 0; được nhập kèm khoảng trắng, dấu chấm, dấu gạch; lưu dạng chỉ chữ số (vd 0909123456) | UC-01, UC-02, UC-04, UC-41 |
| Q-91 | Đã chốt | **Mã món, mã gói và nhóm món** (chốt 25/11/2026, khi rà các trường định danh):<br>(1) Mã món và mã gói do hệ thống cấp khi lưu thành công, không do NCC nhập. Mã món gồm chữ M và số thứ tự 5 chữ số (vd M00001), mã gói gồm chữ G và số thứ tự 5 chữ số (vd G00001); vượt 99999 thì mã dài thêm. Mỗi NCC có dãy số riêng cho từng loại.<br>(2) Mã không sửa được sau khi tạo và không được tái sử dụng, kể cả khi món hoặc gói bị xóa. Gói chép vào bảng giá giữ mã của gói mẫu (Q-84).<br>(3) Nhóm món không có mã; tên nhóm là duy nhất trong một NCC, không phân biệt chữ hoa và chữ thường.<br>(4) Mã luôn hiển thị kèm tên; danh sách sắp theo số thứ tự. Sửa BR-25.1, BR-25.6, BR-28.7 |
| Q-92 | Đã chốt | **Mã đơn không chứa loại bữa** (chốt 25/11/2026, khi rà các trường định danh):<br>(1) Mã đơn dạng `<số hợp đồng>-<ngày phục vụ yyyyMMdd>-<số thứ tự>`, số thứ tự 2 chữ số, đếm riêng theo hợp đồng và ngày phục vụ, bắt đầu từ 01 (vd HĐ-2026-0015-20261026-01).<br>(2) Mã cấp khi đơn được tạo: giai đoạn 1 lúc chốt ca (UC-34); giai đoạn 2 lúc lập đơn bổ sung (UC-36). Số đi theo thứ tự tạo đơn trong ngày nên không cho biết bữa nào; loại bữa luôn hiển thị cạnh mã trên màn hình đơn, phiếu giao nhận và bảng kê.<br>(3) Ca không có lượt đặt không tạo đơn và không giữ số (BR-34.4). Số không tái sử dụng, kể cả khi đơn bị hủy.<br>(4) Giữ ngày trong mã để đối chiếu khiếu nại theo ngày (R-72). Không dùng id của loại bữa vì là khóa kỹ thuật, khác nhau giữa các môi trường. Sửa BR-34.9, Q-81 (2) |
| Q-93 | Đã chốt | **Mã phiếu, thanh toán bằng mã QR và số bảng kê** (chốt 25/11/2026, khi rà các trường định danh):<br>(1) Mã phiếu thanh toán dạng `PM-<năm>-<5 chữ số>` (vd PM-2026-00008), số bảng kê dạng `BK-<năm>-<5 chữ số>` (vd BK-2026-00003). Mỗi loại có dãy riêng theo NCC (tenant) và năm tạo; số không tái sử dụng; vượt 99999 thì số dài thêm. Mã chỉ duy nhất trong một NCC.<br>(2) Nội dung chuyển khoản do hệ thống tạo dạng `<mã phiếu> <số hợp đồng không dấu và không có dấu gạch>` (vd PM-2026-00008 HD20260015); doanh nghiệp không tự ghi.<br>(3) Chọn Chuyển khoản và bấm "Thanh toán" thì hệ thống mở hộp thoại gồm thông tin tài khoản, số tiền, nội dung chuyển khoản và mã VietQR do hệ thống tạo theo chuẩn của NAPAS (không gửi dữ liệu ra dịch vụ ngoài). Ngân hàng của phương thức Chuyển khoản chọn từ danh mục có mã ngân hàng. Tiền mặt giữ luồng hiện tại.<br>(4) Chế độ demo: hộp thoại có nút "Xác nhận đã thanh toán"; bấm thì phiếu chuyển `RECORDED` với số tiền thực nhận bằng số tiền yêu cầu, phương thức Chuyển khoản, ngày nhận hôm nay, nguồn "Mô phỏng"; bảng kê tính lại, NCC nhận thông báo và vẫn hủy được lần thu. Môi trường thật ẩn nút này, NCC xác nhận thủ công.<br>(5) Giai đoạn 2 thay xác nhận thủ công bằng webhook (Q-86); mã VietQR có từ giai đoạn 1. Sửa BR-22.12, BR-22.14, thêm BR-22.16, BR-22.17 | UC-22 |
| Q-94 | Đã chốt | **Bảng kê do nhà cung cấp lập** (chốt 25/11/2026, khi thiết kế đợt 8; bổ sung sau review cùng ngày):<br>(1) Với chu kỳ Tuần, Tháng, Quý, hệ thống không tự lập bảng kê. F chọn một kỳ đã kết thúc (kỳ đầu, kỳ cuối cắt theo thời hạn hợp đồng); hệ thống gom các đơn `COMPLETED` có ngày phục vụ trong kỳ và chưa vào bảng kê, tính tổng tiền; F không nhập hay sửa số liệu. Đơn hoàn thành sau khi kỳ đã có bảng kê thì F lập thêm một bảng kê cho chính kỳ đó (một kỳ có thể có nhiều bảng kê).<br>(2) Bảng kê lập ra ở trạng thái **Nháp** (`DRAFT`), chỉ F thấy, sửa được hạn thanh toán. F bấm "Gửi bảng kê" thì hệ thống cấp số BK, chuyển sang *Chờ thanh toán* (`UNPAID`), khóa hạn thanh toán và gửi email cho A.<br>(3) **Hạn thanh toán ghi trên bảng kê**: hệ thống đề xuất ngày cuối kỳ cộng số ngày thanh toán theo hợp đồng; ngày đó đã qua lúc lập (lập muộn) thì đề xuất ngày lập cộng số ngày thanh toán. Khi thiết lập hay thay đổi: không trước ngày lập, không sau ngày kết thúc hợp đồng cộng số ngày thanh toán; khi gửi: không trước ngày gửi.<br>(4) Chu kỳ Ngày giữ tự động: hệ thống tự lập và gửi bảng kê cho đơn ngay khi đơn `COMPLETED`, hạn bằng ngày hoàn thành (Q-54).<br>(5) **Trễ hạn** tính theo hạn trên bảng kê: lần thu có ngày nhận sau hạn được gắn nhãn "Trễ hạn"; bảng kê đã gửi, qua hạn mà chưa thu đủ vẫn bị đánh dấu Quá hạn và nhắc A như Q-82.<br>(6) Bỏ tác vụ tạo bảng kê theo kỳ, bảng kê cuối tự động, bảng kê bổ sung "Trễ" và ghi chú "đơn chuyển kỳ". Thay Q-70, Q-88 và lịch tạo bảng kê của Q-36. Sửa BR-22.1, BR-22.2, BR-22.4, BR-22.5, BR-22.8 đến BR-22.10, BR-22.15, BR-22.16, BR-21.8; UC-22 thêm bước gửi bảng kê nên các bước sau lùi 2 số | UC-21, UC-22 |

## 6. Ngoài phạm vi giai đoạn 1

- Hóa đơn điện tử VAT.
- Chữ ký số.
- Giao hàng qua bên thứ ba (Grab, Be…).
- Thanh toán trực tuyến qua cổng thanh toán (VNPay, MoMo…). Mã VietQR chuyển khoản có từ giai đoạn 1 (Q-93); tự động ghi nhận qua webhook thuộc giai đoạn 2 (Q-86).
- **Các UC và tính năng giai đoạn 2** theo ADR-006: 16 UC (UC-05, 07, 08, 09, 10, 15, 20, 23, 24, 30, 31, 33, 35, 36, 39, 40) và các phần phụ (sao chép thực đơn tuần, nhân bản gói suất mẫu, mẫu hợp đồng riêng, import Excel nhân viên, đặt nhiều ngày một lần, khoản điều chỉnh bảng kê, nhiều bếp của một NCC, chép khung từ hợp đồng cũ, khóa doanh nghiệp đang có hợp đồng, danh mục nguyên liệu và định lượng của món). Nội dung chi tiết ở `analysis/scenario-phase2.md`.
- **Đã bỏ hẳn, không làm ở giai đoạn nào** (13/11/2026): một email có tài khoản ở nhiều tổ chức và chọn tổ chức khi đăng nhập (Q-45); đổi email (Q-72).
- Tên riêng của cơ cấu món theo từng thực đơn phục vụ (CaterSoft gọi là "tên riêng dự trù"). Giai đoạn 1 chỉ dùng tên hiển thị trong danh mục cơ cấu món (Q-58).
