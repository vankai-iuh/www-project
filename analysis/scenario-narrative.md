# Kịch bản vận hành hệ thống, bản văn xuôi

> Bản kể liền mạch toàn bộ quy trình, từ lúc hai bên tham gia nền tảng tới khi kết thúc hợp tác. Dùng cho báo cáo mục **3.1 Khảo sát nghiệp vụ** và để thành viên mới đọc hiểu nhanh.
> Bản này mô tả **phạm vi giai đoạn 1** (ADR-006). Các tính năng giai đoạn 2 chỉ được nêu tóm tắt ở mục cuối.
> Quy tắc chi tiết, trạng thái và các quyết định nằm trong `analysis/scenario.md`. Khi hai file khác nhau, **`scenario.md` là bản chuẩn**.
> Tên doanh nghiệp và tên người trong kịch bản đều là hư cấu.

---

## 1. Bối cảnh

Công ty trách nhiệm hữu hạn (TNHH) Công nghệ An Phát là một doanh nghiệp phát triển phần mềm, có văn phòng ở tầng 8 tòa nhà Tân Thuận Tower (Phường Tân Thuận, Thành phố Hồ Chí Minh), với khoảng 80 nhân viên làm việc tại văn phòng. Mỗi ngày công ty lo một bữa trưa cho nhân viên. Trước đây, chị Lan, Trưởng phòng Hành chính Nhân sự, phải gom số suất qua nhóm chat và file Excel. Chị thường không biết chính xác bao nhiêu người ăn chay, giá cả thì trao đổi miệng với nhà bếp, và cuối tháng mất nhiều ngày ngồi đối chiếu số suất với tiền phải trả.

Công ty Suất ăn Phúc Lộc là một nhà cung cấp suất ăn công nghiệp có bếp trung tâm B01 tại Phường Tân Mỹ. Anh Tâm, quản lý của Phúc Lộc, cũng gặp những khó khăn tương tự ở phía mình: khó tìm khách mới, báo giá qua Zalo dễ nhầm lẫn, số suất thay đổi sát giờ nấu, và thu tiền chậm.

Cả hai bên quyết định dùng **nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn**. Đây là một hệ thống phần mềm cung cấp dưới dạng dịch vụ (SaaS) dùng chung cho nhiều doanh nghiệp và nhiều nhà cung cấp, trong đó dữ liệu của mỗi tổ chức được tách biệt hoàn toàn.

## 2. Tham gia nền tảng (UC-01, UC-02, UC-06)

Ngày 01/10/2026, chị Lan vào nền tảng và chọn đăng ký tài khoản **"Dành cho công ty"**. Chị khai tên pháp lý, mã số thuế, địa chỉ công ty, quy mô nhân sự và thông tin liên hệ. Địa chỉ được nhập theo đơn vị hành chính hai cấp (từ cấp Tỉnh/Thành phố tới cấp Phường/Xã), trong đó Phường/Xã chọn từ danh mục của hệ thống. Mã số thuế không được trùng với một doanh nghiệp khác đã kích hoạt trên nền tảng: nếu trùng, hệ thống chặn đăng ký và hướng dẫn liên hệ quản trị. Bản ghi công ty chỉ được tạo khi chị kích hoạt tài khoản, và mã số thuế được kiểm tra lại lúc đó. Email đăng nhập cũng là duy nhất trên toàn nền tảng. Sau khi kích hoạt qua email, chị Lan trở thành **Admin doanh nghiệp** và dùng hệ thống được ngay. Doanh nghiệp là bên mua nên không cần qua bước duyệt.

Phía nhà cung cấp, anh Tâm đăng ký tài khoản **"Nhà cung cấp"**, khai thông tin pháp lý, địa chỉ bếp và đính kèm giấy chứng nhận đăng ký kinh doanh. Anh cũng tải lên giấy chứng nhận an toàn thực phẩm. Giấy này không bắt buộc, nhưng giúp hồ sơ có nhãn "Có chứng nhận an toàn thực phẩm" và tăng uy tín. Tài khoản của Phúc Lộc ở trạng thái *Chờ xác minh*: anh Tâm đã đăng nhập và chuẩn bị dữ liệu được, nhưng Phúc Lộc chưa hiện trên trang tìm kiếm. Hai ngày sau, quản trị nền tảng kiểm tra mã số thuế và giấy đăng ký kinh doanh rồi chuyển Phúc Lộc sang *Đã xác minh*.

