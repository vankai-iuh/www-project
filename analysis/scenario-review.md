# Rà soát kịch bản trước khi đặc tả UC

> Rà soát `analysis/scenario.md` ngày 25/10/2026, sau khi đã chốt Q-01 → Q-32.
> **Lưu ý:** File này dùng **mã UC cũ** (trước khi đánh số lại). Xem bảng đối chiếu ở cuối `analysis/use-cases.md`.
> Mỗi mục có mã `Q-xx` để chốt dần. Chốt mục nào thì cập nhật vào `scenario.md` (và mục 5 của file đó), rồi ghi "(đã chốt)" ở đây.

## Tổng quan

| Nhóm | Số mục | Mức ảnh hưởng |
|---|---|---|
| A. Tính năng / quy trình còn thiếu | 7 (Q-33 → Q-39) | **Cao**: thêm UC, thêm vai trò, đổi cấu trúc dữ liệu |
| B. Quy tắc chưa rõ, đã có đề xuất | 9 (Q-40 → Q-48) | Trung bình: chỉ cần xác nhận |
| C. Giả định nhỏ còn nhãn [ĐX] | 1 (Q-49, gồm 5 ý) | Thấp |
| D. Rủi ro kỹ thuật | Ghi thẳng vào `nfr.md` (NFR-06 → NFR-12) | Không cần quyết định nghiệp vụ |

---

## A. Tính năng / quy trình còn thiếu

### Q-33 (đã chốt). Mỗi tổ chức chỉ có 1 tài khoản quản trị, và NCC chưa có nhân viên

> **Đã chốt 25/10:** nhiều Admin DN (Admin cũng đặt món); NCC có 3 vai trò Quản lý / Bếp / Giao hàng → UC-30. Đã cập nhật `scenario.md` (GĐ1).

**Hiện trạng.** Doanh nghiệp chỉ có chị Lan là Admin. NCC chỉ có anh Tâm. GĐ11 viết "tài xế giao kèm phiếu giao nhận **trên hệ thống**", nhưng tài xế không có tài khoản.

**Rủi ro.**
- Chị Lan nghỉ việc thì doanh nghiệp mất quyền vào hệ thống.
- Anh Tâm phải tự làm mọi việc: thực đơn, bếp, giao hàng, thu tiền.
- Chị Lan cũng ăn trưa, nhưng hiện Admin không có vai trò nhân viên để đặt món.

**Đề xuất.**
- Doanh nghiệp có **nhiều tài khoản Admin**, và chuyển được quyền Admin chính.
- NCC có **tài khoản nhân viên** với các vai trò: *Quản lý* (toàn quyền), *Bếp* (thực đơn, phiếu tổng hợp), *Giao hàng* (phiếu giao nhận, đánh dấu đã giao).
- Admin doanh nghiệp **cũng là nhân viên**: đặt món được như mọi nhân viên khác.

→ Thêm vai trò trong `actors.md`. Có thể cần thêm 1 UC "Quản lý tài khoản nhân viên NCC".

### Q-34 (đã chốt). Công nhân không dùng điện thoại, và việc phát suất tại nhà ăn

> **Đã chốt 25/10:** đặt hộ theo từng người (UC-31), tạo nhanh hồ sơ cho nhân viên thử việc; email nhân viên không bắt buộc; danh sách phát suất, NCC xem để dán nhãn; **mỗi lượt đặt có mã QR, quầy phát quét mã thì tự đánh dấu đã nhận**; người không có tài khoản thì tra cứu và tick tại quầy (UC-32); không ảnh hưởng tiền. Phát sinh Q-50 (trưởng bộ phận), Q-51 (chống nhận hộ). Đã cập nhật `scenario.md` (GĐ6, GĐ9, GĐ11).

**Hiện trạng.** Kịch bản giả định mọi nhân viên tự đặt món qua tài khoản. Không có bước nào mô tả việc 250 suất về tới nơi thì chia cho ai.

**Rủi ro.** Đề tài nhắm tới **nhà máy**: công nhân may thường không dùng ứng dụng, hoặc không được mang điện thoại vào xưởng. Ngoài ra, nhà ăn không biết suất nào của ai, ai ăn chay.

