# Kịch bản vận hành hệ thống – bản văn xuôi

> Bản kể liền mạch toàn bộ quy trình, từ lúc hai bên tham gia nền tảng tới khi kết thúc hợp tác. Dùng cho báo cáo mục **3.1 Khảo sát nghiệp vụ** và để thành viên mới đọc hiểu nhanh.
> Quy tắc chi tiết, trạng thái và các quyết định nằm trong `analysis/scenario.md`. Khi hai file khác nhau, **`scenario.md` là bản chuẩn**.
> Tên doanh nghiệp và tên người trong kịch bản đều là hư cấu.

---

## 1. Bối cảnh

Công ty TNHH May mặc An Phát có xưởng sản xuất trong KCN Tân Thuận (Phường Tân Thuận, TP.HCM), với khoảng 300 nhân viên, phần lớn là công nhân may. Mỗi ngày công ty lo một bữa trưa cho nhân viên. Trước đây, chị Lan, Trưởng phòng Hành chính – Nhân sự, phải gom số suất qua nhóm chat và file Excel. Chị thường không biết chính xác bao nhiêu người ăn chay, giá cả thì trao đổi miệng với nhà bếp, và cuối tháng mất nhiều ngày ngồi đối chiếu số suất với tiền phải trả.

Công ty Suất ăn Phúc Lộc là một nhà cung cấp suất ăn công nghiệp có bếp trung tâm B01 tại Phường Tân Mỹ. Anh Tâm, quản lý của Phúc Lộc, cũng gặp những khó khăn tương tự ở phía mình: khó tìm khách mới, báo giá qua Zalo dễ nhầm lẫn, số suất thay đổi sát giờ nấu, và thu tiền chậm.

Cả hai bên quyết định dùng **nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn**. Đây là một hệ thống SaaS dùng chung cho nhiều doanh nghiệp và nhiều nhà cung cấp, trong đó dữ liệu của mỗi tổ chức được tách biệt hoàn toàn.

## 2. Tham gia nền tảng (UC-01, UC-02, UC-05, UC-06, UC-09)

Ngày 01/10/2026, chị Lan vào nền tảng và chọn đăng ký tài khoản **"Dành cho công ty"**. Chị khai tên pháp lý, mã số thuế, địa chỉ công ty, quy mô nhân sự và thông tin liên hệ. Địa chỉ được nhập theo đơn vị hành chính hai cấp (Tỉnh/Thành phố → Phường/Xã), trong đó Phường/Xã chọn từ danh mục do quản trị nền tảng quản lý. Mã số thuế là duy nhất trên nền tảng: nếu đã có người dùng mã số thuế này, hệ thống chặn đăng ký và hướng dẫn liên hệ quản trị. Sau khi kích hoạt qua email, chị Lan trở thành **Admin doanh nghiệp** và dùng hệ thống được ngay. Doanh nghiệp là bên mua nên không cần qua bước duyệt.

Phía nhà cung cấp, anh Tâm đăng ký tài khoản **"Nhà cung cấp"**, khai thông tin pháp lý, địa chỉ bếp và đính kèm giấy chứng nhận đăng ký kinh doanh. Anh cũng tải lên giấy chứng nhận an toàn thực phẩm. Giấy này không bắt buộc, nhưng giúp hồ sơ có nhãn "Có chứng nhận ATTP" và tăng uy tín. Tài khoản của Phúc Lộc ở trạng thái *Chờ xác minh*: anh Tâm đã đăng nhập và chuẩn bị dữ liệu được, nhưng Phúc Lộc chưa hiện trên trang tìm kiếm. Hai ngày sau, quản trị nền tảng kiểm tra mã số thuế và giấy đăng ký kinh doanh rồi chuyển Phúc Lộc sang *Đã xác minh*.

