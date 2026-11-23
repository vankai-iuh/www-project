import { Button } from "@/components/ui/button";

/** Khung báo lỗi chung (design/ui/he-thong-giao-dien.md); có onRetry thì kèm nút "Thử lại". */
export function ErrorBox({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <div role="alert" className="flex flex-wrap items-center gap-3 rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
      <span className="min-w-0 flex-1">{message}</span>
      {onRetry && <Button type="button" variant="outline" size="sm" onClick={onRetry}>Thử lại</Button>}
    </div>
  );
}
