# Quy tắc viết tài liệu và đặc tả Use Case

> Mục 1 áp dụng riêng cho đặc tả UC: `analysis/uc/uc-specs.md` (đặc tả gộp 26 UC giai đoạn 1) và phần đặc tả UC trong báo cáo mục 3.3.2 (Đặc tả chi tiết Use Case theo Actor).
> Mục 4 áp dụng riêng cho báo cáo nộp trong `analysis/report/`.
> Mục 2 và mục 3 áp dụng cho **mọi tài liệu** của dự án: Markdown trong `analysis/`, `design/`, `docs/` và bản `.docx`/`.pdf` nộp trong `analysis/report/`, gồm tiêu đề, nội dung chính, bảng biểu, chú thích, ghi chú và phụ lục. Tài liệu viết trước ngày 14/11/2026 được sửa dần khi có người chỉnh tới.
> Thứ tự và tên mục của một đặc tả UC: mục **Khung đặc tả Use Case** trong `CLAUDE.md`; bản chép sẵn: `analysis/uc/_template.md`. Định dạng trang, phông chữ, bảng của bản `.docx`: mục **Văn phong và định dạng tài liệu** trong `CLAUDE.md`.
> Lập ngày 14/11/2026, Mai Văn Khai và Claude. Mục 2, mục 3 và mục 4 do Mai Văn Khai đưa ra ngày 14/11/2026.

## 1. Quy tắc riêng cho đặc tả UC

Chuyển nguyên văn từ mục "Quy tắc viết" của `CLAUDE.md` (14/11/2026), sửa ký hiệu theo mục 2.

- Đánh số liên tục 1, 2, 3… qua cả hai cột. Hành động của actor ở cột trái, phản hồi của hệ thống ở cột phải, cùng một hàng. Hệ thống làm nhiều bước liền nhau thì để trống ô actor.
- Thay thế (đi đường khác nhưng vẫn đạt hậu điều kiện): đánh số `<bước>a.<n>` (vd `3a.1`). Ngoại lệ (lỗi, không đạt hậu điều kiện): đánh số `<bước>.<n>` (vd `4.1`), mở đầu bằng "Nếu …". Cả hai kết thúc bằng "quay lại bước X" hoặc "kết thúc use case".
- Thông báo của hệ thống đặt trong ngoặc kép, đúng câu chữ sẽ hiện trên màn hình.
- Tiền điều kiện: UC cần đăng nhập ghi "Người dùng đã đăng nhập với vai trò …" (do «include» UC-03). UC giao dịch thêm điều kiện hợp đồng: UC thiết lập khung và thực đơn tuần ghi "Hợp đồng giữa doanh nghiệp và NCC đã được xác nhận (Chờ hiệu lực, Hiệu lực hoặc Sắp chấm dứt)"; UC đặt món, chốt đơn, giao nhận ghi "Ngày phục vụ nằm trong thời hạn hợp đồng giữa doanh nghiệp và NCC" (Q-09, Q-67).
- Phần Bổ sung của mỗi UC chỉ có trong file làm việc, không chép vào bảng đặc tả của báo cáo: dòng thông tin đầu UC (module, liên quan), Yêu cầu chức năng `FR-xx.n` (cho báo cáo mục 3.2.1), Dữ liệu (đầu vào ERD), Câu hỏi còn mở `Q-xx`.

## 2. Quy tắc chung cho mọi tài liệu

Mỗi quy tắc có mã `WR-xx`. Cột Ghi chú nêu cách áp dụng trong dự án khi cần.

Thứ tự ưu tiên: khi một quy tắc ở mục này mâu thuẫn với **Khung đặc tả Use Case** trong `CLAUDE.md` thì theo khung. Cụ thể, đặc tả UC vẫn dùng bảng đặc tả hai cột, quy tắc nghiệp vụ dạng gạch đầu dòng, và phần Quy trình (B1, B2…) được phép nêu lại ý của luồng sự kiện chính.

### 2.1. Định dạng và trình bày

