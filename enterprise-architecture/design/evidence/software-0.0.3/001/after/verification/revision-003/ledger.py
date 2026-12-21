# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Check revision membership, witnesses and test results for the review ledger."""
import csv
import json
from collections import Counter
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parent
after = root.parents[1]
ea = Path("enterprise-architecture")
plan = ea / "testing/plans/kleio-test-plan.v000.003.md"
release = ea / "design/evidence/1.1.46/001/after/release-1.1.46/correspondence.json"
mapping = json.loads(release.read_text())
run = sys.argv[1]
with (root / run / "observations.csv").open() as source:
    observed = list(csv.DictReader(source))
passed = {o["Suite"].split(".")[-1] for o in observed if o["Observed"] == "PASS"}
with (after / "kleio-vector-results.csv").open() as source:
    earlier = {r["Vector"]: r for r in csv.DictReader(source)}
missing = {
    "D": "Live four-process HA evidence in cluster/composed-2.txt. Controlled assignment and operational evidence prevent D credit",
    "T": "See bootstrap/import-1.txt for isolated live import. Full consumer topology on D outstanding",
    "K": "Full T profile plus independently enforced operational evidence and host permissions outstanding",
    "X": "Live supported runtime participation on D outstanding. See interop/streaming.txt for offline bytes",
    "S": "Deployed operation and diagnostic separation outstanding. No release scope transfer",
}
applicable = {
    "04": "B0, checksum, native R5 and sole detail at zero. INAPPLICABLE nonzero position until another authorised detail",
    "05": "Serializer removed required type during PostgreSQL reconstruction. Read and verification both withheld",
    "07": "Unapproved edition rejected and valid membership change conflicts. INAPPLICABLE second governed edition",
    "11": "Lost acknowledgement, writer exit, original route and time on replay. INAPPLICABLE second governed edition",
}
review = {
    "01": "Full reactor. See observations and previous suite comparison",
    "02": "Integrated fixtures cannot establish deployed production coverage",
    "03": "Direct imports and dependencies checked. Effective host ownership open",
    "04": "See conformance.md for actual assertions and missing runtime checks",
    "05": "See continuation-guide.csv. Semantic documentation and failure review incomplete",
    "07": "Source inventories present. Runtime profiles and earlier attribution gaps remain",
    "08": "K12 and dependent gates remain outstanding",
}
# Use the plan's own many-to-many mapping. Retain the full vector ID and separate
# partial engineering observations from the result against the required profile.
coverage = {}
for line in plan.read_text().splitlines():
    if line.startswith("| AC-"):
        fields = line.split("|")
        for case in re.findall(r"\[(KLEIO-[A-Z]+-\d+)\]", fields[2]):
            coverage.setdefault(case, []).append(fields[1].split()[0])
if {ac for group in coverage.values() for ac in group} != {f"AC-{i}" for i in range(1, 15)}:
    raise ValueError("Incomplete plan mapping")
