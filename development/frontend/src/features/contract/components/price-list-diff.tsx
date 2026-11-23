import { Badge } from "@/components/ui/badge";
import { diffLines, diffSummary, dong, type PackageDiff, type PriceListDiff } from "../price-list-schema";

const CHANGE = {
  ADDED: { label: "Thêm mới", variant: "success" },
  REMOVED: { label: "Bỏ", variant: "danger" },
  CHANGED: { label: "Thay đổi", variant: "warning" },
  UNCHANGED: { label: "Không đổi", variant: "pending" },
} as const;

function Line({ p }: { p: PackageDiff }) {
  const price = p.change === "REMOVED" ? p.oldPrice : p.newPrice;
  const lines = diffLines(p);
  return (
    <>
      <div className="flex flex-wrap items-center gap-2">
        <Badge variant={CHANGE[p.change].variant}>{CHANGE[p.change].label}</Badge>
        <span className="font-semibold">{p.code}</span><span>{p.name}</span>
        {p.change !== "CHANGED" && <span className="text-muted-foreground">{dong(price)}</span>}
      </div>
      {lines.length > 0 && <ul className="ml-4 list-disc space-y-0.5 text-[0.9375rem]">{lines.map((l) => <li key={l}>{l}</li>)}</ul>}
    </>
  );
}

/** Khối "So với phiên bản đang áp dụng" (mục 4.5), dùng chung hai phía; không có phiên bản trước thì không hiện. */
export function PriceListDiffBlock({ diff }: { diff: PriceListDiff | null }) {
  if (!diff) return null;
  const same = diff.packages.filter((p) => p.change === "UNCHANGED");
  return (
    <section aria-label="So với phiên bản đang áp dụng" className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
      <h2 className="text-[1.0625rem] font-semibold">So với phiên bản {diff.baseVersionNo}</h2>
      <p className="text-[0.9375rem]">{diffSummary(diff)}</p>
      <ul className="space-y-3">
        {diff.packages.filter((p) => p.change !== "UNCHANGED").map((p) => <li key={p.code} className="space-y-1"><Line p={p} /></li>)}
      </ul>
      {same.length > 0 && (
        <details className="text-[0.9375rem]">
          <summary className="cursor-pointer text-muted-foreground">Không đổi ({same.length} gói)</summary>
          <ul className="mt-2 space-y-2">{same.map((p) => <li key={p.code} className="space-y-1"><Line p={p} /></li>)}</ul>
        </details>
      )}
    </section>
  );
}
