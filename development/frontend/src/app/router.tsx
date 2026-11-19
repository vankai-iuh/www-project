import { createBrowserRouter, Navigate } from "react-router";
import MealTypesPage from "./routes/public/meal-types-page";
import MealTypeCreatePage from "./routes/admin/meal-type-create-page";

// Route chia theo vai trò (public, company, employee, supplier, admin); nhóm cần đăng nhập bọc bởi component kiểm vai trò (0.4).
export const router = createBrowserRouter([
  { path: "/", element: <Navigate to="/meal-types" replace /> },
  { path: "/meal-types", element: <MealTypesPage /> },
  { path: "/admin/meal-types/new", element: <MealTypeCreatePage /> },
]);
