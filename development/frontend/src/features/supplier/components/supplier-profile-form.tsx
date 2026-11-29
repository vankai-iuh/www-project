import { zodResolver } from "@hookform/resolvers/zod";
import { TrashIcon } from "@phosphor-icons/react";
import { useState } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { toast } from "sonner";
import { ProvinceWardFields } from "@/components/province-ward-fields";
import { TextInput } from "@/components/text-input";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldGroup, FieldLabel, FieldLegend, FieldSet } from "@/components/ui/field";
import { ApiError } from "@/lib/api/client";
import { useProvinces, useWards } from "@/lib/api/locations";
import { useMealTypes } from "@/lib/api/meal-types";
import { openFile } from "@/lib/open-file";
import { formatDate } from "@/lib/format";
import {
  requestFoodSafetyCert, useAddMenuPhoto, useDeleteMenuPhoto, useUploadAvatar, useUploadFoodSafetyCert,
  type SupplierProfile, type SupplierProfileInput,
} from "../api/profile";
import {
  CAPACITY_ORDER_ERROR, GENERAL_ERROR, REQUIRED_CARD_MESSAGES, profileSchema, REQUIRED_CARD_ERROR, toFormValues, toRequest,
  type ProfileFormInput, type ProfileFormValues,
} from "../profile-schema";
import { AuthImage } from "./auth-image";
import { DeliveryAreaField } from "./delivery-area-field";
import { FoodSafetyDialog } from "./food-safety-dialog";
import { ImageUploadButton } from "@/components/image-upload-button";
import { SupplierProfileView, type SupplierProfileViewModel } from "./supplier-profile-view";

const MAX_PHOTOS = 10;

