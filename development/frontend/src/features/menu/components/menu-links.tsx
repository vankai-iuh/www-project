import { Link } from "react-router";

/** Hàng liên kết đầu trang ngân hàng món và gói suất mẫu (design/ui/UC-28-goi-suat-mau.md mục 8, đề xuất 6). */
export function MenuLinks({ current }: { current: "dishes" | "packages" | "template-prices" }) {
  const cls = (on: boolean) => `rounded-full px-3 py-1.5 text-[0.9375rem] ${on ? "bg-foreground font-semibold text-background" : "bg-muted text-muted-foreground hover:text-foreground"}`;
  return (
    <nav aria-label="Món và gói suất" className="flex flex-wrap gap-2">
      <Link to="/supplier/dishes" aria-current={current === "dishes" ? "page" : undefined} className={cls(current === "dishes")}>Ngân hàng món</Link>
      <Link to="/supplier/packages" aria-current={current === "packages" ? "page" : undefined} className={cls(current === "packages")}>Gói suất mẫu</Link>
      <Link to="/supplier/template-prices" aria-current={current === "template-prices" ? "page" : undefined} className={cls(current === "template-prices")}>Bảng giá mẫu</Link>
    </nav>
  );
}
