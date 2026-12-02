import { writeFileSync } from "node:fs";
import { expect, test } from "@playwright/test";
import { closeShiftNow, completeOrderOn, latestSetPasswordToken, openShiftsFrom } from "./db.ts";
import { bearer, confirmedContract, publishedWeek } from "./menu-helpers.ts";
import { PASSWORD, unique } from "./partner-helpers.ts";

// Kiểm thử theo kịch bản (docs/development-plan.md mục 11 bước 1): chạy nối các giai đoạn của analysis/scenario.md, từ
// đăng ký tới thanh toán, bằng dữ liệu mẫu (An Phát, Phúc Lộc, anh Minh, chị Hoa). Mỗi bước giao diện đã có spec riêng;
// ở đây chỉ kiểm dữ liệu đi qua được trọn vòng đời.
//
// Dựng dữ liệu demo (bước 2): chạy trên cơ sở dữ liệu mới với DEMO=1, chỉ một cỡ màn hình, ví dụ cơ sở dữ liệu
// mealplatform_demo: chạy backend với SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5678/mealplatform_demo rồi
//   DEMO=1 E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform_demo npx playwright test scenario --project=desktop
// Kết quả dừng ở giữa vòng đời: hợp đồng hiệu lực, thực đơn tuần đã công bố, các ca còn lại đang mở đặt món, một đơn đã
// hoàn thành ở tháng trước, bảng kê đã gửi chờ thanh toán. Tài khoản: supplier01@gmail.com (nhà cung cấp), admin01@gmail.com
// (Admin doanh nghiệp), employee01@gmail.com, employee02@gmail.com (nhân viên), ghi cả ở test-results/demo-accounts.txt.
// Email là duy nhất trên toàn nền tảng nên chạy lại DEMO=1 trên cùng cơ sở dữ liệu sẽ báo trùng email.

const DEMO = process.env.DEMO === "1";
const ZONE = "Asia/Ho_Chi_Minh";
const plus = (day: string, n: number) => { const d = new Date(`${day}T00:00:00Z`); d.setUTCDate(d.getUTCDate() + n); return d.toISOString().slice(0, 10); };

