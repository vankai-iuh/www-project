# Thiết kế đợt 9 (phần UC-21, UC-42): Kết thúc hợp đồng, hợp tác và khóa doanh nghiệp

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho phần còn lại của đợt 9 (`sitemap-va-phan-quyen.md` mục 5.2), chế độ một phiên. Viết ngày 26/11/2026 theo đặc tả UC-21 (BR-21.1 đến BR-21.12, G-28), UC-42 (BR-42.1 đến BR-42.8, G-26, G-27), Q-32, Q-66 đến Q-69, Q-71, Q-73, Q-75, Q-94. Trạng thái: **Đã xác nhận** (Mai Văn Khai, 26/11/2026, gồm các đề xuất ở mục 9). Chia hai lượt: **9b** UC-21 (lớn, kèm 4 dòng backlog), **9c** UC-42 (nhỏ), mỗi lượt một phiên. Phần UC-41 ở `dot-9-tai-khoan-thong-bao.md`.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Thay đổi | Nguồn |
|---|---|---|---|---|
| Chi tiết hợp đồng (doanh nghiệp) | `/company/contracts/:id` | Admin doanh nghiệp | Thêm khung "Chấm dứt hợp đồng" | UC-21 bước 1 đến 5, luồng 3a đến 3c, 6a, 1b, 1c |
| Chi tiết hợp đồng (nhà cung cấp) | `/supplier/contracts/:id` | Nhà cung cấp | Như trên | Như trên |
| Danh sách hợp đồng hai bên | `/company/contracts`, `/supplier/contracts` | Như trên | Nhãn "Sắp chấm dứt", "Đã chấm dứt", "Hết hạn" (thêm vào `status-badge.tsx` nếu chưa có) | BR-21.6 |
| Chi tiết đối tác | `/company/partners/:id`, `/supplier/customers/:id` | Admin doanh nghiệp, nhà cung cấp | Nút "Kết thúc quan hệ hợp tác"; quan hệ `ENDED` hiện nhãn "Đã kết thúc", ẩn các nút tạo mới | Luồng 1d |
| Danh sách doanh nghiệp | `/admin/companies` | Quản trị nền tảng | Trang mới (thay trang chờ `todo`) | UC-42 bước 1, 2 |
| Chi tiết doanh nghiệp | `/admin/companies/:id` | Quản trị nền tảng | Trang mới | UC-42 bước 3 đến 7, luồng 3a |

## 2. Khung "Chấm dứt hợp đồng" trên trang chi tiết hợp đồng (lượt 9b)

Hiện ở cả hai bên, cùng một component (`termination-panel.tsx`), theo trạng thái:

- `ACTIVE`, không có yêu cầu đang mở: nút "Chấm dứt hợp đồng" mở hộp thoại gồm hai lựa chọn "Thỏa thuận" và "Đơn phương" (bước 2), dòng "Hợp đồng quy định báo trước <n> ngày. Ngày chấm dứt sớm nhất nếu đơn phương: <ngày>.", ô Ngày chấm dứt, ô Lý do (tối đa 1000 ký tự), nút "Gửi đề xuất" hoặc "Gửi thông báo" theo lựa chọn.
- `CONFIRMED`, không có yêu cầu đang mở: nút "Đề xuất hủy hợp đồng" mở hộp thoại chỉ có ô Lý do (luồng 1b).
- Có đề xuất đang mở (thỏa thuận hoặc hủy): thẻ "Đề xuất đang chờ" ghi bên đề xuất, loại, ngày chấm dứt (nếu có), lý do, thời điểm gửi. Bên còn lại thấy "Xác nhận" (hoặc "Xác nhận hủy") và "Từ chối" (hộp thoại nhập lý do); bên đề xuất thấy "Rút đề xuất".
- `TERMINATING`: dải cảnh báo đầu trang "Hợp đồng sẽ chấm dứt sau ngày <ngày chấm dứt>." (BR-21.6). Nếu chấm dứt do thông báo đơn phương và còn trước ngày chấm dứt, bên đã gửi thấy nút "Rút lại thông báo" (luồng 6a).
- Mục "Lịch sử yêu cầu chấm dứt": mọi yêu cầu đã gửi, mới nhất ở trên, kèm kết quả (Đã xác nhận, Bị từ chối kèm lý do, Đã rút, Có hiệu lực).
- `EXPIRED`, `TERMINATED`, `CANCELLED`: không có nút; chỉ có lịch sử.

