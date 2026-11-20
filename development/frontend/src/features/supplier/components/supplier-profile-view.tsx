import { Badge } from "@/components/ui/badge";
import { formatDate } from "@/lib/format";

/** Dữ liệu hiển thị của một hồ sơ nhà cung cấp; "Xem trước" (UC-11) và trang tìm kiếm (UC-12) cùng dùng. */
export type SupplierProfileViewModel = {
  displayName: string;
  legalName?: string;
  taxCode?: string;
  verified: boolean;
  /** Ngày xác minh (ISO). */
  verifiedAt?: string;
  hasValidCert: boolean;
  deliveryWards: { id: number; name: string; provinceName: string }[];
  minCapacity?: number;
  maxCapacity?: number;
  servesSavory: boolean;
  servesVegetarian: boolean;
  mealTypeNames: string[];
  businessContact?: string;
  dailyOutput?: number;
  preparationLeadTimeHours?: number;
  kitchen?: { code?: string; name?: string; address?: string; wardName?: string; provinceName?: string };
  /** Chỗ đặt ảnh đại diện và lưới ảnh thực đơn; trang gọi tự quyết cách tải ảnh (có token hay công khai). */
  avatar?: React.ReactNode;
  photos?: React.ReactNode;
  certIssuedOn?: string;
  certExpiresOn?: string;
};

const PRICE_NOTE = "Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận.";

/** Gom khu vực giao theo tỉnh: "Thành phố Hồ Chí Minh: Phường A, Phường B". */
function groupWards(wards: SupplierProfileViewModel["deliveryWards"]) {
  const byProvince = new Map<string, string[]>();
  wards.forEach((w) => byProvince.set(w.provinceName, [...(byProvince.get(w.provinceName) ?? []), w.name]));
  return [...byProvince].map(([province, names]) => `${province}: ${names.join(", ")}`);
}

function Row({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <dt className="text-[0.8125rem] text-muted-foreground">{label}</dt>
      <dd className="text-[0.9375rem]">{children}</dd>
    </div>
  );
}

const orDash = (v: React.ReactNode) => v || "Chưa cập nhật";

/** Thẻ kết quả và hồ sơ chi tiết (analysis/scenario.md giai đoạn 2). */
export function SupplierProfileView({ model: m }: { model: SupplierProfileViewModel }) {
  const types = [m.servesSavory && "Có mặn", m.servesVegetarian && "Có chay"].filter(Boolean).join(", ");
  const capacity = m.minCapacity && m.maxCapacity ? `${m.minCapacity} đến ${m.maxCapacity} suất/ngày` : "";
  return (
    <div className="space-y-4">
      <section aria-label="Thẻ kết quả" className="flex gap-4 rounded-2xl bg-card p-4 shadow-card">
        {m.avatar}
        <div className="min-w-0 space-y-2">
          <div className="flex flex-wrap items-center gap-2">
            <h3 className="text-[1.0625rem] font-semibold">{m.displayName || "Chưa có tên hiển thị"}</h3>
            {m.verified && (
              <Badge variant="success">Đã xác minh{m.verifiedAt ? ` ${formatDate(m.verifiedAt)}` : ""}</Badge>
            )}
            {m.hasValidCert && <Badge variant="info">Có chứng nhận ATTP</Badge>}
          </div>
          <dl className="space-y-1">
            <Row label="Khu vực giao">{orDash(m.deliveryWards.length > 0 && groupWards(m.deliveryWards).join("; "))}</Row>
            <Row label="Năng lực">{orDash(capacity)}</Row>
            <Row label="Loại hình">{orDash(types)}</Row>
            <Row label="Ca phục vụ">{orDash(m.mealTypeNames.join(", "))}</Row>
            <Row label="Khoảng giá">Chưa có giá tham khảo</Row>
          </dl>
          <p className="text-[0.8125rem] text-muted-foreground">{PRICE_NOTE}</p>
        </div>
      </section>

      <section aria-label="Hồ sơ chi tiết" className="space-y-4 rounded-2xl bg-card p-4 shadow-card">
        <h3 className="text-[1.0625rem] font-semibold">Hồ sơ chi tiết</h3>
        <h4 className="text-[0.9375rem] font-semibold">Thông tin doanh nghiệp</h4>
        <dl className="grid gap-3 md:grid-cols-2">
          <Row label="Tên pháp lý">{orDash(m.legalName)}</Row>
          <Row label="Mã số thuế">{orDash(m.taxCode)}</Row>
          <Row label={`Bếp${m.kitchen?.code ? ` ${m.kitchen.code}` : ""}`}>
            {orDash([m.kitchen?.name, m.kitchen?.address, m.kitchen?.wardName, m.kitchen?.provinceName].filter(Boolean).join(", "))}
          </Row>
          <Row label="Liên hệ công việc">{orDash(m.businessContact)}</Row>
        </dl>
        <h4 className="text-[0.9375rem] font-semibold">Năng lực phục vụ</h4>
        <dl className="grid gap-3 md:grid-cols-2">
          <Row label="Sản lượng">{m.dailyOutput ? `${m.dailyOutput} suất/ngày` : "Chưa cập nhật"}</Row>
          <Row label="Thời gian chuẩn bị đơn">{m.preparationLeadTimeHours ? `${m.preparationLeadTimeHours} giờ` : "Chưa cập nhật"}</Row>
        </dl>
        <h4 className="text-[0.9375rem] font-semibold">Chất lượng và tuân thủ</h4>
        <dl className="grid gap-3 md:grid-cols-2">
          <Row label="Xác minh">
            {m.verified ? `Đã xác minh${m.verifiedAt ? ` ngày ${formatDate(m.verifiedAt)}` : ""}` : "Chưa xác minh"}
          </Row>
          <Row label="Chứng nhận an toàn thực phẩm">
            {m.certIssuedOn && m.certExpiresOn
              ? `${m.hasValidCert ? "Còn hiệu lực" : "Đã hết hạn"}. Cấp ngày ${formatDate(m.certIssuedOn)}, hết hạn ngày ${formatDate(m.certExpiresOn)}`
              : "Chưa có chứng nhận"}
          </Row>
        </dl>
        <div>
          <h4 className="mb-2 text-[0.9375rem] font-semibold">Ảnh thực đơn mẫu</h4>
          {m.photos ?? <p className="text-[0.9375rem] text-muted-foreground">Chưa có ảnh thực đơn mẫu.</p>}
        </div>
        <div>
          <h4 className="mb-1 text-[0.9375rem] font-semibold">Gói suất mẫu</h4>
          <p className="text-[0.9375rem] text-muted-foreground">Chưa có gói mẫu</p>
          <p className="text-[0.8125rem] text-muted-foreground">{PRICE_NOTE}</p>
        </div>
      </section>
    </div>
  );
}
