"""Mô hình miền giai đoạn 1: nguồn chung của Class Diagram (DS-04) và ERD (DS-02).

Mỗi class, thuộc tính và quan hệ ghi nguồn trong tài liệu dự án (mã BR, Q, G, NFR trong
analysis/uc/uc-specs.md, analysis/scenario.md, analysis/nfr.md, analysis/glossary.md), theo yêu cầu
truy vết của design/class/drawing-rules.md và design/database/drawing-rules.md. Phần tử không có nguồn là lỗi.

Lựa chọn của dự án (đề xuất, chờ duyệt; xem design/review/2026-11-16-kiem-tra-so-do.md):
- Class Diagram ở góc nhìn conceptual: class, thuộc tính có kiểu khái niệm, quan hệ, multiplicity; chưa có phương thức.
- Tên class theo cột "Tên trong code" của glossary; thuộc tính camelCase tiếng Anh.
- ERD vật lý: bảng snake_case, khóa chính thay thế `id` BIGINT, khóa ngoại `<bảng>_id`.
- Chỉ các khái niệm giai đoạn 1 (ADR-006); khái niệm giai đoạn 2 trong glossary không vẽ.
"""

# Kiểu khái niệm (Class Diagram) và kiểu MySQL (ERD)
# Kiểu cột PostgreSQL (ADR-004, chốt 19/11/2026).
SQL_TYPE = {"String": "varchar(255)", "Text": "text", "Integer": "integer", "Money": "numeric(12,0)", "Date": "date",
            "DateTime": "timestamptz", "Time": "time", "Boolean": "boolean"}

# Enumeration: tên kiểu -> (giá trị, nguồn)
ENUMS = {
    "AccountStatus": (["PENDING_ACTIVATION", "ACTIVE", "DISABLED"], "G-01"),
    "CompanyRole": (["COMPANY_ADMIN", "EMPLOYEE"], "ADR-006, actors.md (Admin doanh nghiệp đồng thời là nhân viên)"),
    # Giai đoạn 1 chỉ có Quản lý (một tài khoản mỗi NCC, ADR-006); Bếp, Giao hàng thêm ở giai đoạn 2 (UC-05, Q-33).
    "SupplierRole": (["MANAGER"], "ADR-006, scenario-phase2 tài khoản nhân viên NCC"),
    "CompanyStatus": (["ACTIVE", "DISABLED"], "Q-61, glossary Doanh nghiệp"),
    "SupplierStatus": (["PENDING_VERIFICATION", "VERIFIED"], "BR-06.1, Q-65"),
    "SubmissionStatus": (["SUBMITTED", "NEEDS_INFO", "RESUBMITTED", "VERIFIED"], "Q-65, Q-85"),
    "InvitationStatus": (["SENT", "VIEWED", "ACCEPTED", "DECLINED", "CANCELLED"], "scenario GĐ3"),
    "PartnershipStatus": (["ACTIVE", "ENDED"], "Q-66"),
    "RecordStatus": (["ACTIVE", "INACTIVE"], "G-09, Q-76"),
    "DishGroupRole": (["MAIN", "SIDE"], "Q-58, glossary Loại món"),
    "PriceListStatus": (["DRAFT", "PENDING", "REJECTED", "CONFIRMED", "ACTIVE", "SUPERSEDED", "CANCELLED"], "scenario GĐ4"),
    "TerminationKind": (["AGREEMENT", "UNILATERAL", "CANCEL"], "BR-21.3, BR-21.9"),
    "TerminationStatus": (["OPEN", "ACCEPTED", "REJECTED", "WITHDRAWN"], "BR-21.5, BR-21.6"),
    "PartySide": (["COMPANY", "SUPPLIER"], "BR-21.3 bên gửi yêu cầu"),
    "ContractStatus": (["DRAFT", "SENT", "REJECTED", "CONFIRMED", "ACTIVE", "TERMINATING", "EXPIRED", "TERMINATED",
                        "CANCELLED"], "scenario GĐ5, Q-78"),
    "BillingCycle": (["DAY", "WEEK", "MONTH", "QUARTER"], "Q-24"),
    "PaymentMethodType": (["CASH", "BANK_TRANSFER"], "BR-22.12, Q-87"),
    "WeeklyMenuStatus": (["DRAFT", "PUBLISHED"], "scenario GĐ8"),
    "RegistrationStatus": (["PLACED", "CANCELLED", "LOCKED"], "scenario GĐ9 (giai đoạn 1)"),
    "OrderStatus": (["CLOSED", "DELIVERING", "DELIVERED", "COMPLETED"], "scenario GĐ11 (giai đoạn 1)"),
    "OrderType": (["REGULAR"], "scenario GĐ11 (giai đoạn 1 chỉ có đơn thường)"),
    "OrderLineType": (["PORTION", "DISH"], "BR-34.6, thiết kế đợt 7 mục 8 đề xuất 8"),
    "OrderCompletedBy": (["COMPANY", "SUPPLIER"], "UC-37, UC-38, thiết kế đợt 7 mục 8 đề xuất 10"),
    "StatementStatus": (["DRAFT", "UNPAID", "PARTIALLY_PAID", "PAID"], "scenario GĐ12, Q-94"),
    "PaymentSource": (["MANUAL", "SIMULATED"], "BR-22.17, Q-93"),
    "PaymentStatus": (["PENDING", "RECORDED", "VOIDED"], "Q-82, Q-87"),
}

