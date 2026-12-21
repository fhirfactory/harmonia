<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->
# Maintained synthetic Harmonia deployment inputs

Run `python3 -B deployment/synthetic/prepare.py` at the repository root.
Use `--output target/synthetic-inputs` once to materialise templates in a
fresh directory. Repeat with another destination and compare hashes before
applying subsequent increments. The command performs no installation, reset,
network access or credential generation.

The generator uses the [Central and Agent examples](../kybernetes/README.md)
and the [accepted temporal mappings](../../enterprise-architecture/design/evidence/1.1.46/001/after/temporal/configuration/).
It checks both examples against the mapped values and includes the Kleio and
Python startup XML. Documentation-only addresses and reserved DNS names
prevent treating example routes as provisioned endpoints.

| Participant | Stable assignment | Provisioning and verification |
| --- | --- | --- |
| Kybernetes | central-a and central-b, agent-a and agent-b | Replace example addresses and canonical references consistently, independently verify OIDC subjects, scopes, TLS and signed mesh membership. Validate actual permission expiry, readiness and control epochs. |
| PostgreSQL | One synchronous core HA pair | Use separately fenced writer routing and direct member probes. Install component schemas with independent principals. Verify role separation and replication before admitting work. |
| Themis | themis-a and themis-b | Mount private Bootstrap material, separate journal custody and stable producer keys. Verify normal and restricted operations and independent import grants. |
| Kleio | Two fixed writer shares, 0 and 1 | Follow the [host contract](../../kleio/README.md). Stop and fence the previous holder before replacement. Never multiply aggregate capacity following a view change. |
| Echo | Two Log-Centrals and the participating hosts | Adapt the [existing example](../echo/README.md) to the same isolated deployment. Use unique signing identities, protected storage and authorised historical readers. |

Keep live participant configuration, actual versions, grant inventory, trust
anchors, service accounts, keys and custody on the maintained installation.
Record non-secret correspondence, admission and shutdown observations in
the applicable software iteration. Never copy production data. Revoke access
and drain outstanding work before replacement. Retain unresolved occurrences,
original journal custody, pending operations and authoritative stores across
restarts and upgrades. Do not recreate the environment between witnesses.

## System entry

The generated inputs cannot start the missing application hosts. Before System
execution establish independent ingress, egress, live producers and consumers,
actual control participants and historical Echo retrieval in a maintained
operation. Record the seeded mutation, progression hold, imported occurrence,
verified receipt and durable event independently. Join historical diagnostics
using permitted run context and verify sentinel exclusion at all four boundaries.
Keep THEMIS-AUDIT-0003 and LOGGING-SYSTEM-0003 open until witnessed.

## Paired configuration checks

The nine generated files include both Echo Central examples, the persistence
content policy and the Kleio and Python timing profiles. Echo uses example
hosts 192.0.2.51 and 192.0.2.52. Each has its own node and signing alias.
Retrieval stays on loopback behind a separately trusted ingress. Bind the
three observation identities ending in `-a` to the first instance and
those ending in `-b` to the second. Confirm these bindings against each
Central's service membership and authenticated observer assignments.

The two Echo event discovery lists contain only the example Centrals.
Before activation add the actual authorised Satellites to each applicable
membership and trust list. Provision the Echo management participants
on the Themis side and reconcile the complete authorised membership on
every peer. Keep current keys separate from historical verification keys.
The placeholders cannot supply a running viewer, local decision provider,
storage grant or authority. Follow the [Echo deployment requirements](../echo/README.md).

Use `AuditCentral.start` with one receiving channel per writer, share
indices 0 and 1, member count 2 and the same validated timing and content
policy. The deployment must establish exclusive ownership of each index
before joining and revoke stale ownership during replacement.
