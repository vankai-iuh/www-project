# Activity: UC-13 Gửi lời mời hợp tác

> Sơ đồ thí điểm cho quy tắc `design/activity/drawing-rules.md`. Sau khi người dùng duyệt, sơ đồ này là mẫu chuẩn thứ hai (mục 7 của file quy tắc).
> Nguồn: UC-13 trong `analysis/uc/uc-specs.md` (luồng chính bước 1 đến 4, ngoại lệ 2.1, 2.2, 4.1, luồng thay thế 1a). Soạn ngày 15/11/2026.

| | |
|---|---|
| UC | UC-13 Gửi lời mời hợp tác, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-13-gui-loi-moi-hop-tac.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-13-gui-loi-moi-hop-tac"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ (15/11/2026), chờ duyệt |

![UC-13 activity](UC-13-gui-loi-moi-hop-tac.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-13` (đọc bảng mục 1 đến 3 dưới đây).

## 1. Làn

| Làn | Nguồn |
|---|---|
| ADMIN DOANH NGHIỆP | Dòng Actor: Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | ADMIN DOANH NGHIỆP | | Bắt đầu luồng chính (AD-01) |
| A1 | Action | ADMIN DOANH NGHIỆP | Bấm "Gửi lời mời hợp tác" trên hồ sơ NCC. | bước 1 |
| A2 | Action | HỆ THỐNG | Kiểm tra điều kiện gửi. | bước 2 (vế "kiểm tra điều kiện gửi") |
| D1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 2.1 |
| E1 | Action | HỆ THỐNG | Thông báo "Đã có lời mời đang chờ giữa hai bên." kèm liên kết tới yêu cầu đó. | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG | | ngoại lệ 2.1 ("kết thúc use case") |
| D2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 2.2 |
| E2 | Action | HỆ THỐNG | Thông báo "Doanh nghiệp đang hợp tác với nhà cung cấp này." | ngoại lệ 2.2 |
| F2 | Activity Final Node | HỆ THỐNG | | ngoại lệ 2.2 ("kết thúc use case") |
| A3 | Action | HỆ THỐNG | Hiển thị form với thông tin doanh nghiệp điền sẵn từ hồ sơ và người liên hệ điền sẵn từ tài khoản đang đăng nhập. | bước 2 (vế "hiển thị form…") |
| A4 | Action | ADMIN DOANH NGHIỆP | Sửa người liên hệ nếu cần, chọn yêu cầu kèm theo (Gửi thực đơn mẫu, Gửi bảng giá), nhập lời nhắn, rồi bấm "Gửi". | bước 3 |
| D3 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E3 | Action | HỆ THỐNG | Thông báo "Vui lòng nhập họ tên, số điện thoại và email người liên hệ." | ngoại lệ 4.1 |
| A5 | Action | HỆ THỐNG | Lưu lời mời ở trạng thái SENT, gửi thông báo cho NCC và hiển thị "Đã gửi lời mời hợp tác tới <tên NCC>." | bước 4 |
| F3 | Activity Final Node | HỆ THỐNG | | kết thúc luồng chính sau bước 4 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 | | luồng chính |
| A1 | A2 | | bước 1 sang bước 2 |
| A2 | D1 | | ngoại lệ 2.1 |
| D1 | E1 | Đã có lời mời đang chờ | ngoại lệ 2.1 ("Nếu đã có lời mời đang chờ giữa hai bên") |
| E1 | F1 | | ngoại lệ 2.1 |
| D1 | D2 | Chưa có lời mời đang chờ | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| D2 | E2 | Đang có quan hệ hợp tác | ngoại lệ 2.2 ("Nếu hai bên đang có quan hệ hợp tác `ACTIVE`") |
| E2 | F2 | | ngoại lệ 2.2 |
| D2 | A3 | Chưa có quan hệ hợp tác | phủ định ngoại lệ 2.2, đi tiếp luồng chính |
| A3 | A4 | | bước 2 sang bước 3 |
| A4 | D3 | | ngoại lệ 4.1 |
| D3 | E3 | Thiếu thông tin người liên hệ | ngoại lệ 4.1 ("Nếu thiếu thông tin người liên hệ") |
| E3 | A4 | | ngoại lệ 4.1 ("quay lại bước 3"); AD-06 |
| D3 | A5 | Đủ thông tin người liên hệ | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A5 | F3 | | kết thúc luồng chính |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a | Admin mở "Lời mời đã gửi", chọn một lời mời `SENT` hoặc `VIEWED` và bấm "Hủy"; hệ thống chuyển lời mời sang `CANCELLED` và thông báo cho NCC | Không vẽ |

## 5. Câu hỏi còn mở

Bốn điểm dưới đây cần người dùng quyết khi duyệt; hiện bảng trên theo cách được nêu đầu tiên.

1. **Tách bước 2.** Bước 2 của đặc tả gồm hai vế "kiểm tra điều kiện gửi" và "hiển thị form". Hai nút quyết định D1, D2 phải đứng giữa hai vế này, nên bước 2 thành hai action A2, A3 (cùng nguồn "bước 2"). Cách này có thể trái AD-26 ("không tách bước"). Cách khác: giữ một action cho bước 2 và đặt D1, D2 ngay sau nó, nhưng khi đó action "hiển thị form" xuất hiện trước khi kiểm tra xong.
2. **Final node ở làn HỆ THỐNG.** Mẫu "Thêm sách" kết thúc bằng một thao tác của người dùng ("Bấm nút Xác nhận"), còn đặc tả UC-13 kết thúc ở bước 4 của hệ thống. Theo AD-24, sơ đồ không thêm action "Bấm Xác nhận", nên F1, F2, F3 nằm ở làn HỆ THỐNG.
3. **Số final node.** Ba luồng kết thúc (ngoại lệ 2.1, ngoại lệ 2.2, bước 4) mỗi luồng một final node (F1, F2, F3), theo AD-05 "mỗi luồng kết thúc ở một nút cuối". Cách khác: dùng chung một final node cho cả ba.
4. **Dòng chữ của bản VP miễn phí.** Ảnh xuất từ Visual Paradigm Community Edition luôn có dòng "Powered By Visual Paradigm Community Edition" ở góc phải dưới. Muốn bỏ thì cần bản VP có giấy phép, hoặc cắt ảnh sau khi xuất. Bạn chọn cách nào?

Ngoài ra: guard của nhánh đi tiếp ("Chưa có lời mời đang chờ", "Chưa có quan hệ hợp tác", "Đủ thông tin người liên hệ") là mệnh đề phủ định của điều kiện ngoại lệ, không có nguyên văn trong đặc tả. Mẫu "Thêm sách" cũng dùng cặp "Hợp lệ" và "Không hợp lệ" theo cách này.

## 6. Kết quả rà ảnh

Rà ngày 15/11/2026 trên ảnh xuất từ Visual Paradigm 18.1 Community Edition.

| Mã | Kết quả |
|---|---|
| AK-01 | Đạt: bước 1 có A1, bước 2 có A2 và A3 (xem câu hỏi 1), bước 3 có A4, bước 4 có A5 |
| AK-02 | Đạt: ngoại lệ 2.1, 2.2, 4.1 có D1, D2, D3; sáu nhánh ra đều có guard |
| AK-03 | Đạt: 15 phần tử và 15 control flow trên sơ đồ, khớp số dòng của bảng mục 2 và 3; luồng 1a có dòng "Không vẽ" |
| AK-04 | Đạt: bốn câu thông báo khớp từng chữ với `uc-specs.md` (so chuỗi) |
| AK-05 | Đạt: một initial node ở làn ADMIN DOANH NGHIỆP; ba luồng kết thúc ở F1, F2, F3 |
| AK-06 | Đạt một phần: hai làn có tiêu đề in hoa, action bo góc nền trắng viền đen, decision trống, mũi tên đầu mở, không tiêu đề, không màu. Khác ảnh mẫu: góc phải dưới có dòng "Powered By Visual Paradigm Community Edition" do bản VP miễn phí tự thêm (câu hỏi 4 ở mục 5) |

Ghi chú kỹ thuật: guard hiển thị bằng tên của control flow (như project VP mẫu của nhóm), nên trên sơ đồ không có dấu ngoặc vuông.
