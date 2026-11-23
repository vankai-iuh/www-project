import { XIcon } from "@phosphor-icons/react";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { useProvinces, useWards } from "@/lib/api/locations";

export type DeliveryWard = { id: number; name: string; provinceId: number; provinceName: string };

/** Khu vực giao: nút mở hộp chọn Tỉnh/Thành phố, tìm theo tên, đánh dấu Phường/Xã; mục đã chọn hiện thẻ nhỏ có nút bỏ. */
export function DeliveryAreaField({ value, onChange, error }: {
  value: DeliveryWard[]; onChange: (v: DeliveryWard[]) => void; error?: { message?: string };
}) {
  const [open, setOpen] = useState(false);
  const [province, setProvince] = useState("");
  const [query, setQuery] = useState("");
  const provinces = useProvinces();
  const wards = useWards(province ? Number(province) : undefined);
  const shown = (wards.data ?? []).filter((w) => (w.name ?? "").toLowerCase().includes(query.trim().toLowerCase()));
  const selected = (id: number) => value.some((w) => w.id === id);
  const toggle = ({ id, name }: { id?: number; name?: string }) =>
    onChange(selected(id!) ? value.filter((x) => x.id !== id) : [...value, { id: id!, name: name ?? "", provinceId: Number(province), provinceName: provinces.data?.find((p) => p.id === Number(province))?.name ?? "" }]);

  return (
    <Field data-invalid={!!error}>
      <FieldLabel>Khu vực giao</FieldLabel>
      <div>
        <Button type="button" variant="outline" aria-invalid={!!error} className={error ? "border-destructive" : undefined} onClick={() => setOpen(true)}>
          Chọn khu vực giao
        </Button>
      </div>
      {value.length > 0 && (
        <ul className="flex flex-wrap gap-2" aria-label="Khu vực giao đã chọn">
          {value.map((w) => (
            <li key={w.id} className="flex items-center gap-1 rounded-full bg-muted py-1 pr-1 pl-3 text-[0.8125rem]">
              {w.name}, {w.provinceName}
              <button
                type="button"
                aria-label={`Bỏ ${w.name}`}
                className="rounded-full p-1 hover:bg-background focus-visible:ring-2 focus-visible:ring-ring"
                onClick={() => onChange(value.filter((x) => x.id !== w.id))}
              >
                <XIcon className="size-3.5" aria-hidden="true" />
              </button>
            </li>
          ))}
        </ul>
      )}
      {error && <FieldError errors={[error]} />}

      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Chọn khu vực giao</DialogTitle>
            <DialogDescription>Chọn Tỉnh/Thành phố rồi đánh dấu các Phường/Xã. Có thể chọn nhiều tỉnh.</DialogDescription>
          </DialogHeader>
          <div className="space-y-3">
            <label className="block space-y-1 text-[0.9375rem]">
              <span>Tỉnh/Thành phố</span>
              <select
                className="h-10 w-full rounded-lg border border-input bg-background px-3"
                value={province}
                onChange={(e) => { setProvince(e.target.value); setQuery(""); }}
              >
                <option value="">{provinces.isPending ? "Đang tải…" : "Chọn Tỉnh/Thành phố"}</option>
                {provinces.data?.map((p) => <option key={p.id} value={String(p.id)}>{p.name}</option>)}
              </select>
            </label>
            {province && (
              <>
                <Input aria-label="Tìm Phường/Xã" placeholder="Tìm theo tên" value={query} onChange={(e) => setQuery(e.target.value)} />
                <ul className="max-h-64 space-y-1 overflow-y-auto">
                  {wards.isPending && <li className="text-[0.9375rem]">Đang tải…</li>}
                  {wards.isError && <li role="alert" className="text-[0.9375rem] text-destructive">{wards.error.message}</li>}
                  {shown.map((w) => (
                    <li key={w.id}>
                      <label className="flex cursor-pointer items-center gap-2 rounded-lg px-2 py-2 text-[0.9375rem] hover:bg-muted">
                        <Checkbox checked={selected(w.id!)} onCheckedChange={() => toggle(w)} />
                        {w.name}
                      </label>
                    </li>
                  ))}
                  {wards.data && shown.length === 0 && <li className="text-[0.9375rem] text-muted-foreground">Không có Phường/Xã phù hợp.</li>}
                </ul>
              </>
            )}
          </div>
          <DialogFooter>
            <Button type="button" onClick={() => setOpen(false)}>Xong</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </Field>
  );
}
