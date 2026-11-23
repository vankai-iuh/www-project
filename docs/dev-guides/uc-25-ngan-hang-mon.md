# UC-25 Quản lý ngân hàng món và nhóm món

> Giai đoạn 3, module `menu`, mức Must. Cần có trước: UC-02 (nhà cung cấp và bộ nhóm món mặc định), 0.8 (ảnh). Làm song song với giai đoạn 2. Đặc tả: UC-25.

## 1. Mục tiêu

Nhà cung cấp quản lý danh mục nhóm món và ngân hàng món (mã, tên, các nhóm món, mô tả, ảnh, trạng thái), để dùng khi khai cơ cấu suất (UC-28) và điền thực đơn tuần (UC-29). Giữ được quy tắc "mỗi dòng thực đơn chỉ chứa món thuộc nhóm của dòng" khi sửa món.

## 2. Tổng quan

| Đối tượng | Thuộc tính | Quy tắc chính |
|---|---|---|
| Nhóm món (`dish_category`) | mã, tên, trạng thái | Mã duy nhất trong nhà cung cấp; ngừng dùng chỉ chặn dùng mới (BR-25.6) |
| Món (`dish`) | mã, tên, mô tả, ảnh, trạng thái | Mã duy nhất trong nhà cung cấp (BR-25.1); thuộc một hoặc nhiều nhóm (BR-25.2) |
| Quan hệ món với nhóm (`dish_dish_category`) | | Nhiều–nhiều; thêm nhóm luôn được, bỏ nhóm có thể bị chặn (BR-25.7) |

Trạng thái món: `ACTIVE`, `INACTIVE`. Món đã dùng trong thực đơn tuần không xóa được, chỉ ngừng sử dụng (BR-25.5).

Một số kiểm tra của UC này cần dữ liệu của UC-27 (món mặc định) và UC-29 (ô thực đơn tuần). Khi làm UC-25 trước, các truy vấn đó trả 0 vì bảng còn trống; vẫn viết đủ để không phải quay lại.

## 3. Các vấn đề cần giải quyết

1. **Bỏ một nhóm khỏi món đang được dùng** (BR-25.7): nếu món nằm ở ô thực đơn tuần từ hôm nay trở đi thuộc nhóm đó, hoặc là món mặc định của cơ cấu món thuộc nhóm đó, thì chặn và liệt kê các chỗ đang dùng (câu 3a.2.1 có số ô và số món mặc định).
2. **"Đã được dùng"** để quyết xóa hay chỉ ngừng sử dụng: món từng xuất hiện ở bất kỳ ô thực đơn tuần nào (kể cả ngày đã qua).
3. **Ngừng sử dụng** không gỡ món khỏi ô đã điền; liệt kê các ô từ hôm nay và các thực đơn phục vụ dùng món làm mặc định để nhà cung cấp tự đổi (BR-25.5).
4. **Món chưa có nhóm** vẫn lưu được nhưng cần cảnh báo và xác nhận (4a.1).
5. **Lọc danh sách theo nhóm.**

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Khi lưu món, tính các nhóm bị bỏ (tập cũ trừ tập mới); với mỗi nhóm bị bỏ, đếm ô `menu_cell` (dòng có cơ cấu món thuộc nhóm đó, ngày phục vụ từ hôm nay, đang chứa món) và `default_dish` (cơ cấu món thuộc nhóm đó, món là món này) |
| 2 | `exists` trên `menu_cell` có `dish_id` là món |
| 3 | Sau khi chuyển `INACTIVE`, trả kèm danh sách chỗ đang dùng trong phản hồi |
| 4 | Frontend hỏi xác nhận trước khi gửi; backend nhận cờ `confirmNoCategory`, thiếu cờ thì trả 400 câu 4a.1 |
| 5 | Truy vấn món nối bảng quan hệ, lọc theo `categoryId` và trạng thái; không phân trang (thiết kế mục 8.4) |

## 5. Các bước thực hiện

