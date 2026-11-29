import type { Icon } from "@phosphor-icons/react";
import type { ReactNode } from "react";

/**
 * Tiêu đề trang danh sách (he-thong-giao-dien.md mục 9 điểm 11): ô biểu tượng màu thương hiệu, tiêu đề cấp 1
 * và một dòng mô tả ngắn; nút thao tác chính (nếu có) nằm bên phải.
 */
export function PageTitle({ icon: TitleIcon, title, description, actions }: {
  icon: Icon; title: ReactNode; description?: ReactNode; actions?: ReactNode;
}) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-4">
      <div className="flex min-w-0 items-center gap-3.5 md:gap-4">
        <span className="grid size-11 shrink-0 place-items-center rounded-2xl bg-brand-tint text-brand-deep md:size-12" aria-hidden="true">
          <TitleIcon weight="duotone" className="size-6" />
        </span>
        <div className="min-w-0">
          <h1 className="text-[1.625rem] leading-8 font-bold tracking-tight md:text-[2rem] md:leading-10">{title}</h1>
          {description && <p className="mt-0.5 text-[0.9375rem] leading-5 text-muted-foreground">{description}</p>}
        </div>
      </div>
      {actions}
    </div>
  );
}