/** Biểu mẫu hồ sơ công khai (design/ui/UC-11-ho-so-nha-cung-cap.md mục 3, 4). */
export function SupplierProfileForm({ profile, onSave }: {
  profile: SupplierProfile; onSave: (body: SupplierProfileInput) => Promise<unknown>;
}) {
  const [problem, setProblem] = useState<string>();
  const [previewing, setPreviewing] = useState(false);
  const [certOpen, setCertOpen] = useState(false);
  const form = useForm<ProfileFormInput, unknown, ProfileFormValues>({
    resolver: zodResolver(profileSchema), defaultValues: toFormValues(profile),
  });
  const mealTypes = useMealTypes();
  const provinces = useProvinces();
  const avatar = useUploadAvatar();
  const addPhoto = useAddMenuPhoto();
  const deletePhoto = useDeleteMenuPhoto();
  const uploadCert = useUploadFoodSafetyCert();
  const errors = form.formState.errors;

  const save = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      await onSave(toRequest(v));
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      const rename: Record<string, string> = { deliveryWardIds: "deliveryWards" };
      Object.entries(err.errors).forEach(([k, message]) =>
        form.setError((rename[k] ?? k) as keyof ProfileFormInput, { message }, { shouldFocus: true }));
      setProblem(err.message);
    }
  });

  // 6.1 chỉ khi một trong bốn ô bắt buộc để trống; lỗi giá trị khác dùng câu chung như backend; 6.2 chỉ hiện dưới ô.
  const messages = Object.values(errors).map((e) => e?.message);
  const cardEmpty = [errors.displayName, errors.deliveryWards, errors.minCapacity, errors.maxCapacity, errors.mealTypeIds]
    .some((e) => REQUIRED_CARD_MESSAGES.includes(e?.message ?? ""));
  const onlyOrderError = messages.length > 0 && messages.every((m) => m === CAPACITY_ORDER_ERROR);
  const general = problem ?? (cardEmpty ? REQUIRED_CARD_ERROR : messages.length > 0 && !onlyOrderError ? GENERAL_ERROR : undefined);
  const kitchenProvince = useWatch({ control: form.control, name: "kitchen.province" });
  const kitchenWards = useWards(kitchenProvince ? Number(kitchenProvince) : undefined);

  const previewModel = (): SupplierProfileViewModel => {
    const v = form.getValues();
    const cert = profile.foodSafetyCert;
    const wardName = kitchenWards.data?.find((w) => String(w.id) === v.kitchen.wardId)?.name
      ?? (String(profile.kitchen?.wardId ?? "") === v.kitchen.wardId ? profile.kitchen?.wardName : undefined);
    return {
      displayName: v.displayName,
      legalName: profile.legalName,
      taxCode: profile.taxCode,
      verifiedAt: profile.verifiedAt,
      verified: profile.status === "VERIFIED",
      hasValidCert: !!cert?.valid,
      certIssuedOn: cert?.issuedOn,
      certExpiresOn: cert?.expiresOn,
      deliveryWards: v.deliveryWards,
      minCapacity: Number(v.minCapacity) || undefined,
      maxCapacity: Number(v.maxCapacity) || undefined,
      servesSavory: v.servesSavory,
      servesVegetarian: v.servesVegetarian,
      mealTypeNames: (mealTypes.data ?? []).filter((m) => v.mealTypeIds.includes(m.id!)).map((m) => m.name ?? ""),
      businessContact: v.businessContact,
      dailyOutput: Number(v.dailyOutput) || undefined,
      preparationLeadTimeHours: Number(v.preparationLeadTimeHours) || undefined,
      kitchen: {
        code: profile.kitchen?.code, name: v.kitchen.name, address: v.kitchen.address,
        wardName, provinceName: provinces.data?.find((p) => String(p.id) === v.kitchen.province)?.name ?? profile.kitchen?.provinceName,
      },
      avatar: <AuthImage source={profile.avatarFileName ? "avatar" : null} version={profile.avatarFileName} alt="Ảnh đại diện" fallback={v.displayName} className="size-16 shrink-0" />,
      photos: profile.menuPhotos?.length ? (
        <div className="grid grid-cols-3 gap-2 md:grid-cols-5">
          {profile.menuPhotos.map((p) => <AuthImage key={p.id} source={`menu-photos/${p.id!}`} alt="Ảnh thực đơn mẫu" className="aspect-square w-full" />)}
        </div>
      ) : undefined,
    };
  };

  const photos = profile.menuPhotos ?? [];
  const cert = profile.foodSafetyCert;
  const submitting = form.formState.isSubmitting;

  // Hai bộ nút (đầu trang từ cỡ md, cuối trang ở điện thoại); bộ ẩn bằng CSS không có trong cây truy cập.
  const actions = (
    <>
      <Button type="button" variant="outline" className="order-2 md:order-1" onClick={() => setPreviewing(true)}>Xem trước</Button>
      <Button type="submit" disabled={submitting} className="order-1 md:order-2">{submitting ? "Đang lưu…" : "Lưu"}</Button>
    </>
  );

  return (
    <form onSubmit={save} noValidate className="space-y-6">
      <div className="hidden justify-end gap-3 md:flex">{actions}</div>
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
        <div className="space-y-6">
          <div className="rounded-2xl bg-card p-4 shadow-card"><FieldSet className="space-y-4">
            <FieldLegend>Thẻ kết quả</FieldLegend>
            <div className="flex items-end gap-4">
              <AuthImage
                source={profile.avatarFileName ? "avatar" : null} version={profile.avatarFileName}
                alt="Ảnh đại diện" fallback={profile.displayName || profile.legalName} className="size-24 shrink-0 text-3xl"
              />
              <ImageUploadButton
                label="Đổi ảnh" pending={avatar.isPending}
                onFile={(f) => avatar.mutateAsync(f).then(() => toast.success("Đã cập nhật ảnh đại diện."))}
              />
            </div>
            <FieldGroup>
              <TextInput control={form.control} name="displayName" label="Tên hiển thị" props={{ maxLength: 255 }} />
              <Controller
                name="deliveryWards" control={form.control}
                render={({ field, fieldState }) => <DeliveryAreaField value={field.value} onChange={field.onChange} error={fieldState.error} />}
              />
              <div className="grid grid-cols-2 gap-4">
                <TextInput control={form.control} name="minCapacity" label="Năng lực tối thiểu (suất/ngày)" props={{ inputMode: "numeric" }} />
                <TextInput control={form.control} name="maxCapacity" label="Năng lực tối đa (suất/ngày)" props={{ inputMode: "numeric" }} />
              </div>
              <Field>
                <FieldLabel>Loại hình</FieldLabel>
                <div className="flex flex-wrap gap-4">
                  {([["servesSavory", "Có mặn"], ["servesVegetarian", "Có chay"]] as const).map(([name, label]) => (
                    <Controller
                      key={name} name={name} control={form.control}
                      render={({ field }) => (
                        <label className="flex items-center gap-2 text-[0.9375rem]">
                          <Checkbox checked={field.value} onCheckedChange={(c) => field.onChange(c === true)} />
                          {label}
                        </label>
                      )}
                    />
                  ))}
                </div>
              </Field>
              <Controller
                name="mealTypeIds" control={form.control}
                render={({ field, fieldState }) => (
                  <Field data-invalid={fieldState.invalid}>
                    <FieldLabel>Ca phục vụ</FieldLabel>
                    {mealTypes.isPending && <p className="text-[0.9375rem]">Đang tải…</p>}
                    {mealTypes.isError && <p role="alert" className="text-[0.9375rem] text-destructive">{mealTypes.error.message}</p>}
                    <div className="flex flex-wrap gap-2">
                      {mealTypes.data?.map((m) => {
                        const on = field.value.includes(m.id!);
                        return (
                          <Button
                            key={m.id} type="button" size="sm" variant={on ? "default" : "outline"} aria-pressed={on}
                            onClick={() => field.onChange(on ? field.value.filter((x) => x !== m.id) : [...field.value, m.id!])}
                          >
                            {m.name}
                          </Button>
                        );
                      })}
                    </div>
                    {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                  </Field>
                )}
              />
              <Field>
                <FieldLabel>Khoảng giá tham khảo</FieldLabel>
                <p className="text-[0.9375rem] text-muted-foreground">Chưa có giá tham khảo</p>
                <p className="text-[0.8125rem] text-muted-foreground">Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận.</p>
              </Field>
            </FieldGroup>
          </FieldSet></div>
        </div>

        <div className="space-y-6">
          <div className="rounded-2xl bg-card p-4 shadow-card"><FieldSet className="space-y-4">
            <FieldLegend>Hồ sơ chi tiết</FieldLegend>
            <FieldGroup>
              <TextInput control={form.control} name="businessContact" label="Liên hệ công việc" props={{ maxLength: 255 }} />
              <div className="grid grid-cols-2 gap-4">
                <TextInput control={form.control} name="dailyOutput" label="Sản lượng (suất/ngày)" props={{ inputMode: "numeric" }} />
                <TextInput control={form.control} name="preparationLeadTimeHours" label="Thời gian chuẩn bị đơn (giờ)" props={{ inputMode: "numeric" }} />
              </div>
              <Field>
                <FieldLabel>Ảnh thực đơn mẫu</FieldLabel>
                <div className="grid grid-cols-3 gap-2 md:grid-cols-4">
                  {photos.map((p) => (
                    <div key={p.id} className="relative">
                      <AuthImage source={`menu-photos/${p.id!}`} alt={p.fileName ?? "Ảnh thực đơn mẫu"} className="aspect-square w-full" />
                      <Button
                        type="button" size="icon-sm" variant="outline" className="absolute top-1 right-1 bg-card"
                        aria-label={`Xóa ảnh ${p.fileName}`} disabled={deletePhoto.isPending}
                        onClick={() => deletePhoto.mutate(p.id!, { onError: (e) => toast.error(e.message) })}
                      >
                        <TrashIcon aria-hidden="true" />
                      </Button>
                    </div>
                  ))}
                </div>
                {photos.length < MAX_PHOTOS ? (
                  <ImageUploadButton label="Thêm ảnh" pending={addPhoto.isPending} onFile={(f) => addPhoto.mutateAsync(f)} />
                ) : (
                  <p className="text-[0.8125rem] text-muted-foreground">Tối đa 10 ảnh thực đơn mẫu.</p>
                )}
              </Field>
            </FieldGroup>
          </FieldSet></div>

          <div className="rounded-2xl bg-card p-4 shadow-card"><FieldSet className="space-y-4">
            <FieldLegend>Bếp {profile.kitchen?.code ?? ""}</FieldLegend>
            <FieldGroup>
              <TextInput control={form.control} name="kitchen.name" label="Tên bếp" props={{ maxLength: 255 }} />
              <TextInput control={form.control} name="kitchen.address" label="Số nhà và đường" props={{ autoComplete: "street-address" }} />
              <ProvinceWardFields form={form} provinceName="kitchen.province" wardName="kitchen.wardId" />
            </FieldGroup>
          </FieldSet></div>

          <div className="rounded-2xl bg-card p-4 shadow-card"><FieldSet className="space-y-3">
            <FieldLegend>Chất lượng</FieldLegend>
            <div className="flex flex-wrap items-center gap-2">
              {cert?.valid ? <Badge variant="success">Có chứng nhận ATTP</Badge> : <span className="text-[0.9375rem] text-muted-foreground">Chưa có chứng nhận còn hiệu lực</span>}
            </div>
            {cert && (
              <p className="text-[0.9375rem]">
                {cert.fileName} · cấp {cert.issuedOn && formatDate(cert.issuedOn)}, hết hạn {cert.expiresOn && formatDate(cert.expiresOn)}
              </p>
            )}
            <div className="flex flex-wrap gap-2">
              <Button type="button" variant="outline" onClick={() => setCertOpen(true)}>Tải giấy chứng nhận</Button>
              {cert && (
                <Button
                  type="button" variant="ghost"
                  onClick={() => openFile(requestFoodSafetyCert, "giay-an-toan-thuc-pham").catch((e: Error) => toast.error(e.message))}
                >
                  Xem giấy chứng nhận
                </Button>
              )}
            </div>
          </FieldSet></div>
        </div>
      </div>

      {general && <p role="alert" className="text-[0.9375rem] text-destructive">{general}</p>}
      <div className="flex flex-col gap-3 md:hidden">
        {actions}
      </div>

      <FoodSafetyDialog
        open={certOpen} onOpenChange={setCertOpen}
        onSubmit={(v) => uploadCert.mutateAsync(v).then(() => toast.success("Đã cập nhật giấy chứng nhận an toàn thực phẩm."))}
      />
      <Dialog open={previewing} onOpenChange={setPreviewing}>
        <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-3xl">
          <DialogHeader>
            <DialogTitle>Xem trước hồ sơ</DialogTitle>
          </DialogHeader>
          {previewing && <SupplierProfileView model={previewModel()} />}
        </DialogContent>
      </Dialog>
    </form>
  );
}
