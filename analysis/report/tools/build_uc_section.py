#!/usr/bin/env python3
"""Chép danh sách và đặc tả 26 UC giai đoạn 1 từ analysis/uc/uc-specs.md vào báo cáo mục 3.2.1 và 3.3.2.

Chương 1 (Tổng quan đề tài): toàn bộ nội dung giữa đề mục CHƯƠNG 1 và CHƯƠNG 2, kể cả đề
mục 1.n, sinh từ analysis/overview.md.
Mục 3.1 (Khảo sát nghiệp vụ): mục 1 đến 14 của analysis/scenario-narrative.md, mỗi mục một
đề mục 3.1.n; mục giai đoạn 2 nằm ở chương 5 nên không chép.
Mục 3.2.1 (Yêu cầu chức năng): lời dẫn và danh sách use case theo tác nhân.
Mục 3.3.2 (Đặc tả chi tiết Use Case theo Actor): đặc tả từng UC.
Trang "DANH MỤC CHỮ VIẾT TẮT" trước CHƯƠNG 1: bảng các từ viết tắt có trong file (WR-53).

Cách dùng (từ thư mục gốc repo):
    python3 analysis/report/tools/build_uc_section.py \
        "analysis/report/DacTaHeThong - Nhom 14.docx" [file_ra.docx]

Không có file_ra thì ghi đè file vào. Script chỉ thay Chương 1 và nội dung nằm dưới các đề
mục 3.1, 3.2.1 và 3.3.2 (tới đề mục kế tiếp), các đề mục này giữ nguyên, nên chạy lại nhiều lần vẫn cho
cùng kết quả. Định dạng theo file chuẩn (CLAUDE.md, mục Văn phong và
định dạng tài liệu) và quy tắc viết analysis/uc/writing-rules.md.

Theo writing-rules.md mục 4 (WR-51, WR-52), báo cáo không chứa: dòng Module/Liên quan
đầu mỗi UC, mã dẫn chiếu nội bộ (BR, Q, G, S, ADR, NFR, FR…), đường dẫn file, ghi chú lịch
sử, quy tắc "Không còn áp dụng", mã use case UC-xx. Dẫn chiếu tới use case khác trong câu
được viết lại bằng tên use case; dẫn chiếu trong ngoặc được bỏ.
"""
import re
import sys
import zipfile
from pathlib import Path
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parents[3]
SPECS = ROOT / "analysis" / "uc" / "uc-specs.md"
NARRATIVE = ROOT / "analysis" / "scenario-narrative.md"
OVERVIEW = ROOT / "analysis" / "overview.md"
SCENARIO_HEADING = "3.1. Khảo sát nghiệp vụ"
SCENARIO_LAST = 14  # mục 15 (giai đoạn 2) thuộc chương 5, Hướng phát triển

# Nhóm UC theo tác nhân chính (tên tác nhân theo sơ đồ Use Case tổng quát).
GROUPS = [
    ("Khách", ["UC-01", "UC-02", "UC-12"]),
    ("Người dùng", ["UC-03", "UC-41"]),
    ("Admin doanh nghiệp", ["UC-13", "UC-17", "UC-19", "UC-04", "UC-38", "UC-21"]),
    ("Nhân viên doanh nghiệp", ["UC-32"]),
    ("Nhà cung cấp", ["UC-11", "UC-25", "UC-28", "UC-14", "UC-16", "UC-18", "UC-26",
             "UC-27", "UC-29", "UC-37", "UC-22"]),
    ("Quản trị nền tảng", ["UC-06", "UC-42"]),
    ("Bộ hẹn giờ", ["UC-34"]),
]

INTRO = ("Hệ thống gồm 26 use case, phân nhóm theo tác nhân chính: khách, người dùng đã đăng "
         "nhập, admin doanh nghiệp, nhân viên doanh nghiệp, nhà cung cấp, quản trị nền tảng và bộ hẹn giờ. Use case có nhiều tác nhân được xếp vào nhóm "
         "của tác nhân chính; đặc tả chi tiết của từng use case nằm ở mục 3.3.2.")
