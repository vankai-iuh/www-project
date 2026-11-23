# Quy ước tài liệu, sơ đồ và báo cáo

> Chuyển từ `CLAUDE.md` ngày 20/11/2026 để giảm phần nạp vào mọi phiên và mọi agent (ADR-008, chế độ theo đợt). Nội dung giữ nguyên; bắt buộc đọc file này trước khi vẽ sơ đồ, viết đặc tả UC hoặc xuất báo cáo.

## 1. Sơ đồ

- **Diagram**: mỗi sơ đồ = ảnh + file `.md` cùng tên mô tả bằng chữ.
  - **Activity** (ADR-005, cập nhật 15/11/2026): **Claude vẽ** trong **Visual Paradigm** bằng `python3 design/activity/tools/gen_vp_activity.py [UC-xx]` (đọc bảng truy vết, sinh XML, nhập vào VP và xuất ảnh qua dòng lệnh của VP), theo ký hiệu UML của VP. **Bắt buộc đọc `design/activity/drawing-rules.md` và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png` trước khi vẽ.** Mỗi sơ đồ có file `design/activity/UC-xx-*.md` với bảng truy vết: mọi phần tử ghi nguồn trong đặc tả (bước, ngoại lệ); ảnh `.png` đặt cạnh, file `.vpp` trong `design/vp/`. Chỉ vẽ khi UC đã có đặc tả; vẽ hàng loạt sau khi sơ đồ thí điểm UC-13 được duyệt làm mẫu chuẩn. Chèn 26 ảnh vào báo cáo mục 3.4 (chia theo tác nhân): `python3 analysis/report/tools/insert_activity_diagrams.py "analysis/report/DacTaHeThong - Nhom 14.docx"`.
  - **Use Case tổng quát** (ADR-005, cập nhật 15/11/2026): **thành viên vẽ bằng Visual Paradigm**. Ảnh dùng cho báo cáo: `analysis/use-case-diagrams/UC-00-tong-quat-vp.png` (chèn vào mục 3.3.1 bằng `python3 analysis/report/tools/insert_uc_diagram.py "analysis/report/DacTaHeThong - Nhom 14.docx"`), file `.vpp` trong `design/vp/`. Chênh lệch giữa sơ đồ và đặc tả ghi ở `analysis/use-case-diagram.md` mục 6. Quy ước mô hình giữ nguyên: mọi UC của người dùng đã đăng nhập «include» **UC-03 Đăng nhập** (trừ UC-01, 02, 12, 34). Bản sinh bằng `gen_uc_overview.py` (`UC-00-tong-quat.*`) chỉ còn để tham khảo, ngừng cập nhật.
  - **Sơ đồ Use Case**: trước khi viết hay sửa, **bắt buộc đọc** `analysis/references/Common-mistakes-draw-UseCase-diagrams.md` và rà ảnh theo đó (tên UC là cụm động từ; actor là vai trò, nằm ngoài boundary; không lấy nút bấm/CRUD nhỏ làm UC; chiều mũi tên «include» base → included, «extend» extending → base; không association giữa hai UC; có boundary đặt tên; không dồn mọi thứ vào một bản vẽ).
  - **Sequence, Class, ERD, kiến trúc** (ADR-002): vẽ bằng **Visual Paradigm**. File `.vpp` trong `design/vp/` tách theo module (không merge được, báo nhóm trước khi sửa `common.vpp`). **Claude soạn mô tả** (dùng tên phần tử VP, đủ chi tiết để vẽ không cần đoán), **thành viên vẽ** trong VP theo mô tả đó.

## 2. Định dạng trình bày khi xuất báo cáo

- **Định dạng trình bày** khi xuất `.docx`/`.pdf` (Markdown không định dạng được phông chữ). **File chuẩn: `analysis/report/DacTaHeThong - Nhom 14.docx`** (báo cáo chính). Mọi report khác dùng đúng định dạng của file này; khi có chỗ chưa rõ thì mở file chuẩn ra đối chiếu. Các thông số của file chuẩn:
  - Trang: A4. Lề trên 2.5 cm, dưới 2.5 cm, trái 3 cm, phải 2 cm. Header/footer cách mép 1.5 cm.
  - Phông chữ: chỉ dùng **Times New Roman** cho toàn bộ văn bản.
  - Đoạn văn (style Normal): cỡ **13**, căn đều hai bên; First line **1.2 cm**; Spacing before **6 pt**; after **0 pt**; Line spacing **Multiple 1.3**.
  - Đề mục: Heading 1 cỡ **14** in đậm, before 24 pt, dạng "CHƯƠNG 1: TÊN CHƯƠNG" (chữ in hoa). Heading 2 và Heading 3 cỡ 13 in đậm, before 10 pt, dạng "1.1. Tên mục" và "1.1.1. Tên mục". Đề mục thụt dòng đầu 1.2 cm như đoạn văn.
  - Danh sách (style List Paragraph): đánh số "1." hoặc gạch đầu dòng, treo 0.635 cm, không thụt dòng đầu; các mục liên tiếp không có khoảng cách (contextual spacing).
  - Bảng (Table Grid): viền đơn màu đen. Chữ trong ô cỡ 13, không thụt dòng đầu, before 6 pt, Multiple 1.3 (style No Spacing). Dòng tiêu đề nhóm tô xám `B7B7B7`. Nới cột khi chữ cỡ 13 bị ngắt giữa từ.
  - Không có header. Footer chỉ có số trang, căn giữa, cỡ 13.
  - Trang bìa: mẫu bìa trường (Bộ Công Thương, trường, khoa, logo, tên báo cáo, môn, đề tài, giảng viên, lớp, bảng thành viên STT / Họ và tên / MSSV, địa điểm và ngày). Chữ trên bìa cỡ 13 in đậm.

## 3. Khung đặc tả Use Case

Theo mẫu `analysis/references/Mẫu Phân Tích Đặc Tả UseCase.docx` (ví dụ trong mẫu: "Quản lý doanh thu và báo cáo đặt phòng"). Mọi đặc tả UC, cả file `analysis/uc/uc-specs.md` lẫn báo cáo mục 3.3.2, viết **đúng thứ tự và tên mục** sau. Bản chép sẵn: `analysis/uc/_template.md`. Sửa khung thì sửa cả hai nơi.

1. **Tiêu đề**: `UC-xx <Tên use case>`, tên là cụm động từ. Trong báo cáo: mục đánh số dưới tác nhân ở 3.3.2, chỉ ghi tên, không mã (WR-51).
2. **Quy trình \<tên nghiệp vụ\>**: các bước `B1: …`, `B2: …` ở mức nghiệp vụ, gồm cả việc người dùng làm lẫn việc hệ thống làm.
3. **Quy tắc nghiệp vụ**: gạch đầu dòng, mỗi ý một quy tắc, dạng `BR-xx.n: <quy tắc>. Giúp <lý do>` (lý do nếu cần; ghi nguồn `Q-xx` nếu có). Báo cáo nộp bỏ mã `BR-xx.n`, `Q-xx`, `UC-xx` (WR-51).
4. **Đặc tả use case:** một bảng 2 cột:

| Use case: UC-xx \<Tên use case\> | |
|---|---|
| Mô tả: | Chức năng "\<Tên\>" cho phép \<actor\> \<làm gì\>… |
| Actor: | \<vai trò trong `analysis/actors.md`\> |
| Tiền điều kiện: | \<mỗi điều kiện một dòng\> |
| Hậu điều kiện: | \<kết quả khi thành công\> |
| **Luồng sự kiện chính (Basic flows)** | |
| **\<Actor\>** | **Hệ thống** |
| 1. \<Actor\> chọn "…" | 2. Hệ thống … |
| 3. \<Actor\> … | 4. Hệ thống … |
| | 5. Hệ thống … |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **\<Actor\>** | **Hệ thống** |
| 3a.1 \<Actor\> … | 3a.2 Hệ thống …, quay lại bước 4. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu \<điều kiện\>. Hệ thống thông báo: "…" và kết thúc use case. |

5. **Các trạng thái:** bảng `Trạng thái | Ý nghĩa`. Mã tiếng Anh viết hoa, dùng đúng mã trong `analysis/scenario.md`. Bỏ mục này nếu UC không đổi trạng thái đối tượng nào.

Quy tắc viết (đánh số luồng, thay thế/ngoại lệ, câu thông báo, câu tiền điều kiện, phần Bổ sung và các quy tắc bổ sung `WR-xx`): **bắt buộc đọc** `analysis/uc/writing-rules.md` trước khi viết hay sửa đặc tả.
