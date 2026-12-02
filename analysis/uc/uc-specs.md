# Đặc tả Use Case giai đoạn 1

> File chính chứa đặc tả gộp của 26 UC giai đoạn 1 (không tách mỗi UC một file, quyết định 14/11/2026). Đây là nguồn của báo cáo mục 3.3.2 (`analysis/report/DacTaHeThong - Nhom 14.docx`). Thêm UC mới thì chép khung `_template.md` vào đúng mục.
> Khung: `docs/quy-uoc-tai-lieu.md` mục 3 (Khung đặc tả Use Case); quy tắc viết: `analysis/uc/writing-rules.md`. Nguồn nghiệp vụ: `analysis/scenario.md` (đã chốt Q-01 đến Q-56, Q-58 đến Q-82). Mức ưu tiên: ADR-003.
> Dòng trích dẫn đầu mỗi UC (module, liên quan) chỉ dùng để tra cứu, không chép vào báo cáo.
> Lập ngày 11/11/2026, Mai Văn Khai và Claude.
> Cập nhật 13/11/2026 theo ADR-006: giai đoạn 1 gồm 23 UC Must cộng UC-21 và UC-41 (đã đặc tả ở đợt B3, cùng UC-42). NCC dùng một tài khoản Admin NCC; các phần phụ đã chuyển giai đoạn 2 được ghi "giai đoạn 2" tại chỗ.
> Cập nhật 13/11/2026 (Q-42, Q-74): UC-25 bỏ danh mục nguyên liệu và định lượng (chuyển giai đoạn 2). Số lượng chọn dùng chung cho mọi nhóm món: sửa UC-28, UC-16, UC-17, UC-29, UC-32, UC-34.
> Cập nhật 13/11/2026 (B3, Q-60 đến Q-73): đưa các quyết định của bản rà soát điểm mù vào đặc tả (UC-01, 02, 03, 04, 06, 11, 13, 14, 16, 17, 18, 19, 22, 26, 27, 29, 32, 34) và viết mới UC-41, UC-42 (mục 3.1), UC-21 (mục 3.8). File gồm đủ 26 UC giai đoạn 1.
> Duyệt 14/11/2026 (Mai Văn Khai): duyệt mọi giả định còn chờ (mục 2) và áp dụng các mục S-02 đến S-19 của `analysis/review/2026-11-12-uc-spec-review.md`: giá mẫu chuyển sang UC-16 (S-02); bỏ Bộ hẹn giờ khỏi dòng Actor của UC-17, UC-19, UC-29 (S-04); tên UC theo sơ đồ tổng quát (S-05); đánh số luồng theo chỗ rẽ nhánh (S-06); "Gửi xác minh lại" chuyển sang UC-11 (S-07); tách luồng UC-22 (S-08); bỏ trùng tiền điều kiện và ngoại lệ (S-12); mọi luồng có câu kết (S-13); thông báo dùng chỗ giữ chỗ `<…>` (S-16); bước ngắn gọn (S-17). S-09 (bảng thông báo) và S-10 (FR, Dữ liệu) bổ sung sau vào phần Bổ sung của từng UC trong file này.
> 14/11/2026: đổi tên từ `_draft-uc-must.md` thành `uc-specs.md`. Rà theo `writing-rules.md` (WR-01 đến WR-50) cùng ngày: thay mũi tên, gạch ngang và ký tự `&` bằng chữ, bỏ in đậm mã quy tắc. Trạng thái: Đã duyệt, chờ chép vào báo cáo.
> Cập nhật 15/11/2026 (Q-76 đến Q-82, NFR-06, NFR-07, NFR-14): đưa các quyết định cuối của bản rà soát điểm mù vào đặc tả (UC-04, 11, 12, 13, 16, 17, 18, 19, 22, 25, 26, 27, 28, 29, 32, 34, 37, 38). Thêm luồng: kích hoạt lại tài khoản nhân viên, tìm theo tên NCC, xóa và ngừng dùng gói mẫu, thu hồi và hủy hợp đồng, xóa ca, xác nhận nhận hàng khi đơn còn `DELIVERING`, hủy lần thu.

## 1. Danh sách UC xương sống

Giai đoạn 1 gồm 26 UC (ADR-006, Q-61). 23 UC mức Must (ADR-003) tạo thành chuỗi nghiệp vụ liền mạch gồm đăng ký, kết nối, bảng giá, hợp đồng, thực đơn, đặt món, chốt đơn, giao nhận và bảng kê; thiếu một UC thì chuỗi bị đứt và không chạy được bản demo từ đầu tới cuối. 3 UC mức Should (UC-21, UC-41, UC-42) khép vòng đời hợp đồng, cho người dùng tự quản lý tài khoản và cho quản trị nền tảng khóa doanh nghiệp. Thứ tự dưới đây là thứ tự triển khai đề xuất, theo phụ thuộc dữ liệu.

| STT | Mã | Tên use case | Actor chính | Module | Vai trò trong chuỗi |
|---|---|---|---|---|---|
| | | **Bước 1. Tham gia nền tảng** | | | |
| 1 | UC-01 | Đăng ký tài khoản doanh nghiệp | Khách | account | Tạo bên mua: người mời NCC, xác nhận giá, nhận hàng và trả tiền |
| 2 | UC-02 | Đăng ký tài khoản nhà cung cấp | Khách | account | Tạo bên bán: người lập bảng giá, hợp đồng, thực đơn và giao hàng |
| 3 | UC-03 | Đăng nhập | Mọi người dùng đã có tài khoản | account | Cổng vào của mọi UC còn lại; xác định vai trò và tổ chức (tenant) |
| 4 | UC-06 | Xác minh tài khoản nhà cung cấp | Quản trị nền tảng | account | NCC chỉ hiện trên trang tìm kiếm khi đã được xác minh |
| 5 | UC-41 | Quản lý tài khoản cá nhân và thông báo | Mọi người dùng đã đăng nhập | account | Người dùng tự sửa thông tin, đổi hoặc đặt lại mật khẩu, theo dõi thông báo của mọi bước |
| 6 | UC-42 | Khóa / mở khóa doanh nghiệp | Quản trị nền tảng | account | Chặn tổ chức giả mạo hoặc đăng ký sai mã số thuế |
| | | **Bước 2. NCC chuẩn bị dữ liệu** | | | |
| 7 | UC-11 | Quản lý hồ sơ công khai nhà cung cấp | NCC | supplier | Thông tin để doanh nghiệp tìm thấy và so sánh NCC |
| 8 | UC-25 | Quản lý ngân hàng món và nhóm món | NCC | menu | Nguồn món để điền thực đơn tuần |
| 9 | UC-28 | Thiết lập gói suất mẫu và cơ cấu suất | NCC | menu | Cơ cấu suất của các gói, là đầu vào của bảng giá mẫu |
| | | **Bước 3. Kết nối hợp tác** | | | |
| 10 | UC-12 | Tìm kiếm và xem hồ sơ nhà cung cấp | Khách, Admin doanh nghiệp | supplier | Doanh nghiệp chọn được NCC phù hợp |
| 11 | UC-13 | Gửi lời mời hợp tác | Admin doanh nghiệp | supplier | Mở quan hệ giữa hai bên trên hệ thống |
| 12 | UC-14 | Phản hồi lời mời hợp tác | NCC | supplier | Tạo quan hệ hợp tác, điều kiện để gửi bảng giá và hợp đồng |
| | | **Bước 4. Bảng giá và hợp đồng** | | | |
| 13 | UC-16 | Lập và gửi bảng giá | NCC | contract | Bảng giá mẫu; giá và cơ cấu suất riêng cho từng doanh nghiệp |
| 14 | UC-17 | Xác nhận bảng giá | Admin doanh nghiệp | contract | Bảng giá chỉ có giá trị khi doanh nghiệp xác nhận |
| 15 | UC-18 | Tạo và gửi hợp đồng | NCC | contract | Phạm vi, địa chỉ giao, thời hạn và chu kỳ thanh toán |
| 16 | UC-19 | Xác nhận hợp đồng | Admin doanh nghiệp | contract | Hợp đồng đã xác nhận là điều kiện để thiết lập thực đơn và đặt món (Q-09, Q-67) |
| | | **Bước 5. Chuẩn bị vận hành** | | | |
| 17 | UC-04 | Quản lý nhân viên doanh nghiệp | Admin doanh nghiệp | account | Tạo người đặt món |
| 18 | UC-26 | Thiết lập ca ăn | NCC | menu | Giờ mở, đóng đặt món và giờ giao |
| 19 | UC-27 | Thiết lập thực đơn phục vụ | NCC | menu | Gắn gói vào ca theo ngày trong tuần |
| 20 | UC-29 | Lập và công bố thực đơn tuần | NCC | menu | Thực đơn nhân viên nhìn thấy để đặt món |
| | | **Bước 6. Đặt món, chốt đơn, giao nhận** | | | |
| 21 | UC-32 | Đặt món | Nhân viên doanh nghiệp | order | Phát sinh nhu cầu suất ăn |
| 22 | UC-34 | Chốt đơn | Bộ hẹn giờ | order | Gom lượt đặt thành đơn hàng, cố định đơn giá |
| 23 | UC-37 | Giao hàng | NCC | order | Ghi nhận giao hàng và giờ giao thực tế |
| 24 | UC-38 | Xác nhận nhận hàng | Admin doanh nghiệp | order | Chốt số suất tính tiền |
| | | **Bước 7. Thanh toán** | | | |
| 25 | UC-22 | Đối soát bảng kê và ghi nhận thanh toán | Bộ hẹn giờ, NCC, Admin doanh nghiệp | payment | Khép vòng: tính tiền, đối soát, ghi nhận đã thu |
| | | **Bước 8. Kết thúc hợp đồng** | | | |
| 26 | UC-21 | Kết thúc hợp đồng (hết hạn / chấm dứt) | Admin doanh nghiệp, NCC, Bộ hẹn giờ | contract | Khép vòng đời hợp đồng: hết hạn, chấm dứt, hủy trước hiệu lực, kết thúc quan hệ hợp tác |

16 UC giai đoạn 2 (UC-05, 07, 08, 09, 10, 15, 20, 23, 24, 30, 31, 33, 35, 36, 39, 40) chỉ liệt kê ở Hướng phát triển. Trong các đặc tả dưới đây, chỗ nào chạm tới chúng thì ghi "giai đoạn 2".

## 2. Giả định đã duyệt

Kịch bản chưa nêu các điểm sau. Bản nháp đề xuất giá trị và nhóm đã duyệt toàn bộ ngày 14/11/2026; quy tắc tương ứng ghi mã `G-xx` để truy vết. G-18 đến G-24 là các quy tắc bản nháp tự thêm mà mục S-03 của `analysis/review/2026-11-12-uc-spec-review.md` đề nghị đưa vào đây để duyệt.

| Mã | Giả định | UC | Trạng thái |
|---|---|---|---|
| G-01 | Trạng thái tài khoản người dùng dùng các mã `PENDING_ACTIVATION`, `ACTIVE`, `DISABLED` | UC-01, UC-02, UC-03, UC-04 | Đã chốt |
| G-02 | Link kích hoạt và link đặt mật khẩu có hiệu lực 24 giờ, gửi lại được | UC-01, UC-02, UC-04 | Đã chốt |
| G-03 | Sai mật khẩu 5 lần liên tiếp thì tạm khóa đăng nhập 15 phút | UC-03 | Đã chốt |
| G-04 | Một email chỉ có một tài khoản trên toàn nền tảng, không có bước chọn tổ chức (Q-45 bỏ hẳn) | UC-03 | Không còn áp dụng |
| G-05 | NCC bị từ chối xác minh vẫn ở `PENDING_VERIFICATION`; mỗi lần gửi hồ sơ có trạng thái `SUBMITTED` / `NEEDS_INFO` / `RESUBMITTED` | UC-02, UC-06, UC-11 | Đã chốt bằng Q-65 |
| G-06 | File đính kèm (giấy phép, ảnh, bản scan, chứng từ) tối đa 5 MB, loại PDF, JPG, PNG (NFR-12) | UC-02, UC-11, UC-19, UC-22 | Đã chốt |
| G-07 | Tên pháp lý và mã số thuế đã xác minh không sửa trong hồ sơ công khai; muốn đổi thì liên hệ quản trị nền tảng | UC-11 | Đã chốt |
| G-08 | Không gửi được lời mời khi quan hệ hợp tác đang `ACTIVE`; quan hệ đã `ENDED` thì gửi lời mời mới để hợp tác lại | UC-13 | Đã chốt bằng Q-66 |
| G-09 | Món dùng trạng thái `ACTIVE` (đang dùng) / `INACTIVE` (ngừng sử dụng). Vế "tên nguyên liệu là duy nhất trong một NCC" chuyển giai đoạn 2 cùng danh mục nguyên liệu (Q-42) | UC-25 | Đã chốt |
| G-10 | Phân quyền giữa soạn cơ cấu và nhập giá: NCC chỉ có một tài khoản Admin NCC (ADR-006); giá mẫu chuyển sang UC-16 (S-02) | UC-28 | Không còn áp dụng |
| G-11 | Mỗi cặp doanh nghiệp và NCC chỉ có 1 phiên bản bảng giá `PENDING` tại một thời điểm; ngày áp dụng đề xuất không ở quá khứ. Mở rộng bởi Q-77: tối đa 1 phiên bản đang chờ, tính cả phiên bản `CONFIRMED` chưa tới ngày hiệu lực | UC-16 | Đã chốt, sửa bởi Q-77 |
| G-12 | Chỉ tạo được hợp đồng khi đã có bảng giá `CONFIRMED` hoặc `ACTIVE`; mỗi cặp chỉ có 1 hợp đồng đang soạn hoặc chờ xác nhận (hợp đồng kế tiếp theo Q-67 vẫn tuân theo giới hạn này); giới hạn chỉ tính hợp đồng `DRAFT`, `SENT`, `REJECTED` (Q-78) | UC-18 | Đã chốt |
| G-13 | Mỗi hợp đồng có tối đa 1 ca cho mỗi loại bữa (khớp Q-23: mỗi nhân viên tối đa 1 suất cho mỗi loại bữa mỗi ngày) | UC-26 | Đã chốt |
| G-14 | Tuần tính từ Thứ Hai đến Chủ Nhật; mỗi hợp đồng có 1 thực đơn tuần cho mỗi tuần | UC-29 | Đã chốt |
| G-15 | Vô hiệu hóa nhân viên thì hủy các lượt đặt `PLACED` của những ca chưa đóng | UC-04 | Đã chốt |
| G-16 | Số suất thực nhận không vượt số suất đã giao; nhỏ hơn thì bắt buộc ghi lý do | UC-38 | Đã chốt |
| G-17 | Kỳ không có đơn thì không tạo bảng kê; số tiền ghi nhận mỗi lần không vượt số còn phải thu | UC-22 | Đã chốt |
| G-18 | Thông báo lỗi đăng nhập không cho biết email hay mật khẩu sai, để tránh dò tài khoản | UC-03 | Đã chốt |
| G-19 | Chỉ nhân viên có email mới được gán quyền Admin hoặc Trưởng bộ phận: giai đoạn 1 mọi nhân viên có email và không có Trưởng bộ phận (ADR-006) | UC-04 | Không còn áp dụng |
| G-20 | Mỗi món có ít nhất 1 dòng định lượng: định lượng chuyển giai đoạn 2 (Q-42) | UC-25 | Không còn áp dụng |
| G-21 | Hệ thống báo quản trị nền tảng khi có NCC mới kích hoạt tài khoản, để xác minh | UC-02 | Đã chốt |
| G-22 | Không xác nhận được hợp đồng đã quá ngày kết thúc; NCC phải lập lại | UC-19 | Đã chốt |
| G-23 | Lỗi khi chốt đơn của một ca thì hủy toàn bộ thao tác của ca đó, giữ khóa đặt món và chạy lại ở lần quét kế tiếp | UC-34 | Đã chốt |
| G-24 | Với hợp đồng chu kỳ Ngày, phiếu giao nhận hiển thị "Chờ doanh nghiệp thanh toán trước khi bàn giao" cho tới khi NCC ghi nhận đã thu (theo Q-24) | UC-37 | Đã chốt |
| G-25 | Link đặt lại mật khẩu chỉ gửi cho tài khoản `ACTIVE` thuộc tổ chức không bị khóa; thông báo trên màn hình vẫn như nhau để không lộ email | UC-41 | Đã chốt |
| G-26 | Hệ thống lưu lịch sử khóa và mở khóa doanh nghiệp: người thực hiện, thời điểm, lý do | UC-42 | Đã chốt |
| G-27 | Doanh nghiệp `DISABLED` không tính vào ràng buộc duy nhất của mã số thuế (Q-60); mở khóa bị chặn nếu mã số thuế đã thuộc một doanh nghiệp khác đang hoạt động. Email của các tài khoản thuộc doanh nghiệp bị khóa vẫn bị giữ (Q-45) | UC-01, UC-42 | Đã chốt bằng Q-75 |
| G-28 | Đề xuất chấm dứt theo thỏa thuận chỉ xác nhận được khi ngày chấm dứt đề xuất vẫn từ ngày mai trở đi (Q-69); nếu không, bên đề xuất rút và gửi đề xuất mới | UC-21 | Đã chốt |

## 3. Đặc tả chi tiết

Quy ước đánh số (`writing-rules.md` mục 1): luồng thay thế `<bước>a.<n>`, luồng ngoại lệ `<bước>.<n>`, với bước là chỗ rẽ nhánh trong luồng chính. Thao tác bắt đầu từ màn hình danh sách (hủy lời mời, thu hồi bảng giá, đổi hoặc hủy lượt đặt…) rẽ ở bước actor chọn đối tượng. Câu thông báo dùng chỗ giữ chỗ `<…>`; dữ liệu mẫu chỉ ghi trong ngoặc "vd".

Thông báo: người nhận của từng sự kiện theo bảng sự kiện thông báo ở cuối mục 4 của `analysis/scenario.md` (Q-71). Sự kiện của doanh nghiệp gửi mọi Admin đang hoạt động, sự kiện của NCC gửi tài khoản Admin NCC; email tài khoản (kích hoạt, đặt mật khẩu, khóa doanh nghiệp) chỉ gửi qua email. Thông báo ghi vào hàng đợi trong cùng giao dịch; lỗi gửi email không làm hỏng nghiệp vụ (NFR-13).

### 3.1. Tham gia nền tảng

#### UC-01 Đăng ký tài khoản doanh nghiệp

> Module `account`. Liên quan: UC-04, UC-18, UC-42; Q-33, Q-44, Q-45, Q-60, Q-62, Q-71, Q-89, Q-90; ADR-006.

**Quy trình đăng ký tài khoản doanh nghiệp**

- B1: Khách chọn đăng ký tài khoản "Dành cho công ty".
- B2: Khách khai thông tin công ty (tên pháp lý, mã số thuế, địa chỉ, quy mô nhân sự) và thông tin người liên hệ (họ tên, email, số điện thoại, mật khẩu).
- B3: Hệ thống kiểm tra dữ liệu, định dạng và tính duy nhất của mã số thuế (theo loại tổ chức) và email, lưu bản đăng ký chờ kích hoạt và gửi email kích hoạt.
- B4: Người đăng ký mở email và bấm link kích hoạt.
- B5: Hệ thống kiểm tra lại mã số thuế, tạo doanh nghiệp và kích hoạt tài khoản. Người đăng ký trở thành Admin doanh nghiệp, có hồ sơ nhân viên tạm, và dùng hệ thống được ngay.

**Quy tắc nghiệp vụ**

- BR-01.1: Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm hậu tố 3 chữ số (chi nhánh), lưu dạng chuẩn hóa không dấu cách; mỗi mã số thuế, kể cả chi nhánh, là một tổ chức độc lập. Mã số thuế là duy nhất theo loại tổ chức (một mã số thuế có tối đa một doanh nghiệp và một NCC) và chỉ tính các tổ chức đã kích hoạt, không tính doanh nghiệp đang bị khóa (Q-75). Nếu trùng, hệ thống chặn đăng ký và hướng dẫn liên hệ quản trị nền tảng để xác minh quyền sở hữu (Q-44, sửa bởi Q-60).
- BR-01.2: Địa chỉ dùng đơn vị hành chính 2 cấp (cấp Tỉnh/Thành phố và cấp Phường/Xã). Phường/Xã chọn từ danh mục của hệ thống (dữ liệu khởi tạo sẵn; quản lý danh mục qua giao diện, UC-09, thuộc giai đoạn 2), không gõ tự do. Giúp so khớp với khu vực giao của NCC.
- BR-01.3: Địa chỉ công ty là giá trị mặc định cho địa chỉ giao hàng khi lập hợp đồng (UC-18).
- BR-01.4: Doanh nghiệp không cần quản trị nền tảng duyệt, vì doanh nghiệp là bên mua.
- BR-01.5: Người đăng ký trở thành Admin doanh nghiệp đầu tiên, đồng thời có quyền Nhân viên (Q-33).
- BR-01.6: Một email chỉ có một tài khoản trên toàn nền tảng, không phân biệt tổ chức (Q-45); email đã có tài khoản, kể cả tài khoản bị vô hiệu hóa, thì không đăng ký được. Email không đổi được sau khi tạo tài khoản (Q-72).
- BR-01.7: Link kích hoạt có hiệu lực 24 giờ và gửi lại được (G-02); email kích hoạt chỉ gửi qua email (Q-71).
- BR-01.8: Bản ghi doanh nghiệp chỉ được tạo khi người đăng ký bấm link kích hoạt, và lúc đó hệ thống kiểm tra lại mã số thuế trong cùng giao dịch. Mã số thuế đang có bản đăng ký chờ kích hoạt thì hệ thống báo và cho gửi lại link tới email đã khai (hiển thị che một phần). Bản đăng ký chưa kích hoạt quá 7 ngày thì tự hủy (Q-60).
- BR-01.9: Khi kích hoạt, hệ thống tạo hồ sơ nhân viên cho người đăng ký với mã NV tạm `ADMIN-01` và phòng ban "Chưa phân loại"; lần đăng nhập đầu, hệ thống nhắc cập nhật. Mã tạm không chặn việc đặt món (Q-62).
- BR-01.10: Thông tin đăng ký gồm: tên pháp lý, mã số thuế, địa chỉ công ty (số nhà và đường; Phường/Xã; Tỉnh/Thành phố), quy mô nhân sự; họ tên người liên hệ, email, số điện thoại, mật khẩu.
- BR-01.11: Mật khẩu từ 8 đến 72 ký tự, có ít nhất một chữ cái và một chữ số (Q-89). Số điện thoại là số Việt Nam 10 chữ số bắt đầu bằng 0, lưu dạng chỉ chữ số (Q-90).

**Đặc tả use case**

| Use case: UC-01 Đăng ký tài khoản doanh nghiệp | |
|---|---|
| **Mô tả:** | Chức năng "Đăng ký tài khoản doanh nghiệp" cho phép khách tạo tài khoản cho công ty của mình, để tìm nhà cung cấp suất ăn và quản lý suất ăn cho nhân viên. |
| **Actor:** | Khách (Guest) |
| **Tiền điều kiện:** | Người dùng chưa đăng nhập.<br>Danh mục Tỉnh/Thành phố và Phường/Xã đã có trong hệ thống (dữ liệu khởi tạo sẵn). |
| **Hậu điều kiện:** | Tài khoản doanh nghiệp được tạo và kích hoạt. Người đăng ký là Admin doanh nghiệp. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Khách** | **Hệ thống** |
| 1. Khách chọn "Đăng ký" rồi chọn "Dành cho công ty". | 2. Hệ thống hiển thị form đăng ký gồm thông tin công ty và thông tin người liên hệ. |
| 3. Khách nhập thông tin công ty và thông tin người liên hệ (BR-01.10), rồi bấm "Đăng ký". | 4. Hệ thống kiểm tra các trường bắt buộc, định dạng mã số thuế, email và số điện thoại, độ mạnh mật khẩu, và tính duy nhất của mã số thuế và email. |
| | 5. Hệ thống lưu bản đăng ký, tạo tài khoản ở trạng thái chờ kích hoạt, gửi email kích hoạt và thông báo: "Vui lòng kiểm tra email để kích hoạt tài khoản." |
| 6. Khách mở email và bấm link kích hoạt. | 7. Hệ thống kiểm tra lại mã số thuế, tạo doanh nghiệp ở trạng thái `ACTIVE`, kích hoạt tài khoản, gán vai trò Admin doanh nghiệp, tạo hồ sơ nhân viên với mã NV tạm `ADMIN-01` và phòng ban "Chưa phân loại", rồi chuyển tới trang đăng nhập với thông báo: "Kích hoạt tài khoản thành công." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Khách** | **Hệ thống** |
| 6a.1 Khách bấm "Gửi lại email kích hoạt". | 6a.2 Hệ thống gửi link mới, link cũ hết hiệu lực, rồi quay lại bước 6. |
| | 6b.1 Nếu quá 7 ngày mà bản đăng ký chưa được kích hoạt, hệ thống tự hủy bản đăng ký; mã số thuế và email dùng lại được. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu thiếu trường bắt buộc hoặc sai định dạng. Hệ thống đánh dấu các trường lỗi, thông báo: "Vui lòng kiểm tra lại các trường được đánh dấu." và quay lại bước 3. |
| | 4.2 Nếu mã số thuế đã thuộc một tổ chức cùng loại đã kích hoạt. Hệ thống thông báo: "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." và kết thúc use case. |
| | 4.3 Nếu email đã có tài khoản trên nền tảng. Hệ thống thông báo: "Email đã được sử dụng." và quay lại bước 3. |
| | 4.4 Nếu mã số thuế đang có một bản đăng ký doanh nghiệp chờ kích hoạt. Hệ thống thông báo: "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới <email đã che một phần>." (vd l\*\*\*@anphat.vn) kèm nút "Gửi lại link" tới email đã khai, và kết thúc use case. |
| | 7.1 Nếu link kích hoạt đã hết hạn hoặc đã được dùng. Hệ thống thông báo: "Link kích hoạt không còn hiệu lực." và quay lại bước 6a.1. |
| | 7.2 Nếu lúc kích hoạt mã số thuế đã thuộc một doanh nghiệp khác đã kích hoạt. Hệ thống hủy bản đăng ký, thông báo: "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." và kết thúc use case. |

**Các trạng thái** (tài khoản người dùng, G-01)

| Trạng thái | Ý nghĩa |
|---|---|
| `PENDING_ACTIVATION` | Đã đăng ký, chưa kích hoạt qua email |
| `ACTIVE` | Đã kích hoạt, đăng nhập được |

#### UC-02 Đăng ký tài khoản nhà cung cấp

> Module `account`. Liên quan: UC-06, UC-11; Q-07, Q-26, Q-33, Q-44, Q-60, Q-63, Q-65, Q-71.

**Quy trình đăng ký tài khoản nhà cung cấp**

- B1: Khách chọn đăng ký tài khoản "Nhà cung cấp".
- B2: Khách khai thông tin pháp lý, mã số thuế, địa chỉ bếp, thông tin người liên hệ, và đính kèm giấy chứng nhận đăng ký kinh doanh.
- B3: Hệ thống kiểm tra dữ liệu và mã số thuế như với doanh nghiệp, lưu bản đăng ký chờ kích hoạt và gửi email kích hoạt.
- B4: Người đăng ký kích hoạt tài khoản và trở thành Admin NCC.
- B5: Hệ thống tạo NCC ở trạng thái chờ xác minh kèm bếp đầu tiên, ghi nhận lần gửi xác minh và báo cho quản trị nền tảng.

**Quy tắc nghiệp vụ**

- BR-02.1: Quy tắc mã số thuế và kích hoạt giống doanh nghiệp (BR-01.1, BR-01.8): định dạng 10 chữ số hoặc 10 chữ số kèm hậu tố 3 chữ số; duy nhất theo loại tổ chức, chỉ tính NCC đã kích hoạt; bản ghi NCC chỉ tạo khi kích hoạt; bản đăng ký chưa kích hoạt quá 7 ngày tự hủy. Một pháp nhân vừa bán vừa mua suất ăn thì đăng ký hai tài khoản, mỗi loại một tài khoản (Q-44, sửa bởi Q-60).
- BR-02.2: Giấy chứng nhận đăng ký kinh doanh là bắt buộc, vì quản trị nền tảng dùng nó để xác minh (Q-07).
- BR-02.3: Giấy chứng nhận an toàn thực phẩm (ATTP) là file đính kèm tùy chọn, kèm ngày cấp và ngày hết hạn. Giấy này không bắt buộc khi đăng ký hay xác minh và không ảnh hưởng tới vận hành; chỉ làm tăng uy tín (Q-26).
- BR-02.4: Sau khi kích hoạt, NCC ở trạng thái `PENDING_VERIFICATION`. NCC đăng nhập và chuẩn bị dữ liệu được (hồ sơ, ngân hàng món, gói suất mẫu, bảng giá mẫu), nhưng chưa hiện trên trang tìm kiếm. Khi lần gửi xác minh bị từ chối, NCC bổ sung và gửi lại ở UC-11 (Q-65).
- BR-02.5: Người đăng ký là tài khoản Admin NCC duy nhất của NCC ở giai đoạn 1 và làm mọi chức năng phía NCC. Tạo thêm tài khoản và phân quyền nhân viên NCC (UC-05) thuộc giai đoạn 2 (ADR-006).
- BR-02.6: Địa chỉ bếp dùng đơn vị hành chính 2 cấp, Phường/Xã chọn từ danh mục của hệ thống (dữ liệu khởi tạo sẵn).
- BR-02.7: File đính kèm tối đa 5 MB, loại PDF, JPG hoặc PNG (G-06, NFR-12).
- BR-02.8: Địa chỉ bếp khai khi đăng ký tạo thành bếp đầu tiên của NCC (mã B01). Giai đoạn 1 mỗi NCC có đúng một bếp, dữ liệu vẫn lưu dạng danh sách; NCC sửa thông tin bếp trong hồ sơ (UC-11). Nhiều bếp thuộc giai đoạn 2 (Q-63).
- BR-02.9: Mỗi lần NCC gửi hồ sơ là một lần gửi xác minh có trạng thái riêng: `SUBMITTED` (gửi lần đầu), `NEEDS_INFO` (quản trị từ chối, kèm lý do), `RESUBMITTED` (NCC đã bổ sung và gửi lại). NCC vẫn ở `PENDING_VERIFICATION` cho tới khi được xác minh (Q-65).
- BR-02.10: Thông tin đăng ký gồm: tên pháp lý, mã số thuế, địa chỉ bếp, họ tên người liên hệ, email, số điện thoại, mật khẩu; file giấy chứng nhận đăng ký kinh doanh (bắt buộc); file giấy chứng nhận ATTP kèm ngày cấp, ngày hết hạn (tùy chọn).
- BR-02.11: Khi NCC kích hoạt tài khoản, hệ thống thông báo cho quản trị nền tảng có yêu cầu xác minh mới (G-21).

