#!/usr/bin/env python3
"""Sinh bảng truy vết Activity (design/activity/UC-xx-*.md) từ đặc tả analysis/uc/uc-specs.md.

Áp dụng quy tắc ánh xạ của design/activity/drawing-rules.md:
- AD-19: mỗi bước của luồng chính là một action, ở làn của tác nhân thực hiện bước đó.
- AD-20: mỗi ngoại lệ "N.k Nếu …" của luồng chính là một decision node đặt ngay trước action của bước N;
  nhánh thỏa điều kiện là action thông báo (câu thông báo chép nguyên văn, AD-21), rồi tới final node
  ("kết thúc use case") hoặc quay về action của bước được nêu ("quay lại bước X").
- AD-22: luồng thay thế và ngoại lệ của luồng thay thế không vẽ, liệt kê với ghi chú "Không vẽ".
Trên sơ đồ bỏ phần ví dụ "(vd …)" và các mã dẫn chiếu nội bộ trong ngoặc (WR-51); câu thông báo giữ nguyên.

Cách dùng (từ thư mục gốc repo):
    python3 design/activity/tools/gen_trace_from_specs.py [UC-04 ...] [--force]

Không ghi đè file đã có, trừ khi file có dòng "Sinh tự động" hoặc dùng --force. UC-13 (mẫu thí điểm,
soạn tay) không bị ghi đè.
"""
import re
import sys
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
SPECS = ROOT / "analysis" / "uc" / "uc-specs.md"
ACT = ROOT / "design" / "activity"
KEEP = {"UC-13"}                      # soạn tay, không sinh lại
SYSTEM = "HỆ THỐNG"
LANE_NAME = {"Khách": "KHÁCH", "Người dùng": "NGƯỜI DÙNG", "Quản trị nền tảng": "QUẢN TRỊ NỀN TẢNG",
             "NCC": "NHÀ CUNG CẤP", "Admin doanh nghiệp": "ADMIN DOANH NGHIỆP",
             "Nhân viên": "NHÂN VIÊN DOANH NGHIỆP", "Bộ hẹn giờ": "BỘ HẸN GIỜ"}
SUBJECTS = [("Bộ hẹn giờ", "BỘ HẸN GIỜ"), ("Admin doanh nghiệp", "ADMIN DOANH NGHIỆP"), ("Admin", "ADMIN DOANH NGHIỆP"),
            ("NCC", "NHÀ CUNG CẤP")]
CODE = r"(?:BR|Q|G|S|ADR|NFR|FR|UC)-\d+(?:\.\d+)?"


def slug(s):
    s = unicodedata.normalize("NFD", s.replace("đ", "d").replace("Đ", "D"))
    s = "".join(c for c in s if unicodedata.category(c) != "Mn").lower()
    return re.sub(r"[^a-z0-9]+", "-", s).strip("-")


def cells(line):
    parts = [c.strip() for c in line.strip().strip("|").split("|")]
    return (parts + ["", ""])[:2]


def clean(text):
    """Câu trên sơ đồ: bỏ mã, ví dụ trong ngoặc, dấu ` ; giữ câu thông báo."""
    t = text.replace("`", "")
    t = re.sub(r"\s*\((?:vd|ví dụ)[^()]*\)", "", t)
    t = re.sub(r"\s*\([^()]*%s[^()]*\)" % CODE, "", t)
    t = re.sub(r"\s+", " ", t).strip()
    return t


def strip_subject(text):
    t = re.sub(r"^(Hệ thống|Bộ hẹn giờ|Admin doanh nghiệp|Admin|NCC|Nhân viên|Người dùng|Khách|Quản trị nền tảng)\s+", "", text)
    return t[:1].upper() + t[1:] if t else t


