# Thiết kế giao diện: UC-11 Quản lý hồ sơ công khai nhà cung cấp

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Viết ngày 20/11/2026 theo đặc tả UC-11, `analysis/scenario.md` GĐ2 (thẻ kết quả, hồ sơ chi tiết) và hợp đồng API chốt khi chạy `/orchestrate UC-11`. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt cả sáu mục ở mục 8 như đề xuất.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Hồ sơ công khai | `/supplier/profile` | `SUPPLIER_ADMIN` | UC-11 bước 1 đến 6; luồng 3a |
| Thông tin pháp lý | `/supplier/profile/legal` | `SUPPLIER_ADMIN` | UC-11 luồng 1a |
| Tổng quan nhà cung cấp (đã có) | `/supplier` | `SUPPLIER_ADMIN` | Thêm ô trạng thái xác minh và liên kết tới hồ sơ (sitemap mục 5.3) |

Trang tìm kiếm và hồ sơ công khai cho doanh nghiệp, khách thuộc UC-12; UC-11 làm sẵn component `SupplierProfileView` dùng chung cho "Xem trước" và cho UC-12.

## 2. Luồng thao tác

Luồng chính:

1. Nhà cung cấp bấm menu "Hồ sơ".
2. Đầu trang là khung trạng thái xác minh:
   - Chờ xét (`SUBMITTED`, `RESUBMITTED`): "Hồ sơ đang chờ quản trị nền tảng xác minh."
   - Cần bổ sung (`NEEDS_INFO`): lý do của quản trị và nút "Bổ sung thông tin pháp lý" tới `/supplier/profile/legal`.
   - Đã xác minh: nhãn "Đã xác minh" và ngày xác minh.
3. Khi hồ sơ chưa đủ để hiện trên trang tìm kiếm (BR-11.11), khung cảnh báo liệt kê mục còn thiếu: Tên hiển thị, Khu vực giao, Năng lực, Ca phục vụ.
4. Biểu mẫu chia nhóm (mục 4). Phần do hệ thống lấy (nhãn xác minh, khoảng giá tham khảo, gói mẫu, nhãn ATTP) hiện chỉ đọc.
5. Bấm "Xem trước": hộp thoại hiện thẻ kết quả và hồ sơ chi tiết bằng dữ liệu đang nhập, chưa lưu (bước 4).
6. Bấm "Lưu": thành công thì thông báo ngắn "Đã cập nhật hồ sơ công khai." (bước 6); danh sách mục còn thiếu cập nhật theo dữ liệu mới.

Ảnh đại diện, ảnh thực đơn mẫu và giấy chứng nhận an toàn thực phẩm lưu ngay khi tải lên, không chờ nút "Lưu" (mỗi loại có API riêng).

Luồng 3a: ở nhóm "Chất lượng", bấm "Tải giấy chứng nhận", hộp thoại có ô file, ngày cấp, ngày hết hạn, nút "Lưu giấy chứng nhận". Thành công: thông báo ngắn "Đã cập nhật giấy chứng nhận an toàn thực phẩm.", nhãn "Có chứng nhận ATTP" hiện nếu ngày hết hạn từ hôm nay trở đi.

Luồng 1a (trang Thông tin pháp lý): chỉ sửa được khi lần gửi gần nhất ở `NEEDS_INFO`. Hiện lý do bị từ chối, ô Tên pháp lý, Mã số thuế, ô file Giấy chứng nhận đăng ký kinh doanh (tùy chọn; để trống thì dùng lại file của lần gửi trước), nút "Gửi xác minh lại". Thành công: thông báo ngắn "Đã gửi lại hồ sơ xác minh.", quay về `/supplier/profile`, khung trạng thái chuyển "chờ xét". Các trạng thái khác: trang chỉ đọc, ghi "Muốn đổi tên pháp lý hoặc mã số thuế, vui lòng liên hệ quản trị nền tảng." (BR-11.7).

Ngoại lệ:

| Ngoại lệ | Câu thông báo | Hiển thị |
|---|---|---|
| 6.1 Thiếu tên hiển thị, khu vực giao, năng lực hoặc ca phục vụ | "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả." | Câu chung dưới biểu mẫu; ô thiếu viền đỏ kèm câu riêng (mục 5) |
| 6.2 Năng lực tối thiểu lớn hơn tối đa | "Năng lực tối thiểu không được lớn hơn năng lực tối đa." | Dưới ô Năng lực tối thiểu |
| 3a.2.1 File sai loại hoặc quá 5 MB | "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." | Dưới ô file trong hộp thoại |
| 3a.2.2 Ngày hết hạn không sau ngày cấp | "Ngày hết hạn phải sau ngày cấp." | Dưới ô Ngày hết hạn |
| 1a.2.1 Thiếu, sai định dạng, mã số thuế đã thuộc nhà cung cấp khác, file sai | "Vui lòng kiểm tra lại các trường được đánh dấu." | Câu chung; ô sai viền đỏ kèm câu riêng |
| Lần gửi gần nhất không còn ở `NEEDS_INFO` khi bấm gửi lại | "Trạng thái đã thay đổi, vui lòng tải lại." (NFR-14) | Thông báo lỗi, tải lại trang |
| Ảnh sai loại hoặc quá 5 MB | "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB." | Dưới ô ảnh |
| Quá 10 ảnh thực đơn mẫu | "Tối đa 10 ảnh thực đơn mẫu." | Dưới nhóm ảnh |

## 3. Bố cục

```
Máy tính (1280)
+--------------------------------------------------------------+
| Hồ sơ công khai                            [Xem trước] [Lưu] |
| [ Đã xác minh · 20/11/2026 ]  hoặc khung Cần bổ sung + nút    |
| [ Hồ sơ chưa hiện trên trang tìm kiếm. Còn thiếu: Khu vực      |
|   giao, Ca phục vụ. ]                                         |
| +-------------------------+ +-------------------------------+ |
| | Thẻ kết quả             | | Hồ sơ chi tiết                | |
| | (ảnh) Tên hiển thị      | | Liên hệ công việc             | |
| | Khu vực giao (chọn)     | | Sản lượng (suất/ngày)         | |
| | Năng lực tối thiểu–tối đa | Thời gian chuẩn bị đơn (giờ)  | |
| | Loại hình: [x] Có mặn   | | Ảnh thực đơn mẫu (lưới)       | |
| |            [x] Có chay  | +-------------------------------+ |
| | Ca phục vụ: [Sáng][Trưa]| | Bếp B01: tên, số nhà và đường,| |
| | Khoảng giá: Chưa có giá | |   Tỉnh/Thành phố, Phường/Xã   | |
| |   tham khảo (chỉ đọc)   | +-------------------------------+ |
| +-------------------------+ | Chất lượng: nhãn ATTP, giấy,  | |
|                             |   [Tải giấy chứng nhận]       | |
|                             +-------------------------------+ |
+--------------------------------------------------------------+
```

- Điện thoại: một cột, các nhóm xếp dọc; "Xem trước" và "Lưu" nằm ở cuối trang, rộng hết hàng, "Lưu" ở trên.
- Khu vực giao: nút "Chọn khu vực giao" mở hộp thoại: chọn Tỉnh/Thành phố, ô tìm theo tên, danh sách Phường/Xã có ô đánh dấu; các mục đã chọn hiện thành thẻ nhỏ có nút bỏ dưới nút mở. Chọn được nhiều tỉnh.
- Ca phục vụ: các nút bật tắt theo danh mục loại bữa (`GET /api/public/meal-types`).
- Loại hình: hai ô đánh dấu "Có mặn", "Có chay".
- Ảnh đại diện: ô vuông 96 px, nút "Đổi ảnh". Ảnh thực đơn mẫu: lưới ô vuông, mỗi ô có nút xóa, ô cuối "Thêm ảnh".
- Khoảng giá và gói mẫu: chỉ đọc, hiện "Chưa có giá tham khảo" và "Chưa có gói mẫu" cho tới khi có UC-16, UC-28; luôn kèm ghi chú "Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận." (BR-11.3).
- Xem trước: hộp thoại rộng, trên cùng là thẻ kết quả, dưới là hồ sơ chi tiết, dùng `SupplierProfileView`.
- Component cần thêm: `checkbox` (`npx shadcn@latest add checkbox`).

## 4. Biểu mẫu