FUNC_HEADING = "3.2.1. Yêu cầu chức năng"
DETAIL_HEADING = "3.3.2. Đặc tả chi tiết Use Case theo Actor"

# Danh mục chữ viết tắt (WR-53): chỉ đưa vào bảng từ có trong file, xếp theo ABC.
ABBR_TITLE = "DANH MỤC CHỮ VIẾT TẮT"
ABBR_GRID = [2268, 6796]
ABBREVIATIONS = [
    ("ERD", r"\bERD\b", "Entity Relationship Diagram, sơ đồ thực thể liên kết"),
    ("ISO", r"\bISO\b", "International Organization for Standardization, Tổ chức Tiêu chuẩn hóa Quốc tế"),
    ("JPG", r"\bJPG\b", "Định dạng ảnh JPEG (Joint Photographic Experts Group)"),
    ("MB", r"\bMB\b", "Megabyte, đơn vị dung lượng tệp"),
    ("NCC", r"\bNCC\b", "Nhà cung cấp suất ăn công nghiệp"),
    ("PDF", r"\bPDF\b", "Portable Document Format, định dạng tài liệu"),
    ("PNG", r"\bPNG\b", "Portable Network Graphics, định dạng ảnh"),
    ("QR", r"\bQR\b", "Quick Response, mã vạch hai chiều"),
    ("SaaS", r"\b(?:SaaS|SAAS)\b", "Software as a Service, phần mềm cung cấp dưới dạng dịch vụ"),
    ("TNHH", r"\bTNHH\b", "Trách nhiệm hữu hạn"),
    ("TP.HCM", r"TP\.\s?HCM", "Thành phố Hồ Chí Minh"),
    ("VAT", r"\bVAT\b", "Value Added Tax, thuế giá trị gia tăng"),
    ("WWW", r"\bWWW\b", "World Wide Web"),
]
# Chú thích ở lần dùng đầu trong thân báo cáo (WR-53): (chuỗi gốc, chuỗi thay), chỉ thay lần đầu.
# NCC, SaaS, TNHH, PDF, VAT đã chú thích trong nguồn (overview.md cho Chương 1, scenario-narrative.md).
FIRST_USE = [
    ("tối đa 5 MB, loại PDF, JPG hoặc PNG",
     "tối đa 5 megabyte (MB), loại PDF, Joint Photographic Experts Group (JPG) hoặc "
     "Portable Network Graphics (PNG)"),
    ("Mã QR", "Mã Quick Response (QR)"),
    ("theo ISO 8601", "theo tiêu chuẩn ISO 8601 của Tổ chức Tiêu chuẩn hóa Quốc tế (ISO)"),
]

# Câu dẫn chiếu bằng mã cần viết lại thành nội dung khi đưa vào báo cáo (WR-51).
REPORT_SUBS = [
    ("(kỳ cuối của hợp đồng xem BR-22.10)", "(kỳ cuối của hợp đồng theo quy tắc bảng kê cuối)"),
    ("được hệ thống tự lấp theo BR-29.9.", "được hệ thống tự lấp bằng món mặc định của thực đơn phục vụ."),
    (" như kịch bản GĐ2.", "."),
    ("phiếu tổng hợp UC-35", "phiếu tổng hợp sản xuất"),
    # Từ ít dùng viết đủ (WR-53).
    ("an toàn thực phẩm (ATTP)", "an toàn thực phẩm"),
    ("giấy ATTP", "giấy chứng nhận an toàn thực phẩm"),
    ("ATTP", "an toàn thực phẩm"),
    ("mã NV", "mã nhân viên"),
    ("Mã NV", "Mã nhân viên"),
]
CODE = r"(?:BR|Q|G|S|ADR|NFR|FR|DS|WR|KT|UC)-\d+(?:\.\d+)?"
UC_NAMES = {}  # mã UC -> tên, điền trong parse_specs()
DROP_ITEM = re.compile(
    r"^(?:%s(?:\s+đến\s+%s)?|sửa bởi %s|cập nhật \d{2}/\d{2}/\d{4}|xem .*(?:analysis/|\.md|GĐ\d).*)$"
    % (CODE, CODE, CODE))

