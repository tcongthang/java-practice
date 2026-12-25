#!/usr/bin/env python3
"""Build notes/status-report.html from notes/exercises/COURSE.md + the latest TestNG results.

Run from anywhere:  python3 notes/tools/status_report.py
Then open:          open notes/status-report.html
No extra packages needed (standard library only).
"""
import html
import re
import subprocess
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]          # java-practice/
COURSE = ROOT / "notes" / "exercises" / "COURSE.md"
RESULTS = ROOT / "framework" / "target" / "surefire-reports" / "testng-results.xml"
OUT = ROOT / "notes" / "status-report.html"

LESSON_ROW = re.compile(r"^\|\s*(\d\.\d)\s*\|")
DAY_HEAD = re.compile(r"^## Day (\d) · Module \d: (.+)$")
FAST_HEAD = re.compile(r"^\*\*Day (\d) \((?:Fast|Polish) ([A-Z])\) · (.+?)\*\*")
FAST_ROW = re.compile(r"^\|\s*([A-Z]\d)\s*(⭐)?\s*\|")


def syllabus_nums(cell: str):
    """'4 for-each, 11 ArrayList, 17–22 streams, + Stream' -> ['4', '11', '17', ..., '22']"""
    nums = []
    for part in cell.split(","):
        m = re.match(r"^\s*(\d+)(?:[–-](\d+))?\b", part)
        if m:
            a, b = int(m.group(1)), int(m.group(2) or m.group(1))
            nums += [str(i) for i in range(a, b + 1)]
    return nums


def parse_fast():
    """Fast-track tables at the top of COURSE.md: rows | A1 | what | syllabus # | time | status |"""
    days, current = [], None
    for line in COURSE.read_text(encoding="utf-8").splitlines():
        m = FAST_HEAD.match(line)
        if m:
            current = {"day": m.group(2), "num": m.group(1), "title": m.group(3).strip(), "lessons": []}
            days.append(current)
            continue
        if line.startswith("## Day "):
            break
        if current and FAST_ROW.match(line):
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            current["lessons"].append({
                "id": cells[0].replace("⭐", "").strip(), "star": "⭐" in cells[0], "title": cells[1], "syllabus": cells[2], "nums": syllabus_nums(cells[2]),
                "time": cells[3], "status": status_of(cells[-1])})
    return days


def md_inline(text: str) -> str:
    """Tiny markdown → HTML for table cells: `code`, **bold**."""
    t = html.escape(text.strip())
    t = re.sub(r"`([^`]+)`", r"<code>\1</code>", t)
    t = re.sub(r"\*\*([^*]+)\*\*", r"<b>\1</b>", t)
    return t


def status_of(cell: str) -> str:
    if "✅" in cell and "🟡" in cell:
        return "partial"
    if "✅" in cell:
        return "done"
    if "🟡" in cell:
        return "partial"
    if "next" in cell or "start here" in cell:
        return "next"
    if "stretch" in cell or "optional" in cell:
        return "stretch"
    return "todo"


def parse_course():
    days, lessons, coverage = [], {}, []
    current, in_cov = None, False
    for line in COURSE.read_text(encoding="utf-8").splitlines():
        m = DAY_HEAD.match(line)
        if m:
            current = {"day": int(m.group(1)), "title": m.group(2).replace("✅", "").strip(), "lessons": []}
            days.append(current)
            in_cov = False
            continue
        if line.startswith("## Coverage A"):
            in_cov, current = True, None
            continue
        if line.startswith("## ") and not line.startswith("## Coverage A"):
            in_cov = False
        if current and LESSON_ROW.match(line):
            cells = [c for c in line.strip().strip("|").split("|")]
            lid = cells[0].strip()
            lesson = {
                "id": lid,
                "title": cells[1].strip(),
                "detail": " · ".join(c.strip() for c in cells[2:-1] if c.strip() and c.strip() != "—"),
                "status": status_of(cells[-1]),
                "note": cells[-1].strip(),
            }
            current["lessons"].append(lesson)
            lessons[lid] = lesson
        elif in_cov and re.match(r"^\|\s*[\d+–-]+\s*\|", line) and "---" not in line:
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            if len(cells) >= 3 and cells[0] != "#":
                rng = re.match(r"^(\d+)[–-](\d+)$", cells[0])
                if rng:                                   # "17–19 | A, B, C" -> 3 items
                    names = [n.strip() for n in cells[1].split(",")]
                    for i, n in zip(range(int(rng.group(1)), int(rng.group(2)) + 1), names):
                        coverage.append({"num": str(i), "item": n, "where": cells[2]})
                elif cells[0].isdigit():                  # skip the "+" extras row
                    coverage.append({"num": cells[0], "item": cells[1], "where": cells[2]})
    for c in coverage:
        ids = re.findall(r"\b(\d\.\d)\b", c["where"])
        sts = [lessons[i]["status"] for i in ids if i in lessons]
        if not sts:
            c["status"] = "partial" if ("Day 1–2 done" in c["where"] or "UT-0" in c["where"]) else "todo"
        elif all(s == "done" for s in sts):
            c["status"] = "done"
        elif any(s in ("done", "partial") for s in sts):
            c["status"] = "partial"
        else:
            c["status"] = "todo"
    return days, lessons, coverage