> Viết lại ngày 20/11/2026 theo mã đã dựng trong `development/` (`/orchestrate UC-25`). Đường dẫn backend tính từ `development/backend/src/main/java/www/n14/`, frontend từ `development/frontend/`. Hợp đồng API ở `design/ui/UC-25-ngan-hang-mon.md` mục 9 và `design/api.md` (các dòng UC-25).

### Bước 1. Migration V9 và mô hình

- Mục đích: mã món duy nhất trong một nhà cung cấp và có cột lưu khóa ảnh.
- File: `development/backend/src/main/resources/db/migration/V9__dish_bank.sql`; `design/tools/domain_model.py` (chạy `python3 design/database/tools/gen_erd.py` để sinh lại `design/database/schema.sql` và ảnh ERD).
- Làm:
  - `CREATE UNIQUE INDEX ux_dish_supplier_code ON dish (supplier_id, code);`
  - `ALTER TABLE dish RENAME COLUMN image_url TO image_file_key;` (cùng cách đặt tên với `supplier.avatar_file_key` ở V8). Trong `domain_model.py`, `Dish.imageUrl` đổi thành `imageFileKey`.
- Vì sao: không sửa V1. Chỉ mục duy nhất của `dish_category (supplier_id, code)` và bộ tám nhóm mặc định đã có từ V6 (UC-02), không làm lại.
- Kiểm tra: Flyway chạy khi test khởi động; `git diff design/database/schema.sql` chỉ đổi đúng một cột.

### Bước 2. Entity

- Mục đích: ánh xạ bảng `dish` và thêm thao tác cho nhóm món.
- File: `entity/menu/Dish.java` (mới), `entity/menu/DishCategory.java` (sửa).
- Làm:
  - `Dish`: `@ManyToMany @JoinTable(name = "dish_dish_category", joinColumns = @JoinColumn(name = "dish_id"), inverseJoinColumns = @JoinColumn(name = "dish_category_id")) Set<DishCategory> categories`; trạng thái dùng `RecordStatus` có sẵn; `update(name, description, categories)` không nhận mã; `changeImage(key)` trả khóa ảnh cũ; `deactivate()`, `activate()`.
  - Đặt `@org.hibernate.annotations.DynamicUpdate` trên `Dish`.
  - `DishCategory`: thêm `static create(code, name, supplier)`, `rename`, `deactivate`, `activate`.
- Vì sao: Hibernate chạy `ddl-auto: validate` nên tên trường phải khớp cột (`imageFileKey` ứng với `image_file_key`). Bảng không có cột version; không có `@DynamicUpdate` thì lần PUT sửa tên ghi lại mọi cột, chạy cùng lúc với lần tải ảnh sẽ ghi lại khóa ảnh cũ đã bị xóa.
- Kiểm tra: test khởi động không báo lỗi kiểm schema.

### Bước 3. Repository

- Mục đích: truy vấn danh sách, sở hữu và "chỗ đang dùng".
- File: `repository/menu/DishRepository.java` (mới), `repository/menu/DishCategoryRepository.java` (sửa).
- Làm:
  - `DishCategoryRepository`: `findBySupplierIdOrderByCode`, `findByIdAndSupplierId`, `findBySupplierIdAndIdIn`, `existsBySupplierIdAndCode`.
  - `DishRepository.findForList`: `select distinct d from Dish d left join fetch d.categories where d.supplier.id = :supplierId and (:status is null or d.status = :status) and (:categoryId is null or exists (select 1 from d.categories c where c.id = :categoryId)) order by d.code`; thêm `findByIdAndSupplierId`, `existsBySupplierIdAndCode`.
  - SQL gốc (chưa có entity cho `menu_cell` và các bảng liên quan): `findCells` nối `menu_cell`, `shift_day`, `meal_shift`, `meal_type`, `dish_structure_item`, điều kiện `sd.service_date >= :from and (cast(:categoryId as bigint) is null or dsi.dish_category_id = :categoryId)`; `findDefaults` nối `default_dish`, `serving_menu`, `dish_structure_item`; alias trong ngoặc kép (`as "serviceDate"`) để khớp getter của projection `CellRow`, `DefaultRow`.
  - `usedInWeeklyMenu(supplierId, dishId)`: `select exists (... menu_cell ...) or exists (... meal_registration_dish ...)`; `usedAsDefault(supplierId, dishId)`.
  - Mọi câu SQL gốc nhận `supplierId` và nối `join dish d on d.id = mc.dish_id and d.supplier_id = :supplierId` (tương tự với `default_dish`, `meal_registration_dish`).
