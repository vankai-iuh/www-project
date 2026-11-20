import { useNavigate, useParams } from "react-router";
import { toast } from "sonner";
import { useCreatePackage, usePackage, useUpdatePackage, type PackageRequest } from "@/features/menu/api/packages";
import { MenuLinks } from "@/features/menu/components/menu-links";
import { PackageEditor } from "@/features/menu/components/package-editor";
import { emptyPackage, toFormValues } from "@/features/menu/package-schema";
import { H1 } from "./profile-page";

const Shell = ({ title, children }: { title: string; children: React.ReactNode }) => (
  <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
    <MenuLinks current="packages" />
    <h1 className={H1}>{title}</h1>
    {children}
  </main>
);

/** Thêm gói (/new) hoặc sửa gói (/:id) bằng cùng trình soạn (design/ui/UC-28-goi-suat-mau.md bước 3 đến 12). */
export default function PackageEditPage() {
  const id = Number(useParams().id);
  return id ? <EditExisting id={id} /> : <Shell title="Thêm gói suất mẫu"><NewPackage /></Shell>;
}

function useDone() {
  const navigate = useNavigate();
  return (p: { name: string; code: string }) => {
    toast.success(`Đã lưu gói ${p.name} (${p.code}).`);
    void navigate("/supplier/packages");
  };
}

function NewPackage() {
  const create = useCreatePackage();
  const done = useDone();
  return <PackageEditor defaultValues={emptyPackage()} onSubmit={async (r: PackageRequest) => done(await create.mutateAsync(r))} />;
}

function EditExisting({ id }: { id: number }) {
  const pkg = usePackage(id);
  const update = useUpdatePackage();
  const done = useDone();
  return (
    <Shell title="Sửa gói suất mẫu">
      {pkg.isPending && <p>Đang tải…</p>}
      {pkg.error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{pkg.error.message}</p>}
      {pkg.data && (
        <PackageEditor
          key={pkg.data.id} defaultValues={toFormValues(pkg.data)} codeLocked={pkg.data.usedInPriceList}
          onSubmit={async (body) => done(await update.mutateAsync({ id, body }))}
        />
      )}
    </Shell>
  );
}
