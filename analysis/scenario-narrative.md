# Kịch bản vận hành hệ thống, bản văn xuôi

> Bản kể liền mạch toàn bộ quy trình, từ lúc hai bên tham gia nền tảng tới khi kết thúc hợp tác. Dùng cho báo cáo mục **3.1 Khảo sát nghiệp vụ** và để thành viên mới đọc hiểu nhanh.
> Bản này mô tả **phạm vi giai đoạn 1** (ADR-006). Các tính năng giai đoạn 2 chỉ được nêu tóm tắt ở mục cuối.
> Quy tắc chi tiết, trạng thái và các quyết định nằm trong `analysis/scenario.md`. Khi hai file khác nhau, **`scenario.md` là bản chuẩn**.
> Tên doanh nghiệp và tên người trong kịch bản đều là hư cấu.

---

## 1. Bối cảnh

Công ty trách nhiệm hữu hạn (TNHH) Công nghệ An Phát có khoảng 80 nhân viên làm việc tại văn phòng ở Phường Tân Thuận, Thành phố Hồ Chí Minh, và mỗi ngày lo một bữa trưa cho nhân viên. Chị Lan, Trưởng phòng Hành chính Nhân sự, phải gom số suất qua nhóm chat và file Excel, thỏa thuận giá bằng lời với nhà bếp và mất nhiều ngày đối chiếu tiền cuối tháng. Công ty Suất ăn Phúc Lộc, nhà cung cấp suất ăn công nghiệp do anh Tâm quản lý, thì khó tìm khách mới, báo giá qua Zalo dễ nhầm lẫn, số suất thay đổi sát giờ nấu và thu tiền chậm. Hai bên chọn **nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn**, một hệ thống phần mềm cung cấp dưới dạng dịch vụ dùng chung cho nhiều doanh nghiệp và nhiều nhà cung cấp, trong đó dữ liệu của mỗi tổ chức được tách biệt hoàn toàn.

## 2. Tham gia nền tảng (UC-01, UC-02, UC-06)

Chị Lan đăng ký tài khoản **"Dành cho công ty"** với tên pháp lý, mã số thuế, địa chỉ theo đơn vị hành chính hai cấp, quy mô nhân sự và thông tin liên hệ. Mã số thuế không được trùng với doanh nghiệp khác đã kích hoạt, và email đăng nhập là duy nhất trên toàn nền tảng. Sau khi kích hoạt qua email, chị trở thành **Admin doanh nghiệp** và dùng hệ thống được ngay, vì doanh nghiệp là bên mua nên không cần duyệt. Anh Tâm đăng ký tài khoản **"Nhà cung cấp"**, đính kèm giấy chứng nhận đăng ký kinh doanh và có thể thêm giấy chứng nhận an toàn thực phẩm để hồ sơ có nhãn tương ứng. Phúc Lộc ở trạng thái *Chờ xác minh*: được chuẩn bị dữ liệu nhưng chưa hiện trên trang tìm kiếm, cho tới khi quản trị nền tảng kiểm tra giấy tờ và chuyển sang *Đã xác minh*. Mọi việc phía nhà cung cấp, kể cả việc của bếp trưởng và tài xế, đều thao tác trên một tài khoản **Admin nhà cung cấp** duy nhất.

## 3. Nhà cung cấp chuẩn bị dữ liệu (UC-11, UC-25, UC-28, UC-16)

Anh Tâm hoàn thiện **hồ sơ công khai** gồm ảnh bếp và suất ăn, khu vực giao hàng, năng lực từ 50 tới 1.500 suất mỗi ngày, các ca phục vụ được, suất mặn và suất chay. Chị Mai, bếp trưởng, xây dựng **ngân hàng món ăn**: mỗi món có mã riêng và thuộc một hoặc nhiều **nhóm món** như món mặn, món chay, canh, xào, tráng miệng. Anh Tâm lập **bảng giá mẫu** theo **gói suất**, vì suất ăn công nghiệp tính giá theo gói chứ không theo món. Mỗi gói có một **cơ cấu suất**: suất gồm các phần (phần mặn, phần chay); mỗi phần gồm các nhóm món, là món chính hoặc món phụ; mỗi nhóm có một số **cơ cấu món**, mỗi cơ cấu món là một dòng trên thực đơn; **số lượng chọn** cho biết nhân viên được chọn tối đa mấy món trong nhóm, và khi bằng số dòng của nhóm thì cả nhóm đi kèm. Cơ cấu suất là cam kết với khách hàng nên chỉ khai một lần trong gói. Phúc Lộc có ba gói mẫu là Suất thường 35.000đ, Suất tăng cường 40.000đ (mỗi phần thêm một món tráng miệng) và Suất cải thiện 45.000đ (phần mặn có hai món mặn), hiện trên hồ sơ công khai dưới dạng giá tham khảo.

