# Rà soát bản nháp đặc tả 23 UC xương sống

> **Đối tượng rà soát**: `analysis/uc/_draft-uc-must.md` (nay là `analysis/uc/uc-specs.md`) (23 UC Must, giả định G-01 → G-17).
> **Góc nhìn**: chất lượng của bản đặc tả: khớp khung trong `CLAUDE.md` và mẫu của giảng viên, khớp kịch bản, khớp sơ đồ Use Case tổng quát (`analysis/use-case-diagram.md`), nhất quán bên trong từng UC và giữa các UC. Các điểm mơ hồ về nghiệp vụ đã nằm trong bản rà soát điểm mù `2026-11-12-blind-spot-review.md` (R-01 → R-134), không nêu lại ở đây.
> **Ngày lập**: 11/11/2026 · Mai Văn Khai + Claude. Bản nháp, kịch bản và các file khác chưa bị sửa.
> **Cách dùng**: đọc từng dòng và điền cột **Quyết định** (Đồng ý / Sửa / Bỏ). Chỉ mục được duyệt mới được sửa vào bản nháp, cùng lúc với các mục R đã duyệt.
> **Cập nhật 13/11/2026 theo ADR-006**: bản nháp đã sửa theo phạm vi giai đoạn 1. S-01 và S-20 đã được xử lý trong đợt sửa này, S-11 không còn áp dụng; các mục khác có ghi chú "ADR-006: …" ở cột Ghi chú nếu bị ảnh hưởng và vẫn chờ quyết như cũ.
> **Quyết định 14/11/2026** (Mai Văn Khai): **đã quyết đủ 20/20 mục**. S-02 → S-19 đồng ý theo đề xuất (S-04 theo phương án chính) và đã sửa vào bản nháp; S-09, S-10 làm khi tách file UC. Chi tiết ở cột Quyết định.

## 1. Tổng hợp

| Mức độ | Số mục | Mã |
|---|---|---|
| Cao | 1 | S-01 |
| Trung bình | 9 | S-02 → S-10 |
| Thấp | 10 | S-11 → S-20 |
| **Tổng** | **20** | |

Nên quyết trước:

1. **S-01 (UC-22)**: quy tắc gom bảng kê mâu thuẫn với chu kỳ Ngày; code theo quy tắc hiện tại thì hợp đồng chu kỳ Ngày không thanh toán được.
2. **S-02 (UC-28, UC-16)**: giá mẫu đang nằm ở UC-28, trong khi kịch bản giao bảng giá mẫu cho UC-16. Sửa mục này giải quyết luôn R-26 và G-10.
3. **S-03 (nhiều UC)**: 7 quy tắc và luồng do bản nháp tự thêm nhưng chưa đánh dấu giả định.
4. **S-04, S-05 (nhiều UC)**: actor và tên UC trong đặc tả lệch sơ đồ Use Case tổng quát; báo cáo mục 3.3.1 và 3.3.2 sẽ không khớp nhau.

## 2. Bảng chi tiết

