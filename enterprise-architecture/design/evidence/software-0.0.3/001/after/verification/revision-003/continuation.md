<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->
# Review guide for the continued implementation

Use the [Development Run Log](../../development-run-log.md) for decisions and the
[vector ledger](vectors.csv) for individual observations. All commands start
at the repository root. Define the evidence directory once in Bash.

```bash
V=enterprise-architecture/design/evidence/software-0.0.3/001/after/verification/revision-003
```

## Producer and Central

[Agent-1](agent-1/run.txt) failed at policy revision setup. The fixture now
uses the exact reserved release occurrence. [Agent-2](agent-2/run.txt) and
[Agent-3](agent-3/run.txt) passed. [Bounds-1](bounds-1/run.txt) repeats
the stronger check after carrying preparation time into submission.
The `KleioAgentAuthorityLiveIT.liveHost` case provisions real Keycloak
identities and signed Passports. It starts live Themis Central, a signed
repository and host-local Satellite with registered operations over
protected JGroups. It supplies current processing grants and observes
independent gate checks before downstream recording. The Bootstrap and
Passport setup ports in this fixture supply no evidence of mandatory
delivery. Only profile A dispatch observations are credited.

| Test method | Vector | Independent checks |
| --- | --- | --- |
| exercise | AGENT .01–.06 | Both producer identities, all six overloads, exact metadata and UTF-8 octets, matching UUID, IU instance and managed revision 7, classification and explicit or configured priority |
| exercise | AGENT .07–.13 | Missing granularity, explicit null priority, matching, conflicting, absent, extracted and required classification, positive controls and no extra dispatch after drain |
| configurations | CONFIG .01–.05 | Concurrent construction under barriers, independent resolution and priority, one-call overrides and optional filtering |
| configurations | CONFIG .07–.09 | Distinct occurrence on explicit equivalent priority, absent component configuration, removed required XML parameter and successful control |

[Invocation-1](invocation-1/run.txt) exercises inverse grants and revocation.
The credential checks are scoped to a trusted invocation. The two new
roles exist only in that fixture. A controlled currency channel there
is distinct from the live JGroups distribution below.

## Distributed recovery

```bash
KLEIO_WITNESS_POLICY=live KLEIO_WITNESS_SIZE=large bash "$V/cluster/run.sh"
KLEIO_WITNESS_POLICY=live KLEIO_WITNESS_SIZE=large KLEIO_WITNESS_FAULT=restart bash "$V/cluster/run.sh"
bash "$V/capacity/run.sh"
bash "$V/control/run.sh"
```

The test classpath requires the persistence and Kybernetes Central test
reports. Run the cluster exercises sequentially. Private tool output
belongs under the designated workspace. Retain only the allowlisted
summary. [Policy-1](cluster/policy-1.txt) predates the restart barrier.
[Restart-1](cluster/restart-1.txt) binds the driver, policy fixture and
fault code by hash. Both use four distinct Kleio JVMs. The policy fixture
issues two producer Passports and registers four Satellites with one
test registration subject. The provider verifies a fresh submission
decision on its own Satellite. Each participant observes an import
denial between successful submission decisions. The parent supplies
the synthetic assignment, evidence references and initial trusted
credential bindings through private process pipes.

On a synchronous PostgreSQL pair the parent isolates read-only
reconstruction, writer and verification SQL roles. It checks the original
8,388,609 bytes, authoritative persistence time and route, then fences
the old primary before controlled promotion. In the fault case only,
the first Central waits after provider commitment and before signing
the reply. The parent observes the file before and after stopping the
original sender. The replacement process must recover without another
caller submission. It verifies the signed receipt, exact operation and
original assertion. The final independent queries require exactly one
Context and one Value and the parent checks custody settlement. Loss of
the local disk, key, authority or operation assignments is outside this
result. These controlled facts preclude promotion to the full D profile.

[Hosted-2](bootstrap/hosted-2.txt) repeats the actual journal and
eligibility exercise after the temporal changes. Ordinary authority
alone failed to release the original pending revision. Import released
that revision exactly once. The authority sources here are controlled.

