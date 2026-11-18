#!/usr/bin/env python3
"""Sinh ERD vật lý (DS-02) và DDL PostgreSQL từ design/tools/domain_model.py.

Kết quả:
- design/database/schema.sql: DDL PostgreSQL (bảng, khóa chính, khóa ngoại, bảng nối nhiều–nhiều, bảng kỹ thuật).
- design/database/erd-*.svg và .png: 4 sơ đồ theo cùng nhóm nghiệp vụ với Class Diagram, ký hiệu crow's foot
  theo Visual Paradigm (design/database/drawing-rules.md): hình bảng có tên ở đầu, cột có đánh dấu PK, FK;
  đường khóa ngoại nét đứt (non-identifying) với dấu bội số ở hai đầu. Chữ đen, viền đen, nền trắng.

Vì sao không xuất từ Visual Paradigm: bản VP 18.1 Community Edition nhập được bảng và khóa ngoại từ XML,
nhưng khi xuất ảnh không hiển thị cột của bảng (đã thử nhiều cấu hình ngày 16/11/2026) và chặn chức năng
Reverse DDL. Script này vẽ theo đúng ký hiệu VP để dùng tạm; có bản VP đầy đủ thì nhập design/database/schema.sql.

Cách dùng (từ thư mục gốc repo):
    python3 design/database/tools/gen_erd.py
"""
import math
import re
import shutil
import subprocess
import sys
from pathlib import Path
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "design" / "tools"))
from domain_model import (CLASSES, RELATIONS, ENUMS, SQL_TYPE, CLASS_DIAGRAMS, GENERALIZATIONS,  # noqa: E402
                          ERD_INHERITANCE, ASSOCIATION_CLASSES, JOIN_TABLE_NAMES, TABLE_NAMES, TECH_TABLES)

OUT = ROOT / "design" / "database"
FONT, FS, LINE_H = "Helvetica, Arial, sans-serif", 12, 18
CHAR_W = 6.9
GAP_X, GAP_Y, MARGIN, HEAD_H = 90, 120, 30, 26


def snake(name):
    return re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()


def many(m):
    return "*" in m


PARENT = {child: parent for child, parent, _s in GENERALIZATIONS}
ACLASS_OF = {pair: cls for cls, pair in ASSOCIATION_CLASSES.items()}


def table_of(c):
    """Bảng chứa class c: lớp con của kế thừa single_table nằm trong bảng lớp cha; lớp cha concrete không có bảng."""
    if ERD_INHERITANCE.get(PARENT.get(c)) == "single_table":
        return snake(PARENT[c])
    return None if ERD_INHERITANCE.get(c) == "concrete" else TABLE_NAMES.get(c, snake(c))


