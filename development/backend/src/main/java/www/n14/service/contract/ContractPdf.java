package www.n14.service.contract;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import www.n14.dto.contract.ContractDetail;
import www.n14.entity.contract.BillingCycle;

/**
 * BR-18.9: file PDF gồm Phần A và Phần B, không in bảng giá. Mẫu Thymeleaf pdf/contract.html viết dạng XHTML
 * (openhtmltopdf đọc XML), phông Noto Sans nhúng để hiện đủ dấu tiếng Việt (thiết kế đợt 5 mục 8, đề xuất 16).
 */
@Component
@RequiredArgsConstructor
public class ContractPdf {

    private static final String FONT = "Noto Sans";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final Map<String, String> WEEKDAYS = Map.of("MON", "Thứ Hai", "TUE", "Thứ Ba", "WED", "Thứ Tư",
            "THU", "Thứ Năm", "FRI", "Thứ Sáu", "SAT", "Thứ Bảy", "SUN", "Chủ Nhật");
    private static final Map<BillingCycle, String> CYCLES = Map.of(BillingCycle.DAY, "Ngày", BillingCycle.WEEK, "Tuần",
            BillingCycle.MONTH, "Tháng", BillingCycle.QUARTER, "Quý");

    private final TemplateEngine templates;

    public byte[] render(ContractDetail c) {
        Context context = new Context();
        context.setVariable("c", c);
        context.setVariable("startDate", date(c.startDate()));
        context.setVariable("endDate", date(c.endDate()));
        context.setVariable("cycle", c.billingCycle() == null ? "" : CYCLES.get(c.billingCycle()));
        context.setVariable("scopeDays", c.scopes().stream()
                .map(s -> String.join(", ", s.weekdays().stream().map(WEEKDAYS::get).toList())).toList());
        context.setVariable("partB", c.partBText() == null ? List.of() : List.of(c.partBText().split("\\R+")));
        String html = templates.process("pdf/contract", context);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.useFont(() -> getClass().getResourceAsStream("/fonts/NotoSans-Regular.ttf"), FONT, 400,
                    FontStyle.NORMAL, true);
            builder.useFont(() -> getClass().getResourceAsStream("/fonts/NotoSans-Bold.ttf"), FONT, 700,
                    FontStyle.NORMAL, true);
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    private static String date(LocalDate d) {
        return d == null ? "" : DATE.format(d);
    }
}
