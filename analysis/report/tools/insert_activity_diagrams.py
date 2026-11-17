#!/usr/bin/env python3
"""Chèn 26 sơ đồ Activity vào báo cáo mục 3.4, chia theo tác nhân chính.

Ảnh nguồn: design/activity/UC-xx-*.png, vẽ bằng design/activity/tools/gen_vp_activity.py
(ADR-005). Thứ tự tác nhân và use case theo GROUPS của build_uc_section.py (giống mục 3.2.1
và 3.3.2); tên use case lấy từ analysis/uc/uc-specs.md, không ghi mã (WR-51).

Cách dùng (từ thư mục gốc repo):
    python3 analysis/report/tools/insert_activity_diagrams.py \
        "analysis/report/DacTaHeThong - Nhom 14.docx" [file_ra.docx]

Không có file_ra thì ghi đè file vào. Script thay toàn bộ nội dung giữa đề mục 3.4 và đề mục
3.5, ghi đè ảnh cũ, nên chạy lại nhiều lần vẫn cho cùng kết quả. Hình đánh số từ 3.2 (Hình 3.1
là sơ đồ Use Case tổng quát ở mục 3.3.1).
"""
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from build_uc_section import (GROUPS, STY, ensure_numbering, full_name, para, parse_specs,  # noqa: E402
                              replace_body, resolve_styles, run)
from insert_uc_diagram import image_para, png_size  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
ACT = ROOT / "design" / "activity"
HEADING = "3.4. Activity Diagram"
FIRST_FIGURE = 2
REL_TYPE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/image"
DOC_PR_BASE = 990100
MAX_W_CM, MAX_H_CM = 16.0, 20.0   # vùng chữ trang dọc rộng 21 - 3 - 2 cm; chừa chỗ cho tên và chú thích
LEAD = ("Mục này trình bày sơ đồ hoạt động của 26 use case, xếp theo tác nhân chính như danh sách "
        "ở mục 3.2.1. Mỗi sơ đồ vẽ luồng sự kiện chính và các luồng ngoại lệ của đặc tả; luồng "
        "thay thế không vẽ.")
# Danh sách hai cấp in đậm: "1." tác nhân, "1.1." use case; thụt (trái, treo) theo twip.
OUTLINE = ("activity-outline", ["decimal", "decimal"], ["%1.", "%1.%2."], [(360, 360), (1080, 720)], True, None)


def item(text, num, ilvl):
    """Dòng danh sách giữ cùng trang với đoạn sau (keepNext đứng trước numPr theo thứ tự của Word)."""
    return ('<w:p><w:pPr><w:pStyle w:val="%s"/><w:keepNext/><w:numPr><w:ilvl w:val="%d"/>'
            '<w:numId w:val="%d"/></w:numPr></w:pPr>%s</w:p>' % (STY["ListParagraph"], ilvl, num, run(text, True)))


def build(num):
    ucs = parse_specs()
    xml, media, n = [para([run(LEAD)])], [], FIRST_FIGURE
    for actor, codes in GROUPS:
        xml.append(item(full_name(actor), num, 0))
        for code in codes:
            pngs = sorted(ACT.glob("%s-*.png" % code))
            if len(pngs) != 1:
                sys.exit("Cần đúng một ảnh %s-*.png trong %s, có %d" % (code, ACT, len(pngs)))
            data = pngs[0].read_bytes()
            name = full_name(ucs[code][0])
            caption = "Hình 3.%d. Activity Diagram %s" % (n, name)
            uc_no = int(code[3:])
            rel = "rIdActivity%02d" % uc_no
            xml.append(item(name, num, 1))
            xml.append(image_para(*png_size(data), rel_id=rel, doc_pr_id=DOC_PR_BASE + uc_no,
                                  name="activity_%s.png" % code, title="Activity %s" % code, caption=caption,
                                  max_w_cm=MAX_W_CM, max_h_cm=MAX_H_CM))
            xml.append(para([run(caption)], ppr_extra='<w:ind w:firstLine="0"/><w:jc w:val="center"/>'))
            media.append((rel, "media/activity_%s.png" % code, data))
            n += 1
    return "".join(xml), media


def main():
    src = Path(sys.argv[1])
    dst = Path(sys.argv[2]) if len(sys.argv) > 2 else src
    with zipfile.ZipFile(src) as z:
        items = [(i, z.read(i.filename)) for i in z.infolist() if not i.filename.endswith("/")]
    part = {i.filename: d for i, d in items}
    doc = part["word/document.xml"].decode("utf-8")
    rels = part["word/_rels/document.xml.rels"].decode("utf-8")
    types = part["[Content_Types].xml"].decode("utf-8")
    if 'Extension="png"' not in types:
        sys.exit("[Content_Types].xml chưa khai báo png")
    resolve_styles(part["word/styles.xml"].decode("utf-8"))
    numbering, (num,) = ensure_numbering(part["word/numbering.xml"].decode("utf-8"), [OUTLINE])

    xml, media = build(num)
    doc = replace_body(doc, HEADING, "Heading2", ["Heading2", "Heading1"], xml)
    for rel, target, _ in media:
        if 'Id="%s"' % rel not in rels:
            rels = rels.replace("</Relationships>", '<Relationship Id="%s" Type="%s" Target="%s"/>'
                                "</Relationships>" % (rel, REL_TYPE, target))
    new_media = {"word/" + t: d for _, t, d in media}

    tmp = dst.with_suffix(".tmp.docx")
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as z:
        for info, data in items:
            if info.filename in new_media:
                continue
            if info.filename == "word/document.xml":
                data = doc.encode("utf-8")
            elif info.filename == "word/_rels/document.xml.rels":
                data = rels.encode("utf-8")
            elif info.filename == "word/numbering.xml":
                data = numbering.encode("utf-8")
            z.writestr(info, data)
        for name in sorted(new_media):
            z.writestr(name, new_media[name])
    tmp.replace(dst)
    print("Đã chèn %d sơ đồ Activity vào mục 3.4 của %s" % (len(media), dst))


if __name__ == "__main__":
    main()
