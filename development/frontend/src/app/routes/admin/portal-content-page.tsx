import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { useAdminPortalContent, useSavePortalContent } from "@/features/account/api/portal-content";
import { PortalContentForm } from "@/features/account/components/portal-content-form";
import { formatDateTime } from "@/lib/format";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";
const PREVIEW: [string, string][] = [["/home", "Trang chủ"], ["/for-companies", "Dành cho doanh nghiệp"], ["/for-suppliers", "Dành cho nhà cung cấp"]];

/** Quản trị nền tảng sửa nội dung trang giới thiệu cho khách (design/ui/cong-thong-tin-khach.md mục 10). */
export default function PortalContentPage() {
  const { data, isPending, error } = useAdminPortalContent();
  const save = useSavePortalContent();
  return (
    <main className={MAIN}>
      <div className="space-y-2">
        <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">Trang giới thiệu</h1>
        <p className="text-[0.9375rem] text-muted-foreground">Nội dung khách thấy ở trang chủ, trang Dành cho doanh nghiệp và Dành cho nhà cung cấp.</p>
        {data?.updatedByName && <p className="text-[0.8125rem] text-muted-foreground">Cập nhật lần cuối {formatDateTime(data.updatedAt)} bởi {data.updatedByName}.</p>}
        <p className="flex flex-wrap gap-x-4 gap-y-1 text-[0.9375rem]">
          {PREVIEW.map(([to, label]) => (
            <a key={to} href={to} target="_blank" rel="noreferrer" className="text-status-info underline-offset-4 hover:underline">Xem {label.toLowerCase()}</a>
          ))}
        </p>
      </div>
      {error && <ErrorBox message={error.message} />}
      {isPending && <p>Đang tải…</p>}
      {data && (
        <PortalContentForm
          key={data.version}
          content={data.content}
          onSave={async (content) => {
            const r = await save.mutateAsync({ content, version: data.version });
            toast.success(r.message);
          }}
        />
      )}
    </main>
  );
}
