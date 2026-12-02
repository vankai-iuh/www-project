import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Field, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { ApiError } from "@/lib/api/client";
import { todayIso } from "@/lib/format";
import { useCreateWeeklyMenu, useWeeklyContracts, useWeeklyMenus } from "../api/weekly-menus";
import { addDays, mondayOf, weekLabel } from "@/lib/week";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";

export const WeeklyStatusBadge = ({ status }: { status: string }) =>
  status === "PUBLISHED" ? <Badge variant="success">Đã công bố</Badge> : <Badge variant="pending">Nháp</Badge>;

/** Chọn hợp đồng và tuần, khởi tạo hoặc mở thực đơn tuần (UC-29 bước 1, luồng 1a; design/ui/dot-6-ca-an-thuc-don.md mục 4.1). */
export function WeeklyMenuPicker() {
  const [params, setParams] = useSearchParams();
  const navigate = useNavigate();
  const contracts = useWeeklyContracts();
  const contractId = Number(params.get("contractId")) || contracts.data?.[0]?.id;
  const weeks = useWeeklyMenus(contractId);
  const create = useCreateWeeklyMenu(contractId ?? 0);
  const [date, setDate] = useState(addDays(todayIso(), 7));
  const [problem, setProblem] = useState<string>();
  const monday = date ? mondayOf(date) : "";
  const existing = weeks.data?.find((w) => w.weekStart === monday);

  const start = async () => {
    setProblem(undefined);
    try {
      const r = await create.mutateAsync(monday);
      navigate(`/supplier/weekly-menus/${r.weeklyMenu.id}`, { state: { skipped: r.skipped, message: r.message } });
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      const existingId = err.properties.weeklyMenuId;
      if (typeof existingId === "number") navigate(`/supplier/weekly-menus/${existingId}`);
      else setProblem(err.errors.weekStart ?? err.message);
    }
  };

  if (contracts.isPending) return <Skeleton className="h-48 rounded-2xl" aria-busy="true" />;
  if (contracts.error) return <ErrorBox message={contracts.error.message} onRetry={() => void contracts.refetch()} />;
  if (contracts.data.length === 0) return <p className={`${card} text-[0.9375rem]`}>Chưa có hợp đồng đã được doanh nghiệp xác nhận.</p>;

  return (
    <div className="space-y-4">
      <Field className={card}>
        <FieldLabel htmlFor="contract">Hợp đồng</FieldLabel>
        <Select value={contractId ? String(contractId) : ""} onValueChange={(v) => setParams({ contractId: v })}>
          <SelectTrigger id="contract" className="w-full"><SelectValue placeholder="Chọn hợp đồng" /></SelectTrigger>
          <SelectContent>
            {contracts.data.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.contractNo} · {c.companyName}</SelectItem>)}
          </SelectContent>
        </Select>
        {contractId && <Link to={`/supplier/contracts/${contractId}/setup`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Khung thực đơn của hợp đồng</Link>}
      </Field>

      <section className={`${card} space-y-3`} aria-label="Khởi tạo">
        <h2 className="text-[1.0625rem] font-semibold">Khởi tạo thực đơn tuần</h2>
        <Field>
          <FieldLabel htmlFor="week">Chọn một ngày trong tuần</FieldLabel>
          <Input id="week" type="date" value={date} onChange={(e) => setDate(e.target.value)} className="w-fit" />
        </Field>
        {monday && <p className="text-[0.9375rem]">{weekLabel(monday)}</p>}
        {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
        {existing
          ? <Button asChild><Link to={`/supplier/weekly-menus/${existing.id}`}>Mở thực đơn tuần</Link></Button>
          : <Button type="button" disabled={!monday || create.isPending} onClick={start}>{create.isPending ? "Đang khởi tạo…" : "Khởi tạo thực đơn tuần"}</Button>}
      </section>

      <section className={card} aria-label="Các tuần đã khởi tạo">
        <h2 className="text-[1.0625rem] font-semibold">Các tuần đã khởi tạo</h2>
        {weeks.isPending && <Skeleton className="mt-2 h-16" />}
        {weeks.data?.length === 0 && <p className="mt-2 text-[0.9375rem] text-muted-foreground">Hợp đồng chưa có thực đơn tuần nào.</p>}
        <ul className="divide-y">
          {weeks.data?.map((w) => (
            <li key={w.id}>
              <Link to={`/supplier/weekly-menus/${w.id}`} className="flex flex-wrap items-center justify-between gap-2 py-2 hover:bg-muted/50">
                <span>{weekLabel(w.weekStart)}</span>
                <span className="flex items-center gap-2 text-[0.9375rem] text-muted-foreground">
                  {w.emptyCount > 0 && `Còn ${w.emptyCount} ô trống`}
                  <WeeklyStatusBadge status={w.status} />
                </span>
              </Link>
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}
