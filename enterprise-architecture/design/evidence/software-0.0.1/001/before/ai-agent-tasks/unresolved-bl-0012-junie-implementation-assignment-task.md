Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment to Junie — BL-0012 Harmonia Logging Initial Implementation

## MANDATORY ENTRY CONDITION — READ THE GUARDRAILS

This [Solution Architect follow-up][entry-condition] applies at assignment entry.

**Read the f&*king guardrails before writing code!**

Before inspecting implementation options, modifying source files or executing implementation work:

1. Read the repository's `AGENTS.md` **in full**.
2. Read all applicable `.junie` instructions and project-specific development guidance.
3. Read the Software Development Praxis and Harmonia Implementation Guide.
4. Read BL-0012 revision 000.006, Logging Architecture Draft 000.009 and Logging Test Plan revision 000.005.
5. Review the applicable accepted Architecture 1.1.41 provisions, including the foundational service boundaries and zero-PHI Logging invariant.

Do not rely on previous assignments, cached summaries or assumptions about these requirements.

### Mandatory acknowledgement

Before commencing implementation, report:

- The governing documents and revisions actually read.
- The architectural invariants and engineering constraints applicable to BL-0012.
- The established Jakarta EE/CDI and platform services considered for reuse.
- Any conflicts, missing authority or ambiguities requiring Solution Architect adjudication.
- The intended verification strategy, distinguishing component evidence from live integration evidence.

**Engineering autonomy is expected. Architectural noncompliance is not.**

Do not recreate functionality already provided by the selected runtime or established project infrastructure without a justified engineering reason.

If a governing requirement cannot be satisfied, stop the affected work and refer the issue for architectural disposition. Do not silently substitute another design.

Once this entry condition is satisfied, proceed with the bounded implementation assignment.

All existing restrictions on Git operations remain in force.

## Bounded implementation assignment

Implement [BL-0012 revision 000.006][backlog] for `software-0.0.1` under
[Logging Architecture Draft 000.009][draft], [Logging Test Plan revision
000.005][plan] and [accepted Architecture 1.1.41][architecture]. The
[software HCRL][review] stays open for implementation evidence, testing,
review and later acceptance.

The accepted software predecessor is [software-0.0.0][foundation],
`software/v0.0.0` at `d323b610416e2218f30c72c403d62b2490c2fa51`.
The assignment starts on `feature/BL-0012-Logging-Initial-Implementation`
at HEAD `b03fe3d7b32c701a10ec78facb038ee90003bcb5`, with the accepted
Test Plan revision 000.005 and HCRL evidence in the working tree.
Use the accepted source hashes in the [software HCRL][review].
Preserve the pre-existing staged BL-0012 v000.002 entry and its
separate working copy. No staging, commit, merge, tag or push is authorised.

Follow the [Software Development Praxis][praxis] and
[Harmonia Implementation Guide][guide]. Exercise implementation autonomy
within the accepted component, security, durability and operational
boundaries. Refer material changes or missing architectural authority
through this HCRL before dependent work. Full Kybernetes operational
control and the corresponding System Test remain in `software-0.0.2`.
Kleio Audit integration and its System Test remain in `software-0.0.3`.

Use the maintained plan to verify AC-1 through AC-11. Retain
implementation and executable-test traceability, reproducible evidence
against the exact integrated candidate, and applicable solution-wide
regression, integration and conformance results. Distinguish fixture
evidence from live JGroups, PostgreSQL HA, Themis and Grafana results,
and System Test results. Assess LOGGING-SYSTEM-0001 against the actual
available governed Harmonia path. Report failed, unavailable, timed-out
and unresolved checks for the applicable disposition. Record actual
commands, environment, outcome and meaningful failure/recovery evidence,
and retain the candidate and Implementation Report in this HCRL iteration.
Submit the resulting candidate for Solution Architect review.

## Operative Solution Architect instruction

````markdown
I confirm the proposed dispositions for Software HCRL `software-0.0.1/001`:

- DR-1: ACCEPT.
- DR-2: ACCEPT.
- DR-3: ACCEPT.
- DR-4: ACCEPT.
- DR-5: ACCEPT WITH QUALIFICATIONS.
- DR-6: ACCEPT.

