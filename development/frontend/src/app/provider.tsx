import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from "@/components/ui/sonner";

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } },
});

// Điện thoại: thông báo hiện phía trên, ngay dưới thanh đầu trang cao 56px, để không đè thanh tab dưới cùng
// và nút vừa bấm trong danh sách (he-thong-giao-dien.md mục 9); máy tính giữ góc dưới bên phải.
const isPhone = typeof window !== "undefined" && window.matchMedia?.("(max-width: 767px)").matches;

export function AppProvider({ children }: { children: React.ReactNode }) {
  return (
    <QueryClientProvider client={queryClient}>
      {children}
      <Toaster richColors position={isPhone ? "top-center" : "bottom-right"} mobileOffset={{ top: 64 }} />
    </QueryClientProvider>
  );
}
