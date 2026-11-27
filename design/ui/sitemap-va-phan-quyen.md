# Sitemap và ma trận phân quyền màn hình

> Danh sách màn hình của giai đoạn 1 (26 UC, ADR-006), ai được vào màn hình nào, và thứ tự xây dựng. Viết ngày 19/11/2026 theo `analysis/use-cases.md`, đặc tả trong `analysis/uc/uc-specs.md`, `docs/development-plan.md` và các đường dẫn đã có trong `development/frontend`. Trạng thái: Mai Văn Khai xác nhận ngày 19/11/2026 (danh sách màn hình, thứ tự xây dựng, menu và thanh tab dưới cùng trên điện thoại). Đường dẫn (route) là đề xuất; khi làm từng UC, bản thiết kế `design/ui/UC-xx-*.md` của UC đó là nơi chốt chi tiết.

## 1. Vai trò

| Vai trò | Mã quyền (backend) | Ai | Trang chủ sau đăng nhập |
|---|---|---|---|
| Khách | (chưa đăng nhập) | Người chưa có tài khoản hoặc chưa đăng nhập | Trang tìm nhà cung cấp `/suppliers` |
| Nhân viên | `EMPLOYEE` | Nhân viên doanh nghiệp | `/employee/menu` |
| Admin doanh nghiệp | `COMPANY_ADMIN` và `EMPLOYEE` | Người quản lý của doanh nghiệp; đồng thời là nhân viên nên đặt món được (BR-01.5) | `/company` |
| Nhà cung cấp | `SUPPLIER_ADMIN` | Tài khoản Admin NCC duy nhất của mỗi nhà cung cấp (ADR-006) | `/supplier` |
| Quản trị nền tảng | `PLATFORM_ADMIN` | Người vận hành nền tảng | `/admin` |

Bộ hẹn giờ (chốt đơn UC-34, đánh dấu bảng kê quá hạn UC-22, chuyển trạng thái UC-17, UC-19, UC-21) là tác nhân hệ thống, không có màn hình.

## 2. Sitemap

Mỗi vùng có bố cục riêng: vùng công khai nền đen (`he-thong-giao-dien.md` mục 5); bốn vùng sau đăng nhập có thanh đầu trang đen và menu theo vai trò.