# Class: tên -> (module, [ (thuộc tính, kiểu, nguồn) ], nguồn của class)
CLASSES = {
    # account
    # Tài khoản đăng nhập (UC-03) dùng chung; mỗi loại tác nhân là một lớp con (ADR-006, actors.md).
    "UserAccount": ("account", [
        ("email", "String", "BR-04.1, Q-45"), ("passwordHash", "String", "UC-01, UC-41"), ("fullName", "String", "Q-73"),
        ("phone", "String", "Q-73"), ("status", "AccountStatus", "G-01"),
        ("failedLoginCount", "Integer", "BR-03.5, G-03"), ("lockedUntil", "DateTime", "BR-03.5, G-03")],
        "glossary Hồ sơ nhân viên và tài khoản"),
    "CompanyUserAccount": ("account", [("role", "CompanyRole", "ADR-006, actors.md")],
                           "actors.md Admin doanh nghiệp, Nhân viên doanh nghiệp"),
    "SupplierUserAccount": ("account", [("role", "SupplierRole", "ADR-006, Q-33")], "ADR-006 tài khoản Admin NCC"),
    "PlatformAdminAccount": ("account", [], "actors.md Quản trị nền tảng"),
    # Tổ chức (tenant, ADR-001): phần chung của doanh nghiệp và nhà cung cấp.
    "Organization": ("account", [("legalName", "String", "scenario GĐ1, BR-02.10"), ("taxCode", "String", "Q-60")],
                     "ADR-001 tenant"),
    "Company": ("account", [
        ("workforceSize", "Integer", "scenario GĐ1"), ("status", "CompanyStatus", "Q-61"),
        ("activatedAt", "DateTime", "BR-01.8, UC-42 bước 2")], "glossary Doanh nghiệp"),
    "Employee": ("account", [
        ("employeeCode", "String", "BR-04.1, Q-79"), ("fullName", "String", "UC-04 bước 3"),
        ("phone", "String", "UC-04 bước 3")], "glossary Nhân viên"),
    "Department": ("account", [("name", "String", "BR-01.9, BR-04.10")], "BR-04.10 phòng ban (Q-50 Trưởng bộ phận ở giai đoạn 2)"),
    "CompanyLockLog": ("account", [("newStatus", "CompanyStatus", "BR-42.1, BR-42.8"), ("occurredAt", "DateTime", "BR-42.8"),
                                   ("reason", "Text", "BR-42.3, BR-42.8")], "BR-42.8, G-26 lịch sử khóa và mở khóa"),
    # Địa chỉ hành chính hai cấp sau sáp nhập (từ 1/7/2025), thiết kế lại 20/11/2026 (design/database/thiet-ke-lai-dia-chi.md).
    "Province": ("account", [("name", "String", "BR-01.2")], "BR-01.2 danh mục Tỉnh/Thành phố"),
    "Ward": ("account", [("name", "String", "BR-11.2")], "BR-11.2 danh mục Phường/Xã"),
    "Address": ("account", [("street", "String", "BR-01.2, BR-11.8, BR-18.5 số nhà và đường")],
                "thiet-ke-lai-dia-chi.md địa chỉ của công ty, bếp, điểm giao"),
    # supplier
    "Supplier": ("supplier", [
        ("displayName", "String", "BR-11.9"),
        ("minCapacity", "Integer", "BR-11.4"), ("maxCapacity", "Integer", "BR-11.4"),
        ("servesVegetarian", "Boolean", "BR-11.9"), ("foodSafetyCertExpiry", "Date", "BR-11.5, Q-76"),
        ("foodSafetyCertIssuedOn", "Date", "BR-02.3"), ("foodSafetyCertFileKey", "String", "BR-02.3, 0.8 lưu file"),
        ("foodSafetyCertFileName", "String", "BR-02.3"),
        ("avatarFileKey", "String", "BR-11.9 ảnh đại diện"), ("avatarFileName", "String", "BR-11.9 ảnh đại diện"),
        ("businessContact", "String", "BR-11.9 liên hệ công việc"), ("servesSavory", "Boolean", "BR-11.9 loại hình có mặn"),
        ("dailyOutput", "Integer", "BR-11.9 sản lượng"),
        ("preparationLeadTimeHours", "Integer", "BR-11.9 thời gian cần để chuẩn bị đơn"),
        ("status", "SupplierStatus", "BR-06.1"), ("verifiedAt", "DateTime", "UC-06 bước 6 ngày xác minh")],
        "glossary Nhà cung cấp"),
    "VerificationSubmission": ("supplier", [
        ("submittedAt", "DateTime", "Q-65"), ("status", "SubmissionStatus", "Q-65"), ("reason", "Text", "BR-06.3"),
        ("reviewedAt", "DateTime", "BR-06.4, UC-06 bước 6"),
        ("businessLicenseFileKey", "String", "BR-02.2, 0.8 lưu file"), ("businessLicenseFileName", "String", "BR-02.2")],
        "glossary Lần gửi xác minh"),
    "Kitchen": ("supplier", [("code", "String", "BR-11.8"), ("name", "String", "BR-11.8")], "glossary Bếp, Q-63"),
    "SupplierMenuPhoto": ("supplier", [("fileKey", "String", "BR-11.9 ảnh thực đơn mẫu"),
                                       ("fileName", "String", "BR-11.9"), ("sortOrder", "Integer", "BR-11.9"),
                                       ("createdAt", "DateTime", "BR-11.9")], "BR-11.9 ảnh thực đơn mẫu"),
    "Invitation": ("supplier", [
        ("contactName", "String", "UC-13 bước 3"), ("contactPhone", "String", "UC-13 ngoại lệ 4.1"),
        ("contactEmail", "String", "UC-13 ngoại lệ 4.1"), ("requestSampleMenu", "Boolean", "BR-13.8"),
        ("requestPriceList", "Boolean", "BR-13.8"), ("message", "Text", "BR-13.1"),
        ("status", "InvitationStatus", "scenario GĐ3"), ("createdAt", "DateTime", "UC-13 luồng 1a ngày gửi"),
        ("respondedAt", "DateTime", "UC-14 ngày phản hồi"), ("declineReason", "Text", "BR-14.3")],
        "glossary Lời mời hợp tác"),
    "Partnership": ("supplier", [("startedAt", "DateTime", "Q-66"), ("status", "PartnershipStatus", "Q-66")],
                    "glossary Quan hệ hợp tác"),
    # menu
    "Dish": ("menu", [("code", "String", "BR-25.1"), ("name", "String", "BR-25.3"), ("description", "Text", "BR-25.3"),
                      ("imageFileKey", "String", "BR-25.3 ảnh món"),
                      ("status", "RecordStatus", "G-09")], "glossary Ngân hàng món ăn"),
    "DishCategory": ("menu", [("name", "String", "BR-25.6, Q-91: không có mã"),
                              ("status", "RecordStatus", "BR-25.6")], "glossary Nhóm món"),
    "DishStructureItem": ("menu", [("displayName", "String", "BR-28.9"), ("status", "RecordStatus", "BR-28.9")],
                          "glossary Cơ cấu món (danh mục)"),
    "MealPackage": ("menu", [("code", "String", "BR-28.7"), ("name", "String", "BR-28.8"),
                             ("status", "RecordStatus", "BR-28.11"), ("deletedAt", "DateTime", "BR-28.7 giữ mã gói đã xóa")],
                            "glossary Gói suất"),
    "Portion": ("menu", [("name", "String", "BR-28.2")], "glossary Cơ cấu phần"),
    "PortionDishGroup": ("menu", [("role", "DishGroupRole", "BR-28.2"), ("selectionQuantity", "Integer", "BR-28.4, Q-74")],
                         "glossary Yêu cầu nhóm món"),
    # contract
    "TemplatePriceItem": ("contract", [("samplePrice", "Money", "BR-16.10")], "glossary Bảng giá mẫu"),
    "PriceListVersion": ("contract", [
        ("versionNo", "Integer", "BR-16.2, Q-77"), ("proposedEffectiveDate", "Date", "BR-16.11"),
        ("effectiveDate", "Date", "BR-17.2, Q-77"), ("note", "Text", "BR-16.11"), ("adjustmentReason", "Text", "BR-16.5"),
        ("rejectReason", "Text", "BR-17.6"), ("status", "PriceListStatus", "scenario GĐ4"),
        ("createdAt", "DateTime", "thiết kế đợt 5 mục 9.1"), ("sentAt", "DateTime", "UC-16 bước 6"),
        ("respondedAt", "DateTime", "UC-17 bước 4, luồng 3a"),
        ("structureChanged", "Boolean", "BR-16.4, BR-17.5 cờ đổi cơ cấu lưu khi xác nhận")], "glossary Bảng giá"),
    "PriceListPackage": ("contract", [("unitPrice", "Money", "BR-16.3")], "glossary Gói suất (gói trong phiên bản)"),
    "ContractTemplate": ("contract", [("name", "String", "BR-18.3"), ("partBText", "Text", "BR-18.3")],
                         "glossary Mẫu hợp đồng"),
    "Contract": ("contract", [
        ("contractNo", "String", "BR-18.9, Q-78"), ("startDate", "Date", "BR-18.11"), ("endDate", "Date", "BR-18.8"),
        ("billingCycle", "BillingCycle", "BR-18.6"), ("paymentDueDays", "Integer", "BR-18.6"),
        ("representativeA", "String", "BR-18.13"), ("representativeB", "String", "BR-18.13"),
        ("noticeDays", "Integer", "BR-18.11"), ("partBText", "Text", "BR-18.3, Q-78"),
        ("status", "ContractStatus", "scenario GĐ5"),
        ("representativeATitle", "String", "BR-18.13 chức vụ"), ("representativeBTitle", "String", "BR-18.13 chức vụ"),
        ("servingTarget", "String", "BR-18.7 đối tượng phục vụ"), ("sentAt", "DateTime", "UC-18 bước 10"),
        ("sentPdfKey", "String", "thiết kế đợt 5 mục 8, đề xuất 14"), ("confirmedAt", "DateTime", "BR-19.2"),
        ("scanFileKey", "String", "BR-19.2 bản scan"), ("scanFileName", "String", "BR-19.2 bản scan"),
        ("rejectReason", "Text", "UC-19 luồng 3a"), ("cancelReason", "Text", "UC-18 luồng 1c"),
        ("createdAt", "DateTime", "thiết kế đợt 5 mục 9.1"),
        ("terminationDate", "Date", "BR-21.4 ngày phục vụ cuối khi chấm dứt trước hạn"),
        ("expiryRemindedAt", "DateTime", "BR-21.1 đã nhắc hết hạn")], "glossary Hợp đồng"),
    "ContractTerminationRequest": ("contract", [
        ("kind", "TerminationKind", "BR-21.3, BR-21.9"), ("requestedBy", "PartySide", "BR-21.3"),
        ("reason", "Text", "BR-21.3"), ("terminationDate", "Date", "BR-21.4"), ("status", "TerminationStatus", "BR-21.5"),
        ("responseReason", "Text", "UC-21 luồng 3b, 1c"), ("createdAt", "DateTime", "BR-21.12"),
        ("respondedAt", "DateTime", "BR-21.12")], "UC-21 yêu cầu chấm dứt, hủy hợp đồng"),
    "ContractScope": ("contract", [("servingWeekdays", "String", "BR-18.7, Q-78"), ("expectedMin", "Integer", "BR-18.7"),
                                   ("expectedMax", "Integer", "BR-18.7")], "BR-18.7 phạm vi theo loại bữa"),
    "DeliveryAddress": ("contract", [
        ("pointName", "String", "BR-18.5"), ("receiverName", "String", "BR-18.5"),
        ("receiverPhone", "String", "BR-18.5"), ("note", "Text", "BR-18.5")], "glossary Địa chỉ giao hàng"),
    # menu setup
    "MealType": ("menu", [("name", "String", "BR-26.2"), ("defaultOpenTime", "Time", "BR-26.10"),
                          ("defaultCloseTime", "Time", "BR-26.10"), ("defaultDeliveryTime", "Time", "BR-26.10")],
                 "BR-26.2 danh mục loại bữa"),
    "MealShift": ("menu", [("openDayOffset", "Integer", "BR-26.3"), ("openTime", "Time", "BR-26.3"),
                           ("closeDayOffset", "Integer", "BR-26.3, thiết kế đợt 6 mục 8"),
                           ("closeTime", "Time", "BR-26.3"), ("deliveryTime", "Time", "BR-26.3")], "glossary Ca ăn"),
    "ServingMenu": ("menu", [("name", "String", "UC-27 bước 3"), ("packageCode", "String", "BR-27.1, Q-77"),
                             ("applicableWeekdays", "String", "BR-27.3"),
                             ("deletedAt", "DateTime", "thiết kế đợt 6 mục 8, xóa mềm")], "glossary Thực đơn phục vụ"),
    "DefaultDish": ("menu", [], "BR-27.5 món mặc định"),
    "WeeklyMenu": ("menu", [("weekStartDate", "Date", "BR-29.1, Q-80"), ("status", "WeeklyMenuStatus", "scenario GĐ8"),
                            ("publishedAt", "DateTime", "UC-29 bước 7")], "glossary Thực đơn tuần"),
    "ShiftDay": ("menu", [("serviceDate", "Date", "NFR-06"), ("opened", "Boolean", "NFR-06"),
                          ("closed", "Boolean", "NFR-07"), ("openAt", "DateTime", "BR-26.8, thiết kế đợt 6 mục 8"),
                          ("closeAt", "DateTime", "BR-26.8"), ("deliveryAt", "DateTime", "BR-26.8")],
                 "NFR-06, NFR-07 ngày và ca"),
    "MenuCell": ("menu", [("packageCode", "String", "BR-29.2"), ("hidden", "Boolean", "BR-29.9")],
                 "BR-29.12 ô của thực đơn tuần"),
    # order
    "MealRegistration": ("order", [("placedAt", "DateTime", "BR-32.3"), ("status", "RegistrationStatus", "scenario GĐ9"),
                                   ("serviceDate", "Date", "BR-32.4, thiết kế đợt 7 mục 8 đề xuất 7"),
                                   ("updatedAt", "DateTime", "UC-32 luồng 3a, 3b")],
                         "glossary Đặt món"),
    "Order": ("order", [
        ("orderCode", "String", "Q-81"), ("serviceDate", "Date", "BR-34.2"), ("type", "OrderType", "scenario GĐ11"),
        ("status", "OrderStatus", "scenario GĐ11"), ("deliveryAddressSnapshot", "Text", "BR-34.6"),
        ("deliveredAt", "DateTime", "BR-37.2"), ("deliveredTimeByCompany", "Boolean", "Q-81"),
        ("seqNo", "Integer", "BR-34.9, Q-92"), ("receiverName", "String", "BR-34.6"), ("receiverPhone", "String", "BR-34.6"),
        ("deliveryInstruction", "Text", "BR-34.6"), ("expectedDeliveryAt", "DateTime", "BR-34.6"),
        ("dispatchedAt", "DateTime", "UC-37"), ("completedAt", "DateTime", "UC-37, UC-38"),
        ("completedByType", "OrderCompletedBy", "UC-37, UC-38"), ("deliveryNote", "Text", "UC-37, thiết kế đợt 7 mục 8"),
        ("receiptNote", "Text", "UC-38, thiết kế đợt 7 mục 8"), ("totalAmount", "Money", "BR-34.3")], "glossary Đơn hàng"),
    "OrderLine": ("order", [
        ("lineType", "OrderLineType", "BR-34.6"),
        ("packageCode", "String", "BR-34.8"), ("packageName", "String", "BR-34.8"), ("portionName", "String", "BR-34.8"),
        ("dishCode", "String", "BR-34.8"), ("dishName", "String", "BR-34.8"), ("unitPrice", "Money", "BR-34.3"),
        ("orderedQty", "Integer", "BR-34.6"), ("deliveredQty", "Integer", "BR-37.2, Q-81"),
        ("acceptedQty", "Integer", "BR-38.3"), ("shortageReason", "Text", "G-16")], "BR-34.6 dòng đơn"),
    # payment
    "Statement": ("payment", [
        ("periodStart", "Date", "BR-22.3"), ("periodEnd", "Date", "BR-22.3"), ("totalAmount", "Money", "BR-22.1"),
        ("dueDate", "Date", "BR-22.5"), ("status", "StatementStatus", "BR-22.7"), ("overdue", "Boolean", "Q-82"),
        ("statementNo", "String", "BR-22.16"), ("paidAmount", "Money", "BR-22.7"), ("createdAt", "DateTime", "BR-22.15"),
        ("sentAt", "DateTime", "BR-22.15, Q-94")], "glossary Bảng kê thanh toán"),
    # Danh mục ngân hàng kèm mã BIN theo NAPAS, dùng tạo mã VietQR (Q-93).
    "Bank": ("payment", [
        ("bin", "String", "BR-22.12, Q-93"), ("shortName", "String", "BR-22.12"), ("name", "String", "BR-22.12")],
        "Q-93"),
    # Phương thức thanh toán do NCC khai, không ghi trong hợp đồng (Q-87); lần thu chọn một phương thức.
    "PaymentMethod": ("payment", [
        ("type", "PaymentMethodType", "BR-22.12"),
        ("accountNo", "String", "BR-22.12"), ("accountHolder", "String", "BR-22.12"),
        ("status", "RecordStatus", "BR-22.12")], "glossary Phương thức thanh toán"),
    # Phiếu thanh toán: doanh nghiệp tạo ở PENDING, NCC xác nhận thì RECORDED (Q-87); amount, paidDate là thực nhận.
    "Payment": ("payment", [
        ("code", "String", "BR-22.14"), ("requestedAmount", "Money", "BR-22.14"),
        ("amount", "Money", "BR-22.7"), ("paidDate", "Date", "scenario GĐ12"),
        ("transactionRef", "String", "scenario GĐ12"), ("status", "PaymentStatus", "Q-82"),
        ("voidReason", "Text", "BR-22.11"), ("source", "PaymentSource", "BR-22.17"), ("createdAt", "DateTime", "NFR-09"),
        ("recordedAt", "DateTime", "NFR-09"), ("voidedAt", "DateTime", "NFR-09")], "glossary Thanh toán"),
    "NotificationOutbox": ("payment", [
        ("eventType", "String", "NFR-13"), ("recipientEmail", "String", "NFR-13"), ("attempts", "Integer", "NFR-13"),
        ("sentAt", "DateTime", "NFR-13"), ("subject", "String", "0.6 bước 4: tiêu đề email đã dựng"),
        ("body", "Text", "0.6 bước 4: nội dung HTML đã dựng từ mẫu"), ("lastError", "Text", "0.6 bước 5: lỗi gửi gần nhất"),
        ("dedupeKey", "String", "NFR-13: khóa chống gửi trùng"),
        ("attachmentFileKey", "String", "thiết kế đợt 5 mục 8, đề xuất 14: file đính kèm"),
        ("attachmentName", "String", "thiết kế đợt 5 mục 8, đề xuất 14"),
        ("inApp", "Boolean", "UC-41 BR-41.5, thiết kế đợt 9 đề xuất 1"), ("linkPath", "String", "UC-41 BR-41.5"),
        ("readAt", "DateTime", "UC-41 BR-41.5"), ("createdAt", "DateTime", "UC-41 BR-41.5")], "glossary Hàng đợi thông báo"),
}