- Vì sao: `join fetch` tránh N+1 khi trả nhóm của từng món. `cast(... as bigint)` để PostgreSQL xác định được kiểu khi tham số là null. Truy vấn tự lọc theo nhà cung cấp vì UC-27, UC-29 sẽ gọi lại, không dựa vào việc người gọi đã kiểm sở hữu (NFR-10). `meal_registration_dish.dish_id` có khóa ngoại tới `dish`; bỏ sót thì xóa món sẽ lỗi 500.
- Kiểm tra: các test chỗ đang dùng ở bước 7.

### Bước 4. DTO

- Mục đích: kiểm dữ liệu vào và định hình JSON theo hợp đồng.
- File: `dto/menu/{OnCreate, DishRequest, DishCategoryRequest, DishResponse, DishCategoryResponse, DishUsage, DishDeactivationResponse}.java`.
- Làm:
  - Compact constructor của hai request: `code = code == null ? null : code.strip().toUpperCase(Locale.ROOT)`, trim tên; `categoryIds` null đổi thành `List.of()`, tối đa 100 phần tử.
  - Trên `code`: `@NotBlank(message = "Vui lòng nhập mã món.", groups = OnCreate.class)` và `@Pattern(regexp = "^[A-Z0-9_]{0,20}$", message = "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự.", groups = OnCreate.class)`; tên tối đa 255, mô tả tối đa 1000.
  - `DishResponse { id, code, name, description, hasImage, status, categories }` (không trả khóa ảnh); `DishUsage { cells, defaults }` với hai record con `Cell`, `DefaultDish`; `DishDeactivationResponse { dish, usage }`.
- Vì sao: Pattern cho phép chuỗi rỗng (`{0,20}`) để chuỗi rỗng chỉ nhận câu bắt buộc. Nhóm `OnCreate` giúp PUT bỏ qua mã mà vẫn dùng chung record. Không đặt phương thức `isEmpty()` trong record `DishUsage`, vì Jackson sẽ thêm thuộc tính `empty` vào JSON.
- Kiểm tra: test 400 kiểm `errors.code`, `errors.name`, `errors.description`, `errors.categoryIds`.

### Bước 5. Service

- Mục đích: logic nghiệp vụ và truy vấn chỗ đang dùng dùng lại được.
- File: `service/menu/DishCategoryService.java`, `service/menu/DishService.java`.
- Làm:
  - `own(supplierId, id)` dùng `findByIdAndSupplierId`, không thấy thì 404 "Không tìm thấy món." hoặc "Không tìm thấy nhóm món."; mọi thao tác theo id gọi `own` trước.
  - Tạo mới: `existsBySupplierIdAndCode` thì 409; rồi `saveAndFlush` trong `try`, `catch (DataIntegrityViolationException e) { if (violates(e, "ux_dish_supplier_code")) throw duplicateCode(); throw e; }`. `DishCategoryService.violates` kiểm `e.getCause() instanceof org.hibernate.exception.ConstraintViolationException c && name.equals(c.getConstraintName())`. Lỗi 409 trùng mã kèm `errors.code`.
  - `resolveCategories`: danh sách rỗng mà `confirmNoCategory` khác `true` thì 400 "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn."; id thiếu hoặc không thuộc nhà cung cấp (`findBySupplierIdAndIdIn`, so số lượng) thì 404; nhóm `INACTIVE` không có trong tập nhóm cũ của món thì 400 "Nhóm món <tên> đã ngừng dùng.".
  - `update`: nhóm bị bỏ là nhóm cũ trừ nhóm mới, sắp theo mã; với từng nhóm gọi `usageFrom(supplierId, dishId, categoryId, today)`, có kết quả thì 409 câu 3a.2.1 (ghép số ô, số món mặc định, tên nhóm) kèm `Map.of("usage", usage)`.
  - `deactivate`: chuyển `INACTIVE`, trả `usageFrom(supplierId, dishId, null, today)` (mọi nhóm).
  - `delete`: `usedInWeeklyMenu` thì 409 câu 3d.2.1; `usedAsDefault` thì 409 "Món đang là món mặc định của thực đơn phục vụ nên không xóa được. Bạn có thể chọn Ngừng sử dụng."; còn lại `dishes.delete(dish)` (JPA xóa luôn dòng bảng nối) và `files.deleteAfterCommit(key)`.
  - Ảnh: kiểm file rỗng, tối đa 5 MB, `files.detect` là JPG hoặc PNG; rồi `own`; rồi `files.save(file, "dish").key()`; khóa cũ xóa sau commit.
  - "Hôm nay" là `LocalDate.now(clock)` với bean `Clock` giờ Asia/Ho_Chi_Minh.
  - `public DishUsage usageFrom(long supplierId, Long dishId, Long categoryId, LocalDate from)`, `categoryId` null nghĩa là mọi nhóm.