def parse_uc(block):
    title = block.split("\n")[0].strip()
    code, name = title.split(" ", 1)
    actor_line = re.search(r"\*\*Actor:\*\* \| (.+?) \|", block).group(1)
    m = re.search(r"\*\*Luồng sự kiện chính.*?\n(.*?)\n\| \*\*Luồng sự kiện thay thế.*?\n(.*?)\n\| \*\*Luồng sự kiện ngoại lệ.*?\n(.*?)(?:\n\n|\Z)",
                  block, re.S)
    main_rows, alt_rows, exc_rows = (m.group(i).split("\n") for i in (1, 2, 3))
    header = cells(main_rows[0])[0].strip("*")
    default_lane = LANE_NAME.get(header, header.upper())
    steps = []
    for line in main_rows[1:]:
        left, right = cells(line)
        for col, txt in ((0, left), (1, right)):
            mm = re.match(r"^(\d+)\. (.+)$", txt)
            if not mm:
                continue
            n, body = int(mm.group(1)), mm.group(2)
            if col == 1:
                lane = SYSTEM
            elif header == "Tác nhân":
                # chủ ngữ là tên tác nhân xuất hiện sớm nhất trong câu (vd "Sau khi …, NCC mở bảng kê")
                hits = [(body.find(s), ln) for s, ln in SUBJECTS if body.find(s) >= 0]
                lane = min(hits)[1] if hits else "ADMIN DOANH NGHIỆP"
            else:
                lane = default_lane
            steps.append(dict(n=n, lane=lane, raw=body))
    steps.sort(key=lambda s: s["n"])
    alts = []
    for line in alt_rows[1:]:
        for txt in cells(line):
            mm = re.match(r"^(\d+[a-z](?:\.\d+)+) (.+)$", txt)
            if mm:
                alts.append((mm.group(1), mm.group(2)))
    excs, exc_alt = [], []
    for line in exc_rows:
        txt = cells(line)[1] or cells(line)[0]
        mm = re.match(r"^(\d+[a-z]?(?:\.\d+)+) (.+)$", txt)
        if not mm:
            continue
        num, body = mm.group(1), mm.group(2)
        if re.match(r"^\d+\.\d+$", num):
            excs.append((num, body))
        else:
            exc_alt.append((num, body))
    return dict(code=code, name=name, actor_line=actor_line, steps=steps, alts=alts, excs=excs, exc_alt=exc_alt)


def build(uc):
    lanes = []
    for s in uc["steps"]:
        if s["lane"] != SYSTEM and s["lane"] not in lanes:
            lanes.append(s["lane"])
    lanes.append(SYSTEM)
    elems, flows = [], []
    first_lane = uc["steps"][0]["lane"]
    elems.append(dict(code="I1", kind="Initial Node", lane=first_lane, text="", src="Bắt đầu luồng chính (AD-01)"))
    step_code = {s["n"]: "A%d" % s["n"] for s in uc["steps"]}
    exc_by_step = {}
    for num, body in uc["excs"]:
        exc_by_step.setdefault(int(num.split(".")[0]), []).append((num, body))
    prev, prev_guard, prev_src = "I1", "", "luồng chính"
    nf = 0
    pending = []                       # (D code, E code, target)
    def add_decisions(n):
        nonlocal prev, prev_guard, prev_src, nf
        for num, body in exc_by_step.get(n, []):
            mm = re.match(r"^Nếu (.+?)\. (.+)$", body)
            cond, rest = (mm.group(1), mm.group(2)) if mm else (body, "")
            d = "D" + num.replace(".", "_")
            e = "E" + num.replace(".", "_")
            elems.append(dict(code=d, kind="Decision Node", lane=SYSTEM, text="", src="ngoại lệ %s" % num))
            flows.append((prev, d, prev_guard, prev_src or "luồng chính"))
            msg = re.search(r'thông báo: ("[^"]*")', rest)
            if msg:
                extra = rest[msg.end():]
                extra = re.sub(r"\s*(và|,)?\s*(kết thúc use case|quay lại bước \d+.*|tiếp tục bước \d+.*)\.?$", "", extra).strip(" ,")
                text = "Thông báo %s" % msg.group(1) + ((" " + clean(extra)) if extra else "")
                text = text.rstrip(".") + ("." if not text.endswith('"') else "")
            else:
                text = clean(re.sub(r"\s*(và\s+)?(kết thúc use case|quay lại bước.*|tiếp tục bước.*)$", "", rest)).rstrip(".;, ") + "."
                text = strip_subject(text)
            elems.append(dict(code=e, kind="Action", lane=SYSTEM, text=text, src="ngoại lệ %s" % num))
            guard = clean(cond)
            guard = guard[:1].upper() + guard[1:]
            flows.append((d, e, guard, "ngoại lệ %s (\"Nếu %s\")" % (num, cond)))
            back = re.search(r"(quay lại|tiếp tục) bước (\d+)", rest)
            if back and int(back.group(2)) in step_code:
                pending.append((e, step_code[int(back.group(2))], "ngoại lệ %s (\"%s bước %s\")" % (num, back.group(1), back.group(2))))
            else:
                nf += 1
                f = "F%d" % nf
                elems.append(dict(code=f, kind="Activity Final Node", lane=SYSTEM, text="", src="ngoại lệ %s (kết thúc use case)" % num))
                flows.append((e, f, "", "ngoại lệ %s" % num))
            prev, prev_guard, prev_src = d, "Ngược lại", "phủ định ngoại lệ %s, đi tiếp luồng chính" % num

    for s in uc["steps"]:
        text = strip_subject(clean(s["raw"]))
        if not text.endswith((".", '"')):
            text += "."
        # Bước chỉ kiểm tra: nút quyết định đặt sau action kiểm tra; bước khác: đặt trước action.
        check_step = s["lane"] == SYSTEM and text.startswith("Kiểm tra")
        if not check_step:
            add_decisions(s["n"])
        a = step_code[s["n"]]
        elems.append(dict(code=a, kind="Action", lane=s["lane"], text=text, src="bước %d" % s["n"]))
        flows.append((prev, a, prev_guard, prev_src or "luồng chính"))
        prev, prev_guard, prev_src = a, "", "luồng chính"
        if check_step:
            add_decisions(s["n"])
    nf += 1
    fend = "F%d" % nf
    elems.append(dict(code=fend, kind="Activity Final Node", lane=elems[-1]["lane"], text="",
                      src="kết thúc luồng chính sau bước %d" % uc["steps"][-1]["n"]))
    flows.append((prev, fend, prev_guard, prev_src if prev_guard else "kết thúc luồng chính"))
    flows.extend((e, t, "", src) for e, t, src in pending)
    return lanes, elems, flows