```text
Công khai (Khách)
  /                               Trang chủ giới thiệu (cong-thong-tin-khach.md) [đã làm]
  /for-companies, /for-suppliers  Trang giới thiệu cho doanh nghiệp, nhà cung cấp [đã làm]
  /login                          Đăng nhập (UC-03)                      [đã làm]
  /forgot-password                Quên mật khẩu (UC-41)                  [giữ chỗ]
  /reset-password?token=          Đặt lại mật khẩu (UC-41)
  /register                       Chọn loại đăng ký (UC-01, UC-02)        [đã làm]
  /register/company               Đăng ký doanh nghiệp (UC-01)           [đã làm]
  /register/supplier              Đăng ký nhà cung cấp (UC-02)           [đã làm]
  /activate?token=                Kích hoạt tài khoản (UC-01, UC-02)     [đã làm]
  /set-password?token=            Đặt mật khẩu lần đầu cho nhân viên (UC-04)
  /suppliers                      Tìm nhà cung cấp (UC-12)
  /suppliers/:id                  Hồ sơ công khai nhà cung cấp (UC-12)

Nhân viên (/employee), Admin doanh nghiệp cũng vào được
  /employee/menu                  Thực đơn và đặt món (UC-32)            [đã làm]

Admin doanh nghiệp (/company)
  /company                        Trang chủ: việc cần làm                [giữ chỗ]
  /company/employees              Nhân viên, phòng ban (UC-04)
  /company/suppliers              Tìm nhà cung cấp, mời hợp tác (UC-12, UC-13)
  /company/suppliers/:id          Hồ sơ nhà cung cấp, nút "Mời hợp tác" (UC-12, UC-13)
  /company/invitations            Lời mời đã gửi (UC-13)
  /company/partners               Nhà cung cấp đang hợp tác (UC-21 kết thúc hợp tác)
  /company/price-lists/:id        Xem, xác nhận, từ chối bảng giá (UC-17)
  /company/contracts              Hợp đồng (UC-19, UC-21)
  /company/contracts/:id          Xác nhận hợp đồng, đính kèm bản scan, chấm dứt (UC-19, UC-21)
  /company/orders                 Đơn hàng theo ngày, xác nhận nhận hàng (UC-38)  [đã làm]
  /company/orders/:id             Chi tiết đơn, nhập số thực nhận (UC-38)  [đã làm]
  /company/statements             Bảng kê, sổ đối soát (UC-22)
  /company/statements/:id         Chi tiết bảng kê, tạo phiếu thanh toán (UC-22)

Nhà cung cấp (/supplier)
  /supplier                       Trang chủ: việc cần làm                [giữ chỗ]
  /supplier/profile               Hồ sơ công khai, trạng thái xác minh (UC-11, UC-02)  [đã làm]
  /supplier/dishes                Ngân hàng món, nhóm món (UC-25)  [đã làm]
  /supplier/packages              Gói suất mẫu, cơ cấu suất (UC-28)
  /supplier/packages/:id          Sửa gói suất (UC-28)
  /supplier/invitations           Lời mời nhận được (UC-14)
  /supplier/customers             Doanh nghiệp đang hợp tác (UC-21 kết thúc hợp tác)
  /supplier/price-lists/:id       Lập, sửa, gửi bảng giá (UC-16)
  /supplier/contracts             Hợp đồng (UC-18, UC-21)
  /supplier/contracts/:id         Lập, gửi, thu hồi, chấm dứt hợp đồng (UC-18, UC-21)
  /supplier/contracts/:id/setup   Ca ăn và thực đơn phục vụ của hợp đồng (UC-26, UC-27)
  /supplier/weekly-menus/:id      Lập và công bố thực đơn tuần (UC-29)
  /supplier/orders                Đơn theo ngày (UC-37)  [đã làm]
  /supplier/orders/:id            Phiếu giao nhận, trang cho điện thoại (UC-37)  [đã làm]
  /supplier/statements            Bảng kê, lập bảng kê, ghi nhận thu (UC-22)
  /supplier/statements/:id        Chi tiết bảng kê, xác nhận phiếu, hủy lần thu (UC-22)
  /supplier/payment-methods       Phương thức thanh toán (UC-22 luồng 5b)

Quản trị nền tảng (/admin)
  /admin                          Trang tổng quan quản trị (admin-dashboard.md)        [đã làm, dữ liệu minh họa]
  /admin/supplier-verifications   Danh sách chờ xác minh (UC-06)          [đã làm]
  /admin/supplier-verifications/:id  Xem giấy tờ, xác minh, yêu cầu bổ sung (UC-06)  [đã làm]
  /admin/companies                Danh sách doanh nghiệp (UC-42)
  /admin/companies/:id            Khóa, mở khóa, lịch sử khóa (UC-42)
  /admin/portal-content           Nội dung trang giới thiệu (ngoài UC, cong-thong-tin-khach.md mục 10) [đã làm]

Mọi vai trò đã đăng nhập
  /account                        Tài khoản cá nhân, đổi mật khẩu (UC-41)
  /notifications                  Thông báo (UC-41)
```

Ghi chú:

- `/meal-types` và `/admin/meal-types/new` trong `development/frontend` là trang mẫu để kiểm khung kỹ thuật, không thuộc UC nào (quản lý danh mục loại bữa là UC-09, giai đoạn 2); bỏ khi có trang thật.
- Chốt đơn (UC-34) không có màn hình; kết quả hiện ở `/company/orders` và `/supplier/orders`.
- Đường dẫn chứa id (`/:id`) luôn được backend kiểm quyền sở hữu: id của tổ chức khác thì trả 404 (mục 4).

## 3. Ma trận phân quyền màn hình

Ký hiệu: **Thao tác** là xem và làm các hành động của UC trên màn hình; **Xem** là chỉ xem; ô trống là không được vào (frontend chuyển về trang chủ của vai trò, backend trả 403).

