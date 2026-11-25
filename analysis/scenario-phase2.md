# Kịch bản nghiệp vụ giai đoạn 2 (chưa triển khai)

> Theo ADR-006 (13/11/2026), các tính năng dưới đây không thuộc giai đoạn 1. Nội dung được chuyển **nguyên văn** từ `analysis/scenario.md` ngày 13/11/2026 để không mất phần nghiệp vụ đã thống nhất; dùng làm đầu vào khi mở giai đoạn 2.
> Nhân vật, dữ liệu mẫu và thuật ngữ giống `scenario.md` (thuật ngữ cơ cấu suất theo Q-58). Một số đoạn nhắc tới bước hay mã UC của giai đoạn 1; khi mở giai đoạn 2 cần rà lại cho khớp phiên bản kịch bản lúc đó.
> Các câu hỏi Q-xx liên quan vẫn nằm ở mục 5 của `scenario.md`, có ghi "Giai đoạn 2".
> **Bổ sung 13/11/2026** (Q-61, Q-63, Q-67): các phần của bản rà soát điểm mù đã được duyệt nhưng thu hẹp ở giai đoạn 1 (nhiều bếp, khóa doanh nghiệp đang có hợp đồng, chép khung từ hợp đồng cũ). Các đoạn này không phải chép nguyên văn từ `scenario.md`.
> **Đã bỏ hẳn 13/11/2026**: một email có tài khoản ở nhiều tổ chức (Q-45) và đổi email (Q-72) không thuộc giai đoạn 2. Ở mọi giai đoạn, một email chỉ có một tài khoản trên toàn nền tảng và không đổi được (xem `scenario.md` GĐ1).
> **Bổ sung 13/11/2026 (Q-42, Q-74)**: danh mục nguyên liệu và định lượng của món chuyển khỏi giai đoạn 1 (mục GĐ2 dưới đây, chép từ `scenario.md`). Số lượng chọn dùng chung cho mọi nhóm món (Q-74), nên đặt hộ, phiếu tổng hợp, đơn bổ sung, danh sách phát suất và thống kê món phải ghi cả món phụ đã chọn; xem các ghi chú "Theo Q-74" ở GĐ9, GĐ10, GĐ11, GĐ15.
> **Bổ sung 15/11/2026**: các mục của bản rà soát điểm mù không cần cho giai đoạn 1 được ghi ở mục cuối "Các mục rà soát điểm mù chuyển giai đoạn 2". Phần giai đoạn 1 của các mục này nằm ở Q-76 đến Q-82 trong `scenario.md`.
> **Bổ sung 19/11/2026 (Q-86)**: thanh toán bằng mã VietQR và tự động ghi nhận qua webhook của dịch vụ báo biến động số dư, ở GĐ12. Không chép từ `scenario.md`.

## GĐ1. Tham gia nền tảng

**Nhiều bếp của một NCC** (bổ sung 13/11/2026; giải R-05, giai đoạn 1 xem Q-63). Bếp là danh sách thuộc NCC (mã bếp, tên, địa chỉ 2 cấp), quản lý trong hồ sơ (UC-11). Hợp đồng chọn một **bếp phục vụ** (UC-18); khung thực đơn kế thừa bếp của hợp đồng. "Số bếp" trên hồ sơ chi tiết được đếm tự động.

**Khóa doanh nghiệp đang có hợp đồng** (bổ sung 13/11/2026; giải R-03, giai đoạn 1 xem Q-61). Quản trị khóa được doanh nghiệp kể cả khi còn hợp đồng chưa kết thúc; các hợp đồng đó xử lý như khi nền tảng vô hiệu hóa NCC (GĐ13, GĐ14). Làm cùng xử lý vi phạm (UC-08).

**Tài khoản nhân viên NCC** (UC-05, Q-33). Anh Tâm là **Quản lý** đầu tiên của F. Quản lý tạo tài khoản cho nhân viên của F và gán **vai trò**:

| Quyền | Quản lý | Bếp | Giao hàng |
|---|---|---|---|
| Hồ sơ công khai, tài khoản nhân viên NCC | x | | |
| Kết nối hợp tác, bảng giá, hợp đồng, phụ lục, chấm dứt | x | | |
| Ghi nhận thanh toán, xem bảng kê, phản hồi khiếu nại đơn, yêu cầu hỗ trợ | x | | |
| Ngân hàng món, danh mục nguyên liệu, khung thực đơn, ca | x | x | |
| Thực đơn tuần: điền món, công bố, đổi món đột xuất, ngày không phục vụ, đề xuất ngày đặc biệt | x | x | |
| Phiếu tổng hợp sản xuất, chấp nhận / từ chối đơn bổ sung | x | x | |
| Phiếu giao nhận: cập nhật trạng thái giao, đánh dấu hoàn thành | x | | x |

- Một NCC có thể có nhiều Quản lý, và luôn phải còn **ít nhất 1 Quản lý**.
- Một người có thể giữ nhiều vai trò, vd vừa Bếp vừa Giao hàng.
- Nhân viên Giao hàng chủ yếu dùng **điện thoại** để mở phiếu giao nhận.

## GĐ2. Chuẩn bị dữ liệu của NCC

**Danh mục nguyên liệu và định lượng** (UC-25 mở rộng, Q-42; chuyển khỏi giai đoạn 1 ngày 13/11/2026). Giai đoạn 1 món chỉ có mã, tên, nhóm món, mô tả, ảnh và trạng thái. Giai đoạn 2 bổ sung định lượng cho từng món. Định lượng là lượng nguyên liệu cho **1 phần**, phải lớn hơn 0, kèm đơn vị tính. Định lượng là cơ sở để **tính nguyên liệu cần mua** sau khi chốt đơn (phiếu tổng hợp, UC-35, GĐ10).

