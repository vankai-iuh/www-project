import { useForm } from "react-hook-form";
import { Link, useNavigate } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { ProvinceWardFields } from "@/components/province-ward-fields";
import { Button } from "@/components/ui/button";
import { Field, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { usePortalContent, type PortalTexts } from "@/features/account/api/portal-content";
import { useSupplierSearch } from "@/features/supplier/api/search";
import { SupplierCardItem } from "@/features/supplier/components/supplier-card";
import { EMPTY_FILTER } from "@/features/supplier/search-format";
import { PublicFooter, PublicHeader } from "./public-shell";

// Ba trang giới thiệu cho khách (design/ui/cong-thong-tin-khach.md mục 3 đến 5). Câu chữ lấy từ API do quản trị sửa
// (mục 10); tiêu đề khối, nhãn nút cố định ở đây.

const WRAP = "mx-auto max-w-[1120px] px-4 md:px-6";
const H1 = "max-w-[760px] text-[1.75rem] leading-[2.125rem] font-bold tracking-[-0.01em] md:text-[2.125rem] md:leading-[2.5625rem]";
const H2 = "text-[1.375rem] leading-7 font-semibold tracking-[-0.01em]";
const LEAD = "max-w-[680px] text-[1.0625rem] leading-6 text-on-dark-muted";
const CARD = "rounded-2xl bg-card p-5 text-foreground shadow-card";
const SUB = "text-[0.9375rem] leading-5 text-muted-foreground";

/** Khung chung: thanh đầu trang, nội dung theo API (đang tải, lỗi), chân trang. */
function PortalLayout({ children }: { children: (c: PortalTexts) => React.ReactNode }) {
  const { data, error, refetch } = usePortalContent();
  return (
    <div className="flex min-h-svh flex-col">
      <PublicHeader />
      <main className="flex-1">
        {error ? <div className={`${WRAP} py-10`}><ErrorBox message={error.message} onRetry={() => void refetch()} /></div>
          : data ? children(data) : <div className={`${WRAP} space-y-4 py-10`}><Skeleton className="h-10 w-2/3" /><Skeleton className="h-24" /></div>}
      </main>
      <PublicFooter />
    </div>
  );
}

/**
 * Khối mở đầu nền đen. images: một ảnh thì đặt một khung ảnh bên phải, ba ảnh thì xếp ghép (từ lg);
 * after: phần trải hết chiều ngang bên dưới (ô tìm nhanh của trang chủ).
 */
function Hero({ title, lead, children, images = [], after }: {
  title: string; lead: string; children?: React.ReactNode; images?: string[]; after?: React.ReactNode;
}) {
  return (
    <section className="relative overflow-hidden bg-surface-dark py-12 text-white md:py-16">
      <div className="pointer-events-none absolute -top-40 -right-40 size-[520px] rounded-full bg-brand-primary/25 blur-3xl" aria-hidden="true" />
      <div className={`${WRAP} relative`}>
        <div className={images.length ? "grid items-center gap-10 lg:grid-cols-[1.15fr_1fr]" : ""}>
          <div>
            <h1 className={H1}>{title}</h1>
            <p className={`${LEAD} mt-3 mb-6`}>{lead}</p>
            {children}
          </div>
          {images.length > 0 && <Collage images={images} />}
        </div>
        {after}
      </div>
    </section>
  );
}

/** Ảnh món ăn trang trí cạnh khối mở đầu; ẩn trên điện thoại để nội dung chính lên trước. */
function Collage({ images }: { images: string[] }) {
  const img = "size-full rounded-2xl object-cover shadow-lift ring-1 ring-white/10";
  if (images.length < 3) {
    return <div className="hidden h-[340px] lg:block" aria-hidden="true"><img src={images[0]} alt="" className={img} /></div>;
  }
  return (
    <div className="hidden h-[360px] grid-cols-[1.3fr_1fr] grid-rows-2 gap-3 lg:grid" aria-hidden="true">
      <img src={images[0]} alt="" className={`${img} row-span-2`} />
      <img src={images[1]} alt="" className={img} />
      <img src={images[2]} alt="" className={img} />
    </div>
  );
}

function Actions({ children }: { children: React.ReactNode }) {
  return <div className="flex flex-col gap-3 sm:flex-row [&>*]:w-full sm:[&>*]:w-auto">{children}</div>;
}

/** Danh sách bước đánh số (trang cho doanh nghiệp, nhà cung cấp). */
function StepList({ steps }: { steps: string[] }) {
  return (
    <ol className="grid gap-3">
      {steps.map((s, i) => (
        <li key={i} className={`${CARD} flex items-start gap-4`}>
          <span className="grid size-8 shrink-0 place-items-center rounded-full bg-brand-primary text-[0.9375rem] font-semibold text-brand-primary-foreground" aria-hidden="true">{i + 1}</span>
          <span className="pt-1">{s}</span>
        </li>
      ))}
    </ol>
  );
}

function Cta({ title, to, label }: { title: string; to: string; label: string }) {
  return (
    <section className="py-12">
      <div className={WRAP}>
        <div className="grid items-center gap-4 rounded-3xl bg-brand-primary p-6 md:grid-cols-[1fr_auto] md:p-10">
          <h2 className={`${H2} text-brand-primary-foreground`}>{title}</h2>
          <Button asChild><Link to={to}>{label}</Link></Button>
        </div>
      </div>
    </section>
  );
}

/** Ô tìm nhanh: chuyển sang /suppliers kèm tham số; bộ lọc đầy đủ ở trang tìm kiếm (UC-12 bước 3). */
function QuickSearch() {
  const navigate = useNavigate();
  const form = useForm({ defaultValues: { q: "", province: "", wardId: "" } });
  return (
    <form
      aria-label="Tìm nhanh nhà cung cấp"
      noValidate
      className={`${CARD} mt-8 grid gap-4 md:grid-cols-[2fr_1fr_1fr_auto] md:items-end`}
      onSubmit={form.handleSubmit((v) => {
        const p = new URLSearchParams(Object.entries(v).filter(([, x]) => x.trim()).map(([k, x]) => [k, x.trim()]));
        navigate(`/suppliers${p.size ? `?${p}` : ""}`);
      })}
    >
      <Field>
        <FieldLabel htmlFor="quick-q">Tên nhà cung cấp</FieldLabel>
        <Input id="quick-q" {...form.register("q")} />
      </Field>
      <ProvinceWardFields form={form} />
      <Button type="submit">Tìm</Button>
    </form>
  );
}

/** Khối 4: ba nhà cung cấp đầu tiên theo bộ lọc mặc định; trống hoặc lỗi thì ẩn khối. */
function VerifiedSuppliers() {
  const { data, isPending } = useSupplierSearch(EMPTY_FILTER, false);
  const items = data?.pages[0]?.items.slice(0, 3) ?? [];
  if (!isPending && items.length === 0) return null;
  return (
    <section className="py-12" aria-labelledby="verified-title">
      <div className={WRAP}>
        <div className="mb-6 flex flex-wrap items-end justify-between gap-3">
          <h2 id="verified-title" className={H2}>Nhà cung cấp đã xác minh</h2>
          <Link to="/suppliers" className="font-semibold underline underline-offset-4">Xem tất cả</Link>
        </div>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
          {isPending ? [0, 1, 2].map((i) => <Skeleton key={i} className="h-40 rounded-2xl" />)
            : items.map((c) => <SupplierCardItem key={c.id} card={c} to={`/suppliers/${c.id}`} />)}
        </div>
      </div>
    </section>
  );
}

/** Trang chủ giới thiệu (mục 3): khách mở "/" hoặc ai cũng mở "/home" (quản trị xem lại sau khi sửa). */
export function HomePage() {
  return (
    <PortalLayout>
      {({ home }) => (
        <>
          <Hero title={home.heroTitle} lead={home.heroLead} images={["/images/com-tam.jpg", "/images/canh-chua.jpg", "/images/rau-muong-xao.jpg"]}
            after={<QuickSearch />}>
            <Actions>
              <Button asChild variant="brand"><Link to="/suppliers">Tìm nhà cung cấp</Link></Button>
              <Button asChild variant="brand-secondary"><Link to="/register/company">Đăng ký doanh nghiệp</Link></Button>
            </Actions>
            <p className="mt-4 text-[0.9375rem] text-on-dark-muted">
              Bạn là nhà cung cấp? <Link to="/register/supplier" className="text-white underline underline-offset-4">Đăng ký nhà cung cấp</Link>
            </p>
          </Hero>

          <section className="bg-card py-12" aria-labelledby="how-title">
            <div className={WRAP}>
              <h2 id="how-title" className={`${H2} mb-6`}>Cách nền tảng vận hành</h2>
              <ol className="grid grid-cols-1 gap-4 md:grid-cols-3">
                {home.steps.map((s, i) => (
                  <li key={i} className={`${CARD} transition-shadow hover:shadow-lift`}>
                    <span className="mb-3 grid size-10 place-items-center rounded-xl bg-brand-tint text-[1rem] font-bold text-brand-deep" aria-hidden="true">{i + 1}</span>
                    <h3 className="mb-1 text-[1.0625rem] font-semibold">{s.title}</h3>
                    <p className={SUB}>{s.text}</p>
                  </li>
                ))}
              </ol>
            </div>
          </section>

          <section className="pt-12" aria-labelledby="who-title">
            <div className={WRAP}>
              <div className="rounded-3xl bg-brand-primary p-6 md:p-10">
                <h2 id="who-title" className={`${H2} mb-6 text-brand-primary-foreground`}>Dành cho ai</h2>
                <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
                  {([["Doanh nghiệp", home.company, "/for-companies"], ["Nhân viên", home.employee, null], ["Nhà cung cấp", home.supplier, "/for-suppliers"]] as const)
                    .map(([title, a, to]) => (
                      <div key={title} className="rounded-2xl bg-card p-5">
                        <h3 className="text-[1.0625rem] font-semibold">{title}</h3>
                        <ul className={`${SUB} my-2 list-disc space-y-1 pl-5`}>{a.points.map((p, i) => <li key={i}>{p}</li>)}</ul>
                        {a.note && <p className="text-[0.8125rem] text-muted-foreground">{a.note}</p>}
                        {to && <Link to={to} className="text-[0.9375rem] font-semibold underline underline-offset-4">Tìm hiểu thêm</Link>}
                      </div>
                    ))}
                </div>
              </div>
            </div>
          </section>

          <VerifiedSuppliers />

          {home.faq.length > 0 && (
            <section className="pb-12" aria-labelledby="faq-title">
              <div className={WRAP}>
                <div className="rounded-3xl bg-brand-secondary p-6 md:p-10">
                  <h2 id="faq-title" className={`${H2} mb-6 text-brand-secondary-foreground`}>Câu hỏi thường gặp</h2>
                  <div className="space-y-2">
                    {home.faq.map((f, i) => (
                      <details key={i} className="group rounded-2xl bg-card px-5 shadow-card">
                        <summary className="flex min-h-14 cursor-pointer list-none items-center justify-between gap-3 font-semibold [&::-webkit-details-marker]:hidden">
                          {f.question}
                          <span className="text-xl font-normal group-open:hidden" aria-hidden="true">+</span>
                          <span className="hidden text-xl font-normal group-open:inline" aria-hidden="true">&minus;</span>
                        </summary>
                        <p className={`${SUB} pb-4`}>{f.answer}</p>
                      </details>
                    ))}
                  </div>
                </div>
              </div>
            </section>
          )}
        </>
      )}
    </PortalLayout>
  );
}

/** Dành cho doanh nghiệp (mục 4). */
export function ForCompaniesPage() {
  return (
    <PortalLayout>
      {({ forCompanies: c }) => (
        <>
          <Hero title="Dành cho doanh nghiệp" lead={c.lead} images={["/images/khay-com.jpg"]}>
            <Actions>
              <Button asChild variant="brand"><Link to="/register/company">Đăng ký doanh nghiệp</Link></Button>
              <Button asChild variant="brand-secondary"><Link to="/suppliers">Tìm nhà cung cấp</Link></Button>
            </Actions>
          </Hero>
          <section className="bg-card py-12" aria-labelledby="co-steps">
            <div className={WRAP}>
              <h2 id="co-steps" className={`${H2} mb-6`}>Các bước của doanh nghiệp</h2>
              <StepList steps={c.steps} />
              <div className="mt-6 rounded-2xl bg-background p-5">
                <h3 className="text-[1.0625rem] font-semibold">{c.highlightTitle}</h3>
                <p className={SUB}>{c.highlightText}</p>
              </div>
            </div>
          </section>
          <Cta title={c.ctaTitle} to="/register/company" label="Đăng ký doanh nghiệp" />
        </>
      )}
    </PortalLayout>
  );
}

/** Dành cho nhà cung cấp (mục 5). */
export function ForSuppliersPage() {
  return (
    <PortalLayout>
      {({ forSuppliers: s }) => (
        <>
          <Hero title="Dành cho nhà cung cấp" lead={s.lead} images={["/images/ca-kho-to.jpg"]}>
            <Actions>
              <Button asChild variant="brand"><Link to="/register/supplier">Đăng ký nhà cung cấp</Link></Button>
              <Button asChild variant="brand-secondary"><Link to="/login">Đăng nhập</Link></Button>
            </Actions>
          </Hero>
          <section className="bg-card py-12" aria-labelledby="su-steps">
            <div className={WRAP}>
              <h2 id="su-steps" className={`${H2} mb-6`}>Các bước của nhà cung cấp</h2>
              <StepList steps={s.steps} />
              {s.note && <p className="mt-4 text-[0.8125rem] text-muted-foreground">{s.note}</p>}
            </div>
          </section>
          <Cta title={s.ctaTitle} to="/register/supplier" label="Đăng ký nhà cung cấp" />
        </>
      )}
    </PortalLayout>
  );
}