def parse_results():
    if not RESULTS.exists():
        return None
    root = ET.parse(RESULTS).getroot()
    res = {k: int(root.get(k, 0)) for k in ("total", "passed", "failed", "skipped")}
    res["when"] = datetime.fromtimestamp(RESULTS.stat().st_mtime).strftime("%Y-%m-%d %H:%M")
    methods = []
    for cls in root.iter("class"):
        for m in cls.iter("test-method"):
            if m.get("is-config") == "true":
                continue
            methods.append((cls.get("name"), m.get("name"), m.get("status"), m.get("duration-ms")))
    res["methods"] = methods
    return res


def last_commit():
    try:
        return subprocess.run(["git", "-C", str(ROOT), "log", "-1", "--format=%h · %s · %cd", "--date=short"],
                              capture_output=True, text=True, check=True).stdout.strip()
    except Exception:
        return "n/a"


LABEL = {"done": "Done", "partial": "In progress", "next": "Next", "todo": "To do", "stretch": "Stretch",
         "PASS": "Pass", "FAIL": "Fail", "SKIP": "Skip"}


def pill(status: str) -> str:
    return f'<span class="pill {status.lower()}">{LABEL.get(status, status)}</span>'


def bar(done: int, total: int) -> str:
    pct = round(100 * done / total) if total else 0
    return f'<div class="bar" role="img" aria-label="{pct}%"><span style="width:{pct}%"></span></div>'


