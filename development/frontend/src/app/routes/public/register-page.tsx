import { BuildingsIcon, CaretRightIcon, StorefrontIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { PublicShell } from "./public-shell";

/** UC-01, UC-02 bước 1: chọn loại đăng ký (design/ui/UC-01-dang-ky-doanh-nghiep.md mục 4). */
export default function RegisterPage() {
  const options = [
    { to: "/register/company", icon: BuildingsIcon, title: "Dành cho công ty", text: "Tìm nhà cung cấp suất ăn và quản lý suất ăn cho nhân viên." },
    { to: "/register/supplier", icon: StorefrontIcon, title: "Nhà cung cấp", text: "Giới thiệu bếp, nhận lời mời hợp tác từ doanh nghiệp." },
  ];
  return (
    <PublicShell wide>
      <h1 className="mb-6 text-[1.75rem] leading-[2.125rem] font-bold text-white md:text-[2.125rem] md:leading-[2.5625rem]">Đăng ký</h1>
      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        {options.map((o) => (
          <Link key={o.to} to={o.to} className="flex items-start gap-3 rounded-2xl bg-card p-5 shadow-card outline-none hover:bg-muted focus-visible:ring-2 focus-visible:ring-ring">
            <o.icon className="size-6 shrink-0" aria-hidden="true" />
            <span className="flex-1">
              <span className="block font-semibold">{o.title}</span>
              <span className="block text-[0.9375rem] text-muted-foreground">{o.text}</span>
            </span>
            <CaretRightIcon className="mt-1 size-4 text-muted-foreground" aria-hidden="true" />
          </Link>
        ))}
      </div>
      <p className="mt-6 text-[0.9375rem] text-on-dark-muted">
        Đã có tài khoản? <Link to="/login" className="text-white underline underline-offset-4">Đăng nhập</Link>
      </p>
    </PublicShell>
  );
}