The accepted work specification comprises:

- Logging Architecture Draft 000.009.
- BL-0012 revision 000.006.
- Logging Test Plan revision 000.005.
- Accepted Architecture baseline 1.1.41.

The DR-5 qualifications concerning unresolved instruction-entry timestamps, filename prefixes and existing reference limitations remain recorded.

The downstream System Test obligations for Kybernetes (`software-0.0.2`) and Kleio (`software-0.0.3`) remain allocated to their respective increments.

I authorise a bounded implementation assignment to Junie for BL-0012 under the accepted specification and verification plan.

This is acceptance of the implementation work specification, **not acceptance of implemented software**.

Keep the software HCRL open for implementation evidence, testing, review and subsequent acceptance.

No Git staging, commit, merge, tag or push is authorised.
````

## Solution Architect follow-up — implementation placement and Themis protocol

The following operative clarification was provided in response to Junie's
assignment-entry questions. Its instruction-entry timestamp remains unresolved
under the accepted DR-5 qualification; this record does not infer a time or
filename prefix.

````markdown
Solution Architect direction:

The Echo Maven module structure is authorised as an implementation organisation for the accepted Logging responsibilities under Architecture 1.1.41 and Software HCRL software-0.0.1/001.

Use:
- echo — parent Maven module.
- echo-api — shared Logging contracts.
- echo-satellite — JVM-local Logging responsibilities.
- echo-central — clustered Logging responsibilities, persistence and Retrieval API.
  These modules implement the already-authorised Log-Satellite and Log-Central responsibilities. They do not introduce new architectural components, services or deployment boundaries.

Record this Solution Architect implementation-placement decision in the pending software HCRL. No new Architecture HCRL is required unless implementation reveals a change to an accepted architectural boundary.

Proceed under the existing BL-0012 authorisation.

**Solution Architect disposition — AUTHORISED WITH CONSTRAINTS**

I authorise a bounded extension of the existing Themis vocabulary and control protocol for Echo under `software-0.0.1`.

**1. Echo authorisation vocabulary**

Introduce the minimum IU-less Topics and operations necessary to authorise:

- Echo.Satellite event admission and delivery.
- Echo.Central event acceptance and acknowledgement.
- Echo.Retrieval operator queries.

Use the existing Themis Role, AuthorisationProfile, Passport and local adjudication mechanisms.

**2. Passport issuance protocol**

I authorise an IU-less `passportIssue` request/response operation over the existing secured Themis control channel.

Themis.Central remains solely responsible for verifying identity, establishing Role eligibility and issuing Passports through its existing PassportService.

Echo.Retrieval supplies the operator's OIDC token and requested Role. Neither Echo nor Grafana may determine Role eligibility or issue Passports.

Themis.Satellite remains responsible for local Passport verification and authorisation.

**3. Architectural constraints**

- Do not introduce a new authorisation framework or policy repository.
- Do not introduce artificial Information Units.
- Do not bypass existing Themis identity, Passport or policy enforcement.
- Preserve the existing trust, expiry, revocation and fail-closed contracts.
- Preserve the existing Themis Central/Satellite responsibilities and deployment boundaries.
- Do not expand the protocol beyond what Echo requires.

**4. Governance**

Record this disposition and its precise implementation scope in the pending Software HCRL `software-0.0.1/001`.

This authorises an implementation-level extension of the existing Themis contracts, not a redesign of Themis.

If implementation requires changing a previously accepted architectural invariant or responsibility boundary, stop the affected work and refer the conflict for a separate architectural disposition.

Proceed with BL-0012 under the existing implementation authorisation.

No Git staging, commit, merge, tag or push is authorised.
````

## Solution Architect disposition — entry-condition deviation

The following disposition was provided after Junie disclosed that implementation had begun before completing the mandatory entry readings. Its instruction-entry timestamp remains unresolved; no time or filename prefix is inferred.

````markdown
Solution Architect disposition: Continue assignment.

The entry-condition breach is acknowledged and accepted as a process deviation, not a waiver of the mandatory governance requirements.

Preserve the existing uncommitted implementation and record the deviation and this disposition in the current HCRL.

