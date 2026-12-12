# SPDX-License-Identifier: AGPL-3.0-or-later
"""MkDocs hook: point links that the site cannot serve at the file on GitHub.

The site renders the markdown, SVG and PNG under docs/. Run records (txt, tsv, gz, logs, scripts) and source files
outside docs/ stay in the repository, so a relative link to one of them is rewritten to its GitHub URL. A link to a
directory goes to its README.md when the site has one, otherwise to the directory on GitHub.
"""
import posixpath
import re
from pathlib import Path

REPO = "https://github.com/Hellblazer/lamina"
BRANCH = "develop"
ROOT = Path(__file__).resolve().parent.parent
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
    return LINK.sub(lambda m: m.group(1) + _rewrite(m.group(2), page_dir, files) + m.group(3), markdown)
