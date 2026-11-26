import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { FieldGroup } from "@/components/ui/field";
import { useSession } from "@/lib/auth/session";
import { useChangePassword, useUpdateProfile } from "../api/profile";
import { changePasswordSchema, profileSchema, type ProfileInput } from "../profile-schema";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const alertBox = "rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive";
const ROLE_LABEL: Record<string, string> = {
  COMPANY_ADMIN: "Admin doanh nghiệp", EMPLOYEE: "Nhân viên", SUPPLIER_ADMIN: "Nhà cung cấp", PLATFORM_ADMIN: "Quản trị nền tảng",
};

/** Trang tài khoản cá nhân (UC-41 bước 1 đến 4, luồng 3a; design/ui/dot-9-tai-khoan-thong-bao.md mục 2). */
export function AccountView() {
  return (
    <div className="space-y-4">
      <ProfileForm />
      <ChangePasswordForm />
    </div>
  );
}

function ProfileForm() {
  const { user, setUser } = useSession();
  const update = useUpdateProfile();
  const [problem, setProblem] = useState<string>();
  const form = useForm<ProfileInput>({
    resolver: zodResolver(profileSchema),
    defaultValues: { fullName: user?.fullName ?? "", phone: user?.phone ?? "" },
  });
  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      const r = await update.mutateAsync(profileSchema.parse(v));
      setUser(r.me);
      toast.success(r.message);
    } catch (e) {
      setProblem((e as Error).message);
    }
  });
  return (
    <section className={`${card} space-y-4`} aria-label="Thông tin cá nhân">
      <h2 className="text-[1.125rem] font-semibold">Thông tin cá nhân</h2>
      <dl className="space-y-1.5 text-[0.9375rem]">
        <div className="grid grid-cols-[7rem_1fr] gap-2"><dt className="text-muted-foreground">Email</dt>
          <dd className="break-all">{user?.email} <span className="text-muted-foreground">(không đổi được)</span></dd></div>
        <div className="grid grid-cols-[7rem_1fr] gap-2"><dt className="text-muted-foreground">Vai trò</dt>
          <dd>{(user?.roles ?? []).map((r) => ROLE_LABEL[r] ?? r).join(", ")}</dd></div>
        <div className="grid grid-cols-[7rem_1fr] gap-2"><dt className="text-muted-foreground">Tổ chức</dt><dd>{user?.organizationName}</dd></div>
      </dl>
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      <form onSubmit={submit} noValidate className="space-y-4">
        <FieldGroup>
          <TextInput control={form.control} name="fullName" label="Họ tên" props={{ autoComplete: "name", maxLength: 255 }} />
          <TextInput control={form.control} name="phone" label="Số điện thoại" props={{ type: "tel", autoComplete: "tel", maxLength: 20 }} />
        </FieldGroup>
        <Button type="submit" disabled={form.formState.isSubmitting}>Lưu</Button>
      </form>
    </section>
  );
}

function ChangePasswordForm() {
  const change = useChangePassword();
  const [problem, setProblem] = useState<string>();
  const form = useForm({
    resolver: zodResolver(changePasswordSchema),
    defaultValues: { currentPassword: "", newPassword: "", confirmPassword: "" },
  });
  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      toast.success((await change.mutateAsync(v)).message);
      form.reset();
    } catch (e) {
      setProblem((e as Error).message);
    }
  });
  const pw = { type: "password", autoComplete: "new-password" };
  return (
    <section className={`${card} space-y-4`} aria-label="Đổi mật khẩu">
      <h2 className="text-[1.125rem] font-semibold">Đổi mật khẩu</h2>
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      <form onSubmit={submit} noValidate className="space-y-4">
        <FieldGroup>
          <TextInput control={form.control} name="currentPassword" label="Mật khẩu hiện tại" props={{ type: "password", autoComplete: "current-password" }} />
          <TextInput control={form.control} name="newPassword" label="Mật khẩu mới" props={pw} />
          <TextInput control={form.control} name="confirmPassword" label="Nhập lại mật khẩu mới" props={pw} />
        </FieldGroup>
        <p className="text-[0.8125rem] text-muted-foreground">Tối thiểu 8 ký tự, gồm cả chữ và số. Các phiên đăng nhập khác sẽ bị đăng xuất.</p>
        <Button type="submit" disabled={form.formState.isSubmitting}>Đổi mật khẩu</Button>
      </form>
    </section>
  );
}