| Mã | Quy tắc | Ghi chú |
|---|---|---|
| WR-01 | Không sử dụng các ký hiệu mũi tên dưới mọi hình thức, bao gồm nhưng không giới hạn ở: `→`, `←`, `↑`, `↓`, `⇒`, `↔` và các ký hiệu tương tự. | Khoảng mã viết "Q-01 đến Q-56". Chuỗi bước viết bằng dấu phẩy, vd "đăng ký, kết nối, bảng giá, hợp đồng". Đường dẫn trên giao diện viết mục "Bảng giá" trong "Nhà cung cấp". |
| WR-02 | Không sử dụng dấu gạch ngang (`-`), gạch ngang dài (`—`), gạch ngang trung bình (`–`) để thay thế dấu câu, nối ý, phân tách nội dung hoặc trang trí tài liệu. | Giữ gạch nối trong mã truy vết (UC-01, FR-01.1, BR-01.2, Q-01, G-01) và ký hiệu danh sách của Markdown. Khoảng viết "từ … đến …", vd "từ bước 7 đến bước 9", "từ 26/10 đến 01/11/2026". "DN–NCC" viết "giữa doanh nghiệp và NCC". |
| WR-03 | Không sử dụng đường kẻ ngang hoặc các ký tự đặc biệt lặp lại để phân chia các phần trong tài liệu. | Markdown không dùng dòng `---` hay `***`; phân chia bằng tiêu đề. |
| WR-04 | Không tự ý sử dụng biểu tượng cảm xúc (emoji), icon, ký hiệu trang trí hoặc các ký tự Unicode không cần thiết. | Ký tự `&` viết "và", kể cả trong tên UC (14/11/2026). |
| WR-05 | Chỉ sử dụng dấu đầu dòng hoặc đánh số thứ tự khi thực sự cần thiết để liệt kê các nội dung độc lập. | |
| WR-06 | Ưu tiên sử dụng dấu chấm, dấu phẩy, dấu hai chấm và dấu chấm phẩy để diễn đạt và liên kết các ý. | |
| WR-07 | Không tự ý xuống dòng quá nhiều, tạo khoảng trắng không cần thiết hoặc chia nhỏ đoạn văn một cách thiếu hợp lý. | |
| WR-08 | Duy trì thống nhất cách trình bày trong toàn bộ tài liệu, bao gồm kiểu tiêu đề, đánh số, dấu đầu dòng và định dạng văn bản. | |
| WR-09 | Không sử dụng chữ in hoa toàn bộ để nhấn mạnh nội dung, ngoại trừ các từ viết tắt hoặc tên gọi chính thức. | Mã trạng thái tiếng Anh (vd `PENDING`, `ACTIVE`) và tiêu đề chương của báo cáo ("CHƯƠNG 1: …") là tên gọi chính thức. |
| WR-10 | Không lạm dụng chữ in đậm, in nghiêng hoặc gạch chân. Chỉ sử dụng để nhấn mạnh tiêu đề, thuật ngữ hoặc thông tin thực sự quan trọng. | Trong đặc tả UC chỉ in đậm nhãn mục (Quy trình…, Quy tắc nghiệp vụ, Đặc tả use case, Các trạng thái), nhãn hàng của bảng đặc tả (Mô tả, Actor, Tiền điều kiện, Hậu điều kiện), tên cột actor và hệ thống, dòng tiêu đề nhóm luồng. Không in đậm mã `BR-xx.n`. |

### 2.2. Chất lượng nội dung