## Capacity and time

[Load-1](capacity/load-1.txt) tests two fixed shares on a single real
writer. Duplicate credit use failed until the owning transaction ended.
The 24 submitters offered 480 distinct inline assertions, 80% at 1 KiB
and 20% at 64 KiB. The 423 confirmations and 57 explicit pressure
responses account for all attempts. Confirmed p95 latency was 177.86 ms
for new mandatory work, 168.47 ms for recovery and 228.37 ms for optional
work. The 2.439 second run measures a burst. Its 173.44 confirmations/s
exclude replication, network and live authority. There was no assertion
of indefinite fairness or retry of each refused entry in this fixture.

The [workload basis](../../../../../1.1.46/001/after/ai-agent-reports/20261220T073808Z-dr4-capacity.md)
requires measuring fan-out for 100,000 input events over eight hours,
plus independent activity and recovery within the 24-hour envelope.
Five assertions per input would require 17.36 establishments/s on
average before independent demand. This sensitivity assumption is
unverified. No patient workload or simulation can be inferred from
the test. A 300 MiB transfer would already require 400 MiB/s over the
entire 750 ms allowance. The 8 MiB boundary test cannot establish this.

The [reference inventory](temporal-usage.csv) identifies 57 of 63
parameters outside validation. Mandatory and high delays are constrained
to zero and the per-assertion count to one. The other three settings
constrain stream buffers, window and total working set in validation.
This scan cannot prove runtime accounting. Partial bodies and completed
requests are charged through provider exit. Reassembly still buffers a
whole body. Physical driver and codec allocation, early reservation
of direct execution and dynamic membership fencing are open.
[Ledger-1](ledger-1/run.txt) checks the access recording and lookup
boundaries. PostgreSQL exposes one commit acknowledgement including
synchronous replication. Kleio uses the tighter of those two ceilings.

## Control and documentation

[Handoff-2](control/handoff-2.txt) exposed a conflicting Themis reason
accepted under an existing control operation identity. [Handoff-3](control/handoff-3.txt)
checks the additive schema correction in an isolated workspace build.
The same operation now identifies the exact reason. A legacy null reason
supplies insufficient correspondence for a replay. No legacy cause was
rewritten. The test supplies the same identifier to a replacement JVM.
This cannot prove standalone delivery of the original Themis signal.

[Declaration review](continuation-guide.csv) covers the [changed Java list](continuation-java.txt).
The [boundary review](boundaries-continuation.txt) checks production
imports and direct dependencies. Zero matching files in absent projects
does not establish conformance. Remaining semantic risks include host
composition, failure reporting on unavailable custody, monotonic deadlines
across storage delays, credential rotation, measured memory and restart
safety. Preserve the [maintained deployment assessment](deployment-assessment.md).

## Updated production paths and limits

[Reactor-8](reactor-8/comparison.txt) repeated 998 prior cases and added
one framing check and 16 affected integrations. The 1,015 observations
are not additive to the [earlier integrated selection](integrated-5/comparison.txt).
[Handoff-4](control/handoff-4.txt) used the rebuilt control implementation
and proved receiving-side durable correspondence after reinstallation.
Architecture 1.1.47/001 DR-1 now governs K10.
[Native delivery](signal/mesh-1.txt) used separate JVMs, real policy,
a PostgreSQL writer and protected custody. Loss before admission and
receipt loss after commit yielded one attributed global hold at epoch 2
through restart. Controlled assignment, publisher, stimulus and 60 s
validity leave deployed enforcement and profile K outstanding.
Reporting grants no operator authority and implies no pair loss.

[Restart-2](cluster/restart-2.txt) covered the receiving pressure change.
[Producer-1](cluster/producer-1.txt) then exercised the production sender.
[Composed-1](cluster/composed-1.txt) used both AuditProducerHost and
AuditCentral.start with one validated profile per peer after streaming
custody and the Central startup correction. It applies the interruption
at the postcommit response gate. Caller-supplied assignment and membership
facts are controlled in all three runs. Use the current driver with
`KLEIO_WITNESS_POLICY=live` for either mode. Earlier controlled-only
invocations describe historical executions.

