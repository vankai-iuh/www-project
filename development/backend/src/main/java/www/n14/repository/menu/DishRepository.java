package www.n14.repository.menu;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.RecordStatus;

public interface DishRepository extends JpaRepository<Dish, Long> {

    /** UC-25 bước 2: món của nhà cung cấp kèm nhóm (một truy vấn), lọc theo nhóm và trạng thái nếu có. */
    @Query("""
            select distinct d from Dish d left join fetch d.categories
            where d.supplier.id = :supplierId
              and (:status is null or d.status = :status)
              and (:categoryId is null or exists (select 1 from d.categories c where c.id = :categoryId))
            order by d.id""")
    List<Dish> findForList(Long supplierId, Long categoryId, RecordStatus status);

    /** Món chỉ đọc, sửa được qua đúng nhà cung cấp sở hữu (chống IDOR). */
    Optional<Dish> findByIdAndSupplierId(Long id, Long supplierId);

    /**
     * UC-32: món nằm trong ít nhất một ô thực đơn tuần của hợp đồng thuộc doanh nghiệp companyId. Nhân viên chỉ xem
     * được ảnh món của nhà cung cấp đang phục vụ công ty mình; món khác trả rỗng (chống IDOR, NFR-10).
     */
    @Query("""
            select d from Dish d where d.id = :dishId and exists (
              select 1 from MenuCell c join c.shiftDay sd join sd.weeklyMenu w join w.contract ct join ct.partnership p
              where c.dish = d and p.company.id = :companyId)""")
    Optional<Dish> findServedToCompany(Long dishId, Long companyId);

    /**
     * BR-25.5, luồng 3d: món đã từng nằm ở ô thực đơn tuần (mọi ngày) hoặc đã được nhân viên chọn khi đặt món thì
     * không xóa được. Lọc theo nhà cung cấp sở hữu món để không đọc chéo tổ chức (NFR-10).
     */
    @Query(value = """
            select exists (select 1 from menu_cell mc join dish d on d.id = mc.dish_id
                           where mc.dish_id = :dishId and d.supplier_id = :supplierId)
                or exists (select 1 from meal_registration_dish mrd join dish d on d.id = mrd.dish_id
                           where mrd.dish_id = :dishId and d.supplier_id = :supplierId)""", nativeQuery = true)
    boolean usedInWeeklyMenu(Long supplierId, Long dishId);

    @Query(value = """
            select exists (select 1 from default_dish dd join dish d on d.id = dd.dish_id
                           where dd.dish_id = :dishId and d.supplier_id = :supplierId)""", nativeQuery = true)
    boolean usedAsDefault(Long supplierId, Long dishId);

    /** Ô thực đơn tuần chứa món của nhà cung cấp từ ngày from, lọc theo nhóm của cơ cấu món nếu categoryId khác null (BR-25.7). */
    @Query(value = """
            select sd.service_date as "serviceDate", mt.name as "mealTypeName", mc.package_code as "packageCode",
                   dsi.display_name as "structureItemName"
            from menu_cell mc
            join dish d on d.id = mc.dish_id and d.supplier_id = :supplierId
            join shift_day sd on sd.id = mc.shift_day_id
            join meal_shift ms on ms.id = sd.meal_shift_id
            join meal_type mt on mt.id = ms.meal_type_id
            join dish_structure_item dsi on dsi.id = mc.dish_structure_item_id
            where mc.dish_id = :dishId and sd.service_date >= :from
              and (cast(:categoryId as bigint) is null or dsi.dish_category_id = :categoryId)
            order by sd.service_date, mt.name, mc.package_code, dsi.display_name""", nativeQuery = true)
    List<CellRow> findCells(Long supplierId, Long dishId, Long categoryId, LocalDate from);

    /** Thực đơn phục vụ dùng món làm món mặc định, lọc theo nhóm của cơ cấu món nếu categoryId khác null. */
    @Query(value = """
            select sm.name as "servingMenuName", sm.package_code as "packageCode",
                   dsi.display_name as "structureItemName"
            from default_dish dd
            join dish d on d.id = dd.dish_id and d.supplier_id = :supplierId
            join serving_menu sm on sm.id = dd.serving_menu_id
            join dish_structure_item dsi on dsi.id = dd.dish_structure_item_id
            where dd.dish_id = :dishId
              and (cast(:categoryId as bigint) is null or dsi.dish_category_id = :categoryId)
            order by sm.name, sm.package_code, dsi.display_name""", nativeQuery = true)
    List<DefaultRow> findDefaults(Long supplierId, Long dishId, Long categoryId);

    interface CellRow {
        LocalDate getServiceDate();
        String getMealTypeName();
        String getPackageCode();
        String getStructureItemName();
    }

    interface DefaultRow {
        String getServingMenuName();
        String getPackageCode();
        String getStructureItemName();
    }
}