def tables():
    """Bảng, cột và khóa ngoại suy ra từ mô hình miền (kế thừa ánh xạ theo ERD_INHERITANCE)."""
    tbl = {}
    for c, (_mod, at, src) in CLASSES.items():
        t = table_of(c)
        if t is None:
            continue
        if t not in tbl:
            tbl[t] = dict(cls=c, src=src, cols=[
                dict(name="id", type="bigint", pk=True, fk=None, null=False, src="khóa chính thay thế (ER-21)")])
            if ERD_INHERITANCE.get(c) == "single_table":
                tbl[t]["cols"].append(dict(name="account_type", type="varchar(30)", pk=False, fk=None, null=False,
                                           src="cột phân loại lớp con (single_table)"))
        inherited = CLASSES[PARENT[c]][1] if ERD_INHERITANCE.get(PARENT.get(c)) == "concrete" else []
        for n, typ, s in inherited + at:
            sql = "varchar(30)" if typ in ENUMS else SQL_TYPE.get(typ, "varchar(30)")
            if not any(cl["name"] == snake(n) for cl in tbl[t]["cols"]):
                tbl[t]["cols"].append(dict(name=snake(n), type=sql, pk=False, fk=None, null=True, src=s))
    joins = []
    for i, (a, b, kind, ma, mb, src) in enumerate(RELATIONS):
        ta, tb = table_of(a), table_of(b)
        acls = ACLASS_OF.get((a, b))
        if acls:                                           # nhiều–nhiều có Association Class: bảng của class giữ hai khóa ngoại
            for ref in (ta, tb):
                tbl[snake(acls)]["cols"].append(dict(name=ref + "_id", type="bigint", pk=False, fk=ref, null=False, src=src))
            continue
        if many(ma) and many(mb):                          # nhiều–nhiều: bảng nối
            jn = JOIN_TABLE_NAMES.get((a, b), "%s_%s" % (ta, tb))
            tbl[jn] = dict(cls=None, src=src, cols=[
                dict(name=ta + "_id", type="bigint", pk=True, fk=ta, null=False, src=src),
                dict(name=tb + "_id", type="bigint", pk=True, fk=tb, null=False, src=src)])
            joins.append((jn, ta, tb, i))
            continue
        if many(ma):                                       # phía "từ" nhiều, phía "tới" một: khóa ngoại ở bảng "từ"
            owner, ref, nullable = ta, tb, mb.startswith("0")
        else:
            owner, ref, nullable = tb, ta, ma.startswith("0")
        owner_cls = a if owner == ta else b
        if owner_cls in PARENT and ERD_INHERITANCE.get(PARENT[owner_cls]) == "single_table":
            nullable = True                                # cột của một lớp con trong bảng chung: lớp con khác để rỗng
        col = ref + "_id"
        if any(cl["name"] == col for cl in tbl[owner]["cols"]):
            col = "%s_%s_id" % (ref, i)
        tbl[owner]["cols"].append(dict(name=col, type="bigint", pk=False, fk=ref, null=nullable, src=src))
    for t, (ref, cols, src) in TECH_TABLES.items():         # bảng kỹ thuật: không có class, khóa ngoại tới một bảng
        tbl[t] = dict(cls=None, src=src, cols=[
            dict(name="id", type="bigint", pk=True, fk=None, null=False, src="khóa chính thay thế (ER-21)")]
            + [dict(name=n, type=typ, pk=False, fk=None, null=not nn, src=s) for n, typ, nn, s in cols]
            + [dict(name=ref + "_id", type="bigint", pk=False, fk=ref, null=False, src=src)])
    return tbl, joins


def edges(tbl):
    """Mỗi khóa ngoại một đường: (bảng con, bảng cha, bội số phía cha, bội số phía con)."""
    out = []
    for i, (a, b, kind, ma, mb, src) in enumerate(RELATIONS):
        ta, tb = table_of(a), table_of(b)
        if (a, b) in ACLASS_OF:
            out.append((snake(ACLASS_OF[(a, b)]), ta, "1", "0..*"))
            out.append((snake(ACLASS_OF[(a, b)]), tb, "1", "0..*"))
        elif many(ma) and many(mb):
            jn = JOIN_TABLE_NAMES.get((a, b), "%s_%s" % (ta, tb))
            out.append((jn, ta, "1", "0..*"))
            out.append((jn, tb, "1", "0..*"))
        elif many(ma):
            out.append((ta, tb, mb, ma))
        else:
            out.append((tb, ta, ma, mb))
    out += [(t, ref, "1", "0..*") for t, (ref, _c, _s) in TECH_TABLES.items()]
    return out


def create_order(tbl):
    """Thứ tự CREATE TABLE: bảng được tham chiếu tạo trước bảng có khóa ngoại tới nó (giữ thứ tự gốc khi được)."""
    done, out = set(), []
    while len(out) < len(tbl):
        ready = [t for t in tbl if t not in done
                 and all(c["fk"] in done or c["fk"] == t for c in tbl[t]["cols"] if c["fk"])]
        if not ready:
            sys.exit("Khóa ngoại tạo vòng giữa các bảng: %s" % sorted(set(tbl) - done))
        done.add(ready[0])
        out.append(ready[0])
    return out