Before continuing implementation, reconcile the identified EventDeliveryService.close() contract mismatch against the authoritative Logging architecture and Test Plan. Correct the implementation accordingly.

Complete the remaining governance review and continue the existing bounded BL-0012 assignment.

No expansion of scope is authorised. All existing acceptance criteria, evidence requirements and Git restrictions remain in force.

Any further architectural conflicts must be referred to the Solution Architect for disposition.
````

## Solution Architect disposition — second sequencing deviation

The following disposition was provided after Junie disclosed that implementation continued before the remaining governance review had been completed. Its instruction-entry timestamp remains unresolved; no time or filename prefix is inferred.

````markdown
**Solution Architect disposition — CONTINUE WITH QUALIFICATIONS**

I acknowledge the review-before-continuation sequencing breach recorded under DR-5.

This is a **process deviation, not a waiver** of the Software Development Praxis or the applicable architectural guardrails.

I authorise Junie to continue the existing BL-0012 assignment solely for:

1. Completing the Implementation Report and required verification evidence.
2. Recording the deviation, its cause, affected activities and implications for assurance.
3. Preserving and submitting the existing implementation candidate for Solution Architect review.
4. Identifying outstanding tests, unresolved requirements and any additional architectural or governance concerns.

Do not use this authorisation to introduce further implementation scope or retrospectively represent the sequencing breach as compliant.

Preserve the original evidence and provenance. Do not reconstruct missing approvals or timestamps.

The existing Software HCRL `software-0.0.1/001` remains pending.

**No software acceptance is granted. No Git staging, commit, merge, tag or push is authorised.**
````

## Solution Architect disposition — qualified continuation

This operative follow-up was issued after Junie disclosed the additional review-before-continuation sequencing breach. Its instruction-entry timestamp remains unresolved; no time or filename prefix is inferred.

````markdown
**Solution Architect disposition — CONTINUE WITH QUALIFICATIONS**

I acknowledge the review-before-continuation sequencing breach recorded under DR-5.

This is a **process deviation, not a waiver** of the Software Development Praxis or the applicable architectural guardrails.

I authorise Junie to continue the existing BL-0012 assignment solely for:

1. Completing the Implementation Report and required verification evidence.
2. Recording the deviation, its cause, affected activities and implications for assurance.
3. Preserving and submitting the existing implementation candidate for Solution Architect review.
4. Identifying outstanding tests, unresolved requirements and any additional architectural or governance concerns.

Do not use this authorisation to introduce further implementation scope or retrospectively represent the sequencing breach as compliant.

Preserve the original evidence and provenance. Do not reconstruct missing approvals or timestamps.

The existing Software HCRL `software-0.0.1/001` remains pending.

**No software acceptance is granted. No Git staging, commit, merge, tag or push is authorised.**
````

[review]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[backlog]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[draft]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[plan]: ../../../../../../testing/plans/logging-test-plan.md
[architecture]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md
[foundation]: ../../../../../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[praxis]: ../../../../../../governance/software-development-praxis.md
[guide]: ../../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[entry-condition]: unresolved-bl-0012-junie-guardrails-entry-task.md


## Governance reconciliation addendum

The [Solution Architect closure instruction](20261210T085224.207Z-bl-0012-dr8-governance-reconciliation-closure-task.md) accepts the bounded factual reconciliation. The [retained Junie interaction extract](../../after/bl-0012-dr8-junie-interaction-extract.json)
records the combined implementation issue at `2026-12-09T09:08:21.204Z`
(J1 record 2). The first continuation entered at `2026-12-09T20:07:30.742Z`
(J1 4344). The intervening response at `2026-12-09T23:15:33.716Z` (J1 11643)
repeated the earlier Themis authority. The two retained qualified-continuation
blocks correspond to the one identifiable qualifying response at
`2026-12-09T23:16:14.110Z` (J1 11664).

Junie claimed completion before implementation and later withdrew the claim.
The file views establish access to selected sources. Full coverage, understanding
and the exact later completion event remain unestablished. The earlier
UNRESOLVED annotations, continuation wording and filename are preserved.
The separately issued guardrail follow-up time remains unresolved. See the [Provenance Correction Record](../../after/bl-0012-dr8-provenance-correction-record.md).