# Mã style và mã danh sách đánh số được tra theo tên trong styles.xml / numbering.xml lúc chạy,
# vì Word và WPS Office đặt lại các mã này mỗi lần lưu file (main()).
STY = {}         # tên style trong script -> styleId thực tế
NUM_ACTOR = None  # a), b), c)…
NUM_UC = None     # 1., 2., 3.…
NUM_BULLET = None  # dấu chấm tròn
STYLE_NAMES = {"NoSpacing": "No Spacing", "ListParagraph": "List Paragraph", "Heading1": "heading 1",
               "Heading2": "heading 2", "Heading3": "heading 3"}
# (tên abstractNum, định dạng, chữ hiển thị, thụt trái, đậm, phông)
NUM_DEFS = [
    ("ucspec-actor", "lowerLetter", "%1)", 1400, True, None),
    ("ucspec-item", "decimal", "%1.", 1760, True, None),
    ("ucspec-bullet", "bullet", "\uf0b7", 1080, False, "Symbol"),
]

TABLE_W = 9064
SPEC_GRID = [2268, 2264, 4532]
STATE_GRID = [3400, 5664]
GRAY = "B7B7B7"

# ---------------------------------------------------------------- văn bản


def clean(s):
    """Bỏ cú pháp Markdown và mã giả định G-xx; đổi ngoặc kép thẳng thành ngoặc kép cong."""
    s = re.sub(r"\s*\((G-\d{2}(,\s*G-\d{2})*)\)", "", s)
    s = re.sub(r",\s*G-\d{2}", "", s)
    s = re.sub(r"\(G-\d{2},\s*", "(", s)
    s = s.replace("**", "").replace("`", "").replace("\\*", "*")
    out, open_q = [], True
    for ch in s:
        if ch == '"':
            out.append("“" if open_q else "”")
            open_q = not open_q
        else:
            out.append(ch)
    return report_text(re.sub(r"[ \t]+", " ", "".join(out)).strip())


def _strip_paren(m):
    """Bỏ các mục là mã nội bộ trong một cặp ngoặc; ngoặc rỗng thì bỏ cả ngoặc."""
    parts = re.split(r"(\s*[,;]\s*)", m.group(1))
    items = [(parts[i - 1] if i else "", parts[i]) for i in range(0, len(parts), 2)]
    kept = [(sep, it) for sep, it in items if not DROP_ITEM.match(it.strip())]
    if not kept:
        return ""
    text = kept[0][1] + "".join(sep + it for sep, it in kept[1:])
    return " (%s)" % text


def report_text(s):
    """Áp WR-51: bỏ mã dẫn chiếu nội bộ, kể cả mã UC-xx."""
    for a, b in REPORT_SUBS:
        s = s.replace(a, b)
    s = re.sub(r"\bvd\b", "ví dụ", s)  # WR-53: không viết tắt "ví dụ"
    s = re.sub(r"^BR-\d+\.\d+:\s*", "", s)
    s = re.sub(r"\s*\(([^()]*)\)", lambda m: _strip_paren(m) if re.search(CODE, m.group(1))
               or "analysis/" in m.group(1) else m.group(0), s)
    s = re.sub(r"\bUC-(\d{2})\b", lambda m: "use case “%s”" % UC_NAMES[m.group(0)]
               if m.group(0) in UC_NAMES else m.group(0), s)
    if re.search(r"\b" + CODE + r"|\bNV\b|ATTP|\bKCN\b|\bHR\b|→", s) or "analysis/" in s or "GĐ" in s:
        raise SystemExit("Còn mã nội bộ chưa xử lý: " + s[:120])
    return re.sub(r" +([.,;:])", r"\1", s).strip()


# ---------------------------------------------------------------- XML