| Mã | Quy tắc | Ghi chú |
|---|---|---|
| WR-11 | Không tự tạo, suy diễn hoặc bịa đặt số liệu, thông tin, sự kiện, ngày tháng, tên riêng, nguồn tham khảo hoặc giả định kinh doanh. | Nguồn nghiệp vụ là `analysis/scenario.md` và các câu hỏi đã chốt `Q-xx`. |
| WR-12 | Không trình bày các thông tin chưa được xác minh như những sự thật đã được xác nhận. | |
| WR-13 | Không lặp lại cùng một nội dung, luận điểm hoặc thông tin ở nhiều phần khác nhau nếu không thực sự cần thiết. | Dẫn chiếu bằng mã (vd "theo BR-28.2") thay vì chép lại. |
| WR-14 | Không tự ý bổ sung nội dung nằm ngoài phạm vi hoặc mục tiêu của tài liệu. | Phạm vi giai đoạn 1 theo ADR-006. |
| WR-15 | Không tự tạo thêm các phần, đề xuất, nhận định hoặc hành động tiếp theo khi người dùng không yêu cầu và nội dung đó không mang lại giá trị thiết thực. | |
| WR-16 | Phân biệt rõ ràng giữa thông tin thực tế, giả định, ước tính, nhận định và đề xuất. | Giả định ghi mã `G-xx` kèm trạng thái (Chờ duyệt, Đã duyệt). |
| WR-17 | Bảo toàn ý nghĩa, ngữ cảnh và mục đích ban đầu của thông tin được cung cấp. | |
| WR-18 | Không lược bỏ các thông tin quan trọng chỉ nhằm mục đích rút ngắn tài liệu. | |
| WR-19 | Khi thiếu dữ liệu hoặc thông tin chưa rõ ràng, cần nêu rõ nội dung chưa được xác nhận thay vì tự suy đoán. | Ghi thành câu hỏi `Q-xx` trong `analysis/scenario.md` mục 5. |
| WR-20 | Mọi nhận định và kết luận phải có cơ sở từ dữ liệu, thông tin hoặc lập luận phù hợp. | |

### 2.3. Văn phong và ngôn ngữ

| Mã | Quy tắc | Ghi chú |
|---|---|---|
| WR-21 | Sử dụng văn phong chuyên nghiệp, tự nhiên, rõ ràng và phù hợp với môi trường làm việc. | |
| WR-22 | Tránh sử dụng các câu văn sáo rỗng, phóng đại hoặc mang tính quảng cáo quá mức. | |
| WR-23 | Không sử dụng từ ngữ phức tạp khi có thể diễn đạt bằng cách đơn giản và dễ hiểu hơn. | |
| WR-24 | Ưu tiên câu văn ngắn gọn, súc tích, đầy đủ ý và dễ theo dõi. | |
| WR-25 | Tránh lặp lại cùng một cách diễn đạt hoặc cấu trúc câu trong nhiều đoạn liên tiếp. | Không áp dụng cho câu theo khung bắt buộc của đặc tả UC (vd "Hệ thống …", "quay lại bước X"). |
| WR-26 | Không lạm dụng các từ chuyển tiếp như: Hơn nữa, Ngoài ra, Bên cạnh đó, Đồng thời, Nhìn chung và các cụm từ tương tự. | |
| WR-27 | Hạn chế sử dụng ngôn ngữ giao tiếp, khẩu ngữ hoặc những cách diễn đạt thiếu tính chuyên nghiệp. | |
| WR-28 | Tránh sử dụng các cụm từ chung chung như "nhiều yếu tố", "một số khía cạnh", "cải thiện đáng kể" nếu không có thông tin cụ thể đi kèm. | |
| WR-29 | Duy trì văn phong và cách sử dụng thuật ngữ nhất quán trong toàn bộ tài liệu. | Thuật ngữ theo mục Thuật ngữ cốt lõi của `CLAUDE.md` và `analysis/glossary.md`. |
| WR-30 | Trình bày khách quan, trực tiếp và tập trung vào nội dung. Không tự đề cập đến bản thân AI hoặc quá trình tạo nội dung. | Tài liệu nộp không ghi người hay công cụ đã soạn từng đoạn; việc đó chỉ ghi trong `docs/progress.md` và `docs/handoff/`. |

### 2.4. Cấu trúc tài liệu

