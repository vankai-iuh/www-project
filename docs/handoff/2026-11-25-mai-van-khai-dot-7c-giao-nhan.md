# Handoff 2026-11-25, Mai Văn Khai: đợt 7 lượt 7c, UC-37 giao hàng và UC-38 xác nhận nhận hàng; kiểm tra độc lập đợt 7

> Tiếp theo `2026-11-25-mai-van-khai-dot-7b-dat-mon-chot-don.md`. Nhánh `khai/dot-7-dat-mon`, commit `2463b0d` (7c), `55b8bba` (test sau review), `8bd7e9a`; PR #21 cho cả đợt 7 đã merge vào `main`. Chi tiết ở `docs/progress.md` (mục lượt 7c) và `design/ui/dot-7-dat-mon-giao-nhan.md` mục 11.3.

## Đã làm

- `/orchestrate đợt 7 lượt 7c` (chế độ một phiên) theo thiết kế đã xác nhận `design/ui/dot-7-dat-mon-giao-nhan.md` mục 5, 6, 10.3, 10.4.
- Backend:
  - UC-37, UC-38: `DeliveryService`, `SupplierOrderController` (`/api/supplier/orders/**`: danh sách theo ngày kèm đơn tồn, chi tiết, `dispatch`, `deliver`, `complete`), `CompanyOrderController` (`/api/company/orders/**`: danh sách, chi tiết, `receive`). Mọi thao tác khóa dòng `meal_order` rồi kiểm trạng thái; đơn của tổ chức khác trả 404. Xác nhận được đơn `DELIVERING` (luồng 1a, BR-38.2); giá trị đơn bằng số nhận nhân đơn giá (BR-38.4); chu kỳ Ngày hiện "Chờ doanh nghiệp thanh toán trước khi bàn giao" (BR-37.7).
  - BR-37.9: `ScheduledJobs.remindOverdueOrders` từ 08:00, mỗi người nhận một email tổng hợp mỗi ngày.
  - `MealOrder` ánh xạ các cột giao nhận có từ V1, V18; enum `OrderCompletedBy`.
  - V19: bỏ chỉ mục duy nhất toàn hệ thống trên mã đơn. Lỗi của lượt 7b do E2E 7c tìm ra: số hợp đồng chỉ duy nhất trong một nhà cung cấp (V14) nên nhà cung cấp thứ hai cùng số hợp đồng không chốt được đơn (BR-34.9, Q-92). Có test trong `OrderCloseTests`.
  - Backlog 7b đã sửa: khóa dòng nhân viên khi hủy lượt đặt lúc vô hiệu hóa và kiểm lại tài khoản trong `BookingService.lockEmployee` (BR-04.7); `dishIds` tối đa 50; thẻ ngày dùng nút `aria-pressed`.
- Frontend: `/supplier/orders`, `/supplier/orders/:id` (phiếu giao nhận cho điện thoại), `/company/orders`, `/company/orders/:id`; `features/order/api/orders.ts`, `order-rules.ts`, `components/order-list.tsx`, `order-detail.tsx`, `app/routes/orders-page.tsx` (dùng chung hai bên, ngày qua `?date=`).
- Kiểm tra: backend 281/281; `tsc`, lint, Vitest 127/127, build đạt; Playwright 110 đạt, 2 bỏ qua có chủ đích; đã xem ảnh bốn trang mới ở 375 x 812 và 1280 x 800. Ma trận T7-50 đến T7-73 đủ test.
- Kiểm tra độc lập cho cả 7b và 7c: `qa-reviewer` APPROVED, `security-reviewer` PASS, không có lỗi Critical, Major hay lỗi bảo mật cần sửa. Bổ sung test còn thiếu: nhà cung cấp khác gọi `/deliver`, `/complete` nhận 404; nhân viên khác cùng doanh nghiệp đổi, hủy lượt đặt nhận 404 (chạy lại `DeliveryTests`, `BookingTests` 33/33, chưa chạy lại toàn bộ backend sau lần này).
- Mở PR #21 cho cả đợt 7; PR đã merge.

