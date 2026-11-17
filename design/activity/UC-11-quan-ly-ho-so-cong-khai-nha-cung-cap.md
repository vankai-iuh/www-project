# Activity: UC-11 Quản lý hồ sơ công khai nhà cung cấp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-11 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-11 Quản lý hồ sơ công khai nhà cung cấp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-11-quan-ly-ho-so-cong-khai-nha-cung-cap.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-11-quan-ly-ho-so-cong-khai-nha-cung-cap"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-11 activity](UC-11-quan-ly-ho-so-cong-khai-nha-cung-cap.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-11`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Chọn "Hồ sơ công khai". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị form gồm phần thẻ kết quả, phần hồ sơ chi tiết, và các thông tin do hệ thống tự lấy (nhãn xác minh, khoảng giá tham khảo, gói mẫu). Nếu hồ sơ chưa đủ để hiển thị trên trang tìm kiếm, hệ thống liệt kê các mục còn thiếu. | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Cập nhật thông tin hồ sơ và bấm "Xem trước". | bước 3 |
| A4 | Action | HỆ THỐNG | Hiển thị thẻ kết quả và hồ sơ chi tiết đúng như doanh nghiệp sẽ thấy. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Bấm "Lưu". | bước 5 |
| A6 | Action | HỆ THỐNG | Kiểm tra các trường bắt buộc. | bước 6 (vế "kiểm tra") |
| D6_1 | Decision Node | HỆ THỐNG | Thiếu tên hiển thị, khu vực giao, năng lực hoặc chưa chọn ca phục vụ nào? | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả." | ngoại lệ 6.1 |
| D6_2 | Decision Node | HỆ THỐNG | Năng lực tối thiểu lớn hơn năng lực tối đa? | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Năng lực tối thiểu không được lớn hơn năng lực tối đa." | ngoại lệ 6.2 |
| A6_2 | Action | HỆ THỐNG | Lưu hồ sơ và thông báo: "Đã cập nhật hồ sơ công khai." Nếu NCC ở VERIFIED, trang tìm kiếm dùng thông tin mới ngay. | bước 6 (vế còn lại) |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | true | ngoại lệ 6.1 ("Nếu thiếu tên hiển thị, khu vực giao, năng lực hoặc chưa chọn ca phục vụ nào") |
| D6_1 | D6_2 | false | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | true | ngoại lệ 6.2 ("Nếu năng lực tối thiểu lớn hơn năng lực tối đa") |
| D6_2 | A6_2 | false | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| A6_2 | F1 |  | kết thúc luồng chính |
| E6_1 | A3 |  | ngoại lệ 6.1 ("quay lại bước 3") |
| E6_2 | A3 |  | ngoại lệ 6.2 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | Lần gửi xác minh gần nhất ở `NEEDS_INFO` (UC-06). NCC mở "Thông tin pháp lý", xem lý do, sửa thông tin hoặc tải lại giấy tờ, rồi bấm "Gửi xác minh lại". | Không vẽ |
| 1a.2 | Hệ thống kiểm tra dữ liệu như khi đăng ký, lưu thay đổi, tạo lần gửi xác minh mới ở `RESUBMITTED`, giữ NCC ở `PENDING_VERIFICATION`, gửi yêu cầu cho quản trị nền tảng và thông báo: "Đã gửi lại hồ sơ xác minh." Kết thúc use case. | Không vẽ |
| 3a.1 | NCC tải lên giấy chứng nhận ATTP và nhập ngày cấp, ngày hết hạn. | Không vẽ |
| 3a.2 | Hệ thống kiểm tra file và ngày, lưu giấy chứng nhận, hiện nhãn "Có chứng nhận ATTP" nếu còn hạn, rồi quay lại bước 3. | Không vẽ |
| 1a.2.1 | Nếu thiếu thông tin pháp lý, mã số thuế sai định dạng hoặc đã thuộc một NCC khác đã kích hoạt, hoặc file sai loại hay quá dung lượng. Hệ thống đánh dấu trường lỗi, thông báo: "Vui lòng kiểm tra lại các trường được đánh dấu." và quay lại bước 1a.1. | Không vẽ |
| 3a.2.1 | Nếu file sai loại hoặc quá dung lượng. Hệ thống thông báo: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." và quay lại bước 3a.1. | Không vẽ |
| 3a.2.2 | Nếu ngày hết hạn trước ngày cấp. Hệ thống thông báo: "Ngày hết hạn phải sau ngày cấp." và quay lại bước 3a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
