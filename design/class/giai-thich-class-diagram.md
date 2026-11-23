# Giải thích Class Diagram (DS-04): các lớp và cách xác định quan hệ

> Bổ sung cho `design/class-diagram.md`. Viết ngày 17/11/2026, theo mô hình trong `design/tools/domain_model.py` (42 class, 63 quan hệ, 5 quan hệ kế thừa, 1 Association Class; cập nhật 19/11/2026, thêm `PaymentMethod` theo Q-87). Mỗi lớp và mỗi quan hệ dưới đây đều có nguồn trong `analysis/uc/uc-specs.md` (mã BR), `analysis/scenario.md` (mã Q, G), `analysis/nfr.md` (mã NFR) hoặc các ADR; phần nào không có nguồn thì không vẽ.
> Ký hiệu theo "UML Class Diagram Tutorial" của Visual Paradigm: https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-class-diagram-tutorial/

## 1. Phạm vi và góc nhìn

Sơ đồ chỉ gồm khái niệm của giai đoạn 1 (ADR-006). Góc nhìn là conceptual: mỗi lớp có tên và thuộc tính kèm kiểu khái niệm (`String`, `Money`, `Date`, tên enumeration), chưa có phương thức. Tài liệu của Visual Paradigm viết: "During the formulation of a domain model, for example, you would seldom move past the conceptual perspective." Thuộc tính đều private (dấu `-`), tên viết camelCase tiếng Anh, tên lớp theo cột "Tên trong code" của `analysis/glossary.md`.

## 2. Cách xác định lớp

Một khái niệm trong đặc tả được vẽ thành lớp khi thỏa ít nhất một điều kiện sau:

1. Hệ thống phải lưu dữ liệu riêng của nó và người dùng thao tác trực tiếp trên nó, ví dụ doanh nghiệp, hợp đồng, món ăn.
2. Nó có vòng đời và trạng thái riêng, ví dụ lời mời hợp tác (`SENT`, `VIEWED`, `ACCEPTED`…), bảng kê (`UNPAID`, `PARTIALLY_PAID`, `PAID`).
3. Nó là một danh mục mà người dùng chọn từ đó, ví dụ Phường/Xã (BR-11.2), loại bữa (BR-26.2), phòng ban (BR-01.9).
4. Nó là một dòng của một tập hợp và có dữ liệu riêng của dòng, ví dụ dòng đơn (BR-34.6), ô thực đơn tuần (BR-29.12). Dòng chỉ nối hai lớp mà không có dữ liệu riêng thì không thành lớp, chỉ là quan hệ nhiều–nhiều (mục 5.8).

Khái niệm chỉ là một tập giá trị cố định được vẽ thành enumeration (kiểu của thuộc tính), không thành lớp, ví dụ chu kỳ thanh toán Ngày, Tuần, Tháng, Quý (Q-24) và các tập trạng thái.

## 3. Cách xác định quan hệ

### 3.1. Chọn loại quan hệ

| Loại | Dùng khi | Định nghĩa của Visual Paradigm | Cách vẽ |
|---|---|---|---|
| Kế thừa (Generalization) | Lớp con "là một" lớp cha: dùng chung thuộc tính của lớp cha và có thêm phần riêng | "Represents an 'is-a' relationship." | Đường liền, tam giác rỗng ở lớp cha |
| Composition | Bộ phận thuộc đúng một toàn thể, không tồn tại khi không có toàn thể, mất khi toàn thể mất | "A special type of aggregation where parts are destroyed when the whole is destroyed." | Thoi đặc ở phía toàn thể |
| Association | Hai lớp tồn tại độc lập, một bên tham chiếu bên kia | "They are represented by a solid line between classes." | Đường liền, có tên |
| Association Class | Quan hệ nhiều–nhiều có dữ liệu riêng, mỗi cặp đối tượng chỉ có một link | Tài liệu VP chỉ có ảnh minh họa | Class nối bằng nét đứt vào giữa đường association |

Cách phân biệt composition với association dựa trên lời văn của quy tắc nghiệp vụ:

- Câu dạng "X gồm các Y", "mỗi X có ít nhất một Y", và Y không có nghĩa khi đứng riêng, thì là composition. Ví dụ BR-28.2 "Mỗi gói có ít nhất một cơ cấu phần": phần chỉ có nghĩa trong gói, nên `MealPackage` là toàn thể của `Portion`.
- Câu dạng "X chọn Y từ danh mục", "X gắn với Y", và Y vẫn tồn tại khi X bị xóa, thì là association. Ví dụ BR-26.2 "Loại bữa chọn từ danh mục hệ thống": loại bữa Trưa vẫn còn khi một ca ăn bị xóa, nên `MealType` và `MealShift` là association.
- Không dùng aggregation (thoi rỗng). Mọi quan hệ toàn thể và bộ phận trong đặc tả đều có bộ phận phụ thuộc vòng đời của toàn thể; trường hợp còn lại là tham chiếu, vẽ bằng association.

