# Sequence: UC-XX <Tên use case>

> Chép file này thành `UC-XX-ten-khong-dau.md`. Vẽ sơ đồ trong Visual Paradigm (ADR-002), export PNG cùng tên đặt cạnh file này.
> Phần mô tả bằng chữ bên dưới là bắt buộc và phải khớp với sơ đồ.

| | |
|---|---|
| **UC** | UC-XX — `analysis/uc/UC-XX-*.md` |
| **Mã thiết kế** | DS-XX |
| **File VP** | `design/vp/<module>.vpp` |
| **Phụ trách** | |

![UC-XX sequence](UC-XX-ten-khong-dau.png)

## Thành phần (lifeline)

Actor → View → Controller → Service → Repository → Database. Thêm `Mail` / `Scheduler` nếu UC gửi email hoặc chạy theo lịch.

## Các bước (luồng chính)

| # | Từ → Đến | Message | Ghi chú |
|---|---|---|---|
| 1 | Actor → View | | Bước 1 trong đặc tả |
| 2 | View → Controller | | |
| 3 | Service → Repository | Kiểm tra tenant & điều kiện (vd hợp đồng Hiệu lực) | |

## Khối alt / opt (luồng thay thế, ngoại lệ)

- **alt** tại bước X: nếu … thì …

## Quy tắc nghiệp vụ áp dụng

- BR-XX.x