| Mã | Món | Định lượng / 1 phần |
|---|---|---|
| M00001 | Thịt kho tàu | Thịt heo 150 g, trứng cút 3 quả |
| M00002 | Cá basa sốt cà | Cá basa phi lê 150 g, cà chua 50 g |
| M00003 | Gà chiên nước mắm | Đùi gà 200 g, nước mắm 10 ml |
| M00004 | Đậu hũ sốt nấm đông cô | Đậu hũ non 120 g, nấm đông cô 40 g |
| M00005 | Cơm trắng | Gạo tẻ 180 g |
| M00006 | Canh chua cá lóc | Cá lóc 50 g, dọc mùng 30 g, me 10 g |
| M00007 | Rau muống xào tỏi | Rau muống 100 g, tỏi 5 g, dầu ăn 10 ml |
| M00008 | Chuối chín | Chuối 1 quả |
| M00009 | Sữa chua | Sữa chua 1 hộp |
| M00010 | Canh rau củ chay | Rau củ 80 g, nấm rơm 20 g |

- **Danh mục nguyên liệu** (Q-42): NCC tự quản lý danh mục, gồm tên nguyên liệu và đơn vị tính (g, ml, quả, hộp…). Định lượng chọn nguyên liệu từ danh mục này. Phiếu tổng hợp tự **quy đổi đơn vị** khi cộng dồn (g → kg, ml → l).
- Khi mở giai đoạn 2, NCC phải nhập định lượng cho các món đã có trong ngân hàng món trước khi dùng phiếu tổng hợp.
- Cần chốt khi mở giai đoạn 2 (R-23 của bản rà soát điểm mù): phiếu tổng hợp tính theo định lượng hiện tại hay định lượng lúc chốt đơn; có cho đổi đơn vị tính của nguyên liệu đã dùng trong định lượng không (đề xuất: không cho đổi, muốn đổi thì tạo nguyên liệu mới).

## GĐ3. Tìm kiếm & kết nối hợp tác (hai chiều)

**NCC mời doanh nghiệp kết nối** (UC-15, Q-27). Trường hợp này dùng khi NCC là bên chủ động: gặp doanh nghiệp ở hội chợ, được giới thiệu, đi chào hàng, hoặc đã trao đổi qua điện thoại.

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

Quy tắc (Q-27):

- Chỉ khi có quan hệ hợp tác, F mới gửi được bảng giá (ngoài bảng giá đính kèm yêu cầu) và hợp đồng.
- Mỗi cặp doanh nghiệp – NCC chỉ có **1 yêu cầu đang chờ** tại một thời điểm, theo cả hai chiều. Nếu A đã gửi lời mời cho F thì F không gửi yêu cầu kết nối cho A nữa, mà chấp nhận lời mời của A.
- Chỉ NCC `VERIFIED` mới gửi được yêu cầu kết nối.
- Giai đoạn 1 **không đặt thời hạn** cho lời mời, yêu cầu kết nối hay link đăng ký. Yêu cầu chờ tới khi bên nhận phản hồi. Bên gửi được **hủy** yêu cầu đang chờ (Q-49).

## GĐ5. Lập & xác nhận hợp đồng

**Mẫu hợp đồng riêng của NCC** (Q-02). Nền tảng cung cấp **mẫu mặc định** (quản trị quản lý, UC-09), đã chia sẵn các điều khoản. NCC có thể lưu **mẫu riêng** (bản đã sửa) để dùng lại cho các khách hàng sau.

**Chép khung từ hợp đồng cũ** (bổ sung 13/11/2026; giải R-44, giai đoạn 1 xem Q-67). Khi lập hợp đồng kế tiếp của cùng cặp doanh nghiệp – NCC, F chép khung thực đơn (ca, thực đơn phục vụ, món mặc định) từ hợp đồng cũ sang hợp đồng mới, rồi chỉnh lại nếu cần. Thực đơn phục vụ chỉ được chép khi gói tương ứng có trong bảng giá áp dụng cho hợp đồng mới.

**Phụ lục hợp đồng** (UC-20, Q-20). Khi hợp đồng đang hiệu lực, mọi thay đổi nội dung hợp đồng đều đi qua **phụ lục**. Phụ lục do F lập, ghi nội dung thay đổi và **ngày hiệu lực**, rồi đi qua bước gửi PDF và A xác nhận giống như hợp đồng. Nếu A là bên cần thay đổi (vd chuyển văn phòng), A báo cho F ngoài hệ thống để F lập phụ lục.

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

## GĐ6. Tạo tài khoản nhân viên

Chị Lan tạo tài khoản nhân viên (UC-04) theo một trong hai cách:

- **Thêm từng người**.
- **Import file Excel** theo mẫu hệ thống cung cấp, gồm các cột: Mã NV*, Họ tên*, Phòng ban*, Email, SĐT (cột có * là bắt buộc).

Khi import, hệ thống kiểm tra từng dòng và báo lỗi theo dòng, ví dụ "Dòng 15: email đã tồn tại", "Dòng 22: thiếu mã NV". Chị Lan chọn *nhập các dòng hợp lệ* hoặc *sửa file rồi import lại*.

**Email không bắt buộc** (Q-34):

- Nhân viên **có email**: nhận email để tự đặt mật khẩu, rồi tự đăng nhập và đặt món.
- Nhân viên **không có email** (vd thực tập sinh, nhân viên thời vụ chưa được cấp email công ty): vẫn có **hồ sơ nhân viên** nhưng không đăng nhập được. Admin **đặt hộ** cho họ (GĐ9).
- Mã NV là duy nhất trong một doanh nghiệp. Phòng ban dùng cho danh sách phát suất và báo cáo.
- Hồ sơ có thể được **tạo nhanh** khi đặt hộ (GĐ9), với mã NV tạm cho nhân viên thử việc. Khi có mã chính thức, Admin sửa lại mã; lịch sử đặt món vẫn giữ nguyên.

