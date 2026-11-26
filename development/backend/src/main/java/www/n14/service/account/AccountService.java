package www.n14.service.account;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.MeResponse;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.UserAccount;
import www.n14.repository.account.UserAccountRepository;
import www.n14.security.CurrentUser;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserAccountRepository accounts;

    /** Rỗng khi tài khoản không còn, không ACTIVE, hoặc tổ chức bị khóa. Gọi ở mỗi yêu cầu có token. */
    @Transactional(readOnly = true)
    public Optional<CurrentUser> loadActiveUser(long accountId) {
        return accounts.findWithOrganization(accountId)
                .filter(AccountService::canUse)
                .map(AccountService::toCurrentUser);
    }

    @Transactional(readOnly = true)
    public MeResponse me(long accountId) {
        UserAccount u = accounts.findWithOrganization(accountId).orElseThrow();
        return new MeResponse(u.getId(), u.getEmail(), u.getFullName(), u.roles(), u.organizationName(), u.getPhone());
    }

    static boolean canUse(UserAccount u) {
        return u.getStatus() == AccountStatus.ACTIVE && !u.organizationDisabled();
    }

    static CurrentUser toCurrentUser(UserAccount u) {
        Long companyId = u instanceof CompanyUserAccount c ? c.companyId() : null;
        Long supplierId = u instanceof SupplierUserAccount s ? s.getSupplier().getId() : null;
        return new CurrentUser(u.getId(), u.roles(), companyId, supplierId);
    }
}
