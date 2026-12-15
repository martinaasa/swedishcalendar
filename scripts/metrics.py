"""Print development measurements from a completed Maven verification."""
import hashlib
from pathlib import Path
import subprocess
import xml.etree.ElementTree as ET

target = Path("target")
if Path(".git").exists():
    print("HEAD", subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip())
    if subprocess.check_output(["git", "status", "--porcelain"]):
        print("Working tree changes present")
for area in ("main", "test"):
    files = sorted(Path("src", area, "java").rglob("*.java"))
    print(area, len(files), "files,", sum(len(p.read_text().splitlines()) for p in files), "lines")
suites = [ET.parse(p).getroot() for p in sorted((target / "surefire-reports").glob("TEST-*.xml"))]
if not suites:
    raise SystemExit("Missing test reports")
for key in ("tests", "failures", "errors", "skipped"):
    print(key, sum(int(suite.attrib[key]) for suite in suites))
for output in (target / "surefire-reports").glob("TEST-*PropertiesTest.xml"):
    for line in output.read_text().splitlines():
        if line.startswith(("tries ", "checks ", "seed ")):
            print(line.split("|")[0].strip())
for counter in ET.parse(target / "site/jacoco/jacoco.xml").findall("counter"):
    if counter.get("type") in ("LINE", "BRANCH"):
        print(counter.attrib)
jar, = target.glob("swedish-calendar-*.jar")
print(jar, jar.stat().st_size, "bytes", hashlib.sha256(jar.read_bytes()).hexdigest())
