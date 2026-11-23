package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Hồ sơ nhân viên; UC-04 bổ sung các thao tác quản lý. */
@Entity
@Table(name = "employee")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {

    /** Mã nhân viên tạm của Admin đầu tiên, nhắc cập nhật ở lần đăng nhập đầu (BR-01.9, Q-62). */
    public static final String TEMP_ADMIN_CODE = "ADMIN-01";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employeeCode;
    private String fullName;
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id")
    private Department department;

    public Employee(String employeeCode, String fullName, String phone, Department department) {
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.phone = phone;
        this.department = department;
        this.company = department.getCompany();
    }

    /** UC-04 luồng 3a: sửa thông tin, kể cả đổi mã tạm sang mã chính thức (BR-04.8). */
    public void update(String employeeCode, String fullName, String phone, Department department) {
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.phone = phone;
        this.department = department;
    }
}
