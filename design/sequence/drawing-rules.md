# Quy tắc vẽ Sequence Diagram

> Phạm vi: mọi Sequence Diagram trong `design/sequence/` (mỗi UC một file `UC-xx-ten-khong-dau.md` chép từ `design/sequence/_template.md`, ảnh PNG cùng tên). Đọc file này trước khi soạn mô tả hay vẽ Sequence Diagram.
> Nguồn chính: tài liệu chính thức của Visual Paradigm (VP) liệt kê ở bảng Nguồn bên dưới, đọc ngày 15/11/2026. Khung file theo `design/activity/drawing-rules.md`; quy tắc viết theo `analysis/uc/writing-rules.md` mục 2 và mục 3.
> Ngày soạn: 15/11/2026. Mã quy tắc `SD-xx`, mã tự kiểm tra `SK-xx`.
> Trạng thái: Đề xuất, chờ duyệt. Mọi lựa chọn của dự án trong file này (cột "Cách dùng trong dự án", mục 3, mục 4, mục 6) là đề xuất, chờ duyệt.
> Công cụ và người vẽ (ADR-002): Claude soạn mô tả bằng chữ dùng đúng tên phần tử của VP; thành viên vẽ trong VP theo mô tả, xuất ảnh PNG cùng tên đặt cạnh file mô tả.

## Nguồn

Mọi nguồn là trang chính thức của Visual Paradigm, đọc ngày 15/11/2026. Các bảng dưới đây dẫn nguồn bằng mã ở cột đầu.

