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
import heapq
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from xml.sax.saxutils import quoteattr

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "design" / "tools"))
from domain_model import (CLASSES, RELATIONS, CLASS_DIAGRAMS, GENERALIZATIONS, ABSTRACT,  # noqa: E402
                          RELATION_NAMES, ASSOCIATION_CLASSES)

TPL = json.loads((Path(__file__).parent / "vp_class_templates.json").read_text(encoding="utf-8"))
XML_OUT = ROOT / "design" / "vp" / "class.xml"
VPP = ROOT / "design" / "vp" / "class.vpp"
OUT_DIR = ROOT / "design" / "class"
VP_SH = ROOT / "design" / "activity" / "tools" / "vp.sh"
WHITE, BLACK = "rgb(255, 255, 255)", "rgb(0, 0, 0)"
CHAR_W, LINE_H = 6.3, 15
GAP_X, GAP_Y, MARGIN = 160, 130, 60
GRID = 10              # ô lưới tìm đường cho connector (px)
ARROW_PAD = 8           # nới ô bao connector: VP cắt nét vẽ ngoài ô bao (xem gen_vp_activity.py)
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


DIRS = [(1, 0), (-1, 0), (0, 1), (0, -1)]


def ports(g):
    """Ô lưới sát ngoài bốn cạnh của hình g: (ô, hướng đi ra, điểm trên cạnh)."""
    x, y, w, h = g
    out = []
    for cx in range(int((x + 12) // GRID), int((x + w - 12) // GRID) + 1):
        px = cx * GRID + GRID / 2
        out.append(((cx, int((y - 12) // GRID)), (0, -1), (px, y)))
        out.append(((cx, int((y + h + 12) // GRID)), (0, 1), (px, y + h)))
    for cy in range(int((y + 12) // GRID), int((y + h - 12) // GRID) + 1):
        py = cy * GRID + GRID / 2
        out.append(((int((x - 12) // GRID), cy), (-1, 0), (x, py)))
        out.append(((int((x + w + 12) // GRID), cy), (1, 0), (x + w, py)))
    return out


class Router:
    """Đường nối vuông góc tìm theo lưới: không đi qua hình nào, ít khúc gãy, tránh chồng lên đường đã có."""

    def __init__(self, geo):
        self.geo = geo
        self.cols = int((max(g[0] + g[2] for g in geo.values()) + MARGIN) // GRID) + 2
        self.rows = int((max(g[1] + g[3] for g in geo.values()) + MARGIN) // GRID) + 2
        self.blocked = set()
        for x, y, w, h in geo.values():
            for cx in range(int((x - 4) // GRID), int((x + w + 4) // GRID) + 1):
                for cy in range(int((y - 4) // GRID), int((y + h + 4) // GRID) + 1):
                    if x - 4 <= cx * GRID + GRID / 2 <= x + w + 4 and y - 4 <= cy * GRID + GRID / 2 <= y + h + 4:
                        self.blocked.add((cx, cy))
        self.used = {}          # ô -> {"h", "v"} của các đường đã vẽ
        self.ends = set()       # ô đầu mút đã dùng

    def near_end(self, c):
        """Ô cách đầu đường đã dùng dưới 3 ô: hai đầu sát nhau làm thoi composition và tam giác chồng lên nhau."""
        return any(abs(c[0] - e[0]) < 3 and abs(c[1] - e[1]) < 3 for e in self.ends)

    def route(self, a, b, point=None):
        """Đường từ hình a tới hình b, hoặc tới điểm point (ô lưới trên một đường nối, dùng cho Association Class)."""
        src = [p for p in ports(self.geo[a]) if p[0] not in self.blocked]
        if point is not None:
            cell = (int(point[0] // GRID), int(point[1] // GRID))
            dst = {(cell, d): point for d in DIRS}
        else:
            dst = {(c, (-d[0], -d[1])): pt for c, d, pt in ports(self.geo[b]) if c not in self.blocked}
        start = {}
        heap = []
        for c, d, pt in src:
            cost = 40 if self.near_end(c) else 0
            heapq.heappush(heap, (cost, c, d))
            start[(c, d)] = (cost, None, pt)
        best = dict(((c, d), v[0]) for (c, d), v in start.items())
        prev = {}
        goal = None
        while heap:
            cost, c, d = heapq.heappop(heap)
            if cost > best.get((c, d), 1e18):
                continue
            if (c, d) in dst:
                goal = (c, d)
                break
            for nd in DIRS:
                if nd == (-d[0], -d[1]):
                    continue
                n = (c[0] + nd[0], c[1] + nd[1])
                if not (2 <= n[0] < self.cols and 2 <= n[1] < self.rows) or n in self.blocked:
                    continue
                orient = "h" if nd[1] == 0 else "v"
                u = self.used.get(n, ())
                step = 1 + (8 if nd != d else 0) + (30 if orient in u else 3 if u else 0) + (40 if n in self.ends else 0)
                nc = cost + step
                if nc < best.get((n, nd), 1e18):
                    best[(n, nd)] = nc
                    prev[(n, nd)] = (c, d)
                    heapq.heappush(heap, (nc, n, nd))
        if goal is None:
            sys.exit("Không tìm được đường nối %s - %s" % (a, b))
        cells, k = [], goal
        while k in prev:
            cells.append(k)
            k = prev[k]
        cells.append(k)
        cells.reverse()
        first, last = cells[0], cells[-1]
        pts = [start[first][2]] + [(c[0] * GRID + GRID / 2, c[1] * GRID + GRID / 2) for c, _d in cells] + [dst[last]]
        for (c, d) in cells:
            self.used.setdefault(c, set()).add("h" if d[1] == 0 else "v")
        self.ends.update({first[0], last[0]})
        out = [pts[0]]                           # bỏ điểm thẳng hàng
        for p in pts[1:]:
            if len(out) >= 2 and (out[-2][0] == out[-1][0] == p[0] or out[-2][1] == out[-1][1] == p[1]):
                out[-1] = p
            else:
                out.append(p)
        return out


def label_rect(p0, p1, text, taken, geo):
    """Ô nhãn multiplicity sát đầu đường p0 (đoạn đầu hướng tới p1), ngoài mọi hình và không đè nhãn khác."""
    w, h = len(text) * 6.5 + 6, 15
    dx, dy = (p1[0] > p0[0]) - (p1[0] < p0[0]), (p1[1] > p0[1]) - (p1[1] < p0[1])
    cands = []
    for gap in (5, 20):                          # cách đường 5 px, nếu vướng thì 20 px
        for along in (4, 18, 32, 46, 60):        # trượt dần ra xa đầu đường nếu chỗ sát đầu đã có đường khác
            if dx == 0:                          # đoạn dọc: nhãn bên phải hoặc trái đường
                y = (p0[1] + 4 if dy > 0 else p0[1] - h - 4) + dy * along
                cands += [(p0[0] + gap, y), (p0[0] - w - gap, y)]
            else:                                # đoạn ngang: nhãn phía trên hoặc dưới đường
                x = (p0[0] + 6 if dx > 0 else p0[0] - w - 6) + dx * along
                cands += [(x, p0[1] - h - gap + 2), (x, p0[1] + gap - 2)]

    def hit(r):
        boxes = list(geo.values()) + taken
        return any(r[0] < bx + bw and bx < r[0] + r[2] and r[1] < by + bh and by < r[1] + r[3]
                   for bx, by, bw, bh in boxes)
    for cx, cy in cands:
        r = (cx, cy, w, h)
        if not hit(r):
            break
    else:
        r = (cands[0][0], cands[0][1], w, h)
    taken.append(r)
    return r


def name_rect(pts, text, taken, geo):
    """Ô tên association: giữa đoạn dài nhất còn chỗ, trên đoạn ngang hoặc bên phải đoạn dọc, ngoài mọi hình và nhãn."""
    w, h = len(text) * 7 + 14, 15
    segs = sorted(zip(pts, pts[1:]), key=lambda s: -abs(s[0][0] - s[1][0]) - abs(s[0][1] - s[1][1]))
    cands = []
    for (x1, y1), (x2, y2) in segs:
        for t in (0.5, 0.3, 0.7, 0.15, 0.85):   # giữa đoạn trước, rồi lệch dần nếu chỗ giữa vướng đường khác
            mx, my = x1 + (x2 - x1) * t, y1 + (y2 - y1) * t
            if y1 == y2:
                cands += [(mx - w / 2, my - h - 2), (mx - w / 2, my + 2)]
            else:
                cands += [(mx + 5, my - h / 2), (mx - w - 5, my - h / 2)]
    boxes = list(geo.values()) + taken
    for cx, cy in cands:
        if not any(cx < bx + bw and bx < cx + w and cy < by + bh and by < cy + h for bx, by, bw, bh in boxes):
            break
    else:
        cx, cy = cands[0]
    taken.append((cx, cy, w, h))
    return cx, cy, w, h


def conn_box(pts):
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    return dict(X=int(min(xs)) - ARROW_PAD, Y=int(min(ys)) - ARROW_PAD,
                Width=int(max(xs) - min(xs)) + 2 * ARROW_PAD, Height=int(max(ys) - min(ys)) + 2 * ARROW_PAD)


def build(shift=(0, 0)):
    """shift: độ lệch VP tự cộng vào hình và đường nối khi nhập XML (không cộng vào nhãn), đo ở main()."""
    models, rels, diagrams = [], [], []
    first_shape, first_conn, first_gen, first_acls = {}, {}, {}, {}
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
        router = Router(geo)
        links = [("rel", i, a, b) for i, (a, b, *_r) in enumerate(RELATIONS) if a in geo and b in geo]
        # VP vẽ tam giác kế thừa ở đầu From, nên From là lớp cha, To là lớp con
        links += [("gen", i, p, c) for i, (c, p, _s) in enumerate(GENERALIZATIONS) if c in geo and p in geo]
        # đường ngắn vẽ trước để lấy lối thẳng; đường dài đi vòng sau
        links.sort(key=lambda k: abs(geo[k[2]][0] - geo[k[3]][0]) + abs(geo[k[2]][1] - geo[k[3]][1]))
        assoc_path, deferred, all_paths = {}, [], []
        for kind, i, a, b in links:
            pts = router.route(a, b)
            all_paths.append(pts)
            if kind == "rel":
                assoc_path[(a, b)] = (i, pts)
            path = "".join('<Point X="%.1f" Y="%.1f"/>' % p for p in pts)
            base = dict(Background=WHITE, Foreground=BLACK, From=vid(name, a, "s"), To=vid(name, b, "s"),
                        ConnectorStyle="Rectilinear", UseFromShapeCenter="false", UseToShapeCenter="false")
            base.update(conn_box(pts))
            if kind == "gen":
                sid, mid = vid(name, "gen", str(i), "s"), vid("gen", str(i), "m")
                first_gen.setdefault(i, sid)
                base.update(Id=sid, MetaModelElement=mid, Model=mid)
                conns.append('<Generalization %s>%s<Points>%s</Points></Generalization>'
                             % (attrs(base), style(False), path))
                continue
            deferred.append((i, a, b, pts, base, path))
        # Association Class: nét đứt từ class tới giữa đoạn dài nhất của đường association mà nó mô tả
        for k, (cls, pair) in enumerate(sorted(ASSOCIATION_CLASSES.items())):
            if cls not in geo or pair not in assoc_path:
                continue
            i, apts = assoc_path[pair]
            (x1, y1), (x2, y2) = max(zip(apts, apts[1:]), key=lambda s: abs(s[0][0] - s[1][0]) + abs(s[0][1] - s[1][1]))
            mid = (int(((x1 + x2) / 2) // GRID) * GRID + GRID / 2 if x1 != x2 else x1,
                   int(((y1 + y2) / 2) // GRID) * GRID + GRID / 2 if y1 != y2 else y1)
            pts = router.route(cls, None, point=mid)
            all_paths.append(pts)
            sid, mid_m = vid(name, "acls", cls, "s"), vid("acls", cls, "m")
            first_acls.setdefault(cls, sid)
            base = dict(Background=WHITE, Foreground=BLACK, From=vid(name, "rel", str(i), "s"), To=vid(name, cls, "s"),
                        ConnectorStyle="Rectilinear", UseFromShapeCenter="false", UseToShapeCenter="false",
                        Id=sid, MetaModelElement=mid_m, Model=mid_m)
            base.update(conn_box(pts))
            conns.append('<AssociationClass %s>%s<Points>%s</Points></AssociationClass>'
                         % (attrs(base), style(False), "".join('<Point X="%.1f" Y="%.1f"/>' % p for p in reversed(pts))))
        # Nhãn đặt sau khi vẽ xong mọi đường, để tránh cả khung class lẫn đường nối (đường được tính như ô mỏng)
        taken = [(min(x1, x2) - 1, min(y1, y2) - 1, abs(x2 - x1) + 2, abs(y2 - y1) + 2)
                 for pts in all_paths for (x1, y1), (x2, y2) in zip(pts, pts[1:])]
        for i, a, b, pts, base, path in deferred:
            sid, mid = vid(name, "rel", str(i), "s"), vid("rel", str(i), "m")
            first_conn.setdefault(i, sid)
            ma, mb = RELATIONS[i][3], RELATIONS[i][4]
            ra = label_rect(pts[0], pts[1], ma, taken, geo)
            rb = label_rect(pts[-1], pts[-2], mb, taken, geo)
            title = RELATION_NAMES.get((a, b), "")
            base.update(Id=sid, MetaModelElement=mid, Model=mid, HasMultiplicityAShape="true",
                        HasMultiplicityBShape="true", Name=title)
            caption = ""
            if title:
                nx, ny, nw, nh = name_rect(pts, title, taken, geo)
                caption = ('<Caption Height="%d" InternalHeight="%d" InternalWidth="%d" Side="None" Visible="true" '
                           'Width="%d" X="%d" Y="%d"/>' % (nh, nh, nw, nw, nx, ny))  # VP dời caption cùng với hình
            rect = '<Multiplicity%sRectangle Height="%d" Width="%d" X="%d" Y="%d"/>'
            conns.append('<Association %s>%s%s%s%s<Points>%s</Points></Association>'
                         % (attrs(base), rect % ("A", ra[3], ra[2], ra[0] + shift[0], ra[1] + shift[1]),
                            rect % ("B", rb[3], rb[2], rb[0] + shift[0], rb[1] + shift[1]), style(False), caption,
                            path))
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
        froms = ['<Association Idref="%s" Name=""/>' % vid("rel", str(i), "m") for i, r in enumerate(RELATIONS) if r[0] == c]
        froms += ['<Generalization Idref="%s" Name=""/>' % vid("gen", str(i), "m")
                  for i, g in enumerate(GENERALIZATIONS) if g[1] == c]
        tos = ['<Association Idref="%s" Name=""/>' % vid("rel", str(i), "m") for i, r in enumerate(RELATIONS) if r[1] == c]
        tos += ['<Generalization Idref="%s" Name=""/>' % vid("gen", str(i), "m")
                for i, g in enumerate(GENERALIZATIONS) if g[0] == c]
        if c in ASSOCIATION_CLASSES:
            tos.append('<AssociationClass Idref="%s" Name=""/>' % vid("acls", c, "m"))
        body = "<ModelChildren>%s</ModelChildren>" % children if children else ""
        if froms:
            body += "<FromSimpleRelationships>%s</FromSimpleRelationships>" % "".join(froms)
        if tos:
            body += "<ToSimpleRelationships>%s</ToSimpleRelationships>" % "".join(tos)
        body += '<MasterView><Class Idref="%s" Name=%s/></MasterView>' % (first_shape[c], quoteattr(c))
        models.append('<Class %s>%s</Class>' % (attrs(model_base(mid, c, dict(
            Abstract="true" if c in ABSTRACT else "false", Active="false", Leaf="false", Root="false", Visibility="public"))), body))
    for i, (a, b, kind, ma, mb, _src) in enumerate(RELATIONS):
        agg = "Composited" if kind == "composition" else "None"
        rels.append('<Association %s><FromEnd><AssociationEnd %s/></FromEnd><ToEnd><AssociationEnd %s/></ToEnd>'
                    '<MasterView><Association Idref="%s" Name=""/></MasterView></Association>' % (
                        attrs(model_base(vid("rel", str(i), "m"), RELATION_NAMES.get((a, b), ""),
                                         dict(From=vid(a, "m"), To=vid(b, "m")))),
                        attrs(dict(Id=vid("rel", str(i), "fe"), Multiplicity=ma, AggregationKind=agg,
                                   Navigable="Unspecified")),
                        attrs(dict(Id=vid("rel", str(i), "te"), Multiplicity=mb, AggregationKind="None",
                                   Navigable="Unspecified")), first_conn[i]))
    for i, (child, parent, _src) in enumerate(GENERALIZATIONS):
        rels.append('<Generalization %s><MasterView><Generalization Idref="%s" Name=""/></MasterView></Generalization>'
                    % (attrs(model_base(vid("gen", str(i), "m"), "", dict(
                        From=vid(parent, "m"), To=vid(child, "m"), Substitutable="false", Visibility="Unspecified"))),
                       first_gen[i]))
    rel_index = {(r[0], r[1]): i for i, r in enumerate(RELATIONS)}
    for cls, pair in sorted(ASSOCIATION_CLASSES.items()):
        if cls in first_acls:
            rels.append('<AssociationClass %s><MasterView><AssociationClass Idref="%s" Name=""/></MasterView>'
                        '</AssociationClass>' % (attrs(model_base(vid("acls", cls, "m"), "", dict(
                            From=vid("rel", str(rel_index[pair]), "m"), To=vid(cls, "m")))), first_acls[cls]))
    rel = ('<ModelRelationshipContainer %s><ModelChildren>%s</ModelChildren></ModelRelationshipContainer>'
           % (attrs(model_base(vid("relationships"), "relationships")), "".join(rels)))
    # Khoảng dời nhãn ghi lại để design/tools/check_diagrams.py đổi nhãn về cùng hệ toạ độ với hình (CK-10).
    return ('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n<!-- label-shift: %d %d -->\n'
            '<Project Author="Nhom14" Name="Class" '
            'UmlVersion="2.x" Xml_structure="simple"><Models>%s%s</Models><Diagrams>%s</Diagrams></Project>\n'
            % ((shift[0], shift[1]) + ("".join(models), rel, "".join(diagrams))))


def run_vp(*args):
    r = subprocess.run([str(VP_SH), *args], capture_output=True, text=True)
    if r.returncode != 0 or "Exception" in r.stdout + r.stderr:
        print((r.stdout + r.stderr)[-2000:])
        sys.exit("Lệnh VP lỗi: %s" % args[0])


def import_shift():
    """Độ lệch (dx, dy) VP đã cộng vào hình khi nhập: so toạ độ một class trong XML ghi ra và trong XML VP xuất lại."""
    with tempfile.TemporaryDirectory() as tmp:
        run_vp("ExportXML", "-project", str(VPP), "-out", tmp, "-simple", "-noimage")
        out = (Path(tmp) / "project.xml").read_text(encoding="utf-8")
    pat = r'<Class [^>]*?Id="%s"[^>]*?>'
    sid = vid(CLASS_DIAGRAMS[0][0], CLASS_DIAGRAMS[0][1][0][0], "s")
    xy = [tuple(int(re.search(r' %s="(-?\d+)"' % k, re.search(pat % sid, x).group(0)).group(1)) for k in "XY")
          for x in (XML_OUT.read_text(encoding="utf-8"), out)]
    return xy[1][0] - xy[0][0], xy[1][1] - xy[0][1]


def write_and_import(shift):
    XML_OUT.write_text(build(shift), encoding="utf-8")
    if "--xml-only" in sys.argv:
        return
    if VPP.exists():
        VPP.unlink()
    run_vp("ImportXML", "-project", str(VPP), "-file", str(XML_OUT))


def main():
    # VP dời mọi hình và đường nối một khoảng cố định khi nhập nhưng giữ nguyên toạ độ nhãn multiplicity:
    # nhập một lần để đo khoảng dời, rồi ghi lại nhãn đã bù khoảng dời và nhập lại.
    write_and_import((0, 0))
    if "--xml-only" not in sys.argv:
        shift = import_shift()
        if shift != (0, 0):
            write_and_import(shift)
            print("Nhãn multiplicity bù khoảng dời của VP: %s" % (shift,))
    print("Đã ghi %s: %d class, %d quan hệ" % (XML_OUT.relative_to(ROOT), len(CLASSES), len(RELATIONS)))
    if "--xml-only" in sys.argv:
        return
    for name, _rows in CLASS_DIAGRAMS:
        png = OUT_DIR / (name + ".png")
        run_vp("ExportDiagramImage", "-project", str(VPP), "-out", str(png), "-diagram", name, "-type", "png")
        print("Đã xuất %s" % png.relative_to(ROOT))
    for bak in VPP.parent.glob(VPP.name + ".bak*"):
        bak.unlink()


if __name__ == "__main__":
    main()