def build():
    days, lessons, coverage = parse_course()
    fast = parse_fast()
    fast_lessons = [l for d in fast for l in d["lessons"]]
    for c in coverage:                     # fast track: touched once = done
        fl = [l for l in fast_lessons if c["num"] in l["nums"]]
        c["fast"] = fl
        if any(l["status"] == "done" for l in fl):
            c["status"] = "done"
        elif any(l["status"] == "partial" for l in fl) and c["status"] == "todo":
            c["status"] = "partial"
    results = parse_results()
    counted = [l for l in lessons.values() if l["status"] != "stretch"]
    done = sum(l["status"] == "done" for l in counted)
    partial = sum(l["status"] == "partial" for l in counted)
    total = len(counted)
    pct = round(100 * done / total) if total else 0
    nxt = (next((l for l in fast_lessons if l["status"] == "next"), None)
           or next((l for l in lessons.values() if l["status"] == "next"), None))
    ft_done = sum(l["status"] == "done" for l in fast_lessons)
    def fast_day(letter):
        ls = next((d["lessons"] for d in fast if d["day"] == letter), [])
        return sum(l["status"] == "done" for l in ls), len(ls)
    fa_done, fa_total = fast_day("A")
    fb_done, fb_total = fast_day("B")
    core = [l for d in fast if d["day"] in ("A", "B") for l in d["lessons"]]
    core_done = sum(l["status"] == "done" for l in core)
    def part(day_nums):
        ls = [l for d in days if d["day"] in day_nums for l in d["lessons"] if l["status"] != "stretch"]
        return sum(l["status"] == "done" for l in ls), len(ls)
    api_done, api_total = part({1, 2, 3, 4})      # setup + API
    ui_done, ui_total = part({5, 6, 7})           # Selenium UI + framework features
    cov_done = sum(c["status"] == "done" for c in coverage)
    cov_part = sum(c["status"] == "partial" for c in coverage)

    # --- KPI tiles
    if results:
        test_kpi = f'{results["passed"]}/{results["total"]}'
        test_sub = f'{results["failed"]} failed · {results["skipped"]} skipped · {results["when"]}'
    else:
        test_kpi, test_sub = "n/a", "run mvn clean test first"
    kpis = f"""
    <section class="kpis">
      <div class="kpi"><div class="k">Whole plan</div><div class="v">{done + ft_done}<small>/{done + partial + len(fast_lessons)}</small></div>
        {bar(done + ft_done, done + partial + len(fast_lessons))}<div class="s">Day 1–6 · core Day 3–4: {core_done}/{len(core)}</div></div>
      <div class="kpi"><div class="k">Day 3 · API + core</div><div class="v">{fa_done}<small>/{fa_total}</small></div>
        {bar(fa_done, fa_total)}<div class="s">POJO, client, DataProvider, Queue, Serialization</div></div>
      <div class="kpi"><div class="k">Day 4 · UI + rest</div><div class="v">{fb_done}<small>/{fb_total}</small></div>
        {bar(fb_done, fb_total)}<div class="s">Selenium, POM, collections, listener, JUnit</div></div>
      <div class="kpi"><div class="k">Already done before</div><div class="v">{done}<small> lessons</small></div>
        <div class="s">Day 1 setup + Day 2 CRUD · {partial} partial</div></div>
      <div class="kpi"><div class="k">Syllabus items covered</div><div class="v">{cov_done}<small>/{len(coverage)}</small></div>
        {bar(cov_done, len(coverage))}<div class="s">{cov_part} started · done = its fast-track lesson done</div></div>
      <div class="kpi"><div class="k">Last test run</div><div class="v">{test_kpi}</div><div class="s">{test_sub}</div></div>
      <div class="kpi"><div class="k">Next lesson</div><div class="v next">{nxt['id'] if nxt else '–'}</div>
        <div class="s">{md_inline(nxt['title']) if nxt else 'nothing marked as next'}</div></div>
    </section>"""

    # --- fast track
    fblocks = []
    for d in fast:
        rows = "".join(
            f"<tr class='{l['status']}'><td class='id'>{l['id']}{' ⭐' if l['star'] else ''}</td><td>{md_inline(l['title'])}"
            f"<div class='detail'>Syllabus: {md_inline(l['syllabus'])}</div></td>"
            f"<td class='num'>{html.escape(l['time'])}</td><td>{pill(l['status'])}</td></tr>"
            for l in d["lessons"])
        dd = sum(l["status"] == "done" for l in d["lessons"])
        fblocks.append(f"<details open><summary><b>Day {d['num']}</b> · {md_inline(d['title'])}"
                       f"<span class='count'>{dd}/{len(d['lessons'])}</span></summary>"
                       f"<table class='lessons'><tbody>{rows}</tbody></table></details>")
    past = []
    for d in days:
        if d["day"] > 2:
            continue                       # Day 3-7 are merged into Fast Day A/B + backlog
        ls = [l for l in d["lessons"] if l["status"] in ("done", "partial")]   # 2.2/2.5 moved into A1
        rows = "".join(
            f"<tr class='{l['status']}'><td class='id'>{l['id']}</td><td>{md_inline(l['title'])}"
            f"<div class='detail'>{md_inline(l['detail'])}</div></td><td></td><td>{pill(l['status'])}</td></tr>"
            for l in ls)
        dd = sum(l["status"] == "done" for l in ls)
        past.append(f"<details><summary><b>Day {d['day']}</b> · {md_inline(d['title'])}"
                    f"<span class='count'>{dd}/{len(ls)}</span></summary>"
                    f"<table class='lessons'><tbody>{rows}</tbody></table></details>")
    fast_section = ("<section><h2>Plan</h2><p class='hint'>Day 1–2 done · Day 3 = API + core · Day 4 = UI + rest (all 26 syllabus items, smallest version) · "
                    "Day 5 = API polish + CI · Day 6 = UI advanced + interview · ⭐ = never skip, others may slide to the next day.</p>"
                    + "".join(past) + "".join(fblocks) + "{BACKLOG}</section>")

    # --- backlog (numbered list under **Backlog in COURSE.md)
    text = COURSE.read_text(encoding="utf-8")
    blk = text[text.index("**Backlog"):].split("\n---", 1)[0] if "**Backlog" in text else ""
    items = [re.sub(r"^\d+\.\s*", "", l).strip() for l in blk.splitlines() if re.match(r"^\d+\.", l)]
    backlog_section = (f"<details><summary><b>Backlog</b> · after the 2 days<span class='count'>{len(items)} groups</span></summary>"
                       "<ol class='backlog'>" + "".join(f"<li>{md_inline(i)}</li>" for i in items) + "</ol></details>")

    # --- per day summary
    day_rows = []
    for d in days:
        ls = [l for l in d["lessons"] if l["status"] != "stretch"]
        dd = sum(l["status"] == "done" for l in ls)
        day_rows.append(f"<tr><td>Day {d['day']}</td><td>{md_inline(d['title'])}</td>"
                        f"<td class='num'>{dd}/{len(ls)}</td><td class='barcell'>{bar(dd, len(ls))}</td></tr>")
    day_table = ("<section><h2>Full plan (reference): progress by day</h2><table class='days'><thead><tr><th>Day</th><th>Module</th>"
                 "<th class='num'>Done</th><th>Progress</th></tr></thead><tbody>" + "".join(day_rows) + "</tbody></table></section>")

    # --- lessons per day
    blocks = []
    for d in days:
        rows = "".join(
            f"<tr class='{l['status']}'><td class='id'>{l['id']}</td><td>{md_inline(l['title'])}"
            f"<div class='detail'>{md_inline(l['detail'])}</div></td><td>{pill(l['status'])}</td></tr>"
            for l in d["lessons"])
        open_attr = " open" if any(l["status"] in ("next", "partial") for l in d["lessons"]) else ""
        dd = sum(l["status"] == "done" for l in d["lessons"])
        blocks.append(f"<details{open_attr}><summary><b>Day {d['day']}</b> · {md_inline(d['title'])}"
                      f"<span class='count'>{dd}/{len(d['lessons'])}</span></summary>"
                      f"<table class='lessons'><tbody>{rows}</tbody></table></details>")
    lesson_section = "<section><h2>Full plan lessons</h2>" + "".join(blocks) + "</section>"

    # --- coverage
    cov_rows = "".join(f"<tr><td class='id'>{html.escape(c['num'])}</td><td>{md_inline(c['item'])}</td>"
                       f"<td>{' '.join(l['id'] for l in c['fast']) or '–'}</td>"
                       f"<td>{pill(c['status'])}</td></tr>"
                       for c in coverage)
    cov_section = ("<section><h2>Syllabus coverage (26 items)</h2><p class='hint'>Done = its fast-track lesson is done · "
                   "In progress = started in Day 1–2.</p><table class='cov'><thead><tr><th>#</th><th>Item</th><th>Fast track lesson</th>"
                   "<th>Status</th></tr></thead><tbody>" + cov_rows + "</tbody></table></section>")

    # --- tests
    if results and results["methods"]:
        trs = "".join(f"<tr><td><code>{html.escape(c)}</code></td><td>{html.escape(m)}</td>"
                      f"<td class='num'>{html.escape(ms or '')} ms</td><td>{pill(s)}</td></tr>"
                      for c, m, s, ms in results["methods"])
        test_section = ("<section><h2>Last test run</h2><table class='tests'><thead><tr><th>Class</th><th>Test</th>"
                        "<th class='num'>Time</th><th>Result</th></tr></thead><tbody>" + trs + "</tbody></table></section>")
    else:
        test_section = "<section><h2>Last test run</h2><p class='hint'>No results yet: run <code>mvn clean test</code> in framework/.</p></section>"

    page = f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Framework status</title>
