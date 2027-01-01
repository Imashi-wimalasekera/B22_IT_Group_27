"""Archive one completed Maven run before starting the next."""
import json
import shutil
import sys
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path

target = Path("target")
out = Path("reports/member3_224009N") / sys.argv[1]
out.mkdir(parents=True, exist_ok=False)
def scope_html(path, destination):
    # The Cucumber HTML plugin embeds source from every discovered feature,
    # including login examples. Keep only documents used by executed cases.
    html = path.read_text(encoding="utf8")
    prefix = "window.CUCUMBER_MESSAGES = "
    start = html.index(prefix) + len(prefix)
    messages, length = json.JSONDecoder().raw_decode(html[start:])
    ids = {m["testCase"]["pickleId"] for m in messages if "testCase" in m}
    uris = {m["pickle"]["uri"] for m in messages if "pickle" in m and m["pickle"]["id"] in ids}
    assert uris and all(uri.endswith("/m3_plants.feature") for uri in uris)
    scoped = [m for m in messages if all(m[k]["uri"] in uris for k in
              ("pickle", "source", "gherkinDocument") if k in m)]
    payload = json.dumps(scoped, separators=(",", ":")).replace("<", r"\u003c")
    destination.write_text(html[:start] + payload + html[start + length:], encoding="utf8")


scope_html(target / "cucumber-report.html", out / "cucumber-report.html")
shutil.copy2(target / "cucumber.json", out)
suite = ET.Element("testsuite", name="224009N")
failed = 0
for feature in json.loads((out / "cucumber.json").read_text(encoding="utf8")):
    for case in feature["elements"]:
        ident, = [t["name"][1:] for t in case["tags"] if t["name"].startswith("@M3-")]
        results = [step["result"] for key in ("before", "steps", "after") for step in case.get(key, [])]
        seconds = sum(r.get("duration", 0) for r in results) / 1e9
        test = ET.SubElement(suite, "testcase", name=ident, classname=case["name"],
                             time=str(seconds), timestamp=case["start_timestamp"])
        errors = [r for r in results if r["status"] != "passed"]
        if errors:
            failed += 1
            ET.SubElement(test, "failure").text = "\n".join(r.get("error_message", r["status"]) for r in errors)
        folder = target / "member3"
        shutil.copy2(folder / (ident + ".txt"), out)
        if "-UI-" in ident:
            shutil.copy2(folder / (ident + ".png"), out)
            if errors and (folder / (ident + ".zip")).exists():
                # Retain actions and screenshots only. Never export network or storage state.
                with zipfile.ZipFile(folder / (ident + ".zip")) as src, zipfile.ZipFile(out / (ident + ".zip"), "w", zipfile.ZIP_DEFLATED) as dest:
                    for name in src.namelist():
                        if name.endswith((".trace", ".jpeg", ".jpg", ".png")):
                            dest.writestr(name, src.read(name))
                        elif name.endswith(".network"):
                            dest.writestr(name, "")
suite.set("tests", str(len(suite)))
suite.set("failures", str(failed))
ET.ElementTree(suite).write(out / "junit.xml", encoding="utf-8", xml_declaration=True)
print(len(suite), "scenarios,", failed, "failures")
