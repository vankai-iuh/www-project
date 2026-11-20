import { Link } from "react-router";

/** Nền đen của trang công khai, nội dung căn giữa (design/ui/he-thong-giao-dien.md mục 5). */
export function PublicShell({ children, wide = false }: { children: React.ReactNode; wide?: boolean }) {
  return (
    <main className="flex min-h-svh items-center justify-center bg-surface-dark px-4 py-10">
      <div className={`w-full ${wide ? "max-w-2xl" : "max-w-sm"}`}>{children}</div>
    </main>
  );
}

/** Tiêu đề trong thẻ trắng (Title 2), là h1 của trang. */
export function PublicTitle({ children }: { children: React.ReactNode }) {
  return <h1 className="text-[1.375rem] leading-7 font-semibold">{children}</h1>;
}

/** Trang công khai rộng (tìm và xem hồ sơ nhà cung cấp): thanh đầu đen có Đăng nhập, Đăng ký; nội dung nền sáng. */
export function PublicPage({ children }: { children: React.ReactNode }) {
  return (
    <div className="min-h-svh">
      <header className="sticky top-0 z-20 flex h-14 items-center justify-between border-b border-separator-dark bg-surface-dark/90 px-4 text-white backdrop-blur-xl md:px-6">
        <Link to="/" className="font-bold whitespace-nowrap">Suất ăn doanh nghiệp</Link>
        <nav aria-label="Tài khoản" className="flex items-center gap-4 text-[0.9375rem]">
          <Link to="/login" className="hover:underline">Đăng nhập</Link>
          <Link to="/register" className="hover:underline">Đăng ký</Link>
        </nav>
      </header>
      <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">{children}</main>
    </div>
  );
}
