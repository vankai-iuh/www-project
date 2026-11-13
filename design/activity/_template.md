# Activity: UC-XX <Tên use case>

> Chép file này thành `UC-XX-ten-khong-dau.md` và tạo `UC-XX-ten-khong-dau.puml` cùng tên (ADR-005).
> Render: `PLANTUML_LIMIT_SIZE=16384 plantuml -tpng -tsvg UC-XX-ten-khong-dau.puml`, ra `.png` và `.svg` đặt cạnh file này.
> Chỉ vẽ khi UC đã có đặc tả trong `analysis/uc/`. Phần mô tả bằng chữ bên dưới là bắt buộc và phải khớp với sơ đồ.

| | |
|---|---|
| **UC** | UC-XX — `analysis/uc/UC-XX-*.md` |
| **Nguồn sơ đồ** | `design/activity/UC-XX-ten-khong-dau.puml` |
| **Phụ trách** | |

![UC-XX activity](UC-XX-ten-khong-dau.png)

## Swimlane

Actor · Hệ thống (thêm lane khác nếu có, vd NCC / Doanh nghiệp)

## Các hoạt động

| # | Lane | Hoạt động / Quyết định | Nhánh |
|---|---|---|---|
| 1 | Actor | | |
| 2 | Hệ thống | ◇ Điều kiện …? | Có → 3 · Không → 2e |

## Khung PlantUML mẫu

```plantuml
@startuml UC-XX-ten-khong-dau
skinparam defaultFontName Arial
skinparam monochrome true
skinparam shadowing false
title UC-XX – <Tên use case>

|Actor|
start
:Hoạt động 1;
|Hệ thống|
:Kiểm tra điều kiện;
if (Điều kiện hợp lệ?) then (có)
  :Hoạt động 3;
else (không)
  :Báo lỗi;
  |Actor|
  stop
endif
|Hệ thống|
fork
  :Gửi thông báo email;
fork again
  :Ghi nhật ký (NFR-09);
end fork
|Actor|
:Xem kết quả;
stop
@enduml
```

Quy tắc: tên lane trùng tên actor trong `analysis/use-case-diagram.md`; mỗi nhánh `if` phải có nhãn; mỗi luồng kết thúc bằng `stop` (hoặc `end` nếu bị hủy).
