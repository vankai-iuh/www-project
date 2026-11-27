import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { createMemoryRouter, RouterProvider } from "react-router";
import { expect, test, vi } from "vitest";
import { ApiError } from "@/lib/api/client";
import type { PortalTexts } from "../api/portal-content";
import { formPath, fromForm, toForm } from "../portal-content-schema";
import { PortalContentForm } from "./portal-content-form";

const CONTENT = {"home":{"heroTitle":"Kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp","heroLead":"Tìm nhà cung cấp đã được xác minh, thống nhất bảng giá và hợp đồng ngay trên hệ thống, để nhân viên tự đặt suất ăn theo thực đơn tuần.","steps":[{"title":"Tìm và mời hợp tác","text":"Doanh nghiệp lọc nhà cung cấp theo khu vực giao, số suất, ca phục vụ, mức giá rồi gửi lời mời."},{"title":"Thống nhất bảng giá","text":"Nhà cung cấp gửi bảng giá theo gói suất; bảng giá chỉ có hiệu lực khi doanh nghiệp xác nhận."},{"title":"Lập hợp đồng","text":"Nhà cung cấp gửi hợp đồng kèm file PDF; doanh nghiệp xác nhận trên hệ thống."},{"title":"Công bố thực đơn tuần","text":"Nhà cung cấp lập ca ăn và thực đơn tuần cho từng hợp đồng."},{"title":"Nhân viên tự đặt món","text":"Nhân viên đặt suất trong giờ mở ca; tới giờ đóng ca, hệ thống chốt số lượng và lập đơn."},{"title":"Giao nhận và thanh toán","text":"Doanh nghiệp xác nhận số suất nhận được; nhà cung cấp lập bảng kê theo chu kỳ Ngày, Tuần, Tháng hoặc Quý của hợp đồng."}],"company":{"points":["Tìm và so sánh nhà cung cấp đã xác minh","Xác nhận bảng giá, hợp đồng","Tạo tài khoản cho từng nhân viên"],"note":null},"employee":{"points":["Xem thực đơn tuần","Tự đặt suất trong giờ mở ca","Đổi hoặc hủy lượt đặt trước giờ đóng ca"],"note":"Tài khoản nhân viên do Admin doanh nghiệp tạo."},"supplier":{"points":["Hồ sơ công khai sau khi được xác minh","Nhận lời mời hợp tác","Quản lý món, gói suất, thực đơn, giao hàng và bảng kê"],"note":null},"faq":[{"question":"Giá trên hồ sơ nhà cung cấp có phải giá chính thức không?","answer":"Không. Đó là giá tham khảo; giá chính thức theo bảng giá hai bên xác nhận."},{"question":"Khi nào nhà cung cấp xuất hiện trên trang tìm kiếm?","answer":"Khi quản trị nền tảng đã xác minh tài khoản và nhà cung cấp đã khai đủ thông tin bắt buộc của hồ sơ."},{"question":"Nhân viên đặt suất ăn như thế nào?","answer":"Admin doanh nghiệp tạo tài khoản cho từng nhân viên có email. Nhân viên tự đặt suất trong giờ mở ca; tới giờ đóng ca, số lượng được chốt."},{"question":"Thanh toán diễn ra thế nào?","answer":"Theo chu kỳ ghi trong hợp đồng. Nhà cung cấp lập bảng kê; doanh nghiệp thanh toán bằng chuyển khoản (có mã VietQR) hoặc tiền mặt theo phương thức nhà cung cấp khai báo, nhà cung cấp xác nhận đã thu. Nền tảng không thu tiền thay hai bên."},{"question":"Một email đăng ký được mấy tài khoản?","answer":"Một email chỉ có một tài khoản trên toàn nền tảng."}]},"forCompanies":{"lead":"Quản lý suất ăn của nhân viên với các nhà cung cấp đang hợp tác, từ bảng giá, hợp đồng tới đơn hàng và thanh toán.","steps":["Đăng ký tài khoản công ty và kích hoạt qua link trong email.","Tìm nhà cung cấp và gửi lời mời hợp tác.","Xem và xác nhận bảng giá; từ chối thì ghi lý do.","Xác nhận hợp đồng trên hệ thống, kèm bản scan nếu có.","Tạo tài khoản cho từng nhân viên; nhân viên tự đặt mật khẩu qua email.","Xác nhận số suất nhận được khi nhà cung cấp giao hàng.","Xem bảng kê và thanh toán theo chu kỳ của hợp đồng."],"highlightTitle":"Một doanh nghiệp, nhiều nhà cung cấp","highlightText":"Doanh nghiệp có thể hợp tác với nhiều nhà cung cấp cùng lúc; dữ liệu đơn hàng và thanh toán tách theo từng hợp đồng.","ctaTitle":"Bắt đầu với tài khoản doanh nghiệp"},"forSuppliers":{"lead":"Giới thiệu bếp tới doanh nghiệp, nhận lời mời hợp tác và quản lý thực đơn, giao hàng, bảng kê trên một tài khoản.","steps":["Đăng ký kèm giấy phép kinh doanh và kích hoạt qua email.","Hoàn thiện hồ sơ: khu vực giao, năng lực phục vụ, ca phục vụ, giấy chứng nhận an toàn thực phẩm, ảnh thực đơn mẫu; gửi xác minh.","Quản trị nền tảng xác minh; từ lúc đó nhà cung cấp hiện trên trang tìm kiếm.","Chuẩn bị ngân hàng món, gói suất mẫu và giá tham khảo.","Nhận lời mời, gửi bảng giá và hợp đồng cho doanh nghiệp.","Lập ca ăn, thực đơn tuần; giao hàng theo đơn đã chốt.","Lập bảng kê và ghi nhận thanh toán."],"note":"Mỗi nhà cung cấp dùng một tài khoản cho mọi chức năng.","ctaTitle":"Đưa bếp của bạn lên nền tảng"},"footer":{"description":"Nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp.","bottomNote":"Đồ án môn Lập trình WWW Java, Nhóm 14."}} as unknown as PortalTexts;

