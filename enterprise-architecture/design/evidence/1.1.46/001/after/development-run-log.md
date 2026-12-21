# Development Run Log · Architecture 1.1.46/001 · DR-4

## Entry and accounting

20 December 2026. [Direction](../before/ai-agent-tasks/UNRESOLVED-sequential-review.md)
delegates remaining engineering defaults after §4.15. Separate architecture work.
BL-0015 remains paused with 70 preserved. JetBrains consumption is unavailable.
Originating Architecture 1.1.45, feature/BL-0015-Kleio-Implementation,
e8563a76a6ca10dcd55f17a1534619ad98e5aaf9 plus existing unstaged work.

## Scope and prior decisions

Preserve the exact defaults of §§4.3–4.13 and §4.15. Sections 4.1–2 require
explicit externally supplied values and startup validation. Section 4.14
separates queue pressure from content validity. No activation or incorporation
before all seven matters are resolved. Use evidence-local configuration
artefacts with a review validator, distinct from the running product.
The existing Kleio XML parser owns the content restriction. Preserve its
meaning. Timeouts and frame size cannot silently become content limits.

## Configuration and implementation inspection

Deployment examples differ from test fixtures, notably the Kybernetes 5,000 ms
Agent request against §4.7's 400 ms individual limit. Python's 30-second
observation exceeds the 20-second Central ceiling. Its single loop interval
cannot independently enforce the accepted heartbeat, observation and poll
cadences. Generate explicit equivalent settings with separate loops required
before activation. Themis, Kybernetes and Echo have existing property readers.
Kleio version 1 XML rejects unknown elements. Provide inactive companion XML,
native configuration overlays and a mapping instead of changing those readers.
Keep the original content-limit XML separate. Calliope has no runtime timing
ownership. Boundaries without production hosts receive integration profiles.

## Engineering allocation

Budget from the outside in. Allocate each concurrent interaction its own
remaining deadline. Use shared ceilings for nested operations. Keep control
traffic separate from audit and bulk traffic. A 900 ms renewal, 500 ms poll
and worst permitted 1,000 ms clock error leave only 100 ms under a full grant.
Use a 50 ms scheduling allocation and test small remaining lifetimes explicitly.
Probe and observation continuity remains conditional under delay. No expiry
extension. Validate against workload, including audit amplification.

## Central capacity and cross-subsystem estimates

Use aggregate ceilings per authoritative target. Allocate ingress, queued and
execution memory separately. Reserve for protocol overhead, execution copies
and stream overlap. Do not infer an assertion limit from the 8 MiB frame,
256 MiB queue or current single-frame code. Validate 16-worker contention
and direct admission above queue size. Treat the existing 50 ms Satellite
queue poll as an idle-worker setting only. Separate optional and mandatory
scheduling. Echo retains ordinary ACK blocking with progress supervision.
Estimates for future owners are planning inputs only. DR-5 behavioural
decisions remain pending. The 2,000 ms stability window is an engineering
observation target only and cannot delay a required transition or clear a hold.

## Cross-check and adjustment

Stage addition exposed two overallocations. Within the 400 ms control attempt
allow 250 ms connection including security, 25 ms exchange, 75 ms warm store
and 50 ms response. Within 250 ms admission allow 150 ms scheduling and
100 ms refusal signalling. These budgets have no spare time at their maxima.
Preserve the approved totals. Measure cold and warm paths under load.
The checker initially located the HCRL and deployment examples at incorrect
directory depths. Corrected both locators and repeated the checks. Added
explicit shared pool, batching, observation, reconciliation, replication and
stream controls. Generated separate temporal XML names to avoid confusion
with the existing persistence parser. The Python seconds file documents
required interface changes, including reduction of its 30 s local grant ceiling.

## Consolidated outcome

[Catalogue](temporal/temporal-parameter-catalogue.md) and [configuration](temporal/configuration/)
cover 61 disposition values, 158 engineering defaults and 22 future integration
estimates. [Offline verification](temporal/verification.txt) passed for 241
entries, 25 files, 37 relationship groups and 27 rejected mutations. Full
grant and observation refresh margins are each 50 ms. A 300 MiB transfer
after a 250 ms open needs 600 MiB/s before overhead. At five assertions
per input and one second occupancy the example needs 17.36 slots against
16. Neither scenario is a measurement. Require distributed workload,
transport, HA, clock, recovery, startup and shutdown proof before reliance.
No production changes or test execution. Instruction times remain unresolved.
Separate review accounting continues. BL-0015 has 70 preserved.

## DR-4 accepted with qualifications · DR-5 opened

