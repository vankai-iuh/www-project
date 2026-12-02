# Nhật ký tiến độ

> Mỗi lần thay đổi tài liệu hoặc code thì thêm **một mục ở đầu file**. File này là "ảnh chụp" tiến độ theo thời gian; trạng thái hiện tại xem `docs/STATUS.md`.
> Mẫu: `## YYYY-MM-DD HH:MM — <người> — <tóm tắt>` · Nội dung · Mã liên quan · File · Tiến độ.

## 2026-12-03, Mai Văn Khai và Claude: README gốc và viết lại README của development

- Nội dung: thêm `README.md` ở thư mục gốc (giới thiệu đề tài, thành viên, bảng điều hướng tới `analysis/`, `design/`, `development/`, `docs/`, tài liệu theo nhu cầu, chạy nhanh, quy ước). Viết lại `development/README.md` như mã nguồn chính thức của nhóm: bỏ cách gọi "dự án tham khảo" và nhật ký chạy thử ngày 19/11, thay bằng chức năng theo module, công nghệ, cấu trúc, cài đặt, dữ liệu demo, kiểm thử và lưu ý khi chạy. Thêm hai mục tùy chọn: tìm kiếm ngữ nghĩa bằng AI (Ollama `bge-m3`, `qwen3:8b`, Qdrant, cách cài, đồng bộ vector, tự quay về tìm kiếm thường) và mở truy cập từ bên ngoài bằng ngrok (chuyển tiếp cổng 5173, `app.mail.link-base-url`, lưu ý bảo mật).
- Mã liên quan: ADR-004, ADR-009.
- File: `README.md` (mới), `development/README.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-03, Mai Văn Khai và Claude: thêm bản báo cáo đặc tả hoàn chỉnh

- Nội dung: thêm bản báo cáo đặc tả hệ thống hoàn chỉnh của nhóm (bản final, khoảng 14 MB) vào `analysis/report/`, đặt cạnh bản làm việc `DacTaHeThong - Nhom 14.docx`.
- Mã liên quan: không có.
- File: `analysis/report/DacTaHeThong - Nhom 14 (final).docx` (mới).
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: sửa lỗi nút Lưu thực đơn phục vụ không phản hồi

- Nội dung: khi thêm thực đơn phục vụ (thiết lập khung), chọn gói rồi bỏ trống món mặc định ở một dòng cơ cấu món, bấm Lưu không gửi yêu cầu và không có thông báo. Nguyên nhân: ô món mặc định chưa chạm tới có giá trị `undefined`, lược đồ Zod chỉ nhận chuỗi nên bước kiểm báo lỗi ở ô không hiển thị lỗi. Lỗi xảy ra với mọi gói mới chọn (ví dụ gói của bảng giá có hiệu lực 07/12/2026), không riêng gói chưa tới ngày hiệu lực; backend không đổi. Sửa: lược đồ nhận `undefined` và bỏ dòng không có món khi gửi; lỗi chung từ máy chủ hiện thêm thông báo nổi vì khung lỗi ở đầu biểu mẫu có thể nằm ngoài màn hình. Thêm test tái hiện (thất bại trước khi sửa, đạt sau khi sửa). Vitest 154/154, `tsc -b`, ESLint qua.
- Mã liên quan: UC-27, BR-27.5, BR-27.7.
- File: `development/frontend/src/features/menu/shift-schema.ts`, `serving-menu-form.tsx`, `serving-menu-form.test.tsx` (mới).
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: hồ sơ nhà cung cấp trong trang xác minh

- Nội dung: trang chi tiết xác minh của quản trị nền tảng thêm mục "Hồ sơ nhà cung cấp" dùng chung thành phần với "Xem trước hồ sơ" (UC-11): ảnh đại diện, khu vực giao, năng lực, loại hình, ca phục vụ, khoảng giá, bếp, liên hệ công việc, sản lượng, thời gian chuẩn bị, chứng nhận an toàn thực phẩm, ảnh thực đơn mẫu, gói suất mẫu. Thêm API `GET /api/admin/supplier-verifications/{supplierId}/profile`, `/avatar`, `/menu-photos/{photoId}` (dựng hồ sơ bằng cùng mã với hồ sơ công khai nhưng bỏ điều kiện công khai). `PublicSupplierProfile` thêm `servesSavory`. Kiểm thử: `SupplierVerificationTests` 16/16 (thêm test hồ sơ, ảnh, phân quyền), `SupplierSearchTests` 13/13, `InvitationTests` 12/12, `SupplierSemanticSearchTests` 7/7, Vitest 153/153, `tsc -b`, ESLint qua; chưa xem giao diện trên trình duyệt, E2E chưa chạy.
- Mã liên quan: UC-06, UC-11, UC-12.
- File: `SupplierSearchService.java`, `SupplierVerificationController.java`, `PublicSupplierProfile.java`, `SupplierVerificationTests.java`; `supplier-verification.ts`, `verification-detail-view.tsx`, `verification-image.tsx` (mới), `supplier-verification-detail-page.tsx`, `schema.d.ts` (sửa tay); `design/api.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: trang Nhà cung cấp của quản trị nền tảng

- Nội dung: mục menu "Xác minh nhà cung cấp" đổi thành "Nhà cung cấp" (`/admin/suppliers`). Trang có hai tab: "Danh sách" hiện mọi nhà cung cấp như trang Doanh nghiệp (tìm theo tên hoặc mã số thuế, lọc Chờ xác minh hoặc Đã xác minh, cột ngày xác minh, bấm dòng mở hồ sơ và lịch sử xác minh), và "Xác minh nhà cung cấp" giữ đường dẫn cũ `/admin/supplier-verifications` với hàng chờ xác minh như trước. Thêm API `GET /api/admin/suppliers?q=&status=`. Thẻ "Nhà cung cấp đã xác minh" ở trang tổng quan mở danh sách lọc Đã xác minh. Kiểm thử: `SupplierVerificationTests` 15/15 (thêm test tìm, lọc và phân quyền của API mới), Vitest 153/153, `tsc -b`, ESLint qua; E2E chưa chạy.
- Mã liên quan: UC-06.
- File: `AdminSupplierController.java`, `AdminSupplierRow.java`, `SupplierVerificationService.java`, `SupplierRepository.java`, `CompanyLockService.java`, `SupplierVerificationTests.java`; `admin/suppliers-page.tsx` (đổi tên từ `supplier-verifications-page.tsx`), `supplier-list.tsx`, `admin-suppliers.ts`, `router.tsx`, `navigation.ts`, `dashboard-page.tsx`, `supplier-verification-detail-page.tsx`, `schema.d.ts` (sửa tay), `e2e/responsive.spec.ts`; `design/api.md`.

## 2026-12-02, Hà Chí Thanh và Claude: kiểm tra toàn bộ trên main trước buổi demo 03/12

- Nội dung: chạy lại toàn bộ kiểm thử trên `main` sau khi gộp bốn nhóm của đợt rà soát, với backend đóng gói lại từ `main` và môi trường bật bằng `Run-local.ps1`. Backend 408/408 đạt; frontend `tsc -b`, `eslint` sạch, vitest 192/192, `vite build` thành công; e2e toàn bộ (desktop và mobile) 120 đạt, 2 bỏ qua có chủ đích, 8 lỗi. Cả 8 lỗi do kiểm thử tìm kiếm vẫn dùng nhãn cũ "Tên nhà cung cấp" trong khi trang tìm kiếm đã đổi thành "Tên hoặc nhu cầu"; sửa nhãn trong `e2e/supplier-search.spec.ts` và `e2e/portal.spec.ts` thì 10/10 đạt, không có lỗi ứng dụng.
- Mã liên quan: UC-12.
- File: `development/frontend/e2e/supplier-search.spec.ts`, `development/frontend/e2e/portal.spec.ts`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Hà Chí Thanh và Claude: gia cố backend nhân viên, lưu file, hợp đồng (nhóm 4 của đợt rà soát)

- Nội dung: (1) Thêm cùng lúc nhiều nhân viên vào cùng một phòng ban mới làm một số yêu cầu lỗi do trùng chỉ mục `ux_department_company_name`; nay tạo phòng ban bằng câu chèn bỏ qua khi trùng rồi đọc lại. (2) "Kích hoạt lại" và "Gửi lại email đặt mật khẩu" khóa dòng doanh nghiệp như "Vô hiệu hóa": bấm hai lần cùng lúc chỉ thành công một lần và chỉ còn một link dùng được. Hai lỗi (1), (2) được tái hiện bằng `EmployeeConcurrencyTests` trước khi sửa. Mục "link đặt mật khẩu dùng được hai lần" trong bản rà soát là sai: truy vấn token đã khóa dòng (`PESSIMISTIC_WRITE`), không cần sửa. (3) Đọc file đính kèm email qua `FileStorage.read`, `FileStorage.resolve` chuyển thành riêng tư: khi đổi nơi lưu sang S3 hoặc Cloudinary chỉ cần sửa `FileStorage`. (4) Tách phần kiểm dữ liệu hợp đồng khi lưu và gửi thành `ContractValidator` (không đổi hành vi, câu thông báo), `ContractService` còn 644 dòng. (5) Thêm kiểm thử cấp số hợp đồng khi năm hợp đồng được tạo cùng lúc (BR-18.9); xác nhận bảng giá và xác nhận, thu hồi hợp đồng cùng lúc đã có kiểm thử từ trước. (6) Cấu hình Vite dùng `import.meta.dirname` thay `__dirname`, hết cảnh báo khi chạy Vite và Vitest. Kiểm tra: backend 408/408 đạt (thêm 7); frontend `tsc -b`, `eslint` sạch, vitest 192/192, `vite build` thành công. Chưa chạy e2e với backend mới vì máy chủ backend đang chạy là bản đóng gói dùng cho demo.
- Mã liên quan: UC-04, UC-18, BR-04.9, BR-04.13, BR-18.9.
- File: `development/backend/src/main/java/www/n14/service/account/EmployeeService.java`, `repository/account/DepartmentRepository.java`, `file/FileStorage.java`, `scheduler/OutboxSender.java`, `service/contract/ContractService.java`, `service/contract/ContractValidator.java` (mới); kiểm thử `account/EmployeeConcurrencyTests.java` (mới), `file/FileStorageReadTests.java` (mới), `contract/ContractTests.java`; `development/frontend/vite.config.ts`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Hà Chí Thanh và Claude: sửa lỗi giao diện quản lý nhân viên (nhóm 3 của đợt rà soát)

- Nội dung: (1) "Gửi lại email đặt mật khẩu" chạy ngay không qua hộp xác nhận nên bấm lặp được và gửi nhiều thư; nay mục menu của dòng đó bị khóa và hiện "Đang gửi lại email…" cho tới khi xong. (2) Lọc theo phòng ban không có nhân viên thì trang báo sai "Chưa có nhân viên nào."; nay báo "Không có nhân viên phù hợp." khi đang lọc hoặc tìm kiếm. (3) Lỗi tải danh sách phòng ban trước đây bị bỏ qua (ô lọc chỉ còn "Tất cả"); nay hiện câu lỗi kèm nút Thử lại. (4) Hộp thoại thêm, sửa nhân viên đóng được bằng Esc, bấm ra ngoài hoặc nút Hủy khi đang lưu, làm mất câu lỗi của lần lưu; nay khóa trong lúc lưu. Tách bảng (máy tính) và thẻ (điện thoại) thành `EmployeeTable`, `EmployeeCards`. Thêm 6 kiểm thử thành phần; chạy lại trên mã cũ thì 4 kiểm thử hành vi mới thất bại đúng như mong đợi. Kiểm tra: `tsc -b`, `eslint` sạch; vitest 41 file, 192/192 đạt; e2e nhân viên và đặt món của nhân viên 10/10 đạt trên desktop và mobile.
- Mã liên quan: UC-04.
- File: `development/frontend/src/features/account/components/employee-list.tsx`, `employee-actions.tsx`, `employee-form-dialog.tsx`, `employee-rows.tsx` (mới) và hai file kiểm thử tương ứng.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Hà Chí Thanh và Claude: sửa lỗi giao diện hợp đồng (nhóm 2 của đợt rà soát)

- Nội dung: (1) Lỗi trùng thời hạn nhận theo `errors.startDate` của backend thay vì so khớp đầu câu thông báo; câu lỗi đã nằm dưới một ô thì không lặp ở khung báo chung. (2) Gửi hợp đồng thất bại thì hộp thoại "Gửi hợp đồng" giữ mở và hiện câu lỗi (trước đây đóng lại như đã gửi), lỗi theo trường vẫn tô ô; riêng lỗi trạng thái đã đổi thì đóng hộp và báo. (3) Khi doanh nghiệp xác nhận, chỉ lỗi của trường bản scan mới hiện dưới ô chọn file; lỗi khác hiện trong hộp thoại. (4) Nút "Chuyển hiệu lực" ẩn khi đã quá ngày kết thúc, khớp điều kiện của backend. (5) Xóa dòng phạm vi phục vụ đã nhập thì hỏi xác nhận; dòng trống xóa ngay. Tách phần phạm vi phục vụ thành `ContractScopeRows`, gộp ba bản hàm xử lý kết quả thao tác thành `runAction` dùng chung. Thêm 13 kiểm thử. Kiểm tra: `tsc -b`, `eslint` sạch; vitest 39 file, 186/186 đạt; e2e hợp đồng, bảng giá, chấm dứt hợp đồng 10/10 đạt trên desktop và mobile.
- Mã liên quan: UC-18, UC-19, UC-21.
- File: `development/frontend/src/features/contract/components/contract-editor.tsx`, `contract-view.tsx`, `contract-scope-rows.tsx` (mới), `price-list-view.tsx`, `termination-panel.tsx`, `run-action.ts` (mới), `src/testing/contract-detail.ts` (mới) và các file kiểm thử tương ứng.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Hà Chí Thanh và Claude: sửa lỗi giao diện bảng giá (nhóm 1 của đợt rà soát)

- Nội dung: rà soát giao diện bảng giá và sửa các lỗi sau. (1) Sau lỗi 409, trang chi tiết bảng giá không tự tải lại vì khóa làm mới thiếu `price-list` (khóa `price-lists` không khớp tiền tố); đã thêm. (2) Khi đang thêm hoặc bỏ gói, các nút Lưu nháp, Gửi, Thêm gói, Bỏ gói chưa bị khóa; đã khóa. (3) Hộp thoại "Vẫn gửi" đóng lại dù gửi thất bại; nay giữ mở và hiện câu lỗi. (4) Bấm "Sửa cơ cấu" khi còn giá chưa lưu thì mất giá vừa nhập; nay lưu nháp trước rồi mới chuyển trang. (5) Kiểm trước khi gửi ở phía giao diện (ngày áp dụng, ngày quá khứ, lý do điều chỉnh, đơn giá từ 1 đến 10.000.000, có ít nhất một gói) với đúng câu thông báo của backend, báo mọi lỗi một lần và không gọi API khi chắc chắn bị từ chối; ô ngày chặn chọn ngày đã qua. (6) Bảng giá mẫu khớp ô nhập theo mã gói thay vì vị trí dòng, tránh lệch giá khi danh sách tải lại. (7) Ô giá giới hạn 10 ký tự; trang xem phía nhà cung cấp hiện nhãn phiên bản. Thêm 20 kiểm thử đơn vị và thành phần. Kiểm tra: `tsc -b`, `eslint` sạch; vitest 36 file, 173/173 đạt.
- Mã liên quan: UC-16, UC-17.
- File: `development/frontend/src/features/contract/api/price-lists.ts`, `components/price-list-editor.tsx`, `components/price-list-view.tsx`, `components/template-price-form.tsx`, `price-list-schema.ts` và các file `*.test.ts(x)` tương ứng.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: handoff phiên chuẩn bị demo 03/12

- Nội dung: tạo handoff tổng hợp phiên 01 đến 02/12 (tìm kiếm, xác thực, email gửi thay tổ chức, thực đơn theo tuần, Suất đã đặt, danh sách nhân viên đặt, hướng dẫn bảng kê, hướng dẫn demo và dữ liệu tiền kiểm), cập nhật `docs/STATUS.md`. Bổ sung ghi nhận phần chưa có mục riêng: phân tích cơ chế cấp token và ba sơ đồ sequence vẽ bằng Archify (kích hoạt tài khoản, xác thực và token, tạo món) trong `.archify/`, không thay đổi mã.
- Mã liên quan: UC-03, UC-12, UC-13, UC-14, UC-22, UC-25, UC-32, UC-38.
- File: `docs/handoff/2026-12-02-mai-van-khai-chuan-bi-demo.md`, `docs/STATUS.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: hướng dẫn demo chi tiết và dữ liệu tiền kiểm cho buổi demo 03/12/2026

- Nội dung: thêm `docs/huong-dan-demo.md`: tổng quan dữ liệu tiền kiểm, lịch ca ngày 03/12, hộp thư thật của từng thành viên (bảng tài khoản đổi email, ai nhận thư nào), các bước chuẩn bị máy trình chiếu, hướng dẫn thao tác từng bước kèm dữ liệu mẫu cho 5 task và việc cần làm của từng thành viên. Thêm `development/demo-data/pretest-demo.sql` (chạy sau khi nạp gói demo, nhận 5 Gmail của thành viên): đổi 10 tài khoản nhận thư sang bí danh dấu cộng; hoàn thành 2 đơn An Phát 27/11 để kỳ 23/11 đến 29/11 có 10 đơn chờ lập bảng kê; sinh lượt đặt và đơn tuần 30/11 theo tuần trước (chép theo cơ cấu món, khoảng 1/12 nhân viên nghỉ mỗi ngày) với đủ trạng thái hoàn thành, nhận thiếu có lý do, nhà cung cấp hoàn thành, đã giao, đang giao; lượt đặt 03/12 để tác vụ chốt đơn tạo đơn lúc 09:30 và 15:00; NV001 trống ca 03/12 và có một lượt đã hủy; điền sẵn thực đơn tuần 07/12, chừa 3 dòng Trưa Thứ Hai cho task 4. Script từ chối chạy khi cơ sở dữ liệu không phải bản vừa nạp hoặc thiếu, sai địa chỉ Gmail. Đã kiểm trên cơ sở dữ liệu tạm dựng từ `demo-full.sql` (đã xóa sau khi kiểm): script chạy trọn, mọi lượt đặt đủ món theo cơ cấu, backend khởi động và các API thực đơn, Suất đã đặt, đơn hàng, danh sách nhân viên đặt, kỳ chờ lập bảng kê trả đúng dữ liệu. Chưa chạy giao diện và chưa gửi thư thật. Liên kết từ `docs/demo-plan.md` và `development/demo-data/README.md`.
- Mã liên quan: UC-01 đến UC-42 của giai đoạn 1 theo `docs/demo-plan.md`.
- File: `docs/huong-dan-demo.md`, `development/demo-data/pretest-demo.sql`, `docs/demo-plan.md`, `development/demo-data/README.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: bổ sung cơ chế tự động vào hướng dẫn lập bảng kê

- Nội dung: thêm mục 4 vào hướng dẫn lập bảng kê: chu kỳ Tuần, Tháng, Quý không có tác vụ theo lịch tự lập bảng kê (BR-22.1); chu kỳ Ngày tự lập và gửi bảng kê theo sự kiện đơn hoàn thành (`StatementService.onOrderCompleted`, gọi từ xác nhận nhận hàng và đánh dấu hoàn thành); tác vụ theo lịch `remindOverdueStatements` quét mỗi phút, đánh dấu quá hạn và nhắc doanh nghiệp ngày đầu quá hạn rồi cứ 7 ngày một lần (BR-22.8). Nội dung lấy theo mã nguồn hiện tại.
- Mã liên quan: UC-22, UC-37, UC-38, BR-22.1, BR-22.5, BR-22.8, BR-22.15, BR-37.7.
- File: `docs/huong-dan-lap-bang-ke-thu-cong.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: hướng dẫn lập bảng kê thủ công

- Nội dung: thêm tài liệu hướng dẫn NCC lập bảng kê thủ công cho hợp đồng chu kỳ Tuần, Tháng, Quý: điều kiện có kỳ chờ lập, bốn bước (chọn kỳ, lập nháp, chỉnh hạn, gửi) và lưu ý khi tự kiểm thử. Nội dung lấy theo mã nguồn hiện tại.
- Mã liên quan: UC-22, BR-22.1, BR-22.2, BR-22.5, BR-22.16.
- File: `docs/huong-dan-lap-bang-ke-thu-cong.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-02, Mai Văn Khai và Claude: danh sách nhân viên đặt hiển thị theo từng dòng suất trong chi tiết đơn

- Nội dung: theo yêu cầu, bỏ khối "Danh sách nhân viên đặt" chung ở cuối chi tiết đơn của doanh nghiệp. Mỗi khối dòng suất (vd "Suất thường · Phần mặn", "30 suất, giao 30, nhận 30") nay có "30 suất" là liên kết và nút "Xem" bên dưới; bấm thì mở bảng nhân viên đặt của đúng dòng đó (Mã NV, Họ tên, Phòng ban, Món). `OrderRegistration` thêm `packageCode` để ghép đúng dòng theo mã gói và tên phần như khi chốt đơn. Sửa luồng 2a của UC-38 và thiết kế giao diện đợt 7. Kết quả: DeliveryTests 15/15, 153/153 Vitest, `tsc -b` và ESLint qua; e2e chưa chạy.
- Mã liên quan: UC-38, BR-38.7.
- File: `development/backend/src/main/java/www/n14/dto/order/OrderViews.java`, `development/backend/src/main/java/www/n14/service/order/DeliveryService.java`, `development/backend/src/test/java/www/n14/menu/DeliveryTests.java`, `development/frontend/src/features/order/components/order-detail.tsx`, `development/frontend/src/lib/api/schema.d.ts`, `analysis/uc/uc-specs.md`, `design/ui/dot-7-dat-mon-giao-nhan.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: Suất đã đặt của nhân viên và danh sách nhân viên đặt trong đơn

- Nội dung: bổ sung hai cách xem lượt đặt món mà trước đây chưa ai xem được. (1) Nhân viên xem "Suất đã đặt" của chính mình: `GET /api/employee/bookings?from=&to=` (mặc định 30 ngày trước tới 13 ngày sau hôm nay, tối đa 92 ngày, gồm cả lượt đã chốt và đã hủy, không có giá), trang `/employee/bookings`, mục "Suất đã đặt" trên thanh điều hướng nhân viên và nút trên trang Thực đơn (Admin doanh nghiệp dùng nút này). (2) Admin doanh nghiệp xem danh sách nhân viên đã đặt trong một đơn: `GET /api/company/orders/{id}/registrations` (mã NV, họ tên, phòng ban, gói, phần, món; 404 đơn của doanh nghiệp khác, NCC 403), nút "Danh sách nhân viên đặt" ở chi tiết đơn. Đặc tả: thêm BR-32.14, luồng 1a và ngoại lệ 1a.2.1 của UC-32; BR-38.7 và luồng 2a của UC-38. Chuyển `features/menu/week.ts` sang `lib/week.ts` để module order dùng chung mà không vi phạm quy tắc import giữa các feature (lỗi ESLint có từ lần sửa thực đơn tuần). Kiểu API thêm tay vào `schema.d.ts`, cần chạy lại `npm run gen:api` khi backend mới chạy. Kết quả: 404/404 test backend, 153/153 Vitest, `tsc -b` và ESLint qua; e2e chưa chạy.
- Mã liên quan: UC-32, UC-38, BR-32.14, BR-38.7.
- File: `analysis/uc/uc-specs.md`, `design/api.md`, `design/ui/dot-7-dat-mon-giao-nhan.md`, `development/backend/src/main/java/www/n14/dto/order/BookingResults.java`, `development/backend/src/main/java/www/n14/dto/order/OrderViews.java`, `development/backend/src/main/java/www/n14/repository/order/MealRegistrationRepository.java`, `development/backend/src/main/java/www/n14/service/order/BookingService.java`, `development/backend/src/main/java/www/n14/service/order/DeliveryService.java`, `development/backend/src/main/java/www/n14/controller/order/EmployeeMenuController.java`, `development/backend/src/main/java/www/n14/controller/order/CompanyOrderController.java`, `development/backend/src/test/java/www/n14/menu/BookingTests.java`, `development/backend/src/test/java/www/n14/menu/DeliveryTests.java`, `development/frontend/src/features/order/api/bookings.ts`, `development/frontend/src/features/order/api/orders.ts`, `development/frontend/src/features/order/components/my-bookings-view.tsx`, `development/frontend/src/features/order/components/order-detail.tsx`, `development/frontend/src/features/order/components/employee-menu-view.tsx`, `development/frontend/src/app/routes/employee/bookings-page.tsx`, `development/frontend/src/app/routes/employee/menu-page.tsx`, `development/frontend/src/app/router.tsx`, `development/frontend/src/app/routes/navigation.ts`, `development/frontend/src/lib/week.ts`, `development/frontend/src/lib/week.test.ts`, `development/frontend/src/features/menu/components/weekly-menu-grid.tsx`, `development/frontend/src/features/menu/components/weekly-menu-picker.tsx`, `development/frontend/src/lib/api/schema.d.ts`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: email chấp nhận, từ chối lời mời gửi thay NCC, Reply-To là email tài khoản NCC

- Nội dung: email "đã chấp nhận lời mời hợp tác" và "đã từ chối lời mời hợp tác" gửi tới Admin doanh nghiệp nay có tên hiển thị "<tên hiển thị NCC> qua E-Catering" và Reply-To là email tài khoản Admin NCC đang hoạt động (giai đoạn 1 mỗi NCC một tài khoản). Mở rộng test `invitationEmailIsSentOnBehalfOfCompany` cho chiều chấp nhận. Kết quả: InvitationTests 12/12 qua.
- Mã liên quan: UC-14, BR-14.2, BR-14.3.
- File: `development/backend/src/main/java/www/n14/service/supplier/InvitationService.java`, `development/backend/src/test/java/www/n14/supplier/InvitationTests.java`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: email lời mời hợp tác gửi thay doanh nghiệp (tên hiển thị và Reply-To)

- Nội dung: email "Lời mời hợp tác mới" và "đã hủy lời mời hợp tác" gửi tới NCC nay có tên hiển thị "<tên pháp lý doanh nghiệp> qua E-Catering", địa chỉ vẫn là `app.mail.from` của nền tảng (không giả tên miền doanh nghiệp, tránh lỗi SPF, DKIM, DMARC), Reply-To là email liên hệ doanh nghiệp nhập trong lời mời. Thêm migration V29 (`notification_outbox.sender_name`, `reply_to`), `EmailService.OnBehalf` và hàm `enqueue` tương ứng, `OutboxSender` đặt tên hiển thị và Reply-To, `MailProperties.platformName` (mặc định "E-Catering"). Email khác giữ nguyên. Lưu ý: khi gửi qua Gmail SMTP, Gmail thay địa chỉ người gửi bằng tài khoản đăng nhập; tên hiển thị và Reply-To chưa kiểm tra trên Gmail thật. Thêm test `invitationEmailIsSentOnBehalfOfCompany`. Kết quả: 402/402 test backend qua.
- Mã liên quan: UC-13, BR-13.
- File: `development/backend/src/main/resources/db/migration/V29__outbox_on_behalf.sql`, `development/backend/src/main/java/www/n14/entity/notification/NotificationOutbox.java`, `development/backend/src/main/java/www/n14/service/notification/EmailService.java`, `development/backend/src/main/java/www/n14/scheduler/OutboxSender.java`, `development/backend/src/main/java/www/n14/config/MailProperties.java`, `development/backend/src/main/java/www/n14/service/supplier/InvitationService.java`, `development/backend/src/test/java/www/n14/supplier/InvitationTests.java`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: thực đơn của nhân viên hiển thị theo tuần Thứ Hai đến Chủ Nhật

- Nội dung: theo yêu cầu, `GET /api/employee/menu?from=` không còn trả 7 ngày tính từ hôm nay mà trả tuần ISO chứa `from`: `from` làm tròn về Thứ Hai, mặc định và tối thiểu là tuần hiện tại, `to` là Chủ Nhật. Ngày đã qua trong tuần hiện ở trạng thái đã đóng. Trang thực đơn hiện nhãn "Tuần N/YYYY (Thứ Hai đến Chủ Nhật)", nút "Tuần trước", "Tuần sau" chuyển theo tuần, dùng lại `features/menu/week.ts`. Hệ quả: Chủ Nhật nhân viên phải bấm "Tuần sau" mới thấy ca Thứ Hai đã mở. Sửa BR-32.13, bước 2 và luồng 2.1 của UC-32, ghi chú sửa Q-80 trong kịch bản, cập nhật API và thiết kế giao diện đợt 7. Thêm test `menuWeekRange`; bốn e2e lấy đúng ngày mai thay vì ngày đầu danh sách. Kết quả: BookingTests 21/21, Vitest order và menu 43/43, `tsc -b` qua; e2e chưa chạy.
- Mã liên quan: UC-32, BR-32.13, Q-80.
- File: `development/backend/src/main/java/www/n14/service/order/BookingService.java`, `development/backend/src/test/java/www/n14/menu/BookingTests.java`, `development/frontend/src/features/order/components/employee-menu-view.tsx`, `development/frontend/e2e/employee-menu.spec.ts`, `development/frontend/e2e/delivery.spec.ts`, `development/frontend/e2e/statements.spec.ts`, `development/frontend/e2e/scenario.spec.ts`, `analysis/uc/uc-specs.md`, `analysis/scenario.md`, `design/api.md`, `design/ui/dot-7-dat-mon-giao-nhan.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi; Q-80 được sửa một phần).

## 2026-12-01, Mai Văn Khai và Claude: API công khai trả 401 khi token hết hạn để frontend làm mới token

- Nội dung: `SecurityConfig.optionalOnPublic` trước đây coi token sai hoặc hết hạn trên `/api/public/**` là khách, nên Admin doanh nghiệp ở trang tìm và hồ sơ nhà cung cấp quá 15 phút thấy giao diện của khách (mất lời mời đang chờ, hồ sơ chỉ hiển thị cho đối tác báo không tìm thấy) và frontend không làm mới token. Nay chỉ tài khoản không còn hoạt động mới xem như khách; token sai hoặc hết hạn trả 401 như API khác, `authFetch` làm mới rồi gửi lại. Thêm test `expiredTokenOnPublicApiIs401ButInactiveAccountIsGuest`, sửa kỳ vọng trong `profileHidesInternalDataAndShowsSamplePackages` (token sai nay là 401). Kết quả: 400/400 test backend qua.
- Mã liên quan: UC-03, UC-12, NFR-01, Q-64.
- File: `development/backend/src/main/java/www/n14/config/SecurityConfig.java`, `development/backend/src/test/java/www/n14/supplier/SupplierSearchTests.java`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: bổ sung quy trình và dữ liệu mẫu cho kế hoạch tự test

- Nội dung: thêm mục 2 vào `docs/ke-hoach-tu-test.md`: cách chạy một bước (mỗi vai trò một hồ sơ trình duyệt vì refresh token dùng chung cookie), bảng đường đi trên giao diện theo bước, bảng dữ liệu nhập mẫu (mã số thuế, email, địa chỉ, món, lý do, ngày hợp đồng không trùng dữ liệu demo), mẫu nhật ký kết quả. Thêm C10 đến C12 kiểm thay đổi tìm kiếm nhà cung cấp ngày 01/12/2026. Sửa A1.2 (mật khẩu đặt lúc đăng ký, trang kích hoạt không có ô mật khẩu). Đổi số mục "Sau khi test" thành 3.
- Mã liên quan: UC-01, UC-02, UC-12.
- File: `docs/ke-hoach-tu-test.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: lọc nhà cung cấp theo Tỉnh/Thành phố khi chưa chọn Phường/Xã

- Nội dung: trước đây ô Tỉnh/Thành phố chỉ lọc danh sách Phường/Xã trên giao diện, không gửi lên backend; chọn tỉnh mà để trống Phường/Xã thì tìm mọi khu vực (vd chọn An Giang vẫn ra nhà cung cấp ở TP. Hồ Chí Minh). Thêm tham số `provinceId` cho `GET /api/public/suppliers`: `SEARCH_WHERE` lọc nhà cung cấp có ít nhất một Phường/Xã giao hàng thuộc tỉnh đó; truyền qua `PublicSupplierController`, `SupplierSearchService` (cả nhánh tìm gần nghĩa), `SupplierRepository.search`, `searchAmong`; frontend `toSearchQuery` gửi `provinceId` khi đã chọn tỉnh; thêm `provinceId` vào `schema.d.ts` bằng tay (chưa sinh lại từ OpenAPI). Thêm test `provinceWithoutWardKeepsOnlySuppliersDeliveringInThatProvince`. Kết quả: 23/23 test bốn lớp tìm kiếm qua, `tsc -b` và Vitest supplier 26/26 qua.
- Mã liên quan: UC-12, BR-12.2.
- File: `SupplierRepository.java`, `SupplierSearchService.java`, `PublicSupplierController.java`, `SupplierSearchTests.java`, `frontend/src/features/supplier/search-format.ts`, `frontend/src/lib/api/schema.d.ts`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: "Tìm đúng nguyên văn" chỉ khớp chữ, bỏ khu vực mặc định ở trang tìm nhà cung cấp

- Nội dung: `SupplierSearchService.search` khi `interpret=false` không vào nhánh tìm gần nghĩa (Qdrant), chỉ khớp chữ bằng SQL như khi Spring AI tắt; thêm test `interpretFalseMatchesTextOnlyWithoutMeaningCandidates`. Trang `/company/suppliers` không còn tự điền Tỉnh/Thành phố, Phường/Xã của công ty: lần tải đầu gửi `wardId` rỗng (mọi khu vực); backend giữ nguyên xử lý BR-12.2 khi không gửi `wardId`. Sửa E2E `supplier-search.spec.ts` theo hành vi mới. Tạo cơ sở dữ liệu `mealplatform_test` để chạy test backend. Kết quả: 22/22 test của bốn lớp tìm kiếm qua, `tsc -b` và Vitest phần supplier (26/26) qua; chưa chạy E2E.
- Mã liên quan: UC-12, BR-12.2 (trang doanh nghiệp không còn áp khu vực mặc định, lệch đặc tả theo yêu cầu), ADR-009.
- File: `development/backend/src/main/java/www/n14/service/supplier/SupplierSearchService.java`, `development/backend/src/test/java/www/n14/supplier/SupplierSemanticSearchTests.java`, `development/frontend/src/features/supplier/components/supplier-search.tsx`, `development/frontend/e2e/supplier-search.spec.ts`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: rà soát kế hoạch tự test trên cơ sở dữ liệu mealplatform

- Nội dung: rà kế hoạch tự test, đối chiếu với README gói dữ liệu, cấu hình local và mã. Sửa: bước 0.1 ghi lệnh nạp Cách 2 vào `mealplatform` cổng 5678 (không đặt `STORAGE_DIR`; Cách 1 vẫn dùng được vì Flyway tự chạy V28 khi khởi động); bước 0.3 kiểm `link-base-url` (ngrok) và email đăng nhập Sao Việt sau khi đổi sang Gmail; thêm bước 0.6 (không chạy E2E, không đặt `SPRING_DATASOURCE_URL` khi chạy test backend); lịch chạy đổi ngày ví dụ; A5.3 và B13 số bảng kê cấp lúc gửi; A5.6 hủy hợp đồng là đề xuất, bếp phải chấp nhận; ràng buộc thứ tự C6 trước B8; bước nạp lại sau test và đồng bộ chỉ mục vector. Ghi lỗi dữ liệu demo bảng kê nháp mang sẵn số vào backlog.
- Mã liên quan: UC-18, UC-22, UC-12.
- File: `docs/ke-hoach-tu-test.md`, `docs/backlog-loi-nho.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: handoff phiên cài đặt tìm kiếm ngữ nghĩa

- Nội dung: tạo handoff, cập nhật `docs/STATUS.md` (task tìm kiếm ngữ nghĩa đã có nhánh `khai/semantic-search`, commit `bfb6a0c`; việc tiếp theo chạy thử với Ollama, Qdrant, chốt Q-95, xác nhận thiết kế giao diện UC-12).
- Mã liên quan: UC-12, ADR-009, Q-95 (đề xuất).
- File: `docs/handoff/2026-12-01-mai-van-khai-tim-kiem-ngu-nghia-cai-dat.md` (mới), `docs/STATUS.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: cài đặt tìm kiếm ngữ nghĩa theo bản đầy đủ (bước 8 đến 11)

- Nội dung: trên nhánh `khai/semantic-search`, làm tiếp mã Mai Văn Khai đã viết (bước 2 đến 6, phần mở rộng A). Thêm bước 8 (truy vấn `findHiddenIds`, `findTop50ByEmbeddingErrorIsNotNullOrderByIdAsc`, `clearAllEmbeddings`; DTO `EmbeddingStatus`, `EmbeddingDetail`; `status`, `detail`, `resetForRebuild` trong `SupplierEmbeddingService`; `AdminSupplierEmbeddingController`), bước 9 (`searchAmong`, `SemanticResultCache`, nhánh tìm theo nghĩa và sắp `relevance` trong `SupplierSearchService`), bước 10 và 11.5 (frontend: lựa chọn "Phù hợp nhất", nhãn "Đã hiểu", nút "Tìm đúng nguyên văn", sinh lại `schema.d.ts`), bước 11 (`ParsedQuery`, `SearchQueryParser`, `SearchInterpretation`, tham số `interpret`). Thêm năm lớp test của mục 6 và test A.5. Sửa `application-local.yaml` (khối `ai` thụt lề sai nằm dưới `http`, Spring AI chưa bật; thêm cấu hình model chat) và `application-local.example.yaml`. Kết quả: backend 394/394 test qua, frontend build qua, Vitest 153/153. Chưa chạy thật với Ollama và Qdrant.
- Mã liên quan: UC-12, BR-12.4, BR-12.7, ADR-009, Q-95 (đề xuất, chưa chốt).
- File: backend `SupplierRepository`, `SupplierEmbeddingService`, `SupplierSearchService`, `PublicSupplierController`, mới `AdminSupplierEmbeddingController`, `EmbeddingStatus`, `EmbeddingDetail`, `SearchInterpretation`, `SupplierSearchResponse`, `ParsedQuery`, `SearchQueryParser`, `SemanticResultCache`, năm lớp test trong `src/test/java/www/n14/supplier/`, `application-local.example.yaml`; frontend `search-format.ts`, `search-format.test.ts`, `supplier-search.tsx`, `schema.d.ts`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: bản gọn tìm kiếm ngữ nghĩa thêm model chat tách con số

- Nội dung: thêm bước 8 vào bản gọn: `qwen3:8b` qua Spring AI tách số suất, giá, suất chay, ca ăn thành bộ lọc; một record `SearchInterpretation` vừa nhận đầu ra của model vừa trả ra API, hàm `checked()` bỏ giá trị vô lý; form được ưu tiên; giao diện hiện nhãn "Đã hiểu". So với bước 11 của bản đầy đủ: bỏ bộ nhớ đệm, làm nóng model, tham số `interpret` và nút "Tìm đúng nguyên văn". Thêm hai unit test và một test tích hợp. Mã chưa biên dịch thử. Cập nhật mục 1 đến 4, 6, 7 của bản gọn.
- Mã liên quan: UC-12, BR-12.3, BR-12.7, ADR-009.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant-gon.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-12-01, Mai Văn Khai và Claude: hướng dẫn tìm kiếm ngữ nghĩa bản gọn

- Nội dung: viết bản gọn của hướng dẫn tìm kiếm ngữ nghĩa theo cách của tài liệu Spring AI cho Qdrant, vẫn dùng Ollama `bge-m3` và Qdrant (ADR-009). Bỏ: tạo collection bằng tay (dùng `initialize-schema: true`), migration V28 và so bản băm (mỗi lượt 5 phút ghi lại toàn bộ), xóa vector khi nhà cung cấp bị ẩn (SQL đã lọc), `AiProperties`, API quản trị, `SupplierEmbeddingWorker`, bộ nhớ đệm, model chat `qwen3:8b`, phần mở rộng A. Gộp `SupplierVectorIndex` vào `SupplierEmbeddingService`. Bảy bước, ba test. Mã chưa biên dịch thử. Bản đầy đủ thêm câu trỏ sang bản gọn.
- Mã liên quan: UC-12, BR-12.4, ADR-009, Q-95 (đề xuất).
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant-gon.md` (mới), `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`, `docs/dev-guides/README.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: tìm kiếm ngữ nghĩa chỉ cập nhật Qdrant bằng lượt quét 5 phút

- Nội dung: theo quyết định của Mai Văn Khai, luồng chính không cập nhật Qdrant theo thay đổi của nhà cung cấp, chỉ quét 5 phút một lần. Hướng dẫn thêm mục 0 ở đầu file (hệ quả, việc làm khác), bước 7 chuyển thành Phần mở rộng A cuối file (kèm test của nó ở A.5), bước 8 thêm mục 8.0 `SupplierEmbeddingWorker` bản rút gọn, mục 6 bỏ test phát sự kiện; các phần khác giữ nguyên. Kiểm chứng biến thể trên bản sao backend: biên dịch được, 393/393 test qua. ADR-009 bổ sung hệ quả.
- Mã liên quan: UC-12, ADR-009.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`, `docs/decisions/009-tim-kiem-vector-qdrant.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: hướng dẫn tìm kiếm ngữ nghĩa thêm bước 11 tách con số bằng model chat

- Nội dung: bước 11 dùng `qwen3:8b` qua Spring AI (`ChatClient`, kết quả về record `ParsedQuery`) tách số suất, giá, suất chay, ca ăn thành bộ lọc; backend kiểm khoảng giá trị, form được ưu tiên, phản hồi thêm `interpreted`, request thêm `interpret`; frontend hiện nhãn "Đã hiểu" và nút "Tìm đúng nguyên văn". Đo: 5/5 câu thử đúng, 2 đến 3,5 giây mỗi câu mới, 8,6 giây khi nạp model, câu đã gặp 0,017 giây, model chiếm 5,6 GB. Phát hiện và ghi vào hướng dẫn: inject `ChatClient.Builder` làm ứng dụng không khởi động khi model chat tắt (dùng `ChatModel`); client Qdrant 1.18 cảnh báo lệch phiên bản với server 1.20.2; thêm `@MockitoBean` mới làm tăng số kết nối khi chạy cả bộ test. Kiểm chứng trên bản sao: backend 394/394, frontend `tsc` và Vitest 153/153, chạy thật với Ollama và Qdrant trên dữ liệu demo; cơ sở dữ liệu tạm đã xóa. ADR-009 bổ sung model chat.
- Mã liên quan: UC-12, BR-12.4, BR-12.7, ADR-009.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`, `docs/decisions/009-tim-kiem-vector-qdrant.md`, `docs/STATUS.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: chốt ADR-009 tìm kiếm ngữ nghĩa bằng Qdrant

- Nội dung: Mai Văn Khai chốt dùng Qdrant (chạy thêm Qdrant và Ollama), tìm kiếm ngữ nghĩa là bài tập riêng và đưa vào demo, không vào đặc tả và báo cáo giai đoạn 1. Tạo ADR-009; ADR-004 thêm câu trỏ sang ADR-009; hướng dẫn đổi trạng thái sang Đang làm, mục 2.4 ghi quyết định; cập nhật `STATUS.md` và handoff. Còn mở: Q-95 (thứ tự mặc định khi có từ khóa), BR-03.6 ở `AuthService.login`.
- Mã liên quan: ADR-009, ADR-004, ADR-006, UC-12.
- File: `docs/decisions/009-tim-kiem-vector-qdrant.md` (mới), `docs/decisions/004-tech-stack.md`, `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`, `docs/STATUS.md`, `docs/handoff/2026-11-30-mai-van-khai-tim-kiem-ngu-nghia.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: handoff phiên tìm kiếm ngữ nghĩa

- Nội dung: tạo handoff, cập nhật `docs/STATUS.md` (task đang làm tìm kiếm ngữ nghĩa, việc tiếp theo chốt ADR-009 và Q-95 đề xuất, gộp các mục "Đã xong" trước 18/11 để giữ dưới 80 dòng).
- Mã liên quan: UC-12, UC-03 (BR-03.6).
- File: `docs/handoff/2026-11-30-mai-van-khai-tim-kiem-ngu-nghia.md` (mới), `docs/STATUS.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi; Q-95 mới chỉ đề xuất trong handoff).

## 2026-11-30, Mai Văn Khai và Claude: viết lại toàn bộ hướng dẫn tìm kiếm ngữ nghĩa cho người mới dùng Spring Boot, mã đã kiểm chứng

- Nội dung: thêm mục 2.1 (khái niệm embedding, cosine, Qdrant), 2.3 (kết quả thử nghiệm), 5.0 (bảng khái niệm Spring Boot và bản đồ file); mỗi bước từ 1 đến 10 có mã đầy đủ, chỗ đặt mã và giải thích. Thay đổi so với bản trước: bước 7 dùng `ThreadPoolExecutor` riêng thay cho `@Async` (tránh làm mất bộ chạy nền mặc định của Spring Boot) và chỉ phát sự kiện ở năm phương thức thật sự đổi đoạn mô tả; bước 8 có mã DTO, service, controller; bước 9 có mã truy vấn, bộ nhớ đệm, nhánh tìm kiếm; bước 10 có mã frontend, thêm `relevance` làm giá trị sắp xếp mặc định; mục 6 có ba lớp test. Sửa hai chỗ sai: hồ sơ `local` là mặc định khi chạy (`spring.profiles.default: local`), và `min-score` đặt 0,45 thay vì 0 vì với 0 mọi nhà cung cấp đều thành kết quả. Kiểm chứng trên bản sao backend lấy từ commit 9cbddb4: biên dịch được, 389/389 test qua (trên cơ sở dữ liệu tạm, đã xóa), chạy thử với Ollama và Qdrant trên dữ liệu demo (11 vector, tìm kiếm khoảng 0,05 giây). Chưa chạy frontend.
- Mã liên quan: UC-06, UC-11, UC-12, UC-16, UC-28, ADR-004.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: viết chi tiết bước 6 (tác vụ đồng bộ) của hướng dẫn tìm kiếm ngữ nghĩa cho người mới dùng Spring Boot

- Nội dung: bước 6 chia thành 6.0 đến 6.8: sơ đồ luồng và ba trường hợp (ghi, xóa, bỏ qua); bảng khái niệm Spring cần biết (bean, tiêm phụ thuộc, `@Value`, `@Query`, dirty checking, lazy loading, `TransactionTemplate`, `@Scheduled`) kèm lý do không dùng `@Transactional`; mã đầy đủ cho entity, ba truy vấn repository, `SupplierEmbeddingService` (`sync`, `syncIds`, `plan`, `textOf`) và `ScheduledJobs`; cách kiểm tra bằng log, SQL và Qdrant; bảng lỗi hay gặp. Đã biên dịch mã của bước này trên bản sao backend (thành công) và chạy thử hai câu SQL đọc trên cơ sở dữ liệu cục bộ; chưa chạy backend với mã mới.
- Mã liên quan: UC-12.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: hướng dẫn tìm kiếm ngữ nghĩa thêm theo dõi trạng thái và đồng bộ thủ công

- Nội dung: thêm bước 8 vào hướng dẫn: migration thêm `embedded_at`, `embedding_error` bên cạnh `embedding_hash`; API quản trị `/api/admin/supplier-embeddings` (xem tổng quan đã khớp, đang chờ, lỗi và lượt quét gần nhất; xem một nhà cung cấp kèm đoạn mô tả; đồng bộ ngay một nhà cung cấp hoặc toàn bộ chạy nền; dựng lại chỉ mục khi collection bị xóa hoặc mất dữ liệu Qdrant). Đếm bằng SQL nên dùng được khi Qdrant tắt; đồng bộ toàn bộ xếp hàng trên executor một luồng của bước 7, có khóa chống chạy chồng. Đánh số lại bước 9 và 10. Chưa chạy mã.
- Mã liên quan: UC-12.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: hướng dẫn tìm kiếm ngữ nghĩa thêm cập nhật vector ngay sau khi lưu

- Nội dung: thêm bước 7 vào hướng dẫn: các service xác minh (UC-06), sửa hồ sơ (UC-11), lưu giá mẫu (UC-16), sửa gói suất mẫu (UC-28) phát sự kiện `SupplierSearchDataChanged`; listener `@TransactionalEventListener(AFTER_COMMIT)` kèm `@Async` trên executor một luồng gọi `syncIds` cho đúng nhà cung cấp, nên vector có trong vài giây thay vì chờ lượt quét 5 phút. Tác vụ quét giữ làm lưới an toàn và tăng chu kỳ. Ghi rõ dữ liệu có sẵn được nạp tự động ở lượt quét đầu sau migration. Sửa chỗ nhắc "khóa nhà cung cấp" vì `SupplierStatus` chỉ có `PENDING_VERIFICATION` và `VERIFIED`. Chưa chạy mã.
- Mã liên quan: UC-06, UC-11, UC-12, UC-16, UC-28.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: viết lại hướng dẫn tìm kiếm ngữ nghĩa theo Spring AI VectorStore

- Nội dung: thay client Ollama và Qdrant tự viết bằng `EmbeddingModel` và `VectorStore` của Spring AI 2.0.2 (starter `spring-ai-starter-model-ollama`, `spring-ai-starter-vector-store-qdrant`); quay về pgvector như ADR-004 chỉ còn là đổi starter. Đã dựng project thử (Spring Boot 4.1.2, Spring AI 2.0.2, `bge-m3`, Qdrant Docker) và xác nhận: kết quả có điểm, id phải là UUID, `add` cùng id thì ghi đè, `delete` theo id được, metadata số đọc ra thành chuỗi, `initialize-schema: true` làm backend không khởi động khi Qdrant tắt (nên tạo collection bằng REST), `spring.http.clients.read-timeout` có tác dụng với lời gọi Ollama còn `spring.http.client.read-timeout` thì không, `spring.ai.model.embedding: none` và `spring.ai.vectorstore.type: none` tắt hẳn hai bean. Chưa chạy mã trong backend của dự án.
- Mã liên quan: UC-12, ADR-004.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`, `docs/dev-guides/README.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: đổi mô hình embedding của hướng dẫn tìm kiếm ngữ nghĩa sang Ollama chạy cục bộ

- Nội dung: thay Voyage AI bằng Ollama với mô hình `bge-m3` (đa ngôn ngữ, 1,2 GB): client gọi `POST /api/embed` kèm `keep_alive` và thời hạn đọc, số chiều vector đo từ mô hình lúc tạo collection, không còn khóa API và không gửi dữ liệu ra ngoài. Mục vấn đề đổi từ chi phí và dữ liệu cá nhân sang tài nguyên máy chủ và độ trễ nạp mô hình. Đã chạy thử `bge-m3` trên máy phát triển: vector 1.024 chiều, độ dài 1, câu truy vấn tiếng Việt cùng chủ đề có độ tương đồng 0,674 so với 0,383 ở câu khác chủ đề. Chưa chạy mã Java trong hướng dẫn.
- Mã liên quan: UC-12, ADR-004.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`, `docs/dev-guides/README.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: hướng dẫn tìm kiếm nhà cung cấp theo ngữ nghĩa với Qdrant

- Nội dung: hướng dẫn mở rộng sau giai đoạn 1 cho ô từ khóa của UC-12: embedding bằng Voyage AI (`voyage-4`, 1024 chiều), lưu vector trong Qdrant, đồng bộ bằng tác vụ theo lịch so bản băm văn bản, ghép kết quả khớp tên với kết quả gần nghĩa rồi lọc bằng SQL hiện có, tự quay về khớp tên khi Qdrant hoặc Voyage lỗi. Văn bản gửi đi chỉ gồm dữ liệu hồ sơ công khai. Còn mở: ADR mới thay hướng pgvector của ADR-004, câu hỏi nghiệp vụ về thứ tự kết quả khi có từ khóa (BR-12.4).
- Mã liên quan: UC-12, ADR-004, ADR-006.
- File: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md` (mới), `docs/dev-guides/README.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: kế hoạch tự kiểm thử toàn luồng trước buổi demo

- Nội dung: checklist ba phần: luồng chính theo năm task của kế hoạch demo, 20 bước kiểm các trường hợp có sẵn trong dữ liệu (hợp đồng, bảng giá, đơn, bảng kê, xác minh, tài khoản), 9 bước kiểm tình huống lỗi và phân quyền; kèm bước chuẩn bị và lịch chia hai buổi theo giờ mở, đóng ca.
- Mã liên quan: 26 UC giai đoạn 1.
- File: `docs/ke-hoach-tu-test.md` (mới).
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-30, Mai Văn Khai và Claude: file SQL dựng cơ sở dữ liệu demo đầy đủ, thêm dữ liệu nhiều trường hợp

- Nội dung: thêm `demo-full.sql` (cấu trúc bảng, lịch sử Flyway đến V27, toàn bộ dữ liệu), dựng một cơ sở dữ liệu trống bằng một lệnh `psql`, không cần chạy backend trước. Bổ sung dữ liệu: 6 doanh nghiệp mới (congty7 đến congty12) hợp tác với Bếp Phúc Lộc để có hợp đồng ở đủ 9 trạng thái, bảng giá đủ 7 trạng thái, yêu cầu chấm dứt và hủy hợp đồng (đang mở, đã chấp nhận, bị từ chối), 20 đơn hàng của Hòa Bình (có đơn nhận thiếu, đơn do bếp hoàn thành, đơn đang giao, đã giao), bảng kê đã thanh toán có lần thu bị hủy, bảng kê quá hạn có phiếu chờ xác nhận, bảng kê nháp; lời mời đã hủy, quan hệ hợp tác đã kết thúc; hồ sơ xác minh cần bổ sung (nhà cung cấp mới bep14) và đã gửi lại (Suất Ăn Đông Á); nhân viên bị vô hiệu hóa, chưa kích hoạt. `demo-data.sql` xuất lại từ cùng cơ sở dữ liệu nên hai script nạp cũng có các trường hợp mới. Dữ liệu dùng trong `docs/demo-plan.md` giữ nguyên.
- Mã liên quan: UC-04, UC-06, UC-11, UC-14, UC-16 đến UC-19, UC-21, UC-22, UC-37, UC-38.
- Kiểm tra: dựng từ `demo-full.sql` vào cơ sở dữ liệu trống, backend khởi động được (Flyway hợp lệ), đăng nhập được; nạp `demo-data.sql` bằng `load-demo-data.sh` đạt; chạy backend trên bản sao, các API danh sách và chi tiết hợp đồng, bảng giá, đối tác, bảng kê, sổ đối soát, thực đơn tuần, đơn hàng của nhà cung cấp, doanh nghiệp, nhân viên, quản trị đều trả 200; tác vụ hẹn giờ chạy không lỗi, trạng thái hợp đồng không bị đổi. Chưa mở giao diện để xem từng màn hình.
- File: `development/demo-data/{demo-full.sql (mới),demo-data.sql,README.md}`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-29, Mai Văn Khai và Claude: kế hoạch demo 5 task cho 5 thành viên, email demo qua Gmail thật

- Nội dung: chia buổi demo thành 5 đoạn nối tiếp theo GĐ1 đến GĐ12, GĐ14 của kịch bản, mỗi thành viên một đoạn (4 đến 6 use case, đủ 26 use case giai đoạn 1); mỗi task ghi tài khoản, các bước thao tác, trạng thái giao cho task sau. Email khi demo gửi tới Gmail thật qua SMTP Gmail với mật khẩu ứng dụng (chỉ đổi `application-local.yaml`, không sửa mã), dùng bí danh dấu cộng; lệnh SQL đổi email hai tài khoản demo (Bếp Thủ Đức Xanh, Sao Việt) để thư xác minh, lời mời, hợp đồng hiện trong Gmail. Kiểm thử E2E vẫn dùng Mailpit.
- Mã liên quan: UC-01 đến UC-04, UC-06, UC-11 đến UC-14, UC-16 đến UC-19, UC-21, UC-22, UC-25 đến UC-29, UC-32, UC-34, UC-37, UC-38, UC-41, UC-42.
- Kiểm tra: chưa chạy thử luồng và chưa gửi thử email Gmail; các điểm cần xác nhận ở `docs/demo-plan.md` mục 6.
- File: `docs/demo-plan.md` (mới), `docs/STATUS.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-29, Hà Chí Thanh và Claude: gói dữ liệu demo dùng chung cho cả nhóm (nhánh thanh/ui-redesign)

- Nội dung: thư mục `development/demo-data` chứa dữ liệu demo (13 nhà cung cấp, 6 doanh nghiệp, 120 nhân viên, 41 món, hợp đồng HĐ-2026-0001, 6 thực đơn tuần, 40 đơn hàng), 35 file ảnh món và giấy tờ mẫu, script nạp một lệnh cho PowerShell và bash, hướng dẫn nạp đầy đủ trong `README.md` (điều kiện, các bước, tài khoản demo, lưu ý khi demo, xử lý lỗi, cách tạo lại gói). Trước đây dữ liệu chỉ nằm trên máy chuẩn bị nên thành viên khác pull về không có.
- Bảo mật: tài khoản quản trị trong gói dùng mật khẩu demo chung, không mang mật khẩu của máy cục bộ; bảng `refresh_token`, `account_token` để rỗng; `application-local.yaml` không đưa vào Git.
- Kiểm tra: nạp vào một cơ sở dữ liệu mới do Flyway tạo bảng, script báo đủ số bản ghi; khởi động backend trên cơ sở dữ liệu đó, đăng nhập được bằng mật khẩu demo với quản trị nền tảng, nhà cung cấp, doanh nghiệp, nhân viên; API ảnh món trả ảnh JPEG. Đã xóa cơ sở dữ liệu thử.
- File: `development/demo-data/{README.md,demo-data.sql,Load-DemoData.ps1,load-demo-data.sh,storage/}`, `development/README.md`. Chưa commit.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-29, Hà Chí Thanh và Claude: hoàn thiện giao diện cho buổi demo, sửa hai test backend phụ thuộc thời gian (nhánh thanh/ui-redesign)

- Giao diện (he-thong-giao-dien.md mục 9, điểm 10, 11): tiêu đề các trang danh sách dùng `PageTitle` (ô biểu tượng, tiêu đề, dòng mô tả); điện thoại hiện thông báo nổi phía trên, dưới thanh đầu trang; thanh chọn ngày của đơn hàng và thanh lọc nhân viên không còn vỡ hàng trên điện thoại.
- Backend (UC-01, UC-02): `RegistrationService.resend` tính số giây chờ gửi lại link bằng mili giây làm tròn lên; trước đây cắt theo giây nên có lúc báo "44 giây" thay cho 45 vì thời điểm gửi lưu trong cơ sở dữ liệu chỉ tới micro giây. `SupplierVerificationTests` so thời điểm xác minh với sai số 1 micro giây (PostgreSQL làm tròn, test cũ cắt bớt; test này lỗi cả trên `main`).
- Dữ liệu demo cục bộ (không nằm trong mã nguồn): thêm ảnh cho 10 món, 34/41 món có ảnh; nguồn Wikimedia Commons, giấy phép tự do.
- Lưu ý khi build backend: extension Java của VS Code có thể ghi file `.class` vào `target/classes` trong lúc Maven chạy, gây lỗi "Unresolved compilation problems" hoặc test chạy trên mã cũ; dùng `mvn clean package` trước khi kết luận lỗi.
- Kiểm tra: backend `mvn clean package` 380/380 đạt; frontend `tsc -b`, ESLint, Vitest 152/152, `vite build` đạt. Playwright đủ 130 test: 127 đạt, 2 bỏ qua (có chủ ý), 1 lỗi ở test "thanh tab không che nội dung cuối trang" (cuộn trước khi số liệu tổng quan quản trị tải xong; đo tay khi trang đã tải thì phần tử cuối nằm trên thanh tab). Sửa `e2e/navigation.spec.ts` cuộn và đo lại tới khi ổn định; chạy lại `navigation.spec.ts` trên hai cỡ màn hình: 5 đạt, 1 bỏ qua. Trước khi chạy đã sao lưu dữ liệu demo (kèm ảnh mới), chạy xong đã khôi phục.
- File: `development/frontend/src/components/page-title.tsx` (mới), 16 trang trong `src/app/routes`, `app/provider.tsx`, `features/order/components/order-list.tsx`, `features/account/components/employee-list.tsx`, `e2e/navigation.spec.ts`; backend `service/account/RegistrationService.java`, `test/.../account/SupplierVerificationTests.java`; `design/ui/he-thong-giao-dien.md`. Chưa commit.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-28, Hà Chí Thanh và Claude: làm mới trang công khai, trang danh sách; chạy Playwright (nhánh thanh/ui-redesign)

- Giao diện (he-thong-giao-dien.md mục 9, điểm 8, 9): khối mở đầu trang chủ có ảnh ghép, trang đăng nhập và đăng ký có khung ảnh, logo có biểu tượng, chân trang ghi nguồn ảnh; ảnh đại diện chữ của nhà cung cấp có nền màu; phiếu giao nhận có chuyển ngày và tổng suất; bảng kê có thanh tiến độ thanh toán; tìm nhân viên theo mã, tên, email; thanh bên cho nhãn dài xuống dòng; nút xóa dạng biểu tượng ở bảng gói suất.
- Sửa: thanh bên đổi từ `position: fixed` sang cột kéo dài hết chiều cao trang (trước đó nền tối bị cụt ở trang dài).
- Kiểm tra: `tsc -b`, ESLint, Vitest 152/152 đạt. Playwright: lần chạy đầu lỗi cả 126 test vì máy chưa cài trình duyệt Chromium của Playwright (`playwright install chromium-headless-shell`), đã cài và chạy lại. Lần chạy đủ thứ hai: 96 đạt, 32 lỗi, 2 bỏ qua. Nguyên nhân và cách sửa:
  - Trên điện thoại (375 điểm ảnh) trang rộng hơn màn hình nên nút bị che: ô chọn file ẩn (`sr-only`) bị quy tắc `*:w-full` của `Field` kéo rộng; `FilePicker` thêm `relative` cho `Field` và `max-w-px` cho ô ẩn. Lưới đáp ứng chưa có cột gốc (`grid gap-4 md:grid-cols-2`) đổi thành `grid grid-cols-1 ...` ở mọi biểu mẫu và trang chi tiết để cột không phình theo nội dung.
  - `e2e/db.ts` gửi câu SQL cho psql qua stdin kèm `PGCLIENTENCODING=UTF8`: trên Windows tham số `-c` bị đổi sang bảng mã hệ thống nên chữ tiếng Việt hỏng.
  - Thẻ món: nút Xóa cùng cỡ `sm` với nút Sửa; test "mã món không đè ô tên món" cập nhật theo bố cục thẻ.
  - Mô phỏng thanh toán (scenario, statements) cần `app.payment.demo-mode: true` trong `application-local.yaml` trên máy (file cục bộ, không commit; mẫu `application-local.example.yaml` đã có).
  Chạy lại theo đợt sau khi sửa: 32 test lỗi chạy lại còn 4 lỗi (28 đạt, gồm kịch bản GĐ1 đến GĐ12 và bảng kê); sửa tiếp thì 4 test đó đạt; cuối cùng chạy lại `contract`, `responsive`, `dish-bank` trên cả hai cỡ màn hình sau khi đổi lưới: 23 đạt, 1 bỏ qua (có chủ ý).
- Chạy lại toàn bộ (cùng ngày, sau các sửa trên):
  - Frontend: `tsc -b`, ESLint, Vitest 152/152, `vite build` đạt.
  - Playwright đủ 130 test: 127 đạt, 2 bỏ qua (có chủ ý), 1 lỗi ở điện thoại do thông báo nổi ở góc dưới che nút vừa bấm. Sửa: điện thoại hiện thông báo ở giữa phía trên, dưới thanh đầu trang (`app/provider.tsx`, he-thong-giao-dien.md mục 9 điểm 10); chạy lại toàn bộ test cỡ điện thoại: 64 đạt, 1 bỏ qua, 0 lỗi. Máy tính không đổi vị trí thông báo.
  - Backend (biên dịch sạch, 380 test): 378 đạt, 2 lỗi phụ thuộc thời gian, không thuộc phần nhánh này sửa: `SupplierVerificationTests.verifyMarksSubmissionAndSupplierVerifiedAndEmailsSupplier` (test cắt thời điểm xuống micro giây trong khi PostgreSQL làm tròn, lệch 1 micro giây; lỗi cả trên `main`) và `RegistrationTests.resendWithinOneMinuteOfLastLinkIsRejected` (mong "45 giây" nhận "44 giây" khi máy chậm; lần chạy trước đạt). Lần chạy đầu còn lỗi `PortalContentTests.validation` do file `.class` cũ trong `target/`; biên dịch sạch thì đạt.
- Trước khi chạy đã sao lưu cơ sở dữ liệu demo và thư mục lưu file, chạy xong đã khôi phục.
- File: `development/frontend/src/app/routes/public/{public-shell,portal-pages,login-page}.tsx`, `features/supplier/components/{public-avatar,supplier-card}.tsx`, `features/order/components/order-list.tsx`, `features/payment/components/statement-list.tsx`, `features/account/components/employee-list.tsx`, `features/menu/components/package-list.tsx`, `app/routes/app-layout.tsx`; `design/ui/he-thong-giao-dien.md`. Chưa commit.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-28, Hà Chí Thanh và Claude: làm mới giao diện, thêm ảnh món (nhánh thanh/ui-redesign)

- Giao diện (he-thong-giao-dien.md mục 9, chờ nhóm xác nhận): phông Be Vietnam Pro; biến màu `--brand-tint`, `--brand-deep`, thanh bên; thanh bên tối trên máy tính thay hàng tab, điện thoại giữ thanh tab dưới cùng; trang tổng quan nhà cung cấp và doanh nghiệp có khối chào kèm ảnh, ô số liệu, đơn hôm nay, việc cần làm, bảng kê còn nợ, lối tắt; ngân hàng món dạng lưới thẻ có ảnh và ô tìm kiếm; ô thay ảnh theo loại món; thực đơn nhân viên xem trước món có ảnh, hộp chọn món dạng thẻ ảnh.
- Backend (UC-32): `GET /api/employee/dishes/{id}/image` trả ảnh món nếu món có trong thực đơn tuần của công ty người xem (khác công ty hoặc món không có ảnh trả 404); `DishRef` thêm `hasImage`. Test mới `BookingTests.dishImageForEmployees`.
- Ảnh: chín ảnh minh họa trong `development/frontend/public/images` kèm `CREDITS.md` (Wikimedia Commons). Ảnh món của dữ liệu mẫu tải lên qua API trên máy cục bộ, không nằm trong mã nguồn.
- Kiểm tra: backend `BookingTests` 20/20, `DishBankTests` 15/15; frontend `tsc -b`, ESLint, Vitest 152/152 đạt; chụp màn hình 1440 và 375 điểm ảnh, không tràn ngang. Chưa chạy Playwright (e2e có dựa vào nhãn "Menu", "Thanh tab", "Đăng xuất", đã giữ nguyên).
- File: `development/frontend/src/index.css`, `app/routes/app-layout.tsx`, `app/routes/dashboard-data.ts`, `app/routes/dashboard-widgets.tsx`, `app/routes/supplier/dashboard-page.tsx`, `app/routes/company/dashboard-page.tsx`, `components/{stat-tile,page-hero,panel,dish-thumb,dish-visual}.tsx`, `lib/dish-image.ts`, `features/menu/components/dish-tab.tsx`, `features/order/components/{employee-menu-view,booking-dialog}.tsx`, `features/account/components/notification-bell.tsx`, `lib/api/schema.d.ts`, `package.json`, `public/images/`; backend `EmployeeMenuController`, `DishService`, `DishRepository`, `EmployeeMenu`, `BookingService`, `BookingTests`; `design/ui/he-thong-giao-dien.md` mục 9. Chưa commit.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: sửa lỗi gửi song song vượt giới hạn 5 lần sai mật khẩu (UC-03)

- Lỗi (review `AuthService.login`): trạng thái khóa được đọc không khóa dòng, nên N yêu cầu sai mật khẩu gửi cùng lúc đều được so BCrypt, vượt giới hạn 5 lần trong 15 phút (BR-03.5). Test mới tái hiện trên mã cũ: 10 lần gửi cùng lúc đều nhận 401, không lần nào bị chặn.
- Sửa: `UserAccountRepository.findByEmailForLogin` có `@Lock(PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`), các lần đăng nhập cùng tài khoản xếp hàng. `AuthService.login` sửa bộ đếm và `lockedUntil` trực tiếp trên entity; xóa `incrementFailedLogins`, `failedLoginCount` và lần `findById` đọc lại (giữ `resetFailedLogins` cho `ProfileService`).
- Mai Văn Khai comment lại lời gọi `passwordEncoder.matches(password, dummyHash)` cho mã đơn giản trong phạm vi đồ án; phần chống đo thời gian của BR-03.6 tạm không bảo đảm, ghi ở mục Điểm cần xem lại của hướng dẫn UC-03.
- Test: `AuthTests.concurrentWrongPasswordsStillLockAfterFive` (10 luồng, đúng 5 lần 401 và 5 lần 429). `AuthTests` 13/13, toàn bộ backend 379/379 đạt. Frontend không đổi, không chạy Playwright.
- Tài liệu: `docs/dev-guides/uc-03-dang-nhap.md` mục 2.4, 2.5, 3, 4.1, 5.1, 5.2, 6, 7 (bước 2, 3), 8.2 (bài tập 3) và mốc mã.
- File: `development/backend/src/main/java/www/n14/repository/account/UserAccountRepository.java`, `service/account/AuthService.java`, `src/test/java/www/n14/account/AuthTests.java`, `docs/dev-guides/uc-03-dang-nhap.md`. Nhánh `khai/UC-03-khoa-dong-dang-nhap`, chưa commit.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: viết lại hướng dẫn UC-03 theo prompt mới (bản mẫu)

- Viết lại `docs/dev-guides/uc-03-dang-nhap.md` theo `prompt-dev-guider.md` (408 dòng, mốc mã `51fe4bd`): tổng quan, sáu khái niệm mới (BCrypt, dò tài khoản bằng đo thời gian, transaction và `noRollbackFor`, `UPDATE` nguyên tử, khóa dòng, React Context), bản đồ mã, luồng đăng nhập có sơ đồ Mermaid, năm đoạn code then chốt, bảng 23 tình huống gắn với tên test, tám bước tự dựng lại, thực hành, mục "Điểm cần xem lại" (bốn điểm, trong đó: hết phiên 30 phút đo từ lần làm mới chứ không từ thao tác gần nhất; 0.4 ghi `last_used_at` được cập nhật là chưa khớp mã; `design/ui/UC-03-dang-nhap.md` còn mô tả cũ của `/` và `/forgot-password`). UC-03, BR-03.1 đến BR-03.10.
- Kiểm tra: `AuthTests` 12/12, Vitest `token.test.ts` và `login-form.test.tsx` 7/7 đạt; chưa chạy Playwright `login.spec.ts`. Không sửa mã.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: viết lại prompt hướng dẫn học code theo UC

- Viết lại `docs/dev-guides/prompt-dev-guider.md` (bản gốc của Mai Văn Khai, chưa commit): mỗi hướng dẫn UC vừa giải thích mã đã dựng vừa giữ phần tự dựng lại; đặt mức người đọc (đã biết Java, SQL cơ bản); kiến thức nền dồn về giai đoạn 0, UC chỉ giải thích khái niệm mới; luồng xử lý làm xương sống, ba đến năm đoạn code then chốt; bảng tình huống gắn với BR-xx và tên test; dẫn mã bằng đường dẫn và tên method; theo WR-01 đến WR-50; Mermaid chỉ minh họa học tập (ADR-002). Chưa viết lại hướng dẫn UC nào.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: chạy Playwright sau khi đổi màu

- Lượt 1 lỗi do môi trường: `application-local.yaml` trỏ `mealplatform_demo`, Playwright tự bật backend nên dữ liệu E2E ghi vào cơ sở dữ liệu demo trong khi test đọc `mealplatform` (lỗi "Không thấy email kích hoạt"). Để lại trong `mealplatform_demo` 97 tài khoản `e2e+…@example.test` trạng thái `PENDING_ACTIVATION` cùng bản đăng ký và email trong hàng đợi; năm tài khoản demo cố định không đổi. Đã xóa theo yêu cầu của Mai Văn Khai trong một transaction: 97 dòng mỗi bảng `account_token`, `notification_outbox`, `pending_registration`, `user_account` (chưa kích hoạt nên chưa có doanh nghiệp, nhà cung cấp); `mealplatform_demo` còn đúng năm tài khoản demo.
- Lượt 2 chạy kèm `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5678/mealplatform` cho backend (chỉ `spring-boot:run`, không dùng với `mvnw test`): 128 đạt, 2 bỏ qua có chủ đích, 0 lỗi (20,4 phút).
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: thêm màu "cần chú ý" cho khối báo việc đang chờ

- Khối "Có N hồ sơ chờ xác minh" ở trang chủ quản trị mang màu thương hiệu `#008272`, gần màu thành công nên dễ đọc thành đã xong. Thêm biến `--attention: #ffd166` và `--attention-foreground: #111111` (Mai Văn Khai chọn; chữ đen 13,10:1), lớp `bg-attention`, `text-attention-foreground`. Quy tắc: màu thương hiệu chỉ cho trang trí, nút, logo; khối báo trạng thái hoặc việc cần làm dùng màu theo nghĩa.
- File: `development/frontend/src/index.css`, `app/routes/admin/dashboard-page.tsx`; `design/ui/he-thong-giao-dien.md` (mục 2.1, 2.5, 5), `xem-truoc-giao-dien.html` (khối "Bảng giá chờ xác nhận" dùng `block-attention`) cùng hai ảnh `xem-truoc-giao-dien-*.png` chụp lại. Cùng nhánh `refactor-brand-color-tokens-2026-11-27`, chưa commit.
- Quay lại: trong `dashboard-page.tsx` đổi `bg-attention text-attention-foreground` thành `bg-brand-primary text-brand-primary-foreground`, xóa hai biến `--attention` trong `index.css` (cả hai dòng `--color-attention` trong `@theme`); hoặc chỉ đổi giá trị `--attention`.
- Kiểm tra: build, lint, Vitest 152/152 đạt; đã xem ảnh trang xem trước 1280 px. Chưa xem trang chủ quản trị thật (backend không chạy), chưa chạy Playwright.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: đổi màu thương hiệu, gom màu về bốn biến

- Theo yêu cầu: màu vàng `#FFE86D` đổi thành `#008272`, xanh dương `#73CAFB` đổi thành `#D5E5F3`; vòng focus `--ring` giữ `#73CAFB`. Chữ trên màu chính chuyển sang trắng (chữ đen chỉ đạt 3,99:1); thẻ câu hỏi thường gặp thêm đổ bóng vì khối màu phụ gần trùng nền trang.
- Để sau này đổi màu chỉ sửa một chỗ: đổi tên biến `--brand-yellow`, `--brand-blue` thành `--brand-primary`, `--brand-secondary`, thêm `--brand-primary-foreground`, `--brand-secondary-foreground`; `--accent`, `--accent-foreground` lấy theo màu chính. Biến thể nút `brand-blue` đổi tên thành `brand-secondary`. Cách đổi và lịch sử giá trị ghi ở `design/ui/he-thong-giao-dien.md` mục 2.5.
- Nhánh `refactor-brand-color-tokens-2026-11-27` (tách từ `main` sau PR #28), chưa commit.
- File: `development/frontend/src/index.css`, `components/ui/button.tsx`, `app/routes/app-layout.tsx`, `app/routes/admin/dashboard-page.tsx`, `app/routes/public/portal-pages.tsx`, `app/routes/public/public-shell.tsx`; `design/ui/he-thong-giao-dien.md` (mục 1, 2.1, 2.4, 2.5 mới, 3a, 4, 5, 7), `xem-truoc-giao-dien.html`, `xem-truoc-cong-thong-tin.html` (biến và tên lớp theo vai trò) cùng 8 ảnh chụp `xem-truoc-*.png` chụp lại.
- Quay lại màu cũ, chọn một trong hai cách:
  1. Chỉ đổi giá trị: trong `:root` của `index.css` đặt `--brand-primary: #ffe86d; --brand-primary-foreground: #111111; --brand-secondary: #73cafb; --brand-secondary-foreground: #111111;`, sửa tương tự `:root` của hai trang xem trước. Giữ cấu trúc biến mới.
  2. Bỏ toàn bộ thay đổi: khi chưa commit, `git checkout main` rồi `git restore` các file trên (hoặc xóa nhánh); khi đã commit, `git revert <commit>`.
- Kiểm tra: `npm run build` (gồm `tsc`), lint, Vitest 152/152 đạt; đã xem ảnh hai trang xem trước ở 1280 px và 375 px. Chưa chạy Playwright, chưa xem ứng dụng thật (backend không chạy); không có test chụp ảnh so sánh nên test không phát hiện lỗi màu.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-27, Mai Văn Khai và Claude: handoff đợt dọn cuối

- Cập nhật `docs/STATUS.md` (đợt dọn cuối sang Đã xong, bước tiếp theo: commit `khai/dot-don-cuoi`, bật Mailpit, thử luồng demo); tạo `docs/handoff/2026-11-27-mai-van-khai-dot-don-cuoi.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: gửi lại email kích hoạt có thời gian chờ, nút gửi lại ở trang đăng nhập

- Email kích hoạt: hàng đợi gửi mỗi 5 giây thay vì 30 giây (`app.mail.send-delay` mặc định PT5S). Để lỗi SMTP ngắn không làm hết 5 lần thử trong khoảng 25 giây, V27 thêm cột `next_attempt_at` cho `notification_outbox`: lần thử sau cách lần lỗi trước 30 giây, 1, 2, 4 phút (`OutboxSender.RETRY_BASE`, `NotificationOutboxRepository.findDue`).
- Gửi lại link (UC-01 luồng 6a): cách lần gửi trước dưới 60 giây thì trả 429 "Vui lòng đợi N giây rồi gửi lại." kèm `retryAfterSeconds`; khóa dòng bản đăng ký khi gửi lại. Chặn dò mã bản đăng ký để dội email qua API công khai.
- Đăng nhập (UC-03): đúng mật khẩu nhưng tài khoản chưa kích hoạt thì trả kèm `registrationId`; trang đăng nhập hiện nút "Gửi lại email kích hoạt". Nút gửi lại dùng chung `ResendActivationButton` ở trang đăng ký, trang kích hoạt, trang đăng nhập; đếm ngược 60 giây sau khi gửi.
- Chưa bổ sung vào đặc tả UC-01, UC-03 (ghi ở `docs/backlog-loi-nho.md`).
- Kiểm tra: backend 378/378 (thêm 1 test thời gian chờ; test hàng đợi kiểm thêm thời gian chờ thử lại); `tsc`, lint, Vitest 152/152 (thêm 1 test); Playwright `register-company`, `register-supplier`, `login` 24/24 ở hai cỡ màn hình (sửa ca gửi lại: trong 60 giây thì kiểm câu chờ và nút đếm ngược; ca nhà cung cấp lùi hạn link qua `ageActivationLinks` để kiểm gửi lại thành công). Playwright toàn bộ trên backend đã có V27: 128 đạt, 2 bỏ qua có chủ đích, không ca nào lỗi (19,8 phút).
- Sự cố: lúc chạy test backend, biến môi trường `SPRING_DATASOURCE_URL` trỏ nhầm vào `mealplatform` nên bộ test xóa dữ liệu của cơ sở dữ liệu E2E này. Đã tạo lại schema `public` (Mai Văn Khai đồng ý), migration nạp lại dữ liệu gốc; dữ liệu E2E cũ mất. `mealplatform_demo` không bị ảnh hưởng.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: làm cổng thông tin cho khách và màn hình quản trị nội dung

- Ba trang giới thiệu `/` (khách), `/home`, `/for-companies`, `/for-suppliers` theo `design/ui/cong-thong-tin-khach.md` (đã xác nhận); thanh đầu trang và chân trang chung cho mọi trang công khai; ô tìm nhanh truyền `q`, `province`, `wardId` sang `/suppliers`; bỏ trang mẫu `/meal-types`.
- Quản trị nền tảng sửa câu chữ ba trang ở `/admin/portal-content` (theo yêu cầu, ngoài 26 UC; chưa đưa vào đặc tả, kịch bản, ERD, Class Diagram, báo cáo). V26 bảng `portal_content` một dòng, nội dung JSONB, khóa lạc quan; API `GET /api/public/portal-content`, `GET`, `PUT /api/admin/portal-content`. Ghi đủ để chuyển và mở rộng ở mục 10 của file thiết kế; thêm một dòng vào `docs/backlog-loi-nho.md`; cập nhật `design/ui/sitemap-va-phan-quyen.md`.
- Kiểm tra: backend 377/377 (thêm `PortalContentTests` 4 test); `tsc`, lint, Vitest 151/151 (thêm 8 test), build đạt; Playwright toàn bộ: 126 đạt, 2 lỗi, 2 bỏ qua có chủ đích (thêm `portal.spec.ts`; sửa `navigation.spec.ts` 5 mục menu quản trị và bộ chọn trong `employees.spec.ts`, `register-company.spec.ts`, `register-supplier.spec.ts` vì thanh đầu trang mới cũng có liên kết Đăng nhập, Đăng ký, Nhà cung cấp). Hai ca lỗi: `register-supplier.spec.ts` do bộ chọn trùng liên kết, đã sửa; `verify-supplier.spec.ts` hết 30 giây chờ câu thông báo một lần, chạy lại 3 lần đều đạt (nghi chập chờn khi máy bận). Chạy lại hai file: 14 đạt; đã xem ảnh trang chủ và trang quản trị ở 1280 x 800 và 375 x 812. Kiểm tra không độc lập.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: thiết kế cổng thông tin cho khách

- `design/ui/cong-thong-tin-khach.md` (mới, chờ xác nhận): trang chủ giới thiệu `/` cho khách, `/for-companies`, `/for-suppliers`, thanh đầu trang và chân trang dùng chung của vùng công khai; nội dung lấy từ `analysis/scenario.md` và đặc tả UC-01, UC-02, UC-04, UC-12, UC-22; 9 điểm cần xác nhận ở mục 9. Thêm dòng vào `design/ui/README.md`.
- Bản xem trước tự chứa `design/ui/xem-truoc-cong-thong-tin.html` và 6 ảnh chụp (ba trang, 1280 px và 375 px), không tràn ngang ở cả hai cỡ.
- Mai Văn Khai xác nhận thiết kế ngày 26/11/2026, chốt 9 điểm của mục 9 như đề xuất. Chưa sửa mã; chưa cập nhật `design/ui/sitemap-va-phan-quyen.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: email cố định cho dữ liệu demo

- `DEMO=1` dùng supplier01@gmail.com (nhà cung cấp), admin01@gmail.com (Admin doanh nghiệp), employee01@gmail.com, employee02@gmail.com (nhân viên); chạy thường vẫn sinh email mới mỗi lần. `registerAndActivateSupplier`, `registerAndActivateCompany`, `createPublicSupplier` nhận thêm email tùy chọn; `confirmedContract` nhận `opts` (tên doanh nghiệp, email hai bên).
- Cơ sở dữ liệu `mealplatform` của máy đã có sẵn employee01@gmail.com từ trước nên dựng demo trên cơ sở dữ liệu mới `mealplatform_demo` (ICU `vi`); đã dựng xong.
- Kiểm tra: lint đạt; `scenario.spec.ts` đạt ở hai cỡ màn hình và ở chế độ `DEMO=1` trên `mealplatform_demo`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: đợt dọn cuối (development-plan mục 11, backlog), nhánh `khai/dot-don-cuoi`

- Playwright toàn bộ trước khi sửa (`main` sau PR #27): 122 đạt, 2 bỏ qua có chủ đích.
- Backlog đã sửa: giới hạn 500 cơ cấu món mỗi gói (UC-28); số món mặc định không vượt số cơ cấu món (UC-27); giao, nhận tối đa 500 dòng suất (UC-37, UC-38); bản nháp bảng giá chưa từng gửi trả 404 cho doanh nghiệp (UC-17); lập hợp đồng khóa dòng doanh nghiệp và kiểm ACTIVE (UC-18, BR-42.2); nhắc công bố bỏ qua hợp đồng có ngày phục vụ cuối trước tuần cần nhắc (BR-29.4, UC-21); tiêu đề email bỏ ký tự xuống dòng; trường chữ của hợp đồng từ chối ký tự điều khiển (UC-18); bản scan tải về dạng đính kèm (UC-19); `ReasonDialog` xóa lỗi khi gõ. BR-17.4 đã làm ở đợt 7a, chỉ cập nhật trạng thái. Đối chiếu 31 mã BIN với api.vietqr.io: khớp hết, không sửa V20.
- Kiểm thử theo kịch bản và dữ liệu demo (mục 11 bước 1, 2): `frontend/e2e/scenario.spec.ts` nối GĐ1 đến GĐ12 của `analysis/scenario.md` (An Phát, Phúc Lộc, anh Minh AP0123, chị Hoa AP0456) tới thanh toán mô phỏng; `DEMO=1` dừng ở bảng kê chờ thanh toán, mở đặt món các ngày còn lại của tuần, ghi tài khoản ra `test-results/demo-accounts.txt`. `confirmedContract` nhận thêm tên doanh nghiệp; `db.ts` thêm `openShiftsFrom`.
- Hiệu năng (bước 3, NFR-04, BR-32.11): `PerformanceTests` 300 lượt đặt theo lượt 100 yêu cầu đồng thời, p95 437 ms, chậm nhất 546 ms; chốt ca 300 lượt 79 ms (MockMvc, chưa tính mạng).
- Đóng gói (bước 4): hoãn tới sau buổi demo theo yêu cầu, ghi ở `docs/development-plan.md` và `docs/backlog-loi-nho.md`.
- Tài liệu (bước 5): `analysis/use-cases.md` (UC-32), `analysis/conclusion.md` (5.2 Hạn chế), `docs/development-plan.md` mục 11, `docs/backlog-loi-nho.md` (13 dòng chuyển trạng thái, 2 dòng mới).
- File mã: `MealPackageService`, `MenuSetupService`, `MenuScheduleService`, `OrderViews`, `PriceListService`, `ContractService`, `CompanyLockService`, `OutboxSender`, `ContractFiles`; test `PriceListTests`, `MealPackageTests`, `ContractTests`, `ScheduledJobsTests`, `PerformanceTests` (mới); frontend `components/reason-dialog.tsx`, `e2e/scenario.spec.ts` (mới), `e2e/menu-helpers.ts`, `e2e/db.ts`.
- Kiểm tra: backend 373/373; `tsc`, lint, Vitest 143/143; `scenario.spec.ts` đạt ở hai cỡ màn hình và ở chế độ `DEMO=1`. Chưa có test cho giới hạn 500 dòng suất và cho tiêu đề email (thay đổi một dòng). Kiểm tra không độc lập.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: viết lại hướng dẫn tự code UC-42

- `docs/dev-guides/uc-42-khoa-doanh-nghiep.md` viết lại theo mã lượt 9c: mục 2 đến 4 khớp cách chặn truy cập có sẵn (`AuthService`, `CurrentUserConverter`) và V25; mục 5 gồm 11 bước từ migration tới E2E, mỗi bước có Mục đích, File, Làm, Vì sao, Kiểm tra; mục 6 bảng T9-50 đến T9-58, T9-72, T9-74 kèm tên test; thêm ghi chú khi dựng. Mọi file mã trong thay đổi của lượt 9c xuất hiện ở ít nhất một bước.
- Sửa cột Code của UC-42 trong `analysis/use-cases.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: đợt 9 lượt 9c, UC-42 khóa và mở khóa doanh nghiệp (`/orchestrate`, chế độ một phiên)

- Theo `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` mục 5, 7, 8 (đã xác nhận 26/11); ghi chú khi làm ở mục 11. UC-42, BR-42.1 đến BR-42.8, G-26, G-27, BR-03.7, BR-13.7, Q-61, Q-64, Q-71, Q-73, Q-75.
- Backend: V25 `company.activated_at` (lệch mục 8 "không đổi schema" vì danh sách cần ngày kích hoạt); `CompanyLockService`, `AdminCompanyController` (`GET /api/admin/companies`, `GET /{id}`, `POST /{id}/lock`, `POST /{id}/unlock`), `AdminCompanyDtos`; khóa dòng doanh nghiệp, kiểm hợp đồng chưa kết thúc kể cả bản nháp, thu hồi refresh token của mọi tài khoản (`RefreshTokenRepository.revokeCompany`), hủy lời mời `SENT`, `VIEWED`, ghi `company_lock_log` kèm người thực hiện, email `company-lock-changed` cho Admin đang hoạt động; mở khóa kiểm mã số thuế trùng, chỉ mục `ux_company_tax_code_active` làm chốt chặn.
- Frontend: trang `/admin/companies` (tìm theo tên hoặc mã số thuế, lọc trạng thái, bảng trên máy tính, thẻ trên điện thoại) và `/admin/companies/:id` (thông tin, Admin, hợp đồng chưa kết thúc, lịch sử, hộp thoại lý do khóa, mở khóa); ô "Doanh nghiệp đang bị khóa" mở danh sách đã lọc; bỏ trang chờ `todo`, `RoleHomePage`; kiểu sinh lại bằng `gen:api`.
- Tài liệu: `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 1, `design/review/2026-11-16-kiem-tra-so-do.md` (sinh lại), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md` (3 dòng 9c), `docs/STATUS.md`.
- Kiểm tra: backend 373/373 (thêm `CompanyLockTests` 9 test, T9-57 gắn vào `RegistrationTests`); `tsc`, lint, Vitest 143/143 (thêm `company-admin.test.tsx` 5 test), build đạt; Playwright toàn bộ: 120 đạt, 2 hỏng, 2 bỏ qua có chủ đích. Hai ca hỏng là `navigation.spec.ts` còn chờ câu của trang tạm UC-42; đã sửa và chạy lại `navigation.spec.ts`, `admin-companies.spec.ts`: 7 đạt, 1 bỏ qua có chủ đích. Mọi mã ca T9-50 đến T9-58, T9-72, T9-74 có test; đã xem ảnh hai trang mới và hộp thoại khóa ở 375 x 812 và 1280 x 800. Tự kiểm QA không lỗi Critical, Major; tự kiểm Security PASS (4 endpoint dưới `/api/admin/**` chỉ cho `PLATFORM_ADMIN`, người thực hiện lấy từ `CurrentUser`, lý do giới hạn 1000 ký tự, từ khóa tìm thoát ký tự đại diện, khóa dòng doanh nghiệp). Kiểm tra không độc lập.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: đợt 9 lượt 9b, UC-21 kết thúc hợp đồng và quan hệ hợp tác (`/orchestrate`, chế độ một phiên)

- Thiết kế `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` cho UC-21 (9b) và UC-42 (9c), Mai Văn Khai xác nhận gồm các đề xuất mục 9; ghi chú lượt 9b ở mục 10. UC-21, BR-21.1 đến BR-21.12, G-28, BR-16.9, BR-32.12, Q-32, Q-66 đến Q-69, Q-71, Q-94.
- Backend: V24 (`contract.termination_date`, `contract.expiry_reminded_at`, bảng `contract_termination_request`); `TerminationService` (đơn phương, thỏa thuận, hủy hợp đồng `CONFIRMED`, xác nhận, từ chối, rút, kết thúc quan hệ); `ContractService.transitionScheduled` thêm `TERMINATED`, nhắc hết hạn 30 ngày, hủy lượt đặt sau ngày phục vụ cuối khi `EXPIRED`, `TERMINATED`; `ContractRules` tính theo ngày phục vụ cuối; `OrderCloseService` không tạo đơn cho hợp đồng bị hủy hoặc ngày sau ngày chấm dứt; bảng kê kỳ cuối kết thúc ở ngày chấm dứt; bảng giá nháp không sửa được khi quan hệ đã kết thúc; `BookingCancellation`, `ContractNotices`, hai controller.
- Frontend: khung "Chấm dứt hợp đồng" (`termination-panel.tsx`, `termination-rules.ts`) trên trang hợp đồng hai bên, dải cảnh báo `TERMINATING`, nhãn trạng thái mới; nút "Kết thúc quan hệ hợp tác" và nhãn "Đã kết thúc" trên trang đối tác; kiểu sinh lại bằng `gen:api`.
- Tài liệu: `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD, `design/review/2026-11-16-kiem-tra-so-do.md` (sinh lại), `analysis/uc/uc-specs.md` (câu thông báo khi thành công của UC-21), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md` (3 dòng cũ xử lý, 2 dòng mới), `docs/STATUS.md`.
- Kiểm tra: backend 364/364 (thêm `TerminationTests` 17 test, T9-41, T9-45); `tsc`, lint, Vitest 138/138, build đạt; Playwright toàn bộ 120 đạt, 2 bỏ qua có chủ đích; mọi mã ca T9-20 đến T9-45, T9-71, T9-74 có test; đã xem ảnh trang mới ở 375 x 812 và 1280 x 800. Tự kiểm QA không lỗi Critical, Major; tự kiểm Security PASS (10 endpoint mới thuộc nhóm `/api/company/**`, `/api/supplier/**` theo vai trò, hợp đồng và quan hệ lọc theo tổ chức của `CurrentUser`, yêu cầu lọc theo hợp đồng nên id của hợp đồng khác trả 404, khóa dòng hợp đồng và chỉ mục duy nhất chống gửi trùng). Kiểm tra không độc lập.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-26, Mai Văn Khai và Claude: sửa ba mục bảo mật trong backlog

- Ảnh (UC-25, UC-11): `FileStorage.serve` trả mọi file ảnh kèm `Content-Security-Policy: default-src 'none'; sandbox`; PDF giữ nguyên.
- Quên mật khẩu (UC-41, BR-41.4): mỗi email nhận tối đa 3 link mỗi giờ, quá thì vẫn trả cùng câu nhưng không gửi; đếm theo `account_token`, không thêm bảng. Chưa giới hạn theo IP.
- Refresh token (UC-03, NFR-01): V23 thêm `refresh_token.replaced_by_id`; token vừa xoay vòng dùng lại được trong 10 giây nếu phiên nối tiếp chưa bị thu hồi.
- Test chập chờn `meal-package.spec.ts` trên mobile: trace cho thấy thanh tab che nút, không phải mất phiên; thêm `scroll-padding-bottom` cho `html` trên điện thoại.
- Kiểm tra: backend 345/345 (thêm test trong `AuthTests`, `ProfileTests`, assert CSP trong `DishBankTests`); build frontend đạt; Playwright toàn bộ trước khi sửa CSS: 113 đạt, 1 hỏng (test chập chờn trên), 2 bỏ qua có chủ đích; sau khi sửa, `meal-package.spec.ts` mobile lặp 5 lần đạt và Playwright toàn bộ 114 đạt, 2 bỏ qua có chủ đích.
- File: `FileStorage.java`, `ProfileService.java`, `AccountTokenRepository.java`, `AuthService.java`, `RefreshToken.java`, `V23__refresh_token_rotation_grace.sql`, `AuthTests`, `ProfileTests`, `DishBankTests`, `frontend/src/index.css`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 1, `docs/dev-guides/0-4-xac-thuc-phan-quyen.md`, `docs/backlog-loi-nho.md`.
- Tiến độ Q-xx: 93/94 đã chốt (không đổi).

## 2026-11-25, Mai Văn Khai và Claude: đợt 9 phần UC-41, tài khoản cá nhân và thông báo (`/orchestrate`, chế độ một phiên, làm trước theo yêu cầu)

- Thiết kế `design/ui/dot-9-tai-khoan-thong-bao.md` (chờ xác nhận; mục 6 là đề xuất đã áp dụng). UC-41, BR-41.1 đến BR-41.6, Q-71 đến Q-73, Q-89, Q-90, NFR-13.
- Backend: V22 (`notification_outbox` thêm `in_app`, `link_path`, `read_at`, `created_at`); `EmailService` tự tạo thông báo trong hệ thống cho email có liên kết trang; `NotificationService`, `NotificationController`; `ProfileService` (sửa thông tin, đổi mật khẩu giữ phiên hiện tại, quên và đặt lại mật khẩu bằng token `RESET_PASSWORD` 24 giờ); `MeResponse` thêm `phone`; mẫu email `password-reset.html`.
- Frontend: trang `/account`, `/forgot-password`, `/reset-password`; chuông thông báo trên thanh đầu trang; `features/account/api/profile.ts`, `profile-schema.ts`, các component; phiên có `setUser`.
- Kiểm tra: backend 340/340 (thêm `ProfileTests`); `tsc`, lint, Vitest 132/132, build đạt; Playwright 113 đạt, 1 chập chờn (`meal-package.spec.ts` mobile, chạy lại đạt), 2 bỏ qua có chủ đích; đã xem ảnh trang mới. Tự kiểm QA không lỗi Critical, Major; Security PASS. Kiểm tra không độc lập.
- File: `development/backend` (V22, `NotificationOutbox`, `EmailService`, `NotificationService`, `ProfileService`, DTO, controller, `RefreshTokenRepository`, mẫu email, test), `development/frontend` (`features/account/**`, `account-page.tsx`, `password-reset-pages.tsx`, `app-layout.tsx`, `router.tsx`, `lib/auth`, `schema.d.ts`, E2E `account.spec.ts`, `db.ts`), `design/api.md`, `design/tools/domain_model.py`, ERD, `analysis/glossary.md`, `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/development-plan.md` (mục 0.6), `docs/backlog-loi-nho.md`, `docs/STATUS.md`.

## 2026-11-25, Mai Văn Khai và Claude: đợt 8 lượt 8b, UC-22 phiếu thanh toán, VietQR, xác nhận và hủy lần thu, quá hạn, sổ đối soát (`/orchestrate`, chế độ một phiên)

- Theo thiết kế `design/ui/dot-8-bang-ke-thanh-toan.md` mục 5 đến 7, 11; ghi chú ở mục 12.2. BR-22.7, BR-22.8, BR-22.11, BR-22.13, BR-22.14, BR-22.17, Q-82, Q-87, Q-93, Q-94.
- Backend: V21; `Payment`, `PaymentStatus`, `PaymentSource`, `PaymentRepository`, `VietQr`, `PaymentService` (tạo phiếu, thông tin thanh toán, mô phỏng, xác nhận, hủy), `LedgerService`, `StatementService.remindOverdue` và tác vụ `ScheduledJobs.remindOverdueStatements`, hai controller; bảng kê 0đ là đã thu đủ.
- Frontend: `payments-section.tsx` (khung Thanh toán, hộp thoại VietQR, xác nhận đã thu, hủy lần thu, nút mô phỏng), `ledger-view.tsx`, thẻ "Bảng kê" và "Sổ đối soát"; thêm thư viện `qrcode.react`.
- Kiểm tra: backend 330/330 (thêm `PaymentTests`, `VietQrTests`, `StatementFixture`); `tsc`, lint, Vitest 130/130, build đạt; Playwright 112 đạt, 2 bỏ qua có chủ đích; đã xem ảnh trang mới hai cỡ màn hình. Tự kiểm QA không lỗi Critical, Major, 4 Minor vào backlog; Security PASS. Kiểm tra không độc lập.
- File: `development/backend` (V21, `entity/payment`, `repository/payment`, `service/payment`, `dto/payment`, `controller/payment`, `ScheduledJobs`, `application.yaml`, `application-local.example.yaml`, test), `development/frontend` (`features/payment/**`, `statements-page.tsx`, `package.json`, `schema.d.ts`, E2E), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD, `design/ui/dot-8-bang-ke-thanh-toan.md`, `design/ui/sitemap-va-phan-quyen.md`, `analysis/use-cases.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`.

## 2026-11-25, Mai Văn Khai và Claude: đợt 8 lượt 8a, UC-22 phương thức thanh toán, lập và gửi bảng kê (`/orchestrate`, chế độ một phiên)

- Theo thiết kế đã xác nhận `design/ui/dot-8-bang-ke-thanh-toan.md` mục 2 đến 4, 11; ghi chú lượt ở mục 12.1. Q-94, BR-22.1 đến BR-22.5, BR-22.9, BR-22.10, BR-22.12, BR-22.15, BR-22.16, BR-37.7, BR-38.6.
- Backend: V20 (`bank` 31 ngân hàng kèm BIN, `document_number_counter`, cột mới của `payment_method`, `statement`); module `payment`: `Bank`, `PaymentMethod`, `Statement`, `BillingPeriods` (kỳ và hạn), `DocumentNumbers` (BK, PM), `PaymentMethodService`, `StatementService`, ba controller; `DeliveryService` tự lập bảng kê chu kỳ Ngày, `OrderDetail` thêm `statementId`.
- Frontend: `features/payment` (API, `payment-rules.ts`, danh sách, chi tiết, nháp, phương thức thanh toán, hộp thoại lập bảng kê); trang `/supplier/statements`, `/supplier/statements/:id`, `/supplier/payment-methods`, `/company/statements`, `/company/statements/:id`; nút "Lập bảng kê" trên trang hợp đồng; liên kết "Xem bảng kê" trên trang đơn.
- Kiểm tra: backend 308/308 (thêm `BillingPeriodsTests`, `PaymentMethodTests`, `StatementTests`); `tsc`, lint, Vitest 129/129, build đạt; Playwright `statements.spec.ts` (mới), `delivery.spec.ts`, `responsive.spec.ts` đạt; đã xem ảnh trang mới hai cỡ màn hình. Tự kiểm QA: không lỗi Critical, Major, 5 Minor vào backlog; Security PASS. Kiểm tra không độc lập.
- File: `development/backend` (V20, `entity/payment`, `repository/payment`, `service/payment`, `dto/payment`, `controller/payment`, `MealOrder`, `MealOrderRepository`, `DeliveryService`, `OrderViews`, `BookingService`, test), `development/frontend` (`features/payment/**`, `app/routes/statements-page.tsx`, `router.tsx`, `navigation.ts`, `supplier/contract-page.tsx`, `order-detail.tsx`, `orders.ts`, `schema.d.ts`, E2E), `design/api.md`, `design/ui/dot-8-bang-ke-thanh-toan.md`, `design/ui/sitemap-va-phan-quyen.md`, `analysis/use-cases.md`, `analysis/uc/uc-specs.md` và `analysis/scenario.md` (BR-22.5), `docs/backlog-loi-nho.md`, `docs/STATUS.md`.

## 2026-11-25, Mai Văn Khai và Claude: Q-94 bảng kê do nhà cung cấp lập; thiết kế đợt 8 (UC-22)

- Chốt Q-94 theo yêu cầu của Mai Văn Khai, bổ sung sau `/ponytail-review` cùng ngày: chu kỳ Tuần, Tháng, Quý do nhà cung cấp lập, hệ thống không tự lập; bảng kê lập ra ở Nháp (`DRAFT`, chỉ nhà cung cấp thấy), sửa được hạn thanh toán, gửi thì cấp số BK, chuyển `UNPAID` và khóa hạn; hạn không trước ngày lập, không sau ngày kết thúc hợp đồng cộng số ngày thanh toán, khi gửi không trước ngày gửi; hạn đề xuất tính từ ngày lập nếu lập muộn; bảng kê chỉ gom đơn có ngày phục vụ trong kỳ, đơn hoàn thành muộn thì lập thêm bảng kê cho chính kỳ đó (bỏ "đơn chuyển kỳ", bảng kê cuối tự động, bảng kê bổ sung "Trễ"); chu kỳ Ngày giữ tự lập khi đơn hoàn thành; lần thu nhận sau hạn gắn nhãn "Trễ hạn"; trang bảng kê của nhà cung cấp có khung "Kỳ chờ lập bảng kê". Thay Q-70, Q-88 và lịch tạo bảng kê của Q-36.
- Đặc tả: UC-22 (quy trình B2, B5; BR-22.1, 22.2, 22.4, 22.5, 22.8 đến 22.10, 22.15, 22.16; trạng thái `DRAFT`; luồng chính thêm bước gửi nên các bước từ 4 cũ lùi 2 số, luồng 4a, 4b, 7a, 9a thành 5a, 5b, 8a, 10a; luồng 1a tự lập cho chu kỳ Ngày, thêm luồng 3a; bỏ luồng 1b, 1c, 1e; ngoại lệ 2.1, 2.2, 4.1 đến 4.3), BR-21.8, UC-21 B4 và luồng 1a.
- Thiết kế đợt 8 `design/ui/dot-8-bang-ke-thanh-toan.md` (chế độ một phiên, nhánh `khai/dot-8-thanh-toan`): hai lượt 8a, 8b; ma trận T8-01 đến T8-73; hợp đồng API; chờ xác nhận.
- File: `analysis/scenario.md` (GĐ12, GĐ13, bảng thông báo, Q-36, Q-70, Q-88, Q-94), `analysis/scenario-narrative.md`, `analysis/uc/uc-specs.md`, `analysis/glossary.md`, `analysis/actors.md`, `analysis/nfr.md` (NFR-06), `design/ui/sitemap-va-phan-quyen.md`, `design/ui/dot-8-bang-ke-thanh-toan.md` (mới), `docs/development-plan.md`, `CLAUDE.md`, `docs/STATUS.md`.
- Còn nợ: vẽ lại Activity UC-22 trong Visual Paradigm; chạy lại `build_uc_section.py` cho báo cáo 3.3.2.
- Tiến độ Q-xx: đã chốt 93/94 (Q-57 sang giai đoạn 2).

## 2026-11-25, Mai Văn Khai và Claude: đợt 7 lượt 7c, UC-37 giao hàng và UC-38 xác nhận nhận hàng (`/orchestrate`, chế độ một phiên)

- Theo thiết kế đã xác nhận `design/ui/dot-7-dat-mon-giao-nhan.md` mục 5, 6, 10.3, 10.4; ghi chú lượt 7c ở mục 11.3.
- Backend: `DeliveryService` (xuất giao, đã giao có số giao và lý do, đánh dấu hoàn thành sau 2 giờ, xác nhận nhận hàng kể cả đơn `DELIVERING`, giá trị đơn theo số nhận, BR-37.1 đến BR-37.9, BR-38.1 đến BR-38.4, Q-81), `SupplierOrderController`, `CompanyOrderController`, tác vụ `ScheduledJobs.remindOverdueOrders` (BR-37.9); `MealOrder` ánh xạ các cột giao nhận, `OrderCompletedBy`. Mọi thao tác khóa dòng đơn.
- Sửa lỗi của lượt 7b do E2E tìm ra: V19 bỏ chỉ mục duy nhất toàn hệ thống trên mã đơn, vì số hợp đồng chỉ duy nhất trong một nhà cung cấp (V14) nên hai nhà cung cấp cùng số hợp đồng làm tác vụ chốt đơn lỗi mãi; thêm test trong `OrderCloseTests` (BR-34.9, Q-92).
- Sửa ba mục backlog của 7b: hủy lượt đặt khi vô hiệu hóa nhân viên khóa dòng nhân viên và `BookingService` kiểm lại tài khoản sau khi khóa (BR-04.7); `dishIds` tối đa 50; thẻ ngày dùng nút `aria-pressed`.
- Frontend: trang `/supplier/orders`, `/supplier/orders/:id` (phiếu giao nhận ưu tiên điện thoại), `/company/orders`, `/company/orders/:id` (xác nhận nhận hàng); `features/order/api/orders.ts`, `order-rules.ts`, `order-list.tsx`, `order-detail.tsx`, `app/routes/orders-page.tsx`; `formatTime`; kiểu sinh lại bằng `gen:api`. E2E `delivery.spec.ts`, `responsive.spec.ts` thêm hai trang danh sách; `publishedWeek` chuyển vào `menu-helpers.ts`; `db.ts` thêm `closeShiftNow`, `setBillingCycle`.
- Tài liệu: `design/ui/dot-7-dat-mon-giao-nhan.md` (11.3), `design/api.md`, `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md` (sửa đường dẫn phiếu giao nhận), `docs/backlog-loi-nho.md` (3 mục 7b đã sửa, 3 mục mới của 7c), `docs/STATUS.md`.
- Kiểm tra: backend 281/281 (thêm `DeliveryTests` 14 test, test V19, test backlog số 1); `tsc`, lint, Vitest 127/127, build đạt; Playwright toàn bộ 110 đạt, 2 bỏ qua có chủ đích; đã xem ảnh bốn trang mới ở 375 x 812 và 1280 x 800. Mọi mã ca T7-50 đến T7-62, T7-70 đến T7-73 có test. Tự kiểm QA: không còn lỗi Critical, Major (lỗi V19 đã sửa); 3 lỗi Minor ghi backlog. Tự kiểm Security: PASS. Kiểm tra không độc lập; chưa chạy `qa-reviewer`, `security-reviewer`.
- Kiểm tra độc lập cho cả 7b và 7c (sau commit `2463b0d`): `qa-reviewer` APPROVED (backend đạt, Vitest 127, Playwright 110 đạt, 2 bỏ qua), `security-reviewer` PASS; không có lỗi Critical, Major hay lỗi bảo mật cần sửa. Bổ sung test còn thiếu: nhà cung cấp khác gọi `/deliver`, `/complete` nhận 404; nhân viên khác cùng doanh nghiệp đổi, hủy lượt đặt nhận 404 (T7-72). Rủi ro và test còn thiếu khác ghi 6 dòng backlog. PR #21 cho cả đợt 7 đã merge vào `main`; handoff `docs/handoff/2026-11-25-mai-van-khai-dot-7c-giao-nhan.md`.
- Tiến độ Q-xx: 92/93 đã chốt (không đổi).

## 2026-11-25, Mai Văn Khai và Claude: đợt 7 lượt 7b, UC-32 đặt món và UC-34 chốt đơn (`/orchestrate`, chế độ một phiên)

- Theo thiết kế đã xác nhận `design/ui/dot-7-dat-mon-giao-nhan.md` mục 3, 4, 10.1, 10.2; ghi chú lượt 7b ở mục 11.2.
- Backend: V18 (`meal_registration` thêm `service_date`, `meal_type_id`, `updated_at`, chỉ mục duy nhất một suất mỗi loại bữa mỗi ngày trên lượt chưa hủy, BR-32.4, Q-83; `meal_order` thêm số thứ tự, bản sao giao hàng, các cột của UC-37, UC-38, chỉ mục duy nhất theo hợp đồng và ngày, theo ngày của ca, theo mã đơn, BR-34.2, BR-34.9, Q-92; `order_line.line_type`). Module `order`: `BookingService` (thực đơn 7 ngày không có giá, số lượng chọn trong ngày, đặt, đổi, hủy có khóa dòng nhân viên và ngày của ca, BR-32.1 đến BR-32.5, BR-32.13), `OrderCloseService` và tác vụ `ScheduledJobs.closeShifts` (mỗi ngày của ca một giao dịch, cờ chốt trước khi đọc lượt đặt, mã đơn, dòng suất và dòng món lưu bản sao, đơn giá theo phiên bản ngày phục vụ, email chốt và email 0 suất, BR-34.1 đến BR-34.10); `EmployeeService.cancelOpenBookings` hủy lượt `PLACED` khi vô hiệu hóa nhân viên (BR-04.7); `SecurityConfig` thêm `/api/employee/**` cho vai trò `EMPLOYEE`.
- Frontend: trang `/employee/menu` (thẻ ngày, thẻ ca, hộp thoại chọn gói, phần, món, đổi, hủy), `src/features/order`, kiểu sinh lại bằng `gen:api`; E2E `employee-menu.spec.ts`, `responsive.spec.ts` thêm trang mới; `menu-helpers.confirmedContract` nhận thêm thời hạn hợp đồng.
- Tài liệu: `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD 0 và 4, `design/review/2026-11-16-kiem-tra-so-do.md` (sinh lại), `analysis/glossary.md` (loại dòng đơn, bên hoàn thành), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md` (5 mục mới của 7b, 1 mục cũ đã sửa), `docs/STATUS.md`.
- Kiểm tra: backend 268/268 (thêm `BookingTests`, `OrderCloseTests`, sửa dữ liệu thử của `DishBankTests` theo V18); `tsc`, lint, Vitest 117/117, build đạt; Playwright toàn bộ 108 đạt, 2 bỏ qua có chủ đích; đã xem ảnh `/employee/menu` ở 375 x 812 và 1280 x 800. Mọi mã ca T7-13, T7-20 đến T7-35, T7-40 đến T7-47, T7-70, T7-71 có test. Tự kiểm QA: không có lỗi Critical, Major; 4 lỗi Minor ghi backlog. Tự kiểm Security: PASS. Kiểm tra không độc lập; chưa chạy `qa-reviewer`, `security-reviewer`.
- Môi trường: sandbox chặn kết nối tới localhost nên `gen:api` và Playwright chạy ngoài sandbox.
- Tiến độ Q-xx: 92/93 đã chốt (không đổi).

## 2026-11-25, Mai Văn Khai và Claude: đợt 7 lượt 7a, loại bữa nạp sẵn và tác vụ theo lịch (`/orchestrate`, chế độ một phiên)

- Thiết kế `design/ui/dot-7-dat-mon-giao-nhan.md` cho cả đợt 7 (ba lượt 7a, 7b, 7c, ma trận T7-01 đến T7-73), Mai Văn Khai xác nhận; giữ hai nút "Chuyển hiệu lực", "Áp dụng bảng giá" làm đường dự phòng; bỏ qua kiểm NFR-04.
- Lượt 7a: V17 nạp Sáng, Trưa, Chiều, Tối kèm giờ mẫu (BR-26.2, BR-26.10); `ScheduledJobs` quét mỗi phút: chuyển hợp đồng `CONFIRMED` sang `ACTIVE`, `ACTIVE` sang `EXPIRED`, bảng giá `CONFIRMED` sang `ACTIVE` (BR-17.4, BR-19.3, BR-21.2); mở ca, lấp ô trống bằng món mặc định hoặc ẩn dòng, ghi lịch sử, báo hai bên (BR-29.9, Q-55, Q-80 (1)); báo tới giờ mở mà tuần chưa công bố, mở ngay khi công bố muộn (BR-29.5); nhắc công bố 17:00 Thứ Sáu (BR-29.4, Q-12).
- File: `V17__meal_types_and_jobs.sql`, `scheduler/ScheduledJobs.java`, `service/menu/MenuScheduleService.java`, `WeeklyMenuService`, `ContractService`, `PriceListService`, `ContractRepository`, `PriceListVersionRepository`, `ShiftDayRepository`, entity `Contract`, `MenuCell`, `ShiftDay`, `MenuCellHistory`, mẫu `mail/menu-notice.html`, `application-test.example.yaml`, test `menu/ScheduledJobsTests` (T7-01 đến T7-12); tài liệu `design/ui/dot-7-dat-mon-giao-nhan.md`, `analysis/use-cases.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`.
- Kiểm tra: backend 241/241; Playwright toàn bộ 104 đạt, 2 bỏ qua có chủ đích. Frontend không đổi nên không chạy lại tsc, lint, Vitest, build. Tự kiểm, chưa có kiểm tra độc lập (qa-reviewer, security-reviewer chạy sau lượt 7b).
- Tiến độ Q-xx: 92/93 đã chốt (không đổi).

## 2026-11-25: Q-93 mã phiếu, thanh toán bằng mã QR và số bảng kê

- Chốt Q-93: mã phiếu PM-<năm>-<5 chữ số>, số bảng kê BK-<năm>-<5 chữ số>, dãy riêng theo nhà cung cấp và năm tạo; nội dung chuyển khoản do hệ thống tạo (`PM-2026-00008 HD20260015`); hộp thoại thanh toán Chuyển khoản có mã VietQR (tạo theo chuẩn NAPAS, không gọi dịch vụ ngoài), ngân hàng chọn từ danh mục; chế độ demo có nút "Xác nhận đã thanh toán" ghi nhận đủ tiền với nguồn "Mô phỏng", môi trường thật ẩn nút; webhook vẫn ở giai đoạn 2.
- File: `analysis/uc/uc-specs.md` (UC-22: B1, B3, BR-22.12, BR-22.14, thêm BR-22.16, BR-22.17, bước 3, 7, luồng 7a, 4b.1, hậu điều kiện), `analysis/scenario.md` (GĐ12 bước 4, Q-86, Q-93, mục 6), `analysis/scenario-phase2.md` (VietQR, khớp mã), `analysis/glossary.md`, `CLAUDE.md`, `docs/STATUS.md`, handoff Q-91.
- Còn lại (đợt 8): danh mục ngân hàng kèm mã BIN, bảng đếm theo nhà cung cấp, loại mã và năm, cột số bảng kê, nguồn ghi nhận của lần thu, cấu hình bật chế độ demo; cập nhật Class Diagram, ERD, `design/api.md` khi thiết kế đợt 8; vẽ lại Activity UC-22.
- Tiến độ Q-xx: 92/93 đã chốt (Q-57 sang giai đoạn 2).

## 2026-11-25: Q-92 mã đơn không chứa loại bữa

- Chốt Q-92: mã đơn dạng `<số hợp đồng>-<yyyyMMdd>-<số thứ tự>` (vd HĐ-2026-0015-20261026-01), số thứ tự đếm theo hợp đồng và ngày phục vụ, cấp lúc tạo đơn; ca không có lượt đặt không giữ số; số không tái sử dụng. Không dùng id của loại bữa (khóa kỹ thuật, khác nhau giữa môi trường).
- File: `analysis/scenario.md` (GĐ10, Q-81 (2), Q-92), `analysis/uc/uc-specs.md` (BR-34.9), `analysis/glossary.md`, `analysis/scenario-phase2.md` (đơn bổ sung), `docs/STATUS.md`, handoff Q-91.
- Phát hiện: danh mục loại bữa (BR-26.2, BR-26.10) chưa có migration nạp sẵn; đưa vào đợt 7.
- Tiến độ Q-xx: 91/92 đã chốt (Q-57 sang giai đoạn 2).

## 2026-11-25: Q-91 mã món và mã gói do hệ thống cấp, bỏ mã nhóm món 

- Chốt Q-91: mã món dạng M00001, mã gói dạng G00001 theo dãy riêng của từng nhà cung cấp, cấp khi lưu, không sửa, không tái sử dụng; nhóm món bỏ mã, tên nhóm duy nhất không phân biệt hoa thường.
- Tài liệu: `analysis/scenario.md` (Q-91, quy tắc GĐ2, đổi mã dữ liệu mẫu), `analysis/scenario-phase2.md`, `analysis/uc/uc-specs.md` (BR-25.1, BR-25.6, BR-28.7, luồng UC-25, UC-28), `analysis/glossary.md`, `CLAUDE.md`, `design/ui/UC-25`, `UC-28`, `design/activity/UC-28` (.md), `docs/dev-guides/uc-27`, `uc-28`.
- Mã: V16 `supplier_code_counter`, `CodeSequence`, sửa DTO, service, repository menu, `PriceListService`; frontend form món, nhóm món, gói; `schema.d.ts` sinh lại bằng gen:api; E2E sửa theo mã mới. Thiết kế: `design/api.md`, `design/ui/UC-25`, `UC-28` (ghi chú Q-91), `design/tools/domain_model.py`, ERD 0 và 2, `schema.sql`, ghi chú cần vẽ lại ở `design/activity/UC-25`, `UC-28`.
- Kiểm tra: backend 228/228; tsc, lint, Vitest 112/112 đạt; Playwright toàn bộ 104 đạt, 2 bỏ qua có chủ đích (chạy với `E2E_DATABASE_URL` cổng 5678).
- Còn lại: vẽ lại Activity UC-25, UC-28 trong Visual Paradigm, chạy lại `build_uc_section.py` cho báo cáo 3.3.2.
- Tiến độ Q-xx: 90/91 đã chốt (Q-57 sang giai đoạn 2).

## 2026-11-25, Mai Văn Khai và Claude: đợt 6 ca ăn, thực đơn phục vụ, thực đơn tuần (`/orchestrate`, chế độ một phiên)

- Nội dung: lần đầu dùng chế độ một phiên (không subagent). Thiết kế `design/ui/dot-6-ca-an-thuc-don.md` kèm ma trận kiểm thử T6-01 đến T6-42, Mai Văn Khai xác nhận, chốt mục 8 như đề xuất. Lượt 6a: V15, entity `MealShift`, `ServingMenu`, `DefaultDish`, `MenuSetupService`, 9 endpoint `/api/supplier/**`; trang `/supplier/contracts/:id/setup`, `/supplier/shifts/:shiftId/serving-menus/new`, `/supplier/serving-menus/:id`, nút "Khung thực đơn", "Thực đơn tuần" trên trang hợp đồng. Lượt 6b: entity `WeeklyMenu`, `ShiftDay`, `MenuCell`, `MenuCellHistory`, `WeeklyMenuService` (khởi tạo theo phiên bản bảng giá từng ngày, điền món, cảnh báo trùng món, công bố kèm email, "Cập nhật cấu hình mới nhất"), 8 endpoint; nối ba hàm chờ của `PriceListService` (BR-16.13, BR-17.3, BR-17.5); trang `/supplier/weekly-menus`, `/supplier/weekly-menus/:id`. Tự kiểm QA tìm ra lỗi Major: `DishBankTests`, `MealPackageTests` có sẵn chèn dữ liệu theo schema cũ, vi phạm ràng buộc V15; đã sửa dữ liệu thử. Tự kiểm Security đối chiếu 17 endpoint: không có lỗi cần sửa; hai rủi ro nhỏ ghi backlog. Kiểm tra không độc lập (cùng một phiên viết và kiểm).
- Kết quả: backend 230/230; `tsc`, lint, Vitest 112/112, build đạt; Playwright toàn bộ 104 đạt, 2 bỏ qua có chủ đích (12,2 phút); đã xem ảnh bốn trang mới ở 1280 x 800 và 375 x 812.
- Mã: UC-26, UC-27, UC-29, BR-16.13, BR-17.3, BR-17.5, BR-26.1 đến BR-26.10, BR-27.1 đến BR-27.7, BR-29.1 đến BR-29.12, Q-67, Q-77, Q-80
- File: `development/backend` (V15, `entity|repository|dto|service|controller/menu/**`, `PriceListService`, `UserAccountRepository`, mẫu email `weekly-menu-*.html`, test `menu/MenuFixture`, `MenuSetupTests`, `WeeklyMenuTests`, sửa `DishBankTests`, `MealPackageTests`), `development/frontend` (`features/menu/**`, `features/contract/components/contract-view.tsx`, `app/routes/supplier/{menu-setup-page,weekly-menus-page}.tsx`, `router.tsx`, `navigation.ts`, `schema.d.ts`, `e2e/{menu-helpers.ts,menu-setup.spec.ts,weekly-menu.spec.ts,responsive.spec.ts}`), `design/ui/dot-6-ca-an-thuc-don.md`, `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD 0 và 4, `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`

## 2026-11-25, Mai Văn Khai và Claude: `/orchestrate` thêm chế độ một phiên, làm mặc định (ADR-008 cập nhật)

- Nội dung: theo yêu cầu của Mai Văn Khai, thêm chế độ một phiên không dùng subagent và đặt làm mặc định; giữ chế độ theo đợt có agent (gọi bằng "dùng agent") và chế độ đầy đủ. Chế độ một phiên thay kiểm tra độc lập bằng ma trận kiểm thử viết trước khi code (mục mới trong file thiết kế đợt), bằng chứng chạy máy và hai lượt tự kiểm QA, Security theo checklist của hai file agent.
- Mã: ADR-008
- File: `.claude/skills/orchestrate/SKILL.md`, `docs/decisions/008-quy-trinh-phat-trien-voi-agent.md`, `CLAUDE.md`, `docs/progress.md`

## 2026-11-25, Mai Văn Khai và Claude: đợt 5 xong, hợp đồng UC-18, UC-19 (lượt 5b), nghiệm thu lượt 5a (`/orchestrate`, chế độ theo đợt)

- Nội dung: lượt 5a (UC-16, UC-17): qa-reviewer APPROVED sau khi frontend-developer sửa M1 (`responsive.spec.ts` thêm năm trang chi tiết, dựng dữ liệu qua API; Orchestrator sửa thêm bước lập bảng giá mẫu), security-reviewer PASS; lỗi nhỏ ghi backlog. Lượt 5b theo thiết kế `design/ui/dot-5-bang-gia-hop-dong.md` mục 5, 6, 9.6 đến 9.8: backend-developer làm entity `Contract`, `ContractScope`, `DeliveryAddress`, `ContractTemplate`, `ContractService`, `ContractRules`, `ContractPdf` (openhtmltopdf-pdfbox, mẫu Thymeleaf, phông Noto Sans), hai controller và `ContractFiles`, sáu mẫu email, email kèm file qua outbox, nối các phần để trống chờ 5b (đối tác, trang tổng quan); frontend-developer làm `/supplier/contracts/:id`, `/company/contracts/:id`, thẻ "Hợp đồng", ô trang tổng quan, `e2e/contract.spec.ts`. Khi gộp, Orchestrator chạy `gen:api` và đổi tên record lồng trùng tên làm springdoc sinh sai kiểu (`TemplatePriceRequest.TemplatePriceEntry`, `ContractRequest.ScopeInput`, `DeliveryInput`). E2E toàn bộ phát hiện lỗi Major: số hợp đồng theo dãy riêng từng nhà cung cấp (BR-18.9) nhưng V13 đặt `UNIQUE (contract_no)` toàn bảng (sai ở thiết kế mục 9.1), và `catch` che lỗi thành câu 2.2; backend-developer sửa bằng V14, chỉ đổi câu khi vi phạm `ux_contract_open`, thêm test. qa-reviewer APPROVED, security-reviewer PASS cho 5b, không cần vòng sửa; lỗi nhỏ ghi backlog. Mai Văn Khai duyệt Phần B mẫu hợp đồng (Phụ lục A), giữ nguyên bản V13. Hướng dẫn tự code UC-16 đến UC-19 chưa viết lại theo mã (chế độ theo đợt).
- Kết quả: backend 197/197; `tsc`, lint, Vitest 105/105, build đạt; Playwright toàn bộ trước lượt 5b: 96 đạt, 2 bỏ qua có chủ đích; sau lượt 5b: 95 đạt, 3 lỗi (cùng nguyên nhân số hợp đồng), sửa xong chạy lại `contract.spec.ts` và responsive đợt 5 đạt 4/4; chưa chạy lại toàn bộ sau V14. Đã xem ảnh trang hợp đồng ở 1280 x 800 và 375 x 812.
- Mã: UC-16, UC-17, UC-18, UC-19, BR-18.2, BR-18.9, BR-19.3, Q-10, Q-67, Q-78
- File: `development/backend` (V14, `pom.xml`, module contract, `FileStorage`, `NotificationOutbox`, `EmailService`, `OutboxSender`, `PartnerService`, `EmployeeService`, `DishCategoryService`, mẫu PDF, email, phông, test contract), `development/frontend` (`features/contract`, trang hợp đồng, `router.tsx`, trang tổng quan, `schema.d.ts`, `e2e/contract.spec.ts`, `e2e/responsive.spec.ts`, `e2e/db.ts`), `design/api.md`, `design/ui/dot-5-bang-gia-hop-dong.md`, `design/ui/sitemap-va-phan-quyen.md`, `analysis/use-cases.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`, handoff `2026-11-25-mai-van-khai-dot-5-bang-gia-hop-dong.md`

## 2026-11-25, Mai Văn Khai và Claude: nghiệm thu lượt 5a (UC-16, UC-17), sửa hai E2E

- Nội dung: chuyển sang nhánh `khai/bang-gia-hop-dong`, đặt upstream, đưa nhánh lên ngang `main` (fast-forward). Chạy toàn bộ kiểm tra cho mã lượt 5a đã commit ngày 23/11 (`5136a9d`). Sửa hai lỗi ở bài test, không phải ở ứng dụng: `e2e/price-list.spec.ts` gọi đăng xuất khi đang ở trang công khai `/suppliers/:id` (bố cục khách không có nút Đăng xuất), nay quay về `/supplier` trước; `e2e/responsive.spec.ts` bài "trang bảng giá đợt 5" đăng nhập doanh nghiệp khi phiên nhà cung cấp còn, nay đăng xuất trước. Chưa chạy QA, Security cho lượt 5a; lượt 5b (UC-18, UC-19 hợp đồng) chưa làm.
- Kết quả: backend 187/187; `tsc`, lint, Vitest 97/97, build đạt. Playwright: `price-list.spec.ts` đạt ở desktop và mobile sau khi sửa. Bài responsive "trang bảng giá đợt 5" vẫn lỗi ở cả hai cỡ màn hình: sau khi đăng nhập nhà cung cấp chờ xác minh, trang ở lại `/login` với nút Đăng nhập đang khóa quá 30 giây (máy chậm, mỗi spec chạy trên 15 phút); đã ghi vào backlog. Lần chạy toàn bộ đầu tiên có 23 lỗi do dùng lại một backend cũ đang chạy ở cổng 8080 rồi tắt giữa chừng; chưa chạy lại toàn bộ với backend mới, nên chưa khẳng định các spec ngoài đợt 5 vẫn đạt.
- Mã: UC-16, UC-17, BR-16.x, BR-17.4
- File: `development/frontend/e2e/price-list.spec.ts`, `development/frontend/e2e/responsive.spec.ts`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-20, Mai Văn Khai và Claude: đợt 4 tìm nhà cung cấp, lời mời hợp tác, nhân viên (`/orchestrate`, chế độ theo đợt)

- Nội dung: Orchestrator viết thiết kế chung `design/ui/dot-4-hop-tac-nhan-vien.md` kèm hợp đồng API mục 9; Mai Văn Khai xác nhận ngày 20/11, chốt 12 đề xuất mục 8 (chỉ gửi email, chuông để UC-41; phòng ban là ô nhập có gợi ý; 20 thẻ mỗi lần; `search_text` không dấu; danh sách đang hợp tác sang đợt 5; hủy lượt đặt khi vô hiệu hóa để hàm rỗng tới UC-32; Admin không tự hạ quyền, tự vô hiệu hóa). backend-developer làm V12 (`supplier.search_text`, cột mới của `invitation`, bốn chỉ mục duy nhất), `SupplierSearchService`, `InvitationService`, `EmployeeService`, 17 endpoint `/api/public/suppliers/**`, `/api/company/**`, `/api/supplier/invitations/**`, `/api/public/password/set`, 6 mẫu email, 31 test mới. frontend-developer làm 9 trang (`/suppliers`, `/suppliers/:id`, `/company/suppliers`, `/company/suppliers/:id`, `/company/invitations`, `/company/employees`, `/supplier/invitations`, `/supplier/invitations/:id`, `/set-password`), ô trang tổng quan hai vai trò, ba spec E2E; một vòng sửa E2E sau khi gộp. Kiểm tra: QA APPROVED, Security PASS; một vòng sửa nhỏ ở backend (kích hoạt lại xóa mật khẩu cũ, giá tham khảo bỏ gói đã xóa, từ khóa tối đa 255 ký tự); các mục nhỏ còn lại ghi vào backlog. Hướng dẫn tự code UC-04, 12, 13, 14 chỉ thêm ghi chú đường dẫn API, viết lại sau khi xong hết tính năng.
- Kết quả: backend 158/158; `tsc`, lint, Vitest 90/90, build đạt; Playwright toàn bộ 92 đạt, 2 bỏ qua có chủ đích; đã xem ảnh 375 x 812 và 1280 x 800.
- Mã: UC-12, UC-13, UC-14, UC-04, BR-12.1 đến BR-12.8, BR-13.1 đến BR-13.8, BR-14.1 đến BR-14.4, BR-04.1 đến BR-04.13, Q-27, Q-33, Q-49, Q-64, Q-76, Q-79
- File: `design/ui/dot-4-hop-tac-nhan-vien.md` (mới), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 1, `development/backend` (V12, module supplier và account, `SecurityConfig`, `EmailService`, mẫu email, test), `development/frontend` (route, trang, feature supplier và account, `schema.d.ts`, e2e), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/dev-guides/uc-04-*.md`, `uc-12-*.md`, `uc-13-*.md`, `uc-14-*.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`

## 2026-11-20, Mai Văn Khai và Claude: thiết kế lại ERD địa chỉ hành chính (V11)

- Nội dung: theo yêu cầu của Mai Văn Khai trước đợt 4, Orchestrator viết `design/database/thiet-ke-lai-dia-chi.md` (phương án bảng `address` dùng chung, Mai Văn Khai xác nhận và chốt mục 5 như đề xuất): bảng `province` (id 1 đến 34 theo thứ tự tên, collation "C"), `ward.province_id`, bảng `address(street, ward_id)`, `company`, `kitchen`, `delivery_address` trỏ `address_id` (NOT NULL, UNIQUE). Orchestrator sửa `domain_model.py`, sinh lại `schema.sql`, ảnh ERD 0, 1, 3, thêm thuật ngữ Tỉnh/Thành phố, Địa chỉ vào glossary, sửa giải thích Class Diagram. backend-developer làm V11 (chép địa chỉ sẵn có, một vòng sửa: bếp do mã đăng ký bản cũ tạo ra thiếu `ward_id` được điền từ `pending_registration` đã kích hoạt cùng mã số thuế), entity `Province`, `Address`, API `/api/public/provinces` trả `{ id, name }`, `/api/public/wards?provinceId=`, `kitchen.provinceId` trong hồ sơ, `gen_ward_seed.py` sinh cấu trúc mới, `AddressMigrationTests`. frontend-developer đổi ô tỉnh sang id. Request đăng ký, hồ sơ không đổi. QA APPROVED; ba mục test còn thiếu ghi vào backlog. Ảnh Class Diagram chưa sinh lại (cần Visual Paradigm, `gen_vp_class.py`).
- Kết quả: backend 125/125; `tsc`, lint, Vitest 78/78, build đạt; Playwright 68 đạt, 2 bỏ qua có chủ đích; V11 chạy được trên cơ sở dữ liệu cục bộ (553 địa chỉ).
- Mã: DS-02, DS-04, BR-01.2, BR-11.2, BR-11.8, BR-18.5
- File: `design/database/thiet-ke-lai-dia-chi.md` (mới), `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD, `design/database/tools/gen_ward_seed.py`, `design/class/giai-thich-class-diagram.md`, `design/api.md`, `analysis/glossary.md`, `development/backend` (V11, entity, repository, dto, controller, service account và supplier, test), `development/frontend` (`locations.ts`, `province-ward-fields.tsx`, `delivery-area-field.tsx`, form và view hồ sơ, `schema.d.ts`), `docs/backlog-loi-nho.md`, `docs/STATUS.md`. Kèm theo: bản thiết kế đợt 4 `design/ui/dot-4-hop-tac-nhan-vien.md` (đã xác nhận, chưa lập trình)

## 2026-11-20, Mai Văn Khai và Claude: UC-28 gói suất mẫu và cơ cấu suất (`/orchestrate`, đợt 3 xong)

- Nội dung: Orchestrator viết thiết kế `design/ui/UC-28-goi-suat-mau.md` kèm hợp đồng API mục 9. Mai Văn Khai xác nhận ngày 20/11 và chốt các mục như đề xuất: mã gói sửa được khi chưa dùng trong bảng giá; xóa gói ghi `deleted_at` để giữ mã; có nút "Dùng lại"; khung 9a không chặn; hàng liên kết "Ngân hàng món", "Gói suất mẫu". Riêng mục 4 chọn quản lý đầy đủ danh mục cơ cấu món ở thẻ "Cơ cấu món". backend-developer làm V10 (`meal_package.deleted_at`, ba chỉ mục duy nhất, CHECK số lượng chọn), entity `MealPackage`, `Portion`, `PortionDishGroup`, `DishStructureItem`, `PackageStructureValidator` (hàm thuần, lỗi theo đường dẫn), 13 endpoint `/api/menu/packages/**`, `/api/menu/structure-items/**` chỉ cho `SUPPLIER_ADMIN`, cùng 17 test mới. frontend-developer làm trang `/supplier/packages`, trình soạn `/new`, `/:id` (component `PackageEditor` dùng lại được cho UC-16, cây tóm tắt, luồng 8a, khung 9a, hộp thoại rời trang), thẻ "Cơ cấu món", Vitest và `e2e/meal-package.spec.ts`. Khi gộp, Orchestrator đổi tên record lồng trong `PackageSummary` để OpenAPI sinh đúng kiểu. Kiểm tra: QA APPROVED, Security PASS, không cần vòng sửa; bốn mục nhỏ ghi vào `docs/backlog-loi-nho.md`. Hướng dẫn tự code UC-28 chưa viết lại theo mã (chế độ theo đợt).
- Kết quả: backend 123/123; `tsc`, lint, Vitest 78/78, build đạt; Playwright toàn bộ 68 đạt, 2 bỏ qua có chủ đích; đã xem ảnh 375 x 812 và 1280 x 800.
- Mã: UC-28, BR-28.1 đến BR-28.11, Q-11, Q-53, Q-58, Q-74, Q-76, Q-84
- File: `design/ui/UC-28-goi-suat-mau.md` (mới), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 2, 3, `development/backend` (V10, module menu, `SecurityConfig`, test menu), `development/frontend` (feature menu, `packages-page.tsx`, `package-edit-page.tsx`, `dishes-page.tsx`, `router.tsx`, `navigation.ts`, `app-layout.tsx`, `schema.d.ts`, e2e), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`

## 2026-11-20, Mai Văn Khai và Claude: chế độ theo đợt cho `/orchestrate`, rút gọn CLAUDE.md

- Nội dung: Mai Văn Khai quyết áp dụng sáu mục giảm token để hoàn thiện đủ tính năng trước: gom theo đợt (một thiết kế, một lần QA và Security mỗi đợt), một vòng sửa chỉ cho lỗi nặng (lỗi nhỏ vào `docs/backlog-loi-nho.md`), hoãn viết hướng dẫn tự code tới khi xong hết tính năng, đổi model và effort của agent (QA sonnet medium, Security opus medium, backend opus medium), mỗi đợt một phiên mới, báo cáo agent ngắn và E2E chạy một lần. Ghi ở ADR-008 mục cập nhật và mục "Chế độ theo đợt" của skill `/orchestrate`. Rút gọn `CLAUDE.md` từ khoảng 23 KB xuống 17,5 KB: chuyển quy tắc sơ đồ, thông số định dạng báo cáo và khung đặc tả UC sang `docs/quy-uoc-tai-lieu.md` (nội dung giữ nguyên), sửa các chỗ tham chiếu.
- Mã: ADR-008
- File: `.claude/skills/orchestrate/SKILL.md`, `.claude/agents/{backend-developer,frontend-developer,qa-reviewer,security-reviewer}.md`, `docs/decisions/008-quy-trinh-phat-trien-voi-agent.md`, `docs/backlog-loi-nho.md` (mới), `docs/quy-uoc-tai-lieu.md` (mới), `CLAUDE.md`, `analysis/uc/{_template.md,uc-specs.md,writing-rules.md}`, `.claude/skills/elicit/SKILL.md`, `docs/STATUS.md`

## 2026-11-20, Mai Văn Khai và Claude: UC-25 ngân hàng món và nhóm món (`/orchestrate`)

- Nội dung: Orchestrator viết thiết kế giao diện `design/ui/UC-25-ngan-hang-mon.md` kèm hợp đồng API mục 9 (Mai Văn Khai xác nhận 20/11, chốt sáu mục: mã chữ hoa tối đa 20 ký tự không sửa được, chặn xóa món đang là món mặc định, nhóm món có "Dùng lại", không phân trang, ảnh JPG, PNG 5 MB, các câu thông báo mới). backend-developer: V9 (chỉ mục duy nhất mã món, cột `image_file_key`), entity `Dish`, 13 endpoint `/api/menu/dishes/**`, `/api/menu/dish-categories/**` chỉ cho `SUPPLIER_ADMIN`, `DishService.usageFrom` dùng lại cho UC-27, UC-29, test `DishBankTests`, `DishCodeRaceTests`; đồng bộ `domain_model.py`, `schema.sql`, ERD, `design/api.md`. frontend-developer: trang `/supplier/dishes` hai thẻ Món, Nhóm món, hộp thoại món có ảnh, xác nhận 4a, hộp "Các chỗ đang dùng món", chuyển `image-upload-button.tsx` sang `src/components`, Vitest, `e2e/dish-bank.spec.ts`. Orchestrator trả nhãn menu "Món và gói suất" (dùng chung với UC-28). Kiểm tra lần 1: QA REJECTED (E2E chập chờn do điều hướng cắt ngang lần làm mới phiên, năm lỗi nhỏ), Security PASS (ba rủi ro). Vòng sửa 1: `usageFrom` và SQL gốc lọc theo nhà cung cấp, `@DynamicUpdate` cho `Dish`, kiểm cả `meal_registration_dish` khi xóa, chỉ báo trùng mã khi đúng tên chỉ mục, thêm test chéo nhà cung cấp; frontend chờ tiêu đề trong E2E, chỉ khóa nút Xóa khi 409, ảnh lỗi khi thêm chuyển sang sửa, nới cột, hiện lỗi tải nhóm. Kiểm tra lần 2: QA APPROVED, Security PASS. Vòng sửa 2: mã dài đè cột tên, câu lỗi ảnh không tắt. Viết lại hướng dẫn tự code UC-25 (13 bước).
- Kết quả: backend 106/106; `tsc`, lint, Vitest 68/68, build đạt; Playwright toàn bộ 60 đạt, 2 bỏ qua có chủ đích (lần chạy đầu một kịch bản quản trị của `responsive.spec.ts` chập chờn do refresh token xoay vòng của UC-03, chạy lại 10 lần đều đạt); ảnh chụp 375 x 812 và 1280 x 800 đã xem.
- Còn mở: món mặc định của hợp đồng đã kết thúc vẫn chặn bỏ nhóm và xóa món (quyết khi làm UC-27); CSP cho ảnh món khi mở cho doanh nghiệp, nhân viên (UC-29, UC-32); UC-29 phải kiểm món thuộc nhà cung cấp và thuộc nhóm của dòng khi điền ô.
- Mã: UC-25, BR-25.1 đến BR-25.7, Q-42, Q-58, Q-59, Q-80, NFR-10
- File: `design/ui/UC-25-ngan-hang-mon.md`, `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 2, 4, `development/backend` (V9, module menu, `SecurityConfig`, `GlobalExceptionHandler`, test menu), `development/frontend` (feature menu, `dishes-page.tsx`, `router.tsx`, `src/components/image-upload-button.tsx`, `schema.d.ts`, e2e), `docs/dev-guides/uc-25-ngan-hang-mon.md`, `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/STATUS.md`

## 2026-11-20, Mai Văn Khai: merge đợt 2, hoãn hai rủi ro API công khai

- Nội dung: PR #15 (bản tham khảo tới hết đợt 2) đã merge vào `main`. Mai Văn Khai quyết để giới hạn tần suất các API đăng ký công khai và thời gian chờ gửi lại link kích hoạt tới giai đoạn 9, làm trước khi lên môi trường thật; ghi ở `docs/dev-guides/9-hoan-thien-demo.md` bước 6. Tạo nhánh `khai/UC-25-ngan-hang-mon` cho đợt 3.
- Mã: UC-01, UC-02 (luồng 6a), NFR-12
- File: `docs/dev-guides/9-hoan-thien-demo.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-20, Mai Văn Khai và Claude: handoff, ADR-008

- Nội dung: handoff cuối phiên 19/11 đến 20/11 (bản tham khảo tới hết đợt 2, quy trình agent); ADR-008 ghi quyết định phát triển bằng agent qua `/orchestrate`; `STATUS.md` cập nhật giai đoạn, bước tiếp theo.
- File: `docs/handoff/2026-11-20-mai-van-khai-orchestrate-dot-2.md` (mới), `docs/decisions/008-quy-trinh-phat-trien-voi-agent.md` (mới), `docs/STATUS.md`, `docs/progress.md`

## 2026-11-20, Mai Văn Khai và Claude: UC-11 Quản lý hồ sơ công khai nhà cung cấp (`/orchestrate`)

- Nội dung: Orchestrator viết thiết kế giao diện `design/ui/UC-11-ho-so-nha-cung-cap.md` (Mai Văn Khai xác nhận 20/11, chốt sáu mục), chốt hợp đồng API, bổ sung mô hình (`Supplier` sáu thuộc tính, quan hệ "serves" với `MealType`, lớp `SupplierMenuPhoto`). backend-developer: 10 endpoint dưới `/api/supplier` (hồ sơ, ảnh đại diện, ảnh thực đơn mẫu, giấy an toàn thực phẩm, gửi xác minh lại), V8, `missingProfileFields()` dùng lại cho UC-12, khóa dòng `supplier` khi ghi, `/api/supplier/**` cho `SUPPLIER_ADMIN`. frontend-developer (làm lại một lần do lỗi mạng): trang hồ sơ, trang pháp lý, trang tổng quan nhà cung cấp, `SupplierProfileView` cho UC-12, chuyển phần dùng chung sang `src/components`, `src/lib`. Orchestrator thêm `ensureMealType` cho E2E vì danh mục loại bữa trống. QA và Security bị dừng giữa chừng do giới hạn sử dụng rồi làm tiếp. Kiểm tra lần 1: QA REJECTED (xem trước thiếu tên pháp lý, mã số thuế, ngày xác minh; tiêu đề nhóm đè mép thẻ), Security PASS; Orchestrator bỏ một lỗi QA báo sai (file mồ côi khi rollback). Vòng sửa 1: hai lỗi trên, nút ở đầu trang, câu 6.1 chỉ khi trống, giới hạn danh sách id, trùng mã số thuế khi gửi lại trả 400. Lần kiểm 2: QA APPROVED. Đồng bộ `domain_model.py`, `schema.sql`, ERD, `design/api.md`. Viết lại hướng dẫn tự code UC-11 (14 bước). Xong đợt 2 của sitemap.
- Kết quả: backend 89/89; tsc, lint, build đạt; Vitest 59/59; Playwright 51 đạt, 1 bỏ qua có chủ đích; ảnh chụp 1280 và 375 đã xem.
- Còn mở: câu lỗi chung chỉ hiện cuối trang; ảnh công khai cho UC-12 (thêm `Content-Security-Policy: sandbox`); xem PDF trên trình duyệt có giao diện mới thử tay.
- Mã: UC-11, BR-11.1 đến BR-11.11, Q-01, Q-26, Q-63, Q-65, Q-76
- File: `development/backend/` (V8, `controller/supplier`, `service/supplier`, `dto/supplier`, `ResubmitVerificationRequest`, entity và repository supplier, `SupplierVerificationService`, `FileStorage`, `SecurityConfig`, `GlobalExceptionHandler`, mẫu email, `SupplierProfileTests`, `SupplierResubmitTaxCodeRaceTests`), `development/frontend/` (`features/supplier/**`, `app/routes/supplier/**`, `src/components/{text-input,province-ward-fields,file-picker}.tsx`, `src/components/ui/checkbox.tsx`, `src/lib/{open-file,validation}.ts`, `src/lib/api/{locations,meal-types}.ts`, các file account và menu đã chuyển phần dùng chung, `router.tsx`, `schema.d.ts`, `e2e/{supplier-profile.spec.ts,supplier-helpers.ts,responsive.spec.ts}`), `design/ui/{UC-11-ho-so-nha-cung-cap.md,README.md,sitemap-va-phan-quyen.md}`, `design/tools/domain_model.py`, `design/database/{schema.sql,erd-*}`, `design/api.md`, `analysis/use-cases.md`, `docs/dev-guides/uc-11-ho-so-nha-cung-cap.md`, `development/README.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-20, Mai Văn Khai và Claude: UC-06 Xác minh tài khoản nhà cung cấp (`/orchestrate`)

- Nội dung: Orchestrator viết thiết kế giao diện `design/ui/UC-06-xac-minh-nha-cung-cap.md` (Mai Văn Khai xác nhận 20/11, chốt năm mục), chốt hợp đồng API. backend-developer làm trước trong lúc chờ xác nhận: 7 endpoint dưới `/api/admin` (danh sách chờ, chi tiết, hai API tải file, xác minh, từ chối, trang tổng quan), V7 (sửa cột người xử lý mà UC-02 ghi nhầm người đăng ký, thêm `version`, `supplier.verified_at`), `@Version` theo NFR-14, email cho nhà cung cấp, `FileStorage.download`. Orchestrator sinh kiểu API rồi giao frontend-developer: trang danh sách, trang chi tiết, hộp xác nhận, hộp từ chối, mở file qua blob, trang tổng quan dùng dữ liệu thật. Kiểm tra lần 1: QA REJECTED (thiếu test responsive trang chi tiết, thiếu test chắc chắn đi qua `@Version`), Security PASS kèm rủi ro mở file cùng origin. Vòng sửa 1: hai test trên (tạm bỏ `@Version` thì ba test đỏ), email không dư dấu chấm, id sai kiểu trên đường dẫn, hộp thoại giữ khi lỗi, `openFile` chỉ mở PDF, PNG, JPG. Lần kiểm 2: QA APPROVED; vòng sửa 2 đóng hộp thoại sau 409. Orchestrator sửa ba kịch bản E2E viết sai (thanh tab dựa vào dữ liệu minh họa, "Xem file" trên Chromium ẩn, cuộn tới hai nút ở cỡ điện thoại). Đồng bộ `domain_model.py`, `schema.sql`, ERD, `design/api.md`, NFR-14 chuyển "Đang áp dụng", `admin-dashboard.md`. Viết lại hướng dẫn tự code UC-06 (12 bước).
- Kết quả: backend 69/69; tsc, lint, build đạt; Vitest 40/40; Playwright 41 đạt, 1 bỏ qua có chủ đích; ảnh chụp 1280 và 375 đã xem.
- Còn mở: xem file của các lần gửi cũ, tiêu đề tab xem file; thông báo trong hệ thống (chỉ có email); giới hạn tần suất API công khai (từ UC-02).
- Mã: UC-06, BR-06.1 đến BR-06.5, Q-65, Q-85, NFR-09, NFR-14
- File: `development/backend/` (V7, controller, service, DTO, entity, repository, `FileStorage`, `GlobalExceptionHandler`, mẫu email, `SupplierVerificationTests`, `SupplierVerificationConcurrencyTests`, `SupplierRegistrationTests`), `development/frontend/` (`supplier-verification.ts` và test, `admin-dashboard.ts`, `reject-dialog.tsx`, `verification-detail-view.tsx` và test, `verification-queue.tsx`, `admin-dashboard.test.tsx`, `textarea.tsx`, `routes/admin/*`, `router.tsx`, `schema.d.ts`, `e2e/{supplier-helpers.ts,verify-supplier.spec.ts,register-supplier.spec.ts,responsive.spec.ts,navigation.spec.ts}`), `design/ui/{UC-06-xac-minh-nha-cung-cap.md,README.md,sitemap-va-phan-quyen.md,admin-dashboard.md}`, `design/tools/domain_model.py`, `design/database/{schema.sql,erd-*}`, `design/api.md`, `analysis/nfr.md`, `analysis/use-cases.md`, `docs/dev-guides/uc-06-xac-minh-nha-cung-cap.md`, `development/README.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-20, Mai Văn Khai và Claude: UC-02 Đăng ký tài khoản nhà cung cấp (`/orchestrate`)

- Nội dung: lần chạy đầu của quy trình agent. Orchestrator (phiên chính) viết thiết kế giao diện `design/ui/UC-02-dang-ky-nha-cung-cap.md` (Mai Văn Khai xác nhận 20/11, chốt nhóm giấy an toàn thực phẩm), chốt hợp đồng API, giao song song backend-developer (multipart, lưu file 0.8 tối thiểu, kích hoạt tạo nhà cung cấp `PENDING_VERIFICATION`, bếp B01, 8 nhóm món, lần gửi xác minh `SUBMITTED`, email báo quản trị, migration V6) và frontend-developer (trang `/register/supplier`, tách phần chung với UC-01). Kiểm tra lần 1: QA REJECTED (thiếu kịch bản E2E dù agent báo đã viết; lỗi chuyển kiểu trả câu tiếng Anh), Security PASS kèm rủi ro. Vòng sửa 1: hai lỗi trên, nút "Bỏ", dung lượng KB, câu 4.1 hiện một lần, làm sạch tên file, mật khẩu quá 72 byte gây lỗi 500 (cả UC-01), chỉ mục mã nhóm món, thêm test. Vòng sửa 2: ô chọn file hiện chữ tiếng Anh (ảnh chụp phát hiện). Orchestrator sửa kịch bản E2E chọn Phường/Xã bằng bàn phím (`e2e/address.ts`) vì ở cỡ điện thoại nút cuộn của Select chặn cú bấm. Orchestrator dừng một lệnh nền bị treo của backend-developer trước khi nó chèn dòng gỡ lỗi vào test, gỡ V6 cũ trên cơ sở dữ liệu local. Đồng bộ `domain_model.py`, `schema.sql`, ảnh ERD, `design/api.md`. Viết lại hướng dẫn tự code UC-02 (12 bước) và ghi chú 0.8.
- Kết quả: backend 53/53; tsc, lint, build đạt; Vitest 28/28; Playwright 33 đạt, 1 bỏ qua có chủ đích; ảnh chụp 1280 và 375 đã xem.
- Còn mở: giới hạn tần suất API đăng ký công khai và thời gian chờ gửi lại link (chờ Mai Văn Khai quyết); nút "Chọn file" chữ hơi xám, nút "Bỏ" xuống dòng ở 375 px.
- Mã: UC-02, BR-02.1 đến BR-02.11, BR-25.6, Q-89, Q-90
- File: `development/backend/` (V6, `file/`, `config/StorageProperties`, entity, repository, DTO, `RegistrationService`, `RegistrationController`, `GlobalExceptionHandler`, mẫu email, `SupplierRegistrationTests`, `RegistrationTests`), `development/frontend/` (`registration-schema.ts`, `registration-fields.tsx`, `supplier-registration-form.tsx` và test, `registration-card.tsx`, `register-supplier-page.tsx`, `register-company-page.tsx`, `company-registration-form.tsx`, `registration.ts`, `router.tsx`, `schema.d.ts`, `e2e/{register-supplier.spec.ts,address.ts,register-company.spec.ts,responsive.spec.ts}`), `design/ui/{UC-02-dang-ky-nha-cung-cap.md,README.md,sitemap-va-phan-quyen.md}`, `design/tools/domain_model.py`, `design/database/{schema.sql,erd-*}`, `design/api.md`, `docs/dev-guides/{uc-02-dang-ky-nha-cung-cap.md,0-8-luu-file.md}`, `development/README.md`, `analysis/use-cases.md`, `.claude/agents/*` (graphify chạy ở thư mục gốc), `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: cập nhật trạng thái sau mỗi tính năng

- Nội dung: `/orchestrate` thêm mục 0: Orchestrator là nơi duy nhất ghi `docs/STATUS.md` (bắt đầu UC, từng mốc phát triển, gộp, kiểm tra, sửa, bị chặn, nghiệm thu) và `docs/progress.md`; hai agent lập trình mở đầu báo cáo bằng dòng "Trạng thái". `STATUS.md` cập nhật theo thực tế: Thiết kế và Develop "Đang làm", thêm dòng bản tham khảo `development/`.
- File: `.claude/skills/orchestrate/SKILL.md`, `.claude/agents/{backend-developer,frontend-developer}.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: model và effort cho bốn agent

- Nội dung: thêm `model`, `effort` vào frontmatter: backend-developer opus, high; frontend-developer sonnet, medium; qa-reviewer opus, high; security-reviewer opus, xhigh. Sửa `qa-reviewer.md` có dòng trống trước `---` làm frontmatter không được đọc. Xóa `database-reviewer.md` (file rỗng, ngoài năm vai trò).
- File: `.claude/agents/{backend-developer,frontend-developer,qa-reviewer,security-reviewer}.md`, `.claude/agents/database-reviewer.md` (xóa), `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: hướng dẫn tự code từng bước sau mỗi UC

- Nội dung: theo yêu cầu có tài liệu để tự code lại, hai agent lập trình thêm "Nhật ký từng bước" vào báo cáo (Mục đích, File, Làm, Vì sao, Kiểm tra); Orchestrator khi nghiệm thu viết lại mục 5 và mục 6 của `docs/dev-guides/uc-xx-*.md` theo mã đã dựng, tự kiểm mỗi file thay đổi có trong một bước. Khung bước ghi ở `docs/dev-guides/README.md` mục 5.
- File: `.claude/agents/{backend-developer,frontend-developer}.md`, `.claude/skills/orchestrate/SKILL.md`, `docs/dev-guides/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: năm vai trò phát triển bằng agent

- Nội dung: để đẩy nhanh phát triển, thêm bốn agent trong `.claude/agents/`: `backend-developer`, `frontend-developer` (viết mã, chạy test của phần mình, không commit, không chạy E2E), `qa-reviewer` (bản của Mai Văn Khai, thêm mục ngữ cảnh dự án; người duy nhất chạy test khi kiểm tra), `security-reviewer` (chỉ đọc: xác thực, phân quyền, tách dữ liệu tổ chức, IDOR, lộ dữ liệu). Vai trò Orchestrator là skill `/orchestrate UC-xx` chạy ở phiên chính, vì subagent không gọi được subagent khác: chuẩn bị và chốt hợp đồng API, giao backend và frontend song song, gộp và sinh kiểu API, giao QA và Security song song, tối đa hai vòng sửa, nghiệm thu theo `quy-tac-phat-trien.md` mục 4.
- File: `.claude/agents/{backend-developer,frontend-developer,qa-reviewer,security-reviewer}.md`, `.claude/skills/orchestrate/SKILL.md` (mới), `CLAUDE.md`, `docs/progress.md`

## 2026-11-19, Claude: cập nhật thiết kế giao diện sau đợt 0 và đợt 1

- Nội dung: `admin-dashboard.md` trỏ menu quản trị sang khung điều hướng chung, bỏ ghi chú "chốt khi làm đợt 0"; `UC-03-dang-nhap.md` thêm liên kết "Đăng ký" vào bố cục, ghi kịch bản E2E đăng nhập của Admin doanh nghiệp qua UC-01.
- File: `design/ui/admin-dashboard.md`, `design/ui/UC-03-dang-nhap.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: giao diện UC-01 (đợt 1)

- Nội dung: theo `design/ui/UC-01-dang-ky-doanh-nghiep.md` đã xác nhận: trang chọn loại đăng ký, biểu mẫu đăng ký doanh nghiệp (hai nhóm, hai cột trên máy tính; chọn Tỉnh/Thành phố rồi Phường/Xã từ danh mục V5; zod chuẩn hóa mã số thuế, số điện thoại như backend; câu lỗi trùng backend), trang kích hoạt, liên kết "Đăng ký" ở trang đăng nhập, câu "Kích hoạt tài khoản thành công." ở trang đăng nhập. `ApiError` giữ `errors`, `registrationId`; `PublicShell` dùng chung cho trang công khai. Ảnh chụp phát hiện câu mật khẩu trống lệch backend, đã sửa. Kiểm tra: tsc, lint, Vitest 19/19, build, Playwright 25 đạt (thêm `e2e/register-company.spec.ts`, `e2e/db.ts` đọc link từ `notification_outbox`).
- Mã: UC-01, BR-01.1, BR-01.2, BR-01.11, Q-89, Q-90
- File: `development/frontend/src/` (lib/api/client.ts, lib/api/schema.d.ts, features/account/api/registration.ts, features/account/components/company-registration-form.tsx và test, app/routes/public/{public-shell,login-page,register-page,register-company-page,activate-page}.tsx, app/router.tsx), `development/frontend/e2e/{db.ts,register-company.spec.ts,responsive.spec.ts}`, `development/README.md`, `docs/dev-guides/uc-01-dang-ky-doanh-nghiep.md`, `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `design/ui/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: khung điều hướng bốn vai trò (đợt 0)

- Nội dung: `design/ui/khung-dieu-huong.md` (mới): menu theo vai trò chính với biểu tượng Phosphor, hàng tab trên máy tính, thanh tab dưới cùng kiểu iOS trên điện thoại (tối đa 5 ô, mục dư vào trang "Thêm"), nhãn ngắn cho thanh tab, trang giữ chỗ cho mọi đường dẫn. Mã: `navigation.ts` (menu bốn vai trò, `splitTabs`), `primaryRole` (Admin doanh nghiệp chỉ thấy menu Admin), `app-layout.tsx`, `more-page.tsx`, `RequireRole` không truyền vai trò cho `/account`, router đủ đường dẫn của menu. Ảnh chụp phát hiện nhãn "Xác minh nhà cung cấp" làm lệch thanh tab, thêm nhãn ngắn. Kiểm tra: tsc, lint, Vitest 16/16, Playwright 17/17 (thêm `e2e/navigation.spec.ts`).
- File: `design/ui/khung-dieu-huong.md` (mới), `development/frontend/src/app/` (router.tsx, routes/{app-layout,more-page,navigation,role-home-page,require-role}.tsx/.ts, routes/navigation.test.ts), `src/lib/auth/session.ts`, `e2e/navigation.spec.ts`, `e2e/responsive.spec.ts`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai: xác nhận sitemap và ma trận phân quyền

- Nội dung: xác nhận mục 7 của `design/ui/sitemap-va-phan-quyen.md` (danh sách màn hình, thứ tự 11 đợt, menu theo vai trò và thanh tab dưới cùng trên điện thoại).
- File: `design/ui/sitemap-va-phan-quyen.md`, `design/ui/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: trang tổng quan quản trị (dữ liệu minh họa)

- Nội dung: theo yêu cầu của Mai Văn Khai, dựng trang tổng quan quản trị giai đoạn 1 ở frontend, truy vấn thật làm sau. `design/ui/admin-dashboard.md` (mới): chỉ dữ liệu của UC-06, UC-42 (bốn ô số liệu, khối nhấn vàng, hàng chờ xác minh theo BR-06.5, khóa và mở khóa gần đây theo BR-42.8), trạng thái, cách thay dữ liệu minh họa bằng API. Mã: `useAdminDashboard` trả dữ liệu minh họa (`shortcut:`), `StatTile` dùng chung, `VerificationQueue`, `LockHistory`, `AdminDashboardPage`, menu quản trị (`navigation.ts`), hai trang giữ chỗ, `formatDate`, `formatDateTime`. Sửa theo ảnh chụp: viền và chiều cao huy hiệu, thanh đầu trang lặp tên. Kiểm tra: tsc, lint, Vitest 13/13, build, Playwright 12/12.
- Mã: UC-06, UC-42, BR-06.5, BR-42.8, BR-03.9, UC-10 (giai đoạn 2)
- File: `design/ui/admin-dashboard.md` (mới), `design/ui/README.md`, `design/ui/sitemap-va-phan-quyen.md`, `development/frontend/src/` (components/stat-tile.tsx, components/ui/badge.tsx, index.css, lib/format.ts và test, features/account/api/admin-dashboard.ts, features/account/components/{verification-queue,lock-history}.tsx và test, app/routes/admin/dashboard-page.tsx, app/routes/navigation.ts, app/routes/app-layout.tsx, app/router.tsx), `development/frontend/e2e/login.spec.ts`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: sitemap và ma trận phân quyền màn hình

- Nội dung: Mai Văn Khai xác nhận bản thiết kế UC-01; chốt câu "Đã gửi lại email kích hoạt.", giữ câu danh mục trống, Playwright đọc link từ `notification_outbox` (Claude chọn). `design/ui/sitemap-va-phan-quyen.md` (mới, chờ xác nhận): năm vai trò và trang chủ; sitemap khoảng 45 đường dẫn của 26 UC chia năm vùng; ma trận màn hình theo vai trò (Thao tác, Xem); phạm vi dữ liệu theo tổ chức; thứ tự xây dựng 11 đợt theo chuỗi phụ thuộc dữ liệu, kèm lý do không làm dashboard quản trị đầy đủ đầu tiên (UC-10 thuộc giai đoạn 2; làm khung trang chủ bốn vai trò ở đợt 0, xác minh nhà cung cấp UC-06 ở đợt 2); ô "việc cần làm" của từng trang chủ; menu theo vai trò.
- Mã: UC-01 đến UC-42 (giai đoạn 1), ADR-001, ADR-006, NFR-10, BR-02.4, BR-03.9, BR-32.2
- File: `design/ui/sitemap-va-phan-quyen.md` (mới), `design/ui/UC-01-dang-ky-doanh-nghiep.md`, `design/ui/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: áp hệ thống giao diện vào frontend, biểu tượng Phosphor

- Nội dung: Mai Văn Khai xác nhận hệ thống giao diện (phần làm việc nền sáng, phông hệ thống, các giá trị Claude chọn) và yêu cầu dùng biểu tượng Phosphor. Frontend tham khảo: `components.json` đặt `iconLibrary: phosphor`, cài `@phosphor-icons/react`, sinh lại dialog, sonner, select (chỉ đổi biểu tượng, đã so sánh); gỡ `lucide-react`, `@fontsource-variable/geist`. `src/index.css` viết lại theo mục 7 (bỏ khối chế độ tối, biến sidebar và biểu đồ chưa dùng; thêm màu thương hiệu, nền tối, trạng thái, bóng thẻ, `prefers-reduced-motion`, tiện ích `status-badge`). Component: nút viên thuốc cao 44 px, biến thể `brand`, `brand-blue`, `destructive` nền đỏ chữ trắng; ô nhập, ô chọn 44 px bo 12 px; thẻ bo 16 px có bóng; `Badge` thêm 5 biến thể trạng thái. Thanh đầu trang đen trong mờ, trang đăng nhập nền đen. Kiểm tra: tsc, lint, Vitest 9/9, build, Playwright 12/12; ảnh chụp thật ở hai cỡ màn hình đúng thiết kế. Cập nhật `he-thong-giao-dien.md` (mục 3a biểu tượng, trạng thái đã xác nhận), `design/ui/README.md`, `UC-03-dang-nhap.md`, ADR-004, `thu-vien.md`.
- File: `development/frontend/` (components.json, package.json, package-lock.json, src/index.css, src/components/ui/{button,input,select,card,badge,dialog,sonner}.tsx, src/app/routes/app-layout.tsx, src/app/routes/public/login-page.tsx, src/app/routes/role-home-page.tsx, src/features/account/components/login-form.tsx), `design/ui/*`, `docs/decisions/004-tech-stack.md`, `docs/dev-guides/thu-vien.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: huy hiệu trạng thái nền trắng

- Nội dung: theo Mai Văn Khai, huy hiệu trạng thái dùng nền trắng, viền và chấm cùng màu chữ; `he-thong-giao-dien.md` mục 2.3 viết lại (một màu cho mỗi trạng thái, đều từ 4,8:1 trên trắng), ô thông báo dạng khối giữ nền nhạt; trang xem trước và ảnh chụp cập nhật.
- File: `design/ui/he-thong-giao-dien.md`, `design/ui/xem-truoc-giao-dien.html`, hai ảnh `xem-truoc-giao-dien-*.png`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: chỉnh hệ thống giao diện theo trang Sharebite cho doanh nghiệp

- Nội dung: theo Mai Văn Khai, đọc màu nền thật từng khối của sharebite.com/how-it-works/companies bằng trình duyệt: navbar, hero, testimonial, form, footer đen `#111111`; khối vàng `#FFE86D`; khối xanh dương `#73CAFB` có thẻ trắng; khối bài viết trắng; nút viên thuốc vàng hoặc xanh dương chữ đen trên nền đen, nút đen trên nền màu. Viết lại `design/ui/he-thong-giao-dien.md`: bốn màu chủ đạo đen, trắng, vàng, xanh dương; bỏ vai trò thương hiệu của tomato; nút theo nền (bảng 2.4); thanh đầu trang và trang công khai nền đen; trang làm việc giữ nền sáng, có khối nhấn màu bo 24 px; thêm màu chữ phụ, viền ô, chữ lỗi trên nền đen (đã tính tương phản; trắng trên xanh dương 1,82 nên nút xanh dùng chữ đen). Trang xem trước và hai ảnh chụp làm lại; chụp ở 375 px phát hiện khối đen mất lề hai bên, đã sửa.
- Mã: quy tắc phát triển mục 3
- File: `design/ui/he-thong-giao-dien.md`, `design/ui/xem-truoc-giao-dien.html`, `design/ui/xem-truoc-giao-dien-may-tinh.png`, `design/ui/xem-truoc-giao-dien-dien-thoai.png`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: hệ thống giao diện kiểu Apple/iOS, màu Sharebite

- Nội dung: theo yêu cầu của Mai Văn Khai, `design/ui/he-thong-giao-dien.md` (mới, chờ xác nhận): màu trung tính, bảy màu thương hiệu và nền nhạt lấy từ biến CSS của sharebite.com (đọc ngày 19/11/2026), màu hành động và trạng thái, thang chữ iOS với phông hệ thống, bo góc (nút dạng viên, ô 12 px, thẻ 16 px, hộp thoại 24 px), đổ bóng nhẹ, bố cục, chuyển động, ánh xạ sang biến của shadcn/ui. Mọi cặp chữ và nền đã tính độ tương phản WCAG AA: không dùng chữ trắng trên màu pastel (tomato 2,44:1), viền ô nhập `#8E8E93` (3,26:1) thay `#D8D8D8` (1,43:1), chữ lỗi `#D70015` (5,38:1). Trang xem trước `xem-truoc-giao-dien.html` và ảnh chụp hai cỡ màn hình; chụp lần đầu phát hiện thanh đầu trang tràn và huy hiệu xuống dòng ở 375 px, đã sửa và ghi quy tắc. Chưa áp vào mã.
- Mã: NFR, quy tắc phát triển mục 3
- File: `design/ui/he-thong-giao-dien.md`, `design/ui/xem-truoc-giao-dien.html`, `design/ui/xem-truoc-giao-dien-may-tinh.png`, `design/ui/xem-truoc-giao-dien-dien-thoai.png` (mới), `design/ui/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: danh mục Phường/Xã

- Nội dung: Mai Văn Khai cung cấp `design/database/data/vietnam-sap-nhap-phuong-xa.xlsx` (10.601 dòng đối chiếu Phường/Xã cũ sang mới từ 1/7/2025). `design/database/tools/gen_ward_seed.py` (mới, đọc .xlsx bằng thư viện chuẩn) lấy đơn vị mới: 3.321 Phường/Xã, 34 Tỉnh/Thành phố, không có dòng thiếu hay mã trùng tên; sinh `V5__seed_wards.sql` với `ward.id` là mã của nhà nước. Chạy thử trên cơ sở dữ liệu thật: API trả 34 tỉnh, 168 Phường/Xã của Thành phố Hồ Chí Minh, sắp đúng thứ tự tiếng Việt; backend 33/33 test.
- Mã: BR-01.2, UC-01, DS-02
- File: `design/database/data/vietnam-sap-nhap-phuong-xa.xlsx` (mới), `design/database/tools/gen_ward_seed.py` (mới), `development/backend/src/main/resources/db/migration/V5__seed_wards.sql` (mới), `docs/dev-guides/uc-01-dang-ky-doanh-nghiep.md`, `docs/dev-guides/0-2-co-so-du-lieu.md`, `design/ui/UC-01-dang-ky-doanh-nghiep.md`, `development/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: UC-01 backend và thiết kế giao diện

- Nội dung: nhánh `khai/UC-01-dang-ky-doanh-nghiep`. Chốt Q-89 (mật khẩu 8 đến 72 ký tự có chữ và số), Q-90 (số điện thoại 10 chữ số), thêm BR-01.11; danh mục Phường/Xã chờ file của Mai Văn Khai. Mô hình: `TECH_TABLES` thêm `account_token`, `pending_registration`; `NotificationOutbox` thêm 4 thuộc tính; sinh lại Class, ERD (45 bảng), kiểm tra đạt. Backend: migration V4, entity, `RegistrationService` (đăng ký, kích hoạt, gửi lại link, hủy quá 7 ngày), API danh mục, `EmailService` và `OutboxSender` (0.6 phần email), `RegistrationCleanupJob`, tiện ích `SecureTokens` dùng chung với UC-03; 33/33 test; chạy thử trên cơ sở dữ liệu thật. `design/ui/UC-01-dang-ky-doanh-nghiep.md` chờ xác nhận, có 3 điểm cần chốt; chưa viết mã giao diện theo quy tắc 3.1. Ghi 410 và 4 endpoint vào `design/api.md`.
- Mã: UC-01, BR-01.1 đến BR-01.11, Q-60, Q-75, Q-89, Q-90, NFR-06, NFR-13, DS-02, DS-03
- File: `analysis/scenario.md`, `analysis/uc/uc-specs.md`, `analysis/use-cases.md`, `design/tools/domain_model.py`, `design/class/*`, `design/vp/class.*`, `design/database/*`, `design/api.md`, `design/ui/UC-01-dang-ky-doanh-nghiep.md` (mới), `design/ui/README.md`, `development/backend/...`, `development/frontend/src/lib/api/schema.d.ts`, `development/README.md`, `docs/dev-guides/uc-01-dang-ky-doanh-nghiep.md`, `docs/progress.md`
- Tiến độ: 89/90 câu hỏi đã chốt

## 2026-11-19, Mai Văn Khai và Claude: thiết kế giao diện UC-03, Playwright cho End-to-End và Responsive

- Nội dung: `design/ui/UC-03-dang-nhap.md` (mới, viết theo đặc tả và mã tham khảo, chờ xác nhận): các trang và vai trò, luồng chính, luồng thay thế, câu thông báo của năm ngoại lệ, bố cục hai cỡ màn hình, trạng thái. Thêm Playwright 1.65.1 (Chromium) vào frontend tham khảo theo quyết định của Mai Văn Khai: `playwright.config.ts` (hai project 1280 x 800 và 375 x 812, tự khởi động backend và Vite), `e2e/login.spec.ts`, `e2e/responsive.spec.ts`; 12/12 đạt. Kiểm thử phát hiện trang đăng nhập không có tiêu đề (CardTitle là `div`), đã sửa thành `h1`. Ghi Playwright vào ADR-004, `thu-vien.md` Bước 9.6 (lệnh cài, cấu hình, các lỗi đã gặp), quy tắc mục 4 (hiện trạng End-to-End, Responsive), `development/README.md`.
- Mã: UC-03, ADR-004, NFR-04
- File: `design/ui/UC-03-dang-nhap.md` (mới), `design/ui/README.md`, `development/frontend/` (playwright.config.ts, e2e/, vite.config.ts, tsconfig.node.json, package.json, .gitignore, login-page.tsx), `docs/decisions/004-tech-stack.md`, `docs/dev-guides/thu-vien.md`, `docs/dev-guides/quy-tac-phat-trien.md`, `development/README.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: sửa ba chỗ lệch quy tắc, bổ sung quy tắc giao diện và kiểm thử

- Nội dung: (1) cấu hình `app.jwt.*`, `app.admin.*` chuyển sang `record` `JwtProperties`, `AdminProperties` với `@ConfigurationProperties` và `@ConfigurationPropertiesScan`, bỏ hết `@Value`; (2) `AdminBootstrap` không ghi email vào log; (3) đọc người dùng hiện tại bằng một truy vấn `left join fetch treat(...)` thay vì ba câu (đã đếm bằng log SQL). Backend 22/22 test, khởi động và đăng nhập thử đạt. `quy-tac-phat-trien.md`: thêm mục 3 Giao diện (3.1 trước khi lập trình, đầu ra trong `design/ui/`; 3.2 khi lập trình, do Claude bổ sung chờ duyệt) và mục 4 Kiểm thử toàn hệ thống (bảy loại, bảng áp vào dự án và hiện trạng: chưa có công cụ E2E và hiệu năng). `design/ui/README.md` (mới): quy ước giao diện dùng chung.
- Mã: NFR-04, NFR-10, NFR-14, BR-03.9, BR-03.10, ADR-007
- File: `development/backend/...` (BackendApplication, config/JwtProperties, config/AdminProperties, SecurityConfig, AdminBootstrap, JwtService, AuthService, AuthController, UserAccountRepository, AccountService), `docs/dev-guides/quy-tac-phat-trien.md`, `design/ui/README.md` (mới), `CLAUDE.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: quy tắc phát triển phần mềm

- Nội dung: `docs/dev-guides/quy-tac-phat-trien.md` (mới) ghi bộ quy tắc do Mai Văn Khai đưa ra: nguyên tắc chung (Ponytail, tận dụng cái có sẵn, giữ kiến trúc, các bước kiểm tra sau khi làm) và 11 nhóm quy tắc backend Java Spring Boot, kèm ghi chú áp vào dự án (ADR-007, Lombok đã dùng, Flyway, ProblemDetail, chưa có công cụ static analysis). `CLAUDE.md` mục Quy ước và README của `docs/dev-guides/` trỏ tới file này. Đối chiếu mã `development/` với quy tắc: ba chỗ lệch (cấu hình `app.jwt.*` đọc bằng `@Value` rải ở bốn lớp, log email quản trị, ba truy vấn mỗi yêu cầu khi đọc người dùng hiện tại), chưa sửa.
- Mã: ADR-004, ADR-007
- File: `docs/dev-guides/quy-tac-phat-trien.md` (mới), `docs/dev-guides/README.md`, `CLAUDE.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: UC-03 Đăng nhập trong dự án tham khảo

- Nội dung: nhánh `khai/UC-03-dang-nhap`. Mô hình: `UserAccount` thêm `failedLoginCount`, `lockedUntil` (BR-03.5, G-03), sinh lại Class, ERD, kiểm tra đạt. Backend: migration V3, entity tài khoản kế thừa SINGLE_TABLE (`COMPANY`, `SUPPLIER`, `PLATFORM_ADMIN`), `AuthService` (đăng nhập, khóa 15 phút, xoay vòng refresh token, đăng xuất), `CurrentUserConverter` đọc vai trò và trạng thái từ cơ sở dữ liệu mỗi yêu cầu, `AdminBootstrap`; 22/22 test. Frontend: `authFetch` làm mới một lần rồi gửi lại, `AuthProvider` khôi phục phiên, trang đăng nhập, chặn trang theo vai trò, bố cục có nút Đăng xuất; 9/9 test; chạy thử đầu cuối qua proxy đạt. Ghi 429 cho ngoại lệ 4.4 và bốn endpoint vào `design/api.md`.
- Mã: UC-03, BR-03.1 đến BR-03.10, NFR-01, NFR-10, ADR-004, DS-02, DS-03, DS-04
- File: `design/tools/domain_model.py`, `design/class/*`, `design/vp/class.*`, `design/database/*`, `design/api.md`, `development/backend/...`, `development/frontend/...`, `development/README.md`, `docs/dev-guides/uc-03-dang-nhap.md`, `analysis/use-cases.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: sửa theo lần rà ponytail-review dự án development (mục 1, 2)

- Nội dung: (1) bỏ `hibernate.jdbc.time_zone: UTC` (cột `TIME` lưu 14:00 thành 06:00, đã kiểm bằng psql), thêm test đọc giá trị thô bằng `JdbcTemplate`. (2) Migration `V2__meal_type_unique_name.sql` (chỉ mục duy nhất `lower(name)`), `GlobalExceptionHandler` trả 409 cho `DataIntegrityViolationException`, test cơ sở dữ liệu chặn trùng. Khi chạy test phát hiện locale `C` làm `lower('TRƯA')` ra `trƯa`: tạo lại `mealplatform`, `mealplatform_test` với locale ICU `vi`. Backend 11/11 test đạt. Sửa `thu-vien.md` (Bước 0 lệnh `createdb`, Bước 2, Bước 3) và `development/README.md`.
- Mã: NFR-07, NFR-14, ADR-004
- File: `development/backend/...` (application.yaml, V2 migration, GlobalExceptionHandler, ApiFoundationTests), `development/README.md`, `docs/dev-guides/thu-vien.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: dự án tham khảo trong development và chạy thử hướng dẫn thư viện

- Nội dung: dựng `development/backend` (Spring Boot 4.1.2 từ start.spring.io, MVC nhiều tầng, gói `www.n14`, SecurityConfig JWT HS256, SchedulingConfig, ProblemDetail, module mẫu loại bữa, SpaController) và `development/frontend` (Vite, React 19, TypeScript ~6.0, Tailwind 4, shadcn/ui radix nova, React Router, TanStack Query, openapi-fetch, react-hook-form, zod, Vitest, ESLint với import-x) theo Bước 0 đến 9 và 17 của `thu-vien.md`. Kết quả: backend 9/9 test trên PostgreSQL thật, jar chạy một origin; frontend tsc, lint, 3/3 test, build đạt; proxy `/api` và quy tắc chặn import chéo hoạt động. Sửa `thu-vien.md` theo kết quả: cổng PostgreSQL, health `DOWN` khi chưa có Mailpit, cờ `shadcn init -b radix -p nova`, gói `cn`, component `field` thay `form`, `overrides` cho `openapi-typescript` với TypeScript 6, `cleanup` trong setup của Vitest, `eslint-plugin-import-x` kèm bộ phân giải TypeScript, phân quyền `/api/**` cho phép trang tĩnh, mã `SpaController`. Tạo hai cơ sở dữ liệu `mealplatform`, `mealplatform_test` trên PostgreSQL của máy.
- Mã: ADR-004, ADR-007, NFR-10, NFR-14
- File: `development/` (mới, chưa commit), `docs/dev-guides/thu-vien.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: viết lại tài liệu thư viện thành hướng dẫn theo thứ tự

- Nội dung: `docs/dev-guides/thu-vien.md` viết lại thành các bước theo thứ tự triển khai (Bước 0 chuẩn bị máy, Bước 1 đến 9 ứng với 0.1 đến 0.9, Bước 10 đến 17 ứng với giai đoạn 1 đến 9 của kế hoạch); mỗi thư viện kèm lệnh cài hoặc đoạn `<dependency>`, cấu hình `application.yaml`, `application-local.yaml`, `vite.config.ts`, `tsconfig`, `eslint.config.js`, đoạn mã khung (SecurityConfig với Nimbus HS256, SchedulingConfig, client `openapi-fetch`, provider TanStack Query, sinh PDF bằng openhtmltopdf với phông tiếng Việt) và cách kiểm tra.
- Mã: ADR-004, ADR-007, NFR-04, NFR-06, NFR-07, NFR-10, NFR-13, NFR-14
- File: `docs/dev-guides/thu-vien.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: tài liệu thư viện theo giai đoạn và tính năng

- Nội dung: `docs/dev-guides/thu-vien.md` (mới): nguyên tắc thêm thư viện; hiện trạng `pom.xml`, `package.json` của repo mã nguồn; từng mục 0.1 đến 0.9 (thư viện, cách dùng chính, chỗ đặt mã theo ADR-007, đoạn `<dependency>` và lệnh cài); bảng 26 UC (thư viện mới, tính năng dùng sẵn, component shadcn/ui); thư viện của giai đoạn 9 và giai đoạn 2; danh sách không thêm. Tên starter đối chiếu `pom.xml` sinh từ start.spring.io cho Spring Boot 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-flyway`). ADR-004: đổi `oxlint` thành ESLint kèm `eslint-plugin-import`, TypeScript theo repo (~6.0), ghi chú tên starter Spring Boot 4.
- Mã: ADR-004, ADR-007, NFR-04, NFR-06, NFR-07, NFR-13, NFR-14
- File: `docs/dev-guides/thu-vien.md` (mới), `docs/dev-guides/README.md`, `docs/decisions/004-tech-stack.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: repo mã nguồn riêng và cấu trúc code (ADR-007)

- Nội dung: chốt ADR-007: mã nguồn ở repo `enterprise-catering-platform`, repo này giữ đặc tả, ERD, sơ đồ (Mai Văn Khai tự chép sang khi hoàn thiện); backend MVC nhiều tầng, mỗi tầng chia thư mục con theo module, gói gốc `www.n14`, package bổ sung theo giai đoạn; frontend theo `project-structure.md` (bulletproof-react) với feature theo module. Rà khung repo mã nguồn: thiếu `.gitkeep` cho thư mục rỗng, `pom.xml` thiếu thư viện ADR-004 (JWT, Flyway, mail, Thymeleaf, actuator, springdoc, openhtmltopdf), chưa có `db/migration`, chưa chặn `application-local.yaml`, frontend chưa cài thư viện, README rỗng (chưa sửa repo mã nguồn). Bỏ `development/.gitkeep` của repo này.
- Mã: ADR-007, ADR-004
- File: `docs/decisions/007-repo-ma-nguon-va-cau-truc-code.md` (mới), `CLAUDE.md`, `docs/decisions/004-tech-stack.md`, `docs/dev-guides/README.md`, `docs/dev-guides/0-1-khung-project.md`, `docs/dev-guides/0-3-khuon-ma-backend.md`, `docs/dev-guides/0-9-khung-frontend.md`, `analysis/report-outline.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: NCC lập bảng kê thủ công (Q-88)

- Nội dung: UC-22 thêm luồng thay thế 1e (NCC chọn hợp đồng, chọn kỳ đã kết thúc có đơn hoàn thành chưa vào bảng kê, bấm "Lập bảng kê"; hệ thống lập theo cùng quy tắc với bảng kê tự động rồi tiếp tục bước 3), ngoại lệ 1e.2.1, 1e.4.1, BR-22.15. Không lập cho kỳ chưa kết thúc, NCC không nhập số liệu, mỗi kỳ một bảng kê, ghi nhật ký. Luồng thay thế không vẽ trên Activity (AD-22), ảnh UC-22 không đổi. Mô hình không đổi.
- Mã: Q-88, UC-22, BR-22.15, NFR-06, NFR-09
- File: `analysis/uc/uc-specs.md`, `analysis/scenario.md`, `design/activity/UC-22-doi-soat-bang-ke-va-ghi-nhan-thanh-toan.md`, `docs/dev-guides/uc-22-bang-ke-thanh-toan.md`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: 87/88 câu hỏi đã chốt

## 2026-11-19, Mai Văn Khai và Claude: phiếu thanh toán PENDING đưa vào giai đoạn 1 (Q-87)

- Nội dung: UC-22 viết lại theo luồng phiếu: Admin doanh nghiệp mở bảng kê, chọn phương thức (Tiền mặt hoặc Chuyển khoản), bấm "Thanh toán"; hệ thống tạo `Payment` `PENDING` (số tiền yêu cầu bằng số còn phải thu, mã phiếu); NCC xác nhận thủ công (số tiền thực nhận, phương thức thực tế) thì `RECORDED`. BR-22.7, BR-22.11, BR-22.13 sửa; BR-22.14 mới; luồng chính 9 bước; luồng thay thế đánh số lại (4a sổ đối soát, 4b phương thức, 9a hủy lần thu); ngoại lệ 5.1, 7.1, 7.2, 9.1 mới hoặc đổi số; bỏ luồng "Báo đã thanh toán" kèm chứng từ và ngoại lệ file chứng từ. UC-37 ngoại lệ 5a.1 sửa theo. Mô hình: `PaymentStatus` thêm `PENDING`; `Payment` thêm `code`, `requestedAmount`. VietQR và webhook (Q-86) giữ ở giai đoạn 2, dựa trên phiếu của giai đoạn 1. Sinh lại Class, ERD, Activity UC-22 (thêm làn Admin doanh nghiệp), báo cáo 3.1, 3.3.2, 3.4.
- Mã: Q-87, Q-86, UC-22, UC-37, BR-22.7, BR-22.11, BR-22.13, BR-22.14
- File: `analysis/uc/uc-specs.md`, `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/scenario-narrative.md`, `analysis/glossary.md`, `design/tools/domain_model.py`, `design/class/*`, `design/vp/*`, `design/database/*`, `design/activity/UC-22-*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/dev-guides/uc-22-bang-ke-thanh-toan.md`, `docs/dev-guides/uc-37-giao-hang.md`, `docs/dev-guides/0-8-luu-file.md` (bỏ chứng từ thanh toán), `docs/development-plan.md`, BR-37.7 và UC-37 ngoại lệ 6a.1, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: doanh nghiệp chọn phương thức và bấm Thanh toán để tạo phiếu (Q-86)

- Nội dung: doanh nghiệp mở bảng kê, chọn phương thức thanh toán của NCC (Tiền mặt hoặc Chuyển khoản), bấm "Thanh toán"; hệ thống tạo `Payment` `PENDING` ghi phương thức đã chọn. Phiếu chuyển khoản có mã chuyển khoản và VietQR, chờ webhook hoặc NCC xác nhận; phiếu tiền mặt không có QR, NCC xác nhận khi nhận tiền.
- Mã: Q-86, Q-87
- File: `analysis/scenario-phase2.md`, `analysis/scenario.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: phiếu giữ PENDING tới khi webhook hoặc NCC xác nhận (Q-86)

- Nội dung: phiếu thanh toán giữ `PENDING`, không có thời hạn, không tự hủy, chỉ chuyển `RECORDED` khi webhook báo tiền về hoặc NCC xác nhận thủ công. Bỏ trạng thái `CANCELLED` và quy tắc đổi tài khoản thì hủy phiếu; doanh nghiệp trả bằng cách khác thì NCC xác nhận phiếu với phương thức thực tế.
- Mã: Q-86, Q-87
- File: `analysis/scenario-phase2.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: phiếu thanh toán là lần thu tạo trước ở PENDING (Q-86)

- Nội dung: giai đoạn 2, phiếu thanh toán là một `Payment` tạo trước ở `PENDING` (số tiền yêu cầu, mã chuyển khoản riêng của phiếu), chuyển `RECORDED` với số tiền thực nhận khi webhook tới hoặc khi NCC xác nhận thủ công; mỗi bảng kê tối đa một phiếu `PENDING`, đổi tài khoản thì phiếu cũ `CANCELLED`; tiền về cho phiếu đã hủy vẫn ghi nhận. Mã chuyển khoản chuyển từ `Statement` sang phiếu. Mô hình giai đoạn 1 không đổi.
- Mã: Q-86, Q-87, BR-22.7
- File: `analysis/scenario-phase2.md`, `analysis/scenario.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: hướng thanh toán đi từ bảng kê (Q-87)

- Nội dung: chốt hướng thanh toán: lần thu phát sinh từ bảng kê, một bảng kê có nhiều lần thu, mỗi lần một phần tiền; không ghi khoản tiền chung rồi cấn trừ vào nhiều bảng kê, không có khoản trả trước. Mô hình giữ nguyên (`Statement` ◆ `Payment` 1 / 0..*). Ghi vào BR-22.7, Q-87, kịch bản giai đoạn 2 (VietQR) và giải thích Class Diagram. Sinh lại mục 3.3.2 của báo cáo.
- Mã: Q-87, Q-86, BR-22.7, UC-22
- File: `analysis/uc/uc-specs.md`, `analysis/scenario.md`, `analysis/scenario-phase2.md`, `design/class/giai-thich-class-diagram.md`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: sửa theo lần rà ponytail-review (mục 1, 2)

- Nội dung: (1) BR-22.12: phương thức đã dùng cho lần thu không sửa được ngân hàng, số tài khoản, chủ tài khoản; muốn đổi thì thêm phương thức mới và ngưng dùng phương thức cũ, để lần thu cũ giữ đúng tài khoản. (2) `gen_vp_activity.py UC-xx` luôn nhập đủ 26 sơ đồ vào `activity.vpp`, tham số chỉ lọc ảnh cần xuất (trước đây xóa các sơ đồ khác khỏi project); đã chạy thử với UC-22: 26 sơ đồ trong project, chỉ xuất ảnh UC-22. Sinh lại mục 3.3.2 của báo cáo.
- Mã: Q-87, BR-22.12, UC-22, ADR-005
- File: `analysis/uc/uc-specs.md`, `analysis/scenario.md`, `analysis/glossary.md`, `docs/dev-guides/uc-22-bang-ke-thanh-toan.md`, `design/activity/tools/gen_vp_activity.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: lớp PaymentMethod ở giai đoạn 1, bỏ phương thức và tài khoản nhận tiền khỏi hợp đồng (Q-87)

- Nội dung: NCC tự khai phương thức thanh toán (Tiền mặt, Chuyển khoản kèm ngân hàng, số tài khoản, chủ tài khoản) ở UC-22 luồng 4c; hợp đồng không ghi phương thức và tài khoản nhận tiền; bảng kê hiển thị các phương thức đang dùng; mỗi lần thu ghi một phương thức (ngoại lệ 5.1 mới: chưa có phương thức; ngoại lệ số tiền đổi thành 5.2). Mô hình: lớp `PaymentMethod` (`Supplier` ◆ 1 / 0..*, `PaymentMethod` với `Payment` 1 / 0..* "is used in"), enum đổi tên `PaymentMethodType`, bỏ `Contract.paymentMethod`, `Contract.bankAccount`, `Payment.method`. Sinh lại Class Diagram (42 class, 63 quan hệ), ERD (43 bảng, 69 khóa ngoại), Activity UC-22 và các mục 3.1, 3.3.2, 3.4 của báo cáo Word. CK-01 đến CK-13 và Activity đều đạt. `schema.sql` chưa chạy thử lại vì PostgreSQL trên máy đang tắt. Chạy `gen_vp_activity.py UC-22` ghi đè `activity.vpp` chỉ còn một sơ đồ; đã chạy lại cho đủ 26 sơ đồ (chỉ ảnh UC-22 đổi).
- Mã: Q-87, Q-78, Q-86, UC-18, UC-22, BR-18.6, BR-18.13, BR-22.12, BR-22.13, DS-02, DS-04
- File: `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/scenario-narrative.md`, `analysis/uc/uc-specs.md`, `analysis/glossary.md`, `design/tools/domain_model.py`, `design/tools/check_diagrams.py`, `design/class/*.png`, `design/class/giai-thich-class-diagram.md`, `design/vp/class.*`, `design/vp/activity.*`, `design/database/erd-*`, `design/database/schema.sql`, `design/database/erd.md`, `design/activity/UC-22-*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/dev-guides/uc-18-tao-hop-dong.md`, `docs/dev-guides/uc-22-bang-ke-thanh-toan.md`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: 86/87 câu hỏi đã chốt

## 2026-11-19, Mai Văn Khai và Claude: phương thức thanh toán không ghi trong hợp đồng (Q-86)

- Nội dung: giai đoạn 2 bỏ liên kết hợp đồng với phương thức thanh toán, để thanh toán linh động khi ngân hàng lỗi; doanh nghiệp chọn tài khoản chuyển khoản đang dùng của NCC khi lập phiếu thanh toán. Bỏ điểm cần chốt "ngưng phương thức hợp đồng đang dùng".
- Mã: Q-86, BR-18.6
- File: `analysis/scenario-phase2.md`, `analysis/scenario.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: phương thức thanh toán do NCC cấu hình, chỉ ghi nhận số tiền (Q-86)

- Nội dung: giai đoạn 2 thêm lớp `PaymentMethod` do NCC cấu hình (Tiền mặt, Chuyển khoản kèm tài khoản), thay enum và hai thuộc tính phương thức, tài khoản của hợp đồng; kết nối webhook gắn theo từng tài khoản. Lần thu tự động ghi đúng số tiền thực nhận kể cả vượt, NCC tự đối soát với doanh nghiệp; ghi nhận thủ công giai đoạn 1 giữ BR-22.7. Mô hình giai đoạn 1 không đổi.
- Mã: Q-86, BR-18.6, BR-22.7
- File: `analysis/scenario-phase2.md`, `analysis/scenario.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: số tiền giao dịch khác phiếu thanh toán (Q-86)

- Nội dung: giao dịch có số tiền khác phiếu vẫn được ghi nhận theo số tiền thực nhận, bảng kê chuyển `PARTIALLY_PAID`, phiếu sau lập theo số còn phải thu. Thêm điểm cần chốt: giao dịch lớn hơn số còn phải thu.
- Mã: Q-86, BR-22.7
- File: `analysis/scenario-phase2.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: phiếu thanh toán cho mã VietQR (Q-86)

- Nội dung: mã VietQR tạo từ phiếu thanh toán có số tiền bằng số còn phải thu của bảng kê, nên không có chuyển thừa; không cần chứng từ đính kèm. Bỏ hai điểm cần chốt tương ứng; giao dịch có số tiền khác phiếu vào "Giao dịch chưa khớp".
- Mã: Q-86, UC-22
- File: `analysis/scenario-phase2.md`, `analysis/scenario.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: thanh toán VietQR tự động ghi nhận đưa vào giai đoạn 2 (Q-86)

- Nội dung: phân tích lại quan hệ của `Statement`, `Payment` với `Contract`, `Order`, `Supplier`, `Company`: giữ nguyên ba quan hệ hiện có, không nối thẳng với tổ chức (đi qua `Contract` và `Partnership`). Chốt Q-86: doanh nghiệp trả bằng mã VietQR, dịch vụ báo biến động số dư gửi webhook để tự ghi nhận lần thu; webhook lỗi thì NCC ghi nhận thủ công. Thuộc giai đoạn 2; giai đoạn 1 giữ BR-22.6, BR-22.7. Ghi nội dung nghiệp vụ, các điểm cần chốt và thay đổi mô hình dự kiến vào `scenario-phase2.md` GĐ12. Chưa sửa `domain_model.py`.
- Mã: Q-86, UC-22, BR-22.6, BR-22.7, BR-22.11, NFR-06, ADR-006
- File: `analysis/scenario.md`, `analysis/scenario-phase2.md`, `CLAUDE.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: 85/86 câu hỏi đã chốt

## 2026-11-19, Mai Văn Khai và Claude: hướng dẫn triển khai từng mục của kế hoạch phát triển

- Nội dung: thư mục `docs/dev-guides/` gồm mục lục và 36 file hướng dẫn (9 mục nền tảng của giai đoạn 0, 26 UC, giai đoạn 9). Mỗi file theo cùng khung: mục tiêu, tổng quan, các vấn đề cần giải quyết kèm giải thích, cách tiếp cận và lý do, các bước thực hiện (API, dữ liệu, frontend), kiểm thử, tài liệu liên quan. Nội dung lấy từ đặc tả UC (BR, câu thông báo, ngoại lệ), NFR và ADR-004; đoạn code là khung minh họa.
- Các chỗ mô hình dữ liệu cần bổ sung khi code (ghi trong hướng dẫn tương ứng, chưa sửa `domain_model.py`): bản đăng ký chờ kích hoạt và token (UC-01, UC-02, UC-04, UC-41); cột khóa đăng nhập (UC-03); thông báo trong hệ thống (0.6); bảng nhật ký tác vụ (0.7); cột file ở nhiều bảng (0.8); trường hồ sơ nhà cung cấp và quan hệ ca phục vụ (UC-11); `closeDayOffset` của ca, thời điểm mở, đóng của ngày và ca (UC-26, UC-29); `service_date`, `meal_type_id` của lượt đặt (BR-32.4); yêu cầu chấm dứt hợp đồng (UC-21); giờ xuất giao, người xác nhận nhận hàng (UC-37, UC-38); bộ đếm số hợp đồng (UC-18).
- Mã: ADR-004, DS-02, DS-03, DS-04, NFR-01, NFR-04, NFR-06, NFR-07, NFR-13, NFR-14
- File: `docs/dev-guides/*` (mới), `docs/development-plan.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: kế hoạch phát triển giai đoạn 1

- Nội dung: `docs/development-plan.md` chia việc code 26 UC thành 10 giai đoạn theo vòng đời nghiệp vụ (0 nền tảng kỹ thuật, 1 tài khoản, 2 kết nối, 3 món và gói suất, 4 bảng giá và hợp đồng, 5 khung thực đơn, 6 đặt món và đơn hàng, 7 thanh toán, 8 các UC Should, 9 hoàn thiện). Mỗi mục ghi vấn đề, cách tiếp cận, các bước triển khai và điều kiện hoàn thành; quy trình chung làm một UC ở mục 1.2. Ghi một điểm cần quyết khi làm: nơi lưu thông báo trong hệ thống (UC-41), mô hình hiện chỉ có `NotificationOutbox`.
- Mã: ADR-003, ADR-004, ADR-006, NFR-06, NFR-07, NFR-10, NFR-13
- File: `docs/development-plan.md` (mới), `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: chốt phiên bản Spring Boot và React + Vite (ADR-004)

- Nội dung: ADR-004 thêm mục "Phiên bản" (tra 19/11/2026): Spring Boot 4.1.2 (dòng 3.5 đã hết hỗ trợ 30/06/2026), Java 21, Maven Wrapper, springdoc 3.x, PostgreSQL 17; Node 24, Vite 8, React 19, Tailwind 4, React Router 8, TanStack Query 5, TypeScript theo mẫu `create-vite`. Đổi `eslint`, `prettier` thành `oxlint` theo mẫu Vite. Ghi thông số tạo project trên start.spring.io và lệnh tạo frontend. Thành viên tự tạo khung project.
- Mã: ADR-004
- File: `docs/decisions/004-tech-stack.md`, `CLAUDE.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: sửa ERD và xác thực theo lần rà ponytail-review (mục 1 đến 5), chỉ dùng Lombok

- Nội dung:
  - Cookie refresh token áp cho `/api/account/auth` (làm mới và đăng xuất), để đăng xuất (UC-03) thu hồi được token.
  - Làm mới token đồng thời: frontend chỉ chạy một yêu cầu làm mới tại một thời điểm (Promise chung trong tab, Web Locks API giữa các tab), tránh bị đăng xuất khi nhiều API cùng nhận 401.
  - `gen_erd.py` sinh `CREATE INDEX` cho mọi cột khóa ngoại (63 chỉ mục), vì PostgreSQL không tự tạo như MySQL.
  - Thời điểm dùng `timestamptz` (10 cột); ngày phục vụ, giờ mở ca giữ `date`, `time`.
  - Quy tắc dữ liệu mẫu: không chèn `id`; nếu chèn id cố định thì `setval` bộ đếm.
  - Bỏ MapStruct, chỉ dùng Lombok; DTO là `record`, chuyển đổi bằng phương thức `from(entity)` viết tay. Ghi cách thêm MapStruct sau (`lombok-mapstruct-binding`).
  - Chạy thử `schema.sql` trên PostgreSQL 17: 42 bảng, 63 chỉ mục. CK, EK đều đạt (trừ mục kiểm tay).
- Mã: ADR-004, DS-02, DS-03, UC-03, NFR-01, NFR-07
- File: `docs/decisions/004-tech-stack.md`, `design/api.md`, `design/tools/domain_model.py`, `design/database/tools/gen_erd.py`, `design/database/schema.sql`, `design/database/erd-*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: ERD chuyển sang PostgreSQL

- Nội dung:
  - `SQL_TYPE` theo PostgreSQL (`integer`, `numeric(12,0)`, `timestamp`); khóa chính `BIGINT GENERATED BY DEFAULT AS IDENTITY` thay `AUTO_INCREMENT`.
  - Bảng kỹ thuật `refresh_token` (token_hash, expires_at, last_used_at, revoked_at, user_account_id) khai ở `TECH_TABLES` trong `domain_model.py`, vẽ trên ERD tổng hợp và ERD nhóm 1 ngay bên phải `user_account` (đặt ở hàng cuối thì đường nối cắt qua `kitchen`, `verification_submission`), không có class.
  - EK-09 kiểm theo từ khóa dành riêng của PostgreSQL. CK-01 đến CK-13, EK đều đạt (trừ mục kiểm tay).
  - Chạy thử `schema.sql` trên cụm PostgreSQL 17 tạm: tạo đủ 42 bảng, 67 khóa ngoại, cột id tự tăng hoạt động.
  - Câu hỏi 5 của quy tắc vẽ ERD (kiểu cột trạng thái): đề xuất giữ `varchar(30)` kèm CHECK, chờ duyệt.
- Mã: ADR-004, DS-02, EK-09, NFR-01, BR-42.4
- File: `design/tools/domain_model.py`, `design/database/tools/gen_erd.py`, `design/tools/check_diagrams.py`, `design/database/schema.sql`, `design/database/erd-*`, `design/database/erd.md`, `design/database/drawing-rules.md`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/decisions/004-tech-stack.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: ADR-004 không còn câu hỏi mở

- Nội dung: môn học không bắt buộc Jakarta EE. ADR-004 đổi mục "Còn mở" thành "Các câu hỏi đã chốt", ghi kết quả bốn câu hỏi của bản đề xuất 10/11/2026.
- Mã: ADR-004
- File: `docs/decisions/004-tech-stack.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: chạy bằng dịch vụ cục bộ, bảng `meal_order`

- Nội dung:
  - ADR-004: trước mắt chạy bằng PostgreSQL và Mailpit cài trên máy, Docker làm sau. Bỏ `spring-boot-docker-compose` khỏi danh sách hiện tại; kiểm thử tích hợp chạy trên cơ sở dữ liệu kiểm thử cục bộ (profile `test`), Testcontainers thêm khi có Docker.
  - Bảng `order` đổi tên thành `meal_order` (EK-09): thêm `TABLE_NAMES` trong `domain_model.py`, `gen_erd.py` dùng tên này; khóa ngoại thành `meal_order_id`. Class vẫn là `Order`. CK-01 đến CK-13 đạt; EK-09 đạt.
- Mã: ADR-004, DS-02, EK-09
- File: `docs/decisions/004-tech-stack.md`, `design/tools/domain_model.py`, `design/database/tools/gen_erd.py`, `design/tools/check_diagrams.py`, `design/database/schema.sql`, `design/database/erd-*`, `design/database/erd.md`, `design/review/2026-11-16-kiem-tra-so-do.md`, `analysis/glossary.md`, `CLAUDE.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: ADR-004 chốt PostgreSQL và xác thực bằng JWT

- Nội dung:
  - Cơ sở dữ liệu PostgreSQL thay cho đề xuất MySQL 8, để sau này dùng pgvector cho tính năng AI. Thư viện: driver `postgresql`, `flyway-database-postgresql`, Testcontainers `postgresql`; Docker dùng image `pgvector/pgvector`. Chưa thêm `hibernate-vector` hay Spring AI vì giai đoạn 1 không cần.
  - Xác thực bằng JWT qua `spring-boot-starter-oauth2-resource-server` (bỏ `spring-session-jdbc`). Để vẫn đáp ứng thu hồi ngay (BR-42.4, Q-64) và hết phiên sau 30 phút (NFR-01): access token 15 phút giữ trong bộ nhớ; refresh token trong cookie HttpOnly, lưu bản băm ở bảng `refresh_token`, xoay vòng mỗi lần dùng; mỗi yêu cầu kiểm trạng thái tài khoản và doanh nghiệp.
  - Việc kéo theo (chưa làm): `gen_erd.py` sinh DDL PostgreSQL, EK-09 theo từ khóa PostgreSQL, bảng `refresh_token`; NFR-07 (3) dùng chỉ mục duy nhất có điều kiện thay cột sinh ra.
- Mã: ADR-004, NFR-01, NFR-07, BR-42.4, Q-64, DS-02, DS-03
- File: `docs/decisions/004-tech-stack.md`, `CLAUDE.md`, `design/api.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: chốt framework ADR-004 (Spring Boot và React với shadcn/ui)

- Nội dung:
  - Nhóm chọn phương án C: backend Spring Boot cung cấp REST API, frontend React dùng shadcn/ui. ADR-004 ghi danh sách thư viện của từng phần kèm lý do theo NFR, BR và component shadcn/ui.
  - Sửa các điểm lỗi thời: lọc tenant ở tầng service thay cho `@TenantId` (bảng `contract`, `order`, `price_list_version` thuộc cả hai bên); bỏ Apache POI và ZXing (tính năng giai đoạn 2); thêm chỗ lưu file tải lên; phiên lưu ở server (`spring-session-jdbc`) thay vì JWT để thu hồi phiên ngay khi khóa doanh nghiệp (BR-42.4).
  - Còn mở: MySQL 8, demo local bằng Docker Compose, đổi tên bảng `order` (EK-09), Jakarta EE có bắt buộc không.
  - DS-03 ghi quy ước REST (đường dẫn theo module, mã lỗi 400 đến 409); `CLAUDE.md` cập nhật mục Tech stack và thư mục `development/backend`, `development/frontend`.
- Mã: ADR-004, ADR-001, ADR-006, DS-03, NFR-01, NFR-07, NFR-10, NFR-13, NFR-14, BR-42.4
- File: `docs/decisions/004-tech-stack.md`, `CLAUDE.md`, `design/api.md`, `docs/STATUS.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: bỏ theo dõi các file riêng máy của graphify

- Nội dung: `.gitignore` bỏ qua `graphify-out/cache/` (trừ `cache/semantic/`, tạo lại tốn token LLM), các thư mục ảnh chụp theo ngày `graphify-out/20*/`, `.graphify_python` (đường dẫn trình thông dịch của máy), `.graphify_build_state.json`, `.graphify_labels.pending.json`, `.graphify_detect.json`, `cost.json`. Gỡ 52 file này khỏi git (file vẫn còn trên máy). Vẫn chia sẻ `graph.json`, `GRAPH_REPORT.md`, `graph.html`, `manifest.json`, nhãn và `converted/`.
- File: `.gitignore`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: ràng buộc người thực hiện trong ERD

- Nội dung: `design/database/erd.md` ghi ràng buộc kiểm tay (EK-05) cho `company_lock_log.user_account_id` và `verification_submission.user_account_id`: phải là tài khoản quản trị nền tảng (bảng `user_account` dùng chung cho bốn loại tài khoản nên khóa ngoại không chặn được); `reviewed_at` và `user_account_id` cùng có khi lần gửi `VERIFIED` hoặc `NEEDS_INFO`, cùng rỗng khi `SUBMITTED` hoặc `RESUBMITTED`. Theo lần rà ponytail-review mục 1.
- Mã: DS-02, EK-05, BR-06.4, BR-42.8, Q-85
- File: `design/database/erd.md`, `docs/progress.md`

## 2026-11-19, Mai Văn Khai và Claude: chốt Q-85

- Nội dung: quản trị bấm "Xác minh" thì lần gửi xác minh chuyển `VERIFIED`, cùng lúc NCC chuyển `VERIFIED`. Thêm `VERIFIED` vào `SubmissionStatus`; ghi vào kịch bản (GĐ xác minh, bảng Q) và glossary. Đề nghị bổ sung vào UC-06 bước 6 và bảng Các trạng thái của `uc-specs.md` (chưa sửa đặc tả).
- Mã: Q-85, UC-06, BR-06.4, DS-04
- File: `analysis/scenario.md`, `analysis/glossary.md`, `design/tools/domain_model.py`, `design/vp/class.*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ Q: 84/85 đã chốt (Q-57 chuyển giai đoạn 2)

## 2026-11-19, Mai Văn Khai và Claude: quan hệ của Quản trị nền tảng trên Class Diagram, nêu Q-85

- Nội dung:
  - `PlatformAdminAccount` trước đây chỉ có kế thừa từ `UserAccount`, trong khi UC-06 và UC-42 yêu cầu lưu người thực hiện. Thêm association `PlatformAdminAccount` 0..1 "reviews" 0..* `VerificationSubmission` và thuộc tính `reviewedAt` (BR-06.4, UC-06 bước 6).
  - Lớp mới `CompanyLockLog` (newStatus : `CompanyStatus`, occurredAt, reason) cho lịch sử khóa, mở khóa doanh nghiệp: `Company` ◆ 1 / 0..* `CompanyLockLog`, `PlatformAdminAccount` 1 "performs" 0..* `CompanyLockLog` (BR-42.3, BR-42.8, G-26). Không tạo enumeration `LOCK`/`UNLOCK` vì đặc tả không có giá trị đó (CK-05); dùng `ACTIVE`, `DISABLED` của BR-42.1. Thêm dòng glossary.
  - ERD: bảng `company_lock_log`; `verification_submission` thêm `reviewed_at`, `user_account_id` cho phép rỗng. 41 class, 61 quan hệ, 41 bảng. CK-01 đến CK-13 đạt; ERD còn EK-09.
  - Q-85 (còn mở): đặc tả chưa nói lần gửi xác minh chuyển sang trạng thái nào khi được duyệt; đề xuất `APPROVED`.
- Mã: UC-06, UC-42, BR-06.4, BR-42.8, G-26, Q-85, DS-02, DS-04
- File: `design/tools/domain_model.py`, `design/class/*.png`, `design/vp/class.*`, `design/database/erd-*`, `design/database/schema.sql`, `design/review/2026-11-16-kiem-tra-so-do.md`, `analysis/glossary.md`, `analysis/scenario.md`, `design/class/giai-thich-class-diagram.md`, `design/class-diagram.md`, `design/database/erd.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ Q: 83/85 đã chốt (Q-57 giai đoạn 2, Q-85 còn mở)

## 2026-11-19, Mai Văn Khai và Claude: tên thuộc tính tiếng Anh trong tài liệu giải thích Class Diagram

- Nội dung: mục 4 của `design/class/giai-thich-class-diagram.md` ghi tên thuộc tính tiếng Anh, đúng tên trong `domain_model.py` (thay các mô tả tiếng Việt ở `Invitation`, `PriceListVersion`, `Contract`, `DeliveryAddress`, `MealType`, `Order`, `OrderLine`, `Statement`; giá trị loại món ghi `MAIN`, `SIDE`; lớp không có thuộc tính ghi "(none)"). Cột đổi tên thành "Thuộc tính" vì nay liệt kê đủ thuộc tính của mỗi lớp (thêm `voidReason` của `Payment`).
- Mã: DS-04
- File: `design/class/giai-thich-class-diagram.md`, `docs/progress.md`

## 2026-11-18, Mai Văn Khai và Claude: bảng `portion_item`, chốt Q-83 và Q-84, sắp thứ tự DDL

- Nội dung:
  - ERD giữ tên bảng nối `portion_item` cho quan hệ nhiều–nhiều `PortionDishGroup` với `DishStructureItem` (`JOIN_TABLE_NAMES` trong `domain_model.py`); trên Class Diagram vẫn là association.
  - Q-84 (câu hỏi 11 của quy tắc vẽ Class): gói trong mỗi phiên bản bảng giá là bản chép riêng kèm cơ cấu suất (khớp BR-16.12). Mô hình: `PriceListPackage` ◆ `MealPackage` (0..1 / 1), `Supplier` ◆ `MealPackage` đổi đầu toàn thể thành 0..1; mỗi gói thuộc đúng một trong hai. ERD: `meal_package` có `supplier_id` và `price_list_package_id` cho phép rỗng.
  - Q-83 (câu hỏi 12): đặt lại sau khi hủy tạo lượt đặt mới; giới hạn một suất mỗi loại bữa mỗi ngày tính trên lượt chưa hủy. `MealRegistration` giữ class riêng. Đề nghị bổ sung vế này vào BR-32.4 khi cập nhật đặc tả (chưa sửa `uc-specs.md`).
  - Phát hiện khi rà: `schema.sql` có khóa ngoại trỏ tới bảng tạo sau (4 chỗ trên bản trước, 8 chỗ sau thay đổi), chạy theo thứ tự trên MySQL sẽ lỗi. `gen_erd.py` sắp `CREATE TABLE` theo thứ tự khóa ngoại; còn 0 chỗ.
  - Kịch bản thêm Q-83, Q-84 và một câu ở GĐ4, GĐ9. Kiểm tra CK-01 đến CK-13 đạt; ERD còn EK-09. Chạy lại hai script cho cùng kết quả.
- Mã: Q-83, Q-84, DS-02, DS-04, BR-16.12, BR-32.4
- File: `design/tools/domain_model.py`, `design/database/tools/gen_erd.py`, `design/database/schema.sql`, `design/database/erd-*`, `design/class/*.png`, `design/vp/class.*`, `analysis/scenario.md`, `analysis/glossary.md`, `design/class/drawing-rules.md`, `design/class/giai-thich-class-diagram.md`, `design/class-diagram.md`, `design/database/erd.md`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Q-xx 83/84 đã chốt; Class và ERD bản nháp chờ nhóm duyệt

## 2026-11-18, Mai Văn Khai và Claude: chốt câu hỏi 5 của quy tắc vẽ Class (quan hệ nhiều–nhiều, Association Class)

- Nội dung: theo cách xác định người dùng chốt (tìm cặp lớp nhiều–nhiều từ nghiệp vụ, association đường liền, multiplicity "nhiều" hai đầu đúng theo nghiệp vụ, lớp trung gian khi quan hệ có dữ liệu riêng), phân tích 9 cặp lớp. Bỏ class `PortionItem` (không có dữ liệu riêng), thay bằng association `PortionDishGroup` với `DishStructureItem` 0..* / 1..* "includes" (BR-28.3, BR-28.7). `DefaultDish` thành Association Class của `ServingMenu` với `DishStructureItem` 0..* / 0..* "sets default for" (BR-27.5). Giữ class riêng cho `Partnership`, `Invitation`, `MenuCell` (cùng cặp có nhiều bản ghi); `MealRegistration`, `PriceListPackage` giữ class riêng, ghi câu hỏi 11, 12 cho nhóm vì đặc tả chưa đủ để kết luận.
  - `gen_vp_class.py`: vẽ Association Class (thẻ `AssociationClass`, From là association, To là class; tìm trong thư viện VP, xác nhận bằng thử nghiệm). Nhãn và tên đặt sau khi vẽ xong mọi đường, tránh cả đường nối; thử thêm vị trí trượt dọc và cách xa đường.
  - `gen_erd.py`: Association Class sinh bảng mang tên class có khóa ngoại tới hai đầu. ERD 40 bảng, `portion_item` thay bằng bảng nối `portion_dish_group_dish_structure_item`.
  - Kiểm tra: CK-13 mới (Association Class gắn vào quan hệ nhiều–nhiều; không còn class nối rỗng, thử trên mô hình cũ bắt được `PortionItem`); CK-10 thêm luật nhãn không đè lên đường nối khác. CK-01 đến CK-13 đạt.
- Mã: DS-02, DS-04, CD-13, CK-10, CK-13, BR-27.5, BR-28.3, BR-28.7
- File: `design/tools/domain_model.py`, `design/class/tools/gen_vp_class.py`, `design/database/tools/gen_erd.py`, `design/tools/check_diagrams.py`, `design/class/drawing-rules.md`, `design/class/giai-thich-class-diagram.md`, `design/class-diagram.md`, `design/database/erd.md`, `analysis/glossary.md`, `design/class/*.png`, `design/database/erd-*`, `design/database/schema.sql`, `design/vp/class.*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Class và ERD bản nháp chờ nhóm duyệt; câu hỏi 11, 12 chờ nhóm trả lời

## 2026-11-17, Mai Văn Khai và Claude: tài liệu giải thích Class Diagram

- Nội dung: file mới `design/class/giai-thich-class-diagram.md` mô tả 41 lớp theo 6 nhóm (ý nghĩa, thuộc tính chính, nguồn), cách xác định lớp, cách chọn loại quan hệ (kế thừa, composition, association; kèm định nghĩa của Visual Paradigm), cách đọc multiplicity từ lời văn quy tắc nghiệp vụ, cách đặt tên quan hệ, và bảng lý do cho đủ 60 quan hệ và 5 quan hệ kế thừa (mỗi dòng ghi nguồn BR, Q, G, NFR, ADR). Đã đối chiếu tự động: đủ lớp, đủ quan hệ, loại và multiplicity khớp `domain_model.py`. `design/class-diagram.md` thêm liên kết.
- Mã: DS-04
- File: `design/class/giai-thich-class-diagram.md` (mới), `design/class-diagram.md`, `docs/progress.md`
- Tiến độ: chờ nhóm đọc và duyệt

## 2026-11-17, Mai Văn Khai và Claude: đặt tên tiếng Anh cho association, đối chiếu Class Diagram với tài liệu VP

- Nội dung: đối chiếu 5 sơ đồ với "UML Class Diagram Tutorial" của Visual Paradigm (kế thừa, class trừu tượng in nghiêng, composition thoi đặc ở phía toàn thể, thuộc tính private, góc nhìn conceptual: đều khớp). Chốt câu hỏi 3 của `design/class/drawing-rules.md`: tên quan hệ tiếng Anh, cụm động từ ("Associations are typically named using a verb or verb phrase"). `RELATION_NAMES` trong `domain_model.py` đặt tên cho 37 association, đọc từ class đầu sang class sau; composition không đặt tên. `gen_vp_class.py` ghi tên vào mô hình và caption trên đường nối, đặt giữa đoạn dài nhất, ngoài khung class (VP dời caption cùng hình nên không bù khoảng dời); khoảng cách ngang giữa class nới từ 110 lên 160 px để tên vừa đoạn ngắn; hai đầu đường trên cùng một class cách nhau ít nhất 3 ô lưới để thoi và tam giác không chồng nhau. CK-12 mới (association có tên, composition không tên); CK-10 kiểm thêm tên nằm ngoài khung. Ghi chú trong quy tắc vẽ phân biệt rõ điều lấy từ tài liệu VP và điều rút ra từ thử nghiệm (chiều From/To của Generalization trong XML, thẻ nhãn multiplicity, khoảng dời khi nhập).
- Mã: DS-04, CD-21, CK-10, CK-12
- File: `design/tools/domain_model.py`, `design/class/tools/gen_vp_class.py`, `design/tools/check_diagrams.py`, `design/class/drawing-rules.md`, `design/class/*.png`, `design/vp/class.*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Class bản nháp chờ nhóm duyệt

## 2026-11-17, Mai Văn Khai và Claude: sửa chiều mũi tên kế thừa trong Class Diagram

- Nội dung: VP vẽ tam giác của Generalization ở đầu From (lớp cha), còn script ghi From là lớp con, nên cả 5 quan hệ kế thừa vẽ ngược (tam giác ở `CompanyUserAccount`, `Company`…) và file `.vpp` lưu sai lớp cha. `gen_vp_class.py` đổi From là lớp cha, To là lớp con ở đường vẽ, phần tử mô hình và danh sách quan hệ của class. CK-11 thêm kiểm tra: From của mỗi Generalization (trên sơ đồ và trong mô hình) phải là lớp cha; chạy trên bản lỗi báo "Chưa đạt", sau khi sửa đạt.
- Mã: DS-04, CK-11
- File: `design/class/tools/gen_vp_class.py`, `design/tools/check_diagrams.py`, `design/class/*.png`, `design/vp/class.*`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Class bản nháp chờ nhóm duyệt

## 2026-11-17, Mai Văn Khai và Claude: Class Diagram sẵn sàng mở rộng cho giai đoạn 2

- Nội dung: rà khả năng mở rộng theo `analysis/scenario-phase2.md`, sửa 3 điểm sẽ phải đổi cấu trúc bảng ở giai đoạn 2:
  - `SupplierAdminAccount` đổi thành `SupplierUserAccount` có `role : SupplierRole` (giai đoạn 1 chỉ `MANAGER`); khóa ngoại chuyển sang `user_account.supplier_id`, nên tài khoản Bếp, Giao hàng (UC-05, Q-33) chỉ cần đổi multiplicity.
  - Quan hệ hồ sơ nhân viên và tài khoản đảo chiều: `Employee` 1 với `CompanyUserAccount` 0..1, khóa ngoại `user_account.employee_id`; hồ sơ không có tài khoản (thực tập sinh chưa có email, đặt hộ) lưu được.
  - Phòng ban thành class `Department` thuộc `Company` (mặc định "Chưa phân loại", BR-01.9, BR-04.10), thay thuộc tính chuỗi `Employee.department`; chuẩn bị gán Trưởng bộ phận (Q-50).
  - `gen_erd.py`: khóa ngoại của lớp con trong bảng chung `user_account` luôn cho phép rỗng. ERD 40 bảng. Kiểm tra CK-01 đến CK-11 đạt; ERD còn EK-09.
- Mã: DS-02, DS-04, ADR-006, Q-33, Q-50, BR-01.9, BR-04.10
- File: `design/tools/domain_model.py`, `design/database/tools/gen_erd.py`, `design/tools/check_diagrams.py`, `design/class/*.png`, `design/database/erd-*`, `design/database/schema.sql`, `design/vp/class.*`, `analysis/glossary.md`, `design/class-diagram.md`, `design/database/erd.md`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Class và ERD bản nháp chờ nhóm duyệt

## 2026-11-17, Mai Văn Khai và Claude: rà và sửa Class Diagram (kế thừa, đặt món, bố cục, glossary)

- Nội dung:
  - Mô hình (`domain_model.py`): `MealRegistration` nối thêm `ServingMenu` và `Portion` (UC-32 bước 5, BR-34.6: đơn đếm số suất theo gói và phần). Kế thừa: `UserAccount` trừu tượng với ba lớp con `CompanyUserAccount` (vai trò `CompanyRole`, gắn đúng một `Employee`), `SupplierAdminAccount` (gắn đúng một `Supplier`), `PlatformAdminAccount`; `Organization` trừu tượng (tên pháp lý, mã số thuế) là lớp cha của `Company` và `Supplier` (ADR-001, ADR-006). Bỏ enum `UserRole`.
  - ERD: kế thừa tài khoản dùng một bảng `user_account` có cột `account_type`; `Organization` không có bảng, cột chép xuống `company` và `supplier`; `meal_registration` có `serving_menu_id`, `portion_id`. Vẫn 39 bảng.
  - Sơ đồ (`gen_vp_class.py`): đường nối vuông góc tìm đường trên lưới, không cắt qua class, tránh trùng đoạn; nhãn multiplicity đặt sát đầu đường, ngoài khung (thẻ `MultiplicityARectangle`, `MultiplicityBRectangle`; script đo và bù khoảng dời VP cộng vào hình khi nhập XML); vẽ Generalization, class trừu tượng in nghiêng. Xếp lại hàng của 5 sơ đồ, sơ đồ tổng hợp giữ thuộc tính.
  - Kiểm tra: CK-10 mới (đường không cắt class, không trùng đoạn, nhãn ngoài khung; chạy trên bản cũ báo lỗi ở cả 5 sơ đồ), CK-11 mới (kế thừa). Glossary thêm 14 class; CK-01 và EK-01 đạt. Chạy lại hai script cho cùng `class.xml` và `schema.sql`.
- Mã: DS-02, DS-04, ADR-001, ADR-006, UC-32, BR-34.6
- File: `design/tools/domain_model.py`, `design/class/tools/gen_vp_class.py`, `design/database/tools/gen_erd.py`, `design/tools/check_diagrams.py`, `design/class/*.png`, `design/database/erd-*`, `design/database/schema.sql`, `design/vp/class.*`, `design/class/drawing-rules.md`, `design/class-diagram.md`, `design/database/erd.md`, `analysis/glossary.md`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Class và ERD bản nháp chờ nhóm duyệt; còn EK-09 (bảng `order`)

## 2026-11-17, Mai Văn Khai và Claude: đưa 26 sơ đồ Activity vào báo cáo mục 3.4

- Nội dung: script mới `analysis/report/tools/insert_activity_diagrams.py` thay nội dung mục 3.4 bằng đoạn dẫn và 26 ảnh Activity, chia theo tác nhân chính đúng thứ tự `GROUPS` của mục 3.2.1 và 3.3.2. Trình bày bằng danh sách hai cấp in đậm ("1. Khách", "1.1. Đăng ký tài khoản doanh nghiệp"), ảnh căn giữa rộng tối đa 16 cm, cao tối đa 20 cm, chú thích "Hình 3.2" đến "Hình 3.27"; tên tác nhân, tên use case và ảnh giữ cùng trang. Hàm dùng chung mở rộng nhỏ: `para()` nhận cấp danh sách, `ensure_numbering()` nhận danh sách nhiều cấp, `image_para()` nhận tham số ảnh; kết quả của hai script cũ không đổi. Chạy lại cả ba script cho cùng `document.xml`, `numbering.xml`, rels; đã xuất PDF bằng LibreOffice để rà bố cục (mục 3.4 từ trang 105 tới 131).
- Mã: WR-51, WR-53, ADR-005
- File: `analysis/report/tools/insert_activity_diagrams.py` (mới), `analysis/report/tools/build_uc_section.py`, `analysis/report/tools/insert_uc_diagram.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/report-outline.md`, `CLAUDE.md`, `docs/progress.md`
- Tiến độ: 3.4 chờ nhóm duyệt trong Word

## 2026-11-17, Mai Văn Khai và Claude: sửa đầu mũi tên bị mất một cánh trong ảnh Activity

- Nội dung: VP cắt nét vẽ của control flow theo ô bao ghi trong XML; script ghi ô bao vừa khít đường kẻ (đường ngang cao 1 px, đường dọc rộng 1 px), nên một cánh của đầu mũi tên bị mất hoặc chỉ còn vệt mờ. `gen_vp_activity.py` nới ô bao mỗi phía 8 px (`ARROW_PAD`); vẽ lại 26 ảnh, kiểm tra tự động vẫn đạt AK-01 đến AK-10. Script Class không đặt ô bao cho đường nối nên không bị lỗi này.
- Mã: AK-06
- File: `design/activity/tools/gen_vp_activity.py`, `design/activity/UC-*.png`, `design/vp/activity.*`, `docs/progress.md`
- Tiến độ: Activity bản nháp chờ duyệt lại

## 2026-11-17, Mai Văn Khai và Claude: sửa thứ tự kiểm tra trong 26 sơ đồ Activity, guard true/false, vòng lặp UC-22

- Nội dung:
  - Lỗi 1: bước hệ thống viết gộp "Kiểm tra X, lưu Y và thông báo …" bị vẽ thành một action đứng trước nút quyết định, nên sơ đồ lưu và báo thành công trước khi xét lỗi (15 action ở UC-01, 02, 11, 16, 18, 19, 22, 26, 28, 29, 38, 41). `gen_trace_from_specs.py` tách thành action "Kiểm tra X." và action phần còn lại (`A<n>_2`), nút quyết định đặt giữa (AD-26 bổ sung, câu hỏi 1 của UC-13 chốt "tách").
  - Lỗi 2: UC-22 ngoại lệ 3.1 nối "Không tạo bảng kê" vào bước tạo bảng kê. Vẽ lại thành vòng lặp: merge node trước nút quyết định, nút "Còn hợp đồng kế tiếp?" với `true` quay về merge node, `false` tới final node (AD-15).
  - Cách ghi guard chốt: nút quyết định ghi điều kiện dạng câu hỏi ở phía trên bên phải, hai nhánh ghi `true` và `false` (AD-03, AK-08), thay "Ngược lại" và mệnh đề phủ định của UC-13. UC-13 sửa tay theo cách mới.
  - `gen_vp_activity.py`: nhãn điều kiện của nút quyết định, Merge Node, đường vòng về merge node; sửa lỗi màu nền đen của nút quyết định có nhãn. `check_diagrams.py`: AK-07 cho merge node, AK-08 true/false, AK-09 cho phép Merge Node, AK-10 mới (action "Kiểm tra …" trước nút quyết định không lưu hay thông báo). Kết quả: 26 sơ đồ đạt AK-01 đến AK-10; chạy lại hai script cho cùng `activity.xml`.
- Mã: AD-03, AD-15, AD-26, AK-07 đến AK-10, UC-13, UC-22
- File: `design/activity/tools/gen_trace_from_specs.py`, `design/activity/tools/gen_vp_activity.py`, `design/tools/check_diagrams.py`, `design/activity/drawing-rules.md`, `design/activity/UC-*.md`, `design/activity/UC-*.png`, `design/vp/activity.*`, `design/review/2026-11-16-giai-thich.md`, `design/review/2026-11-16-kiem-tra-so-do.md`, `docs/progress.md`
- Tiến độ: Activity bản nháp chờ duyệt lại; các lỗi 3 đến 6 của lần rà (nút kết thúc đè đường đi ở UC-16, UC-18; mũi tên chung đường ở UC-32; mã nội bộ trong chữ; câu "lưu bản nháp" bị cắt) chưa sửa
## 2026-11-17, Mai Văn Khai và Claude: viết Chương 1 Tổng quan đề tài; script tìm đề mục bỏ qua mục lục

- Nội dung: tạo `analysis/overview.md` làm nguồn Chương 1 theo bố cục mới 1.1 Giới thiệu đề tài, 1.2 Bối cảnh và lý do chọn đề tài, 1.3 Mục tiêu đề tài, 1.4 Đối tượng sử dụng, 1.5 Phạm vi đề tài (a. chức năng, b. kỹ thuật để "//" chờ chốt công nghệ, c. giới hạn), 1.6 Ý nghĩa và kết quả dự kiến (đổi tên từ "Ý nghĩa thực tiễn"). Viết theo lưu ý của nhóm: đoạn văn có liên kết, vấn đề trước giải pháp, mục tiêu cụ thể, không liệt kê tính năng không triển khai. `build_uc_section.py` sinh toàn bộ vùng giữa CHƯƠNG 1 và CHƯƠNG 2 từ file này. Chú thích NCC và SaaS chuyển lên Chương 1 (bỏ ở lời dẫn 3.2.1 và mục 3.1.1). Hàm `find_heading` dùng chung cho cả hai script: chỉ nhận đoạn có style đề mục, nên khi báo cáo có Mục lục script không dừng và không chèn nhầm (đã thử với mục lục giả lập). Báo cáo Word sinh lại.
- Mã: ADR-001, ADR-004 (chờ chốt), ADR-006, WR-53
- File: `analysis/overview.md` (mới), `analysis/report/tools/build_uc_section.py`, `analysis/report/tools/insert_uc_diagram.py`, `analysis/scenario-narrative.md`, `analysis/uc/writing-rules.md`, `analysis/report-outline.md`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: Q-xx không đổi (81/82 đã chốt)

## 2026-11-17, Mai Văn Khai và Claude: chuyển danh sách use case theo tác nhân vào báo cáo mục 3.2.1

- Nội dung: lời dẫn và danh sách 26 use case theo tác nhân chính chuyển từ mục 3.3.2 sang mục 3.2.1 Yêu cầu chức năng, thay nội dung giữ chỗ cũ của 3.2.1. Đề mục "3.3.2. Danh sách Use Case theo Actor" bỏ; "3.3.3. Đặc tả chi tiết Use Case theo Actor" thành 3.3.2. `build_uc_section.py` thay nội dung dưới ba đề mục 3.1, 3.2.1, 3.3.2 bằng hàm chung `replace_body`, có kiểm tra đoạn tìm được đúng là đề mục (tránh khớp nhầm dòng mục lục); `insert_uc_diagram.py` lấy đề mục 3.3.2 mới làm mốc. Chạy lại hai script cho kết quả giống hệt. Báo cáo Word sinh lại.
- Mã: không đổi nghiệp vụ
- File: `analysis/report/tools/build_uc_section.py`, `analysis/report/tools/insert_uc_diagram.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/report-outline.md`, `analysis/uc/writing-rules.md`, `CLAUDE.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: Q-xx không đổi (81/82 đã chốt)

## 2026-11-17, Mai Văn Khai và Claude: rút gọn báo cáo mục 3.1 Khảo sát nghiệp vụ theo mục tiêu từng bước

- Nội dung: viết lại mục 1 đến 14 của bản văn xuôi (nguồn của báo cáo 3.1). Mỗi mục là một đoạn tóm gọn các bước và quy tắc chính, bám theo kết quả cần đạt của bước đó (bản đầu có câu "Mục tiêu: …" ở mỗi mục, đã bỏ theo yêu cầu); bỏ chi tiết minh họa phụ (địa chỉ cụ thể, ví dụ món từng dòng, ngày thao tác trung gian). Độ dài mục 1 đến 14 giảm từ 3.537 xuống 2.627 từ. Số liệu mẫu và quy tắc nghiệp vụ giữ nguyên; chi tiết đầy đủ vẫn ở `analysis/scenario.md`. Báo cáo Word sinh lại.
- Mã: UC-01 đến UC-38 (các UC giai đoạn 1 nêu trong kịch bản)
- File: `analysis/scenario-narrative.md`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/progress.md`
- Tiến độ: Q-xx không đổi (81/82 đã chốt)

## 2026-11-17, Mai Văn Khai và Claude: đổi bối cảnh doanh nghiệp mẫu sang văn phòng công nghệ dưới 100 nhân sự

- Nội dung: doanh nghiệp A đổi thành Công ty TNHH Công nghệ An Phát (văn phòng tầng 8 tòa nhà Tân Thuận Tower, khoảng 80 nhân viên), phục vụ bữa trưa Thứ Hai đến Thứ Sáu, dự kiến từ 50 đến 70 suất mỗi ngày. Tính lại dữ liệu mẫu: đơn 26/10 gồm 60 suất (2.040.000đ), thực nhận 47 Suất thường và 12 Suất tăng cường (2.007.000đ); bảng kê tháng 10 gồm 5 ngày, 11.034.000đ. Năng lực NCC F từ 50 đến 1.500 suất, bộ lọc tìm kiếm từ 70 suất. Lý do chấm dứt mẫu: chuyển văn phòng ra ngoài khu vực giao. Giai đoạn 2: ví dụ đặt hộ, hủy đột xuất, phát suất, phiếu tổng hợp và bảng kê điều chỉnh viết lại cho văn phòng (thực tập sinh và nhân viên thời vụ chưa có email, tòa nhà mất điện). Quy tắc nghiệp vụ và Q-xx không đổi. Báo cáo Word sinh lại.
- Mã: UC-04, UC-12, UC-18, UC-21, UC-22, UC-38, UC-42
- File: `analysis/scenario.md`, `analysis/scenario-narrative.md`, `analysis/scenario-phase2.md`, `analysis/uc/uc-specs.md`, `design/activity/UC-21-ket-thuc-hop-dong-het-han-cham-dut.md`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/progress.md`
- Tiến độ: Q-xx không đổi (81/82 đã chốt)

## 2026-11-17, Mai Văn Khai và Claude: rà Danh mục chữ viết tắt, viết mục 3.1 Khảo sát nghiệp vụ

- Nội dung:
  - Báo cáo mục 3.1 dựng từ `analysis/scenario-narrative.md` mục 1 đến 14 (14 đề mục 3.1.1 đến 3.1.14, bỏ mã UC); mục 15 giai đoạn 2 không chép vì thuộc chương 5. `build_uc_section.py` thêm `scenario_section()` và `annotate_first()`.
  - `scenario-narrative.md` sửa theo WR-01, WR-02, WR-53: bỏ mũi tên và gạch ngang nối ý; viết đủ ATTP, mã NV, HR, KCN, Admin NCC; chú thích TNHH, SaaS, PDF, VAT ở lần dùng đầu.
  - Danh mục chữ viết tắt: mỗi từ có chú thích ở lần dùng đầu (MB, JPG, PNG, QR, ISO thêm bằng `FIRST_USE`); "vd" đổi thành "ví dụ" (60 chỗ); "SAAS" ở 1.5 sửa thành "SaaS". WWW và TP.HCM chỉ có trên bìa (tên môn, địa điểm).
  - Khôi phục sơ đồ Use Case mục 3.3.1 bị mất ở bản Word chưa commit (chạy lại `insert_uc_diagram.py`).
- Mã: WR-01, WR-02, WR-51, WR-53
- File: `analysis/scenario-narrative.md`, `analysis/report/tools/build_uc_section.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/report-outline.md`, `analysis/uc/writing-rules.md`, `docs/progress.md`
- Tiến độ: 3.1 và Danh mục chữ viết tắt chờ nhóm review

## 2026-11-16, Mai Văn Khai và Claude: sơ đồ tổng hợp Class và ERD

- Nội dung: thêm `class-0-tong-hop` vào `CLASS_DIAGRAMS` của `design/tools/domain_model.py`; chạy lại hai script, có `design/class/class-0-tong-hop.png` (Visual Paradigm, 36 class, 56 quan hệ) và `design/database/erd-0-tong-hop.png`, `.svg` (39 bảng). Hai sơ đồ này gồm toàn bộ phần tử của 4 sơ đồ nhóm; kiểm tra tự động chạy lại, kết quả không đổi. DS-02, DS-04 thêm dòng sơ đồ tổng hợp.
- Mã: DS-02, DS-04
- File: `design/tools/domain_model.py`, `design/class/class-0-tong-hop.png`, `design/database/erd-0-tong-hop.*`, `design/vp/class.*`, `design/class-diagram.md`, `design/database/erd.md`, `docs/progress.md`
- Tiến độ: Class, ERD bản nháp chờ duyệt

## 2026-11-16, Mai Văn Khai và Claude: vẽ 26 Activity, 4 Class Diagram, 4 ERD và tự kiểm tra theo quy tắc Visual Paradigm

- Nội dung:
  - Activity: `design/activity/tools/gen_trace_from_specs.py` sinh bảng truy vết cho 25 UC từ `uc-specs.md` (UC-13 giữ bản soạn tay); `gen_vp_activity.py` mở rộng cho nhiều làn tác nhân (UC-21, UC-22), mũi tên ngang khi hai hình cùng hàng, nhãn guard dài tự xuống dòng; vẽ đủ 26 sơ đồ trong Visual Paradigm.
  - Class: mô hình miền `design/tools/domain_model.py` (36 class, 141 thuộc tính, 56 quan hệ, mỗi dòng có nguồn); `design/class/tools/gen_vp_class.py` vẽ 4 sơ đồ theo nhóm nghiệp vụ trong VP (định dạng XML học từ project mẫu đi kèm VP).
  - ERD: `design/database/tools/gen_erd.py` sinh `schema.sql` (39 bảng) và 4 ERD crow's foot dạng SVG, PNG; không xuất từ VP vì Community Edition không hiện cột khi xuất ảnh và chặn Reverse DDL.
  - Tự kiểm tra `design/tools/check_diagrams.py`: Activity đạt AK-01 đến AK-09 (AK-06 còn dòng chữ Community Edition); Class chưa đạt CK-01 (10 class chưa có trong glossary); ERD chưa đạt EK-01 (cùng lý do) và EK-09 (bảng `order` trùng từ khóa MySQL). Giải thích và việc cần quyết: `design/review/2026-11-16-giai-thich.md`.
  - `design/class-diagram.md` (DS-04) và `design/database/erd.md` (DS-02) trỏ tới ảnh mới.
- Mã: AK-01 đến AK-09, CK-01 đến CK-09, EK-01 đến EK-10, DS-02, DS-04, ADR-005
- File: `design/activity/*.md`, `design/activity/*.png`, `design/activity/tools/`, `design/class/`, `design/database/`, `design/tools/`, `design/vp/activity.*`, `design/vp/class.*`, `design/review/`, `design/class-diagram.md`, `docs/progress.md`, `docs/STATUS.md`
- Tiến độ: sơ đồ Activity, Class, ERD bản nháp chờ duyệt

## 2026-11-15, Mai Văn Khai và Claude: quy tắc vẽ Class, ERD, Sequence và bổ sung Activity theo Visual Paradigm (agent)

- Nội dung: agent `vp-rules-researcher` chạy xong (khoảng 15 phút), chỉ dùng nguồn trên www.visual-paradigm.com và circle.visual-paradigm.com, mỗi quy tắc dẫn về bảng nguồn có URL và ngày đọc 15/11/2026. Mọi lựa chọn của dự án ghi "Đề xuất, chờ duyệt".
  - `design/class/drawing-rules.md` (mới): ký hiệu CD-01 đến CD-15, quy tắc CD-16 đến CD-45, tự kiểm tra CK-01 đến CK-09.
  - `design/database/drawing-rules.md` (mới, ERD): ký hiệu ER-01 đến ER-15, quy tắc ER-16 đến ER-50, tự kiểm tra EK-01 đến EK-10.
  - `design/sequence/drawing-rules.md` (mới): ký hiệu SD-01 đến SD-28, quy tắc SD-29 đến SD-62, tự kiểm tra SK-01 đến SK-09.
  - `design/activity/drawing-rules.md` (bổ sung, không đổi AD-01 đến AD-31, AK-01 đến AK-06): mục 2.1 ký hiệu AD-32 đến AD-45, quy tắc AD-46 đến AD-58, tự kiểm tra AK-07 đến AK-09, mục 8 câu hỏi còn mở.
  - Claude kiểm tra: không có mũi tên hay ký tự `&` trong bốn file; nguồn chỉ thuộc hai tên miền trên; mã AD, AK cũ còn đủ.
  - Câu hỏi còn mở cần nhóm quyết nằm ở mục 8 của từng file (vd góc nhìn conceptual của Class, kiểu tên bảng và cột tenant của ERD, alt hay tách sơ đồ cho ngoại lệ của Sequence, ngoặc vuông của guard và Flow Final Node của Activity). Agent ghi nhận `design/sequence/_template.md` và `design/class-diagram.md` còn trái WR-01, WR-02, WR-04, chưa sửa.
- Mã: ADR-002, ADR-005, CD, CK, ER, EK, SD, SK, AD-32 đến AD-58, AK-07 đến AK-09
- File: `design/class/drawing-rules.md`, `design/database/drawing-rules.md`, `design/sequence/drawing-rules.md`, `design/activity/drawing-rules.md`, `docs/progress.md`, `docs/STATUS.md`
- Tiến độ: quy tắc vẽ bốn loại sơ đồ chờ duyệt

## 2026-11-15, Mai Văn Khai và Claude: agent tìm quy tắc vẽ của Visual Paradigm

- Nội dung:
  - Tạo subagent dùng chung cho nhóm `.claude/agents/vp-rules-researcher.md`: tìm tài liệu chính thức của Visual Paradigm cho một loại sơ đồ và viết file quy tắc vẽ theo khung `design/activity/drawing-rules.md` (nguồn ghi đường dẫn và ngày đọc, lựa chọn của dự án ghi "đề xuất, chờ duyệt", không sửa file khác). Gọi bằng câu "dùng agent vp-rules-researcher cho <loại sơ đồ>".
  - Tạo `.claude/settings.json`: cho phép WebSearch và đọc trang visual-paradigm.com không cần hỏi, để agent chạy tự động.
  - Khởi động agent chạy nền cho Class, ERD, Sequence (file mới `design/class/drawing-rules.md`, `design/database/drawing-rules.md`, `design/sequence/drawing-rules.md`) và bổ sung Activity; kết quả ghi ở mục kế tiếp khi agent xong.
- Mã: ADR-002, ADR-005
- File: `.claude/agents/vp-rules-researcher.md`, `.claude/settings.json`, `docs/progress.md`
- Tiến độ: đang chờ agent hoàn thành

## 2026-11-15, Mai Văn Khai và Claude: vẽ Activity UC-13 trong Visual Paradigm bằng script

- Nội dung:
  - Khảo sát Visual Paradigm 18.1 vừa cài: có dòng lệnh `ImportXML`, `ExportXML`, `ExportDiagramImage`; script `.sh` đi kèm dùng tuỳ chọn JVM cũ nên viết `design/activity/tools/vp.sh` gọi trực tiếp lớp Java. Học định dạng XML (kiểu simple) từ một project VP có sẵn của Mai Văn Khai (xuất ra thư mục tạm, không đưa vào repo).
  - `design/activity/tools/gen_vp_activity.py`: đọc bảng truy vết của `design/activity/UC-xx-*.md`, đặt toạ độ theo AD-30 (hai làn, thông báo lỗi ở cột trái của làn HỆ THỐNG cùng hàng với nút quyết định, nhánh lỗi quay về action nhập), ghi `design/vp/activity.xml`, nhập vào `design/vp/activity.vpp` và xuất `design/activity/UC-13-gui-loi-moi-hop-tac.png`. Chạy lại cho cùng XML.
  - Ảnh UC-13: 15 phần tử, 15 control flow, khớp bảng truy vết; rà AK-01 đến AK-06 (ghi ở mục 6 của file UC-13). AK-06 đạt một phần vì bản VP Community Edition tự thêm dòng "Powered By Visual Paradigm Community Edition"; thêm câu hỏi 4 cho người dùng.
  - `drawing-rules.md` mục 6 (AD-29, cách chạy, ghi chú kỹ thuật), mục 7 (UC-13 đã vẽ, chờ duyệt); `CLAUDE.md` và ADR-005 ghi lệnh vẽ.
- Mã: ADR-005, AD-29, AD-30, AK-01 đến AK-06, UC-13
- File: `design/activity/tools/gen_vp_activity.py`, `design/activity/tools/vp.sh`, `design/vp/activity.xml`, `design/vp/activity.vpp`, `design/activity/UC-13-gui-loi-moi-hop-tac.png`, `design/activity/UC-13-gui-loi-moi-hop-tac.md`, `design/activity/drawing-rules.md`, `CLAUDE.md`, `docs/decisions/005-plantuml-use-case-activity.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: Activity thí điểm UC-13 chờ duyệt

## 2026-11-15, Mai Văn Khai và Claude: quy tắc vẽ Activity theo Visual Paradigm, bảng truy vết thí điểm UC-13

- Nội dung:
  - Activity diagram chuyển sang vẽ trong Visual Paradigm, Claude vẫn là người vẽ (sinh file XML nhập vào VP rồi xuất ảnh). ADR-005 thêm mục cập nhật; `CLAUDE.md` mục Diagram và cây thư mục: bắt buộc đọc `design/activity/drawing-rules.md` và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png` trước khi vẽ.
  - `design/activity/drawing-rules.md` (nội dung gốc của Mai Văn Khai): trình bày lại thành bảng, đánh mã AD-01 đến AD-31 và AK-01 đến AK-06; thêm mục ký hiệu theo trang "What is Activity Diagram?" của Visual Paradigm (12 phần tử, cách dùng trong dự án là đề xuất chờ duyệt); chốt luồng thay thế không vẽ, ghi "Không vẽ" trong bảng truy vết; bảng truy vết bắt buộc; quy tắc bố cục; mục mẫu chuẩn.
  - `design/activity/_template.md` viết lại theo khung mới (làn, phần tử, control flow, luồng thay thế không vẽ, câu hỏi còn mở, kết quả rà ảnh), bỏ khung PlantUML.
  - `design/activity/UC-13-gui-loi-moi-hop-tac.md`: bảng truy vết 15 phần tử và 15 control flow, mỗi dòng có nguồn trong đặc tả; luồng 1a ghi "Không vẽ"; câu thông báo khớp nguyên văn `uc-specs.md`; 3 câu hỏi mở (tách bước 2, final node ở làn HỆ THỐNG, số final node). Chưa vẽ: chờ cài VP và một file XML mẫu do VP xuất.
- Mã: ADR-005, ADR-002, AD-01 đến AD-31, AK-01 đến AK-06, UC-13
- File: `CLAUDE.md`, `docs/decisions/005-plantuml-use-case-activity.md`, `design/activity/drawing-rules.md`, `design/activity/_template.md`, `design/activity/UC-13-gui-loi-moi-hop-tac.md`, `analysis/references/Activity Diagram - Them Sach.png`, `analysis/report-outline.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: thí điểm Activity UC-13 ở bước soạn bảng truy vết

## 2026-11-15, Mai Văn Khai và Claude: cập nhật ảnh sơ đồ Use Case VP sau khi sửa chính tả

- Nội dung: Mai Văn Khai xuất lại sơ đồ Visual Paradigm với hai tên sửa chính tả: "Quản lý món & định lượng" thành "Quản lý món và định lượng", "Thiết thực đơn phục vụ" thành "Thiết lập thực đơn phục vụ" (bố cục và các phần khác không đổi). Ảnh mới chép từ `analysis/references/Use Case Diagram - Nền tảng đặt suất ăn DN.png` vào `analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, chèn lại vào báo cáo mục 3.3.1 bằng `insert_uc_diagram.py` (chạy hai lần cho cùng kết quả). `use-case-diagram.md` mục 6 bỏ hai tên đã sửa khỏi danh sách chênh lệch.
- Mã: ADR-005, WR-04
- File: `analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/use-case-diagram.md`, `docs/progress.md`
- Tiến độ: báo cáo mục 3.3.1 chờ review

## 2026-11-15, Mai Văn Khai và Claude: báo cáo mục 3.3.1 dùng sơ đồ Use Case vẽ bằng Visual Paradigm

- Nội dung:
  - Báo cáo mục 3.3.1 dùng sơ đồ Use Case do Mai Văn Khai vẽ bằng Visual Paradigm, thay bản "bao-cao" sinh bằng script ở mục ngay dưới (bản đó chưa commit, đã bỏ: trả `gen_uc_overview.py` về bản đã commit, xóa `UC-00-tong-quat-bao-cao.svg/.png`). Ảnh chuyển từ `analysis/references/` sang `analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, giữ nguyên ảnh gốc (kể cả dấu Visual Paradigm) theo quyết định của người dùng.
  - Sơ đồ có thêm một số chức năng giai đoạn sau, vẽ có chủ ý để trình bày với giảng viên (giảng viên đã đồng ý chuyển sang giai đoạn sau). Báo cáo thêm câu dẫn trước hình: sơ đồ gồm cả chức năng dự kiến cho giai đoạn sau, phạm vi đặc tả chi tiết là 26 use case ở mục 3.3.2 và 3.3.3. Chênh lệch giữa sơ đồ và đặc tả ghi ở `analysis/use-case-diagram.md` mục 6 để nhóm theo dõi.
  - `insert_uc_diagram.py`: đọc ảnh VP, lấy kích thước từ file PNG, hình cao 11 cm, thêm đoạn dẫn; chạy hai lần cho cùng kết quả. Báo cáo 99 trang, trang 5 là trang ngang chứa đề mục, đoạn dẫn, hình và chú thích; `validate.py` đạt; không có mã UC, BR, Q.
  - ADR-005 cập nhật: sơ đồ Use Case chuyển sang Visual Paradigm (thành viên vẽ); `gen_uc_overview.py` và `UC-00-tong-quat.*` giữ làm bản tham khảo, ngừng cập nhật; Activity vẫn PlantUML. `CLAUDE.md` mục Diagram sửa theo.
- Mã: ADR-005, ADR-002, ADR-006, WR-51, WR-52
- File: `analysis/use-case-diagrams/UC-00-tong-quat-vp.png` (mới), `analysis/report/tools/insert_uc_diagram.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/use-case-diagram.md`, `analysis/report-outline.md`, `docs/decisions/005-plantuml-use-case-activity.md`, `CLAUDE.md`, `docs/STATUS.md`
- Tiến độ: báo cáo mục 3.3.1, 3.3.2, 3.3.3 chờ review

## 2026-11-15, Mai Văn Khai và Claude: sơ đồ Use Case tổng quát không mã cho báo cáo mục 3.3.1

- Nội dung:
  - `gen_uc_overview.py` mỗi lần chạy sinh hai bản: bản làm việc `UC-00-tong-quat` (giữ nguyên, md5 không đổi) và bản báo cáo `UC-00-tong-quat-bao-cao` (ovan chỉ ghi tên use case theo WR-51, actor NCC ghi "Nhà cung cấp" theo WR-53, PNG tỉ lệ 3 lần để in). Bố cục, quan hệ và kiểm tra số lượng như cũ; đã xem lại ảnh và rà theo `Common-mistakes-draw-UseCase-diagrams.md`.
  - Script mới `analysis/report/tools/insert_uc_diagram.py`: thay dòng giữ chỗ ở mục 3.3.1 bằng hình (cao 12 cm, căn giữa) và chú thích "Hình 3.1. Sơ đồ Use Case tổng quát"; đặt đề mục 3.3, 3.3.1 và hình trên một trang A4 ngang riêng bằng hai ngắt section, các trang khác vẫn dọc, số trang liên tục. Chạy lại cho cùng kết quả; chạy chung với `build_uc_section.py` không ảnh hưởng nhau.
  - Báo cáo PDF 99 trang; trang 5 là trang ngang chứa hình. Chữ trong hình khi in chỉ khoảng 3 pt (26 use case trên một trang), đọc được khi phóng to bản điện tử. `validate.py` chỉ còn các lỗi sẵn có ở `styles.xml`, `settings.xml`.
- Mã: WR-51, WR-53, ADR-005
- File: `analysis/use-case-diagrams/gen_uc_overview.py`, `analysis/use-case-diagrams/UC-00-tong-quat-bao-cao.svg`, `analysis/use-case-diagrams/UC-00-tong-quat-bao-cao.png`, `analysis/report/tools/insert_uc_diagram.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/use-case-diagram.md`, `analysis/report-outline.md`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: báo cáo mục 3.3.1, 3.3.2, 3.3.3 chờ review

## 2026-11-15, Mai Văn Khai và Claude: quyết 57 mục còn chờ của bản rà soát điểm mù (Q-76 đến Q-82, NFR-14)

- Nội dung:
  - Rà 57 mục còn trống cột Quyết định của `analysis/review/2026-11-12-blind-spot-review.md` theo yêu cầu "mục cần cho giai đoạn 1 thì quyết, không thì chuyển giai đoạn 2". Kết quả: 5 mục đã được giải quyết bởi đặc tả đã duyệt 14/11 (R-15, R-16, R-73, R-78, R-83); 14 mục hoặc phần mục chuyển giai đoạn 2; còn lại quyết ở giai đoạn 1. Bản rà soát không còn mục chờ (134/134).
  - Người dùng chọn: R-36 mỗi cặp tối đa một phiên bản bảng giá đang chờ (`PENDING` hoặc `CONFIRMED` chưa hiệu lực); R-45 phạm vi hợp đồng theo từng loại bữa; R-79 Admin doanh nghiệp xác nhận nhận hàng được khi đơn còn `DELIVERING`; R-30 thêm ô tìm theo tên NCC. Các mục khác theo đề xuất của bản rà soát, chỉnh theo đặc tả hiện tại.
  - `scenario.md`: thêm Q-76 (hồ sơ, tìm kiếm, lời mời), Q-77 (phiên bản bảng giá), Q-78 (hợp đồng: thu hồi, hủy, phạm vi theo loại bữa, Phần A, số hợp đồng, Phần B), Q-79 (kích hoạt lại tài khoản nhân viên), Q-80 (khung và thực đơn tuần), Q-81 (đơn hàng và giao nhận: bản sao tên, mã đơn, số giao, xác nhận khi `DELIVERING`, nhắc đơn treo), Q-82 (hủy lần thu `VOIDED`, quá hạn và nhắc); sửa các đoạn GĐ1 đến GĐ12 liên quan, bảng trạng thái hợp đồng, đơn hàng, thêm bảng trạng thái lần thu.
  - `nfr.md`: NFR-06 thêm thứ tự tác vụ 00:00 và tác vụ mở ca (cờ `OPENED`); NFR-07 thêm khoảng nửa mở của ca, khóa ngày và ca giữa đặt món và chốt đơn, ràng buộc duy nhất; thêm NFR-14 (chuyển trạng thái đồng thời, khóa bản ghi doanh nghiệp khi đổi quyền Admin).
  - `uc-specs.md`: cập nhật BR, luồng và bảng trạng thái của UC-04, 11, 12, 13, 16, 17, 18, 19, 22, 25, 26, 27, 28, 29, 32, 34, 37, 38; G-11, G-12 ghi sửa bởi Q-77, Q-78. Luồng mới: kích hoạt lại tài khoản (UC-04), tìm theo tên (UC-12), xóa và ngừng dùng gói mẫu (UC-28, trạng thái gói mẫu), thu hồi và hủy hợp đồng (UC-18), xóa ca (UC-26), xem trước khi cập nhật cấu hình (UC-29), xác nhận khi `DELIVERING` (UC-38), hủy lần thu (UC-22, trạng thái lần thu).
  - `scenario-phase2.md`: mục cuối "Các mục rà soát điểm mù chuyển giai đoạn 2" (R-14, 17, 32, 51, 52, 53, 56, 57, 59, 60, 75, 77, 94, 95). `conclusion.md`: Hướng phát triển và một hạn chế (G-13). `glossary.md`: hợp đồng, ca ăn, đơn hàng, thanh toán.
  - Báo cáo: chạy lại `build_uc_section.py` (thêm ISO vào danh mục chữ viết tắt; sửa lỗi dòng tiêu đề "Use case: <tên>" của bảng đặc tả bị trống từ khi file lưu bằng WPS). PDF 98 trang, đủ 26 dòng tiêu đề, không còn mã nội bộ; chạy lại cho cùng kết quả. `validate.py` báo lỗi ở `styles.xml`, `settings.xml` có sẵn từ bản trước (không do script), `document.xml` và `numbering.xml` không lỗi.
- Mã: Q-76, Q-77, Q-78, Q-79, Q-80, Q-81, Q-82, NFR-06, NFR-07, NFR-14, G-11, G-12; R-13 đến R-95 (57 mục)
- File: `analysis/review/2026-11-12-blind-spot-review.md`, `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/nfr.md`, `analysis/uc/uc-specs.md`, `analysis/conclusion.md`, `analysis/glossary.md`, `analysis/report/tools/build_uc_section.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `docs/STATUS.md`, `docs/progress.md`
- Tiến độ: đã chốt 81/82 câu Q (Q-57 chuyển giai đoạn 2); bản rà soát điểm mù quyết đủ 134/134

## 2026-11-14, Mai Văn Khai và Claude: quy tắc viết tắt WR-53, Danh mục chữ viết tắt, mục 3.3.2 dạng danh sách

- Nội dung:
  - `writing-rules.md` thêm WR-53: hạn chế viết tắt trong báo cáo nộp, chỉ viết tắt từ dùng nhiều; chú thích ở lần dùng đầu ("nhà cung cấp suất ăn công nghiệp (NCC)") và có trong bảng Danh mục chữ viết tắt; đề mục, nhãn tác nhân, nhãn mục, tên use case không viết tắt. `CLAUDE.md` cập nhật dòng quy tắc viết chung.
  - Đổi tên ba UC ở mọi tài liệu làm việc và sơ đồ: UC-06 "Xác minh tài khoản nhà cung cấp", UC-11 "Quản lý hồ sơ công khai nhà cung cấp", UC-12 "Tìm kiếm và xem hồ sơ nhà cung cấp" (`uc-specs.md`, `use-cases.md`, `use-case-diagram.md`, ADR-006, `CLAUDE.md`); sinh lại `UC-00-tong-quat` và xem lại ảnh.
  - Báo cáo: mục 3.3.2 là lời dẫn (chú thích NCC) và danh sách "Tác nhân:" kèm use case gạch đầu dòng, bỏ bảng; nhãn tác nhân "Nhà cung cấp", nhãn mục và tiêu đề cột viết đủ; "mã NV" viết "mã nhân viên", "ATTP" viết "an toàn thực phẩm". Thêm trang "DANH MỤC CHỮ VIẾT TẮT" trước chương 1 (12 từ có trong file: ERD, JPG, MB, NCC, PDF, PNG, QR, SaaS, TNHH, TP.HCM, VAT, WWW); đề mục chương 1 thêm ngắt trang trước.
  - Script `build_uc_section.py` làm các việc trên khi xuất, chạy lại cho cùng kết quả. File đạt `validate.py`; PDF 89 trang, đã xem lại trang 2, 4, 5.
- Mã: WR-53, UC-06, UC-11, UC-12
- File: `analysis/uc/writing-rules.md`, `CLAUDE.md`, `analysis/uc/uc-specs.md`, `analysis/use-cases.md`, `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/UC-00-tong-quat.svg`, `analysis/use-case-diagrams/UC-00-tong-quat.png`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `analysis/report/tools/build_uc_section.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/report-outline.md`, `docs/STATUS.md`
- Tiến độ: báo cáo 3.3.2, 3.3.3 và Danh mục chữ viết tắt chờ review. Bản Word `KichBanNghiepVu - Nhom 14.docx` còn tên UC cũ

## 2026-11-14, Mai Văn Khai và Claude: bỏ mã UC-xx khỏi báo cáo; tách mục 3.3.2 và 3.3.3

- Nội dung:
  - WR-51 mở rộng: báo cáo nộp không chứa mã `UC-xx`; use case gọi bằng tên, dẫn chiếu trong câu viết thành use case “<tên>”, dẫn chiếu trong ngoặc thì bỏ. `CLAUDE.md` cập nhật dòng quy tắc viết chung và mục Tiêu đề của khung đặc tả.
  - Báo cáo `DacTaHeThong - Nhom 14.docx`: mục 3.3.2 gồm lời dẫn và bảng 26 use case (STT, Use case, Tác nhân tham gia) nhóm theo 7 tác nhân chính; thêm đề mục 3.3.3 "Đặc tả chi tiết Use Case theo Actor" chứa đặc tả từng use case, cùng thứ tự và số thứ tự với bảng. Không còn mã UC-xx, BR, Q, G, NFR, ADR trong báo cáo.
  - File Word đã được lưu lại bằng WPS Office nên mã style và mã danh sách đánh số đổi; script `build_uc_section.py` nay tra style theo tên và tự thêm ba kiểu danh sách riêng (`ucspec-actor`, `ucspec-item`, `ucspec-bullet`), chạy lại cho cùng kết quả. File đạt `validate.py`; PDF 89 trang, đã xem lại trang 3 và 5.
- Mã: WR-51
- File: `analysis/uc/writing-rules.md`, `CLAUDE.md`, `analysis/report-outline.md`, `analysis/report/tools/build_uc_section.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`
- Tiến độ: báo cáo 3.3.2 và 3.3.3 chờ review

## 2026-11-14, Mai Văn Khai và Claude: quy tắc báo cáo nộp WR-51, WR-52; bỏ mã nội bộ khỏi mục 3.3.2

- Nội dung:
  - `writing-rules.md` thêm mục 4 "Quy tắc riêng cho báo cáo nộp": WR-51 (không đưa mã nội bộ như BR-xx.n, Q-xx vào báo cáo; giữ UC-xx) và WR-52 (đi thẳng vào nội dung, ngôn ngữ đặc tả chuyên nghiệp). `CLAUDE.md` trỏ tới mục 4 và ghi chú ở khung Quy tắc nghiệp vụ.
  - Script `build_uc_section.py` bỏ mã BR, Q, G, S, ADR, NFR, FR khỏi nội dung, bỏ tiền tố mã của quy tắc nghiệp vụ, đường dẫn file, ghi chú lịch sử và quy tắc "Không còn áp dụng" (BR-04.6); viết lại hai câu dẫn chiếu bằng mã (BR-22.10, BR-29.9) và bỏ cụm "như kịch bản GĐ2". Câu mở đầu mục 3.3.2 thay bằng "Hệ thống gồm 26 use case, phân nhóm theo tác nhân chính." `uc-specs.md` giữ nguyên mã.
  - Xuất lại mục 3.3.2: đạt `validate.py`, PDF 87 trang, đã xem lại trang 4.
- Mã: WR-51, WR-52
- File: `analysis/uc/writing-rules.md`, `CLAUDE.md`, `analysis/report/tools/build_uc_section.py`, `analysis/report/DacTaHeThong - Nhom 14.docx`
- Tiến độ: báo cáo 3.3.2 chờ review

## 2026-11-14, Mai Văn Khai và Claude: chép đặc tả 26 UC vào báo cáo mục 3.3.2

- Nội dung:
  - Thay phần mẫu (ví dụ đặt phòng) ở mục 3.3.2 của `DacTaHeThong - Nhom 14.docx` bằng đặc tả 26 UC từ `uc-specs.md`, nhóm theo 7 tác nhân (a, b, c…) và đánh số UC từ 1 đến 26 theo đúng cấu trúc danh sách của file chuẩn. Mỗi UC gồm Quy trình, Quy tắc nghiệp vụ, bảng đặc tả (dòng tiêu đề nhóm luồng tô xám B7B7B7) và Các trạng thái.
  - Use case nhiều tác nhân xếp một lần dưới tác nhân chính: UC-12 dưới Khách, UC-21 dưới Admin doanh nghiệp, UC-22 dưới NCC; UC-03, UC-41 dưới Người dùng.
  - Không chép dòng Module/Liên quan và mã giả định G-xx; giữ mã BR, Q-xx, UC-xx, NFR-xx.
  - Script xuất lại: `analysis/report/tools/build_uc_section.py` (chạy lại nhiều lần cho cùng kết quả). File đạt kiểm tra `validate.py` của skill docx; bản PDF qua LibreOffice dài 89 trang, đã xem lại các trang 4, 13, 14, 80.
- Mã: UC-01 đến UC-42 (26 UC giai đoạn 1), ADR-006
- File: `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/report/tools/build_uc_section.py` (mới), `analysis/report-outline.md`, `docs/STATUS.md`
- Tiến độ: báo cáo 3.3.2 chờ review

## 2026-11-14, Mai Văn Khai và Claude: quy tắc viết WR-01 đến WR-50, rà đặc tả UC theo quy tắc

- Nội dung:
  - Ghi bộ quy tắc viết do Mai Văn Khai đưa ra vào `analysis/uc/writing-rules.md`: mục 2 gồm WR-01 đến WR-50 theo 5 nhóm (định dạng, chất lượng nội dung, văn phong, cấu trúc, dữ liệu và bảng biểu), mục 3 gồm KT-01 đến KT-07 (tự kiểm tra trước khi xuất). Mục 2 và mục 3 áp dụng cho mọi tài liệu, tài liệu cũ sửa dần khi chỉnh tới; khi mâu thuẫn với Khung đặc tả Use Case thì theo khung. `CLAUDE.md` mục Văn phong thêm một dòng trỏ tới bộ quy tắc.
  - Quyết định áp dụng: mũi tên và gạch ngang nối ý hay chỉ khoảng viết bằng chữ ("Q-01 đến Q-56", "từ bước 7 đến bước 9", "hợp đồng giữa doanh nghiệp và NCC"); giữ gạch nối trong mã truy vết; bỏ in đậm mã BR và chữ nhấn mạnh trong câu; ký tự `&` viết "và", kể cả trong tên UC.
  - Rà `analysis/uc/uc-specs.md`: thay 12 mũi tên, 26 gạch ngang, 34 ký tự `&`; bỏ in đậm 224 mã BR và 18 cụm nhấn mạnh; dòng Module đầu mỗi UC dùng dấu chấm phẩy thay dấu chấm giữa; giải thích viết tắt ATTP; ba thông báo màn hình đổi dạng "<tên> (<mã>)" thay cho "<mã> – <tên>" (UC-04, UC-25, UC-28). Không đổi nghiệp vụ. `_template.md` sửa tương tự và bỏ dòng kẻ ngang.
  - Đổi `&` thành "và" trong tên UC (kể cả UC giai đoạn 2: UC-07, UC-20, UC-35, UC-40) ở `use-cases.md`, `use-case-diagram.md`, `scenario.md`, `scenario-phase2.md`, `actors.md`, `conclusion.md`, ADR-006, `CLAUDE.md`; sinh lại sơ đồ `UC-00-tong-quat` và xem lại ảnh. Hai bản rà soát trong `analysis/review/` giữ tên cũ vì là bản ghi tại thời điểm rà. Bản Word `KichBanNghiepVu - Nhom 14.docx` còn tên cũ, cập nhật khi xuất lại.
- Mã: WR-01 đến WR-50, KT-01 đến KT-07, ADR-006
- File: `analysis/uc/writing-rules.md`, `analysis/uc/uc-specs.md`, `analysis/uc/_template.md`, `CLAUDE.md`, `analysis/use-cases.md`, `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/UC-00-tong-quat.svg`, `analysis/use-case-diagrams/UC-00-tong-quat.png`, `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/actors.md`, `analysis/conclusion.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `docs/STATUS.md`
- Tiến độ: Q đã chốt 74/75; đặc tả 26/26 đã duyệt và đã rà theo quy tắc viết; báo cáo 3.3.2 chưa làm

## 2026-11-14 — Mai Văn Khai + Claude — Đặc tả gộp một file; tách quy tắc viết ra file riêng

- **Nội dung**:
  - Đổi hướng: không tách 26 file `UC-xx-*.md`; giữ **một file đặc tả gộp** `analysis/uc/uc-specs.md` (đổi tên từ `_draft-uc-must.md` bằng `git mv`), làm nguồn của báo cáo mục 3.3.2.
  - Tạo `analysis/uc/writing-rules.md`: mục 1 chuyển nguyên văn "Quy tắc viết" từ `CLAUDE.md`; mục 2 "Quy tắc bổ sung" (`WR-xx`) để trống, chờ nhóm đưa ra. `CLAUDE.md` chỉ còn một dòng trỏ tới file này.
  - Sửa quy ước "mỗi UC một file" ở `CLAUDE.md` (cây thư mục, khung đặc tả, lệnh `/elicit`), `_template.md` (hướng dẫn chép vào file gộp; câu tiền điều kiện hợp đồng theo Q-09, Q-67 thay cho "đang Hiệu lực"), skill `elicit`, `report-outline.md` (3.2.1, 3.3.2). ADR-006 và hai bản rà soát ghi "nay là `uc-specs.md`".
- **Mã**: ADR-006 · Q-09, Q-67 · S-09, S-10
- **File**: `analysis/uc/uc-specs.md` (đổi tên), `analysis/uc/writing-rules.md` (mới), `CLAUDE.md`, `analysis/uc/_template.md`, `.claude/skills/elicit/SKILL.md`, `analysis/report-outline.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `analysis/review/2026-11-12-uc-spec-review.md`, `analysis/review/2026-11-12-blind-spot-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **74/75** · Đặc tả: 26/26 đã duyệt, gộp một file, chờ quy tắc viết `WR-xx` · Báo cáo 3.3.2: chưa làm

## 2026-11-14 — Mai Văn Khai + Claude — Duyệt bản nháp đặc tả 26 UC

- **Nội dung**:
  - Duyệt mọi giả định còn chờ: G-01 → G-03, G-06, G-07, G-09, G-11 → G-17, G-25, G-26, G-28; thêm và chốt G-18, G-21 → G-24 (đề xuất của S-03); G-19, G-20 ghi không còn áp dụng. Mục 2 của bản nháp có cột Trạng thái; bỏ chữ "giả định" trước mã G trong quy tắc.
  - Áp dụng S-02 → S-19 của bản rà soát đặc tả (đã quyết 20/20):
    - S-02: gói suất mẫu (UC-28) chỉ còn mã, tên, cơ cấu; giá mẫu nằm ở **bảng giá mẫu** của UC-16 (luồng 1a, BR-16.10, ngoại lệ 4.1 khi bảng giá mẫu trống). Hồ sơ công khai và trang tìm kiếm lấy giá tham khảo từ bảng giá mẫu (BR-11.3, BR-12.3, BR-12.6). Thêm thuật ngữ `TemplatePriceList` vào `glossary.md`.
    - S-04: bỏ Bộ hẹn giờ khỏi dòng Actor của UC-17, UC-19, UC-29; việc tự động chuyển thành quy tắc và hậu điều kiện.
    - S-05: tên UC theo sơ đồ tổng quát, kể cả UC-21 "Kết thúc hợp đồng (hết hạn / chấm dứt)"; đồng bộ cột tên trong `use-cases.md`.
    - S-06, S-13: đánh số luồng theo chỗ rẽ nhánh (UC-03, 04, 12, 13, 16, 29, 32, 37); 168 dòng luồng thay thế, ngoại lệ đều có câu kết.
    - S-07: "Gửi xác minh lại" chuyển từ UC-02 sang UC-11 (luồng 1a, BR-11.10); dòng Q-65 trong `scenario.md` ghi thêm UC-11.
    - S-08: UC-22 luồng chính gồm tạo bảng kê và NCC ghi nhận đã thu; báo đã thanh toán (4a), sổ đối soát (4b), quét quá hạn (1d) thành luồng thay thế.
    - S-12: bỏ điều kiện trùng giữa tiền điều kiện và ngoại lệ (UC-06, 16, 18, 26, 27, 29, 32, 38); thống nhất câu "Người dùng đã đăng nhập (UC-03) với vai trò …"; UC-37, UC-38 thêm tiền điều kiện ngày phục vụ trong thời hạn hợp đồng theo `CLAUDE.md`.
    - S-14: danh sách phiếu giao nhận gồm `CLOSED`, `DELIVERING`, `DELIVERED` chưa hoàn thành (BR-37.8). S-15: UC-03 thêm Đăng xuất (5a) và hết phiên (5b), BR-03.10.
    - S-16: câu thông báo dùng chỗ giữ chỗ `<…>`. S-17, S-18: rút gọn bước, danh sách trường chuyển vào BR-01.10, BR-02.10, BR-11.9, BR-18.11, BR-29.12. S-19: cột Actor dùng "Admin doanh nghiệp".
  - S-09 (bảng thông báo) và S-10 (FR, Dữ liệu) làm khi tách file UC.
- **Mã**: UC-01 → UC-42 (26 UC giai đoạn 1) · G-01 → G-28 · S-02 → S-19 · Q-24, Q-64, Q-65
- **File**: `analysis/uc/_draft-uc-must.md`, `analysis/review/2026-11-12-uc-spec-review.md`, `analysis/use-cases.md`, `analysis/glossary.md`, `analysis/scenario.md` (dòng Q-65), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **74/75** · Đặc tả: **26/26 đã duyệt**, chờ tách file UC · Bản rà soát đặc tả: 20/20 đã quyết · Bản rà soát điểm mù: 57/134 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — Handoff phiên 11/11 → 13/11

- **Nội dung**: tạo handoff tổng hợp ADR-006, Q-58 → Q-75, bản nháp đặc tả 26 UC, sơ đồ Use Case 26 UC và bản Word kịch bản xuất lại; `STATUS.md` trỏ tới handoff mới. Chưa commit.
- **Mã**: ADR-006 · Q-58 → Q-75 · UC-21, UC-41, UC-42
- **File**: `docs/handoff/2026-11-13-mai-van-khai-adr006-dac-ta-26-uc.md` (mới), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **74/75** · Phạm vi giai đoạn 1: 26 UC · Đặc tả: 26/26 bản nháp chờ review · Bản rà soát điểm mù: 57/134 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — Q-75; xuất lại kịch bản Word (B4); cập nhật STATUS (B5)

- **Nội dung**:
  - Người dùng chấp nhận giả định G-27, ghi thành **Q-75**: doanh nghiệp `DISABLED` không tính vào ràng buộc duy nhất của mã số thuế, để bên đúng đăng ký lại; mở khóa bị chặn nếu mã số thuế đã thuộc doanh nghiệp khác đang hoạt động; email của tài khoản thuộc doanh nghiệp bị khóa vẫn bị giữ. Sửa `scenario.md` (GĐ1 mã số thuế và khóa doanh nghiệp, mục 5 dòng Q-60 và Q-75) và bản nháp (G-27, BR-01.1, BR-42.7).
  - Xuất lại `analysis/report/KichBanNghiepVu - Nhom 14.docx` từ `scenario.md`:
    - Gói Word (styles, footer số trang, lề A4) lấy từ file chuẩn `DacTaHeThong - Nhom 14.docx`; trang bìa giữ của bản cũ, cập nhật dòng phạm vi và ngày 13/11/2026; không có header; bìa không đánh số trang.
    - Mục lục có liên kết tới 22 mục cấp 1 và cấp 2; đề mục cấp 3 sinh từ các đoạn mở đầu in đậm (32 mục).
    - Times New Roman 13; đoạn văn First line 1.2 cm, before 6 pt, Multiple 1.3; danh sách treo 0.635 cm, các mục liền nhau không cách; bảng Table Grid viền đen, dòng tiêu đề tô `B7B7B7` và lặp lại khi sang trang, chữ trong ô dùng No Spacing (căn trái để cột hẹp không giãn chữ), độ rộng cột tính theo từ dài nhất để không ngắt giữa từ.
    - Kết quả 58 trang; kiểm tra bằng `validate.py` của skill docx (đạt) và xem bản PDF xuất bằng LibreOffice. Bản cũ (11/11/2026) được sao lưu ngoài repo trước khi ghi đè.
  - `docs/STATUS.md` cập nhật theo 26 UC, Q-60 → Q-75, bản nháp 26 UC và file Word mới.
- **Mã**: Q-75 (mới), Q-45, Q-60, Q-61 · UC-01, UC-02, UC-42 · G-27
- **File**: `analysis/scenario.md`, `analysis/uc/_draft-uc-must.md`, `analysis/report/KichBanNghiepVu - Nhom 14.docx`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **74/75** (Q-57 giai đoạn 2) · Phạm vi giai đoạn 1: 26 UC · Đặc tả: 26/26 bản nháp chờ review · Bản rà soát điểm mù: 26/134 đã quyết, 51 chuyển giai đoạn 2 hoặc không còn áp dụng, 57 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — B3: đặc tả theo Q-60 → Q-73; viết UC-21, UC-41, UC-42

- **Nội dung**:
  - Bản nháp đặc tả có đủ **26 UC giai đoạn 1**. Mục 1 sắp lại theo 8 bước (thêm UC-41, UC-42 ở bước 1; bước 8 Kết thúc hợp đồng có UC-21).
  - Sửa UC hiện có theo các quyết định đã chốt:
    - UC-01, UC-02: mã số thuế theo loại tổ chức, chỉ tính tổ chức đã kích hoạt, kiểm tra lại khi kích hoạt, bản đăng ký chờ quá 7 ngày tự hủy (Q-60); hồ sơ nhân viên tạm `ADMIN-01` (Q-62); bếp B01 (Q-63); lần gửi xác minh `SUBMITTED` / `RESUBMITTED` (Q-65).
    - UC-03: doanh nghiệp bị khóa không đăng nhập được, hết phiên sau 30 phút, đổi quyền có hiệu lực ngay, tài khoản quản trị là dữ liệu khởi tạo (Q-61, Q-64). UC-04: Q-62, Q-64, Q-72. UC-06: `NEEDS_INFO`, danh sách chờ xét (Q-65). UC-11: một bếp (Q-63).
    - UC-13, UC-14, UC-16, UC-17, UC-18: quan hệ hợp tác `ACTIVE` / `ENDED`, bảng giá `CANCELLED`, lời mời bị hủy khi khóa doanh nghiệp (Q-66, Q-73); hợp đồng kế tiếp, thời hạn không giao nhau (Q-67).
    - UC-19, UC-26, UC-27, UC-29, UC-32, UC-34: thiết lập khung và thực đơn tuần từ khi hợp đồng `CONFIRMED`, đặt món cho ngày trong thời hạn (Q-67); UC-29 cảnh báo điền trùng món trong nhóm có lựa chọn (Q-73); UC-32 hủy lượt đặt khi hợp đồng bị hủy hoặc chấm dứt.
    - UC-22: bảng kê cuối đúng lịch và bảng kê bổ sung "Trễ" (Q-70).
    - Bổ sung phần kết thúc ("quay lại bước …" / "Kết thúc use case") cho các luồng thay thế còn thiếu trong các UC trên.
  - Viết mới theo khung CLAUDE.md: **UC-41** Quản lý tài khoản cá nhân & thông báo, **UC-42** Khóa / mở khóa doanh nghiệp (mục 3.1), **UC-21** Hết hạn & chấm dứt hợp đồng (mục 3.8: chấm dứt đơn phương, thỏa thuận, từ chối, rút, hết hạn, hủy hợp đồng chưa hiệu lực, kết thúc quan hệ hợp tác).
  - Giả định: G-05, G-08 ghi đã chốt (Q-65, Q-66); thêm **G-25 → G-28** chờ nhóm duyệt (G-18 → G-24 để dành cho đề xuất S-03 của bản rà soát đặc tả). Quan trọng nhất là G-27: doanh nghiệp bị khóa không tính vào ràng buộc duy nhất của mã số thuế, để bên đúng đăng ký lại.
  - Mục 3 thêm quy ước thông báo chung (Q-71, NFR-13). `use-cases.md`: cột Đặc tả của UC-21, UC-41, UC-42 thành "Chờ review".
- **Mã**: Q-60 → Q-73 · UC-01 → UC-04, UC-06, UC-11, UC-13, UC-14, UC-16 → UC-19, UC-21, UC-22, UC-26, UC-27, UC-29, UC-32, UC-34, UC-41, UC-42 · G-25 → G-28
- **File**: `analysis/uc/_draft-uc-must.md`, `analysis/use-cases.md`
- **Tiến độ**: Q đã chốt **73/74** (Q-57 giai đoạn 2) · Đặc tả: **26/26** bản nháp chờ review · Giả định chờ duyệt: G-01 → G-03, G-06, G-07, G-09, G-11 → G-17, G-25 → G-28

## 2026-11-13 — Mai Văn Khai + Claude — Chốt Q-73; đồng bộ tài liệu và sơ đồ cho UC-42 (giai đoạn 1 gồm 26 UC)

- **Nội dung**:
  - Người dùng xác nhận **Q-73** (các chi tiết Claude bổ sung khi ghi Q-60 → Q-72 và Q-74), chuyển sang Đã chốt. Thêm quy tắc Q-73(5) vào GĐ8: điền trùng món trong nhóm có lựa chọn thì cảnh báo, không chặn.
  - Phạm vi giai đoạn 1 thành **26 UC**: thêm UC-42 *Khóa / mở khóa doanh nghiệp* (Should, module `account`, Quản trị nền tảng). Cập nhật ADR-006 (dòng cập nhật, bảng mục 1, ưu tiên 23 Must + 3 Should, actor, 3 phần phụ mới ở mục 4, hệ quả), ADR-003, ADR-004 (42 UC).
  - CLAUDE.md: actor Quản trị nền tảng thêm UC-42; thuật ngữ Hợp đồng theo Q-67 (thiết lập khung và thực đơn tuần từ khi hợp đồng được xác nhận, đặt món cho ngày trong thời hạn, hợp đồng kế tiếp); quy tắc tiền điều kiện UC giao dịch; phần phụ giai đoạn 2 thêm nhiều bếp, chép khung, khóa doanh nghiệp đang có hợp đồng.
  - Tài liệu chung: `use-cases.md` (dòng UC-42, nhóm 1 được 16 điểm, bảng phạm vi), `actors.md`, `glossary.md` (trạng thái doanh nghiệp, bếp, quan hệ hợp tác, hợp đồng, bảng kê cuối và bổ sung; thêm Lần gửi xác minh, Hàng đợi thông báo), `nfr.md` (NFR-01 phiên 30 phút; thêm NFR-13 hàng đợi thông báo), `conclusion.md` (dòng UC-42, 3 hạn chế mới, phần phụ), `report-outline.md`, `scenario-narrative.md` (Q-60 mã số thuế, Q-67 thiết lập khung từ 09/10, Q-69 ngày chấm dứt 31/03 vẫn phục vụ, Q-70 bảng kê cuối 02/04 và bảng kê bổ sung "Trễ", Q-66 quan hệ hợp tác).
  - Sơ đồ Use Case tổng quát: thêm UC-42 dưới UC-06, nối Quản trị nền tảng, «include» UC-03; lưới hàng 90 px để giữ khổ A4. Kết quả: 26 UC, 31 association, 21 «include», 1 «extend», 4 generalization.
  - Chưa làm (bước sau): B3 sửa bản nháp đặc tả theo Q-60 → Q-73 và viết UC-21, UC-41, UC-42; B4 xuất lại docx kịch bản; B5 STATUS.
- **Mã**: Q-73, Q-60, Q-61, Q-63 → Q-71 · UC-42 (mới), UC-06, UC-21, UC-22 · NFR-01, NFR-13 (mới) · ADR-003, ADR-004, ADR-006
- **File**: `analysis/scenario.md`, `analysis/scenario-narrative.md`, `CLAUDE.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `docs/decisions/003-moscow-development-scope.md`, `docs/decisions/004-tech-stack.md`, `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/nfr.md`, `analysis/conclusion.md`, `analysis/report-outline.md`, `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/gen_uc_overview.py`, `analysis/use-case-diagrams/UC-00-tong-quat.svg`, `analysis/use-case-diagrams/UC-00-tong-quat.png`
- **Tiến độ**: Q đã chốt **73/74** (Q-57 giai đoạn 2) · Phạm vi giai đoạn 1: 26 UC (23 Must, 3 Should) · Đặc tả: 23/26 bản nháp chờ review (còn UC-21, UC-41, UC-42) · Bản rà soát điểm mù: 26/134 đã quyết, 51 chuyển giai đoạn 2 hoặc không còn áp dụng, 57 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — Nguyên liệu và định lượng sang giai đoạn 2 (Q-42); Số lượng chọn dùng chung cho mọi nhóm món (Q-74)

- **Nội dung**:
  - Theo yêu cầu người dùng, **danh mục nguyên liệu và định lượng** chuyển sang giai đoạn 2; giai đoạn 1 chỉ quản lý món (mã, tên, nhóm món, mô tả, ảnh, trạng thái). UC-25 đổi tên thành "Quản lý ngân hàng món & danh mục nhóm món". Bảng định lượng mẫu và quy tắc Q-42 chép sang `scenario-phase2.md` GĐ2; R-23 chuyển giai đoạn 2.
  - Đánh giá rủi ro rồi người dùng chốt **Q-74** (phương án (2) của R-25): mọi nhóm món, cả Món chính lẫn Món phụ, có Số lượng chọn n, mặc định 1, 1 ≤ n ≤ số cơ cấu món; nhỏ hơn thì nhân viên chọn từ 1 tới n món (bắt buộc ít nhất 1), bằng thì cả nhóm đi kèm. Chống bẫy mặc định: form hiện nghĩa của n, thêm cơ cấu món thì hỏi lại n, bảng giá và so sánh phiên bản ghi nghĩa. Lượt đặt lưu mọi món đã chọn; đơn ghi số phần theo từng món thuộc nhóm có lựa chọn. Q-55 áp cho mọi nhóm. Loại món chỉ còn dùng để hiển thị, ghi dòng đơn theo món chính và ẩn phần.
  - Kịch bản: GĐ2 (định nghĩa, ba bảng G01 → G03 có n ở mọi dòng, G02 nhóm Tráng miệng n = 2), GĐ8 (Q-55, ví dụ Tráng miệng 3), GĐ9, GĐ10; mục 5 thêm Q-74, ghi "Sửa bởi Q-74" ở Q-11, Q-55, Q-58; Q-73 thêm mục (5) đề xuất cảnh báo khi điền trùng món trong nhóm có lựa chọn. `scenario-phase2.md`: ghi chú Q-74 cho đặt hộ, phiếu tổng hợp, đơn bổ sung, danh sách phát suất, thống kê món.
  - Bản nháp đặc tả: viết lại UC-25 (bỏ định lượng, BR-25.3/25.4 ghi giai đoạn 2, luồng đánh số lại); UC-28 (BR-28.4, BR-28.10 mới, luồng thay thế 9a, ngoại lệ 12.3; bổ sung kết thúc luồng 3b.2, 3b.2.1); BR-16.8, UC-17 bước 2, BR-29.9 và luồng 9b, UC-32 (B3, BR-32.5, bước 4 → 6, ngoại lệ 6.3), UC-34 (BR-34.6, bước 4). Các thay đổi theo Q-60 → Q-72 vẫn chưa đưa vào bản nháp.
  - Đồng bộ: CLAUDE.md (thuật ngữ Ngân hàng món ăn, Loại món, Số lượng chọn; tác nhân NCC; phần phụ giai đoạn 2), ADR-006, `use-cases.md`, `use-case-diagram.md`, `actors.md`, `glossary.md` (Loại món, Yêu cầu nhóm món, Định lượng, thêm Nguyên liệu), `conclusion.md`, `scenario-narrative.md`, bản rà soát đặc tả (S-03: G-20 không còn áp dụng; tên UC-25). Sơ đồ Use Case tổng quát chạy lại với tên UC-25 mới (25 UC, 30 association, 20 include, 1 extend, 4 generalization).
- **Mã**: Q-42, Q-74 (mới), Q-11, Q-55, Q-58, Q-73 · UC-25, UC-28, UC-16, UC-17, UC-29, UC-32, UC-34; giai đoạn 2: UC-23, UC-33, UC-35, UC-36, UC-40 · R-23, R-25 · ADR-006
- **File**: `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/scenario-narrative.md`, `analysis/uc/_draft-uc-must.md`, `CLAUDE.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `analysis/use-cases.md`, `analysis/use-case-diagram.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/conclusion.md`, `analysis/review/2026-11-12-blind-spot-review.md`, `analysis/review/2026-11-12-uc-spec-review.md`, `analysis/use-case-diagrams/UC-00-tong-quat.svg`, `analysis/use-case-diagrams/UC-00-tong-quat.png`
- **Tiến độ**: Q đã chốt **72/74** (Q-57 giai đoạn 2, Q-73 đề xuất) · Bản rà soát điểm mù: 26/134 đã quyết, 51 chuyển giai đoạn 2 hoặc không còn áp dụng, 57 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — Bỏ hẳn email ở nhiều tổ chức (Q-45) và đổi email (Q-72)

- **Nội dung**:
  - Theo yêu cầu người dùng: **một email chỉ có một tài khoản** trên toàn nền tảng, không phân biệt tổ chức, ở mọi giai đoạn. Tính năng một email có tài khoản ở nhiều tổ chức (chọn tổ chức khi đăng nhập) bị bỏ hẳn, không còn ở giai đoạn 2. Đổi email cũng bỏ hẳn (người dùng chọn).
  - Kịch bản: viết lại đoạn email ở GĐ1 (tài khoản bị vô hiệu hóa vẫn giữ email; người chuyển công ty dùng email khác), sửa UC-41 và GĐ6, Q-45 ghi "Bỏ hẳn", Q-72 áp dụng mọi giai đoạn, mục 6 thêm dòng "Đã bỏ hẳn". `scenario-phase2.md`: xóa đoạn Q-45 và đoạn đổi email, ghi chú đã bỏ.
  - Đồng bộ: CLAUDE.md (bỏ khỏi danh sách giai đoạn 2, thêm vào "Không làm"), ADR-006 (dòng cập nhật, xóa dòng Q-45 ở bảng phần phụ), ADR-004 (dòng Spring Security), `use-cases.md`, `conclusion.md` (thêm hạn chế), bản nháp đặc tả (BR-01.6, BR-03.1, BR-04.1, G-04), bản rà soát điểm mù (R-133, R-134).
- **Mã**: Q-45, Q-72 · UC-01, UC-02, UC-03, UC-04, UC-41 · R-133, R-134 · ADR-004, ADR-006
- **File**: `analysis/scenario.md`, `analysis/scenario-phase2.md`, `CLAUDE.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `docs/decisions/004-tech-stack.md`, `analysis/use-cases.md`, `analysis/conclusion.md`, `analysis/uc/_draft-uc-must.md`, `analysis/review/2026-11-12-blind-spot-review.md`
- **Tiến độ**: Q đã chốt **71/73** (Q-57 giai đoạn 2, Q-73 đề xuất) · Bản rà soát điểm mù: 26/134 đã quyết, 50 chuyển giai đoạn 2 hoặc không còn áp dụng, 58 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — Q-60 → Q-73: đưa quyết định rà soát điểm mù vào kịch bản

- **Nội dung**:
  - Người dùng quyết thêm R-35, R-44, R-49, R-105, R-106, R-107, R-131, R-132, R-134, và chốt cách làm R-03 (khóa doanh nghiệp ngay ở giai đoạn 1 bằng **UC mới UC-42**, chỉ khi không có hợp đồng chưa kết thúc), R-05 (giai đoạn 1 mỗi NCC một bếp).
  - Kịch bản: thêm Q-60 → Q-72 (đã chốt) và Q-73 (đề xuất, chi tiết do Claude bổ sung khi ghi kịch bản):
    - GĐ1: mã số thuế theo loại tổ chức, chỉ tính tổ chức đã kích hoạt, đăng ký chờ quá 7 ngày tự hủy (Q-60); trạng thái và khóa doanh nghiệp (Q-61); hồ sơ nhân viên tạm của Admin (Q-62); một bếp (Q-63); phiên 30 phút, đổi quyền có hiệu lực ngay (Q-64); lần gửi xác minh (Q-65); tài khoản cá nhân, email không đổi được (Q-72, Q-73).
    - GĐ3: quan hệ hợp tác `ACTIVE` / `ENDED` (Q-66); bảng giá thêm trạng thái `CANCELLED`.
    - GĐ5, GĐ7: hợp đồng kế tiếp, thiết lập khung khi hợp đồng `CONFIRMED` (Q-67); hủy hợp đồng `CONFIRMED` sang `CANCELLED` (Q-68).
    - GĐ12, GĐ14: bảng kê cuối và bảng kê bổ sung "Trễ" (Q-70); ngày chấm dứt là ngày phục vụ cuối, một yêu cầu chấm dứt đang mở (Q-69).
    - Mục 4: quy ước thông báo theo vai trò và hàng đợi thông báo (Q-71); bảng sự kiện thông báo giai đoạn 1 ở cuối mục 4.
    - Ghi chú "sửa bởi" ở Q-09, Q-10, Q-44.
  - `scenario-phase2.md`: thêm đổi email, nhiều bếp, khóa doanh nghiệp đang có hợp đồng, chép khung từ hợp đồng cũ.
  - Bản rà soát điểm mù: điền quyết định cho 9 mục mới; ghi mã Q cho các mục đã đưa vào kịch bản.
  - Chưa làm (bước sau): đồng bộ ADR-006 (26 UC), CLAUDE.md, actors, use-cases, glossary, nfr, conclusion, sơ đồ Use Case có UC-42; đặc tả UC-21, UC-41, UC-42 và sửa các UC bị ảnh hưởng; xuất lại docx kịch bản.
- **Mã**: Q-60 → Q-73 (mới), Q-09, Q-10, Q-43, Q-44 · UC-01, 02, 03, 04, 06, 11, 13, 14, 16, 18, 19, 21, 22, 26, 27, 29, 32, 41, 42 (mới) · R-01 → R-12, R-35, R-44, R-49, R-105 → R-107, R-131, R-132, R-134
- **File**: `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/review/2026-11-12-blind-spot-review.md`
- **Tiến độ**: Q đã chốt **71/73** (Q-57 giai đoạn 2, Q-73 đề xuất) · Phạm vi giai đoạn 1: 26 UC (thêm UC-42, chưa cập nhật các file khác) · Bản rà soát điểm mù: 26/134 đã quyết, 50 chuyển giai đoạn 2 hoặc không còn áp dụng, 58 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — ADR-006: giai đoạn 1 còn 25 UC, vẫn đủ vòng đời quy trình

- **Nội dung**:
  - Chốt **ADR-006**: giai đoạn 1 gồm 25 UC (23 Must cộng UC-21 Hết hạn & chấm dứt hợp đồng, UC-41 Tài khoản cá nhân & thông báo); 16 UC chuyển giai đoạn 2 (UC-05, 07, 08, 09, 10, 15, 20, 23, 24, 30, 31, 33, 35, 36, 39, 40), chỉ liệt kê ở Hướng phát triển. Sửa một phần ADR-003.
  - Actor giai đoạn 1: Khách, Admin doanh nghiệp, Nhân viên, NCC (một tài khoản Admin NCC làm mọi chức năng phía NCC), Quản trị nền tảng, Bộ hẹn giờ. NCC – Quản lý, Bếp, Giao hàng gộp thành NCC; Trưởng bộ phận sang giai đoạn 2.
  - Phần phụ chuyển giai đoạn 2: chép thực đơn tuần, nhân bản gói suất, mẫu hợp đồng riêng của NCC, import Excel nhân viên, email có tài khoản ở nhiều tổ chức (giai đoạn 1 email duy nhất toàn nền tảng), đặt nhiều ngày một lần, khoản điều chỉnh bảng kê, nhân viên không có email và đặt hộ. Q-57 chuyển giai đoạn 2.
  - Kịch bản: tách nội dung giai đoạn 2 sang `analysis/scenario-phase2.md` (nguyên văn, theo GĐ); `scenario.md` để lại câu dẫn "giai đoạn 2" tại chỗ; ví dụ bảng kê tính lại không có đơn bổ sung và khiếu nại (932 / 215 / 255 suất, 49.891.000đ). Viết lại `scenario-narrative.md` cho giai đoạn 1.
  - Sơ đồ Use Case tổng quát vẽ lại: 25 UC, 7 actor (gồm *Người dùng*), 4 generalization, 30 association, 20 «include» Đăng nhập, 1 «extend».
  - Bản nháp đặc tả 23 UC: gộp actor NCC; bỏ các luồng và quy tắc của phần phụ đã chuyển (UC-01 1a, UC-03 4a, UC-04 3a, UC-18 5a, UC-28 3a, UC-29 6a, UC-32 3a, UC-22 3a); đổi tên UC-29 "Khởi tạo, điền & công bố thực đơn tuần", UC-22 "Bảng kê theo kỳ & ghi nhận thanh toán"; G-04, G-10 không còn áp dụng; tham chiếu tới UC giai đoạn 2 ghi "giai đoạn 2".
  - Bản rà soát điểm mù: 47 mục ghi "Chuyển giai đoạn 2 (ADR-006)", 3 mục "Không còn áp dụng ở giai đoạn 1" (R-26, R-74, R-133), 22 mục thêm ghi chú. Bản rà soát đặc tả: S-01, S-20 đã xử lý, S-11 không còn áp dụng, 6 mục thêm ghi chú.
- **Mã**: ADR-006 (mới), ADR-003 · Q-02, Q-34, Q-36, Q-38, Q-45, Q-49, Q-50, Q-57 · UC-01 → UC-41
- **File**: `docs/decisions/006-pham-vi-giai-doan-1.md` (mới), `docs/decisions/003-moscow-development-scope.md`, `analysis/scenario-phase2.md` (mới), `analysis/scenario.md`, `analysis/scenario-narrative.md`, `CLAUDE.md`, `analysis/actors.md`, `analysis/use-cases.md`, `analysis/glossary.md`, `analysis/conclusion.md`, `analysis/report-outline.md`, `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/gen_uc_overview.py`, `analysis/use-case-diagrams/UC-00-tong-quat.svg`, `analysis/use-case-diagrams/UC-00-tong-quat.png`, `analysis/uc/_draft-uc-must.md`, `analysis/review/2026-11-12-blind-spot-review.md`, `analysis/review/2026-11-12-uc-spec-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **58/59** (Q-57 chuyển giai đoạn 2) · Phạm vi giai đoạn 1: 25 UC · Đặc tả: 23/25 bản nháp chờ review (còn UC-21, UC-41) · Bản rà soát điểm mù: 17/134 đã quyết, 50 chuyển giai đoạn 2 hoặc không còn áp dụng, 67 chờ quyết

## 2026-11-13 — Mai Văn Khai + Claude — Q-59: sửa nhóm món của món đang dùng, giải R-21

- **Nội dung**:
  - Chốt **Q-59**, giải R-21 (viết lại theo thuật ngữ Q-58):
    - Thêm nhóm cho món luôn được. Bỏ một nhóm khỏi món bị chặn nếu món đang ở ô thực đơn tuần từ hôm nay trở đi thuộc nhóm đó, hoặc là món mặc định của cơ cấu món thuộc nhóm đó. Hệ thống liệt kê các chỗ đang dùng để Bếp đổi món trước.
    - Ngừng dùng một nhóm món chỉ chặn dùng mới; gói, bảng giá và thực đơn đang dùng nhóm giữ nguyên.
  - Kịch bản: thêm quy tắc vào GĐ2 (ngân hàng món) và dòng Q-59 ở mục 5.
  - Bản nháp đặc tả UC-25: thêm BR-25.7, bổ sung BR-25.6, luồng 3e và ngoại lệ 3a.2.1.
  - Bản rà soát điểm mù: điền quyết định cho R-21.
- **Mã**: Q-59 (mới), Q-58 · UC-25, UC-27, UC-29 · R-21
- **File**: `analysis/scenario.md`, `analysis/uc/_draft-uc-must.md`, `analysis/review/2026-11-12-blind-spot-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **58/59** (còn mở Q-57) · Đặc tả: 23/41 bản nháp chờ review · Bản rà soát điểm mù: 5/134 mục đã quyết

## 2026-11-13 — Mai Văn Khai + Claude — Q-58: cấu thành cơ cấu suất theo mô hình CaterSoft, giải R-24

- **Nội dung**:
  - Đối chiếu kịch bản với tài liệu tham khảo CaterSoft (trang Cơ cấu phần, nhóm món; Quản lý món ăn; Áp thiết lập vào thực đơn tuần) và màn hình "Chỉnh sửa yêu cầu nhóm món". Kịch bản cũ đảo hai thuật ngữ và gom dòng khác loại vào một nhóm Món phụ.
  - Nhóm chốt **Q-58**:
    - Thuật ngữ: **Nhóm món** là danh mục món (Món mặn, Món chay, Cơm, Canh, Canh chay, Xào, Xào chay, Tráng miệng), do NCC tự quản lý; một món thuộc nhiều nhóm. **Loại món** là Món chính hoặc Món phụ.
    - Cấu trúc: phần gồm các yêu cầu nhóm món (nhóm món, loại món, số lượng chọn, cơ cấu món); đúng một nhóm Món chính mỗi phần.
    - Cơ cấu món là mục của danh mục cơ cấu món của NCC; mỗi dòng nhận diện bằng cặp (mã gói, cơ cấu món). Mã gói cố định và không tái sử dụng.
    - Số lượng chọn chỉ ở nhóm Món chính, nhân viên chọn từ 1 tới n món; nhóm Món phụ luôn đi kèm.
    - Chỉ có tên hiển thị chung của cơ cấu món; tên riêng theo thực đơn phục vụ đưa vào Ngoài phạm vi giai đoạn 1.
  - Viết lại GĐ2 (ngân hàng món theo nhóm món, cơ cấu suất, bảng G01–G03) và sửa GĐ4, GĐ7–GĐ11 theo thuật ngữ mới; số liệu ví dụ không đổi.
  - Bản nháp đặc tả: viết lại UC-28; sửa UC-25 (danh mục nhóm món), UC-16, UC-17, UC-27, UC-29, UC-32, UC-34.
  - Bản rà soát điểm mù: điền quyết định cho R-19, R-20, R-24, R-25; ghi chú phần đã chốt ở R-27, R-38.
  - Cần xuất lại `KichBanNghiepVu - Nhom 14.docx` sau khi kịch bản ổn định.
- **Mã**: Q-58 (mới), Q-11, Q-38, Q-53, Q-55 · UC-16, UC-17, UC-25, UC-27, UC-28, UC-29, UC-32, UC-34 · R-19, R-20, R-24, R-25, R-27, R-38
- **File**: `analysis/scenario.md`, `analysis/scenario-narrative.md`, `CLAUDE.md`, `analysis/glossary.md`, `analysis/use-cases.md`, `analysis/uc/_draft-uc-must.md`, `analysis/review/2026-11-12-blind-spot-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **57/58** (còn mở Q-57) · Đặc tả: 23/41 bản nháp chờ review · Bản rà soát điểm mù: 4/134 mục đã quyết

## 2026-11-11 — Mai Văn Khai + Claude — Bản nháp đặc tả 23 UC xương sống (Must)

- **Nội dung**:
  - Chọn 23 UC mức Must (ADR-003) làm UC xương sống, xếp theo 7 bước triển khai: tham gia nền tảng → NCC chuẩn bị dữ liệu → kết nối → bảng giá và hợp đồng → chuẩn bị vận hành → đặt món, chốt đơn, giao nhận → thanh toán.
  - Đặc tả đủ 23 UC theo khung trong `CLAUDE.md`: Quy trình, Quy tắc nghiệp vụ (`BR-xx.n`), bảng đặc tả (luồng chính, thay thế, ngoại lệ), Các trạng thái. Nguồn là `scenario.md`.
  - Ghi 17 giả định (G-01 → G-17) cho những điểm kịch bản chưa nêu, vd trạng thái tài khoản người dùng, khóa đăng nhập, giới hạn file, điều kiện lập hợp đồng. Các giả định này cần nhóm xác nhận khi review.
  - Bản nháp nằm trong một file tạm. Sau khi review mới tách thành từng file UC và đưa vào báo cáo.
  - Cột Đặc tả của 23 UC Must trong `use-cases.md` chuyển sang "Chờ review".
- **Mã**: UC-01, 02, 03, 04, 06, 11, 12, 13, 14, 16, 17, 18, 19, 22, 25, 26, 27, 28, 29, 32, 34, 37, 38 · ADR-003
- **File**: `analysis/uc/_draft-uc-must.md` (mới), `analysis/use-cases.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công · Đặc tả: 23/41 bản nháp chờ review

## 2026-11-11 — Mai Văn Khai + Claude — Lấy báo cáo chính làm chuẩn định dạng cho mọi report

- **Nội dung**:
  - Đọc định dạng của `analysis/report/DacTaHeThong - Nhom 14.docx` và ghi vào `CLAUDE.md` thành chuẩn chung, thay cho các ngoại lệ ghi ở mục trước. Chuẩn gồm:
    - Trang và lề: A4; lề 2.5 / 2.5 / 3 / 2 cm.
    - Đoạn văn: Normal Times New Roman 13; First line 1.2 cm; before 6 pt; after 0; Multiple 1.3.
    - Đề mục: Heading 1 cỡ 14 in đậm, before 24 pt. Heading 2/3 cỡ 13 in đậm, before 10 pt.
    - Danh sách: các mục liên tiếp không có khoảng cách.
    - Bảng: ô before 6 pt, Multiple 1.3; tô xám `B7B7B7`.
    - Không có header; footer chỉ có số trang ở giữa.
    - Bìa theo mẫu của trường.
  - Định dạng lại `KichBanNghiepVu - Nhom 14.docx` theo chuẩn trên:
    - Heading 1 về cỡ 14; style Normal và các heading theo file chuẩn.
    - Ô bảng dùng before 6 pt, Multiple 1.3. Danh sách bỏ khoảng cách giữa các mục.
    - Bỏ header; footer chỉ còn số trang. Dòng tiêu đề bảng tô `B7B7B7`.
    - Kết quả 55 trang. Trang bìa riêng của file vẫn giữ, chờ nhóm quyết định có đổi sang bìa trường hay không.
- **Mã**: —
- **File**: `CLAUDE.md`, `analysis/report/KichBanNghiepVu - Nhom 14.docx`
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công, chưa đặc tả

## 2026-11-11 00:05 — Mai Văn Khai + Claude — Chốt các ngoại lệ định dạng Word

- **Nội dung**: nhóm đồng ý 4 ngoại lệ khi định dạng lại bản Word kịch bản và ghi vào `CLAUDE.md`, mục "Văn phong và định dạng tài liệu".
  - Tiêu đề trang bìa được dùng cỡ chữ lớn hơn 13.
  - Header/footer dùng cỡ 10–11.
  - Ô bảng giãn dòng gọn (before/after 0, khoảng 1.1).
  - Spacing after 0 pt.
  - Gạch đầu dòng không thụt dòng đầu. Đề mục giữ khoảng cách của style.
- **Mã**: —
- **File**: `CLAUDE.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công, chưa đặc tả

## 2026-11-10 23:55 — Mai Văn Khai + Claude — Bỏ emoji trong tài liệu, định dạng lại bản Word kịch bản

- **Nội dung**:
  - Thay toàn bộ emoji và ký hiệu trạng thái trong tài liệu Markdown bằng chữ, theo nguyên tắc mới trong `CLAUDE.md`.
    - Cột trạng thái (`use-cases.md`, `report-outline.md`, `nfr.md`, `conclusion.md`, `STATUS.md`): Chưa làm, Đang đặc tả, Đang viết, Chờ review, Đã chốt.
    - `scenario.md`: bỏ dấu đã chốt sau mã Q trong văn bản. Bảng mục 5 thêm cột **Trạng thái** (Đã chốt / Đề xuất). Ma trận quyền dùng "x", cột bắt buộc dùng "Có". Ô chọn ghi bằng chữ; cột "Đã nhận" ghi "Chưa".
    - `scenario-review.md`, `progress.md`, handoff, `actors.md`, `question-bank.md`: dấu đã chốt đổi thành "(đã chốt)" hoặc bỏ đi.
  - Định dạng lại `KichBanNghiepVu - Nhom 14.docx` trên chính file hiện có (giữ nguyên các chỉnh sửa đã làm trong WPS).
    - Chỉ dùng Times New Roman, cỡ 13 cho thân bài, bảng, đề mục và mục lục.
    - Đoạn văn thân bài: First line 1.2 cm, Spacing before 6 pt, after 0, Line spacing Multiple 1.3. Gạch đầu dòng và đoạn thụt lề cũng dùng before 6 pt, after 0, Multiple 1.3, nhưng không thụt dòng đầu.
    - Bỏ ký hiệu; thêm cột Trạng thái ở bảng mục 5, giống `scenario.md`. Nới cột ở 6 bảng để không bị ngắt giữa chữ.
    - Giữ nguyên cỡ chữ của tiêu đề trang bìa và của header/footer. Ô bảng giữ giãn dòng gọn. Kết quả: 49 trang.
- **Mã**: —
- **File**: `analysis/scenario.md`, `analysis/scenario-review.md`, `analysis/use-cases.md`, `analysis/report-outline.md`, `analysis/nfr.md`, `analysis/conclusion.md`, `analysis/actors.md`, `analysis/question-bank.md`, `docs/STATUS.md`, `docs/progress.md`, `docs/handoff/2026-11-10-mai-van-khai-q55-q56-uc-diagram.md`, `.claude/skills/elicit/SKILL.md`, `CLAUDE.md`, `analysis/report/KichBanNghiepVu - Nhom 14.docx`
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Thêm nguyên tắc văn phong và định dạng tài liệu

- **Nội dung**:
  - Thêm mục **Văn phong và định dạng tài liệu** vào `CLAUDE.md`.
  - Văn phong trang trọng, chuyên nghiệp. Không dùng icon hay emoji.
  - Khi xuất `.docx`/`.pdf`: chỉ dùng Times New Roman, cỡ chữ 13. Đoạn văn: First line 1.2 cm, Spacing before 6 pt, Line spacing Multiple 1.3. Đề mục, gạch đầu dòng và ô bảng không thụt đầu dòng.
  - Bỏ ký hiệu ngôi sao trong `CLAUDE.md` (thay bằng `[chính]`) và ký hiệu trạng thái trong `analysis/uc/_template.md`.
- **Mã**: —
- **File**: `CLAUDE.md`, `analysis/uc/_template.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Đưa mẫu đặc tả Use Case của giảng viên vào CLAUDE.md

- **Nội dung**:
  - Đọc `analysis/references/Mẫu Phân Tích Đặc Tả UseCase.docx` và chép khung vào `CLAUDE.md`, mục mới **Khung đặc tả Use Case**. Thứ tự: Tiêu đề → Quy trình (B1…Bn) → Quy tắc nghiệp vụ → Đặc tả use case (bảng 2 cột: Mô tả, Actor, Tiền/Hậu điều kiện, luồng chính/thay thế/ngoại lệ theo cột Actor | Hệ thống) → Các trạng thái.
  - Thêm quy tắc viết luồng. Luồng chính đánh số liên tục qua hai cột. Ngoại lệ đánh số `4.1` như trong mẫu. Thay thế đánh số `3a.1`; mẫu để trống phần này nên quy ước này do nhóm tự đặt.
  - Viết lại `analysis/uc/_template.md` theo đúng khung trên. Các phần FR, Dữ liệu, Câu hỏi còn mở chuyển xuống mục "Bổ sung", chỉ dùng trong file làm việc. Quy tắc nghiệp vụ đổi từ bảng sang gạch đầu dòng `BR-XX.n`, giống mẫu.
  - Skill `/elicit` bước 4 trỏ tới khung trong `CLAUDE.md`.
- **Mã**: —
- **File**: `CLAUDE.md`, `analysis/uc/_template.md`, `.claude/skills/elicit/SKILL.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công, chưa đặc tả

## 2026-11-10 21:35 — Mai Văn Khai + Claude — Xuất kịch bản nghiệp vụ ra Word để gửi nhóm

- **Nội dung**: chuyển `analysis/scenario.md` sang Word để thành viên đọc.
  - Định dạng: A4; Times New Roman 13 (bảng 12); giãn dòng 1,3; căn đều; lề trên/dưới 2,5 cm, trái 3 cm, phải 2 cm; header/footer 1,5 cm.
  - Đánh số mục 1. / 1.1. / 1.1.1.: mục `##` thành cấp 1, GĐ thành cấp 2, đoạn mở đầu in đậm trong mỗi GĐ thành cấp 3.
  - Có trang bìa, mục lục bấm được, header tên đề tài, footer "Trang x / y". Ký hiệu đã chốt dạng emoji đổi thành dấu tích thường.
  - Nội dung giữ nguyên, 45 trang.
- **Mã**: —
- **File**: `analysis/report/KichBanNghiepVu - Nhom 14.docx` (mới)
- **Tiến độ**: Q đã chốt **56/57** · UC: 41, chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Rà soát quan hệ Use Case: «include» Đăng nhập, «extend», tách UC-03

- **Nội dung**:
  - Xóa 6 sơ đồ PlantUML phụ (`UC-A0`, `UC-N1…N5`) và `_common.iuml`.
  - Theo quyết định của nhóm, mọi UC do người dùng đã đăng nhập thực hiện đều «include» **UC-03 Đăng nhập**, tổng **36 include**. Không include: UC-01, UC-02 (Khách đăng ký), UC-12 (Khách tìm kiếm không cần đăng nhập), UC-34 (chỉ Bộ hẹn giờ). UC-21 và UC-22 có include; nhánh do Bộ hẹn giờ kích hoạt ghi chú trong đặc tả.
  - **Tách UC-03** thành UC-03 *Đăng nhập* (Must, S) và **UC-41** *Quản lý tài khoản cá nhân & thông báo* (Should, S), để «include» chỉ bắt buộc phần đăng nhập. Tổng 41 UC: 23 Must · 8 Should · 10 Could.
  - Thêm 3 «extend»: UC-13 → UC-12 (gửi lời mời từ trang hồ sơ NCC), UC-30 → UC-29 (điều chỉnh trên lưới thực đơn tuần), UC-07 → UC-39 (khiếu nại không thống nhất thì gửi yêu cầu hỗ trợ).
  - Rà 8 generalization giữa actor: giữ nguyên, ghi lý do từng quan hệ. Ghi thêm các quan hệ đã xét nhưng không thêm, kèm lý do (`use-case-diagram.md` mục 2.2–2.3).
  - Script vẽ «include» / «extend» theo ký hiệu VP: nét đứt, mũi tên mở, có nhãn. Include gom vào 2 trục và một mũi tên chung vào UC-03.
- **Mã**: UC-03, UC-41 (mới), UC-07, UC-12, UC-13, UC-29, UC-30, UC-39 · ADR-003, ADR-005
- **File**: `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/gen_uc_overview.py`, `UC-00-tong-quat.svg/.png`, 6 sơ đồ PlantUML + `_common.iuml` (xóa), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/conclusion.md`, `analysis/scenario.md` (mục 3), `docs/decisions/003-*.md`, `004-*.md`, `005-*.md`, `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: **41** (5 nhóm), chưa phân công, chưa đặc tả · Sơ đồ UC tổng quát: xong (chờ review)

## 2026-11-10 — Mai Văn Khai + Claude — Vẽ lại sơ đồ Use Case tổng quát theo mẫu Visual Paradigm

- **Nội dung**:
  - Bản PlantUML chưa đúng ý nhóm, nên vẽ lại sơ đồ tổng quát theo mẫu `analysis/references/mau-usecase.svg`:
    - style: Helvetica 12px, ovan trắng viền đen, actor đầu `#7acff5`, boundary tiêu đề đậm, generalization tam giác rỗng;
    - khổ A4 ngang;
    - actor doanh nghiệp và nhân viên bên trái; NCC, quản trị, Bộ hẹn giờ bên phải;
    - có đủ 8 quan hệ kế thừa, *Người dùng* đặt dưới cùng ở giữa.
  - Sơ đồ do script `gen_uc_overview.py` sinh ra, script đọc bảng UC/actor từ `use-case-diagram.md` mục 3. Nội dung giữ nguyên: 40 UC, 10 actor, 54 association.
  - Bố cục 3 cột: cột trái chứa UC chỉ nối phía doanh nghiệp, cột giữa chứa UC dùng chung hai phía (lệch nửa hàng), cột phải chứa UC chỉ nối phía NCC. Nhờ vậy dây ngang không cắt ovan. Đã rà theo `Common-mistakes-draw-UseCase-diagrams.md`; không dùng «include» "Đăng nhập" như trong mẫu.
  - Xóa `UC-00-tong-quat.puml`. Các sơ đồ phụ PlantUML (`UC-A0`, `UC-N1…N5`) chưa theo style mẫu, chờ nhóm quyết định.
- **Mã**: ADR-005 (cập nhật) · UC-01 → UC-40
- **File**: `analysis/use-case-diagrams/gen_uc_overview.py` (mới), `UC-00-tong-quat.svg/.png` (sinh lại), `UC-00-tong-quat.puml` (xóa), `analysis/use-case-diagram.md`, `analysis/report-outline.md`, `docs/decisions/005-plantuml-use-case-activity.md`, `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 40, chưa phân công, chưa đặc tả · Sơ đồ UC tổng quát: xong (chờ review)

## 2026-11-10 — Mai Văn Khai + Claude — ADR-005: vẽ sơ đồ Use Case bằng PlantUML

- **Nội dung**:
  - ADR-005: sơ đồ **Use Case** và **Activity** do Claude vẽ bằng PlantUML (`.puml` → `.png` + `.svg`). Sequence, Class, ERD vẫn dùng VP (ADR-002).
  - Đã vẽ 7 sơ đồ Use Case trong `analysis/use-case-diagrams/`: tổng quát (40 UC, 54 association, 5 package), phân cấp tác nhân (8 generalization), 5 sơ đồ theo nhóm UC. Đã rà ảnh theo `Common-mistakes-draw-UseCase-diagrams.md`.
  - Sơ đồ tổng quát: mỗi package chia 2 cột (UC dùng chung hai phía để ở cột phải); phân cấp tác nhân tách ra sơ đồ riêng cho đỡ dây chéo. Giới hạn còn lại ghi ở `use-case-diagram.md` mục 4.
  - Template Activity chuyển sang PlantUML (có khung mẫu swimlane, if, fork). **Chưa vẽ Activity**, chờ đặc tả UC.
- **Mã**: ADR-005, ADR-002 · UC-01 → UC-40
- **File**: `analysis/use-case-diagrams/` (mới: `_common.iuml`, 7 `.puml`, 7 `.png`, 7 `.svg`), `analysis/use-case-diagram.md`, `analysis/report-outline.md`, `analysis/actors.md`, `design/activity/_template.md`, `docs/decisions/005-plantuml-use-case-activity.md` (mới), `docs/decisions/002-visual-paradigm-diagrams.md`, `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 40 (5 nhóm), chưa phân công, chưa đặc tả · Sơ đồ UC: 7/7 (chờ team review)

## 2026-11-10 — Mai Văn Khai + Claude — Quy ước đọc tài liệu lỗi khi vẽ Use Case

- **Nội dung**: thêm vào `CLAUDE.md` (mục Quy ước → Diagram): trước khi soạn mô tả hoặc vẽ sơ đồ Use Case phải đọc `analysis/references/Common-mistakes-draw-UseCase-diagrams.md` và rà theo các lỗi trong đó.
- **Mã**: ADR-002
- **File**: `CLAUDE.md`, `docs/progress.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 40 (5 nhóm), chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Handoff phiên Q-55/Q-56, sang nhánh `uc-spec`

- **Nội dung**: tạo handoff cho phiên chiều 10/11. Ghi nhận nhánh `khai/setup-analysis-phase` đã merge vào `main` (PR #2); bước C (đặc tả UC) bắt đầu trên nhánh `uc-spec`.
- **Mã**: Q-55, Q-56, Q-57 · ADR-004
- **File**: `docs/handoff/2026-11-10-mai-van-khai-q55-q56-uc-diagram.md` (mới), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 40 (5 nhóm), chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Q-55, Q-56, mô tả sơ đồ Use Case, đề xuất ADR-004

- **Nội dung**:
  - **Q-55**: tới giờ mở đặt món mà còn ô món trống (sau khi cơ cấu tự cập nhật, Q-53) thì ca vẫn mở. Ô trống lấy món mặc định của thực đơn phục vụ; không có thì ẩn slot, nhóm món giảm "số món được chọn". Giá không đổi; ghi lịch sử, báo F và A.
  - **Q-56**: bảng trạng thái đơn hàng ở GĐ11 có thêm cột "Chuyển sang" và trạng thái khởi đầu. Hủy phục vụ đột xuất chỉ áp dụng cho đơn `CLOSED`; đơn bổ sung `PENDING_ACCEPTANCE` → `REJECTED`. Mốc 24 giờ khiếu nại tính từ lần đầu `COMPLETED`.
  - **Q-57 (đề xuất, chưa chốt)**: vai trò vận hành quầy phát suất chưa có trong `actors.md`.
  - Mô tả sơ đồ Use Case tổng quát cho VP: 10 actor (có actor ngoài *Bộ hẹn giờ* thay cho "Hệ thống"), 8 generalization, 5 package, 40 UC, 54 association, không dùng include/extend.
  - ADR-004 tech stack ở trạng thái **Đề xuất** (Spring Boot 3 + Thymeleaf + MySQL 8 + Maven), kèm 4 câu hỏi cho buổi họp.
- **Mã**: Q-55 (đã chốt) · Q-56 (đã chốt) · Q-57 · Q-37 · ADR-004 · UC-01 → UC-40
- **File**: `analysis/scenario.md` (GĐ8, GĐ10, GĐ11, mục 5), `analysis/scenario-narrative.md` (§9, §14), `analysis/use-case-diagram.md` (mới), `analysis/actors.md`, `analysis/report-outline.md`, `docs/decisions/004-tech-stack.md` (mới), `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 40 (5 nhóm), chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Handoff đầu tiên, sửa đường dẫn file mẫu

- **Nội dung**:
  - Các file mẫu đã chuyển sang `analysis/references/`; bản báo cáo đổi tên thành `analysis/report/DacTaHeThong - Nhom 14.docx`. Sửa các đường dẫn cũ (`analysis/templates/…`).
  - Tạo handoff đầu tiên, gộp các phiên 23/10 → 10/11.
- **Mã**: —
- **File**: `CLAUDE.md`, `.claude/skills/elicit/SKILL.md`, `.claude/skills/elicit/references/5w1h.md`, `analysis/report-outline.md`, `docs/handoff/2026-11-10-mai-van-khai-hoan-thien-kich-ban.md` (mới), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **54/54** · UC: 40 (5 nhóm), chưa phân công

## 2026-11-10 — Mai Văn Khai + Claude — Q-54, NFR-03/04/05, gộp trạng thái hợp đồng

- **Nội dung**:
  - Bảng kê **chu kỳ Ngày** tạo khi đơn `COMPLETED` bất kể ai làm (A xác nhận hoặc F đánh dấu Hoàn thành), hoặc khi đơn `CANCELLED` có số suất tính tiền. Trước đây chỉ tạo khi A xác nhận, nên bị sót 2 trường hợp.
  - NFR-03 sửa theo Q-36 (bảng kê trễ 1 ngày) và Q-54. Điền NFR-04 (hiệu năng: đặt món ≤ 2 s với ≥ 100 người dùng, chốt đơn ≤ 1 phút, quét QR ≤ 1 s, xuất file ≤ 10 s) và NFR-05 (khả dụng 06:00–22:00, sao lưu hằng ngày, chạy bù, danh sách phát suất dự phòng).
  - Bảng trạng thái hợp đồng chỉ còn ở GĐ5, thêm cột "Chuyển sang" (gồm `TERMINATING` → `ACTIVE` khi rút lại thông báo, Q-32). Bỏ bảng lặp ở GĐ14.
- **Mã**: Q-54 (đã chốt) · NFR-03, NFR-04, NFR-05 · UC-21, UC-22, UC-31, UC-37, UC-38
- **File**: `analysis/scenario.md` (GĐ5, GĐ12, GĐ14, mục 5), `analysis/nfr.md`, `analysis/scenario-narrative.md` (§13), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **54/54** · UC: 40 (5 nhóm, có mức ưu tiên), chưa phân công

## 2026-11-10 — Mai Văn Khai + Claude — Q-53: cơ cấu suất khai một lần trong gói

- **Nội dung**:
  - Cơ cấu suất chi tiết (phần → nhóm món → slot, số món được chọn) khai **một lần trong gói suất** ở gói mẫu (UC-28), chép vào bảng giá của từng doanh nghiệp và thuộc phiên bản bảng giá. Doanh nghiệp xác nhận giá là xác nhận luôn cơ cấu.
  - Mỗi slot có **loại món** (Món chính – mặn/chay, Cơm, Canh, Xào, Tráng miệng); điền thực đơn tuần chỉ chọn được món đúng loại.
  - Thực đơn phục vụ (UC-27) chỉ còn gắn gói + ngày áp dụng + món mặc định; bỏ kiểm tra "khớp cơ cấu cam kết".
  - Phiên bản bảng giá đổi cơ cấu chỉ áp dụng cho ngày chưa mở đặt món; các tuần đã khởi tạo tự cập nhật cơ cấu.
  - Ngày đặc biệt dùng được mọi gói trong bảng giá, kể cả gói chưa gắn thực đơn phục vụ. Chép món sang khách khác (Q-38) khớp tốt hơn vì gói chép từ cùng gói mẫu.
  - UC-28 đổi thành "Thiết lập gói suất mẫu & cơ cấu suất", actor NCC Quản lý (Bếp soạn giúp), **giữ ở nhóm 4**; chuyển từ GĐ7 sang GĐ2.
- **Mã**: Q-53 (đã chốt, sửa Q-21) · UC-16, UC-17, UC-27, UC-28, UC-29, UC-30
- **File**: `analysis/scenario.md` (mục 3, GĐ2, GĐ4, GĐ7, GĐ8, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-narrative.md` (§3, §8, §9), `CLAUDE.md`
- **Tiến độ**: Q đã chốt **53/53**

## 2026-10-27 — Mai Văn Khai + Claude — Q-52: bỏ ngày phục vụ ở cấp ca

- **Nội dung**:
  - Ca không còn trường "ngày phục vụ trong tuần". Ngày phục vụ của ca = hợp các ngày áp dụng của các thực đơn phục vụ trong ca.
  - Chỉ còn một ràng buộc: ngày áp dụng của thực đơn phục vụ ⊆ phạm vi hợp đồng. Bỏ ràng buộc "mỗi ngày của ca phải có ít nhất 1 thực đơn phục vụ".
  - Q-41 (lồng nhau 3 cấp) được thay bằng Q-52.
- **Mã**: Q-52 (đã chốt, thay Q-41) · UC-26, UC-27
- **File**: `analysis/scenario.md` (GĐ7, mục 5), `analysis/use-cases.md` (UC-26), `analysis/scenario-narrative.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **52/52** · Đang đánh giá lại: nơi khai cơ cấu suất (Q-21)

## 2026-10-27 — Mai Văn Khai + Claude — ADR-003: MoSCoW chỉ cho development

- **Nội dung**:
  - Gán mức ưu tiên phát triển cho 40 UC: **23 Must · 7 Should · 10 Could** (cột "Ưu tiên (dev)" trong `use-cases.md`).
  - Mức ưu tiên chỉ dùng để xếp thứ tự code. Đặc tả và thiết kế vẫn đầy đủ, chi tiết cho cả 40 UC.
  - UC chưa code khi kết thúc dự án ghi vào Chương 5: tạo khung `analysis/conclusion.md` với bảng theo dõi 17 UC Should/Could và cách thay thế tạm.
  - Tech stack chuyển sang ADR-004.
- **Mã**: ADR-003 · UC-01 → UC-40
- **File**: `docs/decisions/003-moscow-development-scope.md` (mới), `analysis/conclusion.md` (mới), `analysis/use-cases.md`, `analysis/report-outline.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: 40 (5 nhóm, có mức ưu tiên), chưa phân công

## 2026-10-25 16:50 — Mai Văn Khai + Claude — Kịch bản dạng văn xuôi

- **Nội dung**:
  - Viết `analysis/scenario-narrative.md`: kể liền mạch 17 mục, từ đăng ký tới kết thúc hợp tác, dùng đúng dữ liệu mẫu và số liệu của `scenario.md`.
  - Sửa lỗi trong `scenario.md`: ví dụ ngày đặc biệt 20/11 rơi vào Thứ Sáu (vốn đã là Suất cải thiện), đổi thành Thứ Tư 18/11.
- **Mã**: UC-01 → UC-40 (tham chiếu ở tiêu đề từng mục)
- **File**: `analysis/scenario-narrative.md` (mới), `analysis/scenario.md` (GĐ8), `analysis/report-outline.md`, `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: 40 (5 nhóm), chưa phân công

## 2026-10-25 16:31 — Mai Văn Khai + Claude — Gom 5 nhóm UC, đánh số lại UC-01 → UC-40

- **Nội dung**:
  - Chia UC thành 5 nhóm cân bằng (13–16 điểm mỗi nhóm), mỗi nhóm giao cho 1 thành viên:
    1. Tài khoản & quản trị;
    2. Kết nối & bảng giá;
    3. Hợp đồng, thanh toán & báo cáo;
    4. Thiết lập thực đơn;
    5. Đặt món & giao nhận.
  - Tách UC thực đơn tuần cũ thành UC-29 và UC-30 (điều chỉnh lịch phục vụ).
  - Tách UC nhận hàng cũ thành UC-38 và UC-39 (khiếu nại đơn).
  - Thêm UC-09 (danh mục hệ thống) và UC-20 (phụ lục hợp đồng).
  - Đánh số lại theo nhóm; bảng đối chiếu mã cũ → mới ở cuối `use-cases.md`. **Từ mục này trở đi dùng mã mới**; các mục nhật ký phía dưới dùng mã cũ.
- **Mã**: UC-01 → UC-40 (đánh số lại), UC-09 & UC-20 (mới), UC-30 & UC-39 (tách)
- **File**: `analysis/use-cases.md` (viết lại), `analysis/actors.md` (viết lại), `analysis/scenario.md` (toàn bộ mã UC, bảng mục 3), `analysis/scenario-review.md` (ghi chú mã cũ), `docs/decisions/002-visual-paradigm-diagrams.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: **40 (5 nhóm)**, chưa phân công

## 2026-10-25 16:20 — Mai Văn Khai + Claude — Chốt Q-45, Q-49: hoàn tất kịch bản

- **Nội dung**:
  - Email duy nhất **trong từng tổ chức**; cùng email có tài khoản ở nhiều tổ chức thì chọn tổ chức khi đăng nhập.
  - Giữ: hủy yêu cầu đang chờ, đặt nhiều ngày cùng lúc, hạn chót đơn bổ sung 60 phút.
  - Bỏ: chỉ số vận hành của NCC (kể cả khỏi bộ sắp xếp tìm kiếm và căn cứ xử lý vi phạm), thông tin dị ứng / đánh dấu chay của món.
  - Kịch bản không còn nhãn [ĐX] nào.
- **Mã**: Q-45 (đã chốt), Q-49 (đã chốt) · UC-03, UC-04, UC-05, UC-06, UC-07, UC-09, UC-30
- **File**: `analysis/scenario.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: 36 (nháp) · **Kịch bản hoàn tất, sẵn sàng đặc tả UC**

## 2026-10-25 16:11 — Mai Văn Khai + Claude — Chốt nhóm B (trừ Q-45)

- **Nội dung**:
  - Vòng đời đơn mới: `CLOSED` → `DELIVERING` → `DELIVERED` (ghi giờ giao thực tế) → `COMPLETED`; bỏ `RECEIVED`.
  - Ngày phục vụ lồng nhau: thực đơn phục vụ ⊆ ca ⊆ hợp đồng.
  - NCC tự quản lý danh mục nguyên liệu; phiếu tổng hợp tự quy đổi đơn vị.
  - Thông báo qua 2 kênh: email và trong hệ thống.
  - Mã số thuế duy nhất.
  - Nhân viên luôn không thấy giá.
  - Ca 0 suất: chỉ thông báo, không tạo đơn.
  - Khiếu nại treo: không xử lý ở giai đoạn 1.
- **Mã**: Q-40 → Q-44 (đã chốt), Q-46 → Q-48 (đã chốt) · UC-01, UC-02, UC-09, UC-15, UC-16, UC-19 → UC-22, UC-24
- **File**: `analysis/scenario.md` (mục 4, GĐ1, GĐ2, GĐ4, GĐ7, GĐ10, GĐ11, mục 5), `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **49/51** · Còn: Q-45, Q-49

## 2026-10-25 15:52 — Mai Văn Khai + Claude — Chốt Q-39: báo cáo

- **Nội dung**:
  - Thêm **GĐ15 Báo cáo & thống kê**:
    - NCC: doanh thu, công nợ, thống kê món;
    - doanh nghiệp: chi phí, chi phí theo phòng ban / nhân viên, công nợ với NCC;
    - quản trị: dashboard tổng quan.
  - Báo cáo xem trên màn hình và xuất Excel.
  - Quy tắc: số liệu báo cáo khớp với bảng kê. Báo cáo chi phí theo nhân viên có thêm các dòng chênh lệch (suất bổ sung, giao nhận, hủy đột xuất).
  - Thêm module `report`.
- **Mã**: Q-39 (đã chốt) · UC-34, UC-35, UC-36 (mới)
- **File**: `analysis/scenario.md` (GĐ15, mục 3, mục 5), `analysis/use-cases.md`, `analysis/scenario-review.md`, `CLAUDE.md`, `design/architecture.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **41/51** · Còn: Q-40 → Q-49 · UC: 36 (nháp)

## 2026-10-25 15:42 — Mai Văn Khai + Claude — Chốt Q-35 → Q-38

- **Nội dung**:
  - Số suất min–max trong hợp đồng chỉ là thông tin tham khảo.
  - Thêm **khoản điều chỉnh** sang kỳ sau. Bảng kê Tuần/Tháng/Quý tạo trễ 1 ngày để chỉ gom các đơn đã qua hạn khiếu nại.
  - Thêm **hủy phục vụ đột xuất** (UC-33): đơn `CANCELLED` kèm số suất vẫn tính tiền.
  - Thêm chức năng **chép thực đơn tuần** sang hợp đồng khác.
  - Sửa số liệu bảng kê tháng 10 theo kết quả khiếu nại ngày 28/10 (48 → 45 suất), tổng mới **49.942.000đ**.
- **Mã**: Q-35 (đã chốt), Q-36 (đã chốt), Q-37 (đã chốt), Q-38 (đã chốt) · UC-12, UC-18, UC-23, UC-33 (mới)
- **File**: `analysis/scenario.md` (GĐ5, GĐ8, GĐ10, GĐ11, GĐ12, mục 3, mục 5), `analysis/use-cases.md`, `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **40/51** · Còn: Q-39 → Q-49 · UC: 33 (nháp)

## 2026-10-25 15:36 — Mai Văn Khai + Claude — Chốt Q-50, Q-51

- **Nội dung**:
  - Chốt vai trò Trưởng bộ phận: đặt hộ và xem danh sách phát suất cho phòng ban mình phụ trách.
  - Chốt quy tắc chống nhận hộ.
- **Mã**: Q-50 (đã chốt), Q-51 (đã chốt) · UC-31, UC-32
- **File**: `analysis/scenario.md` (GĐ9, GĐ11, mục 5), `analysis/actors.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **36/51** · Còn: Q-35 → Q-49

## 2026-10-25 15:34 — Mai Văn Khai + Claude — Bỏ bước đối chiếu người nhận tại quầy

- **Nội dung**: bỏ quy tắc "màn hình quầy hiện họ tên, mã NV, phòng ban để nhà ăn đối chiếu với người nhận", gồm cả đề xuất kèm ảnh đại diện. Bỏ bước đối chiếu trong luồng tra cứu và tick.
- **Mã**: Q-51 (sửa) · UC-32
- **File**: `analysis/scenario.md` (GĐ11, mục 5)
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 15:30 — Mai Văn Khai + Claude — Nhân viên không có tài khoản: tra cứu và tick

- **Nội dung**:
  - Làm rõ khác biệt giữa hồ sơ nhân viên và tài khoản đăng nhập: lượt đặt luôn gắn với hồ sơ.
  - Chỉ nhân viên có tài khoản mới có mã QR của lượt đặt.
  - Nhân viên không có tài khoản (đặt hộ, thử việc) xác nhận nhận suất bằng tra cứu mã NV / họ tên và tick tại quầy. Hệ thống ghi người tick.
  - Bỏ phương án phiếu in và QR trên thẻ nhân viên.
- **Mã**: Q-34 (đã chốt, sửa), Q-51 (sửa) · UC-32
- **File**: `analysis/scenario.md` (GĐ11, mục 5), `analysis/actors.md`, `analysis/glossary.md`, `analysis/use-cases.md`, `analysis/scenario-review.md`
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 15:16 — Mai Văn Khai + Claude — Đảo chiều QR: quầy quét mã của lượt đặt

- **Nội dung**:
  - Mỗi lượt đặt món có một mã QR riêng. Nhân viên hiện mã trên điện thoại; người không có tài khoản dùng phiếu in.
  - Quầy phát quét mã thì hệ thống tự đánh dấu đã nhận (xanh / đỏ / vàng).
  - Bỏ phương án QR cố định tại quầy.
  - Cập nhật quy tắc chống nhận hộ (Q-51): mã ngẫu nhiên có ký số, chỉ hợp lệ đúng ngày và ca, quét một lần, đối chiếu họ tên và mã NV.
- **Mã**: Q-34 (đã chốt, sửa), Q-51 (sửa, chờ xác nhận) · UC-32
- **File**: `analysis/scenario.md` (GĐ11, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-review.md`
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 14:58 — Mai Văn Khai + Claude — Nhận suất bằng QR, mở rộng đặt hộ

- **Nội dung**:
  - Đặt hộ cho nhân viên thử việc chưa có hồ sơ: tạo nhanh hồ sơ với mã NV tạm.
  - Đặt hộ khi nhân viên bận; đề xuất thêm vai trò Trưởng bộ phận (Q-50).
  - Nhân viên tự quét QR tại quầy để nhận suất: màn hình xanh / đỏ / vàng; người không có tài khoản thì được tick.
  - NCC xem danh sách phát suất để dán nhãn tên lên từng suất.
  - Đề xuất quy tắc chống nhận hộ (Q-51).
- **Mã**: Q-34 (đã chốt, mở rộng), Q-50, Q-51 (mới, chờ xác nhận) · UC-31, UC-32
- **File**: `analysis/scenario.md` (GĐ6, GĐ9, GĐ11, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 14:47 — Mai Văn Khai + Claude — Chốt vai trò, đặt hộ và phát suất

- **Nội dung**:
  - Doanh nghiệp có nhiều Admin, và Admin cũng đặt món được.
  - NCC có tài khoản nhân viên với 3 vai trò Quản lý / Bếp / Giao hàng, kèm ma trận quyền.
  - Email nhân viên không bắt buộc: công nhân không có email vẫn có hồ sơ để được đặt hộ.
  - Admin đặt hộ theo từng người (trên màn hình hoặc import Excel), hệ thống ghi người đặt.
  - Danh sách phát suất kèm xác nhận từng người đã nhận (tick, đề xuất thêm quét QR). Việc này không ảnh hưởng tiền phải trả.
- **Mã**: Q-33 (đã chốt), Q-34 (đã chốt) · UC-04 (mở rộng), UC-30, UC-31, UC-32 (mới)
- **File**: `analysis/scenario.md` (GĐ1, GĐ6, GĐ9, GĐ11, mục 3, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **34/49** · Còn: Q-35 → Q-49 · UC: 32 (nháp)

## 2026-10-25 14:28 — Mai Văn Khai + Claude — Chốt Q-30 → Q-32, rà soát toàn bộ kịch bản

- **Nội dung**:
  - Chốt Q-30, Q-31, Q-32.
  - Rà soát toàn bộ `scenario.md`, kết quả ở `analysis/scenario-review.md`:
    - 7 tính năng/quy trình còn thiếu (Q-33 → Q-39);
    - 9 quy tắc chưa rõ, đã có đề xuất (Q-40 → Q-48);
    - 5 giả định nhỏ (Q-49).
  - Thêm 7 NFR về rủi ro kỹ thuật (NFR-06 → NFR-12).
  - Dọn tài liệu: nhãn [ĐX] trên các mục đã chốt, tiêu đề GĐ3, thực đơn tuần chọn theo hợp đồng thay vì theo bếp.
- **Mã**: Q-30 (đã chốt), Q-31 (đã chốt), Q-32 (đã chốt), Q-33 → Q-49 (mới, mở) · NFR-06 → NFR-12
- **File**: `analysis/scenario.md`, `analysis/scenario-review.md` (mới), `analysis/nfr.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **32/49** · Còn: Q-33 → Q-49

## 2026-10-25 14:19 — Mai Văn Khai + Claude — Chốt nhóm Thanh toán & vi phạm

- **Nội dung**:
  - Bảng kê chỉ là bản tổng hợp, không cần A xác nhận lại. Trạng thái bảng kê còn `UNPAID`, `PARTIALLY_PAID`, `PAID`, `OVERDUE`.
  - Khiếu nại đơn: hai bên tự thống nhất số suất chấp nhận; nền tảng không phân xử tiền.
  - Thêm **yêu cầu hỗ trợ** (UC-29), trao đổi theo luồng tin nhắn với quản trị.
  - Xử lý vi phạm 3 mức do quản trị quyết định thủ công, gỡ được. Khi tạm khóa, hợp đồng đang hiệu lực vẫn vận hành.
  - Đưa 3 giả định nhỏ thành Q-30, Q-31, Q-32.
- **Mã**: Q-03 (đã chốt), Q-15 (đã chốt), Q-28 (đã chốt), Q-29 (đã chốt), Q-30 → Q-32 (giả định) · UC-06, UC-22, UC-23, UC-29 (mới)
- **File**: `analysis/scenario.md` (GĐ11–GĐ13, mục 3, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **29/32** · Còn: Q-30, Q-31, Q-32 · UC: 29 (nháp)

## 2026-10-24 17:35 — Mai Văn Khai + Claude — Chốt nhóm Hợp đồng

- **Nội dung**:
  - Hợp đồng tạo từ mẫu: Phần A dữ liệu có cấu trúc, gồm thêm người đại diện, loại bữa, số ngày báo trước khi chấm dứt; Phần B là 10 điều khoản văn bản sửa được. PDF không in bảng giá.
  - Gia hạn thủ công bằng phụ lục. Hết hạn thì quan hệ hợp tác vẫn còn, có thể lập hợp đồng mới.
  - Chấm dứt trước hạn: thỏa thuận hoặc đơn phương có báo trước; thêm trạng thái `TERMINATING`.
- **Mã**: Q-02 (đã chốt), Q-04 (đã chốt) · UC-12, UC-13, UC-14
- **File**: `analysis/scenario.md` (GĐ5, GĐ14, mục 5), `analysis/glossary.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **25/27** · Còn: Q-03, Q-15

## 2026-10-24 17:20 — Mai Văn Khai + Claude — Chốt kết nối hai chiều, bỏ thời hạn

- **Nội dung**:
  - Chốt phương án kết nối hai chiều.
  - Bỏ mọi mốc thời hạn của lời mời, yêu cầu kết nối và link đăng ký (trước đây 7 ngày, 14 ngày, 30 ngày). Thay trạng thái `EXPIRED` bằng `CANCELLED`: bên gửi được hủy yêu cầu đang chờ.
- **Mã**: Q-27 (đã chốt) · UC-08, UC-25, UC-28
- **File**: `analysis/scenario.md` (GĐ3, mục 5), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **23/27** · Còn: Q-02, Q-03, Q-04, Q-15

## 2026-10-24 17:10 — Mai Văn Khai + Claude — Đề xuất kết nối hai chiều (Q-27)

- **Nội dung**:
  - Thay phương án "NCC gửi bảng giá trực tiếp" bằng **kết nối hai chiều**: NCC được mời doanh nghiệp kết nối (nhập MST và email, có thể kèm bảng giá).
  - Doanh nghiệp chưa có tài khoản thì nhận link đăng ký. Luôn cần bên kia chấp nhận; có quy tắc chống spam.
  - Thêm UC-28.
- **Mã**: Q-27 (đề xuất, chờ xác nhận) · UC-28 (mới), UC-25, UC-01, UC-10
- **File**: `analysis/scenario.md` (GĐ3, mục 3, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **22/27** · UC: 28 (nháp)

## 2026-10-24 16:55 — Mai Văn Khai + Claude — Rút gọn lời mời, ATTP tùy chọn

- **Nội dung**:
  - Lời mời hợp tác chỉ còn là form liên hệ ngắn (thông tin DN, người liên hệ, yêu cầu kèm theo, lời nhắn). Bỏ các trường địa chỉ giao, số suất, ca, ngân sách, ngày bắt đầu. Doanh nghiệp cũng có thể gọi điện trực tiếp.
  - Giấy ATTP là file đính kèm tùy chọn, chỉ tăng uy tín. Bỏ quy tắc tự ẩn NCC khi giấy hết hạn. Xác minh NCC dựa trên MST và đăng ký kinh doanh.
  - Đề xuất mới: NCC gửi bảng giá trực tiếp cho doanh nghiệp khi không có lời mời (Q-27).
  - Gỡ dòng tham chiếu tới file UC-10/UC-11 chưa tồn tại.
- **Mã**: Q-05 (đã chốt), Q-07 (đã chốt, sửa), Q-16 (đã chốt, sửa), Q-26 (đã chốt, mới), Q-27 (mới) · UC-02, UC-05, UC-08, UC-10, UC-25
- **File**: `analysis/scenario.md` (GĐ1–GĐ3, GĐ5, GĐ13, mục 5), `analysis/question-bank.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **22/27** · Còn: Q-02, Q-03, Q-04, Q-15, Q-27

## 2026-10-24 16:39 — Mai Văn Khai + Claude — Chốt nhóm Đăng ký & tìm kiếm

- **Nội dung**:
  - Hồ sơ NCC công khai có 2 mức (thẻ kết quả, hồ sơ chi tiết), công khai gói mẫu kèm giá tham khảo.
  - NCC phải được xác minh mới hiện trên trang tìm kiếm; bổ sung bộ lọc tìm kiếm.
  - NCC chấp nhận hoặc từ chối lời mời trên hệ thống.
  - Thêm quy tắc ghi nhật ký tiến độ.
- **Mã**: Q-01 (đã chốt), Q-07 (đã chốt), Q-08 (đã chốt) · UC-02, UC-05, UC-07, UC-25, UC-26
- **File**: `analysis/scenario.md` (GĐ1–GĐ3, mục 5), `docs/STATUS.md`, `CLAUDE.md`, `docs/progress.md`
- **Tiến độ**: Q đã chốt **20/25** · Còn: Q-02, Q-03, Q-04, Q-05, Q-15 · UC: 27 (nháp, chưa đặc tả)

## 2026-10-24 16:00 — Mai Văn Khai + Claude — Mốc ban đầu (tổng hợp các phiên trước)

- **Nội dung**:
  - Dựng cấu trúc repo 3 giai đoạn, workflow `/start` · `/handoff` · `/elicit`.
  - ADR-001 Multi-tenant SaaS, ADR-002 Visual Paradigm.
  - Kịch bản hoàn chỉnh `analysis/scenario.md` (14 giai đoạn).
  - Đã chốt: bảng giá theo gói và cơ cấu cam kết; địa chỉ giao và chu kỳ thanh toán nằm trong hợp đồng; phụ lục hợp đồng; đơn bổ sung suất ăn; ngày không phục vụ.
- **Mã**: Q-06, Q-09 → Q-14, Q-16 → Q-25 (đã chốt)
- **Tiến độ**: Q đã chốt **17/25** · UC: 27 (nháp)
