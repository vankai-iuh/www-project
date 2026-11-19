#!/usr/bin/env python3
"""Vẽ Activity Diagram trong Visual Paradigm (VP) từ bảng truy vết của từng UC (ADR-005, AD-29).

Đầu vào: design/activity/UC-xx-*.md (mục "1. Làn", "2. Phần tử", "3. Control flow",
khung ở design/activity/_template.md). Script tự đặt toạ độ theo quy tắc bố cục AD-30 của
design/activity/drawing-rules.md, ghi file XML theo định dạng "simple" của chức năng
Export/Import XML của VP, rồi (nếu không có --xml-only) gọi dòng lệnh của VP để:
  1. nhập XML vào project design/vp/activity.vpp (tạo lại mỗi lần chạy);
  2. xuất ảnh PNG của từng sơ đồ ra design/activity/UC-xx-*.png.

Cách dùng (từ thư mục gốc repo):
    python3 design/activity/tools/gen_vp_activity.py [UC-13 ...] [--xml-only]

Không ghi mã UC nào thì vẽ mọi file UC-xx-*.md có bảng phần tử. Cần cài Visual Paradigm
(đường dẫn mặc định /Applications/Visual Paradigm.app; đổi bằng biến VP_HOME).

Định dạng XML học từ file do VP xuất ra (Export XML, kiểu simple) ngày 15/11/2026; đã chạy với VP 18.1.
"""
import hashlib
import re
import subprocess
import sys
from pathlib import Path
from xml.sax.saxutils import quoteattr

ROOT = Path(__file__).resolve().parents[3]
ACT = ROOT / "design" / "activity"
VPP = ROOT / "design" / "vp" / "activity.vpp"
XML_OUT = ROOT / "design" / "vp" / "activity.xml"
VP_SH = Path(__file__).resolve().parent / "vp.sh"
AUTHOR = "Nhom14"
STAMP = "2026-11-15T00:00:00.000"

# ------------------------------------------------------------------ style (theo ảnh mẫu "Thêm sách")
FONT = ("Arial", 11)
WHITE, BLACK = "rgb(255, 255, 255)", "rgb(0, 0, 0)"
CHAR_W = 6.1            # bề rộng trung bình một ký tự Arial 11 (ước lượng để ngắt dòng)
LINE_H = 14

LANE_W = {"actor": 330, "system": 640}
HEADER_H = 26
TOP = 30                # khoảng từ tiêu đề làn tới phần tử đầu
GAP = 34                # khoảng dọc giữa hai phần tử
ACT_W = {"main": 230, "error": 200}
DEC = (36, 36)          # decision node
NODE = 20               # initial / final node
MARGIN = 20             # lề sơ đồ
ARROW_PAD = 8           # nới ô bao của control flow: VP cắt nét vẽ ngoài ô bao, làm mất một cánh đầu mũi tên


# ------------------------------------------------------------------ đọc bảng truy vết
def md_table(text, heading):
    m = re.search(r"^## %s.*?\n(.*?)(?=^## |\Z)" % re.escape(heading), text, re.M | re.S)
    if not m:
        sys.exit("Thiếu mục '%s'" % heading)
    rows = [l for l in m.group(1).splitlines() if l.startswith("|")]
    out = []
    for l in rows[2:]:
        cells = [c.strip() for c in l.strip().strip("|").split("|")]
        out.append(cells)
    return out


def load(md_path):
    text = md_path.read_text(encoding="utf-8")
    title = re.search(r"^# Activity: (UC-\d+) (.+)$", text, re.M)
    lanes = [r[0] for r in md_table(text, "1. Làn")]
    elems = []
    for code, kind, lane, content, _src in md_table(text, "2. Phần tử"):
        content = re.sub(r"`([^`]*)`", r"\1", content)
        if content.startswith("(không ghi chữ)"):
            content = ""
        elems.append(dict(code=code, kind=kind, lane=lane, text=content))
    flows = [dict(src=a, dst=b, guard=g) for a, b, g, _s in md_table(text, "3. Control flow")]
    return dict(uc=title.group(1), name=title.group(2), lanes=lanes, elems=elems, flows=flows,
                stem=md_path.stem)