Câu thông báo (đúng đặc tả; câu ghi "đề xuất" là đề xuất ở mục 9):

| Tình huống | Câu | Nguồn |
|---|---|---|
| Gửi thông báo đơn phương; xác nhận đề xuất thỏa thuận | "Hợp đồng <số hợp đồng> sẽ chấm dứt sau ngày <ngày chấm dứt>." | Bước 5, 3a.4 |
| Gửi đề xuất thỏa thuận | "Đã gửi đề xuất chấm dứt hợp đồng <số hợp đồng>." | Đề xuất |
| Gửi đề xuất hủy | "Đã gửi đề xuất hủy hợp đồng <số hợp đồng>." | Đề xuất |
| Xác nhận hủy | "Đã hủy hợp đồng <số hợp đồng>." | Dùng lại câu UC-18 1c.2 |
| Từ chối đề xuất | "Đã từ chối đề xuất." | Đề xuất |
| Rút đề xuất | "Đã rút đề xuất." | Đề xuất |
| Rút lại thông báo đơn phương | "Đã rút lại thông báo chấm dứt. Hợp đồng <số hợp đồng> tiếp tục hiệu lực." | Đề xuất |
| Thiếu lý do chấm dứt | "Vui lòng nhập lý do chấm dứt." | 4.1 |
| Thiếu lý do hủy | "Vui lòng nhập lý do hủy." | Dùng lại câu UC-18 1c.2.1 |
| Thiếu lý do từ chối | "Vui lòng nhập lý do từ chối." | Dùng lại câu UC-19 3a.2.1 |
| Lý do quá 1000 ký tự | "Lý do tối đa 1000 ký tự." | Đề xuất |
| Ngày chấm dứt sai | "Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (<ngày kết thúc>)." | 4.2 |
| Đơn phương chưa đủ ngày báo trước | "Hợp đồng quy định báo trước <n> ngày. Ngày chấm dứt sớm nhất là <ngày>." | 4.3 |
| Đã có yêu cầu đang mở, hoặc hợp đồng đã `TERMINATING` | "Hợp đồng đang có một yêu cầu chấm dứt chưa xử lý. Bạn chỉ gửi được yêu cầu khác khi yêu cầu đó đã được rút hoặc bị từ chối." | 4.4 |
| Xác nhận khi ngày đề xuất không còn từ ngày mai | "Ngày chấm dứt đề xuất đã qua. Bên đề xuất cần rút và gửi đề xuất mới." | 3a.4.1 |
| Xác nhận hủy khi hợp đồng đã `ACTIVE` | "Hợp đồng đã có hiệu lực nên không hủy được. Vui lòng dùng chức năng chấm dứt hợp đồng." | 1b.4.1 |
| Trạng thái đổi giữa chừng (yêu cầu đã được xử lý) | Câu `STATE_CHANGED` đang dùng ở UC-17, UC-18 | Dùng lại |

## 3. Tác vụ theo lịch và hệ quả lên đặt món, chốt đơn, bảng kê (lượt 9b)

- Thêm cột `contract.termination_date`. Ngày phục vụ cuối của hợp đồng là `termination_date` nếu có, không thì `end_date` (`Contract.lastServiceDate()`). `ContractRules.coversServiceDate` dùng ngày này, nên từ lúc `TERMINATING` không khởi tạo thực đơn tuần, không mở ca, không đặt món cho ngày sau ngày chấm dứt (BR-21.7); bỏ `shortcut` hiện có trong `ContractRules`.
- `transitionScheduled` (quét mỗi phút, chạy bù, NFR-06) thêm: `TERMINATING` quá ngày chấm dứt thì `TERMINATED`; `ACTIVE` còn từ 1 đến 30 ngày tới ngày kết thúc và chưa nhắc thì gửi email nhắc hai bên, ghi `contract.expiry_reminded_at` (BR-21.1). Khi chuyển `EXPIRED`, `TERMINATED`: hủy lượt đặt `PLACED` có ngày phục vụ sau ngày phục vụ cuối, báo từng nhân viên, báo hai bên (BR-21.7, BR-32.12). Khi `CANCELLED` theo luồng 1b: hủy mọi lượt đặt `PLACED` của hợp đồng.
- `OrderCloseService.close`: ngày của ca không còn trong thời hạn (`coversServiceDate` sai, vd hợp đồng đã hủy, hoặc ca đóng trước 00:00 của ngày sau ngày chấm dứt) thì không tạo đơn, hủy lượt đặt `PLACED` của ca và báo nhân viên (backlog 7c `OrderCloseService.close`).
- Bảng kê (UC-22): ngày cuối của kỳ cuối là ngày phục vụ cuối (`StatementService.lastDay`) (BR-21.8).