Phúc Lộc dùng một tài khoản **Admin nhà cung cấp** duy nhất do anh Tâm đăng ký. Mọi việc phía nhà cung cấp, từ khai món, lập bảng giá, lập thực đơn tới giao hàng và ghi nhận thanh toán, đều thao tác trên tài khoản này; chị Mai, bếp trưởng, và anh Hùng, tài xế, cũng làm việc trên hệ thống qua tài khoản đó.

## 3. Nhà cung cấp chuẩn bị dữ liệu (UC-11, UC-25, UC-28, UC-16)

Trong lúc chờ xác minh, anh Tâm hoàn thiện **hồ sơ công khai** của Phúc Lộc. Hồ sơ gồm ảnh bếp và ảnh suất ăn, khu vực giao hàng (Phường Tân Thuận, Tân Mỹ, Tân Hưng, Xã Nhà Bè), năng lực từ 50 tới 1.500 suất mỗi ngày, các ca phục vụ được (trưa, chiều), có cả suất mặn và suất chay.

Chị Mai xây dựng **ngân hàng món ăn**. Mỗi món có mã riêng, thuộc một hoặc nhiều **nhóm món** (món mặn, món chay, cơm, canh, xào, tráng miệng…). Ví dụ Thịt kho tàu (M01) thuộc nhóm Món mặn; Rau muống xào tỏi (P03) thuộc cả nhóm Xào và Xào chay. Ở giai đoạn này, ngân hàng món chỉ quản lý món; danh mục nguyên liệu và định lượng (lượng nguyên liệu cho một phần, dùng để tính nguyên liệu cần mua) để dành cho giai đoạn sau.

Anh Tâm lập **bảng giá mẫu** gồm ba gói suất. Trong suất ăn công nghiệp, giá được tính theo **gói**, không tính theo từng món. Mỗi gói có một **cơ cấu suất** chi tiết: suất gồm những phần nào; mỗi phần có những **nhóm món** nào, nhóm nào là món chính, nhóm nào là món phụ; mỗi nhóm có mấy dòng món; và nhân viên được chọn tối đa mấy món trong từng nhóm (**số lượng chọn**, mặc định 1). Số lượng chọn bằng số dòng món của nhóm thì cả nhóm đi kèm. Mỗi dòng món là một **cơ cấu món** lấy từ danh mục chung của Phúc Lộc, nhờ đó các phiên bản bảng giá về sau vẫn nhận ra cùng một dòng. Cơ cấu này là cam kết với khách hàng, nên được khai **một lần ngay trong gói**; bếp không khai lại ở đâu khác:

- **G01 Suất thường**, giá mẫu 35.000đ: phần mặn có 1 món mặn (chọn tối đa 1 trong 2) kèm cơm, canh và tráng miệng; phần chay có 1 món chay kèm cơm, món xào chay và tráng miệng.
- **G02 Suất tăng cường**, giá mẫu 40.000đ: như suất thường, mỗi phần thêm một món tráng miệng. Nhóm tráng miệng có hai dòng món nên anh Tâm đặt số lượng chọn là 2 để cả hai đi kèm; nếu để mặc định 1, nhân viên chỉ được chọn một trong hai.
- **G03 Suất cải thiện**, giá mẫu 45.000đ: phần mặn có 2 món mặn đi kèm cả hai, cùng cơm, canh, xào và tráng miệng.

Các gói mẫu này hiện trên hồ sơ công khai dưới dạng **giá tham khảo**.

## 4. Tìm kiếm và kết nối hợp tác (UC-12 đến UC-14)

Ngày 02/10, chị Lan tìm nhà cung cấp. Bộ lọc khu vực mặc định lấy Phường Tân Thuận từ địa chỉ công ty. Chị lọc thêm năng lực từ 70 suất mỗi ngày, có suất chay, phục vụ bữa trưa, giá gói thấp nhất không quá 40.000đ. Trang tìm kiếm chỉ hiện những nhà cung cấp đã được xác minh. Chị mở hồ sơ Phúc Lộc, xem các gói mẫu, thực đơn mẫu, nhãn chứng nhận an toàn thực phẩm, rồi gửi một **lời mời hợp tác** ngắn: thông tin công ty (tự điền), số điện thoại của chị, đánh dấu "Gửi bảng giá", và một lời nhắn chào hỏi. Lời mời chỉ là kênh liên hệ. Chị hoàn toàn có thể gọi điện thẳng cho Phúc Lộc.