## 4. Tìm kiếm và kết nối hợp tác (UC-12 đến UC-14)

Chị Lan tìm nhà cung cấp theo khu vực giao (mặc định là phường của công ty), năng lực, suất chay, ca phục vụ và mức giá; kết quả chỉ gồm nhà cung cấp đã được xác minh. Sau khi xem hồ sơ Phúc Lộc, chị gửi **lời mời hợp tác** gồm thông tin công ty, số điện thoại, yêu cầu gửi bảng giá và lời nhắn. Lời mời chỉ là một kênh liên hệ, doanh nghiệp vẫn có thể gọi trực tiếp cho nhà cung cấp. Anh Tâm nhận email, gọi lại trao đổi số suất, giờ ăn và ngân sách ngoài hệ thống, rồi **chấp nhận** lời mời. Quan hệ hợp tác giữa hai bên được tạo; ở giai đoạn này, kết nối luôn bắt đầu từ phía doanh nghiệp.

## 5. Báo giá và xác nhận bảng giá (UC-16, UC-17)

Anh Tâm gửi **bảng giá phiên bản 1** chép từ bảng giá mẫu, kèm ngày áp dụng đề xuất và ghi chú "giá đã gồm vận chuyển trong khu vực, chưa gồm thuế giá trị gia tăng (VAT)". Chị Lan **từ chối** và nêu lý do. Sau khi thương lượng, anh Tâm tạo **phiên bản 2** với Suất thường 33.000đ, Suất tăng cường 38.000đ, Suất cải thiện 43.000đ, và chị Lan **xác nhận**. Việc xác nhận ngăn nhà cung cấp nhập một mức giá khác với mức đã thương lượng. Mọi thay đổi về giá hoặc cơ cấu gói sau đó đều tạo phiên bản mới và chờ doanh nghiệp xác nhận lại. Giá áp theo **ngày phục vụ**, đơn giá được lưu cố định vào đơn khi chốt, và nhân viên đặt món chỉ thấy tên gói, không thấy giá.

## 6. Lập và xác nhận hợp đồng (UC-18, UC-19)

Anh Tâm lập hợp đồng **HĐ-2026-0015** từ mẫu của nền tảng; thông tin hai bên được tự điền từ hồ sơ. Hợp đồng ghi phạm vi (bữa trưa, Thứ Hai đến Thứ Sáu, dự kiến từ 50 đến 70 suất mỗi ngày), **địa chỉ giao hàng**, thời hạn từ 12/10/2026 đến 11/10/2027, **chu kỳ thanh toán theo tháng** với hạn 10 ngày và thời hạn báo trước 30 ngày khi đơn phương chấm dứt. Hợp đồng không ghi giá mà dẫn chiếu bảng giá đã được xác nhận trên hệ thống. Anh Tâm xuất hợp đồng ra tệp Portable Document Format (PDF) và gửi email; hai bên ký bản giấy ngoài hệ thống. Chị Lan **xác nhận hợp đồng** và đính kèm bản scan có chữ ký. Hợp đồng ở trạng thái *Chờ hiệu lực*, đến ngày bắt đầu thì hệ thống tự chuyển sang **Hiệu lực**. Từ khi hợp đồng được xác nhận, nhà cung cấp thiết lập được khung và thực đơn tuần; đặt món và đơn hàng chỉ phát sinh cho ngày phục vụ nằm trong thời hạn hợp đồng. Nội dung hợp đồng giữ nguyên trong thời gian hiệu lực.

## 7. Tạo tài khoản nhân viên (UC-04)

Chị Lan tạo tài khoản cho **từng nhân viên** với mã nhân viên, họ tên, phòng ban, email và số điện thoại. Mọi nhân viên đều cần email để nhận thư tự đặt mật khẩu. Nhân viên nghỉ việc bị vô hiệu hóa tài khoản chứ không bị xóa, để giữ lịch sử đặt món. Chị nâng anh Quang lên **Admin** để cùng quản lý; công ty luôn còn ít nhất một Admin, và Admin vẫn đặt món như các nhân viên khác.

## 8. Thiết lập khung thực đơn (UC-26, UC-27)

