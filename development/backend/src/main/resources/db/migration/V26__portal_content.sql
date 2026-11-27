-- Nội dung các trang giới thiệu cho khách, quản trị nền tảng sửa được (design/ui/cong-thong-tin-khach.md mục 10).
-- Ngoài 26 UC giai đoạn 1; chưa đưa vào ERD, Class Diagram và báo cáo. Một dòng duy nhất (id = 1), nội dung dạng JSON.
-- Không đặt khóa ngoại tới user_account: chỉ lưu họ tên người sửa gần nhất để hiển thị.
CREATE TABLE portal_content (
  id SMALLINT PRIMARY KEY CHECK (id = 1),
  content JSONB NOT NULL,
  version BIGINT NOT NULL DEFAULT 0,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_by_name VARCHAR(255)
);

-- Nội dung mặc định theo thiết kế đã xác nhận 26/11/2026.
INSERT INTO portal_content (id, content) VALUES (1, '{
  "home": {
    "heroTitle": "Kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp",
    "heroLead": "Tìm nhà cung cấp đã được xác minh, thống nhất bảng giá và hợp đồng ngay trên hệ thống, để nhân viên tự đặt suất ăn theo thực đơn tuần.",
    "steps": [
      {
        "title": "Tìm và mời hợp tác",
        "text": "Doanh nghiệp lọc nhà cung cấp theo khu vực giao, số suất, ca phục vụ, mức giá rồi gửi lời mời."
      },
      {
        "title": "Thống nhất bảng giá",
        "text": "Nhà cung cấp gửi bảng giá theo gói suất; bảng giá chỉ có hiệu lực khi doanh nghiệp xác nhận."
      },
      {
        "title": "Lập hợp đồng",
        "text": "Nhà cung cấp gửi hợp đồng kèm file PDF; doanh nghiệp xác nhận trên hệ thống."
      },
      {
        "title": "Công bố thực đơn tuần",
        "text": "Nhà cung cấp lập ca ăn và thực đơn tuần cho từng hợp đồng."
      },
      {
        "title": "Nhân viên tự đặt món",
        "text": "Nhân viên đặt suất trong giờ mở ca; tới giờ đóng ca, hệ thống chốt số lượng và lập đơn."
      },
      {
        "title": "Giao nhận và thanh toán",
        "text": "Doanh nghiệp xác nhận số suất nhận được; nhà cung cấp lập bảng kê theo chu kỳ Ngày, Tuần, Tháng hoặc Quý của hợp đồng."
      }
    ],
    "company": {
      "points": [
        "Tìm và so sánh nhà cung cấp đã xác minh",
        "Xác nhận bảng giá, hợp đồng",
        "Tạo tài khoản cho từng nhân viên"
      ],
      "note": null
    },
    "employee": {
      "points": [
        "Xem thực đơn tuần",
        "Tự đặt suất trong giờ mở ca",
        "Đổi hoặc hủy lượt đặt trước giờ đóng ca"
      ],
      "note": "Tài khoản nhân viên do Admin doanh nghiệp tạo."
    },
    "supplier": {
      "points": [
        "Hồ sơ công khai sau khi được xác minh",
        "Nhận lời mời hợp tác",
        "Quản lý món, gói suất, thực đơn, giao hàng và bảng kê"
      ],
      "note": null
    },
    "faq": [
      {
        "question": "Giá trên hồ sơ nhà cung cấp có phải giá chính thức không?",
        "answer": "Không. Đó là giá tham khảo; giá chính thức theo bảng giá hai bên xác nhận."
      },
      {
        "question": "Khi nào nhà cung cấp xuất hiện trên trang tìm kiếm?",
        "answer": "Khi quản trị nền tảng đã xác minh tài khoản và nhà cung cấp đã khai đủ thông tin bắt buộc của hồ sơ."
      },
      {
        "question": "Nhân viên đặt suất ăn như thế nào?",
        "answer": "Admin doanh nghiệp tạo tài khoản cho từng nhân viên có email. Nhân viên tự đặt suất trong giờ mở ca; tới giờ đóng ca, số lượng được chốt."
      },
      {
        "question": "Thanh toán diễn ra thế nào?",
        "answer": "Theo chu kỳ ghi trong hợp đồng. Nhà cung cấp lập bảng kê; doanh nghiệp thanh toán bằng chuyển khoản (có mã VietQR) hoặc tiền mặt theo phương thức nhà cung cấp khai báo, nhà cung cấp xác nhận đã thu. Nền tảng không thu tiền thay hai bên."
      },
      {
        "question": "Một email đăng ký được mấy tài khoản?",
        "answer": "Một email chỉ có một tài khoản trên toàn nền tảng."
      }
    ]
  },
  "forCompanies": {
    "lead": "Quản lý suất ăn của nhân viên với các nhà cung cấp đang hợp tác, từ bảng giá, hợp đồng tới đơn hàng và thanh toán.",
    "steps": [
      "Đăng ký tài khoản công ty và kích hoạt qua link trong email.",
      "Tìm nhà cung cấp và gửi lời mời hợp tác.",
      "Xem và xác nhận bảng giá; từ chối thì ghi lý do.",
      "Xác nhận hợp đồng trên hệ thống, kèm bản scan nếu có.",
      "Tạo tài khoản cho từng nhân viên; nhân viên tự đặt mật khẩu qua email.",
      "Xác nhận số suất nhận được khi nhà cung cấp giao hàng.",
      "Xem bảng kê và thanh toán theo chu kỳ của hợp đồng."
    ],
    "highlightTitle": "Một doanh nghiệp, nhiều nhà cung cấp",
    "highlightText": "Doanh nghiệp có thể hợp tác với nhiều nhà cung cấp cùng lúc; dữ liệu đơn hàng và thanh toán tách theo từng hợp đồng.",
    "ctaTitle": "Bắt đầu với tài khoản doanh nghiệp"
  },
  "forSuppliers": {
    "lead": "Giới thiệu bếp tới doanh nghiệp, nhận lời mời hợp tác và quản lý thực đơn, giao hàng, bảng kê trên một tài khoản.",
    "steps": [
      "Đăng ký kèm giấy phép kinh doanh và kích hoạt qua email.",
      "Hoàn thiện hồ sơ: khu vực giao, năng lực phục vụ, ca phục vụ, giấy chứng nhận an toàn thực phẩm, ảnh thực đơn mẫu; gửi xác minh.",
      "Quản trị nền tảng xác minh; từ lúc đó nhà cung cấp hiện trên trang tìm kiếm.",
      "Chuẩn bị ngân hàng món, gói suất mẫu và giá tham khảo.",
      "Nhận lời mời, gửi bảng giá và hợp đồng cho doanh nghiệp.",
      "Lập ca ăn, thực đơn tuần; giao hàng theo đơn đã chốt.",
      "Lập bảng kê và ghi nhận thanh toán."
    ],
    "note": "Mỗi nhà cung cấp dùng một tài khoản cho mọi chức năng.",
    "ctaTitle": "Đưa bếp của bạn lên nền tảng"
  },
  "footer": {
    "description": "Nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp.",
    "bottomNote": "Đồ án môn Lập trình WWW Java, Nhóm 14."
  }
}'::jsonb);