### 3.2. Xác định multiplicity

Multiplicity đọc từ lời văn của quy tắc nghiệp vụ:

| Lời văn trong đặc tả | Multiplicity |
|---|---|
| "đúng một", "mỗi … thuộc một" | `1` |
| "ít nhất một", "gồm các" (không được rỗng) | `1..*` |
| "tối đa 1", "có thể có" | `0..1` |
| "nhiều", không giới hạn, có thể chưa có | `0..*` |

Trong bảng ở mục 5, cột Multiplicity ghi theo thứ tự hai lớp của cột Quan hệ. Ví dụ "1 / 0..*" ở dòng `Company` với `Invitation` nghĩa là mỗi lời mời thuộc đúng 1 doanh nghiệp, mỗi doanh nghiệp có 0 hoặc nhiều lời mời.

### 3.3. Đặt tên quan hệ

Association có tên tiếng Anh là động từ hoặc cụm động từ, đọc từ lớp thứ nhất sang lớp thứ hai (Visual Paradigm: "Associations are typically named using a verb or verb phrase"). Composition không đặt tên vì thoi đặc đã thể hiện quan hệ toàn thể và bộ phận. Danh sách tên nằm ở `RELATION_NAMES` trong `domain_model.py`.

## 4. Các lớp

### 4.1. Tài khoản và tổ chức

| Lớp | Ý nghĩa | Thuộc tính | Nguồn |
|---|---|---|---|
| `UserAccount` (trừu tượng) | Phần chung của mọi tài khoản đăng nhập | email, passwordHash, fullName, phone, status | glossary, UC-03 |
| `CompanyUserAccount` | Tài khoản của Admin doanh nghiệp hoặc nhân viên | role (`COMPANY_ADMIN`, `EMPLOYEE`) | ADR-006, `analysis/actors.md` |
| `SupplierUserAccount` | Tài khoản của nhà cung cấp; giai đoạn 1 mỗi nhà cung cấp một tài khoản quản lý | role (`MANAGER`) | ADR-006 |
| `PlatformAdminAccount` | Tài khoản của Quản trị nền tảng: xét lần gửi xác minh nhà cung cấp (UC-06), khóa và mở khóa doanh nghiệp (UC-42) | (none) | `analysis/actors.md` |
| `Organization` (trừu tượng) | Phần chung của doanh nghiệp và nhà cung cấp, đơn vị tách dữ liệu (tenant) | legalName, taxCode | ADR-001, Q-60 |
| `Company` | Doanh nghiệp khách hàng | workforceSize, status | glossary Doanh nghiệp, Q-61 |
| `CompanyLockLog` | Một lần quản trị nền tảng khóa hoặc mở khóa doanh nghiệp | newStatus (`DISABLED` khi khóa, `ACTIVE` khi mở khóa), occurredAt, reason | BR-42.3, BR-42.8, G-26 |
| `Department` | Phòng ban của doanh nghiệp, mặc định "Chưa phân loại" | name | BR-01.9, BR-04.10 |
| `Employee` | Hồ sơ nhân viên của doanh nghiệp | employeeCode, fullName, phone | glossary Nhân viên, BR-04.1 |
| `Province` | Danh mục Tỉnh/Thành phố sau sáp nhập | name | BR-01.2 |
| `Ward` | Danh mục Phường/Xã của hệ thống, thuộc một Tỉnh/Thành phố | name | BR-11.2 |
| `Address` | Địa chỉ của công ty, bếp hoặc điểm giao; mỗi địa chỉ thuộc đúng một chủ | street | BR-01.2, BR-11.8, BR-18.5 |
| `NotificationOutbox` | Hàng đợi thông báo chờ gửi email | eventType, recipientEmail, attempts, sentAt | NFR-13 |

### 4.2. Nhà cung cấp và kết nối

| Lớp | Ý nghĩa | Thuộc tính | Nguồn |
|---|---|---|---|
| `Supplier` | Nhà cung cấp suất ăn | displayName, minCapacity, maxCapacity, servesVegetarian, foodSafetyCertExpiry, status | glossary, BR-11.4, BR-11.9 |
| `VerificationSubmission` | Một lần nhà cung cấp gửi hồ sơ xác minh | submittedAt, status, reason, reviewedAt | Q-65, BR-06.4 |
| `Kitchen` | Bếp của nhà cung cấp; giai đoạn 1 đúng một bếp | code, name | BR-11.8, Q-63 |
| `Invitation` | Lời mời hợp tác doanh nghiệp gửi nhà cung cấp | contactName, contactPhone, contactEmail, requestSampleMenu, requestPriceList, message, status | glossary, BR-13.1, BR-13.8 |
| `Partnership` | Quan hệ hợp tác giữa một doanh nghiệp và một nhà cung cấp | startedAt, status (`ACTIVE`, `ENDED`) | Q-66 |

### 4.3. Món ăn và gói suất

