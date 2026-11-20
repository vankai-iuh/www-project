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