## 4. Kết thúc quan hệ hợp tác (luồng 1d, lượt 9b)

- Nút "Kết thúc quan hệ hợp tác" trên trang chi tiết đối tác, hộp xác nhận "Kết thúc quan hệ hợp tác với <tên>? Bảng giá đang chờ xác nhận sẽ bị hủy; lịch sử vẫn được giữ." Thành công: "Đã kết thúc quan hệ hợp tác với <tên>." (đề xuất); còn hợp đồng chưa kết thúc: câu 1d.2.1.
- Quan hệ `ENDED`: bảng giá `PENDING` chuyển `CANCELLED` (BR-16.9); bảng giá nháp giữ nguyên nhưng không gửi được; đối tác rời danh sách "Đang hợp tác", trang chi tiết vẫn mở được qua liên kết cũ (lịch sử) với nhãn "Đã kết thúc".

## 5. Khóa và mở khóa doanh nghiệp (UC-42, lượt 9c)

- `/admin/companies`: bảng tên pháp lý, mã số thuế, ngày kích hoạt, trạng thái; ô tìm theo tên hoặc mã số thuế, lọc trạng thái; trên điện thoại hiện dạng thẻ.
- `/admin/companies/:id`: thông tin doanh nghiệp, danh sách Admin (họ tên, email, trạng thái), hợp đồng chưa kết thúc (số, nhà cung cấp, trạng thái), lịch sử khóa và mở khóa (thời điểm, người thực hiện, trạng thái mới, lý do). Nút "Khóa doanh nghiệp" hoặc "Mở khóa" mở hộp thoại nhập lý do.
- Khóa (bước 6, 7): kiểm lý do (6.1 "Vui lòng nhập lý do khóa."), kiểm hợp đồng chưa kết thúc từ `DRAFT` tới `TERMINATING` (6.2), rồi `company.status = DISABLED`, thu hồi refresh token của mọi tài khoản thuộc doanh nghiệp, lời mời `SENT`, `VIEWED` chuyển `CANCELLED`, ghi `company_lock_log`, gửi email kèm lý do cho mọi Admin đang hoạt động (chỉ email, BR-42.3). Thông báo: "Đã khóa doanh nghiệp <tên doanh nghiệp>."
- Mở khóa (luồng 3a): kiểm lý do (3a.2.1 "Vui lòng nhập lý do mở khóa."), mã số thuế đã thuộc doanh nghiệp khác đang hoạt động thì 3a.2.2; rồi `ACTIVE`, ghi lịch sử, gửi email, "Đã mở khóa doanh nghiệp <tên doanh nghiệp>." Trạng thái từng tài khoản không đổi khi khóa nên mở khóa tự trả về như trước (BR-42.6).
- Thẻ "Doanh nghiệp đang bị khóa" trên trang tổng quan của quản trị (sitemap mục 6).

## 6. Ngoài phạm vi

| Việc | Ghi chú |
|---|---|
| Gia hạn bằng phụ lục (UC-20) | Giai đoạn 2 (BR-21.1) |
| Chấm dứt do nền tảng vô hiệu hóa nhà cung cấp (UC-08) | Giai đoạn 2 (BR-21.12) |
| Khóa doanh nghiệp đang có hợp đồng | Giai đoạn 2 (BR-42.2) |
| Dải cảnh báo "Sắp chấm dứt" trên trang thực đơn tuần, khung thực đơn | Đề xuất 7: chỉ trên trang hợp đồng và nhãn ở danh sách |
| Nhật ký thao tác (NFR-09) riêng | Lịch sử yêu cầu chấm dứt và `company_lock_log` là nhật ký của hai UC này |

## 7. Ma trận kiểm thử