// LeaveGuard dùng useBlocker nên cần data router.
function renderForm(onSave: (c: PortalTexts) => Promise<void>) {
  const router = createMemoryRouter([{ path: "/", element: <PortalContentForm content={CONTENT} onSave={onSave} /> }]);
  return render(<RouterProvider router={router} />);
}

test("chuyển đổi: danh sách ý thành ô nhiều dòng và ngược lại, chú thích trống thành không có", () => {
  const form = toForm(CONTENT);
  expect(form.home.company.points).toBe("Tìm và so sánh nhà cung cấp đã xác minh\nXác nhận bảng giá, hợp đồng\nTạo tài khoản cho từng nhân viên");
  form.home.company.points += "\n\n  Ý mới  ";
  const back = fromForm(form);
  expect(back.home.company.points).toHaveLength(4);
  expect(back.home.company.points[3]).toBe("Ý mới");
  expect(back.home.company.note).toBeUndefined();
  expect(back.home.employee.note).toBe("Tài khoản nhân viên do Admin doanh nghiệp tạo.");
});

test("lỗi theo đường dẫn của backend gắn đúng ô của biểu mẫu", () => {
  expect(formPath("content.home.company.points[1]")).toBe("home.company.points");
  expect(formPath("content.forSuppliers.steps[12]")).toBe("forSuppliers.steps");
  expect(formPath("content.home.steps[0].title")).toBe("home.steps.0.title");
  expect(formPath("content.home.heroTitle")).toBe("home.heroTitle");
});

test("ô bắt buộc để trống: báo dưới ô và câu chung, không gọi lưu", async () => {
  const onSave = vi.fn(async () => undefined);
  renderForm(onSave);
  fireEvent.change(screen.getByLabelText("Tiêu đề"), { target: { value: "   " } });
  fireEvent.click(screen.getByRole("button", { name: "Lưu" }));
  expect(await screen.findByText("Vui lòng nhập nội dung.")).toBeTruthy();
  expect(screen.getByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toBeTruthy();
  expect(onSave).not.toHaveBeenCalled();
});

test("thêm câu hỏi, sửa tiêu đề rồi lưu: gửi nội dung đã bỏ khoảng trắng", async () => {
  const onSave = vi.fn(async (c: PortalTexts) => void c);
  renderForm(onSave);
  fireEvent.change(screen.getByLabelText("Tiêu đề"), { target: { value: "  Suất ăn cho doanh nghiệp  " } });
  fireEvent.click(screen.getByRole("button", { name: "Thêm câu hỏi" }));
  fireEvent.change(screen.getAllByLabelText("Câu hỏi").at(-1)!, { target: { value: "Có ứng dụng điện thoại không?" } });
  fireEvent.change(screen.getAllByLabelText("Trả lời").at(-1)!, { target: { value: "Trang web dùng được trên điện thoại." } });
  fireEvent.click(screen.getByRole("button", { name: "Lưu" }));
  await waitFor(() => expect(onSave).toHaveBeenCalledTimes(1));
  const sent = onSave.mock.calls[0][0];
  expect(sent.home.heroTitle).toBe("Suất ăn cho doanh nghiệp");
  expect(sent.home.faq).toHaveLength(6);
  expect(sent.forCompanies.steps).toHaveLength(7);
});

test("409 bản cũ hiện câu của backend; lỗi theo trường chuyển sang thẻ có ô sai", async () => {
  const onSave = vi.fn()
    .mockRejectedValueOnce(new ApiError({ status: 409, detail: "Nội dung vừa được người khác cập nhật. Vui lòng tải lại để xem bản mới nhất." }))
    .mockRejectedValueOnce(new ApiError({ status: 400, detail: "Vui lòng kiểm tra lại các trường được đánh dấu.", errors: { "content.forSuppliers.ctaTitle": "Tối đa 150 ký tự." } }));
  renderForm(onSave);
  fireEvent.click(screen.getByRole("button", { name: "Lưu" }));
  expect(await screen.findByText("Nội dung vừa được người khác cập nhật. Vui lòng tải lại để xem bản mới nhất.")).toBeTruthy();
  fireEvent.click(screen.getByRole("button", { name: "Lưu" }));
  expect(await screen.findByText("Tối đa 150 ký tự.")).toBeTruthy();
  expect(screen.getByRole("tab", { name: "Nhà cung cấp" }).getAttribute("aria-selected")).toBe("true");
});