## GĐ8. Lập và công bố thực đơn tuần

   **Ngày đặc biệt** (UC-30, Q-22). Với lễ hay sự kiện của A, F **đề xuất** đổi thực đơn phục vụ của riêng ngày đó sang một gói khác **đã có trong bảng giá đã xác nhận**, kể cả gói chưa gắn thực đơn phục vụ nào (vd Suất lễ Tết). Ngày đó dùng cơ cấu suất của gói mới, và F điền món vào các dòng của cơ cấu này. Ví dụ: Thứ Tư 18/11 là ngày kỷ niệm thành lập An Phát, nên dùng G00003 Suất cải thiện 43k thay cho G00001 Suất thường 33k.
   - A phải bấm **Đồng ý** trên hệ thống thì việc đổi gói mới có hiệu lực, vì giá thay đổi. Nếu A từ chối hoặc chưa trả lời, ngày đó giữ gói theo khung.
   - Việc đề xuất và đồng ý phải xong **trước giờ mở đặt món** của ngày đó.

   **Ngày không phục vụ** (UC-30, Q-25): F đánh dấu một ngày trên thực đơn tuần là *Không phục vụ*, kèm lý do (lễ, A nghỉ, chuyển văn phòng…). Ca ngày đó không mở đặt món. Thao tác này chỉ làm được **trước giờ mở đặt món** của ngày đó, và hệ thống thông báo cho A và nhân viên.

4. **Đổi món đột xuất** sau giờ mở đặt món (vd hết nguyên liệu) (UC-30, Q-12):
   - Chỉ được đổi **sang món khác trên cùng dòng**. Cơ cấu giữ nguyên, nên giá cũng không đổi.
   - Hệ thống ghi **lịch sử thay đổi** (món cũ, món mới, lý do, người đổi, thời điểm).
   - Nếu ca **còn mở**: nhân viên đã chọn món cũ nhận thông báo. Lựa chọn của họ tự chuyển sang món mới, và họ được chọn lại trước giờ đóng ca.
   - Nếu ca **đã chốt**: F vẫn đổi được trước khi giao. Phiếu tổng hợp sản xuất được tính lại, và A nhận thông báo.
5. **Chép thực đơn tuần sang khách hàng khác** (Q-38). F phục vụ nhiều doanh nghiệp và thường dùng chung thực đơn. Sau khi điền xong tuần 44 cho A, F chọn **Chép món sang** hợp đồng với B, tuần 44:
   - Hệ thống chỉ chép món vào các dòng **khớp nhau**: cùng ngày, cùng loại bữa và cùng cặp (mã gói, cơ cấu món) (Q-58). Gói của mọi khách hàng đều chép từ cùng gói mẫu (GĐ2) nên dùng chung các cơ cấu món, vì vậy các dòng thường khớp nhau.
   - Dòng không khớp (gói của B đã được chỉnh cơ cấu riêng, dùng cơ cấu món khác) thì **để trống**, và hệ thống báo danh sách các dòng cần F tự điền.
   - Ngày không phục vụ và ngày đặc biệt của A **không chép** sang B.
   - Thực đơn tuần của B phải **chưa công bố**. Sau khi chép, F rà lại rồi công bố như bình thường.

## GĐ9. Nhân viên đặt món

- Nhân viên được đặt nhiều ngày trong tuần một lần (Q-49), miễn là ca của ngày đó đang mở.

**Đặt hộ** (UC-33, Q-34). Dự án Delta có 8 thực tập sinh và nhân viên thời vụ chưa được cấp email công ty. Chiều Chủ Nhật, trưởng nhóm dự án gửi danh sách món cho chị Lan, và chị **đặt hộ** trước 09:00 Thứ Hai theo một trong hai cách:

- **Trên màn hình**: lọc theo phòng ban, rồi chọn gói / phần / món cho từng người.
- **Import Excel** theo mẫu, gồm các cột: Mã NV*, Ngày phục vụ*, Loại bữa*, NCC*, Gói*, Phần*, Món chính (khi nhóm Món chính có lựa chọn; chọn nhiều món thì cách nhau bằng dấu chấm phẩy). Hệ thống báo lỗi theo dòng, vd "Dòng 8: AP0789 đã có suất bữa Trưa 26/10", "Dòng 12: chưa chọn món chính". *(Theo Q-74: thay cột Món chính bằng một cột cho mỗi nhóm món có lựa chọn, kể cả nhóm Món phụ; mỗi cột bắt buộc khi nhóm đó có lựa chọn.)*

Các tình huống đặt hộ thường gặp:

| Tình huống | Cách xử lý |
|---|---|
| Thực tập sinh, nhân viên thời vụ chưa có email | Đặt hộ theo danh sách trưởng nhóm gửi, như ví dụ trên |
| Nhân viên **mới vào, đang thử việc**, chưa có hồ sơ | Admin bấm **Tạo nhanh hồ sơ** ngay trên màn hình đặt hộ (họ tên, phòng ban, mã NV; chưa có mã chính thức thì dùng mã tạm), rồi đặt luôn. HR bổ sung thông tin sau |
| Nhân viên **bận** (họp, công tác ngắn, quên đặt) | Admin hoặc **trưởng bộ phận** của người đó đặt hộ trước giờ đóng ca |

Quy tắc đặt hộ:

- Lượt đặt hộ **gắn với đúng nhân viên** đó và áp dụng mọi quy tắc như khi nhân viên tự đặt.
- Vai trò **Trưởng bộ phận** phía doanh nghiệp (Q-50): Admin gán cho một nhân viên, vd trưởng nhóm dự án Delta. Trưởng bộ phận chỉ **đặt hộ** và **xem danh sách phát suất** cho nhân viên thuộc **phòng ban mình phụ trách**, ngoài ra không có quyền Admin nào khác.
- Nhân viên có tài khoản nhận **thông báo** khi được đặt hộ.
- Hệ thống ghi lại **người đặt** (vd "Đặt hộ bởi Nguyễn Thị Lan"), để phân biệt với lượt nhân viên tự đặt.
- Nhân viên có tài khoản thì thấy lượt đặt hộ của mình và sửa được trước giờ đóng ca.
- Admin (hoặc trưởng bộ phận, trong phòng ban mình) đặt hộ được cho mọi nhân viên, kể cả người có tài khoản, nhưng chỉ **trước giờ đóng ca**. Sau giờ đóng ca thì dùng đơn bổ sung.