Anh Tâm nhận email thông báo và gọi lại cho chị Lan. Hai bên trao đổi số suất, giờ ăn, ngân sách **ngoài hệ thống**. Sau cuộc gọi, anh bấm **Chấp nhận** lời mời, và quan hệ hợp tác giữa An Phát và Phúc Lộc được tạo trên hệ thống. Ở giai đoạn này, kết nối luôn bắt đầu từ phía doanh nghiệp.

## 5. Báo giá và xác nhận bảng giá (UC-16, UC-17)

Anh Tâm gửi cho An Phát **bảng giá phiên bản 1**, chép từ bảng giá mẫu, kèm ngày áp dụng đề xuất là 12/10 và ghi chú "giá đã gồm vận chuyển trong khu vực, chưa gồm thuế giá trị gia tăng (VAT)". Chị Lan thấy giá cao hơn ngân sách nên bấm **Từ chối**, ghi lý do "Suất thường đề nghị 33.000đ". Sau một cuộc điện thoại thương lượng, anh Tâm tạo **phiên bản 2** từ phiên bản trước: Suất thường 33.000đ, Suất tăng cường 38.000đ, Suất cải thiện 43.000đ, kèm lý do điều chỉnh. Ngày 05/10, chị Lan **xác nhận** phiên bản 2.

Bảng giá chỉ có giá trị khi doanh nghiệp đã xác nhận. Nhờ vậy, nhà cung cấp không thể nhập một mức giá khác với mức đã thương lượng. Mọi thay đổi sau này, dù là đổi giá hay đổi cơ cấu gói (ví dụ bớt một món phụ), đều phải tạo phiên bản mới và chờ doanh nghiệp xác nhận lại. Giá được áp theo **ngày phục vụ**, và khi chốt đơn thì đơn giá được lưu cố định vào đơn. Nhân viên đặt món chỉ thấy tên gói, không thấy giá.

## 6. Lập và xác nhận hợp đồng (UC-18, UC-19)

Ngày 06/10, anh Tâm tạo hợp đồng **HĐ-2026-0015** từ mẫu hợp đồng mặc định của nền tảng. Phần thông tin hai bên được hệ thống tự điền từ hồ sơ; người đại diện của An Phát là ông Trần Văn Phát, Giám đốc. Anh Tâm nhập phạm vi (bữa trưa, Thứ Hai đến Thứ Sáu, dự kiến từ 50 đến 70 suất mỗi ngày), **địa chỉ giao hàng** (phòng ăn chung tầng 8, tòa nhà Tân Thuận Tower, số 12 đường Tân Thuận Đông; người nhận là chị Lan), thời hạn từ 12/10/2026 đến 11/10/2027, **chu kỳ thanh toán theo tháng** với hạn 10 ngày bằng chuyển khoản, và thời hạn báo trước 30 ngày nếu một bên muốn đơn phương chấm dứt. Hợp đồng không ghi giá, chỉ dẫn chiếu "theo bảng giá đã được hai bên xác nhận trên hệ thống". Phần điều khoản là văn bản lấy từ mẫu, anh Tâm sửa lại cho phù hợp.

Anh Tâm xuất hợp đồng ra tệp Portable Document Format (PDF) và gửi email cho chị Lan. Hai bên in, ký bản giấy ngoài hệ thống. Ngày 08/10, chị Lan bấm **Xác nhận hợp đồng** và đính kèm bản scan có chữ ký. Vì ngày bắt đầu còn ở phía trước, hợp đồng ở trạng thái *Chờ hiệu lực*. Đến 00:00 ngày 12/10, hệ thống tự chuyển hợp đồng sang **Hiệu lực**. Ngay khi hợp đồng được xác nhận, Phúc Lộc đã được thiết lập khung và thực đơn tuần cho An Phát; còn đặt món và đơn hàng chỉ phát sinh cho những ngày phục vụ nằm trong thời hạn hợp đồng. Trong thời gian hiệu lực, nội dung hợp đồng giữ nguyên.

