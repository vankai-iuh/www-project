# ADR-005: Sơ đồ Use Case và Activity vẽ bằng PlantUML

- **Ngày**: 2026-11-10
- **Người quyết định**: Mai Văn Khai (đề xuất cho nhóm)
- **Trạng thái**: Đã chốt. **Sửa một phần ADR-002**, chỉ áp dụng cho sơ đồ Use Case và Activity. Từ 15/11/2026, phần sơ đồ Use Case không còn áp dụng (xem mục Cập nhật 2026-11-15); ADR này chỉ còn áp dụng cho Activity. Từ 15/11/2026 (chiều), Activity cũng chuyển sang Visual Paradigm (mục Cập nhật 2026-11-15, Activity); phần PlantUML không còn áp dụng.

## Bối cảnh

Theo ADR-002, Claude chỉ viết mô tả `.md`, còn thành viên vẽ trong Visual Paradigm (VP). Cách này có hai vấn đề:

- Với Use Case (40 UC, 10 actor) và Activity (mỗi UC một sơ đồ), khối lượng vẽ tay lớn.
- Mỗi lần sửa phải sửa ở hai nơi (mô tả và VP), và file `.vpp` không merge được trên Git.

## Quyết định

- **Sơ đồ Use Case** và **Activity Diagram** do **Claude vẽ**, nguồn là văn bản nằm trong Git; thành viên review ảnh.
- **Cập nhật 2026-11-10 (chiều)**: sơ đồ **Use Case tổng quát** phải theo style mẫu Visual Paradigm của nhóm (`analysis/references/mau-usecase.svg`). PlantUML tự xếp bố cục nên không làm được, vì vậy sơ đồ này do script `analysis/use-case-diagrams/gen_uc_overview.py` sinh SVG/PNG.
  - Script đọc bảng UC/actor từ `analysis/use-case-diagram.md` mục 3, và quan hệ «include» / «extend» từ mục 2.3.
  - Toạ độ đặt tay trong script, theo quy tắc ở mục 4 của file đó.
  - Activity vẫn dùng PlantUML. Các sơ đồ Use Case phụ bằng PlantUML (phân cấp tác nhân, 5 sơ đồ theo nhóm) **đã xóa** theo yêu cầu của nhóm; quan hệ kế thừa actor, «include», «extend» vẽ chung trong sơ đồ tổng quát.
- Nơi lưu:
  - Use Case: `analysis/use-case-diagrams/` (`gen_uc_overview.py` → `UC-00-tong-quat.svg/.png`). Mô tả bằng chữ: `analysis/use-case-diagram.md`.
  - Activity: `design/activity/UC-xx-ten.puml` + `.png` + `.md` cùng tên (template `design/activity/_template.md`).
- **Sơ đồ Use Case**: trước khi viết hoặc sửa, bắt buộc đọc `analysis/references/Common-mistakes-draw-UseCase-diagrams.md` và rà ảnh đã render theo checklist trong đó.
- Render:
  - Cài: `brew install plantuml` (kèm Graphviz và `rsvg-convert`).
  - Use Case tổng quát: `python3 analysis/use-case-diagrams/gen_uc_overview.py`.
  - PlantUML: `PLANTUML_LIMIT_SIZE=16384 plantuml -tpng *.puml` và `-tsvg`.
- **Sequence, Class, ERD, kiến trúc** vẫn theo ADR-002 (VP).

## Lý do & phương án đã loại

- **PlantUML (chọn)**:
  - Nguồn là văn bản: diff và merge được trên Git, Claude đọc và sửa trực tiếp.
  - Ký hiệu UML chuẩn: actor, boundary, package, generalization, swimlane, fork/join.
  - Mô tả và sơ đồ không còn lệch nhau.
- **Giữ VP cho Use Case/Activity**: loại vì tốn công vẽ tay, file `.vpp` không merge được, và dễ lệch giữa mô tả với sơ đồ.
- **draw.io**: loại vì file XML dài, khó đọc khi diff; bố cục phải chỉnh tay.
- **SVG vẽ tay**: loại vì sửa tốn công và không phải công cụ UML.

## Hệ quả

- Bố cục do Graphviz tự xếp. Sơ đồ lớn (vd Use Case tổng quát 40 UC) phải dùng liên kết ẩn `-[hidden]-` để chỉnh, và vẫn có giới hạn (ghi trong `analysis/use-case-diagram.md` mục 4).
- Báo cáo `.docx` chèn ảnh `.png` (hoặc `.svg`) render từ PlantUML.
- Máy nào cần render lại phải cài PlantUML.
- Sơ đồ Activity chỉ vẽ sau khi UC tương ứng đã có đặc tả trong `analysis/uc/`.

## Cập nhật 2026-11-15: sơ đồ Use Case chuyển sang Visual Paradigm

- Người quyết định: Mai Văn Khai.
- Sơ đồ Use Case tổng quát do thành viên vẽ bằng Visual Paradigm, theo ADR-002. Ảnh xuất lưu ở `analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, file `.vpp` đặt trong `design/vp/`. Ảnh này là sơ đồ dùng trong báo cáo mục 3.3.1, chèn bằng `analysis/report/tools/insert_uc_diagram.py`.
- `gen_uc_overview.py` và `UC-00-tong-quat.svg/.png` giữ làm bản tham khảo có mã UC, ngừng cập nhật.
- Activity Diagram giữ nguyên quyết định ở trên: Claude vẽ bằng PlantUML.
- Khi được yêu cầu, Claude rà ảnh sơ đồ Use Case theo `analysis/references/Common-mistakes-draw-UseCase-diagrams.md` và ghi chênh lệch với đặc tả vào `analysis/use-case-diagram.md` mục 6.
- Lý do: nhóm đã vẽ sơ đồ trong Visual Paradigm để trình bày với giảng viên, sơ đồ có thêm một số chức năng giai đoạn sau; dùng một sơ đồ thống nhất cho buổi trình bày và báo cáo.

## Cập nhật 2026-11-15 (Activity): vẽ trong Visual Paradigm

- Người quyết định: Mai Văn Khai.
- Activity Diagram vẽ trong Visual Paradigm, theo ký hiệu UML của VP và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png`. PlantUML không còn dùng cho Activity.
- Claude vẫn là người vẽ: `design/activity/tools/gen_vp_activity.py` sinh file XML theo định dạng nhập và xuất XML của VP (đặt sẵn vị trí, làn, đường nối), rồi dùng dòng lệnh của VP (`ImportXML`, `ExportDiagramImage`) để nạp vào `design/vp/activity.vpp` và xuất ảnh. Định dạng XML học từ một project VP có sẵn của nhóm; đã chạy được với VP 18.1 Community Edition (15/11/2026).
- Quy tắc vẽ: `design/activity/drawing-rules.md`. Mỗi sơ đồ có file `.md` với bảng truy vết nguồn trong đặc tả.
- Lý do: thống nhất ký hiệu với mẫu Visual Paradigm của nhóm và với sơ đồ Use Case; bảng truy vết giúp người review phát hiện phần tử không có trong đặc tả.
