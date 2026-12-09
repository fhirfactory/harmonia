<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | End-to-end Logging allocation and roadmap correspondence | ACCEPTED | End-to-end Logging is allocated to `software-0.0.1`, including PostgreSQL persistence and governed Grafana retrieval. Full Kybernetes operational-control integration remains in `software-0.0.2`. |
| [DR-2](#dr-2) | Governed Logging retrieval | ACCEPTED | Logging Retrieval API is the governed Grafana PEP. Themis retains authorisation authority; independent PHI-exclusion validation is mandatory. Grafana has no direct access to authoritative Logging tables. |
| [DR-3](#dr-3) | Synchronous shutdown and qualified recovery | ACCEPTED | Both lifecycle and persistence-recovery refinements are accepted as recorded in DR-3.01 and DR-3.02. |
| [DR-3.01](#dr-301) | Orderly shutdown | ACCEPTED | Orderly shutdown provides configurable bounded grace. Only a valid correlated ACK establishes successful synchronous delivery. Expiry produces an explicitly unconfirmed outcome. |
| [DR-3.02](#dr-302) | Exhausted persistence recovery | ACCEPTED | Recoverable persistence failures retain Log-Central responsibility. Evidence-supported permanent loss is permissible after unrecoverable failure, with explicit PHI-safe reporting. Indeterminate outcomes remain distinct. |
| [DR-4](#dr-4) | Structured zero-PHI Logging and Invariant 7 | ACCEPTED | Structured, explicitly permitted PHI-safe LogEvents are the primary safeguard. Independent console, ingestion and retrieval enforcement remain mandatory. |
| [DR-5](#dr-5) | Historical PHI and audit language | ACCEPTED WITH SCOPE LIMITATION | Approve the narrowly scoped historical supersession approach identified in the disposition matrix. Preserve original historical content and apply notices only to the specifically identified assertions. |
| [DR-6](#dr-6) | Bounded Minutiae | ACCEPTED WITH QUALIFICATION | Accept the bounded verification and provenance evidence. Preserve the unresolved original instruction-entry timestamps and filename-prefix limitation explicitly; do not fabricate or reconstruct them. |

# HCRL 1.1.41 / 001 — Bounded Logging Architecture reconciliation

**COMPLETE — Solution Architect confirmation and Architecture release recorded.**

**Transition** · Accepted [Architecture 1.1.40][baseline] is the
immediate predecessor. The [root release authority][release] records
1.1.41 after the single authorised patch increment. The eight
dispositions above retain their recorded wording and qualifications.

**Solution Architect confirmation** · The [operative confirmation and
release instruction][final-confirmation] confirms the authorised change
and actual incorporated result and authorises publication and
registration after closure checks. It carries forward the unresolved
timestamp and filename-prefix qualifications. The exact
[pending HCRL][confirmed-pending] is preserved at SHA-256
`34d9cc4117af9b32b9f8d3563752682f53e05bbdf13c23bf9408d204ffc92fac`.
The confirmed source set SHA-256 is
`535a63540414e6b007acc4e2a1ebe5f0ba8622cfb908e378b6933f0ebe05b09f`.

**Release verification** · The [release checks][release-verification]
passed. The [published Open Exchange][published-archi] and its
[Continuum copy][published-duplicate] are byte-identical at SHA-256
`537728ccfc778aaeadfdd73b5ddccad25b3bb21f474870f202b3413923db47e3`.
Only the release annotation differs from the confirmed review projection.
The [Continuum publication][continuum-publication] and
[narrative RAD][rad-publication] passed deterministic checks, with
unchanged navigation and narrative structure. The
[Report][release-report] records the executed checks and limits.

**Git correspondence** · HEAD and the index were preserved. The
accepted Architecture source, release and registration correspond in
the working tree. Commit correspondence requires separate Git authority.
Software review and implementation remain independent.

**Originating state** · HEAD `131240d49d6782917bb6b639db694c255d66b1d9`,
tree `e3d4ceb14dfcb6acf499a8fb8be93b2d4afef30e`, branch
`feature/BL-0012-Logging-Initial-Implementation`. Source is maintained
Markdown, with no incoming Archi submission. [Task][task]

**Review inputs** · [Logging Draft 000.009][drp], [BL-0012 revision
000.006][bl], [Logging Test Plan revision 000.004][plan] and the
[pending software-0.0.1/001 HCRL][software]. Their [exact originating
bytes][inputs] include the software HCRL before cross-reference.
Software directions establish the matters for this review. Their
recorded standing carries forward, and this Architecture review has
its own dispositions under the [Software Development Praxis][praxis].

**Candidate** · [RAD and Invariant 7 patch][rad-patch] and
[roadmap patch][roadmap-patch] against the originating tracked sources.
The [disposition matrix][matrix] maps maintained and historical
provisions to their reviewed treatment. The exact [pre-disposition
HCRL][reviewed-hcrl] is preserved. Both reviewed patches and the
authorised historical wrappers were applied to the working tree.
The [inventory][applied-inventory] pins the exact incorporated sources.
The [closure preparation][closure] is preserved as pre-confirmation
evidence. The software candidates retain their separate scope and standing.

<a id="dr-1"></a>
## DR-1 — End-to-end Logging allocation and roadmap correspondence

Software DR-1 and the operative instruction specify end-to-end Logging
in `software-0.0.1`. Before application the [Foundational Logging
capability][logging] excluded JDBC persistence and governed Grafana from
initial BL-0012 scope. The [roadmap][roadmap] carried that exclusion and
the stale 1.1.29 current-baseline label.

Replace only the conflicting allocation and static current-baseline
wording. Retain the R0.5.0 context, structured application logging and
independent Local-Logger, Log-Satellite and clustered Log-Central, both
protected JGroups domains, the existing HA pair with JDBC batching, and
basic API-mediated Grafana viewing within the increment. Apply Themis
and PHI safeguards throughout. Logging supplies qualified evidence for
`software-0.0.2`; full Kybernetes control integration remains in that
increment. Roadmap sequence and independent release identities stay
in force. The exact reviewed RAD and roadmap hunks were applied.
The roadmap now references BL-0012 revision 000.006 and the root release
authority. [RAD 1.1.29 DR-3][shared-allocation] · [Kybernetes authority][kybernetes]

<a id="dr-2"></a>
## DR-2 — Governed Logging retrieval

Existing authority requires governed retrieval. The proposed
[Foundational Logging][logging] refinement makes its enforcement
boundary explicit within the existing Logging responsibility. Grafana
uses the Logging Retrieval API as its sole operational-log source. The
API is the PEP and establishes trusted operator identity and context,
enforces Themis decisions, constrains queries and results, and
independently validates PHI exclusion before disclosure. It fails closed
when required authority or validation is unavailable. Grafana has no
direct access to the authoritative tables, including alternate data
sources. Database privileges and Grafana controls supplement the PEP.

Themis remains the authorisation decision owner. The retrieval contract
requires no new model, physical deployment boundary or native element.
Trusted operator context, applicable Themis facts and grants,
implementation structure and supported data-source integration remain
candidate dependencies. New trust or authority returns for adjudication.
The reviewed capability text was applied. Projection confirmed the
changed documentation body on the existing capability identity.
[Themis DesignNote][themis] · [Draft §5.1][retrieval]

<a id="dr-3"></a>
## DR-3 — Synchronous shutdown and qualified recovery

Software DR-3 attributes both decisions. This review proposes their
incorporation into two existing Features, with cross-references from
Foundational Logging. AX-10 protects distributed progress and preserves
failure exposure. AX-14 and AX-15 keep delivery, durability and uncertainty
distinct. [Axioms][axioms]

<a id="dr-301"></a>
### DR-3.01 — Orderly shutdown

The accepted [ACK Feature][ack] and [1.1.29 DR-5][rad-logging] describe
synchronous completion in terms of receipt and acceptance, without an
explicit non-success lifecycle result. The proposed clarification
preserves ordinary blocking and valid correlated ACK as the only
successful result. At orderly shutdown, an outstanding call may
complete normally within configurable bounded grace on its own ACK.
Expiry yields an explicit unconfirmed outcome. Forced termination
provides no delivery or completion guarantee. Local-Logger retains
independent PHI-safe shutdown diagnostics, and Central still owns
events it already accepted. Applied the reviewed wording to the
existing ACK Feature and referencing capability. [Draft §3.3][shutdown]

<a id="dr-302"></a>
### DR-3.02 — Exhausted persistence recovery

The [existing recovery Feature][recovery] qualifies completeness but
does not define the terminal loss boundary. The proposal preserves
responsibility from acceptance through feasible recovery, bounded
backpressure and safe duplicate-tolerant replay. It distinguishes
acceptance, pending persistence, confirmed commit, confirmed rollback,
unknown outcomes and confirmed permanent loss. Confirmed loss requires
evidence of irrecoverability after unrecoverable infrastructure failure
and explicit PHI-safe reporting with qualified scope for subsequent
Kybernetes use. An indeterminate result remains unresolved until
supported reconciliation. The HA allocation and durability commitments
stay in force. Durable satellite journals, exactly-once delivery and
additional infrastructure require separate authority. Applied the
reviewed recovery Feature wording and referencing capability. [Draft §3.1][write]

<a id="dr-4"></a>
## DR-4 — Structured zero-PHI Logging and Invariant 7

Software DR-6 aligns with the existing zero-PHI [Feature][privacy] but
requires source prevention and independent boundary checks to be made
explicit. Safely structured LogEvents use permitted fields and
representations at all severities and lifecycle conditions. Exclude
patient-identifying MRNs, arbitrary rendering, clinical payloads, and
unchecked exception or diagnostic context content. Keep independent
PHI exclusion for console, distributed admission, acceptance and
retrieval. Sanitisation and validation supplement source prevention.

The original [Invariant 7][invariant] listed MRN and named two specific
mechanisms. The exact reviewed patch updated Invariant 7 and the
existing privacy Feature in the working-tree candidate. The candidate
removes the MRN example and named-tool requirement within the approved
scope and supplies the canonical reference. Clinical information and authoritative Kleio Audit remain
governed by their own responsibilities. [Kleio DesignNote][kleio]

AX-04 supports reuse of suitable engines while preserving Harmonia
semantics. AX-07 governs trusted execution and independent enforcement.
AX-06, AX-13 and AX-18 preserve custody, disclosure and operational
authority. AX-08 and AX-17 support source correspondence and explicit
review standing. [Axioms][axioms]

<a id="dr-5"></a>
## DR-5 — Historical PHI and audit language

The [historical portion of the matrix][historical] identifies the exact
PHI-permissive paragraphs, gated console proposal, helper descriptions
and superseded audit assignment. It proposes local notices citing
accepted replacements only for affected assertions, preserving original
wording and scope. The operative application disposition authorises
only those identified assertions. Ten wrappers were applied across four
historical sources. Exact reverse extraction reproduced every original
file, and all 18 successor links resolved. The [notice patch][notice-patch]
and [inventory][applied-inventory] identify the original line scopes
and successor references. Other sections and accepted DesignNotes
retain their standing.

<a id="dr-6"></a>
## DR-6 — Bounded Minutiae

Supporting matters include the [Task][task], [exact software-source
capture][inputs], [matrix][matrix], candidate replay and
[preparation Report][report]. Isolated Markdown patch replay and
canonical/Exchange validation verified documentation-only differences
for four existing elements. No identities, relationships, Views or
navigation changed. Applied-source replay, source links and
[Open Exchange comparison][application-exchange] passed. The
[application report][application-report] records checks and limitations.
DR-6 explicitly preserves the unavailable original instruction-entry
timestamps and filename-prefix limitation, including the unavailable
entry time of the final confirmation. The release checks passed with
that accepted qualification. Native Archi transport and software
implementation conformance were outside the verification performed.

```text
Minutiae-Accepted: Yes
Comment: Accept the bounded verification and provenance evidence. Preserve the unresolved original instruction-entry timestamps and filename-prefix limitation explicitly; do not fabricate or reconstruct them.
```

[baseline]: ../1.1.40/hcrl-1.1.40-001.complete.md
[release]: ../../../../architecture-release.json
[task]: ../../evidence/1.1.41/001/before/ai-agent-tasks/unresolved-logging-architecture-reconciliation-task.md
[inputs]: ../../evidence/1.1.41/001/before/logging-software-review-inputs.patch
[rad-patch]: ../../evidence/1.1.41/001/after/logging-rad-and-invariant7.patch
[roadmap-patch]: ../../evidence/1.1.41/001/after/logging-roadmap.patch
[matrix]: ../../evidence/1.1.41/001/after/logging-disposition-matrix.md
[historical]: ../../evidence/1.1.41/001/after/logging-disposition-matrix.md#historical-source-treatment-proposed-for-adjudication
[report]: ../../evidence/1.1.41/001/after/ai-agent-reports/20261209T062351Z-logging-architecture-reconciliation-report.md
[drp]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[retrieval]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#51-governed-grafana-retrieval
[shutdown]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#33-outstanding-synchronous-operations-during-orderly-shutdown
[write]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#31-postgresql-write-contract
[bl]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[plan]: ../../../testing/plans/logging-test-plan.md
[software]: ../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[praxis]: ../../../governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[roadmap]: ../../../implementation/harmonia-software-delivery-roadmap.md#roadmap
[logging]: ../../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#foundational-logging
[ack]: ../../../continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md#architectural-content
[recovery]: ../../../continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md#architectural-content
[privacy]: ../../../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md#architectural-content
[themis]: ../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[kybernetes]: ../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[kleio]: ../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[rad-logging]: ../1.1.29/hcrl-1.1.29-001.complete.md#dr-5
[shared-allocation]: ../1.1.29/hcrl-1.1.29-001.complete.md#dr-3
[invariant]: ../../../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[axioms]: ../../../governance/architectural-axioms.md
[application-task]: ../../evidence/1.1.41/001/before/ai-agent-tasks/unresolved-logging-architecture-disposition-application-task.md
[reviewed-hcrl]: ../../evidence/1.1.41/001/before/logging-reviewed-hcrl-before-disposition.patch
[applied-inventory]: ../../evidence/1.1.41/001/after/logging-applied-source-inventory.json
[notice-patch]: ../../evidence/1.1.41/001/after/logging-historical-supersession-applied.patch
[application-exchange]: ../../evidence/1.1.41/001/after/logging-application-open-exchange-verification.json
[application-report]: ../../evidence/1.1.41/001/after/ai-agent-reports/20261209T063626Z-logging-architecture-application-report.md
[closure]: ../../evidence/1.1.41/001/after/logging-closure-preparation.md
[final-confirmation]: ../../evidence/1.1.41/001/before/ai-agent-tasks/unresolved-logging-architecture-final-confirmation-and-release-task.md
[confirmed-pending]: ../../review/1.1.41/hcrl-1.1.41-001.pending.md
[release-verification]: ../../evidence/1.1.41/001/after/logging-1.1.41-release-verification.json
[release-report]: ../../evidence/1.1.41/001/after/ai-agent-reports/20261209T071706Z-logging-architecture-release-verification-report.md
[published-archi]: ../../archimate/published/1.1.41/Harmonia-Architecture.xml
[published-duplicate]: ../../../documentation/continuum-manifest/published/1.1.41/Harmonia-Architecture.xml
[continuum-publication]: ../../../documentation/continuum-manifest/published/1.1.41/README.md
[rad-publication]: ../../../documentation/continuum-rad/published/1.1.41/README.md
