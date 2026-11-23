import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import type { Req } from "@/lib/api/required";

type S = components["schemas"];
export type EmployeeRow = Req<S["EmployeeRow"]>;
export type EmployeeRequest = S["EmployeeRequest"];
export type EmployeeUpdateRequest = S["EmployeeUpdateRequest"];
export type EmployeeRole = EmployeeRow["role"];
// TODO gen:api: pendingPriceLists, pendingContracts do đợt 5 (design/ui/dot-5-bang-gia-hop-dong.md mục 9.8) chưa có trong schema.d.ts.
export type CompanyDashboard = Req<S["CompanyDashboard"]> & { pendingPriceLists?: number; pendingContracts?: number };

const EMPLOYEES = ["employees"];
const DEPARTMENTS = ["departments"];

/** UC-04 bước 1: departmentId undefined là mọi phòng ban. */
export function useEmployees(departmentId?: number) {
  return useQuery({
    queryKey: [...EMPLOYEES, departmentId],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/company/employees", { params: { query: { departmentId } } });
      if (error) throw toError(error);
      return data as EmployeeRow[];
    },
  });
}

export function useDepartments() {
  return useQuery({
    queryKey: DEPARTMENTS,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/company/departments");
      if (error) throw toError(error);
      return data as Req<S["DepartmentResponse"]>[];
    },
  });
}

/** Mọi thao tác ghi làm mới danh sách nhân viên, phòng ban (tên mới được tạo) và ô nhắc trên trang tổng quan. */
function useWrite<V, R>(fn: (v: V) => Promise<{ data?: unknown; error?: unknown }>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (v: V) => {
      const { data, error } = await fn(v);
      if (error) throw toError(error);
      return data as R;
    },
    onSuccess: () => Promise.all([EMPLOYEES, DEPARTMENTS, ["company-dashboard"]].map((queryKey) => queryClient.invalidateQueries({ queryKey }))),
  });
}

type Result = Req<S["EmployeeResult"]>;
const path = (id: number) => ({ params: { path: { id } } });

export const useAddEmployee = () =>
  useWrite<EmployeeRequest, Result>((body) => api.POST("/api/company/employees", { body }));
export const useUpdateEmployee = () =>
  useWrite<{ id: number; body: EmployeeUpdateRequest }, EmployeeRow>((v) => api.PUT("/api/company/employees/{id}", { ...path(v.id), body: v.body }));
export const useSetRole = () =>
  useWrite<{ id: number; role: EmployeeRole }, EmployeeRow>((v) => api.POST("/api/company/employees/{id}/role", { ...path(v.id), body: { role: v.role } }));
export const useDisableEmployee = () =>
  useWrite<number, EmployeeRow>((id) => api.POST("/api/company/employees/{id}/disable", path(id)));
export const useEnableEmployee = () =>
  useWrite<number, Result>((id) => api.POST("/api/company/employees/{id}/enable", path(id)));
export const useResendSetup = () =>
  useWrite<number, undefined>((id) => api.POST("/api/company/employees/{id}/resend-setup", path(id)));

/** UC-04 bước 5: đặt mật khẩu bằng link trong email (công khai). */
export function useSetPassword() {
  return useMutation({
    mutationFn: async (v: { token: string; password: string }) => {
      const { data, error } = await api.POST("/api/public/password/set", { body: v });
      if (error) throw toError(error);
      return data as Req<S["MessageResponse"]>;
    },
  });
}

/** Trang tổng quan Admin doanh nghiệp (design mục 5.4). */
export function useCompanyDashboard() {
  return useQuery({
    queryKey: ["company-dashboard"],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/company/dashboard");
      if (error) throw toError(error);
      return data as CompanyDashboard;
    },
  });
}
