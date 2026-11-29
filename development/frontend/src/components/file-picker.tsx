import { useRef } from "react";
import { Button } from "@/components/ui/button";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";

const size = (f: File) =>
  f.size < 0.1 * 1024 * 1024
    ? `${Math.max(1, Math.round(f.size / 1024))} KB`
    : `${(f.size / 1024 / 1024).toLocaleString("vi-VN", { minimumFractionDigits: 1, maximumFractionDigits: 1 })} MB`;

/** Ô chọn file tiếng Việt (input gốc ẩn bằng sr-only, vì ô gốc hiện "Choose File"); hiện tên, dung lượng, nút "Bỏ". */
export function FilePicker({ id, label, value, onChange, onBlur, error, hint = "PDF, JPG, PNG, tối đa 5 MB.", accept = ".pdf,.jpg,.jpeg,.png" }: {
  id: string; label: string; value: File | null; onChange: (f: File | null) => void; onBlur?: () => void;
  error?: { message?: string }; hint?: string; accept?: string;
}) {
  const input = useRef<HTMLInputElement>(null);
  return (
    <Field data-invalid={!!error} className="relative">
      <FieldLabel htmlFor={id}>{label}</FieldLabel>
      <Input
        ref={input}
        id={id}
        type="file"
        accept={accept}
        className="sr-only max-w-px"
        tabIndex={-1}
        aria-invalid={!!error}
        onBlur={onBlur}
        onChange={(e) => onChange(e.target.files?.[0] ?? null)}
      />
      <div className="flex flex-wrap items-center gap-2 text-[0.8125rem] text-muted-foreground">
        <Button
          type="button"
          variant="outline"
          aria-invalid={!!error}
          className={error ? "border-destructive" : undefined}
          onClick={() => input.current?.click()}
        >
          {value ? "Chọn file khác" : "Chọn file"}
        </Button>
        {value ? (
          <>
            <span>{value.name} · {size(value)}</span>
            <Button
              type="button"
              variant="ghost"
              size="sm"
              aria-label={`Bỏ file ${label}`}
              onClick={() => {
                onChange(null);
                if (input.current) input.current.value = "";
              }}
            >
              Bỏ
            </Button>
          </>
        ) : (
          <span>Chưa chọn file</span>
        )}
      </div>
      <p className="text-[0.8125rem] text-muted-foreground">{hint}</p>
      {error && <FieldError errors={[error]} />}
    </Field>
  );
}
