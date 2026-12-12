<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Attributable disposition and final review standing |
| --- | --- | --- |
| [DR-1](#dr-1) | Heartbeat-bound permission, partition recovery and host enforcement | **ACCEPTED** in the closure Task's DR-2. Exact incorporated candidate awaits final acceptance. |
| [DR-2](#dr-2) | Qualified HA and essential-service evidence, halt and clearance | Preserved by the closure Task's **ACCEPTED** DR-2. |
| [DR-3](#dr-3) | Themis recovery authority and qualified signals | Existing authority preserved. The closure Task's **ACCEPTED** DR-1/DR-2 confirm target administration and precedence of known revocation/integrity failures. |
| [DR-4](#dr-4) | Five logical interfaces and ownership | **ACCEPTED** in the closure Task's DR-3. |
| [DR-5](#dr-5) | State model, Synkrisis reconciliation and overall readiness | Reconciled with the **ACCEPTED** closure Task DR-1/DR-2 and architectural reconciliation directive. |
| [DR-6](#dr-6) | Target revision validation, activation and recovery | Reconciled with the **ACCEPTED** closure Task DR-1/DR-2. |
| [DR-7](#dr-7) | Target completeness, startup ingress and deferred derivation | **ACCEPTED** in the closure Task's DR-1. |
| [DR-8](#dr-8) | Bounded Minutiae | Original Task timestamps remain unresolved. Final disposition pending. |

# HCRL — Kybernetes State Reconciliation Architecture

**Target** · Proposed Architecture `1.1.42/001`, accepted predecessor `1.1.41`. Linked software delivery `software-0.0.2` has a separate acceptance lifecycle.  
**Standing** · Pending final Solution Architect acceptance of the exact candidate. The [closure Task][closure-task] records the three attributable accepted dispositions. Its DR-1 (target completeness and ingress), DR-2 (target revisions and permission validity) and DR-3 (CP-Mesh) are instruction labels. The HCRL preserves its own DR identities and records the correspondence in the opening table and sections. The [prior pending HCRL][previous-hcrl] retains the earlier reviewed text exactly.  
**Origin** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD `8b6e8bd5a5bbad0cb5e547e8b2f854694703dff6`. [Original Task][task] · [Reconciled candidate patch][patch] · [Source inventory][inventory] · [Validation evidence][validation]

<a id="dr-1"></a>
## DR-1 — Heartbeat-bound permission, partition recovery and host enforcement

**ACCEPTED — closure Task DR-2.** Confirmed target activation immediately supersedes earlier permissions at the authoritative control plane. Connected Agents enforce updated decisions. An isolated Agent may continue with the last valid permission through the established heartbeat window unless a locally known restriction invalidates it sooner. No renewal can occur while isolated. Known `SYSTEM_HALT`, Themis revocation and integrity failures take precedence. On expiry or earlier invalidation the Agent enforces local hold at the host. Reconnection requires verification of current target revision, authority and readiness before taking up current permission. Keep the effective permission distinct from observed host enforcement. Exact timing configuration, transport and retry mechanics remain engineering. [Closure Task][closure-task] · [Controlled Service Recovery][control] · [Architecture 1.1.29 DR-3 and DR-6][rad29]

<a id="dr-2"></a>
## DR-2 — Qualified HA evidence and automatic halt clearance

**Preserved — closure Task DR-2.** Preserve distinct local disconnection, functional degradation, established logical-service loss and global control. Qualified functional evidence must establish both PostgreSQL member losses before attributing the pair-loss halt. Automatically clear only on verification of authoritative persistence, operational state and restored essential services. Each participant separately re-establishes readiness and current permission. Both Echo delivery paths and authoritative persistence retain separate qualified observations. Preserve existing evidence qualification through partition and recovery. [Closure Task][closure-task] · [HA allocation][ha] · [Logging recovery and evidence][rad41] · [Architecture 1.1.29 DR-3 and DR-6][rad29]

<a id="dr-3"></a>
## DR-3 — Themis recovery authority and qualified signals

**Existing authority preserved — closure Task DR-1 and DR-2.** Themis authorises target submission and activation and retains scoped recovery, service-identity and policy authority. Its signals retain attribution and qualification. Kybernetes owns operational-control decisions and scope. Authoritative Themis repository integrity failure remains a global-hold trigger. Known Themis revocation or integrity failure takes precedence over an earlier processing permission. The existing independent essential recovery and authoritative Audit requirements apply. A generic signal or local journal failure is insufficient to establish PostgreSQL pair loss or a new global halt trigger. [Closure Task][closure-task] · [Architecture 1.1.29 DR-2/3/6][rad29] · [Foundation acceptance][themis]

<a id="dr-4"></a>
## DR-4 — Five interfaces and Echo ownership

**ACCEPTED — closure Task DR-3.** Establish `Kybernetes-JGroups-CP-Mesh`, `Kybernetes-HTTP-CP-Mesh`, `Kybernetes-HTTP-OAM-API`, `Kybernetes-RESTful-Metrics-API` and `Kybernetes-RESTful-Logging-API`. Both meshes cover registration/re-registration, heartbeat and observations, operational-state reporting, effective permission, enforcement-outcome reporting, state-change reception, and deregistration and orderly shutdown. Java components use JGroups notifications, and Python and other non-Java components use HTTP polling. OAM owns administration, revision management, activation, rollback and governed operational queries. Metrics remains observational. The Logging interface identifies the Echo-owned `Echo-Log-Access-API`, with its existing Themis enforcement and independent privacy validation. Historical JGroups-RMI operations carry forward only where consistent with these contracts. [Closure Task][closure-task] · [Draft §§2, 8, 10][draft] · [Logging retrieval DR-2][rad41]

<a id="dr-5"></a>
## DR-5 — State model, Synkrisis reconciliation and readiness

**Reconciled candidate.** Kybernetes.Synkrisis is the foundational reconciliation capability within Kybernetes. It validates the declared Operational-Target-State, reconciles it against Current-State qualified by origin, scope and freshness, and determines overall readiness. `OPERATIONAL` requires current, authoritative evidence of satisfaction of the complete effective target. Missing evidence, mismatch, foundational outage and processing permission remain distinct. The synchronised State-Cache supplies operational representations to active Centrals and governed readers. PostgreSQL retains durable authority. Evaluate JGroups synchronisation as the preferred implementation direction, with mechanics left to engineering. [Closure Task][closure-task] · [Candidate wording][patch] · [Controlled Service Recovery][control]

<a id="dr-6"></a>
## DR-6 — Dynamic validated target revisions

**Reconciled candidate.** Synkrisis validates submitted XML before activation. Kybernetes persists accepted immutable revisions, history and the effective selection in PostgreSQL. Activation is atomic and immediately supersedes earlier permissions at authority. Resolve concurrent or uncertain outcomes against PostgreSQL before effective publication or unsafe replay. Synchronise the confirmed revision and reconcile without restart. An authorised rollback reuses prior accepted content as a new immutable revision and triggers fresh reconciliation with current observations. It provides no implicit permission grant. [Closure Task][closure-task] · [HA allocation][ha] · [Candidate wording][patch]

<a id="dr-7"></a>
## DR-7 — Initial delivery and deferred derivation

**ACCEPTED — closure Task DR-1.** The Administrator is accountable for a complete XML declaration for `software-0.0.2`. Synkrisis validates schema and declared obligations/dependencies and reconciles effective declared requirements. This increment does not infer an obligation absent from the entire declaration. Ingress may operate during `STARTING` when existing admission and durability obligations are satisfied. Ingress availability confers no system-wide processing permission. Preserve Petasos accepted-work and routing responsibilities and Ponos execution. Automatic derivation from Pub/Sub, Praxis, Digital Twin and other governed definitions remains deferred, and Pub/Sub map services retain their roadmap allocation. The Test Plan binds CP-1, CP-2 and CP-3 to checkpoints within the one software increment. [Closure Task][closure-task] · [Roadmap][roadmap] · [Backlog successor][backlog] · [Test Plan successor][plan] · [Proposed assignment][assignment]

<a id="dr-8"></a>
## DR-8 — Bounded Minutiae

Reconciled the three-element candidate in isolated verification without altering accepted source or allocating identities. Continuum validation, Open Exchange schema/reference checks and repeat projection byte equality passed. Relationships, views, organisation and element identities were preserved. The original instruction-entry timestamps for the initial preparation and closure Tasks remain unresolved. The first preparation record, patch and report remain available as predecessor evidence. No implementation, publication or release operation was performed. [Previous HCRL][previous-hcrl] · [Prior preparation report][previous-report] · [Verification][validation] · [Final review report][report]

[task]: ../../evidence/1.1.42/001/before/ai-agent-tasks/unresolved-kybernetes-state-reconciliation-task.md
[patch]: ../../evidence/1.1.42/001/after/kybernetes-state-reconciliation-final-candidate.patch
[inventory]: ../../evidence/1.1.42/001/after/kybernetes-state-reconciliation-final-source.json
[validation]: ../../evidence/1.1.42/001/after/kybernetes-state-reconciliation-final-validation.json
[control]: ../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[ha]: ../../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[rad29]: ../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-3
[rad41]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-2
[draft]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md
[themis]: ../../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[roadmap]: ../../../implementation/harmonia-software-delivery-roadmap.md
[backlog]: ../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md
[plan]: ../../../testing/plans/kybernetes-test-plan.v000.003.md
[assignment]: ../../evidence/1.1.42/001/after/bl-0013-proposed-junie-assignment.v000.003.md
[previous-report]: ../../evidence/1.1.42/001/after/ai-agent-reports/20261212T095607Z-kybernetes-state-reconciliation-review.md
[closure-task]: ../../evidence/1.1.42/001/before/ai-agent-tasks/unresolved-kybernetes-review-closure-task.md
[previous-hcrl]: ../../evidence/1.1.42/001/before/hcrl-1.1.42-001-before-review-closure.md
[report]: ../../evidence/1.1.42/001/after/ai-agent-reports/20261212T100157Z-kybernetes-final-review.md
