# Mechane Mesh Corrective Increment 05 — Transport correctness

**Submitted for Solution Architect engineering review.** The assignment covers
Q09–Q12 under [CD-11 through CD-14](Todo-MechaneMesh-Corrective-02.md) and
the BL-0016 branch dispensation. [Increment 04](Mechane-Mesh-Corrective-04-engineering-notes.md)
records the qualified acceptance. [Workshop principles](Todo-MechaneFoundation-03.md)
await consolidated reconciliation. Original Increment 2 remains on hold.

The working tree at entry contained the prior engineering increments on
`feature/BL-0016-Mechane-Foundation`, HEAD
`98bed542879d23ba789b39f5e3dd6ad063ac3642`, Architecture 1.1.50.
The Solution Architect identified the concurrent index changes as nightly
snapshot preparation. The agent issued no Git mutations. Review the working
tree identified by [source digests and checks](Mechane-Mesh-Corrective-05-evidence/checks.txt).
The index captured some files while tests were running.

## Findings and verification

The [evidence guide](Mechane-Mesh-Corrective-05-evidence/README.md) gives
bounded commands, fixture corrections and intermediate outcomes.
[Node sources](../../mechane/mechane-mesh/mechane-mesh-node/src/main/java/net/fhirfactory/harmonia/mechane/mesh/node/),
[Gateway](../../mechane/mechane-mesh/mechane-mesh-bridge/src/main/java/net/fhirfactory/harmonia/mechane/mesh/bridge/components/MeshWebSocketGateway.java)
and [Python participant](../../mechane/mechane-mesh/mechane-mesh-node-python/src/main/python/mechane_mesh/__init__.py)
implement the changes.

| Finding | Implementation and decision | Verified outcome |
| --- | --- | --- |
| Q09 · CD-12 | MeshWebSocketGateway serialises local acquisition, renewal, retirement and exact-owner removal. A valid peer excludes a competitor. Only an expired owner can be displaced. | [Live Bridge](Mechane-Mesh-Corrective-05-evidence/bridge.txt) line 161. Two authenticated sockets competed for one identity. One received a challenge. The successor completed its original challenge after the old socket closed, then renewed. |
| Q10 · CD-11 | DomainRoutingTable and BridgeForwardingAdapter distinguish claims from verified routes. The gateway challenges the owning session. Python requires a controller-confirmed assessment on each domain. | [Java](Mechane-Mesh-Corrective-05-evidence/regression.txt) TransportLifetimeTest exercises concurrent Bridges, conflict exclusion, withdrawn and reordered claims, stale proof rejection, fresh proof and member loss. [Python](Mechane-Mesh-Corrective-05-evidence/python.txt) excludes an echo. [Live](Mechane-Mesh-Corrective-05-evidence/bridge.txt) lines 192–193 confirm loss of readiness while connected, withdrawal and recovery. |
| Q11 · CD-13 | MeshNodeEndpoint, JGroupsChannel, RequestExchangeTracker, ListenerRegistry and Python Endpoint bind work to its admitting transport. Native and Python settings supply independent positive exchange capacities. | TransportLifetimeTest retires an outstanding call, fills the single slot, rejects stale admission and reuses a correlation across generations. Python LifetimeTest stops during blocked submission and fan-out. [Native](Mechane-Mesh-Corrective-05-evidence/native-final.txt) lines 169–217 cover delayed expiry, recovery, repeated restart and a forced late reader. Live Bridge line 158 verifies expiry without invocation. |
| Q12 · CD-14 | Participant issues identity-only component credentials. Endpoint checks the issuing plant's live set and exact binding owner. Revocation removes entries across domains. | [Python](Mechane-Mesh-Corrective-05-evidence/python.txt) verifies pickle rejection, invalid and cross-owner denial, stale handle rejection, revocation, restart preservation and terminal release. The live participant resumes registered service after transport restart. |

### Ownership and reachability

The ownership monitor encloses only local state changes and comparisons.
Validation, announcement, native forwarding, application dispatch, socket
writes and close run outside map mutations. Gateway shutdown invalidates
admission and submits withdrawals before stopping Undertow. Withdrawal
identifies the last claim and retains its time window. Observers retain a
per-member and endpoint time bound through the maximum discovery interval
so delayed announcements cannot resurrect withdrawn routes.

The engineering binding uses existing version-one interaction types.
The authenticated crossing first observes the exact delegated claim.
A Heartbeat challenge from the native Bridge endpoint checks the return
path on that socket. The gateway checks challenge bytes, identity, correlation
and expiry. It multicasts an ENDPOINT_ANNOUNCEMENT with interaction Topic
`Action=Eligible`, payload type equal to the claim parcel ID and empty payload.
Only after the controller accepts the proof for a unique claim does the
gateway forward confirmation to Python. Older echo-only peers cannot satisfy
this handshake. No transport generation is serialised.

