import { defineConfig } from "@playwright/test";

// End-to-End và Responsive (quy tắc phát triển mục 4). Chạy: npm run e2e.
// Playwright tự khởi động backend (profile local, PostgreSQL thật) và Vite; đang chạy sẵn thì dùng lại.
export default defineConfig({
  testDir: "./e2e",
  workers: 1, // cùng một tài khoản quản trị; chạy tuần tự để bộ đếm sai mật khẩu không bị cộng dồn chéo
  reporter: [["list"]],
  use: { baseURL: "http://localhost:5173", trace: "retain-on-failure" },
  projects: [
    { name: "desktop", use: { browserName: "chromium", viewport: { width: 1280, height: 800 } } },
    { name: "mobile", use: { browserName: "chromium", viewport: { width: 375, height: 812 }, isMobile: true, hasTouch: true } },
  ],
  webServer: [
    {
      command: "./mvnw -q spring-boot:run",
      cwd: "../backend",
      url: "http://localhost:8080/actuator/health/liveness",
      reuseExistingServer: true,
      timeout: 180_000, // lần đầu backend còn phải biên dịch
    },
    { command: "npm run dev -- --port 5173 --strictPort", url: "http://localhost:5173", reuseExistingServer: true },
  ],
});
