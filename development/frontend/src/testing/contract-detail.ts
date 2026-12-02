import type { ContractDetail } from "@/features/contract/api/contracts";

/** Hợp đồng đủ trường để dựng trình soạn và trang xem trong kiểm thử thành phần. */
export const contractDetail = (o: Partial<ContractDetail> = {}): ContractDetail => ({
  id: 9, contractNo: "HĐ-2030-0001", status: "DRAFT", partnershipId: 3, templateName: "Mẫu chuẩn",
  partyA: { legalName: "Công ty TNHH An Phát", taxCode: "0312345678", address: "12 Nguyễn Văn Linh", representative: "Nguyễn Văn A", representativeTitle: "Giám đốc" },
  partyB: {
    legalName: "Bếp Phúc Lộc", taxCode: "0398765432", address: "5 Tân Thuận Đông", representative: "Trần Văn B", representativeTitle: "Giám đốc",
    kitchen: { code: "B01", name: "Bếp chính", address: "5 Tân Thuận Đông" },
  },
  servingTarget: "Toàn bộ nhân viên khối văn phòng",
  scopes: [{ mealTypeId: 1, mealTypeName: "Trưa", weekdays: ["MON", "TUE"], expectedMin: 50, expectedMax: 100 }],
  delivery: {
    pointName: "Cổng chính", street: "12 Nguyễn Văn Linh", wardId: 5, wardName: "Phường Tân Thuận", provinceId: 79, provinceName: "TP. Hồ Chí Minh",
    receiverName: "Lê Thị C", receiverPhone: "0909123456", note: null,
  },
  startDate: "2030-02-01", endDate: "2030-12-31", billingCycle: "MONTH", paymentDueDays: 10, noticeDays: 30,
  priceClause: "", partBText: "Điều 1.", sentAt: null, hasSentPdf: false,
  confirmedAt: null, confirmedByName: null, hasScan: false, scanFileName: null,
  rejectReason: null, cancelReason: null, supplierMealTypes: [{ id: 1, name: "Trưa" }, { id: 2, name: "Tối" }],
  terminationDate: null, lastServiceDate: null, earliestUnilateralDate: null, terminationRequests: [],
  ...o,
});
