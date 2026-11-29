import { cn } from "@/lib/utils";

/** Nền ô chữ khi chưa có ảnh: chọn theo id để mỗi nhà cung cấp giữ một màu, chỉ để trang trí (he-thong-giao-dien.md mục 9). */
const TILES = [
  "from-emerald-100 to-teal-200 text-teal-800",
  "from-amber-100 to-orange-200 text-orange-800",
  "from-sky-100 to-cyan-200 text-cyan-800",
  "from-rose-100 to-pink-200 text-rose-800",
  "from-lime-100 to-green-200 text-green-800",
];

/** Hai chữ cái đầu của hai từ cuối tên (vd "Bếp Việt Tâm" thành "VT"); tên một từ thì một chữ. */
function initials(name: string) {
  return name.replace(/\(.*?\)/g, "").trim().split(/\s+/).slice(-2).map((w) => w.charAt(0)).join("").toUpperCase() || "?";
}

/** Ảnh đại diện công khai (không cần token); chưa có ảnh thì hiện chữ cái đầu của tên trên nền màu (UC-12 bước 5). */
export function PublicAvatar({ id, name, hasAvatar, className }: { id: number; name: string; hasAvatar: boolean; className?: string }) {
  if (!hasAvatar) {
    return (
      <div aria-hidden="true" className={cn("flex shrink-0 items-center justify-center rounded-xl bg-gradient-to-br text-xl font-bold", TILES[id % TILES.length], className)}>
        {initials(name)}
      </div>
    );
  }
  return <img src={`/api/public/suppliers/${id}/avatar`} alt="" className={cn("shrink-0 rounded-xl object-cover", className)} />;
}