<style>
:root {{ --bg:#f7f7f5; --card:#fff; --ink:#1d1d1b; --muted:#6b6b66; --line:#e4e4df;
  --done:#2f7d4f; --done-bg:#e3f1e8; --part:#9a6a00; --part-bg:#fbf0d6; --next:#2d5fb3; --next-bg:#e2ebfa;
  --todo:#6b6b66; --todo-bg:#efefeb; --fail:#b3322d; --fail-bg:#f8e1df; --accent:#2d5fb3; }}
@media (prefers-color-scheme: dark) {{ :root:not([data-theme="light"]) {{
  --bg:#161615; --card:#1f1f1d; --ink:#ececE8; --muted:#a3a39c; --line:#33332f;
  --done:#7fcf9c; --done-bg:#1f3a2a; --part:#e6c062; --part-bg:#3d3214; --next:#8fb3f0; --next-bg:#1d2b45;
  --todo:#a3a39c; --todo-bg:#2a2a27; --fail:#f09a95; --fail-bg:#45201e; --accent:#8fb3f0; }} }}
:root[data-theme="dark"] {{ --bg:#161615; --card:#1f1f1d; --ink:#ececE8; --muted:#a3a39c; --line:#33332f;
  --done:#7fcf9c; --done-bg:#1f3a2a; --part:#e6c062; --part-bg:#3d3214; --next:#8fb3f0; --next-bg:#1d2b45;
  --todo:#a3a39c; --todo-bg:#2a2a27; --fail:#f09a95; --fail-bg:#45201e; --accent:#8fb3f0; }}
* {{ box-sizing:border-box; }}
body {{ margin:0; background:var(--bg); color:var(--ink); font:15px/1.5 -apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,sans-serif; }}
main {{ max-width:1000px; margin:0 auto; padding:24px 16px 48px; }}
h1 {{ font-size:24px; margin:0 0 4px; }} h2 {{ font-size:17px; margin:28px 0 10px; }}
.meta, .hint {{ color:var(--muted); font-size:13px; margin:0; }}
.kpis {{ display:grid; grid-template-columns:repeat(auto-fit,minmax(200px,1fr)); gap:12px; margin-top:20px; }}
.kpi {{ background:var(--card); border:1px solid var(--line); border-radius:10px; padding:14px; }}
.kpi .k {{ color:var(--muted); font-size:12px; text-transform:uppercase; letter-spacing:.04em; }}
.kpi .v {{ font-size:28px; font-weight:650; margin:2px 0 6px; font-variant-numeric:tabular-nums; }}
.kpi .v small {{ font-size:15px; color:var(--muted); font-weight:500; }} .kpi .v.next {{ color:var(--accent); }}
.kpi .s {{ color:var(--muted); font-size:12.5px; margin-top:6px; }}
.bar {{ height:8px; background:var(--todo-bg); border-radius:99px; overflow:hidden; }}
.bar span {{ display:block; height:100%; background:var(--done); border-radius:99px; }}
table {{ width:100%; border-collapse:collapse; background:var(--card); border:1px solid var(--line); border-radius:10px; overflow:hidden; }}
th, td {{ text-align:left; padding:8px 10px; border-bottom:1px solid var(--line); vertical-align:top; }}
th {{ font-size:12px; color:var(--muted); font-weight:600; text-transform:uppercase; letter-spacing:.04em; }}
tr:last-child td {{ border-bottom:0; }}
.num {{ text-align:right; font-variant-numeric:tabular-nums; white-space:nowrap; }}
.barcell {{ width:35%; vertical-align:middle; }} .id {{ font-variant-numeric:tabular-nums; color:var(--muted); width:56px; white-space:nowrap; }}
.detail {{ color:var(--muted); font-size:13px; margin-top:2px; }}
code {{ font:12.5px ui-monospace,SFMono-Regular,Menlo,monospace; background:var(--todo-bg); padding:1px 4px; border-radius:4px; }}
details {{ background:var(--card); border:1px solid var(--line); border-radius:10px; margin-bottom:8px; }}
details table {{ border:0; border-top:1px solid var(--line); border-radius:0 0 10px 10px; }}
summary {{ cursor:pointer; padding:10px 12px; list-style-position:inside; }}
summary .count {{ float:right; color:var(--muted); font-variant-numeric:tabular-nums; }}
tr.next td {{ background:var(--next-bg); }}
.backlog {{ border-top:1px solid var(--line); padding:10px 12px 10px 34px; margin:0; }}
.backlog li {{ margin:4px 0; }}
.pill {{ display:inline-block; font-size:12px; font-weight:600; padding:2px 8px; border-radius:99px; white-space:nowrap; }}
.pill.done, .pill.pass {{ color:var(--done); background:var(--done-bg); }}
.pill.partial {{ color:var(--part); background:var(--part-bg); }}
.pill.next {{ color:var(--next); background:var(--next-bg); }}
.pill.todo, .pill.stretch, .pill.skip {{ color:var(--todo); background:var(--todo-bg); }}
.pill.fail {{ color:var(--fail); background:var(--fail-bg); }}
@media (max-width:640px) {{ .barcell {{ width:30%; }} }}
</style></head>
<body><main>
<h1>Automation framework: final 6-day plan + status</h1>
<p class="meta">Generated {datetime.now().strftime('%Y-%m-%d %H:%M')} · source <code>notes/exercises/COURSE.md</code> · last commit {html.escape(last_commit())}</p>
{kpis}
{fast_section.replace("{BACKLOG}", "")}
{cov_section}
{test_section}
<p class="hint" style="margin-top:24px">Refresh: <code>python3 notes/tools/status_report.py</code> (run <code>mvn clean test</code> first for fresh test results).</p>
</main></body></html>"""
    OUT.write_text(page, encoding="utf-8")
    print(f"Wrote {OUT}  ·  plan {done + ft_done}/{done + partial + len(fast_lessons)}  ·  Day 3–6 {ft_done}/{len(fast_lessons)}  ·  syllabus {cov_done}/{len(coverage)}"
          + (f"  ·  tests {results['passed']}/{results['total']}" if results else ""))


if __name__ == "__main__":
    build()
