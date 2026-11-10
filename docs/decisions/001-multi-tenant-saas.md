# ADR-001: Kiến trúc Multi-tenant SaaS

- **Ngày**: 2026-10-03 (ghi trong mục 1.5 của báo cáo)
- **Người quyết định**: Nhóm 14
- **Trạng thái**: Đã chốt

## Bối cảnh

Nền tảng phục vụ nhiều doanh nghiệp và nhiều NCC trên cùng một hệ thống.

## Quyết định

Dùng mô hình **Multi-tenant SaaS**: một ứng dụng dùng chung cho nhiều tổ chức (doanh nghiệp, NCC).

## Hệ quả

- Mọi dữ liệu nghiệp vụ phải gắn với tenant (`company_id` / `supplier_id`), và mọi truy vấn phải lọc theo tenant (NFR-01).
- Cách cô lập dữ liệu (chung DB và lọc theo cột tenant, hay tách schema) **chưa chốt**, sẽ quyết định trong ADR tech stack / thiết kế DB.