**Đặc tả use case**

| Use case: UC-02 Đăng ký tài khoản nhà cung cấp | |
|---|---|
| **Mô tả:** | Chức năng "Đăng ký tài khoản nhà cung cấp" cho phép khách tạo tài khoản cho đơn vị cung cấp suất ăn, để chuẩn bị dữ liệu và chờ quản trị nền tảng xác minh. |
| **Actor:** | Khách (Guest) |
| **Tiền điều kiện:** | Người dùng chưa đăng nhập.<br>Danh mục Tỉnh/Thành phố và Phường/Xã đã có trong hệ thống (dữ liệu khởi tạo sẵn). |
| **Hậu điều kiện:** | Tài khoản NCC được tạo và kích hoạt, ở trạng thái `PENDING_VERIFICATION`. Quản trị nền tảng nhận được yêu cầu xác minh. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Khách** | **Hệ thống** |
| 1. Khách chọn "Đăng ký" rồi chọn "Nhà cung cấp". | 2. Hệ thống hiển thị form đăng ký NCC. |
| 3. Khách nhập thông tin đăng ký, đính kèm giấy tờ (BR-02.10), rồi bấm "Đăng ký". | 4. Hệ thống kiểm tra các trường bắt buộc, định dạng, tính duy nhất của mã số thuế và email, loại và dung lượng file. |
| | 5. Hệ thống tạo tài khoản chờ kích hoạt, gửi email kích hoạt và thông báo: "Vui lòng kiểm tra email để kích hoạt tài khoản." |
| 6. Khách bấm link kích hoạt trong email. | 7. Hệ thống kiểm tra lại mã số thuế, tạo NCC ở trạng thái `PENDING_VERIFICATION` kèm bếp B01 lấy từ địa chỉ bếp, kích hoạt tài khoản và gán vai trò Admin NCC, tạo lần gửi xác minh ở trạng thái `SUBMITTED`, rồi gửi thông báo cho quản trị nền tảng. |
| | 8. Hệ thống hiển thị: "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Khách** | **Hệ thống** |
| 6a.1 Khách bấm "Gửi lại email kích hoạt". | 6a.2 Hệ thống gửi link mới, link cũ hết hiệu lực, rồi quay lại bước 6. |
| | 6b.1 Nếu quá 7 ngày mà bản đăng ký chưa được kích hoạt, hệ thống tự hủy bản đăng ký; mã số thuế và email dùng lại được. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu thiếu trường bắt buộc hoặc thiếu giấy chứng nhận đăng ký kinh doanh. Hệ thống đánh dấu trường lỗi, thông báo: "Vui lòng kiểm tra lại các trường được đánh dấu." và quay lại bước 3. |
| | 4.2 Nếu mã số thuế đã thuộc một tổ chức cùng loại đã kích hoạt. Hệ thống thông báo: "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." và kết thúc use case. |
| | 4.3 Nếu file sai loại hoặc quá dung lượng. Hệ thống thông báo: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." và quay lại bước 3. |
| | 4.4 Nếu ngày hết hạn của giấy ATTP trước ngày cấp. Hệ thống thông báo: "Ngày hết hạn phải sau ngày cấp." và quay lại bước 3. |
| | 4.5 Nếu email đã có tài khoản trên nền tảng. Hệ thống thông báo: "Email đã được sử dụng." và quay lại bước 3. |
| | 4.6 Nếu mã số thuế đang có một bản đăng ký NCC chờ kích hoạt. Hệ thống thông báo: "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới <email đã che một phần>." (vd t\*\*\*@phucloc.vn) kèm nút "Gửi lại link" tới email đã khai, và kết thúc use case. |
| | 7.1 Nếu link kích hoạt đã hết hạn hoặc đã được dùng. Hệ thống thông báo: "Link kích hoạt không còn hiệu lực." và quay lại bước 6a.1. |
| | 7.2 Nếu lúc kích hoạt mã số thuế đã thuộc một NCC khác đã kích hoạt. Hệ thống hủy bản đăng ký, thông báo: "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." và kết thúc use case. |

**Các trạng thái** (tài khoản NCC; lần gửi xác minh, Q-65)

| Trạng thái | Ý nghĩa |
|---|---|
| `PENDING_VERIFICATION` | Đã đăng ký, chưa được công khai trên trang tìm kiếm |
| `VERIFIED` | Đã xác minh, hiện trên trang tìm kiếm (UC-06) |
| `SUBMITTED` (lần gửi xác minh) | Gửi lần đầu, chờ quản trị xét |

#### UC-03 Đăng nhập

> Module `account`. Liên quan: UC-01, UC-02, UC-04, UC-41, UC-42; Q-34, Q-45, Q-61, Q-64; ADR-001; NFR-01, NFR-10.

**Quy trình đăng nhập**

- B1: Người dùng mở trang đăng nhập.
- B2: Người dùng nhập email và mật khẩu.
- B3: Hệ thống xác thực email và mật khẩu.
- B4: Hệ thống mở trang chủ theo vai trò của người dùng.

**Quy tắc nghiệp vụ**

- BR-03.1: Một email chỉ có một tài khoản trên toàn nền tảng (Q-45), nên đăng nhập không có bước chọn tổ chức.
- BR-03.2: Sau khi đăng nhập, mọi thao tác bị giới hạn trong dữ liệu của tổ chức mà tài khoản thuộc về và theo quyền của vai trò (ADR-001, NFR-01, NFR-10).
- BR-03.3: Không đăng nhập được khi tài khoản chưa kích hoạt hoặc bị vô hiệu hóa (vd nhân viên nghỉ việc). Tạm khóa, vô hiệu hóa NCC thuộc giai đoạn 2 (UC-08).
- BR-03.4: Ở giai đoạn 1 mọi nhân viên đều có email và tài khoản đăng nhập. Nhân viên không có email, chỉ có hồ sơ (Q-34), thuộc giai đoạn 2.
- BR-03.5: Sai mật khẩu 5 lần liên tiếp thì tài khoản bị tạm khóa đăng nhập 15 phút (G-03).
- BR-03.6: Thông báo lỗi không cho biết email hay mật khẩu sai, để tránh dò tài khoản (G-18).
- BR-03.7: Không đăng nhập được khi doanh nghiệp của tài khoản đang bị khóa (`DISABLED`, UC-42) (Q-61).
- BR-03.8: Phiên đăng nhập hết hạn sau 30 phút không thao tác. Nâng hoặc hạ quyền Admin, vô hiệu hóa tài khoản và khóa doanh nghiệp có hiệu lực ngay: mỗi yêu cầu kiểm tra lại trạng thái tài khoản, trạng thái tổ chức và vai trò, hoặc hệ thống thu hồi mọi phiên của người đó (Q-64, NFR-01).
- BR-03.9: Tài khoản quản trị nền tảng được tạo bằng dữ liệu khởi tạo; giai đoạn 1 không có màn hình quản lý tài khoản quản trị. Quản trị thuộc một tổ chức nền tảng riêng; chỉ các màn hình quản trị mới đọc dữ liệu của nhiều tổ chức (Q-64, ADR-001).
- BR-03.10: Người dùng đăng xuất được ở mọi trang; đăng xuất hủy phiên ngay. Quên mật khẩu là liên kết sang UC-41 (mức Should), không phải một phần của UC-03.

**Đặc tả use case**

| Use case: UC-03 Đăng nhập | |
|---|---|
| **Mô tả:** | Chức năng "Đăng nhập" cho phép người dùng đã có tài khoản truy cập hệ thống với đúng vai trò và đúng tổ chức của mình. |
| **Actor:** | Người dùng: Admin doanh nghiệp, Nhân viên, NCC, Quản trị nền tảng |
| **Tiền điều kiện:** | Người dùng đã có tài khoản ở trạng thái `ACTIVE`, thuộc tổ chức không bị khóa. |
| **Hậu điều kiện:** | Người dùng đăng nhập thành công vào tổ chức của mình, phiên làm việc được tạo theo vai trò. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Người dùng** | **Hệ thống** |
| 1. Người dùng mở trang đăng nhập. | 2. Hệ thống hiển thị form gồm email và mật khẩu. |
| 3. Người dùng nhập email, mật khẩu và bấm "Đăng nhập". | 4. Hệ thống tìm tài khoản có email này và kiểm tra mật khẩu. |
| | 5. Hệ thống tạo phiên đăng nhập và chuyển tới trang chủ theo vai trò (vd Admin doanh nghiệp tới trang quản lý doanh nghiệp, Nhân viên tới thực đơn, NCC tới trang tổng quan của NCC). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Người dùng** | **Hệ thống** |
| 3a.1 Người dùng bấm "Quên mật khẩu". | 3a.2 Hệ thống chuyển sang chức năng đặt lại mật khẩu (UC-41). Kết thúc use case. |
| 5a.1 Trong phiên làm việc, người dùng bấm "Đăng xuất". | 5a.2 Hệ thống hủy phiên, chuyển về trang đăng nhập với thông báo: "Bạn đã đăng xuất." Kết thúc use case. |
| 5b.1 Trong phiên làm việc, người dùng không thao tác quá 30 phút. | 5b.2 Hệ thống hết phiên, chuyển về trang đăng nhập với thông báo: "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại." và quay lại bước 2. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu không có tài khoản với email này hoặc mật khẩu sai. Hệ thống thông báo: "Email hoặc mật khẩu không đúng." và quay lại bước 3. |
| | 4.2 Nếu tài khoản chưa kích hoạt. Hệ thống thông báo: "Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email." và kết thúc use case. |
| | 4.3 Nếu tài khoản bị vô hiệu hóa. Hệ thống thông báo: "Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức." và kết thúc use case. |
| | 4.4 Nếu đã sai mật khẩu 5 lần liên tiếp. Hệ thống thông báo: "Bạn đã nhập sai quá số lần cho phép. Vui lòng thử lại sau 15 phút." và kết thúc use case. |
| | 4.5 Nếu doanh nghiệp của tài khoản đang bị khóa. Hệ thống thông báo: "Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng." và kết thúc use case. |

#### UC-06 Xác minh tài khoản nhà cung cấp

> Module `account`. Liên quan: UC-02, UC-11, UC-12; Q-07, Q-26, Q-65, Q-71; NFR-09.

**Quy trình xác minh tài khoản NCC**

- B1: Quản trị nền tảng mở danh sách NCC có lần gửi xác minh đang chờ xét.
- B2: Quản trị xem thông tin pháp lý và giấy chứng nhận đăng ký kinh doanh của NCC.
- B3: Quản trị đối chiếu thông tin (vd tra cứu mã số thuế trên cổng thông tin của cơ quan thuế, ngoài hệ thống).
- B4: Quản trị bấm Xác minh, hoặc Từ chối kèm lý do.
- B5: Hệ thống cập nhật trạng thái NCC và gửi thông báo cho NCC.

**Quy tắc nghiệp vụ**

- BR-06.1: Chỉ NCC `VERIFIED` mới hiện trên trang tìm kiếm và gửi được yêu cầu kết nối (Q-07, Q-27).
- BR-06.2: Việc xác minh dựa trên thông tin pháp lý (mã số thuế, đăng ký kinh doanh). Giấy chứng nhận ATTP không phải điều kiện xác minh (Q-26).
- BR-06.3: Từ chối phải ghi lý do. Lần gửi xác minh chuyển `NEEDS_INFO`, NCC vẫn ở `PENDING_VERIFICATION`, bổ sung hồ sơ rồi gửi lại thành lần gửi `RESUBMITTED` (Q-65).
- BR-06.4: Hệ thống lưu lịch sử xác minh: người xử lý, thời điểm, kết quả, lý do (NFR-09).
- BR-06.5: Danh sách chờ xét chỉ hiện các NCC có lần gửi `SUBMITTED` hoặc `RESUBMITTED`, sắp theo ngày của lần gửi gần nhất (Q-65).

**Đặc tả use case**

| Use case: UC-06 Xác minh tài khoản nhà cung cấp | |
|---|---|
| **Mô tả:** | Chức năng "Xác minh tài khoản nhà cung cấp" cho phép quản trị nền tảng kiểm tra thông tin pháp lý của NCC mới đăng ký, để chỉ những NCC hợp lệ mới được công khai trên trang tìm kiếm. |
| **Actor:** | Quản trị nền tảng |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Quản trị nền tảng. |
| **Hậu điều kiện:** | NCC chuyển sang `VERIFIED` và hiện trên trang tìm kiếm, hoặc nhận được lý do từ chối để bổ sung hồ sơ. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Quản trị nền tảng** | **Hệ thống** |
| 1. Quản trị chọn "Xác minh NCC". | 2. Hệ thống hiển thị các NCC `PENDING_VERIFICATION` có lần gửi xác minh `SUBMITTED` hoặc `RESUBMITTED`, sắp theo ngày của lần gửi gần nhất, cũ nhất lên trước. |
| 3. Quản trị chọn một NCC. | 4. Hệ thống hiển thị tên pháp lý, mã số thuế, địa chỉ bếp, người liên hệ, file giấy chứng nhận đăng ký kinh doanh, giấy ATTP (nếu có) và lịch sử các lần gửi trước. |
| 5. Quản trị đối chiếu thông tin và bấm "Xác minh". | 6. Hệ thống chuyển NCC sang `VERIFIED`, ghi ngày xác minh và người xác minh, gửi thông báo cho NCC: "Tài khoản đã được xác minh và hiện trên trang tìm kiếm." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Quản trị nền tảng** | **Hệ thống** |
| 5a.1 Quản trị bấm "Từ chối" và nhập lý do. | 5a.2 Hệ thống chuyển lần gửi xác minh sang `NEEDS_INFO`, giữ NCC ở `PENDING_VERIFICATION`, lưu lý do và gửi thông báo cho NCC: "Hồ sơ cần bổ sung: <lý do>." NCC bổ sung và gửi lại ở UC-11 (luồng 1a). Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 2.1 Nếu không có NCC nào chờ xác minh. Hệ thống thông báo: "Không có nhà cung cấp nào đang chờ xác minh." và kết thúc use case. |
| | 5a.2.1 Nếu quản trị chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 5a.1. |

**Các trạng thái** (tài khoản NCC; lần gửi xác minh, Q-65)

| Trạng thái | Ý nghĩa |
|---|---|
| `PENDING_VERIFICATION` | Đã đăng ký, chưa được công khai |
| `VERIFIED` | Đã xác minh, hiện trên trang tìm kiếm |
| `NEEDS_INFO` (lần gửi xác minh) | Quản trị từ chối, kèm lý do; NCC cần bổ sung và gửi lại |

#### UC-41 Quản lý tài khoản cá nhân và thông báo

> Module `account`. Liên quan: UC-03, UC-04; Q-43, Q-46, Q-71, Q-72, Q-73; NFR-01, NFR-13; Mức Should (ADR-006).

**Quy trình quản lý tài khoản cá nhân**

- B1: Người dùng mở trang tài khoản cá nhân, xem và sửa họ tên, số điện thoại.
- B2: Người dùng đổi mật khẩu bằng cách nhập mật khẩu hiện tại và mật khẩu mới.
- B3: Khi quên mật khẩu, người dùng yêu cầu link đặt lại từ trang đăng nhập, rồi đặt mật khẩu mới qua link trong email.
- B4: Người dùng xem danh sách thông báo trong hệ thống, mở đối tượng liên quan và đánh dấu đã đọc.

**Quy tắc nghiệp vụ**

- BR-41.1: Mọi người dùng đã đăng nhập (Admin doanh nghiệp, Nhân viên, NCC, Quản trị nền tảng) có trang tài khoản cá nhân và chỉ sửa được tài khoản của chính mình.
- BR-41.2: Người dùng sửa được họ tên và số điện thoại. Email không đổi được ở mọi giai đoạn; nhân viên muốn dùng email khác thì Admin doanh nghiệp vô hiệu hóa tài khoản cũ và tạo tài khoản mới (UC-04). Tài khoản Admin NCC không đổi được email (Q-72).
- BR-41.3: Đổi mật khẩu phải nhập đúng mật khẩu hiện tại; mật khẩu mới theo cùng quy tắc độ mạnh như khi đăng ký và phải nhập lại hai lần giống nhau (Q-73).
- BR-41.4: Quên mật khẩu: hệ thống luôn báo "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.", để không lộ email nào đã đăng ký. Link đặt lại có hiệu lực 24 giờ và chỉ dùng một lần; email này chỉ gửi qua email (Q-71, Q-73, G-02). Link chỉ gửi cho tài khoản `ACTIVE` thuộc tổ chức không bị khóa (G-25).
- BR-41.5: Danh sách thông báo xếp mới nhất ở trên; người dùng đánh dấu đã đọc từng thông báo hoặc tất cả; biểu tượng chuông hiện số thông báo chưa đọc. Bấm vào thông báo thì mở đúng đối tượng liên quan (bảng giá, hợp đồng, đơn hàng, bảng kê) (Q-73).
- BR-41.6: Sự kiện và người nhận theo bảng sự kiện thông báo của kịch bản; thông báo cho nhân viên không chứa giá (Q-46, Q-71). Giai đoạn 1 không có tùy chọn tắt email. Thông báo trong hệ thống luôn có, kể cả khi gửi email lỗi (NFR-13).

**Đặc tả use case**

| Use case: UC-41 Quản lý tài khoản cá nhân và thông báo | |
|---|---|
| **Mô tả:** | Chức năng "Quản lý tài khoản cá nhân và thông báo" cho phép người dùng cập nhật thông tin cá nhân, đổi hoặc đặt lại mật khẩu, và theo dõi các thông báo của hệ thống. |
| **Actor:** | Người dùng: Admin doanh nghiệp, Nhân viên, NCC, Quản trị nền tảng |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03). Riêng luồng quên mật khẩu bắt đầu từ trang đăng nhập, khi người dùng chưa đăng nhập. |
| **Hậu điều kiện:** | Thông tin cá nhân hoặc mật khẩu được cập nhật; hoặc thông báo được đánh dấu đã đọc. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Người dùng** | **Hệ thống** |
| 1. Người dùng chọn "Tài khoản cá nhân". | 2. Hệ thống hiển thị họ tên, email (chỉ đọc), số điện thoại, vai trò và tổ chức của người dùng. |
| 3. Người dùng sửa họ tên, số điện thoại, rồi bấm "Lưu". | 4. Hệ thống kiểm tra họ tên không trống và số điện thoại đúng định dạng, lưu thay đổi và thông báo: "Đã cập nhật thông tin cá nhân." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Người dùng** | **Hệ thống** |
| 1a.1 Ở trang đăng nhập (UC-03), người dùng bấm "Quên mật khẩu" và nhập email. | 1a.2 Hệ thống thông báo: "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu." Nếu email thuộc một tài khoản `ACTIVE`, hệ thống gửi email chứa link đặt lại, hiệu lực 24 giờ. |
| 1a.3 Người dùng mở link, nhập mật khẩu mới hai lần và bấm "Đặt lại mật khẩu". | 1a.4 Hệ thống kiểm tra link và mật khẩu mới, lưu mật khẩu, vô hiệu link, rồi chuyển tới trang đăng nhập với thông báo: "Đặt lại mật khẩu thành công." Kết thúc use case. |
| 1b.1 Người dùng bấm biểu tượng chuông (vd hiện số 3). | 1b.2 Hệ thống hiển thị danh sách thông báo, mới nhất ở trên; thông báo chưa đọc được đánh dấu. |
| 1b.3 Người dùng bấm vào một thông báo (vd "Bảng giá phiên bản 2 đã được gửi"). | 1b.4 Hệ thống đánh dấu thông báo đã đọc, giảm số trên chuông và mở đúng đối tượng liên quan (vd bảng giá phiên bản 2 của Suất ăn Phúc Lộc). Kết thúc use case. |
| 1c.1 Trong danh sách thông báo, người dùng bấm "Đánh dấu tất cả đã đọc". | 1c.2 Hệ thống đánh dấu mọi thông báo đã đọc và đặt số trên chuông về 0. Kết thúc use case. |
| 3a.1 Người dùng chọn "Đổi mật khẩu", nhập mật khẩu hiện tại, mật khẩu mới và nhập lại mật khẩu mới, rồi bấm "Lưu". | 3a.2 Hệ thống kiểm tra mật khẩu hiện tại, độ mạnh của mật khẩu mới và hai lần nhập khớp nhau, lưu mật khẩu mới và thông báo: "Đã đổi mật khẩu." Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 1a.4.1 Nếu link đã hết hạn hoặc đã được dùng. Hệ thống thông báo: "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại." và kết thúc use case. |
| | 1a.4.2 Nếu mật khẩu mới chưa đủ mạnh hoặc hai lần nhập không khớp. Hệ thống thông báo: "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." và quay lại bước 1a.3. |
| | 3a.2.1 Nếu mật khẩu hiện tại không đúng. Hệ thống thông báo: "Mật khẩu hiện tại không đúng." và quay lại bước 3a.1. |
| | 3a.2.2 Nếu mật khẩu mới chưa đủ mạnh hoặc hai lần nhập không khớp. Hệ thống thông báo: "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." và quay lại bước 3a.1. |
| | 4.1 Nếu họ tên trống hoặc số điện thoại sai định dạng. Hệ thống thông báo: "Vui lòng kiểm tra lại họ tên và số điện thoại." và quay lại bước 3. |

#### UC-42 Khóa / mở khóa doanh nghiệp

> Module `account`. Liên quan: UC-01, UC-03, UC-13, UC-21; Q-45, Q-60, Q-61, Q-64, Q-71, Q-73, Q-75; NFR-01; Mức Should (Q-61).

**Quy trình khóa doanh nghiệp**

- B1: Quản trị nền tảng phát hiện một doanh nghiệp giả mạo, hoặc một tranh chấp mã số thuế đã được xác minh ngoài hệ thống.
- B2: Quản trị tìm doanh nghiệp, xem thông tin, danh sách Admin và các hợp đồng của doanh nghiệp.
- B3: Quản trị bấm Khóa và nhập lý do; hệ thống kiểm tra doanh nghiệp không còn hợp đồng chưa kết thúc.
- B4: Hệ thống khóa doanh nghiệp, thu hồi phiên của mọi tài khoản, hủy các lời mời hợp tác đang chờ và gửi email cho mọi Admin.
- B5: Khi cần, quản trị mở khóa kèm lý do; các tài khoản trở lại trạng thái trước khi khóa.

**Quy tắc nghiệp vụ**

- BR-42.1: Doanh nghiệp có trạng thái `ACTIVE` hoặc `DISABLED`. Chỉ quản trị nền tảng khóa và mở khóa doanh nghiệp (Q-61).
- BR-42.2: Chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc (từ `DRAFT` tới `TERMINATING`). Khóa doanh nghiệp đang có hợp đồng thuộc giai đoạn 2, cùng với xử lý vi phạm (UC-08) (Q-61).
- BR-42.3: Khóa và mở khóa đều bắt buộc ghi lý do. Hệ thống gửi email kèm lý do cho mọi Admin của doanh nghiệp; email này chỉ gửi qua email vì người nhận không đăng nhập được (Q-61, Q-71).
- BR-42.4: Doanh nghiệp `DISABLED` thì mọi tài khoản của doanh nghiệp không đăng nhập được, và các phiên đang mở bị thu hồi ngay (Q-64, UC-03).
- BR-42.5: Khi khóa, các lời mời hợp tác đang chờ (`SENT`, `VIEWED`) của doanh nghiệp chuyển `CANCELLED` (Q-73). Mở khóa không khôi phục các lời mời này; doanh nghiệp gửi lời mời mới nếu cần.
- BR-42.6: Khi mở khóa, doanh nghiệp trở lại `ACTIVE` và các tài khoản đăng nhập lại được với trạng thái như trước khi khóa; tài khoản đã bị vô hiệu hóa trước đó vẫn ở `DISABLED` (Q-73).
- BR-42.7: Dùng cho tài khoản giả mạo, hoặc tranh chấp mã số thuế đã được xác minh: quản trị khóa tổ chức đăng ký sai, rồi bên đúng đăng ký lại (Q-61). Doanh nghiệp `DISABLED` không tính vào ràng buộc duy nhất của mã số thuế; mở khóa bị chặn nếu mã số thuế đã thuộc một doanh nghiệp khác đang hoạt động (Q-75).
- BR-42.8: Hệ thống lưu lịch sử khóa và mở khóa: người thực hiện, thời điểm, lý do (G-26).

**Đặc tả use case**

| Use case: UC-42 Khóa / mở khóa doanh nghiệp | |
|---|---|
| **Mô tả:** | Chức năng "Khóa / mở khóa doanh nghiệp" cho phép quản trị nền tảng chặn mọi truy cập của một doanh nghiệp giả mạo hoặc đăng ký sai mã số thuế, và mở lại khi cần. |
| **Actor:** | Quản trị nền tảng |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Quản trị nền tảng. |
| **Hậu điều kiện:** | Doanh nghiệp chuyển `DISABLED`: mọi tài khoản không đăng nhập được, các lời mời đang chờ bị hủy. Hoặc doanh nghiệp trở lại `ACTIVE`. Mọi Admin của doanh nghiệp nhận email kèm lý do. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Quản trị nền tảng** | **Hệ thống** |
| 1. Quản trị chọn "Doanh nghiệp". | 2. Hệ thống hiển thị danh sách doanh nghiệp (tên pháp lý, mã số thuế, ngày kích hoạt, trạng thái), tìm được theo tên hoặc mã số thuế. |
| 3. Quản trị chọn một doanh nghiệp `ACTIVE`. | 4. Hệ thống hiển thị thông tin doanh nghiệp, danh sách Admin, các hợp đồng chưa kết thúc (nếu có) và lịch sử khóa, mở khóa. |
| 5. Quản trị bấm "Khóa doanh nghiệp", nhập lý do (vd "Đăng ký giả mạo, trùng mã số thuế với Công ty TNHH Công nghệ An Phát đã được xác minh") và xác nhận. | 6. Hệ thống kiểm tra đã có lý do và doanh nghiệp không còn hợp đồng chưa kết thúc. |
| | 7. Hệ thống chuyển doanh nghiệp sang `DISABLED`, thu hồi mọi phiên đăng nhập của doanh nghiệp, chuyển các lời mời hợp tác đang chờ sang `CANCELLED`, lưu lịch sử, gửi email kèm lý do cho mọi Admin của doanh nghiệp và thông báo: "Đã khóa doanh nghiệp <tên doanh nghiệp>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Quản trị nền tảng** | **Hệ thống** |
| 3a.1 Quản trị chọn một doanh nghiệp `DISABLED`, bấm "Mở khóa", nhập lý do và xác nhận. | 3a.2 Hệ thống chuyển doanh nghiệp về `ACTIVE`; các tài khoản trở lại trạng thái trước khi khóa. Hệ thống lưu lịch sử, gửi email kèm lý do cho mọi Admin và thông báo: "Đã mở khóa doanh nghiệp <tên doanh nghiệp>." Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 6.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do khóa." và quay lại bước 5. |
| | 6.2 Nếu doanh nghiệp còn hợp đồng chưa kết thúc. Hệ thống thông báo: "Doanh nghiệp còn <số> hợp đồng chưa kết thúc (<danh sách số hợp đồng>). Giai đoạn 1 chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc." và kết thúc use case. |
| | 3a.2.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do mở khóa." và quay lại bước 3a.1. |
| | 3a.2.2 Nếu mã số thuế của doanh nghiệp đã thuộc một doanh nghiệp khác đang hoạt động. Hệ thống thông báo: "Mã số thuế đã được doanh nghiệp khác sử dụng nên không mở khóa được." và kết thúc use case. |

**Các trạng thái** (doanh nghiệp; lời mời hợp tác)

| Trạng thái | Ý nghĩa |
|---|---|
| `ACTIVE` | Doanh nghiệp đang hoạt động |
| `DISABLED` | Bị quản trị nền tảng khóa, có lý do; mọi tài khoản không đăng nhập được |
| `CANCELLED` (lời mời hợp tác) | Lời mời đang chờ bị hủy vì doanh nghiệp bị khóa |

### 3.2. NCC chuẩn bị dữ liệu

#### UC-11 Quản lý hồ sơ công khai nhà cung cấp

> Module `supplier`. Liên quan: UC-02, UC-06, UC-12, UC-16, UC-28; Q-01, Q-07, Q-26, Q-49, Q-63, Q-65, Q-76.

**Quy trình cập nhật hồ sơ công khai**

- B1: NCC mở hồ sơ công khai.
- B2: NCC cập nhật thông tin trên thẻ kết quả tìm kiếm và trên hồ sơ chi tiết.
- B3: NCC xem trước hồ sơ như doanh nghiệp sẽ thấy.
- B4: NCC lưu. Hệ thống cập nhật trang tìm kiếm nếu NCC đã được xác minh.
- B5: Khi lần gửi xác minh bị từ chối, NCC sửa thông tin pháp lý hoặc giấy tờ và gửi xác minh lại.

**Quy tắc nghiệp vụ**

