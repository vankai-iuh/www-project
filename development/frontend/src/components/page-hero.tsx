import type { ReactNode } from "react";

/**
 * Khối chào đầu trang tổng quan (he-thong-giao-dien.md mục 9): ảnh món ăn phủ lớp màu thương hiệu, chữ trắng.
 * Ảnh nằm trong public/images (nguồn và giấy phép ở public/images/CREDITS.md); thiếu ảnh thì chỉ còn nền màu.
 * Tiêu đề trang là h1 nằm trong khối này để trình đọc màn hình vẫn gặp đúng một h1.
 */
export function PageHero({ eyebrow, title, children, image, actions }: {
  eyebrow?: string; title: string; children?: ReactNode; image?: string; actions?: ReactNode;
}) {
  return (
    <section className="relative isolate overflow-hidden rounded-3xl bg-brand-deep text-white shadow-lift">
      {image && <img src={image} alt="" aria-hidden="true" className="absolute inset-0 -z-10 size-full object-cover" />}
      <div className="absolute inset-0 -z-10 bg-gradient-to-r from-brand-deep via-brand-deep/90 to-brand-deep/30" aria-hidden="true" />
      <div className="flex flex-col gap-4 p-5 md:max-w-[60%] md:p-8">
        {eyebrow && <p className="text-[0.875rem] font-medium text-white/80">{eyebrow}</p>}
        <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2rem] md:leading-[2.5rem]">{title}</h1>
        {children && <div className="text-[0.9375rem] text-white/90">{children}</div>}
        {actions && <div className="flex flex-wrap gap-2 pt-1">{actions}</div>}
      </div>
    </section>
  );
}