[Ingress-1](pressure/ingress-1.txt) was a fixture compilation failure.
[Ingress-2](pressure/ingress-2.txt) established signed refusal at the
Satellite. [Ingress-3](pressure/ingress-3.txt) verified that the mandatory
wrapper preserved DISPATCH_FULL and the exact pending assertion. Increasing
ingress space allowed the same payload to pass over 1 MiB frames above
the 1 MiB queue. The two attempts used separate test custody. This
exercise tests direct admission independently of autonomous retries.

[Feasibility-1](pressure/feasibility-1.txt) and
[Feasibility-2](pressure/feasibility-2.txt) measured a separate 300 MiB
assertion with supplied defaults. Both failed the 250 ms preparation
target. The latter took 1,637 ms with chunked authenticated writes.
Both retained exact evidence and withheld success. No measured transfer
rate follows from a withheld dispatch. In addition, the single receiver
allows 320 MiB after overhead and reserves two whole bodies for assembly.
Even one encoded 300 MiB assertion would exceed that reservation. Two
writers further partition the credits. An execution ticket for 300 MiB
on one isolated holder cannot establish end-to-end feasibility.

[Load-2](capacity/load-2.txt) used 250 attempts per submitter and required
confirmation count equality with both tables. Of 6,000 attempts in
17.350 s, 1,994 live, 1,998 recovery and 1,877 optional attempts confirmed.
The remaining 131 received explicit pressure. The workload assumptions
and limitations of the first burst still apply. Do not extrapolate
338.27 confirmations per second to the Solution workload.

Run from the repository root after compiling the relevant test sources.
Use the workspace for temporary files as in the scripts.

```bash
bash "$V/pressure/run.sh"
KLEIO_MIB=300 bash "$V/pressure/run.sh"
bash "$V/capacity/run.sh"
KLEIO_WITNESS_POLICY=live KLEIO_WITNESS_SIZE=large KLEIO_WITNESS_FAULT=restart bash "$V/cluster/run.sh"
```

## Python and the protected effect

The [control contract](../../../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md)
defines HTTP mesh participation. Registration, heartbeat, observation,
state polling and deregistration reach KybernetesAgentMeshRoutes. Neither
those handlers nor KybernetesThemisAuthorizer binds the operation to an
original mandatory assertion and a verified durable outcome. Under
[AX-07](../../../../../../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md)
an authorisation check alone supplies no such obligation. Themis reports
significant enforcement occurrences according to applicable policy. No
independent mandatory rule and recovery correlation for these calls or
scope denials was identified.

INTEROP .06–.08 specify effects, scope and reconciliation. They do not
expressly require Python to submit AuditParcel directly. A Java receiving
host would have to capture its own governed occurrence and preserve the
Python participant attribution. Evidence would need to include the
protected outcome at both ends, withheld effect on scope failure and
lost-response recovery of the same occurrence. The mesh participation
test and [offline codec repeat](interop/streaming.txt) cannot demonstrate
that chain. Keep all three vectors open. No new protocol was introduced.

## Live authority follow-up

[Import-1](bootstrap/import-1.txt) provisions a separate live Themis service
and signed credentials restricted to journal import. A real Satellite at
each enforcement point first permits import, denies ordinary submission
and permits import again. Withholding protected journal selection leaves
the committed initial load pending. Selection and confirmed delivery
release that same revision. A subsequent import leaves one exact event.
The initial unavailability port, original assignment, custody verdict
and policy service provisioning are controlled. The service issuing
the import credentials has a separate already-eligible repository.
No self-authorisation of the pending repository follows.

[Composed-2](cluster/composed-2.txt) repeats the four-process loss and
promotion sequence after sharing policy provisioning with the journal
witness. All four local Satellites use the inverse grant for that run.
[Ingress-4](pressure/ingress-4.txt) stopped before execution on an empty
trailing Surefire classpath element. [Ingress-5](pressure/ingress-5.txt)
uses the corrected classpath and fresh compilation directory.
[Runtime correspondence](bind-witness.py) compares selected source membership
and bytes to reactor-9 and hashes the ordered classpath before and after.
The driver separately records fixture source hashes and the generated
class-tree digest. No secret, key or ephemeral database contents are
included in the retained summary. Earlier runs are attributable only to
their actual inputs. K13 still requires complete attribution.