Anh Tâm là **Quản lý** đầu tiên của Phúc Lộc. Anh tạo thêm tài khoản cho chị Mai, bếp trưởng (vai trò **Bếp**), và anh Hùng, tài xế (vai trò **Giao hàng**). Mỗi vai trò chỉ thấy và làm được những việc thuộc phần mình. Ví dụ, anh Hùng chỉ thao tác trên phiếu giao nhận và không xem được bảng giá.

## 3. Nhà cung cấp chuẩn bị dữ liệu (UC-11, UC-25, UC-28, UC-16)

Trong lúc chờ xác minh, anh Tâm hoàn thiện **hồ sơ công khai** của Phúc Lộc. Hồ sơ gồm ảnh bếp và ảnh suất ăn, khu vực giao hàng (Phường Tân Thuận, Tân Mỹ, Tân Hưng, Xã Nhà Bè), năng lực từ 100 tới 1.500 suất mỗi ngày, các ca phục vụ được (trưa, chiều), có cả suất mặn và suất chay.

Chị Mai xây dựng **ngân hàng món ăn**. Mỗi món có mã riêng và **định lượng** cho một phần, chọn nguyên liệu từ danh mục nguyên liệu của bếp. Ví dụ Thịt kho tàu (M01) gồm 150 g thịt heo và 3 quả trứng cút; Cơm trắng (P01) gồm 180 g gạo. Định lượng là cơ sở để sau này hệ thống tính ra lượng nguyên liệu cần mua.

Anh Tâm lập **bảng giá mẫu** gồm ba gói suất. Trong suất ăn công nghiệp, giá được tính theo **gói**, không tính theo từng món. Mỗi gói có một **cơ cấu suất** chi tiết: suất gồm những phần nào, mỗi phần có những dòng món nào, mỗi dòng là **loại món** gì (món mặn, cơm, canh, xào, tráng miệng), và nhân viên được chọn mấy món. Cơ cấu này là cam kết với khách hàng, nên được khai **một lần ngay trong gói**; bếp không khai lại ở đâu khác:

- **G01 – Suất thường**, giá mẫu 35.000đ: phần mặn có 1 món mặn (chọn 1 trong 2) kèm cơm, canh và tráng miệng; phần chay có 1 món chay kèm cơm, món xào và tráng miệng.
- **G02 – Suất tăng cường**, giá mẫu 40.000đ: như suất thường, mỗi phần thêm một món tráng miệng.
- **G03 – Suất cải thiện**, giá mẫu 45.000đ: phần mặn có 2 món mặn đi kèm cả hai, cùng cơm, canh, xào và tráng miệng.

Các gói mẫu này hiện trên hồ sơ công khai dưới dạng **giá tham khảo**.

## 4. Tìm kiếm và kết nối hợp tác (UC-12 → UC-15)

Ngày 02/10, chị Lan tìm nhà cung cấp. Bộ lọc khu vực mặc định lấy Phường Tân Thuận từ địa chỉ công ty. Chị lọc thêm năng lực từ 300 suất mỗi ngày, có suất chay, phục vụ bữa trưa, giá gói thấp nhất không quá 40.000đ. Trang tìm kiếm chỉ hiện những nhà cung cấp đã được xác minh. Chị mở hồ sơ Phúc Lộc, xem các gói mẫu, thực đơn mẫu, nhãn ATTP, rồi gửi một **lời mời hợp tác** ngắn: thông tin công ty (tự điền), số điện thoại của chị, đánh dấu "Gửi bảng giá", và một lời nhắn chào hỏi. Lời mời chỉ là kênh liên hệ. Chị hoàn toàn có thể gọi điện thẳng cho Phúc Lộc.

Anh Tâm nhận email thông báo và gọi lại cho chị Lan. Hai bên trao đổi số suất, giờ ăn, ngân sách **ngoài hệ thống**. Sau cuộc gọi, anh bấm **Chấp nhận** lời mời, và quan hệ hợp tác An Phát – Phúc Lộc được tạo trên hệ thống.

