import { formatDate } from "@/lib/format";
import type { ContractDetail } from "../api/contracts";
import { BILLING_CYCLES, MSG, weekdaysLabel } from "../contract-schema";

export const card = "space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5";
export const Info = ({ label, children }: { label: string; children: React.ReactNode }) => (
  <div><dt className="text-[0.8125rem] text-muted-foreground">{label}</dt><dd className="text-[0.9375rem] break-words">{children || "Chưa có"}</dd></div>
);

/** Thông tin chỉ đọc của một bên, lấy từ hồ sơ (mục 5.2). */
export function PartyInfo({ party, kitchen }: { party: ContractDetail["partyA"]; kitchen?: ContractDetail["partyB"]["kitchen"] }) {
  return (
    <dl className="grid grid-cols-1 gap-3 md:grid-cols-2">
      <Info label="Tên pháp lý">{party.legalName}</Info>
      <Info label="Mã số thuế">{party.taxCode}</Info>
      <div className="md:col-span-2"><Info label="Địa chỉ">{party.address}</Info></div>
      {kitchen && <div className="md:col-span-2"><Info label="Bếp phục vụ">{`${kitchen.code} ${kitchen.name}, ${kitchen.address}`}</Info></div>}
    </dl>
  );
}

/** Nội dung hợp đồng chỉ đọc: Phần A rồi Phần B (mục 5.3, 6). */
export function ContractBody({ d }: { d: ContractDetail }) {
  const a = d.partyA, b = d.partyB, dl = d.delivery;
  return (
    <div className="space-y-4">
      <section aria-label="Bên A" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Bên A (doanh nghiệp)</h2>
        <PartyInfo party={a} />
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2"><Info label="Người đại diện">{a.representative}</Info><Info label="Chức vụ">{a.representativeTitle}</Info></dl>
      </section>
      <section aria-label="Bên B" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Bên B (nhà cung cấp)</h2>
        <PartyInfo party={b} kitchen={b.kitchen} />
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2"><Info label="Người đại diện">{b.representative}</Info><Info label="Chức vụ">{b.representativeTitle}</Info></dl>
      </section>
      <section aria-label="Phạm vi phục vụ" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Phạm vi phục vụ</h2>
        <Info label="Đối tượng phục vụ">{d.servingTarget}</Info>
        <ul className="divide-y text-[0.9375rem]">
          {d.scopes.map((s) => (
            <li key={s.mealTypeId} className="py-2"><span className="font-semibold">{s.mealTypeName}</span>: {weekdaysLabel(s.weekdays)}; {s.expectedMin.toLocaleString("vi-VN")} đến {s.expectedMax.toLocaleString("vi-VN")} suất mỗi ngày</li>
          ))}
        </ul>
      </section>
      <section aria-label="Địa chỉ giao hàng" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Địa chỉ giao hàng</h2>
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2">
          <Info label="Tên điểm nhận">{dl.pointName}</Info>
          <Info label="Địa chỉ">{[dl.street, dl.wardName, dl.provinceName].filter(Boolean).join(", ")}</Info>
          <Info label="Người nhận hàng">{dl.receiverName}</Info>
          <Info label="Số điện thoại">{dl.receiverPhone}</Info>
          <div className="md:col-span-2"><Info label="Ghi chú giao hàng">{dl.note}</Info></div>
        </dl>
      </section>
      <section aria-label="Thời hạn và thanh toán" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Thời hạn và thanh toán</h2>
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2">
          <Info label="Ngày bắt đầu">{d.startDate ? formatDate(d.startDate) : ""}</Info>
          <Info label="Ngày kết thúc">{d.endDate ? formatDate(d.endDate) : ""}</Info>
          <Info label="Chu kỳ thanh toán">{d.billingCycle ? BILLING_CYCLES[d.billingCycle] : ""}</Info>
          <Info label="Hạn thanh toán">{d.billingCycle === "DAY" ? MSG.payOnDelivery : d.paymentDueDays === null ? "" : `${d.paymentDueDays} ngày sau khi kỳ kết thúc`}</Info>
          <Info label="Số ngày báo trước khi chấm dứt">{d.noticeDays === null ? "" : String(d.noticeDays)}</Info>
        </dl>
        <p className="text-[0.9375rem]">{d.priceClause || MSG.priceClause}</p>
      </section>
      <section aria-label="Phần B" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Phần B: Điều khoản</h2>
        <p className="whitespace-pre-wrap text-[0.9375rem]">{d.partBText}</p>
      </section>
    </div>
  );
}