- Vì sao: `saveAndFlush` để lỗi chỉ mục duy nhất nổ ngay trong `try`, không nổ lúc commit. Chỉ đổi thành câu trùng mã khi đúng tên chỉ mục, để lỗi khóa ngoại hay NOT NULL không bị báo sai. Lưu file sau khi kiểm sở hữu để không ghi file cho món của nhà cung cấp khác.
- Kiểm tra: `./mvnw -q compile`.

### Bước 6. Controller, phân quyền, xử lý lỗi

- Mục đích: mở API theo hợp đồng, chỉ cho `SUPPLIER_ADMIN`.
- File: `controller/menu/DishCategoryController.java`, `controller/menu/DishController.java`, `config/SecurityConfig.java`, `exception/GlobalExceptionHandler.java`; thêm các dòng UC-25 vào `design/api.md`.
- Làm:
  - POST dùng `@Validated({Default.class, OnCreate.class}) @RequestBody`, PUT dùng `@Valid`; `supplierId` lấy từ `CurrentUser.get().supplierId()`, không lấy từ đường dẫn hay body.
  - GET ảnh trả `inline`, tên file là mã món, `Content-Type` theo loại ảnh, `Cache-Control: no-store` (như ảnh đại diện UC-11).
  - SecurityConfig: `.requestMatchers("/api/menu/dishes/**", "/api/menu/dish-categories/**").hasRole("SUPPLIER_ADMIN")` đặt trước `/api/**`.
  - GlobalExceptionHandler: file ảnh món vượt giới hạn multipart trả 400 câu ảnh với `errors.file`.
- Vì sao: đặt quy tắc sau `/api/**` thì mọi người đã đăng nhập đều vào được. MockMvc không áp giới hạn multipart nên nhánh này chỉ có tác dụng trên server thật.
- Kiểm tra: test phân quyền 401, 403.

### Bước 7. Test backend

- Mục đích: phủ luồng chính, từng ngoại lệ, chặn nhà cung cấp khác, phân quyền.
- File: `development/backend/src/test/java/www/n14/menu/DishBankTests.java`, `DishCodeRaceTests.java`.
- Làm:
  - Nhà cung cấp tạo bằng `supplierAccount`; nhóm món chèn bằng SQL.
  - `menuContext()` chèn chuỗi company, partnership, contract_template, kitchen, contract, meal_type, meal_shift, weekly_menu; `cell(dishId, categoryId, date)` chèn shift_day, dish_structure_item, menu_cell; `defaultDish(...)` chèn serving_menu, dish_structure_item, default_dish; `registration(dishId)` chèn department, employee, shift_day, serving_menu, meal_package, portion, meal_registration, meal_registration_dish.
  - Ngày lấy theo `LocalDate.now(clock)` cho khớp service. Gọi thẳng `DishService.usageFrom` để kiểm lọc theo nhà cung cấp.
  - Test đua: `@MockitoSpyBean DishRepository` với `doReturn(false).when(dishes).existsBySupplierIdAndCode(anyLong(), anyString())`, để chỉ mục duy nhất chặn và vẫn ra đúng câu.
