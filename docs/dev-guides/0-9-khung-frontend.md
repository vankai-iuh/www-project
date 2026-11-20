# 0.9 Khung frontend

> Giai đoạn 0. Cần có trước: 0.1, 0.3 (OpenAPI), 0.4 (API đăng nhập). Mục sau dùng kết quả này: phần giao diện của mọi UC.

## 1. Mục tiêu

Một khung React mà người làm UC chỉ cần thêm trang vào thư mục của module: đã có định tuyến theo vai trò, gọi API có kiểu, tự làm mới token, hiển thị lỗi thống nhất, và bộ component dùng chung.

## 2. Tổng quan

Cấu trúc theo `docs/architecture/frontend/project-structure.md` của repo mã nguồn (tham khảo bulletproof-react, ADR-007):

```
src/
  app/            routes/ chia theo vai trò (public, company, employee, supplier, admin), router.tsx, provider.tsx
  assets/
  components/ui/  component shadcn/ui (do CLI chép vào)
  components/     component dùng chung của dự án (DataTable, FormField, MoneyText, ConfirmDialog…)
  config/         biến môi trường đã kiểm tra
  features/       account, supplier, contract, menu, order, payment; mỗi feature chỉ có các thư mục cần: api/ (hook TanStack Query), components/, hooks/, types/, utils/
  hooks/  types/  utils/  testing/
  lib/api/        schema.d.ts (sinh tự động), client.ts (openapi-fetch + middleware)
  lib/auth/       quản lý access token, làm mới token
```

Feature không import lẫn nhau; trang cần dữ liệu của hai feature thì ghép ở `app/routes`. Chiều phụ thuộc một hướng: phần dùng chung, rồi `features`, rồi `app`. Chưa dùng `stores/`: dữ liệu từ server do TanStack Query giữ, người dùng hiện tại để trong provider.

Năm tác nhân và trang chủ theo vai trò (UC-03 bước 5): Admin doanh nghiệp tới trang quản lý doanh nghiệp; Nhân viên tới thực đơn; nhà cung cấp tới trang tổng quan; Quản trị nền tảng tới trang quản trị; Khách xem trang công khai (tìm nhà cung cấp, đăng ký, đăng nhập).

## 3. Các vấn đề cần giải quyết

1. **Kiểu dữ liệu lệch với backend.** Backend đổi tên trường mà frontend không biết thì lỗi chỉ thấy khi chạy.
2. **Gắn token và làm mới token đúng cách,** kể cả khi nhiều yêu cầu cùng nhận 401 hoặc mở nhiều tab (ADR-004 mục "Làm mới token đồng thời").
3. **Chặn trang theo vai trò** và chuyển về trang đăng nhập khi hết phiên với câu "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại." (UC-03 luồng 5b).
4. **Hiển thị lỗi thống nhất:** lỗi theo trường tô đỏ ô nhập; lỗi chung hiện thông báo ngắn; 409 xung đột thì tải lại dữ liệu.
5. **Năm người làm giao diện mỗi người một kiểu.**

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | `openapi-typescript` sinh `schema.d.ts` từ `/v3/api-docs`; `openapi-fetch` dùng kiểu đó cho mọi lời gọi |
| 2 | Middleware của `openapi-fetch`; một Promise làm mới dùng chung trong tab; `navigator.locks` giữa các tab |
| 3 | Route bọc bởi component kiểm người dùng và vai trò; khi làm mới thất bại thì xóa token và chuyển trang |
| 4 | Một hàm chuyển `ProblemDetail` của backend (0.3) sang lỗi của form hoặc thông báo Sonner |
| 5 | Chỉ dùng component trong `components/ui` và `components/`; trang mẫu đầu tiên làm khuôn |

## 5. Các bước thực hiện

### Bước 1. Cài thư viện

```bash
npm i react-router @tanstack/react-query @tanstack/react-table openapi-fetch \
      react-hook-form zod @hookform/resolvers date-fns react-day-picker sonner lucide-react
npm i -D openapi-typescript vitest @testing-library/react @testing-library/user-event jsdom
npx shadcn@latest add button input label form table dialog select tabs calendar popover sonner badge card
```

### Bước 2. Sinh kiểu từ OpenAPI

Trong `package.json`:

```json
"scripts": {
  "gen:api": "openapi-typescript http://localhost:8080/v3/api-docs -o src/lib/api/schema.d.ts"
}
```

Quy ước: chạy `npm run gen:api` mỗi khi backend đổi API, commit `schema.d.ts` cùng pull request. Nếu `openapi-typescript` lỗi với TypeScript 7 thì hạ TypeScript về 6.x (ADR-004 mục Phiên bản).

### Bước 3. Quản lý token và client API