# Quan hệ: (từ, tới, loại, multiplicity đầu "từ", multiplicity đầu "tới", nguồn)
# loại: "composition" (phía "từ" là toàn thể), "association". Phía "tới" giữ khóa ngoại khi multiplicity phía "từ" là 1 hoặc 0..1.
RELATIONS = [
    ("Company", "Employee", "composition", "1", "1..*", "BR-04.4, glossary Nhân viên"),
    # Tài khoản trỏ tới chủ của nó (khóa ngoại ở user_account), để giai đoạn 2 có hồ sơ nhân viên chưa có tài khoản
    # và nhiều tài khoản cho một NCC mà không đổi cấu trúc bảng.
    ("Employee", "CompanyUserAccount", "association", "1", "0..1", "glossary Hồ sơ nhân viên và tài khoản"),
    ("Supplier", "SupplierUserAccount", "association", "1", "1", "ADR-006 Admin NCC (giai đoạn 2: 1..*, Q-33)"),
    ("Company", "Department", "composition", "1", "1..*", "BR-01.9 phòng ban mặc định \"Chưa phân loại\""),
    ("Department", "Employee", "association", "1", "0..*", "BR-04.10, UC-04 lọc theo phòng ban"),
    ("Province", "Ward", "association", "1", "1..*", "BR-01.2 Phường/Xã thuộc Tỉnh/Thành phố"),
    ("Ward", "Address", "association", "1", "0..*", "BR-01.2"),
    # Khóa ngoại ở bảng chủ (address_id), mỗi địa chỉ thuộc đúng một chủ (UNIQUE ở migration V11).
    ("Address", "Company", "association", "1", "0..1", "scenario GĐ1 địa chỉ công ty"),
    ("Supplier", "VerificationSubmission", "composition", "1", "1..*", "Q-65"),
    ("PlatformAdminAccount", "VerificationSubmission", "association", "0..1", "0..*", "BR-06.4 người xử lý, UC-06 bước 6"),
    ("Company", "CompanyLockLog", "composition", "1", "0..*", "BR-42.8, G-26"),
    ("PlatformAdminAccount", "CompanyLockLog", "association", "1", "0..*", "BR-42.8 người thực hiện"),
    ("Supplier", "Kitchen", "composition", "1", "1", "BR-11.8, Q-63"),
    ("Supplier", "SupplierMenuPhoto", "composition", "1", "0..10", "BR-11.9 ảnh thực đơn mẫu"),
    ("Supplier", "MealType", "association", "0..*", "0..*", "BR-11.2 ca phục vụ được (ít nhất một khi hiển thị, BR-11.9)"),
    ("Supplier", "Ward", "association", "0..*", "1..*", "BR-11.2 khu vực giao"),
    ("Company", "Invitation", "association", "1", "0..*", "BR-13.2"),
    ("Supplier", "Invitation", "association", "1", "0..*", "BR-13.2"),
    ("Company", "Partnership", "association", "1", "0..*", "Q-66"),
    ("Supplier", "Partnership", "association", "1", "0..*", "Q-66"),
    ("Supplier", "Dish", "composition", "1", "0..*", "BR-25.1"),
    ("Supplier", "DishCategory", "composition", "1", "0..*", "BR-25.6"),
    ("Dish", "DishCategory", "association", "0..*", "1..*", "BR-25.2"),
    ("DishCategory", "DishStructureItem", "association", "1", "0..*", "BR-28.9"),
    # Gói mẫu thuộc NCC; gói trong phiên bản bảng giá là bản chép riêng (Q-84). Mỗi gói thuộc đúng một trong hai.
    ("Supplier", "MealPackage", "composition", "0..1", "0..*", "BR-28.7 gói mẫu, Q-84"),
    ("MealPackage", "Portion", "composition", "1", "1..*", "BR-28.2"),
    ("Portion", "PortionDishGroup", "composition", "1", "1..*", "BR-28.2"),
    ("DishCategory", "PortionDishGroup", "association", "1", "0..*", "BR-28.2"),
    # Nhiều–nhiều không có dữ liệu riêng: dòng của cơ cấu nhận diện bằng chính cặp (mã gói, cơ cấu món) (câu hỏi 5).
    ("PortionDishGroup", "DishStructureItem", "association", "0..*", "1..*", "BR-28.3, BR-28.7"),
    ("Supplier", "TemplatePriceItem", "composition", "1", "0..*", "BR-16.10"),
    ("MealPackage", "TemplatePriceItem", "association", "1", "0..1", "BR-16.10"),
    ("Partnership", "PriceListVersion", "composition", "1", "0..*", "BR-16.1, BR-16.2"),
    ("PriceListVersion", "PriceListPackage", "composition", "1", "1..*", "BR-16.11"),
    ("PriceListPackage", "MealPackage", "composition", "0..1", "1",
     "BR-16.12, UC-16 bước 4, Q-84: phiên bản chép gói kèm cơ cấu suất"),
    ("Partnership", "Contract", "association", "1", "0..*", "BR-18.1"),
    ("ContractTemplate", "Contract", "association", "1", "0..*", "BR-18.3"),
    ("Contract", "ContractScope", "composition", "1", "1..*", "BR-18.7, Q-78"),
    ("Contract", "ContractTerminationRequest", "composition", "1", "0..*", "BR-21.5"),
    ("UserAccount", "ContractTerminationRequest", "association", "1", "0..*", "BR-21.12 người gửi"),
    ("MealType", "ContractScope", "association", "1", "0..*", "BR-18.7"),
    ("Contract", "DeliveryAddress", "composition", "1", "1", "BR-18.5"),
    ("Address", "DeliveryAddress", "association", "1", "0..1", "BR-18.5"),
    ("Address", "Kitchen", "association", "1", "0..1", "BR-02.6 địa chỉ bếp"),
    ("Kitchen", "Contract", "association", "1", "0..*", "BR-18.10"),
    ("Contract", "MealShift", "composition", "1", "0..*", "BR-26.1"),
    ("MealType", "MealShift", "association", "1", "0..*", "BR-26.2"),
    ("MealShift", "ServingMenu", "composition", "1", "0..*", "BR-27.4"),
    # Nhiều–nhiều có dữ liệu riêng (món được chọn): DefaultDish là Association Class của quan hệ này (câu hỏi 5).
    ("ServingMenu", "DishStructureItem", "association", "0..*", "0..*", "BR-27.5"),
    ("Dish", "DefaultDish", "association", "1", "0..*", "BR-27.5"),
    ("Contract", "WeeklyMenu", "composition", "1", "0..*", "BR-29.1, G-14"),
    ("WeeklyMenu", "ShiftDay", "composition", "1", "0..*", "NFR-06"),
    ("MealShift", "ShiftDay", "association", "1", "0..*", "NFR-06"),
    ("ShiftDay", "MenuCell", "composition", "1", "0..*", "BR-29.12"),
    ("ServingMenu", "MenuCell", "association", "1", "0..*", "BR-29.12, thiết kế đợt 6 mục 8"),
    ("DishStructureItem", "MenuCell", "association", "1", "0..*", "BR-29.2"),
    ("Dish", "MenuCell", "association", "0..1", "0..*", "BR-29.3"),
    ("Employee", "MealRegistration", "association", "1", "0..*", "BR-32.4"),
    ("ShiftDay", "MealRegistration", "association", "1", "0..*", "BR-32.3"),
    ("MealRegistration", "Dish", "association", "0..*", "1..*", "BR-32.5 các món đã chọn"),
    ("ServingMenu", "MealRegistration", "association", "1", "0..*", "UC-32 bước 5, BR-34.6 gói đã chọn"),
    ("Portion", "MealRegistration", "association", "1", "0..*", "UC-32 bước 5, BR-34.6 phần đã chọn"),
    ("Contract", "Order", "association", "1", "0..*", "BR-34.2"),
    ("ShiftDay", "Order", "association", "1", "0..1", "BR-34.2"),
    ("Order", "OrderLine", "composition", "1", "1..*", "BR-34.6"),
    ("Order", "MealRegistration", "association", "0..1", "0..*", "BR-34.2 gom lượt đặt"),
    ("MealType", "MealRegistration", "association", "1", "0..*", "BR-32.4 một suất mỗi loại bữa mỗi ngày"),
    ("UserAccount", "Order", "association", "0..1", "0..*", "UC-38 người xác nhận nhận hàng"),
    ("Contract", "Statement", "association", "1", "0..*", "BR-22.1"),
    ("Statement", "Order", "association", "0..1", "1..*", "BR-22.2"),
    ("Statement", "Payment", "composition", "1", "0..*", "BR-22.7"),
    ("Supplier", "PaymentMethod", "composition", "1", "0..*", "BR-22.12, Q-87"),
    ("PaymentMethod", "Payment", "association", "1", "0..*", "BR-22.13, Q-87"),
    ("Bank", "PaymentMethod", "association", "0..1", "0..*", "BR-22.12, Q-93"),
    ("UserAccount", "NotificationOutbox", "association", "1", "0..*", "NFR-13"),
]