- Vì sao: các bảng của UC-27, UC-29 còn trống nên phải chèn thẳng. Bẫy đã gặp: test "thêm nhóm luôn được" lúc đầu vô tình bỏ nhóm Xào đang có ô ngày mai nên nhận 409; giữ đủ nhóm cũ khi chỉ muốn thêm.
- Kiểm tra: `./mvnw -q test -Dtest=DishBankTests`, rồi `./mvnw -q test` (106 test).

### Bước 8. Sinh kiểu API và tách nút chọn ảnh dùng chung

- Mục đích: có kiểu TypeScript của các endpoint mới; menu dùng lại nút chọn ảnh của UC-11.
- File: `src/lib/api/schema.d.ts` (sinh), `src/components/image-upload-button.tsx` (chuyển từ `src/features/supplier/components/`), `src/features/supplier/components/supplier-profile-form.tsx` (đổi import).
- Làm: chạy backend (`./mvnw spring-boot:run`), `npm run gen:api`, tắt backend. `mv` file nút ảnh sang `src/components`, import `@/components/image-upload-button`.
- Vì sao: quy tắc `no-restricted-paths` của ESLint cấm feature này import feature kia; phần dùng chung phải ở `src/components`.
- Kiểm tra: `npx tsc -b`, `npm run lint`.

### Bước 9. Gọi API

- Mục đích: hook truy vấn và ghi cho món, nhóm món, ảnh.
- File: `src/features/menu/api/dishes.ts`.
- Làm:
  - Kiểu lấy từ `components["schemas"]` bọc `Required<...>` (backend đánh dấu mọi trường là tùy chọn), `categories` khai lại là `DishCategory[]`.
  - Hàm `unwrap(promise)` đổi `error` của openapi-fetch thành `ApiError` bằng `toError`; mọi hook dùng `api.GET/POST/PUT/DELETE`.
  - Query key `["dish-categories"]` và `["dishes", filter]`; mọi hook ghi làm mới cả hai key.
  - Tải ảnh: `FormData` trường `file` với `bodySerializer` như `useUploadAvatar`; xem ảnh: `parseAs: "blob"`, tạo object URL và thu hồi khi dọn.
- Vì sao: ngừng dùng nhóm đổi trạng thái trong `DishResponse.categories`, nên phải làm mới cả danh sách món. Ảnh cần token nên không gắn thẳng URL vào `src`. `ApiError.properties` giữ cả ProblemDetail nên đọc được `usage`.
- Kiểm tra: `npx tsc -b`.

### Bước 10. Schema biểu mẫu

- Mục đích: kiểm từng ô đúng câu của thiết kế mục 4.
- File: `src/features/menu/dish-schema.ts`.
- Làm: mã `z.string().trim().toUpperCase().min(1, "Vui lòng nhập mã món.").regex(/^[A-Z0-9_]{1,20}$/, "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự.")`; tên `trim().min(1).max(255)`; mô tả tối đa 1000; `categoryIds: z.array(z.number())`; schema nhóm món tương tự với câu của nhóm.
- Vì sao: Zod 4 có `trim`, `toUpperCase` nên kiểu vào và ra giống nhau, `useForm` không cần ba tham số kiểu. Ô nhập cũng tự đổi chữ hoa trong `onChange` để người dùng thấy ngay.
- Kiểm tra: Vitest ở bước 13.

### Bước 11. Hộp thoại món và các component nhỏ