## 7. Tạo tài khoản nhân viên (UC-04)

Song song, chị Lan tạo tài khoản cho **từng nhân viên**: mã nhân viên, họ tên, phòng ban, email và số điện thoại. Ở giai đoạn này mọi nhân viên đều cần email: mỗi người nhận thư để tự đặt mật khẩu, rồi tự đăng nhập và đặt món. Khi nhân viên nghỉ việc, chị vô hiệu hóa tài khoản (không xóa) để giữ lịch sử đặt món.

Chị Lan nâng anh Quang, nhân viên phòng Hành chính Nhân sự, lên **Admin** để cùng quản lý; công ty luôn phải còn ít nhất một Admin. Admin cũng là nhân viên, nên đặt món được như mọi người.

## 8. Thiết lập khung thực đơn (UC-26, UC-27)

Ngày 09/10, khi hợp đồng đã được xác nhận và đang chờ hiệu lực, chị Mai thiết lập **khung thực đơn** riêng cho An Phát. Chị tạo **ca Trưa**: mở đặt món lúc 14:00 ngày hôm trước, đóng (chốt số lượng) lúc 09:00 ngày phục vụ, giao dự kiến 11:15. Ca không khai ngày phục vụ riêng: ca phục vụ những ngày có thực đơn phục vụ, ở đây là Thứ Hai đến Thứ Sáu.

Trong ca Trưa, chị tạo ba **thực đơn phục vụ**, mỗi thực đơn gắn với một gói đã được xác nhận. Suất thường và Suất tăng cường áp dụng các ngày Thứ Hai đến Thứ Năm; riêng Thứ Sáu chỉ có Suất cải thiện. Chị không phải khai lại cơ cấu: thực đơn phục vụ dùng luôn cơ cấu suất của gói, gồm **cơ cấu phần** (phần mặn, phần chay), các **nhóm món** của từng phần (mỗi phần có đúng một nhóm loại món chính, các nhóm còn lại là món phụ) và các **cơ cấu món**, mỗi cơ cấu món là một dòng trên thực đơn tuần. Ví dụ, ở Suất thường, nhóm Món mặn của phần mặn có hai dòng và nhân viên được chọn tối đa một món. Chị chỉ chọn sẵn **món mặc định** cho từng dòng, như Thịt kho tàu và Cá basa cho hai dòng món mặn.

## 9. Lập và công bố thực đơn tuần (UC-29)

Thứ Ba 20/10, chị Mai chọn hợp đồng với An Phát, chọn **Tuần 44 (từ 26/10 đến 01/11)** và bấm **Khởi tạo thực đơn tuần**. Hệ thống chép toàn bộ khung sang tuần mới và điền sẵn các món mặc định. Chị chỉ còn điền hoặc đổi món ở từng dòng, và không thêm hay bớt dòng được. Mỗi dòng chỉ nhận món thuộc nhóm món của dòng, ví dụ dòng thuộc nhóm Canh chỉ chọn được món canh, còn dòng thuộc nhóm Xào chay của phần chay chỉ chọn được món xào chay. Ví dụ ngày Thứ Hai, phần mặn có Thịt kho tàu hoặc Cá basa sốt cà, kèm cơm, canh chua cá lóc và chuối; phần chay có Đậu hũ sốt nấm, kèm cơm, rau muống xào và chuối. Thứ Sáu là bữa cải thiện, có cả Gà chiên nước mắm lẫn Cá basa.

Chị **công bố** thực đơn trước hạn 17:00 Thứ Sáu 23/10. Từ lúc đó, nhân viên mới xem được thực đơn. Trước giờ mở đặt món của từng ngày, chị vẫn sửa được món; từ giờ mở đặt món thì món của ngày đó cố định. Khi Phúc Lộc đổi cơ cấu suất bằng một phiên bản bảng giá mới, các tuần đã khởi tạo tự cập nhật theo cơ cấu mới, và chị Mai được báo những ô mới cần điền. Nếu tới giờ mở đặt món mà vẫn còn ô trống, ca vẫn mở: ô trống lấy món mặc định, không có món mặc định thì dòng đó tạm ẩn trong ngày, và chị Lan được báo suất ăn hôm đó thiếu món nào.

