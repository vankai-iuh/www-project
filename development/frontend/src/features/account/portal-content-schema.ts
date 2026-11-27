import { z } from "zod";
import type { PortalTexts } from "./api/portal-content";

// Biểu mẫu quản trị nội dung trang giới thiệu (design/ui/cong-thong-tin-khach.md mục 10). Danh sách ý và danh sách bước
// nhập trong ô nhiều dòng, mỗi dòng một mục; câu lỗi và giới hạn trùng backend (PortalTexts).

export const REQUIRED = "Vui lòng nhập nội dung.";
const tooLong = (max: number) => `Tối đa ${max} ký tự.`;
const text = (max: number) => z.string().trim().min(1, REQUIRED).max(max, tooLong(max));
const optional = (max: number) => z.string().trim().max(max, tooLong(max));
export const lines = (s: string) => s.split("\n").map((l) => l.trim()).filter(Boolean);
/** Ô nhiều dòng: từ min đến max dòng có chữ, mỗi dòng tối đa lineMax ký tự. */
const lineList = (min: number, max: number, lineMax: number) => z.string().superRefine((v, ctx) => {
  const items = lines(v);
  if (items.length < min || items.length > max) ctx.addIssue({ code: "custom", message: `Cần từ ${min} đến ${max} mục.` });
  else if (items.some((l) => l.length > lineMax)) ctx.addIssue({ code: "custom", message: `Mỗi dòng ${tooLong(lineMax).toLowerCase()}` });
});
const audience = z.object({ points: lineList(1, 6, 150), note: optional(300) });

export const portalSchema = z.object({
  home: z.object({
    heroTitle: text(150),
    heroLead: text(500),
    steps: z.array(z.object({ title: text(100), text: text(300) })).min(1).max(9),
    company: audience,
    employee: audience,
    supplier: audience,
    faq: z.array(z.object({ question: text(200), answer: text(1000) })).max(20),
  }),
  forCompanies: z.object({ lead: text(500), steps: lineList(1, 12, 300), highlightTitle: text(150), highlightText: text(500), ctaTitle: text(150) }),
  forSuppliers: z.object({ lead: text(500), steps: lineList(1, 12, 300), note: optional(300), ctaTitle: text(150) }),
  footer: z.object({ description: text(300), bottomNote: optional(300) }),
});

export type PortalForm = z.input<typeof portalSchema>;

const join = (items: string[]) => items.join("\n");
const audienceForm = (a: PortalTexts["home"]["company"]) => ({ points: join(a.points), note: a.note ?? "" });

export function toForm(c: PortalTexts): PortalForm {
  return {
    home: { ...c.home, company: audienceForm(c.home.company), employee: audienceForm(c.home.employee), supplier: audienceForm(c.home.supplier) },
    forCompanies: { ...c.forCompanies, steps: join(c.forCompanies.steps) },
    forSuppliers: { ...c.forSuppliers, steps: join(c.forSuppliers.steps), note: c.forSuppliers.note ?? "" },
    footer: { description: c.footer.description, bottomNote: c.footer.bottomNote ?? "" },
  };
}

const blankToNull = (s: string) => s.trim() || undefined;
const audienceOut = (a: PortalForm["home"]["company"]) => ({ points: lines(a.points), note: blankToNull(a.note) });

/** Giá trị đã qua zod (đã bỏ khoảng trắng hai đầu) sang dạng gửi backend. */
export function fromForm(v: PortalForm): PortalTexts {
  return {
    home: {
      ...v.home,
      company: audienceOut(v.home.company), employee: audienceOut(v.home.employee), supplier: audienceOut(v.home.supplier),
    },
    forCompanies: { ...v.forCompanies, steps: lines(v.forCompanies.steps) },
    forSuppliers: { ...v.forSuppliers, steps: lines(v.forSuppliers.steps), note: blankToNull(v.forSuppliers.note) },
    footer: { description: v.footer.description, bottomNote: blankToNull(v.footer.bottomNote) },
  };
}

/** Lỗi theo đường dẫn của backend ("content.home.company.points[1]") sang tên ô của biểu mẫu ("home.company.points"). */
export function formPath(serverPath: string) {
  const p = serverPath.replace(/^content\./, "");
  return /\.(points|steps)\[\d+\]$/.test(p) && !p.startsWith("home.steps") ? p.replace(/\[\d+\]$/, "") : p.replace(/\[(\d+)\]/g, ".$1");
}

/** Thẻ chứa ô (để chuyển tới thẻ có lỗi đầu tiên). */
export const tabOf = (path: string) => path.split(".")[0] as "home" | "forCompanies" | "forSuppliers" | "footer";