# ------------------------------------------------------------------ bố cục (AD-30)
def wrap(s, width):
    max_chars = max(int((width - 16) / CHAR_W), 8)
    lines, cur = [], ""
    for w in s.split():
        if cur and len(cur) + 1 + len(w) > max_chars:
            lines.append(cur)
            cur = w
        else:
            cur = (cur + " " + w).strip()
    if cur:
        lines.append(cur)
    return lines or [""]


def layout(d):
    actors, system = d["lanes"][:-1], d["lanes"][-1]
    lane_x, lane_w, x = {}, {}, MARGIN
    for ln in actors:                          # các làn tác nhân bên trái, làn HỆ THỐNG bên phải
        lane_x[ln], lane_w[ln] = x, LANE_W["actor"]
        x += LANE_W["actor"]
    lane_x[system], lane_w[system] = x, LANE_W["system"]
    col_x = {(ln, "main"): lane_x[ln] + lane_w[ln] / 2 for ln in actors}
    col_x[(system, "main")] = lane_x[system] + lane_w[system] * 0.70
    col_x[(system, "error")] = lane_x[system] + lane_w[system] * 0.20
    by = {e["code"]: e for e in d["elems"]}
    incoming = {}
    for f in d["flows"]:
        incoming.setdefault(f["dst"], []).append(f["src"])
    cursor = {k: MARGIN + HEADER_H + TOP for k in col_x}
    prev = None
    for e in d["elems"]:
        lane = e["lane"]
        code = e["code"]
        col = "main"
        if lane == system and (code.startswith("E") or
                               (code[0] in "DF" and any(by[s].get("col", (None, ""))[1] == "error"
                                                        for s in incoming.get(code, []) if s in by))):
            col = "error"
        e["col"] = (lane, col)
        k = e["kind"]
        if k == "Action":
            w = ACT_W[col if col == "error" else "main"]
            lines = wrap(e["text"], w)
            h = max(len(lines) * LINE_H + 22, 40)
        elif k in ("Decision Node", "Merge Node"):
            w, h = DEC
        else:
            w, h = NODE, NODE
        e["w"], e["h"] = w, h
        y = cursor[e["col"]]
        if col == "error":
            # thông báo lỗi nằm cùng hàng với nút quyết định vừa đặt
            src = incoming.get(code, [None])[0]
            if code.startswith("E") and src in by and "y" in by[src]:
                y = by[src]["cy"] - h / 2
        elif prev is not None and k == "Action" and prev["col"][0] != system and lane == system:
            # tác nhân sang hệ thống: cùng hàng, nhưng nằm dưới đường gãy đi vào đỉnh action của tác nhân
            y = max(y, prev["cy"] - h / 2, prev["y"] + 16)
        elif prev is not None and k == "Decision Node" and prev["col"][0] != system:
            y = max(y, prev["y"] + prev["h"] + GAP)
        if k == "Decision Node" and lane == system:
            # thông báo lỗi của nút này đặt cùng hàng ở cột trái: không đè phần tử đã có ở cột đó
            for f in d["flows"]:
                t = by.get(f["dst"])
                if f["src"] == code and t and t["code"].startswith("E"):
                    eh = max(len(wrap(t["text"], ACT_W["error"])) * LINE_H + 22, 40)
                    y = max(y, cursor[(system, "error")] + eh / 2 - h / 2)
        if k == "Decision Node" and e["text"]:
            # điều kiện ghi phía trên bên phải hình thoi (AD-03); không đè phần tử phía trên
            lx = col_x[e["col"]] + w / 2 + 8
            right = (col_x[(lane, "main")] - ACT_W["main"] / 2 - 10 if col == "error"
                     else lane_x[lane] + lane_w[lane] - 6)
            lw = int(min(len(e["text"]) * CHAR_W + 16, right - lx))
            lh = len(wrap(e["text"], lw)) * LINE_H + 4
            y = max(y, cursor[e["col"]] - GAP + 8 + lh - h / 2)
            e["lbl"] = (lx, lw, lh)
        e["x"] = col_x[e["col"]] - w / 2
        e["y"] = y
        e["cy"] = y + h / 2
        e["cx"] = col_x[e["col"]]
        for key in col_x:                       # mọi cột không được đặt cao hơn phần tử vừa đặt
            if key == e["col"]:
                cursor[key] = max(cursor[key], y + h + GAP)
        if col == "main":
            cursor[(system, "error")] = max(cursor[(system, "error")], y)
            for key in col_x:
                if key[1] != "main" or key == e["col"]:
                    continue
                if lane != system and key[0] == system:
                    cursor[key] = max(cursor[key], y)      # tác nhân sang hệ thống được cùng hàng
                else:
                    cursor[key] = max(cursor[key], y + h + GAP)
            prev = e
    bottom = max(e["y"] + e["h"] for e in d["elems"]) + 40
    d["lane_x"], d["lane_w"], d["bottom"] = lane_x, lane_w, bottom
    d["actor"], d["system"] = actors[0], system
    return d


