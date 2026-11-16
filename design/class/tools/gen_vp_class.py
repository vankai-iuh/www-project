#!/usr/bin/env python3
"""Vẽ Class Diagram (DS-04) trong Visual Paradigm từ design/tools/domain_model.py.

Script ghi XML theo định dạng "simple" của chức năng Import XML của VP (design/vp/class.xml), nhập vào
design/vp/class.vpp và xuất design/class/class-*.png (4 sơ đồ theo nhóm nghiệp vụ) qua dòng lệnh của VP
(design/activity/tools/vp.sh). Thuộc tính mặc định của hình Class và của sơ đồ lấy từ project mẫu đi kèm VP
(tools/vp_class_templates.json). Chữ đen, viền đen, nền trắng.

Cách dùng (từ thư mục gốc repo):
    python3 design/class/tools/gen_vp_class.py [--xml-only]
"""
import hashlib
import json
import subprocess
import sys
from pathlib import Path
from xml.sax.saxutils import quoteattr

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "design" / "tools"))
from domain_model import CLASSES, RELATIONS, CLASS_DIAGRAMS  # noqa: E402

TPL = json.loads((Path(__file__).parent / "vp_class_templates.json").read_text(encoding="utf-8"))
XML_OUT = ROOT / "design" / "vp" / "class.xml"
VPP = ROOT / "design" / "vp" / "class.vpp"
OUT_DIR = ROOT / "design" / "class"
VP_SH = ROOT / "design" / "activity" / "tools" / "vp.sh"
WHITE, BLACK = "rgb(255, 255, 255)", "rgb(0, 0, 0)"
CHAR_W, LINE_H = 6.3, 15
GAP_X, GAP_Y, MARGIN = 70, 110, 30
CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_."
STAMP = "2026-11-16T00:00:00.000"


def vid(*parts):
    h = hashlib.sha1("|".join(("class",) + parts).encode()).digest()
    return "".join(CHARS[b % len(CHARS)] for b in h[:16])


def attrs(d):
    return " ".join("%s=%s" % (k, quoteattr(str(v))) for k, v in d.items())


def model_base(i, name, extra=None):
    a = dict(BacklogActivityId="0", Documentation_plain="", Id=i, Name=name, PmAuthor="Nhom14",
             PmCreateDateTime=STAMP, PmLastModified=STAMP, QualityReason_IsNull="true", QualityScore="-1",
             UserIDLastNumericValue="0", UserID_IsNull="true")
    a.update(extra or {})
    return a


def style(fill=True):
    s = ('<ElementFont Color="%s" Name="Arial" Size="11" Style="0"/>'
         '<Line Cap="0" Color="%s" Transparency="0" Weight="1.0"><Stroke/></Line>' % (BLACK, BLACK))
    if fill:
        s += '<FillColor Color="%s" Style="1" Transparency="0" Type="1"/>' % WHITE
    return s


def size(c):
    lines = [c] + ["-%s : %s" % (n, t) for n, t, _s in CLASSES[c][1]]
    return max(len(l) for l in lines) * CHAR_W + 24, 26 + max(len(CLASSES[c][1]), 1) * LINE_H + 10


def layout(rows):
    """Các hàng căn giữa theo hàng rộng nhất, để đường nối giữa hai hàng ngắn và ít cắt nhau."""
    widths = [sum(size(c)[0] for c in r) + GAP_X * (len(r) - 1) for r in rows]
    full = max(widths)
    geo, y = {}, MARGIN
    for r, rw in zip(rows, widths):
        gap = GAP_X + ((full - rw) / (len(r) - 1) if len(r) > 1 else 0)
        x = MARGIN + (0 if len(r) > 1 else (full - rw) / 2)
        row_h = 0
        for c in r:
            w, h = size(c)
            geo[c] = [x, y, w, h]
            x += w + gap
            row_h = max(row_h, h)
        y += row_h + GAP_Y
    return geo


def clip(g, tx, ty):
    """Điểm trên biên hình chữ nhật g theo hướng tới (tx, ty)."""
    x, y, w, h = g
    cx, cy = x + w / 2, y + h / 2
    dx, dy = tx - cx, ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    sx = (w / 2) / abs(dx) if dx else float("inf")
    sy = (h / 2) / abs(dy) if dy else float("inf")
    s = min(sx, sy)
    return cx + dx * s, cy + dy * s


