# Tổng quan đề tài

> Nguồn của báo cáo Chương 1 (mục 1.1 đến 1.6). Đưa vào `analysis/report/DacTaHeThong - Nhom 14.docx` bằng `python3 analysis/report/tools/build_uc_section.py "analysis/report/DacTaHeThong - Nhom 14.docx"`: mỗi `##` là một đề mục 1.n, `###` là nhãn ý con, dòng `- ` là gạch đầu dòng. Viết theo `analysis/uc/writing-rules.md`, không ghi mã nội bộ trong câu. Dữ kiện lấy từ `CLAUDE.md`, `analysis/scenario.md`, `analysis/actors.md`, ADR-001, ADR-006 và `analysis/conclusion.md`.
> Lưu ý của nhóm khi viết: viết đoạn văn có liên kết, nêu vấn đề trước giải pháp, mục tiêu cụ thể, chỉ mô tả phạm vi thực sự triển khai, văn phong khách quan.
> Mục 1.5 b (Phạm vi kỹ thuật) bổ sung khi nhóm chốt công nghệ (ADR-004).

## 1.1. Giới thiệu đề tài

Việc tổ chức bữa ăn cho nhân viên thông qua nhà cung cấp suất ăn công nghiệp (NCC) bên ngoài đòi hỏi hai bên trao đổi thường xuyên về giá, số suất, thực đơn và thanh toán. Khi các trao đổi này diễn ra qua điện thoại, tin nhắn và bảng tính rời rạc, thông tin dễ sai lệch và khó đối chiếu. Đề tài xây dựng website quản lý suất ăn doanh nghiệp và thực đơn của NCC nhằm đưa toàn bộ quá trình hợp tác giữa hai bên lên một hệ thống chung.

Website hoạt động như một nền tảng trung gian dùng chung cho nhiều doanh nghiệp và nhiều NCC. Doanh nghiệp dùng nền tảng để tìm NCC, gửi lời mời hợp tác, xác nhận bảng giá và hợp đồng, quản lý nhân viên, xác nhận nhận hàng và theo dõi thanh toán. NCC dùng nền tảng để quản lý hồ sơ, món ăn, gói suất, bảng giá, hợp đồng, ca ăn và thực đơn tuần, giao hàng và ghi nhận tiền thu. Nhân viên doanh nghiệp xem thực đơn và tự đặt suất ăn của mình; hệ thống tự chốt số lượng khi hết giờ đặt và tạo bảng kê theo kỳ thanh toán.

## 1.2. Bối cảnh và lý do chọn đề tài

Ở phía doanh nghiệp, người phụ trách bữa ăn thường gom số suất qua nhóm chat hoặc file Excel, không nắm chính xác số người ăn từng loại suất, thỏa thuận giá bằng lời với nhà bếp và phải đối chiếu thủ công số suất với số tiền phải trả vào cuối kỳ. Ở phía NCC, việc tiếp cận khách hàng mới gặp khó khăn, báo giá qua tin nhắn dễ nhầm lẫn, số suất thay đổi sát giờ nấu làm khó việc chuẩn bị, và việc thu tiền bị chậm. Khi giá, số lượng và kết quả giao nhận không được ghi nhận ở một nơi mà cả hai bên cùng tin cậy, việc đối chiếu cuối kỳ tốn thời gian và dễ phát sinh tranh chấp.

Các vấn đề trên cho thấy nhu cầu về một hệ thống chung, trong đó mỗi thỏa thuận đều được bên còn lại xác nhận và mỗi số liệu đều truy được nguồn gốc. Cụ thể, giá chỉ có hiệu lực khi doanh nghiệp xác nhận, số suất được chốt tự động đúng giờ thay vì gom thủ công, và giá trị mỗi đơn được tính từ số suất doanh nghiệp đã xác nhận nhận. Đây là lý do nhóm chọn đề tài: xây dựng một nền tảng kết nối doanh nghiệp với NCC, số hóa quy trình từ lúc tìm kiếm đối tác tới khi thanh toán.

## 1.3. Mục tiêu đề tài

Mục tiêu tổng quát của đề tài là xây dựng một website cho phép doanh nghiệp và NCC thực hiện toàn bộ quá trình hợp tác cung cấp suất ăn trên một hệ thống thống nhất, với dữ liệu giá, số lượng và thanh toán được hai bên cùng xác nhận.

Để đạt mục tiêu đó, đề tài đặt ra các mục tiêu cụ thể sau. Thứ nhất, doanh nghiệp tìm được NCC theo khu vực giao, năng lực, loại suất và mức giá, rồi gửi lời mời hợp tác ngay trên hệ thống. Thứ hai, bảng giá được quản lý theo gói suất và có phiên bản; mỗi phiên bản, cũng như mỗi hợp đồng, chỉ có hiệu lực khi doanh nghiệp xác nhận, và đơn đã chốt giữ nguyên đơn giá tại thời điểm chốt. Thứ ba, NCC thiết lập ca ăn, thực đơn phục vụ và thực đơn tuần theo đúng cơ cấu suất đã cam kết trong bảng giá. Thứ tư, nhân viên tự đặt món trong khoảng thời gian mở ca, và hệ thống tự khóa đặt món, chốt số lượng đúng giờ đóng ca. Thứ năm, hệ thống ghi nhận giao nhận, tạo bảng kê theo chu kỳ thanh toán của hợp đồng (ngày, tuần, tháng hoặc quý) và theo dõi công nợ. Cuối cùng, dữ liệu của mỗi doanh nghiệp và mỗi NCC được tách biệt, mỗi tổ chức chỉ xem được dữ liệu của mình.