| Mã | UC | Loại | Mức độ | Vị trí trong bản nháp | Vấn đề | Đề xuất sửa | Lý do | Quyết định | Ghi chú |
|---|---|---|---|---|---|---|---|---|---|
| S-01 | UC-22 | Mâu thuẫn nội bộ | Cao | BR-22.1, BR-22.2, luồng thay thế 1a | BR-22.2 nói bảng kê chỉ gom các đơn đã qua hạn khiếu nại 24 giờ. Nhưng BR-22.1 và luồng 1a lại tạo bảng kê của chu kỳ Ngày ngay khi đơn `COMPLETED`, tức là trước khi hết 24 giờ. Code theo BR-22.2 thì hợp đồng chu kỳ Ngày (vd B–F) không có bảng kê để trả tiền, và tài xế không bàn giao được (UC-37 luồng 6a.1). | Sửa BR-22.2 thành: "Với chu kỳ Tuần, Tháng, Quý, bảng kê gom các đơn của kỳ đã qua hạn khiếu nại…". Thêm câu: "Với chu kỳ Ngày, bảng kê tạo ngay khi đơn hoàn thành; chênh lệch phát sinh trong 24 giờ khiếu nại được ghi thành khoản điều chỉnh của bảng kê kế tiếp (Q-36)." | Đúng với bảng chu kỳ và ví dụ hợp đồng B–F ngày 03/11 ở GĐ12; tránh logic tiền sai. | Đã xử lý khi sửa bản nháp theo ADR-006 | Liên quan Q-36, Q-54. UC bị ảnh hưởng: UC-37, UC-38.<br>ADR-006: BR-22.2 đã viết lại; chu kỳ Ngày tạo bảng kê ngay cho từng đơn, chu kỳ Tuần, Tháng, Quý gom đơn `COMPLETED` của kỳ; khiếu nại 24 giờ (UC-39) sang giai đoạn 2 nên không còn mâu thuẫn. |
| S-02 | UC-28, UC-16 | Lệch kịch bản | Trung bình | UC-28 bước 3, luồng 3b, ngoại lệ 10.3, 3b.2.1, BR-28.8; UC-16 | Kịch bản GĐ2 giao "gói suất mẫu & cơ cấu suất" cho UC-28 và "bảng giá mẫu" cho UC-16; `use-cases.md` cũng ghi UC-16 gồm bảng giá mẫu. Bản nháp lại để việc nhập giá mẫu ở UC-28, còn UC-16 chỉ lập bảng giá riêng cho từng doanh nghiệp. | UC-28 chỉ còn mã gói, tên gói và cơ cấu suất. Chuyển việc nhập giá mẫu sang UC-16 thành luồng thay thế "Lập bảng giá mẫu" do NCC – Quản lý làm. Bỏ G-10 và ngoại lệ 3b.2.1. | Khớp phân công trong kịch bản và sơ đồ (actor chính của UC-28 là NCC – Bếp). Tách việc kỹ thuật (cơ cấu) khỏi việc thương mại (giá). Giải quyết luôn mâu thuẫn R-26: Bếp không tạo được gói vì giá mẫu bắt buộc lớn hơn 0. | Đồng ý (14/11/2026): UC-28 chỉ còn mã, tên, cơ cấu; UC-16 thêm luồng 1a "Bảng giá mẫu" (BR-16.10) | Liên quan G-10, R-26. Ảnh hưởng UC-11: khoảng giá tham khảo lấy từ bảng giá mẫu của UC-16.<br>ADR-006: G-10 và R-26 không còn áp dụng (NCC chỉ có một tài khoản); lý do còn lại để tách giá mẫu sang UC-16 là khớp kịch bản. |
| S-03 | Nhiều UC | Lệch kịch bản | Trung bình | BR-03.6; BR-04.6; BR-25.3; UC-02 bước 7; UC-19 ngoại lệ 4.2; UC-34 ngoại lệ 4.1; UC-37 luồng 6a.1 | 7 quy tắc và luồng do bản nháp tự thêm, kịch bản không có, nhưng chưa được đánh dấu giả định như G-01 → G-17. Người đọc báo cáo sẽ hiểu đó là nghiệp vụ nhóm đã thống nhất. | Bổ sung thành G-18 → G-24 trong mục 2 của bản nháp để nhóm duyệt cùng các giả định khác (danh sách ở cột Ghi chú). | Giữ nguyên tắc: điều gì không có trong kịch bản đều phải qua duyệt trước khi vào báo cáo. | Đồng ý (14/11/2026): G-18, G-21 → G-24 đã chốt; G-19, G-20 không còn áp dụng | G-18: thông báo lỗi đăng nhập không cho biết email hay mật khẩu sai (BR-03.6).<br>G-19: chỉ nhân viên có email mới được gán quyền Admin hoặc Trưởng bộ phận (BR-04.6).<br>G-20: mỗi món có ít nhất 1 dòng định lượng (BR-25.3).<br>G-21: báo quản trị nền tảng khi có NCC mới đăng ký (UC-02 bước 7).<br>G-22: chặn xác nhận hợp đồng đã quá ngày kết thúc (UC-19 ngoại lệ 4.2).<br>G-23: lỗi khi chốt thì hủy toàn bộ thao tác của ca và chạy lại (UC-34 ngoại lệ 4.1).<br>G-24: phiếu giao nhận chu kỳ Ngày hiện "Chờ doanh nghiệp thanh toán trước khi bàn giao" (UC-37 luồng 6a.1).<br>ADR-006: G-19 không còn áp dụng (BR-04.6 bỏ, mọi nhân viên có email; không có Trưởng bộ phận).<br>13/11/2026: G-20 không còn áp dụng (định lượng chuyển giai đoạn 2, Q-42; BR-25.3 đã viết lại). |
| S-04 | UC-17, UC-19, UC-29 | Lệch sơ đồ UC | Trung bình | Dòng Actor; UC-17 luồng chính bước 5–6; UC-19 bước 6–7; UC-29 luồng 9a, 9b | Ba đặc tả ghi Bộ hẹn giờ là actor phụ, nhưng sơ đồ tổng quát chỉ nối Bộ hẹn giờ với UC-21, UC-22, UC-34. | Bỏ Bộ hẹn giờ khỏi dòng Actor của ba UC này. Các việc tự động (chuyển `ACTIVE` lúc 00:00, nhắc hạn công bố, lấp ô trống lúc mở đặt món) ghi thành quy tắc nghiệp vụ và hậu điều kiện, kèm NFR-06. Luồng chính kết thúc ở thao tác của người dùng. Phương án khác: thêm association giữa Bộ hẹn giờ và UC-17, UC-19, UC-29 vào sơ đồ. | Giữ sơ đồ gọn đúng lý do đã ghi ở `use-case-diagram.md` mục 2.2. Mỗi UC tập trung vào mục tiêu của actor chính. | Đồng ý, phương án chính (14/11/2026): bỏ Bộ hẹn giờ khỏi dòng Actor; việc tự động ghi ở BR-17.4, BR-17.5, BR-19.3, BR-29.4, BR-29.9 và hậu điều kiện | Liên quan ADR-005. |
| S-05 | 12 UC | Lệch sơ đồ UC | Trung bình | Tiêu đề và dòng "Use case:" của UC-11, 17, 18, 19, 22, 25, 27, 29, 32, 34, 37, 38 | Tiêu đề đặc tả dùng tên dài trong `use-cases.md`, khác tên trên sơ đồ (vd "Chốt đơn khi đóng ca" so với "Chốt đơn"). Riêng "Bảng kê theo kỳ, khoản điều chỉnh & ghi nhận thanh toán" không phải cụm động từ. | Dùng đúng tên trên sơ đồ cho tiêu đề và dòng "Use case:"; phần giải thích dài đưa vào "Mô tả". Khi được duyệt, sửa cột tên trong `use-cases.md` cho khớp. Bảng đối chiếu ở mục 3. | Mục 3.3.1 (sơ đồ) và 3.3.2 (đặc tả) của báo cáo phải cùng tên. `CLAUDE.md` yêu cầu tên UC là cụm động từ. | Đồng ý (14/11/2026): bản nháp và `use-cases.md` dùng tên trên sơ đồ, kể cả UC-21 "Kết thúc hợp đồng (hết hạn / chấm dứt)" | ADR-006: tên UC-22 và UC-29 trong bản nháp đã đổi (bảng mục 3). |
| S-06 | Nhiều UC | Sai khung đặc tả | Trung bình | UC-02 9a; UC-12 7a, 7b; UC-13 5a; UC-16 7a; UC-29 8a, 8b, 9a, 9b; UC-32 8a, 8b; UC-37 7a | Luồng thay thế được đánh số theo một bước không có trong luồng chính, vd 5a khi luồng chính chỉ có 4 bước. `CLAUDE.md` quy định `<bước>a.<n>` với bước là chỗ rẽ nhánh. Quy ước "đánh số tiếp sau bước cuối" ở đầu mục 3 của bản nháp là do mình tự thêm. | Đánh số lại theo chỗ rẽ nhánh thật. Các thao tác bắt đầu từ màn hình danh sách (hủy lời mời, thu hồi bảng giá, đổi hoặc hủy lượt đặt, sửa sau công bố, đánh dấu hoàn thành) rẽ ở bước 1 hoặc bước 3, vd UC-13 "1a.1 Admin mở Lời mời đã gửi…". Bỏ câu quy ước tự thêm. | Đúng khung đã thống nhất và mẫu của giảng viên. | Đồng ý (14/11/2026): đánh số lại theo chỗ rẽ nhánh; bỏ câu quy ước tự thêm | Các luồng 9a, 9b của UC-29 sẽ chuyển thành quy tắc nếu duyệt S-04.<br>ADR-006: luồng 3a của UC-32 và 6a của UC-29 đã bỏ. |
| S-07 | UC-02 | Lệch sơ đồ UC | Trung bình | Luồng thay thế 9a | Luồng "Gửi xác minh lại" do NCC – Quản lý đã đăng nhập thực hiện, trong khi actor của UC-02 là Khách. Sơ đồ chỉ nối UC-02 với Khách. | Chuyển luồng này sang UC-11 thành luồng thay thế "Cập nhật thông tin pháp lý và gửi xác minh lại". Phương án khác: đưa vào UC-06 như phần việc của bên NCC. | Mỗi UC một actor chính; UC-11 đã là nơi NCC quản lý hồ sơ của mình. | Đồng ý (14/11/2026): chuyển sang UC-11 luồng 1a, BR-11.10 | Liên quan G-05, G-07, R-12, R-14.<br>ADR-006: người thực hiện luồng 9a nay là NCC (tài khoản Admin NCC). |
| S-08 | UC-22 | Sai khung đặc tả | Trung bình | Luồng chính bước 1–9 | Luồng chính gộp ba việc độc lập của ba actor, xảy ra ở ba thời điểm khác nhau: Bộ hẹn giờ tạo bảng kê, doanh nghiệp báo đã trả, NCC ghi nhận đã thu. Khó xác định UC thành công ở bước nào và khó vẽ Activity. | Luồng chính gồm tạo bảng kê và NCC ghi nhận đã thu (mục tiêu của UC). Tách "Doanh nghiệp báo đã thanh toán" và "Xem sổ đối soát" thành luồng thay thế rẽ từ bước 4. Ghi hậu điều kiện cho từng nhánh. Phương án khác: tách UC-22 thành hai UC; không đề xuất vì phải sửa sơ đồ. | Mục tiêu và điểm kết thúc của UC rõ ràng. | Đồng ý (14/11/2026): luồng chính = tạo bảng kê + NCC ghi nhận đã thu; 4a báo đã thanh toán, 4b sổ đối soát, 1d quét quá hạn | Làm cùng S-01. |
| S-09 | Nhiều UC | Thiếu | Trung bình | Toàn bộ bản nháp | Kịch bản ghi "Danh sách đầy đủ các sự kiện thông báo được lập trong phần đặc tả UC" (Q-43), nhưng bản nháp chỉ nhắc thông báo rải rác trong luồng, không có bảng sự kiện, người nhận và kênh. | Thêm mục "Thông báo" vào phần Bổ sung của từng file UC (Sự kiện, Người nhận, Kênh, Nội dung mẫu), kèm một bảng tổng hợp toàn hệ thống. | Lập trình viên cần danh sách này để làm module thông báo; kịch bản đã giao việc này cho phần đặc tả UC. | Đồng ý, làm khi tách file UC (14/11/2026) | Liên quan Q-43. |
| S-10 | Nhiều UC | Thiếu | Trung bình | Toàn bộ bản nháp | Bản nháp chưa có phần Bổ sung theo `_template.md`: Yêu cầu chức năng (FR-xx.n), Dữ liệu, Câu hỏi còn mở. Báo cáo mục 3.2.1 cần FR; ERD (DS-02) cần bảng Dữ liệu. | Khi tách thành từng file UC, sinh FR từ luồng chính và quy tắc (mỗi hành động của actor ứng với ít nhất một FR) và lập bảng Dữ liệu cho từng UC. | Giữ truy vết UC → FR → thiết kế như `CLAUDE.md` quy định. | Đồng ý, làm khi tách file UC (14/11/2026) | |
| S-11 | UC-28 | Lệch sơ đồ UC | Thấp | Dòng Actor | Đặc tả ghi actor chính là NCC – Quản lý (Bếp soạn giúp). Sơ đồ nối UC-28 với NCC – Bếp, Quản lý kế thừa. | Thống nhất theo sơ đồ: "NCC – Bếp (NCC – Quản lý kế thừa quyền)". Nếu duyệt S-02 thì Bếp làm trọn UC-28. | Một actor chính cho mỗi UC giúp phân quyền rõ. | Không còn áp dụng ở giai đoạn 1 (ADR-006: actor của UC-28 là NCC) | Phụ thuộc S-02. |
| S-12 | Nhiều UC | Mâu thuẫn nội bộ | Thấp | UC-06 tiền điều kiện và ngoại lệ 2.1; UC-16, UC-18, UC-26, UC-27 ngoại lệ 2.1; UC-29 ngoại lệ 2.2; UC-38 ngoại lệ 2.1 | Một điều kiện vừa nằm trong Tiền điều kiện, vừa có luồng ngoại lệ kiểm tra lại. Vd UC-27 yêu cầu "bảng giá đã được xác nhận" ở tiền điều kiện nhưng lại có ngoại lệ 2.1 "chưa có bảng giá được xác nhận". | Giữ các điều kiện mà `_template.md` đặt sẵn ở Tiền điều kiện (đã đăng nhập, hợp đồng đang Hiệu lực). Các điều kiện còn lại chỉ ghi ở một nơi: luồng ngoại lệ nếu hệ thống phải kiểm tra lúc chạy. | Theo định nghĩa: tiền điều kiện là điều đã được bảo đảm trước khi UC bắt đầu. Tránh bị nhận xét đặc tả tự mâu thuẫn. | Đồng ý (14/11/2026) | |
| S-13 | Nhiều UC | Sai khung đặc tả | Thấp | 34 dòng luồng thay thế và ngoại lệ (danh sách ở Ghi chú) | Dòng cuối của các luồng này không kết thúc bằng "quay lại bước X" hoặc "kết thúc use case" như `CLAUDE.md` yêu cầu, nên người đọc không biết luồng đi tiếp đâu. | Thêm câu kết cho dòng cuối của mỗi luồng. | Đúng quy tắc viết luồng; vẽ Activity (ADR-005) không phải đoán. | Đồng ý (14/11/2026): 168 dòng luồng đều có câu kết | UC-01 7.1; UC-02 7.1, 9a.2; UC-06 5a.2; UC-12 7b.2; UC-13 5a.2; UC-14 5a.2; UC-16 5a.2, 7a.2; UC-17 6a.1; UC-25 3a.2, 3b.2, 3c.2, 3d.2; UC-28 3b.2, 3b.2.1; UC-04 3b.2, 3c.2, 3d.2; UC-26 3a.2; UC-27 3a.2; UC-29 6a.2, 8a.2, 8b.2, 9a.2, 9b.2, 8a.2.1; UC-32 3a.2, 8a.2, 8b.2; UC-34 4.1; UC-37 6a.1, 7a.2; UC-38 5a.1; UC-22 4a.2, 9a.2.<br>ADR-006: các dòng UC-29 6a.2, UC-32 3a.2 và UC-28 3b.2.1 cũ đã bỏ hoặc đổi số; UC-32 8a.2, 8b.2, UC-37 7a.2 đã có câu kết. |
| S-14 | UC-37 | Mâu thuẫn nội bộ | Thấp | Luồng chính bước 2 và 5 | Bước 2 chỉ liệt kê phiếu của đơn `CLOSED`. Sau khi Xuất giao, đơn chuyển `DELIVERING` và không còn trong danh sách, nên tài xế không mở lại được phiếu để bấm Đã giao ở bước 5. | Bước 2 liệt kê các đơn `CLOSED`, `DELIVERING` và `DELIVERED` chưa hoàn thành của hôm nay. | Luồng chạy được trên điện thoại của tài xế mà không phải đoán. | Đồng ý (14/11/2026): BR-37.8 | |
| S-15 | UC-03 | Thiếu | Thấp | Toàn bộ UC-03 | Không UC nào mô tả đăng xuất và hết phiên đăng nhập. Luồng 3a chuyển "Quên mật khẩu" sang UC-41, nhưng sơ đồ không có quan hệ giữa UC-41 và UC-03. | Thêm vào UC-03 luồng thay thế "Đăng xuất" và quy tắc hết phiên (đề xuất 30 phút không thao tác). Giữ "Quên mật khẩu" là liên kết sang UC-41, ghi rõ UC-41 mức Should, bản demo dùng cách Admin đặt lại mật khẩu (`conclusion.md`). | Đăng xuất là chức năng bắt buộc của hệ thống có đăng nhập. Không tạo quan hệ trên sơ đồ khi chưa cần. | Đồng ý (14/11/2026): luồng 5a Đăng xuất, 5b hết phiên 30 phút (Q-64), BR-03.10 | Liên quan UC-41. Con số 30 phút là đề xuất. |
| S-16 | Nhiều UC | Sai khung đặc tả | Thấp | Các câu thông báo trong ngoặc kép | Phần lớn câu thông báo dùng dữ liệu mẫu (vd "Đã gửi lời mời hợp tác tới Suất ăn Phúc Lộc.", "Chỉ được đánh dấu hoàn thành sau 13:12."), trong khi UC-06 dùng chỗ giữ chỗ "<lý do>". | Thống nhất dùng chỗ giữ chỗ trong thông báo (vd "Đã gửi lời mời hợp tác tới <tên NCC>."); dữ liệu mẫu chỉ ghi trong ngoặc "vd". | Câu thông báo là đặc tả để code; dữ liệu mẫu dễ bị hiểu là chuỗi cố định. | Đồng ý (14/11/2026) | |
| S-17 | Nhiều UC | Sai khung đặc tả | Thấp | UC-02 bước 3; UC-11 bước 3; UC-18 bước 5; UC-29 bước 2; UC-34 bước 4 | Một số bước liệt kê dài danh sách trường. Chép vào bảng hai cột trong Word thì ô rất dài, khác mẫu của giảng viên (mỗi bước một câu ngắn). | Rút mỗi bước còn một câu (vd "Quản lý nhập phạm vi, địa chỉ giao, thời hạn và thanh toán"); danh sách trường chuyển xuống quy tắc nghiệp vụ hoặc bảng Dữ liệu. | Bám mẫu báo cáo; dữ liệu chi tiết đã có chỗ riêng. | Đồng ý (14/11/2026): BR-01.10, BR-02.10, BR-11.9, BR-18.11, BR-29.12; UC-34 bước 4 trỏ BR-34.3, BR-34.6 | |
| S-18 | UC-11 | Sai khung đặc tả | Thấp | Luồng chính bước 3–4 | Bước 3 là hành động của Quản lý nhưng ô Hệ thống để trống; bước 4 lại là hành động của Quản lý. | Gộp bước 3 và 4 ("Quản lý cập nhật thông tin rồi bấm Xem trước"), đánh số lại. | Mỗi hàng là một cặp hành động và phản hồi theo quy tắc viết luồng. | Đồng ý (14/11/2026) | |
| S-19 | Mục 1 bản nháp | Mâu thuẫn nội bộ | Thấp | Bảng danh sách UC xương sống, cột Actor chính | Cột Actor chính dùng "Doanh nghiệp" cho UC-04, 12, 13, 17, 19, 38, trong khi đặc tả và sơ đồ dùng "Admin doanh nghiệp". | Đổi thành "Admin doanh nghiệp" cho khớp `actors.md` và sơ đồ. | Thống nhất thuật ngữ vai trò. | Đồng ý (14/11/2026) | |
| S-20 | UC-32 | Lệch kịch bản | Thấp | BR-32.10; luồng 8a.2, 8b.2 | Đặc tả UC Must nhắc sinh và vô hiệu mã QR, nhưng mã QR thuộc UC-40 (mức Should). Nếu UC-40 chưa code thì bản demo không có QR, còn đặc tả UC-32 vẫn mô tả việc đó. | Giữ quy tắc nhưng ghi "khi triển khai UC-40"; chi tiết sinh mã để ở đặc tả UC-40. | Đặc tả UC Must đúng với bản demo; tránh phụ thuộc ngầm vào UC chưa làm. | Đã xử lý khi sửa bản nháp theo ADR-006 | Liên quan Q-51, ADR-003.<br>ADR-006: UC-40 sang giai đoạn 2; BR-32.10 ghi "giai đoạn 2", luồng 8a.2 và 8b.2 bỏ phần mã QR. |

