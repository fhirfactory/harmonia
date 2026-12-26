# Mechane Mesh corrective programme disposition matrix

For Solution Architect reassessment of Original Increments 1 and 2. These are
engineering judgements against the [original register](Investigation-MechaneMesh-EngineeringQuality-01.md#8-classified-findings-register)
and [corrective decisions](Todo-MechaneMesh-Corrective-02.md), including the
Workshop refinement. CD-18 controls sequencing throughout. **Resolved** means
the identified defect is addressed in the exercised branch scope. **Partially
resolved** identifies a remaining assurance or delivery gap. **Unresolved**
preserves open observations. **Deferred** identifies an explicit later allocation.
No row grants acceptance. See the [Increment 06 notes](Mechane-Mesh-Corrective-06-engineering-notes.md)
for scope, verification and qualifications.

| Finding and original severity | Decision | Correction | Verification | Engineering disposition and continuing obligation |
|---|---|---|---|---|
| Q01 Critical · Controller displaced, early communications shutdown | CD-01–04 as refined | ProcessingPlant invokes MeshManagement on one MeshNode Workshop. The qualified controller sequences siblings and reverse release. | [Lifecycle][life] shows a live stage 06 and withdrawals at 07. [Restart][replace] covers ordinary stop. | Resolved. Stage 06 submission supplies no remote receipt. |
| Q02 Major · Concrete construction and selection bypass | CD-03, 05, 06 | Restricted CDI services, controller specialisation and six domain qualifiers replace manual composition. Registry determines containment. | [Lifecycle][life] selects both controllers and checks 7 or 19 siblings. [Bridge][bridge] checks 21 registrations and 18 selections. | Resolved in Weld SE. Production composition belongs to Q20. |
| Q03 Major · Readiness conflated with admission | CD-04, 07, 11 | Local plant phase gates entry. Controller assesses required peers and redundancy across all domains. | [Lifecycle][life] denies early admission, samples INITIALISING, DEGRADED, FAILED and recovery. [Peer requirements][peer] exercise the aggregate. | Resolved for explicit assessments. Continuous supervision and redundancy reporting remain Q20 and Q15-C. |
| Q04 Major · Failure during startup compromised shutdown | CD-02, 04 | Retain acquisition order, primary and suppressed failures, unconfirmed steps and worker references through release. | [Lifecycle][life] injects init, join, bind and release failures. [Cleanup][cleanup] interrupts stop and rebinds 12 ports. | Resolved for tested failures. No assertion that every failure can complete cleanup. |
| Q05 Major · Domain policy determined by first lookup | CD-06, 08, 09 | Six preallocated Topic views read installed policy. Unknown and incomplete allocations fail. | [MeshTest][cases] completeAllocationAndReplacementAreIndependentOfLookupOrder and [replacement][replace]. | Resolved. Each configured domain remains mandatory. |
| Q06 Major · Replacement used object identity | CD-09 | Compare reconstructed declarations and preserve lifetime bindings. Components consume STOPPED updates on next start. | [Replacement][replace] checks stable identities and changed port. [Native][native] observes intervals 401–403. | Resolved. Credential or allocation changes still require plant restart. |
| Q07 Major · Contextual identities rejected | CD-10 | Calliope and Python validate ordered optional context and terminal Instance. | [03 foundation evidence][foundation], [Java cases][cases] and [Python vectors][python] cover valid and malformed identities. | Resolved within the approved identity binding. Formal version questions remain separate. |
| Q08 Major · Cross-language authority comparisons differed | CD-08, 10 | Semantic Topic keys, explicit Role checks, version-preserving CBOR and version-independent URI comparison. | [Shared cases][cases] and [Python][python] consume the same 42 rows. [CBOR][cbor] preserves fields. | Resolved for tested contract. Correlated claims cannot establish cryptographic origin through a compromised participant. |
| Q09 Major · Session ownership race | CD-05, 12, 13 | Gateway serialises ownership and exact removal, pins forwarding to a listener lifetime and rejects live displacement. | [Bridge][bridge] races authenticated sockets, checks conflict count, takeover, delayed close and renewal. | Resolved for local ownership. Cross-Bridge uniqueness depends on observation. |
| Q10 Major · Observation confused with reachability | CD-07, 11, 12 | Challenge and controller assessment bind proof to the claim. Conflict invalidates eligibility until fresh proof. | [Concurrent claims][cases], [echo exclusion][python] and [Bridge][bridge] check withdrawal, conflict, renewal and fresh proofs in six domains. | Resolved for local decisions. Q15-B remains open for distributed convergence. |
| Q11 Major · Retired callbacks and unbounded requests | CD-13, 15, 16 | Generation-bound slots, capacity rejection, deadline checks and retirement fence later dispatch. | [TransportLifetimeTest][cases], [LifetimeTest][python] and [native barrier][native] cover wrong peer, delayed completion, interruption, capacity and restart. | Resolved within tested admission semantics. Already admitted work can finish after retirement. |
| Q12 Major · Python listener lacked owner proof | CD-14 | Opaque live component credentials and exact handles govern registration, revocation and terminal withdrawal. | [Python][python] checks cross-owner denial, non-serialisability, revocation, restart, stop during fan-out and close. | Resolved in a cooperating process. Credentials grant no network authority. |
| Q13 Major · Operational policy in transport | CD-09, 15 | Separate configured transport, timing and capacity budgets. Reserve crossing overhead above base CBOR limit. | [Replacement][replace], [CBOR][cbor], [Java][cases] and [Python][python] cover timing, oversize rejection and enriched frames. | Resolved for branch transport budgets. Managed assessment scheduling remains Q20. |
| Q14 Major · Diagnostics collapsed outcomes | CD-16 | Bounded local samples identify owner, domain, generation, operation and opaque IDs. Distinct submission, reply, denial, conflict and lifecycle events. | [Java][cases], [Python][python], [native AUTH control][native] and [Bridge][bridge] verify context exclusion and outcome counts. | Partially resolved. Local observations verified. Provider admission, disclosure and policy-directed audit remain Q20. |
| Q15 Observation · Authenticated recovery failures | CD-16, 17 | [02 investigation][auth] separates authentication, convergence and redundancy. No transport workaround. | [05 observations][prior], [06 Bridge][bridge] and [native][native]. | Unresolved. Q15-A includes the X509Token concurrency hypothesis, Q15-B includes JOIN exhaustion and Q15-C covers restoration and reporting. Functional recovery cannot close them. |
| Q16 Major · Cohesion and semantic documentation | CD-01, 03–05, 18 | Separate endpoint credentials, wire construction, WSS binding and Python configuration, transport and instrumentation. Keep session transitions with their owner. | [Size and package checks][cases], [strict JavaDoc status][status], [lifecycle][life] and [review][notes]. | Resolved within Mesh. Framework Workshop redesign excluded. JavaDoc checks syntax and references only. |
| Q17 Minor · Imports and naming | CD-18 | Maintain semantic packages, explicit imports, named lifetime and policy responsibilities. Remove redundant listener owner data. | [Structure][checks] and [assurance][cases] cover production and test imports, component placement and module edges. | Resolved for reviewed scope. Classpath visibility of internal collaborators remains necessary. |
| Q18 Major · Assertions missed material failures | CD-04, 07, 11–14, 17, 18 | Add active-slot negatives, precise deadline, notification fingerprint, trust-manager controls, fresh six-domain eligibility and diagnostic assertions. | [Verification ledger][notes] maps investigation limits to current and prior executed cases. | Partially resolved. Local assertion gaps addressed. Continuous membership agreement and sustained redundancy remain unproven under Q15. Provider assurance remains Q20. |
| Q19 Observation · Discovery cost under contention | CD-11, 16, 18 | Preserve current scans and exclusion semantics. No optimisation applied. | [Investigation §8](Investigation-MechaneMesh-EngineeringQuality-01.md#8-classified-findings-register) identifies potential cost. Regression timings supply no load model. | Unresolved. Measure realistic route counts and renewal bursts before choosing changes. |
| Q20 Deferred · Managed runtime and wider assurance | CD-02, 07, 16, 18 | Preserve Original Increment 3 allocation and standalone provider boundaries. | [Lifecycle][life] and [structure][checks] establish the standalone scope only. | Explicitly deferred. Production services, autonomous supervision, macro Heartbeat, global registry, durable audit, metrics, managed execution, WildFly and integrated verification need separate authority. |

[notes]: Mechane-Mesh-Corrective-06-engineering-notes.md
[life]: Mechane-Mesh-Corrective-06-evidence/lifecycle-final.txt
[replace]: Mechane-Mesh-Corrective-06-evidence/replacement.txt
[cleanup]: Mechane-Mesh-Corrective-06-evidence/cleanup.txt
[bridge]: Mechane-Mesh-Corrective-06-evidence/bridge-verified.txt
[native]: Mechane-Mesh-Corrective-06-evidence/native-verified.txt
[cases]: Mechane-Mesh-Corrective-06-evidence/assurance-reviewed.txt
[checks]: Mechane-Mesh-Corrective-06-evidence/checks-reviewed.txt
[python]: Mechane-Mesh-Corrective-06-evidence/python-reviewed.txt
[cbor]: Mechane-Mesh-Corrective-06-evidence/cbor-final.txt
[status]: Mechane-Mesh-Corrective-06-evidence/outcomes.txt
[prior]: Mechane-Mesh-Corrective-05-evidence/Q15-observations.md
[peer]: Mechane-Mesh-Corrective-04-evidence/peer-policy.txt
[foundation]: Mechane-Mesh-Corrective-03-engineering-notes.md
[auth]: Investigation-MechaneMesh-AuthenticationRecovery-02.md