def write_md(uc, lanes, elems, flows):
    stem = "%s-%s" % (uc["code"], slug(uc["name"]))
    path = ACT / (stem + ".md")
    if path.exists() and "--force" not in sys.argv:
        if uc["code"] in KEEP or "Sinh tự động" not in path.read_text(encoding="utf-8"):
            return None
    lane_src = {SYSTEM: "AD-04"}
    out = ["# Activity: %s %s" % (uc["code"], uc["name"]), "",
           "> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ %s trong `analysis/uc/uc-specs.md` "
           "(ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này "
           "thì xóa dòng \"Sinh tự động\" để script không ghi đè." % uc["code"], "",
           "| | |", "|---|---|",
           "| UC | %s %s, `analysis/uc/uc-specs.md` |" % (uc["code"], uc["name"]),
           "| Ảnh | `design/activity/%s.png` (xuất từ Visual Paradigm) |" % stem,
           "| Project VP | `design/vp/activity.vpp`, sơ đồ \"%s\"; XML nguồn `design/vp/activity.xml` |" % stem,
           "| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |", "",
           "![%s activity](%s.png)" % (uc["code"], stem), "",
           "Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py %s`." % uc["code"], "",
           "## 1. Làn", "", "| Làn | Nguồn |", "|---|---|"]
    for ln in lanes:
        out.append("| %s | %s |" % (ln, lane_src.get(ln, "Dòng Actor: %s" % uc["actor_line"].replace("|", "/"))))
    out += ["", "## 2. Phần tử", "", "| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |", "|---|---|---|---|---|"]
    for e in elems:
        out.append("| %s | %s | %s | %s | %s |" % (e["code"], e["kind"], e["lane"],
                                                   e["text"] if e["kind"] == "Action" else "(không ghi chữ)" if e["kind"] == "Decision Node" else "",
                                                   e["src"]))
    out += ["", "## 3. Control flow", "", "| Từ | Tới | Guard | Nguồn trong đặc tả |", "|---|---|---|---|"]
    for a, b, g, src in flows:
        out.append("| %s | %s | %s | %s |" % (a, b, g, src.replace("|", "/")))
    out += ["", "## 4. Luồng thay thế không vẽ (AD-22)", "", "| Luồng | Nội dung | Ghi chú |", "|---|---|---|"]
    for num, body in uc["alts"] + uc["exc_alt"]:
        out.append("| %s | %s | Không vẽ |" % (num, body.replace("|", "/")))
    if not uc["alts"] and not uc["exc_alt"]:
        out.append("| | Không có | |")
    out += ["", "## 5. Câu hỏi còn mở", "",
            "- Guard của nhánh đi tiếp ghi \"Ngược lại\" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.",
            "- Action bỏ phần ví dụ \"(vd …)\" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.", "",
            "## 6. Kết quả rà ảnh", "", "Xem `design/review/2026-11-16-kiem-tra-so-do.md`.", ""]
    path.write_text("\n".join(out), encoding="utf-8")
    return path


def main():
    want = [a for a in sys.argv[1:] if a.startswith("UC-")]
    text = SPECS.read_text(encoding="utf-8")
    for block in re.split(r"(?m)^#### ", text)[1:]:
        uc = parse_uc(block)
        if (want and uc["code"] not in want) or uc["code"] in KEEP:
            continue
        lanes, elems, flows = build(uc)
        p = write_md(uc, lanes, elems, flows)
        print("%s: %d phần tử, %d control flow, %d luồng không vẽ%s" % (
            uc["code"], len(elems), len(flows), len(uc["alts"]) + len(uc["exc_alt"]), "" if p else " (giữ file cũ)"))


if __name__ == "__main__":
    main()
