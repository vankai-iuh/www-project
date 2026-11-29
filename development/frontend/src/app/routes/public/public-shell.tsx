import { ForkKnifeIcon, ListIcon, XIcon } from "@phosphor-icons/react";
import { useState } from "react";
import { Link, NavLink } from "react-router";
import { Button } from "@/components/ui/button";
import { usePortalContent } from "@/features/account/api/portal-content";
import { homePath, useSession } from "@/lib/auth/session";

// Khung chung của vùng công khai (design/ui/cong-thong-tin-khach.md mục 2).
const LINKS = [
  { to: "/for-companies", label: "Doanh nghiệp" },
  { to: "/for-suppliers", label: "Nhà cung cấp" },
  { to: "/suppliers", label: "Tìm nhà cung cấp" },
];

/** Thanh đầu trang đen của mọi trang công khai; điện thoại gom liên kết vào menu trượt. */
export function PublicHeader() {
  const { status, user } = useSession();
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);
  const signedIn = status === "authenticated";
  return (
    <header className="sticky top-0 z-20 border-b border-separator-dark bg-surface-dark/90 text-white backdrop-blur-xl">
      <div className="mx-auto flex h-14 max-w-[1120px] items-center justify-between gap-2 px-4 md:px-6">
        <Link to="/" className="flex items-center gap-2 font-bold whitespace-nowrap" onClick={close}>
          <LogoMark />
          Suất ăn doanh nghiệp
        </Link>
        <nav aria-label="Điều hướng chính" className="hidden gap-6 text-[0.9375rem] md:flex">
          {LINKS.map((l) => (
            <NavLink key={l.to} to={l.to} className="underline-offset-[6px] hover:underline aria-[current=page]:underline">{l.label}</NavLink>
          ))}
        </nav>
        <div className="flex items-center gap-1 text-[0.9375rem] md:gap-4">
          {status !== "loading" && (signedIn ? (
            <Button asChild variant="brand" size="sm" className="hidden md:inline-flex"><Link to={homePath(user?.roles)}>Vào trang của tôi</Link></Button>
          ) : (
            <>
              <Link to="/login" className="whitespace-nowrap hover:underline">Đăng nhập</Link>
              <Button asChild variant="brand" size="sm" className="hidden md:inline-flex"><Link to="/register">Đăng ký</Link></Button>
            </>
          ))}
          <button
            type="button"
            className="grid size-11 place-items-center rounded-full hover:bg-white/10 md:hidden"
            aria-label={open ? "Đóng menu" : "Mở menu"}
            aria-expanded={open}
            aria-controls="public-menu"
            onClick={() => setOpen((o) => !o)}
          >
            {open ? <XIcon className="size-6" aria-hidden="true" /> : <ListIcon className="size-6" aria-hidden="true" />}
          </button>
        </div>
      </div>
      {open && (
        <nav id="public-menu" aria-label="Điều hướng chính" className="border-t border-separator-dark bg-surface-dark px-4 pb-4 md:hidden"
          onKeyDown={(e) => e.key === "Escape" && close()}>
          {LINKS.map((l) => (
            <NavLink key={l.to} to={l.to} onClick={close} className="flex min-h-11 items-center border-b border-separator-dark aria-[current=page]:underline">{l.label}</NavLink>
          ))}
          <Button asChild variant="brand" className="mt-4 w-full">
            {signedIn ? <Link to={homePath(user?.roles)} onClick={close}>Vào trang của tôi</Link> : <Link to="/register" onClick={close}>Đăng ký</Link>}
          </Button>
        </nav>
      )}
    </header>
  );
}