def ddl(tbl):
    lines = ["-- DS-02: DDL PostgreSQL sinh từ design/tools/domain_model.py bằng design/database/tools/gen_erd.py.",
             "-- Đề xuất, chờ duyệt: tên bảng snake_case, khóa chính thay thế id, cột trạng thái varchar(30),",
             "-- chưa có cột tenant (câu hỏi 6 của design/database/drawing-rules.md).", ""]
    for t in create_order(tbl):
        d = tbl[t]
        defs = []
        for c in d["cols"]:
            s = "  %s %s%s" % (c["name"], c["type"].upper(), "" if c["null"] else " NOT NULL")
            if c["name"] == "id":
                s += " GENERATED BY DEFAULT AS IDENTITY"
            defs.append(s)
        pks = [c["name"] for c in d["cols"] if c["pk"]]
        defs.append("  PRIMARY KEY (%s)" % ", ".join(pks))
        for c in d["cols"]:
            if c["fk"]:
                defs.append("  CONSTRAINT fk_%s_%s FOREIGN KEY (%s) REFERENCES %s (id)" % (t, c["name"], c["name"], c["fk"]))
        lines.append("CREATE TABLE %s (\n%s\n);\n" % (t, ",\n".join(defs)))
        for c in d["cols"]:                                # PostgreSQL không tự tạo chỉ mục cho khóa ngoại;
            if c["fk"] and c["name"] != pks[0]:           # cột đầu của khóa chính đã có chỉ mục của khóa chính
                lines.append("CREATE INDEX ix_%s_%s ON %s (%s);" % (t, c["name"], t, c["name"]))
        lines.append("")
    return "\n".join(lines)


def tsize(t, d):
    rows = ["PK FK " + c["name"] + "  " + c["type"] for c in d["cols"]]
    w = max([len(t) * CHAR_W + 30] + [len(r) * CHAR_W + 20 for r in rows])
    return w, HEAD_H + len(d["cols"]) * LINE_H + 10


def layout(rows, tbl):
    sizes = {t: tsize(t, tbl[t]) for r in rows for t in r}
    widths = [sum(sizes[t][0] for t in r) + GAP_X * (len(r) - 1) for r in rows]
    full = max(widths)
    geo, y = {}, MARGIN
    for r, rw in zip(rows, widths):
        gap = GAP_X + ((full - rw) / (len(r) - 1) if len(r) > 1 else 0)
        x = MARGIN + (0 if len(r) > 1 else (full - rw) / 2)
        rh = 0
        for t in r:
            w, h = sizes[t]
            geo[t] = (x, y, w, h)
            x += w + gap
            rh = max(rh, h)
        y += rh + GAP_Y
    return geo, full + 2 * MARGIN, y - GAP_Y + MARGIN


def clip(g, tx, ty):
    x, y, w, h = g
    cx, cy = x + w / 2, y + h / 2
    dx, dy = tx - cx, ty - cy
    s = min((w / 2) / abs(dx) if dx else 1e9, (h / 2) / abs(dy) if dy else 1e9)
    return cx + dx * s, cy + dy * s


def mark(p, q, mult):
    """Dấu crow's foot tại điểm p (trên biên bảng), hướng ra q."""
    ux, uy = q[0] - p[0], q[1] - p[1]
    n = math.hypot(ux, uy) or 1
    ux, uy = ux / n, uy / n
    vx, vy = -uy, ux
    out = []

    def bar(d):
        cx, cy = p[0] + ux * d, p[1] + uy * d
        out.append('<line x1="%.1f" y1="%.1f" x2="%.1f" y2="%.1f"/>' % (cx + vx * 7, cy + vy * 7, cx - vx * 7, cy - vy * 7))

    def circle(d):
        out.append('<circle cx="%.1f" cy="%.1f" r="5" fill="#ffffff"/>' % (p[0] + ux * d, p[1] + uy * d))

    def crow():
        base = (p[0] + ux * 12, p[1] + uy * 12)
        for k in (-1, 0, 1):
            out.append('<line x1="%.1f" y1="%.1f" x2="%.1f" y2="%.1f"/>' % (base[0], base[1], p[0] + vx * 8 * k, p[1] + vy * 8 * k))

    if many(mult):
        crow()
        (bar if mult.startswith("1") else circle)(18 if mult.startswith("1") else 20)
    else:
        bar(6)
        (bar if mult == "1" else circle)(12 if mult == "1" else 15)
    return out