| Nhóm | Ô | Kiểu nhập | Kiểm |
|---|---|---|---|
| Thẻ kết quả | Tên hiển thị | Chữ, tối đa 255 | Bắt buộc: "Vui lòng nhập tên hiển thị." |
| | Khu vực giao | Chọn nhiều Phường/Xã | Ít nhất một: "Vui lòng chọn khu vực giao." |
| | Năng lực tối thiểu, tối đa (suất/ngày) | Số nguyên dương | Bắt buộc: "Vui lòng nhập năng lực."; lớn hơn 0: "Năng lực phải lớn hơn 0."; câu 6.2 |
| | Loại hình | Hai ô đánh dấu | Không bắt buộc |
| | Ca phục vụ | Chọn nhiều loại bữa | Ít nhất một: "Vui lòng chọn ít nhất một ca phục vụ." |
| Hồ sơ chi tiết | Liên hệ công việc | Chữ, tối đa 255 (vd "Anh Tâm · 0909 123 456 · tam@phucloc.vn") | Không bắt buộc |
| | Sản lượng (suất/ngày) | Số nguyên dương | Không bắt buộc |
| | Thời gian cần để chuẩn bị đơn (giờ) | Số nguyên dương | Không bắt buộc |
| Bếp B01 | Tên bếp | Chữ, tối đa 255 | Không bắt buộc |
| | Số nhà và đường, Tỉnh/Thành phố, Phường/Xã | Như UC-02 | Bắt buộc, câu như UC-02 |
| Pháp lý (trang riêng) | Tên pháp lý, Mã số thuế | Như UC-02 | Như UC-02; mã số thuế đã thuộc nhà cung cấp khác: "Mã số thuế đã được đăng ký." |

## 5. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải | "Đang tải…" |
| Lỗi tải | Câu lỗi trong ô nền đỏ nhạt |
| Hồ sơ mới (sau đăng ký) | Các ô trống, khung cảnh báo liệt kê đủ bốn mục còn thiếu |
| Đang lưu, đang tải ảnh, đang gửi lại | Nút tương ứng bị khóa |
| Chưa có ảnh đại diện | Ô vuông nền xám có chữ cái đầu của tên hiển thị |

## 6. Trang tổng quan nhà cung cấp

Thay câu "Chưa có việc cần làm." bằng ô "Trạng thái xác minh" (chờ xét, cần bổ sung kèm nút, đã xác minh) và, khi hồ sơ chưa đủ, ô "Hoàn thiện hồ sơ để hiện trên trang tìm kiếm" dẫn tới `/supplier/profile`.

## 7. Kiểm thử giao diện

- Vitest: thiếu từng trường bắt buộc hiện đúng câu; câu 6.2; danh sách mục còn thiếu; nhãn ATTP theo ngày hết hạn (hôm qua không có, hôm nay có); trang pháp lý chỉ đọc khi không ở `NEEDS_INFO`.
- Playwright (hai cỡ màn hình): nhà cung cấp mới đăng ký đăng nhập, thấy bốn mục còn thiếu, điền đủ và lưu, mục còn thiếu biến mất; xem trước hiện tên hiển thị; tải giấy an toàn thực phẩm; quản trị từ chối rồi nhà cung cấp gửi xác minh lại và quay về trạng thái chờ xét. Thêm `/supplier/profile`, `/supplier/profile/legal` vào `responsive.spec.ts`.

## 8. Đã chốt (20/11/2026)

1. Lưu hồ sơ bị chặn khi chưa đủ bốn trường bắt buộc (bước 6 và ngoại lệ 6.1), nên nhà cung cấp phải điền đủ một lần mới lưu được; ảnh và giấy chứng nhận lưu riêng ngay khi tải lên.
2. Nghĩa và kiểu của hai trường chưa rõ trong đặc tả: "Sản lượng" là số suất trung bình đang phục vụ mỗi ngày (số nguyên, tùy chọn); "Thời gian cần để chuẩn bị đơn" tính bằng giờ (số nguyên, tùy chọn). "Liên hệ công việc" là một ô chữ tự do.
3. Ảnh đại diện và ảnh thực đơn mẫu: JPG, PNG, tối đa 5 MB, tối đa 10 ảnh thực đơn mẫu; câu "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.", "Tối đa 10 ảnh thực đơn mẫu.".
4. Gửi xác minh lại: file giấy chứng nhận đăng ký kinh doanh tùy chọn, để trống thì dùng lại file của lần gửi trước; báo quản trị bằng email như UC-02.
5. Các câu mới: "Vui lòng nhập tên hiển thị.", "Vui lòng chọn khu vực giao.", "Vui lòng nhập năng lực.", "Năng lực phải lớn hơn 0.", "Vui lòng chọn ít nhất một ca phục vụ.", "Mã số thuế đã được đăng ký.", "Đã cập nhật giấy chứng nhận an toàn thực phẩm.", "Đã cập nhật ảnh đại diện.", và các câu ở khung trạng thái (mục 2).
6. Khoảng giá và gói mẫu hiện "Chưa có giá tham khảo", "Chưa có gói mẫu" cho tới UC-16, UC-28.
