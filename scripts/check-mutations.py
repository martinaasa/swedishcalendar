"""Require the exact mutation score and list every survivor for review."""
from collections import Counter
from pathlib import Path
import xml.etree.ElementTree as ET

report = Path("target/pit-reports/mutations.xml")
results = ET.parse(report).findall("mutation")
counts = Counter(item.attrib["status"] for item in results)
for item in results:
    if item.attrib["status"] != "KILLED":
        print(item.attrib["status"], item.findtext("sourceFile"), item.findtext("lineNumber"),
              item.findtext("description"))
print(counts)
if not results or counts["KILLED"] * 100 < len(results) * 95:
    raise SystemExit("Fewer than 95% of mutations were killed")
if counts.keys() - {"KILLED", "SURVIVED"}:
    raise SystemExit("Unresolved mutants require investigation")