def route(d, f):
    """Các điểm của một control flow, đi theo đường gãy vuông góc."""
    by = {e["code"]: e for e in d["elems"]}
    a, b = by[f["src"]], by[f["dst"]]
    ax, ay, aw, ah = a["x"], a["y"], a["w"], a["h"]
    bx, by_, bw, bh = b["x"], b["y"], b["w"], b["h"]
    acx, acy, bcx, bcy = a["cx"], a["cy"], b["cx"], b["cy"]
    if abs(acx - bcx) < 1:                                   # cùng cột
        if bcy > acy:
            return [(acx, ay + ah), (bcx, by_)]
        # quay lui lên trên: đi vòng bên trái
        lx = min(ax, bx) - 25
        return [(ax, acy), (lx, acy), (lx, bcy), (bx, bcy)]
    lo, hi = max(ay, by_) + 6, min(ay + ah, by_ + bh) - 6
    if hi >= lo and b["kind"] != "Decision Node":            # hai hình có phần cùng hàng: mũi tên ngang
        y = (lo + hi) / 2
        return [(ax + aw, y), (bx, y)] if bcx > acx else [(ax, y), (bx + bw, y)]
    if abs(acy - bcy) < 1:                                   # cùng hàng
        if bcx > acx:
            return [(ax + aw, acy), (bx, bcy)]
        return [(ax, acy), (bx + bw, bcy)]
    if b["code"].startswith("A") and b["col"][0] != d["system"] and a["col"][0] == d["system"]:
        if a["code"].startswith("E"):                        # nhánh lỗi quay về bước nhập
            tx = bx + bw * 0.3
            return [(ax, acy), (tx, acy), (tx, by_ + bh)]
        ty = by_ + 8                                         # hệ thống sang tác nhân: xuống rồi sang trái
        return [(acx, ay + ah), (acx, ty), (bx + bw, ty)]
    if a["col"][0] != d["system"] and b["col"][0] == d["system"]:
        sy = ay + ah * 0.7                                   # tác nhân sang nút quyết định ở hàng dưới
        return [(ax + aw, sy), (bcx, sy), (bcx, by_)]
    if b["kind"] == "Merge Node" and bcy < acy:              # vòng lặp quay lên merge node: đi vòng bên trái
        lx = d["lane_x"][d["system"]] + 15                   # sát mép trái làn, không cắt thông báo lỗi
        return [(ax, acy), (lx, acy), (lx, bcy), (bx, bcy)]
    if a["code"].startswith("E") and bcy > acy:              # thông báo lỗi đi tiếp xuống bước sau: xuống rồi sang phải
        return [(acx, ay + ah), (acx, bcy), (bx, bcy)]
    if bcy > acy:                                            # xuống dưới, lệch cột
        if bcx < acx:                                        # sang trái rồi xuống
            return [(ax, acy), (bcx, acy), (bcx, by_)]
        return [(ax + aw, acy), (bcx, acy), (bcx, by_)]
    return [(acx, ay), (acx, bcy), (bx + bw if bcx < acx else bx, bcy)]