Mã ca `T9-xx` ghi trong `@DisplayName` của test backend hoặc tên test Vitest, Playwright. Loại: B tích hợp backend, V Vitest, E Playwright, R responsive. UC-41 đã dùng T9-01 đến T9-16, T9-70, T9-73.

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T9-20 | Doanh nghiệp gửi thông báo đơn phương đủ ngày báo trước | B, E | 200 câu bước 5; hợp đồng `TERMINATING`, `termination_date` đúng; nhà cung cấp nhận thông báo; trang hiện dải cảnh báo |
| T9-21 | Đơn phương sớm hơn ngày báo trước | B, V | 400 câu 4.3 với ngày sớm nhất đúng |
| T9-22 | Thiếu lý do; lý do quá 1000 ký tự | B, V | 400 câu 4.1; câu lý do quá dài |
| T9-23 | Ngày chấm dứt là hôm nay; bằng hoặc sau ngày kết thúc | B, V | 400 câu 4.2 |
| T9-24 | Gửi yêu cầu khi đã có đề xuất mở, hoặc khi đã `TERMINATING` | B | 409 câu 4.4 |
| T9-25 | Nhà cung cấp gửi đề xuất thỏa thuận (không xét ngày báo trước) | B, E | 200 câu đề xuất; hợp đồng vẫn `ACTIVE`; doanh nghiệp nhận thông báo |
| T9-26 | Bên còn lại xác nhận đề xuất | B, E | `TERMINATING` với ngày đã đề xuất; bên đề xuất nhận thông báo |
| T9-27 | Xác nhận khi ngày đề xuất không còn từ ngày mai | B | 409 câu 3a.4.1 |
| T9-28 | Bên còn lại từ chối (có lý do; thiếu lý do) | B, E | Đề xuất `REJECTED`, hợp đồng `ACTIVE`, bên đề xuất nhận thông báo; thiếu lý do 400 |
| T9-29 | Bên đề xuất rút đề xuất; bên còn lại gọi rút | B | Đề xuất `WITHDRAWN`; bên còn lại gọi thì 404 hoặc 409 |
| T9-30 | Bên đề xuất tự xác nhận hoặc từ chối đề xuất của mình | B | 409 |
| T9-31 | Rút lại thông báo đơn phương trước ngày chấm dứt | B, E | Hợp đồng về `ACTIVE`, `termination_date` rỗng, bên kia nhận thông báo |
| T9-32 | Rút lại khi đã qua ngày chấm dứt hoặc bởi bên kia | B | 409 hoặc 404 |
| T9-33 | Tác vụ: `TERMINATING` sang `TERMINATED` từ ngày sau ngày chấm dứt; chạy lại không đổi thêm | B | Trạng thái đúng; lượt đặt `PLACED` sau ngày chấm dứt `CANCELLED`, nhân viên nhận thông báo; đơn đã chốt giữ nguyên |
| T9-34 | Từ lúc `TERMINATING`: đặt món, mở ca cho ngày sau ngày chấm dứt | B | Không có món trong thực đơn nhân viên; ca không mở |
| T9-35 | Ca đóng trước 00:00 ngày sau ngày chấm dứt, cho ngày sau ngày chấm dứt; hợp đồng `CANCELLED` còn lượt đặt | B | Không tạo đơn; lượt đặt `CANCELLED` (backlog 7c) |
| T9-36 | Nhắc 30 ngày: còn 30 ngày; còn 10 ngày khi chưa nhắc (chạy bù); đã nhắc thì không nhắc lại | B | Email hai bên một lần, `expiry_reminded_at` có giá trị |
| T9-37 | Hết hạn: `ACTIVE` quá ngày kết thúc | B | `EXPIRED`, hai bên nhận thông báo, lượt đặt sau ngày kết thúc bị hủy |
| T9-38 | Đề xuất hủy hợp đồng `CONFIRMED`, bên kia xác nhận | B, E | `CANCELLED`; mọi lượt đặt `PLACED` hủy; hai bên nhận thông báo |
| T9-39 | Đề xuất hủy, bên kia từ chối; xác nhận hủy khi đã `ACTIVE` | B | `CONFIRMED` giữ nguyên; 409 câu 1b.4.1 |
| T9-40 | Đề xuất hủy khi hợp đồng `ACTIVE`; đề xuất chấm dứt khi `CONFIRMED` | B | 409 `STATE_CHANGED` |
| T9-41 | Bảng kê kỳ cuối của hợp đồng `TERMINATED` dùng ngày chấm dứt làm ngày cuối kỳ | B | Kỳ cuối kết thúc ở ngày chấm dứt |
| T9-42 | Kết thúc quan hệ khi không còn hợp đồng chưa kết thúc | B, E | `ENDED`; bảng giá `PENDING` `CANCELLED`; bên kia nhận thông báo; đối tác rời danh sách |
| T9-43 | Kết thúc quan hệ khi còn hợp đồng `SENT` hoặc `TERMINATING` | B | 409 câu 1d.2.1 có danh sách số hợp đồng |
| T9-44 | Sửa bảng giá nháp khi quan hệ đã `ENDED` | B | 409 (backlog đợt 5 `lockedDraft`) |
| T9-45 | Gửi lại lời mời sau khi `ENDED` | B | Gửi được (BR-13.3) |
| T9-50 | Quản trị xem danh sách, tìm theo tên, theo mã số thuế | B, E | Đúng kết quả |
| T9-51 | Khóa doanh nghiệp không có hợp đồng chưa kết thúc | B, E | `DISABLED`; refresh token bị thu hồi; lời mời `SENT`, `VIEWED` `CANCELLED`; lịch sử có dòng; email cho Admin đang hoạt động, không có thông báo trong hệ thống |
| T9-52 | Khóa khi thiếu lý do | B, V | 400 câu 6.1 |
| T9-53 | Khóa khi còn hợp đồng chưa kết thúc | B | 409 câu 6.2 có số lượng và danh sách |
| T9-54 | Tài khoản của doanh nghiệp bị khóa đăng nhập; access token còn hạn gọi API | B | 403 câu `ORG_LOCKED`; 401 hoặc 403 ở yêu cầu kế tiếp |
| T9-55 | Mở khóa | B, E | `ACTIVE`; tài khoản đã vô hiệu hóa trước đó vẫn `DISABLED`, tài khoản khác đăng nhập lại được; lời mời không khôi phục |
| T9-56 | Mở khóa thiếu lý do; mã số thuế đã thuộc doanh nghiệp khác đang hoạt động | B | 400 câu 3a.2.1; 409 câu 3a.2.2 |
| T9-57 | Đăng ký doanh nghiệp mới trùng mã số thuế của doanh nghiệp `DISABLED` | B | Đăng ký được (Q-75) |
| T9-58 | Khóa doanh nghiệp đã khóa; mở khóa doanh nghiệp đang hoạt động | B | 409 `STATE_CHANGED` |
| T9-71 | Mọi endpoint mới của 9b: không token 401; nhân viên 403; doanh nghiệp, nhà cung cấp khác 404 | B | Đúng mã |
| T9-72 | Mọi endpoint mới của 9c: không token 401; Admin doanh nghiệp, nhà cung cấp 403; id không tồn tại 404 | B | Đúng mã |
| T9-74 | Ảnh trang chi tiết hợp đồng có khung chấm dứt, hộp thoại chấm dứt, `/admin/companies`, `/admin/companies/:id` ở 375 x 812 và 1280 x 800 | R | Không tràn ngang, nút bấm được |

