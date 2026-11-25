import { useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Field, FieldLabel } from "@/components/ui/field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { useContracts } from "../api/contracts";
import { usePriceLists, type Side } from "../api/price-lists";
import { PRICE_LIST_STATUS, CONTRACT_STATUS, type PriceListStatus } from "../price-list-schema";
import { ContractTable } from "./contract-table";
import { PriceListTable } from "./price-list-table";

const ALL = "ALL";

function PriceListTab({ side, status, onStatus }: { side: Side; status: string; onStatus: (s: string) => void }) {
  const { data, isPending, error, refetch } = usePriceLists(side, status === ALL ? undefined : status);
  const statuses = (Object.keys(PRICE_LIST_STATUS) as PriceListStatus[]).filter((s) => side === "supplier" || s !== "DRAFT");
  return (
    <div className="space-y-4">
      <Field className="md:w-56">
        <FieldLabel htmlFor="filter-price-list-status">Trạng thái</FieldLabel>
        <Select value={status} onValueChange={onStatus}>
          <SelectTrigger id="filter-price-list-status" className="w-full"><SelectValue /></SelectTrigger>
          <SelectContent>
            <SelectItem value={ALL}>Tất cả</SelectItem>
            {statuses.map((s) => <SelectItem key={s} value={s}>{PRICE_LIST_STATUS[s].label}</SelectItem>)}
          </SelectContent>
        </Select>
      </Field>
      {isPending && <Skeleton className="h-24 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data?.length === 0 && <p className="text-[0.9375rem]">{status === ALL ? "Chưa có bảng giá nào." : "Không có bảng giá phù hợp với bộ lọc."}</p>}
      {!!data?.length && <PriceListTable rows={data} side={side} showPartner />}
    </div>
  );
}

function ContractTab({ side, status, onStatus }: { side: Side; status: string; onStatus: (s: string) => void }) {
  const { data, isPending, error, refetch } = useContracts(side, status === ALL ? undefined : status);
  const statuses = Object.keys(CONTRACT_STATUS).filter((s) => side === "supplier" || s !== "DRAFT");
  return (
    <div className="space-y-4">
      <Field className="md:w-56">
        <FieldLabel htmlFor="filter-contract-status">Trạng thái</FieldLabel>
        <Select value={status} onValueChange={onStatus}>
          <SelectTrigger id="filter-contract-status" className="w-full"><SelectValue /></SelectTrigger>
          <SelectContent>
            <SelectItem value={ALL}>Tất cả</SelectItem>
            {statuses.map((s) => <SelectItem key={s} value={s}>{CONTRACT_STATUS[s].label}</SelectItem>)}
          </SelectContent>
        </Select>
      </Field>
      {isPending && <Skeleton className="h-24 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data?.length === 0 && <p className="text-[0.9375rem]">{status === ALL ? "Chưa có hợp đồng nào." : "Không có hợp đồng phù hợp với bộ lọc."}</p>}
      {!!data?.length && <ContractTable rows={data} side={side} showPartner />}
    </div>
  );
}

/**
 * Trang "Hợp đồng và bảng giá": hai thẻ, mỗi thẻ là bảng mọi đối tác (design/ui/dot-5-bang-gia-hop-dong.md mục 1).
 * ?tab=price-lists&status=... mở sẵn thẻ và bộ lọc; doanh nghiệp mở thẻ "Bảng giá" thì mặc định lọc "Chờ xác nhận".
 */
export function ContractsOverview({ side }: { side: Side }) {
  const [params, setParams] = useSearchParams();
  const tab = params.get("tab") === "price-lists" ? "price-lists" : "contracts";
  const status = params.get("status") ?? (side === "company" && tab === "price-lists" ? "PENDING" : ALL);
  const update = (next: Record<string, string>) => setParams(next);
  return (
    <Tabs value={tab} onValueChange={(v) => update(v === "price-lists" ? { tab: v } : {})}>
      <TabsList>
        <TabsTrigger value="contracts">Hợp đồng</TabsTrigger>
        <TabsTrigger value="price-lists">Bảng giá</TabsTrigger>
      </TabsList>
      <TabsContent value="contracts">
        <ContractTab side={side} status={status} onStatus={(s) => update({ status: s })} />
      </TabsContent>
      <TabsContent value="price-lists">
        <PriceListTab side={side} status={status} onStatus={(s) => update({ tab: "price-lists", status: s })} />
      </TabsContent>
    </Tabs>
  );
}
