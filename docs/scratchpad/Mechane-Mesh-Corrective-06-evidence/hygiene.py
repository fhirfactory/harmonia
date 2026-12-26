"""Check the exact engineering submission from the repository root without changing the index."""
import hashlib
from pathlib import Path
import re
import subprocess

evidence = Path(__file__).resolve().parent.relative_to(Path.cwd())
docs = evidence.parent
def git(*args):
    return subprocess.check_output(["git", *args], timeout=15)

head = git("rev-parse", "HEAD").decode().strip()
index = hashlib.sha256(git("ls-files", "-s")).hexdigest()
assert head == "7b84987e8688063dcb2b67c43d293539156ca74a"
assert index == "6770da10c9c08677b4114409a855e09b8ec5b9befcf78deb2ef162d9b84a279f"
assert not git("diff", "--cached", "--name-only")
print("PASS entry and result HEAD", head, "index listing SHA-256", index)
git("diff", "--check")
paths = [Path(name) for name in (git("diff", "--name-only") +
         git("ls-files", "--others", "--exclude-standard")).decode().splitlines()]
for path in paths:
    assert (path.is_relative_to("mechane/mechane-mesh") or
            path.is_relative_to(docs) and path.relative_to(docs).parts[0].startswith(
                ("Mechane-Mesh-Corrective-06-", "Mechane-Mesh-Corrective-05-engineering-notes.md"))), path
    if path == evidence / "hygiene.txt":
        continue
    content = path.read_text()
    assert not content or content.endswith("\n") and not content.endswith("\n\n"), path
    assert all(line.rstrip() == line for line in content.splitlines()), path
    if path.suffix == ".txt":
        assert not re.search(r"BEGIN .*PRIVATE KEY|auth_value=|PRIVATE_VALUE", content)
print("PASS git diff --check, scope, whitespace and basic test-secret marker scan")
digests = {}
for name in ("checks-reviewed.txt", "assurance-reviewed.txt"):
    for digest, path in re.findall(r"^([0-9a-f]{64}) (.+)$", (evidence / name).read_text(), re.M):
        assert hashlib.sha256(Path(path).read_bytes()).hexdigest() == digest, path
        digests[Path(path)] = digest
assert all(p in digests for p in paths if p.is_relative_to("mechane/mechane-mesh"))
print("PASS", len(digests), "recorded source and POM digests including every changed Mesh source")
matrix = docs / "Mechane-Mesh-Corrective-06-disposition-matrix.md"
assert re.findall(r"^\| Q(\d\d) ", matrix.read_text(), re.M) == [f"{n:02}" for n in range(1,21)]
for path in (matrix, docs / "Mechane-Mesh-Corrective-06-engineering-notes.md", evidence / "README.md"):
    content = path.read_text()
    references = dict(re.findall(r"^\[([\w-]+)\]: (.+)$", content, re.M))
    assert set(re.findall(r"\]\[([\w-]+)\]", content)) <= references.keys()
    for link in [*references.values(), *re.findall(r"\]\(([^)]+)\)", content)]:
        assert (path.parent / link.split("#")[0]).exists(), link
print("PASS Q01–Q20 in order and local document destinations (anchors not evaluated)")
