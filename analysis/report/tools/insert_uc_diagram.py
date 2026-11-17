#!/usr/bin/env python3
"""Chèn sơ đồ Use Case tổng quát vào báo cáo mục 3.3.1.

Ảnh nguồn: analysis/use-case-diagrams/UC-00-tong-quat-vp.png, xuất từ Visual Paradigm
(ADR-005, cập nhật 15/11/2026). Sửa sơ đồ thì xuất lại PNG từ VP, lưu đè file này rồi
chạy lại script.

Cách dùng (từ thư mục gốc repo):
    python3 analysis/report/tools/insert_uc_diagram.py \
        "analysis/report/DacTaHeThong - Nhom 14.docx" [file_ra.docx]

Không có file_ra thì ghi đè file vào. Sơ đồ vẽ cho khổ A4 ngang nên được đặt trên một
trang ngang riêng: trang này gồm đề mục 3.3, đề mục 3.3.1, đoạn dẫn, hình và chú thích; phần trước
và phần sau vẫn là trang dọc. Script thay toàn bộ nội dung giữa đề mục 3.3.1 và đề mục
3.3.2, và chỉ thêm ngắt section dọc trước đề mục 3.3 nếu chưa có, nên chạy lại nhiều lần
vẫn cho cùng kết quả. Chạy độc lập với build_uc_section.py (hai script sửa hai vùng khác nhau).
"""
import re
import struct
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from build_uc_section import heading, para, resolve_styles, run  # noqa: E402
from xml.sax.saxutils import escape  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
IMAGE = ROOT / "analysis" / "use-case-diagrams" / "UC-00-tong-quat-vp.png"
MEDIA = "media/uc_overview.png"
REL_ID = "rIdUcOverview"
REL_TYPE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/image"
DOC_PR_ID = 990001

H_33 = "3.3. Đặc tả Use Case"
H_331 = "3.3.1. Sơ đồ Use Case tổng quát"
H_332 = "3.3.2. Đặc tả chi tiết Use Case theo Actor"
CAPTION = "Hình 3.1. Sơ đồ Use Case tổng quát"
LEAD = ("Sơ đồ biểu diễn các chức năng của nền tảng, gồm cả một số chức năng dự kiến cho "
        "giai đoạn phát triển sau. Phạm vi đặc tả chi tiết gồm 26 use case trình bày ở mục "
        "3.3.2.")

EMU_PER_CM = 360000
IMG_MAX_H_CM = 11.0          # vùng chữ trang ngang cao 16 cm, còn chỗ cho hai đề mục, đoạn dẫn, chú thích
IMG_MAX_W_CM = 24.7          # vùng chữ trang ngang rộng 29,7 - 3 - 2 cm


def png_size(data):
    """Kích thước điểm ảnh (rộng, cao) đọc từ khối IHDR của file PNG."""
    return struct.unpack(">II", data[16:24])


def para_bounds(doc, pos):
    """Vị trí bắt đầu và kết thúc của đoạn <w:p> chứa vị trí pos."""
    start = max(doc.rfind("<w:p ", 0, pos), doc.rfind("<w:p>", 0, pos))
    end = doc.index("</w:p>", pos) + len("</w:p>")
    return start, end


def heading_para(doc, text, style="Heading3"):
    """Đoạn đề mục có đúng chữ text (bỏ qua dòng mục lục, xem build_uc_section.find_heading)."""
    return heading(doc, ">%s<" % text, style)


