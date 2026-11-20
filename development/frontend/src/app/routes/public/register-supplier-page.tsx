import { useRegisterSupplier } from "@/features/account/api/registration";
import { SupplierRegistrationForm } from "@/features/account/components/supplier-registration-form";
import { RegistrationCard } from "./registration-card";

/** UC-02 Đăng ký tài khoản nhà cung cấp, bước 2 đến 5 và luồng 6a (design/ui/UC-02-dang-ky-nha-cung-cap.md). */
export default function RegisterSupplierPage() {
  const register = useRegisterSupplier();
  return (
    <RegistrationCard
      title="Đăng ký tài khoản nhà cung cấp"
      form={({ onDone, renderProblem }) => (
        <SupplierRegistrationForm onSubmit={async (body) => onDone(await register.mutateAsync(body))} renderProblem={renderProblem} />
      )}
    />
  );
}