- BR-11.1: Hồ sơ có hai mức hiển thị: thẻ kết quả tìm kiếm và hồ sơ chi tiết (Q-01). Hồ sơ không có chỉ số vận hành (Q-49).
- BR-11.2: Khu vực giao chọn từ danh mục Phường/Xã của hệ thống (dữ liệu khởi tạo sẵn). Ca phục vụ được chọn từ danh mục loại bữa.
- BR-11.3: Khoảng giá tham khảo và các gói mẫu kèm giá mẫu do hệ thống lấy từ bảng giá mẫu (UC-16) và cơ cấu suất của gói (UC-28), NCC không nhập tay. Hồ sơ luôn kèm ghi chú: "Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận."
- BR-11.4: Năng lực (số suất tối thiểu và tối đa mỗi ngày) do NCC tự khai và chỉ là thông tin tham khảo.
- BR-11.5: Giấy chứng nhận ATTP là tùy chọn, kèm ngày cấp và ngày hết hạn. Khi còn hạn, hồ sơ hiện nhãn "Có chứng nhận ATTP"; khi hết hạn, nhãn tự ẩn (Q-26). Nhãn được tính lúc hiển thị: nhãn hiện khi ngày hết hạn từ hôm nay trở đi, tức giấy còn hiệu lực hết ngày hết hạn. Nhắc giấy sắp hết hạn thuộc giai đoạn 2 (Q-76).
- BR-11.6: Hồ sơ chỉ hiện trên trang tìm kiếm khi NCC ở trạng thái `VERIFIED` và đã khai đủ thông tin bắt buộc (BR-11.9) (Q-76). Nhãn "Đã xác minh" và ngày xác minh do hệ thống hiển thị.
- BR-11.7: Tên pháp lý và mã số thuế đã xác minh không sửa ở hồ sơ công khai; muốn đổi thì liên hệ quản trị nền tảng (G-07).
- BR-11.8: Giai đoạn 1 mỗi NCC có đúng một bếp (B01), tạo từ địa chỉ bếp khi đăng ký; NCC sửa tên và địa chỉ bếp trong hồ sơ. Thêm bếp và chọn bếp cho từng hợp đồng thuộc giai đoạn 2 (Q-63).
- BR-11.9: Thông tin NCC tự khai gồm: tên hiển thị, ảnh đại diện, khu vực giao (Phường/Xã), năng lực, loại hình (có mặn, có chay), ca phục vụ được, liên hệ công việc, thông tin bếp (tên, địa chỉ bếp B01), sản lượng, thời gian cần để chuẩn bị đơn, ảnh thực đơn mẫu. Bắt buộc: tên hiển thị, khu vực giao, năng lực và ít nhất một ca phục vụ.
- BR-11.10: Khi NCC còn `PENDING_VERIFICATION` và lần gửi xác minh gần nhất ở `NEEDS_INFO`, NCC xem lý do, sửa thông tin pháp lý (tên pháp lý, mã số thuế) hoặc tải lại giấy tờ, rồi gửi xác minh lại; hệ thống kiểm tra như khi đăng ký (BR-02.1, BR-02.7) và tạo lần gửi mới ở `RESUBMITTED` (Q-65).
- BR-11.11: Khi hồ sơ chưa đủ thông tin bắt buộc (BR-11.9), màn hình hồ sơ liệt kê các mục còn thiếu để được hiển thị trên trang tìm kiếm (Q-76).

**Đặc tả use case**

| Use case: UC-11 Quản lý hồ sơ công khai nhà cung cấp | |
|---|---|
| **Mô tả:** | Chức năng "Quản lý hồ sơ công khai nhà cung cấp" cho phép NCC khai báo các thông tin hiển thị trên trang tìm kiếm, để doanh nghiệp tìm thấy và so sánh được năng lực, khu vực giao và giá tham khảo. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC. |
| **Hậu điều kiện:** | Hồ sơ công khai được lưu. Nếu NCC đã được xác minh, trang tìm kiếm hiển thị thông tin mới. Với luồng gửi xác minh lại: lần gửi xác minh mới ở `RESUBMITTED`, quản trị nền tảng nhận được yêu cầu. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC chọn "Hồ sơ công khai". | 2. Hệ thống hiển thị form gồm phần thẻ kết quả, phần hồ sơ chi tiết, và các thông tin do hệ thống tự lấy (nhãn xác minh, khoảng giá tham khảo, gói mẫu). Nếu hồ sơ chưa đủ để hiển thị trên trang tìm kiếm, hệ thống liệt kê các mục còn thiếu (BR-11.11). |
| 3. NCC cập nhật thông tin hồ sơ (BR-11.9) và bấm "Xem trước". | 4. Hệ thống hiển thị thẻ kết quả và hồ sơ chi tiết đúng như doanh nghiệp sẽ thấy. |
| 5. NCC bấm "Lưu". | 6. Hệ thống kiểm tra các trường bắt buộc, lưu hồ sơ và thông báo: "Đã cập nhật hồ sơ công khai." Nếu NCC ở `VERIFIED`, trang tìm kiếm dùng thông tin mới ngay. |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 1a.1 Lần gửi xác minh gần nhất ở `NEEDS_INFO` (UC-06). NCC mở "Thông tin pháp lý", xem lý do, sửa thông tin hoặc tải lại giấy tờ, rồi bấm "Gửi xác minh lại". | 1a.2 Hệ thống kiểm tra dữ liệu như khi đăng ký, lưu thay đổi, tạo lần gửi xác minh mới ở `RESUBMITTED`, giữ NCC ở `PENDING_VERIFICATION`, gửi yêu cầu cho quản trị nền tảng và thông báo: "Đã gửi lại hồ sơ xác minh." Kết thúc use case. |
| 3a.1 NCC tải lên giấy chứng nhận ATTP và nhập ngày cấp, ngày hết hạn. | 3a.2 Hệ thống kiểm tra file và ngày, lưu giấy chứng nhận, hiện nhãn "Có chứng nhận ATTP" nếu còn hạn, rồi quay lại bước 3. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 1a.2.1 Nếu thiếu thông tin pháp lý, mã số thuế sai định dạng hoặc đã thuộc một NCC khác đã kích hoạt, hoặc file sai loại hay quá dung lượng. Hệ thống đánh dấu trường lỗi, thông báo: "Vui lòng kiểm tra lại các trường được đánh dấu." và quay lại bước 1a.1. |
| | 3a.2.1 Nếu file sai loại hoặc quá dung lượng. Hệ thống thông báo: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." và quay lại bước 3a.1. |
| | 3a.2.2 Nếu ngày hết hạn trước ngày cấp. Hệ thống thông báo: "Ngày hết hạn phải sau ngày cấp." và quay lại bước 3a.1. |
| | 6.1 Nếu thiếu tên hiển thị, khu vực giao, năng lực hoặc chưa chọn ca phục vụ nào. Hệ thống thông báo: "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả." và quay lại bước 3. |
| | 6.2 Nếu năng lực tối thiểu lớn hơn năng lực tối đa. Hệ thống thông báo: "Năng lực tối thiểu không được lớn hơn năng lực tối đa." và quay lại bước 3. |

**Các trạng thái** (lần gửi xác minh, Q-65)

| Trạng thái | Ý nghĩa |
|---|---|
| `RESUBMITTED` | NCC đã bổ sung và gửi lại sau khi bị từ chối, chờ quản trị xét |

#### UC-25 Quản lý ngân hàng món và nhóm món

> Module `menu`. Liên quan: UC-27, UC-28, UC-29; Q-42, Q-53, Q-58, Q-59, Q-80, Q-91; Cập nhật 13/11/2026: danh mục nguyên liệu và định lượng chuyển giai đoạn 2 (Q-42).

**Quy trình quản lý ngân hàng món**

- B1: NCC rà danh mục nhóm món (có sẵn bộ mặc định), thêm hoặc sửa nhóm khi cần.
- B2: NCC thêm món: tên món, các nhóm món của món, mô tả và ảnh (tùy chọn).
- B3: Hệ thống kiểm tra, cấp mã món và lưu món ở trạng thái đang dùng.
- B4: Khi cần, NCC sửa món, ngừng sử dụng món, hoặc xóa món chưa từng được dùng.

**Quy tắc nghiệp vụ**

- BR-25.1: Mã món do hệ thống cấp khi lưu món, gồm chữ M và số thứ tự 5 chữ số theo dãy riêng của từng NCC (vd M00001); vượt 99999 thì mã dài thêm. Mã món không sửa được và không được tái sử dụng, kể cả khi món bị xóa (Q-91). Ngân hàng món dùng chung cho mọi hợp đồng của NCC.
- BR-25.2: Mỗi món thuộc một hoặc nhiều nhóm món, chọn từ danh mục nhóm món của NCC. Một dòng thực đơn tuần chỉ nhận món thuộc nhóm món của dòng đó; món chưa được gắn nhóm nào thì không chọn được khi điền thực đơn (Q-58).
- BR-25.3: Giai đoạn 1 chỉ quản lý món: mỗi món gồm mã, tên, các nhóm món, mô tả, ảnh và trạng thái; món không có định lượng (Q-42, cập nhật 13/11/2026).
- BR-25.4: Danh mục nguyên liệu và định lượng của món (lượng nguyên liệu cho 1 phần, dùng cho phiếu tổng hợp UC-35) thuộc giai đoạn 2 (Q-42; xem `analysis/scenario-phase2.md` GĐ2).
- BR-25.5: Món đã được dùng trong thực đơn tuần thì không xóa được, chỉ ngừng sử dụng được. Món ngừng sử dụng không chọn được cho thực đơn mới, nhưng lịch sử vẫn giữ. Món ngừng sử dụng không bị gỡ khỏi các ô đã điền; hệ thống liệt kê các ô từ hôm nay trở đi và các thực đơn phục vụ đang dùng món làm món mặc định để NCC tự đổi. Món mặc định đã ngừng sử dụng bị bỏ qua khi khởi tạo thực đơn tuần và khi lấp ô trống (Q-80).
- BR-25.6: NCC tự quản lý danh mục nhóm món. Nhóm món chỉ có tên, không có mã; tên nhóm là duy nhất trong một NCC, không phân biệt chữ hoa và chữ thường (Q-91). Khi NCC được tạo, hệ thống khởi tạo sẵn bộ mặc định: Món mặn, Món chay, Cơm, Canh, Canh chay, Xào, Xào chay, Tráng miệng. NCC thêm, sửa tên hoặc ngừng dùng được. Ngừng dùng một nhóm chỉ chặn dùng mới (không chọn được cho cơ cấu suất mới, không gắn được cho món mới); gói, bảng giá và thực đơn đang dùng nhóm giữ nguyên (Q-59). Nhóm món chay riêng dùng cho phần chay để không lọt món mặn (Q-58).
- BR-25.7: Thêm nhóm cho món luôn được. Bỏ một nhóm khỏi món bị chặn nếu món đang nằm ở ô thực đơn tuần có ngày phục vụ từ hôm nay trở đi thuộc nhóm đó, hoặc đang là món mặc định của cơ cấu món thuộc nhóm đó; hệ thống liệt kê các chỗ đang dùng để NCC đổi món trước. Ô của các ngày đã qua là lịch sử, không bị ảnh hưởng. Giúp giữ quy tắc mỗi dòng chỉ chứa món thuộc nhóm món của dòng (Q-58, Q-59).

**Đặc tả use case**

| Use case: UC-25 Quản lý ngân hàng món và nhóm món | |
|---|---|
| **Mô tả:** | Chức năng "Quản lý ngân hàng món và nhóm món" cho phép NCC khai báo danh mục nhóm món, danh mục món ăn và nhóm món của từng món, để điền thực đơn tuần. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC. |
| **Hậu điều kiện:** | Món được lưu trong ngân hàng món ở trạng thái `ACTIVE`, kèm các nhóm món. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC chọn "Ngân hàng món". | 2. Hệ thống hiển thị danh sách món (mã, tên, các nhóm món, trạng thái), lọc được theo nhóm món. |
| 3. NCC bấm "Thêm món", nhập tên món, chọn một hoặc nhiều nhóm món, nhập mô tả và ảnh (tùy chọn), rồi bấm "Lưu". | 4. Hệ thống kiểm tra các trường bắt buộc và các nhóm món đã chọn. |
| | 5. Hệ thống cấp mã món (BR-25.1), lưu món ở trạng thái `ACTIVE` và thông báo: "Đã thêm món <tên món> (<mã món>)." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 3a.1 NCC chọn một món có sẵn, sửa tên, mô tả, ảnh hoặc nhóm món (mã món không sửa được), rồi bấm "Lưu". | 3a.2 Hệ thống kiểm tra như bước 4 và lưu thay đổi, rồi quay lại bước 2. |
| 3b.1 NCC chọn một món và bấm "Ngừng sử dụng". | 3b.2 Hệ thống chuyển món sang `INACTIVE`. Món không còn trong danh sách chọn món của thực đơn tuần mới; các ô đã điền vẫn giữ món. Hệ thống liệt kê các ô từ hôm nay trở đi và các thực đơn phục vụ đang dùng món làm món mặc định (BR-25.5), rồi quay lại bước 2. |
| 3c.1 NCC chọn một món `INACTIVE` và bấm "Dùng lại". | 3c.2 Hệ thống chuyển món về `ACTIVE` và quay lại bước 2. |
| 3d.1 NCC chọn một món và bấm "Xóa". | 3d.2 Hệ thống kiểm tra món chưa từng được dùng trong thực đơn tuần, rồi xóa món và quay lại bước 2. |
| 3e.1 NCC mở "Danh mục nhóm món", thêm nhóm (tên nhóm), sửa tên hoặc ngừng dùng một nhóm. | 3e.2 Hệ thống kiểm tra tên nhóm chưa trùng và lưu thay đổi. Nhóm ngừng dùng không còn chọn được cho cơ cấu mới và món mới; các gói đang dùng nhóm giữ nguyên. Hệ thống quay lại bước 2. |
| | 4a.1 Nếu món chưa được gắn nhóm món nào, hệ thống cảnh báo: "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn." NCC xác nhận thì hệ thống tiếp tục bước 5; nếu không thì quay lại bước 3. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3a.2.1 Nếu NCC bỏ một nhóm món mà món đang được dùng ở ô thực đơn tuần từ hôm nay trở đi hoặc là món mặc định thuộc nhóm đó. Hệ thống thông báo: "Món đang được dùng ở <số ô> ô và <số món mặc định> món mặc định thuộc nhóm <tên nhóm món>. Vui lòng đổi món ở các chỗ này trước." kèm danh sách các chỗ đang dùng, và quay lại bước 3a.1. |
| | 3d.2.1 Nếu món đã được dùng trong thực đơn tuần. Hệ thống thông báo: "Món đã được dùng trong thực đơn tuần nên không xóa được. Bạn có thể chọn Ngừng sử dụng." và kết thúc use case. |
| | 3e.2.1 Nếu tên nhóm món đã tồn tại. Hệ thống thông báo: "Tên nhóm món đã tồn tại." và quay lại bước 3e.1. |

**Các trạng thái** (món, G-09)

| Trạng thái | Ý nghĩa |
|---|---|
| `ACTIVE` | Đang dùng, chọn được khi điền thực đơn |
| `INACTIVE` | Ngừng sử dụng, không chọn được cho thực đơn mới, lịch sử vẫn giữ |

#### UC-28 Thiết lập gói suất mẫu và cơ cấu suất

> Module `menu`. Liên quan: UC-11, UC-16, UC-25, UC-27, UC-29, UC-32; Q-06, Q-11, Q-21, Q-38, Q-53, Q-58, Q-74, Q-76.

**Quy trình thiết lập gói suất mẫu**

- B1: NCC tạo gói suất mẫu: tên gói. Hệ thống cấp mã gói khi lưu.
- B2: NCC khai các cơ cấu phần của gói, vd Phần mặn, Phần chay.
- B3: Với mỗi phần, NCC thêm các yêu cầu nhóm món: chọn nhóm món (vd Món mặn, Canh) và loại món (Món chính hoặc Món phụ).
- B4: Với mỗi yêu cầu nhóm món, NCC chọn các cơ cấu món từ danh mục cơ cấu món của nhóm đó (tạo mới nếu chưa có), và nhập số lượng chọn (mặc định 1).
- B5: Hệ thống kiểm tra ràng buộc và lưu gói. NCC gán giá mẫu cho gói ở bảng giá mẫu (UC-16).

**Quy tắc nghiệp vụ**

- BR-28.1: Giá tính theo gói suất (gồm cơ cấu suất và đơn giá), không tính theo từng món (Q-06, Q-21).
- BR-28.2: Mỗi gói có ít nhất một cơ cấu phần. Mỗi phần gồm các yêu cầu nhóm món; trong một phần, mỗi nhóm món chỉ xuất hiện một lần. Mỗi phần có đúng một nhóm món loại Món chính; số nhóm món loại Món phụ không giới hạn (Q-58).
- BR-28.3: Mỗi yêu cầu nhóm món có ít nhất một cơ cấu món, và mọi cơ cấu món phải thuộc nhóm món của yêu cầu đó. Mỗi cơ cấu món trong phần là một dòng trên thực đơn tuần; khi điền thực đơn tuần, dòng chỉ nhận món thuộc nhóm món của nó (Q-58).
- BR-28.4: Mọi yêu cầu nhóm món, cả Món chính lẫn Món phụ, có số lượng chọn n, mặc định 1, với 1 ≤ n ≤ k (k là số cơ cấu món của nhóm). n nhỏ hơn k thì nhân viên chọn từ 1 tới n món, bắt buộc ít nhất 1; n bằng k thì mọi món của nhóm đi kèm (Q-11, Q-74).
- BR-28.5: Cơ cấu suất chỉ khai một lần, trong gói. Thực đơn phục vụ và thực đơn tuần dùng lại cơ cấu này, không khai lại (Q-53).
- BR-28.6: Gói mẫu là nguồn của bảng giá mẫu, và qua bảng giá mẫu là nguồn để chép vào bảng giá riêng của từng doanh nghiệp (UC-16). Sửa gói mẫu không làm thay đổi các bảng giá đã tạo.
- BR-28.7: Mã gói do hệ thống cấp khi lưu gói mẫu, gồm chữ G và số thứ tự 5 chữ số theo dãy riêng của từng NCC (vd G00001); vượt 99999 thì mã dài thêm. Mã gói không sửa được và không được tái sử dụng; gói chép vào bảng giá giữ mã của gói mẫu (Q-84, Q-91). Mỗi dòng của cơ cấu được nhận diện bằng cặp (mã gói, cơ cấu món); một cơ cấu món chỉ xuất hiện một lần trong một gói. Cặp này dùng để khớp dòng khi tự cập nhật cơ cấu (Q-53), chép thực đơn tuần sang khách hàng khác (Q-38, giai đoạn 2) và so sánh phiên bản bảng giá (UC-17) (Q-58).
- BR-28.8: Gói suất mẫu chỉ gồm mã gói, tên gói và cơ cấu suất. Giá mẫu nhập ở bảng giá mẫu (UC-16), tách việc kỹ thuật (cơ cấu) khỏi việc thương mại (giá) như kịch bản GĐ2.
- BR-28.9: Danh mục cơ cấu món do NCC quản lý. Mỗi mục có tên hiển thị (vd "Món mặn 1", "Canh 1") và thuộc đúng một nhóm món. Mục đã được dùng trong một gói thì không xóa, chỉ ngừng dùng; mục đã ngừng không được dùng lại cho nghĩa khác. Đổi tên hiển thị không ảnh hưởng việc khớp dòng. Giai đoạn 1 không có tên riêng theo từng thực đơn phục vụ (Q-58).
- BR-28.10: Hệ thống hiển thị nghĩa của số lượng chọn ở từng nhóm (vd "Chọn 1 trong 2", "Đi kèm cả 2"). Khi thêm cơ cấu món vào một nhóm đã có, hệ thống hỏi NCC giữ hay đổi số lượng chọn. Giúp tránh đổi nghĩa gói vì giá trị mặc định: cùng n = 1, nhóm một cơ cấu món là đi kèm, nhóm hai cơ cấu món là chọn 1 trong 2 (Q-74).
- BR-28.11: Gói mẫu đã có trong bảng giá mẫu hoặc đã được chép vào bảng giá riêng thì không xóa được, chỉ ngừng dùng (`INACTIVE`): gói ngừng dùng không hiện trên hồ sơ công khai và không được chép vào bảng giá mới; các bảng giá đã có giữ nguyên. Gói chưa từng được dùng thì xóa được. Mã gói không tái sử dụng, kể cả sau khi gói bị xóa hoặc ngừng dùng (BR-28.7, Q-76).

**Đặc tả use case**

| Use case: UC-28 Thiết lập gói suất mẫu và cơ cấu suất | |
|---|---|
| **Mô tả:** | Chức năng "Thiết lập gói suất mẫu và cơ cấu suất" cho phép NCC định nghĩa các gói suất ăn: các phần, các nhóm món của từng phần (Món chính hoặc Món phụ) và các cơ cấu món, làm đầu vào cho bảng giá mẫu và ràng buộc lựa chọn khi nhân viên đặt món. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>NCC đã có danh mục nhóm món (UC-25; hệ thống khởi tạo sẵn bộ mặc định). |
| **Hậu điều kiện:** | Gói suất mẫu được lưu kèm cơ cấu suất và chọn được khi lập bảng giá mẫu (UC-16). |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC chọn "Gói suất mẫu". | 2. Hệ thống hiển thị danh sách gói mẫu (mã gói, tên, cơ cấu tóm tắt, giá mẫu nếu đã có trong bảng giá mẫu). |
| 3. NCC bấm "Thêm gói" và nhập tên gói. | 4. Hệ thống hiển thị trình soạn cơ cấu suất. |
| 5. NCC bấm "Thêm phần" và nhập tên phần (vd Phần mặn). | 6. Hệ thống tạo phần trống. |
| 7. NCC bấm "Thêm nhóm món", chọn nhóm món (vd Món mặn) và loại món (vd Món chính). | 8. Hệ thống hiển thị các cơ cấu món đang dùng thuộc nhóm món đã chọn trong danh mục. |
| 9. NCC chọn các cơ cấu món (vd Món mặn 1, Món mặn 2) và nhập số lượng chọn (mặc định 1); lặp lại từ bước 7 đến bước 9 cho các nhóm món khác của phần (Cơm, Canh, Tráng miệng). | 10. Hệ thống hiển thị cơ cấu dạng cây gồm phần, nhóm món và cơ cấu món, kèm nghĩa của số lượng chọn ở từng nhóm (vd "Chọn 1 trong 2", "Đi kèm"). |
| 11. NCC lặp lại từ bước 5 đến bước 9 cho các phần khác, rồi bấm "Lưu". | 12. Hệ thống kiểm tra các ràng buộc của cơ cấu, cấp mã gói (BR-28.7), lưu gói và thông báo: "Đã lưu gói <tên gói> (<mã gói>)." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 3a.1 NCC chọn một gói có sẵn, sửa tên gói hoặc cơ cấu (mã gói không sửa được), rồi bấm "Lưu". | 3a.2 Hệ thống kiểm tra các ràng buộc của cơ cấu như bước 12 và lưu. Các bảng giá đã tạo từ gói này không thay đổi. Hệ thống quay lại bước 2. |
| 3b.1 NCC chọn một gói và bấm "Xóa". | 3b.2 Hệ thống kiểm tra gói chưa từng có trong bảng giá mẫu hay bảng giá riêng, xóa gói và quay lại bước 2. |
| 3c.1 NCC chọn một gói và bấm "Ngừng dùng". | 3c.2 Hệ thống chuyển gói sang `INACTIVE`, gỡ gói khỏi hồ sơ công khai, không cho chép gói vào bảng giá mới (BR-28.11) và quay lại bước 2. |
| 8a.1 Cơ cấu món cần dùng chưa có trong danh mục. NCC bấm "Thêm cơ cấu món" và nhập tên hiển thị (vd "Món mặn 3"). | 8a.2 Hệ thống tạo mục mới trong danh mục cơ cấu món, thuộc nhóm món đang chọn, rồi quay lại bước 9. |
| 9a.1 NCC thêm một cơ cấu món vào nhóm món đã có số lượng chọn (vd thêm Tráng miệng 3 vào nhóm Tráng miệng của G00002). | 9a.2 Hệ thống hiển thị nghĩa mới của số lượng chọn hiện tại (vd "Số lượng chọn 1: đổi từ Đi kèm thành Chọn 1 trong 2") và hỏi NCC giữ hay đổi số lượng chọn. NCC chọn xong thì hệ thống quay lại bước 10. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3b.2.1 Nếu gói đã có trong bảng giá mẫu hoặc bảng giá riêng. Hệ thống thông báo: "Gói đã được dùng trong bảng giá nên không xóa được. Bạn có thể chọn Ngừng dùng." và kết thúc use case. |
| | 12.1 Nếu có phần không có nhóm món loại Món chính, hoặc có hơn một nhóm Món chính. Hệ thống thông báo: "Mỗi phần cần đúng một nhóm Món chính." và quay lại bước 7. |
| | 12.2 Nếu có nhóm món chưa có cơ cấu món nào, một nhóm món xuất hiện hai lần trong cùng phần, hoặc một cơ cấu món xuất hiện hai lần trong gói. Hệ thống thông báo: "Mỗi nhóm món cần ít nhất một cơ cấu món; nhóm món và cơ cấu món không được lặp lại." và quay lại bước 7. |
| | 12.3 Nếu số lượng chọn của một nhóm nhỏ hơn 1 hoặc lớn hơn số cơ cấu món của nhóm. Hệ thống thông báo: "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm." và quay lại bước 9. |

**Các trạng thái** (gói suất mẫu, Q-76)

| Trạng thái | Ý nghĩa |
|---|---|
| `ACTIVE` | Đang dùng, chép được vào bảng giá |
| `INACTIVE` | Ngừng dùng, không hiện trên hồ sơ công khai và không chép được vào bảng giá mới; các bảng giá đã có giữ nguyên |

### 3.3. Kết nối hợp tác

#### UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp

> Module `supplier`. Liên quan: UC-01, UC-11, UC-13 («extend» vào UC này); Q-01, Q-07, Q-76; NFR-10.

**Quy trình tìm kiếm nhà cung cấp**

- B1: Người dùng mở trang tìm nhà cung cấp.
- B2: Người dùng nhập tên NCC, hoặc chọn bộ lọc: khu vực giao, năng lực, loại hình, ca phục vụ, mức giá.
- B3: Hệ thống hiển thị danh sách thẻ kết quả, sắp xếp theo giá tham khảo.
- B4: Người dùng mở hồ sơ chi tiết của một NCC.
- B5: Admin doanh nghiệp có thể gửi lời mời hợp tác ngay trên hồ sơ (UC-13). Khách muốn gửi lời mời thì phải đăng ký tài khoản doanh nghiệp.

**Quy tắc nghiệp vụ**

- BR-12.1: Trang tìm kiếm chỉ hiện NCC đã xác minh (`VERIFIED`) và đã khai đủ thông tin bắt buộc của hồ sơ (BR-11.9); NCC chờ xác minh bị ẩn (Q-07, Q-76). Các trạng thái cảnh báo, tạm khóa, vô hiệu hóa thuộc giai đoạn 2 (UC-08).
- BR-12.2: Với Admin doanh nghiệp, bộ lọc khu vực giao mặc định là Phường/Xã trong địa chỉ công ty và đổi được.
- BR-12.3: Ý nghĩa bộ lọc: NCC giao tới Phường/Xã đã chọn; năng lực tối đa lớn hơn hoặc bằng số suất nhập; có suất chay (nếu chọn); phục vụ được ca đã chọn; giá mẫu thấp nhất trong bảng giá mẫu nhỏ hơn hoặc bằng mức giá nhập. NCC chưa có gói nào trong bảng giá mẫu không khớp bộ lọc giá (Q-76).
- BR-12.4: Kết quả sắp xếp được theo giá tham khảo, tăng hoặc giảm dần. Giá dùng để sắp là giá mẫu thấp nhất, cùng tiêu chí với bộ lọc giá; bằng nhau thì xếp theo tên hiển thị; NCC chưa có giá mẫu xếp cuối (Q-76).
- BR-12.5: Khách xem được thẻ kết quả và hồ sơ chi tiết, nhưng phải đăng ký tài khoản doanh nghiệp mới gửi được lời mời.
- BR-12.6: Giá hiển thị là giá tham khảo lấy từ bảng giá mẫu của NCC (UC-16), kèm ghi chú "Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận." NCC chưa có gói nào trong bảng giá mẫu thì thẻ kết quả ghi "Chưa có giá tham khảo" (Q-76).
- BR-12.7: Ô tìm theo tên so khớp tên hiển thị hoặc tên pháp lý của NCC, không phân biệt chữ hoa, chữ thường và dấu. Khi có từ khóa, hệ thống bỏ bộ lọc khu vực mặc định, để doanh nghiệp đã liên hệ trước với NCC tìm thẳng được hồ sơ (Q-76).
- BR-12.8: Hồ sơ chi tiết mở bằng đường dẫn trực tiếp chỉ khi NCC đang được hiển thị trên trang tìm kiếm (BR-12.1). Admin doanh nghiệp đang có quan hệ hợp tác `ACTIVE` với NCC vẫn xem được hồ sơ, nhưng không có nút gửi lời mời (Q-76, NFR-10).

**Đặc tả use case**