def image_para(src_w, src_h, rel_id=REL_ID, doc_pr_id=DOC_PR_ID, name="uc_overview.png", title="UC overview", caption=CAPTION,
               max_w_cm=IMG_MAX_W_CM, max_h_cm=IMG_MAX_H_CM):
    """Đoạn ảnh căn giữa, giữ tỉ lệ, vừa khung max_w_cm x max_h_cm; giữ cùng trang với đoạn sau."""
    h_cm = min(max_h_cm, max_w_cm * src_h / src_w)
    cy = int(h_cm * EMU_PER_CM)
    cx = int(cy * src_w / src_h)
    drawing = (
        '<w:drawing><wp:inline distT="0" distB="0" distL="0" distR="0">'
        '<wp:extent cx="%(cx)d" cy="%(cy)d"/><wp:effectExtent l="0" t="0" r="0" b="0"/>'
        '<wp:docPr id="%(id)d" name="%(title)s" descr="%(caption)s"/>'
        '<wp:cNvGraphicFramePr><a:graphicFrameLocks '
        'xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" noChangeAspect="1"/>'
        '</wp:cNvGraphicFramePr>'
        '<a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">'
        '<a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">'
        '<pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">'
        '<pic:nvPicPr><pic:cNvPr id="%(id)d" name="%(name)s"/><pic:cNvPicPr/></pic:nvPicPr>'
        '<pic:blipFill><a:blip r:embed="%(rel)s"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>'
        '<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="%(cx)d" cy="%(cy)d"/></a:xfrm>'
        '<a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr>'
        '</pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing>'
    ) % dict(cx=cx, cy=cy, id=doc_pr_id, rel=rel_id, name=name, title=title, caption=escape(caption, {'"': "&quot;"}))
    return ('<w:p><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="0" w:line="240" '
            'w:lineRule="auto"/><w:ind w:firstLine="0"/><w:jc w:val="center"/></w:pPr>'
            '<w:r>%s</w:r></w:p>' % drawing)


def main():
    src = Path(sys.argv[1])
    dst = Path(sys.argv[2]) if len(sys.argv) > 2 else src
    if not IMAGE.exists():
        sys.exit("Chưa có ảnh %s; xuất sơ đồ từ Visual Paradigm trước." % IMAGE)
    image = IMAGE.read_bytes()
    with zipfile.ZipFile(src) as z:
        items = [(i, z.read(i.filename)) for i in z.infolist() if not i.filename.endswith("/")]
    part = {i.filename: d for i, d in items}
    doc = part["word/document.xml"].decode("utf-8")
    rels = part["word/_rels/document.xml.rels"].decode("utf-8")
    resolve_styles(part["word/styles.xml"].decode("utf-8"))

    body_sect = re.findall(r"<w:sectPr>.*?</w:sectPr>", doc, re.S)[-1]
    portrait = body_sect
    landscape = re.sub(r'<w:pgSz w:w="(\d+)" w:h="(\d+)"/>',
                       lambda m: '<w:pgSz w:w="%s" w:h="%s" w:orient="landscape"/>'
                       % (m.group(2), m.group(1)), body_sect)

    # Vùng giữa đề mục 3.3.1 và 3.3.2: đoạn dẫn, hình và chú thích (chú thích kết thúc section ngang).
    _, a = heading_para(doc, H_331)
    b, _ = heading_para(doc, H_332)
    caption = para([run(CAPTION)], ppr_extra='<w:ind w:firstLine="0"/><w:jc w:val="center"/>%s'
                   % landscape)
    doc = doc[:a] + para([run(LEAD)]) + image_para(*png_size(image)) + caption + doc[b:]

    # Ngắt section dọc ở đoạn ngay trước đề mục 3.3 (chỉ thêm một lần).
    h, _ = heading_para(doc, H_33, "Heading2")
    p, q = para_bounds(doc, h - 1)
    prev = doc[p:q]
    if "<w:sectPr" not in prev:
        if "</w:pPr>" in prev:
            prev = prev.replace("</w:pPr>", portrait + "</w:pPr>", 1)
        else:
            prev = re.sub(r"^(<w:p[^>]*>)", r"\1<w:pPr>%s</w:pPr>" % portrait, prev)
        doc = doc[:p] + prev + doc[q:]

    if REL_ID not in rels:
        rels = rels.replace("</Relationships>", '<Relationship Id="%s" Type="%s" Target="%s"/>'
                            "</Relationships>" % (REL_ID, REL_TYPE, MEDIA))

    tmp = dst.with_suffix(".tmp.docx")
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as z:
        for info, data in items:
            if info.filename == "word/document.xml":
                data = doc.encode("utf-8")
            elif info.filename == "word/_rels/document.xml.rels":
                data = rels.encode("utf-8")
            elif info.filename == "word/" + MEDIA:
                continue
            z.writestr(info, data)
        z.writestr("word/" + MEDIA, image)
    tmp.replace(dst)
    print("Đã chèn sơ đồ Use Case tổng quát vào mục 3.3.1 của %s" % dst)


if __name__ == "__main__":
    main()
