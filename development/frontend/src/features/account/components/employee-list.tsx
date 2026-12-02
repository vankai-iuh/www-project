import { MagnifyingGlassIcon } from "@phosphor-icons/react";
import { useState } from "react";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import {
  useDepartments, useDisableEmployee, useEmployees, useEnableEmployee, useResendSetup, useSetRole, type EmployeeRow,
} from "../api/employees";
import { type EmployeeAction } from "./employee-actions";
import { EmployeeFormDialog } from "./employee-form-dialog";
import { EmployeeCards, EmployeeTable } from "./employee-rows";

const ALL = "all";

type Dialog = { kind: "add" } | { kind: EmployeeAction; row: EmployeeRow };

/** Trang nhân viên (UC-04): bảng ở máy tính, thẻ ở điện thoại, lọc theo phòng ban, không phân trang (đề xuất 9). */
export function EmployeeList() {
  const [department, setDepartment] = useState(ALL);
  const [dialog, setDialog] = useState<Dialog>();
  const employees = useEmployees(department === ALL ? undefined : Number(department));
  const departments = useDepartments();
  const setRole = useSetRole();
  const disable = useDisableEmployee();
  const enable = useEnableEmployee();
  const resend = useResendSetup();

  // Lỗi nghiệp vụ (vd 409 câu 3b.2.1, 3c.2.1) hiện bằng toast lỗi, hộp xác nhận đóng.
  const run = async (task: () => Promise<unknown>) => {
    try { await task(); } catch (e) { toast.error((e as Error).message); }
  };
  // Gửi lại email chạy ngay (không hộp xác nhận): khóa mục menu của dòng đó và bỏ qua lần bấm khi đang gửi để không gửi hai thư.
  const resendingId = resend.isPending ? resend.variables : undefined;
  const onAction = (kind: EmployeeAction, row: EmployeeRow) => {
    if (kind !== "resend") return setDialog({ kind, row });
    if (resend.isPending) return;
    void run(async () => { await resend.mutateAsync(row.id); toast.success("Đã gửi lại email đặt mật khẩu."); });
  };

  const [query, setQuery] = useState("");
  const needle = query.trim().toLowerCase();
  const all = employees.data ?? [];
  // Tìm ngay trên trình duyệt theo mã, họ tên, email (danh sách không phân trang).
  const rows = needle ? all.filter((r) => [r.employeeCode, r.fullName, r.email].some((v) => v?.toLowerCase().includes(needle))) : all;
  // Đang lọc phòng ban hoặc tìm kiếm mà không có ai thì không phải "chưa có nhân viên nào".
  const filtered = department !== ALL || needle !== "";
  const close = () => setDialog(undefined);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex w-full flex-wrap items-center gap-2 sm:w-auto">
          <div className="relative w-full sm:w-64">
            <MagnifyingGlassIcon className="pointer-events-none absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" aria-hidden="true" />
            <Input type="search" aria-label="Tìm nhân viên" placeholder="Tìm theo mã, họ tên, email" className="w-full pl-9"
              value={query} onChange={(e) => setQuery(e.target.value)} />
          </div>
          {/* Nhãn và hộp chọn phòng ban luôn đi cùng một hàng. */}
          <div className="flex min-w-0 flex-1 items-center gap-2 sm:flex-none">
            <label htmlFor="department-filter" className="shrink-0 text-[0.9375rem]">Phòng ban</label>
            <Select value={department} onValueChange={setDepartment}>
              <SelectTrigger id="department-filter" className="min-w-0 flex-1 sm:w-52 sm:flex-none" aria-invalid={!!departments.error}><SelectValue /></SelectTrigger>
              <SelectContent>
                <SelectItem value={ALL}>Tất cả</SelectItem>
                {departments.data?.map((d) => <SelectItem key={d.id} value={String(d.id)}>{d.name}</SelectItem>)}
              </SelectContent>
            </Select>
          </div>
        </div>
        <Button type="button" onClick={() => setDialog({ kind: "add" })}>Thêm nhân viên</Button>
      </div>

      {departments.error && (
        <p role="alert" className="flex flex-wrap items-center gap-2 text-[0.875rem] text-destructive">
          Không tải được danh sách phòng ban: {departments.error.message}
          <Button type="button" size="sm" variant="outline" onClick={() => void departments.refetch()}>Thử lại</Button>
        </p>
      )}
      {employees.isPending && <Skeleton className="h-40 rounded-2xl" aria-busy="true" />}
      {employees.error && <ErrorBox message={employees.error.message} onRetry={() => void employees.refetch()} />}
      {employees.data && rows.length === 0 && (
        <p className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">{filtered ? "Không có nhân viên phù hợp." : "Chưa có nhân viên nào."}</p>
      )}
      {needle && rows.length > 0 && <p className="text-[0.875rem] text-muted-foreground">{rows.length} trên {all.length} nhân viên</p>}

      {rows.length > 0 && (
        <>
          <EmployeeTable rows={rows} onAction={onAction} resendingId={resendingId} />
          <EmployeeCards rows={rows} onAction={onAction} resendingId={resendingId} />
        </>
      )}

      {dialog?.kind === "add" && <EmployeeFormDialog onClose={close} />}
      {dialog?.kind === "edit" && <EmployeeFormDialog employee={dialog.row} onClose={close} />}
      {dialog?.kind === "role" && (
        <ConfirmDialog
          title={dialog.row.role === "EMPLOYEE" ? "Nâng lên Admin" : "Hạ quyền Admin"}
          description={dialog.row.role === "EMPLOYEE" ? `Nâng ${dialog.row.fullName} lên Admin doanh nghiệp?` : `Hạ quyền Admin của ${dialog.row.fullName}?`}
          confirmLabel="Xác nhận"
          onClose={close}
          onConfirm={() => run(async () => {
            await setRole.mutateAsync({ id: dialog.row.id, role: dialog.row.role === "EMPLOYEE" ? "COMPANY_ADMIN" : "EMPLOYEE" });
            toast.success(`Đã cập nhật quyền của ${dialog.row.fullName}.`);
          })}
        />
      )}
      {dialog?.kind === "disable" && (
        <ConfirmDialog
          title="Vô hiệu hóa tài khoản"
          description={`Vô hiệu hóa tài khoản ${dialog.row.fullName} (${dialog.row.employeeCode})? Nhân viên sẽ bị đăng xuất, các lượt đặt chưa chốt bị hủy, lịch sử đặt món được giữ.`}
          confirmLabel="Vô hiệu hóa"
          onClose={close}
          onConfirm={() => run(async () => { await disable.mutateAsync(dialog.row.id); toast.success(`Đã vô hiệu hóa tài khoản ${dialog.row.fullName}.`); })}
        />
      )}
      {dialog?.kind === "enable" && (
        <ConfirmDialog
          title="Kích hoạt lại tài khoản"
          description={`Kích hoạt lại tài khoản ${dialog.row.fullName} (${dialog.row.employeeCode})? Nhân viên sẽ nhận email đặt mật khẩu mới.`}
          confirmLabel="Kích hoạt lại"
          onClose={close}
          onConfirm={() => run(async () => { const r = await enable.mutateAsync(dialog.row.id); toast.success(r.message); })}
        />
      )}
    </div>
  );
}