## GĐ10. Chốt đơn & chuẩn bị

**Phiếu tổng hợp sản xuất và dự trù nguyên liệu** (UC-35). F xem số phần của từng món. Hệ thống nhân số phần với định lượng để ra lượng nguyên liệu cần chuẩn bị:

| Món | Số phần | Nguyên liệu cần |
|---|---|---|
| Thịt kho tàu | 31 | Thịt heo 4,65 kg; trứng cút 93 quả |
| Cá basa sốt cà | 20 | Cá basa 3 kg; cà chua 1 kg |
| Đậu hũ sốt nấm | 9 | Đậu hũ non 1,08 kg; nấm đông cô 0,36 kg |
| Cơm trắng | 60 | Gạo tẻ 10,8 kg |
| Canh chua cá lóc | 51 | Cá lóc 2,55 kg; dọc mùng 1,53 kg; me 0,51 kg |
| Rau muống xào tỏi | 9 | Rau muống 0,9 kg; tỏi 0,045 kg; dầu ăn 0,09 l |
| Chuối chín | 60 | 60 quả |
| Sữa chua | 12 | 12 hộp |

*Theo Q-74:* số phần của món thuộc nhóm có lựa chọn (kể cả món phụ, vd tráng miệng chọn 1 trong 2) lấy từ lựa chọn của nhân viên; chỉ món thuộc nhóm đi kèm mới có số phần bằng số suất của phần. Đơn bổ sung cũng ghi món đã chọn ở mọi nhóm có lựa chọn.

**Đơn bổ sung suất ăn** (UC-36, Q-13). Khi đã chốt đơn mà doanh nghiệp cần thêm suất (khách, nhân viên quên đặt), **Admin DN** lập **đơn bổ sung**. Đơn bổ sung là một đơn hàng giống đơn thường, chỉ khác **loại đơn** là `SUPPLEMENTARY`.

Ví dụ: 10:00 Thứ Hai 26/10, chị Lan lập đơn bổ sung cho ca Trưa 26/10 của hợp đồng A–F:

| Gói | Phần / món chính | Số suất | Ghi chú |
|---|---|---|---|
| Suất thường | Mặn – Thịt kho tàu | 5 | Khách đối tác |

Quy tắc (Q-49):

- Chỉ lập được **sau khi ca đã chốt**. Trước giờ chốt, nhân viên tự đặt như bình thường.
- Hạn chót là **60 phút trước giờ giao dự kiến** của ca. Ví dụ giao 11:15 thì hạn chót là 10:15.
- Món chọn từ thực đơn đã công bố của ngày đó, đúng cơ cấu. Số lượng nhập **gộp theo gói / phần / món**, không gắn với từng nhân viên.
- Bếp có thể không kịp chuẩn bị, nên **F phải bấm Chấp nhận** đơn bổ sung. Nếu F **từ chối** (kèm lý do) hoặc không trả lời trước hạn chót, đơn bị hủy và A nhận thông báo.
- Đơn được F chấp nhận thì xử lý như đơn thường:
  - đơn giá lấy theo bảng giá của ngày phục vụ;
  - phiếu tổng hợp sản xuất được cộng thêm;
  - đơn có **phiếu giao nhận riêng** (thường giao cùng chuyến với đơn chính);
  - A xác nhận số thực nhận; đơn được gom vào bảng kê cùng kỳ.
- Một ca có thể có nhiều đơn bổ sung. Mỗi đơn bổ sung được cấp mã khi lập, lấy số thứ tự kế tiếp trong ngày của hợp đồng (Q-92).

**Hủy phục vụ đột xuất** (UC-31, Q-37). Dùng khi có sự cố sau giờ mở đặt món: bão, mất điện hoặc cúp nước ở tòa nhà, doanh nghiệp cho nhân viên nghỉ hoặc làm việc tại nhà đột xuất, bếp gặp sự cố. Trước giờ mở đặt món thì dùng "ngày không phục vụ" (GĐ8).

1. Một bên (Admin DN, hoặc Quản lý NCC) **đề xuất hủy** ca của ngày D, kèm lý do.
2. Bên kia **xác nhận** hoặc **từ chối**. Nếu bên kia chưa phản hồi thì ca vẫn chạy bình thường; trường hợp khẩn cấp thì dùng yêu cầu hỗ trợ (GĐ13).
3. Khi được xác nhận, xử lý tùy thời điểm:

| Thời điểm | Xử lý |
|---|---|
| **Ca còn mở** (chưa chốt) | Hủy toàn bộ lượt đặt của ca. Nhân viên nhận thông báo. Không phát sinh đơn |
| **Đã chốt, chưa Xuất giao** (đơn `CLOSED`) | Đơn (gồm cả đơn bổ sung đã được F chấp nhận) chuyển sang `CANCELLED`. Hai bên ghi **số suất vẫn tính tiền** đã thỏa thuận, vì F có thể đã mua nguyên liệu hoặc đã nấu. Số này đi vào bảng kê như một đơn bình thường. Đơn bổ sung còn chờ F chấp nhận (`PENDING_ACCEPTANCE`) thì chuyển `REJECTED`, lý do "ca bị hủy" (Q-56) |
| **Đã Xuất giao** (`DELIVERING` trở đi) | Không hủy được nữa. Suất ăn đã trên đường giao, nên hai bên xử lý qua **số suất thực nhận** khi nhận hàng (GĐ11) hoặc **khiếu nại đơn** |

Ví dụ: 09:30 Thứ Năm 05/11, tòa nhà mất điện cả ngày, An Phát cho nhân viên làm việc tại nhà. Ca Trưa đã chốt lúc 09:00 với 60 suất. Chị Lan đề xuất hủy; anh Tâm xác nhận và ghi "tính tiền 30 suất thường" (50%, vì bếp đã sơ chế xong). Đơn 05/11 chuyển `CANCELLED` với giá trị 30 × 33.000 = **990.000đ**.