| Use case: UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp | |
|---|---|
| **Mô tả:** | Chức năng "Tìm kiếm và xem hồ sơ nhà cung cấp" cho phép khách và doanh nghiệp tìm nhà cung cấp suất ăn theo khu vực, năng lực, loại hình, ca phục vụ và giá, rồi xem hồ sơ chi tiết để so sánh. |
| **Actor:** | Khách (Guest), Admin doanh nghiệp |
| **Tiền điều kiện:** | Không có (Khách không cần đăng nhập; Admin doanh nghiệp đã đăng nhập thì có thêm giá trị lọc mặc định). |
| **Hậu điều kiện:** | Người dùng xem được danh sách NCC phù hợp và hồ sơ chi tiết của NCC đã chọn. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Người dùng** | **Hệ thống** |
| 1. Người dùng mở "Tìm nhà cung cấp". | 2. Hệ thống hiển thị bộ lọc (điền sẵn Phường/Xã của công ty nếu người dùng là Admin doanh nghiệp) và danh sách NCC phù hợp. |
| 3. Người dùng chọn khu vực giao, năng lực tối thiểu, loại hình, ca phục vụ, mức giá, rồi bấm "Tìm". | 4. Hệ thống lọc các NCC được hiển thị (BR-12.1) theo điều kiện, hiển thị thẻ kết quả (tên, ảnh, nhãn xác minh, khu vực giao, năng lực, loại hình, ca, khoảng giá tham khảo hoặc "Chưa có giá tham khảo"), sắp xếp theo giá tham khảo tăng dần (BR-12.4). |
| 5. Người dùng chọn một NCC. | 6. Hệ thống hiển thị hồ sơ chi tiết: thông tin doanh nghiệp, năng lực phục vụ, gói mẫu kèm cơ cấu suất và giá tham khảo, thực đơn mẫu, chất lượng và tuân thủ (ngày xác minh, nhãn ATTP nếu có). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Người dùng** | **Hệ thống** |
| 3a.1 Người dùng đổi cách sắp xếp sang giá giảm dần. | 3a.2 Hệ thống sắp xếp lại danh sách và tiếp tục bước 5. |
| 3b.1 Người dùng nhập tên NCC vào ô tìm kiếm và bấm "Tìm". | 3b.2 Hệ thống bỏ bộ lọc khu vực mặc định, tìm theo tên (BR-12.7), hiển thị thẻ kết quả như bước 4 và tiếp tục bước 5. |
| 6a.1 Admin doanh nghiệp bấm "Gửi lời mời hợp tác" trên hồ sơ. | 6a.2 Hệ thống chuyển sang UC-13 (điểm mở rộng). Kết thúc use case. |
| 6b.1 Khách bấm "Gửi lời mời hợp tác" trên hồ sơ. | 6b.2 Hệ thống thông báo: "Vui lòng đăng nhập hoặc đăng ký tài khoản doanh nghiệp để gửi lời mời." và hiển thị nút đăng nhập (UC-03), đăng ký (UC-01). Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu không có NCC nào thỏa điều kiện. Hệ thống thông báo: "Không tìm thấy nhà cung cấp phù hợp. Hãy thử nới rộng bộ lọc." và quay lại bước 3. |
| | 6.1 Nếu người dùng mở hồ sơ bằng đường dẫn đã lưu trong khi NCC không còn được hiển thị trên trang tìm kiếm, và người dùng không phải Admin doanh nghiệp đang hợp tác với NCC (BR-12.8). Hệ thống thông báo: "Nhà cung cấp hiện không công khai." và kết thúc use case. |

#### UC-13 Gửi lời mời hợp tác

> Module `supplier`. Liên quan: UC-12 (UC này «extend» UC-12), UC-14, UC-21, UC-42; Q-05, Q-27, Q-43, Q-49, Q-61, Q-66, Q-73, Q-76; NFR-07.

**Quy trình gửi lời mời hợp tác**

- B1: Admin doanh nghiệp đang xem hồ sơ một NCC và bấm gửi lời mời hợp tác.
- B2: Hệ thống kiểm tra điều kiện và hiển thị form, điền sẵn thông tin doanh nghiệp và người liên hệ.
- B3: Admin chọn yêu cầu kèm theo, nhập lời nhắn và gửi.
- B4: Hệ thống lưu lời mời và thông báo cho NCC.
- B5: Trong lúc NCC chưa phản hồi, Admin có thể hủy lời mời.

**Quy tắc nghiệp vụ**

- BR-13.1: Lời mời hợp tác là một form liên hệ ngắn. Mọi trao đổi chi tiết (số suất, ca, ngân sách, ngày bắt đầu) diễn ra ngoài hệ thống (Q-05).
- BR-13.2: Mỗi cặp doanh nghiệp và NCC chỉ có 1 lời mời đang chờ tại một thời điểm (Q-27). Ràng buộc được bảo đảm ở mức cơ sở dữ liệu, để hai lời mời gửi cùng lúc không cùng được lưu (NFR-07). Yêu cầu kết nối theo chiều từ NCC tới doanh nghiệp (UC-15) thuộc giai đoạn 2.
- BR-13.3: Không gửi được lời mời khi hai bên đang có quan hệ hợp tác `ACTIVE`. Quan hệ đã kết thúc (`ENDED`, UC-21) thì doanh nghiệp gửi lời mời mới để hợp tác lại (Q-66).
- BR-13.4: Chỉ gửi được tới NCC đã xác minh (`VERIFIED`).
- BR-13.5: Lời mời không có thời hạn. Bên gửi được hủy lời mời khi bên nhận chưa phản hồi (Q-49).
- BR-13.6: Thông báo gửi qua email và thông báo trong hệ thống (Q-43, Q-71).
- BR-13.7: Khi doanh nghiệp bị khóa (UC-42), các lời mời đang chờ của doanh nghiệp chuyển `CANCELLED` (Q-61, Q-73).
- BR-13.8: Các yêu cầu kèm theo (Gửi thực đơn mẫu, Gửi bảng giá) chỉ được lưu và hiển thị cho NCC; hệ thống không tạo việc cần làm và không nhắc (Q-76). Giới hạn số lần mời lại thuộc giai đoạn 2.

**Đặc tả use case**