def run(text, bold=False):
    b = "<w:b/><w:bCs/>" if bold else ""
    return ('<w:r><w:rPr><w:rFonts w:cs="Times New Roman"/>%s</w:rPr>'
            '<w:t xml:space="preserve">%s</w:t></w:r>' % (b, escape(text)))


def para(runs, style=None, num=None, ppr_extra="", ilvl=0):
    ppr = ""
    if style:
        ppr += '<w:pStyle w:val="%s"/>' % STY.get(style, style)
    if num is not None:
        ppr += '<w:numPr><w:ilvl w:val="%d"/><w:numId w:val="%d"/></w:numPr>' % (ilvl, num)
    ppr += ppr_extra
    return "<w:p><w:pPr>%s</w:pPr>%s</w:p>" % (ppr, "".join(runs))


def cell(texts, width, span=1, bold=False, fill=None):
    borders = "".join('<w:%s w:val="single" w:sz="4" w:space="0" w:color="000000"/>' % side
                      for side in ("top", "left", "bottom", "right"))
    tcpr = '<w:tcW w:w="%d" w:type="dxa"/>' % width
    if span > 1:
        tcpr += '<w:gridSpan w:val="%d"/>' % span
    tcpr += "<w:tcBorders>%s</w:tcBorders>" % borders
    if fill:
        tcpr += '<w:shd w:val="clear" w:color="auto" w:fill="%s"/>' % fill
    tcpr += ('<w:tcMar><w:top w:w="0" w:type="dxa"/><w:left w:w="108" w:type="dxa"/>'
             '<w:bottom w:w="0" w:type="dxa"/><w:right w:w="108" w:type="dxa"/></w:tcMar>')
    paras = "".join(para([run(t, bold)] if t else [], "NoSpacing") for t in (texts or [""]))
    return "<w:tc><w:tcPr>%s</w:tcPr>%s</w:tc>" % (tcpr, paras)


def table(grid, rows):
    tblpr = ('<w:tblPr><w:tblW w:w="%d" w:type="dxa"/><w:jc w:val="center"/>'
             '<w:tblLayout w:type="fixed"/>'
             '<w:tblLook w:val="04A0" w:firstRow="1" w:lastRow="0" w:firstColumn="1" '
             'w:lastColumn="0" w:noHBand="0" w:noVBand="1"/></w:tblPr>' % sum(grid))
    g = "<w:tblGrid>%s</w:tblGrid>" % "".join('<w:gridCol w:w="%d"/>' % w for w in grid)
    return "<w:tbl>%s%s%s</w:tbl>" % (tblpr, g, "".join("<w:tr>%s</w:tr>" % r for r in rows))


def split_cells(line):
    return [c.strip() for c in line.strip()[1:-1].split("|")]


def lines_of(cell_text):
    return [clean(p) for p in cell_text.split("<br>") if clean(p)]


def spec_table(md_rows):
    rows = []
    full = sum(SPEC_GRID)
    half = SPEC_GRID[0] + SPEC_GRID[1]
    for line in md_rows:
        if re.match(r"^\|\s*-{3}", line):
            continue
        a, b = split_cells(line)
        if a.startswith("Use case:"):
            name = clean(re.sub(r"^\s*UC-\d{2}\s+", "", a[len("Use case:"):]))
            # Ô trống rồi thay đoạn rỗng bằng tiêu đề; dùng para() để mã style khớp
            # với mã đã tra theo tên (file lưu bằng WPS đổi mã style "NoSpacing").
            rows.append(cell([], full, 3).replace(
                para([], "NoSpacing"),
                para([run("Use case: ", True), run(name)], "NoSpacing")))
        elif a.startswith("**Luồng sự kiện"):
            rows.append(cell([clean(a)], full, 3, fill=GRAY))
        elif re.match(r"^\*\*[^*]+:\*\*$", a):            # Mô tả:, Actor:, …
            rows.append(cell([clean(a)], SPEC_GRID[0]) +
                        cell(lines_of(b), half - SPEC_GRID[0] + SPEC_GRID[2], 2))
        elif a.startswith("**") and b.startswith("**"):     # cột tác nhân / Hệ thống
            rows.append(cell([full_name(clean(a))], half, 2, bold=True) +
                        cell([clean(b)], SPEC_GRID[2], bold=True))
        else:
            rows.append(cell(lines_of(a), half, 2) + cell(lines_of(b), SPEC_GRID[2]))
    return table(SPEC_GRID, rows)


