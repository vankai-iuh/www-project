# Kịch Bản Đặc Tả Hệ Thống

## Kịch bản về Nhà cung cấp quản lý món ăn
Dưới đây là một kịch bản dữ liệu mẫu từng bước, đi từ khâu thiết lập món, khung, ca ăn .. từ ban đầu cho đến khi ra được menu tuần hoàn chỉnh:

- Quản lý định lượng nguyên liệu  
- Thiết lập khung thực đơn  
- Thiết lập thực đơn cho ca  
- Thiết lập Cơ cấu phần ăn  
- Thiết lập thực đơn tuần

### **Bước 1: Khai báo Ngân hàng món ăn (Nguồn dữ liệu gốc)**

Hệ thống chuẩn bị sẵn các món ăn để gán vào các dòng slot trên thực đơn:

* **Nhóm Món chính (Mặn/Chay):**  
  * *Thịt kho tàu* (Mã: M01) — Định lượng: Thịt heo 150g, Trứng cút 3 quả.  
  * *Đậu hũ sốt nấm đông cô* (Mã: C01) — Định lượng: Đậu hũ non 120g, Nấm 40g.  
* **Nhóm Món phụ (Canh, xào, tráng miệng, cơm):**  
  * *Cơm trắng* (Mã: P01) — Định lượng: Gạo tẻ 180g.  
  * *Canh chua cá lóc* (Mã: P02) — Định lượng: Cá lóc 50g, Dọc mùng, me.  
  * *Rau muống xào tỏi* (Mã: P03) — Định lượng: Rau muống 100g, Dầu ăn, tỏi.  
  * *Chuối chín* (Mã: P04) — Định lượng: 1 quả (Tráng miệng).

### **Bước 2: Thiết lập Khung suất ăn (Cấu trúc nested chi tiết đến Cơ cấu món)**

* **Bếp nấu:** Bếp Trung tâm Trường Học (Mã bếp: B01).  
* **Ca làm việc:** Bữa trưa.

Trong ca *Bữa trưa*, hệ thống cấu hình **2 thực đơn phục vụ** song song cho hai đối tượng khác nhau:

**Thực đơn phục vụ 1:** Suất ăn Học sinh Thường.

* **Giá/phần ăn:** 35.000 VNĐ.

Cấu trúc phân rã bên trong Điểm dự trù bao gồm:

* **Cơ cấu phần 1: Phần Mặn**  
  * *Nhóm Món chính:* Chứa 1 dòng **Cơ cấu món** (Slot món chính) $\rightarrow$ Gán món mặc định: *Thịt kho tàu*.  
  * *Nhóm Món phụ:* Chứa 3 dòng **Cơ cấu món** tương ứng với 3 dòng slot trên thực đơn tuần:  
    1. *Cơ cấu món 1 (Cơm):* Gán mặc định *Cơm trắng*.  
    2. *Cơ cấu món 2 (Canh):* Gán mặc định *Canh chua cá lóc*.  
    3. *Cơ cấu món 3 (Tráng miệng):* Gán mặc định *Chuối chín*.  
* **Cơ cấu phần 2: Phần Chay**  
  * *Nhóm Món chính:* Chứa 1 dòng **Cơ cấu món** (Slot món chính chay) $\rightarrow$ Gán món mặc định: *Đậu hũ sốt nấm đông cô*.  
  * *Nhóm Món phụ:* Chứa 3 dòng **Cơ cấu món**:  
    1. *Cơ cấu món 1 (Cơm):* Gán mặc định *Cơm trắng*.  
    2. *Cơ cấu món 2 (Xào):* Gán mặc định *Rau muống xào tỏi*.  
    3. *Cơ cấu món 3 (Tráng miệng):* Gán mặc định *Chuối chín*.

**Thực đơn phục vụ 2:** Suất ăn Thêm năng lượng.

* **Giá/phần ăn:** 40.000 VNĐ.

Cấu trúc phân rã bên trong Điểm dự trù bao gồm:

* **Cơ cấu phần 1: Phần Mặn**  
  * *Nhóm Món chính:* Chứa 1 dòng **Cơ cấu món** (Slot món chính) $\rightarrow$ Gán món mặc định: *Thịt kho tàu*.  
  * *Nhóm Món phụ:* Chứa 3 dòng **Cơ cấu món** tương ứng với 3 dòng slot trên thực đơn tuần:  
    1. *Cơ cấu món 1 (Cơm):* Gán mặc định *Cơm trắng*.  
    2. *Cơ cấu món 2 (Canh):* Gán mặc định *Canh chua cá lóc*.  
    3. *Cơ cấu món 3 (Tráng miệng):* Gán mặc định *Chuối chín*.  
* **Cơ cấu phần 2: Phần Chay**  
  * *Nhóm Món chính:* Chứa 1 dòng **Cơ cấu món** (Slot món chính chay) $\rightarrow$ Gán món mặc định: *Đậu hũ sốt nấm đông cô*.  
  * *Nhóm Món phụ:* Chứa 3 dòng **Cơ cấu món**:  
    1. *Cơ cấu món 1 (Cơm):* Gán mặc định *Cơm trắng*.  
    2. *Cơ cấu món 2 (Xào):* Gán mặc định *Rau muống xào tỏi*.  
    3. *Cơ cấu món 3 (Tráng miệng):* Gán mặc định *Chuối chín*.

### **Bước 3: Đưa thiết lập vào Thực đơn Tuần & Điền món theo Cơ cấu món**

* **Tuần áp dụng:** Tuần 42 (Từ 19/10/2026 đến 25/10/2026).  
* **Thao tác khởi tạo:** Người dùng bấm **Khởi tạo thực đơn tuần**, hệ thống chép nguyên khung cấu trúc gồm các ca, điểm dự trù, cơ cấu phần, các nhóm món và các dòng **Cơ cấu món** (các ô trống/slot trên bảng thực đơn tuần) sang tuần mới.  
* **Điền món cụ thể vào từng Cơ cấu món (Ví dụ ngày Thứ Hai):**  
  * Trên bảng thực đơn tuần ngày Thứ Hai, người dùng tiến hành điền món cho từng dòng **Cơ cấu món**:  
    * **Phần Mặn:**  
      * Dòng Cơ cấu món chính: Chọn từ ngân hàng điền món *Thịt kho tàu*.  
      * Dòng Cơ cấu món phụ 1: Điền *Cơm trắng*.  
      * Dòng Cơ cấu món phụ 2: Điền *Canh chua cá lóc*.  
      * Dòng Cơ cấu món phụ 3: Điền *Chuối chín*.  
    * **Phần Chay:**  
      * Dòng Cơ cấu món chính: Chọn từ ngân hàng điền món *Đậu hũ sốt nấm đông cô*.  
      * Dòng Cơ cấu món phụ 1: Điền *Cơm trắng*.  
      * Dòng Cơ cấu món phụ 2: Điền *Rau muống xào tỏi*.  
      * Dòng Cơ cấu món phụ 3: Điền *Chuối chín*.


