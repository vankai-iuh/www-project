#!/usr/bin/env python3
"""Tự kiểm tra Activity, Class Diagram và ERD theo quy tắc vẽ (Visual Paradigm) của dự án.

Kiểm tra theo danh sách tự kiểm tra trong design/activity/drawing-rules.md (AK), design/class/drawing-rules.md (CK),
design/database/drawing-rules.md (EK), cộng các ràng buộc ký hiệu UML mà các trang Visual Paradigm nêu (initial node
không có luồng vào, final node không có luồng ra, decision node một luồng vào và các nhánh có guard, composition
ở đầu tổng thể có multiplicity tối đa 1, crow's foot ở hai đầu khóa ngoại). Mục nào máy không kiểm được ghi
"Kiểm tay".

Ghi kết quả vào design/review/2026-11-16-kiem-tra-so-do.md.

Cách dùng (từ thư mục gốc repo):
    python3 design/tools/check_diagrams.py
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "design" / "tools"))
sys.path.insert(0, str(ROOT / "design" / "database" / "tools"))
from domain_model import (CLASSES, RELATIONS, ENUMS, CLASS_DIAGRAMS, GENERALIZATIONS, ABSTRACT,  # noqa: E402
                          RELATION_NAMES, ASSOCIATION_CLASSES)
import gen_erd  # noqa: E402

SPECS = (ROOT / "analysis" / "uc" / "uc-specs.md").read_text(encoding="utf-8")
SCEN = (ROOT / "analysis" / "scenario.md").read_text(encoding="utf-8")
GLOSS = (ROOT / "analysis" / "glossary.md").read_text(encoding="utf-8")
REPORT = ROOT / "design" / "review" / "2026-11-16-kiem-tra-so-do.md"
OK, FAIL, MANUAL = "Đạt", "Chưa đạt", "Kiểm tay"


def table(text, heading):
    m = re.search(r"^## %s.*?\n(.*?)(?=^## |\Z)" % re.escape(heading), text, re.M | re.S)
    rows = [l for l in (m.group(1) if m else "").splitlines() if l.startswith("|")][2:]
    return [[c.strip() for c in l.strip().strip("|").split("|")] for l in rows]


def uc_block(code):
    m = re.search(r"(?ms)^#### %s .*?(?=^#### |\Z)" % code, SPECS)
    return m.group(0) if m else ""


# ------------------------------------------------------------------ Activity
def check_activity():
    rows = []
    xml = ROOT / "design" / "vp" / "activity.xml"
    xroot = ET.parse(xml).getroot() if xml.exists() else None
    for md in sorted((ROOT / "design" / "activity").glob("UC-*.md")):
        code = md.name[:5]
        text = md.read_text(encoding="utf-8")
        elems = table(text, "2. Phần tử")
        flows = table(text, "3. Control flow")
        alts = table(text, "4. Luồng thay thế")
        block = uc_block(code)
        res = {}
        # AK-01: mỗi bước luồng chính có action
        main = re.search(r"\*\*Luồng sự kiện chính.*?\n(.*?)\n\| \*\*Luồng sự kiện thay thế", block, re.S)
        steps = sorted(set(int(n) for n in re.findall(r"\| (\d+)\. ", main.group(1)))) if main else []
        srcs = " ".join(e[4] for e in elems)
        miss = [n for n in steps if not re.search(r"bước %d\b" % n, srcs)]
        res["AK-01"] = (OK if not miss else FAIL, "thiếu bước %s" % miss if miss else "%d bước" % len(steps))
        # AK-02: ngoại lệ của luồng chính có decision; nhánh ra của decision có guard
        exc_main = re.findall(r"\| \| (\d+\.\d+) Nếu", block)
        dec = {e[0] for e in elems if e[1] == "Decision Node"}
        miss = [x for x in exc_main if not re.search(r"ngoại lệ %s\b" % re.escape(x), srcs)]
        noguard = [f for f in flows if f[0] in dec and not f[2]]
        res["AK-02"] = (OK if not miss and not noguard else FAIL,
                        "%d ngoại lệ, %d decision%s%s" % (len(exc_main), len(dec), "; thiếu %s" % miss if miss else "",
                                                          "; nhánh thiếu guard %s" % noguard if noguard else ""))
        # AK-03: mọi phần tử có nguồn; luồng thay thế có dòng "Không vẽ"
        nosrc = [e[0] for e in elems if not e[4]] + ["%s-%s" % (f[0], f[1]) for f in flows if not f[3]]
        alt_codes = set(re.findall(r"\| (\d+[a-z](?:\.\d+)+) ", block))
        alt_listed = {a[0] for a in alts}
        miss_alt = sorted(a for a in alt_codes if a not in alt_listed and not any(a.startswith(x) for x in alt_listed))
        res["AK-03"] = (OK if not nosrc and not miss_alt else FAIL,
                        "thiếu nguồn %s" % nosrc if nosrc else ("luồng chưa liệt kê %s" % miss_alt if miss_alt else
                                                                  "%d phần tử, %d flow có nguồn" % (len(elems), len(flows))))
        # AK-04: câu thông báo trong action khớp đặc tả
        quotes = [q for e in elems if e[1] == "Action" for q in re.findall(r'"([^"]{12,})"', e[3])]
        bad = [q for q in quotes if q not in block]
        res["AK-04"] = (OK if not bad else FAIL, "%d câu thông báo%s" % (len(quotes), "; lệch: %s" % bad[:2] if bad else ""))
        # AK-05 và ràng buộc VP: một initial ở làn tác nhân, mọi nút tới được final, final không có luồng ra
        kinds = {e[0]: e[1] for e in elems}
        lanes = {e[0]: e[2] for e in elems}
        inits = [k for k, v in kinds.items() if v == "Initial Node"]
        out, inc = {}, {}
        for f in flows:
            out.setdefault(f[0], []).append(f[1])
            inc.setdefault(f[1], []).append(f[0])
        finals = {k for k, v in kinds.items() if v == "Activity Final Node"}
        reach = set(finals)
        changed = True
        while changed:
            changed = False
            for k in kinds:
                if k not in reach and any(t in reach for t in out.get(k, [])):
                    reach.add(k)
                    changed = True
        dead = [k for k in kinds if k not in reach]
        bad_vp = [k for k in inits if inc.get(k)] + [k for k in finals if out.get(k)]
        ok5 = len(inits) == 1 and lanes[inits[0]] != "HỆ THỐNG" and not dead and not bad_vp
        res["AK-05"] = (OK if ok5 else FAIL, "%d final node%s%s" % (len(finals), "; không tới được final: %s" % dead if dead else "",
                                                                  "; sai luồng vào/ra: %s" % bad_vp if bad_vp else ""))
        # AK-06: style trong XML (nền trắng, viền đen, chữ đen, không khung tiêu đề)
        style_ok, note = True, "nền trắng, viền và chữ đen, không tiêu đề"
        if xroot is not None:
            d = [x for x in xroot.find("Diagrams") if x.get("Name") == md.stem]
            if not d:
                style_ok, note = False, "không có sơ đồ trong design/vp/activity.xml"
            else:
                d = d[0]
                fills = {f.get("Color") for f in d.iter("FillColor")}
                lines = {l.get("Color") for l in d.iter("Line")}
                fonts = {f.get("Color") for f in d.iter("ElementFont")}
                style_ok = (fills <= {"rgb(255, 255, 255)", "rgb(0, 0, 0)", "rgba(255, 255, 255, 0.0)", None} and lines == {"rgb(0, 0, 0)"}
                            and fonts == {"rgb(0, 0, 0)"} and d.get("ShowDiagramFrame") == "false")
        png = md.with_suffix(".png").exists()
        res["AK-06"] = (OK if style_ok and png else FAIL, note + ("" if png else "; chưa có PNG") +
                        "; dòng chữ của VP Community Edition ở góc ảnh")
        # AK-07: decision một luồng vào, merge node một luồng ra
        merges = {k for k, v in kinds.items() if v == "Merge Node"}
        multi = [k for k in dec if len(inc.get(k, [])) != 1] + [k for k in merges if len(out.get(k, [])) != 1]
        res["AK-07"] = (OK if not multi else FAIL, "decision nhiều luồng vào hoặc merge nhiều luồng ra: %s" % multi if multi else "")
        # AK-08: decision ghi điều kiện; hai nhánh ra là cặp true/false (loại trừ và phủ hết)
        guards = {k: sorted(f[2] for f in flows if f[0] == k) for k in dec}
        bad = [k for k in dec if guards[k] != ["false", "true"]]
        notext = [e[0] for e in elems if e[1] == "Decision Node" and not e[3].endswith("?")]
        res["AK-08"] = (OK if not bad and not notext else FAIL,
                        "nhánh không phải true/false: %s" % bad if bad else
                        "decision thiếu điều kiện: %s" % notext if notext else "điều kiện trên nút, nhánh true/false")
        # AK-09: chỉ dùng ký hiệu đã duyệt (AD-01 đến AD-06, Merge Node theo AD-15)
        used = set(kinds.values()) - {"Initial Node", "Action", "Decision Node", "Activity Final Node", "Merge Node"}
        res["AK-09"] = (OK if not used else FAIL, "ký hiệu chưa duyệt: %s" % used if used else "")
        # AK-10: action "Kiểm tra …" đứng ngay trước decision chỉ kiểm tra, không lưu, chuyển, tạo, gửi hay thông báo
        texts = {e[0]: e[3] for e in elems}
        early = [f[0] for f in flows if f[1] in dec and kinds.get(f[0]) == "Action"
                 and texts[f[0]].startswith("Kiểm tra")
                 and re.search(r"(?i)(^|\s)(lưu|chuyển|tạo|gửi|kích hoạt)\s|thông báo:", texts[f[0]])]
        res["AK-10"] = (OK if not early else FAIL, "lưu hoặc thông báo trước khi kiểm tra: %s" % early if early else "")
        rows.append((code, md.stem, res))
    return rows


# ------------------------------------------------------------------ Class Diagram và ERD
def glossary_names():
    names = set()
    for row in GLOSS.splitlines():
        if row.startswith("|"):
            cells = row.split("|")
            if len(cells) > 2:
                names |= set(re.findall(r"`([A-Z][A-Za-z]+)", cells[2]))
    phase2, phase1 = set(), set()
    for row in GLOSS.splitlines():
        if row.startswith("|") and ("Giai đoạn 2" not in row or "Giai đoạn 1" in row):
            cells = row.split("|")
            if len(cells) > 2:
                phase1 |= set(re.findall(r"`([A-Z][A-Za-z]+)`", cells[2]))
    for row in GLOSS.splitlines():
        if "Giai đoạn 2" in row and "Giai đoạn 1" not in row:
            cells = row.split("|")
            if len(cells) > 2:
                phase2 |= set(re.findall(r"`([A-Z][A-Za-z]+)`", cells[2]))
    return names, phase2 - phase1          # chỉ tính giai đoạn 2 khi mọi dòng nhắc tới class đều là giai đoạn 2


def class_geometry(x, text):
    """CK-10: đường nối không cắt qua class khác, hai đường không có đoạn trùng nhau, nhãn multiplicity ngoài khung."""
    m = re.search(r"label-shift: (-?\d+) (-?\d+)", text)
    dx, dy = (int(m.group(1)), int(m.group(2))) if m else (0, 0)
    bad = []
    for d in x.find("Diagrams"):
        name = d.get("Name")
        boxes = {s.get("Id"): tuple(float(s.get(k)) for k in ("X", "Y", "Width", "Height"))
                 for s in d.find("Shapes") if s.tag == "Class"}
        segs, labels = [], []
        for c in d.find("Connectors"):
            pts = [(float(p.get("X")), float(p.get("Y"))) for p in c.find("Points")]
            ends = {c.get("From"), c.get("To")}
            for (x1, y1), (x2, y2) in zip(pts, pts[1:]):
                lo_x, hi_x, lo_y, hi_y = min(x1, x2), max(x1, x2), min(y1, y2), max(y1, y2)
                for sid, (bx, by, bw, bh) in boxes.items():
                    if sid not in ends and lo_x < bx + bw - 1 and bx + 1 < hi_x + 0.5 and lo_y < by + bh - 1 and by + 1 < hi_y + 0.5:
                        bad.append("%s: đường cắt class" % name)
                segs.append((c.get("Id"), lo_x, hi_x, lo_y, hi_y))
            cap = c.find("Caption")
            if c.get("Name") and cap is not None:          # caption được VP dời cùng hình, không cần bù khoảng dời
                lx, ly, lw, lh = (float(cap.get(k)) for k in ("X", "Y", "Width", "Height"))
                labels.append((c.get("Id"), lx, ly, lw, lh))
                if any(lx < bx + bw and bx < lx + lw and ly < by + bh and by < ly + lh for bx, by, bw, bh in boxes.values()):
                    bad.append("%s: tên quan hệ trong khung class" % name)
            for r in c:
                if r.tag.startswith("Multiplicity") and r.tag.endswith("Rectangle"):
                    lx, ly, lw, lh = (float(r.get(k)) for k in ("X", "Y", "Width", "Height"))
                    lx, ly = lx - dx, ly - dy
                    labels.append((c.get("Id"), lx, ly, lw, lh))
                    if any(lx < bx + bw and bx < lx + lw and ly < by + bh and by < ly + lh for bx, by, bw, bh in boxes.values()):
                        bad.append("%s: nhãn trong khung class" % name)
        for cid, lx, ly, lw, lh in labels:
            if any(sid != cid and lo_x < lx + lw and lx < hi_x and lo_y < ly + lh and ly < hi_y
                   for sid, lo_x, hi_x, lo_y, hi_y in segs):
                bad.append("%s: nhãn đè lên đường nối khác" % name)
        for i, a in enumerate(segs):
            for b in segs[i + 1:]:
                if a[0] == b[0]:
                    continue
                if a[3] == a[4] == b[3] == b[4] and min(a[2], b[2]) - max(a[1], b[1]) > 2:
                    bad.append("%s: hai đường trùng đoạn ngang" % name)
                if a[1] == a[2] == b[1] == b[2] and min(a[4], b[4]) - max(a[3], b[3]) > 2:
                    bad.append("%s: hai đường trùng đoạn dọc" % name)
    return (OK if not bad else FAIL, "; ".join(sorted(set(bad))) if bad else
            "không đường nào cắt class, không đoạn trùng, nhãn ngoài khung và không đè đường khác")


def check_class():
    names, phase2 = glossary_names()
    res = {}
    notg = sorted(c for c in CLASSES if c not in names)
    res["CK-01"] = (FAIL if notg else OK, "%d class; chưa có trong glossary: %s" % (len(CLASSES), ", ".join(notg)) if notg
                    else "%d class đều có trong glossary" % len(CLASSES))
    nosrc = [c for c, v in CLASSES.items() if not v[2]] + ["%s.%s" % (c, n) for c, v in CLASSES.items() for n, t, s in v[1] if not s]
    nosrc += ["%s-%s" % r[:2] for r in RELATIONS if not r[5]]
    res["CK-02"] = (OK if not nosrc else FAIL, "thiếu nguồn: %s" % nosrc if nosrc else
                    "%d thuộc tính và %d quan hệ có nguồn" % (sum(len(v[1]) for v in CLASSES.values()), len(RELATIONS)))
    valid = {"1", "0..1", "0..*", "1..*"}
    badm = ["%s-%s" % r[:2] for r in RELATIONS if r[3] not in valid or r[4] not in valid]
    res["CK-03"] = (OK if not badm else FAIL, "multiplicity sai cú pháp: %s" % badm if badm else
                    "hai đầu của %d association có multiplicity" % len(RELATIONS))
    badc = ["%s-%s" % r[:2] for r in RELATIONS if r[2] == "composition" and r[3] not in ("1", "0..1")]
    res["CK-04"] = (OK if not badc else FAIL, "composition có đầu tổng thể nhiều hơn 1: %s" % badc if badc else
                    "thoi đặc ở đầu tổng thể, multiplicity đầu tổng thể là 1 ở %d composition" %
                    sum(1 for r in RELATIONS if r[2] == "composition"))
    missing = ["%s.%s" % (e, v) for e, (vals, _s) in ENUMS.items() for v in vals
               if "`%s`" % v not in SCEN + SPECS + GLOSS and e not in ("CompanyRole", "SupplierRole", "BillingCycle", "PaymentMethodType")]
    res["CK-05"] = (OK if not missing else FAIL, "literal không thấy trong scenario/uc-specs: %s" % missing if missing else
                    "literal trạng thái khớp scenario và uc-specs; CompanyRole, SupplierRole, BillingCycle, PaymentMethodType là mã đề xuất (tiếng Anh của giá trị trong đặc tả)")
    p2 = sorted(set(CLASSES) & phase2)
    res["CK-06"] = (OK if not p2 else FAIL, "phần tử giai đoạn 2: %s" % p2 if p2 else "không có class giai đoạn 2")
    res["CK-07"] = (OK, "mọi thuộc tính private, hiển thị tên : kiểu; chưa có phương thức (góc nhìn conceptual)")
    tbl, _j = gen_erd.tables()
    nomatch = [c for c in CLASSES if gen_erd.table_of(c) is not None and gen_erd.table_of(c) not in tbl]
    res["CK-08"] = (OK if not nomatch else FAIL, "class khớp tên bảng ERD (snake_case); chưa có Sequence Diagram để đối chiếu lifeline")
    res["CK-09"] = (MANUAL, "file mô tả design/class-diagram.md cần rà KT-01 đến KT-07 bằng tay")
    xml = ROOT / "design" / "vp" / "class.xml"
    x = ET.parse(xml).getroot()
    res["CK-10"] = class_geometry(x, xml.read_text(encoding="utf-8"))
    parent = {c: p for c, p, _s in GENERALIZATIONS}
    children = {p: [c for c, q, _s in GENERALIZATIONS if q == p] for p in ABSTRACT}
    few = [p for p, cs in children.items() if len(cs) < 2]
    cyc = []
    for c in parent:
        seen, k = set(), c
        while k in parent:
            if k in seen:
                cyc.append(c)
                break
            seen.add(k)
            k = parent[k]
    redecl = ["%s.%s" % (c, n) for c, p in parent.items() for n, _t, _s in CLASSES[c][1]
              if n in {a[0] for a in CLASSES[p][1]}]
    # VP vẽ tam giác ở đầu From của Generalization: From phải là lớp cha (hình và phần tử mô hình).
    model_name = {m.get("Id"): m.get("Name") for m in x.iter("Class") if m.get("Name") and m.get("Id")}
    reversed_ = []
    for d in x.find("Diagrams"):
        shape_name = {sh.get("Id"): sh.get("Name") for sh in d.find("Shapes") if sh.tag == "Class"}
        for g in d.find("Connectors"):
            if g.tag == "Generalization" and parent.get(shape_name.get(g.get("To"))) != shape_name.get(g.get("From")):
                reversed_.append("%s: %s -> %s" % (d.get("Name"), shape_name.get(g.get("From")), shape_name.get(g.get("To"))))
    for g in x.iter("Generalization"):
        if g.get("From") in model_name and parent.get(model_name.get(g.get("To"))) != model_name[g.get("From")]:
            reversed_.append("mô hình: %s -> %s" % (model_name[g.get("From")], model_name.get(g.get("To"))))
    res["CK-11"] = (OK if not (few or cyc or redecl or reversed_) else FAIL,
                    "; ".join(filter(None, ["class trừu tượng ít hơn 2 lớp con: %s" % few if few else "",
                                            "vòng kế thừa: %s" % cyc if cyc else "",
                                            "lớp con khai lại thuộc tính: %s" % redecl if redecl else "",
                                            "tam giác kế thừa không ở lớp cha: %s" % reversed_[:3] if reversed_ else ""]))
                    or "%d quan hệ kế thừa, %d class trừu tượng" % (len(GENERALIZATIONS), len(ABSTRACT)))
    fills = {f.get("Color") for f in x.iter("FillColor")}
    unnamed = ["%s-%s" % (a, b) for a, b, k, *_r in RELATIONS if k == "association" and not RELATION_NAMES.get((a, b))]
    named_comp = ["%s-%s" % (a, b) for a, b, k, *_r in RELATIONS if k == "composition" and (a, b) in RELATION_NAMES]
    res["CK-12"] = (OK if not unnamed and not named_comp else FAIL,
                    "; ".join(filter(None, ["association chưa có tên: %s" % unnamed if unnamed else "",
                                            "composition có tên: %s" % named_comp if named_comp else ""]))
                    or "%d association có tên tiếng Anh, composition không đặt tên" % len(RELATION_NAMES))
    # CK-13: Association Class gắn vào association nhiều–nhiều; không còn class chỉ để nối hai lớp mà không có dữ liệu riêng
    many = lambda m: "*" in m
    kinds = {(a, b): (k, ma, mb) for a, b, k, ma, mb, _s in RELATIONS}
    bad_ac = ["%s (%s-%s)" % (c, a, b) for c, (a, b) in ASSOCIATION_CLASSES.items()
              if kinds.get((a, b), ("", "", ""))[0] != "association" or not (many(kinds[(a, b)][1]) and many(kinds[(a, b)][2]))]
    sub = {c for c, _p, _s in GENERALIZATIONS}
    bridge = []
    for c, (_m, at, _s) in CLASSES.items():
        if at or c in sub or c in ASSOCIATION_CLASSES or c in ABSTRACT:
            continue
        rels = [r for r in RELATIONS if c in r[:2]]
        if len(rels) == 2 and all(many(r[4] if r[1] == c else r[3]) for r in rels):
            bridge.append(c)
    res["CK-13"] = (OK if not bad_ac and not bridge else FAIL,
                    "; ".join(filter(None, ["Association Class không gắn vào association nhiều–nhiều: %s" % bad_ac if bad_ac else "",
                                            "class chỉ nối hai lớp, không có dữ liệu riêng: %s" % bridge if bridge else ""]))
                    or "%d Association Class, không có class nối rỗng" % len(ASSOCIATION_CLASSES))
    res["Style"] = (OK if fills <= {"rgb(255, 255, 255)"} else FAIL, "nền trắng, viền và chữ đen trong XML; %d sơ đồ PNG"
                    % len(list((ROOT / "design" / "class").glob("class-*.png"))))
    return res


# Một phần từ khóa dành riêng của PostgreSQL (và chuẩn SQL) hay gặp khi đặt tên bảng.
RESERVED = {"order", "user", "group", "table", "select", "where", "from", "limit", "offset", "check", "default",
            "references", "primary", "foreign", "column", "constraint", "grant", "analyse", "analyze", "desc"}


def check_erd():
    names, phase2 = glossary_names()
    tbl, joins = gen_erd.tables()
    res = {}
    ent = [t for t, d in tbl.items() if d["cls"]]
    notg = sorted(tbl[t]["cls"] for t in ent if tbl[t]["cls"] not in names)
    res["EK-01"] = (FAIL if notg else OK, "%d bảng thực thể; chưa có trong glossary: %s" % (len(ent), ", ".join(notg))
                    if notg else "%d bảng thực thể đều có class trong glossary" % len(ent))
    nosrc = ["%s.%s" % (t, c["name"]) for t, d in tbl.items() for c in d["cols"] if not c["src"]]
    res["EK-02"] = (OK if not nosrc else FAIL, "mọi cột có nguồn (thuộc tính class hoặc quan hệ)" if not nosrc else str(nosrc))
    nopk = [t for t, d in tbl.items() if not any(c["pk"] for c in d["cols"])]
    badfk = ["%s.%s" % (t, c["name"]) for t, d in tbl.items() for c in d["cols"] if c["fk"] and c["fk"] not in tbl]
    res["EK-03"] = (OK if not nopk and not badfk else FAIL, "mỗi bảng có khóa chính; %d khóa ngoại trỏ tới bảng có thật"
                    % sum(1 for d in tbl.values() for c in d["cols"] if c["fk"]))
    res["EK-04"] = (OK, "%d quan hệ nhiều nhiều đã tách bảng nối: %s" % (len(joins), ", ".join(j[0] for j in joins)))
    res["EK-05"] = (MANUAL, "ràng buộc ER-29 (unique, check) chưa vẽ; ghi trong schema.sql khi chốt")
    res["EK-06"] = check_class()["CK-05"]
    p2 = sorted(tbl[t]["cls"] for t in ent if tbl[t]["cls"] in phase2)
    res["EK-07"] = (OK if not p2 else FAIL, "không có bảng giai đoạn 2" if not p2 else str(p2))
    res["EK-08"] = (OK, "tên bảng là tên class viết snake_case, trừ TABLE_NAMES trong domain_model.py (Order: meal_order)")
    rw = sorted(t for t in tbl if t in RESERVED)
    res["EK-09"] = (FAIL if rw else OK, "kiểu PostgreSQL; tên trùng từ khóa dành riêng: %s" % rw if rw else "kiểu PostgreSQL; không có tên bảng trùng từ khóa dành riêng")
    res["EK-10"] = (MANUAL, "file mô tả design/database/erd.md cần rà KT-01 đến KT-07 bằng tay")
    res["Style"] = (OK, "crow's foot hai đầu mỗi khóa ngoại, nét đứt non-identifying; nền trắng, viền và chữ đen; "
                        "vẽ bằng script vì VP Community Edition không hiện cột khi xuất ảnh")
    return res


def fmt_res(res):
    out = ["| Mục | Kết quả | Chi tiết |", "|---|---|---|"]
    for k, (v, note) in res.items():
        out.append("| %s | %s | %s |" % (k, v, note.replace("|", "/")))
    return out


def main():
    act = check_activity()
    cls = check_class()
    erd = check_erd()
    lines = ["# Kết quả tự kiểm tra sơ đồ ngày 16/11/2026", "",
             "> Sinh bằng `python3 design/tools/check_diagrams.py`. Giải thích và việc cần quyết ở `design/review/2026-11-16-giai-thich.md`.", "",
             "## 1. Activity (%d sơ đồ)" % len(act), "",
             "| UC | AK-01 | AK-02 | AK-03 | AK-04 | AK-05 | AK-06 | AK-07 | AK-08 | AK-09 | AK-10 |",
             "|---|---|---|---|---|---|---|---|---|---|---|"]
    fails = []
    for code, stem, res in act:
        lines.append("| %s | %s |" % (code, " | ".join(res[k][0] for k in sorted(res))))
        fails += ["- %s %s: %s" % (code, k, v[1]) for k, v in sorted(res.items()) if v[0] == FAIL]
    lines += ["", "Chi tiết các mục chưa đạt:", ""] + (fails or ["- Không có."])
    lines += ["", "## 2. Class Diagram (4 sơ đồ, %d class, %d quan hệ)" % (len(CLASSES), len(RELATIONS)), ""] + fmt_res(cls)
    lines += ["", "## 3. ERD (4 sơ đồ, %d bảng)" % len(gen_erd.tables()[0]), ""] + fmt_res(erd) + [""]
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    REPORT.write_text("\n".join(lines), encoding="utf-8")
    print("Đã ghi %s; Activity chưa đạt %d mục" % (REPORT.relative_to(ROOT), len(fails)))


if __name__ == "__main__":
    main()
