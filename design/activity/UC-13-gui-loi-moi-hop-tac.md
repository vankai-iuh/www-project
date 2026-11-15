# Activity: UC-13 Gửi lời mời hợp tác

> Sơ đồ thí điểm cho quy tắc `design/activity/drawing-rules.md`. Sau khi người dùng duyệt, sơ đồ này là mẫu chuẩn thứ hai (mục 7 của file quy tắc).
> Nguồn: UC-13 trong `analysis/uc/uc-specs.md` (luồng chính bước 1 đến 4, ngoại lệ 2.1, 2.2, 4.1, luồng thay thế 1a). Soạn ngày 15/11/2026.

| | |
|---|---|
| UC | UC-13 Gửi lời mời hợp tác, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-13-gui-loi-moi-hop-tac.png` (chưa có, xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp` (chưa có) |
| Trạng thái | Chưa vẽ: bảng truy vết đã soạn, chờ khảo sát định dạng XML của VP |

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

Ba điểm dưới đây cần người dùng quyết khi duyệt; hiện bảng trên theo cách được nêu đầu tiên.

1. **Tách bước 2.** Bước 2 của đặc tả gồm hai vế "kiểm tra điều kiện gửi" và "hiển thị form". Hai nút quyết định D1, D2 phải đứng giữa hai vế này, nên bước 2 thành hai action A2, A3 (cùng nguồn "bước 2"). Cách này có thể trái AD-26 ("không tách bước"). Cách khác: giữ một action cho bước 2 và đặt D1, D2 ngay sau nó, nhưng khi đó action "hiển thị form" xuất hiện trước khi kiểm tra xong.
2. **Final node ở làn HỆ THỐNG.** Mẫu "Thêm sách" kết thúc bằng một thao tác của người dùng ("Bấm nút Xác nhận"), còn đặc tả UC-13 kết thúc ở bước 4 của hệ thống. Theo AD-24, sơ đồ không thêm action "Bấm Xác nhận", nên F1, F2, F3 nằm ở làn HỆ THỐNG.
3. **Số final node.** Ba luồng kết thúc (ngoại lệ 2.1, ngoại lệ 2.2, bước 4) mỗi luồng một final node (F1, F2, F3), theo AD-05 "mỗi luồng kết thúc ở một nút cuối". Cách khác: dùng chung một final node cho cả ba.

Ngoài ra: guard của nhánh đi tiếp ("Chưa có lời mời đang chờ", "Chưa có quan hệ hợp tác", "Đủ thông tin người liên hệ") là mệnh đề phủ định của điều kiện ngoại lệ, không có nguyên văn trong đặc tả. Mẫu "Thêm sách" cũng dùng cặp "Hợp lệ" và "Không hợp lệ" theo cách này.

## 6. Kết quả rà ảnh

Chưa có ảnh.
