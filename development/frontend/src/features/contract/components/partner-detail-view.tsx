import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { ApiError } from "@/lib/api/client";
import { formatDate } from "@/lib/format";
import { useEndPartnership } from "../api/contracts";
import { useCreatePriceList, usePartnerDetail, type Side } from "../api/price-lists";
import { ContractTable } from "./contract-table";
import { CreateContract } from "./create-contract";
import { PriceListTable } from "./price-list-table";

const card = "space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5";

function CreateVersion({ partnershipId }: { partnershipId: number }) {
  const navigate = useNavigate();
  const create = useCreatePriceList(partnershipId);
  const [error, setError] = useState<ApiError>();
  const run = async () => {
    setError(undefined);
    try {
      const d = await create.mutateAsync();
      void navigate(`/supplier/price-lists/${d.id}`);
    } catch (e) {
      setError(e instanceof ApiError ? e : new ApiError(undefined));
    }
  };
  const pendingId = error?.properties.priceListId as number | undefined;
  return (
    <div className="space-y-3">
      <Button type="button" disabled={create.isPending} onClick={() => void run()}>Tạo phiên bản mới</Button>
      {error && (
        <div className="space-y-2">
          <ErrorBox message={error.message} />
          {pendingId && <Link to={`/supplier/price-lists/${pendingId}`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Mở phiên bản {/phiên bản (\d+)/.exec(error.message)?.[1]}</Link>}
          {error.message.startsWith("Bảng giá mẫu chưa có") && <Link to="/supplier/template-prices" className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Bảng giá mẫu</Link>}
        </div>
      )}
    </div>
  );
}

/** UC-21 luồng 1d: kết thúc quan hệ hợp tác; 409 (còn hợp đồng chưa kết thúc, câu 1d.2.1) hiện trong hộp xác nhận. */
function EndPartnership({ side, partnershipId, name }: { side: Side; partnershipId: number; name: string }) {
  const end = useEndPartnership(side, partnershipId);
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  return (
    <>
      <Button type="button" variant="outline" onClick={() => setOpen(true)}>Kết thúc quan hệ hợp tác</Button>
      {open && (
        <ConfirmDialog
          title="Kết thúc quan hệ hợp tác" confirmLabel="Kết thúc" onClose={() => setOpen(false)}
          description={`Kết thúc quan hệ hợp tác với ${name}? Bảng giá đang chờ xác nhận sẽ bị hủy; lịch sử vẫn được giữ.`}
          onConfirm={async () => {
            toast.success((await end.mutateAsync()).message);
            void navigate(side === "supplier" ? "/supplier/customers" : "/company/partners");
          }}
        />
      )}
    </>
  );
}

/** Chi tiết đối tác với thẻ "Bảng giá" và "Hợp đồng" (mục 3.2); quan hệ đã kết thúc chỉ còn lịch sử (UC-21 luồng 1d). */
export function PartnerDetailView({ side, partnershipId }: { side: Side; partnershipId: number }) {
  const { data, isPending, error, refetch } = usePartnerDetail(side, partnershipId);
  const [params, setParams] = useSearchParams();
  const tab = params.get("tab") === "contracts" ? "contracts" : "price-lists";
  if (isPending) return <Skeleton className="h-64 rounded-2xl" aria-busy="true" />;
  if (error) return <ErrorBox message={error.message} onRetry={() => void refetch()} />;
  const supplier = side === "supplier";
  const active = data.status === "ACTIVE";
  return (
    <div className="space-y-4">
      <Link to={supplier ? "/supplier/customers" : "/company/partners"} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay lại danh sách</Link>
      <section aria-label={supplier ? "Doanh nghiệp" : "Nhà cung cấp"} className={card}>
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-[1.0625rem] font-semibold">{data.partner.name}</h2>
          {active ? <EndPartnership side={side} partnershipId={partnershipId} name={data.partner.name} /> : <Badge variant="pending">Đã kết thúc</Badge>}
        </div>
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2">
          <div><dt className="text-[0.8125rem] text-muted-foreground">Mã số thuế</dt><dd className="text-[0.9375rem]">{data.partner.taxCode}</dd></div>
          <div><dt className="text-[0.8125rem] text-muted-foreground">Bắt đầu hợp tác</dt><dd className="text-[0.9375rem]">{formatDate(data.startedAt)}</dd></div>
          <div className="md:col-span-2"><dt className="text-[0.8125rem] text-muted-foreground">Địa chỉ</dt><dd className="text-[0.9375rem]">{data.partner.address}</dd></div>
        </dl>
      </section>
      <Tabs value={tab} onValueChange={(v) => setParams(v === "contracts" ? { tab: v } : {})}>
        <TabsList>
          <TabsTrigger value="price-lists">Bảng giá</TabsTrigger>
          <TabsTrigger value="contracts">Hợp đồng</TabsTrigger>
        </TabsList>
        <TabsContent value="price-lists" className="space-y-4">
          {supplier && active && <CreateVersion partnershipId={partnershipId} />}
          {data.priceLists.length === 0
            ? <p className="text-[0.9375rem]">Chưa có phiên bản bảng giá nào.</p>
            : <PriceListTable rows={data.priceLists} side={side} />}
        </TabsContent>
        <TabsContent value="contracts" className="space-y-4">
          {supplier && active && <CreateContract partnershipId={partnershipId} contracts={data.contracts} />}
          {data.contracts.length === 0
            ? <p className="text-[0.9375rem]">Chưa có hợp đồng nào.</p>
            : <ContractTable rows={data.contracts} side={side} />}
        </TabsContent>
      </Tabs>
    </div>
  );
}