| Màn hình | UC | Khách | Nhân viên | Admin DN | NCC | Quản trị |
|---|---|---|---|---|---|---|
| Đăng nhập, quên mật khẩu, đặt lại mật khẩu | UC-03, UC-41 | Thao tác | | | | |
| Đăng ký doanh nghiệp, kích hoạt | UC-01 | Thao tác | | | | |
| Đăng ký nhà cung cấp | UC-02 | Thao tác | | | | |
| Đặt mật khẩu lần đầu (link trong email) | UC-04 | Thao tác | | | | |
| Tìm nhà cung cấp, hồ sơ công khai | UC-12 | Xem | | Xem (kèm "Mời hợp tác") | | |
| Tài khoản cá nhân, thông báo | UC-41 | | Thao tác | Thao tác | Thao tác | Thao tác |
| Thực đơn và đặt món | UC-32 | | Thao tác (không thấy giá, BR-32.2) | Thao tác (như nhân viên) | | |
| Trang chủ doanh nghiệp | | | | Xem | | |
| Nhân viên, phòng ban | UC-04 | | | Thao tác | | |
| Lời mời đã gửi | UC-13 | | | Thao tác | | |
| Nhà cung cấp đang hợp tác | UC-21 | | | Thao tác | | |
| Bảng giá (xác nhận, từ chối) | UC-17 | | | Thao tác | | |
| Hợp đồng (xác nhận, chấm dứt) | UC-19, UC-21 | | | Thao tác | | |
| Đơn hàng, xác nhận nhận hàng | UC-38 | | | Thao tác | | |
| Bảng kê, phiếu thanh toán, sổ đối soát | UC-22 | | | Thao tác | | |
| Trang chủ nhà cung cấp | | | | | Xem | |
| Hồ sơ công khai, trạng thái xác minh | UC-11, UC-02 | | | | Thao tác | |
| Ngân hàng món, nhóm món | UC-25 | | | | Thao tác | |
| Gói suất mẫu, cơ cấu suất | UC-28 | | | | Thao tác | |
| Lời mời nhận được | UC-14 | | | | Thao tác | |
| Doanh nghiệp đang hợp tác | UC-21 | | | | Thao tác | |
| Bảng giá (lập, gửi) | UC-16 | | | | Thao tác | |
| Hợp đồng (lập, gửi, thu hồi, chấm dứt) | UC-18, UC-21 | | | | Thao tác | |
| Ca ăn, thực đơn phục vụ | UC-26, UC-27 | | | | Thao tác | |
| Thực đơn tuần | UC-29 | | | | Thao tác | |
| Đơn theo ngày, giao hàng | UC-37 | | | | Thao tác | |
| Bảng kê, ghi nhận thu, phương thức thanh toán | UC-22 | | | | Thao tác | |
| Trang chủ quản trị | | | | | | Xem |
| Xác minh nhà cung cấp | UC-06 | | | | | Thao tác |
| Khóa, mở khóa doanh nghiệp | UC-42 | | | | | Thao tác |

Người đã đăng nhập mở trang công khai `/login`, `/register` thì được chuyển về trang chủ của mình (đã làm ở `/login`). Nhà cung cấp chưa xác minh (`PENDING_VERIFICATION`) vẫn đăng nhập được và dùng các màn hình chuẩn bị (hồ sơ, ngân hàng món, gói suất mẫu, bảng giá mẫu) nhưng chưa hiện trong tìm kiếm (BR-02.4).

## 4. Phạm vi dữ liệu trên mỗi màn hình

Quyền vào màn hình chưa đủ; mỗi màn hình chỉ hiện dữ liệu của tổ chức người dùng (ADR-001, NFR-10):

| Vai trò | Thấy dữ liệu nào |
|---|---|
| Nhân viên | Thực đơn đã công bố của các nhà cung cấp có hợp đồng đã xác nhận với doanh nghiệp mình; lượt đặt của chính mình; không thấy giá |
| Admin doanh nghiệp | Mọi dữ liệu giao dịch của doanh nghiệp mình với các nhà cung cấp hợp tác; hồ sơ công khai của mọi nhà cung cấp đã xác minh |
| Nhà cung cấp | Dữ liệu của chính mình và của các doanh nghiệp đang hoặc đã hợp tác, chỉ phần liên quan tới hợp tác đó |
| Quản trị nền tảng | Chỉ các màn hình quản trị đọc dữ liệu nhiều tổ chức (BR-03.9); không vào màn hình giao dịch của doanh nghiệp hay nhà cung cấp |

