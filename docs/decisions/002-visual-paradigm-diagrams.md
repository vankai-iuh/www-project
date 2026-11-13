# ADR-002: Vẽ toàn bộ sơ đồ bằng Visual Paradigm

- **Ngày**: 2026-10-24
- **Người quyết định**: Nhóm 14
- **Trạng thái**: Đã chốt (thay thế quy ước Mermaid trước đó). **Sửa một phần bởi ADR-005 (2026-11-10)**: sơ đồ Use Case và Activity chuyển sang PlantUML; ADR này còn áp dụng cho Sequence, Class, ERD, kiến trúc.

## Bối cảnh

Báo cáo cần nhiều loại sơ đồ: Use Case, Activity, Sequence, Class, ERD, kiến trúc. Team cần thống nhất một công cụ.

## Quyết định

Mọi sơ đồ đưa vào báo cáo đều vẽ bằng **Visual Paradigm (VP)**.

## Cách lưu trữ

- File project VP: `design/vp/`, **mỗi người một file theo module** (vd `design/vp/order.vpp`). Sơ đồ tổng quát (Use Case tổng, ERD, Class) để trong `design/vp/common.vpp` và chỉ một người sửa tại một thời điểm.
- Ảnh export (PNG) đặt cạnh file mô tả, cùng tên: `design/sequence/UC-32-dat-mon.png` ↔ `UC-32-dat-mon.md`.
- File `.md` của mỗi sơ đồ chứa **mô tả bằng chữ** (thành phần, quan hệ, các bước), để Claude và người review đọc/grep được mà không cần mở VP.

## Quy trình vẽ

1. **Claude** soạn file `.md` mô tả sơ đồ từ đặc tả UC (`analysis/uc/`). Mô tả dùng đúng tên phần tử của VP (Actor, Lifeline, Message, Return Message, Combined Fragment `alt`/`opt`/`loop`, Swimlane, Action, Decision Node, Fork/Join, Entity, Class, Association, Multiplicity…), đủ chi tiết để vẽ lại mà không cần đoán.
2. **Thành viên** vẽ trong VP theo mô tả, export PNG cùng tên đặt cạnh file `.md`.
3. Nếu khi vẽ thấy cần sửa, sửa mô tả `.md` trước (hoặc nhờ Claude sửa), rồi mới sửa sơ đồ, để hai bên luôn khớp nhau.

## Lý do

- VP là công cụ dùng trong môn học, xuất ảnh đẹp cho báo cáo.
- Claude không đọc được `.vpp` và đọc ảnh kém chính xác, nên phần mô tả bằng chữ là bắt buộc.

## Hệ quả

- `.vpp` là file nhị phân, Git **không merge được**: phải tách file theo người/module, và báo trong nhóm trước khi sửa `common.vpp`.
- Khi sửa sơ đồ trong VP phải export lại ảnh **và** cập nhật mô tả trong `.md`.
- Mermaid chỉ còn dùng cho sơ đồ điều hướng nội bộ (vd luồng tổng thể trong `analysis/use-cases.md`), không đưa vào báo cáo.
