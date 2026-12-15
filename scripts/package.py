"""Inspect a Maven binary and stage unsigned Central files with a CycloneDX SBOM."""
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import xml.etree.ElementTree as ET
from zipfile import ZipFile

target = Path("target")
pom = Path("pom.xml")
root = ET.parse(pom)
group, name, version = [root.findtext("{*}" + field)
                        for field in ("groupId", "artifactId", "version")]
if (group, name) != ("se.martinaasa", "swedish-calendar"):
    raise SystemExit("Incorrect coordinates")
for item in root.findall(".//{*}dependencies/{*}dependency"):
    # In a plugin the dependency belongs to the build process alone.
    if item in root.findall(".//{*}plugin/{*}dependencies/{*}dependency"):
        continue
    if item.findtext("{*}scope") != "test":
        raise SystemExit(f"Unexpected production dependency: {item.findtext('{*}artifactId')}")
for field in ("name", "url", "description", "licenses/{*}license/{*}name",
              "developers/{*}developer/{*}name", "scm/{*}connection"):
    if not root.findtext("{*}" + field):
        raise SystemExit(f"Missing publication field {field}")
stamp = root.findtext("{*}properties/{*}project.build.outputTimestamp")
prefix = f"{name}-{version}"
binary = target / f"{prefix}.jar"
source = Path("src/main/java")
classes = {str(f.relative_to(source).with_suffix(".class")) for f in source.rglob("*.java")}
with ZipFile(binary) as jar:
    if {s for s in jar.namelist() if s.endswith(".class")} != classes:
        raise SystemExit("Unexpected binary class inventory")
    if jar.read(f"META-INF/maven/{group}/{name}/pom.xml") != pom.read_bytes():
        raise SystemExit("Embedded POM differs from release POM")
    if jar.read("META-INF/LICENSE") != Path("LICENSE").read_bytes() or jar.testzip():
        raise SystemExit("Corrupt binary or incorrect licence")

directory = target / "staging" / group.replace(".", "/") / name / version
directory.mkdir(parents=True, exist_ok=True)
shutil.copyfile(binary, directory / binary.name)
shutil.copyfile(pom, directory / f"{prefix}.pom")
for kind, base in (("sources", source), ("javadoc", target / "apidocs")):
    output = directory / f"{prefix}-{kind}.jar"
    subprocess.run(["jar", "--create", "--file", output, "--date", stamp,
                    "-C", base, ".", "-C", target / "classes", "META-INF/LICENSE"], check=True)
    with ZipFile(output) as jar:
        if jar.testzip():
            raise SystemExit(f"Corrupt {kind} archive")
        for file in base.rglob("*"):
            if file.is_file() and jar.read(str(file.relative_to(base))) != file.read_bytes():
                raise SystemExit(f"Archive differs from {file}")
        if kind == "javadoc":
            for page in classes - {"module-info.class", "swedishcalendar/AnnualRule.class",
                                   "swedishcalendar/package-info.class"}:
                jar.getinfo("swedishcalendar/" + page.replace(".class", ".html"))
        print(output, output.stat().st_size, "bytes")

digest = hashlib.sha256(binary.read_bytes()).hexdigest()
ref = f"pkg:maven/{group}/{name}@{version}"
bom = {
    "bomFormat": "CycloneDX", "specVersion": "1.6", "version": 1,
    "metadata": {"component": {
        "type": "library", "group": group, "name": name, "version": version,
        "bom-ref": ref, "purl": ref, "licenses": [{"license": {"id": "MIT"}}],
        "hashes": [{"alg": "SHA-256", "content": digest}],
    }},
    "components": [], "dependencies": [{"ref": ref, "dependsOn": []}],
}
sbom = directory / f"{prefix}-cyclonedx.json"
sbom.write_text(json.dumps(bom, indent=2) + "\n")
if json.loads(sbom.read_text()) != bom:
    raise SystemExit("SBOM verification failed")

files = [*directory.glob("*.jar"), *directory.glob("*.pom"), *directory.glob("*.json")]
if len(files) != 5:
    raise SystemExit("Unexpected staging contents")
for file in files:
    for algorithm in ("md5", "sha1", "sha256", "sha512"):
        checksum = Path(f"{file}.{algorithm}")
        checksum.write_text(hashlib.new(algorithm, file.read_bytes()).hexdigest())
        if subprocess.check_output([algorithm + "sum", file], text=True).split()[0] != checksum.read_text():
            raise SystemExit(f"Checksum verification failed for {file}")
if len(list(directory.iterdir())) != 25:
    raise SystemExit("Unexpected files alongside unsigned artefacts")
print(binary, binary.stat().st_size, "bytes", digest)
print("0 production dependencies, verified 5 artefacts and 20 checksums in", directory)