test("kịch bản GĐ1 đến GĐ12: đăng ký, hợp tác, bảng giá, hợp đồng, nhân viên, thực đơn, đặt món, chốt đơn, giao nhận, thanh toán", async ({ page, request }, info) => {
  test.skip(DEMO && info.project.name !== "desktop", "dữ liệu demo chỉ dựng một lần");
  test.setTimeout(400_000);
  const ok = async (res: Promise<{ ok(): boolean; text(): Promise<string>; json(): Promise<unknown> }>) => {
    const r = await res;
    expect(r.ok(), await r.text()).toBeTruthy();
    return r.json() as Promise<any>; // eslint-disable-line @typescript-eslint/no-explicit-any
  };
  const today = new Date().toLocaleDateString("sv-SE", { timeZone: ZONE });
  const tomorrow = plus(today, 1);
  const lastMonth = `${plus(`${today.slice(0, 7)}-01`, -1).slice(0, 7)}-05`;

  // GĐ1 đến GĐ5: hai bên đăng ký, quản trị xác minh nhà cung cấp, mời và nhận hợp tác, ngân hàng món, gói suất,
  // bảng giá đã xác nhận, hợp đồng doanh nghiệp đã xác nhận (bắt đầu hôm nay nên có hiệu lực ngay).
  const { supplierEmail, companyEmail, contractId, sup, displayName } = await confirmedContract(page, request, "Suất ăn Phúc Lộc", {
    effectiveDate: today, startDate: today, endDate: plus(today, 90), weekdays: ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
  }, DEMO ? { companyName: "Công ty TNHH Công nghệ An Phát", supplierEmail: "supplier01@gmail.com", companyEmail: "admin01@gmail.com" }
    : { companyName: `Công ty An Phát ${unique()}` });
  const com = await bearer(request, companyEmail);
  expect((await ok(request.get(`/api/company/contracts/${contractId}`, { headers: com }))).status).toBe("ACTIVE");

  // GĐ6: Admin doanh nghiệp tạo từng nhân viên, nhân viên tự đặt mật khẩu qua link trong email.
  const staff = [
    { employeeCode: "AP0123", fullName: "Trần Văn Minh", departmentName: "Phát triển phần mềm", phone: "0901234567" },
    { employeeCode: "AP0456", fullName: "Nguyễn Thị Hoa", departmentName: "Kiểm thử", phone: "0907654321" },
  ].map((s, i) => ({ ...s, email: DEMO ? `employee${String(i + 1).padStart(2, "0")}@gmail.com` : `e2e+${s.employeeCode.toLowerCase()}${unique()}@example.test` }));
  for (const s of staff) {
    await ok(request.post("/api/company/employees", { headers: com, data: s }));
    await ok(request.post("/api/public/password/set", { data: { token: latestSetPasswordToken(s.email), password: PASSWORD } }));
  }

  // GĐ7, GĐ8: ca ăn, thực đơn phục vụ, thực đơn tuần chứa ngày mai đã công bố.
  await publishedWeek(request, sup, contractId, tomorrow);

  // GĐ9: hai nhân viên tự đặt suất cho ngày mai.
  let shiftDayId = 0;
  for (const s of staff) {
    const emp = await bearer(request, s.email);
    const shift = (await ok(request.get(`/api/employee/menu?from=${tomorrow}`, { headers: emp }))).days.find((d: { date: string }) => d.date === tomorrow).shifts[0];
    shiftDayId = shift.shiftDayId;
    await ok(request.post("/api/employee/bookings", { headers: emp,
      data: { shiftDayId, servingMenuId: shift.menus[0].servingMenuId, portionName: "Phần mặn", dishIds: [] } }));
  }

  // GĐ10: tới giờ đóng, tác vụ chốt đơn (quét mỗi phút) gộp hai lượt thành một đơn 2 suất.
  closeShiftNow(shiftDayId);
  let orderId = 0;
  await expect.poll(async () => {
    orderId = (await ok(request.get(`/api/supplier/orders?date=${tomorrow}`, { headers: sup }))).orders[0]?.id ?? 0;
    return orderId;
  }, { timeout: 150_000, intervals: [5_000] }).toBeGreaterThan(0);
  const order = await ok(request.get(`/api/supplier/orders/${orderId}`, { headers: sup }));
  expect(order.totalPortions).toBe(2);

  // GĐ11: nhà cung cấp xuất giao, ghi đã giao; doanh nghiệp xác nhận nhận đủ.
  await ok(request.post(`/api/supplier/orders/${orderId}/dispatch`, { headers: sup }));
  const lines = order.portions as { lineId: number; orderedQty: number }[];
  await ok(request.post(`/api/supplier/orders/${orderId}/deliver`, { headers: sup,
    data: { lines: lines.map((l) => ({ lineId: l.lineId, deliveredQty: l.orderedQty })), note: "" } }));
  const received = await ok(request.post(`/api/company/orders/${orderId}/receive`, { headers: com,
    data: { lines: lines.map((l) => ({ lineId: l.lineId, acceptedQty: l.orderedQty })), note: "" } }));
  expect(received.order.status).toBe("COMPLETED");

  // GĐ12: đưa đơn về tháng trước để có kỳ đã kết thúc (chu kỳ Tháng); nhà cung cấp khai tài khoản, lập và gửi bảng kê.
  completeOrderOn(orderId, lastMonth, `${lastMonth.slice(0, 7)}-01`);
  const vcb = ((await ok(request.get("/api/supplier/banks", { headers: sup }))) as { id: number; shortName: string }[])
    .find((b) => b.shortName === "Vietcombank")!;
  const { method } = await ok(request.post("/api/supplier/payment-methods", { headers: sup,
    data: { type: "BANK_TRANSFER", bankId: vcb.id, accountNo: "0071001234567", accountHolder: "Cong ty Suat an Phuc Loc" } }));
  const [period] = await ok(request.get(`/api/supplier/contracts/${contractId}/billable-periods`, { headers: sup }));
  expect(period.orderCount).toBe(1);
  const draft = (await ok(request.post(`/api/supplier/contracts/${contractId}/statements`, { headers: sup,
    data: { periodStart: period.periodStart } }))).statement;
  const sent = (await ok(request.post(`/api/supplier/statements/${draft.summary.id}/send`, { headers: sup,
    data: { dueDate: draft.dueDateMax } }))).statement;
  expect(sent.summary.status).toBe("UNPAID");
  expect(Number(sent.summary.totalAmount)).toBe(70000);

  if (DEMO) {
    // Các ngày còn lại của tuần mở đặt món ngay để trình bày GĐ9 trực tiếp.
    openShiftsFrom(contractId, plus(tomorrow, 1));
    const accounts = [
      `Nhà cung cấp ${displayName}: ${supplierEmail}`,
      `Admin doanh nghiệp: ${companyEmail}`,
      ...staff.map((s) => `Nhân viên ${s.fullName} (${s.employeeCode}): ${s.email}`),
      `Mật khẩu chung: ${PASSWORD}`,
    ];
    writeFileSync("test-results/demo-accounts.txt", accounts.join("\n") + "\n");
    return;
  }

  // Doanh nghiệp tạo phiếu chuyển khoản theo mã VietQR rồi thanh toán mô phỏng (Q-93): bảng kê đã thanh toán đủ.
  const { payment } = await ok(request.post(`/api/company/statements/${sent.summary.id}/payments`, { headers: com,
    data: { methodId: method.id } }));
  const paid = (await ok(request.post(`/api/company/payments/${payment.paymentId}/simulate`, { headers: com }))).statement;
  expect(paid.summary.status).toBe("PAID");
  expect(Number(paid.summary.remainingAmount)).toBe(0);
});
