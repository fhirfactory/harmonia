# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Prepare reusable non-secret participant templates without starting or resetting a deployment."""
import argparse
import hashlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PROFILE = ROOT / "enterprise-architecture/design/evidence/1.1.46/001/after/temporal/configuration"


def read(path):
    """These checked-in simple templates use one explicit key=value per line."""
    values = {}
    for raw in path.read_text().splitlines():
        if not raw.strip() or raw.lstrip().startswith("#"):
            continue
        key, value = raw.split("=", 1)
        if not value or key in values:
            raise ValueError(f"Invalid or duplicate setting in {path.name}")
        values[key] = value
    return values


def echo_templates():
    """Keep the two writer identities separate and leave reader provisioning explicit."""
    original = read(ROOT / "deployment/echo/echo-central.properties.example")
    defaults = read(PROFILE / "echo-central.properties")
    if any(original.get(k) != v for k, v in defaults.items()):
        raise ValueError("Review Echo temporal default drift")
    for i, suffix in enumerate("ab"):
        local = original.copy()
        node = f"123e4567-e89b-42d3-a456-42661417400{i+2}"
        local["central.nodeId"] = local["signing.keyAlias"] = node
        for field in ("keyStore", "passwordFile"):
            key = f"signing.{field}"
            local[key] = local[key].replace("echo-central-signing", f"echo-central-{suffix}-signing")
        for key in ("database.jdbcUrl", "retrieval.database.jdbcUrl"):
            local[key] = "jdbc:postgresql://postgres.synthetic.invalid:5432/harmonia?sslmode=verify-full"
        for domain in ("synchronous", "asynchronous"):
            prefix = f"jgroups.{domain}."
            port = local[prefix+"bindPort"]
            local[prefix+"bindAddress"] = f"192.0.2.{51+i}"
            local[prefix+"initialHosts"] = ",".join(f"192.0.2.{peer}[{port}]" for peer in (51, 52))
            local[prefix+"allowedMemberHosts"] = ",".join(f"192.0.2.{peer}/{port}" for peer in (51, 52))
        local["themis.memberId"] = f"echo-central-{suffix}-retrieval"
        local["themis.centralNodeId"] = f"themis-{suffix}"
        local["themis.clusterName"] = "synthetic-harmonia-themis-central"
        local["themis.transport.bindAddress"] = f"192.0.2.{51+i}"
        local["themis.transport.initialHosts"] = "192.0.2.41[7700],192.0.2.42[7700]"
        local["themis.transport.allowedMemberHosts"] = "192.0.2.41/7700,192.0.2.42/7700,192.0.2.51/7901,192.0.2.52/7901"
        yield f"echo-central-{suffix}.properties.example", "".join(
            f"{k}={v}\n" for k, v in local.items()).encode()


def templates():
    """Each peer has a stable identity, independent local bind address and explicit timing."""
    central = read(ROOT / "deployment/kybernetes/central.properties.example")
    observers = {}
    for operation, domain in (("synchronous-delivery", "sync"), ("asynchronous-admission", "async"),
                              ("persistence", "persistence")):
        members = central[f"service.echo-{domain}.members"].split(",")
        if members != [f"echo-{domain}-a", f"echo-{domain}-b"]:
            raise ValueError("Review Echo observer assignment")
        observers[f"agent.echo.{operation}.memberId"] = members
    for role, base in (("central", 11), ("agent", 21)):
        source = ROOT / f"deployment/kybernetes/{role}.properties.example"
        values = read(source)
        defaults = read(PROFILE / f"kybernetes-{role}.properties")
        if any(values.get(k) != v for k, v in defaults.items()):
            raise ValueError(f"Review {role} default drift")
        for i, suffix in enumerate("ab"):
            local = {}
            for key, value in values.items():
                value = value.replace("harmonia-production", "harmonia-synthetic")
                value = value.replace(".harmonia.internal", ".synthetic.invalid")
                value = value.replace("10.20.0.", "192.0.2.")
                if key.endswith(".bindAddress"):
                    value = f"192.0.2.{base+i}"
                if key.endswith(("nodeId", "NodeId", "managementMemberId", "File")) or key == "agent.componentId":
                    value = value.replace(f"{role}-a", f"{role}-{suffix}")
                if key.endswith(".clusterName"):
                    value = "synthetic-" + value
                if key.endswith("instance.1") or key == "agent.componentReference":
                    member = key.split(".")[2][-1] if key.endswith("instance.1") else suffix
                    value = f"__AGENT_{member.upper()}_CANONICAL_REFERENCE__"
                if key in observers:
                    if value != observers[key][0]:
                        raise ValueError("Review initial Echo member")
                    value = observers[key][i]
                local[key] = value
            if role == "agent" and not observers.keys() <= local.keys():
                raise ValueError("Incomplete Echo observations")
            yield f"kybernetes-{role}-{suffix}.properties.example", "".join(
                f"{k}={v}\n" for k, v in local.items()).encode()
    yield from echo_templates()
    for file in ("kleio/kleio-persistence/src/main/resources/kleio-persistence-startup.xml",
                 "kleio/kleio-core/src/main/resources/kleio-timing.xml",
                 "kybernetes/participants/python/kybernetes-agent-temporal-startup.xml"):
        yield Path(file).name, (ROOT / file).read_bytes()


def main():
    """Check correspondence in memory or materialise once into a fresh workspace directory."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path)
    output = parser.parse_args().output
    files = dict(templates())
    if output:
        output = output.resolve()
        if not output.is_relative_to(ROOT / "target"):
            parser.error("Select a new workspace target directory")
        output.mkdir(mode=0o700, parents=True, exist_ok=False)
    for name, data in files.items():
        if output:
            with (output / name).open("xb") as stream:
                stream.write(data)
        print(hashlib.sha256(data).hexdigest(), name)
    print("Templates only. No runtime or System verification.")


if __name__ == "__main__":
    main()