**Đề xuất.**
- **Đặt hộ**: Admin doanh nghiệp đặt món thay cho nhân viên, theo từng người hoặc nhập danh sách Excel, trước giờ đóng ca.
- **Danh sách phát suất**: sau khi chốt, doanh nghiệp xem và in danh sách theo phòng ban, gồm họ tên, mã NV, gói, phần mặn/chay, món chính đã chọn.
- **Tổ trưởng / người đặt thay**: **[giai đoạn sau]** gán một nhân viên đặt hộ cho cả tổ.

### Q-35 (đã chốt). Năng lực và số suất tối thiểu / tối đa khi chốt

> **Đã chốt 25/10:** chỉ là thông tin, không ràng buộc, không cảnh báo.

**Hiện trạng.** Hợp đồng ghi "số suất dự kiến 250–300/ngày", nhưng kịch bản không nói hệ thống làm gì với con số này.

**Rủi ro.**
- 400 nhân viên đặt trong khi bếp chỉ nấu được 300 suất cho khách này.
- Chỉ 50 người đặt, NCC lỗ vì đã chuẩn bị nhân công.

Trong thực tế, hợp đồng suất ăn công nghiệp thường có **cam kết số suất tối thiểu**.

**Đề xuất** (chọn 1):
1. **Chỉ để tham khảo**: hệ thống cảnh báo F khi số chốt vượt khoảng dự kiến, không chặn. *(Đề xuất cho giai đoạn 1.)*
2. **Chặn tối đa**: đủ số tối đa thì không cho đặt thêm. Cần quy tắc ai được đặt trước.
3. **Tính tiền tối thiểu**: chốt dưới mức tối thiểu vẫn tính tiền bằng mức tối thiểu. Ảnh hưởng tới bảng kê.

### Q-36 (đã chốt). Điều chỉnh tiền sau khi bảng kê đã tạo hoặc đã thanh toán

> **Đã chốt 25/10:** khoản điều chỉnh sang kỳ sau; bảng kê Tuần/Tháng/Quý tạo trễ 1 ngày.

**Hiện trạng.** A được khiếu nại trong 24 giờ sau khi đơn hoàn thành (Q-30). Kịch bản ghi "đơn bị tách khỏi bảng kê và tính lại tổng".

**Rủi ro.** Hai trường hợp chưa xử lý được:
- **Chu kỳ Ngày**: A đã trả tiền lúc nhận hàng, sau đó trong vòng 24 giờ mới phát hiện thiếu suất và khiếu nại. Số tiền đó đã trả rồi.
- **Chu kỳ Tuần/Tháng/Quý**: đơn ngày cuối kỳ (vd 31/10) còn trong hạn khiếu nại khi bảng kê được tạo lúc 00:00 ngày 01/11. Nếu A đã trả một phần mà sau đó khiếu nại, bảng kê đã thu dư.

**Đề xuất.**
- Bảng kê **không bị sửa** sau khi đã tạo.
- Chênh lệch phát sinh từ khiếu nại được ghi thành **khoản điều chỉnh** (âm hoặc dương), đưa vào **bảng kê kỳ sau**. Hợp đồng đã kết thúc thì đưa vào bảng kê cuối, hoặc tạo bảng kê điều chỉnh riêng.
- Với chu kỳ Tuần/Tháng/Quý: bảng kê chỉ gom các đơn **đã qua hạn khiếu nại**. Như vậy bảng kê tạo trễ hơn khoảng 1 ngày, nhưng gần như không phải điều chỉnh.

### Q-37 (đã chốt). Hủy phục vụ đột xuất sau giờ mở đặt món hoặc sau khi chốt

> **Đã chốt 25/10:** đề xuất hủy + bên kia xác nhận; đã chốt thì đơn `CANCELLED` kèm số suất tính tiền → UC-33.

**Hiện trạng.** "Ngày không phục vụ" chỉ đánh dấu được **trước giờ mở đặt món**.

**Rủi ro.** Một số tình huống xảy ra sau đó: bão, mất điện hoặc cúp nước ở nhà máy, nhà máy nghỉ đột xuất, bếp gặp sự cố. Hiện không có cách hủy các lượt đặt hay đơn đã chốt, cũng không rõ ai chịu chi phí suất đã nấu.