Kiểm tra bắt buộc cho mỗi API mới (quy tắc phát triển mục 4, Permission Test): không token trả 401; sai vai trò trả 403; id của tổ chức khác trả 404.

## 5. Thứ tự xây dựng màn hình

### 5.1. Có nên làm Admin Dashboard đầu tiên không

Không nên làm dashboard quản trị đầy đủ đầu tiên, vì ba lý do:

- Dashboard tổng quan nền tảng (thống kê, biểu đồ) là UC-10, thuộc giai đoạn 2 (ADR-006).
- Dashboard chỉ tổng hợp dữ liệu do các màn hình khác tạo ra; làm trước thì chỉ có số 0 và không kiểm thử được.
- Theo kế hoạch phát triển, mỗi giai đoạn phải chạy được trọn một đoạn kịch bản nghiệp vụ từ đầu tới cuối; màn hình làm trước phải tạo ra dữ liệu cho màn hình làm sau.

Thay vào đó, làm **khung trang chủ của cả bốn vai trò** ngay từ đầu (bố cục, menu, ô "việc cần làm" có trạng thái dữ liệu trống), rồi mỗi UC xong thì thêm ô của nó vào trang chủ. Trong các màn hình quản trị, **xác minh nhà cung cấp (UC-06) làm sớm** ở đợt 2, vì nhà cung cấp phải được xác minh mới hiện trong tìm kiếm (UC-12), mọi bước hợp tác sau đó phụ thuộc vào việc này.

### 5.2. Thứ tự đề xuất

Theo `docs/development-plan.md` (giai đoạn 1 đến 8) và chuỗi phụ thuộc dữ liệu của kịch bản:

| Đợt | Màn hình | Vai trò | Vì sao ở đợt này | Trạng thái |
|---|---|---|---|---|
| 0 | Khung bốn vùng: bố cục, menu theo vai trò, trang chủ có ô trống; trang tài khoản tối thiểu | Tất cả | Mọi màn hình sau gắn vào khung này; kiểm phân quyền chuyển trang ngay từ đầu | Xong (`khung-dieu-huong.md`) |
| 1 | Đăng nhập (UC-03); đăng ký doanh nghiệp, kích hoạt (UC-01) | Khách | Tạo ra tài khoản doanh nghiệp, điểm vào của mọi luồng | Xong |
| 2 | Đăng ký nhà cung cấp (UC-02); xác minh nhà cung cấp (UC-06); hồ sơ nhà cung cấp (UC-11) | Khách, Quản trị, NCC | Tạo ra nhà cung cấp đã xác minh, có hồ sơ đủ để tìm thấy | Xong (20/11/2026) |
| 3 | Ngân hàng món (UC-25); gói suất mẫu (UC-28) | NCC | Gói suất là đầu vào của bảng giá; làm song song với đợt 4 | Xong (UC-25, UC-28 xong 20/11/2026) |
| 4 | Tìm nhà cung cấp (UC-12); mời hợp tác (UC-13); phản hồi lời mời (UC-14); nhân viên (UC-04) | Khách, Admin DN, NCC | Tạo quan hệ hợp tác; có nhân viên để đặt món ở đợt 7 | Xong (20/11/2026, `dot-4-hop-tac-nhan-vien.md`) |
| 5 | Bảng giá (UC-16, UC-17); hợp đồng (UC-18, UC-19) | NCC, Admin DN | Có bảng giá và hợp đồng hiệu lực mới thiết lập được thực đơn | Xong (25/11/2026, `dot-5-bang-gia-hop-dong.md`) |
| 6 | Ca ăn (UC-26); thực đơn phục vụ (UC-27); thực đơn tuần (UC-29) | NCC | Thực đơn tuần đã công bố mới mở được ca đặt món | Xong (25/11/2026, `dot-6-ca-an-thuc-don.md`) |
| 7 | Đặt món (UC-32, ưu tiên điện thoại); đơn theo ngày, giao hàng (UC-37); nhận hàng (UC-38) | Nhân viên, NCC, Admin DN | Luồng dùng hằng ngày; kiểm hiệu năng NFR-04 (bỏ qua trong đợt 7 theo yêu cầu) | Đã làm: 7a, 7b, 7c (25/11/2026, `dot-7-dat-mon-giao-nhan.md`); chờ `qa-reviewer`, `security-reviewer` |
| 8 | Bảng kê, phiếu thanh toán, phương thức thanh toán (UC-22) | Admin DN, NCC | Cần đơn đã hoàn thành ở đợt 7 | Xong (25/11/2026, `dot-8-bang-ke-thanh-toan.md`, lượt 8a, 8b); chờ kiểm tra độc lập |
| 9 | Tài khoản cá nhân và thông báo (UC-41); kết thúc hợp đồng, hợp tác (UC-21); khóa doanh nghiệp (UC-42) | Tất cả, Admin DN, NCC, Quản trị | Mức Should; làm khi các luồng Must đã chạy | Đang làm: UC-41 xong (25/11/2026, `dot-9-tai-khoan-thong-bao.md`, chờ xác nhận); UC-21 xong (26/11/2026, lượt 9b, `dot-9-ket-thuc-hop-dong-khoa-dn.md`); UC-42 xong (26/11/2026, lượt 9c) |
| 10 | Hoàn thiện trang chủ bốn vai trò: đủ ô "việc cần làm" từ các UC đã có | Tất cả | Gom dữ liệu thật của các đợt trước | Chưa làm |

