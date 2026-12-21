<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->
# BL-0015 revision 000.003 verification

Use the repository root, Java 21, Maven 3.8.7 with the local dependency cache
and a disposable Docker runtime. No clinical data is required. Each named
Maven directory contains the executed command, environment, results and input
hashes. Use [run.sh](run.sh) with a fresh name followed by the Maven arguments
after `-fae`. The total command bound is 420 seconds for test and 900 seconds
for verify. Keep raw tool logs private within the workspace. Do not publish
generated configuration, credentials, or wire logs.

## Current review entry

Start with the [continuation](continuation.md), [results](summary.txt) and
[325-vector ledger](vectors.csv). Earlier runs below describe their own
sources. The current cluster driver requires `KLEIO_WITNESS_POLICY=live`
even for an ordinary run. All pending profile prerequisites still apply.

## Interpretation

- [First live baseline](process-1/run.txt) and [receipt change](receipt-1/run.txt)
  precede multi-frame support. [Policy](context-1/run.txt) tests controlled facts.
- [Framing](frames-2/run.txt) uses a per-test override of 1 MiB on both sides.
  [Enforcement](enforcement-1/run.txt) and [budgets](budget-1/run.txt) include
  real PostgreSQL. These are developmental runs. Earlier results do not
  independently establish a later source state.
- [Reactor](reactor-1/run.txt) precedes the Python alignment.
  [Integration](integrated-1/run.txt) includes the adjusted participant.
  [Python](python-3.txt), [profile correspondence](profiles.txt) and the
  [experimental IU consumer](iu-consumer.txt) have separate boundaries.
- Use `python3 -B` with [check-profile.py](check-profile.py) to check supplied
  values. Use [observations.py](observations.py) with run name and baseline
  name immediately after Maven. It checks report selection and counts against
  the actual execution log. [ledger.py](ledger.py) takes the reactor name
  after observation extraction and comparison. [Vectors](vectors.csv) retain
  the approved profile for every stimulus. UNEXECUTED means that profile
  has not been run even when narrower observations exist.
- Run [interop/witness.py](interop/witness.py) with Python after compiling
  Calliope and Kleio. Compare with [the pinned output](interop/run.txt).
  It emits fixed synthetic KAP1 examples and checks the exact bytes from
  Java. It uses the historical B0 fixture directly. No remote lookup.
- Use Bash with [ha/run.sh](ha/run.sh) and [port/run.sh](port/run.sh) after
  the reactor. They use test classpaths from the actual Surefire reports.
  [HA](ha/run.txt) uses synchronous streaming replication with the primary
  stopped before manual promotion. [Port](port/run.txt) connects the journal
  adapter to a real writer and protected peers with controlled policy facts.
  Its first expected success failed and the instrumented repeat passed.
  See the [run log](../../development-run-log.md) for disposition.

Hardware timing results are observations of these fixtures only. Source
hashes include tracked and untracked main/test resources including extensionless
service descriptors. Runtime-generated identities and effective deployment
inventories are incomplete. K13 remains open.

## Verification against the revised sources

[Reactor-2](reactor-2/run.txt) ran 988 tests across 140 suites including
the pre-commit, late connection disposal and signed late receipt cases.
[Comparison](reactor-2/comparison.txt) matches every earlier passing method
by name and occurrence count. [Individual results](reactor-2/observations.csv)
supply case timings. Review the [bounded structural checks](boundaries.txt)
separately. The check found no production Paradeigma dependency, prohibited
common Kleio FHIR import or missing top-level public type comment among
the changed sources. The maximum changed Java length was 500 lines.
Zero-source groups give no positive conformance evidence.

- [Fresh mandatory port process](port/startup.txt) measured 209 ms inside
  the provider after moving HAPI model discovery to mapper construction.
  No increase in the transaction allowance. One observation does not
  establish a latency bound.
