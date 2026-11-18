# Quy tắc vẽ Class Diagram

> Phạm vi: Class Diagram của dự án (DS-04, mô tả ở `design/class-diagram.md`, báo cáo phần thiết kế). Đọc file này trước khi soạn mô tả hay vẽ Class Diagram.
> Nguồn chính: tài liệu chính thức của Visual Paradigm (VP) liệt kê ở bảng Nguồn bên dưới, đọc ngày 15/11/2026. Khung file theo `design/activity/drawing-rules.md`; quy tắc viết theo `analysis/uc/writing-rules.md` mục 2 và mục 3.
> Ngày soạn: 15/11/2026. Mã quy tắc `CD-xx`, mã tự kiểm tra `CK-xx`.
> Trạng thái: Đề xuất, chờ duyệt. Mọi lựa chọn của dự án trong file này (cột "Cách dùng trong dự án", mục 3, mục 4, mục 6) là đề xuất, chờ duyệt.
> Công cụ và người vẽ (ADR-002): Claude soạn mô tả bằng chữ dùng đúng tên phần tử của VP; thành viên vẽ trong VP theo mô tả, xuất ảnh PNG cùng tên đặt cạnh file mô tả.

## Nguồn

Mọi nguồn là trang chính thức của Visual Paradigm, đọc ngày 15/11/2026. Các bảng dưới đây dẫn nguồn bằng mã ở cột đầu.

