import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { LeaveGuard } from "@/components/leave-guard";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { ApiError } from "@/lib/api/client";
import { useSaveTemplatePrices, useTemplatePrices, type TemplatePriceRow } from "../api/price-lists";
import { formatPrice, portionLines, reformatPrice, validateTemplatePrices, type TemplateRowState } from "../price-list-schema";

const toState = (rows: TemplatePriceRow[]): TemplateRowState[] =>
  rows.map((r) => ({ packageId: r.packageId, checked: r.included, price: formatPrice(r.samplePrice) }));

function Editor({ rows }: { rows: TemplatePriceRow[] }) {
  const save = useSaveTemplatePrices();
  const [base, setBase] = useState(() => toState(rows));
  const [state, setState] = useState(base);
  const [errors, setErrors] = useState<Record<number, string>>({});
  const [problem, setProblem] = useState<string>();
  const dirty = JSON.stringify(state) !== JSON.stringify(base);
  // Khóa theo packageId, không theo vị trí: danh sách tải lại (gói mới, thứ tự khác) vẫn khớp đúng ô đã nhập.
  const rowState = (r: TemplatePriceRow) => state.find((x) => x.packageId === r.packageId) ?? toState([r])[0];
  const patch = (r: TemplatePriceRow, p: Partial<TemplateRowState>) =>
    setState((s) => (s.some((x) => x.packageId === r.packageId)
      ? s.map((x) => (x.packageId === r.packageId ? { ...x, ...p } : x))
      : [...s, { ...toState([r])[0], ...p }]));

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setProblem(undefined);
    const { errors: found, items } = validateTemplatePrices(state);
    setErrors(found);
    if (!items) return;
    try {
      const r = await save.mutateAsync(items);
      const next = toState(r.rows);
      setBase(next);
      setState(next);
      toast.success(r.message);
    } catch (x) {
      const err = x instanceof ApiError ? x : new ApiError(undefined);
      const mapped: Record<number, string> = {};
      Object.entries(err.errors).forEach(([k, v]) => {
        const i = /^items\[(\d+)\]/.exec(k)?.[1];
        if (i !== undefined) mapped[items[Number(i)].packageId] = v;
      });
      setErrors(mapped);
      if (Object.keys(mapped).length === 0) setProblem(err.message);
    }
  };

  return (
    <form onSubmit={(e) => void submit(e)} noValidate className="space-y-4">
      <LeaveGuard dirty={dirty} />
      {problem && <ErrorBox message={problem} />}
      <ul className="divide-y rounded-2xl bg-card shadow-card">
        {rows.map((r) => {
          const s = rowState(r);
          const inactive = r.status === "INACTIVE";
          return (
            <li key={r.packageId} className="grid items-start gap-x-3 gap-y-2 px-4 py-3 md:grid-cols-[auto_6rem_1fr_2fr_12rem]">
              <Checkbox
                aria-label={`Đưa gói ${r.code} vào bảng giá mẫu`} checked={s.checked} disabled={inactive && !s.checked}
                onCheckedChange={(v) => patch(r, { checked: v === true })}
              />
              <p className="break-all text-[0.9375rem] text-muted-foreground">{r.code}</p>
              <p className="min-w-0 break-words font-semibold">{r.name} {inactive && <Badge variant="pending">Ngừng dùng</Badge>}</p>
              <div className="space-y-0.5 text-[0.9375rem]">{portionLines(r.portions).map((l) => <p key={l}>{l}</p>)}</div>
              <div className={`space-y-1 ${s.checked ? "" : "opacity-50"}`}>
                <Input
                  inputMode="numeric" maxLength={10} aria-label={`Giá mẫu ${r.code} (đ/suất)`} placeholder="Giá mẫu (đ/suất)" disabled={!s.checked}
                  aria-invalid={!!errors[r.packageId]} value={s.price} onChange={(e) => patch(r, { price: reformatPrice(e.target.value) })}
                />
                {errors[r.packageId] && <p role="alert" className="text-[0.8125rem] text-destructive">{errors[r.packageId]}</p>}
              </div>
            </li>
          );
        })}
      </ul>
      <div className="flex justify-end">
        <Button type="submit" disabled={save.isPending}>{save.isPending ? "Đang lưu…" : "Lưu"}</Button>
      </div>
    </form>
  );
}

/** Bảng giá mẫu (design/ui/dot-5-bang-gia-hop-dong.md mục 2). */
export function TemplatePriceForm() {
  const { data, isPending, error, refetch } = useTemplatePrices();
  if (isPending) return <Skeleton className="h-40 rounded-2xl" aria-busy="true" />;
  if (error) return <ErrorBox message={error.message} onRetry={() => void refetch()} />;
  if (data.length === 0) {
    return (
      <div className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">
        <p>Chưa có gói suất mẫu. Vui lòng tạo gói suất trước.</p>
        <Link to="/supplier/packages" className="text-status-info underline-offset-4 hover:underline">Gói suất mẫu</Link>
      </div>
    );
  }
  return <Editor rows={data} />;
}
