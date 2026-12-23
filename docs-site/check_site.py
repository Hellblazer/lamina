# SPDX-License-Identifier: AGPL-3.0-or-later
"""Check the built HTML, including links that never pass through Markdown."""
import sys
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import unquote, urljoin, urlsplit


class Page(HTMLParser):
    def __init__(self, path):
        super().__init__()
        self.ids = set()
        self.links = set()
        self.feed(path.read_text(encoding="utf-8"))
        self.close()

    def handle_starttag(self, tag, attrs):
        for key, value in attrs:
            if key == "id":
                self.ids.add(value)
            if key in ("href", "src") and value:
                self.links.add(value)


def check(root):
    prefix = "/lamina/"
    pages = {path.relative_to(root).as_posix(): Page(path) for path in root.rglob("*.html")}
    if "index.html" not in pages or "trace" not in pages["index.html"].ids:
        raise SystemExit("Missing Lamina homepage or trace explorer")
    failures = []
    for source, page in pages.items():
        for link in sorted(page.links):
            target = urlsplit(urljoin(prefix + source, link))
            if target.scheme or target.netloc:
                continue
            path = unquote(target.path)
            relative = path.removeprefix(prefix)
            if not path.startswith(prefix) or ".." in Path(relative).parts:
                failures.append(f"{source}: outside the project site: {link}")
                continue
            if path.endswith("/"):
                relative += "index.html"
            if relative not in pages and not (root / relative).is_file():
                failures.append(f"{source}: missing file: {link}")
            elif relative in pages and target.fragment and unquote(target.fragment) not in pages[relative].ids:
                failures.append(f"{source}: missing fragment: {link}")
    if failures:
        raise SystemExit("\n".join(failures))
    print(f"Checked local links and anchors on {len(pages)} pages.")


if __name__ == "__main__":
    check(Path(sys.argv[1]))