# Tên association (tiếng Anh, cụm động từ, đọc từ class đầu sang class sau của RELATIONS; câu hỏi 3 của
# design/class/drawing-rules.md, chốt 17/11/2026). Composition không đặt tên: thoi đặc đã thể hiện toàn thể và bộ phận.
RELATION_NAMES = {
    ("Employee", "CompanyUserAccount"): "has",
    ("Supplier", "SupplierUserAccount"): "has",
    ("Department", "Employee"): "groups",
    ("Province", "Ward"): "contains",
    ("Ward", "Address"): "contains",
    ("Address", "Company"): "locates",
    ("Supplier", "Ward"): "delivers to",
    ("Supplier", "MealType"): "serves",
    ("PlatformAdminAccount", "VerificationSubmission"): "reviews",
    ("PlatformAdminAccount", "CompanyLockLog"): "performs",
    ("Company", "Invitation"): "sends",
    ("Supplier", "Invitation"): "receives",
    ("Company", "Partnership"): "joins",
    ("Supplier", "Partnership"): "joins",
    ("Dish", "DishCategory"): "belongs to",
    ("DishCategory", "DishStructureItem"): "classifies",
    ("DishCategory", "PortionDishGroup"): "is required in",
    ("PortionDishGroup", "DishStructureItem"): "includes",
    ("MealPackage", "TemplatePriceItem"): "has sample price",
    ("Partnership", "Contract"): "results in",
    ("ContractTemplate", "Contract"): "is template of",
    ("MealType", "ContractScope"): "is covered by",
    ("Contract", "ContractTerminationRequest"): "has",
    ("UserAccount", "ContractTerminationRequest"): "submits",
    ("Address", "DeliveryAddress"): "locates",
    ("Address", "Kitchen"): "locates",
    ("Kitchen", "Contract"): "serves",
    ("MealType", "MealShift"): "is type of",
    ("Dish", "DefaultDish"): "is chosen as",
    ("ServingMenu", "DishStructureItem"): "sets default for",
    ("MealShift", "ShiftDay"): "is scheduled as",
    ("DishStructureItem", "MenuCell"): "defines",
    ("ServingMenu", "MenuCell"): "is laid out as",
    ("Dish", "MenuCell"): "fills",
    ("Employee", "MealRegistration"): "places",
    ("ShiftDay", "MealRegistration"): "receives",
    ("MealRegistration", "Dish"): "selects",
    ("ServingMenu", "MealRegistration"): "is chosen in",
    ("Portion", "MealRegistration"): "is chosen in",
    ("Contract", "Order"): "generates",
    ("ShiftDay", "Order"): "produces",
    ("Order", "MealRegistration"): "aggregates",
    ("MealType", "MealRegistration"): "is booked as",
    ("UserAccount", "Order"): "confirms",
    ("Contract", "Statement"): "is billed in",
    ("Statement", "Order"): "covers",
    ("PaymentMethod", "Payment"): "is used in",
    ("UserAccount", "NotificationOutbox"): "receives",
}

