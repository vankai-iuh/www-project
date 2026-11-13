#!/usr/bin/env python3
"""Sinh sơ đồ Use Case tổng quát (UC-00) theo style mẫu Visual Paradigm.

Mẫu: analysis/references/mau-usecase.svg (Helvetica 12px, ovan trắng viền đen,
actor đầu xanh #7acff5, boundary trắng tiêu đề đậm).

Dữ liệu (26 UC giai đoạn 1 theo ADR-006 và Q-61, actor, association) đọc từ analysis/use-case-diagram.md mục 3;
«include» / «extend» đọc từ mục 2.3,
nên chỉ cần sửa file .md rồi chạy lại:

    python3 analysis/use-case-diagrams/gen_uc_overview.py

Kết quả: UC-00-tong-quat.svg và UC-00-tong-quat.png (cần rsvg-convert,
cài bằng `brew install librsvg`).

Trước khi sửa bố cục: đọc analysis/references/Common-mistakes-draw-UseCase-diagrams.md
"""
import re
import shutil
import subprocess
import unicodedata
from pathlib import Path
from xml.sax.saxutils import escape

HERE = Path(__file__).resolve().parent
MD = HERE.parent / "use-case-diagram.md"
OUT_SVG = HERE / "UC-00-tong-quat.svg"
OUT_PNG = HERE / "UC-00-tong-quat.png"

# ---------------------------------------------------------------- style (theo mẫu)
FONT = 'Helvetica, "VP Default", Arial, sans-serif'
FS = 12            # cỡ chữ use case / actor
LINE_H = 14
HEAD_FILL = "#7acff5"
STROKE = "#000000"

# ---------------------------------------------------------------- dữ liệu
ACTOR_KEYS = {
    "Khách": "KH",
    "Người dùng": "ND",
    "Nhân viên doanh nghiệp": "NV",
    "Admin doanh nghiệp": "ADM",
    "NCC": "NCC",
    "Quản trị nền tảng": "QT",
    "Bộ hẹn giờ": "TIMER",
}
LEFT = {"KH", "NV", "ADM"}
LOGIN_UC = "UC-03"
RIGHT = {"NCC", "QT", "TIMER"}

# Generalization (con, cha) — analysis/use-case-diagram.md mục 2.2
GENERALIZATIONS = [
    ("ADM", "NV"), ("NV", "ND"),
    ("NCC", "ND"), ("QT", "ND"),
]


def load_use_cases():
    text = MD.read_text(encoding="utf-8")
    sec = text[text.index("## 3."):text.index("## 4.")]
    ucs, assocs = {}, []
    for m in re.finditer(r"^\| (UC-\d\d) \| ([^|]+?) \| ([^|]+?) \|$", sec, re.M):
        code, name, actors = m.group(1), m.group(2).strip(), m.group(3)
        actors = re.sub(r"\([^)]*\)", "", actors)
        ucs[code] = name
        for a in actors.split(","):
            a = a.strip()
            if a:
                assocs.append((ACTOR_KEYS[a], code))
    return ucs, assocs


def load_relations(ucs):
    """«include» tới UC-03 cho mọi UC trừ danh sách loại trừ; «extend» theo bảng mục 2.3."""
    text = MD.read_text(encoding="utf-8")
    sec = text[text.index("### 2.3"):text.index("## 3.")]
    m = re.search(r"^Không «include» Đăng nhập: (.+)$", sec, re.M)
    excluded = set(re.findall(r"UC-\d\d", m.group(1)))
    includes = [(c, LOGIN_UC) for c in sorted(ucs) if c not in excluded]
    extends = re.findall(r"^\| (UC-\d\d) \| extend \| (UC-\d\d) \|", sec, re.M)
    return includes, extends


# ---------------------------------------------------------------- đo chữ (Helvetica AFM, đơn vị 1/1000 em)
_W = {**{c: 556 for c in "abcdeghnopqu0123456789"}, **{
    " ": 278, "f": 278, "i": 222, "j": 222, "l": 222, "t": 278, "r": 333, "s": 500, "k": 500,
    "v": 500, "x": 500, "y": 500, "z": 500, "w": 722, "m": 833, "&": 667, "-": 333, "(": 333,
    ")": 333, "/": 278, ":": 278, "·": 278, "–": 556, "«": 556, "»": 556,
    "A": 667, "B": 667, "C": 722, "D": 722, "E": 667, "F": 611, "G": 778, "H": 722, "I": 278,
    "K": 667, "L": 556, "M": 833, "N": 722, "O": 778, "P": 667, "Q": 778, "R": 722, "S": 667,
    "T": 611, "U": 722, "V": 667, "X": 667, "Y": 667, "Đ": 722, "đ": 556,
}}


