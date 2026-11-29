import {
  BirdIcon, BowlSteamIcon, CookingPotIcon, EggIcon, FishIcon, GrainsIcon, IceCreamIcon, LeafIcon, OrangeSliceIcon, ShrimpIcon,
  type Icon,
} from "@phosphor-icons/react";

/**
 * Ô thay ảnh khi món chưa có ảnh (he-thong-giao-dien.md mục 9): biểu tượng và nền màu theo loại món đoán từ tên,
 * để danh sách không chỉ là các ô xám giống nhau. Màu ở đây chỉ để trang trí, không mang nghĩa trạng thái.
 */
export type DishVisual = { icon: Icon; tile: string; ink: string };

const RULES: [string[], DishVisual][] = [
  [["canh", "súp", "soup", "lẩu"], { icon: BowlSteamIcon, tile: "from-sky-50 to-cyan-100", ink: "text-cyan-700" }],
  [["cơm", "xôi", "bún", "phở", "miến", "mì"], { icon: GrainsIcon, tile: "from-amber-50 to-yellow-100", ink: "text-amber-700" }],
  [["chè", "sữa chua", "kem", "bánh flan"], { icon: IceCreamIcon, tile: "from-pink-50 to-rose-100", ink: "text-rose-600" }],
  [["chuối", "dưa hấu", "thanh long", "trái cây", "cam", "xoài", "ổi", "táo", "nho", "dứa"],
    { icon: OrangeSliceIcon, tile: "from-orange-50 to-amber-100", ink: "text-orange-600" }],
  [["tôm", "mực", "cua", "ghẹ"], { icon: ShrimpIcon, tile: "from-orange-50 to-red-100", ink: "text-red-600" }],
  [["cá", "chả cá"], { icon: FishIcon, tile: "from-sky-50 to-blue-100", ink: "text-blue-700" }],
  [["trứng"], { icon: EggIcon, tile: "from-yellow-50 to-amber-100", ink: "text-amber-700" }],
  [["gà", "vịt"], { icon: BirdIcon, tile: "from-amber-50 to-orange-100", ink: "text-orange-700" }],
  [["rau", "xào", "cải", "nấm", "đậu", "chay", "bông", "bí", "mướp", "su su", "giá", "củ"],
    { icon: LeafIcon, tile: "from-emerald-50 to-green-100", ink: "text-green-700" }],
];

const DEFAULT: DishVisual = { icon: CookingPotIcon, tile: "from-stone-50 to-stone-200", ink: "text-stone-600" };

/** So theo từ trọn vẹn (bọc khoảng trắng hai đầu), vì \b của biểu thức chính quy không hiểu chữ có dấu. */
export function dishVisual(name: string): DishVisual {
  const text = ` ${name.normalize("NFC").toLowerCase().replace(/[^\p{L}\p{N}]+/gu, " ")} `;
  return RULES.find(([words]) => words.some((w) => text.includes(` ${w} `)))?.[1] ?? DEFAULT;
}