Kết nối cũng có thể bắt đầu từ phía nhà cung cấp. Cũng tuần đó, anh Tâm gặp chị Ngọc, Trưởng phòng HCNS của Công ty Cơ khí Bình Minh, tại một hội chợ. Bình Minh chưa có tài khoản trên nền tảng. Anh Tâm nhập tên công ty, mã số thuế và email của chị Ngọc, đính kèm bảng giá đã trao đổi, rồi gửi **yêu cầu kết nối**. Chị Ngọc nhận email kèm đường dẫn đăng ký đã điền sẵn thông tin công ty, **tự tạo tài khoản** cho Bình Minh, rồi chấp nhận yêu cầu. Bảng giá đính kèm trở thành phiên bản đầu tiên, chờ chị xác nhận. Dù kết nối bắt đầu từ phía nào, bên kia luôn phải chấp nhận thì quan hệ hợp tác mới hình thành.

## 5. Báo giá và xác nhận bảng giá (UC-16, UC-17)

Anh Tâm gửi cho An Phát **bảng giá phiên bản 1**, chép từ bảng giá mẫu, kèm ngày áp dụng đề xuất là 12/10 và ghi chú "giá đã gồm vận chuyển trong khu vực, chưa gồm VAT". Chị Lan thấy giá cao hơn ngân sách nên bấm **Từ chối**, ghi lý do "Suất thường đề nghị 33.000đ". Sau một cuộc điện thoại thương lượng, anh Tâm tạo **phiên bản 2** từ phiên bản trước: Suất thường 33.000đ, Suất tăng cường 38.000đ, Suất cải thiện 43.000đ, kèm lý do điều chỉnh. Ngày 05/10, chị Lan **xác nhận** phiên bản 2.

Bảng giá chỉ có giá trị khi doanh nghiệp đã xác nhận. Nhờ vậy, nhà cung cấp không thể nhập một mức giá khác với mức đã thương lượng. Mọi thay đổi sau này, dù là đổi giá hay đổi cơ cấu gói (ví dụ bớt một món phụ), đều phải tạo phiên bản mới và chờ doanh nghiệp xác nhận lại. Giá được áp theo **ngày phục vụ**, và khi chốt đơn thì đơn giá được lưu cố định vào đơn. Nhân viên đặt món chỉ thấy tên gói, không thấy giá.

## 6. Lập và xác nhận hợp đồng (UC-18, UC-19)

Ngày 06/10, anh Tâm tạo hợp đồng **HĐ-2026-0015** từ mẫu hợp đồng. Phần thông tin hai bên được hệ thống tự điền từ hồ sơ; người đại diện của An Phát là ông Trần Văn Phát, Giám đốc. Anh Tâm nhập phạm vi (bữa trưa, Thứ Hai đến Thứ Bảy, dự kiến 250–300 suất mỗi ngày), **địa chỉ giao hàng** (Nhà ăn xưởng 2, Lô C, đường số 3, KCN Tân Thuận; người nhận là chị Lan), thời hạn từ 12/10/2026 đến 11/10/2027, **chu kỳ thanh toán theo tháng** với hạn 10 ngày bằng chuyển khoản, và thời hạn báo trước 30 ngày nếu một bên muốn đơn phương chấm dứt. Hợp đồng không ghi giá, chỉ dẫn chiếu "theo bảng giá đã được hai bên xác nhận trên hệ thống". Phần điều khoản là văn bản lấy từ mẫu, anh Tâm sửa lại cho phù hợp.

Anh Tâm xuất **PDF** và gửi email cho chị Lan. Hai bên in, ký bản giấy ngoài hệ thống. Ngày 08/10, chị Lan bấm **Xác nhận hợp đồng** và đính kèm bản scan có chữ ký. Vì ngày bắt đầu còn ở phía trước, hợp đồng ở trạng thái *Chờ hiệu lực*. Đến 00:00 ngày 12/10, hệ thống tự chuyển hợp đồng sang **Hiệu lực**. Từ thời điểm này, mọi giao dịch giữa An Phát và Phúc Lộc mới được phép phát sinh.