Link tham khảo quy trình quản lý món ăn
1. [https\://guide.catersoft.vn/thuc-don/mon-an](https://guide.catersoft.vn/thuc-don/mon-an)  
2. [https\://guide.catersoft.vn/thuc-don/dinh-luong](https://guide.catersoft.vn/thuc-don/dinh-luong)  
3. [https\://guide.catersoft.vn/thuc-don/thiet-lap-thuc-don](https://guide.catersoft.vn/thuc-don/thiet-lap-thuc-don)  
4. [https\://guide.catersoft.vn/thuc-don/them-thuc-don-cho-ca](https://guide.catersoft.vn/thuc-don/them-thuc-don-cho-ca)  
5. [https\://guide.catersoft.vn/thuc-don/co-cau-phan-nhom-mon](https://guide.catersoft.vn/thuc-don/co-cau-phan-nhom-mon)  
6. [https\://guide.catersoft.vn/thuc-don/chep-phan-an](https://guide.catersoft.vn/thuc-don/chep-phan-an)  
7. [https\://guide.catersoft.vn/thuc-don/ap-thiet-lap-vao-thuc-don-tuan](https://guide.catersoft.vn/thuc-don/ap-thiet-lap-vao-thuc-don-tuan)  
8. [https\://guide.catersoft.vn/thuc-don/tao-thuc-don](https://guide.catersoft.vn/thuc-don/tao-thuc-don)

## Kịch bản Doanh nghiệp
Kịch bản: Doanh nghiệp A sẽ đăng ký một tài khoản “Dành cho các công ty” sau đó sẽ tìm kiếm Nhà hàng/Nhà cung cấp phù hợp với tiêu chí (quy mô/khả năng cung cấp số lượng món, đa dạng món ăn …) sau đó sẽ **gửi lời mời hợp tác (Form thông tin này gồm những gì?**Điền thông tin và đóng gói gửi qua Email. Ngoài thông tin của Doanh Nghiệp còn bao gồm Thông tin mở rộng có thể là yêu cầu gửi thông tin thực đơn mẫu qua cho Doanh nghiệp A, hoặc là lời chào và lời mời hợp tác**)**. Lúc này Nhà cung cấp F sẽ nhận được thông báo (Email) liên hệ hợp tác từ Doanh nghiệp A. Nhà cung cấp F sẽ liên hệ ngược lại (Email/Sđt) (không qua hệ thống) để trao đổi chốt yêu cầu. Giả sử khi A gửi lời mời hợp tác cho F yêu cầu gửi danh sách các món ăn để xem giá và chi tiết các món ăn, danh mục, cơ cấu phần ăn…Trường hợp A không có yêu cầu thay đổi (A xác nhận bảng giá) thì F dùng danh sách đó (Bảng giá món ăn) đó để thiết lập thực đơn cho doanh nghiệp A. Trường hợp có thay đổi thì A và F sẽ thương lượng và chốt giá cuối cùng cho từng món, F sẽ lập một danh sách bảng giá mới dựa trên bảng giá Mẫu và điều chỉnh giá theo giá trị đã chốt và bảng giá chỉ có giá trị khi A xác nhận bảng giá (Giảm nguy cơ F nhập sai giá so với giá đã thương lượng bằng cách để A xác nhận phiên bản bảng giá). Sau khi hoàn thành giai đoạn báo giá món ăn và xác nhận bảng giá thì bước tiếp theo sẽ lập hợp đồng. Nhà cung cấp F là bên sẽ tạo hợp đồng cho A, thông tin hợp đồng sẽ có thông tin của A, thời hạn (ngày bắt đầu \- kết thúc), vì bảng giá có thể linh động tùy chỉnh từng thời điểm phù hợp nên sẽ không cố định trong hợp đồng. Khi nhà cung cấp F điền thông tin hợp đồng trên hệ thống xong, sẽ có chứng năng in PDF bản hợp đồng đó, kèm theo chức năng gửi email, khi gửi email sẽ gửi bản mềm PDF qua cho Doanh nghiệp A (Việc ký kết hợp đồng sẽ là 2 bên tự ký và giữ bản cứng ở bên ngoài, hệ thống chỉ ghi nhận lại dưới dạng kỹ thuật số mà thôi). Hợp đồng chỉ chuyển sang ***“Hiệu lực”***  (Vòng đời của hợp đồng và ảnh hưởng liên quan đến các transaction như: Tạo thực đơn, tạo ca, tạo đơn, đặt món ... cho doanh nghiệp A vì các transaction chỉ phát sinh khi hợp đồng có hiệu lực. Vậy khi hợp đồng hết hiệu lực thì sao?) khi **A xác nhận trong hệ thống** và đính kèm bản scan đã ký (nếu có)(bản scan vừa là bằng chứng, vừa không đòi hỏi chữ ký số). Sau khi hợp đồng đã có hiệu lực thì F sẽ bắt đầu tạo thực đơn, tạo ca ăn(Tạo ca bao gồm: Ca sáng, trưa, chiều, tối ..vv  
Mỗi ca sẽ có thực đơn, thời gian mở \- đóng ca (tương ứng thời gian bắt đầu đặt món và khóa để chốt đơn, không nằm trong tham số của hợp đồng để có thể tùy biến khung giờ từng ca và cover các case đột xuất-Có cấu hình mẫu tiết kiệm thời gian), tùy vào thỏa thuận và yêu cầu từ A hoặc khả năng mà F sẽ cung cấp số bữa ăn trong ngày để tạo số ca ăn phù hợp trong ngày để phục vụ, thông thường sẽ chỉ có ca Trưa.  
Cơ cấu phần quyết định một phần ăn của thực đơn gồm những món gì. Mỗi «phần» (ví dụ Phần mặn, Phần chay) là một cơ cấu phần; mỗi phần gồm các nhóm món; mỗi nhóm món gồm một hay nhiều cơ cấu món — mỗi **Cơ cấu món** thành một dòng món trên thực đơn tuần. Phần này sẽ thiết lập để ràng buộc khi nhân viên đặt món (ví dụ: cơ cấu gồm 1 món chính, 1 món phụ hoặc 1 món chính 2 món phụ ...khi nhân viên chọn món sẽ dựa vào cơ cấu này để chọn) . Cơ cấu món. Loại món: món chính, món phụ tạo lịch theo tuần (việc F tạo trễ hay không tạo thì bên A sẽ chủ động complaint trực tiếp không thông qua hệ thống, trường hợp bất đắc dĩ sẽ liên hệ với đội support của nền tảng/hệ thống sẽ cảnh báo và nặng thì sẽ vô hiệu hóa NCC F này). Khi đã có thực đơn hàng ngày thì nhân viên sẽ có thể xem và đăng ký suất ăn của mình(Doanh nghiệp A sẽ tạo tài khoản cho các nhân viên của mình để truy cập vào hệ thống/import danh sách Excel). Sau khi hết thời hạn đặt món thì hệ thống sẽ khóa và số lượng sẽ được chốt vào thời điểm đó. Trường hợp bổ sung, điều chỉnh đơn thì Doanh nghiệp A sẽ chủ động liên hệ F báo số lượng bổ sung, F sẽ bổ sung đơn vào và chuẩn bị món ăn(đề xuất mở rộng tính năng “Bổ sung suất ăn” trong giai đoạn sau). Chuẩn bị món ăn xong F sẽ giao món đến cho A (tài xế giao món là nhân viên của F không phải bên thứ 3 như grab, bee…), Người đại diện A (HR nhận món) nhận món kiểm tra số lượng xác nhận và thanh toán tiền (đề xuất mở rộng thời điểm thanh toán có thể theo: ngày, tuần, tháng, quý vào các chính sách trong hợp đồng. Giữ đơn hàng và gom thanh toán một lần theo điểm thanh toán. Giai đoạn đầu sẽ cố định thanh toán theo ngày để dễ dàng xử lý và giới hạn phạm vị tính năng. Doanh nghiệp A sẽ chịu hoàn toàn các chi phí này) thì nhân viên giao món của F mới bàn giao đồ ăn. Trường hợp đã bàn giao đồ ăn mà A chưa xác nhận đã nhận thì bên F có thể xác nhận đánh dấu đã hoàn thành. Về việc xuất hóa đơn điện tử (VAT) không nằm trong phạm vi ở giai đoạn này, chỉ ghi nhận lại đơn hàng và hóa đơn, sau này sẽ tích hợp với nhà cung cấp hóa đơn điện tử sau.



## Các câu hỏi để làm rõ các nghiệp vụ
1. Thông tin hợp Nhà cung cấp public trên trang tìm kiếm gồm có những gì?  
2. Thông tin Hợp đồng giữa Doanh nghiệp \- Nhà cung cấp gồm có những gì? (cần chi tiết, rõ ràng, điều kiện ràng buộc giữa 2 bên, cam kết, thông tin giá trị)  
3. Thanh toán theo ngày/tuần/tháng/quý ? (hóa đơn được tạo như thế nào? Ai là người tạo? Làm sao biết được đã thanh toán hay chưa thanh toán?....)

*Các tài liệu research được nhớ bổ sung hình ảnh/nội dung/link tham khảo ..*

# **1.Thông tin hợp Nhà cung cấp public trên trang tìm kiếm gồm có những gì?**

Ví dụ chỉ tham khảo

| Trường | Mục đích nghiệp vụ |
| :---- | :---- |
| Tên doanh nghiệp/nhà cung cấp | Nhận diện đơn vị cung cấp dịch vụ |
| Ảnh đại diện, ảnh bếp hoặc suất ăn | Giúp doanh nghiệp đánh giá trực quan |
| Khu vực và địa điểm có thể giao | Lọc nhà cung cấp có khả năng phục vụ địa điểm của doanh nghiệp |
| Năng lực cung cấp | Số suất tối thiểu, thông thường và tối đa/ngày; cần ghi rõ đây là năng lực khai báo hay đã xác minh |
| Loại hình suất ăn | Suất ăn công nghiệp, suất văn phòng, suất sự kiện; mặn, chay và các lựa chọn khác |
| Cơ cấu phần ăn | Ví dụ: 1 món chính \+ 1 món rau \+ 1 món canh \+ cơm |
| Khoảng giá tham khảo | Đơn giá/suất và những khoản đã bao gồm hoặc chưa bao gồm |
| Khả năng phục vụ | Số ca, khung giờ giao, khả năng phục vụ nhiều địa điểm |

 

**Hồ sơ chi tiết nhà cung cấp**

Khi doanh nghiêp bấm vào một nhà cung cấp, nên chia hồ sơ thành các nhóm:

· Thông tin doanh nghiệp: tên pháp lý, mã số thuế, địa chỉ, thông tin liên hệ công việc, người đại diện theo phạm vi được phép công khai.

· Năng lực phục vụ: sản lượng, khu vực giao hàng, số bếp/điểm chế biến, số ca có thể phục vụ, thời gian cần để chuẩn bị đơn hàng.

· Thực đơn và cơ cấu suất: mẫu thực đơn, cấu trúc suất, lựa chọn mặn/chay, thông tin dị ứng nếu có dữ liệu đáng tin cậy.

· Giá tham khảo: khoảng giá, mức sản lượng áp dụng, chi phí giao hàng, thuế và phụ phí nếu có.

· Chất lượng và tuân thủ: giấy tờ liên quan, ngày cấp/hết hạn nếu có, trạng thái xác minh và ngày xác minh gần nhất.

· Năng lực thực hiện: lịch sử giao đúng giờ, tỷ lệ giao đủ, số khiếu nại đã xử lý — chỉ tính khi nền tảng đã có dữ liệu thực tế.

Link tham khảo: [https\://www\.trangvangvietnam.com/tagprovince/30484462/danh-s%C3%A1ch-c%C3%B4ng-ty-su%E1%BA%A5t-%C4%83n-c%C3%B4ng-nghi%E1%BB%87p-%E1%BB%9F-t%E1%BA%A1i-tp.-h%E1%BB%93-ch%C3%AD-minh-(tphcm).html](https://www.trangvangvietnam.com/tagprovince/30484462/danh-s%C3%A1ch-c%C3%B4ng-ty-su%E1%BA%A5t-%C4%83n-c%C3%B4ng-nghi%E1%BB%87p-%E1%BB%9F-t%E1%BA%A1i-tp.-h%E1%BB%93-ch%C3%AD-minh-\(tphcm\).html)

[https\://hanoireview.vn/topAZ/cong-ty-cung-cap-suat-an-cong-nghiep-tai-ha-noi](https://hanoireview.vn/topAZ/cong-ty-cung-cap-suat-an-cong-nghiep-tai-ha-noi)

 

 

[https\://www\.trangvangvietnam.com/sp/38059/suat-an-cong-nghiep.html](https://www.trangvangvietnam.com/sp/38059/suat-an-cong-nghiep.html)

 

# **2.Thông tin Hợp đồng giữa Doanh nghiệp \- Nhà cung cấp gồm có những gì? (cần chi tiết, rõ ràng, điều kiện ràng buộc giữa 2 bên, cam kết, thông tin giá trị)**

**Những nội dung cần đưa vào trong hợp đồng**

Hợp đồng giữa doanh nghiệp và nhà cung cấp là cơ sở xác định quyền lợi, nghĩa vụ và các điều kiện hợp tác trong quá trình cung cấp suất ăn cho nhân viên. Hợp đồng cần ghi rõ thông tin pháp lý của hai bên, bao gồm **tên doanh nghiệp**, địa chỉ, mã số thuế, người đại diện, chức vụ và **thông tin liên hệ**. Đồng thời, hợp đồng phải quy định **phạm vi cung cấp dịch vụ**, **đối tượng phục vụ,** địa điểm và thời gian phục vụ**, thời** **hạn có hiệu lực**, điều kiện gia hạn, tạm ngừng và chấm dứt hợp đồng.

**Về thực đơn và giá cả**, hai bên cần **thống nhất** các gói suất ăn được áp dụng( tùy vào từng doanh nghiệp khác thì sẽ chọn các gói suất ăn để phù hợp với doanh nghiệp đó), thành phần của từng gói, định lượng khẩu phần, tiêu chuẩn chất lượng và đơn giá tương ứng cho mỗi suất ăn. Giá của từng gói không được quy định cố định chung cho tất cả nhà cung cấp mà được xác định trên cơ sở báo giá do nhà cung cấp đề xuất, nhu cầu thực tế, yêu cầu về chất lượng, số lượng suất ăn dự kiến và các điều kiện cung cấp dịch vụ của doanh nghiệp. Doanh nghiệp có thể đưa ra ngân sách dự kiến để nhà cung cấp xây dựng các gói thực đơn phù hợp. Đơn giá chính thức chỉ được áp dụng sau khi hai bên thương lượng, thống nhất và phê duyệt. Giá và các điều kiện liên quan cần được ghi nhận trong bảng giá hoặc phụ lục hợp đồng, trong đó nêu rõ gói thực đơn, đơn giá mỗi suất, các khoản đã bao gồm hoặc chưa bao gồm thuế, chi phí vận chuyển, phụ phí liên quan và thời gian hiệu lực của bảng giá.

Trường hợp giá **nguyên liệu** hoặc **chi phí** cung cấp dịch vụ **thay đổi**, nhà cung cấp có thể đề xuất điều chỉnh giá kèm **theo lý do**, mức giá mới và thời điểm dự kiến áp dụng( vào đầu tháng sau). Việc điều chỉnh phải được doanh nghiệp xem xét, thương lượng và được hai bên chấp thuận trước khi có hiệu lực. Mỗi lần điều chỉnh cần được ghi nhận bằng một phiên bản bảng giá mới, có thông tin về thời điểm áp dụng và trạng thái phê duyệt. Bảng giá chỉ được sử dụng cho các đơn hàng thuộc phạm vi hợp đồng và thời gian hiệu lực tương ứng. Giá mới chỉ áp dụng từ thời điểm đã được hai bên thống nhất; các đơn hàng đã chốt trước thời điểm đó tiếp tục áp dụng mức giá đã xác nhận, trừ khi hai bên có thỏa thuận khác.

**Về quy trình đặt và giao nhận suất ăn**, hợp đồng cần quy định thời gian mở đặt món, thời điểm chốt đơn, cách tổng hợp số lượng và trách nhiệm xác nhận đơn hàng. Nhà cung cấp có trách nhiệm chuẩn bị và giao suất ăn đúng số lượng, thực đơn, chất lượng, địa điểm và thời gian đã thỏa thuận. Doanh nghiệp có trách nhiệm phối hợp tiếp nhận, kiểm tra và xác nhận số lượng thực nhận. Hai bên cần thống nhất cách xử lý các trường hợp giao thiếu, giao sai, giao trễ, chất lượng không đạt yêu cầu hoặc phát sinh sự cố an toàn thực phẩm. Những điều kiện này là căn cứ để xác nhận số lượng được chấp nhận và xác định giá trị cần thanh toán.( Nếu có)

**Về tài chính và thanh toán**, hợp đồng cần quy định căn cứ tính tiền, chu kỳ đối soát, thời hạn và phương thức thanh toán, cũng như trách nhiệm cung cấp hóa đơn, chứng từ theo quy định áp dụng. Trong mô hình này, **doanh nghiệp** là bên **thanh toán tổng** cho **nhà cung cấp** dựa trên số suất ăn và các khoản chi phí hợp lệ đã được xác nhận theo thỏa thuận. Hệ thống cần hỗ trợ đối chiếu số lượng đã đặt, số lượng đã giao, số lượng được doanh nghiệp chấp nhận, đơn giá áp dụng và số tiền phải thanh toán; đồng thời ghi nhận các khoản đã thanh toán, còn nợ hoặc đang tranh chấp.

