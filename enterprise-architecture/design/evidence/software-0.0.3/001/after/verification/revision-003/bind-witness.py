# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Verify selected source membership and the exact JVM inputs used by a bounded live witness."""
import hashlib
from pathlib import Path
import os
import re
import subprocess
import sys

root = Path(__file__).resolve().parent
reference = root / sys.argv[1] / "source.sha256"
expected = {line[66:]: line[:64] for line in reference.read_text().splitlines()}
paths = subprocess.check_output(["git", "ls-files", "-c", "-o", "--exclude-standard", "-z"],
                                timeout=15).decode().split("\0")
pattern = r"(^|/)pom.xml$|/src/(main|test|it)/|^deployment/|^kybernetes/participants/|^architecture-release.json$"
members = {item for item in paths if re.search(pattern, item) and Path(item).is_file()}
if members != set(expected):
    sys.exit("Selected source membership changed")
for name in sorted(members):
    if hashlib.sha256(Path(name).read_bytes()).hexdigest() != expected[name]:
        sys.exit("Selected source changed: " + name)
print("Verified", len(members), "inputs against", sys.argv[1], hashlib.sha256(reference.read_bytes()).hexdigest())
# Hash paths relative to their classpath root. Do not retain secret-bearing runner reports or environment.
runtime = hashlib.sha256()
count = 0
for i, value in enumerate(sys.argv[2].split(os.pathsep)):
    if not value:
        sys.exit("Unbounded classpath entry")
    path = Path(value)
    if not path.exists():
        sys.exit("Missing classpath entry " + path.name)
    for item in sorted(path.rglob("*")) if path.is_dir() else [path]:
        if item.is_file():
            relative = item.relative_to(path).as_posix() if path.is_dir() else item.name
            runtime.update(f"{i}/{relative}\0".encode())
            runtime.update(hashlib.sha256(item.read_bytes()).digest())
            count += 1
print("Ordered runtime files", count, runtime.hexdigest())
