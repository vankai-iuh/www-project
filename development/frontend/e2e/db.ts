import { execFileSync } from "node:child_process";

// Đọc cơ sở dữ liệu mà backend đang dùng (profile local) để lấy link kích hoạt trong hàng đợi email
// (design/ui/UC-01-dang-ky-doanh-nghiep.md mục 7: không cần Mailpit). Máy khác cổng thì đặt E2E_DATABASE_URL.
const url = process.env.E2E_DATABASE_URL ?? "postgresql://localhost:5432/mealplatform";

function query(sql: string) {
  return execFileSync("psql", [url, "-tAq", "-v", "ON_ERROR_STOP=1", "-c", sql], { encoding: "utf8" }).trim();
}

/** Token trong email kích hoạt mới nhất gửi tới địa chỉ này. */
export function latestActivationToken(email: string) {
  // Email do chính test sinh ra; vẫn nhân đôi dấu nháy để câu SQL luôn hợp lệ.
  const safe = email.replace(/'/g, "''");
  const token = query(
    `select substring(body from 'token=([A-Za-z0-9_-]+)') from notification_outbox where recipient_email = '${safe}' order by id desc limit 1`,
  );
  if (!token) throw new Error(`Không thấy email kích hoạt cho ${email}`);
  return token;
}

/** Email đặt mật khẩu (UC-04) dùng cùng khuôn link `token=` nên đọc bằng cùng hàm. */
export const latestSetPasswordToken = latestActivationToken;