| Mã | Quy tắc | Ghi chú |
|---|---|---|
| WR-31 | Xây dựng cấu trúc tài liệu logic, có thứ tự và phân cấp tiêu đề rõ ràng. | |
| WR-32 | Không tạo quá nhiều cấp tiêu đề hoặc chia nhỏ mọi nội dung thành các mục riêng biệt không cần thiết. | Báo cáo dùng tối đa ba cấp (Heading 1 đến Heading 3). |
| WR-33 | Mỗi phần phải có mục đích rõ ràng và đóng góp vào mục tiêu chung của tài liệu. | |
| WR-34 | Không tạo tiêu đề cho những nội dung quá ngắn hoặc chỉ có một câu nếu không cần thiết. | |
| WR-35 | Tránh các đoạn văn quá ngắn, rời rạc hoặc thiếu sự liên kết với nội dung xung quanh. | |
| WR-36 | Chỉ sử dụng bảng biểu khi thực sự cần thiết để tổng hợp, đối chiếu hoặc so sánh thông tin. | |
| WR-37 | Không chuyển toàn bộ nội dung thành bảng biểu hoặc danh sách gạch đầu dòng. | |
| WR-38 | Đảm bảo bảng biểu có tiêu đề cột rõ ràng, dữ liệu nhất quán và dễ theo dõi. | |
| WR-39 | Không lặp lại toàn bộ thông tin trong bảng biểu ở phần diễn giải bên dưới. | |
| WR-40 | Đảm bảo tài liệu có mạch nội dung hợp lý, từ bối cảnh, phân tích đến kết quả và đề xuất khi phù hợp. | |

### 2.5. Dữ liệu và bảng biểu

| Mã | Quy tắc | Ghi chú |
|---|---|---|
| WR-41 | Thống nhất định dạng ngày tháng, thời gian, tiền tệ, tỷ lệ phần trăm và số liệu trong toàn bộ tài liệu. | Định dạng đang dùng: ngày `dd/mm/yyyy` (vd 01/11/2026), giờ 24 giờ `hh:mm` (vd 09:00), tiền có dấu chấm phân cách hàng nghìn và chữ "đ" liền sau (vd 35.000đ). |
| WR-42 | Không tự ý thay đổi đơn vị đo lường, giá trị hoặc độ chính xác của số liệu. | |
| WR-43 | Không tự ý làm tròn số liệu nếu không có yêu cầu hoặc lý do phù hợp. | |
| WR-44 | Nêu rõ nguồn dữ liệu đối với các thông tin quan trọng khi có nguồn tham chiếu. | Dẫn mã nguồn: `Q-xx`, `ADR-xxx`, mục của `analysis/scenario.md`. |
| WR-45 | Không trình bày số liệu ước tính như số liệu thực tế. | Dữ liệu mẫu trong ví dụ ghi rõ "vd". |
| WR-46 | Đảm bảo các phép tính, tỷ lệ phần trăm, tổng cộng và số liệu thành phần chính xác, nhất quán. | |
| WR-47 | Sử dụng thống nhất tên gọi, thuật ngữ và cách phân loại dữ liệu trong các bảng biểu. | |
| WR-48 | Không sử dụng quá nhiều chữ số thập phân nếu không mang lại giá trị phân tích. | |
| WR-49 | Giải thích các từ viết tắt hoặc thuật ngữ chuyên ngành khi cần thiết. | Viết tắt đã thống nhất: DN (doanh nghiệp), NCC (nhà cung cấp suất ăn công nghiệp), UC (use case). |
| WR-50 | Đánh dấu rõ các thông tin còn thiếu, chưa có dữ liệu hoặc chưa được xác nhận. | |

## 3. Kiểm tra trước khi xuất

Trước khi xuất bất kỳ báo cáo hoặc tài liệu nào, người viết (thành viên nhóm hoặc Claude) tự kiểm tra toàn bộ nội dung theo các tiêu chí sau. Nếu phát hiện nội dung vi phạm mục 2, người viết tự điều chỉnh trước khi xuất kết quả cuối cùng.

