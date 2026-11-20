package www.n14.dto.account;

import www.n14.entity.account.Province;

public record ProvinceResponse(Long id, String name) {

    public static ProvinceResponse from(Province p) {
        return new ProvinceResponse(p.getId(), p.getName());
    }
}
