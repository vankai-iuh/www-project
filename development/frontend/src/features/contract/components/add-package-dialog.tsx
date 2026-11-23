import { ErrorBox } from "@/components/error-box";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import { useTemplatePrices } from "../api/price-lists";
import { dong, portionLines } from "../price-list-schema";

/** "Thêm gói": các gói mẫu đang dùng chưa có trong phiên bản (theo mã); chọn một gói thì chép kèm cơ cấu (mục 4.2 bước 4). */
export function AddPackageDialog({ existingCodes, onPick, onClose }: { existingCodes: string[]; onPick: (packageId: number) => Promise<unknown>; onClose: () => void }) {
  const { data, isPending, error } = useTemplatePrices();
  const rows = (data ?? []).filter((r) => r.status === "ACTIVE" && !existingCodes.includes(r.code));
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Thêm gói</DialogTitle>
          <DialogDescription>Chọn một gói suất mẫu để chép vào phiên bản này.</DialogDescription>
        </DialogHeader>
        {isPending && <Skeleton className="h-16" aria-busy="true" />}
        {error && <ErrorBox message={error.message} />}
        {data && rows.length === 0 && <p className="text-[0.9375rem]">Không còn gói suất mẫu nào để thêm.</p>}
        <ul className="max-h-80 space-y-2 overflow-y-auto">
          {rows.map((r) => (
            <li key={r.packageId} className="flex items-start gap-3 rounded-xl border p-3">
              <div className="min-w-0 flex-1 text-[0.9375rem]">
                <p className="font-semibold">{r.code} {r.name}</p>
                {portionLines(r.portions).map((l) => <p key={l} className="text-muted-foreground">{l}</p>)}
                <p>{r.samplePrice === null ? "Chưa có giá mẫu" : dong(r.samplePrice)}</p>
              </div>
              <Button type="button" size="sm" aria-label={`Chọn gói ${r.code}`} onClick={() => void onPick(r.packageId).then(onClose, () => undefined)}>Chọn</Button>
            </li>
          ))}
        </ul>
      </DialogContent>
    </Dialog>
  );
}