## File thay đổi

- `development/backend`: `V19__order_code_per_supplier.sql`, `entity/order/{MealOrder,OrderLine,OrderCompletedBy}`, `repository/order/MealOrderRepository`, `repository/account/UserAccountRepository` (`statusOf`), `dto/order/{OrderViews,BookingResults}`, `service/order/{DeliveryService,BookingService}`, `service/account/EmployeeService`, `controller/order/{SupplierOrderController,CompanyOrderController}`, `scheduler/ScheduledJobs`; test `menu/DeliveryTests` (mới), `BookingTests`, `OrderCloseTests`.
- `development/frontend`: các file `src/features/order/**` nêu trên, `app/routes/orders-page.tsx`, `router.tsx`, `lib/format.ts` (`formatTime`), `employee-menu-view.tsx`, `schema.d.ts`; E2E `delivery.spec.ts` (mới), `db.ts` (`closeShiftNow`, `setBillingCycle`), `menu-helpers.ts` (`publishedWeek` chuyển vào), `employee-menu.spec.ts`, `responsive.spec.ts`.
- Tài liệu: `design/ui/dot-7-dat-mon-giao-nhan.md` (11.3), `design/api.md`, `design/ui/sitemap-va-phan-quyen.md` (đường dẫn phiếu giao nhận thành `/supplier/orders/:id`), `analysis/use-cases.md`, `docs/backlog-loi-nho.md`, `docs/progress.md`, `docs/STATUS.md`.

## Quyết định mới

- Không có ADR mới. Chỗ mã làm khác hoặc bổ sung thiết kế ghi ở mục 11.3 (câu đề xuất, V19, `lineId` không thuộc đơn trả 400, đơn tồn chỉ trả kèm khi xem hôm nay).

## Vấn đề còn mở

- Không có Q-xx mới.
- Backlog 7c (`docs/backlog-loi-nho.md`, 9 dòng): tác vụ chốt đơn chưa kiểm trạng thái hợp đồng (làm cùng UC-21, BR-32.12); `lines` tối đa 50 dòng suất; hộp thoại đặt món trống khi ca không còn món; email nhắc đơn tồn chỉ có mã đơn (có thể trùng giữa hai nhà cung cấp); nhắc đơn tồn quét lại mỗi phút sau 08:00; nút "Đánh dấu hoàn thành" không tự bật khi qua mốc 2 giờ; E2E T7-56 chỉ kiểm nút tắt; mã đơn ngắt giữa chuỗi trên điện thoại; thiếu test trạng thái đang tải, lỗi, responsive hai trang chi tiết.
- Còn từ 7b: truy vấn N+1 ở thực đơn nhân viên và đo hiệu năng NFR-04 (bỏ qua theo yêu cầu); ảnh Class Diagram chưa sinh lại.
- Hướng dẫn tự code còn nợ UC-32, UC-34, UC-37, UC-38 (cùng các UC nợ từ đợt 4 đến 6).
- Môi trường: Maven, `gen:api`, Playwright, `git push`, `gh` phải chạy ngoài sandbox; Maven cần `JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home`; E2E cần `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform`.
- `.claude/settings.json` có thay đổi không thuộc phiên này, chưa commit.

## Bước tiếp theo (cho người kế tiếp)

1. `git checkout main && git pull`; commit file handoff này và `docs/STATUS.md`, `docs/progress.md` (đang nằm trên nhánh đã merge, chưa commit).
2. Phiên mới: `/start`, rồi `/orchestrate đợt 8`: UC-22 bảng kê và thanh toán theo Q-93 (danh mục ngân hàng kèm mã BIN, VietQR, mã phiếu PM, số bảng kê BK, chế độ demo); bảng kê của đơn chu kỳ Ngày (BR-37.7, BR-38.6) nối vào đơn `COMPLETED` của đợt 7.
3. Khi làm UC-21: xử lý dòng backlog về chốt đơn của hợp đồng bị hủy.