Chị Mai tạo **ca Trưa** cho An Phát: mở đặt món lúc 14:00 ngày hôm trước, đóng và chốt số lượng lúc 09:00 ngày phục vụ, giao dự kiến 11:15. Trong ca, chị tạo ba **thực đơn phục vụ**, mỗi thực đơn gắn với một gói đã được xác nhận: Suất thường và Suất tăng cường cho Thứ Hai đến Thứ Năm, Suất cải thiện cho Thứ Sáu. Ca phục vụ những ngày có thực đơn phục vụ. Thực đơn phục vụ dùng lại cơ cấu suất của gói, trong đó mỗi phần có đúng một nhóm món chính; chị chỉ chọn sẵn **món mặc định** cho từng cơ cấu món.

## 9. Lập và công bố thực đơn tuần (UC-29)

Chị Mai chọn hợp đồng, chọn Tuần 44 (từ 26/10 đến 01/11/2026) và **khởi tạo thực đơn tuần**. Hệ thống chép khung sang tuần mới và điền sẵn món mặc định. Chị chỉ điền hoặc đổi món ở từng dòng, không thêm hay bớt dòng, và mỗi dòng chỉ nhận món thuộc nhóm món của dòng. Chị **công bố** thực đơn trước hạn 17:00 Thứ Sáu 23/10; từ lúc đó nhân viên mới xem được. Món của một ngày sửa được tới giờ mở đặt món của ngày đó. Khi cơ cấu suất đổi theo phiên bản bảng giá mới, các tuần đã khởi tạo tự cập nhật và nhà cung cấp được báo những ô cần điền. Nếu tới giờ mở đặt món mà còn ô trống, ô đó lấy món mặc định; không có món mặc định thì dòng tạm ẩn trong ngày và doanh nghiệp được báo suất ăn thiếu món nào.

## 10. Nhân viên đặt món (UC-32)

Lúc 14:00 Chủ Nhật 25/10, ca Trưa của ngày Thứ Hai mở đặt món. Anh Minh chọn Suất thường, phần mặn, món Cá basa sốt cà; các nhóm món phụ chỉ có một món nên tự động đi kèm. Chị Hoa chọn Suất thường, phần chay; phần chay chỉ có một món chính nên chị không phải chọn. Nhân viên được đổi hoặc hủy lựa chọn trước 09:00. Mỗi lần đặt cho một ngày, và mỗi người chỉ được một suất cho mỗi bữa mỗi ngày, tính chung cho mọi nhà cung cấp mà công ty đang hợp tác.

## 11. Chốt đơn và chuẩn bị (UC-34)

Đúng 09:00 Thứ Hai 26/10, hệ thống **tự động khóa ca** và gom các lượt đặt của An Phát thành một đơn hàng 60 suất: 48 Suất thường (24 thịt kho, 15 cá basa, 9 chay) và 12 Suất tăng cường, giá trị tạm tính 2.040.000đ. Đơn giá của từng gói được lưu cố định vào đơn. Hai bên cùng nhận thông báo; chị Mai xem số suất theo gói, phần và số phần từng món để bếp nấu.

## 12. Giao nhận (UC-37, UC-38)

Anh Hùng, tài xế của Phúc Lộc, bấm **Xuất giao** khi rời bếp và **Đã giao** khi tới phòng ăn; hệ thống ghi giờ giao thực tế. Chị Lan kiểm đếm, thấy một suất thường bị đổ vỡ, nhập số thực nhận là 47 Suất thường và 12 Suất tăng cường kèm lý do, rồi bấm **Xác nhận nhận hàng**. Đơn chuyển sang *Hoàn thành*. Với chu kỳ thanh toán theo tháng, tài xế bàn giao ngay; nếu thanh toán theo ngày, doanh nghiệp trả tiền rồi mới nhận hàng. Nếu doanh nghiệp quên xác nhận, sau 2 giờ kể từ giờ giao thực tế nhà cung cấp được **đánh dấu hoàn thành** đơn, và số suất đã giao được coi là số suất chấp nhận.

## 13. Đối soát và thanh toán (UC-22)

