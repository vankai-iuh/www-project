/** Trang chủ tạm của từng vai trò; các UC sau thay bằng trang thật (UC-04, UC-32, UC-11, UC-06). */
export function RoleHomePage({ title }: { title: string }) {
  return (
    <main className="mx-auto max-w-3xl p-6">
      <h1 className="text-2xl font-semibold">{title}</h1>
    </main>
  );
}
