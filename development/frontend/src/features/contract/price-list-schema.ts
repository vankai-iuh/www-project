import { quantityMeaning } from "@/lib/quantity-meaning";

// Câu thông báo trùng với design/ui/dot-5-bang-gia-hop-dong.md và backend.
export const MSG = {
  samplePrice: "Giá mẫu phải lớn hơn 0.",
  leave: "Bạn có thay đổi chưa lưu. Rời trang?",
  rejectReason: "Vui lòng nhập lý do từ chối.",
};
export const MAX_PRICE = 10_000_000;

export type PriceListStatus = "DRAFT" | "PENDING" | "REJECTED" | "CONFIRMED" | "ACTIVE" | "SUPERSEDED" | "CANCELLED";
export const PRICE_LIST_STATUS: Record<PriceListStatus, { label: string; variant: "pending" | "info" | "danger" | "warning" | "success" }> = {
  DRAFT: { label: "Nháp", variant: "pending" },
  PENDING: { label: "Chờ xác nhận", variant: "info" },
  REJECTED: { label: "Bị từ chối", variant: "danger" },
  CONFIRMED: { label: "Đã xác nhận, chờ hiệu lực", variant: "warning" },
  ACTIVE: { label: "Đang áp dụng", variant: "success" },
  SUPERSEDED: { label: "Đã thay thế", variant: "pending" },
  CANCELLED: { label: "Đã hủy", variant: "pending" },
};
export const CONTRACT_STATUS: Record<string, { label: string; variant: "pending" | "info" | "danger" | "warning" | "success" }> = {
  DRAFT: { label: "Nháp", variant: "pending" },
  SENT: { label: "Chờ xác nhận", variant: "info" },
  REJECTED: { label: "Bị từ chối", variant: "danger" },
  CONFIRMED: { label: "Đã xác nhận, chờ hiệu lực", variant: "warning" },
  ACTIVE: { label: "Hiệu lực", variant: "success" },
  TERMINATING: { label: "Sắp chấm dứt", variant: "warning" },
  EXPIRED: { label: "Hết hạn", variant: "pending" },
  TERMINATED: { label: "Đã chấm dứt", variant: "pending" },
  CANCELLED: { label: "Đã hủy", variant: "pending" },
};

/** Số nguyên đồng hiển thị có dấu chấm hàng nghìn; null là ô trống. */
export const formatPrice = (n: number | null) => (n === null ? "" : n.toLocaleString("vi-VN"));
/** "35.000 đ" (chữ "đ" cách số, theo câu so sánh của mục 4.5). */
export const dong = (n: number | null) => (n === null ? "chưa có giá" : `${formatPrice(n)} đ`);
/** Chỉ giữ chữ số: "35.000" thành 35000; ô trống hoặc không có chữ số là null. */
export function parsePrice(s: string): number | null {
  const digits = s.replace(/\D/g, "");
  return digits === "" ? null : Number(digits);
}
/** Gõ vào ô giá: bỏ ký tự không phải chữ số rồi định dạng lại. */
export const reformatPrice = (s: string) => formatPrice(parsePrice(s));

export type SummaryPortion = { id?: number; name: string; groups: { categoryName: string; selectionQuantity: number; itemCount: number }[] };

/** Mỗi phần một dòng: "Phần mặn: Món mặn (Chọn 1 trong 2), Cơm (Đi kèm)". */
export const portionLines = (portions: SummaryPortion[]) =>
  portions.map((p) => `${p.name}: ${p.groups.map((g) => `${g.categoryName} (${quantityMeaning(g.selectionQuantity, g.itemCount)})`).join(", ")}`);

export type TemplateRowState = { packageId: number; checked: boolean; price: string };

/** Kiểm trước khi lưu bảng giá mẫu: lỗi theo packageId (câu 1a.4.1) hoặc danh sách gửi lên. */
export function validateTemplatePrices(rows: TemplateRowState[]) {
  const errors: Record<number, string> = {};
  const items: { packageId: number; samplePrice: number }[] = [];
  for (const r of rows.filter((x) => x.checked)) {
    const price = parsePrice(r.price);
    if (price === null || price <= 0 || price > MAX_PRICE) errors[r.packageId] = MSG.samplePrice;
    else items.push({ packageId: r.packageId, samplePrice: price });
  }
  return { errors, items: Object.keys(errors).length === 0 ? items : undefined };
}