- Mục đích: thêm, sửa món; hiện chỗ đang dùng; ảnh nhỏ.
- File: `src/features/menu/components/dish-form-dialog.tsx`, `dish-usage-list.tsx`, `dish-thumb.tsx`.
- Làm:
  - Hộp thoại gắn khi mở, bỏ khi đóng (`key`) nên biểu mẫu luôn mới; `dish` là state nội bộ (`useState(initial)`).
  - Nhóm hiển thị là nhóm đang dùng cộng nhóm ngừng dùng mà món đang có (kèm "(ngừng dùng)"); nhóm ngừng dùng chưa đánh dấu thì `disabled`.
  - Gửi: `handleSubmit(v => v.categoryIds.length === 0 ? setConfirming(v) : save(v, false))`; nút "Vẫn lưu" gọi `save(v, true)` kèm `confirmNoCategory`.
  - Lỗi: `err.errors` gắn vào ô; câu không có `errors` (vd 4a.1) hiện ở dòng lỗi chung; `err.properties.usage` thì hiện `DishUsageList` dưới câu 3a.2.1, dữ liệu đang nhập giữ nguyên.
  - Ảnh khi thêm: giữ `File` trong state, POST món trước rồi POST `/{id}/image`. Ảnh lỗi thì không đóng hộp thoại mà chuyển sang chế độ sửa món vừa tạo, hiện câu lỗi dưới ô Ảnh (`role="alert"`); lần tải lại thành công gọi `setImageError(undefined)`. Khi sửa, ảnh tải lên lưu ngay bằng `ImageUploadButton`, thông báo "Đã cập nhật ảnh món.".
  - `dish-thumb.tsx`: có ảnh thì dùng ảnh qua hook, không có thì ô xám với chữ cái đầu của tên.
- Vì sao: nút "Vẫn lưu" gọi `save` ngoài `handleSubmit` nên tự quản trạng thái đang lưu. Không chuyển sang chế độ sửa thì lần bấm Lưu kế tiếp gọi POST và báo trùng mã.
- Kiểm tra: `npx tsc -b`.

### Bước 12. Hai thẻ, trang và route

- Mục đích: ghép giao diện.
- File: `src/features/menu/components/dish-tab.tsx`, `category-tab.tsx`, `src/app/routes/supplier/dishes-page.tsx`, `src/app/router.tsx`.
- Làm:
  - `dish-tab.tsx`: hai ô lọc (nhóm, trạng thái); một DOM dạng lưới `md:grid-cols-[...]` (máy tính một hàng nhiều cột, điện thoại xếp thẻ); cột Mã 8rem, cột thao tác 21rem; ô mã, ô tên có `min-w-0 break-all`, `min-w-0 break-words`; mỗi nút có `aria-label` kèm tên món. Ngừng sử dụng có `usage` không rỗng thì mở hộp "Các chỗ đang dùng món" với câu "Món <tên món> đã ngừng sử dụng nhưng vẫn còn ở các chỗ sau. Vui lòng đổi món ở các chỗ này.". Hộp xóa: state `deleteBlocked` chỉ bằng true khi `ApiError.status === 409`, khi đó khóa nút Xóa và thêm nút "Ngừng sử dụng"; đặt lại mỗi lần mở hộp. Tải nhóm lỗi thì hiện câu lỗi của `categories.error`.
  - `category-tab.tsx`: danh sách mã (ô `w-40 break-all`), tên, trạng thái; thêm, sửa tên, ngừng dùng, dùng lại; ghi chú dưới tiêu đề thẻ.
  - `dishes-page.tsx`: `Tabs` đọc `useSearchParams`, `?tab=categories` chọn thẻ Nhóm món.
  - `router.tsx`: route thật thay `todo("/supplier/dishes/*")`, giữ `todo("/supplier/packages/*")` cho UC-28. Nhãn menu "Món và gói suất" giữ nguyên.
- Vì sao: một DOM dùng cho hai cỡ màn hình tránh nhân đôi nút làm `getByRole` của Playwright bị trùng. Phần tử lưới mặc định `min-width: auto`, thiếu `min-w-0` thì `break-all` không có tác dụng và mã dài đè sang cột tên. Lỗi 404 hay lỗi mạng mà khóa nút Xóa thì nút bị khóa vĩnh viễn.
- Kiểm tra: `npx tsc -b`, `npm run lint`.

### Bước 13. Vitest và Playwright