- [Four-JVM cluster](cluster/run.txt) uses [run.sh](cluster/run.sh) with
  the same reactor prerequisite. Two separate senders raced identical
  assertions via distinct Central processes and a synchronous standby.
  The parent waited for both signed receipts and compared their times
  with the record on the standby. It stopped the original participants
  and primary before promotion. A replacement Central and sender reused
  the original identity and observed the same event. Test assignment is
  controlled and the topology has a single physical host. No distributed
  authority, autonomous failover or aggregate capacity claim.
- [History](history/run.txt) uses [run.sh](history/run.sh) with the
  production writer and an isolated historical owner. P .13 exercises
  version-specific HTTPS and immutable UUID references, rejection before
  write on invalid or absent owner proof, wrong revision, expiry, retention
  shortfall, byte mismatch, positive R5 validation and later loss.
- [Supplementary hashes](supplementary.sha256) reconcile the 67 entries
  outside the Maven inventory used by the older verification. They include
  documentation and auxiliary scripts. Only kleio/README.md differs from
  the earlier 67 hashes. This is a subsequent observation. It does not
  repair historical provenance or establish effective runtime values.

A positive test-level result does not imply satisfaction of an entire vector.
The four-JVM and journal fixtures remain narrower than D and T respectively.

[Policy witness](policy/run.txt) uses [run.sh](policy/run.sh) after the
reactor. The fixture combines independent local and provider PolicyAdjudicator
instances, registered vocabulary, controlled policy repositories, actual
SourceJournal, ThemisAuditCapture, encrypted JGroups and PostgreSQL. Changing
only the local policy to import is insufficient. The receiver had to observe a
denial before the control switched its own policy. Rejected import preserved
the journal and original record. A valid independent provider grant confirmed
that record with no overwrite. Trusted inputs are fixture assignments and
the two adjudicators have no deployed distributed snapshot authority.

### Inventory correspondence

[check-inputs.py](check-inputs.py) compares the two source lists and rehashes
the selected inputs. [Resource correspondence](resources.csv) identifies each
of the 20 main and test resources in the 61 reactor projects. All 20 matched
the built copies. [Descriptors](inputs.txt) confirm that the relevant
ServiceLoader registrations are confined to test resources. This check
establishes build correspondence only. It cannot attest to deployed roles,
effective credentials, permission state, process configuration or active
provider selection. The side witnesses use their own sources and the reactor
classpaths. Credentials are ephemeral and excluded from evidence.

### Recovery and applicability

[Integrated-2](integrated-2/comparison.txt) failed one of 63 tests. The
Kybernetes distributed fixture at line 397 observed multiple signed Echo
rows for one event. The earlier count could not establish whether the
rows were identical. The new snapshot query compares all event fields
including the source signature and rejects unsigned and conflicting rows.
The [targeted repeat](echo-replay/run.txt) passed. See LOGGING-CENTRAL-0002
and LOGGING-STORE-0004 for safe replay. Kleio still requires one event.

[Reactor-3](reactor-3/run.txt) includes an expired batch sibling, verified
remaining live work and a required type removed during R5 serialization.
For CONTEXT .04, .07 and .11 read PASS as the applicable observations only.
The [run log](../../development-run-log.md) records the Solution Architect
disposition and reactivation conditions for inapplicable subcases.

[Host-1](host-1/run.txt) checks independent journal and release decisions.
Use Bash with [bootstrap/run.sh](bootstrap/run.sh) from the root after
the reactor, with local Docker and cached Keycloak 26.0.0, PostgreSQL 16.5
and 16-alpine images. The [result](bootstrap/run.txt) covers the production
Bootstrap loader through JDBC release, the protected source, adapter,
JGroups, writer and receipt. First capture unavailability and host grants
are controlled. Bootstrap policy uses the restricted live fixture. This
is a single-process engineering test with independent databases and
identity infrastructure. It supplies no deployed T or K result.

### Large assertions and lock contention