## 1.4. Đối tượng sử dụng

Hệ thống phục vụ năm nhóm người dùng. Khách là người chưa có tài khoản, được tìm kiếm và xem hồ sơ công khai của NCC, đăng ký tài khoản doanh nghiệp hoặc tài khoản NCC. Admin doanh nghiệp là người đại diện doanh nghiệp trên hệ thống: tìm NCC, gửi lời mời hợp tác, xác nhận bảng giá và hợp đồng, tạo tài khoản cho nhân viên, xác nhận nhận hàng, theo dõi thanh toán và chấm dứt hợp đồng; Admin doanh nghiệp đồng thời là nhân viên nên cũng đặt món được. Nhân viên doanh nghiệp xem thực đơn và tự đặt suất ăn của mình trong thời gian mở ca.

Về phía cung cấp, mỗi NCC dùng một tài khoản quản trị duy nhất cho mọi công việc, từ hồ sơ công khai, ngân hàng món ăn, gói suất, bảng giá, hợp đồng, ca ăn, thực đơn tuần tới giao hàng và ghi nhận thanh toán. Quản trị nền tảng xác minh tài khoản NCC trước khi NCC xuất hiện trên trang tìm kiếm, và khóa hoặc mở khóa tài khoản doanh nghiệp. Bên cạnh các nhóm người dùng, hệ thống có một bộ hẹn giờ tự thực hiện các việc theo lịch như chốt đơn khi đóng ca, chuyển trạng thái bảng giá và hợp đồng, tạo bảng kê và gửi nhắc hạn.

## 1.5. Phạm vi đề tài

### a. Phạm vi chức năng

Đề tài triển khai 26 use case, bao phủ toàn bộ chuỗi nghiệp vụ giữa doanh nghiệp và NCC. Nhóm tài khoản gồm đăng ký tài khoản doanh nghiệp và NCC, đăng nhập, quản lý tài khoản cá nhân và thông báo, quản lý nhân viên doanh nghiệp, xác minh NCC, khóa và mở khóa doanh nghiệp. Nhóm kết nối gồm quản lý hồ sơ công khai của NCC, tìm kiếm và xem hồ sơ NCC, gửi và phản hồi lời mời hợp tác. Nhóm bảng giá và hợp đồng gồm lập, gửi và xác nhận bảng giá, tạo, gửi và xác nhận hợp đồng, kết thúc hợp đồng khi hết hạn hoặc chấm dứt. Nhóm thực đơn gồm quản lý ngân hàng món và nhóm món, thiết lập gói suất mẫu và cơ cấu suất, thiết lập ca ăn, thực đơn phục vụ, lập và công bố thực đơn tuần. Nhóm đơn hàng gồm đặt món, chốt đơn, giao hàng và xác nhận nhận hàng. Nhóm thanh toán gồm đối soát bảng kê và ghi nhận thanh toán.

Hệ thống theo kiến trúc phần mềm cung cấp dưới dạng dịch vụ cho nhiều tổ chức (Multi-tenant Software as a Service, SaaS): một ứng dụng dùng chung cho nhiều doanh nghiệp và nhiều NCC, trong đó dữ liệu của mỗi tổ chức được tách biệt.

### b. Phạm vi kỹ thuật

//

### c. Giới hạn đề tài

Hệ thống chỉ tính tiền, đối soát và ghi nhận thanh toán; việc trả tiền giữa hai bên diễn ra ngoài hệ thống bằng tiền mặt hoặc chuyển khoản. Hợp đồng được hai bên ký trên bản giấy, hệ thống lưu bản scan, nếu có, làm bằng chứng. Mỗi NCC dùng một tài khoản quản trị và một bếp, mỗi nhân viên doanh nghiệp cần có email để tự đặt món, và mỗi email chỉ gắn với một tài khoản trên toàn nền tảng. Các tính năng mở rộng được trình bày ở mục Hướng phát triển.

## 1.6. Ý nghĩa và kết quả dự kiến

Về ý nghĩa thực tiễn, đề tài giúp doanh nghiệp nắm chính xác số suất của mỗi ngày, bảo đảm giá áp dụng đúng mức đã xác nhận và rút ngắn việc đối chiếu cuối kỳ, vì bảng kê được tổng hợp từ các đơn đã có số suất xác nhận. Đối với NCC, đề tài mở thêm kênh tiếp cận khách hàng qua hồ sơ công khai, cung cấp số lượng chốt đúng giờ làm cơ sở chuẩn bị và giúp theo dõi công nợ theo từng hợp đồng. Về mặt học thuật, đề tài là dịp để nhóm vận dụng quy trình phân tích, thiết kế và xây dựng một ứng dụng web nhiều người dùng với nghiệp vụ có trạng thái và tác vụ chạy theo lịch.

Kết quả dự kiến gồm ba sản phẩm. Sản phẩm thứ nhất là website vận hành được toàn bộ luồng nghiệp vụ của 26 use case, từ đăng ký, kết nối, bảng giá, hợp đồng, thực đơn, đặt món tới giao nhận và thanh toán. Sản phẩm thứ hai là bộ tài liệu đặc tả yêu cầu, gồm kịch bản nghiệp vụ, sơ đồ use case và đặc tả chi tiết từng use case. Sản phẩm thứ ba là bộ tài liệu thiết kế, gồm sơ đồ hoạt động, sơ đồ lớp và sơ đồ thực thể liên kết, cùng mã nguồn của hệ thống.