```bash
bash "$V/bootstrap/run.sh"
bash "$V/cycles/run.sh"
```

[Reopen-1](cycles/reopen-1.txt) is a separate real-clock scheduler
exercise using the supplied values. The empty recording exchange produced
no receipts. Initial dispatch and three retries occurred at 82, 7,055,
15,049 and 25,044 ms. After reopening the same private directory, the
supervisor escalated at 60,065 ms original age while permission was
withheld. The first due check of the next cycle was still suspended at
65,065 ms. Restoration produced the same assertion and operation at
70,069 ms. Custody remained outstanding. This does not exercise actual
Kybernetes permission renewal or a committing writer.

## Integrated correspondence

[Reactor-9](reactor-9/run.txt) passed 999 cases across 143 suites.
[Integrated-6](integrated-6/run.txt) passed 65 in 18 suites and
[repeated every prior selected integrated success](integrated-6/comparison.txt).
[Five observations overlap](solution-counts.txt), giving 1,059 combined
observations in 159 suites. The experimental IU RepresentationTest
is a separate standalone exercise. [Selected input checks](selected-inputs.txt)
matched 887 inputs and 21 build resources. This comparison cannot
establish the missing deployment and release profiles.

## Direct admission above both default queue limits

Run `KLEIO_MIB=large bash "$V/pressure/run.sh"` for the extended
fixture and `KLEIO_MIB=projection bash "$V/pressure/run.sh"` for its
standalone R5 check. The [initial overlay](pressure/large-initial.xml)
gave a 12 s transaction. [Large-1](pressure/large-1.txt) failed to
confirm. [Large-2](pressure/large-2.txt) added safe host observations.
The receiver admitted the decoded body and the caller still held its
obligation after 45 s. No rows were visible at inspection. Neither
observation proves rollback. [Projection-1](pressure/projection-1.txt)
required 10,525 ms for one map alone. The writer verifies projections
before insertion and on readback.

The [extended trial](pressure/large.xml) provides 55 s for the transaction
within 90 s and allows an 8 GiB Central working set. These are isolated
experiment values. [Large-3](pressure/large-3.txt) passed with 300 MiB
of deterministic random data, 8 MiB frames, unchanged 128 and 256 MiB
queue budgets, one Context and one exact Value. The elapsed 32,499 ms
includes two independent row counts. The host commit observation means
the post-persistence confirmation callback. The subsequent control also
succeeded. The one-JVM loopback, single PostgreSQL target and synthetic
authority do not demonstrate default timing, peak memory, HA or production
feasibility. No D credit.

## Architecture 1.1.47 and K10

[Signal-8](signal-8/run.txt) added a real TLS replay on the production
route, independent endpoint privilege checks, the original durable epoch,
operator refusal and a restored pending probe blocking local startup.
[Signal-9](signal-9/run.txt) covered protected retry reservations and
reopening. A deadline is monotonic in the live process. A replacement
uses the retained UTC reservation. The supervisor rotates among original
reports. Expiry withholds delivery and calls the protected escalation
owner without manufacturing a new assertion.

[Mesh-2](signal/mesh-2.txt) exercised the provisioned reporting host
on the reactor-10 inputs, a real local policy at both ends and the
authenticated native CP-Mesh. One delivery never reached admission,
the next lost its response after commit, and the replacement JVM
reopened the same directory. Both observations showed epoch 2,
one attributed cause and no halt. The replacement fixture used the
retained report as its controlled original. Independent deployment
custody, live operational permission, actual cause distribution and
post-hold denial remain profile K obligations. A matching receipt
cannot supply operating permission.

Use `bash "$V/signal/run.sh"` after the integrated build. When rerunning
a prior revision use KLEIO_BUILD to select its precise membership.
Retain the original execution results independently of a later repeat.