def state_table(md_rows):
    rows = []
    for i, line in enumerate(r for r in md_rows if not re.match(r"^\|\s*-{3}", r)):
        a, b = split_cells(line)
        if i == 0:
            rows.append(cell([clean(a)], STATE_GRID[0], bold=True, fill=GRAY) +
                        cell([clean(b)], STATE_GRID[1], bold=True, fill=GRAY))
        else:
            rows.append(cell(lines_of(a), STATE_GRID[0]) + cell(lines_of(b), STATE_GRID[1]))
    return table(STATE_GRID, rows)


SPACER = para([], "NoSpacing")


def label(text):
    return para([run(full_name(text), True)])


def full_name(text):
    """Đề mục, nhãn và tên tác nhân không viết tắt (WR-53): NCC viết thành nhà cung cấp."""
    text = re.sub(r"\bAdmin NCC\b", "Admin nhà cung cấp", text)
    text = re.sub(r"\bNCC\b", "nhà cung cấp", text)
    return text[:1].upper() + text[1:] if text.startswith("nhà cung cấp") else text


# ---------------------------------------------------------------- đọc uc-specs.md


def parse_specs():
    text = SPECS.read_text(encoding="utf-8")
    body = text[text.index("## 3. Đặc tả chi tiết"):]
    ucs = {}
    blocks = [b.split("\n") for b in re.split(r"(?m)^#### ", body)[1:]]
    for lines in blocks:
        m = re.match(r"(UC-\d{2}) (.+)", lines[0])
        UC_NAMES[m.group(1)] = m.group(2).strip()
    for lines in blocks:
        m = re.match(r"(UC-\d{2}) (.+)", lines[0])
        ucs[m.group(1)] = (clean(m.group(2)), lines[1:])
    return ucs


def render_uc(code, name, lines, warn):
    out = [para([run(full_name(name), True)], "ListParagraph", NUM_UC)]
    i, n = 0, len(lines)
    while i < n:
        ln = lines[i]
        if not ln.strip() or ln.startswith(">") or ln.startswith("### "):
            i += 1
            continue
        if ln.startswith("**Quy trình") or ln.startswith("**Quy tắc nghiệp vụ"):
            out.append(label(clean(ln) + ":"))
            i += 1
            while i < n and (not lines[i].strip() or lines[i].startswith("- ")):
                item = lines[i][2:] if lines[i].startswith("- ") else ""
                if item and not re.match(r"BR-\d+\.\d+: Không còn áp dụng", item):
                    out.append(para([run(clean(item))], "ListParagraph", NUM_BULLET))
                i += 1
            continue
        if ln.startswith("**Đặc tả use case") or ln.startswith("**Các trạng thái"):
            is_spec = ln.startswith("**Đặc tả")
            title = clean(ln).replace("( ", "(")
            title = re.sub(r"\s*\(\s*\)", "", title)
            out.append(label(title + ":"))
            i += 1
            while i < n and not lines[i].startswith("|"):
                i += 1
            rows = []
            while i < n and lines[i].startswith("|"):
                rows.append(lines[i])
                i += 1
            out.append(spec_table(rows) if is_spec else state_table(rows))
            out.append(SPACER)
            continue
        out.append(para([run(clean(ln))]))
        warn.append("%s: đoạn văn thường: %s" % (code, ln[:60]))
        i += 1
    return out