| Lớp | Ý nghĩa | Thuộc tính | Nguồn |
|---|---|---|---|
| `Dish` | Một món trong ngân hàng món của nhà cung cấp | code, name, description, imageUrl, status | BR-25.1, BR-25.3 |
| `DishCategory` | Nhóm món (Món mặn, Canh…) | code, name, status | BR-25.6 |
| `DishStructureItem` | Một mục trong danh mục cơ cấu món, ví dụ "Món mặn 1" | displayName, status | BR-28.9 |
| `MealPackage` | Gói suất (cơ cấu suất của một loại suất), ví dụ Suất thường | code, name, status | BR-28.7, BR-28.8 |
| `Portion` | Cơ cấu phần của gói, ví dụ Phần mặn | name | BR-28.2 |
| `PortionDishGroup` | Yêu cầu nhóm món trong một phần | role (`MAIN`, `SIDE`), selectionQuantity | BR-28.2, BR-28.4, Q-74 |

### 4.4. Bảng giá và hợp đồng

| Lớp | Ý nghĩa | Thuộc tính | Nguồn |
|---|---|---|---|
| `TemplatePriceItem` | Giá mẫu của một gói trong bảng giá mẫu của nhà cung cấp | samplePrice | BR-16.10 |
| `PriceListVersion` | Một phiên bản bảng giá của một cặp doanh nghiệp và nhà cung cấp | versionNo, proposedEffectiveDate, effectiveDate, note, adjustmentReason, rejectReason, status | BR-16.2, BR-16.11, Q-77 |
| `PriceListPackage` | Một gói trong một phiên bản, giữ đơn giá; cơ cấu của gói nằm ở bản chép `MealPackage` riêng của nó (Q-84) | unitPrice | BR-16.3, BR-16.11, BR-16.12 |
| `ContractTemplate` | Mẫu hợp đồng mặc định của nền tảng | name, partBText | BR-18.3 |
| `Contract` | Hợp đồng giữa doanh nghiệp và nhà cung cấp | contractNo, startDate, endDate, billingCycle, paymentDueDays, representativeA, representativeB, noticeDays, partBText, status | glossary, BR-18.x, Q-78, Q-87 |
| `ContractScope` | Một dòng phạm vi theo loại bữa | servingWeekdays, expectedMin, expectedMax | BR-18.7 |
| `DeliveryAddress` | Địa chỉ giao hàng của hợp đồng | pointName, receiverName, receiverPhone, note | BR-18.5 |
| `MealType` | Danh mục loại bữa (Sáng, Trưa, Chiều, Tối) | name, defaultOpenTime, defaultCloseTime, defaultDeliveryTime | BR-26.2, BR-26.10 |

### 4.5. Ca ăn và thực đơn

| Lớp | Ý nghĩa | Thuộc tính | Nguồn |
|---|---|---|---|
| `MealShift` | Ca ăn của hợp đồng | openDayOffset, openTime, closeTime, deliveryTime | BR-26.3 |
| `ServingMenu` | Thực đơn phục vụ: một gói trong ca | name, packageCode, applicableWeekdays | BR-27.1, BR-27.3 |
| `DefaultDish` (Association Class) | Món mặc định của một cơ cấu món trong một thực đơn phục vụ; mô tả quan hệ `ServingMenu` với `DishStructureItem` | (none) | BR-27.5 |
| `WeeklyMenu` | Thực đơn tuần của hợp đồng | weekStartDate, status | BR-29.1, Q-80 |
| `ShiftDay` | Một ca trong một ngày phục vụ cụ thể | serviceDate, opened, closed | NFR-06, NFR-07 |
| `MenuCell` | Một ô (dòng) của thực đơn tuần trong một ngày và ca | packageCode, hidden | BR-29.2, BR-29.12 |

### 4.6. Đặt món, đơn hàng và thanh toán

| Lớp | Ý nghĩa | Thuộc tính | Nguồn |
|---|---|---|---|
| `MealRegistration` | Lượt đặt suất của một nhân viên trong một ca | placedAt, status | glossary Đặt món, BR-32.3 |
| `Order` | Đơn hàng gộp các lượt đặt của một hợp đồng trong một ngày và ca | orderCode, serviceDate, type, status, deliveryAddressSnapshot, deliveredAt, deliveredTimeByCompany | BR-34.2, Q-81 |
| `OrderLine` | Một dòng của đơn theo gói, phần, món | packageCode, packageName, portionName, dishCode, dishName, unitPrice, orderedQty, deliveredQty, acceptedQty, shortageReason | BR-34.6, BR-34.8 |
| `Statement` | Bảng kê thanh toán của một kỳ | periodStart, periodEnd, totalAmount, dueDate, status, overdue, lateSupplement | BR-22.1, BR-22.3 |
| `PaymentMethod` | Phương thức thanh toán NCC khai để nhận tiền; không ghi trong hợp đồng | type, bankName, accountNo, accountHolder, status | BR-22.12, Q-87 |
| `Payment` | Phiếu thanh toán (lần thu) của bảng kê: doanh nghiệp tạo ở `PENDING`, NCC xác nhận thì `RECORDED` | code, requestedAmount, amount, paidDate, transactionRef, status, voidReason | BR-22.7, BR-22.14, Q-82, Q-87 |

