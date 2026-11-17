# Quy tắc vẽ Activity Diagram

> Áp dụng cho mọi Activity Diagram trong `design/activity/` (báo cáo mục 3.4). Bắt buộc đọc file này và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png` trước khi vẽ (`CLAUDE.md`, ADR-005 cập nhật 15/11/2026).
> Nội dung gốc do Mai Văn Khai viết ngày 15/11/2026; Claude trình bày lại thành bảng, đánh mã `AD-xx` (quy tắc) và `AK-xx` (tự kiểm tra), bổ sung mục 2 (ký hiệu theo Visual Paradigm), quy tắc luồng thay thế, bảng truy vết và mục 7 (mẫu chuẩn).
> Trạng thái: Đang thí điểm với UC-13. Người dùng duyệt và sửa quy tắc tới khi đúng ý, rồi mới vẽ các UC còn lại.
> Công cụ: Visual Paradigm. Claude là người vẽ: sinh file XML để nhập vào VP rồi xuất ảnh (mục 6).

## 1. Bảng ký hiệu theo ảnh mẫu "Thêm sách"

Mỗi dòng là một phần tử UML theo quy ước Visual Paradigm, kèm hình dạng và tên công cụ trong VP, lấy đúng theo ảnh mẫu.

| Mã | Phần tử | Công cụ trong VP | Ký hiệu | Quy định |
|---|---|---|---|---|
| AD-01 | Initial node | Initial Node | Chấm tròn đen | Một nút, ở làn tác nhân |
| AD-02 | Action | Action | Chữ nhật bo góc, nền trắng, viền đen | Câu đầy đủ, có dấu chấm cuối |
| AD-03 | Decision | Decision Node | Hình thoi, điều kiện ghi phía trên bên phải dạng câu hỏi, vd "Thiếu thông tin người liên hệ?" | Điều kiện là vế "Nếu …" của ngoại lệ. Hai mũi tên ra ghi guard `true` (đi vào ngoại lệ) và `false` (đi tiếp luồng chính) (chốt 17/11/2026) |
| AD-04 | Swimlane | Vertical Swimlane | Cột có tiêu đề in hoa | Trái là tác nhân, phải là HỆ THỐNG |
| AD-05 | Final node | Activity Final Node | Chấm đen có vòng ngoài | Mỗi luồng kết thúc ở một nút cuối |
| AD-06 | Control flow | Control Flow | Mũi tên liền, đầu mở | Nhánh lỗi quay về bước nhập |

## 2. Ký hiệu theo Visual Paradigm

Nguồn: [What is Activity Diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-activity-diagram/) (Visual Paradigm, đọc ngày 15/11/2026). Bảng giữ đủ 12 phần tử trang này nêu, theo đúng thứ tự trên trang. Cột "Định nghĩa" dịch sát câu của VP. Trang chỉ minh họa hình bằng ảnh, nên cột "Hình vẽ" ghi theo ký hiệu UML chuẩn mà VP dùng. Cột "Cách dùng trong dự án" là đề xuất, chờ duyệt cùng sơ đồ thí điểm.

| Mã | Phần tử VP | Định nghĩa | Hình vẽ | Cách dùng trong dự án |
|---|---|---|---|---|
| AD-07 | Activity | Biểu diễn một tập các hành động | Khung chữ nhật bo góc chứa các action | Không dùng: sơ đồ không có khung hay tiêu đề (AD-27) |
| AD-08 | Action | Một việc cần thực hiện | Chữ nhật bo góc | Theo AD-02 và AD-19 |
| AD-09 | Control Flow | Thể hiện thứ tự thực hiện | Mũi tên liền | Theo AD-06 |
| AD-10 | Object Flow | Thể hiện đường đi của một đối tượng từ một hoạt động (hoặc action) sang hoạt động khác | Mũi tên nối với object node | Không dùng |
| AD-11 | Initial Node | Biểu diễn điểm bắt đầu của một tập hành động hoặc hoạt động | Chấm tròn đen | Theo AD-01 |
| AD-12 | Activity Final Node | Dừng mọi control flow và object flow trong một hoạt động | Chấm đen có vòng ngoài | Theo AD-05 |
| AD-13 | Object Node | Biểu diễn một đối tượng được nối với các Object Flow | Chữ nhật góc vuông | Không dùng |
| AD-14 | Decision Node | Biểu diễn một điều kiện kiểm tra, bảo đảm control flow hoặc object flow chỉ đi theo một nhánh | Hình thoi | Theo AD-03 và AD-20 |
| AD-15 | Merge Node | Gộp lại các nhánh đã được tách ra bởi một decision node | Hình thoi | Chỉ dùng khi nhiều nhánh cùng dẫn vào một action, hoặc cho vòng lặp của ngoại lệ "quay lại bước N với <X> kế tiếp; hết <X> thì kết thúc": merge node đặt trước nút quyết định của ngoại lệ, sau thông báo là nút "Còn <X> kế tiếp?" với `true` quay về merge node, `false` tới final node (UC-22) |
| AD-16 | Fork Node | Tách hành vi thành các luồng hoạt động song song | Thanh đen đậm | Chỉ dùng khi đặc tả ghi rõ hai việc chạy song song; không tự tách một bước thành các luồng song song |
| AD-17 | Join Node | Gộp lại các luồng hoạt động song song | Thanh đen đậm | Đi cặp với Fork Node |
| AD-18 | Swimlane và Partition | Nhóm các hoạt động do cùng một tác nhân thực hiện, hoặc nhóm các hoạt động trong một luồng xử lý | Cột có tiêu đề | Theo AD-04; thêm làn chỉ khi đặc tả có tác nhân thứ hai |

Ảnh mẫu "Thêm sách" và trang VP không có Flow Final Node, nên dự án không dùng ký hiệu này.

### 2.1. Ký hiệu bổ sung theo các trang khác của Visual Paradigm

Bổ sung ngày 15/11/2026 (đề xuất, chờ duyệt). Bảng ở mục 2 chỉ theo trang "What is Activity Diagram?". Các trang dưới đây của VP, đọc ngày 15/11/2026, nêu thêm phần tử và quy tắc trình bày; các bảng dẫn nguồn bằng mã ở cột đầu.

| Mã | Trang | Đường dẫn |
|---|---|---|
| A1 | Activity Diagram (VP Gallery, danh mục phần tử) | https://www.visual-paradigm.com/VPGallery/diagrams/Activity.html |
| A2 | Activity Diagram (Software Design Handbook) | https://www.visual-paradigm.com/learning/handbooks/software-design-handbook/activity-diagram.jsp |
| A3 | How to Draw Activity Diagram? (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/94/2580/6713_drawingactiv.html |
| A4 | How to Split a Control Flow in Activity Diagram? (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/94/2580/85419_splittingcon.html |
| A5 | How to Draw an Activity Diagram in UML? (tutorial) | https://www.visual-paradigm.com/tutorials/how-to-draw-activity-diagram-in-uml/ |
| A6 | Mastering UML Activity Diagrams: A Comprehensive Guide to Modeling Workflows, Algorithms, and System Logic | https://www.visual-paradigm.com/guide/mastering-uml-activity-diagrams-a-comprehensive-guide-to-modeling-workflows-algorithms-and-system-logic/ |
| A7 | Mastering UML Activity Diagrams: A Comprehensive Guide to Workflow and Logic Modeling | https://www.visual-paradigm.com/guide/mastering-uml-activity-diagrams-a-comprehensive-guide-to-workflow-and-logic-modeling/ |
| A8 | Exporting active diagram as image (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6559_exportingact.html |
| A9 | Exporting multiple diagrams as images (VP User's Guide) | https://www.visual-paradigm.com/support/documents/vpuserguide/124/131/6558_exportingmul.html |

Ký hiệu chưa có ở mục 1 và mục 2. Cột "Định nghĩa" dịch sát câu của VP; khi VP chỉ minh họa bằng ảnh, cột "Hình vẽ" ghi theo ký hiệu UML chuẩn và nói rõ điều đó.

| Mã | Phần tử VP | Định nghĩa | Hình vẽ | Cách dùng trong dự án (đề xuất, chờ duyệt) | Nguồn |
|---|---|---|---|---|---|
| AD-32 | Flow Final Node | Một flow final hủy mọi token tới nó; không ảnh hưởng tới các luồng khác. Flow final dừng một luồng điều khiển mà không kết thúc toàn bộ activity. | Vòng tròn có dấu X bên trong. | Không dùng; mỗi luồng kết thúc ở Activity Final Node (AD-05). Xem câu hỏi 2 ở mục 8. | A1, A6, A7 |
| AD-33 | Send Signal Action | Action tạo một thể hiện tín hiệu từ đầu vào và truyền tới đối tượng đích; bên yêu cầu tiếp tục ngay. Send signal action gửi tín hiệu ra ngoài activity và không chờ phản hồi từ bên nhận. | Hình ngũ giác lồi, tên đặt bên trong. | Không dùng; việc "gửi thông báo" trong đặc tả vẽ là Action thường (AD-19). Xem câu hỏi 3 ở mục 8. | A1, A2 |
| AD-34 | Accept Event Action | Action chờ một sự kiện thỏa điều kiện xảy ra. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình chữ nhật có khía lõm hình chữ V ở cạnh trái. | Không dùng. | A1 |
| AD-35 | Accept Time Event Action | Khi sự kiện là sự kiện thời gian, giá trị kết quả chứa thời điểm sự kiện xảy ra; VP gọi là "wait time action". | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình đồng hồ cát. | Không dùng. Xem câu hỏi 4 ở mục 8 cho UC do Bộ hẹn giờ thực hiện. | A1 |
| AD-36 | Call Behavior Action | Call action gọi trực tiếp một behavior; VP xếp đây là một loại (Type) của Action. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình Action có biểu tượng cây chĩa ở góc dưới phải. | Không dùng. Xem câu hỏi 5 ở mục 8. | A1 |
| AD-37 | Input Pin, Output Pin, Value Pin | Input pin là object node nhận giá trị từ action khác qua object flow; output pin là object node chuyển giá trị cho action khác qua object flow; value pin là input pin cung cấp cho action một giá trị không đến từ object flow. | Hình vuông nhỏ gắn trên cạnh của action. | Không dùng (đi cùng AD-10, AD-13). | A1, A6, A7 |
| AD-38 | Activity Parameter Node | Object node ở đầu và cuối các luồng, nhận đầu vào cho activity và cung cấp đầu ra của activity. Tham số của activity hiển thị trên viền và liệt kê dưới tên activity. | Hình chữ nhật trên viền khung activity. | Không dùng (sơ đồ không có khung, AD-27). | A1, A2 |
| AD-39 | Central Buffer Node, Data Store Node | Central buffer node nhận token từ các object node phía trước và chuyển cho các object node phía sau. Data store node: VP chỉ liệt kê thuộc tính, không định nghĩa. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: hình chữ nhật có từ khóa «centralBuffer» hoặc «datastore». | Không dùng. | A1 |
| AD-40 | Interruptible Activity Region | Nhóm hoạt động hỗ trợ việc chấm dứt token; khi token rời vùng qua cạnh ngắt được chỉ định, mọi token và hành vi trong vùng bị chấm dứt. | Hình chữ nhật bo góc nét đứt bao các node có thể bị ngắt; cạnh ngắt vẽ hình tia chớp. | Không dùng. | A1, A6, A7 |
| AD-41 | Exception Handler | Phần tử đặc tả phần thân cần thực hiện khi ngoại lệ được chỉ định xảy ra. | VP chỉ minh họa bằng ảnh. | Không dùng; ngoại lệ "Nếu …" của đặc tả vẽ bằng Decision Node (AD-20). | A1 |
| AD-42 | Expansion Region, Expansion Node | Expansion region là vùng lồng chặt trong activity, có đầu vào và đầu ra tường minh. Expansion node là object node chỉ luồng đi qua ranh giới của expansion region. | VP chỉ minh họa bằng ảnh. | Không dùng. | A1 |
| AD-43 | Loop Node, Conditional Node, Sequence Node, Structured Activity Node | Loop node là structured activity node biểu diễn vòng lặp có phần khởi tạo, kiểm tra và thân. Conditional node là structured activity node biểu diễn một lựa chọn loại trừ giữa các phương án. Sequence node là structured activity node thực hiện các action theo thứ tự. VP ghi định nghĩa của Structured Activity Node trùng với Sequence Node. | VP chỉ minh họa bằng ảnh. | Không dùng. | A1 |
| AD-44 | Note | Note (comment) cho phép gắn các ghi chú vào phần tử, không mang ngữ nghĩa. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: chữ nhật gấp góc. | Không dùng (AD-27). | A1 |
| AD-45 | Constraint | Điều kiện hoặc giới hạn diễn đạt bằng ngôn ngữ tự nhiên hoặc ngôn ngữ máy đọc được. | VP chỉ minh họa bằng ảnh. Theo UML chuẩn: văn bản trong ngoặc nhọn. | Không dùng. | A1 |

Quy tắc trình bày theo VP chưa có ở các mục trên:

| Mã | Quy tắc | Nguồn |
|---|---|---|
| AD-46 | Decision Node vẽ hình thoi nhỏ có một control flow đi vào; mỗi control flow đi ra được ghi điều kiện dẫn tới luồng đó. Decision node nhận token ở một cạnh vào và đưa ra nhiều cạnh ra. | A1, A2 |
| AD-47 | Merge Node vẽ hình thoi nhỏ có nhiều control flow đi vào và một control flow đi ra; merge gom các luồng thay phiên nhau, nhận một luồng, không đồng bộ các luồng. | A1, A2, A6 |
| AD-48 | Fork Node vẽ thanh ngắn đặc có một luồng vào và nhiều luồng ra, tách thành các luồng đồng thời; Join Node vẽ thanh ngắn đặc có nhiều luồng vào và một luồng ra, đồng bộ các luồng. Fork và join làm sơ đồ khó đọc hơn nên dùng hạn chế (phù hợp AD-16, AD-17). | A1, A2, A6, A7 |
| AD-49 | Guard là biểu thức Boolean đặt trong ngoặc vuông, ví dụ `[balance > 0]`; luồng chỉ đi qua cạnh khi guard đúng. Các guard của một decision node phải loại trừ nhau và phủ hết các trường hợp. Chênh lệch với dự án: guard hiện hiển thị bằng tên control flow, không có ngoặc vuông (ghi chú kỹ thuật ở mục 6); đã chốt giữ cách hiện tại (câu hỏi 1 ở mục 8). | A7 |
| AD-50 | Activity Final Node: node đầu tiên được chạm tới sẽ dừng mọi luồng trong activity; một activity có thể có nhiều activity final node (phù hợp AD-05). | A1 |
| AD-51 | Partition có thể lồng nhau thành phân cấp; action hoặc đối tượng đặt trên ranh giới giữa các partition thuộc nhiều nhóm. Đề xuất, chờ duyệt: không lồng partition và không đặt action trên ranh giới làn. | A2 |
| AD-52 | Khi activity diagram quá lớn thì tách thành nhiều sơ đồ. | A7 |

## 3. Ánh xạ từ đặc tả UC sang sơ đồ

Nguồn đặc tả: `analysis/uc/uc-specs.md`.

| Mã | Quy tắc |
|---|---|
| AD-19 | Mỗi bước của luồng chính là một action, đặt ở làn của tác nhân thực hiện bước đó. |
| AD-20 | Mỗi ngoại lệ dạng "Nếu …" là một nút quyết định. |
| AD-21 | Câu thông báo chép nguyên văn, đặt trong ngoặc kép. |
| AD-22 | Luồng thay thế không vẽ. Mỗi luồng thay thế được liệt kê trong bảng truy vết với ghi chú "Không vẽ" (chốt 15/11/2026). |
| AD-23 | File `.md` của mỗi sơ đồ có bảng truy vết: mỗi phần tử trên sơ đồ ghi rõ nguồn từ bước nào trong đặc tả (vd "bước 4", "ngoại lệ 6.1"). Phần tử nào không ghi được nguồn tức là AI tự thêm; người review nhìn là thấy ngay. Khung bảng ở `design/activity/_template.md`. |

## 4. Danh sách cấm

| Mã | Quy tắc |
|---|---|
| AD-24 | Không thêm hoạt động, nhánh, thông báo hay tác nhân không có trong `uc-specs.md`. |
| AD-25 | Không đổi lời văn của câu thông báo. |
| AD-26 | Không gộp hoặc tách bước theo ý riêng. Ngoại lệ duy nhất (chốt 17/11/2026): bước của hệ thống viết gộp "Kiểm tra X, lưu Y …" được tách thành action "Kiểm tra X." và action phần còn lại, các nút quyết định của bước đặt giữa hai action; cả hai ghi nguồn cùng bước (vd "bước 6 (vế \"kiểm tra\")", "bước 6 (vế còn lại)"). |
| AD-27 | Không thêm tiêu đề, ghi chú hay màu khác với mẫu. |
| AD-28 | Khi thiếu thông tin: dừng lại, ghi câu hỏi (`Q-xx`, hoặc ghi chú ở mục "Câu hỏi còn mở" trong file `.md` của sơ đồ) và hỏi người dùng. Không tự suy luận. |

## 5. Tự kiểm tra trước khi xuất

Tương tự KT-01 đến KT-07 của `analysis/uc/writing-rules.md`.

| Mã | Kiểm tra |
|---|---|
| AK-01 | Mỗi bước trong luồng chính của đặc tả có đúng một action. |
| AK-02 | Mỗi ngoại lệ "Nếu …" có một nút quyết định; mỗi nhánh ra có guard. |
| AK-03 | Không có phần tử nào thiếu nguồn trong bảng truy vết; mọi bước, ngoại lệ và luồng thay thế của đặc tả đều có dòng trong bảng. |
| AK-04 | Câu thông báo khớp từng chữ với đặc tả. |
| AK-05 | Mỗi luồng kết thúc ở một final node; có đúng một initial node, ở làn tác nhân. |
| AK-06 | Ký hiệu và trình bày giống ảnh mẫu: làn có tiêu đề in hoa, không có tiêu đề sơ đồ, không màu, không ghi chú. |

Bổ sung ngày 15/11/2026 theo tài liệu VP ở mục 2.1 (đề xuất, chờ duyệt):

| Mã | Kiểm tra |
|---|---|
| AK-07 | Mỗi decision node có đúng một control flow đi vào; mỗi merge node có đúng một control flow đi ra (AD-46, AD-47). |
| AK-08 | Mỗi decision node ghi điều kiện dạng câu hỏi; hai guard ra là cặp `true` và `false`, nên loại trừ nhau và phủ hết các trường hợp (AD-03, AD-49). |
| AK-09 | Không có ký hiệu AD-32 đến AD-45 trên sơ đồ khi ký hiệu đó chưa được duyệt dùng. |
| AK-10 | Action "Kiểm tra …" đứng ngay trước nút quyết định chỉ chứa việc kiểm tra, không lưu, chuyển, tạo, gửi hay thông báo (AD-26). |

## 6. Cách vẽ trong Visual Paradigm

| Mã | Quy tắc |
|---|---|
| AD-29 | Claude là người vẽ. Script `design/activity/tools/gen_vp_activity.py` đọc bảng truy vết trong file `.md` của sơ đồ, đặt toạ độ theo AD-30, ghi XML theo định dạng nhập và xuất XML của VP (`design/vp/activity.xml`), rồi gọi dòng lệnh của VP để nhập vào `design/vp/activity.vpp` và xuất ảnh PNG. Không vẽ tay trong VP, không sửa ảnh sau khi xuất; muốn đổi sơ đồ thì sửa bảng truy vết rồi chạy lại. |
| AD-30 | Bố cục theo ảnh mẫu: làn tác nhân bên trái, làn HỆ THỐNG bên phải; luồng chính đi từ trên xuống, xen kẽ giữa hai làn theo thứ tự bước; nhánh lỗi tách sang phải hoặc trái từ nút quyết định, thông báo lỗi đặt cạnh nút quyết định và mũi tên quay về action nhập; không có đường cắt nhau nếu tránh được. |
| AD-31 | File lưu: mô tả và bảng truy vết `design/activity/UC-xx-ten-khong-dau.md`, ảnh `design/activity/UC-xx-ten-khong-dau.png` cùng tên, project VP trong `design/vp/`. |

Cách chạy (cần cài Visual Paradigm; đã chạy với VP 18.1 Community Edition):

```bash
python3 design/activity/tools/gen_vp_activity.py            # vẽ mọi UC có file mô tả
python3 design/activity/tools/gen_vp_activity.py UC-13      # chỉ vẽ UC-13
python3 design/activity/tools/gen_vp_activity.py --xml-only # chỉ ghi XML, không gọi VP
```

Ghi chú kỹ thuật (khảo sát ngày 15/11/2026):
- Dòng lệnh của VP nằm ở `Visual Paradigm.app/Contents/Resources/app/scripts` (`ImportXML`, `ExportXML`, `ExportDiagramImage`). Các script `.sh` ở đó dùng tuỳ chọn JVM cũ nên không chạy; `design/activity/tools/vp.sh` gọi cùng lớp Java mà bỏ tuỳ chọn đó.
- Định dạng XML học từ một project VP có sẵn của Mai Văn Khai (xuất bằng `ExportXML -simple`), không đưa file mẫu vào repo. Mỗi sơ đồ gồm: mô hình `ActivitySwimlane2` chứa các `ActivityPartition` (làn), các node, `ControlFlow` trong `ModelRelationshipContainer`; hình `ActivitySwimlane2` chứa `ActivitySwimlane2Compartment` và `ActivityPartitionHeader` cho từng làn, các node đặt trong compartment của làn, `ControlFlow` có danh sách điểm gãy.
- Guard hiển thị bằng tên của control flow, giống project VP mẫu, nên trên sơ đồ không có dấu ngoặc vuông.
- `.vpp` tạo lại mỗi lần chạy; mã phần tử sinh từ mã UC và mã phần tử nên XML chạy lại cho cùng kết quả.
- Bản VP Community Edition tự thêm dòng "Powered By Visual Paradigm Community Edition" ở góc phải dưới ảnh.

Tên công cụ và thao tác trong VP theo tài liệu VP, bổ sung ngày 15/11/2026 (đề xuất, chờ duyệt). Dùng để đối chiếu khi mở project VP hoặc kiểm tra ảnh; theo AD-29, không vẽ tay.

| Mã | Quy tắc | Nguồn |
|---|---|---|
| AD-53 | Tạo sơ đồ: chọn Diagram, New; trong cửa sổ New Diagram chọn Activity Diagram, bấm Next, nhập tên và mô tả, chọn model lưu ở ô Location, bấm OK. | A3, A5 |
| AD-54 | Làn: công cụ Horizontal Swimlane hoặc Vertical Swimlane trên diagram toolbar (Vertical Swimlane nằm trong nút tam giác nhỏ cạnh Horizontal Swimlane). Đổi tên làn: nhấp đúp vào tên partition. Thêm làn: chuột phải một partition, chọn Insert Partition Before hoặc Insert Partition After; hoặc chuột phải vùng trống của swimlane, chọn Add Vertical Partition. | A3, A5 |
| AD-55 | Initial Node: bấm công cụ Initial Node rồi bấm vào trong partition nơi luồng bắt đầu. Action, Decision Node, Activity Final Node: đưa chuột lên hình nguồn, nhấn giữ nút Resource Catalog, kéo tới vị trí mới, thả và chọn Control Flow rồi chọn Action, Decision Node hoặc Activity Final Node; hình mới được nối với hình nguồn bằng control flow. Caption của decision node kéo đi được. | A3, A5 |
| AD-56 | Chèn vào control flow có sẵn: đưa chuột lên control flow, bấm biểu tượng split resource, chọn Action, decision node hoặc fork node; control flow cũ được nối lại qua hình mới và giữ nguyên chi tiết. | A4 |
| AD-57 | Xuất ảnh thủ công khi cần đối chiếu với ảnh do script xuất: chọn Project, Export, Active Diagram as Image, chọn chất lượng và định dạng PNG (có nền hoặc không nền); xuất nhiều sơ đồ bằng Project, Export, Diagrams as Image, mục Export image with frame chọn None để không có tiêu đề (AD-27). | A8, A9 |
| AD-58 | VP có chức năng Scenarios, Edit Scenarios… để lấy một đường đi từ initial node qua các decision node và sinh sơ đồ khác từ đường đi đó. Đề xuất, chờ duyệt: không dùng; Sequence Diagram soạn trực tiếp từ đặc tả theo `design/sequence/drawing-rules.md`. | A3 |

## 7. Mẫu chuẩn

| Thứ tự | Mẫu | Trạng thái |
|---|---|---|
| 1 | `analysis/references/Activity Diagram - Them Sach.png` (mẫu của nhóm) | Đã chốt |
| 2 | `design/activity/UC-13-gui-loi-moi-hop-tac` (thí điểm, đã vẽ 15/11/2026) | Chờ duyệt |

## 8. Câu hỏi còn mở về ký hiệu theo Visual Paradigm

Bổ sung ngày 15/11/2026 khi đối chiếu với tài liệu VP ở mục 2.1. Những chỗ tài liệu VP không nói rõ hoặc dự án phải chọn; không tự quyết (AD-28).

1. A7 ghi guard trong ngoặc vuông (AD-49), còn sơ đồ của dự án hiện hiển thị guard bằng tên control flow, không có ngoặc vuông, giống project VP mẫu (mục 6). Giữ cách hiện tại hay thêm ngoặc vuông? Đã chốt 17/11/2026: giữ cách hiện tại, guard ghi `true` và `false` (AD-03).
2. Mục 2 ghi trang VP không có Flow Final Node; các trang A1, A6, A7 có định nghĩa ký hiệu này (AD-32). Dự án giữ quyết định không dùng chứ?
3. Bước "gửi thông báo cho NCC" (ví dụ UC-13 bước 4) có nên vẽ bằng Send Signal Action (AD-33) thay cho Action thường không?
4. UC do Bộ hẹn giờ thực hiện (ví dụ UC-34 Chốt đơn) có dùng Accept Time Event Action (AD-35) làm điểm bắt đầu thay cho Initial Node không? Làn của Bộ hẹn giờ đặt tên thế nào?
5. «include» UC-03 Đăng nhập có vẽ bằng Call Behavior Action (AD-36) không, hay bỏ qua vì đã là tiền điều kiện của đặc tả?
6. Tài liệu VP đã đọc không nêu tên công cụ tạo Merge Node, Fork Node, Join Node từ Resource Catalog (A4 chỉ nêu decision node và fork node trong chức năng split). Khi cần các node này, script phải học định dạng XML từ một project VP có sẵn như đã làm với các node hiện có. Cập nhật 17/11/2026: Merge Node đã dùng ở UC-22 với thẻ XML `MergeNode`; VP 18.1 nhập và xuất ảnh đúng.