**Đề xuất.**
- Một bên đề xuất **hủy phục vụ** ngày D, kèm lý do; bên kia xác nhận.
  - Nếu **chưa chốt**: hủy toàn bộ lượt đặt và báo cho nhân viên.
  - Nếu **đã chốt**: đơn chuyển sang `CANCELLED`. Hai bên ghi **số suất tính tiền** đã thỏa thuận (vd A chịu 50% vì NCC đã nấu); số này đi vào bảng kê.
- Khi khẩn cấp mà bên kia không phản hồi kịp, dùng yêu cầu hỗ trợ.

### Q-38 (đã chốt). NCC có nhiều khách hàng

> **Đã chốt 25/10:** chỉ chép thực đơn tuần sang hợp đồng khác; không làm phiếu tổng hợp theo bếp.

**Hiện trạng.** Khung, thực đơn tuần và phiếu tổng hợp đều tính **theo từng hợp đồng**.

**Rủi ro.** Anh Tâm phục vụ 10 doanh nghiệp từ bếp B01:
- phải lập 10 thực đơn tuần, dù thường dùng chung một thực đơn;
- bếp cần biết **tổng** nguyên liệu của cả 10 khách để nấu và đi chợ, không phải 10 phiếu rời.

**Đề xuất.**
- **Chép thực đơn tuần** sang hợp đồng khác. Hệ thống chỉ chép món vào các dòng khớp cơ cấu; dòng không khớp thì để trống cho F điền.
- **Phiếu tổng hợp theo bếp và ngày**: gộp mọi đơn của mọi hợp đồng dùng bếp đó, tính theo món và theo nguyên liệu, kèm bảng chia theo khách hàng để đóng gói và giao.

### Q-39 (đã chốt). Báo cáo & thống kê

> **Đã chốt 25/10:** NCC: doanh thu, công nợ, thống kê món. DN: chi phí, theo phòng ban / nhân viên, công nợ. Quản trị: dashboard. Xuất Excel → UC-34, UC-35, UC-36, GĐ15.

**Hiện trạng.** Chỉ có sổ đối soát. Trong khi đó, mẫu báo cáo môn học dùng chính ví dụ "Báo cáo doanh thu".

**Đề xuất** (1–2 UC):
- **NCC**: doanh thu theo ngày / tuần / tháng / quý / năm, theo khách hàng, theo gói; công nợ; món được chọn nhiều nhất. Xuất Excel.
- **Doanh nghiệp**: chi phí suất ăn theo kỳ, theo phòng ban, theo nhân viên; tỷ lệ đặt món; công nợ với từng NCC. Xuất Excel.
- **Quản trị nền tảng**: số doanh nghiệp, số NCC, tổng số suất, số yêu cầu hỗ trợ.

---

## B. Quy tắc chưa rõ, đã có đề xuất