## 5. Các quan hệ và lý do

### 5.1. Kế thừa

| Lớp con | Lớp cha | Lý do | Nguồn |
|---|---|---|---|
| `CompanyUserAccount`, `SupplierUserAccount`, `PlatformAdminAccount` | `UserAccount` | Mọi tác nhân đăng nhập bằng cùng một cách (email, mật khẩu), nên phần đăng nhập đặt ở lớp cha. Mỗi loại tài khoản lại gắn với một chủ khác nhau: nhân viên, nhà cung cấp, hoặc không gắn với tổ chức nào. Tách lớp con thì sơ đồ không cho phép tài khoản nhà cung cấp gắn với hồ sơ nhân viên, điều mà một thuộc tính vai trò chung không ngăn được. | ADR-006, `analysis/actors.md` |
| `Company`, `Supplier` | `Organization` | Cả hai đều là tổ chức có tên pháp lý và mã số thuế, và là đơn vị tách dữ liệu của nền tảng nhiều tổ chức. Trạng thái vẫn đặt ở lớp con vì doanh nghiệp (`ACTIVE`, `DISABLED`) và nhà cung cấp (`PENDING_VERIFICATION`, `VERIFIED`) có tập trạng thái khác nhau. | ADR-001, Q-60, Q-61, BR-06.1 |

Khi chuyển sang ERD (DS-02), bốn loại tài khoản lưu chung bảng `user_account` có cột `account_type`; `Organization` không có bảng, hai cột `legal_name` và `tax_code` nằm ở `company` và `supplier`.

### 5.2. Tài khoản và tổ chức

| Quan hệ | Loại, tên | Multiplicity | Lý do | Nguồn |
|---|---|---|---|---|
| `Company` với `Employee` | Composition | 1 / 1..* | Hồ sơ nhân viên chỉ tồn tại trong một doanh nghiệp; doanh nghiệp luôn có ít nhất một Admin, mà Admin cũng là nhân viên. | BR-04.4 |
| `Company` với `Department` | Composition | 1 / 1..* | Phòng ban là danh mục riêng của từng doanh nghiệp; khi kích hoạt đã có phòng ban "Chưa phân loại", nên luôn có ít nhất một. | BR-01.9 |
| `Department` với `Employee` | Association, groups | 1 / 0..* | Mỗi nhân viên thuộc một phòng ban; phòng ban có thể chưa có ai. Nhân viên chuyển phòng ban không làm mất hồ sơ, nên không phải composition. | BR-04.10, UC-04 |
| `Employee` với `CompanyUserAccount` | Association, has | 1 / 0..1 | Tài khoản đăng nhập thuộc đúng một hồ sơ nhân viên; hồ sơ có thể chưa có tài khoản (glossary: tài khoản chỉ có khi nhân viên có email). Giai đoạn 1 mọi nhân viên đều có email. | glossary, ADR-006 |
| `Supplier` với `SupplierUserAccount` | Association, has | 1 / 1 | Giai đoạn 1 mỗi nhà cung cấp có một tài khoản quản lý duy nhất. | ADR-006 |
| `Province` với `Ward` | Association, contains | 1 / 1..* | Mỗi Phường/Xã thuộc một Tỉnh/Thành phố của danh mục hai cấp sau sáp nhập. | BR-01.2 |
| `Ward` với `Address` | Association, contains | 1 / 0..* | Mỗi địa chỉ có một Phường/Xã chọn từ danh mục. | BR-01.2 |
| `Address` với `Company` | Association, locates | 1 / 0..1 | Địa chỉ công ty; khóa ngoại ở công ty, mỗi địa chỉ thuộc đúng một chủ. | scenario giai đoạn 1 |
| `Address` với `Kitchen` | Association, locates | 1 / 0..1 | Địa chỉ bếp, tạo từ địa chỉ bếp khi đăng ký. | BR-02.6 |
| `Company` với `CompanyLockLog` | Composition | 1 / 0..* | Lịch sử khóa và mở khóa là của từng doanh nghiệp; doanh nghiệp chưa bị khóa lần nào thì chưa có dòng nào. | BR-42.8, G-26 |
| `PlatformAdminAccount` với `CompanyLockLog` | Association, performs | 1 / 0..* | Mỗi lần khóa hoặc mở khóa ghi người thực hiện; chỉ quản trị nền tảng khóa, mở khóa doanh nghiệp. Tài khoản quản trị không phải toàn thể của lịch sử, nên là association. | BR-42.1, BR-42.8 |
| `UserAccount` với `NotificationOutbox` | Association, receives | 1 / 0..* | Mỗi thông báo trong hàng đợi gửi cho một người nhận; một người nhận nhiều thông báo. | NFR-13 |

