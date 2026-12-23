"""Знімає сторінку застосунку та справжній вивід терміналу."""
import html
import re
from pathlib import Path
from playwright.sync_api import sync_playwright

OUT = Path("out")


def terminal(page, name, text):
    text = re.sub(r"\x1b\[[0-9;]*m", "", text)
    page.set_content(
        "<body style='margin:0;background:#1e1e1e'><pre style='margin:0;padding:16px;color:#ddd;"
        "font:14px/1.45 monospace;white-space:pre-wrap;overflow-wrap:anywhere'>"
        + html.escape(text) + "</pre></body>")
    page.screenshot(path=OUT / name, full_page=True)


with sync_playwright() as p:
    browser = p.chromium.launch(channel="chrome")
    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    page.goto("http://localhost:8080/")
    page.fill("#author", "Марія")
    page.fill("#text", "Відгук, доданий через форму на сторінці.")
    page.click("button")
    page.wait_for_function("document.querySelectorAll('#list li').length === 3")
    page.screenshot(path=OUT / "page.png", full_page=True)

    log = (OUT / "jetty.log").read_text(encoding="utf-8").splitlines()
    app = [l for l in log if re.search(r"Started Server|AppInit|CommentsServlet", l)]
    terminal(page, "log.png", "\n".join(app))
    terminal(page, "requests.png", (OUT / "requests.txt").read_text(encoding="utf-8"))
    tests = (OUT / "tests.log").read_text(encoding="utf-8").splitlines()
    start = next(i for i, l in enumerate(tests) if "T E S T S" in l)
    terminal(page, "tests.png", "$ mvn verify\n" + "\n".join(tests[start - 1:]))
    browser.close()
