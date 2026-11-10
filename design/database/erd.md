# DS-02: ERD

> Vẽ trong Visual Paradigm (`design/vp/common.vpp`), export `erd.png` cạnh file này. DDL đặt trong `schema.sql`.
> Tên bảng/cột lấy theo cột "Tên trong code" của `analysis/glossary.md`.

![ERD](erd.png)

## Danh sách bảng

| Bảng | Khóa chính | Khóa ngoại | Mô tả |
|---|---|---|---|
| | | | |

## Quan hệ

| Bảng A | Quan hệ | Bảng B | Ghi chú |
|---|---|---|---|
| `Supplier` | 1 – n | `Dish` | NCC sở hữu món |
| `Company` | 1 – n | `Employee` | |
| `Company` / `Supplier` | 1 – n | `Contract` | |