def text_w(s, size=FS):
    total = 0
    for ch in s:
        base = unicodedata.normalize("NFD", ch)[0]
        total += _W.get(ch, _W.get(base, 556))
    return total * size / 1000


def wrap(s, max_w):
    """Xuống dòng; nếu ra 2 dòng thì chia cân để không còn một từ lẻ ở dòng dưới."""
    lines = _greedy_wrap(s, max_w)
    if len(lines) == 2:
        words = s.split()
        best = min(range(1, len(words)),
                   key=lambda i: max(text_w(" ".join(words[:i])), text_w(" ".join(words[i:]))))
        lines = [" ".join(words[:best]), " ".join(words[best:])]
    return lines


def _greedy_wrap(s, max_w):
    words, lines, cur = s.split(), [], ""
    for w in words:
        t = (cur + " " + w).strip()
        if cur and text_w(t) > max_w:
            lines.append(cur)
            cur = w
        else:
            cur = t
    lines.append(cur)
    return lines


# ---------------------------------------------------------------- bố cục
# Lưới hàng: P px / hàng. Cột C (UC chỉ nối phía phải) dùng hàng nguyên,
# cột B (UC nối cả hai phía) dùng nửa hàng, nên dây nằm ngang đi qua khe giữa
# các ovan của cột A / cột C mà không cắt ovan. Cột A (chỉ nối phía trái) dùng hàng nguyên.
P = 90
W, H = 2140, 1514                    # ~ A4 ngang (tỉ lệ 1.414)
BX0, BX1 = 330, 1810                 # boundary
BY0 = 14
ROW0 = BY0 + 52
COL_X = {"A": 610, "B": 1070, "C": 1530}

ROWS = {
    # cột A: Khách → Admin doanh nghiệp → Nhân viên (trên xuống)
    # (UC-13 ngay dưới UC-12 vì UC-13 «extend» UC-12)
    "UC-01": ("A", 0), "UC-02": ("A", 1), "UC-12": ("A", 2), "UC-13": ("A", 3),
    "UC-17": ("A", 4), "UC-19": ("A", 5), "UC-04": ("A", 6), "UC-38": ("A", 7),
    "UC-32": ("A", 10),
    # cột B: UC nối cả hai phía (nửa hàng)
    "UC-21": ("B", 5.5), "UC-22": ("B", 6.5),
    # hàng dưới cùng: Đăng nhập và Tài khoản cá nhân, nối với Người dùng ở dưới
    "UC-03": ("B", 13), "UC-41": ("B", 13),
    # cột C: NCC → Bộ hẹn giờ → Quản trị nền tảng (trên xuống)
    "UC-11": ("C", 0), "UC-25": ("C", 1), "UC-28": ("C", 2), "UC-14": ("C", 3),
    "UC-16": ("C", 4), "UC-18": ("C", 5), "UC-26": ("C", 6), "UC-27": ("C", 7),
    "UC-29": ("C", 8), "UC-37": ("C", 9), "UC-34": ("C", 10), "UC-06": ("C", 11),
    "UC-42": ("C", 12),
}
X_OVERRIDE = {"UC-03": 880, "UC-41": 1140}
BUS_L, BUS_R = 835, 1300                  # trục «include» trong khe cột A–B và B–C
MERGE_ROW = 12.25                         # hàng ngang gộp hai trục, ngay trên UC-03
BY1 = ROW0 + 13.5 * P + 44

ACTOR_X_L, ACTOR_X_R = 120, 2010
ACTORS = {
    # key: (x, y_tâm_thân, nhãn, trừu tượng?, stereotype)
    "KH": (ACTOR_X_L, ROW0 + 1.0 * P, "Khách", False, None),
    "ADM": (ACTOR_X_L, ROW0 + 5.2 * P, "Admin doanh nghiệp", False, None),
    "NV": (ACTOR_X_L, ROW0 + 9.6 * P, "Nhân viên doanh nghiệp", False, None),
    "NCC": (ACTOR_X_R, ROW0 + 4.5 * P, "NCC", False, None),
    "TIMER": (ACTOR_X_R, ROW0 + 8.3 * P, "Bộ hẹn giờ", False, "«system»"),
    "QT": (ACTOR_X_R, ROW0 + 11.4 * P, "Quản trị nền tảng", False, None),
    "ND": (COL_X["B"], BY1 + 62, "Người dùng", True, None),
}
TRUNK_Y = BY1 + 62          # thân dây generalization về "Người dùng"
TRUNK_X_R = ACTOR_X_R + 80  # trục dọc bên phải
TRUNK_X_L = ACTOR_X_L - 70  # trục dọc bên trái