# ------------------------------------------------------------------ ghi XML (định dạng simple của VP)
CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_."


def vid(*parts):
    h = hashlib.sha1("|".join(parts).encode()).digest()
    return "".join(CHARS[b % len(CHARS)] for b in h[:16])


def attrs(d):
    return " ".join("%s=%s" % (k, quoteattr(str(v))) for k, v in d.items())


def model_attrs(i, name, extra=None):
    a = dict(BacklogActivityId="0", Documentation_plain="", Id=i, Name=name, PmAuthor=AUTHOR,
             PmCreateDateTime=STAMP, PmLastModified=STAMP, QualityReason_IsNull="true",
             QualityScore="-1", UserIDLastNumericValue="0", UserID_IsNull="true")
    a.update(extra or {})
    return a


SHAPE_BASE = dict(Background=WHITE, ConnectToPoint="true", ConnectionPointType="2", CoverConnector="false",
                  Foreground=BLACK, ModelElementNameAlignment="4", OverrideAppearanceWithStereotypeIcon="true",
                  ParentConnectorDTheta="0.0", ParentConnectorHeaderLength="40",
                  ParentConnectorLineLength="10", PresentationOption="4", PrimitiveShapeType="0",
                  RequestDefaultSize="false", RequestFitSize="false", RequestFitSizeFromCenter="false",
                  RequestResetCaption="false", RequestResetCaptionFitWidth="false",
                  RequestResetCaptionSize="false", RequestSetSizeOption="0", Selectable="true",
                  ShowAllocatedFrom="0", ShowAllocatedTo="0", ShowStereotypeIconName="0", ShowTaggedValues="0")


def style_children(fill, weight="1.0", caption=None, transparent=False):
    out = ['<ElementFont Color="%s" Name="%s" Size="%d" Style="0"/>' % (BLACK, FONT[0], FONT[1]),
           '<Line Cap="0" Color="%s" Transparency="0" Weight="%s"><Stroke/></Line>' % (BLACK, weight)]
    if caption:
        out.append('<Caption %s/>' % attrs(caption))
    if fill is not None:
        if transparent:
            out.append('<FillColor Color="rgba(255, 255, 255, 0.0)" Style="1" Transparency="100" Type="1"/>')
        else:
            out.append('<FillColor Color="%s" Style="1" Transparency="0" Type="1"/>' % fill)
    return "".join(out)


TAG = {"Initial Node": "InitialNode", "Action": "ActivityAction", "Decision Node": "DecisionNode",
       "Activity Final Node": "ActivityFinalNode", "Merge Node": "MergeNode"}