An uncontested renewal can use the preceding verified lease only until its
own deadline. Conflict invalidates both the proof and any pending assessment.
A surviving claim needs a new announcement and positive assessment. Each
observer applies its own membership and expiry evidence. A Python participant
may still display its previous lease until the next missed confirmation or
expiry. This is eventual convergence. There is no distributed lock, consensus
service or new registry. Lost withdrawal remains bounded by expiry.

### Lifetime and listener use

Each Java channel object, gateway lifetime token and Python connection
generation identifies a local lifetime. Java exchanges share a monitor with
channel retirement. Waiting, submission and application callbacks occur
outside it. Python admission and retirement update state before yielding
on the owning event loop. Stop fails pending exchanges and releases slots.
Stale work is counted, including delayed replies and callbacks. These checks
cannot retract a callback already admitted. Timeout, interruption or failed
transport leaves remote execution uncertain. No functional replay was added.

Python callers obtain `owner = plant.component()` and retain the result of
`handle = endpoint.register(owner, kind, operation, callback)`. Remove that
binding with `endpoint.deregister(owner, handle)` or withdraw the component
with `plant.revoke(owner)`. Use `await plant.stop()` before restarting and
`await plant.close()` for terminal cleanup. Credentials rely on local object
identity within a cooperating Python process. They grant no network authority.

## Regression and preservation of Increment 04

**PASS** for the affected Java reactor. The [690 Surefire cases](Mechane-Mesh-Corrective-05-evidence/test-cases.txt)
cover Calliope 619, Foundation 39, Moirai 19 and Node 13, with no skips,
errors or failures. All 12 Python tests passed. Both languages exercised
42 shared Topic vectors. [CBOR](Mechane-Mesh-Corrective-05-evidence/cbor-final.txt)
passed the 1,048,576-byte base limit, one-byte excess rejection and enriched
Python–Java–Python round trip. Native verification covered all eight interaction
types. Package, dependency, component hierarchy and JavaDoc checks passed.
[Digest verification](Mechane-Mesh-Corrective-05-evidence/correspondence.txt)
checks correspondence with the working tree.

[Lifecycle](Mechane-Mesh-Corrective-05-evidence/lifecycle-final.txt) passed
partial startup cleanup, controller selection, Workshop parentage, startup
admission, configured peer loss and recovery, live stage 06 and stage 07
release. The injected release failure remained visible to Weld and subsequent
cleanup still terminated all 42 captured workers. Foundation cases retain the
seven-stage sequence and failure continuation. [Replacement](Mechane-Mesh-Corrective-05-evidence/replacement-final.txt)
verified stable identity and changed listener binding while stopped.

The [interrupted cleanup probe](Mechane-Mesh-Corrective-05-evidence/cleanup-final.txt)
preserved the failure and released all 12 listener ports. The final live
Bridge run passed isolated failover, JVM loss, restart without the preferred
Bridge, non-preemption on its return and total outage recovery. It observed
seven expected Python dispatches, zero duplicates and release of all 36 ports
(lines 576 and 604). This establishes the exercised exchanges only.

## Continuing qualifications outside Q09–Q12

[Separate Q15 observations](Mechane-Mesh-Corrective-05-evidence/Q15-observations.md)
retain five unexpected authentication rejections during preferred return
(Q15-A), three JOIN exhaustions and inconsistent membership sizes despite
successful functional recovery (Q15-B), and incomplete evidence of sustained
redundancy and reporting (Q15-C). The X509Token concurrency hypothesis remains
unresolved. No authentication investigation or change was undertaken.

## Review boundary

AX-04 and AX-10 support library-owned transport workers and bounded rejection.
AX-07 and AX-18 preserve peer checks, local listener authority and opaque
functional dispatch. AX-14 separates transport, identity and routing eligibility.
AX-15 preserves uncertainty for interrupted work. AX-17 keeps this engineering
submission distinct from architecture reconciliation. The prior 1.1.50
allocation, version and security questions remain for reconciliation.
The scope excludes production providers, managed-container assurance, formal
solution acceptance, publication and release. No later increment or Workshop
refactoring was undertaken.

## Solution Architect disposition following submission

**ACCEPT WITH QUALIFICATIONS.** The Solution Architect accepts the reported
implementation and verification of atomic WebSocket ownership (Q09),
Heartbeat-confirmed eligibility (Q10), generation and capacity controls (Q11),
Python listener ownership (Q12) and preservation of Corrective 04 lifecycle
and cleanup guarantees under the BL-0016 engineering dispensation.

The final Bridge run recovered functionally but recorded five unexpected
authentication rejections and three JOIN exhaustions. Transport reliability
remains unresolved across Q15-A (including the X509Token concurrency hypothesis),
Q15-B (discovery and routing convergence) and Q15-C (router redundancy restoration
and reporting). Preserve the observations above. This disposition grants no
software release acceptance. Original Increment 2 remains on hold.
