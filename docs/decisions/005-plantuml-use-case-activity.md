# ADR-005: Sơ đồ Use Case và Activity vẽ bằng PlantUML

- **Ngày**: 2026-11-10
- **Người quyết định**: Mai Văn Khai (đề xuất cho nhóm)
- **Trạng thái**: Đã chốt. **Sửa một phần ADR-002**, chỉ áp dụng cho sơ đồ Use Case và Activity.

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
