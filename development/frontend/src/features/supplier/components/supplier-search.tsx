import { useEffect, useRef, useState } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { ProvinceWardFields } from "@/components/province-ward-fields";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Field, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { useMealTypes } from "@/lib/api/meal-types";
import { useSupplierSearch } from "../api/search";
import { ALL, EMPTY_FILTER, formatInterpretation, type SearchFilter } from "../search-format";
import { SupplierCardItem } from "./supplier-card";

const H1 = "text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]";

/**
 * Tìm nhà cung cấp (UC-12, design/ui/dot-4-hop-tac-nhan-vien.md mục 2). basePath là gốc đường dẫn hồ sơ
 * ("/suppliers" cho khách, "/company/suppliers" cho Admin doanh nghiệp).
 */
export function SupplierSearch({ basePath }: { basePath: string }) {
  // Ô tìm nhanh của trang chủ giới thiệu gửi q, province, wardId trên địa chỉ (design/ui/cong-thong-tin-khach.md mục 3).
  const [params] = useSearchParams();
  const fromUrl = params.has("q") || params.has("wardId");
  const initial: SearchFilter = { ...EMPTY_FILTER, q: params.get("q") ?? "", province: params.get("province") ?? "", wardId: params.get("wardId") ?? "" };
  const form = useForm<SearchFilter>({ defaultValues: initial });
  // Lần tải đầu không gửi wardId để backend áp khu vực mặc định của công ty (BR-12.2); bấm "Tìm" thì gửi đúng giá trị trên ô.
  const [applied, setApplied] = useState<{ filter: SearchFilter; sendWard: boolean }>({ filter: initial, sendWard: fromUrl });
  const [filtersOpen, setFiltersOpen] = useState(false);
  const search = useSupplierSearch(applied.filter, applied.sendWard);
  const mealTypes = useMealTypes();
  const defaultWard = search.data?.pages[0]?.defaultWard;
  const interpreted = search.data?.pages[0]?.interpreted;
  const seeded = useRef(false);

  useEffect(() => {
    if (seeded.current || !defaultWard || fromUrl) return;
    seeded.current = true;
    form.setValue("province", String(defaultWard.provinceId));
    form.setValue("wardId", String(defaultWard.id));
  }, [defaultWard, form, fromUrl]);

  const province = useWatch({ control: form.control, name: "province" });
  const items = search.data?.pages.flatMap((p) => p.items) ?? [];

  return (
    <div className="space-y-6">
      <h1 className={H1}>Tìm nhà cung cấp</h1>
      <div className="md:grid md:grid-cols-[18rem_1fr] md:items-start md:gap-6">
        <div className="mb-4 md:mb-0">
          <Button type="button" variant="outline" className="md:hidden" aria-expanded={filtersOpen} onClick={() => setFiltersOpen((o) => !o)}>
            Bộ lọc
          </Button>
          <form
            aria-label="Bộ lọc"
            noValidate
            onSubmit={form.handleSubmit((v) => { setApplied({ filter: v, sendWard: true }); setFiltersOpen(false); })}
            className={`${filtersOpen ? "block" : "hidden"} mt-3 space-y-4 rounded-2xl bg-card p-4 shadow-card md:mt-0 md:block`}
          >
            <FieldGroup>
              <Field>
                <FieldLabel htmlFor="q">Tên hoặc nhu cầu</FieldLabel>
                <Input id="q" placeholder="vd suất chay cho 300 người ca tối" {...form.register("q")} />
              </Field>
              <ProvinceWardFields form={form} />
              {province && (
                <Button type="button" variant="ghost" size="sm" className="self-start" onClick={() => { form.setValue("province", ""); form.setValue("wardId", ""); }}>
                  Xóa khu vực
                </Button>
              )}
              <Field>
                <FieldLabel htmlFor="minCapacity">Số suất cần</FieldLabel>
                <Input id="minCapacity" inputMode="numeric" {...form.register("minCapacity")} />
              </Field>
              <Controller name="vegetarian" control={form.control} render={({ field }) => (
                <label className="flex items-center gap-2 text-[0.9375rem]">
                  <Checkbox checked={field.value} onCheckedChange={(v) => field.onChange(v === true)} />
                  Có suất chay
                </label>
              )} />
              <Controller name="mealTypeId" control={form.control} render={({ field }) => (
                <Field>
                  <FieldLabel htmlFor="mealTypeId">Ca phục vụ</FieldLabel>
                  <Select value={field.value} onValueChange={field.onChange}>
                    <SelectTrigger id="mealTypeId" className="w-full"><SelectValue /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value={ALL}>Tất cả</SelectItem>
                      {mealTypes.data?.map((m) => <SelectItem key={m.id} value={String(m.id)}>{m.name}</SelectItem>)}
                    </SelectContent>
                  </Select>
                </Field>
              )} />
              <Field>
                <FieldLabel htmlFor="maxPrice">Giá tối đa mỗi suất</FieldLabel>
                <Input id="maxPrice" inputMode="numeric" {...form.register("maxPrice")} />
              </Field>
              <Controller name="sort" control={form.control} render={({ field }) => (
                <Field>
                  <FieldLabel htmlFor="sort">Sắp xếp</FieldLabel>
                  <Select value={field.value} onValueChange={field.onChange}>
                    <SelectTrigger id="sort" className="w-full"><SelectValue /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value="relevance">Phù hợp nhất</SelectItem>
                      <SelectItem value="price_asc">Giá tăng dần</SelectItem>
                      <SelectItem value="price_desc">Giá giảm dần</SelectItem>
                    </SelectContent>
                  </Select>
                </Field>
              )} />
            </FieldGroup>
            <Button type="submit" className="w-full">Tìm</Button>
          </form>
        </div>

        <section aria-label="Kết quả" className="space-y-4">
          {interpreted && (
            <div aria-label="Cách hiểu câu tìm kiếm" className="flex flex-wrap items-center gap-2 rounded-2xl bg-card p-3 text-[0.9375rem] shadow-card">
              <span>Đã hiểu:</span>
              {formatInterpretation(interpreted).map((t) => <Badge key={t} variant="secondary">{t}</Badge>)}
              <Button type="button" variant="ghost" size="sm"
                onClick={() => setApplied((a) => ({ ...a, filter: { ...a.filter, interpret: false } }))}>
                Tìm đúng nguyên văn
              </Button>
            </div>
          )}
          {search.isPending && (
            <div className="grid grid-cols-1 gap-4 lg:grid-cols-2" aria-busy="true">
              {[0, 1, 2].map((i) => <Skeleton key={i} className="h-40 rounded-2xl" />)}
            </div>
          )}
          {search.error && <ErrorBox message={search.error.message} onRetry={() => void search.refetch()} />}
          {search.data && items.length === 0 && (
            <p className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">Không tìm thấy nhà cung cấp phù hợp. Hãy thử nới rộng bộ lọc.</p>
          )}
          {items.length > 0 && (
            <ul className="grid grid-cols-1 gap-4 lg:grid-cols-2">
              {items.map((c) => <li key={c.id}><SupplierCardItem card={c} to={`${basePath}/${c.id}`} /></li>)}
            </ul>
          )}
          {search.hasNextPage && (
            <Button type="button" variant="outline" disabled={search.isFetchingNextPage} onClick={() => void search.fetchNextPage()}>
              {search.isFetchingNextPage ? "Đang tải…" : "Xem thêm"}
            </Button>
          )}
        </section>
      </div>
    </div>
  );
}
