# Bảng thuật ngữ

> Dùng thống nhất trong đặc tả, thiết kế và code. Cột **Tên trong code** là tên entity/bảng/biến chuẩn; khi đổi tên phải sửa ở đây trước.

| Thuật ngữ | Tên trong code | Định nghĩa |
|---|---|---|
| Doanh nghiệp | `Company` | Công ty khách hàng, đặt suất ăn cho nhân viên |
| Nhân viên | `Employee` | Người thuộc doanh nghiệp, đặt món trong ca |
| Nhà cung cấp (NCC) | `Supplier` | Đơn vị cung cấp suất ăn công nghiệp |
| Bếp | `Kitchen` | Điểm chế biến của NCC (vd B01) |
| Lời mời hợp tác | `Invitation` | Yêu cầu hợp tác do doanh nghiệp gửi NCC qua email |
| Yêu cầu kết nối | `ConnectionRequest` | NCC mời doanh nghiệp kết nối (có thể kèm bảng giá, link đăng ký nếu DN chưa có tài khoản) |
| Quan hệ hợp tác | `Partnership` | Hình thành khi bên nhận chấp nhận lời mời (DN→NCC) hoặc yêu cầu kết nối (NCC→DN); điều kiện để gửi bảng giá/hợp đồng |
| Ngân hàng món ăn | `Dish` | Danh mục món của NCC, mỗi món có mã (vd M01) |
| Định lượng | `DishIngredient` | Nguyên liệu và khối lượng trong một món |
| Bảng giá | `PriceList` | Bảng giá theo **gói suất**, có **phiên bản**, chỉ có hiệu lực khi doanh nghiệp xác nhận; áp theo ngày phục vụ |
| Gói suất | `MealPackage` | Một dòng của bảng giá (vd G01 Suất thường): **cơ cấu suất** + đơn giá (đã gồm vận chuyển). Có gói mẫu của NCC và gói trong từng phiên bản bảng giá |
| Cơ cấu suất (cơ cấu cam kết) | `Portion` → `DishGroup` → `DishSlot` thuộc `MealPackage` | Cấu trúc chi tiết NCC cam kết cho một gói, khai **một lần trong gói** (Q-53); thực đơn phục vụ và thực đơn tuần dùng lại, không khai lại |
| Hợp đồng | `Contract` | Chỉ ở trạng thái *Hiệu lực* sau khi doanh nghiệp xác nhận trên hệ thống |
| Ca ăn | `MealShift` | Sáng / trưa / chiều / tối, có giờ mở và đóng đặt món |
| Khung thực đơn | `MenuSetup` | Cấu hình phục vụ NCC làm cho một hợp đồng: ca → thực đơn phục vụ (gắn gói) → món mặc định; thực đơn tuần chép từ đây |
| Thực đơn phục vụ | `ServingMenu` | Gói suất ăn trong ca, gắn 1 gói của bảng giá, có ngày áp dụng trong tuần (vd Suất cải thiện chỉ T6) và món mặc định cho từng slot. CaterSoft gọi là "điểm dự trù" |
| Ca ăn – ngày phục vụ | (tính toán) | Ca không lưu ngày phục vụ; ngày phục vụ của ca = hợp ngày áp dụng của các thực đơn phục vụ (Q-52) |
| Cơ cấu phần | `Portion` | Một "phần" của suất (vd Phần mặn, Phần chay), thuộc một gói suất |
| Nhóm món | `DishGroup` | Nhóm trong cơ cấu phần: đúng 1 nhóm món chính, còn lại món phụ; có "số món được chọn" |
| Cơ cấu món | `DishSlot` | Một dòng/slot trên thực đơn tuần, có **loại món** (Món chính – mặn/chay, Cơm, Canh, Xào, Tráng miệng): chỉ điền được món đúng loại (Q-53) |
| Thực đơn tuần | `WeeklyMenu` | Chép khung cấu trúc từ thiết lập sang tuần mới, sau đó điền món vào từng slot |
| Đặt món | `MealRegistration` | Lượt đăng ký suất của một nhân viên trong một ca (khác `Order` là đơn gộp của cả doanh nghiệp); ghi `placedBy` (tự đặt / đặt hộ) và trạng thái nhận suất |
| Đặt hộ | `MealRegistration` (placedBy ≠ nhân viên) | Admin DN đặt thay cho nhân viên trước giờ đóng ca |
| Danh sách phát suất | `PickupList` | Danh sách theo phòng ban sau khi chốt; NCC dùng để dán nhãn; xác nhận từng người đã nhận |
| Mã nhận suất | `PickupCode` | Mã QR riêng của mỗi lượt đặt (mã ngẫu nhiên có ký số), chỉ nhân viên có tài khoản mới có; quầy phát quét thì tự đánh dấu đã nhận. Người không có tài khoản: tra cứu và tick |
| Hồ sơ nhân viên vs tài khoản | `Employee` vs `UserAccount` | Mọi nhân viên đều có hồ sơ (lượt đặt gắn với hồ sơ); tài khoản đăng nhập chỉ có khi nhân viên có email |
| Nhân viên NCC | `SupplierStaff` | Tài khoản của NCC với vai trò Quản lý / Bếp / Giao hàng |
| Giờ giao thực tế | `Order.deliveredAt` | Lúc tài xế bấm Đã giao; dùng tính tỷ lệ đúng giờ và mốc 2 giờ để F đánh dấu hoàn thành |
| Đơn hàng | `Order` | Gom các lượt đặt món của một doanh nghiệp trong một ca/ngày **theo từng hợp đồng (NCC)** khi chốt; lưu cố định đơn giá. Loại: `REGULAR` / `SUPPLEMENTARY` |
| Đơn bổ sung | `Order` (type `SUPPLEMENTARY`) | Admin DN lập sau khi ca chốt để thêm suất; NCC phải chấp nhận |
| Chốt đơn | `OrderClosing` | Khóa đặt món khi đóng ca và chốt số lượng |
| Phiếu tổng hợp sản xuất | `ProductionSummary` | Số phần từng món và nguyên liệu cần (số phần × định lượng) |
| Giao nhận | `Delivery` | NCC giao, HR doanh nghiệp nhận và xác nhận số lượng |
| Phiếu giao nhận | `DeliveryNote` | Số suất giao và số suất thực nhận theo gói/phần |
| Mẫu hợp đồng | `ContractTemplate` | Mẫu mặc định của nền tảng hoặc mẫu riêng của NCC; Phần A dữ liệu + Phần B điều khoản văn bản |
| Phụ lục hợp đồng | `ContractAppendix` | Thay đổi địa chỉ giao, chu kỳ thanh toán, gia hạn khi HĐ đang hiệu lực; A phải xác nhận |
| Địa chỉ giao hàng | `DeliveryAddress` | Thuộc hợp đồng; Tỉnh/TP → Phường/Xã (2 cấp), người nhận, ghi chú |
| Kỳ thanh toán | `BillingPeriod` | Ngày / Tuần / Tháng / Quý theo hợp đồng |
| Bảng kê thanh toán | `Statement` | Tổng hợp giá trị các đơn `COMPLETED` trong kỳ (không cần A xác nhận lại); F ghi nhận đã thu |
| Khiếu nại đơn | `OrderDispute` | A đề nghị số suất chấp nhận khác; hai bên tự thống nhất |
| Yêu cầu hỗ trợ | `SupportTicket` | Doanh nghiệp/NCC gửi lên nền tảng; trao đổi theo luồng tin nhắn; căn cứ xử lý vi phạm |
| Xử lý vi phạm | `SupplierSanction` | Cảnh báo / tạm khóa / vô hiệu hóa NCC, có lý do và lịch sử |
| Khoản điều chỉnh | `StatementAdjustment` | Chênh lệch (âm/dương) phát sinh sau khi bảng kê đã tạo, cộng vào bảng kê kỳ sau |
| Hủy phục vụ đột xuất | `ServiceCancellation` | Hủy ca sau giờ mở đặt món, hai bên xác nhận; có thể kèm số suất vẫn tính tiền |
| Thanh toán | `Payment` | Một lần thu ghi nhận cho bảng kê (trả ngoài hệ thống); một bảng kê có thể có nhiều lần thu |