## GĐ11. Giao nhận

Đơn bổ sung khi giao nhận: "Cùng chuyến, tài xế giao 5 suất của đơn bổ sung, kèm phiếu giao nhận riêng. Chị Lan xác nhận đủ 5 suất."

**Phát suất tại nhà ăn** (UC-40, Q-34).

1. Sau khi chốt đơn, Admin doanh nghiệp xem **danh sách phát suất** của ca. Danh sách xem được trên màn hình, in được, xuất được Excel, nhóm theo phòng ban:

   | Phòng ban | Mã NV | Họ tên | NCC | Gói | Phần | Món chính đã chọn | Đặt bởi | Đã nhận |
   |---|---|---|---|---|---|---|---|---|
   | Dự án Delta | AP0789 | Trần Văn Bình | Phúc Lộc | Suất thường | Mặn | Thịt kho tàu | Nguyễn Thị Lan (đặt hộ) | Chưa |
   | Phòng Kỹ thuật | AP0123 | Lê Minh | Phúc Lộc | Suất thường | Mặn | Cá basa sốt cà | Tự đặt | Chưa |
   | Phòng Kế toán | AP0456 | Phạm Hoa | Phúc Lộc | Suất thường | Chay | Đậu hũ sốt nấm | Tự đặt | Chưa |

   Cuối danh sách có dòng **suất bổ sung** (vd "Suất thường – Mặn – Thịt kho tàu: 5 suất"). Các suất này không gắn với người cụ thể. *(Theo Q-74: cột "Món chính đã chọn" ghi mọi món đã chọn, kể cả món phụ thuộc nhóm có lựa chọn.)*
2. **NCC dán nhãn**: F xem danh sách phát suất của đơn mình (họ tên, phòng ban, gói, phần, món), rồi in nhãn tên dán lên từng suất khi đóng gói (Q-34). NCC **không xem** được cột "Đã nhận".
3. **Mã QR nhận suất** (Q-34). Mỗi lượt đặt món có **một mã QR riêng**, sinh từ thông tin đặt món của nhân viên đó (nhân viên, ngày, ca, gói, phần, món).
   - Chỉ nhân viên **có tài khoản** mới có mã QR. Họ mở mục *Suất của tôi hôm nay* trên điện thoại để hiện mã.
   - Nhân viên **không có tài khoản** (thực tập sinh, nhân viên thời vụ được đặt hộ, nhân viên thử việc) xác nhận bằng cách tra cứu và tick tại quầy (bước 5).
4. **Quầy phát quét mã**. Nhân viên nhà ăn dùng máy tính bảng, điện thoại hoặc máy quét mã vạch, đăng nhập bằng tài khoản có quyền phát suất. Khi quét, hệ thống **tự động đánh dấu đã nhận** và màn hình quầy hiện một trong ba kết quả:
   - **Xanh**: "Lê Minh – AP0123 · Phòng Kỹ thuật · Suất thường · Mặn · Cá basa sốt cà". Nhân viên nhà ăn đưa đúng suất có nhãn tên anh Minh. Lượt đặt chuyển sang `PICKED_UP` kèm thời điểm nhận.
   - **Đỏ**: mã không hợp lệ. Có thể là mã của ngày hoặc ca khác, lượt đặt đã hủy, mã của doanh nghiệp khác, hoặc mã giả.
   - **Vàng**: "Suất này đã được nhận lúc 11:32". Dùng để phát hiện một mã bị dùng hai lần.
5. **Tra cứu và tick tại quầy** (Q-34). Áp dụng cho nhân viên không có tài khoản, hoặc nhân viên có tài khoản nhưng quên điện thoại.
   - Nhân viên báo **mã NV hoặc họ tên**. Nhà ăn tìm trên danh sách phát suất của ca; màn hình hiện họ tên, mã NV, phòng ban, gói, phần, món.
   - Nhà ăn bấm **Đã nhận**. Lượt đặt chuyển sang `PICKED_UP`.
   - Người đó **không có tên** trong danh sách của ca thì không có suất để nhận.
   - Hệ thống ghi lại **cách xác nhận** (quét QR / tick) và **người tick**. Nhân viên **có tài khoản** mà được tick thì nhà ăn phải chọn lý do (vd "Quên điện thoại").

   Ví dụ: 11:35 anh Tú (thử việc, mã tạm `TV-001`, Dự án Delta) tới quầy. Nhân viên nhà ăn gõ "TV-001", thấy "Nguyễn Văn Tú · Dự án Delta · Suất thường · Mặn · Thịt kho tàu", rồi bấm Đã nhận.
6. Cuối ngày phục vụ, các lượt chưa nhận chuyển sang `NOT_PICKED_UP`. Admin xem được thống kê: số đã nhận, số chưa nhận, ai đặt mà không ăn.

Quy tắc chống nhận nhầm hoặc nhận hộ (Q-51):

- Mã QR chứa một **mã định danh ngẫu nhiên có ký số**, không chứa dữ liệu thô. Không đoán được và không tự tạo được mã giả.
- Mã chỉ hợp lệ cho **đúng ngày và ca** của lượt đặt, trong **khung giờ phát** (từ giờ giao dự kiến tới hết ngày phục vụ), và chỉ quét được **một lần**.
- Người không đặt suất thì không có mã và không có tên trong danh sách, nên không lấy được suất của người khác.
- Đổi hoặc hủy lượt đặt trước giờ đóng ca thì mã cũ hết hiệu lực và hệ thống sinh mã mới.
- Việc quét hay tick **chỉ phục vụ quản lý nội bộ**, không ảnh hưởng tiền phải trả cho NCC; tiền vẫn tính theo số suất chấp nhận trên phiếu giao nhận.

**Khiếu nại đơn** (UC-39, Q-28). Ví dụ: ngày 28/10 F đánh dấu Hoàn thành vì chị Lan quên xác nhận nhận hàng. Chiều hôm đó chị Lan phát hiện thiếu 2 suất tăng cường nên mở **khiếu nại** cho đơn:

1. Chị Lan ghi nội dung, đính kèm ảnh (nếu có), và nhập **số suất đề nghị chấp nhận**: Suất tăng cường 9 thay vì 11. Đơn chuyển sang `DISPUTED`.
2. F xem khiếu nại rồi chọn một trong hai:
   - **Đồng ý**: đơn trở lại `COMPLETED` với số mới.
   - **Đề xuất số khác** kèm giải thích, rồi chờ A đồng ý.
3. Khi hai bên thống nhất, đơn trở lại `COMPLETED` với số đã thống nhất, và hệ thống ghi lịch sử khiếu nại.
4. Nếu không thống nhất được, A gửi **yêu cầu hỗ trợ** lên nền tảng, gắn với đơn này (GĐ13). Quản trị hỗ trợ trao đổi, nhưng **số suất cuối cùng vẫn do hai bên thống nhất**; nền tảng không phân xử tiền.

Quy tắc:

- Đơn `DISPUTED` **không vào bảng kê**. Khi giải quyết xong, đơn được đưa vào bảng kê kỳ sau và ghi chú "đơn chuyển kỳ" (GĐ12).
- Khiếu nại **không có thời hạn giải quyết** và hệ thống không nhắc (Q-48). Giai đoạn 1 chấp nhận rủi ro một đơn khiếu nại treo lâu, khiến tiền của đơn đó chưa vào bảng kê.
- A được khiếu nại trong **24 giờ** kể từ khi đơn `COMPLETED`, dù đơn hoàn thành do A xác nhận hay do F đánh dấu (mở rộng Q-14) (Q-30).

## GĐ12. Đối soát & thanh toán theo kỳ

**Khoản điều chỉnh** (Q-36). Bảng kê đã tạo thì **không bị sửa**. Nếu sau đó phát sinh chênh lệch, hệ thống ghi một **khoản điều chỉnh**, có giá trị âm hoặc dương, kèm lý do và đơn liên quan. Khoản này được cộng vào **bảng kê kỳ sau**. Các trường hợp:

- Chu kỳ **Ngày**: A đã trả tiền khi nhận hàng, sau đó trong 24 giờ khiếu nại và hai bên thống nhất giảm số suất. Khoản âm được trừ vào bảng kê của đơn kế tiếp.
- Hai bên phát hiện sai sót sau khi bảng kê đã tạo, và thống nhất qua yêu cầu hỗ trợ.
- Hợp đồng đã kết thúc, không còn kỳ sau: hệ thống tạo **bảng kê điều chỉnh** riêng.

Ví dụ: hợp đồng B–F dùng chu kỳ Ngày. Ngày 03/11, B trả 4.950.000đ cho 150 suất. Chiều hôm đó B khiếu nại thiếu 2 suất, và F đồng ý. Bảng kê ngày 04/11 của B có thêm dòng "Điều chỉnh đơn 03/11: −2 × 33.000 = **−66.000đ**".

Bảng kê tháng 10/2026 khi có đơn bổ sung và khiếu nại:

| Ngày phục vụ | Suất thường (33k) | Suất tăng cường (38k) | Suất cải thiện (43k) | Giá trị |
|---|---|---|---|---|
| T2 26/10 | 52 ¹ | 12 | | 2.172.000 |
| T3 27/10 | 50 | 10 | | 2.030.000 |
| T4 28/10 | 52 | 9 ² | | 2.058.000 |
| T5 29/10 | 49 | 13 | | 2.111.000 |
| T6 30/10 | | | 64 | 2.752.000 |
| **Cộng** | **203** | **44** | **64** | **11.123.000đ** |

¹ Gồm 47 suất của đơn thường và 5 suất của đơn bổ sung.
² Sau khiếu nại ngày 28/10 (GĐ11): giảm từ 11 xuống 9 suất, F đã đồng ý.

**Thanh toán bằng mã VietQR và tự động ghi nhận** (Q-86, bổ sung 19/11/2026). Giai đoạn 1 đã có phương thức thanh toán do NCC khai và phiếu thanh toán (Q-87, BR-22.12 đến BR-22.14): Admin doanh nghiệp mở bảng kê, chọn phương thức, bấm "Thanh toán", hệ thống tạo phiếu ở `PENDING` (số tiền yêu cầu bằng số còn phải thu, mã phiếu); NCC xác nhận thủ công thì phiếu chuyển `RECORDED`. Giai đoạn 2 bổ sung cho phiếu Chuyển khoản:

- **Mã VietQR**: đã có từ giai đoạn 1 (Q-93): hộp thoại thanh toán Chuyển khoản hiện mã VietQR gồm tài khoản của phương thức, số tiền yêu cầu và nội dung chuyển khoản `<mã phiếu> <số hợp đồng không dấu>` (vd PM-2026-00008 HD20260015). Giai đoạn 2 bỏ nút mô phỏng của chế độ demo, thay bằng webhook. Số tiền lấy từ bảng kê nên doanh nghiệp không chuyển thừa; doanh nghiệp không cần đính kèm chứng từ. Tiền chuyển thẳng vào tài khoản ngân hàng của NCC, không qua ví hay cổng thanh toán trung gian; đây không phải "thanh toán trực tuyến qua cổng thanh toán" ở danh sách ngoài phạm vi.
- **Kết nối**: NCC kết nối từng tài khoản ngân hàng (phương thức Chuyển khoản) với một dịch vụ báo biến động số dư (vd SePay, Casso, PayOS) và khai khóa kết nối trên nền tảng. Mỗi tài khoản có kết nối riêng, khóa bí mật được mã hóa khi lưu.
- **Tự động xác nhận**: khi có tiền vào, dịch vụ gửi webhook. Hệ thống kiểm tra chữ ký, lưu giao dịch, tìm phiếu theo mã phiếu trong phạm vi NCC sở hữu tài khoản (mã phiếu chỉ duy nhất trong một NCC; bỏ ký tự không phải chữ hoặc số trước khi so, vì ngân hàng có thể bỏ dấu gạch) rồi chuyển phiếu sang `RECORDED` với số tiền thực nhận, mã giao dịch ngân hàng và nguồn "Tự động". Bảng kê chuyển `PAID` hoặc `PARTIALLY_PAID` theo BR-22.7, hai bên nhận thông báo. Phiếu vẫn giữ `PENDING` cho tới khi webhook tới hoặc NCC xác nhận thủ công như giai đoạn 1 (nguồn "Thủ công").
- **Chỉ ghi nhận số tiền thực nhận**: NCC tự đối soát (phục vụ kế toán) và xử lý chênh lệch trực tiếp với doanh nghiệp, ngoài hệ thống. Số tiền thực nhận nhỏ hơn số còn phải thu thì bảng kê chuyển `PARTIALLY_PAID` và doanh nghiệp tạo phiếu mới cho số còn lại. Số tiền bằng hoặc lớn hơn thì bảng kê chuyển `PAID`; lần thu ghi đúng số tiền thực nhận, kể cả phần vượt. Quy tắc này chỉ áp dụng cho xác nhận tự động; xác nhận thủ công vẫn không được vượt số còn phải thu (BR-22.7).
- **Hướng thanh toán** giữ như giai đoạn 1: mỗi giao dịch ngân hàng ghi vào đúng phiếu của một bảng kê; không phân bổ một giao dịch cho nhiều bảng kê, không cấn trừ phần dư vào bảng kê sau.
- **Không ghi trùng**: mỗi giao dịch ngân hàng chỉ ghi nhận cho tối đa một phiếu, nên webhook gửi lặp lại, hoặc tới sau khi NCC đã xác nhận thủ công cùng mã giao dịch, không ghi nhận thêm (NFR-06).
- **Giao dịch chưa khớp** (nội dung không có mã phiếu, mã không tồn tại) được giữ ở danh sách "Giao dịch chưa khớp" để NCC xem và gán vào một bảng kê; khi gán, hệ thống ghi nhận vào phiếu `PENDING` của bảng kê nếu có, không có thì tạo lần thu mới ở `RECORDED`.

Cần chốt khi mở giai đoạn 2:

- Lần thu tự động có được hủy (`VOIDED`) như lần thu thủ công (BR-22.11) không.
- Thay đổi mô hình dự kiến: `Payment` thêm nguồn (`WEBHOOK`, `MANUAL`) và mã giao dịch ngân hàng duy nhất (`code`, `requestedAmount`, trạng thái `PENDING` và `PaymentMethod` đã có từ giai đoạn 1, Q-87). Lớp mới `PaymentIntegration` (kết nối dịch vụ báo số dư, mỗi `PaymentMethod` chuyển khoản tối đa một) và `BankTransaction` (giao dịch thô từ webhook, thuộc `PaymentIntegration`, nối tối đa một `Payment`).

## GĐ13. Hỗ trợ & xử lý vi phạm

Các vấn đề thông thường như F công bố thực đơn trễ hay giao trễ: A **liên hệ trực tiếp** với F. Nếu không giải quyết được, A dùng **yêu cầu hỗ trợ**.

**Yêu cầu hỗ trợ** (UC-07, Q-29). Admin doanh nghiệp hoặc NCC gửi yêu cầu lên nền tảng:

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

**Xử lý vi phạm** (UC-08, Q-15). Quản trị **quyết định thủ công** dựa trên các yêu cầu hỗ trợ liên quan tới NCC. Có 3 mức, mỗi lần đều ghi lý do, liên kết tới các yêu cầu hỗ trợ làm căn cứ, và gửi email cho NCC:

| Mức | Hậu quả |
|---|---|
| **Cảnh báo** (`WARNED`) | Ghi nhận vào lịch sử, NCC vẫn hoạt động bình thường |
| **Tạm khóa** (`SUSPENDED`) | Ẩn khỏi tìm kiếm; không nhận lời mời, không gửi yêu cầu kết nối, không lập hợp đồng mới. **Hợp đồng đang hiệu lực vẫn vận hành**, và các đơn đã chốt vẫn phải giao |
| **Vô hiệu hóa** (`DISABLED`) | Các hợp đồng đang hiệu lực **chấm dứt ngay** (GĐ14). Hệ thống thông báo cho các doanh nghiệp liên quan; đơn đã chốt vẫn giao nhận và thanh toán |

- Quản trị được **gỡ** cảnh báo hoặc tạm khóa, đưa NCC về `VERIFIED`, kèm lý do.
- Toàn bộ lịch sử xử lý được lưu và xem lại được.
- Hệ thống nhắc NCC khi giấy chứng nhận ATTP đính kèm còn 30 ngày là hết hạn. Việc này chỉ để giữ nhãn uy tín, không phải vi phạm.

## GĐ14. Hết hạn, gia hạn, chấm dứt hợp đồng

**Gia hạn thủ công.** Muốn tiếp tục hợp tác, F lập **phụ lục gia hạn** (GĐ5) với ngày kết thúc mới, và A xác nhận. Hệ thống **không tự động gia hạn**.

- Nếu **nền tảng vô hiệu hóa NCC** (GĐ13), các hợp đồng của NCC đó chấm dứt ngay, không cần báo trước.

## GĐ15. Báo cáo & thống kê

Mọi báo cáo **xem được trên màn hình** (bảng và biểu đồ), lọc được theo khoảng thời gian (ngày / tuần / tháng / quý / năm) và **xuất được Excel**.

**Báo cáo của NCC** (UC-23, quyền Quản lý):

| Báo cáo | Nội dung | Lọc theo |
|---|---|---|
| Doanh thu | Tổng doanh thu, số suất, số đơn | Khách hàng, gói |
| Công nợ | Theo từng khách hàng: phải thu, đã thu, còn nợ, quá hạn, đang tranh chấp | Khách hàng, trạng thái bảng kê |
| Thống kê món | Số lần mỗi món được chọn ở các nhóm có lựa chọn (kể cả món phụ, Q-74), tỷ lệ mặn/chay, món ít được chọn | Khách hàng, gói |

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

