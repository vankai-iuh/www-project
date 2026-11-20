import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api/client";

export const IMAGE_ERROR = "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.";
const validImage = (f: File) => /\.(jpe?g|png)$/i.test(f.name) && f.size <= 5 * 1024 * 1024;

/** Nút chọn ảnh lưu ngay khi chọn; báo sai loại, quá 5 MB hoặc lỗi từ backend ngay dưới nút. */
export function ImageUploadButton({ label, onFile, pending, variant = "outline" }: {
  label: string; onFile: (f: File) => Promise<unknown>; pending?: boolean; variant?: "outline" | "ghost";
}) {
  const input = useRef<HTMLInputElement>(null);
  const [error, setError] = useState<string>();
  return (
    <div className="space-y-1">
      <input
        ref={input}
        type="file"
        accept=".jpg,.jpeg,.png"
        className="sr-only"
        tabIndex={-1}
        aria-label={label}
        onChange={async (e) => {
          const f = e.target.files?.[0];
          e.target.value = "";
          if (!f) return;
          if (!validImage(f)) return setError(IMAGE_ERROR);
          setError(undefined);
          try {
            await onFile(f);
          } catch (err) {
            setError(err instanceof ApiError ? err.message : IMAGE_ERROR);
          }
        }}
      />
      <Button type="button" variant={variant} disabled={pending} onClick={() => input.current?.click()}>{label}</Button>
      {error && <p role="alert" className="text-[0.8125rem] text-destructive">{error}</p>}
    </div>
  );
}