def build():
    models, rels, diagrams = [], [], []
    first_shape, first_conn = {}, {}
    for name, rows in CLASS_DIAGRAMS:
        geo = layout(rows)
        shapes, conns = [], []
        for c in geo:
            sid, mid = vid(name, c, "s"), vid(c, "m")
            first_shape.setdefault(c, sid)
            x, y, w, h = geo[c]
            sh = dict(TPL["shape"])
            sh.update(Background=WHITE, Foreground=BLACK, Id=sid, MetaModelElement=mid, Model=mid, Name=c,
                      X=int(x), Y=int(y), Width=int(w), Height=int(h), DisplayAsRobustnessAnalysisIcon="false",
                      RequestResetCaption="true", ZOrder=str(len(shapes)))
            shapes.append('<Class %s>%s<Caption Height="15" InternalHeight="-2147483648" InternalWidth="-2147483648" '
                          'Side="None" Visible="true" Width="%d" X="%d" Y="%d"/><CompartmentFont Value="none"/></Class>'
                          % (attrs(sh), style(), int(w), int(x), int(y)))
        for i, (a, b, _k, _ma, _mb, _src) in enumerate(RELATIONS):
            if a not in geo or b not in geo:
                continue
            sid, mid = vid(name, "rel", str(i), "s"), vid("rel", str(i), "m")
            first_conn.setdefault(i, sid)
            ga, gb = geo[a], geo[b]
            p0 = clip(ga, gb[0] + gb[2] / 2, gb[1] + gb[3] / 2)
            p1 = clip(gb, ga[0] + ga[2] / 2, ga[1] + ga[3] / 2)
            conns.append('<Association %s>%s<Points><Point X="%.1f" Y="%.1f"/><Point X="%.1f" Y="%.1f"/></Points>'
                         '</Association>' % (attrs(dict(Background=WHITE, Foreground=BLACK, From=vid(name, a, "s"),
                                                        To=vid(name, b, "s"), Id=sid, MetaModelElement=mid, Model=mid)),
                                             style(False), p0[0], p0[1], p1[0], p1[1]))
        d = dict(TPL["diagram"])
        d.update(Id=vid("diagram", name), Name=name, DiagramImageFileName=name + ".png", ShowAttributesType="1",
                 ShowDefaultPackage="false", PmAuthor="Nhom14", PmCreateDateTime=STAMP, PmLastModified=STAMP)
        diagrams.append('<ClassDiagram %s><Shapes>%s</Shapes><Connectors>%s</Connectors></ClassDiagram>'
                        % (attrs(d), "".join(shapes), "".join(conns)))
    for c, (_mod, at, _src) in CLASSES.items():
        mid = vid(c, "m")
        children = "".join(
            '<Attribute %s/>' % attrs(dict(Id=vid(c, n), Name=n, Type=t, Visibility="private", Multiplicity="",
                                           Scope="instance"))
            for n, t, _s in at)
        froms = [i for i, r in enumerate(RELATIONS) if r[0] == c]
        tos = [i for i, r in enumerate(RELATIONS) if r[1] == c]
        body = "<ModelChildren>%s</ModelChildren>" % children if children else ""
        if froms:
            body += "<FromSimpleRelationships>%s</FromSimpleRelationships>" % "".join(
                '<Association Idref="%s" Name=""/>' % vid("rel", str(i), "m") for i in froms)
        if tos:
            body += "<ToSimpleRelationships>%s</ToSimpleRelationships>" % "".join(
                '<Association Idref="%s" Name=""/>' % vid("rel", str(i), "m") for i in tos)
        body += '<MasterView><Class Idref="%s" Name=%s/></MasterView>' % (first_shape[c], quoteattr(c))
        models.append('<Class %s>%s</Class>' % (attrs(model_base(mid, c, dict(
            Abstract="false", Active="false", Leaf="false", Root="false", Visibility="public"))), body))
    for i, (a, b, kind, ma, mb, _src) in enumerate(RELATIONS):
        agg = "Composited" if kind == "composition" else "None"
        rels.append('<Association %s><FromEnd><AssociationEnd %s/></FromEnd><ToEnd><AssociationEnd %s/></ToEnd>'
                    '<MasterView><Association Idref="%s" Name=""/></MasterView></Association>' % (
                        attrs(model_base(vid("rel", str(i), "m"), "", dict(From=vid(a, "m"), To=vid(b, "m")))),
                        attrs(dict(Id=vid("rel", str(i), "fe"), Multiplicity=ma, AggregationKind=agg,
                                   Navigable="Unspecified")),
                        attrs(dict(Id=vid("rel", str(i), "te"), Multiplicity=mb, AggregationKind="None",
                                   Navigable="Unspecified")), first_conn[i]))
    rel = ('<ModelRelationshipContainer %s><ModelChildren>%s</ModelChildren></ModelRelationshipContainer>'
           % (attrs(model_base(vid("relationships"), "relationships")), "".join(rels)))
    return ('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n<Project Author="Nhom14" Name="Class" '
            'UmlVersion="2.x" Xml_structure="simple"><Models>%s%s</Models><Diagrams>%s</Diagrams></Project>\n'
            % ("".join(models), rel, "".join(diagrams)))


def run_vp(*args):
    r = subprocess.run([str(VP_SH), *args], capture_output=True, text=True)
    if r.returncode != 0 or "Exception" in r.stdout + r.stderr:
        print((r.stdout + r.stderr)[-2000:])
        sys.exit("Lệnh VP lỗi: %s" % args[0])


def main():
    XML_OUT.write_text(build(), encoding="utf-8")
    print("Đã ghi %s: %d class, %d quan hệ" % (XML_OUT.relative_to(ROOT), len(CLASSES), len(RELATIONS)))
    if "--xml-only" in sys.argv:
        return
    if VPP.exists():
        VPP.unlink()
    run_vp("ImportXML", "-project", str(VPP), "-file", str(XML_OUT))
    for name, _rows in CLASS_DIAGRAMS:
        png = OUT_DIR / (name + ".png")
        run_vp("ExportDiagramImage", "-project", str(VPP), "-out", str(png), "-diagram", name, "-type", "png")
        print("Đã xuất %s" % png.relative_to(ROOT))
    for bak in VPP.parent.glob(VPP.name + ".bak*"):
        bak.unlink()


if __name__ == "__main__":
    main()