def build_section():
    ucs = parse_specs()
    listed = [c for _, codes in GROUPS for c in codes]
    missing = sorted(set(ucs) - set(listed))
    extra = sorted(set(listed) - set(ucs))
    if missing or extra or len(listed) != len(set(listed)):
        sys.exit("Nhóm tác nhân không khớp uc-specs.md: thiếu %s, thừa %s" % (missing, extra))
    warn = []
    # 3.2.1: lời dẫn và danh sách use case theo tác nhân chính.
    funcs = [para([run(INTRO)])]
    for actor, codes in GROUPS:
        funcs.append(label(actor + ":"))
        for code in codes:
            funcs.append(para([run(full_name(ucs[code][0]))], "ListParagraph", NUM_BULLET))
    # 3.3.2: đặc tả chi tiết, cùng thứ tự với danh sách ở 3.2.1.
    xml = []
    for actor, codes in GROUPS:
        xml.append(para([run(actor, True)], "ListParagraph", NUM_ACTOR))
        for code in codes:
            name, lines = ucs[code]
            xml.extend(render_uc(code, name, lines, warn))
    for w in warn:
        print("Ghi chú:", w)
    return "".join(funcs), "".join(xml), len(listed)


def scenario_section():
    """Mục 3.1: mục 1..SCENARIO_LAST của bản văn xuôi, mỗi mục một đề mục Heading 3."""
    text = NARRATIVE.read_text(encoding="utf-8").split("\n---")[1]  # bỏ ghi chú đầu và cuối file
    xml, count = [], 0
    for block in re.split(r"(?m)^## ", text)[1:]:
        head, *lines = block.split("\n")
        num, title = re.match(r"(\d+)\. (.+)", head).groups()
        if int(num) > SCENARIO_LAST:
            break
        count += 1
        xml.append(para([run("3.1.%s. %s" % (num, clean(title)))], "Heading3"))
        for ln in lines:
            if not ln.strip():
                continue
            body = clean(re.sub(r"(?<!\*)\*([^*]+)\*(?!\*)", r"\1", ln.removeprefix("- ")))
            xml.append(para([run(body)], "ListParagraph", NUM_BULLET) if ln.startswith("- ")
                       else para([run(body)]))
    return "".join(xml), count


def overview_section():
    """Chương 1: ## thành đề mục 1.n (Heading 2), ### thành nhãn, - thành gạch đầu dòng."""
    text = OVERVIEW.read_text(encoding="utf-8")
    xml = []
    for ln in text[text.index("\n## "):].splitlines():  # bỏ tiêu đề và ghi chú đầu file
        if not ln.strip():
            continue
        if ln.startswith("## "):
            xml.append(para([run(clean(ln[3:]))], "Heading2"))
        elif ln.startswith("### "):
            xml.append(label(clean(ln[4:])))
        elif ln.startswith("- "):
            xml.append(para([run(clean(ln[2:]))], "ListParagraph", NUM_BULLET))
        else:
            xml.append(para([run(clean(ln))]))
    return "".join(xml)


def replace_chapter1(doc, xml):
    """Thay toàn bộ nội dung giữa đề mục CHƯƠNG 1 và CHƯƠNG 2, kể cả các đề mục 1.n."""
    _, a = heading(doc, "CHƯƠNG 1", "Heading1")
    b, _ = heading(doc, "CHƯƠNG 2", "Heading1")
    return doc[:a] + xml + doc[b:]


def annotate_first(doc):
    """Chú thích từ viết tắt ở lần dùng đầu trong thân báo cáo (FIRST_USE)."""
    body = heading(doc, "CHƯƠNG 1", "Heading1")[0]
    for old, new in FIRST_USE:
        pos = doc.find(escape(old), body)
        if pos < 0:
            sys.exit("Không tìm thấy chỗ dùng đầu: " + old)
        doc = doc[:pos] + escape(new) + doc[pos + len(escape(old)):]
    return doc


# ---------------------------------------------------------------- ghi docx


def resolve_styles(styles_xml):
    found = {name.lower(): sid for sid, name in re.findall(
        r'<w:style [^>]*w:styleId="([^"]+)"[^>]*>\s*<w:name w:val="([^"]+)"', styles_xml)}
    for key, name in STYLE_NAMES.items():
        STY[key] = found[name.lower()]


