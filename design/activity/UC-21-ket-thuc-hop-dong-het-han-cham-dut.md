# Activity: UC-21 Kết thúc hợp đồng (hết hạn / chấm dứt)

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-21 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-21 Kết thúc hợp đồng (hết hạn / chấm dứt), `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-21-ket-thuc-hop-dong-het-han-cham-dut.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-21-ket-thuc-hop-dong-het-han-cham-dut"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-21 activity](UC-21-ket-thuc-hop-dong-het-han-cham-dut.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-21`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| ADMIN DOANH NGHIỆP | Dòng Actor: Admin doanh nghiệp, NCC (bên gửi yêu cầu và bên còn lại); Bộ hẹn giờ («system») |
| BỘ HẸN GIỜ | Dòng Actor: Admin doanh nghiệp, NCC (bên gửi yêu cầu và bên còn lại); Bộ hẹn giờ («system») |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | ADMIN DOANH NGHIỆP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | ADMIN DOANH NGHIỆP | Mở hợp đồng ACTIVE và chọn "Chấm dứt hợp đồng". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị hai cách chấm dứt (thỏa thuận, đơn phương), số ngày báo trước của hợp đồng (30 ngày) và ngày chấm dứt sớm nhất của cách đơn phương. | bước 2 |
| A3 | Action | ADMIN DOANH NGHIỆP | Chọn "Đơn phương", nhập lý do và ngày chấm dứt, rồi bấm "Gửi thông báo". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra lý do, ngày chấm dứt và việc hợp đồng chưa có yêu cầu chấm dứt đang mở. | bước 4 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Vui lòng nhập lý do chấm dứt." | ngoại lệ 4.1 |
| D4_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.2 |
| E4_2 | Action | HỆ THỐNG | Thông báo "Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (<ngày kết thúc>)." | ngoại lệ 4.2 |
| D4_3 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.3 |
| E4_3 | Action | HỆ THỐNG | Thông báo "Hợp đồng quy định báo trước <số ngày báo trước> ngày. Ngày chấm dứt sớm nhất là <ngày chấm dứt sớm nhất>." | ngoại lệ 4.3 |
| D4_4 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.4 |
| E4_4 | Action | HỆ THỐNG | Thông báo "Hợp đồng đang có một yêu cầu chấm dứt chưa xử lý. Bạn chỉ gửi được yêu cầu khác khi yêu cầu đó đã được rút hoặc bị từ chối." | ngoại lệ 4.4 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.4 (kết thúc use case) |
| A5 | Action | HỆ THỐNG | Lưu thông báo chấm dứt, chuyển hợp đồng sang TERMINATING, gửi thông báo cho NCC và hiển thị: "Hợp đồng <số hợp đồng> sẽ chấm dứt sau ngày <ngày chấm dứt>." Các trang của hợp đồng hiện cảnh báo này. | bước 5 |
| A6 | Action | BỘ HẸN GIỜ | Kích hoạt lúc 00:00 ngày sau ngày chấm dứt. | bước 6 |
| A7 | Action | HỆ THỐNG | Chuyển hợp đồng sang TERMINATED, hủy các lượt đặt chưa chốt của những ngày sau ngày chấm dứt và thông báo cho nhân viên có lượt đặt, rồi thông báo cho hai bên. Bảng kê cuối được tạo theo lịch của UC-22. | bước 7 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 7 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Chưa nhập lý do | ngoại lệ 4.1 ("Nếu chưa nhập lý do") |
| D4_1 | D4_2 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| D4_2 | E4_2 | Ngày chấm dứt không từ ngày mai trở đi, hoặc không trước ngày kết thúc | ngoại lệ 4.2 ("Nếu ngày chấm dứt không từ ngày mai trở đi, hoặc không trước ngày kết thúc") |
| D4_2 | D4_3 | Ngược lại | phủ định ngoại lệ 4.2, đi tiếp luồng chính |
| D4_3 | E4_3 | Chấm dứt đơn phương mà ngày chấm dứt sớm hơn ngày thông báo cộng số ngày báo trước | ngoại lệ 4.3 ("Nếu chấm dứt đơn phương mà ngày chấm dứt sớm hơn ngày thông báo cộng số ngày báo trước") |
| D4_3 | D4_4 | Ngược lại | phủ định ngoại lệ 4.3, đi tiếp luồng chính |
| D4_4 | E4_4 | Hợp đồng đang có một yêu cầu chấm dứt chưa xử lý | ngoại lệ 4.4 ("Nếu hợp đồng đang có một yêu cầu chấm dứt chưa xử lý") |
| E4_4 | F1 |  | ngoại lệ 4.4 |
| D4_4 | A5 | Ngược lại | phủ định ngoại lệ 4.4, đi tiếp luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | A7 |  | luồng chính |
| A7 | F2 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |
| E4_2 | A3 |  | ngoại lệ 4.2 ("quay lại bước 3") |
| E4_3 | A3 |  | ngoại lệ 4.3 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Admin (hoặc NCC) chọn "Thỏa thuận", nhập lý do và ngày chấm dứt, rồi bấm "Gửi đề xuất". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra như bước 4 (không xét số ngày báo trước), lưu đề xuất, giữ hợp đồng ở `ACTIVE` và gửi thông báo cho bên còn lại. | Không vẽ |
| 3a.3 | Bên còn lại mở đề xuất và bấm "Xác nhận". | Không vẽ |
| 3a.4 | Hệ thống chuyển hợp đồng sang `TERMINATING` với ngày chấm dứt đã thỏa thuận, gửi thông báo cho bên đề xuất, rồi tiếp tục bước 6. | Không vẽ |
| 3b.1 | Bên còn lại mở đề xuất thỏa thuận, bấm "Từ chối" và nhập lý do. | Không vẽ |
| 3b.2 | Hệ thống đóng đề xuất, giữ hợp đồng ở `ACTIVE` và thông báo cho bên đề xuất; bên đề xuất có thể gửi thông báo đơn phương bằng một yêu cầu mới. Kết thúc use case. | Không vẽ |
| 3c.1 | Khi bên còn lại chưa phản hồi, bên đề xuất bấm "Rút đề xuất". | Không vẽ |
| 3c.2 | Hệ thống đóng đề xuất, giữ hợp đồng ở `ACTIVE` và thông báo cho bên còn lại. Kết thúc use case. | Không vẽ |
| 6a.1 | Trước ngày chấm dứt, bên đã gửi thông báo đơn phương bấm "Rút lại thông báo". | Không vẽ |
| 6a.2 | Hệ thống đóng thông báo chấm dứt, chuyển hợp đồng về `ACTIVE`, bỏ cảnh báo và thông báo cho bên còn lại (Q-32). Kết thúc use case. | Không vẽ |
| 1a.1 | Bộ hẹn giờ kích hoạt lúc 00:00 hằng ngày. | Không vẽ |
| 1a.2 | Với hợp đồng `ACTIVE` còn đúng 30 ngày tới ngày kết thúc, hệ thống gửi email nhắc hai bên. Với hợp đồng `ACTIVE` đã qua ngày kết thúc (vd 00:00 ngày 12/10/2027 với hợp đồng kết thúc 11/10/2027), hệ thống chuyển sang `EXPIRED` và thông báo cho hai bên; bảng kê cuối được tạo theo lịch của UC-22. Kết thúc use case. | Không vẽ |
| 1b.1 | Admin doanh nghiệp hoặc NCC mở hợp đồng `CONFIRMED`, chọn "Đề xuất hủy hợp đồng" và nhập lý do (vd "Ghi nhầm địa chỉ giao là xưởng 1 thay vì xưởng 2"). | Không vẽ |
| 1b.2 | Hệ thống lưu đề xuất hủy và gửi thông báo cho bên còn lại. | Không vẽ |
| 1b.3 | Bên còn lại mở đề xuất và bấm "Xác nhận hủy". | Không vẽ |
| 1b.4 | Hệ thống chuyển hợp đồng sang `CANCELLED`; khung và thực đơn tuần của hợp đồng không còn dùng; lượt đặt chưa chốt bị hủy và nhân viên nhận thông báo; hệ thống thông báo cho hai bên. Kết thúc use case. | Không vẽ |
| 1c.1 | Bên còn lại mở đề xuất hủy, bấm "Từ chối" và nhập lý do. | Không vẽ |
| 1c.2 | Hệ thống đóng đề xuất, giữ hợp đồng ở `CONFIRMED` và thông báo cho bên đề xuất. Kết thúc use case. | Không vẽ |
| 1d.1 | Admin doanh nghiệp hoặc NCC mở "Đối tác", chọn bên kia và bấm "Kết thúc quan hệ hợp tác" (vd năm 2028, sau khi hợp đồng đã hết hạn, An Phát không muốn nhận bảng giá mới của Phúc Lộc). | Không vẽ |
| 1d.2 | Hệ thống kiểm tra hai bên không còn hợp đồng chưa kết thúc, chuyển quan hệ sang `ENDED`, chuyển bảng giá `PENDING` (nếu có) sang `CANCELLED`, giữ nguyên lịch sử và thông báo cho bên còn lại. Kết thúc use case. | Không vẽ |
| 3a.4.1 | Nếu khi xác nhận, ngày chấm dứt đề xuất không còn từ ngày mai trở đi. Hệ thống thông báo: "Ngày chấm dứt đề xuất đã qua. Bên đề xuất cần rút và gửi đề xuất mới." và kết thúc use case. | Không vẽ |
| 1b.4.1 | Nếu hợp đồng đã chuyển `ACTIVE` trước khi bên còn lại xác nhận hủy. Hệ thống thông báo: "Hợp đồng đã có hiệu lực nên không hủy được. Vui lòng dùng chức năng chấm dứt hợp đồng." và kết thúc use case. | Không vẽ |
| 1d.2.1 | Nếu hai bên còn hợp đồng chưa kết thúc. Hệ thống thông báo: "Hai bên còn hợp đồng chưa kết thúc (<danh sách số hợp đồng>). Chỉ kết thúc quan hệ hợp tác khi không còn hợp đồng nào đang soạn, chờ xác nhận, chờ hiệu lực hoặc hiệu lực." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