## 7. Tạo tài khoản nhân viên (UC-04)

Song song, chị Lan đưa danh sách nhân viên lên hệ thống bằng **file Excel** gồm mã NV, họ tên, phòng ban, email và số điện thoại. Hệ thống báo lỗi theo từng dòng, ví dụ "Dòng 15: email đã tồn tại", để chị sửa. Nhân viên văn phòng có email nhận thư để tự đặt mật khẩu. Nhiều công nhân may không có email, nên họ chỉ có **hồ sơ nhân viên**, không có tài khoản đăng nhập. Lượt đặt món luôn gắn với hồ sơ, nên những người này vẫn được đặt hộ và nhận suất bình thường.

Chị Lan nâng anh Quang, nhân viên HR, lên **Admin** để cùng quản lý; công ty luôn phải còn ít nhất một Admin. Chị gán anh Dũng, tổ trưởng Tổ may 3, làm **Trưởng bộ phận**. Anh Dũng chỉ được đặt hộ và xem danh sách phát suất cho tổ của mình.

## 8. Thiết lập khung thực đơn (UC-26, UC-27)

Ngày 12/10, khi hợp đồng có hiệu lực, chị Mai thiết lập **khung thực đơn** riêng cho An Phát. Chị tạo **ca Trưa**: mở đặt món lúc 14:00 ngày hôm trước, đóng (chốt số lượng) lúc 09:00 ngày phục vụ, giao dự kiến 11:15. Ca không khai ngày phục vụ riêng: ca phục vụ những ngày có thực đơn phục vụ, ở đây là Thứ Hai đến Thứ Bảy.

Trong ca Trưa, chị tạo ba **thực đơn phục vụ**, mỗi thực đơn gắn với một gói đã được xác nhận. Suất thường và Suất tăng cường áp dụng các ngày Thứ Hai đến Thứ Năm và Thứ Bảy; riêng Thứ Sáu chỉ có Suất cải thiện. Chị không phải khai lại cơ cấu: thực đơn phục vụ dùng luôn cơ cấu suất của gói, gồm **cơ cấu phần** (phần mặn, phần chay), các **nhóm món** (mỗi phần có đúng một nhóm món chính, các nhóm còn lại là món phụ) và các **cơ cấu món**, mỗi cơ cấu món là một dòng trên thực đơn tuần. Ví dụ, ở Suất thường, nhóm món chính của phần mặn có hai dòng và nhân viên được chọn một. Chị chỉ chọn sẵn **món mặc định** cho từng dòng, như Thịt kho tàu và Cá basa cho hai dòng món mặn.

## 9. Lập và công bố thực đơn tuần (UC-29, UC-30)

Thứ Ba 20/10, chị Mai chọn hợp đồng với An Phát, chọn **Tuần 44 (26/10 – 01/11)** và bấm **Khởi tạo thực đơn tuần**. Hệ thống chép toàn bộ khung sang tuần mới và điền sẵn các món mặc định. Chị chỉ còn điền hoặc đổi món ở từng dòng, và không thêm hay bớt dòng được. Mỗi dòng chỉ nhận món đúng loại, ví dụ dòng Canh chỉ chọn được món canh. Ví dụ ngày Thứ Hai, phần mặn có Thịt kho tàu hoặc Cá basa sốt cà, kèm cơm, canh chua cá lóc và chuối; phần chay có Đậu hũ sốt nấm, kèm cơm, rau muống xào và chuối. Thứ Sáu là bữa cải thiện, có cả Gà chiên nước mắm lẫn Cá basa. Phúc Lộc phục vụ nhiều khách hàng, nên sau khi xong thực đơn của An Phát, chị Mai **chép món** sang thực đơn tuần của Bình Minh. Vì gói của hai khách hàng đều chép từ cùng gói mẫu, hầu hết các dòng khớp nhau và được chép sang; dòng nào khác (gói đã chỉnh riêng cho Bình Minh) thì để trống cho chị tự điền.

