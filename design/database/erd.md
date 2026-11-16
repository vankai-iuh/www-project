# DS-02: ERD

> Sinh bằng `python3 design/database/tools/gen_erd.py` (16/11/2026, bản nháp chờ duyệt) từ `design/tools/domain_model.py`, cùng nguồn với Class Diagram. DDL MySQL 8: `design/database/schema.sql`.
> Vẽ theo ký hiệu crow's foot của Visual Paradigm (`design/database/drawing-rules.md`); không xuất từ VP vì bản Community Edition không hiện cột khi xuất ảnh (xem `design/review/2026-11-16-giai-thich.md`).
> Ký hiệu trong bảng: PK khóa chính, FK khóa ngoại, PF vừa là khóa chính vừa là khóa ngoại, (N) là NOT NULL. Đường nét đứt là khóa ngoại non-identifying.

| Sơ đồ | Nhóm nghiệp vụ |
|---|---|
| ![](erd-0-tong-hop.png) | Tổng hợp: mọi class (bảng) và quan hệ của 4 sơ đồ nhóm bên dưới |
| ![](erd-1-tai-khoan-nha-cung-cap.png) | Tài khoản, doanh nghiệp, nhà cung cấp, lời mời, quan hệ hợp tác |
| ![](erd-2-mon-goi-suat.png) | Ngân hàng món, nhóm món, gói suất và cơ cấu suất |
| ![](erd-3-bang-gia-hop-dong.png) | Bảng giá, hợp đồng, phạm vi, địa chỉ giao hàng |
| ![](erd-4-thuc-don-dat-mon-thanh-toan.png) | Ca ăn, thực đơn, đặt món, đơn hàng, bảng kê, thanh toán |