### 5.3. Nhà cung cấp và kết nối

| Quan hệ | Loại, tên | Multiplicity | Lý do | Nguồn |
|---|---|---|---|---|
| `Supplier` với `VerificationSubmission` | Composition | 1 / 1..* | Mỗi lần gửi xác minh thuộc một nhà cung cấp; lần gửi đầu tiên có ngay khi đăng ký, các lần sau khi bổ sung hồ sơ. | Q-65 |
| `PlatformAdminAccount` với `VerificationSubmission` | Association, reviews | 0..1 / 0..* | Lịch sử xác minh lưu người xử lý; lần gửi đang chờ xét (`SUBMITTED`, `RESUBMITTED`) chưa có người xử lý, nên đầu quản trị là 0..1. | BR-06.4, UC-06 bước 6 |
| `Supplier` với `Kitchen` | Composition | 1 / 1 | Bếp tạo từ địa chỉ bếp khi đăng ký và chỉ thuộc nhà cung cấp đó; giai đoạn 1 đúng một bếp. | BR-11.8, Q-63 |
| `Supplier` với `Ward` | Association, delivers to | 0..* / 1..* | Khu vực giao chọn từ danh mục Phường/Xã, ít nhất một; một Phường/Xã được nhiều nhà cung cấp phục vụ. | BR-11.2 |
| `Company` với `Invitation` | Association, sends | 1 / 0..* | Lời mời do một doanh nghiệp gửi. Lời mời có trạng thái và lịch sử riêng, nên là lớp riêng chứ không phải thuộc tính. | BR-13.2 |
| `Supplier` với `Invitation` | Association, receives | 1 / 0..* | Lời mời gửi tới một nhà cung cấp. | BR-13.2 |
| `Company` với `Partnership` | Association, joins | 1 / 0..* | Quan hệ hợp tác gắn với một doanh nghiệp; doanh nghiệp hợp tác được với nhiều nhà cung cấp, và hợp tác lại bằng lời mời mới sau khi kết thúc. | Q-66 |
| `Supplier` với `Partnership` | Association, joins | 1 / 0..* | Như trên, ở phía nhà cung cấp. | Q-66 |

### 5.4. Món ăn và gói suất

| Quan hệ | Loại, tên | Multiplicity | Lý do | Nguồn |
|---|---|---|---|---|
| `Supplier` với `Dish` | Composition | 1 / 0..* | Ngân hàng món là riêng của từng nhà cung cấp; mã món duy nhất trong một nhà cung cấp. | BR-25.1 |
| `Supplier` với `DishCategory` | Composition | 1 / 0..* | Nhà cung cấp tự quản lý danh mục nhóm món của mình. | BR-25.6 |
| `Dish` với `DishCategory` | Association, belongs to | 0..* / 1..* | Mỗi món thuộc một hoặc nhiều nhóm món; nhóm có nhiều món. Món và nhóm đều tồn tại độc lập. | BR-25.2 |
| `DishCategory` với `DishStructureItem` | Association, classifies | 1 / 0..* | Mỗi mục cơ cấu món thuộc đúng một nhóm món. | BR-28.9 |
| `Supplier` với `MealPackage` | Composition | 0..1 / 0..* | Gói suất mẫu thuộc một nhà cung cấp; mã gói duy nhất trong nhà cung cấp. Đầu toàn thể là 0..1 vì bản chép của gói trong phiên bản bảng giá thuộc phiên bản đó, không thuộc bảng giá mẫu; mỗi gói thuộc đúng một trong hai (Q-84). | BR-28.7, Q-84 |
| `MealPackage` với `Portion` | Composition | 1 / 1..* | Mỗi gói có ít nhất một cơ cấu phần; phần không có nghĩa ngoài gói. | BR-28.2 |
| `Portion` với `PortionDishGroup` | Composition | 1 / 1..* | Mỗi phần gồm các yêu cầu nhóm món, có đúng một nhóm Món chính. | BR-28.2 |
| `DishCategory` với `PortionDishGroup` | Association, is required in | 1 / 0..* | Mỗi yêu cầu chỉ ra một nhóm món; một nhóm món được dùng trong nhiều phần. | BR-28.2 |
| `PortionDishGroup` với `DishStructureItem` | Association, includes | 0..* / 1..* | Mỗi yêu cầu nhóm món có ít nhất một cơ cấu món; một cơ cấu món dùng được trong nhiều gói. Quan hệ không có dữ liệu riêng, dòng nhận diện bằng chính cặp (mã gói, cơ cấu món), nên không cần lớp trung gian (mục 5.8). | BR-28.3, BR-28.7 |

### 5.5. Bảng giá và hợp đồng