export type Role = "MAIN" | "SIDE";
export type GroupDiff = {
  portionName: string; categoryName: string; change: "ADDED" | "REMOVED" | "CHANGED";
  oldRole: Role | null; newRole: Role | null;
  oldQuantity: number | null; oldItemCount: number | null; newQuantity: number | null; newItemCount: number | null;
  addedItems: string[]; removedItems: string[];
};
export type PackageDiff = {
  code: string; name: string; change: "ADDED" | "REMOVED" | "CHANGED" | "UNCHANGED";
  oldPrice: number | null; newPrice: number | null; groups: GroupDiff[];
};
export type PriceListDiff = { baseVersionNo: number; structureChanged: boolean; packages: PackageDiff[] };

const ROLE = { MAIN: "Món chính", SIDE: "Món phụ" } as const;
const meaning = (q: number | null, k: number | null) => (q === null || k === null ? "" : quantityMeaning(q, k) || String(q));

/** Dòng mô tả khối so sánh cho một gói (mục 4.5); gói thêm hoặc bỏ không có dòng chi tiết. */
export function diffLines(p: PackageDiff): string[] {
  if (p.change !== "CHANGED") return [];
  const lines: string[] = [];
  if (p.oldPrice !== p.newPrice) lines.push(`Giá: ${dong(p.oldPrice)} thành ${dong(p.newPrice)}`);
  for (const g of p.groups) {
    const where = `${g.categoryName} (${g.portionName})`;
    if (g.change === "ADDED") { lines.push(`Thêm nhóm món ${where}`); continue; }
    if (g.change === "REMOVED") { lines.push(`Bỏ nhóm món ${where}`); continue; }
    if (g.oldRole && g.newRole && g.oldRole !== g.newRole) lines.push(`${g.categoryName}: ${ROLE[g.oldRole]} thành ${ROLE[g.newRole]}`);
    const oldM = meaning(g.oldQuantity, g.oldItemCount);
    const newM = meaning(g.newQuantity, g.newItemCount);
    if (oldM !== newM) lines.push(`${g.categoryName}: ${oldM} thành ${newM}`);
    if (g.addedItems.length) lines.push(`${g.categoryName}: thêm cơ cấu món ${g.addedItems.join(", ")}`);
    if (g.removedItems.length) lines.push(`${g.categoryName}: bỏ cơ cấu món ${g.removedItems.join(", ")}`);
  }
  return lines;
}

export const diffSummary = (d: PriceListDiff) => (d.structureChanged ? "Phiên bản này đổi cơ cấu suất." : "Phiên bản này chỉ đổi giá.");

// Câu thông báo của bước gửi, trùng PriceListService (UC-16 6.1 đến 6.3).
export const SEND_MSG = {
  checkPackages: "Vui lòng kiểm tra giá và cơ cấu của các gói được đánh dấu.",
  price: "Vui lòng nhập đơn giá lớn hơn 0.",
  noPackage: "Phiên bản phải có ít nhất một gói.",
  dateRequired: "Vui lòng nhập ngày áp dụng.",
  datePast: "Ngày áp dụng không được ở quá khứ.",
  reason: "Vui lòng nhập lý do điều chỉnh.",
};

export type SendDraft = {
  proposedEffectiveDate: string | null; adjustmentReason: string; requiresReason: boolean;
  prices: { itemId: number; unitPrice: number | null }[];
};

/**
 * Kiểm phiên bản nháp trước khi gửi, cùng điều kiện với backend nhưng báo mọi lỗi một lần.
 * Khóa lỗi theo backend: "packages", "packages.<itemId>", "proposedEffectiveDate", "adjustmentReason".
 * Cơ cấu gói chỉ backend kiểm. `today` dạng yyyy-MM-dd.
 */
export function validateBeforeSend(d: SendDraft, today: string): { errors: Record<string, string>; banner?: string } {
  const errors: Record<string, string> = {};
  if (d.prices.length === 0) errors.packages = SEND_MSG.noPackage;
  for (const p of d.prices) {
    if (p.unitPrice === null || p.unitPrice <= 0 || p.unitPrice > MAX_PRICE) errors[`packages.${p.itemId}`] = SEND_MSG.price;
  }
  const banner = Object.keys(errors).length > 0 ? SEND_MSG.checkPackages : undefined;
  if (!d.proposedEffectiveDate) errors.proposedEffectiveDate = SEND_MSG.dateRequired;
  else if (d.proposedEffectiveDate < today) errors.proposedEffectiveDate = SEND_MSG.datePast;
  if (d.requiresReason && d.adjustmentReason.trim() === "") errors.adjustmentReason = SEND_MSG.reason;
  return { errors, banner };
}

/** "Phiên bản 2" hoặc "Nháp" khi chưa được cấp số. */
export const versionLabel = (versionNo: number | null) => (versionNo === null ? "Nháp" : `Phiên bản ${versionNo}`);