def ensure_numbering(num_xml, defs=NUM_DEFS):
    """Thêm (nếu chưa có) các kiểu danh sách trong defs (mặc định ba kiểu của mục đặc tả UC);
    trả về numbering.xml và numId. Định dạng, chữ và thụt trái là chuỗi/số cho danh sách một cấp,
    hoặc ba danh sách cùng độ dài cho danh sách nhiều cấp (mỗi phần tử một cấp; thụt là cặp (trái, treo))."""
    ids = []
    for name, fmt, text, left, bold, font in defs:
        m = re.search(r'<w:abstractNum [^>]*w:abstractNumId="(\d+)"[^>]*>(?:(?!</w:abstractNum>).)*'
                      r'<w:name w:val="%s"/>' % name, num_xml, flags=re.S)
        if m:
            aid = m.group(1)
        else:
            aid = str(max(map(int, re.findall(r'w:abstractNumId="(\d+)"', num_xml) or [0])) + 1)
            rpr = ""
            if font:
                rpr += '<w:rFonts w:ascii="%s" w:hAnsi="%s" w:hint="default"/>' % (font, font)
            if bold:
                rpr += "<w:b/><w:bCs/>"
            levels = (list(zip(fmt, text, left)) if isinstance(fmt, (list, tuple))
                      else [(fmt, text, (left, 360))])
            lvls = "".join('<w:lvl w:ilvl="%d"><w:start w:val="1"/>'
                           '<w:numFmt w:val="%s"/><w:lvlText w:val="%s"/><w:lvlJc w:val="left"/>'
                           '<w:pPr><w:ind w:left="%d" w:hanging="%d"/></w:pPr><w:rPr>%s</w:rPr>'
                           '</w:lvl>' % (i, f, t, l, h, rpr)
                           for i, (f, t, (l, h)) in enumerate(levels))
            absn = ('<w:abstractNum w:abstractNumId="%s"><w:multiLevelType w:val="%s"/>'
                    '<w:name w:val="%s"/>%s</w:abstractNum>'
                    % (aid, "singleLevel" if len(levels) == 1 else "multilevel", name, lvls))
            pos = num_xml.find("<w:num ")
            pos = pos if pos >= 0 else num_xml.index("</w:numbering>")
            num_xml = num_xml[:pos] + absn + num_xml[pos:]
        m = re.search(r'<w:num w:numId="(\d+)"[^>]*>\s*<w:abstractNumId w:val="%s"/>' % aid, num_xml)
        if m:
            nid = m.group(1)
        else:
            nid = str(max(map(int, re.findall(r'<w:num w:numId="(\d+)"', num_xml) or [0])) + 1)
            num = '<w:num w:numId="%s"><w:abstractNumId w:val="%s"/></w:num>' % (nid, aid)
            pos = num_xml.find("<w:numIdMacAtCleanup")
            pos = pos if pos >= 0 else num_xml.index("</w:numbering>")
            num_xml = num_xml[:pos] + num + num_xml[pos:]
        ids.append(int(nid))
    return num_xml, ids


def _para_start(doc, pos):
    return max(doc.rfind("<w:p ", 0, pos), doc.rfind("<w:p>", 0, pos))


def find_heading(doc, text, style):
    """(đầu, cuối) của đoạn đề mục chứa text có style; bỏ qua chỗ khớp ở mục lục hay đoạn
    thường, vì mục lục chép nguyên chữ đề mục và nằm trước thân báo cáo. None nếu không có."""
    tag = '<w:pStyle w:val="%s"/>' % STY[style]
    for m in re.finditer(re.escape(text), doc):
        p = _para_start(doc, m.start())
        if tag in doc[p:m.start()]:
            return p, doc.index("</w:p>", m.start()) + len("</w:p>")
    return None


def heading(doc, text, style):
    return find_heading(doc, text, style) or sys.exit("Không tìm thấy đề mục %s: %s" % (style, text))