# ---------------------------------------------------------------- vẽ
class Svg:
    def __init__(self):
        self.parts = []

    def add(self, s):
        self.parts.append(s)

    def line(self, pts, dash=False):
        d = " ".join(f"{'M' if i == 0 else 'L'} {x:.1f} {y:.1f}" for i, (x, y) in enumerate(pts))
        da = ' stroke-dasharray="4"' if dash else ""
        self.add(f'<path d="{d}" fill="none" stroke="{STROKE}" stroke-miterlimit="10"{da}/>')

    def text(self, x, y, s, size=FS, weight="400", style="normal", anchor="middle"):
        self.add(f'<text x="{x:.1f}" y="{y:.1f}" font-family=\'{FONT}\' font-size="{size}px" '
                 f'font-weight="{weight}" font-style="{style}" text-anchor="{anchor}" '
                 f'fill="#000000">{escape(s)}</text>')

    def hollow_triangle(self, tip, frm):
        """Mũi tên generalization: tam giác rỗng, đỉnh tại `tip`, hướng từ `frm`."""
        (tx, ty), (fx, fy) = tip, frm
        dx, dy = tx - fx, ty - fy
        n = (dx * dx + dy * dy) ** 0.5 or 1
        ux, uy = dx / n, dy / n
        L, Wd = 16, 9
        bx, by = tx - ux * L, ty - uy * L
        p1 = (bx + -uy * Wd, by + ux * Wd)
        p2 = (bx - -uy * Wd, by - ux * Wd)
        self.add(f'<path d="M {tx:.1f} {ty:.1f} L {p1[0]:.1f} {p1[1]:.1f} L {p2[0]:.1f} {p2[1]:.1f} Z" '
                 f'fill="#ffffff" stroke="{STROKE}" stroke-miterlimit="10"/>')
        return (bx, by)


def open_arrow(svg, tip, frm):
    """Mũi tên mở (hai nét) của «include» / «extend», đỉnh tại `tip`."""
    (tx, ty), (fx, fy) = tip, frm
    dx, dy = tx - fx, ty - fy
    n = (dx * dx + dy * dy) ** 0.5 or 1
    ux, uy = dx / n, dy / n
    L, Wd = 11, 6
    bx, by = tx - ux * L, ty - uy * L
    svg.line([(bx - uy * Wd, by + ux * Wd), (tx, ty), (bx + uy * Wd, by - ux * Wd)])


def stereo_label(svg, x, y, s):
    w = text_w(s, 11) + 4
    svg.add(f'<rect x="{x - w / 2:.1f}" y="{y - 10:.1f}" width="{w:.1f}" height="13" fill="#ffffff"/>')
    svg.text(x, y, s, size=11)


def actor_geom(key):
    x, yc, label, abstract, stereo = ACTORS[key]
    head_y = yc - 22              # tâm đầu
    return dict(x=x, head_y=head_y, top=head_y - 7.5, shoulder=yc - 7, hip=yc + 8,
                feet=yc + 28, label_top=yc + 30)


def draw_actor(svg, key):
    x, yc, label, abstract, stereo = ACTORS[key]
    g = actor_geom(key)
    svg.add(f'<ellipse cx="{x}" cy="{g["head_y"]:.1f}" rx="7.5" ry="7.5" fill="{HEAD_FILL}" stroke="{STROKE}"/>')
    svg.line([(x, g["head_y"] + 7.5), (x, g["hip"])])
    svg.line([(x - 15, g["shoulder"]), (x + 15, g["shoulder"])])
    svg.line([(x, g["hip"]), (x - 15, g["feet"])])
    svg.line([(x, g["hip"]), (x + 15, g["feet"])])
    y = g["label_top"] + 12
    lines = wrap(label, 110)
    if stereo:
        w = text_w(stereo, 11) + 6
        svg.add(f'<rect x="{x - w / 2:.1f}" y="{y - 10:.1f}" width="{w:.1f}" height="{LINE_H}" fill="#ffffff"/>')
        svg.text(x, y, stereo, size=11)
        y += LINE_H
    for ln in lines:
        # nền trắng sau nhãn để dây association đi phía sau chữ
        w = text_w(ln) + 6
        svg.add(f'<rect x="{x - w / 2:.1f}" y="{y - 11:.1f}" width="{w:.1f}" height="{LINE_H}" fill="#ffffff"/>')
        svg.text(x, y, ln, style="italic" if abstract else "normal")
        y += LINE_H
    return y - LINE_H + 4         # đáy nhãn