### 5.3. Trang chủ từng vai trò (ô "việc cần làm")

Không phải UC riêng; mỗi ô lấy từ một UC và được thêm khi UC đó xong.

| Vai trò | Ô trên trang chủ | Từ UC | Đợt thêm |
|---|---|---|---|
| Quản trị nền tảng | Số hồ sơ chờ xác minh; doanh nghiệp đang bị khóa | UC-06, UC-42 | 2, 9 |
| Nhà cung cấp | Trạng thái xác minh; lời mời mới; bảng giá bị từ chối; hợp đồng chờ doanh nghiệp xác nhận; đơn hôm nay; bảng kê quá hạn | UC-02, UC-14, UC-16, UC-18, UC-37, UC-22 | 2, 4, 5, 7, 8 |
| Admin doanh nghiệp | Bảng giá, hợp đồng chờ xác nhận; đơn chờ nhận hôm nay; bảng kê chưa thanh toán; nhắc cập nhật mã nhân viên tạm `ADMIN-01` | UC-17, UC-19, UC-38, UC-22, UC-01 | 1, 5, 7, 8 |
| Nhân viên | Trang chủ chính là thực đơn (UC-32) | UC-32 | 7 |

## 6. Menu theo vai trò

| Vai trò | Mục menu (thứ tự) |
|---|---|
| Nhân viên | Thực đơn; Tài khoản |
| Admin doanh nghiệp | Tổng quan; Đặt món; Nhà cung cấp (tìm, lời mời, đang hợp tác); Hợp đồng và bảng giá; Đơn hàng; Thanh toán; Nhân viên; Tài khoản |
| Nhà cung cấp | Tổng quan; Đơn hàng; Thực đơn tuần; Khách hàng (lời mời, đang hợp tác); Hợp đồng và bảng giá; Món và gói suất; Thanh toán; Hồ sơ; Tài khoản |
| Quản trị nền tảng | Tổng quan; Xác minh nhà cung cấp; Doanh nghiệp; Tài khoản |

Trên máy tính menu nằm ở thanh đầu trang hoặc cột trái; trên điện thoại là thanh tab dưới cùng tối đa 5 mục (kiểu iOS), các mục còn lại gom vào "Thêm". Cách trình bày chốt trong bản thiết kế khung (đợt 0).

## 7. Đã xác nhận (19/11/2026)

1. Danh sách màn hình và đường dẫn ở mục 2.
2. Thứ tự xây dựng ở mục 5.2, gồm việc làm khung trang chủ bốn vai trò ở đợt 0 thay cho dashboard quản trị đầy đủ.
3. Menu theo vai trò ở mục 6 và thanh tab dưới cùng trên điện thoại.
