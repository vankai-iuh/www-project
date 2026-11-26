# Bảng thuật ngữ

> Dùng thống nhất trong đặc tả, thiết kế và code. Cột **Tên trong code** là tên entity/bảng/biến chuẩn; khi đổi tên phải sửa ở đây trước.

| Thuật ngữ | Tên trong code | Định nghĩa |
|---|---|---|
| Doanh nghiệp | `Company` | Công ty khách hàng, đặt suất ăn cho nhân viên Trạng thái `ACTIVE` / `DISABLED`; quản trị nền tảng khóa, mở khóa (UC-42, Q-61). |
| Nhân viên | `Employee` | Người thuộc doanh nghiệp, đặt món trong ca |
| Nhà cung cấp (NCC) | `Supplier` | Đơn vị cung cấp suất ăn công nghiệp |
| Lần gửi xác minh | `VerificationSubmission` | Một lần NCC gửi hồ sơ xác minh: `SUBMITTED` / `NEEDS_INFO` / `RESUBMITTED` / `VERIFIED` (Q-85); NCC vẫn `PENDING_VERIFICATION` cho tới khi được duyệt (Q-65). Lưu người xử lý (quản trị nền tảng) và thời điểm xử lý (BR-06.4) |
| Lịch sử khóa doanh nghiệp | `CompanyLockLog` | Một lần quản trị nền tảng khóa hoặc mở khóa doanh nghiệp: trạng thái mới (`DISABLED` khi khóa, `ACTIVE` khi mở khóa), người thực hiện, thời điểm, lý do (UC-42, BR-42.3, BR-42.8, G-26) |
| Bếp | `Kitchen` | Điểm chế biến của NCC (vd B01) Giai đoạn 1 mỗi NCC đúng một bếp, lưu dạng danh sách; nhiều bếp **Giai đoạn 2** (Q-63). |
| Lời mời hợp tác | `Invitation` | Yêu cầu hợp tác do doanh nghiệp gửi NCC qua email |
| Yêu cầu kết nối | `ConnectionRequest` | NCC mời doanh nghiệp kết nối (có thể kèm bảng giá, link đăng ký nếu DN chưa có tài khoản) **Giai đoạn 2** (ADR-006). |
| Quan hệ hợp tác | `Partnership` | Hình thành khi bên nhận chấp nhận lời mời (DN→NCC) hoặc yêu cầu kết nối (NCC→DN); điều kiện để gửi bảng giá/hợp đồng Trạng thái `ACTIVE` / `ENDED`; một bên kết thúc khi không còn hợp đồng chưa kết thúc (Q-66). |
| Ngân hàng món ăn | `Dish` | Danh mục món của NCC, mỗi món có mã do hệ thống cấp (vd M00001, Q-91) và thuộc một hoặc nhiều nhóm món (Q-58) |
| Nhóm món | `DishCategory` | Danh mục phân loại món do NCC tự quản lý (bộ mặc định: Món mặn, Món chay, Cơm, Canh, Canh chay, Xào, Xào chay, Tráng miệng). Liên kết nhiều–nhiều với `Dish`. Dùng để lọc món khi điền dòng thực đơn tuần (Q-58). Trước Q-58 tài liệu gọi khái niệm này là "loại món" |
| Loại món | `PortionDishGroup.role` (`MAIN` / `SIDE`) | Vai trò của một nhóm món trong phần: Món chính hoặc Món phụ (Q-58). Không quyết định việc chọn món; dùng để hiển thị, ghi dòng đơn theo món chính và ẩn phần khi không còn món chính (Q-74). Trước Q-58 tài liệu gọi là "nhóm Món chính / Món phụ" |
| Định lượng | `DishIngredient` | Nguyên liệu và khối lượng cho 1 phần của một món **Giai đoạn 2** (Q-42, cập nhật 13/11/2026). |
| Nguyên liệu | `Ingredient` | Danh mục nguyên liệu của NCC (tên, đơn vị tính), dùng cho định lượng **Giai đoạn 2** (Q-42). |
| Bảng giá | `PriceList` | Bảng giá theo **gói suất**, có **phiên bản**, chỉ có hiệu lực khi doanh nghiệp xác nhận; áp theo ngày phục vụ; gói trong mỗi phiên bản là bản chép riêng kèm cơ cấu suất (Q-84) |
| Gói suất | `MealPackage` | Một dòng của bảng giá (vd G00001 Suất thường): **cơ cấu suất** + đơn giá (đã gồm vận chuyển). Có gói mẫu của NCC và gói trong từng phiên bản bảng giá. Gói mẫu (UC-28) chỉ gồm mã, tên và cơ cấu suất; giá mẫu nằm ở bảng giá mẫu |
| Bảng giá mẫu | `TemplatePriceList` | Mỗi NCC một bảng: các gói mẫu kèm **giá mẫu**; không phiên bản, không cần xác nhận. Nguồn của giá tham khảo trên hồ sơ công khai và của phiên bản 1 bảng giá riêng (UC-16, S-02) |
| Cơ cấu suất (cơ cấu cam kết) | `Portion`, `PortionDishGroup` (nối nhiều–nhiều với `DishStructureItem`) thuộc `MealPackage` | Cấu trúc chi tiết NCC cam kết cho một gói, khai **một lần trong gói** (Q-53); thực đơn phục vụ và thực đơn tuần dùng lại, không khai lại |
| Hợp đồng | `Contract` | Chỉ ở trạng thái *Hiệu lực* sau khi doanh nghiệp xác nhận trên hệ thống A xác nhận khi chưa tới ngày bắt đầu thì ở `CONFIRMED` (chờ hiệu lực), hủy theo thỏa thuận thì `CANCELLED` (Q-68); NCC cũng hủy được bản nháp hoặc hợp đồng bị từ chối, và thu hồi được hợp đồng đã gửi về nháp (Q-78). Hợp đồng kế tiếp của cùng cặp lập được khi hợp đồng cũ còn hiệu lực, thời hạn không giao nhau (Q-67). |
| Ca ăn | `MealShift` | Sáng / trưa / chiều / tối, có giờ mở và đóng đặt món. Mỗi ngày và ca có cờ `OPENED` do tác vụ mở ca đặt (NFR-06) |
| Khung thực đơn | `MenuSetup` | Cấu hình phục vụ NCC làm cho một hợp đồng: ca → thực đơn phục vụ (gắn gói) → món mặc định; thực đơn tuần chép từ đây |
| Thực đơn phục vụ | `ServingMenu` | Gói suất ăn trong ca, gắn 1 gói của bảng giá, có ngày áp dụng trong tuần (vd Suất cải thiện chỉ T6) và món mặc định cho từng cơ cấu món. CaterSoft gọi là "điểm dự trù" |
| Ca ăn – ngày phục vụ | (tính toán) | Ca không lưu ngày phục vụ; ngày phục vụ của ca = hợp ngày áp dụng của các thực đơn phục vụ (Q-52) |
| Cơ cấu phần | `Portion` | Một "phần" của suất (vd Phần mặn, Phần chay), thuộc một gói suất |
| Yêu cầu nhóm món | `PortionDishGroup` | Một nhóm món trong cơ cấu phần, gồm: nhóm món (`DishCategory`, không lặp trong phần), loại món (Món chính / Món phụ; đúng 1 Món chính mỗi phần), số lượng chọn (`selection_quantity`, có ở mọi nhóm, không rỗng, mặc định 1, 1 ≤ n ≤ số cơ cấu món; nhỏ hơn thì chọn từ 1 tới n, bằng thì đi kèm cả nhóm; Q-74) và danh sách cơ cấu món (Q-58). CaterSoft gọi là "yêu cầu nhóm món" |
| Cơ cấu món (danh mục) | `DishStructureItem` | Mục trong danh mục cơ cấu món của NCC (vd "Món mặn 1", "Canh 1"), thuộc đúng một nhóm món, có tên hiển thị; không xóa khi đã dùng, không tái sử dụng (Q-58) |
| Cơ cấu món trong phần (dòng) | quan hệ `PortionDishGroup` với `DishStructureItem` (không có class riêng; bảng nối `portion_item` trong ERD) | Một cơ cấu món được đưa vào một yêu cầu nhóm món của gói; mỗi dòng là một dòng trên thực đơn tuần, chỉ nhận món thuộc nhóm món của nó. Nhận diện qua các bản chép bằng cặp (mã gói, `DishStructureItem`) (Q-58). Tài liệu cũ gọi là "slot" |
| Thực đơn tuần | `WeeklyMenu` | Chép khung cấu trúc từ thiết lập sang tuần mới, sau đó điền món vào từng dòng (cơ cấu món) |
| Đặt món | `MealRegistration` | Lượt đăng ký suất của một nhân viên trong một ca (khác `Order` là đơn gộp của cả doanh nghiệp); ghi `placedBy` (tự đặt / đặt hộ) và trạng thái nhận suất |
| Đặt hộ | `MealRegistration` (placedBy ≠ nhân viên) | Admin DN đặt thay cho nhân viên trước giờ đóng ca **Giai đoạn 2** (ADR-006). |
| Danh sách phát suất | `PickupList` | Danh sách theo phòng ban sau khi chốt; NCC dùng để dán nhãn; xác nhận từng người đã nhận **Giai đoạn 2** (ADR-006). |
| Mã nhận suất | `PickupCode` | Mã QR riêng của mỗi lượt đặt (mã ngẫu nhiên có ký số), chỉ nhân viên có tài khoản mới có; quầy phát quét thì tự đánh dấu đã nhận. Người không có tài khoản: tra cứu và tick **Giai đoạn 2** (ADR-006). |
| Hồ sơ nhân viên vs tài khoản | `Employee` vs `CompanyUserAccount` | Mọi nhân viên đều có hồ sơ (lượt đặt gắn với hồ sơ); tài khoản đăng nhập là `CompanyUserAccount` (lớp con của `UserAccount`), vai trò `COMPANY_ADMIN` hoặc `EMPLOYEE`. Giai đoạn 1 mọi nhân viên đều có email và tài khoản (ADR-006). |
| Admin NCC | `SupplierUserAccount` (lớp con của `UserAccount`, vai trò `MANAGER`) | Giai đoạn 1: tài khoản duy nhất của NCC, do người đăng ký NCC tạo; làm mọi chức năng phía NCC (ADR-006). Về sau thêm tài khoản nhân viên NCC vai trò Bếp, Giao hàng cùng lớp này (giai đoạn 2, UC-05, Q-33). |
| Phòng ban | `Department` | Danh mục phòng ban của một doanh nghiệp; mỗi nhân viên thuộc một phòng ban, mặc định "Chưa phân loại" (BR-01.9, BR-04.10); dùng từ Giai đoạn 1. Về sau gán Trưởng bộ phận cho phòng ban (Q-50). |
| Tài khoản | `UserAccount` (trừu tượng) | Phần chung của mọi tài khoản đăng nhập: email, mật khẩu, họ tên, số điện thoại, trạng thái. Mỗi loại tác nhân là một lớp con; ERD lưu chung một bảng `user_account`, cột `account_type` cho biết lớp con (DS-04). |
| Tài khoản doanh nghiệp | `CompanyUserAccount` | Tài khoản của Admin doanh nghiệp hoặc nhân viên, gắn đúng một hồ sơ `Employee`; vai trò `COMPANY_ADMIN` / `EMPLOYEE` (ADR-006). |
| Tài khoản quản trị nền tảng | `PlatformAdminAccount` | Tài khoản của Quản trị nền tảng: xác minh NCC, khóa / mở khóa doanh nghiệp (`analysis/actors.md`). |
| Tổ chức | `Organization` (trừu tượng) | Phần chung của doanh nghiệp và NCC (tenant, ADR-001): tên pháp lý, mã số thuế. ERD không có bảng riêng; cột chép xuống `company` và `supplier`. |
| Tỉnh/Thành phố | `Province` | Danh mục 34 Tỉnh/Thành phố sau sáp nhập (từ 1/7/2025), nạp sẵn cùng danh mục Phường/Xã (BR-01.2). |
| Phường/Xã | `Ward` | Danh mục Phường/Xã của hệ thống (dữ liệu khởi tạo sẵn), thuộc một Tỉnh/Thành phố; dùng cho khu vực giao của NCC và trong mỗi địa chỉ (BR-11.2, BR-18.5). |
| Địa chỉ | `Address` | Số nhà và đường kèm Phường/Xã; mỗi địa chỉ thuộc đúng một chủ: công ty, bếp hoặc điểm giao của hợp đồng (BR-01.2, BR-11.8, BR-18.5). |
| Loại bữa | `MealType` | Danh mục hệ thống: Sáng, Trưa, Chiều, Tối, kèm giờ mở, đóng, giao mặc định (BR-26.2, BR-26.10). |
| Phạm vi hợp đồng theo loại bữa | `ContractScope` | Một dòng phạm vi của hợp đồng: loại bữa, các thứ phục vụ, số suất dự kiến tối thiểu và tối đa (BR-18.7, Q-78). |
| Phiên bản bảng giá | `PriceListVersion` | Một phiên bản của bảng giá giữa một doanh nghiệp và một NCC, có trạng thái và ngày hiệu lực (BR-16.2, Q-77). |
| Gói trong phiên bản bảng giá | `PriceListPackage` | Một gói suất kèm đơn giá trong một phiên bản bảng giá (BR-16.3, BR-16.11). |
| Dòng bảng giá mẫu | `TemplatePriceItem` | Giá mẫu của một gói suất mẫu trong bảng giá mẫu của NCC (BR-16.10). |
| Món mặc định | `DefaultDish` (Association Class của `ServingMenu` với `DishStructureItem`) | Món NCC chọn sẵn cho một cơ cấu món của thực đơn phục vụ, dùng khi khởi tạo thực đơn tuần (BR-27.5). |
| Ngày và ca | `ShiftDay` | Một ca ăn trong một ngày phục vụ cụ thể của thực đơn tuần; giữ cờ đã mở ca, đã chốt đơn (NFR-06, NFR-07). |
| Ô thực đơn tuần | `MenuCell` | Một dòng (cơ cấu món) của một gói trong một ngày và ca của thực đơn tuần, nhận một món (BR-29.2, BR-29.12). |
| Dòng đơn | `OrderLine` | Một dòng của đơn hàng theo gói, phần, món, lưu bản sao tên và đơn giá tại thời điểm chốt cùng số suất đặt, giao, nhận (BR-34.6, BR-34.8). Hai loại dòng: dòng suất `PORTION` theo gói và phần, mang đơn giá, số giao, số nhận; dòng món `DISH` chỉ có số phần của từng món. Đơn hoàn thành ghi bên hoàn thành: doanh nghiệp xác nhận (`COMPANY`) hoặc nhà cung cấp hoàn thành khi quá hạn (`SUPPLIER`). |
| Nhân viên NCC | `SupplierStaff` | Tài khoản của NCC với vai trò Quản lý / Bếp / Giao hàng **Giai đoạn 2** (ADR-006). |
| Giờ giao thực tế | `Order.deliveredAt` | Lúc tài xế bấm Đã giao; dùng tính tỷ lệ đúng giờ và mốc 2 giờ để F đánh dấu hoàn thành |
| Đơn hàng | `Order` (bảng `meal_order`) | Gom các lượt đặt món của một doanh nghiệp trong một ca/ngày **theo từng hợp đồng (NCC)** khi chốt; lưu cố định đơn giá. Loại: `REGULAR` / `SUPPLEMENTARY`. Mã đơn dạng <số hợp đồng>-<yyyyMMdd>-<số thứ tự trong ngày> (Q-92); dòng đơn lưu bản sao tên gói, phần, món (Q-81) |
| Đơn bổ sung | `Order` (type `SUPPLEMENTARY`) | Admin DN lập sau khi ca chốt để thêm suất; NCC phải chấp nhận **Giai đoạn 2** (ADR-006). |
| Chốt đơn | `OrderClosing` | Khóa đặt món khi đóng ca và chốt số lượng |
| Phiếu tổng hợp sản xuất | `ProductionSummary` | Số phần từng món và nguyên liệu cần (số phần × định lượng) **Giai đoạn 2** (ADR-006). |
| Giao nhận | `Delivery` | NCC giao, HR doanh nghiệp nhận và xác nhận số lượng |
| Phiếu giao nhận | `DeliveryNote` | Số suất giao và số suất thực nhận theo gói/phần |
| Mẫu hợp đồng | `ContractTemplate` | Mẫu mặc định của nền tảng hoặc mẫu riêng của NCC; Phần A dữ liệu + Phần B điều khoản văn bản |
| Phụ lục hợp đồng | `ContractAppendix` | Thay đổi địa chỉ giao, chu kỳ thanh toán, gia hạn khi HĐ đang hiệu lực; A phải xác nhận |
| Địa chỉ giao hàng | `DeliveryAddress` | Thuộc hợp đồng; Tỉnh/TP → Phường/Xã (2 cấp), người nhận, ghi chú |
| Kỳ thanh toán | `BillingPeriod` | Ngày / Tuần / Tháng / Quý theo hợp đồng |
| Bảng kê thanh toán | `Statement` | Số bảng kê dạng BK-<năm>-<5 chữ số> theo dãy của NCC, cấp khi gửi (Q-93). F lập cho một kỳ đã kết thúc, ở trạng thái Nháp rồi gửi cho A; chu kỳ Ngày do hệ thống tự lập cho từng đơn. Tổng hợp giá trị các đơn `COMPLETED` có ngày phục vụ trong kỳ (không cần A xác nhận lại); hạn thanh toán ghi trên bảng kê, sửa được khi còn Nháp; F ghi nhận đã thu; lần thu sau hạn gắn nhãn "Trễ hạn" (Q-94). |
| Khiếu nại đơn | `OrderDispute` | A đề nghị số suất chấp nhận khác; hai bên tự thống nhất |
| Yêu cầu hỗ trợ | `SupportTicket` | Doanh nghiệp/NCC gửi lên nền tảng; trao đổi theo luồng tin nhắn; căn cứ xử lý vi phạm |
| Xử lý vi phạm | `SupplierSanction` | Cảnh báo / tạm khóa / vô hiệu hóa NCC, có lý do và lịch sử |
| Khoản điều chỉnh | `StatementAdjustment` | Chênh lệch (âm/dương) phát sinh sau khi bảng kê đã tạo, cộng vào bảng kê kỳ sau |
| Hủy phục vụ đột xuất | `ServiceCancellation` | Hủy ca sau giờ mở đặt món, hai bên xác nhận; có thể kèm số suất vẫn tính tiền |
| Thanh toán | `Payment` | Phiếu thanh toán (lần thu) của bảng kê (trả ngoài hệ thống), mã phiếu dạng PM-<năm>-<5 chữ số> theo dãy của NCC; Chuyển khoản trả bằng mã VietQR, chế độ demo có nút mô phỏng (Q-93); một bảng kê có thể có nhiều lần thu. Admin doanh nghiệp tạo phiếu ở `PENDING` (chờ NCC xác nhận); NCC xác nhận đã thu thì chuyển `RECORDED` (Q-87); ghi nhầm thì NCC hủy, lần thu chuyển `VOIDED` và không tính vào số đã thu (Q-82). Mỗi lần thu ghi một phương thức thanh toán của NCC (Q-87) |
| Phương thức thanh toán | `PaymentMethod` | Cách NCC nhận tiền, do NCC khai trong mục thanh toán: Tiền mặt (`CASH`) hoặc Chuyển khoản (`BANK_TRANSFER`) kèm ngân hàng, số tài khoản, chủ tài khoản. Không ghi trong hợp đồng, để hai bên đổi cách trả linh động (vd ngân hàng bị lỗi); ngưng dùng thì chuyển `INACTIVE`; đã dùng cho lần thu thì không sửa thông tin tài khoản (Q-87) |
| Hàng đợi thông báo | `NotificationOutbox` | Thông báo ghi trong cùng giao dịch nghiệp vụ, khóa chống trùng (sự kiện, đối tượng, người nhận); tác vụ riêng gửi email, thử lại tối đa 5 lần (Q-71, NFR-13) Email có liên kết tới một trang của ứng dụng đồng thời là **thông báo trong hệ thống** (chuông, đánh dấu đã đọc, UC-41). |