Run `KLEIO_WITNESS_SIZE=large bash enterprise-architecture/design/evidence/software-0.0.3/001/after/verification/revision-003/cluster/run.sh`
from the root after the reactor. Two senders use the same deterministic
8,388,609-byte Value and different routes. The supplied 8 MiB frame size,
250 ms lock timeout and 5 s caller wait apply. Read the sender results,
provider results and the independent database observations separately.
The harness evolved between runs. Only [run 4](cluster/large-4.txt) uses
the current complete cycle and bounded jitter. Earlier logs identify the
source hashes in use at the time.

| Run | Observation | Outcome |
| --- | --- | --- |
| [1](cluster/large-1.txt) | One receipt and one timeout. No provider diagnostic. | FAIL |
| [2](cluster/large-2.txt) | A provider reported storage failure. Exact retry confirmed. | PASS with retry |
| [3](cluster/large-3.txt) | Two database lock timeouts. One retry per sender was insufficient. | FAIL |
| [4](cluster/large-4.txt) | One database lock timeout. One sender confirmed after an exact retry. Standby bytes and post-promotion route and persistence time agreed. | PASS with retry |

The test controller used opposite jitter bounds and an available target.
There is no autonomous retry or sustained-workload credit. A successful
peer commit remains valid even when the competing writer rolls back.
These observations do not establish the cause of every failed attempt.

### Implementation Guide

[GuideInventory.java](GuideInventory.java) uses the JDK parser on
[changed files](changed-java.txt). Run it with Java source-file mode,
passing the list as the sole argument. [Declaration inventory](guide.csv)
covers 103 files, 120 named production types and 278 production methods
or constructors, all with explicit documentation. All 59 named test types
have comments. Of 107 inspected test methods, 66 overrides lack their own
Javadoc. The scanner does not assess inherited contract quality, private
methods, field clarity, race behaviour, safe logging or educational value.
[Direct dependencies and imports](boundaries-current.txt) use the existing
[parent script](../check-boundaries.py). No broad conformance inference.

[Integrated-3](integrated-3/comparison.txt) ran 12 tests. 11 passed and
CentralProcessPlanLiveIT failed during pending Bootstrap recovery. The
old ordinary-only test port withheld import. Dependent suites skipped by
the reactor carry no positive result. The recovery JVM now receives its
own source-specific import grant and requires an explicit import marker.
The added source identity descriptor is test-only.

[Temporal usage](temporal-usage.csv) comes from [temporal-usage.py](temporal-usage.py).
It finds direct literal references outside profile validation, including
dispatch construction and the persistence duration helper. 23 parameters
have such references. Blank rows can include relational checks, zero-delay
invariants and unresolved work. Source references cannot establish actual
enforcement. In particular the connection semaphore is local to the writer
and supplies no cluster capacity guarantee.

[Echo observation](echo-oracle/run.txt) exercises the exact distributed
query with a migrated disposable PostgreSQL database. Run [the driver](echo-oracle/run.sh)
with Bash after the reactor. It inserts two identical copies then changes
one field in another copy. Both operation and signature conflicts fail.
Synthetic signature bytes test field equality only. Actual signing and
peer authentication belong to the distributed test.

The current [reactor](reactor-5/run.txt) and [case list](reactor-5/observations.csv)
supersede older regression counts for the current source. [Comparison](reactor-5/comparison.txt)
checks the prior engineering baseline in the parent directory. The latest
[resource report](current-inputs.txt) includes the added test-only identity
registration. No historical run acquires this registration retroactively.

The [deployment assessment](deployment-assessment.md) records the
reusable inputs and the current blockers for both System cases. No
component or integration witness substitutes for a maintained operation.

[Integrated-4](integrated-4/run.txt) passed 63 cases in 16 suites in
8m57s. [Case results](integrated-4/observations.csv) and [comparison](integrated-4/comparison.txt)
include the Central process recovery and Kybernetes distributed test.
All 63 previously passing case names and multiplicities recur. The reactor
and integration selections overlap. The 870 selected inputs match across
both runs. The five relevant service registrations are test-only. Keep
the older 867-input check separate.