| Quan hệ | Loại, tên | Multiplicity | Lý do | Nguồn |
|---|---|---|---|---|
| `Supplier` với `TemplatePriceItem` | Composition | 1 / 0..* | Bảng giá mẫu là của từng nhà cung cấp. | BR-16.10 |
| `MealPackage` với `TemplatePriceItem` | Association, has sample price | 1 / 0..1 | Mỗi giá mẫu thuộc một gói mẫu; gói có thể chưa có giá mẫu. | BR-16.10 |
| `Partnership` với `PriceListVersion` | Composition | 1 / 0..* | Bảng giá riêng cho từng cặp doanh nghiệp và nhà cung cấp, có phiên bản đánh số tăng dần. | BR-16.1, BR-16.2 |
| `PriceListVersion` với `PriceListPackage` | Composition | 1 / 1..* | Phiên bản gồm các gói kèm đơn giá. | BR-16.11 |
| `PriceListPackage` với `MealPackage` | Composition | 0..1 / 1 | Phiên bản chép các gói kèm cơ cấu suất từ bảng giá mẫu hoặc phiên bản trước; mỗi gói trong phiên bản có bản chép riêng, nên phiên bản đổi cơ cấu chỉ sửa bản chép của mình. | BR-16.12, UC-16 bước 4, Q-84 |
| `Partnership` với `Contract` | Association, results in | 1 / 0..* | Chỉ lập hợp đồng khi quan hệ hợp tác đang hoạt động; một quan hệ có nhiều hợp đồng nối tiếp nhau. Hợp đồng còn giá trị pháp lý sau khi quan hệ kết thúc, nên không phải composition. | BR-18.1, Q-66 |
| `ContractTemplate` với `Contract` | Association, is template of | 1 / 0..* | Phần B của hợp đồng lấy từ mẫu; mẫu dùng cho nhiều hợp đồng và tồn tại độc lập. | BR-18.3 |
| `Contract` với `ContractScope` | Composition | 1 / 1..* | Phạm vi gồm các dòng theo loại bữa, ít nhất một dòng; dòng không có nghĩa ngoài hợp đồng. | BR-18.7, Q-78 |
| `MealType` với `ContractScope` | Association, is covered by | 1 / 0..* | Mỗi dòng phạm vi chọn một loại bữa từ danh mục. | BR-18.7 |
| `Contract` với `DeliveryAddress` | Composition | 1 / 1 | Địa chỉ giao hàng là một phần của hợp đồng (mặc định địa chỉ công ty, sửa được trong hợp đồng). | BR-18.5 |
| `Address` với `DeliveryAddress` | Association, locates | 1 / 0..1 | Địa chỉ điểm giao, mặc định chép từ địa chỉ công ty thành một địa chỉ mới nên đổi địa chỉ công ty không làm đổi hợp đồng đã lập. | BR-18.5 |
| `Kitchen` với `Contract` | Association, serves | 1 / 0..* | Hợp đồng ghi bếp phục vụ; một bếp phục vụ nhiều hợp đồng. | BR-18.10 |

### 5.6. Ca ăn và thực đơn

| Quan hệ | Loại, tên | Multiplicity | Lý do | Nguồn |
|---|---|---|---|---|
| `Contract` với `MealShift` | Composition | 1 / 0..* | Khung thực đơn (ca) là riêng cho từng hợp đồng; thiết lập sau khi hợp đồng được xác nhận nên lúc đầu có thể chưa có ca. | BR-26.1 |
| `MealType` với `MealShift` | Association, is type of | 1 / 0..* | Loại bữa của ca chọn từ danh mục; mỗi hợp đồng tối đa một ca cho mỗi loại bữa. | BR-26.2 |
| `MealShift` với `ServingMenu` | Composition | 1 / 0..* | Thực đơn phục vụ là một gói trong ca; trong một ca, mỗi gói gắn với một thực đơn phục vụ. | BR-27.4 |
| `ServingMenu` với `DishStructureItem` | Association, sets default for; Association Class `DefaultDish` | 0..* / 0..* | Thực đơn phục vụ đặt món mặc định cho nhiều dòng, một cơ cấu món có món mặc định ở nhiều thực đơn phục vụ; món mặc định là tùy chọn. Quan hệ có dữ liệu riêng (món được chọn) và mỗi dòng của một thực đơn phục vụ có tối đa một món mặc định, nên dùng Association Class (mục 5.8). | BR-27.5 |
| `Dish` với `DefaultDish` | Association, is chosen as | 1 / 0..* | Món mặc định trỏ tới một món đang dùng. | BR-27.5 |
| `Contract` với `WeeklyMenu` | Composition | 1 / 0..* | Thực đơn tuần chỉ khởi tạo cho hợp đồng đã xác nhận, trong thời hạn hợp đồng. | BR-29.1, G-14 |
| `WeeklyMenu` với `ShiftDay` | Composition | 1 / 0..* | Mỗi ngày và ca thuộc một thực đơn tuần. | NFR-06 |
| `MealShift` với `ShiftDay` | Association, is scheduled as | 1 / 0..* | Ngày và ca lấy giờ mở, đóng từ ca ăn của khung. | NFR-06 |
| `ShiftDay` với `MenuCell` | Composition | 1 / 0..* | Ô thực đơn tạo khi khởi tạo thực đơn tuần cho từng ngày và ca. | BR-29.12 |
| `DishStructureItem` với `MenuCell` | Association, defines | 1 / 0..* | Mỗi ô là một dòng cơ cấu món; NCC chỉ điền món, không thêm bớt dòng. | BR-29.2 |
| `Dish` với `MenuCell` | Association, fills | 0..1 / 0..* | Ô nhận một món thuộc nhóm của dòng; ô có thể còn trống. | BR-29.3 |

