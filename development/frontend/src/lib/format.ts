const money = new Intl.NumberFormat("vi-VN");
const ZONE = "Asia/Ho_Chi_Minh";
const date = new Intl.DateTimeFormat("vi-VN", { day: "2-digit", month: "2-digit", year: "numeric", timeZone: ZONE });
const time = new Intl.DateTimeFormat("vi-VN", { hour: "2-digit", minute: "2-digit", hour12: false, timeZone: ZONE });

/** 35000 thành "35.000đ" (WR-41). */
export function formatMoney(value: number) {
  return `${money.format(value)}đ`;
}

/** Ngày dd/mm/yyyy theo giờ Việt Nam (WR-41). */
export function formatDate(value: string | Date) {
  return date.format(new Date(value));
}

/** "hh:mm dd/mm/yyyy" theo giờ Việt Nam (WR-41). */
export function formatDateTime(value: string | Date) {
  const d = new Date(value);
  return `${time.format(d)} ${date.format(d)}`;
}

/** "hh:mm" theo giờ Việt Nam. */
export function formatTime(value: string | Date) {
  return time.format(new Date(value));
}

/** Hôm nay dạng yyyy-MM-dd theo giờ Việt Nam, để so với ngày của API. */
export function todayIso() {
  return new Date().toLocaleDateString("sv-SE", { timeZone: ZONE });
}
