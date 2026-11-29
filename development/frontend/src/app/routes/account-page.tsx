import { AccountView } from "@/features/account/components/account-view";
import { UserCircleIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** UC-41: tài khoản cá nhân của mọi vai trò (design/ui/dot-9-tai-khoan-thong-bao.md mục 2). */
export default function AccountPage() {
  return (
    <main className="mx-auto max-w-[720px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={UserCircleIcon} title={"Tài khoản"} description={"Thông tin cá nhân, mật khẩu đăng nhập và thông báo."} />
      <AccountView />
    </main>
  );
}
