import { DotsThreeIcon } from "@phosphor-icons/react";
import { Button } from "@/components/ui/button";
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu";
import type { EmployeeRow } from "../api/employees";

export type EmployeeAction = "edit" | "role" | "disable" | "enable" | "resend";

/** Menu thao tác của một dòng (UC-04 mục 5.1 bước 3); dòng của chính mình không có "Vô hiệu hóa" và "Hạ quyền Admin". */
export function EmployeeActions({ row, onAction, resending = false }: {
  row: EmployeeRow; onAction: (a: EmployeeAction, row: EmployeeRow) => void; resending?: boolean;
}) {
  const admin = row.role === "COMPANY_ADMIN";
  const item = (a: EmployeeAction, label: string, disabled = false) =>
    <DropdownMenuItem disabled={disabled} onSelect={() => onAction(a, row)}>{label}</DropdownMenuItem>;
  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button type="button" variant="ghost" size="icon" aria-label={`Thao tác của ${row.fullName}`}>
          <DotsThreeIcon weight="bold" className="size-5" aria-hidden="true" />
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end">
        {item("edit", "Sửa")}
        {!admin && item("role", "Nâng lên Admin")}
        {admin && !row.self && item("role", "Hạ quyền Admin")}
        {row.status !== "DISABLED" && !row.self && item("disable", "Vô hiệu hóa")}
        {row.status === "DISABLED" && item("enable", "Kích hoạt lại")}
        {row.status === "PENDING_ACTIVATION" && item("resend", resending ? "Đang gửi lại email…" : "Gửi lại email đặt mật khẩu", resending)}
      </DropdownMenuContent>
    </DropdownMenu>
  );
}