## 3. Đối chiếu tên UC: bản nháp và sơ đồ tổng quát

| UC | Tên trong bản nháp | Tên trên sơ đồ (đề xuất dùng) |
|---|---|---|
| UC-11 | Quản lý hồ sơ công khai của NCC | Quản lý hồ sơ công khai NCC |
| UC-17 | Xác nhận / từ chối bảng giá | Xác nhận bảng giá |
| UC-18 | Tạo hợp đồng từ mẫu, xuất PDF & gửi email | Tạo & gửi hợp đồng |
| UC-19 | Xác nhận / từ chối hợp đồng | Xác nhận hợp đồng |
| UC-22 | Bảng kê theo kỳ & ghi nhận thanh toán | Đối soát bảng kê & ghi nhận thanh toán |
| UC-25 | Quản lý ngân hàng món & danh mục nhóm món (đổi 13/11/2026, Q-42) | Quản lý ngân hàng món & nhóm món |
| UC-27 | Thiết lập thực đơn phục vụ (gắn gói, ngày áp dụng, món mặc định) | Thiết lập thực đơn phục vụ |
| UC-29 | Khởi tạo, điền & công bố thực đơn tuần | Lập & công bố thực đơn tuần |
| UC-32 | Xem thực đơn & đặt món | Đặt món |
| UC-34 | Chốt đơn khi đóng ca | Chốt đơn |
| UC-37 | Giao hàng: Xuất giao, Đã giao, đánh dấu hoàn thành | Giao hàng |
| UC-38 | Nhận hàng & xác nhận số suất thực nhận | Xác nhận nhận hàng |

