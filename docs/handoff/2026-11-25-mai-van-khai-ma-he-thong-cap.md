# Handoff 2026-11-25, Mai Văn Khai: Q-91 mã món, mã gói do hệ thống cấp

> Tiếp theo `2026-11-25-mai-van-khai-dot-6-thuc-don.md`. Nhánh `review-identity-fields` (từ `main` sau PR #19), chưa commit. Chi tiết ở `docs/progress.md` (mục Q-91).

## Đã làm

- Rà các trường định danh: mã số thuế, mã nhân viên, mã món, mã nhóm món, mã gói do người dùng nhập; số hợp đồng, mã bếp B01, mã nhân viên tạm ADMIN-01, số phiên bản bảng giá do hệ thống sinh.
- Chốt Q-91: mã món dạng M00001 và mã gói dạng G00001, do hệ thống cấp khi lưu theo dãy riêng của từng nhà cung cấp, không sửa, không tái sử dụng; gói chép vào bảng giá giữ mã của gói mẫu; nhóm món bỏ mã, tên nhóm duy nhất không phân biệt hoa thường.
- Tài liệu: Q-91 trong `scenario.md`, BR-25.1, BR-25.6, BR-28.7 và các luồng UC-25, UC-28 trong `uc-specs.md`, dữ liệu mẫu đổi sang mã 5 chữ số, `design/api.md`, ghi chú Q-91 ở `design/ui/UC-25`, `UC-28`, ERD sinh lại.
- Mã: V16 (`supplier_code_counter`, bỏ `dish_category.code`, chỉ mục tên nhóm), `CodeSequence`, sửa service, DTO, repository; frontend bỏ ô nhập mã, hiện "Mã ... được cấp khi lưu." và mã chỉ đọc khi sửa.
- Kiểm tra: backend 228/228; tsc, lint, Vitest 112/112; Playwright toàn bộ 104 đạt, 2 bỏ qua có chủ đích. PostgreSQL máy này chạy cổng 5678, nên chạy E2E với `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform`.

## Vấn đề còn mở

- Đề xuất mã loại bữa đã chốt bằng Q-92: mã đơn bỏ loại bữa, dùng số thứ tự đếm theo hợp đồng và ngày phục vụ (BR-34.9). Mã phiếu thanh toán, số bảng kê và thanh toán bằng mã QR đã chốt bằng Q-93 (UC-22: BR-22.12, BR-22.14, BR-22.16, BR-22.17), làm ở đợt 8.
- Danh mục loại bữa (BR-26.2, BR-26.10) chưa có migration nạp sẵn; cơ sở dữ liệu máy chỉ có dòng Trưa do E2E thêm.
- Đề xuất chuẩn hóa mã nhân viên (chữ hoa, mẫu ký tự, chặn ADMIN-01) chưa làm.
- Sơ đồ Activity UC-25, UC-28 cần vẽ lại trong Visual Paradigm; báo cáo 3.3.2 cần chạy lại `build_uc_section.py`; bản Word kịch bản cần xuất lại.

## Bước tiếp theo

1. Xem diff, commit và mở pull request cho `review-identity-fields`.
2. Vẽ lại Activity UC-25, UC-28; cập nhật báo cáo.
3. `/orchestrate đợt 7`: thêm migration nạp sẵn Sáng, Trưa, Chiều, Tối kèm giờ mẫu (`ON CONFLICT` theo `ux_meal_type_name`); cấp mã đơn theo Q-92 trong giao dịch chốt (đếm đơn của hợp đồng trong ngày rồi cộng 1, ghép như `ContractService.nextNumber` với `%02d`), chỉ mục duy nhất (hợp đồng, ngày phục vụ, số thứ tự); test hai ca ra -01, -02, ca 0 suất không giữ số, đơn hủy giữ số.
