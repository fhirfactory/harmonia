<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio governed operations and exceptional mandatory audit capture

**DRP 1 · Draft 000.001 · 20 December 2026 · Codex for Mark Hunter, Solution Architect**

Proposed against Architecture 1.1.45. [Record decisions here](../review/1.1.46/hcrl-1.1.46-001.pending.md#dr-1).
No operational exception or dictionary entry is currently authorised by this draft.

## 1. Feature realisation

### 1.1 Existing capabilities

[Near-Source Audit Capture](../../continuum/strategy/capability/feature/b96904bac40249feb401bf5d5fcda7e9.md)
realises Governed Audit Event Availability within Audit and Provenance Reporting.
Operational Observability, Assurance and Resilience supports accountable clinical
activity and security administration even when the attempted act is denied.
Controlled Service Recovery supplies operational evidence. Identity, Trust and
Information Protection supplies authority. Neither takes custody of Kleio history.

### 1.2 Requirements proposed for explicit adoption

* Every independent request has a known function, purpose, recipient where
  applicable, enforceable scope and authoritative source for each required fact.
  Each provider can withhold its own effect.
* Mandatory capture can record an independently established obligation during
  verified loss of adjudication. Creating immutable evidence cannot grant access,
  legitimise the subject act or clear an operational cause.
* One occurrence can yield at most one authoritative assertion. Recovery preserves
  original attribution, binding and uncertainty. [Audit noninterference](../../continuum/motivation/requirement/assurance-requirement/ccea3a4dbd494cbe99c525ff2e87db26.md)
  also precludes replaying the subject mutation to obtain its audit receipt.

### 1.3 Governing motivation

[AX-07](../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#kleio-mandatory-capture-authority)
governs authority. AX-10 requires partition behaviour, AX-14 distinguishes acts,
evidence and permission, AX-15 preserves uncertain outcomes, AX-17 reserves new
authority for decision and AX-18 limits Kybernetes to operational control.
Retain [unknown attribute denial](../../continuum/motivation/constraint/7ea0d91ed25848f4add672ddf08f42a2.md)
and [capture failure consequences](../../continuum/motivation/constraint/6c5d5f1d872642f2b7770248d4e1e1f4.md).

## 2. Proposal

Register the purpose independently requested by the caller. Bind each resulting
effect to that purpose. Adopt separate FORWARD contexts for live submission,
authorised resend and protected Themis import. Preserve distinct provider checks
for internal establishment, matching and response. Approve a tightly bounded
means of exercising intrinsic mandatory authority during confirmed loss of
Themis. Apply it across producers with a demonstrable obligation. Retain separate
Themis permission for import even during recovery.

## 3. Design context

[1.1.43 DR-2 and DR-4](../register/1.1.43/hcrl-1.1.43-001.complete.md#dr-2)
require separation where rights differ. [1.1.29 DR-6](../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6)
requires explicit function correspondence. [1.1.44](../register/1.1.44/hcrl-1.1.44-001.complete.md)
fixes native bindings. [Software DR-1](../review/software-0.0.3/hcrl-software-0.0.3-001.pending.md#dr-1)
proposed CHANGE for establishment/import and ACCESS for confirmation/reconciliation.
Those proposals inferred functions from persistence and information flow. A lost
reply illustrates the problem. The producer resends the same assertion, Central
matches it, then returns the prior outcome. Nobody requested historical content.

A different problem arises if Themis itself fails. Existing AX-07 grants intrinsic
authority within security policy and explicitly excludes a policy exception.
Neither a new UUID nor a failed call supplies authorisation. Today no general
outage rule permits bypassing a required check. The following text needs explicit
adjudication including its interaction with normal enforcement under Invariant 6.

## 4. Architectural definition

### 4.1 Proposed release correspondence

The table proposes exact purpose contexts under the prefix `kleio.` and distinct
target concepts for the release dictionary. Each purpose check is IU-less
(informationUnitRequired false). It uses authenticated invocation facts and
no caller-supplied IU markings. Generate and validate the missing FORWARD term,
concepts and registrations under release governance. Register before use with
the local Agent and enforcing providers. No general audit Role.

| Context suffix | Purpose concept | Function | Question and enforcing boundary |
| --- | --- | --- | --- |
| submit | AuditSubmission | FORWARD | May this authenticated producer convey this assertion to this Kleio destination for this capture rule? Agent before release and Central before acceptance. |
| resend | AuditResend | FORWARD | May this origin repeat that exact submission now? Require original binding, current permission and unchanged destination scope. |
| journal.import | EssentialJournalEvidence | FORWARD | May this authorised Themis custodian convey this protected essential occurrence? Check separately on every import including repeats. Live permission is insufficient. |
| status, only if separately exposed | AuditOutcome | ACCESS | May this bound requester obtain the minimal outcome for this occurrence? No unrestricted existence oracle. |
| history.metadata | AuditMetadata | ACCESS | May the requester select the permitted metadata under trusted record restrictions? |
| history.digest | AuditDigest | ACCESS | May this requester inspect the digest under all applicable restrictions? No inference from metadata access. |
| history.value | AuditValue | ACCESS | May the requester retrieve the protected content under all source restrictions? |
| history.reference | AuditReference | ACCESS | May the requester obtain the reference? Resolution requires the owning provider's independent permission. |
| history.disclose | AuditDisclosure | FORWARD | May the selected evidence be conveyed to this recipient for this purpose? Require independently permitted selection and projection. |

**Required companion decision for IU facts.** For every applicable row, bind
a second registered context per permitted source concept and function, with
informationUnitRequired true. Its target is the actual versioned IU concept,
never the purpose concept above. Use ACCESS for protected reads and FORWARD for
conveyance. Verify the exact reference and trusted requirements. Where several
sources are implicated require all applicable decisions. Bind the checks to
the same operation, recipient, actor in the relevant capacity, evidence and
policy basis. Require all before effect, withhold on change and repeat at
provider and retry. The host determines applicability from the governed rule.
A caller cannot choose the IU-less path. For genuinely IU-less observations,
verify the full protected classification independently at the provider.

Context IDs alone cannot separate privileges in the current evaluator.
Require distinct purpose concepts and proof against broad grants. Do not
combine unlike facts under a registry entry with one fixed expected concept.
These linked checks do not grant the audited subject permission or defeat
Kleio intrinsic authority. The exceptional path below has its own strict
preconditions for any otherwise required contemporaneous capture decision.

Independent indexing or rebuild work must obtain its own scoped source
permissions, including digest, and authority over the derived target.
No such administrative operation is introduced here. Do not confer those
rights through capture or retrieval. Keep independent, non-recursive access
history for reads and disclosures and preserve restrictions on every projection.

A client reading its permitted projection requires ACCESS. Additional onward
conveyance requires FORWARD. A separately initiated status enquiry remains
conditional on an actual contract. Do not introduce one to support exact replay.

Filtering is a governed local decision after obligation determination. Satellite
dispatch preserves purpose and attribution. Recheck on dequeue and retry.
Central independently checks establishment policy before insert, verifies exact
match before recognising a duplicate and checks recipient and response authority
before releasing a correlated confirmation. Any of these checks can fail separately.
Withholding the response leaves earlier durable effects intact and the caller
unconfirmed. On exact replay return the original protected evidence to the verified
origin within the scoped response contract, including original route and times.
Check each protected field before release. If the required response cannot
be released safely, withhold it. Independent requests for stored content
require appropriate read/disclosure rights. Internal
comparison, insert and response acquire no standalone ACCESS or CHANGE grant.
Themis eligibility and Kybernetes clearance remain distinct operations.

### 4.2 Trusted facts

| Fact | Authoritative source and verification |
| --- | --- |
| Operation, obligation, purpose and destination | Governed release rule at the authenticated host invocation point, verified independently against allowed producer, deployment, operation and recipient at Central. A known negative obligation is required for optional filtering. |
| Subject, detector, origin, relay and acting service | Established Themis context where applicable, provider-verified deployment identities and protected end-to-end source evidence. Preserve a legitimate absent subject. A relay identity cannot replace origin. |
| IU and restrictions | Owning authoritative revision provider through governed access supplies IU identity, exact managed revision, applicable native version, markings and provenance. Check supplied bytes or pinned historical resolution and checksum. No substitution of latest revision. |
| IU-less facts | Registered system operation and host-controlled observation supply attributable event, time, location when required, outcome and security requirements. Cross-check with the trusted provider for that operation. |
| Compartment and policy basis | Agent applies governed Audit membership before dispatch. Additional Assurance requires positive verified designation and Themis permission. Audit-only requires a known negative rule. Central verifies original basis, versions and complete source restrictions independently. |
| Journal, outcome and outage | Themis supplies protected original records. Kleio supplies verified durable outcome for exact assertion, operation and applicable revision. Kybernetes supplies scoped operational state alone. |

Validate grouped requests per item without pooling privileges. Preserve DENY,
INDETERMINATE, filtering, technical failure and uncertain commit. Reject absent,
conflicting, stale, downgraded or untrusted facts. Caller priority, parcel tags,
credentials without authority, membership and endpoint possession supply no grant.

### 4.3 Proposed AX-07 refinement

Retain the current intrinsic authority paragraphs. Qualify the existing exclusion
of policy exceptions and the general Themis enforcement rule with this narrow text.

> Only for a verified mandatory capture obligation, Kleio MAY establish a new
> immutable AuditEvent without contemporaneous Themis adjudication when
> Kybernetes positively establishes current unavailability of the required
> Themis function in the applicable scope. Kleio SHALL exercise its own
> intrinsic platform authority within an established security context and
> enforce the pre-established security policy for that circumstance. Themis
> retains policy ownership. No denial, revocation, missing required security
> fact or operational restriction may be overridden. This authority extends
> only to the necessary protected capture path and its minimal correlated
> outcome. It grants no permission for the audited act, optional submission,
> separate journal import, alteration, retrieval, onward disclosure, release
> of a revision or restoration of processing. Without sufficient evidence
> mandatory progression SHALL remain withheld.

This is a proposed relaxation of the requirement for a contemporaneous decision,
not a new decision engine. Preserve the existing independent bootstrap journal
paragraph. If the refinement is declined, retain ordinary enforcement and fail
closed when it cannot be satisfied.

### 4.4 Admission and exit

1. Prefer normal enforcement, including valid disconnected Satellite authority
   within [its existing bounds](../../continuum/motivation/constraint/5a6285eb1a1646e1badd693b8c175f01.md).
   A denial of the **subject act** can itself require evidence. A denial of
   **capture or conveyance** bars that path. Unknown decisions do not become permits.
2. Require a pre-established, protected Themis policy designation binding the
   eligible mandatory purpose, service identity, scope and independently
   verifiable requirements. No expired Passport or stale decision reuse. The same attempt cannot
   switch to exceptional authority after explicit denial. An ordinary
   retry needs current permission. Only an exact retry of an independently
   qualified mandatory assertion may reuse the exceptional path after all
   its conditions have been freshly verified.
   Where a required live fact cannot be established, withhold. An explicit
   MANDATORY delivery instruction alone never qualifies.
3. Require authenticated [Kybernetes authoritative state](../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md)
   for the affected deployment, function, target revision and current epoch,
   with qualified functional evidence across relevant providers, origin,
   observation time, expiry and no superseding restoration. A missing member,
   failed RPC, isolated participant, missing heartbeat or stale control plane
   cannot establish this fact. No inferred outage if Kybernetes itself cannot
   publish a trustworthy determination under its existing authority.
4. Verify independently at dispatch and Central's establishment boundary,
   including queued work. Respect essential processing permissions and every
   applicable hold or halt. Bound reliance by the earliest evidence, identity,
   policy and operational expiry under [DRP 2](DRP-Solution-wide-Temporal-Constraints-and-Timeout-Governance.Draft.000.001.md).
   On expiry, contradictory evidence, loss of scope or restoration, stop new
   exceptional use. Re-evaluate normally or withhold. Never extend the window
   by retry. A race after possible commit requires reconciliation.
5. Preserve the exceptional basis, scope, rule version, actor where applicable,
   evidence reference and outcome within protected attribution. Avoid recursive
   self-audit. Independently reconcile after restoration. A discrepancy requires
   investigation and, if justified, a new linked correction. Never retroactively
   turn an unverified attempt into success. Capture success alone cannot resume
   a held host.

### 4.5 Protected journal and replay

Themis uses its bounded, protected, append-only journal for essential bootstrap
and recovery, including recovery entered from OPERATIONAL under a qualifying
hold. It is unavailable as a general outage buffer. Custody alone provides no
release evidence. Where both services fail, preserve that existing restricted
route. On capacity, integrity or write failure withhold dependent progression.

Import when separately authorised. Check original occurrence UUID, component,
actor if applicable, context, recorded outcome, original event and capture times,
operation and revision. Preserve later import and database establishment times
separately. Verify original binding without reinterpretation. Only essential
import with **no prior binding**, verified protected original facts and specific
permission allows Central to make the initial assignment. A stripped, uncertain
or conflicting binding does not qualify. Unverifiable records remain in custody.

| Observation at Central | Required effect |
| --- | --- |
| No occurrence, verified facts | Atomically establish one immutable event and complete protected correspondence. Confirm only after verified durable commit. |
| Concurrent insert or replay after live capture | Re-read authoritative state. For the same exact assertion and original operation return the original result subject to response checks. Preserve first route and times. Import transport purpose must not masquerade as a different subject operation. |
| Same UUID with different evidence, authority basis or binding | Reject conflict, retain source for investigation, no replacement or second establishment. |
| Storage or response uncertain | Withhold confirmation. Reconcile by original identity, never repeat the underlying business act. |

Only Themis Central transitions the exact pending revision to eligible, atomically
and idempotently after verified evidence. Only Kybernetes clears each cause and
issues fresh permission after its own checks.

## 5. Explicitly not prescribed

No required new endpoint, separate persistence path, wire schema, token format,
PDP, administrative import API or generic privileged role. The release dictionary
and actual trusted-fact providers require governed implementation and evidence.

## 6. Evidence and rationale

The [review evidence](../evidence/1.1.46/001/after/inspection.md) distinguishes
current code from architecture. Separate import permits independent denial even
on a shared transport. A single submission context would have to prove the same
separation conditionally. A journal-only exception misses mandatory observations
of Themis loss and confuses custody with later import. Unrestricted insert-only
access still permits fabricated evidence and resource exhaustion.

## 7. Relationship to current architecture

Refine AX-07, the [Kleio contract](../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time),
[Themis authority](../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation)
and scoped Kybernetes evidence together. Preserve [immutability](../../continuum/motivation/constraint/21eb20cdc600411cb71fbfe2abce4dbe.md)
and [linked correction](../../continuum/motivation/requirement/ddaa9bff2b684af7a6ad18fe4f2da8ad.md).
Registration and denial tests must be reconciled with the accepted outcome
before reliance. No automatic change to earlier decisions.

## 8. Conformance expectations

* Exercise Kleio AUTH-0001.15–23 independently. For .17/.18/.20 withdraw
  provider establishment, response and comparison authority separately. Assert
  no insert, no confirmation after durable insert, and no positive match,
  respectively. Resolve .19 and REPLAY-0001.07–08 applicability if no standalone status
  exists. Preserve .02 original route and time verification through a bound
  receipt or authorised observation without general content disclosure.
  Preserve denial of resend with live submission permitted and vice versa.
* Cross valid local authority, expired authority, denied act, denied capture,
  optional priority escalation, unknown classification and missing binding with
  healthy, absent, stale, wrong-scope, contradicted and fresh confirmed outage.
  Prove restoration while queued, expiry during commit, loss of Kybernetes,
  explicit revocation and concurrent live/import races at the actual providers.
* Exercise both journal lifecycle entries, invalid attribution, full journal,
  absent versus stripped binding, conflicting replay, late receipt and restart.
  Inspect first committed bytes, labels, route, protected basis, one eligibility
  transition, retained source on failure and independently withheld host work.
  Require negative metadata, Value and disclosure checks with PHI-safe evidence.
* Apply the [cross-baseline plan](../evidence/1.1.46/001/after/inspection.md#impact).
  Local doubles cannot establish deployed outage, independent enforcement or HA.

## 9. Matters for review

Decide the proposed context split, cross-producer scope, minimal response and
separate import requirement independently. Confirm whether every eligible
producer can obtain trustworthy outage evidence without the failed function.
Until demonstrated, affected paths remain closed. See HCRL DR-1 through DR-3.

## 10. Continuum update if accepted

* **10.1 Motivation.** Refine AX-07 and constrain fail-closed application as in §4.
* **10.2 Strategy.** Trace Near-Source Audit Capture to Operational Passport
  Currency and Controlled Service Recovery without transferring authority.
* **10.3–10.4 Business.** Preserve the subject activity and its accountability.
  Distinguish journal custody, evidence establishment and eligibility.
* **10.5 Application information.** Relate the assertion to the verified
  purpose, original binding, scoped outage evidence and durable outcome.
* **10.6–10.7 Behaviour and components.** Assign capture to Kleio, policy
  and journal custody to Themis, operational evidence to Kybernetes.
* **10.8–10.9 Relationships and exclusions.** Trace each responsibility to
  the obligation and its enforcement point. No new component, topology,
  historical mutation, external publication or clinical authority.

## 11. Review decision

Pending Solution Architect disposition in the linked HCRL.

## 12. Post-decision actions

None authorised.

## Appendix A — Design provenance

[Task and follow-up](../evidence/1.1.46/001/before/ai-agent-tasks/UNRESOLVED-capture-and-timing.md).
The proposed scope and registration names are review choices. Conversation and
offline drafts supply no accepted authority.