# Kế thừa: (lớp con, lớp cha, nguồn). Lớp cha trừu tượng; cách ánh xạ sang ERD theo ERD_INHERITANCE:
# "single_table" = một bảng của lớp cha có cột account_type; "concrete" = không có bảng lớp cha, cột chép xuống bảng con.
GENERALIZATIONS = [
    ("CompanyUserAccount", "UserAccount", "ADR-006, actors.md"),
    ("SupplierUserAccount", "UserAccount", "ADR-006, actors.md"),
    ("PlatformAdminAccount", "UserAccount", "ADR-006, actors.md"),
    ("Company", "Organization", "ADR-001"),
    ("Supplier", "Organization", "ADR-001"),
]
ABSTRACT = {"UserAccount", "Organization"}
# Association Class (CD-13, câu hỏi 5): class -> cặp lớp của association nhiều–nhiều mà class này mô tả.
# Dùng khi quan hệ nhiều–nhiều có dữ liệu riêng và mỗi cặp đối tượng chỉ có một link.
ASSOCIATION_CLASSES = {"DefaultDish": ("ServingMenu", "DishStructureItem")}
# Tên bảng nối của quan hệ nhiều–nhiều trong ERD khi muốn ngắn gọn hơn tên ghép mặc định <bảng>_<bảng>.
JOIN_TABLE_NAMES = {("PortionDishGroup", "DishStructureItem"): "portion_item"}
# Tên bảng khác tên class viết snake_case: tránh từ khóa dành riêng của SQL (EK-09, ADR-004 chốt 19/11/2026).
TABLE_NAMES = {"Order": "meal_order"}
# Bảng kỹ thuật: chỉ có trên ERD, không có class (câu hỏi 8 của design/class/drawing-rules.md).
# Tên bảng -> (bảng được tham chiếu, các cột (tên, kiểu SQL, NOT NULL, nguồn), nguồn của bảng).
TECH_TABLES = {
    "refresh_token": ("user_account", [
        ("token_hash", "varchar(64)", True, "ADR-004: chỉ lưu bản băm của refresh token"),
        ("expires_at", "timestamptz", True, "ADR-004: hạn tuyệt đối của refresh token"),
        ("last_used_at", "timestamptz", True, "NFR-01: hết phiên sau 30 phút không thao tác"),
        ("revoked_at", "timestamptz", False, "BR-42.4, Q-64: thu hồi khi đăng xuất, khóa tài khoản hoặc doanh nghiệp"),
        ("replaced_by_id", "bigint", False, "UC-03: token thay thế khi xoay vòng, dùng lại token cũ trong 10 giây")],
        "ADR-004 xác thực bằng JWT"),
    "account_token": ("user_account", [
        ("token_hash", "varchar(64)", True, "BR-01.7: chỉ lưu bản băm của token trong link"),
        ("purpose", "varchar(30)", True, "0.2: ACTIVATION, SET_PASSWORD, RESET_PASSWORD"),
        ("expires_at", "timestamptz", True, "BR-01.7: link kích hoạt hiệu lực 24 giờ"),
        ("used_at", "timestamptz", False, "UC-01 ngoại lệ 7.1: link dùng một lần; gửi lại thì link cũ hết hiệu lực")],
        "0.2, UC-01, UC-04, UC-41 token trong link gửi qua email"),
    "pending_registration": ("user_account", [
        ("organization_type", "varchar(30)", True, "BR-01.1: mã số thuế duy nhất theo loại tổ chức"),
        ("tax_code", "varchar(20)", True, "BR-01.1, BR-01.8: mã số thuế chuẩn hóa, kiểm trùng khi chờ kích hoạt"),
        ("form_data", "jsonb", True, "BR-01.10: thông tin công ty đã khai, chưa tạo doanh nghiệp (BR-01.8)"),
        ("status", "varchar(30)", True, "BR-01.8: PENDING, ACTIVATED, CANCELLED"),
        ("created_at", "timestamptz", True, "BR-01.8: tự hủy sau 7 ngày")],
        "BR-01.8, Q-60 bản đăng ký chờ kích hoạt"),
}
ERD_INHERITANCE = {"UserAccount": "single_table", "Organization": "concrete"}