Recorded the consolidated disposition in the pending HCRL and catalogue.
No numerical or configuration changes. Keep all verification obligations,
including renewal and observation headroom, large assertion throughput within
the submission deadline, amplification and sustained capacity. Log each
future adjustment, rationale and measured result within delegated constraints.
Future estimates lack deployment validation. DR-5 §5.1 considers precedence
across contracts. Preserve existing Echo acceptance semantics. Both Task
issuance times remain unresolved before closure. Separate architectural
accounting continues with 70 BL-0015 tokens preserved and no billing telemetry.

## DR-5 · specialised contracts and expiry assessment

§5.1 accepted. Compared DRP 2 §§4.3–4.6 with the governed Echo, Kleio,
Themis and Kybernetes contracts and REQ-FND-004. Separate a waiter's deadline
from authority expiry, actual effect and custody. Retain bounded attempts,
supervision, safe cancellation and recovery obligations. The generic outcome
check in the register uses the owner's existing mechanism. Kleio uses exact
resubmission under DR-1, with no additional enquiry or nested retry schedule.
Verify settlement races, workers retained after timeout, overlapping causes
at clearance and shutdown with late receipts. No numerical changes.

## DR-5 accepted with qualifications · DR-6 scope

Maintain specialised completion guarantees and every implementation and
distributed witness. Offline consistency supplies no runtime evidence.
The pre-1.0.0 coherence rule requires affected current consumers to move
together while historical releases stay unchanged. Compared the roadmap,
BL-0015, outstanding K01–K13, pending software review and maintained plans.
The System Plan navigation label still names Kleio 000.001. The linked
approved plan identifies 000.002. Record a prospective cross-reference
correction only. Keep earlier before-use deadlines. Themis differentiated
rights remain an architectural dependency under DR-1 §11.2. No software,
plans, historical evidence or release changes. Separate accounting continues,
70 preserved for BL-0015. JetBrains consumption unavailable.

## DR-6 assessment result

[Migration assessment](ai-agent-reports/20261220T075237Z-dr6-migration.md)
retains both 0.0.3 deployed witnesses, K01/K03, K10 before reliance,
K12 at both submissions and K13 on every run. Preserve the separate
0.0.4 integrated campaign. No release transfer proposed. Independent
submission and journal rights require the unresolved DR-1 §11.2 disposition
before implementation. No runtime conformance inferred or software work done.

## DR-6 accepted · DR-7 closure preparation

The Solution Architect resolved DR-1 §11.2 under DR-6. Preserve the complete
privilege item and prior scope. Test trusted context, inverse grants and
compatibility without pooling. No release transfer. The pending HCRL retains
the original proposal and records the governing disposition separately.
The review checks reproduced the DR-4 offline results. No runtime claim.
Both Task issuance times and prefixes remain unresolved. Proposed limited
treatment under DR-7 requires explicit disposition. No incorporation or
publication. The 70-token BL-0015 balance remains preserved, with architecture
accounted separately and no independent JetBrains telemetry.

## DR-7 accepted · incorporation from Architecture 1.1.45

Recorded the application instruction with the sequential review Task. Both
missing original timestamps and prefixes remain explicitly acknowledged
for 1.1.46/001 only. Preserved the reviewed record and dispositions for
source correspondence. No changes to historical releases. The target
publication directories were absent. Use existing canonical identities and
the accepted catalogue. Review Praxis §6 reserves confirmation of the
actual incorporated result before registration. BL-0015 remains paused,
70 credits preserved. No independent JetBrains billing visibility.

## Architecture 1.1.46 · applied and published

Applied scoped content and sourced standing to eight existing elements.
Allocated once against 1.1.45. Published matching ArchiMate XML copies,
reader, RAD source and 2,129-page PDF. The first comparison expected only
eight changed XML entries. Inspection found nine generated navigation
references also carry the revised standing of Mandatory Audit Contribution.
One overlaps the eight definitions. Rechecked all entries allowing exactly
that derived property addition. Identity, organisation, relationships and
Views are unchanged. Publication, link, schema, mutation and catalogue checks
passed. The PDF has 32 overfull box warnings. No exhaustive visual or Archi
transport claim.

Created BL-0015 and Kleio Plan 000.003 while retaining 000.002. The test
identification rule requires retiring seven obsolete stimuli with original
bindings preserved. Added 34 new conditions for a total of 325. System Plan
000.003 changes the plan pointer only. No historic vector credit or gate
transfer. Preserve all distributed checks including margin, throughput,
capacity, failover, context migration and actual host effects. No software
implementation or tests in this interval. Remaining balance 70 credits.
Result confirmation remains required before HCRL registration.

## Architecture registration

Mark Hunter confirmed the incorporated result with qualifications. Verified
the reviewed HCRL hash and source and publication correspondence. Registered
[1.1.46/001](../../../../register/1.1.46/hcrl-1.1.46-001.complete.md)
without further allocation. Preserve the two acknowledged limitations and
all continuing software obligations. No Git transition.