Chị **công bố** thực đơn trước hạn 17:00 Thứ Sáu 23/10. Từ lúc đó, nhân viên mới xem được thực đơn. Về sau, lịch phục vụ có thể được điều chỉnh theo vài cách:

- An Phát kỷ niệm ngày thành lập vào Thứ Tư 18/11, nên Phúc Lộc đề xuất dùng Suất cải thiện thay cho Suất thường ngày đó. Giá thay đổi nên chị Lan phải bấm đồng ý.
- Nếu một ngày không cần phục vụ, chị Mai đánh dấu **ngày không phục vụ** trước giờ mở đặt món.
- Khi Phúc Lộc đổi cơ cấu suất bằng một phiên bản bảng giá mới, các tuần đã khởi tạo tự cập nhật theo cơ cấu mới, và chị Mai được báo những ô mới cần điền. Nếu tới giờ mở đặt món mà vẫn còn ô trống, ca vẫn mở: ô trống lấy món mặc định, không có món mặc định thì dòng đó tạm ẩn trong ngày, và chị Lan được báo suất ăn hôm đó thiếu món nào.
- Nếu hết nguyên liệu sau giờ mở đặt món, chị Mai được **đổi sang món khác trên cùng dòng**. Hệ thống lưu lịch sử thay đổi và báo cho những nhân viên bị ảnh hưởng.

## 10. Nhân viên đặt món (UC-32, UC-33)

14:00 Chủ Nhật 25/10, ca Trưa của ngày Thứ Hai mở đặt món. Anh Minh ở văn phòng mở ứng dụng, chọn Suất thường, phần mặn, món Cá basa sốt cà; các món phụ tự động đi kèm. Chị Hoa chọn Suất thường, phần chay; phần chay chỉ có một món chính nên chị không phải chọn. Hai người được đổi hoặc hủy lựa chọn trước 09:00, và có thể đặt luôn cho nhiều ngày trong tuần. Mỗi người chỉ được một suất cho mỗi bữa mỗi ngày, tính chung cho mọi nhà cung cấp mà công ty đang hợp tác.

Công nhân Tổ may 3 không dùng điện thoại trong xưởng. Anh Dũng gom lựa chọn của tổ và **đặt hộ** từng người trên màn hình. Hệ thống ghi rõ người đặt hộ là anh Dũng. Sáng Thứ Hai, anh Tú vào làm thử việc và chưa có hồ sơ. Lúc 08:00, chị Lan bấm **Tạo nhanh hồ sơ** cho anh với mã tạm TV-001, rồi đặt hộ anh một suất trưa lúc 08:30. Khi anh Tú có mã nhân viên chính thức, chị chỉ cần sửa mã; lịch sử đặt món vẫn giữ nguyên.

## 11. Chốt đơn và chuẩn bị (UC-34 → UC-36)

Đúng 09:00 Thứ Hai 26/10, hệ thống **tự động khóa ca** và **chốt đơn**. Toàn bộ lượt đặt của An Phát trong ca được gom thành một đơn hàng gồm 250 suất: 200 Suất thường (100 thịt kho, 65 cá basa, 35 chay) và 50 Suất tăng cường. Đơn giá của từng gói được lưu cố định vào đơn, giá trị tạm tính là 8.500.000đ. Phúc Lộc và chị Lan cùng nhận thông báo.

