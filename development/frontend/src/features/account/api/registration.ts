import { useMutation, useQuery } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

export type CompanyRegistration = components["schemas"]["CompanyRegistrationRequest"];

/** Danh mục Tỉnh/Thành phố, Phường/Xã (BR-01.2); ít đổi nên giữ lâu trong cache. */
export function useProvinces() {
  return useQuery({
    queryKey: ["provinces"],
    staleTime: Infinity,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/provinces");
      if (error) throw toError(error);
      return data;
    },
  });
}

export function useWards(province: string | undefined) {
  return useQuery({
    queryKey: ["wards", province],
    enabled: !!province,
    staleTime: Infinity,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/wards", { params: { query: { province: province! } } });
      if (error) throw toError(error);
      return data;
    },
  });
}

/** UC-01 bước 3 đến 5. */
export function useRegisterCompany() {
  return useMutation({
    mutationFn: async (body: CompanyRegistration) => {
      const { data, error } = await api.POST("/api/public/registrations/company", { body });
      if (error) throw toError(error);
      return data;
    },
  });
}

/** UC-01 bước 6, 7. */
export function useActivate() {
  return useMutation({
    mutationFn: async (token: string) => {
      const { data, error } = await api.POST("/api/public/registrations/activate", { body: { token } });
      if (error) throw toError(error);
      return data;
    },
  });
}

/** Luồng 6a: gửi lại link tới email đã khai. */
export function useResendActivation() {
  return useMutation({
    mutationFn: async (registrationId: number) => {
      const { error } = await api.POST("/api/public/registrations/{id}/resend", { params: { path: { id: registrationId } } });
      if (error) throw toError(error);
    },
  });
}
