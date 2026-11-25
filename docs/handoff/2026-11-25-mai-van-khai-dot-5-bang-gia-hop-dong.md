# Handoff 2026-11-25, Mai Văn Khai: đợt 5 bảng giá và hợp đồng xong

> Tiếp theo `2026-11-20-mai-van-khai-dot-4-va-dia-chi.md`. Nhánh `khai/bang-gia-hop-dong` (đã push). PR #16 đã merge phần đầu của nhánh, phần mới cần pull request mới. Chi tiết ở `docs/progress.md` (hai mục ngày 25/11).

## Đã làm

- Lượt 5a (UC-16, UC-17): nghiệm thu mã đã commit ngày 23/11; sửa hai E2E đăng xuất; QA APPROVED sau khi sửa M1 (responsive trang chi tiết), Security PASS.
- Lượt 5b (UC-18, UC-19) qua `/orchestrate`: hợp đồng, PDF, email kèm file, nút "Chuyển hiệu lực" thủ công; QA APPROVED, Security PASS.
- Sửa lỗi Major số hợp đồng trùng giữa các nhà cung cấp (V14); đổi tên record lồng trùng tên để `gen:api` sinh đúng kiểu.
- Mai Văn Khai duyệt Phần B mẫu hợp đồng (Phụ lục A của thiết kế đợt 5), giữ nguyên bản V13.
- Kết quả: backend 197/197, `tsc`, lint, Vitest 105/105, build đạt; Playwright toàn bộ đạt trước lượt 5b; sau sửa V14 chạy lại `contract.spec.ts` và responsive đợt 5 đạt.

## File thay đổi

- `development/backend`: `V14__contract_no_per_supplier.sql`, `pom.xml`, `entity|repository|dto|service|controller/contract/**`, `templates/pdf/contract.html`, `templates/mail/contract-*.html`, `fonts/NotoSans-*.ttf`, `FileStorage`, outbox, test `www/n14/contract/**`
- `development/frontend`: `src/features/contract/**`, `src/app/routes/{supplier,company}/contract-page.tsx`, trang tổng quan, `router.tsx`, `schema.d.ts`, `e2e/contract.spec.ts`, `e2e/responsive.spec.ts`, `e2e/price-list.spec.ts`, `e2e/db.ts`
- `design/api.md`, `design/ui/dot-5-bang-gia-hop-dong.md`, `design/ui/sitemap-va-phan-quyen.md`, `analysis/use-cases.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`, `docs/progress.md`

## Quyết định mới

- Không có ADR mới. Bỏ ràng buộc `UNIQUE (contract_no)` (V14): số hợp đồng duy nhất trong từng nhà cung cấp nhờ khóa chính `contract_number_counter` (BR-18.9).
- Phần B mẫu hợp đồng đã duyệt 25/11/2026.

## Vấn đề còn mở

- Nhóm chốt: doanh nghiệp có được xem nội dung hợp đồng đã thu hồi về nháp không (hiện xem được).
- Hai nút thủ công "Áp dụng bảng giá", "Chuyển hiệu lực" thay tác vụ 00:00 (BR-17.4, BR-19.3), lệch đặc tả, đã ghi backlog.
- Backlog đợt 5 có thêm khoảng 20 mục nhỏ (thiếu test phân quyền, câu lỗi frontend và backend khác nhau, ký tự điều khiển trong PDF, Toaster bị thanh tab che trên điện thoại, cặp `KitchenInfo`, `FoodSafetyCert` trùng tên trong OpenAPI).
- Chưa chạy lại Playwright toàn bộ sau V14.
- Hướng dẫn tự code UC-16 đến UC-19 chưa viết lại theo mã.
- Hai stash `graphify-out` (nhánh `review-uc-user-account` và nhánh này) có thể bỏ.

## Bước tiếp theo (cho người kế tiếp)

1. Mai Văn Khai review, mở pull request cho `khai/bang-gia-hop-dong` và merge.
2. Mở phiên mới, `/start`, chạy lại `npm run e2e` một lần trên máy rảnh.
3. `/orchestrate đợt 6` theo `design/ui/sitemap-va-phan-quyen.md` mục 5.2.