Khi đơn hoàn thành, hệ thống tính **giá trị đơn** bằng số suất chấp nhận nhân đơn giá; ví dụ đơn ngày 26/10 có giá trị 2.007.000đ. Theo chu kỳ tháng, ngày 02/11 Phúc Lộc lập **bảng kê tháng 10**: hệ thống gom 198 Suất thường, 46 Suất tăng cường, 64 Suất cải thiện, tổng **11.034.000đ**, và đề xuất hạn thanh toán 10/11/2026. Bảng kê nằm ở dạng nháp cho tới khi Phúc Lộc kiểm tra hạn thanh toán và gửi đi; lúc đó bảng kê nhận số BK-2026-00003 và chị Lan nhận email. Bảng kê tổng hợp từ các đơn đã có số suất xác nhận nên doanh nghiệp không phải xác nhận lại, và bảng kê đã gửi thì không bị sửa. Với chu kỳ theo ngày, hệ thống tự lập và gửi cho mỗi đơn một bảng kê riêng ngay khi đơn hoàn thành. Phúc Lộc tự khai các **phương thức thanh toán** nhận tiền (tiền mặt, chuyển khoản kèm tài khoản ngân hàng); hợp đồng không ghi phương thức để hai bên đổi cách trả khi cần, chẳng hạn lúc ngân hàng gặp sự cố. Chị Lan mở bảng kê, chọn chuyển khoản và bấm **Thanh toán**; hệ thống tạo một **phiếu thanh toán** chờ xác nhận với số tiền bằng số còn phải thu, kèm tài khoản của Phúc Lộc và mã phiếu để ghi vào nội dung chuyển khoản. An Phát chuyển khoản; anh Tâm kiểm tra tài khoản ngân hàng rồi **xác nhận đã thu** trên phiếu cùng số tiền thực nhận và mã giao dịch, và bảng kê chuyển sang *Đã thanh toán*. Quá hạn mà chưa thu đủ thì hệ thống tự gửi email nhắc doanh nghiệp. Cả hai bên xem được **sổ đối soát** gồm số đặt, số giao, số chấp nhận, đã thu và còn nợ.

## 14. Kết thúc hợp tác (UC-21)

Ngày 01/03/2027, An Phát chuyển văn phòng ra ngoài khu vực giao của Phúc Lộc nên chị Lan gửi **thông báo đơn phương chấm dứt** kèm lý do. Với thời hạn báo trước 30 ngày, ngày chấm dứt sớm nhất là 31/03/2027, cũng là ngày phục vụ cuối. Trong thời gian chờ, hợp đồng ở trạng thái *Sắp chấm dứt*, vẫn vận hành bình thường và các trang của hợp đồng hiện cảnh báo; mỗi hợp đồng chỉ có một yêu cầu chấm dứt đang mở, và chị Lan được rút lại thông báo trước ngày chấm dứt. Từ 00:00 ngày 01/04/2027, hợp đồng chuyển sang *Đã chấm dứt*: hệ thống không cho tạo thực đơn hay đặt món cho ngày sau 31/03, hủy các lượt đặt chưa chốt và báo cho nhân viên, còn các đơn đã chốt vẫn được giao nhận và thanh toán. Phúc Lộc lập bảng kê cho kỳ cuối như mọi kỳ; đơn nào hoàn thành muộn hơn thì Phúc Lộc lập thêm một bảng kê cho chính kỳ đó. Quan hệ hợp tác và lịch sử bảng giá được giữ, nên muốn hợp tác lại chỉ cần lập hợp đồng mới. Nếu không chấm dứt sớm, hệ thống nhắc hai bên 30 ngày trước ngày hết hạn 11/10/2027. Muốn tiếp tục thì hai bên lập hợp đồng mới có thời hạn không giao với hợp đồng cũ và lập lại khung thực đơn; nếu không, hợp đồng tự hết hiệu lực từ ngày hôm sau và được xử lý như khi chấm dứt.

## 15. Hướng mở rộng ở giai đoạn 2

Giai đoạn 2 bổ sung những tính năng giúp vận hành linh hoạt hơn: nhà cung cấp tạo tài khoản và phân quyền cho bếp, tài xế; nhà cung cấp chủ động mời doanh nghiệp kết nối; phụ lục hợp đồng (đổi địa chỉ giao, chu kỳ thanh toán, gia hạn); điều chỉnh lịch phục vụ (ngày đặc biệt, ngày không phục vụ, đổi món đột xuất) và hủy phục vụ đột xuất; đặt hộ cho công nhân không có tài khoản; đơn bổ sung sau khi chốt; phiếu tổng hợp sản xuất và dự trù nguyên liệu; phát suất bằng mã QR tại nhà ăn; khiếu nại đơn và khoản điều chỉnh bảng kê; yêu cầu hỗ trợ và xử lý vi phạm; báo cáo và dashboard; cùng các tiện ích như chép thực đơn giữa khách hàng, nhân bản gói suất, mẫu hợp đồng riêng, chép khung từ hợp đồng cũ, nhiều bếp cho một nhà cung cấp và khóa doanh nghiệp đang có hợp đồng.

---

*Ngoài phạm vi giai đoạn 1: các tính năng ở mục 15 (ADR-006), hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba, một hợp đồng giao tới nhiều địa điểm.*
