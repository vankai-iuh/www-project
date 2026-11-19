/** Trang chủ tạm của từng vai trò; các UC sau thay bằng trang thật (UC-04, UC-32, UC-11, UC-06). */
export function RoleHomePage({ title }: { title: string }) {
  return (
    <main className="mx-auto max-w-[1120px] px-4 py-6 md:px-6 md:py-8">
      <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">{title}</h1>
    </main>
  );
}
