import { toError } from "@/lib/api/client";

const VIEWABLE = ["application/pdf", "image/png", "image/jpeg"];

/**
 * Tải file bằng client có token rồi mở tab mới. Tab trống được mở ngay khi bấm (còn trong thao tác của người dùng)
 * để trình duyệt không chặn cửa sổ bật lên; window.open với noopener trả null nên không giữ được tab để gán location.
 * Vì vậy gán location rồi đặt tab.opener = null để blob cùng origin không với tới trang quản trị.
 * Chỉ mở khi blob là PDF, PNG, JPEG; kiểu khác (vd HTML, SVG chạy được script) thì tải xuống, không mở.
 */
export async function openFile(request: () => Promise<{ data?: unknown; error?: unknown }>, fileName = "tai-lieu") {
  const tab = window.open("", "_blank");
  try {
    const { data, error } = await request();
    if (error || !(data instanceof Blob)) throw toError(error);
    const url = URL.createObjectURL(data);
    if (tab && VIEWABLE.includes(data.type.split(";")[0].trim().toLowerCase())) {
      tab.opener = null;
      tab.location.href = url;
    } else {
      tab?.close();
      const a = document.createElement("a");
      a.href = url;
      a.download = fileName;
      a.click();
    }
    setTimeout(() => URL.revokeObjectURL(url), 60_000);
  } catch (e) {
    tab?.close();
    throw e;
  }
}
