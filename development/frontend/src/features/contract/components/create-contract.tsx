import { useState } from "react";
import { Link, useNavigate } from "react-router";
import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { ApiError } from "@/lib/api/client";
import { checkEligibility, useCreateContract } from "../api/contracts";
import type { ContractRow } from "../api/price-lists";

const link = "text-[0.9375rem] text-status-info underline-offset-4 hover:underline";

/** Nút "Tạo hợp đồng" (UC-18 bước 1 đến 4): kiểm điều kiện trước, đạt thì chọn mẫu rồi tạo và mở trang soạn. */
export function CreateContract({ partnershipId, contracts }: { partnershipId: number; contracts: ContractRow[] }) {
  const navigate = useNavigate();
  const create = useCreateContract(partnershipId);
  const [checking, setChecking] = useState(false);
  const [error, setError] = useState<ApiError>();
  const [templates, setTemplates] = useState<{ id: number; name: string }[]>();
  const [templateId, setTemplateId] = useState<number>();

  const start = async () => {
    setError(undefined);
    setChecking(true);
    try {
      const r = await checkEligibility(partnershipId);
      setTemplates(r.templates);
      setTemplateId(r.templates[0]?.id);
    } catch (e) {
      setError(e instanceof ApiError ? e : new ApiError(undefined));
    } finally {
      setChecking(false);
    }
  };
  const submit = async () => {
    if (templateId === undefined) return;
    try {
      const r = await create.mutateAsync(templateId);
      toast.success(r.message);
      setTemplates(undefined);
      void navigate(`/supplier/contracts/${r.contract.id}`);
    } catch (e) {
      setTemplates(undefined);
      setError(e instanceof ApiError ? e : new ApiError(undefined));
    }
  };
  const openId = error?.properties.contractId as number | undefined;
  const openNo = contracts.find((c) => c.id === openId)?.contractNo;

  return (
    <div className="space-y-3">
      <Button type="button" disabled={checking} onClick={() => void start()}>Tạo hợp đồng</Button>
      {error && (
        <div className="space-y-2">
          <ErrorBox message={error.message} />
          {openId && <Link to={`/supplier/contracts/${openId}`} className={link}>Mở hợp đồng{openNo ? ` ${openNo}` : ""}</Link>}
        </div>
      )}
      {templates && (
        <Dialog open onOpenChange={(o) => !o && !create.isPending && setTemplates(undefined)}>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Chọn mẫu hợp đồng</DialogTitle>
              <DialogDescription className="sr-only">Chọn mẫu để tạo hợp đồng.</DialogDescription>
            </DialogHeader>
            <div role="radiogroup" aria-label="Mẫu hợp đồng" className="space-y-2">
              {templates.map((t) => (
                <label key={t.id} className="flex items-center gap-2 text-[0.9375rem]">
                  <input type="radio" name="template" checked={templateId === t.id} onChange={() => setTemplateId(t.id)} />
                  {t.name}
                </label>
              ))}
            </div>
            <DialogFooter>
              <Button type="button" variant="outline" disabled={create.isPending} onClick={() => setTemplates(undefined)}>Hủy</Button>
              <Button type="button" disabled={create.isPending || templateId === undefined} onClick={() => void submit()}>Tạo</Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      )}
    </div>
  );
}
