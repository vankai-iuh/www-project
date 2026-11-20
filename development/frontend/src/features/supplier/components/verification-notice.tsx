import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { formatDate } from "@/lib/format";
import { needsInfo, type SupplierProfile } from "../api/profile";

/** Khung trạng thái xác minh (design UC-11 mục 2 bước 2); trang tổng quan dùng lại. */
export function VerificationNotice({ profile }: { profile: SupplierProfile }) {
  if (profile.status === "VERIFIED") {
    return (
      <div className="flex flex-wrap items-center gap-2">
        <Badge variant="success">Đã xác minh</Badge>
        {profile.verifiedAt && <span className="text-[0.9375rem]">{formatDate(profile.verifiedAt)}</span>}
      </div>
    );
  }
  if (needsInfo(profile)) {
    return (
      <div className="space-y-2">
        <Badge variant="warning">Cần bổ sung</Badge>
        <p className="text-[0.9375rem]">Lý do: {profile.latestSubmission?.reason}</p>
        <Button asChild>
          <Link to="/supplier/profile/legal">Bổ sung thông tin pháp lý</Link>
        </Button>
      </div>
    );
  }
  return (
    <div className="flex flex-wrap items-center gap-2">
      <Badge variant="pending">Chờ xét</Badge>
      <span className="text-[0.9375rem]">Hồ sơ đang chờ quản trị nền tảng xác minh.</span>
    </div>
  );
}

/** Cảnh báo hồ sơ chưa đủ để hiện trên trang tìm kiếm (BR-11.11). */
export function MissingFieldsNotice({ missing }: { missing: string[] }) {
  if (missing.length === 0) return null;
  return (
    <p role="status" className="rounded-lg bg-status-warning-bg px-3.5 py-3 text-[0.9375rem]">
      Hồ sơ chưa hiện trên trang tìm kiếm. Còn thiếu: {missing.join(", ")}.
    </p>
  );
}
