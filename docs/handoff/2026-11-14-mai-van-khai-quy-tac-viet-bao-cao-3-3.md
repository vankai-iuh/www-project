# Handoff 2026-11-14, Mai Văn Khai: quy tắc viết WR-01 đến WR-53, đưa đặc tả UC vào báo cáo mục 3.3.2 và 3.3.3

Tiếp theo handoff `2026-11-14-mai-van-khai-duyet-dac-ta-gop-uc.md`. Nhánh `khai/uc-spec-merge`. Chi tiết từng bước: `docs/progress.md` (các mục ngày 14/11).

## Đã làm

- Quy tắc viết trong `analysis/uc/writing-rules.md` (áp dụng mọi tài liệu, tài liệu cũ sửa dần):
  - Mục 2: WR-01 đến WR-50 (định dạng, chất lượng nội dung, văn phong, cấu trúc, dữ liệu) do Mai Văn Khai đưa ra. Mục 3: KT-01 đến KT-07 (tự kiểm tra trước khi xuất). Khi mâu thuẫn với Khung đặc tả Use Case thì theo khung.
  - Mục 4 (báo cáo nộp): WR-51 không có mã nội bộ (BR, Q, G, S, ADR, NFR, FR, UC); WR-52 đi thẳng vào nội dung; WR-53 hạn chế viết tắt, chú thích ở lần dùng đầu, có Danh mục chữ viết tắt, đề mục và tên use case không viết tắt.
- Rà `analysis/uc/uc-specs.md` theo quy tắc (commit `8814660`): thay mũi tên, gạch ngang, ký tự `&` bằng chữ; bỏ in đậm mã BR. Không đổi nghiệp vụ.
- Đổi tên UC ở mọi tài liệu làm việc và sơ đồ Use Case: `&` thành "và" (9 UC giai đoạn 1 và UC-07, 20, 35, 40); UC-06 "Xác minh tài khoản nhà cung cấp", UC-11 "Quản lý hồ sơ công khai nhà cung cấp", UC-12 "Tìm kiếm và xem hồ sơ nhà cung cấp".
- Báo cáo `analysis/report/DacTaHeThong - Nhom 14.docx`, sinh bằng `analysis/report/tools/build_uc_section.py` từ `uc-specs.md`:
  - Trang "DANH MỤC CHỮ VIẾT TẮT" trước chương 1 (chỉ từ có trong file); đề mục chương 1 thêm ngắt trang trước.
  - 3.3.2 Danh sách Use Case theo Actor: lời dẫn (chú thích NCC) và danh sách "Tác nhân:" kèm use case gạch đầu dòng.
  - 3.3.3 Đặc tả chi tiết Use Case theo Actor (đề mục mới): tác nhân a) đến g), 26 use case với Quy trình, Quy tắc nghiệp vụ, bảng đặc tả, Các trạng thái. Không mã nội bộ, không "mã NV", "ATTP".
  - Use case nhiều tác nhân xếp dưới tác nhân chính: UC-12 dưới Khách, UC-21 dưới Admin doanh nghiệp, UC-22 dưới Nhà cung cấp, UC-03 và UC-41 dưới Người dùng.
  - Script tra style và danh sách đánh số theo tên (file đã bị WPS Office lưu lại, đổi mã style), chạy lại nhiều lần cho cùng kết quả; đạt `validate.py`, PDF 89 trang.

## File thay đổi

- `analysis/uc/writing-rules.md`: mục 1 đến mục 4, WR-01 đến WR-53, KT-01 đến KT-07.
- `analysis/uc/uc-specs.md`, `analysis/uc/_template.md`: rà theo quy tắc, tên UC mới.
- `CLAUDE.md`: dòng Quy tắc viết chung, mục Tiêu đề và Quy tắc nghiệp vụ của khung đặc tả, tên UC.
- `analysis/use-cases.md`, `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/UC-00-tong-quat.svg`, `.png`, `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/actors.md`, `analysis/conclusion.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`: tên UC.
- `analysis/report/tools/build_uc_section.py` (mới), `analysis/report/DacTaHeThong - Nhom 14.docx`, `analysis/report-outline.md`.
- `docs/STATUS.md`, `docs/progress.md`, `docs/handoff/2026-11-14-mai-van-khai-duyet-dac-ta-gop-uc.md` (chuyển từ `.claude/skills/handoff/`, chưa commit).

## Quyết định mới

- Quy tắc viết WR-01 đến WR-53 và KT-01 đến KT-07 ghi trong `writing-rules.md` (không lập ADR riêng).
- Đặc tả UC giữ một file gộp `uc-specs.md`; báo cáo 3.3.2, 3.3.3 sinh bằng script, không sửa tay trong vùng đó trên file Word.

## Vấn đề còn mở

- Sơ đồ Use Case `UC-00-tong-quat.png` còn mã UC trong ovan, trái WR-51 nếu chèn vào báo cáo mục 3.3.1; cần một bản không mã cho báo cáo.
- Khi viết chương 1 có dùng NCC, chuyển câu chú thích NCC lên lần dùng đầu ở chương 1 (script không tự làm).
- `CLAUDE.md` mục Thuật ngữ cốt lõi và tổng quan còn mũi tên, `&` (sửa dần theo WR-01, WR-04).
- `KichBanNghiepVu - Nhom 14.docx` còn tên UC cũ, cần xuất lại.
- S-09 (bảng thông báo), S-10 (FR, Dữ liệu) chưa làm. Bản rà soát điểm mù còn 57/134 mục chờ quyết. ADR-004 vẫn Đề xuất.

## Bước tiếp theo (cho người kế tiếp)

1. Commit phần báo cáo trên nhánh `khai/uc-spec-merge`, tạo pull request vào `main`.
2. Nhóm review trang Danh mục chữ viết tắt, mục 3.3.2, 3.3.3; sửa đặc tả trong `uc-specs.md` rồi chạy `python3 analysis/report/tools/build_uc_section.py "analysis/report/DacTaHeThong - Nhom 14.docx"`.
3. Sinh bản sơ đồ Use Case không mã cho báo cáo mục 3.3.1.
4. Bổ sung FR, Dữ liệu, Thông báo (S-09, S-10) vào phần Bổ sung từng UC; quyết 57 mục rà soát điểm mù.
