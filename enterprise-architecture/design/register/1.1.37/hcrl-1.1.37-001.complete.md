<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Final disposition of residual Strategy, Business and Information authority | ACCEPTED | Standing and bounded maintained successors accepted, subject to DR-3. |
| [DR-2](#dr-2) | Final disposition of residual Domain05 authority | ACCEPTED | Scoped Domain05 authority and original qualifications accepted. |
| [DR-3](#dr-3) | Naming-field applicability and authority retirement assessment | ACCEPTED | Historical uniqueness remains historical. Any expansion requires a separate architectural decision. |
| [DR-4](#dr-4) | Bounded Minutiae | ACCEPTED | Exact source, references, model structure and evidence accepted. |

# HCRL 1.1.37 / 001 — Final residual authority disposition

**COMPLETE — Solution Architect acceptance recorded.**

[Architecture 1.1.36][baseline] is the accepted predecessor. The reviewed
working-tree candidate originated at HEAD `86c519070650745a9a12f0e511dc9383b54b1cc5` on
`feature/BL-0010-Themis-Policy-Repository-Framework`.
The [Task][task], [pending HCRL][pending] and [candidate Report][report]
preserve the review record.

**Solution Architect disposition**, 2026-12-07T03:22:30.968Z. Source: system-stamped
user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 3498.

> For Architecture `1.1.37/001`, resolve the outstanding Capability/Feature uniqueness question as follows:
>
> **Do not extend the historical uniqueness rules to the current Capability/Feature model.**
>
> Preserve the existing accepted naming, identity and validation requirements. The historical rules do not establish additional uniqueness constraints over the current catalogue populations or naming fields.
>
> Any future expansion of uniqueness enforcement requires a separate architectural decision.
>
> Record this disposition under DR-3, preserving the original rule's historical scope and provenance.
>
> Complete the remaining review dispositions consistently with the proposed 12 continuing-authority, 14 existing-authority and 12 historical-only classifications.
>
> Prepare the completed HCRL and advance the accepted working-tree baseline to `1.1.37`, with `1.1.36` as predecessor.
>
> Do not stage, commit, push, switch branches, reset or modify Junie's concurrent Themis implementation.
>
> Report the resulting validation evidence, file changes and Git status.

**Application and verification.** The [release authority][release] records
1.1.37 with predecessor 1.1.36 after one expected-current patch increment.
The regenerated reviewed Exchange matched the recorded candidate digest.
The accepted offline Exchange passed canonical, schema, containment,
reference and link checks and differs from the reviewed Exchange only in its
release annotation. All 27 original source bodies and twelve excerpt hashes
were preserved, and the bounded notices record the accepted disposition.
The proposed naming rule text was replaced by a historical reference.
Existing naming, identity and validation provisions retain their entry bytes.
The reviewed 12 continuing-authority, 14 existing-authority and 12
historical-only classifications are retained in the matrix. DR-3 controls
the effective standing of B1 and prevents adoption of a current uniqueness
rule from that row. Provenance, completed record links and `git diff --check`
passed. No live Archi import or publication was performed. Junie's
implementation was outside the write set. Branch, HEAD and index are unchanged.

<a id="dr-1"></a>
## DR-1 — Strategy, Business and Information authority

**Accepted disposition.** Apply the [provision matrix][matrix] with B1 governed by DR-3. The named ICT
technical profiles, historic five-stage derivation/formula and legacy structural
codes retain historical roles. Maintained Strategy qualification, the
Capability/Feature profile, current identity/naming and existing Step B
semantics govern current authoring. Preserve K9's evidence and bounded
derivation despite unresolved ancestry, with original B2.1 and Q-10 intact.

Preserve the [historical name uniqueness scope][naming] under DR-3.
Maintain the [Business context, history and sufficiency rules][business]
within their established scope, and the [mandatory Healthcare Service
reference][health] as the original bounded derivation. Existing Concept
classification, durable-history and temporal-integrity rules continue within
their scope. Preserve [permitted recursive containment][recursion] as a
conceptual permission, with original examples in evidence and without a new
hierarchy or universal cardinality. The [Information Unit][iu] carries its
distinct management concerns without reinstating the four-part partition or
adding a lifecycle, field set or temporal mechanism.

<a id="dr-2"></a>
## DR-2 — Domain05 authority

**Accepted disposition.** Use the maintained Kleio, Calliope/Themis, Mnemosyne,
Praxis and Petasos boundaries listed in the [matrix][matrix]. Keep U07's
original release model and the foundation audit distinction, scoped U12
vocabularies and separately unresolved translation, semantic compartment and
partition boundaries, and the exact Praxis, fan-out, FORWARD and handoff
qualifications. Candidate and deferred representation/implementation details
continue as qualified evidence.

Maintain the exact [Pylai interaction rules][pylai] for ingress durable
acceptance, egress handover ordering and Broker versus Server READ/SEARCH
within the existing Pylai element. The accepted succession retains original standing
and deferred representation and interface details. It supplies no new
Controller generalisation, application relationship, protocol, recovery
mechanism, implementation obligation or software acceptance.

<a id="dr-3"></a>
## DR-3 — Naming applicability and authority retirement

**Accepted disposition.** The original global Capability and CT1-local Feature
uniqueness rules retain their historical scope and provenance. They establish
no additional uniqueness constraints over current catalogue populations or name
fields. Existing accepted naming, identity and validation requirements govern.
Any expansion of uniqueness enforcement requires a separate architectural
decision. The historical reference in [naming governance][naming] preserves
navigation. This resolves the naming applicability question and qualifies how
reviewed row B1 is applied. The review matrix retains its original classification
and counts as evidence of the reviewed candidate.

With the bounded succession accepted, no independent legacy authority is
identified for the DR-4 provisions of 1.1.36/001. This is a scope-bounded
conclusion. Original paths, exact historical source and evidence, replay
dependencies, deferred-standing links and other repository citations require
a separate assessment before physical retirement. This acceptance does not
authorise retirement, archival, migration, deletion or relocation.

<a id="dr-4"></a>
## DR-4 — Bounded Minutiae

**Accepted disposition.** The [change inventory][inventory] records original block pins, exact successor
links, all affected paths and reference preservation. The [Report][report]
records validation and its limits. The candidate applies AX-04/05/06/07/08/
09/14/15/17/18 within existing standing, without revisiting architectural
responsibilities, executable conformance or canonical identity/relationships.

Minutiae-Accepted: Yes

[baseline]: ../../register/1.1.36/hcrl-1.1.36-001.complete.md
[task]: ../../evidence/1.1.37/001/before/ai-agent-tasks/20261207T030633Z-final-residual-authority-task.md
[matrix]: ../../evidence/1.1.37/001/after/provision-dispositions.md
[inventory]: ../../evidence/1.1.37/001/after/change-inventory.md
[report]: ../../evidence/1.1.37/001/after/ai-agent-reports/20261207T031230Z-final-residual-authority-report.md
[naming]: ../../../governance/canonical-identity-and-naming.md#capability-and-feature-scope-uniqueness
[business]: ../../../governance/architecture-authoring-praxis.md#business-context-and-sufficiency
[health]: ../../../governance/architecture-authoring-praxis.md#healthcare-service-trace-reference
[recursion]: ../../../governance/architecture-authoring-praxis.md#permitted-recursive-containment
[iu]: ../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md#information-unit-management-concerns
[pylai]: ../../../continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance

[pending]: ../../review/1.1.37/hcrl-1.1.37-001.pending.md
[release]: ../../../../architecture-release.json
