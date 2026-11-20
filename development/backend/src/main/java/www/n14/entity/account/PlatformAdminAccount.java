package www.n14.entity.account;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("PLATFORM_ADMIN")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlatformAdminAccount extends UserAccount {

    public PlatformAdminAccount(String email, String passwordHash, String fullName) {
        super(email, passwordHash, fullName, AccountStatus.ACTIVE);
    }

    @Override
    public List<String> roles() {
        return List.of("PLATFORM_ADMIN");
    }

    @Override
    public String organizationName() {
        return "Quản trị nền tảng";
    }
}