Chị Mai mở **phiếu tổng hợp sản xuất**. Hệ thống nhân số phần với định lượng và tự quy đổi đơn vị: cần 19,5 kg thịt heo, 390 quả trứng cút, 12,75 kg cá basa, 45 kg gạo… Bếp bắt đầu nấu theo đúng con số này. Chị cũng in **danh sách phát suất** của đơn (họ tên, phòng ban, món đã chọn) để dán nhãn tên lên từng hộp cơm.

10:00, chị Lan có năm khách đối tác ở lại ăn trưa. Ca đã chốt nên chị lập một **đơn bổ sung**: 5 Suất thường, phần mặn, Thịt kho tàu. Hạn chót của đơn bổ sung là 60 phút trước giờ giao, tức 10:15. Bếp xem còn kịp nấu nên chị Mai bấm **Chấp nhận** lúc 10:05. Từ đây, đơn bổ sung được xử lý như một đơn thường.

## 12. Giao nhận và phát suất (UC-37 → UC-40)

10:45, anh Hùng mở phiếu giao nhận trên điện thoại và bấm **Xuất giao**. 11:12, xe tới nhà ăn xưởng 2, anh bấm **Đã giao**, và hệ thống ghi giờ giao thực tế. Chị Lan kiểm đếm: đơn bổ sung đủ 5 suất; đơn chính có một suất thường bị đổ vỡ. Chị nhập số suất thực nhận là 199 Suất thường và 50 Suất tăng cường, ghi lý do, rồi bấm **Xác nhận nhận hàng**. Đơn chuyển sang *Hoàn thành*. Hợp đồng thanh toán theo tháng nên anh Hùng bàn giao ngay, không thu tiền tại chỗ. Nếu hợp đồng thanh toán theo ngày, chị Lan phải trả tiền rồi mới nhận hàng.

11:30, nhà ăn bắt đầu phát suất. Anh Minh mở **mã QR của lượt đặt** trên điện thoại. Quầy phát quét mã, màn hình hiện xanh với tên anh và món Cá basa, nhân viên nhà ăn đưa đúng hộp có nhãn tên anh, và hệ thống tự ghi nhận "đã nhận". Một người không đặt suất mà cố nhận sẽ không có mã hợp lệ (màn hình đỏ). Một mã bị quét lần thứ hai sẽ hiện vàng. Anh Tú không có tài khoản nên báo mã TV-001; nhân viên nhà ăn tìm thấy tên anh trong danh sách và bấm **Đã nhận**. Cuối ngày, những lượt đã đặt mà không nhận được đánh dấu riêng, để công ty biết ai đặt mà không ăn. Dữ liệu này không làm thay đổi số tiền phải trả cho nhà cung cấp.

Ngày 28/10, chị Lan bận họp và quên xác nhận nhận hàng. Hai giờ sau giờ giao thực tế, anh Tâm **đánh dấu hoàn thành** đơn. Chiều hôm đó, chị Lan phát hiện thiếu 3 Suất tăng cường nên mở **khiếu nại đơn**, đề nghị chấp nhận 45 suất thay vì 48. Doanh nghiệp được khiếu nại trong vòng 24 giờ kể từ khi đơn hoàn thành. Anh Tâm kiểm tra lại và đồng ý, nên đơn trở lại *Hoàn thành* với số mới. Nếu hai bên không thống nhất được, doanh nghiệp gửi yêu cầu hỗ trợ lên nền tảng. Dù vậy, con số cuối cùng vẫn do hai bên tự thống nhất; nền tảng không phân xử tiền.

## 13. Đối soát và thanh toán (UC-22)

Khi mỗi đơn hoàn thành, hệ thống tính **giá trị đơn** bằng số suất chấp nhận nhân đơn giá. Ví dụ, đơn ngày 26/10 có giá trị 8.467.000đ, và đơn bổ sung cùng ngày có giá trị 165.000đ. Hợp đồng thanh toán theo tháng, nên 00:00 ngày **02/11** hệ thống tạo **bảng kê tháng 10**. Bảng kê tạo trễ một ngày để đơn cuối kỳ qua hết 24 giờ khiếu nại. Bảng kê gom 6 ngày phục vụ từ 26/10 đến 31/10: 937 Suất thường, 212 Suất tăng cường, 255 Suất cải thiện, tổng **49.942.000đ**, hạn thanh toán 10/11. Bảng kê chỉ là bản tổng hợp, vì số suất của từng đơn đã được xác nhận trước đó, nên chị Lan không phải xác nhận lại.

