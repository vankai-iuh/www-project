import type { Control, FieldValues, Path } from "react-hook-form";
import { FieldGroup } from "@/components/ui/field";
import { TextInput } from "@/components/text-input";

export { TextInput } from "@/components/text-input";
export { ProvinceWardFields } from "@/components/province-ward-fields";

/** Nhóm "Người liên hệ" giống nhau ở hai biểu mẫu. */
export function ContactFields<T extends FieldValues>({ control }: { control: Control<T> }) {
  const t = (name: string, label: string, props: React.ComponentProps<"input">) => (
    <TextInput control={control} name={name as Path<T>} label={label} props={props} />
  );
  return (
    <FieldGroup className="grid grid-cols-1 gap-4 md:grid-cols-2">
      {t("contactName", "Họ tên", { autoComplete: "name" })}
      {t("email", "Email", { type: "email", autoComplete: "email" })}
      {t("phone", "Số điện thoại", { type: "tel", inputMode: "tel", autoComplete: "tel" })}
      {t("password", "Mật khẩu", { type: "password", autoComplete: "new-password" })}
    </FieldGroup>
  );
}
