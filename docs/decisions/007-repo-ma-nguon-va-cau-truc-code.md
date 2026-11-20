# ADR-007: Repo mã nguồn riêng và cấu trúc code

- **Ngày**: 2026-11-19
- **Người quyết định**: Mai Văn Khai
- **Trạng thái**: Đã chốt

## Bối cảnh

ADR-004 và các hướng dẫn trong `docs/dev-guides/` đặt mã nguồn trong thư mục `development/` của repo tài liệu này, và hướng dẫn 0.3 chia package backend theo module nghiệp vụ, trong mỗi module chia `web`, `service`, `domain`. Nhóm đã tạo khung mã nguồn ở một repo riêng và muốn tổ chức backend theo MVC nhiều tầng.

## Quyết định

1. **Hai repo.** Mã nguồn nằm ở repo `enterprise-catering-platform` (`backend/`, `frontend/`, `infrastructure/`, `scripts/`, `docs/`). Repo này giữ đặc tả, ERD, sơ đồ, kế hoạch và hướng dẫn; khi hoàn thiện, Mai Văn Khai tự chép sang `docs/` của repo mã nguồn. Trong các tài liệu cũ, đường dẫn `development/backend/` và `development/frontend/` được hiểu là `backend/` và `frontend/` của repo mã nguồn.
2. **Backend theo MVC nhiều tầng, chia module trong mỗi tầng.** Tầng là thư mục cấp đầu (`controller`, `service`, `repository`, `entity`, `dto`…), trong mỗi tầng có thư mục con theo module nghiệp vụ (`account`, `supplier`, `contract`, `menu`, `order`, `payment`). Gói gốc `www.n14`.
3. **Package được bổ sung theo từng giai đoạn phát triển**, không tạo sẵn toàn bộ cây. Module `report` thuộc giai đoạn 2 nên chưa tạo.
4. **Frontend** tổ chức theo `docs/architecture/frontend/project-structure.md` của repo mã nguồn (tham khảo bulletproof-react): `app`, `components`, `config`, `features`, `hooks`, `lib`, `testing`, `types`, `utils`; feature đặt tên theo module nghiệp vụ; không import chéo giữa các feature.

## Lý do và phương án đã loại

- Một repo chứa cả tài liệu và mã nguồn: loại vì nhóm muốn repo mã nguồn gọn cho người chỉ làm code và cho CI về sau.
- Tầng phẳng (mọi entity trong một thư mục `entity/`): loại vì giai đoạn 1 có 42 entity và khoảng 25 controller; năm người cùng sửa một thư mục phẳng dễ xung đột khi merge và khó tìm mã theo module.
- Module là thư mục cấp đầu, trong module chia tầng (hướng dẫn 0.3 cũ): loại theo lựa chọn MVC nhiều tầng của nhóm; việc tìm mã theo module vẫn giữ được nhờ thư mục con.

## Hệ quả

- Quy tắc gọi giữa các tầng giữ như 0.3: controller chỉ gọi service, service gọi repository; service của module này không gọi thẳng repository của module khác mà gọi qua service của module đó. Service viết thẳng lớp `@Service`, không tách cặp interface và `Impl`.
- Sửa `CLAUDE.md` (cấu trúc thư mục, tech stack), `docs/dev-guides/README.md`, 0.1, 0.3, 0.9; các đường dẫn `development/` khác trong ADR-004 và hướng dẫn hiểu theo quyết định 1.
- Tài liệu thiết kế có hai bản sau khi chép; bản trong repo này là bản gốc cho tới khi Mai Văn Khai chép lần cuối.