### 5.7. Đặt món, đơn hàng và thanh toán

| Quan hệ | Loại, tên | Multiplicity | Lý do | Nguồn |
|---|---|---|---|---|
| `Employee` với `MealRegistration` | Association, places | 1 / 0..* | Lượt đặt gắn với hồ sơ nhân viên; mỗi nhân viên tối đa một suất cho mỗi loại bữa mỗi ngày. | BR-32.4 |
| `ShiftDay` với `MealRegistration` | Association, receives | 1 / 0..* | Lượt đặt thuộc một ngày và ca, chỉ đặt được khi ca mở. | BR-32.3 |
| `ServingMenu` với `MealRegistration` | Association, is chosen in | 1 / 0..* | Nhân viên chọn một gói; đơn đếm số suất theo gói. | UC-32 bước 5, BR-34.6 |
| `Portion` với `MealRegistration` | Association, is chosen in | 1 / 0..* | Nhân viên chọn một phần; đơn đếm số suất theo phần. | UC-32 bước 5, BR-34.6 |
| `MealRegistration` với `Dish` | Association, selects | 0..* / 1..* | Nhân viên chọn từ 1 tới n món ở mỗi nhóm có lựa chọn. | BR-32.5 |
| `Contract` với `Order` | Association, generates | 1 / 0..* | Đơn được gom theo từng hợp đồng; doanh nghiệp có nhiều nhà cung cấp thì mỗi nhà cung cấp có đơn riêng. | BR-34.2 |
| `ShiftDay` với `Order` | Association, produces | 1 / 0..1 | Mỗi hợp đồng, mỗi ca, mỗi ngày phục vụ có tối đa một đơn thường. | BR-34.2 |
| `Order` với `OrderLine` | Composition | 1 / 1..* | Đơn ghi số suất theo gói, phần và món thành các dòng; dòng lưu bản sao tại thời điểm chốt. | BR-34.6, BR-34.8 |
| `Order` với `MealRegistration` | Association, aggregates | 0..1 / 0..* | Chốt đơn gom các lượt đặt của hợp đồng thành đơn; lượt đặt chưa chốt hoặc đã hủy chưa thuộc đơn nào. | BR-34.2 |
| `Contract` với `Statement` | Association, is billed in | 1 / 0..* | Bảng kê tạo theo chu kỳ thanh toán của hợp đồng. | BR-22.1 |
| `Statement` với `Order` | Association, covers | 0..1 / 1..* | Bảng kê gom các đơn hoàn thành của kỳ; kỳ không có đơn thì không tạo bảng kê, nên bảng kê có ít nhất một đơn; đơn chưa vào bảng kê nào khi chưa hoàn thành. | BR-22.2, BR-22.9 |
| `Statement` với `Payment` | Composition | 1 / 0..* | Một bảng kê thu được nhiều lần, mỗi lần một phần tiền; lần thu phát sinh từ bảng kê và chỉ thuộc bảng kê đó. Không dùng lớp khoản tiền chung phân bổ cho nhiều bảng kê (cấn trừ), theo hướng nghiệp vụ đi từ bảng kê. | BR-22.7, Q-87 |
| `Supplier` với `PaymentMethod` | Composition | 1 / 0..* | NCC tự khai phương thức thanh toán, được khai nhiều tài khoản; phương thức không có nghĩa ngoài NCC. Lúc mới đăng ký NCC chưa có phương thức nào. | BR-22.12, Q-87 |
| `PaymentMethod` với `Payment` | Association, is used in | 1 / 0..* | Mỗi lần thu ghi một phương thức đang dùng của NCC. Không nối `Contract` với `PaymentMethod`: hợp đồng không ghi phương thức để hai bên đổi cách trả linh động. Phương thức đã dùng chỉ ngưng dùng, không xóa, nên lần thu cũ vẫn trỏ được tới. | BR-22.13, Q-87 |

### 5.8. Quan hệ nhiều–nhiều

