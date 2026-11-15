# Bảng thuật ngữ

> Dùng thống nhất trong đặc tả, thiết kế và code. Cột **Tên trong code** là tên entity/bảng/biến chuẩn; khi đổi tên phải sửa ở đây trước.

| Thuật ngữ | Tên trong code | Định nghĩa |
|---|---|---|
| Doanh nghiệp | `Company` | Công ty khách hàng, đặt suất ăn cho nhân viên Trạng thái `ACTIVE` / `DISABLED`; quản trị nền tảng khóa, mở khóa (UC-42, Q-61). |
| Nhân viên | `Employee` | Người thuộc doanh nghiệp, đặt món trong ca |
| Nhà cung cấp (NCC) | `Supplier` | Đơn vị cung cấp suất ăn công nghiệp |
| Lần gửi xác minh | `VerificationSubmission` | Một lần NCC gửi hồ sơ xác minh: `SUBMITTED` / `NEEDS_INFO` / `RESUBMITTED`; NCC vẫn `PENDING_VERIFICATION` cho tới khi được duyệt (Q-65) |
| Bếp | `Kitchen` | Điểm chế biến của NCC (vd B01) Giai đoạn 1 mỗi NCC đúng một bếp, lưu dạng danh sách; nhiều bếp **Giai đoạn 2** (Q-63). |
| Lời mời hợp tác | `Invitation` | Yêu cầu hợp tác do doanh nghiệp gửi NCC qua email |
| Yêu cầu kết nối | `ConnectionRequest` | NCC mời doanh nghiệp kết nối (có thể kèm bảng giá, link đăng ký nếu DN chưa có tài khoản) **Giai đoạn 2** (ADR-006). |
| Quan hệ hợp tác | `Partnership` | Hình thành khi bên nhận chấp nhận lời mời (DN→NCC) hoặc yêu cầu kết nối (NCC→DN); điều kiện để gửi bảng giá/hợp đồng Trạng thái `ACTIVE` / `ENDED`; một bên kết thúc khi không còn hợp đồng chưa kết thúc (Q-66). |
| Ngân hàng món ăn | `Dish` | Danh mục món của NCC, mỗi món có mã (vd M01) và thuộc một hoặc nhiều nhóm món (Q-58) |
| Nhóm món | `DishCategory` | Danh mục phân loại món do NCC tự quản lý (bộ mặc định: Món mặn, Món chay, Cơm, Canh, Canh chay, Xào, Xào chay, Tráng miệng). Liên kết nhiều–nhiều với `Dish`. Dùng để lọc món khi điền dòng thực đơn tuần (Q-58). Trước Q-58 tài liệu gọi khái niệm này là "loại món" |
| Loại món | `PortionDishGroup.role` (`MAIN` / `SIDE`) | Vai trò của một nhóm món trong phần: Món chính hoặc Món phụ (Q-58). Không quyết định việc chọn món; dùng để hiển thị, ghi dòng đơn theo món chính và ẩn phần khi không còn món chính (Q-74). Trước Q-58 tài liệu gọi là "nhóm Món chính / Món phụ" |
| Định lượng | `DishIngredient` | Nguyên liệu và khối lượng cho 1 phần của một món **Giai đoạn 2** (Q-42, cập nhật 13/11/2026). |
| Nguyên liệu | `Ingredient` | Danh mục nguyên liệu của NCC (tên, đơn vị tính), dùng cho định lượng **Giai đoạn 2** (Q-42). |
| Bảng giá | `PriceList` | Bảng giá theo **gói suất**, có **phiên bản**, chỉ có hiệu lực khi doanh nghiệp xác nhận; áp theo ngày phục vụ |
| Gói suất | `MealPackage` | Một dòng của bảng giá (vd G01 Suất thường): **cơ cấu suất** + đơn giá (đã gồm vận chuyển). Có gói mẫu của NCC và gói trong từng phiên bản bảng giá. Gói mẫu (UC-28) chỉ gồm mã, tên và cơ cấu suất; giá mẫu nằm ở bảng giá mẫu |
| Bảng giá mẫu | `TemplatePriceList` | Mỗi NCC một bảng: các gói mẫu kèm **giá mẫu**; không phiên bản, không cần xác nhận. Nguồn của giá tham khảo trên hồ sơ công khai và của phiên bản 1 bảng giá riêng (UC-16, S-02) |
| Cơ cấu suất (cơ cấu cam kết) | `Portion` → `PortionDishGroup` → `PortionItem` (tham chiếu `DishStructureItem`) thuộc `MealPackage` | Cấu trúc chi tiết NCC cam kết cho một gói, khai **một lần trong gói** (Q-53); thực đơn phục vụ và thực đơn tuần dùng lại, không khai lại |
| Hợp đồng | `Contract` | Chỉ ở trạng thái *Hiệu lực* sau khi doanh nghiệp xác nhận trên hệ thống A xác nhận khi chưa tới ngày bắt đầu thì ở `CONFIRMED` (chờ hiệu lực), hủy theo thỏa thuận thì `CANCELLED` (Q-68); NCC cũng hủy được bản nháp hoặc hợp đồng bị từ chối, và thu hồi được hợp đồng đã gửi về nháp (Q-78). Hợp đồng kế tiếp của cùng cặp lập được khi hợp đồng cũ còn hiệu lực, thời hạn không giao nhau (Q-67). |
| Ca ăn | `MealShift` | Sáng / trưa / chiều / tối, có giờ mở và đóng đặt món. Mỗi ngày và ca có cờ `OPENED` do tác vụ mở ca đặt (NFR-06) |
| Khung thực đơn | `MenuSetup` | Cấu hình phục vụ NCC làm cho một hợp đồng: ca → thực đơn phục vụ (gắn gói) → món mặc định; thực đơn tuần chép từ đây |
| Thực đơn phục vụ | `ServingMenu` | Gói suất ăn trong ca, gắn 1 gói của bảng giá, có ngày áp dụng trong tuần (vd Suất cải thiện chỉ T6) và món mặc định cho từng cơ cấu món. CaterSoft gọi là "điểm dự trù" |
| Ca ăn – ngày phục vụ | (tính toán) | Ca không lưu ngày phục vụ; ngày phục vụ của ca = hợp ngày áp dụng của các thực đơn phục vụ (Q-52) |
| Cơ cấu phần | `Portion` | Một "phần" của suất (vd Phần mặn, Phần chay), thuộc một gói suất |
| Yêu cầu nhóm món | `PortionDishGroup` | Một nhóm món trong cơ cấu phần, gồm: nhóm món (`DishCategory`, không lặp trong phần), loại món (Món chính / Món phụ; đúng 1 Món chính mỗi phần), số lượng chọn (`selection_quantity`, có ở mọi nhóm, không rỗng, mặc định 1, 1 ≤ n ≤ số cơ cấu món; nhỏ hơn thì chọn từ 1 tới n, bằng thì đi kèm cả nhóm; Q-74) và danh sách cơ cấu món (Q-58). CaterSoft gọi là "yêu cầu nhóm món" |
| Cơ cấu món (danh mục) | `DishStructureItem` | Mục trong danh mục cơ cấu món của NCC (vd "Món mặn 1", "Canh 1"), thuộc đúng một nhóm món, có tên hiển thị; không xóa khi đã dùng, không tái sử dụng (Q-58) |
| Cơ cấu món trong phần (dòng) | `PortionItem` | Một cơ cấu món được đưa vào một yêu cầu nhóm món của gói; mỗi dòng là một dòng trên thực đơn tuần, chỉ nhận món thuộc nhóm món của nó. Nhận diện qua các bản chép bằng cặp (mã gói, `DishStructureItem`) (Q-58). Tài liệu cũ gọi là "slot" |
| Thực đơn tuần | `WeeklyMenu` | Chép khung cấu trúc từ thiết lập sang tuần mới, sau đó điền món vào từng dòng (cơ cấu món) |
| Đặt món | `MealRegistration` | Lượt đăng ký suất của một nhân viên trong một ca (khác `Order` là đơn gộp của cả doanh nghiệp); ghi `placedBy` (tự đặt / đặt hộ) và trạng thái nhận suất |
| Đặt hộ | `MealRegistration` (placedBy ≠ nhân viên) | Admin DN đặt thay cho nhân viên trước giờ đóng ca **Giai đoạn 2** (ADR-006). |
| Danh sách phát suất | `PickupList` | Danh sách theo phòng ban sau khi chốt; NCC dùng để dán nhãn; xác nhận từng người đã nhận **Giai đoạn 2** (ADR-006). |
| Mã nhận suất | `PickupCode` | Mã QR riêng của mỗi lượt đặt (mã ngẫu nhiên có ký số), chỉ nhân viên có tài khoản mới có; quầy phát quét thì tự đánh dấu đã nhận. Người không có tài khoản: tra cứu và tick **Giai đoạn 2** (ADR-006). |
| Hồ sơ nhân viên vs tài khoản | `Employee` vs `UserAccount` | Mọi nhân viên đều có hồ sơ (lượt đặt gắn với hồ sơ); tài khoản đăng nhập chỉ có khi nhân viên có email Giai đoạn 1 mọi nhân viên đều có email và tài khoản (ADR-006). |
| Admin NCC | `UserAccount` (vai trò `SUPPLIER_ADMIN`) | Tài khoản duy nhất của NCC ở giai đoạn 1, do người đăng ký NCC tạo; làm mọi chức năng phía NCC (ADR-006) |
| Nhân viên NCC | `SupplierStaff` | Tài khoản của NCC với vai trò Quản lý / Bếp / Giao hàng **Giai đoạn 2** (ADR-006). |
| Giờ giao thực tế | `Order.deliveredAt` | Lúc tài xế bấm Đã giao; dùng tính tỷ lệ đúng giờ và mốc 2 giờ để F đánh dấu hoàn thành |
| Đơn hàng | `Order` | Gom các lượt đặt món của một doanh nghiệp trong một ca/ngày **theo từng hợp đồng (NCC)** khi chốt; lưu cố định đơn giá. Loại: `REGULAR` / `SUPPLEMENTARY`. Mã đơn dạng <số hợp đồng>-<yyyyMMdd>-<loại bữa>-<số thứ tự>; dòng đơn lưu bản sao tên gói, phần, món (Q-81) |
| Đơn bổ sung | `Order` (type `SUPPLEMENTARY`) | Admin DN lập sau khi ca chốt để thêm suất; NCC phải chấp nhận **Giai đoạn 2** (ADR-006). |
| Chốt đơn | `OrderClosing` | Khóa đặt món khi đóng ca và chốt số lượng |
| Phiếu tổng hợp sản xuất | `ProductionSummary` | Số phần từng món và nguyên liệu cần (số phần × định lượng) **Giai đoạn 2** (ADR-006). |
| Giao nhận | `Delivery` | NCC giao, HR doanh nghiệp nhận và xác nhận số lượng |
| Phiếu giao nhận | `DeliveryNote` | Số suất giao và số suất thực nhận theo gói/phần |
| Mẫu hợp đồng | `ContractTemplate` | Mẫu mặc định của nền tảng hoặc mẫu riêng của NCC; Phần A dữ liệu + Phần B điều khoản văn bản |
| Phụ lục hợp đồng | `ContractAppendix` | Thay đổi địa chỉ giao, chu kỳ thanh toán, gia hạn khi HĐ đang hiệu lực; A phải xác nhận |
| Địa chỉ giao hàng | `DeliveryAddress` | Thuộc hợp đồng; Tỉnh/TP → Phường/Xã (2 cấp), người nhận, ghi chú |
| Kỳ thanh toán | `BillingPeriod` | Ngày / Tuần / Tháng / Quý theo hợp đồng |
| Bảng kê thanh toán | `Statement` | Tổng hợp giá trị các đơn `COMPLETED` trong kỳ (không cần A xác nhận lại); F ghi nhận đã thu Khi hợp đồng kết thúc có **bảng kê cuối**; đơn hoàn thành sau đó vào **bảng kê bổ sung** mang nhãn "Trễ" (Q-70). |
| Khiếu nại đơn | `OrderDispute` | A đề nghị số suất chấp nhận khác; hai bên tự thống nhất |
| Yêu cầu hỗ trợ | `SupportTicket` | Doanh nghiệp/NCC gửi lên nền tảng; trao đổi theo luồng tin nhắn; căn cứ xử lý vi phạm |
| Xử lý vi phạm | `SupplierSanction` | Cảnh báo / tạm khóa / vô hiệu hóa NCC, có lý do và lịch sử |
| Khoản điều chỉnh | `StatementAdjustment` | Chênh lệch (âm/dương) phát sinh sau khi bảng kê đã tạo, cộng vào bảng kê kỳ sau |
| Hủy phục vụ đột xuất | `ServiceCancellation` | Hủy ca sau giờ mở đặt món, hai bên xác nhận; có thể kèm số suất vẫn tính tiền |
| Thanh toán | `Payment` | Một lần thu ghi nhận cho bảng kê (trả ngoài hệ thống); một bảng kê có thể có nhiều lần thu. Trạng thái `RECORDED`; ghi nhầm thì NCC hủy, lần thu chuyển `VOIDED` và không tính vào số đã thu (Q-82) |
| Hàng đợi thông báo | `NotificationOutbox` | Thông báo ghi trong cùng giao dịch nghiệp vụ, khóa chống trùng (sự kiện, đối tượng, người nhận); tác vụ riêng gửi email, thử lại tối đa 5 lần (Q-71, NFR-13) |
