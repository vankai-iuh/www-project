import { formatDate } from "@/lib/format";

// Tuần theo ISO 8601, Thứ Hai đến Chủ Nhật (BR-29.1). Ngày dạng yyyy-MM-dd, tính theo UTC để không lệch múi giờ.

const toUtc = (iso: string) => new Date(`${iso}T00:00:00Z`);
const toIso = (d: Date) => d.toISOString().slice(0, 10);

export function addDays(iso: string, n: number) {
  const d = toUtc(iso);
  d.setUTCDate(d.getUTCDate() + n);
  return toIso(d);
}

/** Thứ Hai của tuần chứa ngày iso. */
export function mondayOf(iso: string) {
  const day = toUtc(iso).getUTCDay(); // 0 là Chủ Nhật
  return addDays(iso, -((day + 6) % 7));
}

/** Số tuần và năm theo ISO 8601: tuần chứa Thứ Năm thuộc năm của Thứ Năm đó. */
export function isoWeek(iso: string) {
  const thursday = toUtc(addDays(mondayOf(iso), 3));
  const year = thursday.getUTCFullYear();
  const week = Math.floor((thursday.getTime() - Date.UTC(year, 0, 1)) / 86_400_000 / 7) + 1;
  return { week, year };
}

/** "Tuần 53/2026 (28/12/2026 đến 03/01/2027)". */
export function weekLabel(monday: string) {
  const { week, year } = isoWeek(monday);
  return `Tuần ${week}/${year} (${formatDate(toUtc(monday))} đến ${formatDate(toUtc(addDays(monday, 6)))})`;
}