def build(diagrams):
    models, shapes_all = [], []
    rel_children = []
    diag_xml = []
    for d in diagrams:
        uc = d["uc"]
        ids = {}
        for e in d["elems"]:
            ids[e["code"]] = (vid(uc, e["code"], "model"), vid(uc, e["code"], "shape"))
        fids = {}
        for n, f in enumerate(d["flows"]):
            fids[n] = (vid(uc, "flow", str(n), "model"), vid(uc, "flow", str(n), "shape"))
        lanes = d["lanes"]
        part = {ln: (vid(uc, ln, "partition"), vid(uc, ln, "header"), vid(uc, ln, "compartment")) for ln in lanes}
        swl_model, swl_shape = vid(uc, "swimlane", "model"), vid(uc, "swimlane", "shape")

        # ---- mô hình: swimlane, partition, node, control flow
        parts = []
        for ln in lanes:
            pm, ph, _ = part[ln]
            contained = "".join('<%s Idref="%s" Name=%s/>' % (TAG[e["kind"]], ids[e["code"]][0], quoteattr(e["text"]))
                                for e in d["elems"] if e["lane"] == ln)
            parts.append('<ActivityPartition %s><ContainedElements>%s</ContainedElements>'
                         '<MasterView><ActivityPartitionHeader Idref="%s" Name=%s/></MasterView></ActivityPartition>'
                         % (attrs(model_attrs(pm, ln)), contained, ph, quoteattr(ln)))
        vparts = "".join('<ActivityPartition Idref="%s" Name=%s/>' % (part[ln][0], quoteattr(ln)) for ln in lanes)
        models.append('<ActivitySwimlane2 %s><VerticalPartitions>%s</VerticalPartitions>'
                      '<MasterView><ActivitySwimlane2 Idref="%s" Name="Swimlane"/></MasterView>'
                      '<ModelChildren>%s</ModelChildren></ActivitySwimlane2>'
                      % (attrs(model_attrs(swl_model, "Swimlane")), vparts, swl_shape, "".join(parts)))
        for e in d["elems"]:
            m, s = ids[e["code"]]
            frm = "".join('<ControlFlow Idref="%s" Name=%s/>' % (fids[n][0], quoteattr(f["guard"]))
                          for n, f in enumerate(d["flows"]) if f["src"] == e["code"])
            to = "".join('<ControlFlow Idref="%s" Name=%s/>' % (fids[n][0], quoteattr(f["guard"]))
                         for n, f in enumerate(d["flows"]) if f["dst"] == e["code"])
            extra = {"Leaf": "false", "Visibility": "Unspecified"} if e["kind"] == "Action" else {}
            body = ""
            if frm:
                body += "<FromSimpleRelationships>%s</FromSimpleRelationships>" % frm
            if to:
                body += "<ToSimpleRelationships>%s</ToSimpleRelationships>" % to
            body += '<MasterView><%s Idref="%s" Name=%s/></MasterView>' % (TAG[e["kind"]], s, quoteattr(e["text"]))
            models.append('<%s %s>%s</%s>' % (TAG[e["kind"]], attrs(model_attrs(m, e["text"], extra)), body, TAG[e["kind"]]))
        for n, f in enumerate(d["flows"]):
            m, s = fids[n]
            a = model_attrs(m, f["guard"], dict(From=ids[f["src"]][0], To=ids[f["dst"]][0], Guard="", Leaf="false",
                                                Probability_IsNull="true", Visibility="Unspecified", Weight=""))
            rel_children.append('<ControlFlow %s><MasterView><ControlFlow Idref="%s" Name=%s/></MasterView></ControlFlow>'
                                % (attrs(a), s, quoteattr(f["guard"])))

        # ---- hình trên sơ đồ
        top = MARGIN
        height = d["bottom"] - top
        comps, headers = [], []
        z = [100]

        def nextz():
            z[0] += 1
            return str(z[0])

        for ln in lanes:
            pm, ph, pc = part[ln]
            x, w = d["lane_x"][ln], d["lane_w"][ln]
            children = []
            for e in d["elems"]:
                if e["lane"] != ln:
                    continue
                m, s = ids[e["code"]]
                k = e["kind"]
                a = dict(SHAPE_BASE)
                if k == "Action":
                    a.update(ShowCallBehaviorOption="0")
                if k in ("Initial Node", "Activity Final Node", "Decision Node", "Merge Node"):
                    a["ConnectionPointType"] = "1"
                if k in ("Decision Node", "Merge Node"):
                    a["DecisionMergeNodeConnectionPointStyle"] = "2"
                a.update(Height=int(e["h"]), Id=s, MetaModelElement=m, Model=m, Name=e["text"],
                         Width=int(e["w"]), X=int(round(e["x"])), Y=int(round(e["y"])), ZOrder=nextz())
                if k == "Action":
                    cap = dict(Height=int(e["h"]), InternalHeight="-2147483648", InternalWidth="-2147483648",
                               Side="Center", Visible="true", Width=int(e["w"]), X="-143", Y="-197")
                    fill = WHITE
                elif "lbl" in e:
                    lx, lw, lh = e["lbl"]
                    cap = dict(Height=lh, InternalHeight=lh, InternalWidth=lw, Side="None", Visible="true",
                               Width=lw, X=int(lx), Y=int(e["cy"] - lh))
                    fill = WHITE
                else:
                    cap = dict(Height="0", InternalHeight="-2147483648", InternalWidth="-2147483648",
                               Side="None", Visible="true", Width="20", X=int(e["x"]), Y=int(e["y"] + e["h"]))
                    fill = BLACK if k in ("Initial Node", "Activity Final Node") else WHITE
                children.append('<%s %s>%s</%s>' % (TAG[k], attrs(a), style_children(fill, caption=cap), TAG[k]))
            ca = dict(SHAPE_BASE)
            ca.update(Height=int(height - HEADER_H), Id=pc, VerticalPartitionId=ph, Width=int(w), X=int(x),
                      Y=int(top + HEADER_H), ZOrder=nextz())
            cap = dict(Height=int(height - HEADER_H), InternalHeight="-2147483648", InternalWidth="-2147483648",
                       Side="Center", Visible="true", Width=int(w), X="-143", Y="-197")
            comps.append('<ActivitySwimlane2Compartment %s>%s<DiagramElementChildren>%s</DiagramElementChildren>'
                         '</ActivitySwimlane2Compartment>'
                         % (attrs(ca), style_children(None, "2.0", cap), "".join(children)))
            ha = dict(SHAPE_BASE)
            ha.update(Height=HEADER_H, Horizontal="false", Id=ph, MetaModelElement=pm, Model=pm, Name=ln,
                      Width=int(w), X=int(x), Y=int(top), ZOrder=nextz())
            cap = dict(Height=HEADER_H, InternalHeight="-2147483648", InternalWidth="-2147483648",
                       Side="InsideNorth", Visible="true", Width=int(w), X="-143", Y="-197")
            headers.append('<ActivityPartitionHeader %s>%s</ActivityPartitionHeader>'
                           % (attrs(ha), style_children(WHITE, "2.0", cap, transparent=True)))
        total_w = sum(d["lane_w"].values())
        sa = dict(SHAPE_BASE)
        sa.update(Height=int(height), Id=swl_shape, MetaModelElement=swl_model, Model=swl_model, Name="Swimlane",
                  RequestFitPartitionHeadersHeight="false", ValidatePartitionsForConvert="false",
                  Width=int(total_w), X=MARGIN, Y=top, ZOrder="1")
        cap = dict(Height="0", InternalHeight="-2147483648", InternalWidth="-2147483648", Side="Invisible",
                   Visible="false", Width=int(total_w), X=MARGIN, Y=top)
        vpids = "".join('<Value Value="%s"/>' % part[ln][1] for ln in lanes)
        cids = "".join('<Value Value="%s"/>' % part[ln][2] for ln in lanes)
        body = []
        for c, h in zip(comps, headers):
            body += [c, h]
        swimlane = ('<ActivitySwimlane2 %s><VerticalPartitionIds>%s</VerticalPartitionIds><CompartmentIds>%s'
                    '</CompartmentIds>%s<DiagramElementChildren>%s</DiagramElementChildren></ActivitySwimlane2>'
                    % (attrs(sa), vpids, cids, style_children(WHITE, "2.0", cap, transparent=True), "".join(body)))
        conns = []
        for n, f in enumerate(d["flows"]):
            m, s = fids[n]
            pts = route(d, f)
            xs, ys = [p[0] for p in pts], [p[1] for p in pts]
            a = dict(Background=WHITE, ConnectorLabelOrientation="4", ConnectorLineJumps="4",
                     ConnectorStyle="Rectilinear", CreatorDiagramType="ActivityDiagram", Foreground=BLACK,
                     From=ids[f["src"]][1], FromConnectType="0", FromPinType="1", FromShapeXDiff="0",
                     FromShapeYDiff="0", Height=int(max(ys) - min(ys)) + 2 * ARROW_PAD, Id=s, MetaModelElement=m, Model=m,
                     ModelElementNameAlignment="4", Name=f["guard"], PaintThroughLabel="2", RequestRebuild="false",
                     RequestRebuildFromEnd="false", RequestRebuildToEnd="false", RequestResetCaption="false",
                     RequestResetCaptionFitWidth="false", RequestResetCaptionSize="false", Selectable="true",
                     ShowConnectorName="2", To=ids[f["dst"]][1], ToConnectType="0", ToPinType="1",
                     ToShapeXDiff="0", ToShapeYDiff="0", UseFromShapeCenter="false", UseToShapeCenter="false",
                     Width=int(max(xs) - min(xs)) + 2 * ARROW_PAD,
                     X=int(min(xs)) - ARROW_PAD, Y=int(min(ys)) - ARROW_PAD, ZOrder=nextz())
            if f["guard"]:
                # nhãn đặt sát nút quyết định: trên đoạn ngang, bên phải đoạn dọc (như ảnh mẫu)
                p0, p1 = pts[0], pts[1]
                horiz = abs(p0[1] - p1[1]) < 1
                room = abs(p1[0] - p0[0]) - 16 if horiz else 230
                lw = int(min(len(f["guard"]) * CHAR_W + 12, max(room, 90)))
                lh = len(wrap(f["guard"], lw + 16)) * LINE_H + 4    # nhãn dài thì xuống dòng
                if horiz:
                    lx = p0[0] - lw - 6 if p1[0] < p0[0] else p0[0] + 6
                    ly = p0[1] - lh - 2
                else:
                    lx, ly = p0[0] + 6, p0[1] + 4
                cap = dict(Height=lh, InternalHeight=lh, InternalWidth=lw, Side="None", Visible="true",
                           Width=lw, X=int(lx), Y=int(ly))
            else:
                cap = dict(Height="0", InternalHeight="-2147483648", InternalWidth="-2147483648", Side="None",
                           Visible="true", Width="20", X=int(pts[0][0]), Y=int(pts[0][1]))
            points = "".join('<Point X="%.1f" Y="%.1f"/>' % p for p in pts)
            conns.append('<ControlFlow %s>%s<Points>%s</Points></ControlFlow>'
                         % (attrs(a), style_children(None, caption=cap), points))
        da = dict(AlignToGrid="false", AutoFitShapesSize="false", ConnectionPointStyle="0",
                  ConnectorLabelOrientation="0", ConnectorLineJumps="0", ConnectorLineJumpsSize="0",
                  ConnectorModelElementNameAlignment="4", ConnectorStyle="1", ControlFlowDisplayOption="0",
                  DecisionMergeNodeConnectionPointStyle="1", DiagramBackground=WHITE,
                  DiagramImageFileName=d["stem"] + ".png", Editable="true", FilterByViewpointLegend="true",
                  FollowDiagramParentElement="true", GridColor="rgb(192, 192, 192)", GridHeight="10",
                  GridVisible="false", GridWidth="10", Height="0", HideConnectorIfFromToIsHidden="0",
                  HideEmptyTaggedValues="false", Id=vid(uc, "diagram"), ImageHeight="0", ImageScale="1.0",
                  ImageWidth="0", InitializeDiagramForCreate="true", Maximized="false",
                  ModelElementNameAlignment="4", Name=d["stem"], ObjectNodeShowInStates="2",
                  ObjectNodeShowType="true", PaintConnectorThroughLabel="1", PmAuthor=AUTHOR,
                  PmCreateDateTime=STAMP, PmLastModified=STAMP, PointConnectorEndToCompartmentMember="true",
                  QualityScore="-1", RequestFitSizeWithPromptUser="false", RequestValidateSnapToGrid="false",
                  ShapePresentationOption="0", ShowActionCallBehaviorOption="1", ShowActivityEdgeWeight="true",
                  ShowActivityStateNodeCaption="524287", ShowAllocatedFrom="true", ShowAllocatedTo="true",
                  ShowColorLegend="false", ShowConnectorLegend="false", ShowConnectorName="0",
                  ShowConstraints="false", ShowDefaultPackage="false", ShowDiagramFrame="false",
                  ShowInformationItemOption="2", ShowPMAuthor="false", ShowPMDifficulty="false",
                  ShowPMDiscipline="false", ShowPMIteration="false", ShowPMPhase="false", ShowPMPriority="false",
                  ShowPMStatus="false", ShowPMVersion="false", ShowPackageNameStyle="0",
                  ShowPartitionHeader="0", ShowRelationshipConstraintExpression="false", ShowShapeLegend="false",
                  ShowShapeStereotypeIconName="true", ShowStereotypes="true", ShowTaggedValues="false",
                  TeamworkCreateDateTime="0", Width="0", X="0", Y="0", ZoomRatio="1.0",
                  _globalPaletteOption="true", documentation="")
        diag_xml.append('<ActivityDiagram %s><Shapes>%s</Shapes><Connectors>%s</Connectors></ActivityDiagram>'
                        % (attrs(da), swimlane, "".join(conns)))
    rel = ('<ModelRelationshipContainer %s><ModelChildren><ModelRelationshipContainer %s><ModelChildren>%s'
           '</ModelChildren></ModelRelationshipContainer></ModelChildren></ModelRelationshipContainer>'
           % (attrs(model_attrs(vid("rel"), "relationships")), attrs(model_attrs(vid("rel", "cf"), "ControlFlow")),
              "".join(rel_children)))
    proj = dict(Author=AUTHOR, CommentTableSortAscending="false", CommentTableSortColumn="Date Time",
                Description="", DocumentationType="html", ExportedFromDifferentName="false",
                ExporterVersion="16.1.1", Name="Activity", TextualAnalysisHighlightOptionCaseSensitive="false",
                UmlVersion="2.x", Xml_structure="simple")
    return ('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n<Project %s><Models>%s%s</Models>'
            '<Diagrams>%s</Diagrams></Project>\n' % (attrs(proj), "".join(models), rel, "".join(diag_xml)))