## 10. Nhân viên đặt món (UC-32)

14:00 Chủ Nhật 25/10, ca Trưa của ngày Thứ Hai mở đặt món. Anh Minh ở văn phòng mở ứng dụng, chọn Suất thường, phần mặn, món Cá basa sốt cà; mỗi nhóm món phụ của suất thường chỉ có một món nên tự động đi kèm. Chị Hoa chọn Suất thường, phần chay; phần chay chỉ có một món chính nên chị không phải chọn. Hai người được đổi hoặc hủy lựa chọn trước 09:00. Mỗi lần đặt cho một ngày, và mỗi người chỉ được một suất cho mỗi bữa mỗi ngày, tính chung cho mọi nhà cung cấp mà công ty đang hợp tác.

## 11. Chốt đơn và chuẩn bị (UC-34)

Đúng 09:00 Thứ Hai 26/10, hệ thống **tự động khóa ca** và **chốt đơn**. Toàn bộ lượt đặt của An Phát trong ca được gom thành một đơn hàng gồm 60 suất: 48 Suất thường (24 thịt kho, 15 cá basa, 9 chay) và 12 Suất tăng cường. Đơn giá của từng gói được lưu cố định vào đơn, giá trị tạm tính là 2.040.000đ. Phúc Lộc và chị Lan cùng nhận thông báo. Chị Mai xem đơn để biết số suất theo gói, phần và số phần từng món, rồi bếp bắt đầu nấu.

## 12. Giao nhận (UC-37, UC-38)

10:45, anh Hùng mở phiếu giao nhận trên điện thoại và bấm **Xuất giao**. 11:12, anh tới phòng ăn tầng 8, bấm **Đã giao**, và hệ thống ghi giờ giao thực tế. Chị Lan kiểm đếm và thấy một suất thường bị đổ vỡ. Chị nhập số suất thực nhận là 47 Suất thường và 12 Suất tăng cường, ghi lý do, rồi bấm **Xác nhận nhận hàng**. Đơn chuyển sang *Hoàn thành*. Hợp đồng thanh toán theo tháng nên anh Hùng bàn giao ngay, không thu tiền tại chỗ. Nếu hợp đồng thanh toán theo ngày, chị Lan phải trả tiền rồi mới nhận hàng.

Ngày 28/10, chị Lan bận họp và quên xác nhận nhận hàng. Hai giờ sau giờ giao thực tế, Phúc Lộc **đánh dấu hoàn thành** đơn. Chị Lan nhận thông báo, và số suất đã giao được coi là số suất chấp nhận.

## 13. Đối soát và thanh toán (UC-22)

Khi mỗi đơn hoàn thành, hệ thống tính **giá trị đơn** bằng số suất chấp nhận nhân đơn giá. Ví dụ, đơn ngày 26/10 có giá trị 2.007.000đ. Hợp đồng thanh toán theo tháng, nên 00:00 ngày **02/11** hệ thống tạo **bảng kê tháng 10**. Bảng kê gom 5 ngày phục vụ từ 26/10 đến 30/10: 198 Suất thường, 46 Suất tăng cường, 64 Suất cải thiện, tổng **11.034.000đ**, hạn thanh toán 10/11. Bảng kê chỉ là bản tổng hợp, vì số suất của từng đơn đã được xác nhận trước đó, nên chị Lan không phải xác nhận lại. Bảng kê đã tạo thì không bị sửa. Với hợp đồng thanh toán theo ngày, mỗi đơn có một bảng kê riêng, tạo ngay khi đơn hoàn thành, dù chị Lan xác nhận hay nhà cung cấp đánh dấu hoàn thành.

Ngày 09/11, An Phát chuyển khoản và chị Lan đính kèm ảnh ủy nhiệm chi. Anh Tâm kiểm tra tài khoản rồi ghi nhận **Đã thu** cùng mã giao dịch, và bảng kê chuyển sang *Đã thanh toán*. Nếu quá hạn mà chưa thu đủ, hệ thống tự gửi email nhắc doanh nghiệp. Cả hai bên đều xem được **sổ đối soát**: số đặt, số giao, số chấp nhận, đã thu, còn nợ.