## 8. Hợp đồng API

Đường dẫn của nhà cung cấp giống doanh nghiệp, thay `/api/company` bằng `/api/supplier`. Bên gọi suy ra từ vai trò; lọc theo `companyId` hoặc `supplierId` của `CurrentUser`.

| Phương thức | Đường dẫn | Ai gọi | Request | Response, lỗi |
|---|---|---|---|---|
| POST | `/api/company/contracts/{id}/termination-requests` | Admin doanh nghiệp, nhà cung cấp | `{ kind: AGREEMENT \| UNILATERAL \| CANCEL, reason, terminationDate? }` | 200 `ContractResult` (`{ contract, message }`). 400 T9-21 đến T9-23; 409 T9-24, T9-40; 404 |
| POST | `/api/company/contracts/{id}/termination-requests/{requestId}/accept` | Bên còn lại | | 200 `ContractResult`. 409 T9-27, T9-30, T9-39; 404 |
| POST | `/api/company/contracts/{id}/termination-requests/{requestId}/reject` | Bên còn lại | `{ reason }` | 200 `ContractResult`. 400 thiếu lý do; 409 |
| POST | `/api/company/contracts/{id}/termination-requests/{requestId}/withdraw` | Bên đã gửi | | 200 `ContractResult`. 409 T9-32 |
| POST | `/api/company/partners/{partnershipId}/end` | Admin doanh nghiệp, nhà cung cấp | | 200 `{ message }`. 409 T9-43; 404 |
| GET | `/api/admin/companies?q=&status=` | Quản trị nền tảng | | 200 `{ id, legalName, taxCode, activatedAt, status }[]` |
| GET | `/api/admin/companies/{id}` | Quản trị nền tảng | | 200 `{ company, admins[], openContracts[], lockLog[] }` |
| POST | `/api/admin/companies/{id}/lock` | Quản trị nền tảng | `{ reason }` | 200 `{ detail, message }`. 400 T9-52; 409 T9-53, T9-58 |
| POST | `/api/admin/companies/{id}/unlock` | Quản trị nền tảng | `{ reason }` | 200 `{ detail, message }`. 400, 409 T9-56, T9-58 |

