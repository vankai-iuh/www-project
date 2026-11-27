import { zodResolver } from "@hookform/resolvers/zod";
import { PlusIcon, TrashIcon } from "@phosphor-icons/react";
import { useState } from "react";
import { useFieldArray, useForm, type FieldPath } from "react-hook-form";
import { ErrorBox } from "@/components/error-box";
import { LeaveGuard } from "@/components/leave-guard";
import { Button } from "@/components/ui/button";
import { Field, FieldDescription, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import type { PortalTexts } from "../api/portal-content";
import { formPath, fromForm, portalSchema, tabOf, toForm, type PortalForm } from "../portal-content-schema";

const INVALID = "Vui lòng kiểm tra lại các trường được đánh dấu.";
const SECTION = "space-y-4 rounded-2xl bg-card p-4 shadow-card md:p-6";
const H2 = "text-[1.0625rem] font-semibold";

type Name = FieldPath<PortalForm>;

/**
 * Biểu mẫu quản trị nội dung trang giới thiệu (design/ui/cong-thong-tin-khach.md mục 10). onSave ném ApiError thì giữ
 * nguyên dữ liệu đã nhập: lỗi theo trường hiện dưới ô, lỗi khác (409 bản cũ) hiện trong khung báo.
 */
export function PortalContentForm({ content, onSave }: { content: PortalTexts; onSave: (c: PortalTexts) => Promise<void> }) {
  const form = useForm<PortalForm>({ resolver: zodResolver(portalSchema), defaultValues: toForm(content) });
  const steps = useFieldArray({ control: form.control, name: "home.steps" });
  const faq = useFieldArray({ control: form.control, name: "home.faq" });
  const [tab, setTab] = useState("home");
  const [problem, setProblem] = useState<string>();
  const { errors, isSubmitting, isDirty } = form.formState;

  const err = (name: Name) => name.split(".").reduce<unknown>((o, k) => (o as Record<string, unknown> | undefined)?.[k], errors) as { message?: string } | undefined;
  const text = (name: Name, label: string, opts: { area?: boolean; hint?: string } = {}) => {
    const e = err(name);
    const C = opts.area ? Textarea : Input;
    return (
      <Field data-invalid={!!e}>
        <FieldLabel htmlFor={name}>{label}</FieldLabel>
        <C id={name} aria-invalid={!!e} {...form.register(name)} />
        {opts.hint && <FieldDescription>{opts.hint}</FieldDescription>}
        {e?.message && <FieldError errors={[{ message: e.message }]} />}
      </Field>
    );
  };
  const audience = (key: "company" | "employee" | "supplier", title: string) => (
    <div className="space-y-3">
      <h3 className="font-semibold">{title}</h3>
      {text(`home.${key}.points`, "Các ý", { area: true, hint: "Mỗi dòng một ý, từ 1 đến 6 ý." })}
      {text(`home.${key}.note`, "Dòng chú thích (không bắt buộc)")}
    </div>
  );

  const submit = form.handleSubmit(
    async (v) => {
      setProblem(undefined);
      try {
        await onSave(fromForm(v));
        form.reset(v);
      } catch (x) {
        const e = x instanceof ApiError ? x : new ApiError(undefined);
        const fields = Object.entries(e.errors);
        fields.forEach(([path, message]) => form.setError(formPath(path) as Name, { message }));
        if (fields.length > 0) setTab(tabOf(formPath(fields[0][0])));
        setProblem(e.message);
      }
    },
    (invalid) => {
      setProblem(INVALID);
      const first = Object.keys(invalid)[0];
      if (first) setTab(tabOf(first));
    },
  );

  return (
    <form noValidate onSubmit={(e) => void submit(e)} className="space-y-4">
      <LeaveGuard dirty={isDirty && !isSubmitting} />
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList className="h-auto w-full flex-wrap justify-start">
          <TabsTrigger value="home">Trang chủ</TabsTrigger>
          <TabsTrigger value="forCompanies">Doanh nghiệp</TabsTrigger>
          <TabsTrigger value="forSuppliers">Nhà cung cấp</TabsTrigger>
          <TabsTrigger value="footer">Chân trang</TabsTrigger>
        </TabsList>

        {/* forceMount: thẻ đang ẩn vẫn giữ ô để lỗi và giá trị không mất khi chuyển thẻ. */}
        <TabsContent value="home" forceMount className="space-y-4 data-[state=inactive]:hidden">
          <section className={SECTION}>
            <h2 className={H2}>Phần mở đầu</h2>
            <FieldGroup>
              {text("home.heroTitle", "Tiêu đề")}
              {text("home.heroLead", "Mô tả", { area: true })}
            </FieldGroup>
          </section>
          <section className={SECTION}>
            <h2 className={H2}>Cách nền tảng vận hành</h2>
            {steps.fields.map((f, i) => (
              <fieldset key={f.id} className="space-y-3 rounded-xl border border-border p-3">
                <div className="flex items-center justify-between gap-2">
                  <legend className="font-semibold">Bước {i + 1}</legend>
                  <Button type="button" variant="ghost" size="sm" disabled={steps.fields.length <= 1} onClick={() => steps.remove(i)}>
                    <TrashIcon aria-hidden="true" />Xóa bước {i + 1}
                  </Button>
                </div>
                {text(`home.steps.${i}.title`, "Tiêu đề bước")}
                {text(`home.steps.${i}.text`, "Mô tả bước", { area: true })}
              </fieldset>
            ))}
            <Button type="button" variant="outline" disabled={steps.fields.length >= 9} onClick={() => steps.append({ title: "", text: "" })}>
              <PlusIcon aria-hidden="true" />Thêm bước
            </Button>
          </section>
          <section className={SECTION}>
            <h2 className={H2}>Dành cho ai</h2>
            {audience("company", "Doanh nghiệp")}
            {audience("employee", "Nhân viên")}
            {audience("supplier", "Nhà cung cấp")}
          </section>
          <section className={SECTION}>
            <h2 className={H2}>Câu hỏi thường gặp</h2>
            {faq.fields.length === 0 && <p className="text-[0.9375rem] text-muted-foreground">Chưa có câu hỏi nào; khối này sẽ ẩn trên trang chủ.</p>}
            {faq.fields.map((f, i) => (
              <fieldset key={f.id} className="space-y-3 rounded-xl border border-border p-3">
                <div className="flex items-center justify-between gap-2">
                  <legend className="font-semibold">Câu hỏi {i + 1}</legend>
                  <Button type="button" variant="ghost" size="sm" onClick={() => faq.remove(i)}><TrashIcon aria-hidden="true" />Xóa câu hỏi {i + 1}</Button>
                </div>
                {text(`home.faq.${i}.question`, "Câu hỏi")}
                {text(`home.faq.${i}.answer`, "Trả lời", { area: true })}
              </fieldset>
            ))}
            <Button type="button" variant="outline" disabled={faq.fields.length >= 20} onClick={() => faq.append({ question: "", answer: "" })}>
              <PlusIcon aria-hidden="true" />Thêm câu hỏi
            </Button>
          </section>
        </TabsContent>

        <TabsContent value="forCompanies" forceMount className="data-[state=inactive]:hidden">
          <section className={SECTION}>
            <FieldGroup>
              {text("forCompanies.lead", "Mô tả phần mở đầu", { area: true })}
              {text("forCompanies.steps", "Các bước", { area: true, hint: "Mỗi dòng một bước, từ 1 đến 12 bước." })}
              {text("forCompanies.highlightTitle", "Tiêu đề khối nổi bật")}
              {text("forCompanies.highlightText", "Nội dung khối nổi bật", { area: true })}
              {text("forCompanies.ctaTitle", "Câu kêu gọi đăng ký")}
            </FieldGroup>
          </section>
        </TabsContent>

        <TabsContent value="forSuppliers" forceMount className="data-[state=inactive]:hidden">
          <section className={SECTION}>
            <FieldGroup>
              {text("forSuppliers.lead", "Mô tả phần mở đầu", { area: true })}
              {text("forSuppliers.steps", "Các bước", { area: true, hint: "Mỗi dòng một bước, từ 1 đến 12 bước." })}
              {text("forSuppliers.note", "Ghi chú dưới các bước (không bắt buộc)")}
              {text("forSuppliers.ctaTitle", "Câu kêu gọi đăng ký")}
            </FieldGroup>
          </section>
        </TabsContent>

        <TabsContent value="footer" forceMount className="data-[state=inactive]:hidden">
          <section className={SECTION}>
            <FieldGroup>
              {text("footer.description", "Câu mô tả nền tảng")}
              {text("footer.bottomNote", "Dòng cuối trang (không bắt buộc)")}
            </FieldGroup>
          </section>
        </TabsContent>
      </Tabs>

      {problem && <ErrorBox message={problem} />}
      <Button type="submit" disabled={isSubmitting} className="w-full md:w-auto">Lưu</Button>
    </form>
  );
}
