package www.n14.dto.account;

import www.n14.entity.account.Ward;

public record WardResponse(Long id, String name, String province) {

    public static WardResponse from(Ward w) {
        return new WardResponse(w.getId(), w.getName(), w.getProvince());
    }
}