Cách xác định (câu hỏi 5 của `design/class/drawing-rules.md`, chốt 18/11/2026): tìm các cặp lớp có quan hệ nhiều–nhiều từ quy tắc nghiệp vụ, thuộc tính và chức năng, không dựa trên tên lớp. Quan hệ nhiều–nhiều nối bằng association, đường liền, multiplicity hai đầu đều "nhiều" và ghi đúng theo nghiệp vụ. Không dùng kế thừa, aggregation hay composition thay cho quan hệ này. Nếu quan hệ có dữ liệu riêng thì cần lớp trung gian: dùng Association Class khi mỗi cặp đối tượng chỉ có một link, dùng class riêng với hai association khi cùng một cặp có thể có nhiều bản ghi theo thời gian (UML chỉ cho một link của Association Class cho mỗi cặp).

| Cặp lớp | Vì sao là nhiều–nhiều | Dữ liệu riêng | Mỗi cặp một link? | Cách vẽ | Nguồn |
|---|---|---|---|---|---|
| `Supplier`, `Ward` | Nhà cung cấp chọn nhiều Phường/Xã làm khu vực giao; một Phường/Xã được nhiều nhà cung cấp phục vụ | Không | Có | Association, 0..* / 1..* | BR-11.2 |
| `Dish`, `DishCategory` | Món thuộc một hoặc nhiều nhóm; nhóm có nhiều món | Không | Có | Association, 0..* / 1..* | BR-25.2 |
| `MealRegistration`, `Dish` | Lượt đặt chọn từ 1 tới n món ở mỗi nhóm có lựa chọn; một món được nhiều lượt đặt chọn | Không | Có | Association, 0..* / 1..* | BR-32.5 |
| `PortionDishGroup`, `DishStructureItem` | Yêu cầu nhóm món có ít nhất một cơ cấu món; một cơ cấu món dùng trong nhiều gói | Không: dòng nhận diện bằng chính cặp (mã gói, cơ cấu món) | Có: một cơ cấu món chỉ xuất hiện một lần trong một gói | Association, 0..* / 1..* (trước đây là class `PortionItem`, đã bỏ) | BR-28.3, BR-28.7 |
| `ServingMenu`, `DishStructureItem` | Thực đơn phục vụ đặt món mặc định cho nhiều dòng; một cơ cấu món có món mặc định ở nhiều thực đơn phục vụ | Có: món được chọn làm mặc định | Có: mỗi dòng có tối đa một món mặc định | Association 0..* / 0..* với Association Class `DefaultDish` | BR-27.5 |
| `Company`, `Supplier` | Doanh nghiệp hợp tác với nhiều nhà cung cấp và ngược lại | Có | Không: hợp tác lại bằng lời mời mới sau khi kết thúc; nhiều lời mời theo thời gian | Class riêng `Partnership` và `Invitation` | Q-66, BR-13.2 |
| `ShiftDay`, `DishStructureItem` | Ngày và ca có nhiều dòng; một cơ cấu món có ở nhiều ngày và ca | Có (mã gói, ẩn, món) | Không: một cơ cấu món có thể có trong nhiều gói của cùng ngày và ca | Class riêng `MenuCell` | BR-28.7, BR-29.12 |
| `Employee`, `ShiftDay` | Nhân viên đặt nhiều ngày và ca; một ngày và ca có nhiều nhân viên đặt | Có (thời điểm đặt, trạng thái, gói, phần, món) | Không: đặt lại sau khi hủy tạo lượt mới, lượt cũ giữ ở `CANCELLED` (Q-83) | Class riêng `MealRegistration` | BR-32.3, BR-32.4 |
| `PriceListVersion`, `MealPackage` | Không phải nhiều–nhiều: gói trong phiên bản là bản chép riêng, mỗi bản chép thuộc đúng một phiên bản (Q-84) | Có (đơn giá) | Không áp dụng | Composition qua `PriceListPackage` (đơn giá) với bản chép `MealPackage` | BR-16.12, Q-84 |

Khi chuyển sang ERD: quan hệ nhiều–nhiều không có dữ liệu riêng sinh bảng nối (ví dụ `portion_item` cho `PortionDishGroup` với `DishStructureItem`, tên bảng đặt ngắn gọn ở `JOIN_TABLE_NAMES`); Association Class sinh bảng mang tên class, giữ khóa ngoại tới hai đầu (`default_dish` có `serving_menu_id`, `dish_structure_item_id`, `dish_id`).

## 6. Những gì chưa vẽ và lý do

- Phương thức của lớp: góc nhìn conceptual, chờ chốt ADR-004 rồi mới chuyển sang góc nhìn implementation.
- Enumeration chưa vẽ thành hình riêng; giá trị nằm ở `ENUMS` trong `domain_model.py`.
- Khái niệm giai đoạn 2 (tài khoản Bếp, Giao hàng; đặt hộ; đơn bổ sung; nguyên liệu và định lượng…) không vẽ. Mô hình đã chuẩn bị để thêm chúng mà không đổi cấu trúc bảng: tài khoản trỏ tới chủ của nó, phòng ban là lớp riêng (xem `docs/progress.md` ngày 17/11/2026).
