package www.n14.service.account;

import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.PortalContentDtos.PortalContentRequest;
import www.n14.dto.account.PortalContentDtos.PortalContentResult;
import www.n14.dto.account.PortalContentDtos.PortalContentView;
import www.n14.entity.account.PortalTexts;
import www.n14.entity.account.PortalContent;
import www.n14.entity.account.UserAccount;
import www.n14.exception.BusinessException;
import www.n14.repository.account.PortalContentRepository;
import www.n14.repository.account.UserAccountRepository;

/** Nội dung trang giới thiệu cho khách (design/ui/cong-thong-tin-khach.md mục 10); ngoài 26 UC giai đoạn 1. */
@Service
@RequiredArgsConstructor
public class PortalContentService {

    static final String SAVED = "Đã lưu nội dung trang giới thiệu.";
    static final String STALE = "Nội dung vừa được người khác cập nhật. Vui lòng tải lại để xem bản mới nhất.";

    private final PortalContentRepository portal;
    private final UserAccountRepository accounts;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PortalTexts publicContent() {
        return load().getContent();
    }

    @Transactional(readOnly = true)
    public PortalContentView adminView() {
        return view(load());
    }

    @Transactional
    public PortalContentResult save(PortalContentRequest r, long accountId) {
        PortalContent p = portal.findForUpdate(PortalContent.ID).orElseThrow();
        if (p.getVersion() != r.version()) {
            throw new BusinessException(HttpStatus.CONFLICT, STALE);
        }
        p.update(r.content(), clock.instant(), accounts.findById(accountId).map(UserAccount::getFullName).orElse(null));
        portal.flush();   // tăng version trước khi trả về để lần lưu sau gửi đúng phiên bản
        return new PortalContentResult(view(p), SAVED);
    }

    private PortalContent load() {
        return portal.findById(PortalContent.ID).orElseThrow();
    }

    private static PortalContentView view(PortalContent p) {
        return new PortalContentView(p.getContent(), p.getVersion(), p.getUpdatedAt(), p.getUpdatedByName());
    }
}
