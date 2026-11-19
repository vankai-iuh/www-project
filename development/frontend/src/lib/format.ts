const money = new Intl.NumberFormat("vi-VN");

/** 35000 thành "35.000đ" (WR-41). */
export function formatMoney(value: number) {
  return `${money.format(value)}đ`;
}