- File: `src/features/menu/components/dish-form-dialog.test.tsx`, `dish-tab.test.tsx`, `e2e/dish-bank.spec.ts`, `e2e/responsive.spec.ts`.
- Làm:
  - Vitest: stub `fetch` trả `Response` theo `pathname` và `method`; Checkbox của Radix cần stub `ResizeObserver` (như test UC-11), kiểm trạng thái bằng `aria-checked`; chọn file bằng `user.upload` vào ô ẩn có `aria-label` "Chọn ảnh" hoặc "Đổi ảnh".
  - Playwright: tạo và đăng nhập nhà cung cấp mới bằng helper của UC-11; `newSupplier` chờ tiêu đề "Ngân hàng món" hiện rồi mới `goto` tiếp; chọn tab và ô đánh dấu với `exact: true` ("Món" nằm trong "Nhóm món", "Canh" nằm trong "Canh chay"); kịch bản mã 20 ký tự so `boundingBox` của ô mã và ô tên, chỉ chạy ở máy tính. Thêm `/supplier/dishes`, `/supplier/dishes?tab=categories` vào `responsive.spec.ts`.
- Vì sao: tải lại trang gọi `/api/account/auth/refresh` với refresh token xoay vòng; `goto` thứ hai cắt ngang lần gọi đó làm mất phiên và bị đưa về trang Đăng nhập (khoảng 1 trên 24 lần trước khi sửa).
- Kiểm tra: `npx vitest run`; `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform npx playwright test dish-bank.spec.ts responsive.spec.ts --repeat-each=3` (cổng PostgreSQL của máy dựng là 5678).

## 6. Kiểm thử

| Trường hợp | Mong đợi | Test |
|---|---|---|
| Nhà cung cấp mới | Tám nhóm mặc định, sắp theo mã | Backend, E2E |
| Thêm nhóm trùng mã | 409 câu 3e.2.1 | Backend, E2E |
| Thêm món mã chữ thường; mã trùng; hai yêu cầu cùng mã cùng lúc | Mã đổi hoa, `ACTIVE`, câu "Đã thêm món …"; câu 4.1; một 201 một 409 | Backend (`DishBankTests`, `DishCodeRaceTests`), E2E |
| Thiếu mã, tên; mã sai định dạng; tên 256 ký tự; 101 nhóm | Câu từng ô; 400 `errors.name`, `errors.categoryIds` | Backend, Vitest |
| Món không có nhóm, chưa xác nhận | 400 câu 4a.1; giao diện hiện hộp xác nhận, "Vẫn lưu" mới gửi | Backend, Vitest |
| Sửa món: mã gửi kèm; nhóm của nhà cung cấp khác | Mã không đổi; 404, nhóm của món giữ nguyên | Backend |
| Nhóm ngừng dùng | Không gắn được cho món mới; món cũ giữ được, bỏ được, không đánh dấu lại được; không còn trong hộp thêm món | Backend, Vitest, E2E |
| Lọc theo nhóm và trạng thái | Đúng món, sắp theo mã | Backend, E2E |
| Bỏ nhóm Món mặn khi món ở ô hôm nay, ngày mai và là món mặc định | 409 "… 2 ô và 1 món mặc định …" kèm `usage`; giao diện hiện danh sách | Backend, Vitest |
| Bỏ nhóm khi món chỉ ở ô hôm qua hoặc ở ô của nhóm khác | Cho phép | Backend |
| Ngừng sử dụng | `INACTIVE`, ô giữ nguyên, `usage` chỉ có ô từ hôm nay; giao diện mở hộp chỗ đang dùng | Backend, Vitest, E2E |
| Xóa món có ô thực đơn tuần (kể cả ngày đã qua), đã được đặt, là món mặc định | 409 câu 3d.2.1 hoặc câu món mặc định; nút Xóa khóa, có nút Ngừng sử dụng | Backend, Vitest |
| Xóa món chưa dùng; xóa lỗi 404 | 204, xóa dòng nhóm và file ảnh; giao diện chỉ hiện câu lỗi | Backend, Vitest, E2E |
| Ảnh: PNG; PDF; rỗng; quá 5 MB; thay ảnh | Nhận; câu ảnh; câu ảnh; câu ảnh; file cũ bị xóa | Backend |
| Thêm món, ảnh lỗi | Hộp chuyển sang sửa, câu dưới ô Ảnh; tải lại thành công thì câu biến mất | Vitest |
| Nhà cung cấp G xem, sửa, xóa, tải ảnh, đổi trạng thái món hoặc nhóm của F; lọc bằng nhóm của F | 404 và dữ liệu của F không đổi; danh sách rỗng | Backend |
| `usageFrom` gọi với nhà cung cấp không sở hữu món | Rỗng | Backend |
| Không token; Admin doanh nghiệp, nhân viên, quản trị nền tảng | 401; 403 ở cả 13 endpoint | Backend |
| `DishResponse`, GET ảnh | Không có khóa ảnh; `Content-Disposition: inline`, `nosniff` | Backend |
| Mã 20 ký tự ở 1280 px | Không đè ô tên, ba nút một hàng | E2E |
| `/supplier/dishes` hai thẻ ở 375 x 812 và 1280 x 800 | Không tràn ngang | `responsive.spec.ts` |

