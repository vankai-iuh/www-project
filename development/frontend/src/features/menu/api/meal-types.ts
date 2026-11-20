import { useMutation, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

export { useMealTypes } from "@/lib/api/meal-types";
export type MealType = components["schemas"]["MealTypeResponse"];
export type MealTypeInput = components["schemas"]["MealTypeRequest"];

export function useCreateMealType() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (body: MealTypeInput) => {
      const { data, error } = await api.POST("/api/admin/meal-types", { body });
      if (error) throw toError(error);
      return data;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["meal-types"] }),
  });
}
