# 0.5 Tách dữ liệu theo tenant

> Giai đoạn 0. Cần có trước: 0.4. Mục sau dùng kết quả này: mọi UC có dữ liệu của tổ chức.

## 1. Mục tiêu

Mỗi doanh nghiệp, mỗi nhà cung cấp chỉ đọc và sửa được dữ liệu của mình (BR-03.2, NFR-01, NFR-10); hợp đồng, bảng giá, đơn hàng của một cặp thì cả hai bên trong cặp đều thấy, bên thứ ba không thấy. Có một bộ kiểm thử tự động chứng minh điều này cho từng UC.

## 2. Tổng quan

Nền tảng là SaaS nhiều tổ chức dùng chung một cơ sở dữ liệu (ADR-001). "Tenant" là tổ chức sở hữu dữ liệu: `Company` hoặc `Supplier`. Có ba nhóm dữ liệu:

| Nhóm | Ví dụ | Ai được thấy |
|---|---|---|
| Của một doanh nghiệp | `employee`, `department`, `company_lock_log` | Doanh nghiệp đó (và quản trị nền tảng ở màn hình quản trị) |
| Của một nhà cung cấp | `dish`, `meal_package` mẫu, `dish_category` | Nhà cung cấp đó; một phần công khai qua hồ sơ (UC-12) |
| Của một cặp | `invitation`, `partnership`, `price_list_version`, `contract`, `meal_order`, `statement` | Doanh nghiệp và nhà cung cấp của cặp |
| Danh mục chung | `ward`, `meal_type`, `contract_template` | Mọi người |

Quyết định ở ADR-004: lọc ở tầng service theo tổ chức của người đăng nhập, không dùng `@TenantId` của Hibernate (vì nhóm dữ liệu "của một cặp" thuộc hai tenant).

## 3. Các vấn đề cần giải quyết

1. **Đoán id trên URL.** Admin doanh nghiệp B mở `/api/contract/contracts/15` trong khi hợp đồng 15 là của A. Nếu service chỉ tìm theo id thì B đọc được hợp đồng của A.
2. **Dữ liệu con.** Dòng đơn hàng, phần của gói suất không có cột tổ chức trực tiếp; phải đi qua đối tượng cha.
3. **Quên lọc.** Có 26 UC do 5 người viết; chỉ cần một API quên lọc là lộ dữ liệu.
4. **Lộ sự tồn tại.** Trả 403 "không có quyền" cho hợp đồng của người khác cũng cho biết hợp đồng đó tồn tại.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Mọi truy vấn đối tượng theo id đều kèm điều kiện tổ chức: `findByIdAndCompanyId`, `findByIdAndSupplierId`, hoặc truy vấn kiểm "thuộc cặp" cho dữ liệu của cặp |
| 2 | Lấy đối tượng gốc có cột tổ chức trước (ví dụ đơn hàng qua hợp đồng), rồi mới thao tác đối tượng con qua gốc |
| 3 | Một lớp `CurrentUser` duy nhất; bộ kiểm thử chéo tenant bắt buộc cho mỗi UC; người duyệt pull request kiểm mục này |
| 4 | Không thuộc tổ chức thì trả 404 như không tồn tại |

## 5. Các bước thực hiện

### Bước 1. `CurrentUser`

```java
public record CurrentUser(Long accountId, AccountType type, Role role,
                          Long companyId, Long supplierId, Long employeeId) {

    public Long requireCompanyId() {
        if (companyId == null) throw BusinessException.notFound();
        return companyId;
    }
    public Long requireSupplierId() {
        if (supplierId == null) throw BusinessException.notFound();
        return supplierId;
    }
}
```

Một bean `CurrentUserProvider` đọc đối tượng này từ `SecurityContextHolder` (được tạo ở mục 0.4 bước 3). Service nhận `CurrentUser` qua provider, không đọc id tổ chức từ yêu cầu HTTP.

### Bước 2. Mẫu truy vấn theo từng nhóm dữ liệu

Dữ liệu của một tổ chức:

```java
interface DishRepository extends JpaRepository<Dish, Long> {
    Optional<Dish> findByIdAndSupplierId(Long id, Long supplierId);
    Page<Dish> findBySupplierId(Long supplierId, Pageable page);
}
```

Dữ liệu của một cặp (ví dụ hợp đồng):

```java
@Query("""
    select c from Contract c
    where c.id = :id
      and (c.partnership.company.id = :companyId or c.partnership.supplier.id = :supplierId)
    """)
Optional<Contract> findVisible(Long id, Long companyId, Long supplierId);
```

Với người dùng doanh nghiệp, `supplierId` là `null` nên vế thứ hai không bao giờ đúng, và ngược lại.

Service:

```java
Contract getVisible(Long id) {
    CurrentUser u = currentUser.get();
    return contracts.findVisible(id, u.companyId(), u.supplierId())
            .orElseThrow(BusinessException::notFound);
}
```

### Bước 3. Màn hình của quản trị nền tảng

Quản trị nền tảng đọc dữ liệu nhiều tổ chức nhưng chỉ ở các màn hình quản trị (BR-03.9): UC-06, UC-42. Các API này nằm dưới `/api/admin/...`, có `@PreAuthorize("hasRole('PLATFORM_ADMIN')")` và dùng truy vấn riêng không lọc tổ chức. Không thêm nhánh "nếu là quản trị thì bỏ lọc" vào service dùng chung, để tránh mở nhầm.

### Bước 4. Dữ liệu công khai

Hồ sơ nhà cung cấp `VERIFIED` (UC-12) đọc được không cần đăng nhập. Dùng DTO riêng chỉ chứa trường công khai, không dùng lại DTO của trang quản lý hồ sơ (UC-11) vốn có trường nội bộ.

### Bước 5. Bộ kiểm thử chéo tenant

Lớp nền cho kiểm thử tích hợp tạo sẵn:

- Doanh nghiệp A (Admin, một nhân viên) và B (Admin).
- Nhà cung cấp F (đã xác minh) và G.
- Quan hệ hợp tác A với F.

Mỗi UC thêm ít nhất một kiểm thử dạng: đăng nhập bằng B (hoặc G), gọi API đọc và API sửa đối tượng của A (hoặc của cặp A và F), mong đợi 404 và dữ liệu không đổi.

## 6. Kiểm thử và điều kiện hoàn thành

- Lớp nền kiểm thử và ví dụ cho một đối tượng mẫu chạy trong lệnh `./mvnw test`.
- Quy ước ghi vào mục 1.2 của `docs/development-plan.md` (đã có): UC chưa có kiểm thử chéo tenant thì chưa xong.

## 7. Tài liệu liên quan

- `docs/decisions/001-multi-tenant-saas.md`, `docs/decisions/004-tech-stack.md`
- `analysis/nfr.md` NFR-01, NFR-10; `analysis/uc/uc-specs.md` BR-03.2, BR-03.9