## 14. Kết thúc hợp tác (UC-21)

Đầu năm 2027, An Phát quyết định chuyển văn phòng tới một phường nằm ngoài khu vực giao của Phúc Lộc. Ngày 01/03/2027, chị Lan gửi **thông báo đơn phương chấm dứt** hợp đồng trên hệ thống, ghi rõ lý do. Hợp đồng quy định báo trước 30 ngày, nên ngày chấm dứt sớm nhất là 31/03/2027. Ngày chấm dứt là ngày phục vụ cuối cùng, nên Phúc Lộc vẫn giao suất ăn ngày 31/03. Mỗi hợp đồng chỉ có một yêu cầu chấm dứt đang mở, nên trong lúc thông báo này còn hiệu lực, Phúc Lộc không gửi thêm yêu cầu chấm dứt khác. Trong thời gian này, hợp đồng ở trạng thái *Sắp chấm dứt* và vẫn vận hành bình thường; các trang của hợp đồng đều hiện cảnh báo về ngày chấm dứt. Nếu đổi ý, chị Lan được rút lại thông báo trước ngày đó.

Từ 00:00 ngày 01/04/2027, hợp đồng chuyển sang *Đã chấm dứt*. Hệ thống không cho tạo thực đơn hay đặt món cho những ngày sau 31/03, hủy các lượt đặt chưa chốt và báo cho nhân viên. Các đơn đã chốt vẫn được giao nhận và thanh toán bình thường. Lúc 00:00 ngày 02/04, đúng lịch như các tháng khác, hệ thống tạo **bảng kê cuối** gồm các đơn đã hoàn thành; đơn nào hoàn thành sau thời điểm đó được gom vào một **bảng kê bổ sung** mang nhãn "Trễ". Quan hệ hợp tác giữa An Phát và Phúc Lộc vẫn được giữ, kèm toàn bộ lịch sử bảng giá, cho tới khi một trong hai bên chủ động kết thúc quan hệ. Nếu sau này hai bên muốn hợp tác lại trong khi quan hệ còn, chỉ cần lập một hợp đồng mới, không phải kết nối lại từ đầu.

Nếu hai bên không chấm dứt sớm, hệ thống nhắc cả hai 30 ngày trước ngày hết hạn 11/10/2027. Muốn tiếp tục hợp tác sau ngày đó thì hai bên lập hợp đồng mới; hợp đồng mới lập và xác nhận được ngay khi hợp đồng cũ còn hiệu lực, miễn thời hạn hai hợp đồng không giao nhau, và Phúc Lộc lập lại khung thực đơn cho hợp đồng mới. Nếu không, hợp đồng tự hết hiệu lực từ ngày hôm sau, và mọi việc diễn ra như trường hợp chấm dứt nêu trên.

## 15. Hướng mở rộng ở giai đoạn 2

Giai đoạn 2 bổ sung những tính năng giúp vận hành linh hoạt hơn: nhà cung cấp tạo tài khoản và phân quyền cho bếp, tài xế; nhà cung cấp chủ động mời doanh nghiệp kết nối; phụ lục hợp đồng (đổi địa chỉ giao, chu kỳ thanh toán, gia hạn); điều chỉnh lịch phục vụ (ngày đặc biệt, ngày không phục vụ, đổi món đột xuất) và hủy phục vụ đột xuất; đặt hộ cho công nhân không có tài khoản; đơn bổ sung sau khi chốt; phiếu tổng hợp sản xuất và dự trù nguyên liệu; phát suất bằng mã QR tại nhà ăn; khiếu nại đơn và khoản điều chỉnh bảng kê; yêu cầu hỗ trợ và xử lý vi phạm; báo cáo và dashboard; cùng các tiện ích như chép thực đơn giữa khách hàng, nhân bản gói suất, mẫu hợp đồng riêng, chép khung từ hợp đồng cũ, nhiều bếp cho một nhà cung cấp và khóa doanh nghiệp đang có hợp đồng.

---

*Ngoài phạm vi giai đoạn 1: các tính năng ở mục 15 (ADR-006), hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba, một hợp đồng giao tới nhiều địa điểm.*
