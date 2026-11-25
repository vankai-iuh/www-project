# Quy tắc vẽ ERD

> Phạm vi: Entity Relationship Diagram của dự án (DS-02, mô tả ở `design/database/erd.md`, DDL dự kiến ở `design/database/schema.sql`). Đọc file này trước khi soạn mô tả hay vẽ ERD.
> Nguồn chính: tài liệu chính thức của Visual Paradigm (VP) liệt kê ở bảng Nguồn bên dưới, đọc ngày 15/11/2026. Khung file theo `design/activity/drawing-rules.md`; quy tắc viết theo `analysis/uc/writing-rules.md` mục 2 và mục 3.
> Ngày soạn: 15/11/2026. Mã quy tắc `ER-xx`, mã tự kiểm tra `EK-xx`.
> Trạng thái: Đề xuất, chờ duyệt. Mọi lựa chọn của dự án trong file này (cột "Cách dùng trong dự án", mục 3, mục 4, mục 6) là đề xuất, chờ duyệt.
> Công cụ và người vẽ (ADR-002): Claude soạn mô tả bằng chữ dùng đúng tên phần tử của VP; thành viên vẽ trong VP theo mô tả, xuất ảnh PNG cùng tên đặt cạnh file mô tả.

## Nguồn

Mọi nguồn là trang chính thức của Visual Paradigm, đọc ngày 15/11/2026. Các bảng dưới đây dẫn nguồn bằng mã ở cột đầu.

