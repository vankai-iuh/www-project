# Handoff 2026-11-25, Mai Văn Khai: đợt 7 lượt 7b, UC-32 đặt món và UC-34 chốt đơn (chế độ một phiên)

> Tiếp theo `2026-11-25-mai-van-khai-ma-he-thong-cap.md` (lượt 7a không có handoff riêng, xem `docs/progress.md`). Nhánh `khai/dot-7-dat-mon`, commit `19dfee4` (7a) và `298c05f` (7b), chưa push. Chi tiết ở `docs/progress.md` (mục lượt 7b) và `design/ui/dot-7-dat-mon-giao-nhan.md` mục 11.2.

## Đã làm

- `/orchestrate đợt 7 lượt 7b` theo thiết kế đã xác nhận `design/ui/dot-7-dat-mon-giao-nhan.md` mục 3, 4, 10.1, 10.2.
- Backend:
  - V18 `V18__meal_registration_and_order.sql`: lượt đặt có `service_date`, `meal_type_id`, `updated_at`, chỉ mục duy nhất `ux_meal_registration_one_per_meal` trên lượt chưa hủy (BR-32.4, Q-83); đơn có `seq_no`, bản sao giao hàng (`receiver_name`, `receiver_phone`, `delivery_instruction`, thêm so với mục 10.1), các cột của UC-37, UC-38, ba chỉ mục duy nhất (BR-34.2, BR-34.9, Q-92); `order_line.line_type`.
  - UC-32: `BookingService`, `EmployeeMenuController` (`GET /api/employee/menu`, `POST, PUT, DELETE /api/employee/bookings`), `SecurityConfig` thêm `/api/employee/**` cho `EMPLOYEE`. Khóa dòng `employee` rồi `shift_day`, đọc giờ server sau khi có khóa.
  - UC-34: `OrderCloseService`, `ScheduledJobs.closeShifts` (quét mỗi phút, mỗi ngày của ca một giao dịch, cờ chốt trước khi đọc lượt đặt, dòng suất và dòng món lưu bản sao, đơn giá theo bản chép gói của lượt đặt, email chốt và email 0 suất).
  - BR-04.7: `EmployeeService.cancelOpenBookings` hủy lượt `PLACED`.
- Frontend: trang `/employee/menu` (`src/features/order`, `app/routes/employee/menu-page.tsx`), Admin doanh nghiệp vào qua mục "Đặt món"; `schema.d.ts` sinh lại.
- Kiểm tra: backend 268/268; `tsc`, lint, Vitest 117/117, build đạt; Playwright toàn bộ 108 đạt, 2 bỏ qua có chủ đích; xem ảnh `/employee/menu` ở hai cỡ màn hình. Mọi mã ca T7-13, T7-20 đến T7-35, T7-40 đến T7-47, T7-70, T7-71 có test. Tự kiểm QA không lỗi Critical, Major; Security PASS.

## File thay đổi

- `development/backend`: V18, `entity|repository|dto|service|controller/order/**`, `SecurityConfig`, `ScheduledJobs`, `EmployeeService`, `MenuScheduleService` (`notifyParties` thành public), `ShiftDay` (`markClosed`), `DeliveryAddress` (`fullText`), `EmployeeRepository` (`findForUpdate`), `ShiftDayRepository` (`findDueToClose`, `findForCompany`); test `menu/OrderFixture`, `BookingTests`, `OrderCloseTests`, sửa `DishBankTests` theo V18.
- `development/frontend`: `src/features/order/**`, `app/routes/employee/menu-page.tsx`, `router.tsx`, `schema.d.ts`, `e2e/employee-menu.spec.ts`, `e2e/menu-helpers.ts` (`confirmedContract` nhận thời hạn hợp đồng), `e2e/responsive.spec.ts`.
- Tài liệu: `design/ui/dot-7-dat-mon-giao-nhan.md` (mục 11.2), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD 0 và 4, `design/review/2026-11-16-kiem-tra-so-do.md`, `analysis/glossary.md` (loại dòng đơn, bên hoàn thành), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md`, `docs/progress.md`, `docs/STATUS.md`.

## Quyết định mới

- Không có ADR mới. Chỗ mã làm khác thiết kế ghi ở mục 11.2: tình trạng "Chưa mở" tính tới giờ đóng (tránh hiện "Đã đóng" trong khoảng tác vụ mở ca chưa chạy), khóa dòng nhân viên, câu đề xuất "Gói hoặc phần đã chọn không còn trong thực đơn của ca.", lượt đặt lưu cả món đi kèm.

## Vấn đề còn mở

- Không có Q-xx mới.
- Kiểm hiệu năng NFR-04 (BR-32.11) bỏ qua theo yêu cầu ngày 25/11, thiết kế chưa ghi lý do; nên ghi một câu lý do vào thiết kế đợt 7.
- Năm mục backlog của 7b: lượt đặt sót khi vô hiệu hóa nhân viên đúng lúc đang đặt, `dishIds` không giới hạn, thẻ ngày thiếu `tabpanel`, truy vấn N+1 ở thực đơn nhân viên, ảnh Class Diagram chưa sinh lại.
- Kiểm tra sơ đồ Activity còn 3 mục chưa đạt (UC-22, UC-25, UC-28) do Q-91, Q-93, nợ cũ.
- Sandbox của Claude Code chặn kết nối tới localhost: `npm run gen:api` và `npm run e2e` phải chạy ngoài sandbox (hoặc chỉnh bằng `/sandbox`).
- `.claude/settings.json` có thay đổi không thuộc phiên này, chưa commit.
- Kiểm tra của 7b không độc lập; `qa-reviewer`, `security-reviewer` chưa chạy.

## Bước tiếp theo (cho người kế tiếp)

1. Xem diff `298c05f`, push nhánh (`git push -u origin khai/dot-7-dat-mon`).
2. Phiên mới: `/start`, rồi `/orchestrate đợt 7 lượt 7c`: UC-37 giao hàng, UC-38 xác nhận nhận hàng, nhắc đơn tồn hằng ngày, T7-50 đến T7-73; ánh xạ thêm các cột giao nhận của `MealOrder` đã có trong V18.
3. Sau 7c: chạy `qa-reviewer` và `security-reviewer` cho cả 7b và 7c, sửa một vòng, mở một pull request cho cả đợt 7.