`ContractDetail` thêm `terminationDate`, `lastServiceDate`, `earliestUnilateralDate` (ngày thông báo cộng số ngày báo trước, chỉ khi `ACTIVE`) và `terminationRequests: { id, kind, side: COMPANY \| SUPPLIER, mine, reason, terminationDate, status: OPEN \| ACCEPTED \| REJECTED \| WITHDRAWN, responseReason, createdAt, respondedAt }[]`. `PartnerDetail` đã có `status`.

Cơ sở dữ liệu (lượt 9b, V24):
- Bảng `contract_termination_request`: `id`, `contract_id` (FK), `kind` VARCHAR(20), `requested_by` VARCHAR(20) (`COMPANY`, `SUPPLIER`), `requested_by_account_id` (FK `user_account`), `reason` TEXT NOT NULL, `termination_date` DATE, `status` VARCHAR(20), `response_reason` TEXT, `responded_by_account_id` (FK), `created_at`, `responded_at` TIMESTAMPTZ; chỉ mục duy nhất một dòng `OPEN` mỗi hợp đồng (BR-21.5).
- `contract` thêm `termination_date` DATE, `expiry_reminded_at` TIMESTAMPTZ.
- Lượt 9c không đổi schema (`company_lock_log` đã có từ V1).

## 9. Đề xuất cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Lưu yêu cầu chấm dứt | Bảng riêng `contract_termination_request` cho cả thỏa thuận, đơn phương và hủy; hợp đồng giữ `termination_date` để mọi chỗ khác chỉ đọc một cột |
| 2 | Thông báo đơn phương | Lưu ngay ở trạng thái `ACCEPTED` (có hiệu lực); rút lại thì `WITHDRAWN`. Khi hợp đồng đã `TERMINATING`, không bên nào gửi được yêu cầu mới (câu 4.4) |
| 3 | Lượt đặt cho ngày sau ngày chấm dứt đã có trước khi có ngày chấm dứt | Giữ tới lúc chuyển `TERMINATED` như bước 7, nên rút lại thông báo thì còn nguyên; ca của những ngày đó không mở, và nếu ca đóng trước 00:00 ngày sau ngày chấm dứt thì chốt đơn hủy lượt đặt thay vì tạo đơn |
| 4 | Nhắc 30 ngày (BR-21.1) | Gửi một lần khi hợp đồng `ACTIVE` còn từ 1 đến 30 ngày, kể cả chạy bù khi lỡ ngày; `TERMINATING` không nhắc |
| 5 | Câu thông báo chưa có trong đặc tả | Dùng các câu ghi "Đề xuất" ở mục 2 và mục 4; bổ sung vào `uc-specs.md` UC-21 sau khi xác nhận |
| 6 | Bảng giá nháp khi quan hệ `ENDED` | Giữ nguyên, không sửa và không gửi được (sửa luôn dòng backlog `lockedDraft`) |
| 7 | Dải cảnh báo "Sắp chấm dứt" | Trên trang chi tiết hợp đồng của hai bên; danh sách hợp đồng hiện nhãn trạng thái |
| 8 | Email khi khóa doanh nghiệp | Gửi Admin đang hoạt động của doanh nghiệp, chỉ email (không vào chuông vì họ không đăng nhập được) |
| 9 | Dòng backlog làm kèm lượt 9b | `OrderCloseService.close` không kiểm hợp đồng (7c); `lockedDraft` khi quan hệ kết thúc (5); `ContractService.confirm` lưu file scan trước khi kiểm trạng thái (5). `PriceListService.confirm`, `reject` không cần sửa vì kết thúc quan hệ đã hủy bảng giá `PENDING` |

## 10. Ghi chú khi làm lượt 9b (26/11/2026)