| Mã | Trang | Đường dẫn |
|---|---|---|
| E1 | What is Entity Relationship Diagram (ERD)? | https://www.visual-paradigm.com/guide/data-modeling/what-is-entity-relationship-diagram/ |
| E2 | Drawing Entity Relationship Diagram (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/3563/3564/85375_drawingentit.html |
| E3 | Conceptual, Logical and Physical Data Model (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/3563/3564/85378_conceptual,l.html |
| E4 | Working with Unique Constraint (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/3563/3564/85385_workingwithu.html |
| E5 | How to Model Relational Database Design with ERD? (tutorial) | https://www.visual-paradigm.com/tutorials/how-to-model-relational-database-with-erd.jsp |
| E6 | How to Design Relational Database with ERD? (tutorial) | https://www.visual-paradigm.com/tutorials/databasedesign.jsp |
| E7 | Comprehensive Guide to Entity Relationship Diagrams (ERDs) | https://www.visual-paradigm.com/guide/comprehensive-guide-to-entity-relationship-diagrams-erds/ |
| E8 | ERD and ORM (Project Options, VP Circle) | https://circle.visual-paradigm.com/docs/project-options/diagramming/erd-orm/ |
| E9 | How to draw an ERD (VP Circle) | https://circle.visual-paradigm.com/docs/database-design-engineering/database-designers-guide/how-to-draw-an-erd/ |
| E10 | Database Designer Guides (mục lục VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/3563/3564_designerguid.html |
| E11 | Exporting active diagram as image (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6559_exportingact.html |
| E12 | Exporting multiple diagrams as images (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6558_exportingmul.html |

## 1. Bảng ký hiệu theo Visual Paradigm

Cột "Định nghĩa" dịch sát câu của VP. Khi VP chỉ minh họa bằng ảnh, cột "Hình vẽ" ghi rõ điều đó.

| Mã | Phần tử VP | Định nghĩa | Hình vẽ | Cách dùng trong dự án (đề xuất, chờ duyệt) | Nguồn |
|---|---|---|---|---|---|
| ER-01 | Entity | Một entity của ERD là một thứ hoặc khái niệm xác định được trong hệ thống. Từ "entity" thường được dùng thay cho "table"; entity thường được nhận ra từ danh từ. | Hình bảng: tên entity ở trên, danh sách cột bên dưới. E7 nêu ký hiệu crow's foot dùng bảng để biểu diễn entity thay cho ký hiệu của Chen; hình cụ thể VP chỉ minh họa bằng ảnh. | Mỗi entity là một thuật ngữ có trong `analysis/glossary.md` (ER-25). | E1, E7 |
| ER-02 | Column | Thuộc tính của entity là một đặc tính của entity chứa nó, còn gọi là cột; có tên và kiểu (ví dụ varchar, int). | Một dòng trong entity, nhập dạng `COL_NAME : COL_TYPE`. | Cột lấy từ đặc tả và kịch bản (ER-26). | E1, E2 |
| ER-03 | Primary Key | Khóa chính xác định duy nhất một bản ghi trong bảng; không có hai bản ghi trùng giá trị khóa chính. | Khi nhập, dấu `+` trước tên cột nghĩa là cột thuộc khóa chính; bảng ví dụ của VP ghi "PK" ở cột Key. Cách hiển thị ràng buộc cột trên sơ đồ chọn được giữa Symbol, Text, Icon (E8). | Xem ER-21 và câu hỏi 3. | E1, E2, E5, E8 |
| ER-04 | Foreign Key | Khóa ngoại là tham chiếu tới khóa chính của một bảng, dùng để xác định quan hệ giữa các entity. Khóa ngoại không cần duy nhất. | Một cột trong entity con. Các trang đã đọc không mô tả bằng chữ cách VP đánh dấu cột khóa ngoại; xem câu hỏi 1. | Mỗi quan hệ trong nguồn tạo một khóa ngoại ở entity phía "nhiều". | E1, E6 |
| ER-05 | Relationship | Quan hệ giữa hai entity cho biết hai entity có liên quan với nhau theo cách nào đó; vẽ bằng một connector. | Đường nối hai entity. | Chỉ vẽ quan hệ có nguồn (ER-28). | E1 |
| ER-06 | Cardinality | Cardinality xác định số lần xuất hiện có thể có của một entity. Cardinality được biểu diễn bằng crow's foot ở các đầu của connector. | Crow's foot (đường chẽ ba) cho phía "nhiều". VP không mô tả bằng chữ từng dấu (không hoặc một, đúng một, không hoặc nhiều, một hoặc nhiều); xem câu hỏi 1. | Theo ER-28. | E1, E7 |
| ER-07 | One-to-One | Quan hệ một một chủ yếu dùng để tách một entity làm hai cho thông tin gọn hơn. | Connector với dấu "một" ở hai đầu. | Chỉ dùng khi nguồn nêu "mỗi … có đúng một …" ở cả hai chiều. | E1, E5 |
| ER-08 | One-to-Many | Một thể hiện của X có thể liên kết với nhiều thể hiện của Y, nhưng một thể hiện của Y chỉ liên kết với một thể hiện của X. | Connector với dấu "một" ở đầu X, crow's foot ở đầu Y. | Dạng quan hệ chính của ERD vật lý. | E1, E2, E5 |
| ER-09 | Many-to-Many | Trong ERD vật lý, quan hệ nhiều nhiều được tách thành một cặp quan hệ một nhiều. Khi tạo, VP tự sinh một entity liên kết nằm giữa, với hai quan hệ một nhiều từ hai entity nguồn. | Hai connector một nhiều nối vào entity liên kết. | Ví dụ: món và nhóm món (glossary dòng Nhóm món, Q-58). | E1, E2, E5, E6 |
| ER-10 | Identifying relationship | Quan hệ identifying đặc tả quan hệ bộ phận và toàn thể: thể hiện con không tồn tại được nếu không có thể hiện cha; khi thể hiện cha bị hủy, thể hiện con trở nên vô nghĩa. | Các trang đã đọc không mô tả bằng chữ nét vẽ; xem câu hỏi 2. | Chỉ dùng khi nguồn nêu rõ entity con không tồn tại ngoài entity cha. | E2, E9 |
| ER-11 | Non-identifying relationship | Quan hệ non-identifying là quan hệ phụ thuộc lỏng hơn, có hai loại: mandatory (bên cha là "đúng một") và optional (bên cha là "không hoặc một"). | Các trang đã đọc không mô tả bằng chữ nét vẽ; xem câu hỏi 2. | Dạng mặc định của quan hệ; chọn mandatory hay optional theo nguồn (ER-28). | E2, E9 |
| ER-12 | Unique Constraint | Ràng buộc duy nhất trên một hoặc nhiều cột, tạo trong Entity Specification, tab Constraints. Sau khi tạo, các cột được chọn được đánh dấu là unique. | Đánh dấu trên cột; tên ràng buộc hiện khi bật Show Column Unique Constraint Name. | Dùng cho các ràng buộc duy nhất có nguồn (ER-29). | E4 |
| ER-13 | Nullable (thuộc tính cột) | Cột cho phép rỗng được hiển thị bằng ký hiệu "N" theo mặc định. | Chữ "N" cạnh cột. | Giữ hiển thị (ER-23). | E2, E9 |
| ER-14 | Associative entity | Entity liên kết các thể hiện giữa hai tập entity, có thuộc tính riêng. Dùng associative entity để tách quan hệ nhiều nhiều thành hai quan hệ một nhiều. | Như Entity. | Entity liên kết do VP sinh ở ER-09; tên đặt theo ER-25. | E7 |
| ER-15 | Weak entity | Entity chỉ tồn tại như kết quả của entity khác, phụ thuộc vào entity cha (chủ sở hữu); dựa vào khóa ngoại. Ví dụ của VP: `OrderItem` là weak entity phụ thuộc `Order`. | Theo ký hiệu bảng; quan hệ với cha là identifying (ER-10). | Chỉ dùng khi nguồn nêu rõ phụ thuộc tồn tại. | E7 |

E10 còn liệt kê các phần tử Database View, Stored Procedure, Trigger, ID Generator, Discriminator Column, Array Table, Partial Table. Dự án không dùng các phần tử này (đề xuất, chờ duyệt).

## 2. Quy tắc trình bày và đặt tên theo Visual Paradigm

| Mã | Quy tắc | Nguồn |
|---|---|---|
| ER-16 | VP có ba mức mô hình. Conceptual: mô hình hóa thông tin từ yêu cầu nghiệp vụ, xác định entity nào tồn tại, chưa phải bảng nào. Logical: chi tiết hơn, định nghĩa rõ cột của từng entity, kiểu cột tùy chọn. Physical: bản thiết kế thực của cơ sở dữ liệu quan hệ, cho một DBMS cụ thể. Chỉ entity của mô hình physical được đưa vào DDL khi sinh. Đề xuất, chờ duyệt: DS-02 vẽ ở mức physical, vì `erd.md` dẫn tới `schema.sql`. | E1, E2, E3 |
| ER-17 | Ở mức physical, mỗi cột có kiểu, độ dài và tính nullable, có khóa chính và khóa ngoại. Kiểu dữ liệu phải chính xác theo DBMS đích và tên không dùng từ khóa dành riêng của DBMS. DBMS đích theo ADR-004 (đang đề xuất MySQL 8). | E1, E3 |
| ER-18 | Cột nhập dạng `tên : kiểu`, độ dài ghi trong ngoặc, ví dụ `id : varchar(10)`, `fare : float`. | E2, E5 |
| ER-19 | Generalization (quan hệ "là một loại") chỉ có ở ERD conceptual; ERD physical không dùng. | E3 |
| ER-20 | Quan hệ nhiều nhiều ở ERD physical luôn tách bằng entity liên kết (ER-09, ER-14). | E1, E7 |
| ER-21 | Không dùng dữ liệu có thể thay đổi làm khóa chính. Đề xuất, chờ duyệt: mỗi bảng có khóa chính thay thế; các mã nghiệp vụ trong kịch bản (ví dụ mã món `M00001`, mã gói `G00001`, số hợp đồng `HĐ-2026-0015`) là cột thường có Unique Constraint theo phạm vi nguồn nêu. | E7 |
| ER-22 | Chuẩn hóa để giảm dư thừa và tăng toàn vẹn, ví dụ tách thông tin lặp lại sang entity riêng nối bằng khóa ngoại. Ngoại lệ có nguồn của dự án: cột lưu bản sao giá trị tại thời điểm chốt (NFR-02; dòng đơn lưu bản sao tên gói, phần, món theo Q-81, glossary dòng Đơn hàng). | E1 |
| ER-23 | Tùy chọn hiển thị của VP: Show column type (mặc định bật), Show extra column properties như nullable (mặc định bật), Foreign key connector end points to associated column (mặc định tắt), Column Constraints Presentation (Symbol, Text hoặc Icon). Đề xuất, chờ duyệt: bật Show column type, Show extra column properties và Foreign key connector end points to associated column; Column Constraints Presentation chọn Text để khóa hiện thành chữ. | E8 |
| ER-24 | Trình tự vẽ theo VP: rõ mục đích của ERD; xác định phạm vi để không đưa entity và quan hệ thừa; vẽ các entity chính rồi định nghĩa cột; kiểm tra mô hình lưu được mọi dữ liệu cần lưu; nối các entity với cardinality đúng (entity chưa có quan hệ cũng không sao); chuẩn hóa. | E1 |

## 3. Ánh xạ từ tài liệu dự án sang sơ đồ

Nguồn của dự án: `analysis/glossary.md` (tên entity), `analysis/uc/uc-specs.md` (dữ liệu trong luồng sự kiện, quy tắc nghiệp vụ `BR-xx.n`, mục "Các trạng thái"), `analysis/scenario.md` (dữ liệu mẫu, bảng trạng thái trong mục 4, câu hỏi đã chốt `Q-xx` trong mục 5), `analysis/nfr.md`, các ADR trong `docs/decisions/`. Mọi quy tắc trong mục này là đề xuất, chờ duyệt.

| Mã | Quy tắc |
|---|---|
| ER-25 | Tên entity lấy theo cột "Tên trong code" của `analysis/glossary.md` (glossary ghi cột này là tên entity và bảng chuẩn). Chỉ lấy thuật ngữ giai đoạn 1 (ADR-006). Cách viết tên bảng và tên cột: câu hỏi 4. Entity liên kết do VP sinh (ER-09) đổi tên cho khớp quy ước đã chọn và ghi vào glossary. |
| ER-26 | Cột nghiệp vụ lấy từ dữ liệu người dùng nhập hoặc hệ thống lưu trong luồng sự kiện và quy tắc nghiệp vụ của `uc-specs.md`, từ bảng dữ liệu mẫu và bảng hồ sơ trong `scenario.md`, và từ phần "Dữ liệu" trong Bổ sung của từng UC khi phần này được viết (mục S-10 ghi ở đầu `uc-specs.md`). Mỗi cột ghi nguồn. |
| ER-27 | Cột trạng thái lưu các mã trong bảng trạng thái của `scenario.md` mục 4 và mục "Các trạng thái" của `uc-specs.md`, chép đúng chữ (ví dụ lời mời hợp tác: `SENT`, `VIEWED`, `ACCEPTED`, `DECLINED`, `CANCELLED`). Danh sách giá trị ghi trong bảng truy vết. Kiểu cột (ENUM hay varchar): câu hỏi 5. |
| ER-28 | Cardinality và tính bắt buộc (mandatory hay optional) lấy từ câu có định lượng trong nguồn. Ví dụ: món thuộc một hoặc nhiều nhóm món (glossary, Q-58) nên `Dish` và `DishCategory` là quan hệ nhiều nhiều, tách bằng entity liên kết; cơ cấu món thuộc đúng một nhóm món (glossary, Q-58) nên khóa ngoại từ `DishStructureItem` tới `DishCategory` không cho phép rỗng. Nguồn không nêu thì ghi vào "Câu hỏi còn mở" của `erd.md`, không tự đặt. |
| ER-29 | Ràng buộc từ yêu cầu phi chức năng vẽ thành phần tử ERD, ghi nguồn `NFR-xx`: Unique Constraint cho lượt đặt chưa hủy theo (nhân viên, ngày phục vụ, loại bữa), dùng cột sinh ra nhận NULL khi lượt đặt `CANCELLED`, và cho lời mời đang chờ theo (doanh nghiệp, NCC) (NFR-07); khóa chống trùng (sự kiện, đối tượng, người nhận) của `NotificationOutbox` (NFR-13); cột `version` cho các đối tượng chuyển trạng thái do người dùng thao tác (NFR-14); bảng nhật ký tác vụ theo bộ (tên tác vụ, ngày nghiệp vụ, đối tượng) (NFR-06); nhật ký thao tác ai, lúc nào, giá trị cũ và mới (NFR-09); đơn giá cố định trong đơn đã chốt (NFR-02). Cách lưu cụ thể (bảng riêng hay cột) ghi câu hỏi nếu nguồn chưa nêu. |
| ER-30 | Mọi bảng dữ liệu nghiệp vụ gắn tenant (ADR-001). Tên và cách lưu cột tenant theo ADR-004 khi được chốt (đang đề xuất cột `tenant_id`); xem câu hỏi 6. |
| ER-31 | `design/database/erd.md` có bảng truy vết, theo cách của bảng truy vết Activity (AD-23, `design/activity/_template.md`): mỗi entity, cột, khóa chính, khóa ngoại, quan hệ (kèm cardinality, identifying hay non-identifying, mandatory hay optional) và unique constraint có một dòng ghi nguồn (file, mục, mã `BR-xx.n`, `Q-xx`, `NFR-xx`, `ADR-xxx`). Phần tử không ghi được nguồn tức là tự thêm. |
| ER-32 | Tên entity trùng tên class trong Class Diagram (`design/class/drawing-rules.md`, CD-25). VP có chức năng ánh xạ và đồng bộ giữa object model và data model (các mục Mapping Object Model to Data Model, Synchronizing object model and data model trong E10); có dùng hay không: câu hỏi 7. |

Khung bảng truy vết đề xuất cho `design/database/erd.md` (đề xuất, chờ duyệt):

| Phần tử | Loại (VP) | Nội dung trên sơ đồ | Nguồn | Ghi chú |
|---|---|---|---|---|
| `Invitation` | Entity | Invitation | glossary dòng Lời mời hợp tác | |
| `Invitation.status` | Column | `status : varchar(20)` | `scenario.md` GĐ3 bảng Trạng thái lời mời hợp tác | Giá trị: `SENT`, `VIEWED`, `ACCEPTED`, `DECLINED`, `CANCELLED` |
| Lời mời đang chờ theo cặp | Unique Constraint | (doanh nghiệp, NCC) | NFR-07, BR-13.2 | Cách áp dụng cho trạng thái "đang chờ": câu hỏi 8 |
| `Dish` và `DishCategory` | Many-to-Many Relationship | Entity liên kết | glossary dòng Nhóm món, Q-58 | |

## 4. Danh sách cấm

| Mã | Quy tắc |
|---|---|
| ER-33 | Không thêm entity, cột, quan hệ hay ràng buộc không có nguồn trong bảng truy vết. |
| ER-34 | Không đổi tên thuật ngữ đã thống nhất; tên entity theo glossary, muốn đổi tên thì sửa glossary trước. |
| ER-35 | Không vẽ bảng của tính năng giai đoạn 2 (ADR-006), ví dụ `ConnectionRequest`, `DishIngredient`, `Ingredient`, `SupplierStaff`, `PickupList`, `ProductionSummary`, `ContractAppendix`, `StatementAdjustment`. |
| ER-36 | Không tự chọn cardinality, tính bắt buộc, nullable hay identifying khi nguồn không nêu (ER-28). |
| ER-37 | Không để quan hệ nhiều nhiều trực tiếp trên ERD physical (ER-20). |
| ER-38 | Không trộn ký hiệu Chen (hình oval, hình thoi) vào ERD; chỉ dùng ký hiệu của công cụ Entity Relationship Diagram trong VP. |
| ER-39 | Không thêm màu, note hay tiêu đề sơ đồ. |

## 5. Tự kiểm tra trước khi xuất

Tương tự KT-01 đến KT-07 của `analysis/uc/writing-rules.md`.

| Mã | Kiểm tra |
|---|---|
| EK-01 | Mỗi entity có trong glossary và có dòng trong bảng truy vết. |
| EK-02 | Mỗi cột, khóa, quan hệ và ràng buộc có nguồn trong bảng truy vết. |
| EK-03 | Mỗi entity có khóa chính; mỗi quan hệ có khóa ngoại ở entity phía "nhiều" hoặc entity con. |
| EK-04 | Không còn quan hệ nhiều nhiều trực tiếp; mỗi entity liên kết có tên theo quy ước. |
| EK-05 | Các ràng buộc ở ER-29 có mặt khi bảng liên quan có trên sơ đồ. |
| EK-06 | Giá trị trạng thái ghi trong bảng truy vết khớp từng chữ với `scenario.md` và `uc-specs.md`. |
| EK-07 | Không có bảng giai đoạn 2 (ER-35). |
| EK-08 | Tên entity khớp tên class trong Class Diagram (ER-32). |
| EK-09 | Kiểu dữ liệu đúng DBMS đích, tên không trùng từ khóa dành riêng (ER-17). |
| EK-10 | File mô tả `.md` đạt KT-01 đến KT-07 của `analysis/uc/writing-rules.md`. |

## 6. Cách vẽ trong Visual Paradigm

| Mã | Quy tắc | Nguồn |
|---|---|---|
| ER-40 | Claude soạn mô tả và bảng truy vết trong `design/database/erd.md`; thành viên vẽ trong `design/vp/common.vpp` theo mô tả, báo nhóm trước khi sửa file này, xuất `design/database/erd.png` đặt cạnh file mô tả (ADR-002). Khi vẽ thấy cần sửa thì sửa mô tả trước. | ADR-002 |
| ER-41 | Tạo sơ đồ: chọn Diagram, New; trong cửa sổ New Diagram chọn Entity Relationship Diagram, bấm Next, nhập tên và mô tả, chọn model lưu sơ đồ, bấm OK. Chọn mức data model ở góc trên bên phải sơ đồ (Physical theo ER-16). | E2, E9 |
| ER-42 | Entity: chọn công cụ Entity trên diagram toolbar rồi bấm vào sơ đồ. | E2, E5 |
| ER-43 | Cột: chuột phải entity, chọn New Column; nhập `COL_NAME : COL_TYPE`, nhấn Enter để xác nhận và nhập cột tiếp theo, nhấn Esc khi xong. Chọn mọi cột: chọn một cột rồi nhấn Ctrl-A. | E2, E9 |
| ER-44 | Khóa chính: gõ `+` trước tên cột khi nhập; hoặc chuột phải cột, chọn Include in Primary Key (cách này cũng tạo khóa chính ghép); hoặc đánh dấu Include in Primary Key trong cửa sổ Column Specification. | E2, E9 |
| ER-45 | Quan hệ: đưa chuột lên entity nguồn, nhấn nút Resource Catalog và kéo ra; thả vào chỗ trống để tạo entity mới cùng quan hệ (ví dụ mục One-to-Many Relationship kèm Entity), hoặc thả lên entity có sẵn rồi chọn loại quan hệ. Chọn Many-to-Many Relationship thì VP tự tạo entity liên kết với hai quan hệ một nhiều. | E2, E5, E9 |
| ER-46 | Unique Constraint: chuột phải entity, chọn Open Specification…, mở tab Constraints, dùng nút Add ở góc dưới phải để thêm unique constraint, đặt tên, chọn cột và chuyển sang bằng nút `>`, bấm OK hai lần. Hiện tên ràng buộc: chuột phải nền sơ đồ, Presentation Options, Entity Columns Display Options, chọn Show Column Unique Constraint Name (entity phải đủ rộng). | E4 |
| ER-47 | Nullable: hiển thị bằng "N" theo mặc định; tắt bằng Presentation Options, Entity Columns Display Options, Column Constraints Presentation Option, bỏ chọn Show Nullable. Đề xuất, chờ duyệt: giữ hiển thị. | E2, E9 |
| ER-48 | Nếu vẽ mô hình conceptual hoặc logical trước: chuột phải nền sơ đồ, chọn Utilities, Transit to Logical/Physical ERD…, hoặc dùng mục Transit to Logical ERD, Transit to Physical ERD trên action bar bên phải; VP tạo ERD mới và giữ quan hệ chuyển đổi giữa hai mô hình. | E3 |
| ER-49 | Tùy chọn hiển thị chung đặt ở Project Options, mục ERD and ORM (ER-23). | E8 |
| ER-50 | Xuất ảnh một sơ đồ: chọn Project, Export, Active Diagram as Image; chọn chất lượng ảnh và định dạng PNG (có nền hoặc không nền), nhập tên file, bấm Save. Xuất nhiều sơ đồ: Project, Export, Diagrams as Image; có tùy chọn Max. Size, khử răng cưa (Graphics Anti-aliasing, Text Anti-aliasing), Slice Diagrams để cắt sơ đồ lớn thành nhiều ảnh, và Export image with frame (None, Export with frame, Export with border). Đề xuất, chờ duyệt: PNG có nền, frame None. | E11, E12 |

Ghi chú: bản VP Community Edition tự thêm dòng "Powered By Visual Paradigm Community Edition" ở góc phải dưới ảnh (ghi nhận khi xuất ảnh Activity, `design/activity/drawing-rules.md` mục 6).

## 7. Mẫu chuẩn

| Thứ tự | Mẫu | Trạng thái |
|---|---|---|
| 1 | Chưa có. Đề xuất vẽ thí điểm nhóm bảng của lời mời và quan hệ hợp tác (`Company`, `Supplier`, `Invitation`, `Partnership`), vì UC-13 đã có sơ đồ Activity thí điểm, rồi duyệt làm mẫu trước khi vẽ toàn bộ. | Chờ duyệt |

## 8. Câu hỏi còn mở

Những chỗ tài liệu VP không nói rõ hoặc dự án phải chọn. Không tự quyết.

1. Các trang VP đã đọc chỉ nói cardinality biểu diễn bằng crow's foot ở đầu connector, không mô tả bằng chữ từng dấu (không hoặc một, đúng một, không hoặc nhiều, một hoặc nhiều) và cách đánh dấu cột khóa ngoại. Cần thành viên vẽ thử trong VP 18.1 rồi ghi lại hình dạng thực tế vào file này.
2. Các trang VP đã đọc không nêu nét vẽ phân biệt quan hệ identifying và non-identifying, cũng không nêu nơi đặt mandatory hay optional trong VP. Cần tra trong Specification của relationship khi vẽ thử.
3. Khóa chính thay thế (ER-21) đặt tên gì (`id`?) và kiểu gì? Nguồn dự án chưa nêu.
4. Cách viết tên bảng và tên cột: giữ đúng tên glossary dạng PascalCase như `design/database/erd.md` đang dùng (`Supplier`), hay chuyển snake_case? Glossary đang dùng cả `selection_quantity` lẫn `deliveredAt`. E8 có các mẫu đặt tên (Primary Key Pattern, Foreign Key Pattern, Many To Many Join Table) cần đặt theo quy ước được chọn.
5. Cột trạng thái dùng kiểu ENUM hay varchar? ADR-004 đã chọn PostgreSQL (19/11/2026). Đề xuất, chờ duyệt: giữ `varchar(30)` (JPA ánh xạ thẳng bằng `@Enumerated(STRING)`, thêm giá trị không cần đổi kiểu), kèm ràng buộc CHECK liệt kê giá trị khi viết ràng buộc theo EK-05.
6. Cột tenant (ER-30): đặt ở mọi bảng nghiệp vụ hay chỉ ở bảng gốc của doanh nghiệp và NCC? Bảng có dữ liệu của cả hai bên (ví dụ `Invitation`, `Contract`) gắn tenant nào? ADR-004 đang ở trạng thái Đề xuất.
7. Có dùng chức năng đồng bộ Class Diagram và ERD của VP (ER-32) không, hay vẽ hai sơ đồ độc lập rồi đối chiếu bằng EK-08?
8. Ràng buộc "lời mời đang chờ theo (doanh nghiệp, NCC)" (NFR-07) chỉ áp dụng cho lời mời ở trạng thái chờ. Cách làm (cột sinh ra như lượt đặt, hay cách khác) cần chốt khi thiết kế bảng.
9. Một ERD cho toàn hệ thống hay tách theo module? Tài liệu VP đã đọc không nêu ngưỡng kích thước sơ đồ; E12 chỉ có chức năng cắt ảnh khi xuất.
10. Các dòng glossary không ghi giai đoạn nhưng có thể thuộc giai đoạn 2 (`OrderDispute`, `ServiceCancellation`, `SupportTicket`, `SupplierSanction`) cần nhóm xác nhận theo ADR-006 trước khi vẽ.
