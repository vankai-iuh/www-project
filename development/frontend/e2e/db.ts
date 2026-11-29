import { execFileSync } from "node:child_process";

// Đọc cơ sở dữ liệu mà backend đang dùng (profile local) để lấy link kích hoạt trong hàng đợi email
// (design/ui/UC-01-dang-ky-doanh-nghiep.md mục 7: không cần Mailpit). Máy khác cổng thì đặt E2E_DATABASE_URL.
const url = process.env.E2E_DATABASE_URL ?? "postgresql://localhost:5432/mealplatform";

// Câu SQL gửi qua stdin, không qua tham số -c: trên Windows tham số dòng lệnh bị đổi sang bảng mã hệ thống
// nên chữ tiếng Việt hỏng; PGCLIENTENCODING=UTF8 để psql đọc đúng byte UTF-8.
function query(sql: string) {
  return execFileSync("psql", [url, "-tAq", "-v", "ON_ERROR_STOP=1"], {
    input: sql, encoding: "utf8", env: { ...process.env, PGCLIENTENCODING: "UTF8" },
  }).trim();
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

/** Lùi các link kích hoạt của email này 1 phút để qua thời gian chờ gửi lại (60 giây) mà không phải đợi thật. */
export function ageActivationLinks(email: string) {
  const safe = email.replace(/'/g, "''");
  query(`update account_token set expires_at = expires_at - interval '1 minute' where purpose = 'ACTIVATION' and user_account_id = (select id from user_account where email = '${safe}')`);
}

/** Tên file đính kèm của email mới nhất có đính kèm gửi tới địa chỉ này (UC-18: PDF hợp đồng); rỗng khi chưa có. */
export function latestAttachmentName(email: string) {
  const safe = email.replace(/'/g, "''");
  return query(`select attachment_name from notification_outbox where recipient_email = '${safe}' and attachment_file_key is not null order by id desc limit 1`);
}

/** Đợt 7 lượt 7c: đưa giờ đóng của ngày của ca về quá khứ để tác vụ chốt đơn (quét mỗi phút) tạo đơn ngay. */
export function closeShiftNow(shiftDayId: number) {
  query(`update shift_day set close_at = now() - interval '1 minute' where id = ${Number(shiftDayId)}`);
}

/** Chu kỳ thanh toán của hợp đồng (BR-37.7: chu kỳ Ngày thì chờ thanh toán). */
export function setBillingCycle(contractId: number, cycle: "DAY" | "WEEK" | "MONTH" | "QUARTER") {
  query(`update contract set billing_cycle = '${cycle}' where id = ${Number(contractId)}`);
}

const isoDate = (d: string) => { if (!/^\d{4}-\d{2}-\d{2}$/.test(d)) throw new Error(`Ngày không hợp lệ: ${d}`); return d; };

/**
 * Đợt 8: đơn đã chốt thành đơn hoàn thành ở ngày phục vụ date (số nhận bằng số suất, giá trị theo đơn giá), hợp đồng bắt
 * đầu từ contractStart, để có kỳ thanh toán đã kết thúc mà không phải chờ giao nhận.
 */
export function completeOrderOn(orderId: number, date: string, contractStart: string) {
  const id = Number(orderId);
  query(`update order_line set delivered_qty = ordered_qty, accepted_qty = ordered_qty where meal_order_id = ${id} and line_type = 'PORTION'`);
  query(`update meal_order set status = 'COMPLETED', completed_at = now(), service_date = '${isoDate(date)}', total_amount = `
    + `(select coalesce(sum(unit_price * accepted_qty), 0) from order_line where meal_order_id = ${id} and line_type = 'PORTION') where id = ${id}`);
  query(`update contract set start_date = '${isoDate(contractStart)}' where id = (select contract_id from meal_order where id = ${id})`);
}

/** Kịch bản demo: mở đặt món ngay cho các ngày phục vụ từ ngày fromDate của hợp đồng (tác vụ mở ca quét mỗi phút). */
export function openShiftsFrom(contractId: number, fromDate: string) {
  query(`update shift_day set open_at = now() - interval '1 minute' where opened = false and service_date >= '${isoDate(fromDate)}' `
    + `and meal_shift_id in (select id from meal_shift where contract_id = ${Number(contractId)})`);
}

/** Đợt 9 UC-41: thêm một thông báo trong hệ thống cho tài khoản có email này. */
export function addNotification(email: string, title: string, link: string) {
  const esc = (s: string) => s.replace(/'/g, "''");
  query(`insert into notification_outbox (event_type, recipient_email, subject, body, dedupe_key, attempts, user_account_id, in_app, link_path) `
    + `select 'E2E', email, '${esc(title)}', '', 'E2E:' || gen_random_uuid(), 5, id, true, '${esc(link)}' from user_account where lower(email) = lower('${esc(email)}')`);
}

/** Email đặt mật khẩu (UC-04) dùng cùng khuôn link `token=` nên đọc bằng cùng hàm. */
export const latestSetPasswordToken = latestActivationToken;