- V24 thêm `contract.termination_date`, `contract.expiry_reminded_at` và bảng `contract_termination_request` (chỉ mục duy nhất một dòng `OPEN` mỗi hợp đồng). `design/database/schema.sql` sinh từ mô hình nên khóa ngoại tới tài khoản tên `user_account_id`; migration dùng hai cột `requested_by_account_id`, `responded_by_account_id`.
- Khác mục 8: `terminationRequests` không có `mine`; giao diện so `side` với bên đang xem. Hai controller `CompanyTerminationController`, `SupplierTerminationController` gọi chung `TerminationService`.
- `ContractRules.coversServiceDate` tính tới ngày phục vụ cuối; thêm `servesDate` cho chốt đơn: nhận cả hợp đồng vừa `EXPIRED`, `TERMINATED` để tác vụ chạy bù sau 00:00 vẫn chốt ca của ngày phục vụ cuối, còn hợp đồng `CANCELLED` hoặc ngày sau ngày chấm dứt thì hủy lượt đặt thay vì tạo đơn.
- Thông báo của UC-21 dùng mẫu email chung `menu-notice` (lớp `ContractNotices`), liên kết tới trang hợp đồng hoặc trang đối tác nên cũng vào chuông. Nhân viên có lượt bị hủy nhận một email liệt kê các lượt (`BookingCancellation`).
- Đề xuất 9: `ContractService.confirm` không cần sửa vì `FileStorage.save` đã tự xóa file khi giao dịch rollback, và hợp đồng `SENT` chặn kết thúc quan hệ nên không cần kiểm lại quan hệ hợp tác.
- Kiểm tra: backend 364/364 (thêm `TerminationTests` 17 test, T9-41 trong `StatementTests`, T9-45 trong `InvitationTests`); `tsc`, lint, Vitest 138/138 (thêm `termination-rules.test.ts`), build đạt; Playwright toàn bộ 120 đạt, 2 bỏ qua có chủ đích (thêm `termination.spec.ts` 3 kịch bản, chạy ở hai cỡ màn hình); đã xem ảnh hộp thoại chấm dứt và trang hợp đồng `TERMINATING` ở 375 x 812 và 1280 x 800.

## 11. Ghi chú khi làm lượt 9c (26/11/2026)

- Khác mục 8: bảng `company` chưa lưu thời điểm kích hoạt nên thêm V25 `company.activated_at` (ghi khi kích hoạt đăng ký, UC-01 bước 7). Doanh nghiệp có từ trước lấy gần đúng thời điểm tạo bản đăng ký của Admin; dòng không suy ra được thì danh sách hiện "Chưa có".
- `GET /api/admin/companies/{id}` trả thêm `address`, `workforceSize` cho khối "Thông tin doanh nghiệp". DTO nằm trong `AdminCompanyDtos` với tên record riêng (`AdminCompanyRow`, `AdminCompanyDetail`, `CompanyAdminRow`, `OpenContractRow`, `LockLogRow`) để springdoc không gộp schema trùng tên (backlog đợt 5).
- Danh sách Admin gồm mọi Admin kể cả đã vô hiệu hóa; email khóa, mở khóa chỉ gửi Admin đang hoạt động (đề xuất 8). Mẫu email `company-lock-changed` không có liên kết nên không vào chuông.
- Kiểm hợp đồng chưa kết thúc tính cả bản nháp chưa gửi (`ContractRules.UNFINISHED`), đúng BR-42.2. Lập hợp đồng (UC-18) không khóa dòng doanh nghiệp nên hợp đồng tạo đúng lúc khóa có thể lọt; ghi `shortcut` trong `CompanyLockService` và backlog.
- Câu lệnh cập nhật hàng loạt (`cancelAll` của lời mời) xóa bộ nhớ đệm của phiên JPA, nên service đọc lại doanh nghiệp trước khi đổi trạng thái. JPQL của Hibernate tự thêm `escape ''` cho `like`, nên câu tìm ghi rõ `escape '\\'` để ký tự `_`, `%` trong từ khóa được so như chữ.
- Frontend: `features/account` không được import `features/contract` (quy tắc lint), nên trang truyền nhãn trạng thái hợp đồng vào `CompanyDetailView`. Bỏ hàm `todo` và trang chờ `RoleHomePage` vì không còn route nào chưa làm. Ô "Doanh nghiệp đang bị khóa" trên trang tổng quan mở danh sách đã lọc `?status=DISABLED`.
- Kiểm tra: xem `docs/progress.md` mục lượt 9c.
