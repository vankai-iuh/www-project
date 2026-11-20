/** Trang giữ chỗ cho màn hình chưa làm (design/ui/khung-dieu-huong.md mục 3). */
export function RoleHomePage({ title, note }: { title: string; note?: string }) {
  return (
    <main className="mx-auto max-w-[1120px] space-y-2 px-4 py-6 md:px-6 md:py-8">
      <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">{title}</h1>
      {note && <p className="text-[0.9375rem] text-muted-foreground">{note}</p>}
    </main>
  );
}
