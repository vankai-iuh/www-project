# Quy tắc vẽ Activity Diagram

> Áp dụng cho mọi Activity Diagram trong `design/activity/` (báo cáo mục 3.4). Bắt buộc đọc file này và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png` trước khi vẽ (`CLAUDE.md`, ADR-005 cập nhật 15/11/2026).
> Nội dung gốc do Mai Văn Khai viết ngày 15/11/2026; Claude trình bày lại thành bảng, đánh mã `AD-xx` (quy tắc) và `AK-xx` (tự kiểm tra), bổ sung mục 2 (ký hiệu theo Visual Paradigm), quy tắc luồng thay thế, bảng truy vết và mục 7 (mẫu chuẩn).
> Trạng thái: Đang thí điểm với UC-13. Người dùng duyệt và sửa quy tắc tới khi đúng ý, rồi mới vẽ các UC còn lại.
> Công cụ: Visual Paradigm. Claude là người vẽ: sinh file XML để nhập vào VP rồi xuất ảnh (mục 6).

## 1. Bảng ký hiệu theo ảnh mẫu "Thêm sách"

Mỗi dòng là một phần tử UML theo quy ước Visual Paradigm, kèm hình dạng và tên công cụ trong VP, lấy đúng theo ảnh mẫu.

| Mã | Phần tử | Công cụ trong VP | Ký hiệu | Quy định |
|---|---|---|---|---|
| AD-01 | Initial node | Initial Node | Chấm tròn đen | Một nút, ở làn tác nhân |
| AD-02 | Action | Action | Chữ nhật bo góc, nền trắng, viền đen | Câu đầy đủ, có dấu chấm cuối |
| AD-03 | Decision | Decision Node | Hình thoi trống, không ghi chữ | Điều kiện ghi trên mũi tên ra (guard), vd "Hợp lệ", "Không hợp lệ" |
| AD-04 | Swimlane | Vertical Swimlane | Cột có tiêu đề in hoa | Trái là tác nhân, phải là HỆ THỐNG |
| AD-05 | Final node | Activity Final Node | Chấm đen có vòng ngoài | Mỗi luồng kết thúc ở một nút cuối |
| AD-06 | Control flow | Control Flow | Mũi tên liền, đầu mở | Nhánh lỗi quay về bước nhập |

## 2. Ký hiệu theo Visual Paradigm

Nguồn: [What is Activity Diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-activity-diagram/) (Visual Paradigm, đọc ngày 15/11/2026). Bảng giữ đủ 12 phần tử trang này nêu, theo đúng thứ tự trên trang. Cột "Định nghĩa" dịch sát câu của VP. Trang chỉ minh họa hình bằng ảnh, nên cột "Hình vẽ" ghi theo ký hiệu UML chuẩn mà VP dùng. Cột "Cách dùng trong dự án" là đề xuất, chờ duyệt cùng sơ đồ thí điểm.

| Mã | Phần tử VP | Định nghĩa | Hình vẽ | Cách dùng trong dự án |
|---|---|---|---|---|
| AD-07 | Activity | Biểu diễn một tập các hành động | Khung chữ nhật bo góc chứa các action | Không dùng: sơ đồ không có khung hay tiêu đề (AD-27) |
| AD-08 | Action | Một việc cần thực hiện | Chữ nhật bo góc | Theo AD-02 và AD-19 |
| AD-09 | Control Flow | Thể hiện thứ tự thực hiện | Mũi tên liền | Theo AD-06 |
| AD-10 | Object Flow | Thể hiện đường đi của một đối tượng từ một hoạt động (hoặc action) sang hoạt động khác | Mũi tên nối với object node | Không dùng |
| AD-11 | Initial Node | Biểu diễn điểm bắt đầu của một tập hành động hoặc hoạt động | Chấm tròn đen | Theo AD-01 |
| AD-12 | Activity Final Node | Dừng mọi control flow và object flow trong một hoạt động | Chấm đen có vòng ngoài | Theo AD-05 |
| AD-13 | Object Node | Biểu diễn một đối tượng được nối với các Object Flow | Chữ nhật góc vuông | Không dùng |
| AD-14 | Decision Node | Biểu diễn một điều kiện kiểm tra, bảo đảm control flow hoặc object flow chỉ đi theo một nhánh | Hình thoi | Theo AD-03 và AD-20 |
| AD-15 | Merge Node | Gộp lại các nhánh đã được tách ra bởi một decision node | Hình thoi | Chỉ dùng khi nhiều nhánh cùng dẫn vào một action |
| AD-16 | Fork Node | Tách hành vi thành các luồng hoạt động song song | Thanh đen đậm | Chỉ dùng khi đặc tả ghi rõ hai việc chạy song song; không tự tách một bước thành các luồng song song |
| AD-17 | Join Node | Gộp lại các luồng hoạt động song song | Thanh đen đậm | Đi cặp với Fork Node |
| AD-18 | Swimlane và Partition | Nhóm các hoạt động do cùng một tác nhân thực hiện, hoặc nhóm các hoạt động trong một luồng xử lý | Cột có tiêu đề | Theo AD-04; thêm làn chỉ khi đặc tả có tác nhân thứ hai |

Ảnh mẫu "Thêm sách" và trang VP không có Flow Final Node, nên dự án không dùng ký hiệu này.

## 3. Ánh xạ từ đặc tả UC sang sơ đồ

Nguồn đặc tả: `analysis/uc/uc-specs.md`.

| Mã | Quy tắc |
|---|---|
| AD-19 | Mỗi bước của luồng chính là một action, đặt ở làn của tác nhân thực hiện bước đó. |
| AD-20 | Mỗi ngoại lệ dạng "Nếu …" là một nút quyết định. |
| AD-21 | Câu thông báo chép nguyên văn, đặt trong ngoặc kép. |
| AD-22 | Luồng thay thế không vẽ. Mỗi luồng thay thế được liệt kê trong bảng truy vết với ghi chú "Không vẽ" (chốt 15/11/2026). |
| AD-23 | File `.md` của mỗi sơ đồ có bảng truy vết: mỗi phần tử trên sơ đồ ghi rõ nguồn từ bước nào trong đặc tả (vd "bước 4", "ngoại lệ 6.1"). Phần tử nào không ghi được nguồn tức là AI tự thêm; người review nhìn là thấy ngay. Khung bảng ở `design/activity/_template.md`. |

## 4. Danh sách cấm

| Mã | Quy tắc |
|---|---|
| AD-24 | Không thêm hoạt động, nhánh, thông báo hay tác nhân không có trong `uc-specs.md`. |
| AD-25 | Không đổi lời văn của câu thông báo. |
| AD-26 | Không gộp hoặc tách bước theo ý riêng. |
| AD-27 | Không thêm tiêu đề, ghi chú hay màu khác với mẫu. |
| AD-28 | Khi thiếu thông tin: dừng lại, ghi câu hỏi (`Q-xx`, hoặc ghi chú ở mục "Câu hỏi còn mở" trong file `.md` của sơ đồ) và hỏi người dùng. Không tự suy luận. |

## 5. Tự kiểm tra trước khi xuất

Tương tự KT-01 đến KT-07 của `analysis/uc/writing-rules.md`.

| Mã | Kiểm tra |
|---|---|
| AK-01 | Mỗi bước trong luồng chính của đặc tả có đúng một action. |
| AK-02 | Mỗi ngoại lệ "Nếu …" có một nút quyết định; mỗi nhánh ra có guard. |
| AK-03 | Không có phần tử nào thiếu nguồn trong bảng truy vết; mọi bước, ngoại lệ và luồng thay thế của đặc tả đều có dòng trong bảng. |
| AK-04 | Câu thông báo khớp từng chữ với đặc tả. |
| AK-05 | Mỗi luồng kết thúc ở một final node; có đúng một initial node, ở làn tác nhân. |
| AK-06 | Ký hiệu và trình bày giống ảnh mẫu: làn có tiêu đề in hoa, không có tiêu đề sơ đồ, không màu, không ghi chú. |

## 6. Cách vẽ trong Visual Paradigm

| Mã | Quy tắc |
|---|---|
| AD-29 | Claude là người vẽ. Claude sinh file XML theo định dạng nhập và xuất XML của VP, từ bảng truy vết trong file `.md` của sơ đồ; toạ độ đặt theo bố cục ở AD-30. Nạp vào VP và xuất ảnh bằng dòng lệnh của VP nếu có; nếu không, người dùng chỉ bấm Import XML và Export Image. |
| AD-30 | Bố cục theo ảnh mẫu: làn tác nhân bên trái, làn HỆ THỐNG bên phải; luồng chính đi từ trên xuống, xen kẽ giữa hai làn theo thứ tự bước; nhánh lỗi tách sang phải hoặc trái từ nút quyết định, thông báo lỗi đặt cạnh nút quyết định và mũi tên quay về action nhập; không có đường cắt nhau nếu tránh được. |
| AD-31 | File lưu: mô tả và bảng truy vết `design/activity/UC-xx-ten-khong-dau.md`, ảnh `design/activity/UC-xx-ten-khong-dau.png` cùng tên, project VP trong `design/vp/`. |

Định dạng XML của VP sẽ học từ một file do VP xuất ra (`design/vp/samples/`). Phần này cập nhật sau khi khảo sát.

## 7. Mẫu chuẩn

| Thứ tự | Mẫu | Trạng thái |
|---|---|---|
| 1 | `analysis/references/Activity Diagram - Them Sach.png` (mẫu của nhóm) | Đã chốt |
| 2 | `design/activity/UC-13-gui-loi-moi-hop-tac` (thí điểm) | Chờ duyệt |