def run_vp(*args):
    r = subprocess.run([str(VP_SH), *args], capture_output=True, text=True)
    out = [l for l in (r.stdout + r.stderr).splitlines() if "Key-Mapping" not in l and "LicenseKey" not in l]
    if r.returncode != 0:
        print("\n".join(out[-15:]))
        sys.exit("Lệnh VP lỗi: %s" % args[0])
    return out


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    # Project luôn chứa đủ các sơ đồ (file .vpp tạo lại mỗi lần chạy); tham số UC-xx chỉ lọc ảnh cần xuất.
    diagrams = [layout(load(p)) for p in sorted(ACT.glob("UC-*.md"))]
    if not diagrams:
        sys.exit("Không có sơ đồ nào để vẽ.")
    XML_OUT.parent.mkdir(parents=True, exist_ok=True)
    XML_OUT.write_text(build(diagrams), encoding="utf-8")
    print("Đã ghi %s (%d sơ đồ)" % (XML_OUT.relative_to(ROOT), len(diagrams)))
    if "--xml-only" in sys.argv:
        return
    if VPP.exists():
        VPP.unlink()
    run_vp("ImportXML", "-project", str(VPP), "-file", str(XML_OUT))
    for d in (d for d in diagrams if not args or "-".join(d["stem"].split("-")[:2]) in args):
        # Xuất một sơ đồ thì -out là đường dẫn file ảnh.
        png = ACT / (d["stem"] + ".png")
        run_vp("ExportDiagramImage", "-project", str(VPP), "-out", str(png), "-diagram", d["stem"], "-type", "png")
        if not png.exists():
            sys.exit("VP không xuất được ảnh cho %s" % d["stem"])
        print("Đã xuất %s" % png.relative_to(ROOT))
    for bak in VPP.parent.glob(VPP.name + ".bak*"):
        bak.unlink()


if __name__ == "__main__":
    main()