| Mã | Vấn đề | Đề xuất |
|---|---|---|
| Q-40 (đã chốt): Có bước Đã giao | Trạng thái đơn chưa khớp nhau: không rõ ai chuyển đơn sang `DELIVERING`; `RECEIVED` trùng với `COMPLETED`; `COMPLETED` vừa là "đã xác nhận" vừa là "hết hạn khiếu nại" | Vòng đời: `CLOSED` → `DELIVERING` (F bấm *Xuất giao*) → `DELIVERED` (F/tài xế bấm *Đã giao*, ghi **giờ giao thực tế**) → `COMPLETED` (A xác nhận số, hoặc F đánh dấu sau 2 giờ). Thêm cờ **khóa khiếu nại** sau 24 giờ. Bỏ `RECEIVED`. Giờ giao thực tế dùng để tính tỷ lệ đúng giờ |
| Q-41 (đã chốt) | "Ngày phục vụ trong tuần" có ở 3 nơi: hợp đồng, ca, thực đơn phục vụ | Ràng buộc lồng nhau: thực đơn phục vụ ⊆ ca ⊆ hợp đồng. Hệ thống không cho chọn ngày nằm ngoài cấp trên. **27/10: thay bằng Q-52** (bỏ ngày ở cấp ca) |
| Q-42 (đã chốt) | Định lượng cần danh mục nguyên liệu và đơn vị tính, nhưng chưa có ai quản lý danh mục này | NCC tự quản lý **danh mục nguyên liệu** (tên, đơn vị tính). Phiếu tổng hợp tự quy đổi đơn vị (g→kg, ml→l) |
| Q-43 (đã chốt) | Kịch bản ghi "gửi email / thông báo" ở nhiều chỗ nhưng chưa nói kênh nào | 2 kênh: **email** và **thông báo trong hệ thống** (biểu tượng chuông). Lập danh sách sự kiện thông báo trong đặc tả |
| Q-44 (đã chốt) | Đăng ký doanh nghiệp/NCC bằng mã số thuế đã có người dùng | MST là **duy nhất**. Nếu trùng thì chặn đăng ký và hướng dẫn liên hệ quản trị để xác minh quyền sở hữu |
| Q-45 (đã chốt): **Duy nhất trong từng tổ chức** | Nhân viên nghỉ việc rồi sang làm cho doanh nghiệp khác trên nền tảng, dùng cùng email | Email **duy nhất trên toàn nền tảng**. Tài khoản cũ bị vô hiệu hóa thì doanh nghiệp mới dùng email khác, hoặc nhờ quản trị chuyển tài khoản. Giai đoạn 1 chỉ chặn và báo lỗi |
| Q-46 (đã chốt): **Luôn ẩn giá** | Nhân viên có nên thấy giá suất không, khi doanh nghiệp trả 100% | Mặc định **ẩn giá** với nhân viên, chỉ hiện tên gói. Admin doanh nghiệp bật được chế độ hiện giá |
| Q-47 (đã chốt) | Ca chốt mà không có ai đặt | Không tạo đơn, chỉ gửi thông báo cho F và A ("Ca Trưa 26/10: 0 suất") |
| Q-48 (đã chốt): **Không xử lý** | Giai đoạn 1 không đặt thời hạn, nên khiếu nại đơn có thể treo mãi và tiền của đơn đó không bao giờ vào bảng kê | Hệ thống **nhắc** hai bên mỗi 3 ngày khi khiếu nại còn mở. Đơn khiếu nại quá 14 ngày tự hiện trong danh sách của quản trị nền tảng để theo dõi; quản trị không phân xử |

---

## C. Giả định nhỏ còn nhãn [ĐX] trong kịch bản

**Q-49** — Đã chốt 25/10: giữ ý 3, 4, 5; **bỏ** ý 1 (chỉ số vận hành) và ý 2 (dị ứng / chay).

1. Chỉ số vận hành của NCC chỉ hiển thị khi có từ **20 đơn hoàn thành** (GĐ2).
2. Món ăn có thể ghi **thông tin dị ứng** và đánh dấu **món chay** (GĐ2).
3. Bên gửi được **hủy** lời mời hoặc yêu cầu kết nối đang chờ, trạng thái `CANCELLED` (GĐ3).
4. Nhân viên được **đặt nhiều ngày** trong tuần cùng lúc, miễn là ca của ngày đó đang mở (GĐ9).
5. Đơn bổ sung: hạn chót **60 phút trước giờ giao**; F phải chấp nhận (GĐ10).

---

## D. Rủi ro kỹ thuật (đã ghi vào `analysis/nfr.md`)

| Rủi ro | NFR |
|---|---|
| Các tác vụ theo giờ (chốt đơn 09:00, tạo bảng kê 00:00, chuyển trạng thái hợp đồng và bảng giá) chạy trễ, chạy 2 lần, hoặc không chạy khi server lỗi | NFR-06 |
| Nhân viên bấm đặt món lúc 08:59:59 trong khi hệ thống đang khóa ca lúc 09:00 | NFR-07 |
| Lệch múi giờ giữa trình duyệt và server | NFR-08 |
| Tranh chấp không có bằng chứng: ai sửa giá, đổi món, xác nhận số lượng, ghi nhận thanh toán | NFR-09 |
| Doanh nghiệp hoặc NCC xem được dữ liệu của tenant khác qua URL hoặc API | NFR-01 (đã có), NFR-10 |
| Dữ liệu cá nhân của nhân viên (họ tên, SĐT, email) | NFR-11 |
| File tải lên (scan hợp đồng, ảnh, Excel) quá lớn hoặc chứa mã độc | NFR-12 |
