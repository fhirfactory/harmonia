<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect disposition of this exact candidate |
| --- | --- | --- |
| [DR-1](#dr-1) | Heartbeat-bound permission, partition recovery and host enforcement | Pending. Prior decision named in the Task. |
| [DR-2](#dr-2) | Qualified HA and essential-service evidence, halt and clearance | Pending. Prior decision named in the Task. |
| [DR-3](#dr-3) | Themis recovery authority and qualified signals | Pending. Prior decision named in the Task. |
| [DR-4](#dr-4) | Five logical interfaces and ownership | Pending. Interface names and Echo correspondence supplied. |
| [DR-5](#dr-5) | State model, reconciliation and overall readiness | Pending. Review the evidence of completeness and the invalidation boundary. |
| [DR-6](#dr-6) | Target revision validation, activation and recovery | Pending. Review exact proposed application to HA persistence and cache. |
| [DR-7](#dr-7) | Initial delivery, startup ingress and deferred derivation | Pending. Confirm supported early ingress cases and the declaration boundary. |
| [DR-8](#dr-8) | Bounded Minutiae | Pending. Original Task timestamp remains unresolved. |

# HCRL — Kybernetes State Reconciliation Architecture

**Target** · Proposed Architecture `1.1.42/001`, accepted predecessor `1.1.41`. Linked software delivery `software-0.0.2` retains its own acceptance.  
**Standing** · Candidate preparation only. The current instruction supplies the decision descriptions, new architectural requirements and preparation authority. The underlying BL-0013 discussion dispositions were not available as separately attributable exact text in the task context or repository. Preserve the stated decisions and the limits of the supplied wording.  
**Origin** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD `8b6e8bd5a5bbad0cb5e547e8b2f854694703dff6`. [Operative Task][task] · [Architecture candidate patch][patch] · [Source inventory][inventory] · [Validation evidence][validation]

<a id="dr-1"></a>
## DR-1 — Heartbeat-bound permission, partition recovery and host enforcement

Bind permission to valid current heartbeat/control evidence and participant identity. An Agent whose control is invalid or expired must stop ordinary work through its host enforcement boundary. Rejoin requires verified current identity, applicable readiness and permission. Transport receipt and enforcement have independent evidence. The existing Controlled Service Recovery authority already requires local hold across partitions. Confirm that this formulation captures the supplied DR-1 scope, including any conditions on externally observable validity and rejoin. Transport coding, time configuration and retry mechanisms stay with engineering. [Controlled Service Recovery][control] · [Architecture 1.1.29 DR-3 and DR-6][rad29]

<a id="dr-2"></a>
## DR-2 — Qualified HA evidence and automatic halt clearance

Preserve distinct local disconnection, functional degradation, established logical-service loss and global control. Establish loss of both PostgreSQL members before applying the existing halt trigger, and automatically clear only on verified authoritative persistence, operational state and restored essential services. Require separate participant readiness and current permission to resume. Echo acceptance on both delivery paths and authoritative persistence contribute distinct observations. A reachable endpoint or positive scrape is insufficient. Confirm any previously agreed sufficiency, freshness or evidence ownership conditions that must govern classification and clearance. [HA allocation][ha] · [Logging recovery and evidence][rad41] · [Architecture 1.1.29 DR-3 and DR-6][rad29]

<a id="dr-3"></a>
## DR-3 — Themis recovery authority and qualified signals

Keep Themis policy, service-identity trust and scoped essential recovery authority. Keep control decisions and their scope with Kybernetes. A Themis signal is attributed evidence and retains qualification. Authoritative Themis repository integrity failure remains a global-hold trigger. Preserve existing audit obligations, fail-closed behavior and independence from ordinary permission and blocked synchronous Logging. Confirm the accepted signal semantics and any restricted recovery operation/authority conditions from the discussion, including treatment of a request arising from protected journal failure versus evidence of PostgreSQL pair loss. The candidate adds no global trigger on the basis of an enum or generic signal. [Architecture 1.1.29 DR-2/3/6][rad29] · [Foundation acceptance][themis]

<a id="dr-4"></a>
## DR-4 — Five interfaces and Echo ownership

The candidate records `Kybernetes-JGroups-CP-Mesh`, `Kybernetes-HTTP-CP-Mesh`, `Kybernetes-HTTP-OAM-API`, `Kybernetes-RESTful-Metrics-API` and `Kybernetes-RESTful-Logging-API`. The last is the existing Echo-owned `Echo-Log-Access-API`, the governed Logging Retrieval API. Preserve its Themis enforcement and independent privacy checks. Dynamic target submission and rollback use HTTP OAM. Confirm operation-level allocation between the CP-Mesh interfaces, who may read cache projections through each surface, and the correspondence of draft HTTP/JGroups-RMI wording where any legacy operation is being carried forward. The draft named JGroups-RMI and the current Task names JGroups CP-Mesh, with no evidence that the two have the same operation contract. [Draft §§2, 8, 10][draft] · [Logging retrieval DR-2][rad41]

<a id="dr-5"></a>
## DR-5 — State model, reconciliation and readiness

Current-State reflects the evidence of currently available capabilities from the live registry and qualified Agent observations. Configuration-Analyser establishes effective Operational-Target-State, compares the two, identifies missing/unavailable/insufficient or unverified conditions and supplies a system status outcome to Kybernetes control. Satisfaction of the effective target is necessary for `OPERATIONAL`. The candidate withdraws affirmative readiness as required evidence ceases to be established and withholds fresh readiness/permission from isolated peers without confirmed current state and revision. Confirm the observable invalidation boundary for grants already issued under an older target when an isolated host cannot see activation. The proposal preserves independent heartbeat expiry and host enforcement without claiming simultaneous remote revocation. Missing evidence, established mismatch, loss of foundational availability, and permission are distinct. State-Cache is the synchronised in-memory representation across active Centrals, readable through appropriate governed surfaces. Evaluate secured JGroups synchronisation as the preferred engineering direction. Preserve authoritative PostgreSQL and host enforcement. [Candidate wording][patch] · [Controlled Service Recovery][control]

<a id="dr-6"></a>
## DR-6 — Dynamic validated target revisions

Administrators submit schema-validated XML through HTTP OAM under Themis authority. Validate the whole target before activation. PostgreSQL owns accepted immutable revisions, history and atomic effective selection. Require coherent outcomes under concurrency, reconcile uncertain results after failover, and synchronise confirmed effective revisions. Automatic reconciliation needs no CentralEngine restart. Authorised rollback reactivates previous accepted content as a new revision and uses current evidence. It supplies no permission grant. The candidate leaves schema design, transaction isolation strategy, publication and cache coordination to engineering within these invariants. [HA allocation][ha] · [Candidate wording][patch]

<a id="dr-7"></a>
## DR-7 — Initial delivery and deferred derivation

Confirm the governed source used to check the Administrator's XML for completeness in `software-0.0.2`. An omitted required Ergon cannot be detected from XML and its observations alone when no independent requirement declares that dependency. Identify the applicable declaration/validation boundary and who attests completeness, without introducing automatic Pub/Sub, Praxis or Digital Twin derivation into this increment. Preserve eventual reuse of governed processing definitions and the separate Pub/Sub map increment. Confirm which already-governed ingress paths may become serviceable during `STARTING` and their admission and durability contract. A listening endpoint or growing queue establishes neither permission nor full readiness. Preserve Petasos and Ponos responsibilities. [Roadmap][roadmap] · [Backlog successor][backlog] · [Test Plan successor][plan] · [Proposed assignment][assignment]

<a id="dr-8"></a>
## DR-8 — Bounded Minutiae

Prepared a bounded three-element patch and its source inventory in the evidence directory, without allocating new canonical identities or altering the accepted source. Existing named constructs are represented in the candidate as responsibilities, operational information and interfaces within accepted capability boundaries. Treat any independent future element allocation through its explicit review authority. The original instruction-entry timestamp is unresolved. Candidate checks and limitations are in the [preparation report][report]. Confirm the exact candidate’s contents and individual review decisions before application or release allocation.

[task]: ../../evidence/1.1.42/001/before/ai-agent-tasks/unresolved-kybernetes-state-reconciliation-task.md
[patch]: ../../evidence/1.1.42/001/after/kybernetes-state-reconciliation.patch
[inventory]: ../../evidence/1.1.42/001/after/kybernetes-state-reconciliation-source.json
[validation]: ../../evidence/1.1.42/001/after/kybernetes-state-reconciliation-validation.json
[control]: ../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[ha]: ../../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[rad29]: ../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-3
[rad41]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-2
[draft]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md
[themis]: ../../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[roadmap]: ../../../implementation/harmonia-software-delivery-roadmap.md
[backlog]: ../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.003.md
[plan]: ../../../testing/plans/kybernetes-test-plan.v000.002.md
[assignment]: ../../evidence/1.1.42/001/after/bl-0013-proposed-junie-assignment.v000.002.md
[report]: ../../evidence/1.1.42/001/after/ai-agent-reports/20261212T095607Z-kybernetes-state-reconciliation-review.md