def replace_body(doc, title, style, stops, xml):
    """Thay nội dung từ sau đề mục title tới đề mục kế tiếp có style trong stops."""
    _, start = heading(doc, ">%s<" % title, style)
    a = min(x for x in (doc.find('<w:pStyle w:val="%s"/>' % STY[s], start) for s in stops) if x >= 0)
    return doc[:start] + xml + doc[_para_start(doc, a):]


def abbreviation_page(doc):
    """Đặt (hoặc thay) trang Danh mục chữ viết tắt ngay trước đề mục CHƯƠNG 1."""
    ch1 = heading(doc, "CHƯƠNG 1", "Heading1")[0]
    old = find_heading(doc, ABBR_TITLE, "Heading1")
    start = old[0] if old and old[0] < ch1 else ch1
    rest = doc[:start] + doc[ch1:]
    text = re.sub(r"<[^>]+>", " ", re.sub(r"</w:p>", "\n", rest))
    used = [(a, m) for a, pat, m in ABBREVIATIONS if re.search(pat, text)]
    rows = [cell(["Chữ viết tắt"], ABBR_GRID[0], bold=True, fill=GRAY) +
            cell(["Ý nghĩa"], ABBR_GRID[1], bold=True, fill=GRAY)]
    rows += [cell([a], ABBR_GRID[0]) + cell([m], ABBR_GRID[1]) for a, m in used]
    title = para([run(ABBR_TITLE)], "Heading1",
                 ppr_extra='<w:pageBreakBefore/><w:ind w:firstLine="0"/><w:jc w:val="center"/>')
    page = title + table(ABBR_GRID, rows) + SPACER
    doc = doc[:start] + page + doc[ch1:]
    # CHƯƠNG 1 bắt đầu trang mới, sau trang danh mục.
    ch1 = heading(doc, "CHƯƠNG 1", "Heading1")[0]
    head = doc[ch1:doc.index("</w:pPr>", ch1)]
    if "<w:pageBreakBefore/>" not in head:
        pos = doc.index("</w:pStyle>", ch1) if "</w:pStyle>" in head else doc.index("/>", doc.index("<w:pStyle", ch1)) + 2
        doc = doc[:pos] + "<w:pageBreakBefore/>" + doc[pos:]
    print("Danh mục chữ viết tắt:", ", ".join(a for a, _ in used))
    return doc


def main():
    global NUM_ACTOR, NUM_UC, NUM_BULLET
    src = Path(sys.argv[1])
    dst = Path(sys.argv[2]) if len(sys.argv) > 2 else src
    with zipfile.ZipFile(src) as z:
        items = [(i, z.read(i.filename)) for i in z.infolist() if not i.filename.endswith("/")]
    part = {i.filename: d for i, d in items}
    doc = part["word/document.xml"].decode("utf-8")
    resolve_styles(part["word/styles.xml"].decode("utf-8"))
    numbering, (NUM_ACTOR, NUM_UC, NUM_BULLET) = ensure_numbering(
        part["word/numbering.xml"].decode("utf-8"))

    funcs, detail, count = build_section()
    scenario, n_scen = scenario_section()
    doc = replace_body(doc, DETAIL_HEADING, "Heading3", ["Heading2"], detail)  # tới 3.4
    doc = replace_body(doc, FUNC_HEADING, "Heading3", ["Heading2", "Heading3"], funcs)  # tới 3.2.2
    doc = replace_body(doc, SCENARIO_HEADING, "Heading2", ["Heading2"], scenario)  # tới 3.2
    doc = replace_chapter1(doc, overview_section())
    doc = annotate_first(doc)
    doc = abbreviation_page(doc)
    print("Mục 3.1: %d đề mục" % n_scen)

    tmp = dst.with_suffix(".tmp.docx")
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as z:
        for info, data in items:
            if info.filename == "word/document.xml":
                data = doc.encode("utf-8")
            elif info.filename == "word/numbering.xml":
                data = numbering.encode("utf-8")
            z.writestr(info, data)
    tmp.replace(dst)
    print("Đã ghi %d UC vào %s" % (count, dst))


if __name__ == "__main__":
    main()
