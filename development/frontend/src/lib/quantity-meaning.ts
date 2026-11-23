/** Nghĩa của số lượng chọn n trên nhóm có k cơ cấu món; rỗng khi n ngoài khoảng 1 tới k. */
export function quantityMeaning(n: number, k: number): string {
  if (!Number.isInteger(n) || n < 1 || n > k) return "";
  if (n < k) return `Chọn ${n} trong ${k}`;
  return k === 1 ? "Đi kèm" : `Đi kèm cả ${k}`;
}
