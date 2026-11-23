import { z } from "zod";
import { emailField, phoneField } from "@/lib/validation";

/** Câu 4.1 của UC-13; backend trả đúng câu này trong errors theo trường. */
export const CONTACT_REQUIRED = "Vui lòng nhập họ tên, số điện thoại và email người liên hệ.";

export const invitationSchema = z.object({
  contactName: z.string().trim().min(1, CONTACT_REQUIRED).max(255, "Họ tên tối đa 255 ký tự."),
  contactPhone: phoneField(CONTACT_REQUIRED),
  contactEmail: emailField(CONTACT_REQUIRED),
  requestSampleMenu: z.boolean(),
  requestPriceList: z.boolean(),
  message: z.string().max(1000, "Lời nhắn tối đa 1000 ký tự."),
});
export type InvitationInput = z.input<typeof invitationSchema>;
export type InvitationValues = z.output<typeof invitationSchema>;

/** Câu 5a.2.1 của UC-14. */
export const declineSchema = z.object({
  reason: z.string().trim().min(1, "Vui lòng nhập lý do từ chối.").max(1000, "Lý do từ chối tối đa 1000 ký tự."),
});

export const STATUS_LABEL = {
  SENT: "Đã gửi", VIEWED: "Đã xem", ACCEPTED: "Đã chấp nhận", DECLINED: "Đã từ chối", CANCELLED: "Đã hủy",
} as const;