Ngày 09/11, An Phát chuyển khoản và chị Lan đính kèm ảnh ủy nhiệm chi. Anh Tâm kiểm tra tài khoản rồi ghi nhận **Đã thu** cùng mã giao dịch, và bảng kê chuyển sang *Đã thanh toán*. Nếu quá hạn mà chưa thu đủ, hệ thống tự gửi email nhắc doanh nghiệp. Cả hai bên đều xem được **sổ đối soát**: số đặt, số giao, số chấp nhận, đã thu, còn nợ.

Bảng kê đã tạo thì không bị sửa. Nếu sau đó phát sinh chênh lệch, hệ thống ghi một **khoản điều chỉnh** vào bảng kê kỳ sau. Với hợp đồng thanh toán theo ngày, mỗi đơn có một bảng kê riêng, tạo ngay khi đơn hoàn thành, dù chị Lan xác nhận hay nhà cung cấp đánh dấu hoàn thành. Ví dụ, Bình Minh thanh toán theo ngày: hôm 03/11 họ đã trả tiền cho 150 suất, chiều hôm đó mới phát hiện thiếu 2 suất. Phúc Lộc đồng ý, nên bảng kê ngày 04/11 của Bình Minh có thêm dòng "Điều chỉnh đơn 03/11: −66.000đ".

## 14. Sự cố và thay đổi giữa kỳ hợp đồng (UC-31, UC-20, UC-30)

09:30 Thứ Năm 05/11, khu công nghiệp mất điện cả ngày và nhà máy cho công nhân nghỉ, trong khi ca Trưa đã chốt 250 suất lúc 09:00. Chị Lan đề xuất **hủy phục vụ đột xuất**. Bếp đã sơ chế xong, nên anh Tâm xác nhận việc hủy và ghi "tính tiền 125 suất thường", tức 50%. Đơn ngày 05/11 chuyển sang *Đã hủy* với giá trị 4.125.000đ, và khoản này đi vào bảng kê tháng 11. Việc hủy chỉ làm được trước khi xe xuất giao; khi suất ăn đã trên đường giao, hai bên xử lý bằng số suất thực nhận hoặc khiếu nại đơn.

Ngày 10/11, chị Lan báo anh Tâm rằng từ **01/12** công ty chuyển văn phòng sang Lô B, đường số 5, Phường Tân Hưng, và nghỉ Thứ Hai 30/11 để chuyển đồ. Ngày 12/11, anh Tâm lập **phụ lục PL-01 – Đổi địa chỉ giao hàng**, hiệu lực từ 01/12. Phường Tân Hưng nằm trong khu vực giao của Phúc Lộc nên hệ thống không cảnh báo. Ngày 13/11, chị Lan xác nhận phụ lục. Chị Mai đánh dấu 30/11 là **ngày không phục vụ** trên thực đơn tuần 49. Từ 01/12, thực đơn và phiếu giao nhận hiện địa chỉ mới, còn các đơn cũ vẫn giữ địa chỉ cũ.

Mọi thay đổi khác của hợp đồng đang hiệu lực, như đổi chu kỳ thanh toán, gia hạn hay cập nhật thông tin pháp lý, cũng đi qua phụ lục và cần doanh nghiệp xác nhận. Chu kỳ thanh toán mới chỉ áp dụng từ kỳ sau, không cắt ngang kỳ đang chạy.

## 15. Hỗ trợ và xử lý vi phạm (UC-07, UC-08)