| Mã | Trang | Đường dẫn |
|---|---|---|
| S1 | What is Sequence Diagram? | https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-sequence-diagram/ |
| S2 | Sequence Diagram (Software Design Handbook) | https://www.visual-paradigm.com/learning/handbooks/software-design-handbook/sequence-diagram.jsp |
| S3 | Sequence Diagram (VP Gallery, danh mục phần tử) | https://www.visual-paradigm.com/VPGallery/diagrams/Sequence.html |
| S4 | How to Draw Sequence Diagram? (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/94/2577/7025_drawingseque.html |
| S5 | How to draw a Sequence Diagram in UML (VP Circle) | https://circle.visual-paradigm.com/docs/uml-and-requirement-diagram/sequence-diagram/how-to-draw-a-sequence-diagram-in-uml/ |
| S6 | How to Draw UML Sequence Diagram? (tutorial) | https://www.visual-paradigm.com/tutorials/how-to-draw-uml-sequence-diagram.jsp |
| S7 | A Practical Tutorial on Robustness Analysis | https://www.visual-paradigm.com/guide/uml-unified-modeling-language/robustness-analysis-tutorial/ |
| S8 | Interaction Project Options (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/2270/2271/59836_interaction.html |
| S9 | UML Practical Guide | https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-practical-guide/ |
| S10 | Exporting active diagram as image (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6559_exportingact.html |
| S11 | Exporting multiple diagrams as images (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6558_exportingmul.html |

Theo S1 và S9, Sequence Diagram là sơ đồ tương tác mô tả chi tiết cách các thao tác được thực hiện, mô hình hóa sự cộng tác của các đối tượng theo trình tự thời gian, cho thấy các đối tượng tương tác với nhau thế nào trong một kịch bản cụ thể của use case.

## 1. Bảng ký hiệu theo Visual Paradigm

Cột "Định nghĩa" dịch sát câu của VP. Khi VP chỉ minh họa bằng ảnh, cột "Hình vẽ" ghi theo ký hiệu UML chuẩn và nói rõ điều đó.

| Mã | Phần tử VP | Định nghĩa | Hình vẽ | Cách dùng trong dự án (đề xuất, chờ duyệt) | Nguồn |
|---|---|---|---|---|---|
| SD-01 | Actor | Một vai trò do thực thể bên ngoài đóng khi tương tác với chủ thể; có thể là người dùng, phần cứng bên ngoài hoặc chủ thể khác. Actor không nhất thiết là một thực thể vật lý cụ thể mà có thể là một vai trò. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình người que, tên bên dưới, có lifeline nét đứt. | Actor của UC, theo SD-39. | S1, S3 |
| SD-02 | Lifeline | Lifeline biểu diễn một bên tham gia riêng lẻ trong Interaction. | Chữ nhật chứa tên đối tượng, bên dưới là đường nét đứt dọc cho biết đối tượng tồn tại. | Mọi bên tham gia không phải actor. | S1, S2, S3 |
| SD-03 | Lifeline «boundary» | Boundary object (còn gọi interface object) là thứ actor dùng để giao tiếp với hệ thống. | VP mặc định hiển thị lifeline có stereotype boundary, control, entity bằng biểu tượng robustness analysis (S8); hình chỉ có trong ảnh. Theo ký hiệu robustness thường dùng: vòng tròn có vạch chữ T nằm ngang bên trái. | Màn hình (View) của UC (SD-40). | S3, S7, S8 |
| SD-04 | Lifeline «control» | Control object (còn gọi controller trong MVC) là "chất keo" nối boundary object với entity object. Control object thường tương ứng với kịch bản use case. | Biểu tượng robustness analysis (S8); hình chỉ có trong ảnh. Theo ký hiệu robustness thường dùng: vòng tròn có đầu mũi tên trên đỉnh. | Controller và Service (SD-40). | S3, S7, S8 |
| SD-05 | Lifeline «entity» | Entity object thường là một đối tượng của domain model; chứa dữ liệu của hệ thống. | Biểu tượng robustness analysis (S8); hình chỉ có trong ảnh. Theo ký hiệu robustness thường dùng: vòng tròn có gạch ngang ở đáy. | Class nghiệp vụ trong Class Diagram (SD-40). | S3, S7, S8 |
| SD-06 | Activation | Chữ nhật mảnh trên lifeline, cho biết khoảng thời gian một phần tử thực hiện một thao tác; cạnh trên và cạnh dưới ứng với thời điểm bắt đầu và kết thúc thao tác. S1 và S2 gọi là focus of control (execution occurrence). | Chữ nhật mảnh đứng trên lifeline. | Giữ activation do VP tự tạo (SD-36). | S1, S2 |
| SD-07 | Message (Call Message) | Call message là message biểu diễn việc gọi thao tác của lifeline đích. Message đồng bộ thường là lời gọi thao tác. | Đường liền, đầu mũi tên đặc. | Lời gọi giữa các lifeline của hệ thống và thao tác của actor trên màn hình. | S1, S2, S3 |
| SD-08 | Asynchronous Message (Send Message) | Message bất đồng bộ; signal là message bất đồng bộ không có phản hồi. Send message biểu diễn thời điểm bắt đầu thực thi. | Đường liền, đầu mũi tên mở. | Chưa dùng; xem câu hỏi 5. | S2, S3 |
| SD-09 | Return Message | Return message trả thông tin về cho bên gọi của một message trước đó. | Đường nét đứt, đầu mũi tên mở. | Kết quả trả về và câu thông báo hiển thị cho actor (SD-42). | S1, S2, S3 |
| SD-10 | Self Message | Self message biểu diễn việc gọi message trên chính lifeline đó. | Message đi ra và quay về cùng lifeline. | Bước hệ thống tự kiểm tra hoặc tự tính trong một lifeline. | S1, S3 |
| SD-11 | Recursive Message, Reentrant Message | Recursive message là self message mà đích trỏ tới một activation nằm chồng trên activation gửi message. Reentrant message trỏ tới một activation nằm chồng trên một activation khác. | Message tới activation chồng trên activation hiện có. | Không dùng khi đặc tả không có bước gọi lồng. | S1, S3, S4 |
| SD-12 | Create Message | Create message biểu diễn việc tạo (khởi tạo) lifeline đích. Đối tượng được tạo giữa chừng vẽ thấp hơn trên sơ đồ. | Message trỏ vào hình chữ nhật đầu lifeline đích. | Chưa dùng; xem câu hỏi 6. | S1, S2, S3 |
| SD-13 | Destroy Message | Destroy message là yêu cầu kết thúc vòng đời của lifeline đích. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: lifeline đích kết thúc bằng dấu X. VP có tùy chọn đánh dấu lifeline đích đã dừng khi gắn destroy message (S8). | Không dùng. | S1, S3, S8 |
| SD-14 | Found Message, Lost Message | Found message: biết sự kiện nhận nhưng bên gửi nằm ngoài phạm vi mô tả. Lost message: biết sự kiện gửi nhưng message không tới được bên nhận. | VP chỉ minh họa bằng ảnh. | Không dùng. | S3, S4 |
| SD-15 | Duration Message | Duration message cho thấy khoảng cách giữa hai thời điểm của một lần gọi message. Message cần thời gian chuyển đáng kể thì vẽ mũi tên xiên. | Message vẽ xiên. | Không dùng. | S1, S2, S3 |
| SD-16 | Combined Fragment | Combined fragment định nghĩa một biểu thức của các interaction fragment, gồm một toán tử tương tác và các operand; dùng để mô tả gọn nhiều vết thực thi. | Hộp bao một phần tương tác, tên toán tử ở góc trên bên trái. | Theo SD-17 đến SD-23. | S1, S2, S3 |
| SD-17 | alt | Lựa chọn giữa nhiều hành vi; nhiều nhất một operand được chọn, chỉ operand có điều kiện đúng được thực hiện. | Combined Fragment chia operand bằng đường nét đứt ngang, mỗi operand có guard. | Ngoại lệ "Nếu …" của đặc tả (SD-42). | S1, S2, S3 |
| SD-18 | opt | Fragment chỉ thực hiện khi điều kiện đúng; tương đương alt có một vết. | Combined Fragment một operand, có guard. | Bước tùy chọn trong luồng chính hoặc luồng thay thế ngắn (SD-43). | S1, S2 |
| SD-19 | loop | Lặp lại operand một số lần; guard cho biết cơ sở của việc lặp. | Combined Fragment có guard lặp. | Chỉ dùng khi đặc tả nêu xử lý lặp trên một danh sách. | S1, S2, S3 |
| SD-20 | par | Các fragment chạy song song. | Combined Fragment chia operand bằng đường nét đứt. | Chỉ dùng khi đặc tả ghi rõ hai việc chạy song song. | S1, S2 |
| SD-21 | critical (region) | Vùng găng: chỉ một luồng được thực hiện fragment tại một thời điểm. | Combined Fragment. | Chưa dùng; xem câu hỏi 7. | S1, S2 |
| SD-22 | neg | Fragment biểu diễn một tương tác không hợp lệ. | Combined Fragment. | Không dùng. | S1, S2 |
| SD-23 | Các toán tử còn lại | VP liệt kê seq, strict, ignore, consider, assert, break nhưng không định nghĩa. | Combined Fragment. | Không dùng. | S1, S2 |
| SD-24 | Interaction Use (ref) | Interaction use tham chiếu tới một interaction khác, là cách viết tắt cho việc chép nội dung interaction được tham chiếu vào chỗ đặt interaction use. Toán tử ref tham chiếu tới interaction định nghĩa trên sơ đồ khác, khung bao các lifeline liên quan, có thể có tham số và giá trị trả về. | Hộp có nhãn ref, ghi tên interaction được tham chiếu. | Phần dùng chung giữa nhiều UC, ví dụ «include» UC-03 Đăng nhập; xem câu hỏi 3. | S1, S2, S3 |
| SD-25 | Gate | Gate là điểm nối, liên hệ một message bên ngoài một InteractionFragment với một message bên trong fragment đó. | VP chỉ minh họa bằng ảnh. | Không dùng. | S3 |
| SD-26 | Frame (sd) | Frame biểu diễn một interaction, là một đơn vị hành vi; toán tử sd bao toàn bộ một sequence diagram. | Khung chữ nhật, nhãn sd ở góc trên bên trái. | Chưa dùng; xem câu hỏi 8. | S1, S2, S3 |
| SD-27 | Continuation | Đánh nhãn các điểm trung gian trong luồng điều khiển, dùng xuyên qua các nhánh alt. | VP chỉ minh họa bằng ảnh. | Không dùng. | S3 |
| SD-28 | Note | Comment không mang ngữ nghĩa, nhưng có thể chứa thông tin hữu ích cho người mô hình hóa. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: chữ nhật gấp góc. | Không dùng; ghi chú đặt trong bảng truy vết. | S1, S3 |

S3 còn liệt kê Concurrent, Constraint, Duration Constraint, Time Constraint, Sequence Message và lifeline đa đối tượng (multi-object). Dự án không dùng các phần tử này (đề xuất, chờ duyệt).

## 2. Quy tắc trình bày và đặt tên theo Visual Paradigm

| Mã | Quy tắc | Nguồn |
|---|---|---|
| SD-29 | Thời gian chạy theo chiều dọc, các đối tượng xếp theo chiều ngang theo thứ tự đại khái chúng tham gia. Thời gian trong sequence diagram là thứ tự, không phải độ dài. Message là mũi tên ngang từ bên gửi tới bên nhận, xếp từ trên xuống theo thứ tự xảy ra. | S1, S2 |
| SD-30 | Tên lifeline có ba cách: tên đối tượng, tên đối tượng kèm class (`registrationController : RegistrationController`), hoặc chỉ tên class (đối tượng vô danh, `:Account`). Trong VP, gán class cho lifeline bằng Select Class. Đề xuất, chờ duyệt: dùng dạng chỉ tên class (`:Invitation`), class lấy từ Class Diagram. | S2, S6 |
| SD-31 | Message gọi thao tác chọn từ danh sách operation của class đích khi tạo bằng Resource Catalog; đối số thêm trong cửa sổ Call Action Specification và được ánh xạ theo thứ tự vào tham số của operation (đối số thừa bị bỏ qua). | S6 |
| SD-32 | Quy tắc robustness: actor chỉ giao tiếp với boundary object; boundary object chỉ giao tiếp với controller và actor; entity object chỉ giao tiếp với controller; controller giao tiếp với boundary, entity và controller khác, không giao tiếp với actor. | S7 |
| SD-33 | Cơ sở của vòng lặp ghi trong ngoặc vuông, ví dụ `[for all order lines]`. VP mô tả alt và opt theo "điều kiện" nhưng không nêu cú pháp bằng chữ; theo UML chuẩn, guard của operand ghi trong ngoặc vuông ở đầu operand. | S1, S2 |
| SD-34 | Số thứ tự message: chuột phải nền sơ đồ, chọn Sequence Number; Single Level (số nguyên liên tục), Nested Level (số thập phân lồng nhau), Frame-based Single Level hoặc Frame-based Nested Level (đánh lại từ đầu trong mỗi frame). Tùy chọn Show sequence number in Sequence Diagram mặc định bật. Đề xuất, chờ duyệt: Single Level để số message dẫn chiếu được trong bảng truy vết. | S4, S8 |
| SD-35 | Sơ đồ nên ở mức cao hơn code thật một chút. Thông thường một sequence diagram đặc tả luồng chính của use case, các biến thể của sơ đồ đó đặc tả luồng ngoại lệ. Cách dự án áp dụng: SD-42, SD-43 và câu hỏi 1. | S1, S2 |
| SD-36 | Tạo message giữa các lifeline hoặc actor thì VP tự kéo dài activation. Tùy chọn Show activations in Sequence Diagram mặc định bật. | S4, S8 |
| SD-37 | Tùy chọn hiển thị message: Show messages operation signature (mặc định tắt), Show stereotype of message (mặc định bật), Display as Robustness Analysis icon in Sequence Diagram (mặc định bật). Đề xuất, chờ duyệt: giữ mặc định. | S8 |

## 3. Ánh xạ từ tài liệu dự án sang sơ đồ

Nguồn của dự án: `analysis/uc/uc-specs.md` (luồng sự kiện, ngoại lệ, câu thông báo, quy tắc nghiệp vụ), `analysis/actors.md` (tên tác nhân), `analysis/glossary.md` (tên class), `analysis/nfr.md`, Class Diagram (`design/class-diagram.md`). Mọi quy tắc trong mục này là đề xuất, chờ duyệt.

| Mã | Quy tắc |
|---|---|
| SD-38 | Chỉ vẽ khi UC đã có đặc tả trong `uc-specs.md`. Mỗi UC một file `design/sequence/UC-xx-ten-khong-dau.md` chép từ `_template.md`, ảnh `UC-xx-ten-khong-dau.png` cùng tên. |
| SD-39 | Actor là tác nhân ở dòng Actor của đặc tả, tên theo `analysis/actors.md` (ví dụ UC-13: Admin doanh nghiệp). Mỗi bước của actor trong luồng chính là một message từ actor tới lifeline «boundary», nội dung theo câu của bước đó (ví dụ UC-13 bước 1: bấm "Gửi lời mời hợp tác"). |
| SD-40 | Lifeline theo các tầng đã nêu trong `_template.md`, gắn stereotype của VP: màn hình (View) là «boundary»; Controller và Service là «control»; class nghiệp vụ trong Class Diagram (tên theo glossary) là «entity». Message giữa các lifeline tuân theo SD-32. Repository, Database, Mail, Scheduler của `_template.md`: câu hỏi 2. |
| SD-41 | Mỗi bước của hệ thống trong luồng chính là một hoặc nhiều message giữa các lifeline. Mọi message tách ra từ một bước ghi cùng nguồn là bước đó trong bảng truy vết. Không gộp hai bước của đặc tả vào một message. |
| SD-42 | Mỗi ngoại lệ "Nếu …" là một operand của Combined Fragment alt đặt tại bước rẽ nhánh; guard là điều kiện của ngoại lệ, operand còn lại là luồng chính với guard phủ định (tương tự AD-20 của Activity). Câu thông báo chép nguyên văn, đặt trong ngoặc kép, ở return message trả về actor (ví dụ UC-13 ngoại lệ 2.1: "Đã có lời mời đang chờ giữa hai bên."). |
| SD-43 | Luồng thay thế rẽ ra từ một bước của luồng chính vẽ bằng opt hoặc alt tại bước đó (theo `_template.md`). Luồng thay thế bắt đầu ở một điểm vào khác của UC (ví dụ UC-13 1a: hủy lời mời từ "Lời mời đã gửi") là một kịch bản khác; cách vẽ: câu hỏi 1. |
| SD-44 | Thông báo cho bên khác (email và thông báo trong hệ thống) vẽ là message ghi thông báo vào hàng đợi `NotificationOutbox` trong cùng giao dịch nghiệp vụ, không vẽ message gửi email trực tiếp, vì NFR-13 quy định thông báo ghi vào hàng đợi và tác vụ riêng gửi email. |
| SD-45 | Kiểm tra tenant và quyền sở hữu (NFR-10), khóa bản ghi và điều kiện trạng thái nguồn (NFR-07, NFR-14) chỉ vẽ khi đặc tả của UC hoặc NFR nêu cho đúng thao tác đó; message ghi nguồn `NFR-xx`. |
| SD-46 | UC do Bộ hẹn giờ thực hiện (actor hệ thống, `actors.md`, ví dụ UC-34): cách vẽ bên khởi phát: câu hỏi 4. |
| SD-47 | File mô tả của mỗi sơ đồ có bảng truy vết, theo cách của bảng truy vết Activity (AD-23, `design/activity/_template.md`): mỗi lifeline, message, combined fragment, guard và câu thông báo có một dòng ghi nguồn trong đặc tả (bước, ngoại lệ, luồng thay thế, `BR-xx.n`, `NFR-xx`). Mọi bước, ngoại lệ và luồng thay thế của đặc tả đều có dòng, kể cả khi không vẽ (ghi "Không vẽ" và lý do). Phần tử không ghi được nguồn tức là tự thêm. |
| SD-48 | Mỗi message gọi thao tác tới một lifeline có class phải có operation cùng tên trong Class Diagram (CD-31 của `design/class/drawing-rules.md`). |

Khung bảng truy vết đề xuất (thay cho bảng "Các bước" của `_template.md` khi nhóm duyệt; đề xuất, chờ duyệt):

| Số | Từ | Tới | Loại (VP) | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|---|
| 1 | Admin doanh nghiệp | `:InvitationView` «boundary» | Message | Bấm "Gửi lời mời hợp tác" | UC-13 bước 1 |
| | | | Combined Fragment alt | [Đã có lời mời đang chờ giữa hai bên] | UC-13 ngoại lệ 2.1 |
| n | `:InvitationView` | Admin doanh nghiệp | Return Message | "Đã có lời mời đang chờ giữa hai bên." | UC-13 ngoại lệ 2.1 |

Tên lifeline trong ví dụ trên chỉ minh họa cách điền bảng; tên thật lấy từ Class Diagram khi có.

## 4. Danh sách cấm

| Mã | Quy tắc |
|---|---|
| SD-49 | Không thêm lifeline, message, nhánh, thông báo hay actor không có nguồn trong đặc tả hoặc NFR. |
| SD-50 | Không đổi lời văn của câu thông báo. |
| SD-51 | Không gộp bước của đặc tả; tách một bước thành nhiều message chỉ khi các message cùng ghi nguồn là bước đó (SD-41). |
| SD-52 | Không vẽ actor gửi message trực tiếp tới lifeline «control» hay «entity» (SD-32). |
| SD-53 | Không dùng toán tử Combined Fragment ngoài alt, opt, loop, par, ref khi chưa được duyệt; par chỉ khi đặc tả ghi song song. |
| SD-54 | Không thêm màu, note hay tiêu đề ngoài những gì mục 6 quy định. |
| SD-55 | Khi thiếu thông tin: dừng lại, ghi câu hỏi vào mục "Câu hỏi còn mở" của file mô tả, không tự suy luận (tương tự AD-28). |

## 5. Tự kiểm tra trước khi xuất

Tương tự KT-01 đến KT-07 của `analysis/uc/writing-rules.md`.

| Mã | Kiểm tra |
|---|---|
| SK-01 | Mỗi bước trong luồng chính của đặc tả có ít nhất một message, và mọi message có nguồn trong bảng truy vết. |
| SK-02 | Mỗi ngoại lệ "Nếu …" có một operand alt với guard; mỗi luồng thay thế có dòng trong bảng truy vết (vẽ hoặc "Không vẽ"). |
| SK-03 | Câu thông báo khớp từng chữ với đặc tả. |
| SK-04 | Actor chỉ nối với lifeline «boundary»; không có message vi phạm SD-32. |
| SK-05 | Mỗi message gọi thao tác có operation tương ứng trong Class Diagram; tên lifeline khớp tên class. |
| SK-06 | Mỗi message đồng bộ cần kết quả có return message nét đứt tương ứng khi kết quả được dùng ở bước sau. |
| SK-07 | Số thứ tự message trên ảnh khớp cột Số của bảng truy vết. |
| SK-08 | Không có phần tử giai đoạn 2 (ADR-006). |
| SK-09 | File mô tả `.md` đạt KT-01 đến KT-07 của `analysis/uc/writing-rules.md`. |

## 6. Cách vẽ trong Visual Paradigm

| Mã | Quy tắc | Nguồn |
|---|---|---|
| SD-56 | Claude soạn file mô tả và bảng truy vết; thành viên vẽ trong `design/vp/<module>.vpp` theo mô tả, xuất PNG cùng tên đặt cạnh file mô tả (ADR-002). Khi vẽ thấy cần sửa thì sửa mô tả trước. | ADR-002 |
| SD-57 | Tạo sơ đồ: chọn Diagram, New; trong cửa sổ New Diagram chọn Sequence Diagram, bấm Next, nhập tên và mô tả, chọn model lưu ở ô Location, bấm OK. | S4, S5 |
| SD-58 | Actor: bấm công cụ Actor trên diagram toolbar rồi bấm vào sơ đồ. Lifeline: bấm công cụ LifeLine; hoặc kéo nút Resource Catalog từ lifeline nguồn, thả vào chỗ trống, chọn Message rồi LifeLine (tạo lifeline mới nối sẵn bằng message). Lifeline có stereotype: công cụ Boundary Lifeline trên diagram toolbar, hoặc quick editor (Alt-Shift-B cho «boundary», Alt-Shift-C cho «control», Alt-Shift-E cho «entity»). Gán class: chuột phải lifeline, Select Class, Select Class…. | S4, S5, S6 |
| SD-59 | Message: đưa chuột lên lifeline (hoặc activation) nguồn, kéo nút Resource Catalog thả lên lifeline đích, chọn Message rồi chọn operation trong danh sách của class đích; chọn Create Message để tạo message khởi tạo. Đối số: chuột phải message, Open Specification…, bấm nút cạnh Action type để mở Call Action Specification, thêm từng đối số bằng Add, Text…. Quick editor ở cuối sơ đồ có Message (Alt-Shift-M), Self message (Alt-Shift-S), Recursive message (Alt-Shift-R), Duration message (Alt-Shift-D), Found message (Alt-Shift-F), Lost message (Alt-Shift-L). Đổi chỗ message: Ctrl-Shift-Up hoặc Ctrl-Shift-Down; đảo chiều: Ctrl-R. | S4, S5, S6 |
| SD-60 | Combined Fragment: chọn các message cần bao, chuột phải, chọn Create Combined Fragment rồi chọn loại (ví dụ loop). Đổi lifeline được bao: chuột phải fragment, Add/Remove Covered Lifeline…. Thêm, bớt operand: Operand, Manage Operands…, nút Add hoặc Remove. | S4, S5 |
| SD-61 | Số thứ tự: chuột phải nền sơ đồ, Sequence Number, chọn kiểu theo SD-34. Dãn chỗ: Selector, chọn Sweeper (đẩy hình ra theo hướng kéo) hoặc Magnet (kéo hình lại gần). | S4, S5 |
| SD-62 | Xuất ảnh một sơ đồ: chọn Project, Export, Active Diagram as Image; chọn chất lượng ảnh và định dạng PNG (có nền hoặc không nền), nhập tên file, bấm Save. Xuất nhiều sơ đồ: Project, Export, Diagrams as Image; mục Export image with frame có None, Export with frame, Export with border. Đề xuất, chờ duyệt: PNG có nền, frame None. | S10, S11 |

Ghi chú: bản VP Community Edition tự thêm dòng "Powered By Visual Paradigm Community Edition" ở góc phải dưới ảnh (ghi nhận khi xuất ảnh Activity, `design/activity/drawing-rules.md` mục 6).

## 7. Mẫu chuẩn

| Thứ tự | Mẫu | Trạng thái |
|---|---|---|
| 1 | Chưa có. Đề xuất vẽ thí điểm UC-13 Gửi lời mời hợp tác (đã có Activity thí điểm, đặc tả ngắn, có đủ ngoại lệ và một luồng thay thế), duyệt làm mẫu trước khi vẽ các UC còn lại. | Chờ duyệt |

## 8. Câu hỏi còn mở

Những chỗ tài liệu VP không nói rõ hoặc dự án phải chọn. Không tự quyết.

1. Ngoại lệ và luồng thay thế vẽ trong cùng sơ đồ bằng alt, opt (như `_template.md`), hay theo gợi ý của S2 là một sơ đồ cho luồng chính và các biến thể cho luồng ngoại lệ? Luồng thay thế có điểm vào riêng (ví dụ UC-13 1a) có cần sơ đồ riêng không?
2. `_template.md` nêu chuỗi Actor, View, Controller, Service, Repository, Database và thêm Mail, Scheduler. SD-40 đề xuất dùng ba stereotype boundary, control, entity theo S7. Có giữ Repository và Database thành lifeline riêng không, và nếu giữ thì gắn stereotype gì để vẫn đúng SD-32?
3. «include» UC-03 Đăng nhập có vẽ bằng Interaction Use (ref) ở đầu mọi sơ đồ không, hay bỏ qua vì đã là tiền điều kiện của đặc tả?
4. Bộ hẹn giờ (actor hệ thống «system» trong `actors.md`) vẽ là Actor hay lifeline «control» Scheduler như `_template.md`?
5. Các tác vụ chạy nền (gửi email từ hàng đợi theo NFR-13) có cần vẽ bằng message bất đồng bộ (SD-08) ở đâu không, hay chỉ dừng ở message ghi vào hàng đợi (SD-44)?
6. Khi tạo bản ghi mới (ví dụ lời mời), dùng Create Message tới lifeline «entity» hay message thường gọi thao tác lưu? Phụ thuộc lựa chọn ở câu hỏi 2.
7. Khóa bản ghi khi đặt món và chốt đơn (NFR-07) có vẽ bằng Combined Fragment critical không, hay chỉ ghi message kiểm tra kèm nguồn NFR?
8. Có bao sơ đồ bằng Frame sd không? Activity Diagram của dự án không có tiêu đề (AD-27).
9. Nội dung message giữa các lifeline phần mềm viết bằng tên operation tiếng Anh (theo S6, chọn từ class) hay câu tiếng Việt cho báo cáo dễ đọc? Message từ actor tới boundary viết theo câu của đặc tả (SD-39).
10. Các trang đã đọc không nêu công cụ tạo Return Message và Interaction Use trong VP 18.1 (S4 và S5 không có mục này). Cần thành viên vẽ thử rồi bổ sung tên công cụ vào mục 6.
11. `_template.md` đang ghi đường dẫn đặc tả cũ (`analysis/uc/UC-XX-*.md`, nay đặc tả gộp ở `analysis/uc/uc-specs.md`) và dùng mũi tên, ký tự `&`, gạch ngang dài, trái với WR-01, WR-02, WR-04. Cần nhóm cho phép sửa khung này cùng lúc với việc duyệt file quy tắc.