| Use case: UC-13 Gửi lời mời hợp tác | |
|---|---|
| **Mô tả:** | Chức năng "Gửi lời mời hợp tác" cho phép doanh nghiệp gửi một yêu cầu liên hệ ngắn tới NCC đã chọn, để bắt đầu quan hệ hợp tác trên hệ thống. |
| **Actor:** | Admin doanh nghiệp |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Admin doanh nghiệp. Luồng chính bắt đầu khi Admin đang xem hồ sơ chi tiết của một NCC (UC-12). |
| **Hậu điều kiện:** | Lời mời được lưu ở trạng thái `SENT`, NCC nhận được thông báo; hoặc lời mời đang chờ được hủy (`CANCELLED`). |
| **Luồng sự kiện chính (Basic flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1. Admin bấm "Gửi lời mời hợp tác" trên hồ sơ NCC. | 2. Hệ thống kiểm tra điều kiện gửi, rồi hiển thị form với thông tin doanh nghiệp điền sẵn từ hồ sơ và người liên hệ điền sẵn từ tài khoản đang đăng nhập. |
| 3. Admin sửa người liên hệ nếu cần, chọn yêu cầu kèm theo (Gửi thực đơn mẫu, Gửi bảng giá), nhập lời nhắn, rồi bấm "Gửi". | 4. Hệ thống lưu lời mời ở trạng thái `SENT`, gửi thông báo cho NCC và hiển thị: "Đã gửi lời mời hợp tác tới <tên NCC>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1a.1 Admin mở "Lời mời đã gửi", chọn một lời mời `SENT` hoặc `VIEWED` và bấm "Hủy". | 1a.2 Hệ thống chuyển lời mời sang `CANCELLED` và thông báo cho NCC. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 2.1 Nếu đã có lời mời đang chờ giữa hai bên. Hệ thống thông báo: "Đã có lời mời đang chờ giữa hai bên." kèm liên kết tới yêu cầu đó, và kết thúc use case. |
| | 2.2 Nếu hai bên đang có quan hệ hợp tác `ACTIVE`. Hệ thống thông báo: "Doanh nghiệp đang hợp tác với nhà cung cấp này." và kết thúc use case. |
| | 4.1 Nếu thiếu thông tin người liên hệ. Hệ thống thông báo: "Vui lòng nhập họ tên, số điện thoại và email người liên hệ." và quay lại bước 3. |

**Các trạng thái** (lời mời hợp tác)

| Trạng thái | Ý nghĩa |
|---|---|
| `SENT` | Đã gửi, NCC chưa xem |
| `CANCELLED` | Doanh nghiệp hủy khi NCC chưa phản hồi, hoặc doanh nghiệp bị khóa (UC-42) |

#### UC-14 Phản hồi lời mời hợp tác

> Module `supplier`. Liên quan: UC-13, UC-16, UC-18, UC-21; Q-08, Q-27, Q-66.

**Quy trình phản hồi lời mời hợp tác**

- B1: NCC nhận thông báo có lời mời mới.
- B2: NCC mở lời mời để xem thông tin doanh nghiệp và nhu cầu.
- B3: NCC liên hệ doanh nghiệp ngoài hệ thống để trao đổi chi tiết.
- B4: NCC bấm Chấp nhận, hoặc Từ chối kèm lý do.
- B5: Khi chấp nhận, hệ thống tạo quan hệ hợp tác và mở bước gửi bảng giá.

**Quy tắc nghiệp vụ**

- BR-14.1: Lần đầu NCC mở lời mời, lời mời chuyển từ `SENT` sang `VIEWED`.
- BR-14.2: Chấp nhận thì tạo quan hệ hợp tác giữa doanh nghiệp và NCC ở trạng thái `ACTIVE`. Chỉ khi quan hệ đang `ACTIVE`, NCC mới gửi được bảng giá và hợp đồng. Kết thúc quan hệ (`ENDED`) thuộc UC-21 (Q-08, Q-27, Q-66).
- BR-14.3: Từ chối bắt buộc nhập lý do; doanh nghiệp nhận được lý do.
- BR-14.4: Chỉ phản hồi được lời mời ở trạng thái `SENT` hoặc `VIEWED`.

**Đặc tả use case**

| Use case: UC-14 Phản hồi lời mời hợp tác | |
|---|---|
| **Mô tả:** | Chức năng "Phản hồi lời mời hợp tác" cho phép NCC chấp nhận hoặc từ chối lời mời của doanh nghiệp. Chấp nhận thì hai bên có quan hệ hợp tác để tiếp tục báo giá và lập hợp đồng. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>Có lời mời hợp tác ở trạng thái `SENT` hoặc `VIEWED` gửi tới NCC. |
| **Hậu điều kiện:** | Lời mời chuyển sang `ACCEPTED` và quan hệ hợp tác được tạo, hoặc lời mời chuyển sang `DECLINED` kèm lý do. Doanh nghiệp nhận được thông báo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC mở "Lời mời hợp tác". | 2. Hệ thống hiển thị danh sách lời mời (doanh nghiệp, ngày gửi, trạng thái). |
| 3. NCC chọn một lời mời. | 4. Hệ thống hiển thị thông tin doanh nghiệp, người liên hệ, yêu cầu kèm theo, lời nhắn. Nếu lời mời đang `SENT`, hệ thống chuyển sang `VIEWED`. |
| 5. Sau khi trao đổi với doanh nghiệp ngoài hệ thống, NCC bấm "Chấp nhận". | 6. Hệ thống chuyển lời mời sang `ACCEPTED`, tạo quan hệ hợp tác, thông báo cho Admin doanh nghiệp và hiển thị nút "Gửi bảng giá" (UC-16). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 5a.1 NCC bấm "Từ chối" và nhập lý do. | 5a.2 Hệ thống chuyển lời mời sang `DECLINED` và gửi lý do cho Admin doanh nghiệp. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 6.1 Nếu lời mời đã bị hủy trước khi NCC phản hồi (doanh nghiệp hủy, hoặc doanh nghiệp bị khóa). Hệ thống thông báo: "Lời mời đã bị hủy." và kết thúc use case. |
| | 5a.2.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 5a.1. |

**Các trạng thái** (lời mời hợp tác; quan hệ hợp tác, Q-66)

| Trạng thái | Ý nghĩa |
|---|---|
| `SENT` | Đã gửi, NCC chưa xem |
| `VIEWED` | NCC đã xem |
| `ACCEPTED` | NCC đồng ý; tạo quan hệ hợp tác, mở bước báo giá |
| `DECLINED` | NCC từ chối, có lý do |
| `CANCELLED` | Doanh nghiệp hủy khi NCC chưa phản hồi, hoặc doanh nghiệp bị khóa (UC-42) |
| `ACTIVE` (quan hệ hợp tác) | Hai bên đang hợp tác; NCC gửi được bảng giá và hợp đồng |

### 3.4. Bảng giá và hợp đồng

#### UC-16 Lập và gửi bảng giá

> Module `contract`. Liên quan: UC-11, UC-12, UC-14, UC-17, UC-21, UC-27, UC-28; Q-06, Q-18, Q-19, Q-21, Q-27, Q-53, Q-66, Q-74, Q-77.

**Quy trình lập và gửi bảng giá**

- B1: NCC lập sẵn bảng giá mẫu: chọn các gói suất mẫu (UC-28) và nhập giá mẫu cho từng gói. Bảng giá mẫu là nguồn của giá tham khảo trên hồ sơ công khai.
- B2: NCC chọn doanh nghiệp đã có quan hệ hợp tác và mở bảng giá của doanh nghiệp đó.
- B3: NCC tạo phiên bản mới. Phiên bản 1 chép các gói kèm cơ cấu suất và giá mẫu từ bảng giá mẫu; các phiên bản sau chép từ phiên bản đã xác nhận mới nhất (BR-16.12).
- B4: NCC chỉnh giá, cơ cấu suất, thêm hoặc bỏ gói cho riêng doanh nghiệp này; nhập ngày áp dụng đề xuất, ghi chú và lý do điều chỉnh.
- B5: NCC gửi bảng giá cho doanh nghiệp.
- B6: Hệ thống chuyển phiên bản sang chờ xác nhận và thông báo cho Admin doanh nghiệp.

**Quy tắc nghiệp vụ**

- BR-16.1: Chỉ gửi được bảng giá khi quan hệ hợp tác giữa hai bên đang `ACTIVE` (Q-27, Q-66). Bảng giá đính kèm yêu cầu kết nối của NCC (UC-15) thuộc giai đoạn 2.
- BR-16.2: Bảng giá là riêng cho từng cặp doanh nghiệp và NCC và có phiên bản đánh số tăng dần.
- BR-16.3: Giá tính theo gói suất và đã gồm vận chuyển. VAT và phụ phí chỉ ghi chú bằng văn bản, không cộng vào tiền phải trả (Q-06, Q-19).
- BR-16.4: Cơ cấu suất là một phần của bảng giá. Mọi thay đổi về giá, cơ cấu (thêm hoặc bớt nhóm món hay cơ cấu món, đổi số lượng chọn, đổi loại Món chính hoặc Món phụ) hay thêm gói mới đều phải tạo phiên bản mới để doanh nghiệp xác nhận (Q-21, Q-53).
- BR-16.5: Từ phiên bản 2 trở đi, bắt buộc ghi lý do điều chỉnh.
- BR-16.6: Mỗi cặp doanh nghiệp và NCC có tối đa 1 phiên bản đang chờ: phiên bản `PENDING`, hoặc phiên bản `CONFIRMED` chưa tới ngày hiệu lực. Khi đang có phiên bản `PENDING`, NCC muốn sửa thì thu hồi phiên bản đó về nháp (BR-16.7), không tạo được bản nháp mới. Khi đang có phiên bản `CONFIRMED` chờ hiệu lực, NCC soạn được bản nháp nhưng chỉ gửi được sau khi phiên bản đó có hiệu lực. Ngày áp dụng đề xuất không được ở quá khứ (G-11, Q-77).
- BR-16.7: NCC được thu hồi phiên bản `PENDING` về `DRAFT` khi doanh nghiệp chưa phản hồi.
- BR-16.8: Ràng buộc cơ cấu giống gói suất mẫu (BR-28.2 đến BR-28.4, BR-28.7, BR-28.10); thêm hoặc bớt cơ cấu món mà làm số lượng chọn lớn hơn số cơ cấu món của nhóm thì phải sửa số lượng chọn mới lưu được (Q-74). Phiên bản mới giữ nguyên mã gói và các cơ cấu món của phiên bản trước, để các dòng vẫn được nhận diện bằng cặp (mã gói, cơ cấu món) (Q-58).
- BR-16.9: Khi quan hệ hợp tác kết thúc (UC-21), phiên bản `PENDING` chuyển `CANCELLED`; lịch sử bảng giá giữ nguyên (Q-66).
- BR-16.10: Mỗi NCC có một bảng giá mẫu, gồm các gói suất mẫu (UC-28) kèm giá mẫu lớn hơn 0. Bảng giá mẫu không có phiên bản, không gửi cho ai và không cần xác nhận; NCC lập được từ khi kích hoạt tài khoản, kể cả khi đang chờ xác minh. Bảng giá mẫu là nguồn của khoảng giá tham khảo và các gói mẫu trên hồ sơ công khai (UC-11, UC-12) và của phiên bản 1 bảng giá riêng. Gói mẫu chưa có trong bảng giá mẫu thì không hiện trên hồ sơ công khai và không được chép vào phiên bản 1. Sửa bảng giá mẫu không làm thay đổi các bảng giá riêng đã tạo.
- BR-16.11: Phiên bản bảng giá gồm: các gói (cơ cấu suất, đơn giá), ngày áp dụng đề xuất, ghi chú (vd "Giá đã gồm vận chuyển trong khu vực, chưa gồm VAT") và lý do điều chỉnh.
- BR-16.12: Mỗi cặp có tối đa 1 bản `DRAFT`; bấm "Tạo phiên bản mới" khi đã có bản nháp thì hệ thống mở lại bản nháp đó. Phiên bản mới chép từ phiên bản `CONFIRMED` nếu có, nếu không thì từ phiên bản `ACTIVE`; nếu chưa có phiên bản nào được xác nhận thì chép từ phiên bản bị từ chối gần nhất. Số phiên bản được cấp khi gửi lần đầu (Q-77).
- BR-16.13: Phiên bản mới bỏ một gói được tính là đổi cơ cấu (BR-16.4). Khi gửi, nếu gói bị bỏ đang gắn với thực đơn phục vụ, hệ thống cảnh báo NCC; từ ngày hiệu lực, thực đơn phục vụ của gói đó không còn xuất hiện trong thực đơn tuần (BR-29.12), NCC và Admin doanh nghiệp nhận thông báo (Q-77).

**Đặc tả use case**

| Use case: UC-16 Lập và gửi bảng giá | |
|---|---|
| **Mô tả:** | Chức năng "Lập và gửi bảng giá" cho phép NCC lập bảng giá mẫu, và lập bảng giá riêng cho một doanh nghiệp, gồm các gói suất, cơ cấu suất và đơn giá, rồi gửi để doanh nghiệp xác nhận. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>NCC đã có ít nhất một gói suất mẫu (UC-28). |
| **Hậu điều kiện:** | Phiên bản bảng giá mới ở trạng thái `PENDING`; Admin doanh nghiệp nhận được thông báo. Với luồng bảng giá mẫu: bảng giá mẫu được lưu và hồ sơ công khai cập nhật giá tham khảo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC mở "Đối tác", chọn doanh nghiệp, chọn "Bảng giá". | 2. Hệ thống kiểm tra quan hệ hợp tác, hiển thị danh sách phiên bản (số phiên bản, ngày áp dụng, trạng thái) và nút "Tạo phiên bản mới". |
| 3. NCC bấm "Tạo phiên bản mới". | 4. Hệ thống tạo phiên bản ở trạng thái `DRAFT`, chép các gói kèm cơ cấu suất và giá từ bảng giá mẫu (nếu là phiên bản 1) hoặc từ phiên bản đã xác nhận mới nhất (BR-16.12). |
| 5. NCC chỉnh nội dung phiên bản (BR-16.11) cho riêng doanh nghiệp này, rồi bấm "Gửi". | 6. Hệ thống kiểm tra dữ liệu, chuyển phiên bản sang `PENDING`, gửi thông báo cho Admin doanh nghiệp và hiển thị: "Đã gửi bảng giá phiên bản <số phiên bản> cho <tên doanh nghiệp>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 1a.1 NCC chọn "Bảng giá mẫu". | 1a.2 Hệ thống hiển thị các gói suất mẫu (mã gói, tên gói, cơ cấu tóm tắt), gói nào đã có trong bảng giá mẫu thì kèm giá mẫu. |
| 1a.3 NCC chọn các gói đưa vào bảng giá mẫu, nhập hoặc sửa giá mẫu từng gói, rồi bấm "Lưu". | 1a.4 Hệ thống kiểm tra giá, lưu bảng giá mẫu, cập nhật khoảng giá tham khảo trên hồ sơ công khai và thông báo: "Đã lưu bảng giá mẫu." Kết thúc use case. |
| 3a.1 NCC chọn một phiên bản `PENDING` và bấm "Thu hồi". | 3a.2 Hệ thống chuyển phiên bản về `DRAFT` và thông báo cho Admin doanh nghiệp. Kết thúc use case. |
| 3b.1 Đã có bản nháp. NCC bấm "Tạo phiên bản mới". | 3b.2 Hệ thống mở lại bản nháp đó (BR-16.12) và tiếp tục bước 5. |
| 5a.1 NCC bấm "Lưu nháp". | 5a.2 Hệ thống lưu phiên bản ở trạng thái `DRAFT` để sửa tiếp sau. Kết thúc use case. |
| 5b.1 Phiên bản bỏ một gói đang gắn với thực đơn phục vụ. NCC bấm "Gửi". | 5b.2 Hệ thống cảnh báo: "Gói <mã gói> đang gắn với thực đơn phục vụ <tên>. Từ ngày hiệu lực, thực đơn phục vụ này không còn xuất hiện trong thực đơn tuần." NCC xác nhận thì hệ thống tiếp tục bước 6; NCC hủy thì quay lại bước 5. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 1a.4.1 Nếu có gói được chọn mà giá mẫu trống hoặc không lớn hơn 0. Hệ thống đánh dấu gói lỗi, thông báo: "Giá mẫu phải lớn hơn 0." và quay lại bước 1a.3. |
| | 2.1 Nếu quan hệ hợp tác không ở trạng thái `ACTIVE`. Hệ thống thông báo: "Chưa có quan hệ hợp tác đang hoạt động với doanh nghiệp này." và kết thúc use case. |
| | 3.1 Nếu đang có phiên bản `PENDING` (BR-16.6). Hệ thống thông báo: "Đã có phiên bản <số phiên bản> đang chờ xác nhận. Vui lòng thu hồi phiên bản đó để sửa." và kết thúc use case. |
| | 4.1 Nếu tạo phiên bản 1 mà bảng giá mẫu chưa có gói nào. Hệ thống thông báo: "Bảng giá mẫu chưa có gói nào. Vui lòng lập bảng giá mẫu trước." và kết thúc use case. |
| | 6.1 Nếu có gói thiếu đơn giá hoặc đơn giá không lớn hơn 0, hoặc cơ cấu suất vi phạm ràng buộc. Hệ thống đánh dấu gói lỗi, thông báo: "Vui lòng kiểm tra giá và cơ cấu của các gói được đánh dấu." và quay lại bước 5. |
| | 6.2 Nếu ngày áp dụng đề xuất ở quá khứ. Hệ thống thông báo: "Ngày áp dụng không được ở quá khứ." và quay lại bước 5. |
| | 6.3 Nếu từ phiên bản 2 trở đi mà chưa nhập lý do điều chỉnh. Hệ thống thông báo: "Vui lòng nhập lý do điều chỉnh." và quay lại bước 5. |
| | 6.4 Nếu đang có phiên bản `CONFIRMED` chưa tới ngày hiệu lực (BR-16.6). Hệ thống thông báo: "Phiên bản <số phiên bản> đã được xác nhận và có hiệu lực từ <ngày hiệu lực thực tế>. Bạn gửi được phiên bản mới từ ngày đó.", lưu bản nháp và quay lại bước 5. |

**Các trạng thái** (bảng giá)

| Trạng thái | Ý nghĩa |
|---|---|
| `DRAFT` | NCC đang soạn, hoặc đã thu hồi về nháp |
| `PENDING` | Đã gửi, chờ doanh nghiệp xác nhận |
| `CANCELLED` | Bị hủy vì quan hệ hợp tác kết thúc khi phiên bản còn chờ xác nhận (UC-21, Q-66) |

#### UC-17 Xác nhận bảng giá

> Module `contract`. Liên quan: UC-16, UC-27, UC-29, UC-34; Q-18, Q-46, Q-53, Q-55, Q-77; NFR-06, NFR-14.

**Quy trình xác nhận bảng giá**

- B1: Admin doanh nghiệp nhận thông báo có bảng giá mới.
- B2: Admin xem các gói, cơ cấu suất, đơn giá, ngày áp dụng và các điểm khác so với phiên bản đang áp dụng.
- B3: Admin bấm Xác nhận; hoặc Từ chối kèm lý do để hai bên thương lượng lại ngoài hệ thống.
- B4: Hệ thống tính ngày hiệu lực thực tế, chuyển phiên bản sang đã xác nhận, và nếu phiên bản đổi cơ cấu thì cập nhật ngay cơ cấu của các thực đơn tuần đã khởi tạo.
- B5: Đến ngày hiệu lực thực tế, hệ thống tự chuyển phiên bản mới sang đang áp dụng và phiên bản cũ sang đã thay thế.

**Quy tắc nghiệp vụ**

- BR-17.1: Bảng giá chỉ có giá trị khi doanh nghiệp đã xác nhận. Xác nhận bảng giá là xác nhận luôn cơ cấu suất của từng gói (Q-53).
- BR-17.2: Ngày hiệu lực thực tế được tính ngay lúc doanh nghiệp xác nhận: là ngày áp dụng đề xuất nếu doanh nghiệp xác nhận trước ngày đó; nếu xác nhận vào chính ngày đề xuất hoặc muộn hơn thì là ngày hôm sau ngày xác nhận, kể cả với phiên bản chỉ đổi giá. Không áp dụng giá hồi tố (Q-18, Q-77).
- BR-17.3: Phiên bản có đổi cơ cấu chỉ áp dụng cho những ngày chưa mở đặt món. Nếu ngày hiệu lực thực tế đã có ca của hợp đồng mở đặt món, ngày hiệu lực lùi sang ngày đầu tiên mà mọi ca của hợp đồng đều chưa mở (Q-77). Phiên bản chỉ đổi giá không bị ràng buộc này (Q-53).
- BR-17.4: Tại một ngày, mỗi cặp doanh nghiệp và NCC có đúng một phiên bản `ACTIVE`. Lúc 00:00 ngày hiệu lực thực tế, hệ thống tự chuyển phiên bản `CONFIRMED` sang `ACTIVE` và phiên bản đang áp dụng trước đó sang `SUPERSEDED`; tác vụ chạy lại không tạo trùng (NFR-06). Tác vụ này chỉ chuyển trạng thái; giá và cơ cấu của một ngày luôn tra theo ngày phục vụ (Q-77).
- BR-17.5: Khi doanh nghiệp xác nhận phiên bản đổi cơ cấu, hệ thống cập nhật ngay cơ cấu của các thực đơn tuần đã khởi tạo cho các ngày từ ngày hiệu lực thực tế trở đi, rồi gửi cho NCC danh sách ô món cần điền (UC-29, Q-53, Q-55, Q-77).
- BR-17.6: Từ chối bắt buộc nhập lý do. NCC tạo phiên bản mới để gửi lại (UC-16).
- BR-17.7: Giá chỉ hiển thị cho Admin doanh nghiệp và NCC; nhân viên không thấy giá (Q-46).

**Đặc tả use case**

| Use case: UC-17 Xác nhận bảng giá | |
|---|---|
| **Mô tả:** | Chức năng "Xác nhận bảng giá" cho phép doanh nghiệp kiểm tra bảng giá NCC gửi và xác nhận để bảng giá có hiệu lực, hoặc từ chối kèm lý do để thương lượng lại. |
| **Actor:** | Admin doanh nghiệp |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Admin doanh nghiệp.<br>Có phiên bản bảng giá ở trạng thái `PENDING` (UC-16). |
| **Hậu điều kiện:** | Phiên bản chuyển sang `CONFIRMED`; hệ thống tự chuyển phiên bản sang `ACTIVE` vào ngày hiệu lực thực tế và phiên bản cũ sang `SUPERSEDED` (BR-17.4); nếu phiên bản đổi cơ cấu, thực đơn tuần của các ngày từ ngày hiệu lực thực tế được cập nhật ngay khi xác nhận (BR-17.5). Hoặc phiên bản chuyển `REJECTED` kèm lý do. NCC nhận được thông báo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1. Admin doanh nghiệp mở thông báo, hoặc mở mục "Bảng giá" trong "Nhà cung cấp". | 2. Hệ thống hiển thị phiên bản `PENDING`: các gói, cơ cấu suất từng gói, đơn giá, ngày áp dụng đề xuất, ghi chú, lý do điều chỉnh, và các điểm khác so với phiên bản đang áp dụng (so khớp theo cặp mã gói, cơ cấu món; Q-58), kể cả nghĩa của số lượng chọn ở từng nhóm (vd nhóm Tráng miệng đổi từ "Đi kèm" thành "Chọn 1 trong 2"; Q-74). |
| 3. Admin kiểm tra và bấm "Xác nhận". | 4. Hệ thống tính ngày hiệu lực thực tế (BR-17.2, BR-17.3), chuyển phiên bản sang `CONFIRMED`, lưu người và thời điểm xác nhận, cập nhật cơ cấu thực đơn tuần nếu phiên bản đổi cơ cấu (BR-17.5), thông báo cho NCC và hiển thị: "Bảng giá phiên bản <số phiên bản> có hiệu lực từ <ngày hiệu lực thực tế>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 3a.1 Admin bấm "Từ chối" và nhập lý do (vd "Suất thường đề nghị 33.000đ"). | 3a.2 Hệ thống chuyển phiên bản sang `REJECTED` và gửi lý do cho NCC. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3.1 Nếu NCC đã thu hồi phiên bản, phiên bản đã bị hủy vì quan hệ hợp tác kết thúc (Q-66), hoặc một Admin khác đã phản hồi (NFR-14), trước khi Admin phản hồi. Hệ thống thông báo: "Bảng giá không còn chờ xác nhận." và kết thúc use case. |
| | 3a.2.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 3a.1. |

**Các trạng thái** (bảng giá)

| Trạng thái | Ý nghĩa |
|---|---|
| `PENDING` | Đã gửi, chờ doanh nghiệp xác nhận |
| `REJECTED` | Doanh nghiệp từ chối, có lý do |
| `CONFIRMED` | Doanh nghiệp đã xác nhận, chờ đến ngày hiệu lực |
| `ACTIVE` | Đang áp dụng |
| `SUPERSEDED` | Đã bị thay thế bởi phiên bản mới hơn |

#### UC-18 Tạo và gửi hợp đồng

> Module `contract`. Liên quan: UC-14, UC-17, UC-19, UC-21, UC-27; Q-02, Q-10, Q-16, Q-24, Q-31, Q-35, Q-63, Q-66, Q-67, Q-78; NFR-14.

**Quy trình lập hợp đồng**

- B1: NCC chọn doanh nghiệp đối tác và tạo hợp đồng từ mẫu mặc định của nền tảng.
- B2: Hệ thống điền sẵn Phần A từ hồ sơ hai bên và từ hợp đồng gần nhất, lấy địa chỉ công ty làm địa chỉ giao hàng mặc định, và chép Phần B từ mẫu.
- B3: NCC nhập phạm vi phục vụ, địa chỉ giao hàng, thời hạn, thanh toán, số ngày báo trước khi chấm dứt; sửa điều khoản Phần B nếu cần.
- B4: NCC xuất PDF để xem lại.
- B5: NCC gửi email: hệ thống gửi file PDF cho doanh nghiệp và chuyển hợp đồng sang chờ xác nhận.
- B6: Hai bên in và ký bản giấy ngoài hệ thống.

**Quy tắc nghiệp vụ**

- BR-18.1: Chỉ tạo được hợp đồng khi quan hệ hợp tác đang `ACTIVE` và đã có bảng giá `CONFIRMED` hoặc `ACTIVE` (Q-66, G-12).
- BR-18.2: Mỗi cặp doanh nghiệp và NCC có tối đa 1 hợp đồng hiệu lực tại một thời điểm, và thời hạn các hợp đồng chưa kết thúc của cùng cặp không được giao nhau. NCC lập và gửi được hợp đồng kế tiếp khi hợp đồng cũ còn hiệu lực (`ACTIVE` hoặc `TERMINATING`), miễn ngày bắt đầu của hợp đồng mới sau ngày kết thúc (hoặc ngày chấm dứt) của hợp đồng cũ. Mỗi cặp chỉ có 1 hợp đồng đang soạn hoặc chờ xác nhận, tức ở `DRAFT`, `SENT` hoặc `REJECTED` (Q-10, Q-67, G-12, Q-78).
- BR-18.3: Hợp đồng gồm Phần A (dữ liệu có cấu trúc, dùng để vận hành) và Phần B (điều khoản văn bản lấy từ mẫu, sửa được trong hợp đồng này) (Q-02). Giai đoạn 1 chỉ dùng mẫu mặc định của nền tảng; lưu mẫu riêng của NCC thuộc giai đoạn 2 (ADR-006). Phần B là văn bản tĩnh, được chép vào hợp đồng khi tạo và không có trường trộn; số liệu vận hành chỉ nằm ở Phần A, Phần B dẫn chiếu "theo Phần A". Sửa mẫu không làm thay đổi hợp đồng đã tạo (Q-78).
- BR-18.4: Hợp đồng không ghi đơn giá. Phần A chỉ ghi câu tham chiếu cố định: "Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ" (Q-02).
- BR-18.5: Địa chỉ giao hàng mặc định là địa chỉ công ty, sửa được, gồm tên điểm nhận, số nhà và đường, Phường/Xã, Tỉnh/Thành phố, người nhận hàng và số điện thoại (bắt buộc), ghi chú giao hàng (tùy chọn). Nếu Phường/Xã nằm ngoài khu vực giao của NCC, hệ thống cảnh báo nhưng không chặn. Hợp đồng lưu bản sao địa chỉ tại thời điểm tạo (Q-16).
- BR-18.6: Thanh toán gồm chu kỳ (Ngày, Tuần, Tháng, Quý) và hạn thanh toán (số ngày sau khi kỳ kết thúc; chu kỳ Ngày thì trả khi nhận hàng) (Q-24). Hợp đồng không ghi phương thức và tài khoản nhận tiền; NCC khai các phương thức thanh toán ở UC-22 (BR-22.12), để hai bên đổi cách trả linh động, vd khi ngân hàng bị lỗi (Q-87).
- BR-18.7: Phạm vi gồm các dòng theo từng loại bữa (chọn từ danh mục), mỗi dòng có các ngày phục vụ trong tuần và số suất dự kiến mỗi ngày (tối thiểu và tối đa), cùng đối tượng phục vụ; vd bữa Trưa từ Thứ Hai đến Thứ Bảy, bữa Tối từ Thứ Hai đến Thứ Sáu (Q-78). Số suất dự kiến chỉ là thông tin tham khảo; hệ thống không chặn, không cảnh báo và không tính tiền theo con số này (Q-35). Ca ăn chỉ được tạo cho loại bữa có trong phạm vi (Q-31).
- BR-18.8: Ngày kết thúc phải sau ngày bắt đầu. Nên đặt ngày bắt đầu sớm hơn ngày phục vụ đầu tiên khoảng 1 tuần để kịp thiết lập thực đơn.
- BR-18.9: Số hợp đồng do hệ thống sinh theo dạng HĐ-năm-số thứ tự (vd HĐ-2026-0015), theo dãy riêng của từng NCC và năm lập; số được cấp khi tạo bản nháp và không tái sử dụng, kể cả khi hợp đồng bị hủy (Q-78). File PDF gồm Phần A và Phần B, không in bảng giá.
- BR-18.10: Bên B ghi bếp phục vụ; giai đoạn 1 là bếp duy nhất của NCC (B01) (Q-63). Hợp đồng kế tiếp có khung thực đơn riêng; chép khung từ hợp đồng cũ thuộc giai đoạn 2 (Q-67).
- BR-18.11: Nội dung NCC nhập khi lập hợp đồng: phạm vi (BR-18.7), địa chỉ giao hàng (BR-18.5), thời hạn (ngày bắt đầu, ngày kết thúc), thanh toán (BR-18.6), số ngày báo trước khi chấm dứt; sửa điều khoản Phần B nếu cần.
- BR-18.12: NCC thu hồi được hợp đồng `SENT` về `DRAFT` khi doanh nghiệp chưa phản hồi; hệ thống báo cho doanh nghiệp, file PDF đã gửi không còn giá trị. NCC hủy được hợp đồng `DRAFT` hoặc `REJECTED`, kèm lý do; hợp đồng chuyển `CANCELLED` (Q-78).
- BR-18.13: Phần A: tên pháp lý, mã số thuế và địa chỉ của hai bên lấy từ hồ sơ. Người đại diện, chức vụ của hai bên do NCC nhập; hệ thống điền sẵn từ hợp đồng gần nhất của cặp hai bên. NCC sửa được trước khi gửi, và hợp đồng lưu các giá trị này (Q-78, Q-87).
- BR-18.14: Khi gửi, ngày bắt đầu không được ở quá khứ. Nếu bảng giá chưa có hiệu lực tại ngày bắt đầu, hệ thống cảnh báo nhưng không chặn; những ngày chưa có giá thì thực đơn phục vụ không xuất hiện (BR-29.12), nên không phát sinh đặt món (Q-78).

**Đặc tả use case**

| Use case: UC-18 Tạo và gửi hợp đồng | |
|---|---|
| **Mô tả:** | Chức năng "Tạo và gửi hợp đồng" cho phép NCC lập hợp đồng cung cấp suất ăn với doanh nghiệp từ mẫu có sẵn, xuất file PDF và gửi email cho doanh nghiệp để ký và xác nhận. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC. |
| **Hậu điều kiện:** | Hợp đồng ở trạng thái `SENT`; Admin doanh nghiệp nhận được email kèm file PDF và thông báo trong hệ thống. Với luồng thu hồi: hợp đồng về `DRAFT`. Với luồng hủy: hợp đồng ở `CANCELLED`. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC chọn doanh nghiệp đối tác và bấm "Tạo hợp đồng". | 2. Hệ thống kiểm tra điều kiện lập hợp đồng và hiển thị danh sách mẫu mặc định của nền tảng. |
| 3. NCC chọn một mẫu. | 4. Hệ thống tạo hợp đồng ở trạng thái `DRAFT`, sinh số hợp đồng (BR-18.9), điền Phần A từ hồ sơ hai bên và từ hợp đồng gần nhất (BR-18.13), điền địa chỉ giao hàng bằng địa chỉ công ty, và chép Phần B từ mẫu. |
| 5. NCC nhập phạm vi, địa chỉ giao hàng, thời hạn và thanh toán (BR-18.11), rồi bấm "Lưu". | 6. Hệ thống kiểm tra dữ liệu. Nếu Phường/Xã giao hàng nằm ngoài khu vực giao, hệ thống hiển thị cảnh báo: "Địa chỉ giao nằm ngoài khu vực giao đã khai báo." (không chặn). Nếu bảng giá chưa có hiệu lực tại ngày bắt đầu, hệ thống hiển thị cảnh báo: "Bảng giá có hiệu lực từ <ngày hiệu lực>, sau ngày bắt đầu hợp đồng." (không chặn). Hệ thống lưu hợp đồng. |
| 7. NCC bấm "Xuất PDF". | 8. Hệ thống tạo file PDF gồm Phần A và Phần B, hiển thị bản xem trước. |
| 9. NCC bấm "Gửi email". | 10. Hệ thống chuyển hợp đồng sang `SENT`, gửi email kèm file PDF cho Admin doanh nghiệp, gửi thông báo trong hệ thống và hiển thị: "Đã gửi hợp đồng <số hợp đồng>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 1a.1 NCC mở một hợp đồng `REJECTED`, xem lý do từ chối. | 1a.2 Hệ thống mở hợp đồng ở chế độ sửa và quay lại bước 5; sau bước 10, hợp đồng trở lại `SENT`. |
| 1b.1 NCC mở một hợp đồng `SENT` mà doanh nghiệp chưa phản hồi và bấm "Thu hồi". | 1b.2 Hệ thống chuyển hợp đồng về `DRAFT`, đánh dấu file PDF đã gửi không còn giá trị, thông báo cho Admin doanh nghiệp và quay lại bước 5. |
| 1c.1 NCC mở một hợp đồng `DRAFT` hoặc `REJECTED`, bấm "Hủy hợp đồng" và nhập lý do. | 1c.2 Hệ thống chuyển hợp đồng sang `CANCELLED`, thông báo cho Admin doanh nghiệp nếu hợp đồng đã từng được gửi, và hiển thị: "Đã hủy hợp đồng <số hợp đồng>." Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 1b.2.1 Nếu doanh nghiệp đã phản hồi trước khi NCC thu hồi (NFR-14). Hệ thống thông báo: "Trạng thái đã thay đổi, vui lòng tải lại." và kết thúc use case. |
| | 1c.2.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do hủy." và quay lại bước 1c.1. |
| | 2.1 Nếu quan hệ hợp tác không `ACTIVE`, hoặc chưa có bảng giá đã được xác nhận. Hệ thống thông báo: "Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh nghiệp xác nhận trước khi tạo hợp đồng." và kết thúc use case. |
| | 2.2 Nếu đã có hợp đồng đang soạn hoặc đang chờ xác nhận với doanh nghiệp này. Hệ thống thông báo: "Đã có hợp đồng đang soạn hoặc chờ xác nhận với doanh nghiệp này." và kết thúc use case. |
| | 6.1 Nếu thiếu trường bắt buộc của Phần A, hoặc ngày kết thúc không sau ngày bắt đầu. Hệ thống đánh dấu trường lỗi, thông báo: "Vui lòng kiểm tra lại các trường được đánh dấu." và quay lại bước 5. |
| | 6.2 Nếu thời hạn giao với thời hạn của một hợp đồng chưa kết thúc khác giữa hai bên. Hệ thống thông báo: "Thời hạn giao với <số hợp đồng> (từ <ngày bắt đầu> đến <ngày phục vụ cuối>). Ngày bắt đầu phải sau <ngày phục vụ cuối>." và quay lại bước 5. |
| | 10.1 Nếu ngày bắt đầu đã ở quá khứ (BR-18.14). Hệ thống thông báo: "Ngày bắt đầu không được ở quá khứ." và quay lại bước 5. |

**Các trạng thái** (hợp đồng)

| Trạng thái | Ý nghĩa |
|---|---|
| `DRAFT` | NCC đang soạn, hoặc đã thu hồi về nháp |
| `SENT` | Đã gửi, chờ doanh nghiệp xác nhận |
| `REJECTED` | Doanh nghiệp từ chối, kèm lý do; NCC sửa rồi gửi lại |
| `CANCELLED` | NCC hủy bản nháp hoặc hợp đồng bị từ chối, kèm lý do (Q-78) |

#### UC-19 Xác nhận hợp đồng

> Module `contract`. Liên quan: UC-18, UC-21, UC-26 đến UC-34; Q-09, Q-10, Q-16, Q-67, Q-68; NFR-06, NFR-14.

**Quy trình xác nhận hợp đồng**

- B1: Admin doanh nghiệp nhận email kèm file PDF hợp đồng.
- B2: Hai bên in và ký bản giấy ngoài hệ thống.
- B3: Admin mở hợp đồng trên hệ thống, kiểm tra lại nội dung, nhất là địa chỉ giao hàng, phạm vi, thời hạn và thanh toán.
- B4: Admin bấm Xác nhận và đính kèm bản scan đã ký (không bắt buộc); hoặc Từ chối kèm lý do.
- B5: Hệ thống chuyển hợp đồng sang chờ hiệu lực, hoặc hiệu lực ngay nếu đã tới ngày bắt đầu.
- B6: Đến 00:00 ngày bắt đầu, hệ thống tự chuyển hợp đồng sang hiệu lực.

**Quy tắc nghiệp vụ**

- BR-19.1: Hợp đồng chỉ chuyển sang hiệu lực khi doanh nghiệp xác nhận trên hệ thống.
- BR-19.2: Bản scan đã ký là tùy chọn. Bản scan là bằng chứng, không thay cho chữ ký số (chữ ký số nằm ngoài phạm vi giai đoạn 1). File tối đa 5 MB, loại PDF, JPG, PNG (G-06).
- BR-19.3: Xác nhận khi ngày bắt đầu còn ở tương lai thì hợp đồng chuyển `CONFIRMED`, rồi tự chuyển `ACTIVE` lúc 00:00 ngày bắt đầu. Xác nhận khi đã tới ngày bắt đầu thì chuyển `ACTIVE` ngay. Khi chuyển `ACTIVE`, hệ thống thông báo cho hai bên. Việc chuyển trạng thái theo lịch chạy lại không tạo trùng (NFR-06).
- BR-19.4: Từ khi hợp đồng được xác nhận (`CONFIRMED`, `ACTIVE` hoặc `TERMINATING`), NCC thiết lập được khung thực đơn và thực đơn tuần cho những ngày trong thời hạn. Đặt món và đơn hàng chỉ phát sinh cho ngày phục vụ nằm trong thời hạn hợp đồng; ca của ngày phục vụ đầu tiên mở đặt món theo giờ của ca dù hợp đồng còn `CONFIRMED` (Q-09, sửa bởi Q-67).
- BR-19.5: Từ chối bắt buộc nhập lý do; NCC sửa và gửi lại (UC-18).
- BR-19.6: Doanh nghiệp xác nhận được hợp đồng kế tiếp khi hợp đồng cũ còn hiệu lực, vì thời hạn hai hợp đồng không giao nhau (Q-67).
- BR-19.7: Hợp đồng `CONFIRMED` hủy được theo thỏa thuận trước ngày bắt đầu và chuyển `CANCELLED` (UC-21, Q-68).
- BR-19.8: Không xác nhận được hợp đồng đã quá ngày kết thúc; NCC phải lập lại (G-22).

**Đặc tả use case**

| Use case: UC-19 Xác nhận hợp đồng | |
|---|---|
| **Mô tả:** | Chức năng "Xác nhận hợp đồng" cho phép doanh nghiệp xác nhận hợp đồng NCC đã gửi, kèm bản scan đã ký, để hợp đồng có hiệu lực trên hệ thống; hoặc từ chối kèm lý do để NCC sửa lại. |
| **Actor:** | Admin doanh nghiệp |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Admin doanh nghiệp.<br>Có hợp đồng ở trạng thái `SENT` (UC-18). |
| **Hậu điều kiện:** | Hợp đồng chuyển `CONFIRMED` và hệ thống tự chuyển `ACTIVE` lúc 00:00 ngày bắt đầu (BR-19.3), hoặc chuyển `ACTIVE` ngay; hoặc chuyển `REJECTED` kèm lý do. NCC nhận được thông báo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1. Admin doanh nghiệp mở thông báo, hoặc mở "Hợp đồng". | 2. Hệ thống hiển thị hợp đồng `SENT`: Phần A, Phần B và nút tải file PDF. |
| 3. Admin kiểm tra nội dung, tải lên bản scan đã ký (tùy chọn) và bấm "Xác nhận hợp đồng". | 4. Hệ thống kiểm tra file và thời hạn hợp đồng, lưu bản scan, người và thời điểm xác nhận. |
| | 5. Vì ngày bắt đầu còn ở tương lai, hệ thống chuyển hợp đồng sang `CONFIRMED`, thông báo cho NCC và hiển thị: "Hợp đồng <số hợp đồng> đã được xác nhận, hiệu lực từ <ngày bắt đầu>." NCC nhận thông báo kèm câu "Bạn có thể thiết lập khung thực đơn ngay." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 3a.1 Admin bấm "Từ chối" và nhập lý do. | 3a.2 Hệ thống chuyển hợp đồng sang `REJECTED` và gửi lý do cho NCC. Kết thúc use case. |
| | 5a.1 Nếu ngày bắt đầu là hôm nay hoặc đã qua, hệ thống chuyển hợp đồng sang `ACTIVE` ngay và thông báo cho hai bên. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3.1 Nếu NCC đã thu hồi hoặc hủy hợp đồng, hoặc một Admin khác đã phản hồi, trước khi Admin phản hồi (NFR-14). Hệ thống thông báo: "Hợp đồng không còn chờ xác nhận." và kết thúc use case. |
| | 4.1 Nếu file scan sai loại hoặc quá dung lượng. Hệ thống thông báo: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." và quay lại bước 3. |
| | 4.2 Nếu ngày kết thúc của hợp đồng đã qua. Hệ thống thông báo: "Hợp đồng đã quá ngày kết thúc. Vui lòng đề nghị nhà cung cấp lập lại." và kết thúc use case. |
| | 3a.2.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 3a.1. |

**Các trạng thái** (hợp đồng)

| Trạng thái | Ý nghĩa |
|---|---|
| `SENT` | Đã gửi, chờ doanh nghiệp xác nhận |
| `REJECTED` | Doanh nghiệp từ chối, kèm lý do |
| `CONFIRMED` | Doanh nghiệp đã xác nhận, chưa tới ngày bắt đầu (chờ hiệu lực); NCC thiết lập được khung và thực đơn tuần (Q-67) |
| `ACTIVE` | Hiệu lực |

### 3.5. Chuẩn bị vận hành

#### UC-04 Quản lý nhân viên doanh nghiệp

> Module `account`. Liên quan: UC-01, UC-03, UC-32; Q-33, Q-34, Q-45, Q-62, Q-64, Q-72, Q-79; ADR-006; NFR-14.

**Quy trình quản lý nhân viên**

- B1: Admin doanh nghiệp mở danh sách nhân viên.
- B2: Admin thêm từng nhân viên.
- B3: Hệ thống kiểm tra dữ liệu, tạo tài khoản nhân viên và gửi email đặt mật khẩu.
- B4: Admin sửa thông tin nhân viên, nâng hoặc hạ quyền Admin khi cần.
- B5: Khi nhân viên nghỉ việc, Admin vô hiệu hóa tài khoản (không xóa) để giữ lịch sử. Khi nhân viên quay lại làm việc, Admin kích hoạt lại tài khoản cũ.

**Quy tắc nghiệp vụ**

- BR-04.1: Mã nhân viên là duy nhất trong một doanh nghiệp, tính cả nhân viên đã bị vô hiệu hóa (Q-79). Email là duy nhất trên toàn nền tảng, tính cả tài khoản bị vô hiệu hóa, và không đổi được (Q-45, Q-72).
- BR-04.2: Ở giai đoạn 1 email là bắt buộc: nhân viên nhận email đặt mật khẩu, rồi tự đăng nhập và đặt món. Nhân viên không có email và đặt hộ thuộc giai đoạn 2 (Q-34, ADR-006).
- BR-04.3: Import file Excel nhân viên thuộc giai đoạn 2 (ADR-006).
- BR-04.4: Doanh nghiệp luôn phải còn ít nhất 1 Admin đang hoạt động. Hệ thống không cho hạ quyền hay vô hiệu hóa Admin cuối cùng (Q-33). Khi đổi quyền hoặc vô hiệu hóa tài khoản, hệ thống khóa bản ghi doanh nghiệp trước khi đếm số Admin còn hoạt động, để hai thao tác đồng thời không làm doanh nghiệp mất hết Admin (NFR-14). Admin đồng thời là nhân viên.
- BR-04.5: Giai đoạn 1 không có vai trò Trưởng bộ phận (Q-50, giai đoạn 2).
- BR-04.6: Không còn áp dụng ở giai đoạn 1, vì mọi nhân viên đều có email và tài khoản (ADR-006).
- BR-04.7: Nhân viên nghỉ việc thì bị vô hiệu hóa, không xóa, để giữ lịch sử đặt món. Các lượt đặt `PLACED` của những ca chưa đóng bị hủy (G-15).
- BR-04.8: Mã nhân viên tạm (vd của nhân viên thử việc) sửa thành mã chính thức được; lịch sử đặt món giữ nguyên.
- BR-04.9: Link đặt mật khẩu có hiệu lực 24 giờ và gửi lại được (G-02).
- BR-04.10: Hồ sơ nhân viên của Admin đăng ký được tạo khi kích hoạt doanh nghiệp với mã NV tạm `ADMIN-01` và phòng ban "Chưa phân loại" (UC-01); Admin sửa như mọi nhân viên (BR-04.8) (Q-62).
- BR-04.11: Nâng hoặc hạ quyền Admin và vô hiệu hóa tài khoản có hiệu lực ngay, kể cả với phiên đang mở (Q-64).
- BR-04.12: Nhân viên muốn dùng email khác thì Admin vô hiệu hóa tài khoản cũ và tạo tài khoản mới với email mới (Q-72).
- BR-04.13: Tài khoản `DISABLED` được kích hoạt lại khi nhân viên quay lại làm việc: tài khoản chuyển `ACTIVE`, hệ thống gửi email đặt mật khẩu mới (BR-04.9); lịch sử đặt món giữ nguyên (Q-79).

**Đặc tả use case**

| Use case: UC-04 Quản lý nhân viên doanh nghiệp | |
|---|---|
| **Mô tả:** | Chức năng "Quản lý nhân viên doanh nghiệp" cho phép Admin doanh nghiệp tạo tài khoản nhân viên (từng người), phân quyền Admin, vô hiệu hóa khi nhân viên nghỉ việc và kích hoạt lại khi nhân viên quay lại. |
| **Actor:** | Admin doanh nghiệp |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Admin doanh nghiệp. |
| **Hậu điều kiện:** | Tài khoản nhân viên được tạo hoặc cập nhật; nhân viên mới nhận được email đặt mật khẩu. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1. Admin chọn "Nhân viên". | 2. Hệ thống hiển thị danh sách nhân viên (mã NV, họ tên, phòng ban, email, vai trò, trạng thái), lọc được theo phòng ban. |
| 3. Admin bấm "Thêm nhân viên", nhập mã NV, họ tên, phòng ban, email, số điện thoại, rồi bấm "Lưu". | 4. Hệ thống kiểm tra các trường bắt buộc, mã NV chưa trùng trong doanh nghiệp và email chưa được dùng trên nền tảng. |
| | 5. Hệ thống tạo hồ sơ nhân viên với vai trò Nhân viên. Hệ thống tạo tài khoản `PENDING_ACTIVATION` và gửi email đặt mật khẩu. Hệ thống thông báo: "Đã thêm nhân viên <họ tên> (<mã NV>)." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 3a.1 Admin chọn một nhân viên, sửa thông tin (kể cả đổi mã NV tạm sang mã chính thức), rồi bấm "Lưu". | 3a.2 Hệ thống kiểm tra như bước 4 và lưu thay đổi; lịch sử đặt món giữ nguyên. Kết thúc use case. |
| 3b.1 Admin chọn một nhân viên, bấm "Phân quyền", nâng lên Admin hoặc hạ quyền Admin. | 3b.2 Hệ thống kiểm tra điều kiện, cập nhật quyền (có hiệu lực ngay) và gửi thông báo cho nhân viên đó. Kết thúc use case. |
| 3c.1 Admin chọn một nhân viên, bấm "Vô hiệu hóa" và xác nhận. | 3c.2 Hệ thống kiểm tra điều kiện, chuyển tài khoản sang `DISABLED` (thu hồi phiên đang mở), hủy các lượt đặt `PLACED` của những ca chưa đóng, và giữ lịch sử đặt món. Kết thúc use case. |
| 3d.1 Admin chọn một nhân viên `DISABLED`, bấm "Kích hoạt lại" và xác nhận. | 3d.2 Hệ thống chuyển tài khoản sang `ACTIVE`, gửi email đặt mật khẩu mới và thông báo: "Đã kích hoạt lại tài khoản <họ tên> (<mã NV>)." Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3b.2.1 Nếu thao tác hạ quyền Admin cuối cùng. Hệ thống thông báo: "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động." và kết thúc use case. |
| | 3c.2.1 Nếu nhân viên là Admin cuối cùng. Hệ thống thông báo: "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động." và kết thúc use case. |
| | 4.1 Nếu thiếu trường bắt buộc, mã NV đã tồn tại trong doanh nghiệp, hoặc email đã được sử dụng trên nền tảng. Hệ thống thông báo: "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng." và quay lại bước 3. |

**Các trạng thái** (tài khoản nhân viên, G-01)

| Trạng thái | Ý nghĩa |
|---|---|
| `PENDING_ACTIVATION` | Đã tạo, nhân viên chưa đặt mật khẩu |
| `ACTIVE` | Đang làm việc, đăng nhập được |
| `DISABLED` | Đã nghỉ việc, không đăng nhập được, lịch sử vẫn giữ; Admin kích hoạt lại được (Q-79) |

#### UC-26 Thiết lập ca ăn

> Module `menu`. Liên quan: UC-18, UC-19, UC-27, UC-29, UC-34; Q-09, Q-31, Q-49, Q-52, Q-67, Q-80; NFR-07, NFR-08.

**Quy trình thiết lập ca ăn**

- B1: NCC chọn hợp đồng đã được doanh nghiệp xác nhận và mở khung thực đơn.
- B2: NCC thêm ca: chọn loại bữa trong phạm vi hợp đồng.
- B3: Hệ thống điền giờ mẫu theo loại bữa; NCC chỉnh giờ mở đặt món, giờ đóng đặt món và giờ giao dự kiến.
- B4: Hệ thống kiểm tra và lưu ca.

**Quy tắc nghiệp vụ**

- BR-26.1: Chỉ thiết lập ca khi hợp đồng đã được doanh nghiệp xác nhận: `CONFIRMED`, `ACTIVE` hoặc `TERMINATING` (Q-09, sửa bởi Q-67). Khung thực đơn là riêng cho từng hợp đồng; chép khung từ hợp đồng cũ sang hợp đồng kế tiếp thuộc giai đoạn 2.
- BR-26.2: Loại bữa chọn từ danh mục hệ thống (Sáng, Trưa, Chiều, Tối) và phải nằm trong phạm vi hợp đồng (Q-31). Mỗi hợp đồng có tối đa 1 ca cho mỗi loại bữa (G-13).
- BR-26.3: Giờ mở đặt món tính theo ngày tương đối với ngày phục vụ D (vd 14:00 ngày D-1). Giờ mở phải trước giờ đóng, và giờ đóng phải trước giờ giao dự kiến. Giờ giao dự kiến nằm trong ngày D; giờ mở và giờ đóng nằm trong khoảng từ 00:00 ngày D-1 tới trước giờ giao. Bữa giao sau nửa đêm được khai là bữa của ngày hôm sau (Q-80).
- BR-26.4: Ca không khai ngày phục vụ. Ngày phục vụ của ca là hợp các ngày áp dụng của các thực đơn phục vụ trong ca; ngày không có thực đơn phục vụ nào thì ca không mở đặt món (Q-52).
- BR-26.5: Giờ mở và đóng đặt món không nằm trong hợp đồng, để NCC tùy biến theo từng ca.
- BR-26.6: Mọi mốc giờ tính theo múi giờ Asia/Ho_Chi_Minh và được kiểm tra phía server (NFR-07, NFR-08).
- BR-26.7: Hạn chót lập đơn bổ sung (60 phút trước giờ giao, Q-49) dùng ở giai đoạn 2 (UC-36).
- BR-26.8: Sửa ca không làm thay đổi các tuần đã khởi tạo. Muốn áp dụng cho các tuần đó thì dùng "Cập nhật cấu hình mới nhất" trên thực đơn tuần, chỉ cho các ngày chưa mở đặt món (UC-29).
- BR-26.9: Ca chưa có trong thực đơn tuần nào đã khởi tạo thì xóa được, cùng các thực đơn phục vụ của ca; ca đã có thì không xóa được. Ngừng một ca từ một ngày nhất định đi cùng phụ lục thu hẹp phạm vi, thuộc giai đoạn 2 (Q-80).
- BR-26.10: Giờ mở, giờ đóng và giờ giao mẫu của từng loại bữa nằm trong dữ liệu khởi tạo của danh mục loại bữa. Quản trị sửa giờ mẫu qua quản lý danh mục hệ thống (UC-09) ở giai đoạn 2 (Q-80).

**Đặc tả use case**

| Use case: UC-26 Thiết lập ca ăn | |
|---|---|
| **Mô tả:** | Chức năng "Thiết lập ca ăn" cho phép NCC cấu hình các ca phục vụ của một hợp đồng (loại bữa, giờ mở và đóng đặt món, giờ giao dự kiến), làm khung thời gian cho việc đặt món và chốt đơn. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>Hợp đồng giữa doanh nghiệp và NCC đã được xác nhận (Chờ hiệu lực, Hiệu lực hoặc Sắp chấm dứt) (UC-19). |
| **Hậu điều kiện:** | Ca được lưu trong khung thực đơn của hợp đồng. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC chọn hợp đồng, mở "Khung thực đơn" rồi chọn "Ca ăn". | 2. Hệ thống hiển thị danh sách ca của hợp đồng. |
| 3. NCC bấm "Thêm ca" và chọn loại bữa. | 4. Hệ thống chỉ cho chọn loại bữa trong phạm vi hợp đồng, và điền giờ mẫu theo loại bữa (BR-26.10; vd Trưa: mở 14:00 ngày D-1, đóng 09:00 ngày D, giao 11:15). |
| 5. NCC chỉnh giờ mở đặt món, giờ đóng đặt món, giờ giao dự kiến, rồi bấm "Lưu". | 6. Hệ thống kiểm tra thứ tự các mốc giờ, lưu ca và thông báo: "Đã lưu ca <loại bữa>. Ca chưa có thực đơn phục vụ nên chưa mở đặt món." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 3a.1 NCC chọn một ca có sẵn, sửa giờ, rồi bấm "Lưu". | 3a.2 Hệ thống kiểm tra như bước 6 và lưu. Các tuần đã khởi tạo không đổi cho tới khi NCC dùng "Cập nhật cấu hình mới nhất" (UC-29). Kết thúc use case. |
| 3b.1 NCC chọn một ca và bấm "Xóa". | 3b.2 Hệ thống kiểm tra ca chưa có trong thực đơn tuần nào đã khởi tạo (BR-26.9), xóa ca cùng các thực đơn phục vụ của ca và quay lại bước 2. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3b.2.1 Nếu ca đã có trong thực đơn tuần đã khởi tạo. Hệ thống thông báo: "Ca đã được dùng trong thực đơn tuần nên không xóa được." và kết thúc use case. |
| | 4.1 Nếu loại bữa đã có ca trong hợp đồng. Hệ thống thông báo: "Hợp đồng đã có ca cho loại bữa này." và quay lại bước 3. |
| | 6.1 Nếu các mốc giờ sai thứ tự. Hệ thống thông báo: "Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao." và quay lại bước 5. |
| | 6.2 Nếu giờ giao không nằm trong ngày phục vụ, hoặc giờ mở sớm hơn 00:00 ngày D-1 (BR-26.3). Hệ thống thông báo: "Giờ giao phải nằm trong ngày phục vụ; giờ mở và giờ đóng đặt món phải từ 00:00 ngày hôm trước tới trước giờ giao." và quay lại bước 5. |

#### UC-27 Thiết lập thực đơn phục vụ

> Module `menu`. Liên quan: UC-17, UC-25, UC-26, UC-28, UC-29; Q-21, Q-41, Q-52, Q-53, Q-55, Q-67, Q-77, Q-78, Q-80.

**Quy trình thiết lập thực đơn phục vụ**

- B1: NCC mở một ca của hợp đồng và thêm thực đơn phục vụ.
- B2: NCC chọn một mã gói trong bảng giá đã xác nhận của hợp đồng và đặt tên thực đơn phục vụ.
- B3: NCC chọn các ngày áp dụng trong tuần.
- B4: Với từng cơ cấu món trong cơ cấu suất của gói, NCC chọn món mặc định (tùy chọn).
- B5: Hệ thống kiểm tra, lưu và cập nhật ngày phục vụ của ca.

**Quy tắc nghiệp vụ**

- BR-27.1: Mỗi thực đơn phục vụ gắn với đúng một mã gói có trong bảng giá `CONFIRMED` hoặc `ACTIVE` của hợp đồng. Thực đơn phục vụ lưu mã gói, không lưu gói của một phiên bản; giá và cơ cấu không nhập tay mà tra theo mã gói và ngày phục vụ (Q-77).
- BR-27.2: Thực đơn phục vụ dùng cơ cấu suất của gói (phần, nhóm món, loại món, số lượng chọn, cơ cấu món); không khai lại cơ cấu (Q-53, Q-58).
- BR-27.3: Ngày áp dụng phải nằm trong các ngày phục vụ của dòng phạm vi hợp đồng ứng với loại bữa của ca (Q-78); hệ thống không cho chọn ngày ngoài phạm vi (Q-41, Q-52).
- BR-27.4: Trong một ca, mỗi gói chỉ gắn với một thực đơn phục vụ. Nhiều thực đơn phục vụ được trùng ngày áp dụng; khi đó nhân viên chọn giữa các gói.
- BR-27.5: Món mặc định là tùy chọn, phải là món `ACTIVE` thuộc nhóm món của dòng (cơ cấu món) đó. Món mặc định được điền sẵn khi khởi tạo thực đơn tuần, và được dùng để lấp ô còn trống lúc mở đặt món (Q-55). Món mặc định đã ngừng sử dụng bị bỏ qua ở cả hai việc này (Q-80).
- BR-27.6: Chỉ thiết lập khi hợp đồng đã được doanh nghiệp xác nhận: `CONFIRMED`, `ACTIVE` hoặc `TERMINATING` (Q-09, sửa bởi Q-67).
- BR-27.7: Thực đơn phục vụ chỉ xuất hiện ở những ngày mà phiên bản bảng giá áp dụng vào ngày đó có gói của nó (BR-29.12). Khi NCC chọn một gói chỉ có ở phiên bản chưa tới ngày hiệu lực, màn hình ghi "Gói có hiệu lực từ <ngày>" (Q-80).

**Đặc tả use case**

| Use case: UC-27 Thiết lập thực đơn phục vụ | |
|---|---|
| **Mô tả:** | Chức năng "Thiết lập thực đơn phục vụ" cho phép NCC gắn các gói suất trong bảng giá đã xác nhận vào một ca, chọn ngày áp dụng trong tuần và món mặc định cho từng cơ cấu món, làm khung để khởi tạo thực đơn tuần. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>Hợp đồng giữa doanh nghiệp và NCC đã được xác nhận (Chờ hiệu lực, Hiệu lực hoặc Sắp chấm dứt); bảng giá đã xác nhận luôn có vì là điều kiện lập hợp đồng (BR-18.1).<br>Hợp đồng đã có ca (UC-26). |
| **Hậu điều kiện:** | Thực đơn phục vụ được lưu trong ca; ngày phục vụ của ca được cập nhật. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC mở một ca (vd ca Trưa) và bấm "Thêm thực đơn phục vụ". | 2. Hệ thống hiển thị các gói trong bảng giá `ACTIVE` và `CONFIRMED` của hợp đồng (mã gói, tên gói, giá hiện hành; gói chỉ có ở phiên bản chưa tới ngày hiệu lực thì ghi "Gói có hiệu lực từ <ngày>", BR-27.7), ẩn các gói đã gắn trong ca. |
| 3. NCC chọn một gói, nhập tên thực đơn phục vụ (vd Suất thường) và chọn các ngày áp dụng trong tuần. | 4. Hệ thống chỉ cho chọn những ngày thuộc dòng phạm vi hợp đồng của loại bữa của ca (BR-27.3), rồi hiển thị cơ cấu suất của gói theo dạng cây gồm phần, nhóm món và cơ cấu món. |
| 5. Với từng cơ cấu món, NCC chọn món mặc định (tùy chọn), rồi bấm "Lưu". | 6. Hệ thống chỉ liệt kê món `ACTIVE` thuộc nhóm món của dòng; kiểm tra dữ liệu, lưu thực đơn phục vụ và cập nhật ngày phục vụ của ca (vd từ Thứ Hai đến Thứ Bảy). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 3a.1 NCC chọn một thực đơn phục vụ có sẵn để sửa ngày áp dụng hoặc món mặc định, hoặc bấm "Xóa". | 3a.2 Hệ thống lưu thay đổi. Thay đổi áp dụng cho các tuần khởi tạo sau, hoặc cho các tuần đã khởi tạo khi NCC dùng "Cập nhật cấu hình mới nhất" (UC-29). Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 2.1 Nếu mọi gói đều đã được gắn trong ca. Hệ thống thông báo: "Tất cả các gói đã có thực đơn phục vụ trong ca này." và kết thúc use case. |
| | 6.1 Nếu chưa chọn ngày áp dụng nào. Hệ thống thông báo: "Vui lòng chọn ít nhất một ngày áp dụng." và quay lại bước 3. |

#### UC-29 Lập và công bố thực đơn tuần

> Module `menu`. Liên quan: UC-17, UC-25, UC-26, UC-27, UC-32; Q-12, Q-21, Q-38, Q-53, Q-55, Q-67, Q-73, Q-74, Q-77, Q-80; NFR-06.

**Quy trình lập thực đơn tuần**

- B1: NCC chọn hợp đồng và tuần, rồi khởi tạo thực đơn tuần: hệ thống chép ca và thực đơn phục vụ từ khung, lấy cơ cấu suất theo phiên bản bảng giá của từng ngày và điền sẵn món mặc định.
- B2: NCC điền hoặc đổi món cho từng ô (mỗi ô là một cơ cấu món), chỉ chọn được món thuộc nhóm món của dòng.
- B3: NCC công bố thực đơn khi mọi ô đã có món, chậm nhất 17:00 Thứ Sáu tuần trước.
- B4: Sau khi công bố, NCC vẫn sửa món được cho những ngày chưa tới giờ mở đặt món.

**Quy tắc nghiệp vụ**

- BR-29.1: Chỉ khởi tạo cho hợp đồng đã được doanh nghiệp xác nhận (`CONFIRMED`, `ACTIVE` hoặc `TERMINATING`) và cho các ngày trong thời hạn hợp đồng; với hợp đồng `TERMINATING`, thời hạn tính tới ngày chấm dứt (Q-09, Q-67, Q-69). Tuần tính từ Thứ Hai đến Chủ Nhật; mỗi hợp đồng có 1 thực đơn tuần cho mỗi tuần (G-14). Tuần được đánh số theo ISO 8601 và luôn hiển thị kèm khoảng ngày (vd Tuần 53/2026, từ 28/12/2026 đến 03/01/2027); mỗi thực đơn tuần được xác định bằng hợp đồng và ngày Thứ Hai của tuần (Q-80).
- BR-29.2: Cơ cấu suất của từng ngày lấy theo phiên bản bảng giá áp dụng vào ngày phục vụ. NCC chỉ điền hoặc đổi món, không thêm hay bớt dòng (Q-21, Q-53).
- BR-29.3: Chỉ chọn được món `ACTIVE` thuộc nhóm món của dòng (Q-58).
- BR-29.4: Chỉ công bố được khi mọi ô đều có món. Hạn công bố là 17:00 Thứ Sáu tuần trước; lúc đó, nếu thực đơn tuần chưa công bố, hệ thống tự gửi email nhắc NCC và báo cho Admin doanh nghiệp (Q-12).
- BR-29.5: Nhân viên chỉ thấy thực đơn đã công bố. Ca chỉ mở đặt món cho ngày thuộc thực đơn tuần đã công bố; tới giờ mở mà tuần chưa công bố thì ca chưa mở, và hệ thống báo ngay cho NCC và Admin doanh nghiệp. NCC công bố muộn thì các ca chưa tới giờ đóng được mở ngay, giờ đóng giữ nguyên. Đơn vị công bố là cả tuần (Q-80).
- BR-29.6: Sau khi công bố, món sửa tự do được cho các ngày chưa tới giờ mở đặt món. Từ giờ mở đặt món, món của ngày đó không đổi được; đổi món đột xuất (UC-30) thuộc giai đoạn 2.
- BR-29.7: Chép món sang thực đơn tuần của hợp đồng khác (Q-38) thuộc giai đoạn 2 (ADR-006). Giai đoạn 1 điền thực đơn riêng cho từng hợp đồng.
- BR-29.8: Khi doanh nghiệp xác nhận phiên bản bảng giá đổi cơ cấu, hệ thống cập nhật ngay cơ cấu cho các ngày từ ngày hiệu lực thực tế trở đi, là những ngày chưa mở đặt món (BR-17.5): các dòng được khớp theo cặp (mã gói, cơ cấu món); món ở dòng còn tồn tại được giữ, dòng mới để trống, dòng bị bỏ thì biến mất (Q-53, Q-58, Q-77).
- BR-29.9: Tới giờ mở đặt món mà còn ô trống thì ca vẫn mở. Ô trống lấy món mặc định của thực đơn phục vụ; nếu không có thì dòng bị ẩn; ở mọi nhóm món, số lượng chọn trong ngày là số nhỏ hơn giữa n và số món còn lại, bằng số món còn lại thì đi kèm; giá không đổi. Hệ thống tự làm việc này tại giờ mở đặt món, ghi lịch sử và thông báo cho NCC và Admin doanh nghiệp (vd "Suất thường 02/11 thiếu 1 món: Tráng miệng 3") (Q-55, Q-74). Việc này do tác vụ mở ca thực hiện (NFR-06).
- BR-29.10: "Cập nhật cấu hình mới nhất" đồng bộ ca và thực đơn phục vụ từ khung cho các ngày chưa mở đặt món, theo cả hai chiều: thực đơn phục vụ mới hoặc ngày áp dụng mới thì được thêm và điền món mặc định; thực đơn phục vụ bị xóa hoặc bị bớt ngày thì bị gỡ khỏi các ngày đó; món ở các dòng còn lại giữ nguyên. Hệ thống hiện bản xem trước (phần được thêm, phần bị gỡ, số ô mất món) và chỉ áp dụng khi NCC xác nhận (Q-80).
- BR-29.11: Điền cùng một món vào hai dòng của một nhóm có lựa chọn trong cùng ngày thì hệ thống cảnh báo nhưng không chặn, vì nhân viên sẽ phải chọn giữa hai món giống nhau (Q-73).
- BR-29.12: Khởi tạo thực đơn tuần: hệ thống chép ca và thực đơn phục vụ từ khung; với từng ngày lấy cơ cấu suất của gói theo phiên bản bảng giá áp dụng ngày đó; điền món mặc định của thực đơn phục vụ (UC-27). Thực đơn phục vụ chỉ được chép vào những ngày mà phiên bản bảng giá áp dụng vào ngày đó có gói của nó; các ngày khác bị bỏ qua và hệ thống báo cho NCC. Món mặc định đã ngừng sử dụng không được điền (Q-77, Q-80).

**Đặc tả use case**

| Use case: UC-29 Lập và công bố thực đơn tuần | |
|---|---|
| **Mô tả:** | Chức năng "Lập và công bố thực đơn tuần" cho phép NCC khởi tạo thực đơn của một tuần cho một hợp đồng theo đúng cơ cấu suất đã xác nhận, điền món từ ngân hàng món và công bố để nhân viên đặt món. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>Hợp đồng giữa doanh nghiệp và NCC đã được xác nhận (Chờ hiệu lực, Hiệu lực hoặc Sắp chấm dứt). |
| **Hậu điều kiện:** | Thực đơn tuần ở trạng thái `PUBLISHED`; nhân viên của doanh nghiệp xem được và đặt món khi ca mở. Tới giờ mở đặt món, ô còn trống được hệ thống tự lấp theo BR-29.9. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC chọn hợp đồng và tuần (vd Tuần 44, từ 26/10 đến 01/11/2026), bấm "Khởi tạo thực đơn tuần". | 2. Hệ thống kiểm tra tuần và khung thực đơn, khởi tạo thực đơn tuần ở trạng thái `DRAFT` (BR-29.12). Nếu có ngày mà gói của một thực đơn phục vụ chưa có giá, hệ thống bỏ qua thực đơn phục vụ đó ở ngày đó và báo cho NCC. |
| | 3. Hệ thống hiển thị lưới tuần: mỗi ngày chỉ có các thực đơn phục vụ áp dụng cho ngày đó, chia theo phần, nhóm món và cơ cấu món; các ô còn trống được đánh dấu. |
| 4. NCC chọn một ô và chọn món. | 5. Hệ thống chỉ liệt kê món `ACTIVE` thuộc nhóm món của dòng, rồi lưu món vào ô. |
| 6. NCC điền hết các ô còn trống và bấm "Công bố". | 7. Hệ thống kiểm tra mọi ô đều có món, chuyển thực đơn tuần sang `PUBLISHED`, thông báo cho Admin doanh nghiệp và nhân viên: "Thực đơn tuần <số tuần> của <tên NCC> đã được công bố." Nếu có ca đã qua giờ mở nhưng chưa tới giờ đóng, hệ thống mở ca đó ngay (BR-29.5). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 1a.1 NCC chọn một tuần đã được khởi tạo trước đó. | 1a.2 Hệ thống mở lưới tuần hiện có và quay lại bước 3. |
| 4a.1 Thực đơn tuần đã công bố. NCC đổi món ở một ô của ngày chưa tới giờ mở đặt món. | 4a.2 Hệ thống kiểm tra giờ mở đặt món và nhóm món của món, lưu thay đổi và ghi lịch sử. Kết thúc use case. |
| 4b.1 NCC bấm "Cập nhật cấu hình mới nhất". | 4b.2 Hệ thống hiển thị bản xem trước cho các ngày chưa mở đặt món: phần được thêm, phần bị gỡ và số ô mất món (BR-29.10). |
| 4b.3 NCC bấm "Áp dụng". | 4b.4 Hệ thống đồng bộ theo bản xem trước, giữ nguyên món ở các dòng còn lại, báo các ô mới cần điền, và quay lại bước 3. |
| | 5a.1 Nếu món vừa chọn đã có ở dòng khác của cùng nhóm có lựa chọn trong ngày đó, hệ thống vẫn lưu và cảnh báo: "Nhóm <tên nhóm món> của <tên thực đơn phục vụ> ngày <ngày> có hai dòng cùng món <tên món>; nhân viên sẽ phải chọn giữa hai món giống nhau.", rồi quay lại bước 4. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 2.1 Nếu tuần nằm ngoài thời hạn hợp đồng. Hệ thống thông báo: "Tuần này nằm ngoài thời hạn của hợp đồng đã xác nhận." và kết thúc use case. |
| | 2.2 Nếu khung thực đơn chưa có ca hoặc thực đơn phục vụ. Hệ thống thông báo: "Chưa có khung thực đơn. Vui lòng thiết lập ca và thực đơn phục vụ trước." và kết thúc use case. |
| | 4a.2.1 Nếu ngày đó đã tới giờ mở đặt món. Hệ thống thông báo: "Ca đã mở đặt món nên không đổi được món của ngày này." và kết thúc use case. |
| | 7.1 Nếu còn ô chưa có món. Hệ thống thông báo: "Còn <số ô> ô chưa có món." kèm danh sách ô, và quay lại bước 4. |

**Các trạng thái** (thực đơn tuần)

| Trạng thái | Ý nghĩa |
|---|---|
| `DRAFT` | Đã khởi tạo, NCC đang điền món |
| `PUBLISHED` | Đã công bố, nhân viên xem được |

### 3.6. Đặt món, chốt đơn, giao nhận

#### UC-32 Đặt món

> Module `order`. Liên quan: UC-04, UC-21, UC-29, UC-34; Q-11, Q-23, Q-46, Q-58, Q-62, Q-67, Q-74, Q-80; NFR-04, NFR-06, NFR-07.

**Quy trình đặt món**

- B1: Nhân viên mở thực đơn đã công bố của các NCC có hợp đồng đã xác nhận với doanh nghiệp.
- B2: Nhân viên chọn ngày và ca đang mở đặt món.
- B3: Nhân viên chọn gói, phần, và món ở từng nhóm có lựa chọn (món chính hay món phụ); món thuộc nhóm đi kèm tự động thêm vào.
- B4: Nhân viên bấm đặt món; hệ thống kiểm tra và lưu lượt đặt.
- B5: Trước giờ đóng ca, nhân viên được đổi lựa chọn hoặc hủy.

**Quy tắc nghiệp vụ**

- BR-32.1: Nhân viên thấy thực đơn đã công bố của mọi NCC có hợp đồng đã được xác nhận (`CONFIRMED`, `ACTIVE`, `TERMINATING`) với doanh nghiệp, và chỉ đặt được cho ngày phục vụ nằm trong thời hạn hợp đồng (Q-23, Q-67). Mỗi thực đơn ghi rõ "Giao tại: …" để nhân viên tự chọn nơi ăn.
- BR-32.2: Nhân viên không thấy giá, chỉ thấy tên gói (Q-46).
- BR-32.3: Chỉ đặt, đổi, hủy được trong thời gian ca mở: từ giờ mở tới giờ đóng đặt món. Thời điểm được kiểm tra phía server theo giờ server; yêu cầu tới sau giờ đóng bị từ chối dù giao diện chưa kịp khóa (NFR-07). Ca mở từ giờ mở (tính cả giờ mở) tới giờ đóng (không tính giờ đóng): đúng 14:00:00 là đã mở, đúng 09:00:00 là đã đóng; thời điểm so là giờ server lúc ghi lượt đặt. Giao diện ghi "Đặt trước <giờ đóng>" (NFR-07).
- BR-32.4: Mỗi nhân viên được đặt tối đa 1 suất cho mỗi loại bữa mỗi ngày, tính chung cho mọi NCC (Q-23). Ràng buộc được bảo đảm ở mức cơ sở dữ liệu, để hai yêu cầu đặt gửi cùng lúc không cùng được lưu (NFR-07).
- BR-32.5: Lựa chọn phải đúng cơ cấu (Q-11, Q-58, Q-74): với mỗi nhóm món có số lượng chọn n nhỏ hơn số cơ cấu món, kể cả nhóm Món phụ, nhân viên chọn từ 1 tới n món; các nhóm còn lại tự động đi kèm. Còn nhóm có lựa chọn chưa chọn món nào, hoặc chọn quá n món, thì không đặt được. Lượt đặt lưu gói, phần và mọi món đã chọn.
- BR-32.6: Mỗi lần đặt cho một ngày; đặt nhiều ngày một lần (Q-49) thuộc giai đoạn 2 (ADR-006).
- BR-32.7: Ngày không có thực đơn phục vụ nào áp dụng thì ca không mở đặt món. Khai báo ngày không phục vụ và ngày đặc biệt (UC-30) thuộc giai đoạn 2.
- BR-32.8: Không đặt thì không có suất; hệ thống không tự đặt thay.
- BR-32.9: Đặt hộ (UC-33) thuộc giai đoạn 2; ở giai đoạn 1 nhân viên tự đặt.
- BR-32.10: Mã QR nhận suất (UC-40, Q-51) thuộc giai đoạn 2.
- BR-32.11: Màn hình thực đơn và đặt món phản hồi trong 2 giây khi có ít nhất 100 người dùng đồng thời (NFR-04).
- BR-32.12: Khi hợp đồng bị hủy (`CANCELLED`) hoặc chuyển `TERMINATED`, lượt đặt `PLACED` của các ngày ngoài thời hạn bị hủy và nhân viên nhận thông báo (UC-21, Q-68, Q-69). Nhân viên còn mã NV tạm (vd `ADMIN-01`) vẫn đặt món được (Q-62).
- BR-32.13: Màn hình thực đơn hiện theo thực đơn tuần, từ Thứ Hai đến Chủ Nhật (tuần ISO 8601), mặc định là tuần hiện tại, và có nút chuyển sang tuần trước, tuần sau; không lùi về trước tuần hiện tại. Ca của Thứ Hai tuần sau đã mở từ Chủ Nhật thì nhân viên bấm "Tuần sau" để xem và đặt (sửa Q-80, 01/12/2026). Ca chỉ mở cho ngày thuộc thực đơn tuần đã công bố (BR-29.5).
- BR-32.14: Nhân viên xem được danh sách "Suất đã đặt" của chính mình theo khoảng ngày, mặc định từ 30 ngày trước tới 13 ngày sau hôm nay, tối đa 92 ngày một lần xem. Danh sách gồm cả lượt đã chốt và đã hủy, mỗi dòng ghi ngày phục vụ, loại bữa, NCC, gói, phần, các món đã chọn và trạng thái, không kèm giá (BR-32.2). Lượt vẫn hiện khi thực đơn tuần hay hợp đồng không còn hiển thị trên màn hình thực đơn (bổ sung 01/12/2026).

**Đặc tả use case**

| Use case: UC-32 Đặt món | |
|---|---|
| **Mô tả:** | Chức năng "Đặt món" cho phép nhân viên xem thực đơn đã công bố và tự đặt suất ăn của mình cho từng ca trong thời gian ca mở, đúng theo cơ cấu suất của gói; đổi hoặc hủy lượt đặt trước giờ đóng ca. |
| **Actor:** | Nhân viên doanh nghiệp (Admin doanh nghiệp kế thừa, vì Admin đồng thời là nhân viên) |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Nhân viên doanh nghiệp.<br>Ngày phục vụ nằm trong thời hạn hợp đồng giữa doanh nghiệp và NCC (Q-09, Q-67). |
| **Hậu điều kiện:** | Lượt đặt được lưu ở trạng thái `PLACED` (hoặc được cập nhật, hoặc chuyển `CANCELLED` nếu nhân viên hủy). |
| **Luồng sự kiện chính (Basic flows)** | |
| **Nhân viên** | **Hệ thống** |
| 1. Nhân viên chọn "Thực đơn". | 2. Hệ thống hiển thị thực đơn đã công bố của các ngày có ca trong tuần đang xem, từ Thứ Hai đến Chủ Nhật (BR-32.13), theo ngày. Mỗi ca ghi tên NCC, "Giao tại: …", tình trạng ca (chưa mở, đang mở đến giờ đóng, đã đóng) và lượt đặt hiện có của nhân viên. |
| 3. Nhân viên chọn một ngày và ca đang mở (vd Trưa Thứ Hai 26/10), hoặc bấm chuyển tuần để xem tuần khác. | 4. Hệ thống hiển thị các gói (không kèm giá). Mỗi gói gồm các phần; mỗi nhóm có lựa chọn (món chính hay món phụ) hiển thị ô chọn (vd "Chọn 1 trong 2"), các nhóm đi kèm hiển thị danh sách món. |
| 5. Nhân viên chọn gói, phần và từ 1 tới n món ở mỗi nhóm có lựa chọn (vd Suất thường, Phần mặn, Cá basa sốt cà), rồi bấm "Đặt món". | 6. Hệ thống kiểm tra ca còn mở, nhân viên chưa có suất cùng loại bữa trong ngày đó, và lựa chọn đúng cơ cấu (mỗi nhóm có lựa chọn từ 1 tới n món). |
| | 7. Hệ thống lưu lượt đặt ở trạng thái `PLACED`, ghi người đặt là chính nhân viên, và thông báo: "Đã đặt <tên gói>, <tên phần>, <các món đã chọn> cho bữa <loại bữa> <thứ, ngày phục vụ>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Nhân viên** | **Hệ thống** |
| 1a.1 Nhân viên chọn "Suất đã đặt" và chọn khoảng ngày. | 1a.2 Hệ thống hiển thị các lượt đặt của chính nhân viên trong khoảng ngày đó, mới nhất trước (BR-32.14). Kết thúc use case. |
| 3a.1 Nhân viên chọn một lượt đặt `PLACED` của ca đang mở, đổi gói, phần hoặc món, rồi bấm "Lưu". | 3a.2 Hệ thống kiểm tra như bước 6 và cập nhật lượt đặt. Kết thúc use case. |
| 3b.1 Nhân viên chọn một lượt đặt `PLACED` của ca đang mở, bấm "Hủy đặt món" và xác nhận. | 3b.2 Hệ thống kiểm tra ca còn mở và chuyển lượt đặt sang `CANCELLED`. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 1a.2.1 Nếu khoảng ngày không hợp lệ (ngày bắt đầu sau ngày kết thúc hoặc dài hơn 92 ngày). Hệ thống thông báo: "Khoảng ngày không hợp lệ, tối đa 92 ngày." và quay lại bước 1a.1. |
| | 2.1 Nếu tuần đang xem không có ca nào. Hệ thống thông báo: "Không có ca nào đang mở hoặc sắp mở." và kết thúc use case. |
| | 6.1 Nếu ca đã đóng đặt món (kể cả khi đổi hoặc hủy ở luồng 3a, 3b). Hệ thống thông báo: "Ca đã đóng đặt món lúc <giờ đóng>. Không thể đặt hoặc sửa." và kết thúc use case. |
| | 6.2 Nếu nhân viên đã có suất cùng loại bữa trong ngày (kể cả của NCC khác). Hệ thống thông báo: "Bạn đã có suất bữa <loại bữa> ngày <ngày phục vụ> của <tên NCC>." và quay lại bước 3. |
| | 6.3 Nếu có nhóm có lựa chọn chưa chọn món nào hoặc chọn quá số lượng cho phép. Hệ thống thông báo: "Vui lòng chọn ít nhất 1 và tối đa <n> món ở nhóm <tên nhóm món> của <tên phần>." và quay lại bước 5. |

**Các trạng thái** (lượt đặt món)

| Trạng thái | Ý nghĩa |
|---|---|
| `PLACED` | Đã đặt, còn sửa hoặc hủy được |
| `CANCELLED` | Nhân viên đã hủy; hoặc hệ thống hủy vì nhân viên bị vô hiệu hóa (UC-04), hợp đồng bị hủy hay chấm dứt (UC-21) |
| `LOCKED` | Ca đã đóng, không sửa được nữa (UC-34) |

#### UC-34 Chốt đơn

> Module `order`. Liên quan: UC-26, UC-32, UC-37; Q-18, Q-47, Q-58, Q-74, Q-81; NFR-06, NFR-07, NFR-08.

**Quy trình chốt đơn**

- B1: Đúng giờ đóng đặt món của ca, Bộ hẹn giờ kích hoạt tác vụ chốt đơn.
- B2: Hệ thống khóa đặt món của ca và khóa các lượt đặt.
- B3: Hệ thống gom lượt đặt theo từng hợp đồng thành một đơn hàng và lưu cố định đơn giá.
- B4: Hệ thống gửi thông báo kết quả chốt cho NCC và doanh nghiệp.

**Quy tắc nghiệp vụ**

- BR-34.1: Tác vụ chạy đúng giờ đóng theo giờ server, múi giờ Asia/Ho_Chi_Minh. Tác vụ chạy lại không tạo trùng đơn, và tự chạy bù khi server khởi động lại (NFR-06, NFR-07, NFR-08).
- BR-34.2: Mỗi hợp đồng, mỗi ca, mỗi ngày phục vụ có tối đa 1 đơn thường (`REGULAR`). Doanh nghiệp có nhiều NCC thì mỗi NCC có đơn riêng.
- BR-34.3: Đơn giá của từng gói lấy theo phiên bản bảng giá áp dụng vào ngày phục vụ và được lưu cố định vào đơn. Bảng giá đổi sau đó không ảnh hưởng tới đơn đã chốt (Q-18).
- BR-34.4: Ca không có ai đặt thì không tạo đơn, chỉ gửi thông báo "Ca <loại bữa> <ngày phục vụ>: 0 suất" (vd "Ca Trưa 26/10: 0 suất") cho NCC và doanh nghiệp (Q-47).
- BR-34.5: Sau khi chốt, nút đặt món bị khóa. Đơn bổ sung sau khi chốt (UC-36) thuộc giai đoạn 2.
- BR-34.6: Đơn ghi số suất theo gói và phần, kèm số phần theo từng món thuộc nhóm có lựa chọn, kể cả món phụ (một suất chọn nhiều món được tính một phần cho mỗi món; món thuộc nhóm đi kèm có số phần bằng số suất của phần; Q-58, Q-74), bản sao địa chỉ giao hàng và giờ giao dự kiến. Đơn là đầu vào của phiếu giao nhận (UC-37); phiếu tổng hợp (UC-35) và danh sách phát suất (UC-40) thuộc giai đoạn 2.
- BR-34.7: Lỗi khi tạo đơn của một ca thì hệ thống hủy toàn bộ thao tác của ca đó (không để đơn dở dang), giữ khóa đặt món, ghi nhật ký lỗi và chạy lại ở lần quét kế tiếp (G-23).
- BR-34.8: Dòng đơn lưu bản sao tại thời điểm chốt: mã gói, tên gói, tên phần, mã món, tên món và đơn giá. Phiếu giao nhận và bảng kê đọc từ bản sao, nên đổi tên gói hay tên món sau đó không làm đổi chứng từ cũ (Q-81).
- BR-34.9: Mỗi đơn có mã dạng <số hợp đồng>-<ngày phục vụ yyyyMMdd>-<số thứ tự> (vd HĐ-2026-0015-20261026-01). Số thứ tự 2 chữ số, đếm riêng theo hợp đồng và ngày phục vụ, cấp lúc chốt theo thứ tự chốt; ca không có lượt đặt không giữ số; số không tái sử dụng, kể cả khi đơn bị hủy. Loại bữa hiển thị cạnh mã đơn. Ở giai đoạn 2, đơn bổ sung lấy số kế tiếp trong ngày (Q-81, Q-92).
- BR-34.10: Tác vụ chốt đơn và giao dịch đặt món cùng khóa bản ghi ngày và ca: tác vụ đặt cờ đã chốt rồi mới đọc lượt đặt, nên lượt đặt đang ghi dở đúng lúc chốt hoặc nằm trong đơn, hoặc bị từ chối (NFR-07).

**Đặc tả use case**

| Use case: UC-34 Chốt đơn | |
|---|---|
| **Mô tả:** | Chức năng "Chốt đơn" tự động khóa đặt món vào giờ đóng ca, gom các lượt đặt của từng hợp đồng thành đơn hàng và cố định đơn giá, để NCC chuẩn bị và giao hàng. |
| **Actor:** | Bộ hẹn giờ («system») |
| **Tiền điều kiện:** | Đã tới giờ đóng đặt món của một ca thuộc hợp đồng đang Hiệu lực hoặc Sắp chấm dứt, cho ngày phục vụ trong thời hạn hợp đồng.<br>Ca của ngày đó chưa được chốt. |
| **Hậu điều kiện:** | Các lượt đặt chuyển sang `LOCKED`; mỗi hợp đồng có lượt đặt có 1 đơn `REGULAR` ở trạng thái `CLOSED`; NCC và doanh nghiệp nhận được thông báo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Bộ hẹn giờ** | **Hệ thống** |
| 1. Bộ hẹn giờ kích hoạt tác vụ chốt đơn (vd 09:00 Thứ Hai 26/10). | 2. Hệ thống xác định các ca của các hợp đồng `ACTIVE` hoặc `TERMINATING` có giờ đóng là thời điểm này và chưa được chốt. |
| | 3. Với từng ca, hệ thống khóa bản ghi ngày và ca, đặt cờ đã chốt (BR-34.10) và chuyển các lượt đặt `PLACED` sang `LOCKED`. |
| | 4. Hệ thống gom các lượt đặt của từng hợp đồng thành 1 đơn `REGULAR` ở trạng thái `CLOSED`, cấp mã đơn (BR-34.9), lưu cố định đơn giá và bản sao tên gói, phần, món (BR-34.3, BR-34.6, BR-34.8). |
| | 5. Hệ thống gửi thông báo cho NCC và Admin doanh nghiệp: "Đã chốt ca <loại bữa> <ngày phục vụ>: <số suất> suất." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Bộ hẹn giờ** | **Hệ thống** |
| 1a.1 Server khởi động lại sau khi đã qua giờ đóng của một số ca. | 1a.2 Hệ thống chạy bù cho các ca đã quá giờ đóng mà chưa được chốt, rồi tiếp tục bước 3. Các yêu cầu đặt món gửi tới sau giờ đóng vẫn bị từ chối. |
| | 3a.1 Nếu ca không có lượt đặt nào, hệ thống không tạo đơn, gửi thông báo "Ca <loại bữa> <ngày phục vụ>: 0 suất" cho NCC và Admin doanh nghiệp, rồi quay lại bước 3 với ca kế tiếp. Hết ca thì kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu xảy ra lỗi khi tạo đơn của một ca. Hệ thống hủy toàn bộ thao tác của ca đó, giữ khóa đặt món, ghi nhật ký lỗi (BR-34.7) và quay lại bước 3 với ca kế tiếp; ca lỗi được chạy lại ở lần quét sau. |

**Các trạng thái**

| Trạng thái | Ý nghĩa |
|---|---|
| `LOCKED` (lượt đặt) | Ca đã đóng, lượt đặt không sửa được nữa |
| `CLOSED` (đơn hàng) | Đã chốt số lượng, NCC đang chuẩn bị |

#### UC-37 Giao hàng

> Module `order`. Liên quan: UC-22, UC-34, UC-38; Q-14, Q-24, Q-40, Q-81; NFR-06.

**Quy trình giao hàng**

- B1: NCC (người giao hàng dùng tài khoản NCC) mở phiếu giao nhận của đơn trên điện thoại.
- B2: Khi xe rời bếp, NCC bấm Xuất giao.
- B3: Khi tới điểm nhận, NCC ghi số giao theo từng gói và phần rồi bấm Đã giao; hệ thống ghi giờ giao thực tế.
- B4: Người giao hàng bàn giao suất ăn theo chu kỳ thanh toán của hợp đồng: chu kỳ Ngày thì chờ doanh nghiệp thanh toán; các chu kỳ khác thì bàn giao ngay sau khi doanh nghiệp xác nhận số thực nhận.
- B5: Nếu đã bàn giao mà doanh nghiệp quên xác nhận, NCC đánh dấu Hoàn thành sau 2 giờ kể từ giờ giao thực tế.

**Quy tắc nghiệp vụ**

- BR-37.1: Mỗi đơn có một phiếu giao nhận, ghi số suất theo gói và phần, bản sao địa chỉ giao hàng, người nhận và ghi chú giao hàng.
- BR-37.2: Chỉ Xuất giao được đơn `CLOSED`; chỉ bấm Đã giao được đơn `DELIVERING`. Khi bấm Đã giao, hệ thống ghi giờ giao thực tế, làm căn cứ đối chiếu giờ giao với giờ giao dự kiến (Q-40). Khi bấm Đã giao, NCC ghi số giao theo từng gói và phần, mặc định bằng số suất của đơn, chỉ được giảm và phải ghi lý do khi giảm (Q-81).
- BR-37.3: Hủy phục vụ đột xuất (UC-31, Q-37) thuộc giai đoạn 2.
- BR-37.4: Chu kỳ Ngày: doanh nghiệp thanh toán sau khi đơn `COMPLETED` và trước khi người giao hàng bàn giao. Chu kỳ Tuần, Tháng, Quý: bàn giao ngay sau khi doanh nghiệp xác nhận số thực nhận (Q-24).
- BR-37.5: NCC chỉ đánh dấu Hoàn thành được đơn `DELIVERED` khi đã qua 2 giờ kể từ giờ giao thực tế. Số suất chấp nhận khi đó bằng số giao đã ghi khi bấm Đã giao (BR-37.2, Q-81). Doanh nghiệp nhận thông báo (Q-14). Khiếu nại trong 24 giờ (UC-39) thuộc giai đoạn 2.
- BR-37.6: Màn hình phiếu giao nhận dùng tốt trên điện thoại.
- BR-37.7: Với hợp đồng chu kỳ Ngày, sau khi doanh nghiệp xác nhận nhận hàng, phiếu giao nhận hiển thị "Chờ doanh nghiệp thanh toán trước khi bàn giao" cho tới khi doanh nghiệp tạo phiếu thanh toán và NCC xác nhận đã thu (UC-22) (Q-24, G-24, Q-87).
- BR-37.8: Danh sách phiếu giao nhận hôm nay gồm các đơn `CLOSED`, `DELIVERING` và `DELIVERED` chưa hoàn thành, để người giao hàng mở lại phiếu sau khi Xuất giao.
- BR-37.9: Hằng ngày, hệ thống nhắc NCC và Admin doanh nghiệp các đơn còn `CLOSED`, `DELIVERING` hoặc `DELIVERED` sau ngày phục vụ (NFR-06). Hệ thống không tự hoàn thành đơn. Thao tác "Giao thất bại" thuộc giai đoạn 2, cùng hủy phục vụ đột xuất (Q-81).

**Đặc tả use case**

| Use case: UC-37 Giao hàng | |
|---|---|
| **Mô tả:** | Chức năng "Giao hàng" cho phép NCC (người giao hàng) cập nhật trạng thái giao của đơn (Xuất giao, Đã giao) trên phiếu giao nhận, và cho phép NCC đánh dấu hoàn thành khi doanh nghiệp quên xác nhận nhận hàng. |
| **Actor:** | NCC |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò NCC.<br>Ngày phục vụ nằm trong thời hạn hợp đồng giữa doanh nghiệp và NCC (Q-09, Q-67).<br>Có đơn đã chốt của ngày phục vụ hôm nay (UC-34). |
| **Hậu điều kiện:** | Đơn chuyển sang `DELIVERED` kèm giờ giao thực tế; hoặc chuyển `COMPLETED` khi NCC đánh dấu Hoàn thành. Admin doanh nghiệp nhận được thông báo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **NCC** | **Hệ thống** |
| 1. NCC mở "Phiếu giao nhận hôm nay". | 2. Hệ thống hiển thị các phiếu của đơn hôm nay chưa hoàn thành (BR-37.8): doanh nghiệp, địa chỉ giao, giờ giao dự kiến, số suất, trạng thái. |
| 3. NCC chọn một phiếu `CLOSED`, kiểm hàng và bấm "Xuất giao". | 4. Hệ thống chuyển đơn sang `DELIVERING`, ghi giờ xuất giao, thông báo cho Admin doanh nghiệp: "Đơn <loại bữa> <ngày phục vụ> đang được giao." |
| 5. Tới điểm nhận, NCC mở lại phiếu, kiểm tra số giao theo từng gói và phần (mặc định bằng số suất của đơn; giảm thì ghi lý do), rồi bấm "Đã giao". | 6. Hệ thống lưu số giao, chuyển đơn sang `DELIVERED`, ghi giờ giao thực tế (vd 11:12) và thông báo cho Admin doanh nghiệp xác nhận nhận hàng (UC-38). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **NCC** | **Hệ thống** |
| 3a.1 NCC chọn một phiếu `DELIVERED` đã quá 2 giờ kể từ giờ giao thực tế mà doanh nghiệp chưa xác nhận, và bấm "Đánh dấu hoàn thành". | 3a.2 Hệ thống chuyển đơn sang `COMPLETED` với số suất chấp nhận bằng số giao (BR-37.5), và thông báo cho Admin doanh nghiệp: "Đơn <loại bữa> <ngày phục vụ> đã được đánh dấu hoàn thành." Kết thúc use case. |
| | 6a.1 Nếu hợp đồng dùng chu kỳ Ngày, sau khi doanh nghiệp xác nhận nhận hàng, phiếu giao nhận hiển thị "Chờ doanh nghiệp thanh toán trước khi bàn giao" cho tới khi doanh nghiệp tạo phiếu thanh toán và NCC xác nhận đã thu (BR-37.7, UC-22). Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 3a.2.1 Nếu chưa đủ 2 giờ kể từ giờ giao thực tế. Hệ thống thông báo: "Chỉ được đánh dấu hoàn thành sau <giờ giao thực tế + 2 giờ>." và kết thúc use case. |
| | 6.1 Nếu số giao lớn hơn số suất của đơn, hoặc nhỏ hơn mà chưa ghi lý do. Hệ thống thông báo: "Số giao không được lớn hơn số suất của đơn; giao thiếu thì ghi lý do." và quay lại bước 5. |
| | 6.2 Nếu Admin doanh nghiệp đã xác nhận nhận hàng khi đơn còn `DELIVERING` (UC-38). Hệ thống thông báo: "Doanh nghiệp đã xác nhận nhận hàng cho đơn này." và kết thúc use case. |

**Các trạng thái** (đơn hàng)

| Trạng thái | Ý nghĩa |
|---|---|
| `CLOSED` | Đã chốt số lượng, NCC đang chuẩn bị |
| `DELIVERING` | NCC đã bấm Xuất giao |
| `DELIVERED` | NCC đã bấm Đã giao; có giờ giao thực tế và số giao |
| `COMPLETED` | Hoàn thành: doanh nghiệp xác nhận số thực nhận, hoặc NCC đánh dấu sau 2 giờ |

#### UC-38 Xác nhận nhận hàng

> Module `order`. Liên quan: UC-22, UC-37; Q-14, Q-17, Q-54, Q-81; NFR-14.

**Quy trình nhận hàng**

- B1: Admin doanh nghiệp nhận thông báo đơn đã giao.
- B2: Admin kiểm đếm suất ăn theo từng gói và phần.
- B3: Admin nhập số suất thực nhận, ghi lý do nếu thiếu hoặc hỏng, rồi xác nhận nhận hàng.
- B4: Hệ thống chuyển đơn sang hoàn thành và tính giá trị đơn.
- B5: Với chu kỳ Ngày, Admin thanh toán trước khi người giao hàng bàn giao.

**Quy tắc nghiệp vụ**

- BR-38.1: Admin doanh nghiệp là người xác nhận nhận hàng; không có vai trò người nhận hàng riêng (Q-17).
- BR-38.2: Chỉ xác nhận được đơn ở trạng thái `DELIVERED`, hoặc `DELIVERING` khi người giao hàng quên bấm Đã giao. Với đơn `DELIVERING`, hệ thống ghi giờ giao thực tế bằng thời điểm xác nhận, đánh dấu "Giờ giao do doanh nghiệp ghi" và lấy số giao bằng số suất của đơn (Q-81).
- BR-38.3: Số suất thực nhận của từng gói và phần không vượt số giao (BR-37.2), và mặc định bằng số giao. Nếu nhỏ hơn thì bắt buộc ghi lý do (G-16, Q-81).
- BR-38.4: Khi đơn `COMPLETED`, giá trị đơn bằng số suất chấp nhận nhân đơn giá đã lưu khi chốt.
- BR-38.5: Khiếu nại trong 24 giờ sau khi đơn hoàn thành (UC-39, Q-30) thuộc giai đoạn 2; ở giai đoạn 1 số suất chốt một lần khi nhận hàng.
- BR-38.6: Với chu kỳ Ngày, hệ thống tự lập bảng kê của đơn ngay khi đơn `COMPLETED` (UC-22 luồng 1a), và doanh nghiệp thanh toán trước khi người giao hàng bàn giao (Q-54, Q-94, UC-22).
- BR-38.7: Ở chi tiết một đơn, Admin doanh nghiệp xem được danh sách nhân viên đã đặt trong đơn (lượt đã chốt): mã nhân viên, họ tên, phòng ban, gói, phần và các món đã chọn, để phát suất và đối chiếu khi nhận hàng. Chỉ xem được đơn của doanh nghiệp mình; NCC không thấy danh sách này vì là dữ liệu cá nhân của nhân viên (bổ sung 01/12/2026).

**Đặc tả use case**

| Use case: UC-38 Xác nhận nhận hàng | |
|---|---|
| **Mô tả:** | Chức năng "Xác nhận nhận hàng" cho phép doanh nghiệp xác nhận số suất thực tế nhận được của một đơn đã giao, làm căn cứ tính tiền. |
| **Actor:** | Admin doanh nghiệp |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Admin doanh nghiệp.<br>Ngày phục vụ nằm trong thời hạn hợp đồng giữa doanh nghiệp và NCC (Q-09, Q-67). |
| **Hậu điều kiện:** | Đơn chuyển sang `COMPLETED` với số suất chấp nhận (với đơn `DELIVERING`, kèm giờ giao do doanh nghiệp ghi); giá trị đơn được tính; NCC nhận được thông báo. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1. Admin mở thông báo "Đã giao", hoặc mở "Đơn hàng". | 2. Hệ thống hiển thị đơn `DELIVERED`: số suất theo gói và phần, số giao, giờ giao thực tế, ô nhập số suất thực nhận (mặc định bằng số giao). |
| 3. Admin kiểm đếm, nhập số suất thực nhận (vd Suất thường 47, Suất tăng cường 12), ghi lý do chênh lệch (vd "1 suất bị đổ vỡ"), rồi bấm "Xác nhận nhận hàng". | 4. Hệ thống kiểm tra số liệu, chuyển đơn sang `COMPLETED`, lưu số suất chấp nhận, ghi chú, người và thời điểm xác nhận. |
| | 5. Hệ thống tính giá trị đơn (vd 2.007.000đ) và thông báo cho NCC: "Doanh nghiệp đã xác nhận nhận <số suất> suất của đơn <loại bữa> <ngày phục vụ>." |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Admin doanh nghiệp** | **Hệ thống** |
| 1a.1 Người giao hàng quên bấm Đã giao. Admin mở một đơn `DELIVERING` đã nhận hàng thực tế và bấm "Xác nhận nhận hàng". | 1a.2 Hệ thống ghi giờ giao thực tế bằng thời điểm hiện tại, đánh dấu "Giờ giao do doanh nghiệp ghi", lấy số giao bằng số suất của đơn (BR-38.2), hiển thị ô nhập số suất thực nhận và quay lại bước 3. |
| 2a.1 Admin bấm số suất hoặc nút "Xem" của một dòng gói và phần (vd Suất thường, Phần mặn: 30 suất). | 2a.2 Hệ thống hiển thị danh sách nhân viên đã đặt trong dòng đó, sắp theo mã nhân viên (BR-38.7). Admin quay lại bước 3. |
| | 5a.1 Nếu hợp đồng dùng chu kỳ Ngày, hệ thống tự lập bảng kê của đơn (UC-22 luồng 1a) và hiển thị số tiền cần thanh toán; người giao hàng bàn giao sau khi doanh nghiệp tạo phiếu thanh toán và NCC xác nhận đã thu. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 2.1 Nếu đơn không còn ở `DELIVERED` vì NCC đã đánh dấu hoàn thành. Hệ thống thông báo: "Đơn đã được nhà cung cấp đánh dấu hoàn thành; số suất đã giao được coi là số suất chấp nhận." và kết thúc use case. |
| | 4.1 Nếu số suất thực nhận lớn hơn số giao. Hệ thống thông báo: "Số suất thực nhận không được lớn hơn số suất đã giao." và quay lại bước 3. |
| | 4.2 Nếu số suất thực nhận nhỏ hơn số giao mà chưa ghi lý do. Hệ thống thông báo: "Vui lòng ghi lý do chênh lệch." và quay lại bước 3. |

**Các trạng thái** (đơn hàng)

| Trạng thái | Ý nghĩa |
|---|---|
| `DELIVERING` | NCC đã Xuất giao; doanh nghiệp xác nhận được nếu người giao hàng quên bấm Đã giao (Q-81) |
| `DELIVERED` | NCC đã bấm Đã giao |
| `COMPLETED` | Doanh nghiệp đã xác nhận số thực nhận; đơn đủ điều kiện vào bảng kê |

### 3.7. Thanh toán

#### UC-22 Đối soát bảng kê và ghi nhận thanh toán

> Module `payment`. Liên quan: UC-18, UC-21, UC-37, UC-38; Q-03, Q-24, Q-82, Q-87, Q-93, Q-94; NFR-06, NFR-09, NFR-14.

**Quy trình đối soát và thanh toán**

- B1: NCC khai các phương thức thanh toán nhận tiền: Tiền mặt, Chuyển khoản kèm ngân hàng (chọn từ danh mục), số tài khoản và chủ tài khoản.
- B2: Khi kỳ thanh toán kết thúc, NCC lập bảng kê cho kỳ đó: hệ thống gom các đơn hoàn thành của kỳ, tính tổng tiền và đề xuất hạn thanh toán; bảng kê ở trạng thái Nháp. NCC giữ hoặc sửa hạn thanh toán rồi gửi bảng kê cho Admin doanh nghiệp. Với chu kỳ Ngày, hệ thống tự lập và gửi bảng kê ngay khi đơn hoàn thành.
- B3: Admin doanh nghiệp mở bảng kê, chọn một phương thức thanh toán của NCC và bấm "Thanh toán"; hệ thống tạo phiếu thanh toán chờ xác nhận và hiển thị thông tin trả tiền, với Chuyển khoản kèm mã QR. Doanh nghiệp trả tiền ngoài hệ thống, với Chuyển khoản thì quét mã QR.
- B4: NCC nhận tiền và xác nhận phiếu với số tiền thực nhận, ngày nhận, phương thức thực tế, mã giao dịch. Một bảng kê trả được nhiều lần, mỗi lần một phiếu. Lần thu ghi nhầm thì NCC hủy lần thu kèm lý do.
- B5: Hệ thống cập nhật trạng thái bảng kê; quá hạn mà chưa thu đủ thì nhắc doanh nghiệp; lần thu nhận sau hạn thanh toán được gắn nhãn "Trễ hạn".
- B6: Hai bên xem sổ đối soát theo khoảng ngày.

**Quy tắc nghiệp vụ**

- BR-22.1: Kỳ thanh toán theo chu kỳ trong hợp đồng: chu kỳ Ngày một kỳ là một đơn; chu kỳ Tuần từ Thứ Hai đến Chủ Nhật; chu kỳ Tháng, Quý theo tháng, quý dương lịch. Với chu kỳ Tuần, Tháng, Quý, hệ thống không tự lập bảng kê; NCC lập bảng kê cho một kỳ đã kết thúc (từ ngày sau ngày cuối kỳ). Với chu kỳ Ngày, hệ thống tự lập và gửi bảng kê cho từng đơn ngay khi đơn chuyển `COMPLETED`, bất kể ai làm (Q-54, Q-94).
- BR-22.2: Bảng kê của một kỳ gom các đơn `COMPLETED` của hợp đồng có ngày phục vụ trong kỳ và chưa thuộc bảng kê nào. Đơn hoàn thành sau khi kỳ đã có bảng kê thì NCC lập thêm một bảng kê cho chính kỳ đó, nên một kỳ có thể có nhiều bảng kê. NCC chỉ chọn kỳ và hạn thanh toán, không nhập hay sửa số liệu. Đơn `CANCELLED` có số tính tiền và đơn `DISPUTED` thuộc giai đoạn 2 (Q-94).
- BR-22.3: Kỳ đầu và kỳ cuối được cắt theo ngày bắt đầu và ngày phục vụ cuối của hợp đồng (ngày kết thúc, hoặc ngày chấm dứt nếu chấm dứt trước hạn).
- BR-22.4: Bảng kê chỉ là bản tổng hợp, không cần doanh nghiệp xác nhận lại (Q-03). Bảng kê ở `DRAFT` chỉ NCC thấy và chỉ sửa được hạn thanh toán; đã gửi (`UNPAID` trở đi) thì không sửa được nữa, kể cả hạn thanh toán. Khoản điều chỉnh (Q-36) thuộc giai đoạn 2 (ADR-006).
- BR-22.5: Hạn thanh toán ghi trên bảng kê. Hệ thống đề xuất ngày cuối kỳ cộng số ngày thanh toán theo hợp đồng; nếu ngày đó đã trước ngày lập (lập muộn) thì đề xuất ngày lập cộng số ngày thanh toán, để bảng kê lập muộn không bị quá hạn ngay. Khi thiết lập hay thay đổi, hạn không được trước ngày lập và không được sau ngày kết thúc hợp đồng cộng số ngày thanh toán theo hợp đồng; khi gửi, hạn không được trước ngày gửi. Bảng kê lập sau mốc ngày kết thúc cộng số ngày thanh toán thì hạn bằng ngày lập. Chu kỳ Ngày: hạn bằng ngày đơn hoàn thành, vì trả khi nhận hàng (Q-24, Q-94).
- BR-22.6: Việc trả tiền diễn ra ngoài hệ thống; hệ thống chỉ tính tiền, đối soát và ghi nhận. Hóa đơn điện tử VAT nằm ngoài phạm vi giai đoạn 1.
- BR-22.7: Một bảng kê trả được nhiều lần, mỗi lần một phần tiền; mỗi lần là một phiếu thanh toán (lần thu) phát sinh từ bảng kê và chỉ thuộc bảng kê đó. Hệ thống không ghi một khoản tiền chung rồi cấn trừ vào nhiều bảng kê (Q-87). Số tiền thực nhận khi NCC xác nhận phải lớn hơn 0 và không vượt số còn phải thu (G-17). Chỉ lần thu `RECORDED` tính vào số đã thu. Thu đủ thì `PAID`, còn thiếu thì `PARTIALLY_PAID`.
- BR-22.8: Quá hạn mà chưa thu đủ thì bảng kê bị đánh dấu `OVERDUE` và hệ thống gửi email nhắc doanh nghiệp. Ngày hạn vẫn còn trong hạn, nên bảng kê được đánh dấu từ 00:00 ngày kế tiếp. `OVERDUE` là cờ riêng, đi kèm `UNPAID` hoặc `PARTIALLY_PAID`. Hệ thống nhắc vào ngày đầu quá hạn, sau đó cứ 7 ngày nhắc một lần cho tới khi thu đủ (Q-82). Lần thu có ngày nhận sau hạn thanh toán của bảng kê được gắn nhãn "Trễ hạn"; nhãn không phải trạng thái và không đổi cách tính số đã thu (Q-94).
- BR-22.9: Kỳ không có đơn hoàn thành chưa vào bảng kê thì không lập được bảng kê (G-17). Mỗi đơn chỉ thuộc một bảng kê, nên hai lần lập cùng lúc cho cùng các đơn chỉ một lần thành công.
- BR-22.10: Khi hợp đồng hết hạn hoặc chấm dứt, kỳ cuối cắt tới ngày phục vụ cuối (BR-22.3) và được lập như mọi kỳ; đơn hoàn thành muộn thì NCC lập thêm bảng kê cho kỳ cuối theo BR-22.2 (Q-94, thay Q-70).
- BR-22.11: Lần thu đã xác nhận (`RECORDED`) mà ghi nhầm thì không sửa trực tiếp. NCC hủy lần thu kèm lý do; lần thu được giữ lại với trạng thái `VOIDED` và không tính vào số đã thu. Hệ thống tính lại trạng thái bảng kê, thông báo cho Admin doanh nghiệp và ghi nhật ký (NFR-09, Q-82).
- BR-22.12: NCC tự khai các phương thức thanh toán: Tiền mặt, hoặc Chuyển khoản kèm ngân hàng, số tài khoản và chủ tài khoản (bắt buộc với Chuyển khoản); ngân hàng chọn từ danh mục ngân hàng của hệ thống (kèm mã ngân hàng theo NAPAS, dùng để tạo mã VietQR, Q-93); được khai nhiều tài khoản. Phương thức không ghi trong hợp đồng, nên NCC thêm hoặc ngưng dùng một phương thức mà không phải lập lại hợp đồng, vd khi ngân hàng bị lỗi. Phương thức đã dùng cho lần thu thì không xóa được, chỉ ngưng dùng (`INACTIVE`), và không sửa được ngân hàng, số tài khoản, chủ tài khoản; muốn đổi tài khoản thì thêm phương thức mới và ngưng dùng phương thức cũ, để các lần thu cũ giữ đúng tài khoản đã nhận tiền (Q-87).
- BR-22.13: Bảng kê hiển thị cho doanh nghiệp các phương thức thanh toán đang dùng (`ACTIVE`) của NCC; doanh nghiệp chọn một phương thức khi tạo phiếu. Khi xác nhận, NCC ghi phương thức thực tế đã nhận, được khác phương thức trên phiếu (vd doanh nghiệp trả tiền mặt vì ngân hàng bị lỗi) (Q-87).
- BR-22.14: Phiếu thanh toán do Admin doanh nghiệp tạo từ bảng kê, ở trạng thái `PENDING`, có số tiền yêu cầu bằng số còn phải thu và một mã phiếu dạng PM-<năm>-<5 chữ số>, theo dãy riêng của NCC và năm tạo phiếu (vd PM-2026-00008); mã phiếu không tái sử dụng, kể cả khi lần thu bị hủy. Với Chuyển khoản, hệ thống hiển thị hộp thoại thanh toán gồm ngân hàng, số tài khoản, chủ tài khoản, số tiền, nội dung chuyển khoản do hệ thống tạo dạng <mã phiếu> <số hợp đồng không dấu và không có dấu gạch> (vd PM-2026-00008 HD20260015) và mã VietQR chứa các thông tin này; doanh nghiệp quét mã để chuyển, không tự ghi nội dung. Mã VietQR do hệ thống tạo theo chuẩn của NAPAS, không gửi dữ liệu ra dịch vụ bên ngoài. Với Tiền mặt, hộp thoại hiển thị số tiền và mã phiếu. Mỗi bảng kê có tối đa một phiếu `PENDING`; bảng kê đã `PAID` thì không tạo phiếu. Phiếu giữ `PENDING`, không có thời hạn và không tự hủy, cho tới khi NCC xác nhận đã thu thì chuyển `RECORDED`; phiếu `PENDING` không tính vào số đã thu. Giai đoạn 1 NCC xác nhận thủ công (trừ chế độ demo, BR-22.17); tự động xác nhận qua webhook thuộc giai đoạn 2 (Q-86, Q-87, Q-93).
- BR-22.15: Bảng kê ghi người lập, thời điểm lập, người gửi và thời điểm gửi (NFR-09); bảng kê chu kỳ Ngày do hệ thống lập và gửi. Khi bảng kê được gửi, hệ thống gửi email cho Admin doanh nghiệp (Q-94, thay Q-88).
- BR-22.16: Mỗi bảng kê có số dạng BK-<năm>-<5 chữ số>, cấp khi bảng kê được gửi (bảng kê nháp chưa có số), theo dãy riêng của NCC và năm gửi (vd BK-2026-00003). Năm lấy theo ngày gửi, không theo kỳ (vd bảng kê kỳ tháng 12/2026 gửi ngày 02/01/2027 mang số BK-2027-...). Số không tái sử dụng. Số bảng kê dùng để hai bên đối chiếu và hiển thị trên bảng kê, email và sổ đối soát (Q-93, Q-94).
- BR-22.17: Ở chế độ demo, hộp thoại thanh toán Chuyển khoản có nút "Xác nhận đã thanh toán" để mô phỏng việc tiền đã về. Bấm nút thì phiếu chuyển `RECORDED` với số tiền thực nhận bằng số tiền yêu cầu, phương thức Chuyển khoản, ngày nhận là hôm nay, nguồn "Mô phỏng"; bảng kê được tính lại trạng thái như bước 10, NCC nhận thông báo và vẫn hủy được lần thu (BR-22.11). Ở môi trường thật, nút này bị ẩn; NCC xác nhận thủ công cho tới khi có webhook ở giai đoạn 2 (Q-86, Q-93).

**Đặc tả use case**

| Use case: UC-22 Đối soát bảng kê và ghi nhận thanh toán | |
|---|---|
| **Mô tả:** | Chức năng "Đối soát bảng kê và ghi nhận thanh toán" cho phép NCC lập và gửi bảng kê tổng hợp giá trị các đơn đã hoàn thành theo kỳ thanh toán của hợp đồng (chu kỳ Ngày do hệ thống tự lập), cho phép doanh nghiệp tạo phiếu thanh toán, NCC xác nhận các lần thu, và cho phép hai bên theo dõi, đối soát việc thanh toán. |
| **Actor:** | NCC, Admin doanh nghiệp, Bộ hẹn giờ («system», chỉ quét hạn thanh toán) |
| **Tiền điều kiện:** | Người dùng thao tác (NCC, Admin doanh nghiệp) đã đăng nhập (UC-03); luồng 1d do Bộ hẹn giờ kích hoạt không cần đăng nhập. |
| **Hậu điều kiện:** | Luồng chính: bảng kê do NCC lập chuyển từ `DRAFT` sang `UNPAID` khi gửi và được gửi cho Admin doanh nghiệp; phiếu thanh toán được tạo ở `PENDING`, được NCC xác nhận chuyển `RECORDED` (gắn nhãn "Trễ hạn" nếu nhận sau hạn thanh toán), và bảng kê chuyển `PAID` hoặc `PARTIALLY_PAID`. Luồng 1a: bảng kê của một đơn chu kỳ Ngày được hệ thống tạo ở `UNPAID`. Luồng 1d: bảng kê quá hạn được đánh dấu `OVERDUE` và doanh nghiệp nhận email nhắc. Luồng 5b: phương thức thanh toán của NCC được lưu. Luồng 8a (chế độ demo): phiếu chuyển `RECORDED` với nguồn "Mô phỏng" và bảng kê được tính lại. Luồng 10a: lần thu bị hủy ở `VOIDED` và trạng thái bảng kê được tính lại. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Tác nhân** | **Hệ thống** |
| 1. NCC mở hợp đồng hoặc trang bảng kê, chọn "Lập bảng kê", chọn một kỳ trong danh sách các kỳ đã kết thúc còn đơn `COMPLETED` chưa vào bảng kê (vd hợp đồng giữa A và F chu kỳ Tháng, kỳ từ 12/10 đến 31/10) và bấm "Lập bảng kê". | 2. Hệ thống gom các đơn `COMPLETED` có ngày phục vụ trong kỳ và chưa vào bảng kê (BR-22.2), tính tổng tiền (vd 11.034.000đ), đề xuất hạn thanh toán (BR-22.5, vd 10/11/2026), tạo bảng kê ở `DRAFT`, ghi người lập và hiển thị bảng kê nháp. |
| 3. NCC kiểm tra bảng kê nháp, giữ hoặc sửa hạn thanh toán và bấm "Gửi bảng kê". | 4. Hệ thống kiểm tra hạn thanh toán (BR-22.5), cấp số bảng kê (BR-22.16, vd BK-2026-00003), chuyển bảng kê sang `UNPAID`, ghi người gửi, rồi gửi email và thông báo cho Admin doanh nghiệp. |
| 5. Admin doanh nghiệp mở bảng kê. | 6. Hệ thống hiển thị chi tiết theo ngày phục vụ và gói: số suất, đơn giá, giá trị, tổng tiền, hạn thanh toán, đã thu, còn phải thu, các phiếu thanh toán và các phương thức thanh toán đang dùng của NCC (BR-22.13). |
| 7. Admin doanh nghiệp chọn một phương thức thanh toán và bấm "Thanh toán". | 8. Hệ thống tạo phiếu thanh toán `PENDING` với số tiền yêu cầu bằng số còn phải thu (vd 11.034.000đ) và mã phiếu (vd PM-2026-00008), hiển thị hộp thoại thanh toán theo phương thức đã chọn: với Chuyển khoản gồm thông tin tài khoản, nội dung chuyển khoản và mã VietQR (BR-22.14), rồi thông báo cho NCC. |
| 9. Sau khi nhận tiền ngoài hệ thống, NCC mở phiếu, bấm "Xác nhận đã thu", nhập số tiền thực nhận, ngày nhận, chọn phương thức thực tế và nhập mã giao dịch (không bắt buộc với Tiền mặt). | 10. Hệ thống kiểm tra số tiền, chuyển phiếu sang `RECORDED`, tính lại số còn phải thu, chuyển bảng kê sang `PAID` nếu đã thu đủ (hoặc `PARTIALLY_PAID` nếu còn thiếu) và thông báo cho Admin doanh nghiệp. Nếu ngày nhận sau hạn thanh toán của bảng kê, lần thu được gắn nhãn "Trễ hạn" (BR-22.8). |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Tác nhân** | **Hệ thống** |
| 1a.1 Hợp đồng dùng chu kỳ Ngày: một đơn chuyển `COMPLETED` (doanh nghiệp xác nhận nhận hàng hoặc NCC đánh dấu hoàn thành). | 1a.2 Hệ thống tự lập bảng kê cho đơn đó với hạn thanh toán là ngày hoàn thành (BR-22.5), cấp số bảng kê, tạo bảng kê ở `UNPAID`, gửi email và thông báo cho Admin doanh nghiệp, rồi tiếp tục bước 5. |
| 1d.1 Bộ hẹn giờ kích hoạt tác vụ quét hạn thanh toán lúc 00:00 hằng ngày. | 1d.2 Hệ thống đánh dấu `OVERDUE` các bảng kê đã gửi, đã qua ngày hạn mà chưa thu đủ, gửi email nhắc Admin doanh nghiệp vào ngày đầu quá hạn và sau đó cứ 7 ngày một lần (BR-22.8). Kết thúc use case. |
| 3a.1 NCC sửa hạn thanh toán của bảng kê nháp và bấm "Lưu" mà chưa gửi. | 3a.2 Hệ thống kiểm tra hạn thanh toán (BR-22.5), lưu và hiển thị: "Đã lưu hạn thanh toán." Bảng kê vẫn ở `DRAFT`. Kết thúc use case. |
| 5a.1 Admin doanh nghiệp hoặc NCC mở "Sổ đối soát" và chọn khoảng ngày. | 5a.2 Hệ thống hiển thị số đặt, số giao, số chấp nhận, đơn giá, giá trị, đã thu, còn nợ theo từng ngày. Kết thúc use case. |
| 5b.1 NCC chọn "Phương thức thanh toán", thêm phương thức (Tiền mặt, hoặc Chuyển khoản kèm ngân hàng chọn từ danh mục, số tài khoản, chủ tài khoản), sửa hoặc ngưng dùng một phương thức, rồi bấm "Lưu". | 5b.2 Hệ thống kiểm tra dữ liệu, lưu phương thức (BR-22.12) và hiển thị: "Đã lưu phương thức thanh toán." Kết thúc use case. |
| 8a.1 Ở chế độ demo, Admin doanh nghiệp bấm "Xác nhận đã thanh toán" trong hộp thoại thanh toán Chuyển khoản. | 8a.2 Hệ thống ghi nhận phiếu với số tiền thực nhận bằng số tiền yêu cầu, nguồn "Mô phỏng" (BR-22.17), tính lại trạng thái bảng kê như bước 10 và thông báo cho NCC. Kết thúc use case. |
| 10a.1 NCC phát hiện một lần thu đã xác nhận bị ghi nhầm, chọn lần thu đó, bấm "Hủy lần thu" và nhập lý do. | 10a.2 Hệ thống chuyển lần thu sang `VOIDED`, tính lại số còn phải thu và trạng thái bảng kê (BR-22.11), thông báo cho Admin doanh nghiệp và hiển thị: "Đã hủy lần thu <số tiền> ngày <ngày thu>." Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 2.1 Nếu không có kỳ nào còn đơn hoàn thành chưa vào bảng kê. Hệ thống thông báo: "Không có kỳ thanh toán nào cần lập bảng kê." và kết thúc use case. |
| | 2.2 Nếu các đơn của kỳ vừa được đưa vào bảng kê khác trong lúc NCC thao tác. Hệ thống thông báo: "Các đơn của kỳ này đã được lập bảng kê." và kết thúc use case. |
| | 4.1 Nếu hạn thanh toán trước ngày lập. Hệ thống thông báo: "Hạn thanh toán không được trước ngày lập bảng kê." và quay lại bước 3. |
| | 4.2 Nếu hạn thanh toán sau ngày kết thúc hợp đồng cộng số ngày thanh toán. Hệ thống thông báo: "Hạn thanh toán không được sau <ngày>, là ngày kết thúc hợp đồng cộng <n> ngày thanh toán." và quay lại bước 3. |
| | 4.3 Nếu khi gửi, hạn thanh toán đã trước ngày gửi. Hệ thống thông báo: "Hạn thanh toán không được trước ngày gửi bảng kê." và quay lại bước 3. |
| | 5b.2.1 Nếu phương thức Chuyển khoản thiếu ngân hàng, số tài khoản hoặc chủ tài khoản. Hệ thống thông báo: "Vui lòng nhập ngân hàng, số tài khoản và chủ tài khoản." và quay lại bước 5b.1. |
| | 6.1 Nếu NCC chưa có phương thức thanh toán đang dùng. Hệ thống không hiển thị nút "Thanh toán", thông báo: "Nhà cung cấp chưa khai phương thức thanh toán." và kết thúc use case. |
| | 8.1 Nếu bảng kê đang có phiếu `PENDING`. Hệ thống thông báo: "Bảng kê đang có phiếu thanh toán chờ nhà cung cấp xác nhận." và kết thúc use case. |
| | 8.2 Nếu bảng kê đã `PAID`. Hệ thống thông báo: "Bảng kê đã được thanh toán đủ." và kết thúc use case. |
| | 10.1 Nếu số tiền không lớn hơn 0 hoặc vượt số còn phải thu. Hệ thống thông báo: "Số tiền ghi nhận không hợp lệ. Số còn phải thu là <số tiền còn phải thu>." và quay lại bước 9. |
| | 10a.2.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do hủy lần thu." và quay lại bước 10a.1. |

**Các trạng thái** (bảng kê)

| Trạng thái | Ý nghĩa |
|---|---|
| `DRAFT` | Nháp do NCC lập, chỉ NCC thấy, sửa được hạn thanh toán |
| `UNPAID` | Đã gửi, chờ thanh toán |
| `PARTIALLY_PAID` | Đã thu một phần |
| `PAID` | Đã thu đủ |
| `OVERDUE` | Quá hạn thanh toán, chưa thu đủ (gắn kèm `UNPAID` hoặc `PARTIALLY_PAID`) |

Nhãn "Trễ hạn" của lần thu (Q-94) không phải trạng thái; lần thu trễ hạn vẫn đi qua các trạng thái dưới đây.

**Các trạng thái** (lần thu, Q-82, Q-87)

| Trạng thái | Ý nghĩa |
|---|---|
| `PENDING` | Phiếu thanh toán doanh nghiệp đã tạo, chờ NCC xác nhận; không tính vào số đã thu |
| `RECORDED` | NCC đã xác nhận đã thu, tính vào số đã thu |
| `VOIDED` | NCC đã hủy vì ghi nhầm, kèm lý do; không tính vào số đã thu |

### 3.8. Kết thúc hợp đồng

#### UC-21 Kết thúc hợp đồng (hết hạn / chấm dứt)

> Module `contract`. Liên quan: UC-13, UC-16, UC-18, UC-19, UC-22, UC-29, UC-32; Q-04, Q-32, Q-66, Q-67, Q-68, Q-69, Q-70, Q-71, Q-73; NFR-06, NFR-09; Mức Should (ADR-006).

**Quy trình kết thúc hợp đồng**

- B1: 30 ngày trước ngày kết thúc, hệ thống nhắc hai bên. Muốn hợp tác tiếp thì hai bên lập hợp đồng mới (UC-18), lập được ngay khi hợp đồng cũ còn hiệu lực.
- B2: Muốn kết thúc sớm, một bên gửi yêu cầu chấm dứt kèm lý do và ngày chấm dứt: đề xuất thỏa thuận (bên kia xác nhận hoặc từ chối), hoặc thông báo đơn phương (không cần bên kia đồng ý, nhưng phải báo trước đủ số ngày trong hợp đồng).
- B3: Khi có ngày chấm dứt, hợp đồng chuyển Sắp chấm dứt và vẫn vận hành bình thường tới hết ngày đó. Bên thông báo đơn phương được rút lại trước ngày chấm dứt.
- B4: Hết ngày kết thúc hoặc ngày chấm dứt, hệ thống chuyển hợp đồng sang Hết hạn hoặc Đã chấm dứt, hủy các lượt đặt chưa chốt của những ngày sau đó và báo nhân viên. NCC lập bảng kê cho kỳ cuối (UC-22).
- B5: Hợp đồng đã xác nhận mà chưa có hiệu lực thì hai bên hủy được theo thỏa thuận. Khi không còn hợp đồng chưa kết thúc, mỗi bên kết thúc được quan hệ hợp tác.

**Quy tắc nghiệp vụ**

- BR-21.1: 30 ngày trước ngày kết thúc, hệ thống gửi email nhắc hai bên; đây là nhắc nhở, không phải thời hạn bắt buộc. Hệ thống không tự gia hạn. Gia hạn bằng phụ lục (UC-20, Q-04) thuộc giai đoạn 2; giai đoạn 1 hai bên lập hợp đồng mới (UC-18).
- BR-21.2: Từ 00:00 ngày sau ngày kết thúc, hợp đồng `ACTIVE` chuyển `EXPIRED`. Các tác vụ theo lịch chạy đúng giờ, chạy lại không tạo trùng và tự chạy bù khi server khởi động lại (NFR-06).
- BR-21.3: Chấm dứt trước hạn có hai cách, cách nào cũng bắt buộc ghi lý do và ngày chấm dứt. Thỏa thuận: một bên đề xuất, bên kia xác nhận; bên kia từ chối thì hợp đồng tiếp tục, và bên đề xuất có thể chuyển sang chấm dứt đơn phương. Đơn phương: một bên gửi thông báo, không cần bên kia đồng ý; ngày chấm dứt không sớm hơn ngày thông báo cộng số ngày báo trước ghi trong hợp đồng.
- BR-21.4: Ngày chấm dứt là ngày phục vụ cuối cùng; phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (Q-69). Đề xuất thỏa thuận chỉ xác nhận được khi ngày chấm dứt đề xuất vẫn thỏa điều kiện này (G-28).
- BR-21.5: Mỗi hợp đồng có tối đa một yêu cầu chấm dứt đang mở: một thông báo đơn phương hoặc một đề xuất thỏa thuận. Bên kia chỉ gửi được yêu cầu khác khi yêu cầu đó đã được rút hoặc bị từ chối. Bên đề xuất thỏa thuận được rút đề xuất khi bên kia chưa phản hồi (Q-69).
- BR-21.6: Từ lúc có ngày chấm dứt tới hết ngày đó, hợp đồng ở `TERMINATING`: vẫn hiệu lực và vận hành bình thường; các trang của hợp đồng hiện cảnh báo "Hợp đồng sẽ chấm dứt sau ngày …". Bên thông báo đơn phương được rút lại thông báo trước ngày chấm dứt; khi đó hợp đồng trở lại `ACTIVE` (Q-32).
- BR-21.7: Từ 00:00 ngày sau ngày chấm dứt, hợp đồng chuyển `TERMINATED`. Khi hợp đồng `EXPIRED` hoặc `TERMINATED`: không khởi tạo được thực đơn tuần, không mở ca, không đặt món cho các ngày sau ngày phục vụ cuối; lượt đặt chưa chốt của những ngày đó bị hủy và nhân viên nhận thông báo; các đơn đã chốt vẫn giao nhận và thanh toán bình thường (Q-69).
- BR-21.8: NCC lập bảng kê cho kỳ cuối gồm các đơn đã hoàn thành; đơn hoàn thành sau đó thì NCC lập thêm một bảng kê cho kỳ cuối (UC-22, Q-94).
- BR-21.9: Hợp đồng `CONFIRMED` (chờ hiệu lực) hủy được theo thỏa thuận: một bên đề xuất kèm lý do, bên kia xác nhận thì hợp đồng chuyển `CANCELLED`; bên kia từ chối thì hợp đồng giữ nguyên. Khung và thực đơn tuần đã lập cho hợp đồng không còn dùng; lượt đặt chưa chốt (nếu ca của ngày đầu đã mở) bị hủy và nhân viên nhận thông báo (Q-68, Q-73).
- BR-21.10: Quan hệ hợp tác vẫn còn khi hợp đồng hết hạn hoặc chấm dứt; hai bên lập hợp đồng mới mà không cần kết nối lại. Hợp đồng mới lập và xác nhận được khi hợp đồng cũ còn hiệu lực, miễn thời hạn không giao nhau (Q-67).
- BR-21.11: Mỗi bên kết thúc được quan hệ hợp tác khi giữa hai bên không còn hợp đồng chưa kết thúc (từ `DRAFT` tới `TERMINATING`). Quan hệ chuyển `ENDED`; bảng giá `PENDING` chuyển `CANCELLED`; lịch sử bảng giá, hợp đồng, đơn hàng và bảng kê giữ nguyên; bên kia nhận thông báo. Hợp tác lại bằng lời mời mới (UC-13) (Q-66).
- BR-21.12: Mọi đề xuất, thông báo, xác nhận, từ chối, rút lại và chuyển trạng thái đều gửi thông báo theo bảng sự kiện (Q-71) và được ghi nhật ký (NFR-09). Chấm dứt do nền tảng vô hiệu hóa NCC (UC-08) thuộc giai đoạn 2.

**Đặc tả use case**

| Use case: UC-21 Kết thúc hợp đồng (hết hạn / chấm dứt) | |
|---|---|
| **Mô tả:** | Chức năng "Kết thúc hợp đồng (hết hạn / chấm dứt)" cho phép doanh nghiệp và NCC chấm dứt hợp đồng trước hạn theo thỏa thuận hoặc đơn phương, hủy hợp đồng chưa có hiệu lực và kết thúc quan hệ hợp tác; đồng thời hệ thống tự nhắc và chuyển hợp đồng sang hết hạn hoặc đã chấm dứt đúng ngày. |
| **Actor:** | Admin doanh nghiệp, NCC (bên gửi yêu cầu và bên còn lại); Bộ hẹn giờ («system») |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò Admin doanh nghiệp hoặc NCC; các luồng do Bộ hẹn giờ kích hoạt không cần đăng nhập.<br>Hợp đồng giữa doanh nghiệp và NCC đang Hiệu lực hoặc Sắp chấm dứt; với luồng hủy: hợp đồng Chờ hiệu lực; với luồng kết thúc quan hệ: quan hệ hợp tác đang `ACTIVE`. |
| **Hậu điều kiện:** | Hợp đồng chuyển `TERMINATING` rồi `TERMINATED`, hoặc `EXPIRED` khi hết hạn, hoặc `CANCELLED` khi hủy trước hiệu lực; hoặc quan hệ hợp tác chuyển `ENDED`. Lượt đặt chưa chốt của các ngày ngoài thời hạn bị hủy; các bên liên quan nhận thông báo. Yêu cầu bị từ chối hoặc được rút thì hợp đồng giữ trạng thái cũ. |
| **Luồng sự kiện chính (Basic flows)** | |
| **Tác nhân** | **Hệ thống** |
| 1. Admin doanh nghiệp mở hợp đồng `ACTIVE` (vd HĐ-2026-0015) và chọn "Chấm dứt hợp đồng". | 2. Hệ thống hiển thị hai cách chấm dứt (thỏa thuận, đơn phương), số ngày báo trước của hợp đồng (30 ngày) và ngày chấm dứt sớm nhất của cách đơn phương. |
| 3. Admin chọn "Đơn phương", nhập lý do (vd "Chuyển văn phòng tới phường ngoài khu vực giao của nhà cung cấp") và ngày chấm dứt (vd 31/03/2027), rồi bấm "Gửi thông báo" (vd ngày 01/03/2027). | 4. Hệ thống kiểm tra lý do, ngày chấm dứt và việc hợp đồng chưa có yêu cầu chấm dứt đang mở. |
| | 5. Hệ thống lưu thông báo chấm dứt, chuyển hợp đồng sang `TERMINATING`, gửi thông báo cho NCC và hiển thị: "Hợp đồng <số hợp đồng> sẽ chấm dứt sau ngày <ngày chấm dứt>." Các trang của hợp đồng hiện cảnh báo này. |
| 6. Bộ hẹn giờ kích hoạt lúc 00:00 ngày sau ngày chấm dứt (vd 01/04/2027). | 7. Hệ thống chuyển hợp đồng sang `TERMINATED`, hủy các lượt đặt chưa chốt của những ngày sau ngày chấm dứt và thông báo cho nhân viên có lượt đặt, rồi thông báo cho hai bên. Bảng kê cuối được tạo theo lịch của UC-22. |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **Tác nhân** | **Hệ thống** |
| 3a.1 Admin (hoặc NCC) chọn "Thỏa thuận", nhập lý do và ngày chấm dứt, rồi bấm "Gửi đề xuất". | 3a.2 Hệ thống kiểm tra như bước 4 (không xét số ngày báo trước), lưu đề xuất, giữ hợp đồng ở `ACTIVE` và gửi thông báo cho bên còn lại. |
| 3a.3 Bên còn lại mở đề xuất và bấm "Xác nhận". | 3a.4 Hệ thống chuyển hợp đồng sang `TERMINATING` với ngày chấm dứt đã thỏa thuận, gửi thông báo cho bên đề xuất, rồi tiếp tục bước 6. |
| 3b.1 Bên còn lại mở đề xuất thỏa thuận, bấm "Từ chối" và nhập lý do. | 3b.2 Hệ thống đóng đề xuất, giữ hợp đồng ở `ACTIVE` và thông báo cho bên đề xuất; bên đề xuất có thể gửi thông báo đơn phương bằng một yêu cầu mới. Kết thúc use case. |
| 3c.1 Khi bên còn lại chưa phản hồi, bên đề xuất bấm "Rút đề xuất". | 3c.2 Hệ thống đóng đề xuất, giữ hợp đồng ở `ACTIVE` và thông báo cho bên còn lại. Kết thúc use case. |
| 6a.1 Trước ngày chấm dứt, bên đã gửi thông báo đơn phương bấm "Rút lại thông báo". | 6a.2 Hệ thống đóng thông báo chấm dứt, chuyển hợp đồng về `ACTIVE`, bỏ cảnh báo và thông báo cho bên còn lại (Q-32). Kết thúc use case. |
| 1a.1 Bộ hẹn giờ kích hoạt lúc 00:00 hằng ngày. | 1a.2 Với hợp đồng `ACTIVE` còn đúng 30 ngày tới ngày kết thúc, hệ thống gửi email nhắc hai bên. Với hợp đồng `ACTIVE` đã qua ngày kết thúc (vd 00:00 ngày 12/10/2027 với hợp đồng kết thúc 11/10/2027), hệ thống chuyển sang `EXPIRED` và thông báo cho hai bên; NCC lập bảng kê cho kỳ cuối theo UC-22. Kết thúc use case. |
| 1b.1 Admin doanh nghiệp hoặc NCC mở hợp đồng `CONFIRMED`, chọn "Đề xuất hủy hợp đồng" và nhập lý do (vd "Ghi nhầm địa chỉ giao là tầng 6 thay vì tầng 8"). | 1b.2 Hệ thống lưu đề xuất hủy và gửi thông báo cho bên còn lại. |
| 1b.3 Bên còn lại mở đề xuất và bấm "Xác nhận hủy". | 1b.4 Hệ thống chuyển hợp đồng sang `CANCELLED`; khung và thực đơn tuần của hợp đồng không còn dùng; lượt đặt chưa chốt bị hủy và nhân viên nhận thông báo; hệ thống thông báo cho hai bên. Kết thúc use case. |
| 1c.1 Bên còn lại mở đề xuất hủy, bấm "Từ chối" và nhập lý do. | 1c.2 Hệ thống đóng đề xuất, giữ hợp đồng ở `CONFIRMED` và thông báo cho bên đề xuất. Kết thúc use case. |
| 1d.1 Admin doanh nghiệp hoặc NCC mở "Đối tác", chọn bên kia và bấm "Kết thúc quan hệ hợp tác" (vd năm 2028, sau khi hợp đồng đã hết hạn, An Phát không muốn nhận bảng giá mới của Phúc Lộc). | 1d.2 Hệ thống kiểm tra hai bên không còn hợp đồng chưa kết thúc, chuyển quan hệ sang `ENDED`, chuyển bảng giá `PENDING` (nếu có) sang `CANCELLED`, giữ nguyên lịch sử và thông báo cho bên còn lại. Kết thúc use case. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do chấm dứt." và quay lại bước 3. |
| | 4.2 Nếu ngày chấm dứt không từ ngày mai trở đi, hoặc không trước ngày kết thúc. Hệ thống thông báo: "Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (<ngày kết thúc>)." và quay lại bước 3. |
| | 4.3 Nếu chấm dứt đơn phương mà ngày chấm dứt sớm hơn ngày thông báo cộng số ngày báo trước. Hệ thống thông báo: "Hợp đồng quy định báo trước <số ngày báo trước> ngày. Ngày chấm dứt sớm nhất là <ngày chấm dứt sớm nhất>." và quay lại bước 3. |
| | 4.4 Nếu hợp đồng đang có một yêu cầu chấm dứt chưa xử lý. Hệ thống thông báo: "Hợp đồng đang có một yêu cầu chấm dứt chưa xử lý. Bạn chỉ gửi được yêu cầu khác khi yêu cầu đó đã được rút hoặc bị từ chối." và kết thúc use case. |
| | 3a.4.1 Nếu khi xác nhận, ngày chấm dứt đề xuất không còn từ ngày mai trở đi. Hệ thống thông báo: "Ngày chấm dứt đề xuất đã qua. Bên đề xuất cần rút và gửi đề xuất mới." và kết thúc use case. |
| | 1b.4.1 Nếu hợp đồng đã chuyển `ACTIVE` trước khi bên còn lại xác nhận hủy. Hệ thống thông báo: "Hợp đồng đã có hiệu lực nên không hủy được. Vui lòng dùng chức năng chấm dứt hợp đồng." và kết thúc use case. |
| | 1d.2.1 Nếu hai bên còn hợp đồng chưa kết thúc. Hệ thống thông báo: "Hai bên còn hợp đồng chưa kết thúc (<danh sách số hợp đồng>). Chỉ kết thúc quan hệ hợp tác khi không còn hợp đồng nào đang soạn, chờ xác nhận, chờ hiệu lực hoặc hiệu lực." và kết thúc use case. |

**Câu thông báo khi thao tác thành công** (bổ sung 26/11/2026 theo thiết kế đợt 9 mục 2, đề xuất 5)

| Tình huống | Câu thông báo |
|---|---|
| Gửi đề xuất chấm dứt theo thỏa thuận | "Đã gửi đề xuất chấm dứt hợp đồng <số hợp đồng>." |
| Gửi đề xuất hủy hợp đồng | "Đã gửi đề xuất hủy hợp đồng <số hợp đồng>." |
| Xác nhận hủy hợp đồng | "Đã hủy hợp đồng <số hợp đồng>." |
| Từ chối đề xuất | "Đã từ chối đề xuất." |
| Rút đề xuất | "Đã rút đề xuất." |
| Rút lại thông báo đơn phương | "Đã rút lại thông báo chấm dứt. Hợp đồng <số hợp đồng> tiếp tục hiệu lực." |
| Kết thúc quan hệ hợp tác | "Đã kết thúc quan hệ hợp tác với <tên bên kia>." |
| Thiếu lý do hủy; thiếu lý do từ chối; lý do quá dài | "Vui lòng nhập lý do hủy."; "Vui lòng nhập lý do từ chối."; "Lý do tối đa 1000 ký tự." |

**Các trạng thái** (hợp đồng; quan hệ hợp tác; bảng giá)

| Trạng thái | Ý nghĩa |
|---|---|
| `CONFIRMED` | Doanh nghiệp đã xác nhận, chưa tới ngày bắt đầu; hủy được theo thỏa thuận |
| `ACTIVE` | Hiệu lực |
| `TERMINATING` | Đã có ngày chấm dứt (thỏa thuận hoặc đơn phương), vẫn hiệu lực và vận hành bình thường |
| `EXPIRED` | Đã qua ngày kết thúc |
| `TERMINATED` | Đã chấm dứt trước hạn, từ 00:00 ngày sau ngày chấm dứt |
| `CANCELLED` | Hai bên thỏa thuận hủy trước ngày bắt đầu, kèm lý do |
| `ENDED` (quan hệ hợp tác) | Một bên đã kết thúc quan hệ; chỉ còn lịch sử |
| `CANCELLED` (bảng giá) | Phiên bản đang chờ xác nhận bị hủy vì quan hệ hợp tác kết thúc |
