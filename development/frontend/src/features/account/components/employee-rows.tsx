import { Badge } from "@/components/ui/badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import type { EmployeeRow } from "../api/employees";
import { ROLE_LABEL, STATUS_LABEL } from "../employee-schema";
import { EmployeeActions, type EmployeeAction } from "./employee-actions";

const STATUS_VARIANT = { PENDING_ACTIVATION: "pending", ACTIVE: "success", DISABLED: "danger" } as const;
const Status = ({ row }: { row: EmployeeRow }) => <Badge variant={STATUS_VARIANT[row.status]}>{STATUS_LABEL[row.status]}</Badge>;

type Props = { rows: EmployeeRow[]; onAction: (a: EmployeeAction, row: EmployeeRow) => void; resendingId?: number };

/** Bảng nhân viên trên máy tính (từ md trở lên). */
export function EmployeeTable({ rows, onAction, resendingId }: Props) {
  return (
    <div className="hidden rounded-2xl bg-card p-2 shadow-card md:block">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>Mã NV</TableHead><TableHead>Họ tên</TableHead><TableHead>Phòng ban</TableHead><TableHead>Email</TableHead>
            <TableHead>Vai trò</TableHead><TableHead>Trạng thái</TableHead><TableHead className="w-12"><span className="sr-only">Thao tác</span></TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {rows.map((r) => (
            <TableRow key={r.id}>
              <TableCell>{r.employeeCode}</TableCell>
              <TableCell className="font-semibold">{r.fullName}</TableCell>
              <TableCell>{r.departmentName}</TableCell>
              <TableCell>{r.email}</TableCell>
              <TableCell>{ROLE_LABEL[r.role]}</TableCell>
              <TableCell><Status row={r} /></TableCell>
              <TableCell><EmployeeActions row={r} onAction={onAction} resending={resendingId === r.id} /></TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
}

/** Thẻ nhân viên trên điện thoại (dưới md). */
export function EmployeeCards({ rows, onAction, resendingId }: Props) {
  return (
    <ul className="space-y-3 md:hidden">
      {rows.map((r) => (
        <li key={r.id} className="flex items-start gap-2 rounded-2xl bg-card p-4 shadow-card">
          <div className="min-w-0 flex-1 space-y-1">
            <p className="font-semibold">{r.fullName} <span className="font-normal text-muted-foreground">({r.employeeCode})</span></p>
            <p className="text-[0.9375rem]">{r.departmentName}</p>
            <p className="text-[0.9375rem] break-all">{r.email}</p>
            <div className="flex flex-wrap items-center gap-2 pt-1">
              <span className="text-[0.8125rem] text-muted-foreground">{ROLE_LABEL[r.role]}</span>
              <Status row={r} />
            </div>
          </div>
          <EmployeeActions row={r} onAction={onAction} resending={resendingId === r.id} />
        </li>
      ))}
    </ul>
  );
}
