Dưới đây là tổng hợp các lỗi và sai lầm thường gặp nhất khi xây dựng sơ đồ Use Case (Use Case Diagram):

---

### 1. Lỗi về Đặt tên (Naming) & Khái niệm
* **Dùng danh từ thay vì cụm động từ:** Tên của Use Case bắt buộc phải là một cụm động từ chỉ hành vi/chức năng (ví dụ: *Đặt hàng*, *Thanh toán*). Đặt tên bằng danh từ (ví dụ: *Cà phê*, *Hóa đơn*) là sai cú pháp UML.
* **Nhầm lẫn giữa Chức danh công việc (Job Title) và Tác nhân (Actor):** Actor thể hiện **vai trò** (role) tương tác với hệ thống chứ không phải vị trí/chức danh trong tổ chức. Một người có chức danh Trưởng phòng có thể đóng vai trò giống như một Nhân viên khi cùng thao tác trên một chức năng.
* **Lầm tưởng Tổng quát hóa (Generalization) Use Case với Kế thừa Lớp trong Lập trình (OOP):** Vẽ Use Case cha là "Cà phê" và các Use Case con kế thừa là "Latte", "Cappuccino" — đây là kế thừa loại dữ liệu/đối tượng trong lập trình chứ không phải là kế thừa hành vi chức năng.

---

### 2. Lỗi xác định Actor (Tác nhân)
* **Đưa người tương tác gián tiếp làm Actor:** Chọn đối tượng không trực tiếp thao tác với phần mềm đang phát triển. *Ví dụ:* Trong hệ thống làm thủ tục chuyến bay do nhân viên quầy vận hành, Khách hàng là người nhận dịch vụ ngoài thực tế nhưng không trực tiếp thao tác trên phần mềm, do đó Khách hàng không phải là Actor của hệ thống đó.
* **Nhầm các thành phần bên trong hệ thống thành Actor:** Actor bắt buộc phải là thực thể (người hoặc hệ thống bên ngoài) nằm ngoài ranh giới hệ thống tương tác vào hệ thống.

---

### 3. Lỗi Phân rã chức năng quá mức & Sa đà vào chi tiết (Over-detailing)
* **Xem thao tác giao diện (UI) hoặc nút bấm là Use Case:** Biến các hành động nhỏ lẻ như *"Click nút Login"*, *"Nhập văn bản"*, *"Mở menu"* thành Use Case. Use Case phải biểu diễn một đơn vị công việc hoàn chỉnh mang lại giá trị/mục tiêu có ý nghĩa cho Actor.
* **Coi Mô-đun phần mềm hoặc các thao tác CRUD nhỏ nhặt là Use Case:** Nhầm lẫn danh mục/phân hệ phần mềm hoặc liệt kê quá chi tiết các Use Case quản lý nhỏ lẻ lặp đi lặp lại (như *Thêm/Sửa/Xóa* thông tin cơ bản) làm rối sơ đồ.
* **Cố gắng thể hiện mọi kịch bản vào một bản vẽ:** Việc đưa quá nhiều chức năng phụ hoặc kịch bản chi tiết vào một sơ đồ duy nhất khiến bản vẽ trở nên phức tạp, mất đi tính tập trung vào các quy trình nghiệp vụ cốt lõi.

---

### 4. Lỗi về Mối quan hệ & Chiều mũi tên (Relationships & Arrows)
* **Vẽ ngược chiều mũi tên `<<include>>`:** Mũi tên nét đứt phải trỏ từ **Base Use Case \\(\rightarrow\\) Included Use Case** (biểu thị Base Use Case bắt buộc phải chứa/thực hiện Included Use Case). Lỗi phổ biến là trỏ ngược lại hoặc nhầm `<<include>>` là "bước tiếp theo" trong quy trình.
* **Vẽ ngược chiều mũi tên `<<extend>>`:** Mũi tên nét đứt phải trỏ từ **Extending Use Case \\(\rightarrow\\) Base Use Case** (chức năng tùy chọn/rẽ nhánh chèn vào Base Use Case).
* **Dùng sai quan hệ Association:** Vẽ đường nối Association giữa các Use Case với nhau (Association chỉ được dùng để kết nối giữa Actor và Use Case).
* **Nối trực tiếp Use Case con với Actor:** Trong quan hệ kế thừa (Generalization), nối trực tiếp Use Case con với biểu tượng Actor thay vì để Use Case con kế thừa từ Use Case cha.
<!-- * **Lạm dụng `<<include>>` / `<<extend>>` để chẻ nhỏ chức năng:** Phân rã một Use Case thành nhiều Use Case quá nhỏ khiến từng Use Case đơn lẻ không còn mang lại giá trị độc lập. -->

---

### 5. Nhầm lẫn Sơ đồ Use Case với Sơ đồ Quy trình & Thiết kế chi tiết
* **Coi Use Case Diagram là Sơ đồ Luồng công việc (Process Model / Activity Diagram):** Ngộ nhận các Use Case thể hiện thứ tự thực hiện trước - sau theo thời gian. Sơ đồ Use Case chỉ thể hiện cấu trúc mối quan hệ chức năng, không biểu diễn trình tự thời gian.
* **Mô tả cách thức xử lý nội bộ hệ thống (System Design / How):** Đưa logic xử lý bên trong, cấu trúc cơ sở dữ liệu hay thuật toán vào mô hình Use Case. Use Case chỉ tập trung vào góc nhìn "Hộp đen" (Black-box) — hệ thống làm **gì** (WHAT) cho người dùng chứ không phải làm **như thế nào** (HOW).
* **Mô tả các tương tác ngoài phạm vi hệ thống:** Đưa các bước giao tiếp nghiệp vụ thực tế giữa người với người không đi qua phần mềm vào sơ đồ.

---

### 6. Lỗi về Ranh giới hệ thống (System Boundary) & Bố cục
* **Thiếu hoặc không đặt tên ranh giới hệ thống (System Boundary):** Quên vẽ khung Boundary hoặc không đặt tên cho hệ thống, làm mờ nhạt phạm vi ranh giới bên trong và bên ngoài phần mềm.
* **Bố cục rối rắm, chéo dây:** Đặt các Use Case chính ở góc khiến các đường liên kết cắt ngang qua nhau. *Mẹo:* Đặt Use Case trung tâm (có nhiều mối quan hệ nhất) vào giữa sơ đồ để các đường nối gọn gàng và dễ theo dõi hơn.


### Tài liệu tham khảo
1. https://t4tutorials.com/common-mistakes-of-use-case-diagrams/

2. https://www.modernanalyst.com/Community/CommunityBlog/tabid/182/ID/3436/Top-10-mistakes-in-Use-Case-Modelling.aspx

3. https://www.bridging-the-gap.com/7-use-case-writing-mistakes/

4. https://www.youtube.com/watch?v=kcf_B2JRcYs

5. https://www.youtube.com/watch?v=4emxjxonNRI

6. https://www.youtube.com/watch?v=ZgpinqNGzNM