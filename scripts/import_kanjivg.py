#!/usr/bin/env python3
"""
Fetches KanjiVG (CC-BY-SA 3.0) SVG stroke-order files for KanaPath characters
and converts them into normalized [0..1] polyline templates for TracingCanvasPad.
"""
from __future__ import annotations

import concurrent.futures
import json
import math
import re
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT_PATH = ROOT / "app" / "src" / "main" / "assets" / "tracing" / "kanjivg_templates.json"

HIRAGANA = list("あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをん")
KATAKANA = list("アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲン")
KANJI = list("一二三日月水火木山川人口目手心四五六七八九十百千万円年時間今行来見食飲言語本名前大小中上下友")
ALL_CHARS = HIRAGANA + KATAKANA + KANJI

TOKEN_RE = re.compile(r"[A-Za-z]|[-+]?(?:\d*\.\d+|\d+)(?:[eE][-+]?\d+)?")


def cubic_bezier(p0, p1, p2, p3, steps=10):
    pts = []
    for i in range(1, steps + 1):
        t = i / steps
        mt = 1.0 - t
        x = (mt**3) * p0[0] + 3 * (mt**2) * t * p1[0] + 3 * mt * (t**2) * p2[0] + (t**3) * p3[0]
        y = (mt**3) * p0[1] + 3 * (mt**2) * t * p1[1] + 3 * mt * (t**2) * p2[1] + (t**3) * p3[1]
        pts.append((x, y))
    return pts


def parse_svg_path(d: str) -> list[tuple[float, float]]:
    tokens = TOKEN_RE.findall(d)
    idx = 0
    cmd = ""
    cur = (0.0, 0.0)
    start = (0.0, 0.0)
    last_ctrl = None
    pts: list[tuple[float, float]] = []

    def next_f() -> float:
        nonlocal idx
        val = float(tokens[idx])
        idx += 1
        return val

    while idx < len(tokens):
        if tokens[idx].isalpha():
            cmd = tokens[idx]
            idx += 1
        if cmd in ("M", "m"):
            x, y = next_f(), next_f()
            if cmd == "m":
                x, y = cur[0] + x, cur[1] + y
            cur = (x, y)
            start = cur
            pts.append(cur)
            cmd = "L" if cmd == "M" else "l"
            last_ctrl = None
        elif cmd in ("L", "l"):
            x, y = next_f(), next_f()
            if cmd == "l":
                x, y = cur[0] + x, cur[1] + y
            cur = (x, y)
            pts.append(cur)
            last_ctrl = None
        elif cmd in ("H", "h"):
            x = next_f()
            cur = (x if cmd == "H" else cur[0] + x, cur[1])
            pts.append(cur)
            last_ctrl = None
        elif cmd in ("V", "v"):
            y = next_f()
            cur = (cur[0], y if cmd == "V" else cur[1] + y)
            pts.append(cur)
            last_ctrl = None
        elif cmd in ("C", "c"):
            x1, y1, x2, y2, x, y = next_f(), next_f(), next_f(), next_f(), next_f(), next_f()
            if cmd == "c":
                x1, y1 = cur[0] + x1, cur[1] + y1
                x2, y2 = cur[0] + x2, cur[1] + y2
                x, y = cur[0] + x, cur[1] + y
            pts.extend(cubic_bezier(cur, (x1, y1), (x2, y2), (x, y)))
            last_ctrl = (x2, y2)
            cur = (x, y)
        elif cmd in ("S", "s"):
            x2, y2, x, y = next_f(), next_f(), next_f(), next_f()
            if cmd == "s":
                x2, y2 = cur[0] + x2, cur[1] + y2
                x, y = cur[0] + x, cur[1] + y
            if last_ctrl is not None:
                x1, y1 = 2 * cur[0] - last_ctrl[0], 2 * cur[1] - last_ctrl[1]
            else:
                x1, y1 = cur
            pts.extend(cubic_bezier(cur, (x1, y1), (x2, y2), (x, y)))
            last_ctrl = (x2, y2)
            cur = (x, y)
        elif cmd in ("Z", "z"):
            cur = start
            pts.append(cur)
            last_ctrl = None
        else:
            idx += 1
    return pts


def resample(pts: list[tuple[float, float]], n: int = 12) -> list[list[float]]:
    if len(pts) < 2:
        return [[round(pts[0][0], 3), round(pts[0][1], 3)]] if pts else []
    dists = [math.hypot(pts[i][0] - pts[i - 1][0], pts[i][1] - pts[i - 1][1]) for i in range(1, len(pts))]
    total = sum(dists)
    if total < 1e-5:
        return [[round(pts[0][0], 3), round(pts[0][1], 3)] for _ in range(n)]
    step = total / (n - 1)
    out = [pts[0]]
    acc = 0.0
    prev = pts[0]
    i = 1
    while i < len(pts):
        cur = pts[i]
        seg = math.hypot(cur[0] - prev[0], cur[1] - prev[1])
        if acc + seg >= step:
            t = (step - acc) / seg if seg > 0 else 0.0
            nxt = (prev[0] + t * (cur[0] - prev[0]), prev[1] + t * (cur[1] - prev[1]))
            out.append(nxt)
            prev = nxt
            acc = 0.0
        else:
            acc += seg
            prev = cur
            i += 1
    while len(out) < n:
        out.append(pts[-1])
    return [[round(x, 3), round(y, 3)] for x, y in out[:n]]


def fetch_char(ch: str) -> tuple[str, list[list[list[float]]] | None]:
    code = f"{ord(ch):05x}"
    url = f"https://raw.githubusercontent.com/KanjiVG/kanjivg/master/kanji/{code}.svg"
    try:
        req = urllib.request.Request(url, headers={"User-Agent": "KanaPath-Importer/1.0"})
        with urllib.request.urlopen(req, timeout=10) as resp:
            xml_data = resp.read()
        root = ET.fromstring(xml_data)
        strokes = []
        for elem in root.iter():
            if elem.tag.endswith("path") and "d" in elem.attrib:
                raw_pts = parse_svg_path(elem.attrib["d"])
                if len(raw_pts) >= 2:
                    # Map 109x109 KanjiVG space to [0.20..0.80] centered guide box
                    norm_pts = [(0.20 + (x / 109.0) * 0.60, 0.20 + (y / 109.0) * 0.60) for x, y in raw_pts]
                    strokes.append(resample(norm_pts, 12))
        return ch, strokes if strokes else None
    except Exception:
        return ch, None


def main() -> None:
    results: dict[str, list[list[list[float]]]] = {}
    missing: list[str] = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=12) as pool:
        for ch, strokes in pool.map(fetch_char, ALL_CHARS):
            if strokes:
                results[ch] = strokes
            else:
                missing.append(ch)

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "source": "KanjiVG (CC-BY-SA 3.0)",
        "characters": results,
    }
    OUT_PATH.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Wrote {len(results)} characters to {OUT_PATH} (missing: {missing})")


if __name__ == "__main__":
    main()