11 UC còn lại đã cùng tên với sơ đồ.

## 4. Liên kết với bản rà soát điểm mù

Khi đọc đặc tả của một UC, nên mở cùng các mục R tương ứng trong `2026-11-12-blind-spot-review.md`.

| UC | Số mục R | Mục R mức Cao | Phạm vi mã |
|---|---|---|---|
| UC-01 | 4 | — | R-01 → R-04 |
| UC-02 | 3 | — | R-05 → R-07 |
| UC-03 | 4 | — (xem thêm R-89 ở UC-08: mâu thuẫn với BR-03.3) | R-08 → R-11 |
| UC-06 | 3 | — | R-12 → R-14 |
| UC-11 | 4 | — | R-15 → R-18 |
| UC-25 | 5 | — | R-19 → R-23 |
| UC-28 | 4 | R-24, R-25 | R-24 → R-27 |
| UC-12 | 3 | — | R-28 → R-30 |
| UC-13 | 3 | — | R-31 → R-33 |
| UC-14 | 2 | — | R-34 → R-35 |
| UC-16 | 4 | R-36, R-37, R-38 | R-36 → R-39 |
| UC-17 | 3 | R-40 | R-40 → R-42 |
| UC-18 | 6 | — | R-43 → R-48 |
| UC-19 | 3 | — | R-49 → R-51 |
| UC-04 | 4 | — | R-52 → R-55 |
| UC-26 | 4 | — | R-56 → R-59 |
| UC-27 | 3 | — | R-60 → R-62 |
| UC-29 | 4 | — | R-63 → R-66 |
| UC-32 | 3 | — | R-67 → R-69 |
| UC-34 | 3 | R-70 | R-70 → R-72 |
| UC-37 | 5 | — | R-73 → R-77 |
| UC-38 | 2 | — | R-78 → R-79 |
| UC-22 | 4 | — | R-80 → R-83 |

Các mục S giải quyết luôn một số mục R: S-02 giải quyết R-26; S-07 liên quan R-12 và R-14.

## 5. Gợi ý cách review một UC

1. **Quy trình**: các bước B1…Bn có đúng cách đơn vị thực tế làm không.
2. **Quy tắc nghiệp vụ**: quy tắc nào ghi "(giả định G-xx)" thì quyết theo mục 2 của bản nháp và S-03.
3. **Luồng chính**: đọc liền từ bước 1 tới bước cuối, xem có đạt hậu điều kiện không.
4. **Luồng thay thế và ngoại lệ**: mỗi luồng rẽ từ bước nào, kết thúc ở đâu (S-06, S-13).
5. **Các trạng thái**: so với bảng trạng thái trong `scenario.md`.
6. **Mục R và S của UC đó**: điền cột Quyết định ở cả hai file.