Thông thường, nếu thực đơn công bố trễ hay giao trễ, hai bên tự liên hệ với nhau để giải quyết. Khi không giải quyết được, doanh nghiệp hoặc nhà cung cấp gửi **yêu cầu hỗ trợ** lên nền tảng, chọn loại yêu cầu, gắn với hợp đồng hoặc đơn liên quan, kèm mô tả và ảnh. Quản trị nền tảng trao đổi ngay trên yêu cầu theo dạng luồng tin nhắn. Dựa trên các yêu cầu này, quản trị có thể **cảnh báo**, **tạm khóa** hoặc **vô hiệu hóa** một nhà cung cấp vi phạm:

- Khi bị tạm khóa, nhà cung cấp bị ẩn khỏi trang tìm kiếm và không nhận khách mới, nhưng các hợp đồng đang chạy vẫn tiếp tục.
- Khi bị vô hiệu hóa, các hợp đồng của nhà cung cấp chấm dứt ngay.

## 16. Báo cáo (UC-23, UC-24, UC-10)

Cuối mỗi tháng, anh Tâm xem **báo cáo doanh thu**, **công nợ** theo từng khách hàng, và **thống kê món** (món nào được chọn nhiều, tỷ lệ mặn/chay) để lên thực đơn cho tháng sau. Chị Lan xem **chi phí suất ăn** theo nhà cung cấp và theo gói, **chi phí theo phòng ban và theo nhân viên** để phân bổ chi phí nội bộ, cùng **công nợ** với từng nhà cung cấp. Mọi báo cáo đều xuất được Excel. Số liệu luôn khớp với bảng kê, và các khoản không gắn với từng người (suất bổ sung, chênh lệch giao nhận, hủy đột xuất) được tách thành dòng riêng. Quản trị nền tảng theo dõi **dashboard** gồm số doanh nghiệp và nhà cung cấp, số hợp đồng đang hiệu lực, tổng số suất theo tháng, và số yêu cầu hỗ trợ đang mở.

## 17. Kết thúc hợp tác (UC-21)

Đầu năm 2027, An Phát quyết định chuyển sang tự tổ chức bếp ăn nội bộ. Ngày 01/03/2027, chị Lan gửi **thông báo đơn phương chấm dứt** hợp đồng trên hệ thống, ghi rõ lý do. Hợp đồng quy định báo trước 30 ngày, nên ngày chấm dứt sớm nhất là 31/03/2027. Trong thời gian này, hợp đồng ở trạng thái *Sắp chấm dứt* và vẫn vận hành bình thường; các trang của hợp đồng đều hiện cảnh báo về ngày chấm dứt. Nếu đổi ý, chị Lan được rút lại thông báo trước ngày đó.

Từ ngày chấm dứt, hệ thống không cho tạo thực đơn hay đặt món cho những ngày sau đó, hủy các lượt đặt chưa chốt và báo cho nhân viên. Các đơn đã chốt vẫn được giao nhận và thanh toán bình thường, và hệ thống tạo **bảng kê cuối** cho kỳ dở dang. Quan hệ hợp tác giữa An Phát và Phúc Lộc vẫn được giữ, kèm toàn bộ lịch sử bảng giá. Nếu sau này hai bên muốn hợp tác lại, chỉ cần lập một hợp đồng mới, không phải kết nối lại từ đầu.

Nếu hai bên không chấm dứt sớm, hệ thống nhắc cả hai 30 ngày trước ngày hết hạn 11/10/2027. Muốn tiếp tục thì Phúc Lộc lập phụ lục gia hạn và An Phát xác nhận. Nếu không, hợp đồng tự hết hiệu lực từ ngày hôm sau, và mọi việc diễn ra như trường hợp chấm dứt nêu trên.

---

*Ngoài phạm vi giai đoạn 1: hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba, một hợp đồng giao tới nhiều địa điểm.*
