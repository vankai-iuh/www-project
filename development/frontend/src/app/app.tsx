import { RouterProvider } from "react-router";
import { AuthProvider } from "@/lib/auth/auth-provider";
import { AppProvider } from "./provider";
import { router } from "./router";

export function App() {
  return (
    <AppProvider>
      <AuthProvider>
        <RouterProvider router={router} />
      </AuthProvider>
    </AppProvider>
  );
}
