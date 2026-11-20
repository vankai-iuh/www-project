import { useRegisterCompany } from "@/features/account/api/registration";
import { CompanyRegistrationForm } from "@/features/account/components/company-registration-form";
import { RegistrationCard } from "./registration-card";

/** UC-01 Đăng ký tài khoản doanh nghiệp, bước 2 đến 5 và luồng 6a (design/ui/UC-01-dang-ky-doanh-nghiep.md). */
export default function RegisterCompanyPage() {
  const register = useRegisterCompany();
  return (
    <RegistrationCard
      title="Đăng ký tài khoản doanh nghiệp"
      form={({ onDone, renderProblem }) => (
        <CompanyRegistrationForm onSubmit={async (body) => onDone(await register.mutateAsync(body))} renderProblem={renderProblem} />
      )}
    />
  );
}
