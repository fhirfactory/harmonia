# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Write synthetic, render-only version 1 inputs. No images or credentials are provisioned."""
import hashlib
import json
from pathlib import Path
import sys

DOMAINS = "AU AZ LG MT CF RM".split()
PARTICIPANTS = [f"J{i}" for i in range(1, 9)] + ["P1", "P2"]
BRIDGES = ["B1", "B2", "B3"]
NUMBERS = "One Two Three Four Five Six Seven Eight".split()


def inputs(small=False):
    """Filter after numbering so R-small retains addresses, Roles and interaction IDs."""
    peers = PARTICIPANTS[:2] + PARTICIPANTS[-2:] if small else PARTICIPANTS
    owners = []
    for index, key in enumerate(PARTICIPANTS + BRIDGES, 11):
        if key not in peers + BRIDGES:
            continue
        bridge = key in BRIDGES
        kind = dict(J="JAVA", P="PYTHON", B="BRIDGE")[key[0]]
        stem = dict(J="JVM.Subsystem", P="Python.Subsystem", B="JVM.MeshBridge")[key[0]]
        role = "Paradeigma.MeshTest." + stem + "-" + NUMBERS[int(key[1:]) - 1]
        mesh = f"172.28.0.{index}"
        image = "offline.invalid/" + kind.lower() + "@sha256:" + hashlib.sha256(kind.encode()).hexdigest()
        bindings = {d: dict(credential=key + "-" + d, host=mesh if bridge else "",
                            routerPort=12000+i if bridge else 0, wssPort=13000+i if bridge else 0)
                    for i, d in enumerate(DOMAINS, 1)}
        owners.append(dict(key=key, role=role, kind=kind, image=image, mesh=mesh, bindings=bindings,
                           management=f"172.29.0.{index}", managementPort=9443, trust="fixture-ca",
                           peers=[] if bridge else [p for p in peers if p != key],
                           gateways={"P1": ["B2","B1","B3"], "P2": ["B3","B1","B2"]}.get(key, [])))
    version = dict(schemaVersion=1, revision=1)
    project = "r-small" if small else "r"
    deployment = dict(**version, id=project, project=project, memoryMiB=512, cpuLimit=1, capacity=64,
                      frameBudgetBytes=4096, leaseSeconds=30, assessmentSeconds=5,
                      trustRefs=["fixture-ca"], owners=owners)
    edges = []
    n = 0
    for domain in DOMAINS:
        for source in PARTICIPANTS:
            for destination in PARTICIPANTS:
                if source == destination:
                    continue
                n += 1
                if source in peers and destination in peers:
                    for function in ("RMI", "MESSAGE", "NOTIFICATION"):
                        edges.append(dict(subject=f"Interaction.{n:02}.{function}", domain=domain,
                                          source=source, destination=destination, function=function, weight=1))
    workload = dict(**version, id="reference", generator="round-v1", edges=edges,
                    seeds={p: 1001+PARTICIPANTS.index(p) for p in peers}, minBytes=32, maxBytes=32,
                    intervalMs=50, outstanding=64, deadlineMs=2000)
    scenario = dict(**version, id="offline", deploymentId=project, deploymentRevision=1,
                    workloadId="reference", workloadRevision=1, faultSeed=701, warmupSeconds=60,
                    activeSeconds=60, recoverySeconds=60, sampleMs=1000,
                    faults=[dict(category="ROUTER", target="B1", domain="AU", startSeconds=0, durationSeconds=10)])
    return dict(deployment=deployment, workload=workload, scenario=scenario)


def write(folder, documents):
    folder.mkdir()
    for name, data in documents.items():
        (folder / (name + ".json")).write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    if len(sys.argv) != 3 or sys.argv[1] not in ("R", "R-small"):
        sys.exit("reference.py R|R-small NEW_DIRECTORY")
    write(Path(sys.argv[2]), inputs(sys.argv[1] == "R-small"))