| Mã | Trang | Đường dẫn |
|---|---|---|
| N1 | What is Class Diagram? | https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-class-diagram/ |
| N2 | UML Class Diagram Tutorial | https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-class-diagram-tutorial/ |
| N3 | Class Diagram (VP Gallery, danh mục phần tử) | https://www.visual-paradigm.com/VPGallery/diagrams/Class.html |
| N4 | How to Draw Class Diagram? (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/94/2576/7190_drawingclass.html |
| N5 | UML Practical Guide | https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-practical-guide/ |
| N6 | Exporting active diagram as image (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6559_exportingact.html |
| N7 | Exporting multiple diagrams as images (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6558_exportingmul.html |

Theo N5, Class Diagram mô tả các đối tượng trong hệ thống và quan hệ giữa chúng, biểu diễn góc nhìn tĩnh của hệ thống, và là sơ đồ UML duy nhất ánh xạ trực tiếp sang ngôn ngữ hướng đối tượng.

## 1. Bảng ký hiệu theo Visual Paradigm

Cột "Định nghĩa" dịch sát câu của VP. Khi VP chỉ minh họa bằng ảnh, cột "Hình vẽ" ghi theo ký hiệu UML chuẩn và nói rõ điều đó.

| Mã | Phần tử VP | Định nghĩa | Hình vẽ | Cách dùng trong dự án (đề xuất, chờ duyệt) | Nguồn |
|---|---|---|---|---|---|
| CD-01 | Class | Một class mô tả một tập đối tượng có chung đặc tả về đặc trưng, ràng buộc và ngữ nghĩa. Class là bản thiết kế của đối tượng; đối tượng là thể hiện dùng được của class. | Chữ nhật chia ba ngăn: tên class ở ngăn thứ nhất, thuộc tính ở ngăn thứ hai, phương thức ở ngăn thứ ba. | Mỗi class là một thuật ngữ có trong `analysis/glossary.md` (mục 3, CD-25). | N1, N2, N3 |
| CD-02 | Attribute | Thuộc tính hiển thị ở ngăn thứ hai, ánh xạ sang biến thành viên (data member) trong code. Kiểu của thuộc tính đứng sau dấu hai chấm. | Một dòng trong ngăn thứ hai, dạng `tên : kiểu`. | Thuộc tính lấy từ đặc tả và kịch bản (CD-26). | N1, N2 |
| CD-03 | Operation | Phương thức hiển thị ở ngăn thứ ba, là dịch vụ class cung cấp, ánh xạ sang phương thức trong code. Kiểu trả về đứng sau dấu hai chấm ở cuối chữ ký; kiểu của mỗi tham số đứng sau dấu hai chấm, sau tên tham số. | Một dòng trong ngăn thứ ba, dạng `tên(tham số : kiểu) : kiểu trả về`. | Chỉ ghi phương thức có nguồn (CD-31). | N1, N2 |
| CD-04 | Abstract class | Tên của abstract class hiển thị bằng chữ nghiêng. | Như Class, tên in nghiêng. | Không dùng khi nguồn không nêu một khái niệm trừu tượng. | N1, N2 |
| CD-05 | Class «Interface» | Khai báo một tập nhất quán các đặc trưng và nghĩa vụ công khai. Interface không tạo thể hiện được; một classifier hiện thực interface. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình class có từ khóa «interface» phía trên tên. | Không dùng cho tới khi chốt góc nhìn (CD-24) và tech stack (ADR-004). | N3 |
| CD-06 | Class «Enumeration» | Một class đóng vai trò chứa các enumeration literal, ví dụ enumeration Color chứa red, green, blue. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình class có từ khóa «enumeration» phía trên tên, các literal liệt kê ở ngăn bên dưới. | Mỗi bảng trạng thái của một đối tượng là một enumeration (CD-27). | N3, N4 |
| CD-07 | Association | Một association đặc tả quan hệ ngữ nghĩa có thể có giữa các thể hiện có kiểu; có ít nhất hai đầu. Association đơn giản là liên kết cấu trúc giữa hai class ngang hàng. | Đường liền nối hai class. | Quan hệ mặc định giữa hai class khi nguồn không nêu quan hệ toàn thể và bộ phận. | N1, N2, N3 |
| CD-08 | Aggregation (Shared association) | Quan hệ "là một phần của"; các bộ phận tồn tại độc lập, có vòng đời riêng. | Đường liền, hình thoi rỗng ở đầu nối với class tổng thể. | Chỉ dùng khi nguồn nêu rõ quan hệ bộ phận mà bộ phận tồn tại độc lập (CD-29). | N1, N2, N3 |
| CD-09 | Composition (Composite association) | Dạng mạnh của aggregation: một bộ phận thuộc nhiều nhất một tổng thể, và khi tổng thể bị xóa thì các bộ phận thường bị xóa theo. | Đường liền, hình thoi đặc ở đầu nối với class tổng thể. | Chỉ dùng khi nguồn nêu rõ bộ phận không tồn tại ngoài tổng thể (CD-29). | N1, N2, N3 |
| CD-10 | Generalization | Quan hệ "là một" (is-a), giữa classifier tổng quát và classifier cụ thể hơn; classifier cụ thể thừa kế các đặc trưng của classifier tổng quát. | Đường liền, đầu tam giác rỗng, đi từ class con và chỉ vào class cha. | Chỉ dùng khi nguồn nêu một khái niệm là một loại của khái niệm khác (CD-30). | N1, N2, N3 |
| CD-11 | Dependency | Tồn tại giữa hai class nếu thay đổi định nghĩa của class này có thể làm thay đổi class kia (chiều ngược lại thì không). | Đường nét đứt, đầu mũi tên mở. | Không dùng trên sơ đồ nghiệp vụ; xem câu hỏi 1. | N1, N2, N3 |
| CD-12 | Realization | Quan hệ trừu tượng hóa chuyên biệt giữa hai tập phần tử mô hình, một bên là đặc tả (supplier), bên kia là phần hiện thực (client). Trong class diagram là quan hệ giữa interface và class hiện thực interface. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: đường nét đứt, đầu tam giác rỗng chỉ vào interface. | Không dùng (đi cùng CD-05). | N2, N3 |
| CD-13 | Association Class | Phần tử mô hình vừa có tính chất của association vừa có tính chất của class, dùng cho đặc trưng thuộc về chính quan hệ. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: một class nối bằng đường nét đứt vào giữa đường association. | Dùng theo câu hỏi 5 (chốt 18/11/2026): `DefaultDish`. Thẻ XML `AssociationClass` (From là association, To là class) tìm trong thư viện VP và xác nhận bằng thử nghiệm nhập XML, xuất lại; không có trong tài liệu VP. | N3 |
| CD-14 | Note | Note (comment) cho phép gắn các ghi chú vào phần tử, không mang ngữ nghĩa. Class diagram có thể có note gắn với class hoặc quan hệ. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: chữ nhật gấp góc trên phải, nối với phần tử bằng đường nét đứt. | Không dùng; ghi chú đặt trong bảng truy vết của file mô tả. | N2, N3 |
| CD-15 | Constraint | Điều kiện hoặc giới hạn, diễn đạt bằng ngôn ngữ tự nhiên hoặc ngôn ngữ máy đọc được, khai báo một phần ngữ nghĩa của phần tử; biểu thức phải đúng thì ràng buộc mới được thỏa. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: văn bản trong ngoặc nhọn `{ }` đặt cạnh phần tử. | Chưa dùng; ràng buộc nghiệp vụ ghi ở cột Ghi chú của bảng truy vết, kèm mã BR; xem câu hỏi 6. | N3 |

N3 còn liệt kê các quan hệ Abstraction, Access, Binding, Derive, Import, Instantiation, Merge, Permission, Refine, Substitution, Trace, Usage và các class có stereotype ORM (ORM-Persistable…). Dự án không dùng các phần tử này (đề xuất, chờ duyệt).

## 2. Quy tắc trình bày và đặt tên theo Visual Paradigm

| Mã | Quy tắc | Nguồn |
|---|---|---|
| CD-16 | Visibility ghi trước tên thuộc tính và phương thức: `+` public, `-` private, `#` protected, `~` package. Đề xuất, chờ duyệt: thuộc tính ghi `-`, phương thức ghi `+`. | N1, N2 |
| CD-17 | Thuộc tính viết `tên : kiểu`, ví dụ `-name : String`. Kiểu dữ liệu chọn theo góc nhìn ở CD-24 (câu hỏi 2). | N1, N2 |
| CD-18 | Phương thức viết `tên(tham số : kiểu) : kiểu trả về`. | N1, N2 |
| CD-19 | Mỗi tham số có thể ghi chiều `in`, `out` hoặc `inout` trước tên tham số. Đề xuất, chờ duyệt: không ghi chiều (mọi tham số là `in`). | N2 |
| CD-20 | Multiplicity ghi ở hai đầu association theo các giá trị: `1` (đúng một), `0..1` (không hoặc một), `0..*` hoặc `*` (nhiều), `1..*` (một hoặc nhiều), số cụ thể hoặc khoảng (ví dụ `6`, `3..4`), hoặc kết hợp (ví dụ `0..1, 3..4, 6..*`). Không viết dạng `1 – n` như bản nháp hiện có trong `design/class-diagram.md`. | N1 |
| CD-21 | Tên quan hệ ghi ở giữa đường association; có thể kèm đầu mũi tên nhỏ chỉ chiều đọc. Tên quan hệ viết tiếng Anh, là động từ hoặc cụm động từ ("Associations are typically named using a verb or verb phrase", VP UML Class Diagram Tutorial), đọc từ class đầu sang class sau; composition không đặt tên (chốt 17/11/2026, câu hỏi 3). | N1 |
| CD-22 | Vai trò (role) ghi ở hai đầu đường association, nêu mục đích của class trong quan hệ. Đề xuất, chờ duyệt: chỉ ghi vai trò khi giữa hai class có từ hai association trở lên. | N1 |
| CD-23 | Navigability là mũi tên cho biết, từ một thể hiện của class nguồn, có xác định được các thể hiện liên quan của class kia hay không. Đề xuất, chờ duyệt: không vẽ navigability cho tới khi chốt góc nhìn implementation. | N1 |
| CD-24 | VP nêu ba góc nhìn: conceptual (khái niệm thực tế của miền nghiệp vụ, không phụ thuộc ngôn ngữ), specification (trừu tượng phần mềm, interface, chưa gắn với cách hiện thực), implementation (phần mềm trong một công nghệ và ngôn ngữ cụ thể). Góc nhìn của DS-04: câu hỏi 2. | N1 |

## 3. Ánh xạ từ tài liệu dự án sang sơ đồ

Nguồn của dự án: `analysis/glossary.md` (tên class), `analysis/uc/uc-specs.md` (dữ liệu trong luồng sự kiện, quy tắc nghiệp vụ `BR-xx.n`, mục "Các trạng thái"), `analysis/scenario.md` (dữ liệu mẫu, bảng trạng thái trong mục 4, câu hỏi đã chốt `Q-xx` trong mục 5), `analysis/nfr.md`, mục "Thuật ngữ cốt lõi" của `CLAUDE.md`. Mọi quy tắc trong mục này là đề xuất, chờ duyệt.

| Mã | Quy tắc |
|---|---|
| CD-25 | Tên class lấy đúng cột "Tên trong code" của `analysis/glossary.md`, ví dụ `Company`, `Supplier`, `Invitation`, `Partnership`, `MealPackage`, `Portion`, `PortionDishGroup`, `PortionItem`, `DishStructureItem`. Chỉ lấy thuật ngữ giai đoạn 1 (ADR-006); dòng nào glossary ghi "Giai đoạn 2" thì không vẽ. Khái niệm cần class mà chưa có trong glossary thì bổ sung glossary trước rồi mới vẽ (theo dòng đầu của glossary). |
| CD-26 | Thuộc tính lấy từ dữ liệu người dùng nhập hoặc hệ thống lưu trong luồng sự kiện và quy tắc nghiệp vụ của `uc-specs.md`, từ bảng dữ liệu mẫu và bảng hồ sơ trong `scenario.md` (ví dụ bảng hồ sơ công khai NCC ở GĐ2), và từ phần "Dữ liệu" trong Bổ sung của từng UC khi phần này được viết (mục S-10 ghi ở đầu `uc-specs.md`). Tên thuộc tính bằng tiếng Anh (quy ước ngôn ngữ của `CLAUDE.md`); tên đã có trong glossary thì dùng đúng tên đó, ví dụ `selectionQuantity` hay `selection_quantity` theo câu hỏi 4. |
| CD-27 | Mỗi bảng trạng thái của một đối tượng là một enumeration; literal chép đúng mã tiếng Anh viết hoa trong bảng trạng thái của `scenario.md` mục 4 và mục "Các trạng thái" của `uc-specs.md`. Ví dụ: lời mời hợp tác có `SENT`, `CANCELLED` (UC-13). Các tập giá trị khác trong glossary cũng là enumeration, ví dụ loại món `MAIN`, `SIDE` (`PortionDishGroup.role`). |
| CD-28 | Multiplicity lấy từ câu có định lượng trong nguồn ("đúng một", "một hoặc nhiều", "mỗi …"). Ví dụ: món thuộc một hoặc nhiều nhóm món (glossary dòng Ngân hàng món ăn, Q-58), nên đầu `DishCategory` của association giữa `Dish` và `DishCategory` ghi `1..*`; cơ cấu món thuộc đúng một nhóm món (glossary dòng Cơ cấu món, Q-58), nên đầu `DishCategory` của association với `DishStructureItem` ghi `1`. Nguồn không nêu số lượng thì ghi vào "Câu hỏi còn mở" của file mô tả, không tự đặt. |
| CD-29 | Composition chỉ dùng khi nguồn nêu rõ bộ phận không tồn tại ngoài tổng thể hoặc bị xóa theo tổng thể; aggregation chỉ dùng khi nguồn nêu rõ bộ phận tồn tại độc lập. Nguồn chỉ nói "thuộc" (ví dụ cơ cấu phần "thuộc một gói suất" trong glossary) thì vẽ association và ghi câu hỏi về vòng đời. |
| CD-30 | Generalization chỉ dùng khi nguồn nêu một khái niệm là một loại của khái niệm khác. Vai trò tài khoản là giá trị của thuộc tính vai trò, không tách class con, vì glossary ghi Admin NCC là `UserAccount` (vai trò `SUPPLIER_ADMIN`). |
| CD-31 | Phương thức chỉ ghi khi có nguồn: một bước của hệ thống trong luồng sự kiện của `uc-specs.md`, hoặc một message gọi tới class đó trong Sequence Diagram (`design/sequence/`). Tên phương thức bằng tiếng Anh. Mỗi message gọi thao tác trong Sequence Diagram phải có phương thức cùng tên trong class đích (CK-08). |
| CD-32 | `design/class-diagram.md` có bảng truy vết, theo cách của bảng truy vết Activity (AD-23, `design/activity/_template.md`): mỗi class, thuộc tính, phương thức, enumeration, literal, quan hệ và multiplicity có một dòng ghi nguồn (file, mục, mã `BR-xx.n`, `Q-xx`, `NFR-xx`). Phần tử không ghi được nguồn tức là tự thêm; người review nhìn là thấy. |

Khung bảng truy vết đề xuất cho `design/class-diagram.md` (đề xuất, chờ duyệt):

| Phần tử | Loại (VP) | Nội dung trên sơ đồ | Nguồn | Ghi chú |
|---|---|---|---|---|
| `Invitation` | Class | Invitation | glossary dòng Lời mời hợp tác | |
| `Invitation.status` | Attribute | `-status : InvitationStatus` | UC-13 mục Các trạng thái | |
| `InvitationStatus` | Class «Enumeration» | `SENT`, `CANCELLED`, … | `scenario.md` GĐ3 bảng Trạng thái lời mời hợp tác | Chép đủ literal của bảng |
| `Dish` và `DishCategory` | Association | `*` và `1..*` | glossary dòng Ngân hàng món ăn, Q-58 | |

## 4. Danh sách cấm

| Mã | Quy tắc |
|---|---|
| CD-33 | Không thêm class, thuộc tính, phương thức, literal hay quan hệ không có nguồn trong bảng truy vết. |
| CD-34 | Không đổi tên thuật ngữ đã thống nhất. Tên class đúng cột "Tên trong code" của glossary; muốn đổi tên thì sửa glossary trước. |
| CD-35 | Không vẽ phần tử giai đoạn 2 (ADR-006, mục "Ngoài phạm vi giai đoạn 1" của `CLAUDE.md`), ví dụ `ConnectionRequest`, `DishIngredient`, `Ingredient`, `SupplierStaff`, `PickupList`, `ProductionSummary`, `ContractAppendix`, `StatementAdjustment`, đơn `SUPPLEMENTARY`. |
| CD-36 | Không tự chọn multiplicity, composition hay aggregation khi nguồn không nêu (CD-28, CD-29). |
| CD-37 | Không dùng ký hiệu ngoài bảng mục 1 với cột "Cách dùng trong dự án" khác "Không dùng"; không thêm màu, note hay tiêu đề sơ đồ. |
| CD-38 | Không viết multiplicity dạng `1 – n`, `n – n` hay `1:n`; dùng cú pháp ở CD-20. |

## 5. Tự kiểm tra trước khi xuất

Tương tự KT-01 đến KT-07 của `analysis/uc/writing-rules.md`.

| Mã | Kiểm tra |
|---|---|
| CK-01 | Mỗi class có trong glossary (cột "Tên trong code") và có dòng trong bảng truy vết. |
| CK-02 | Mỗi thuộc tính, phương thức, literal và quan hệ có nguồn trong bảng truy vết. |
| CK-03 | Hai đầu mỗi association có multiplicity theo cú pháp CD-20. |
| CK-04 | Ký hiệu quan hệ đúng hình: thoi rỗng hoặc thoi đặc ở đầu class tổng thể, tam giác rỗng ở đầu class cha, nét đứt chỉ dùng cho quan hệ đã duyệt. |
| CK-05 | Literal của mỗi enumeration khớp từng chữ với mã trạng thái trong `scenario.md` và `uc-specs.md`. |
| CK-06 | Không có phần tử giai đoạn 2 (CD-35). |
| CK-07 | Visibility và cách hiển thị thuộc tính, phương thức thống nhất trên toàn sơ đồ theo CD-16 và CD-44. |
| CK-08 | Khớp với các sơ đồ khác: tên class trùng tên entity trong ERD (`design/database/drawing-rules.md`) và tên lifeline trong Sequence Diagram; mỗi message gọi thao tác có phương thức tương ứng. |
| CK-09 | File mô tả `.md` đạt KT-01 đến KT-07 của `analysis/uc/writing-rules.md`. |
| CK-10 | Bố cục: không đường nối nào cắt qua class khác ngoài hai class ở hai đầu; hai đường nối không có đoạn trùng nhau; nhãn multiplicity nằm ngoài khung class (kiểm tự động trên `design/vp/class.xml`). |
| CK-11 | Kế thừa: class trừu tượng có ít nhất hai lớp con, không có vòng kế thừa, lớp con không khai lại thuộc tính của lớp cha; tam giác rỗng nằm ở lớp cha ("a hollow arrowhead that points from the child element to the parent element", VP UML Class Diagram Tutorial). Trong XML nhập vào VP, From của Generalization là lớp cha: rút ra từ ảnh VP 18.1 xuất (tam giác vẽ ở đầu From), không có trong tài liệu VP. |
| CK-12 | Mọi association (trừ composition) có tên tiếng Anh dạng động từ hoặc cụm động từ (CD-21); tên nằm ngoài khung class. |
| CK-13 | Association Class chỉ gắn vào association có hai đầu "nhiều"; không còn class chỉ dùng để nối hai lớp mà không có thuộc tính hay quan hệ riêng (câu hỏi 5). |

## 6. Cách vẽ trong Visual Paradigm

| Mã | Quy tắc | Nguồn |
|---|---|---|
| CD-39 | Claude soạn mô tả và bảng truy vết trong `design/class-diagram.md`; thành viên vẽ trong `design/vp/common.vpp` theo mô tả, báo nhóm trước khi sửa file này, xuất `design/class-diagram.png` đặt cạnh file mô tả (ADR-002). Khi vẽ thấy cần sửa thì sửa mô tả trước. | ADR-002 |
| CD-40 | Tạo sơ đồ: trên thanh công cụ chọn Diagram, New; trong cửa sổ New Diagram chọn Class Diagram, bấm Next, nhập tên và mô tả, bấm OK. | N4 |
| CD-41 | Class: bấm công cụ Class trên diagram toolbar rồi bấm vào sơ đồ. Thuộc tính: chuột phải class, chọn Add, Attribute; nhấn Enter sau một thuộc tính để tạo tiếp thuộc tính khác. Phương thức: chuột phải class, chọn Add, Operation; nhấn Enter để tạo tiếp. | N4 |
| CD-42 | Enumeration: chọn công cụ Enumeration trên diagram toolbar rồi bấm vào sơ đồ. Literal: chuột phải enumeration, chọn Add, Enumeration Literal. | N4 |
| CD-43 | Association, Aggregation, Composition, Generalization: đưa chuột lên class nguồn, nhấn nút Resource Catalog và kéo ra, thả lên class đích có sẵn (chọn Association hoặc Generalization) hoặc thả vào chỗ trống để tạo class mới cùng quan hệ (các mục Association, Aggregation, Composition, Generalization kèm Class). Dependency: chọn công cụ Dependency trên diagram toolbar, nhấn trên class nguồn và kéo tới class đích. | N4 |
| CD-44 | Multiplicity: chuột phải gần đầu association, chọn Multiplicity rồi chọn giá trị. Hiển thị thuộc tính và phương thức: cho cả sơ đồ, chuột phải nền sơ đồ, chọn Presentation Options, Attribute Display Options hoặc Operation Display Options; cho một class, chuột phải class, chọn Presentation Options, Attributes hoặc Operations; các lựa chọn là Hide All, Show All, Show Public Only. Cho cả workspace: Window, Project Options, Diagramming, tab Class, tab Presentation, mục Show attribute option và Show operation option. Đề xuất, chờ duyệt: Show All cho cả thuộc tính và phương thức. | N4 |
| CD-45 | Xuất ảnh một sơ đồ: chọn Project, Export, Active Diagram as Image; chọn chất lượng ảnh và định dạng PNG ở cuối cửa sổ (có lựa chọn PNG có nền hoặc không nền), nhập tên file, bấm Save. Xuất nhiều sơ đồ: Project, Export, Diagrams as Image; chọn sơ đồ, thư mục đích, định dạng, chất lượng; mục Export image with frame có ba lựa chọn None, Export with frame, Export with border. Đề xuất, chờ duyệt: PNG có nền, frame None (không tiêu đề sơ đồ, như AD-27 của Activity). | N6, N7 |

Ghi chú: bản VP Community Edition tự thêm dòng "Powered By Visual Paradigm Community Edition" ở góc phải dưới ảnh (ghi nhận khi xuất ảnh Activity, `design/activity/drawing-rules.md` mục 6).

## 7. Mẫu chuẩn

| Thứ tự | Mẫu | Trạng thái |
|---|---|---|
| 1 | Chưa có. Đề xuất vẽ thí điểm một nhóm class nhỏ (ví dụ nhóm cơ cấu suất: `MealPackage`, `Portion`, `PortionDishGroup`, `PortionItem`, `DishStructureItem`, `DishCategory`, `Dish`) để duyệt làm mẫu trước khi vẽ toàn bộ. | Chờ duyệt |

## 8. Câu hỏi còn mở

Những chỗ tài liệu VP không nói rõ hoặc dự án phải chọn. Không tự quyết.

1. Dependency (CD-11) có dùng trên DS-04 không, và dùng cho trường hợp nào? Tài liệu VP chỉ định nghĩa, không nêu khi nào nên dùng trong mô hình miền.
2. Góc nhìn của DS-04 (CD-24) là conceptual, specification hay implementation? Đề xuất, chờ duyệt: vẽ conceptual (class, thuộc tính, enumeration, quan hệ, chưa có phương thức) cho tới khi ADR-004 được chốt, sau đó chuyển implementation với kiểu dữ liệu Java. Kiểu dữ liệu của thuộc tính phụ thuộc lựa chọn này.
3. Tên quan hệ (CD-21) viết tiếng Việt (giống báo cáo) hay tiếng Anh (giống tên class)? Đã chốt 17/11/2026: tiếng Anh, cụm động từ (danh sách ở `RELATION_NAMES` trong `design/tools/domain_model.py`).
4. Glossary đang dùng hai kiểu viết tên trường: `selection_quantity` (dòng Yêu cầu nhóm món) và `Order.deliveredAt`, `placedBy`. Class Diagram dùng camelCase cho thuộc tính hay giữ đúng chữ trong glossary?
5. Các khái niệm có dữ liệu riêng trên quan hệ (ví dụ `PortionItem` gắn `PortionDishGroup` với `DishStructureItem`) vẽ thành class riêng như glossary đang mô tả, hay dùng Association Class (CD-13)? Đã chốt 18/11/2026, cách xác định:
   - Tìm các cặp lớp có quan hệ nhiều–nhiều từ quy tắc nghiệp vụ, thuộc tính và chức năng, không dựa trên tên lớp. Nối bằng association, đường liền; multiplicity hai đầu đều "nhiều", ghi đúng theo nghiệp vụ (`0..*`, hoặc `1..*` khi quy tắc ghi "ít nhất một"), đặt sát lớp tương ứng. Không dùng Generalization, Aggregation hay Composition thay cho quan hệ nhiều–nhiều.
   - Quan hệ nhiều–nhiều không có dữ liệu riêng: association thường, không có lớp trung gian. Vì vậy bỏ `PortionItem`, thay bằng association `PortionDishGroup` với `DishStructureItem` (BR-28.3, BR-28.7); ERD vẫn giữ tên bảng nối `portion_item` cho ngắn gọn.
   - Có dữ liệu riêng và mỗi cặp đối tượng chỉ có một link: Association Class. `DefaultDish` là Association Class của `ServingMenu` với `DishStructureItem` (BR-27.5), giữ association tới `Dish`.
   - Cùng một cặp đối tượng có thể có nhiều bản ghi theo thời gian: class riêng với hai association, vì UML chỉ cho một link của Association Class cho mỗi cặp. Thuộc trường hợp này: `Partnership` (Q-66), `Invitation` (BR-13.2), `MenuCell` (BR-28.7, BR-29.12).
   - Bảng phân tích đầy đủ: mục 5.8 của `design/class/giai-thich-class-diagram.md`.
6. Ràng buộc nghiệp vụ không diễn đạt được bằng multiplicity (ví dụ "đúng một nhóm Món chính mỗi phần", "1 ≤ n ≤ số cơ cấu món") có vẽ thành Constraint (CD-15) trên sơ đồ không?
7. Một sơ đồ cho toàn hệ thống hay tách theo module (`account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`)? Tài liệu VP đã đọc không nêu ngưỡng kích thước sơ đồ. Nếu tách, có dùng Package không (N3 không định nghĩa Package)?
8. Thuộc tính kỹ thuật như cột tenant (ADR-001), `version` (NFR-14) có thể hiện trên Class Diagram hay chỉ trên ERD?
9. Trang N4 không nêu cách tạo Realization và Interface trong VP; nếu sau này dùng CD-05 và CD-12 thì cần tra thêm User's Guide. Cập nhật 17/11/2026: đã dùng Generalization (CD-05) cho tài khoản và tổ chức; định dạng XML học từ project mẫu `BaggageSchemas.vpp` đi kèm VP. Nhãn multiplicity đặt bằng thẻ `MultiplicityARectangle`, `MultiplicityBRectangle` (A là đầu "From"); tên các thẻ tìm trong thư viện của VP và xác nhận bằng thử nghiệm nhập XML rồi xuất ảnh, không có trong tài liệu VP. Khi nhập XML, VP dời hình, đường nối và caption một khoảng cố định nhưng không dời hai thẻ này (đo được (92, 73) với VP 18.1; script tự đo và bù).
10. Các dòng glossary không ghi giai đoạn nhưng có thể thuộc giai đoạn 2 (`OrderDispute`, `ServiceCancellation`, `SupportTicket`, `SupplierSanction`, phần phát suất bằng `PickupCode`) cần nhóm xác nhận theo ADR-006 trước khi vẽ.
11. `PriceListPackage`: gói trong một phiên bản bảng giá là gói suất dùng chung (khi đó `PriceListVersion` với `MealPackage` là nhiều–nhiều có đơn giá, nên dùng Association Class) hay là bản chép riêng của phiên bản (vì BR-16.8 cho phiên bản đổi cơ cấu)? Hiện giữ class riêng. Đã chốt 18/11/2026 (Q-84): bản chép riêng. Mô hình: `PriceListPackage` ◆ `MealPackage` (0..1 / 1), `Supplier` ◆ `MealPackage` đổi đầu toàn thể thành 0..1; mỗi gói thuộc đúng một trong hai. Không phải nhiều–nhiều nên không dùng Association Class.
12. `MealRegistration`: khi nhân viên đặt lại sau khi đã hủy trong cùng ngày và ca, hệ thống tạo lượt đặt mới hay dùng lại lượt đã `CANCELLED`? Nếu dùng lại thì cặp nhân viên với ngày và ca chỉ có một link, có thể vẽ thành Association Class; đặc tả chưa nói, nên hiện giữ class riêng. Đã chốt 18/11/2026 (Q-83): tạo lượt mới, nên cùng một cặp có nhiều lượt; giữ class riêng.
