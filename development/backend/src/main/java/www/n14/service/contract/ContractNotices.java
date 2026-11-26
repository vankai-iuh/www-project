package www.n14.service.contract;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.Contract;
import www.n14.entity.supplier.Partnership;
import www.n14.repository.account.UserAccountRepository;
import www.n14.service.notification.EmailService;

/**
 * Thông báo của UC-21 theo bảng sự kiện (Q-71, BR-21.12): sự kiện của doanh nghiệp gửi mọi Admin đang hoạt động, của
 * nhà cung cấp gửi tài khoản nhà cung cấp; email và chuông (liên kết tới trang hợp đồng hoặc đối tác).
 */
@Component
@RequiredArgsConstructor
class ContractNotices {

    private final UserAccountRepository accounts;
    private final EmailService email;

    void toSide(Contract c, OrganizationType side, String event, String subject, List<String> lines, String dedupe) {
        toSide(c.getPartnership(), side, event, subject, lines, "/company/contracts/" + c.getId(),
                "/supplier/contracts/" + c.getId(), dedupe);
    }

    void toBoth(Contract c, String event, String subject, List<String> lines, String dedupe) {
        toSide(c, OrganizationType.COMPANY, event, subject, lines, dedupe);
        toSide(c, OrganizationType.SUPPLIER, event, subject, lines, dedupe);
    }

    void toSide(Partnership p, OrganizationType side, String event, String subject, List<String> lines,
            String companyPath, String supplierPath, String dedupe) {
        List<? extends UserAccount> to = side == OrganizationType.COMPANY
                ? accounts.findActiveCompanyAdmins(p.getCompany().getId())
                : accounts.findSupplierAccounts(p.getSupplier().getId()).stream()
                        .filter(a -> a.getStatus() == AccountStatus.ACTIVE).toList();
        String link = email.page(side == OrganizationType.COMPANY ? companyPath : supplierPath);
        for (UserAccount a : to) {
            email.enqueue(event, a, subject, "menu-notice", Map.of("message", subject, "lines", lines, "link", link),
                    dedupe + ":" + a.getId());
        }
    }
}