/** Chân trang của trang giới thiệu và trang tìm nhà cung cấp; câu chữ do quản trị sửa (mục 10). */
export function PublicFooter() {
  const { data } = usePortalContent();
  const col = (title: string, links: [string, string][]) => (
    <div>
      <h2 className="mb-2 text-[0.9375rem] font-semibold">{title}</h2>
      <ul className="space-y-1.5">
        {links.map(([to, label]) => <li key={to}><Link to={to} className="text-on-dark-muted hover:text-white hover:underline">{label}</Link></li>)}
      </ul>
    </div>
  );
  return (
    <footer className="bg-surface-dark py-10 text-[0.9375rem] text-white">
      <div className="mx-auto max-w-[1120px] px-4 md:px-6">
        <Link to="/" className="flex items-center gap-2 font-bold"><LogoMark />Suất ăn doanh nghiệp</Link>
        <div className="my-6 grid gap-6 md:grid-cols-[2fr_1fr_1fr]">
          <p className="text-on-dark-muted">{data?.footer.description}</p>
          {col("Doanh nghiệp", [["/register/company", "Đăng ký doanh nghiệp"], ["/suppliers", "Tìm nhà cung cấp"]])}
          {col("Nhà cung cấp", [["/register/supplier", "Đăng ký nhà cung cấp"], ["/login", "Đăng nhập"]])}
        </div>
        <div className="flex flex-col gap-2 border-t border-separator-dark pt-4 text-[0.8125rem] text-on-dark-muted md:flex-row md:justify-between">
          {data?.footer.bottomNote && <p>{data.footer.bottomNote}</p>}
          {/* Ảnh CC BY, CC BY-SA cần ghi nguồn (public/images/CREDITS.md). */}
          <p>Ảnh món ăn: Wikimedia Commons, <a href="/images/CREDITS.md" className="underline underline-offset-4 hover:text-white">xem tác giả và giấy phép</a>.</p>
        </div>
      </div>
    </footer>
  );
}

/** Ô logo: nền màu thương hiệu, biểu tượng dao nĩa (giống thanh bên sau đăng nhập). */
function LogoMark() {
  return (
    <span className="grid size-7 shrink-0 place-items-center rounded-[9px] bg-brand-primary text-brand-primary-foreground" aria-hidden="true">
      <ForkKnifeIcon weight="bold" className="size-4" />
    </span>
  );
}

/**
 * Nền đen của trang biểu mẫu công khai (đăng nhập, đăng ký, kích hoạt), có thanh đầu trang chung.
 * Biểu mẫu hẹp: từ lg có thêm khung ảnh món ăn bên trái (he-thong-giao-dien.md mục 9); biểu mẫu rộng giữ một cột.
 */
export function PublicShell({ children, wide = false }: { children: React.ReactNode; wide?: boolean }) {
  return (
    <div className="flex min-h-svh flex-col bg-surface-dark">
      <PublicHeader />
      <main className="flex flex-1 items-center justify-center px-4 py-10">
        {wide ? (
          <div className="w-full max-w-2xl">{children}</div>
        ) : (
          <div className="grid w-full max-w-[1000px] items-stretch gap-8 lg:grid-cols-[1.1fr_1fr]">
            <ShowcasePanel />
            <div className="mx-auto flex w-full max-w-sm flex-col justify-center">{children}</div>
          </div>
        )}
      </main>
    </div>
  );
}

/** Khung ảnh minh họa cạnh biểu mẫu: ảnh bữa cơm, lớp phủ tối và ba ý chính của nền tảng. */
function ShowcasePanel() {
  return (
    <div className="relative isolate hidden min-h-[520px] overflow-hidden rounded-3xl text-white lg:block" aria-hidden="true">
      <img src="/images/bua-com.jpg" alt="" className="absolute inset-0 -z-10 size-full object-cover" />
      <div className="absolute inset-0 -z-10 bg-gradient-to-t from-black/85 via-black/40 to-black/10" />
      <div className="flex h-full flex-col justify-end gap-4 p-8">
        <p className="text-[1.75rem] leading-[2.125rem] font-bold">Bữa trưa ngon cho cả công ty, đặt trong vài chạm.</p>
        <ul className="space-y-2 text-[0.9375rem] text-white/85">
          <li>Nhà cung cấp đã được xác minh</li>
          <li>Bảng giá và hợp đồng thống nhất trên hệ thống</li>
          <li>Nhân viên tự chọn món theo thực đơn tuần</li>
        </ul>
      </div>
    </div>
  );
}

/** Tiêu đề trong thẻ trắng (Title 2), là h1 của trang. */
export function PublicTitle({ children }: { children: React.ReactNode }) {
  return <h1 className="text-[1.375rem] leading-7 font-semibold">{children}</h1>;
}

/** Trang công khai rộng (tìm và xem hồ sơ nhà cung cấp): nội dung nền sáng giữa thanh đầu trang và chân trang. */
export function PublicPage({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex min-h-svh flex-col">
      <PublicHeader />
      <main className="mx-auto w-full max-w-[1120px] flex-1 space-y-6 px-4 py-6 md:px-6 md:py-8">{children}</main>
      <PublicFooter />
    </div>
  );
}
