# SPDX-License-Identifier: AGPL-3.0-or-later
"""MkDocs hook: point links that the site cannot serve at the file on GitHub.

The site renders the markdown, SVG and PNG under docs/. Run records (txt, tsv, gz, logs, scripts) and source files
outside docs/ stay in the repository, so a relative link to one of them is rewritten to its GitHub URL. A link to a
directory goes to its README.md when the site has one, otherwise to the directory on GitHub.

The hand-written guides share navigation and search with the archive. The repository README lives at
overview/ and docs/README.md, the capability scoreboard, stays at scoreboard/.
"""
import csv
import math
import posixpath
import re
from pathlib import Path

from mkdocs.structure.files import File

REPO = "https://github.com/Hellblazer/lamina"
BRANCH = "develop"
ROOT = Path(__file__).resolve().parent.parent
WEB = ROOT / "docs-site" / "web"
GUIDES = {
    "index": "Cortical circuits in Java",
    "getting-started": "Getting started with Lamina",
    "circuits": "A guide to the circuits",
    "evidence": "How to read a result",
}
LINK = re.compile(r"(!?\[(?:[^\[\]]|\[[^\]]*\])*\]\()(<[^>]+>|[^)\s]+)((?:\s+\"[^\"]*\")?\))")
SKIP = re.compile(r"^(?:[a-z][a-z0-9+.-]*:|#|/)", re.I)


def _served(files, path):
    f = files.get_file_from_path(path)
    return f is not None and not f.inclusion.is_excluded()


def _rewrite(target, page_dir, files):
    raw = target[1:-1] if target.startswith("<") else target
    if SKIP.match(raw):
        return target
    path, sep, anchor = raw.partition("#")
    if not path:
        return target
    rel = posixpath.normpath(posixpath.join(page_dir, path))
    if not rel.startswith("../"):
        if _served(files, rel):
            return target
        readme = posixpath.join(rel, "README.md")
        if (ROOT / "docs" / rel).is_dir() and _served(files, readme):
            return posixpath.relpath(readme, page_dir or ".") + (sep + anchor if sep else "")
    repo_path = posixpath.normpath(posixpath.join("docs", page_dir, path))
    if repo_path.startswith("../"):
        return target
    kind = "tree" if (ROOT / repo_path).is_dir() else "blob"
    return f"{REPO}/{kind}/{BRANCH}/{repo_path}" + (sep + anchor if sep else "")


def on_page_markdown(markdown, page, config, files, **_):
    page_dir = posixpath.dirname(page.file.src_uri)
    # In the paper extracts, products such as [t-1](1 - G(2)[t]) collapse into spurious links.
    if page_dir.startswith("research/stack-spec/"):
        markdown = re.sub(r"\]\((?=[A-Za-z0-9]+ [+-] )", r"\\](", markdown)
    return LINK.sub(lambda m: m.group(1) + _rewrite(m.group(2), page_dir, files) + m.group(3), markdown)


def _overview(markdown):
    # the README's links are relative to the repository root; on the site they are relative to docs/
    # The site already links home from its header.
    markdown = re.sub(r"^Documentation site: .*\n\n?", "", markdown, flags=re.M)
    return re.sub(r"(\]\(<?)docs/", r"\1", markdown)


def on_files(files, config, **_):
    scoreboard = files.get_file_from_path("README.md")
    if scoreboard is not None:
        files.remove(scoreboard)
        scoreboard.dest_uri = "scoreboard/index.html"
        scoreboard.url = "scoreboard/"
        files.append(scoreboard)
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    files.append(File.generated(config, "overview.md", content=_overview(readme)))
    for name, title in GUIDES.items():
        meta = f"---\ntitle: {title}\ntemplate: guide.html\n---\n"
        files.append(File.generated(config, f"{name}.md", content=meta))
    for asset in (WEB / "assets").iterdir():
        if asset.is_file() and not asset.name.startswith("."):
            files.append(File.generated(config, f"assets/{asset.name}", abs_src_path=str(asset)))
    return files


def on_page_content(html, page, **_):
    # Keep HTML out of the Markdown/link rewriter, but include it in the search index.
    if page.meta.get("template") == "guide.html":
        return (WEB / (page.file.name + ".html")).read_text(encoding="utf-8")
    return html


def _traces():
    """The explorer uses only the two word cells from the independent probe."""
    records = ROOT / "docs/cartword/probe/out"
    traces = {}
    for folder in ("printed/", ""):
        for figure in (3, 5, 6, 7):
            name = f"{folder}fig{figure}_trace.tsv"
            samples = []
            with (records / name).open(encoding="utf-8", newline="") as data:
                for ms, row in enumerate(csv.DictReader(data, delimiter="\t")):
                    pair = [float(row[key]) for key in ("CL6", "CL7")]
                    if int(row["t_ms"]) != ms or not all(math.isfinite(x) for x in pair):
                        raise ValueError(f"{name}: invalid sample at {ms} ms")
                    samples.append(pair)
            if len(samples) != 601:
                raise ValueError(f"{name}: expected one sample per ms from 0 to 600")
            traces[name] = samples
    return traces


def on_page_context(context, page, **_):
    if page.is_homepage:
        context["traces"] = _traces()
    return context
