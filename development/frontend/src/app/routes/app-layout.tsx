import { Outlet, useNavigate } from "react-router";
import { Button } from "@/components/ui/button";
import { useSession } from "@/lib/auth/session";

/** Bố cục sau khi đăng nhập: thanh đầu trang có tên, tổ chức và nút Đăng xuất ở mọi trang (BR-03.10). */
export function AppLayout() {
  const { user, logout } = useSession();
  const navigate = useNavigate();
  return (
    <div className="min-h-svh">
      <header className="flex items-center justify-between border-b px-6 py-3">
        <div className="text-sm">
          <span className="font-medium">{user?.fullName}</span>
          <span className="text-muted-foreground"> · {user?.organizationName}</span>
        </div>
        <Button
          variant="outline"
          size="sm"
          onClick={async () => {
            await logout();
            navigate("/login", { replace: true });
          }}
        >
          Đăng xuất
        </Button>
      </header>
      <Outlet />
    </div>
  );
}
