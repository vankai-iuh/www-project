import { useEffect, useState } from "react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api/client";
import { useResendActivation } from "../api/registration";

export const RESENT = "Đã gửi lại email kích hoạt.";
export const RESEND_COOLDOWN = 60; // giây, trùng RESEND_COOLDOWN của backend

/**
 * Nút gửi lại link kích hoạt (UC-01 luồng 6a). Sau mỗi lần gửi, hoặc khi backend báo gửi quá sớm (429 kèm
 * retryAfterSeconds), nút đếm ngược rồi mới bấm lại được.
 */
export function ResendActivationButton({
  registrationId,
  label = "Gửi lại email kích hoạt",
  initialWait = 0,
  variant = "outline",
  className,
}: {
  registrationId: number;
  label?: string;
  initialWait?: number;
  variant?: "outline" | "default";
  className?: string;
}) {
  const resend = useResendActivation();
  const [wait, setWait] = useState(initialWait);

  useEffect(() => {
    if (wait <= 0) return;
    const timer = setTimeout(() => setWait((w) => w - 1), 1000);
    return () => clearTimeout(timer);
  }, [wait]);

  return (
    <Button
      type="button"
      variant={variant}
      className={className}
      disabled={resend.isPending || wait > 0}
      onClick={() =>
        resend.mutate(registrationId, {
          onSuccess: () => {
            toast.success(RESENT);
            setWait(RESEND_COOLDOWN);
          },
          onError: (e) => {
            toast.error(e.message);
            const retry = e instanceof ApiError ? e.properties.retryAfterSeconds : undefined;
            if (typeof retry === "number") setWait(retry);
          },
        })
      }
    >
      {wait > 0 ? `${label} (${wait} giây)` : label}
    </Button>
  );
}
