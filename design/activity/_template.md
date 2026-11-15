# Activity: UC-xx <Tên use case>

> Chép file này thành `UC-xx-ten-khong-dau.md`. Trước khi soạn, đọc `design/activity/drawing-rules.md` và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png`.
> Chỉ vẽ khi UC đã có đặc tả trong `analysis/uc/uc-specs.md`. Mọi phần tử trên sơ đồ phải có dòng trong bảng truy vết, kèm nguồn trong đặc tả (AD-23). Phần tử không ghi được nguồn là lỗi.

| | |
|---|---|
| UC | UC-xx <Tên use case>, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-xx-ten-khong-dau.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/<tên file>.vpp`, sơ đồ "<tên sơ đồ>" |
| Trạng thái | Chưa vẽ / Đã vẽ, chờ duyệt / Đã duyệt |

![UC-xx activity](UC-xx-ten-khong-dau.png)

## 1. Làn

| Làn (tiêu đề in hoa) | Nguồn |
|---|---|
| <TÁC NHÂN> | Dòng Actor của đặc tả |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

Thứ tự từ trên xuống. Mã: I (initial node), A (action của luồng chính), E (action thông báo của ngoại lệ), D (decision node), M (merge node), F (final node).

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | <TÁC NHÂN> | | Bắt đầu luồng chính (AD-01) |
| A1 | Action | <TÁC NHÂN> | <câu của bước 1>. | bước 1 |
| D1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ x.1 |
| F1 | Activity Final Node | | | kết thúc của ngoại lệ x.1 / bước cuối |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 | | luồng chính |
| D1 | … | <điều kiện của ngoại lệ> | ngoại lệ x.1 |
| D1 | … | <mệnh đề phủ định> | luồng chính |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| xa | <tóm tắt> | Không vẽ |

## 5. Câu hỏi còn mở

Ghi những chỗ đặc tả chưa đủ để vẽ hoặc phải chọn cách trình bày (AD-28). Không tự quyết.

## 6. Kết quả rà ảnh

Ghi sau khi xuất ảnh: kết quả từng mục AK-01 đến AK-06 và các chênh lệch với ảnh mẫu.