# Class Diagram tách thành 4 sơ đồ theo nhóm nghiệp vụ (CD: không dồn mọi thứ vào một bản vẽ; câu hỏi 7 của
# design/class/drawing-rules.md). Mỗi sơ đồ: (tên file, các hàng class từ trái sang phải). Class của nhóm khác được
# vẽ lại để thể hiện quan hệ; quan hệ được vẽ khi cả hai đầu cùng có trên sơ đồ.
CLASS_DIAGRAMS = [
    # Sơ đồ tổng hợp: mọi class và mọi quan hệ của 4 sơ đồ nhóm bên dưới, xếp theo luồng nghiệp vụ từ trên xuống.
    ("class-0-tong-hop", [
        ["NotificationOutbox", "UserAccount", "Organization"],
        ["PlatformAdminAccount", "CompanyUserAccount", "SupplierUserAccount", "Province", "Ward", "Address"],
        ["Department", "Employee", "Company", "CompanyLockLog", "Invitation", "Partnership", "Supplier", "Kitchen",
         "VerificationSubmission", "SupplierMenuPhoto"],
        ["ContractTemplate", "Contract", "PriceListVersion", "PriceListPackage", "TemplatePriceItem", "MealPackage",
         "Dish", "DishCategory"],
        ["MealType", "ContractScope", "DeliveryAddress", "MealShift", "ServingMenu", "DefaultDish", "Portion",
         "PortionDishGroup", "DishStructureItem"],
        ["Bank", "PaymentMethod", "Statement", "Payment", "Order", "OrderLine", "MealRegistration", "WeeklyMenu", "ShiftDay",
         "MenuCell"]]),
    ("class-1-tai-khoan-nha-cung-cap", [
        ["NotificationOutbox", "UserAccount", "Organization"],
        ["PlatformAdminAccount", "CompanyUserAccount", "SupplierUserAccount"],
        ["Province", "Ward", "Address"],
        ["Employee", "Company", "Supplier", "Kitchen"],
        ["Department", "CompanyLockLog", "Invitation", "Partnership", "VerificationSubmission", "SupplierMenuPhoto"]]),
    ("class-2-mon-goi-suat", [
        ["Supplier"],
        ["TemplatePriceItem", "MealPackage", "Dish", "DishCategory"],
        ["Portion", "PortionDishGroup", "DishStructureItem"]]),
    ("class-3-bang-gia-hop-dong", [
        ["Partnership", "PriceListVersion", "PriceListPackage", "MealPackage"],
        ["ContractTemplate", "Contract", "ContractTerminationRequest", "Kitchen"],
        ["MealType", "ContractScope", "DeliveryAddress", "Address", "Ward"]]),
    ("class-4-thuc-don-dat-mon-thanh-toan", [
        ["MealType", "MealShift", "Contract", "Statement", "Payment", "PaymentMethod", "Bank"],
        ["ServingMenu", "WeeklyMenu", "Order", "OrderLine"],
        ["DefaultDish", "ShiftDay", "MealRegistration", "Employee"],
        ["Dish", "DishStructureItem", "MenuCell", "Portion"]]),
]