```ts
// lib/auth/token.ts
let accessToken: string | null = null;
let refreshing: Promise<string | null> | null = null;

export function setAccessToken(t: string | null) { accessToken = t; }
export function getAccessToken() { return accessToken; }

export function refreshAccessToken(): Promise<string | null> {
  if (!refreshing) {
    refreshing = navigator.locks
      .request("token-refresh", async () => {
        const res = await fetch("/api/account/auth/refresh", { method: "POST", credentials: "same-origin" });
        if (!res.ok) return null;
        const body = await res.json();
        return body.accessToken as string;
      })
      .then((t) => { setAccessToken(t); return t; })
      .finally(() => { refreshing = null; });
  }
  return refreshing;
}
```

```ts
// lib/api/client.ts
import createClient, { type Middleware } from "openapi-fetch";
import type { paths } from "./schema";

const auth: Middleware = {
  async onRequest({ request }) {
    const t = getAccessToken();
    if (t) request.headers.set("Authorization", `Bearer ${t}`);
    return request;
  },
  async onResponse({ request, response }) {
    if (response.status !== 401 || request.headers.get("x-retried")) return response;
    const t = await refreshAccessToken();
    if (!t) { onSessionExpired(); return response; }
    const retry = new Request(request, { headers: new Headers(request.headers) });
    retry.headers.set("Authorization", `Bearer ${t}`);
    retry.headers.set("x-retried", "1");
    return fetch(retry);
  },
};

export const api = createClient<paths>({ baseUrl: "" });
api.use(auth);
```

Giải thích:

- `refreshing` là Promise dùng chung: bốn yêu cầu cùng nhận 401 thì chỉ một lời gọi `/refresh`, ba yêu cầu kia chờ cùng kết quả.
- `navigator.locks.request` xếp hàng lời gọi làm mới giữa các tab cùng địa chỉ. Tab chờ sau gửi cookie mới nhất (trình duyệt dùng chung cookie giữa các tab), nên không bị từ chối vì token đã xoay vòng.
- Mỗi yêu cầu chỉ thử lại một lần (`x-retried`), tránh vòng lặp vô hạn.
- Khi tải lại trang, access token trong bộ nhớ mất: ứng dụng gọi `refreshAccessToken()` một lần lúc khởi động để khôi phục phiên từ cookie.
- Đoạn code là khung; kiểm lại API `Middleware` của bản `openapi-fetch` đang cài.

### Bước 4. Người dùng hiện tại và định tuyến

- `AuthProvider`: lúc khởi động gọi làm mới token, rồi `GET /api/account/me` để lấy vai trò và tổ chức; cung cấp `user`, `login`, `logout` qua React context.
- Router: nhóm route công khai; bốn nhóm route theo vai trò, mỗi nhóm bọc `RequireRole roles={[...]}` (chưa đăng nhập thì sang `/login`, sai vai trò thì sang trang chủ của vai trò mình).
- `onSessionExpired()`: xóa token, chuyển `/login` với câu thông báo của UC-03 luồng 5b.

### Bước 5. TanStack Query và lỗi

- Một `QueryClient` chung; mặc định không tự thử lại với lỗi 4xx.
- Hàm `toUserError(problem)`: có `errors` thì trả lỗi theo trường cho React Hook Form (`setError`); không có thì hiện `detail` bằng Sonner.
- Lỗi 409: hiện câu của backend và gọi `queryClient.invalidateQueries` cho đối tượng đang xem để tải lại.

### Bước 6. Component dùng chung

- `DataTable`: bọc TanStack Table với sắp xếp, phân trang phía server.
- `FormField` và các ô nhập: bọc `Form` của shadcn/ui; Zod schema đặt cạnh form, câu thông báo giống backend.
- `MoneyText`: `new Intl.NumberFormat("vi-VN").format(v) + " đ"`.
- `DateText`, chọn ngày: `date-fns` với locale tiếng Việt.
- `ConfirmDialog` cho thao tác không hoàn tác (hủy, từ chối, khóa).

### Bước 7. Trang mẫu

Làm trang đăng nhập và một trang danh sách mẫu (ví dụ danh sách Phường/Xã) đi trọn: gọi API có kiểu, bảng dữ liệu, lỗi, phân quyền. Nhóm duyệt trang này làm khuôn.

## 6. Kiểm thử và điều kiện hoàn thành

1. Đăng nhập bằng tài khoản quản trị mẫu thấy bố cục quản trị; vào trang của vai trò khác bị chuyển hướng.
2. Đặt hạn access token rất ngắn (ở cấu hình backend khi phát triển), mở trang gọi nhiều API cùng lúc: trang vẫn chạy, chỉ một lời gọi `/refresh` (xem tab Network).
3. Mở hai tab, để token hết hạn, thao tác ở cả hai: không tab nào bị đăng xuất.
4. Tải lại trang (F5): vẫn đăng nhập.
5. Đăng xuất ở một tab, thao tác ở tab kia: bị chuyển về trang đăng nhập.
6. `npm run build` không lỗi kiểu.

## 7. Tài liệu liên quan

- `docs/decisions/004-tech-stack.md` (bảng frontend, "Làm mới token đồng thời")
- `design/api.md` (đường dẫn, mã lỗi); `analysis/uc/uc-specs.md` UC-03 (trang chủ theo vai trò, luồng 5a, 5b)