| Mã | Tiêu chí | Nội dung kiểm tra |
|---|---|---|
| KT-01 | Định dạng | Không xuất hiện các ký hiệu mũi tên, dấu gạch ngang mang tính trang trí, đường kẻ phân cách hoặc ký tự đặc biệt không cần thiết. |
| KT-02 | Nội dung | Thông tin, số liệu, giả định và nhận định không bị bịa đặt hoặc suy diễn thiếu cơ sở. |
| KT-03 | Cấu trúc | Tiêu đề, đoạn văn, danh sách và bảng biểu được trình bày nhất quán. |
| KT-04 | Văn phong | Loại bỏ nội dung lặp ý, câu văn sáo rỗng, cách diễn đạt thiếu tự nhiên và những phần giải thích dư thừa. |
| KT-05 | Tính tuân thủ | Tài liệu đáp ứng đầy đủ yêu cầu về ngôn ngữ, định dạng, phạm vi và mức độ chi tiết của người dùng. |
| KT-06 | Tính đầy đủ | Không bỏ sót hoặc vô tình thay đổi các thông tin quan trọng. |
| KT-07 | Tổng thể | Tài liệu có tính chuyên nghiệp, dễ đọc, dễ hiểu và có thể sử dụng ngay. |

Các quy tắc ở mục 2 và mục 3 áp dụng cho toàn bộ tài liệu, bao gồm tiêu đề, nội dung chính, bảng biểu, chú thích, ghi chú và phụ lục.

## 4. Quy tắc riêng cho báo cáo nộp

Áp dụng cho báo cáo chính thức trong `analysis/report/`, trước hết là `DacTaHeThong - Nhom 14.docx`. Mục do Mai Văn Khai đưa ra ngày 14/11/2026.

| Mã | Quy tắc | Ghi chú |
|---|---|---|
| WR-51 | Không đưa các mã dẫn chiếu nội bộ như `BR-xx.n`, `Q-xx` hay `UC-xx` vào báo cáo. Các mã này chỉ dùng trong tài liệu làm việc, không chính thức (Markdown trong `analysis/`, `design/`, `docs/`). | Cùng loại: `G-xx`, `S-xx`, `ADR-xxx`, `NFR-xx`, `FR-xx.n`, `WR-xx`, đường dẫn file, ghi chú lịch sử ("cập nhật ngày …"), quy tắc "Không còn áp dụng". Use case gọi bằng tên, không kèm mã `UC-xx` (bổ sung 14/11/2026); dẫn chiếu tới use case khác trong câu viết thành use case “<tên>”, dẫn chiếu trong ngoặc thì bỏ. Quy tắc nghiệp vụ trình bày thành gạch đầu dòng không mã; câu dẫn chiếu bằng mã (vd "theo BR-29.9") viết lại bằng nội dung. Script `analysis/report/tools/build_uc_section.py` tự bỏ mã khi xuất mục 3.1, 3.2.1 và 3.3.2. |
| WR-52 | Khi mô tả, đi thẳng vào nội dung và dùng ngôn ngữ đặc tả chuyên nghiệp. | Không viết câu giới thiệu về chính tài liệu, vd "Mục này đặc tả …", "Phần dưới đây trình bày …". Viết "Hệ thống gồm 26 use case, phân nhóm theo tác nhân chính: …". |
| WR-53 | Hạn chế viết tắt trong báo cáo nộp; chỉ viết tắt từ dùng nhiều lần. Từ viết tắt được chú thích ở lần dùng đầu tiên trong nội dung, dạng "nhà cung cấp suất ăn công nghiệp (NCC)", và có trong bảng Danh mục chữ viết tắt ở đầu báo cáo. Đề mục, nhãn tác nhân, nhãn mục và tên use case không viết tắt. | NCC và SaaS được chú thích ở Chương 1 (`analysis/overview.md`), là lần dùng đầu trong thân báo cáo. Từ ít dùng viết đủ: "mã nhân viên" (không viết "mã NV"), "an toàn thực phẩm" (không viết "ATTP"), "khu công nghiệp" (không viết "KCN"), "ví dụ" (không viết "vd", script tự đổi khi xuất, 17/11/2026). Giữ mã dữ liệu (vd MM, COM, HĐ-2026-0015) và tên đề tài trên bìa. Tên use case viết đủ ở mọi tài liệu, kể cả sơ đồ, vd "Quản lý hồ sơ công khai nhà cung cấp" (14/11/2026). Script `analysis/report/tools/build_uc_section.py` tự viết đủ nhãn, từ ít dùng và lập bảng chữ viết tắt. |