def svg(name, rows, tbl, eds):
    geo, W, H = layout(rows, tbl)
    out = ['<svg xmlns="http://www.w3.org/2000/svg" width="%d" height="%d" viewBox="0 0 %d %d" font-family="%s" '
           'font-size="%d"><rect width="100%%" height="100%%" fill="#ffffff"/>' % (W, H, W, H, FONT, FS)]
    out.append('<g stroke="#000000" fill="none" stroke-width="1">')
    for child, parent, mp, mc in eds:
        if child not in geo or parent not in geo:
            continue
        gc, gp = geo[child], geo[parent]
        pc = clip(gc, gp[0] + gp[2] / 2, gp[1] + gp[3] / 2)
        pp = clip(gp, gc[0] + gc[2] / 2, gc[1] + gc[3] / 2)
        out.append('<line x1="%.1f" y1="%.1f" x2="%.1f" y2="%.1f" stroke-dasharray="6,4"/>' % (pc + pp))
        out += mark(pp, pc, mp) + mark(pc, pp, mc)
    out.append("</g>")
    for t in geo:
        x, y, w, h = geo[t]
        d = tbl[t]
        out.append('<rect x="%.1f" y="%.1f" width="%.1f" height="%.1f" rx="6" fill="#ffffff" stroke="#000000"/>' % (x, y, w, h))
        out.append('<line x1="%.1f" y1="%.1f" x2="%.1f" y2="%.1f" stroke="#000000"/>' % (x, y + HEAD_H, x + w, y + HEAD_H))
        out.append('<text x="%.1f" y="%.1f" text-anchor="middle" font-weight="bold" fill="#000000">%s</text>'
                   % (x + w / 2, y + 17, escape(t)))
        for k, c in enumerate(d["cols"]):
            key = ("PF" if c["pk"] and c["fk"] else "PK" if c["pk"] else "FK" if c["fk"] else "")
            yy = y + HEAD_H + 15 + k * LINE_H
            out.append('<text x="%.1f" y="%.1f" fill="#000000" font-weight="%s">%s</text>'
                       % (x + 8, yy, "bold" if c["pk"] else "normal", key))
            out.append('<text x="%.1f" y="%.1f" fill="#000000"%s>%s</text>'
                       % (x + 34, yy, ' text-decoration="underline"' if c["pk"] else "", escape(c["name"])))
            out.append('<text x="%.1f" y="%.1f" text-anchor="end" fill="#000000">%s%s</text>'
                       % (x + w - 8, yy, escape(c["type"]), "" if c["null"] else " (N)"))
    out.append("</svg>")
    path = OUT / ("erd-%s.svg" % name)
    path.write_text("\n".join(out), encoding="utf-8")
    if shutil.which("rsvg-convert"):
        subprocess.run(["rsvg-convert", "-z", "1.5", "-o", str(path.with_suffix(".png")), str(path)], check=True)
    return path


def main():
    tbl, joins = tables()
    (OUT / "schema.sql").write_text(ddl(tbl), encoding="utf-8")
    eds = edges(tbl)
    for name, rows in CLASS_DIAGRAMS:
        trows = []
        for r in rows:
            tr = []
            for c in r:
                t = table_of(c)
                if t and t not in tr and not any(t in x for x in trows):
                    tr.append(t)
            if tr:
                trows.append(tr)
        present = {t for r in trows for t in r}
        extra = [jn for jn, a, b, _i in joins if a in present and b in present]
        for t, (ref, _c, _s) in TECH_TABLES.items():      # bảng kỹ thuật đứng ngay bên phải bảng nó tham chiếu
            for r in trows:
                if ref in r:
                    r.insert(r.index(ref) + 1, t)
        if extra:
            trows.append(extra)
        p = svg(name.replace("class-", ""), trows, tbl, eds)
        print("Đã ghi %s và .png" % p.relative_to(ROOT))
    print("Đã ghi design/database/schema.sql: %d bảng" % len(tbl))


if __name__ == "__main__":
    main()
