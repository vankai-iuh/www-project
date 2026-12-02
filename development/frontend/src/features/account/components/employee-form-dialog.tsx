import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { FieldGroup } from "@/components/ui/field";
import { ApiError } from "@/lib/api/client";
import { useAddEmployee, useDepartments, useUpdateEmployee, type EmployeeRow } from "../api/employees";
import { addEmployeeSchema, editEmployeeSchema, type EmployeeInput } from "../employee-schema";

/** Hộp thoại thêm hoặc sửa nhân viên (UC-04 bước 2, luồng 3a; design/ui/dot-4-hop-tac-nhan-vien.md mục 5). Gắn khi mở. */
export function EmployeeFormDialog({ employee, onClose }: { employee?: EmployeeRow; onClose: () => void }) {
  const add = useAddEmployee();
  const update = useUpdateEmployee();
  const departments = useDepartments();
  const [problem, setProblem] = useState<string>();
  const form = useForm<EmployeeInput>({
    resolver: zodResolver(employee ? editEmployeeSchema : addEmployeeSchema),
    defaultValues: {
      employeeCode: employee?.employeeCode ?? "", fullName: employee?.fullName ?? "", departmentName: employee?.departmentName ?? "",
      email: employee?.email ?? "", phone: employee?.phone ?? "",
    },
  });

  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      if (employee) {
        await update.mutateAsync({ id: employee.id, body: { employeeCode: v.employeeCode, fullName: v.fullName, departmentName: v.departmentName, phone: v.phone } });
        toast.success("Đã lưu thông tin nhân viên.");
      } else {
        const res = await add.mutateAsync(v);
        toast.success(res.message);
      }
      onClose();
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      Object.entries(err.errors).forEach(([k, message]) => form.setError(k as keyof EmployeeInput, { message }, { shouldFocus: true }));
      if (Object.keys(err.errors).length === 0) setProblem(err.message); // 409 câu 4.1: giữ dữ liệu đã nhập
    }
  });

  // Đang lưu thì không đóng được (Esc, bấm ra ngoài, nút Hủy) để không mất kết quả hay câu lỗi của lần lưu.
  const saving = form.formState.isSubmitting;
  return (
    <Dialog open onOpenChange={(o) => !o && !saving && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-xl">
        <DialogHeader>
          <DialogTitle>{employee ? "Sửa nhân viên" : "Thêm nhân viên"}</DialogTitle>
          <DialogDescription className="sr-only">Nhập thông tin nhân viên của doanh nghiệp.</DialogDescription>
        </DialogHeader>
        {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
        <form onSubmit={submit} noValidate className="space-y-4">
          <FieldGroup className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <TextInput control={form.control} name="employeeCode" label="Mã NV" props={{ maxLength: 30 }} />
            <TextInput control={form.control} name="fullName" label="Họ tên" props={{ autoComplete: "off" }} />
            <TextInput control={form.control} name="departmentName" label="Phòng ban" props={{ list: "department-options", maxLength: 100, autoComplete: "off" }} />
            <TextInput control={form.control} name="email" label="Email" props={{ type: "email", readOnly: !!employee, autoComplete: "off", disabled: !!employee }} />
            <TextInput control={form.control} name="phone" label="Số điện thoại" props={{ type: "tel", inputMode: "tel", autoComplete: "off" }} />
          </FieldGroup>
          <datalist id="department-options">{departments.data?.map((d) => <option key={d.id} value={d.name} />)}</datalist>
          <DialogFooter>
            <Button type="button" variant="outline" disabled={saving} onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={saving}>{saving ? "Đang lưu…" : "Lưu"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