rows = {}
for line in plan.read_text().splitlines():
    if not re.match(r"^\| KLEIO-[A-Z]+-\d+\.\d+ \|", line):
        continue
    vector, profile, stimulus, observation = [c.strip() for c in line.strip("|").split("|")]
    if vector in rows:
        raise ValueError(vector)
    prior = earlier.get(vector, {})
    key = vector.split(".")[1]
    evidence = ""
    if profile == "A":
        witness = sys.argv[2]
        record = (root / witness / "run.txt").read_text()
        suite = "net.fhirfactory.harmonia.themis.central.distribution.KleioAgentAuthorityLiveIT"
        if not re.search(r"Tests run: 1, Failures: 0, Errors: 0, Skipped: 0.* -- in " + re.escape(suite), record):
            raise ValueError("Missing live Agent witness")
        if "Source correspondence PASS" not in record or "exit 0" not in record:
            raise ValueError("Unresolved live Agent run")
        group = vector.split("-")[1]
        if group not in ("AGENT", "CONFIG"):
            raise ValueError("Unmapped profile A vector")
        evidence = witness + "/run.txt / KleioAgentAuthorityLiveIT." + ("exercise" if group == "AGENT" else "configurations")
        outcome = "PASS"
        note = "Live registered Themis, two signed identities, host processing gates, real Agent and Satellite. Seeded grants. Dispatch only."
    elif profile in missing:
        outcome, note = "UNEXECUTED", missing[profile]
        if vector == "KLEIO-CAUSE-0001.16":
            note = "Native loss and restart in signal/mesh-1.txt plus HTTPS replay in signal-9/run.txt. Full K host denial and distribution outstanding"
        if vector in {"KLEIO-INTEROP-0001.06", "KLEIO-INTEROP-0001.07", "KLEIO-INTEROP-0001.08"}:
            note = "Python HTTP mesh exists. No applicable mandatory Kleio rule or correlated protected outcome established. See continuation.md"
    elif profile == "R":
        evidence = run + "/observations.csv and boundaries-continuation.txt"
        outcome, note = "UNRESOLVED", review[key]
        if key == "01" and "MISSING" not in (root / run / "comparison.txt").read_text() and all(
                o["Observed"] == "PASS" for o in observed) and "Source correspondence PASS" in (
                root / run / "run.txt").read_text():
            outcome = "PASS"
    else:
        if (profile, stimulus, observation) != tuple(prior[k] for k in ("Profile", "Stimulus", "Required observation")):
            raise ValueError("Review changed vector " + vector)
        suites = prior["Evidence"].split(" / ")[1].split(" + ")
        if vector == "KLEIO-REP-0001.05":
            suites = ["InformationUnitRevisionTest"]
        evidence = run + " / " + " + ".join(suites)
        if not set(suites).issubset(passed):
            raise ValueError("Missing witness " + vector)
        if vector == "KLEIO-CONTEXT-0001.13":
            checks = (root / "history/charged-1.txt").read_text()
            if any("PASS " + scheme + " retention" not in checks for scheme in ("https", "urn")):
                raise ValueError(vector)
            evidence += " and history/charged-1.txt"
            outcome, note = "PASS", "Real PostgreSQL, independent R5 validation, controlled historical owner, both forms"
        elif vector.startswith("KLEIO-CONTEXT") and key in applicable:
            if key in ("07", "11"):
                suites.append("AuditParcelTest")
                evidence += " + AuditParcelTest"
            if not set(suites).issubset(passed) or any(o["Observed"] != "PASS" for o in observed):
                raise ValueError(vector)
            if key == "05" and "MissingDetailType.java" not in (root / run / "source.sha256").read_text():
                raise ValueError("Reconstruction fault absent")
            outcome, note = "PASS", applicable[key]
            if key == "11":
                evidence += " and ha/run.txt"
        elif vector == "KLEIO-REP-0001.05":
            outcome, note = "UNRESOLVED", "Real provider round trip remains open"
        else:
            if prior["Outcome"] != "PASS" or any(o["Observed"] != "PASS" for o in observed):
                raise ValueError(vector)
            outcome, note = "PASS", "Same isolated stimulus and oracle reviewed against the rerun"
    case = vector.split(".")[0]
    rows[vector] = [vector, profile, outcome, evidence, note, stimulus, observation,
                    "000.003", " ".join(coverage[case])]
if (len(rows) != 325 or set(rows) - set(earlier) != set(mapping["added"])
        or set(earlier) - set(rows) != set(mapping["retired"])):
    raise ValueError("Plan membership mismatch")
with (root / "vectors.csv").open("w") as stream:
    writer = csv.writer(stream, lineterminator="\n")
    writer.writerow(["Vector", "Profile", "Outcome", "Evidence", "Qualification", "Stimulus", "Required observation", "Plan revision", "Criteria"])
    writer.writerows(rows.values())
print("Plan membership PASS", len(rows), "active", len(mapping["added"]), "added", len(mapping["retired"]), "retired")
print(dict(Counter(r[2] for r in rows.values())))
for p in sorted({r[1] for r in rows.values()}):
    print(p, dict(Counter(r[2] for r in rows.values() if r[1] == p)))