def uc_geom(code, name):
    col, row = ROWS[code]
    cx, cy = X_OVERRIDE.get(code, COL_X[col]), ROW0 + row * P
    lines = wrap(f"{code} {name}", 250)
    tw = max(text_w(l) for l in lines)
    ry = 20 if len(lines) == 1 else 27
    half_h = len(lines) * LINE_H / 2              # nửa chiều cao khối chữ
    # góc khối chữ phải nằm trong ovan: (tw/2/rx)^2 + (half_h/ry)^2 <= 1
    rx = max((tw / 2 + 6) / (1 - (half_h / ry) ** 2) ** 0.5, 62)
    return cx, cy, rx, ry, lines


def main():
    ucs, assocs = load_use_cases()
    includes, extends = load_relations(ucs)
    assert len(ucs) == 26, len(ucs)
    assert len(assocs) == 31, len(assocs)
    assert len(includes) == 21, len(includes)
    assert len(extends) == 1, extends
    assert set(ROWS) == set(ucs), set(ucs) ^ set(ROWS)
    svg = Svg()

    # boundary
    svg.add(f'<rect x="{BX0}" y="{BY0}" width="{BX1 - BX0}" height="{BY1 - BY0}" fill="#ffffff" stroke="{STROKE}"/>')
    svg.text((BX0 + BX1) / 2, BY0 + 18, "Hệ thống quản lý suất ăn doanh nghiệp", weight="bold")

    geo = {c: uc_geom(c, n) for c, n in ucs.items()}

    # association: actor → điểm gãy ngoài boundary → vào ovan theo phương ngang
    used = {}
    for akey, code in assocs:
        cx, cy, rx, ry, _ = geo[code]
        if akey == "ND":
            g = actor_geom("ND")
            svg.line([(cx, cy + ry), (ACTORS["ND"][0], g["top"])])
            continue
        side = "L" if akey in LEFT else "R"
        k = (code, side)
        n = used.get(k, 0)
        used[k] = n + 1
        off = (0, -6, 6)[n]
        y = cy + off
        ax, ayc = ACTORS[akey][0], ACTORS[akey][1]
        if side == "L":
            anchor = (ax + 17, ayc - 7)
            bend = (BX0 - 28, y)
            entry = (cx - (rx * (1 - (off / ry) ** 2) ** 0.5), y)
        else:
            anchor = (ax - 17, ayc - 7)
            bend = (BX1 + 28, y)
            entry = (cx + (rx * (1 - (off / ry) ** 2) ** 0.5), y)
        svg.line([anchor, bend, entry])

    # «include» Đăng nhập: nhánh ngắn → trục → một mũi tên chung vào UC-03
    lx, ly, lrx, lry, _ = geo[LOGIN_UC]
    merge_y = ROW0 + MERGE_ROW * P
    span = {"L": [merge_y, merge_y], "R": [merge_y, merge_y]}
    labels = []
    for base, _target in includes:
        cx, cy, rx, ry, _ = geo[base]
        col = ROWS[base][0]
        if base == "UC-41":                       # nằm cạnh UC-03: nối thẳng
            a, b = (cx - rx, cy), (lx + lrx, ly)
            svg.line([a, b], dash=True)
            open_arrow(svg, b, a)
            labels.append(((a[0] + b[0]) / 2, cy - 5))
            continue
        if col == "A":                            # ra từ góc dưới-phải, lệch khỏi nhánh của cột B
            sx, sy = cx + rx * 0.8, cy + ry * 0.6
            pts, bus = [(sx, sy), (BUS_L, sy)], "L"
            lab = ((sx + BUS_L) / 2, sy - 5)
        elif col == "C":
            pts, bus = [(cx - rx, cy), (BUS_R, cy)], "R"
            lab = ((cx - rx + BUS_R) / 2, cy - 5)
        else:                                     # cột B: ra từ góc dưới-trái, xuống khe hàng rồi sang trục trái
            sx, sy = cx - rx * 0.6, cy + ry * 0.8
            yk = cy + ry + 6
            pts, bus = [(sx, sy), (sx, yk), (BUS_L, yk)], "L"
            lab = ((sx + BUS_L) / 2, yk - 5)
        svg.line(pts, dash=True)
        span[bus][0] = min(span[bus][0], pts[-1][1])
        span[bus][1] = max(span[bus][1], pts[-1][1])
        labels.append(lab)
    svg.line([(BUS_L, span["L"][0]), (BUS_L, span["L"][1])], dash=True)
    svg.line([(BUS_R, span["R"][0]), (BUS_R, span["R"][1])], dash=True)
    svg.line([(BUS_L, merge_y), (BUS_R, merge_y)], dash=True)
    tip = (lx, ly - lry)
    svg.line([(lx, merge_y), tip], dash=True)
    open_arrow(svg, tip, (lx, merge_y))
    for x, y in labels:
        stereo_label(svg, x, y, "«include»")

    # «extend»: từ UC mở rộng → UC base
    for ext, base in extends:
        ex, ey, erx, ery, _ = geo[ext]
        bx_, by_, brx, bry, _ = geo[base]
        if abs(ex - bx_) < 1:                     # cùng cột: nối dọc ở giữa
            a = (ex, ey - ery if ey > by_ else ey + ery)
            b = (bx_, by_ + bry if ey > by_ else by_ - bry)
        else:                                     # khác cột: góc trên-phải → góc dưới-trái
            a = (ex + erx * 0.8, ey - ery * 0.6)
            b = (bx_ - brx * 0.8, by_ + bry * 0.6)
        svg.line([a, b], dash=True)
        open_arrow(svg, b, a)
        same_col = abs(ex - bx_) < 1
        stereo_label(svg, (a[0] + b[0]) / 2 + (34 if same_col else -40),
                     (a[1] + b[1]) / 2 + (4 if same_col else 10), "«extend»")

    # use case
    for code, (cx, cy, rx, ry, lines) in geo.items():
        svg.add(f'<ellipse cx="{cx}" cy="{cy}" rx="{rx:.1f}" ry="{ry}" fill="#ffffff" stroke="{STROKE}"/>')
        y0 = cy - (len(lines) - 1) * LINE_H / 2 + 4
        for i, ln in enumerate(lines):
            svg.text(cx, y0 + i * LINE_H, ln)

    # actor
    label_bottom = {k: draw_actor(svg, k) for k in ACTORS}

    # generalization (con → cha, tam giác rỗng ở cha)
    def gen_vertical(child, parent):
        cx_, = (ACTORS[child][0],)
        if ACTORS[child][1] < ACTORS[parent][1]:          # con ở trên cha
            start = (cx_, label_bottom[child] + 4)
            tip = (cx_, actor_geom(parent)["top"] - 2)
        else:                                             # con ở dưới cha
            start = (cx_, actor_geom(child)["top"] - 2)
            tip = (cx_, label_bottom[parent] + 4)
        base = svg.hollow_triangle(tip, start)
        svg.line([start, base])

    gen_vertical("ADM", "NV")

    nd = actor_geom("ND")
    nd_x = ACTORS["ND"][0]
    # trái: Nhân viên doanh nghiệp → Người dùng
    nv = ACTORS["NV"]
    start = (nv[0] - 17, nv[1] - 7)
    tipL = (nd_x - 20, nd["shoulder"])
    baseL = svg.hollow_triangle(tipL, (tipL[0] - 50, tipL[1]))
    svg.line([start, (TRUNK_X_L, start[1]), (TRUNK_X_L, tipL[1]), baseL])
    # phải: NCC, Quản trị nền tảng → Người dùng (dùng chung một mũi tên)
    tipR = (nd_x + 20, nd["shoulder"])
    baseR = svg.hollow_triangle(tipR, (tipR[0] + 50, tipR[1]))
    svg.line([(TRUNK_X_R, ACTORS["NCC"][1] - 7), (TRUNK_X_R, tipR[1]), baseR])
    for k in ("NCC", "QT"):
        svg.line([(ACTORS[k][0] + 17, ACTORS[k][1] - 7), (TRUNK_X_R, ACTORS[k][1] - 7)])

    body = "\n".join(svg.parts)
    OUT_SVG.write_text(
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        f'<svg xmlns="http://www.w3.org/2000/svg" version="1.1" width="{W}px" height="{H}px" '
        f'viewBox="0 0 {W} {H}">\n<rect width="{W}" height="{H}" fill="#ffffff"/>\n{body}\n</svg>\n',
        encoding="utf-8")
    print(f"{OUT_SVG.name}: {len(ucs)} UC, {len(assocs)} association, {len(includes)} include, "
          f"{len(extends)} extend, {len(GENERALIZATIONS)} generalization")
    if shutil.which("rsvg-convert"):
        subprocess.run(["rsvg-convert", "-z", "1.5", "-o", str(OUT_PNG), str(OUT_SVG)], check=True)
        print(f"{OUT_PNG.name}: ok")


if __name__ == "__main__":
    main()