## Các mục rà soát điểm mù chuyển giai đoạn 2

Bổ sung 15/11/2026 từ `analysis/review/2026-11-12-blind-spot-review.md`. Mỗi mục ghi đề xuất của bản rà soát để dùng khi mở giai đoạn 2; khi đó cần rà lại cho khớp kịch bản lúc đó.

| Mã | Giai đoạn kịch bản | Nội dung chuyển sang giai đoạn 2 | Giai đoạn 1 xử lý thế nào |
|---|---|---|---|
| R-14 | GĐ1 | NCC sửa thông tin pháp lý (tên pháp lý, mã số thuế) sau khi đã xác minh bằng "Gửi xác minh lại" kèm giấy tờ mới; trong lúc chờ, NCC giữ `VERIFIED` và dữ liệu cũ; quản trị duyệt thì cập nhật và ghi lịch sử. Hợp đồng không tự đổi, NCC lập phụ lục (UC-20) | Giữ G-07: tên pháp lý và mã số thuế đã xác minh không sửa được trên hệ thống; khi cần, hai bên lập hợp đồng mới |
| R-17 | GĐ13 | Tác vụ hằng ngày nhắc NCC trước 30 ngày khi giấy chứng nhận an toàn thực phẩm sắp hết hạn, nhắc một lần cho mỗi giấy, chạy bù được; tải giấy mới thì đặt lại mốc nhắc | Chỉ có nhãn tính lúc hiển thị (Q-76) |
| R-32 | GĐ3 | Giới hạn mời lại: cho mời lại sau 7 ngày (đề xuất) kể từ lần bị từ chối; gửi rồi hủy thì tối đa 3 lần mỗi ngày cho mỗi cặp (đề xuất) | Không giới hạn số lần mời lại |
| R-51 | GĐ5 | Cả hai bên tải thêm bản scan (nhiều file) vào hợp đồng ở mọi trạng thái từ `CONFIRMED`; file đã tải không sửa, không xóa, ghi người và thời điểm tải | Bản scan chỉ đính kèm được khi doanh nghiệp xác nhận (BR-19.2) |
| R-52 | GĐ6 | Danh mục phòng ban của doanh nghiệp (mã, tên, trạng thái); import chỉ nhận tên phòng ban đã có; Trưởng bộ phận gắn với phòng ban; phòng ban còn nhân viên thì chỉ ngừng dùng | Phòng ban là trường chữ, bỏ khoảng trắng thừa, chỉ để hiển thị và lọc |
| R-53 | GĐ1 | Thao tác khẩn cấp của quản trị nền tảng: gán lại Admin cho một tài khoản của doanh nghiệp sau khi xác minh danh tính ngoài hệ thống | Khóa bản ghi doanh nghiệp khi đổi quyền Admin để không mất hết Admin (NFR-14) |
| R-56 | GĐ7, GĐ8 | NCC lùi giờ đóng của một ngày và ca đang mở (không muộn hơn giờ giao trừ 60 phút, đề xuất), không cho đóng sớm hơn giờ đã công bố; đổi giờ thì thông báo cho doanh nghiệp và nhân viên. Làm cùng điều chỉnh lịch phục vụ (UC-30) | Giờ của các tuần đã khởi tạo chỉ đổi qua "Cập nhật cấu hình mới nhất" cho các ngày chưa mở (BR-26.8) |
| R-57 | GĐ7 | "Ngừng ca từ ngày X": các ngày từ X chưa mở đặt món bị gỡ ca khỏi thực đơn tuần, có thông báo; đơn và thực đơn cũ giữ nguyên. Làm cùng phụ lục thu hẹp phạm vi (UC-20) | Ca chưa có trong thực đơn tuần nào thì xóa được, ca đã dùng thì không xóa (Q-80) |
| R-59 | GĐ7, GĐ11 | Nhiều đợt giao trong một ca (vd Xưởng 2 ăn trưa hai đợt 11:00 và 12:00) | Giữ G-13: mỗi hợp đồng tối đa một ca cho mỗi loại bữa; giờ giao dự kiến là đợt sớm nhất, các đợt giao do hai bên thỏa thuận ngoài hệ thống (ghi trong ghi chú giao hàng) |
| R-60 | GĐ7, GĐ9 | Giới hạn gói theo đối tượng: thực đơn phục vụ có tùy chọn "Áp dụng cho phòng ban", Admin doanh nghiệp chỉnh cho hợp đồng của mình | Nhân viên chọn gói tự do; Admin theo dõi qua báo cáo (UC-24, giai đoạn 2) |
| R-75 | GĐ11 | Thao tác "Giao thất bại" từ `DELIVERING`: đơn sang `DELIVERED` với số giao bằng 0 kèm lý do, rồi đi tiếp như thường. Làm cùng hủy phục vụ đột xuất (UC-31) | Hằng ngày nhắc các đơn còn treo sau ngày phục vụ (Q-81) |
| R-77 | GĐ11 | "Hoàn tác Đã giao" trong 15 phút (đề xuất) nếu doanh nghiệp chưa xác nhận; mọi hoàn tác ghi nhật ký. Liên quan khiếu nại giao trễ (UC-39) | Không hoàn tác; giờ giao thực tế là lúc bấm Đã giao |
| R-94 | GĐ7 | Quản trị sửa giờ mẫu của từng loại bữa trong danh mục loại bữa (UC-09) | Giờ mẫu nằm trong dữ liệu khởi tạo (Q-80) |
| R-95 | GĐ5 | Mẫu hợp đồng có số phiên bản; sửa mẫu tạo phiên bản mới, không ảnh hưởng mẫu riêng của NCC và hợp đồng đã tạo. Làm cùng mẫu hợp đồng riêng của NCC | Chỉ có mẫu mặc định; Phần B là văn bản tĩnh chép vào hợp đồng (Q-78) |