Lệnh: backend `./mvnw -q test` (106 test); frontend `npx tsc -b`, `npm run lint`, `npx vitest run` (68 test), `npm run build`, `npm run e2e` (60 đạt, 2 bỏ qua có chủ đích).

## Ghi chú khi dựng bản tham khảo (20/11/2026)

- Dựng bằng `/orchestrate UC-25`: thiết kế giao diện và hợp đồng API chốt trước, backend và frontend làm song song (frontend dùng kiểu tạm rồi chuyển sang kiểu sinh sau khi gộp). Lần kiểm đầu QA từ chối vì E2E chập chờn (điều hướng cắt ngang lần làm mới phiên) và năm lỗi nhỏ; Security PASS kèm ba rủi ro. Vòng 1 sửa cả hai phía; vòng 2 sửa mã dài đè cột và câu lỗi ảnh không tắt. Kết quả: QA APPROVED, Security PASS.
- Quyết định đã chốt (thiết kế mục 8): mã chữ hoa `A-Z`, `0-9`, `_`, tối đa 20, không sửa được; chặn xóa món đang là món mặc định; nhóm món có "Dùng lại"; danh sách không phân trang (`shortcut`: thêm phân trang khi vượt khoảng 500 món); ảnh JPG, PNG tối đa 5 MB, chỉ nhà cung cấp xem.
- Cho UC-27, UC-29: gọi `DishService.usageFrom(supplierId, …)` để liệt kê chỗ đang dùng. Khi điền ô thực đơn tuần và đặt món mặc định phải kiểm `dish.supplier_id` là nhà cung cấp đang đăng nhập và món còn thuộc nhóm của dòng (bảng `dish` không có khóa phiên bản, một lần bỏ nhóm có thể chạy cùng lúc với lần điền ô).
- Câu hỏi còn mở (quyết khi làm UC-27): món mặc định của hợp đồng đã kết thúc vẫn được đếm, nên vẫn chặn bỏ nhóm và xóa món.
- Cho UC-29, UC-32: khi mở ảnh món cho doanh nghiệp, nhân viên, thêm `Content-Security-Policy: default-src 'none'; sandbox` cho phản hồi file hoặc mã hóa lại ảnh khi lưu (chữ ký JPG chỉ ba byte).
- Rủi ro đã chấp nhận: hai lần tải ảnh cùng lúc có thể để lại một file không còn được tham chiếu.
- Đã biết, không thuộc UC-25: tải lại trang hai lần thật nhanh có thể làm mất phiên (refresh token xoay vòng, UC-03); một lần chạy `npm run e2e` toàn bộ đã gặp ở `responsive.spec.ts` (kịch bản trang quản trị), chạy lại 10 lần đều đạt.

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-27-thuc-don-phuc-vu.md`, `uc-29-thuc-don-tuan.md` (nơi tạo dữ liệu mà các kiểm tra ở đây đọc); `uc-11-ho-so-nha-cung-cap.md` (ảnh, nút chọn ảnh); thiết kế giao diện `design/ui/UC-25-ngan-hang-mon.md`
- BR-25.1 đến BR-25.7; Q-42, Q-58, Q-59, Q-80; NFR-10
