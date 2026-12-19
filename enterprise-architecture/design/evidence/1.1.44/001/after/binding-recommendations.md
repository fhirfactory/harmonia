<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio · Decisions needed for the DR-2 and DR-3 bindings

**Architecture 1.1.44/001 · Stage A investigation · proposals for adjudication**

The Solution Architect [confirmed the summary][task]. All six dispositions
stand. Only the following bindings remain open. The [pending HCRL][hcrl]
records decisions. Nothing here assigns a code, Topic, privilege or release.

## DR-2 · Native R5 semantics

### Event and payload coding

**Recommendation.** Govern two separate meanings through Calliope. Use one
stable event concept for Kleio capturing point-in-time information and one
detail concept for the exact captured Content bytes. These descriptions specify
meaning only. Keep the event concept identical for inline and reference-only
storage. Do not encode a clinical operation, database insert, transport action,
priority or reference strategy as the capture event.

| Native location | Recommended binding and checks |
| --- | --- |
| AuditEvent.code | Require a governed Coding for the act of capture. Keep subject action and outcome in their own protected evidence. A successful capture of a denied act must not imply the act succeeded. |
| AuditEvent.entity.detail.type | Require the distinct payload-meaning Coding on exactly one payload detail for locally retained Content. Identify by governed coding and entity association. Preserve original positions and other details. Reject ambiguous or missing payload bindings. |
| AuditEvent.entity.detail.value[x] | Use base64Binary for that detail. Emit valueBase64Binary on JSON serialisation. Verify the payload-only checksum against the decoded bytes. Omit the entire payload detail on the reference-only path. Never emit a detail without its required value. |

**Decision needed.** Adopt these two meanings and designate their governed
Coding.system, code and version policy. Prefer an exact existing entry where
one is demonstrated. Otherwise authorise a bounded Calliope vocabulary
allocation for those meanings. Pin the terminology edition and retain each
system, code and version used at capture. No equivalent governed pair was
established. Do not substitute DICOM 110100, the generic object operation,
a REST create interaction, a MIME type or a Base64 encoding label.
R5 uses example bindings for both CodeableConcepts. This permits appropriate
vocabulary selection but establishes no particular Harmonia coding.

### Actor, observer and clock

**Recommendation.** Map the event as capture by the originating component.
Make the original detecting actor the observer. The [Agent contract][kleio]
assigns capture to the Agent at the source and durable establishment to Central.
R5 describes the observer as the source detecting the event. Increment 1 uses
the last route component as observer. Route position alone cannot establish detection.

| Field | Proposed fact source |
| --- | --- |
| agent.who | Represent the authenticated participating software instance by a logical Device reference using its existing full component-instance identity. Preserve case-sensitive solution name, complete versioned component Topic and UUID. Verify the instance independently. A transport hop alone does not qualify. |
| source.observer | Use the same Device reference when the source Agent actually detected the capture. If a different actor detected it, require explicit protected attribution to that actor. Never default to the last writer or journal importer. Withhold confirmation when the required observer cannot be established. |
| Other participants | Include an audited person as an agent only for verified participation in capture. Preserve the actor in the underlying activity separately when applicable. Leave requestor absent when initiation is unknown. Keep Kleio capture authority, establishing instance and route in protected Context. |
| occurredDateTime | Map the original Agent timeCaptured to the point-in-time capture. Keep the underlying subject time separately, including where unknown. Do not manufacture an interval. |
| recorded | Use the database-sourced instant at which Central first records the authoritative native event in the successful establishment transaction. Bind it to timePersisted under that definition. A database clock sample is not proof of commit. A rolled-back attempt supplies no established time. |

Use the accepted [component reference][instance] value without truncation.
Use Reference.identifier for a logical reference when there is no actual
resource URL. Do not invent a Device endpoint or identifier namespace.
Treat the Device mapping as a proposed representation of the software actor,
without requiring a new registry. Preserve original precision in Context and
define round-trip precision in engineering. A successful exact retry returns
the original event and times. For [journal import][journal], preserve original
observer, actor, occurrence and capture facts. Record later establishment and
import separately. Do not infer causality from clock order.

**Decision needed.** Accept the detector-based observer and these field
meanings, including the proposed Device representation. This would change
the engineering candidate's observer convention. No change to accepted
capture ownership, authority or the six Agent overloads is required.

### Reference-only evidence

**Recommendation.** Use entity.what with a version-specific reference when
the source actually supplies an immutable, governed FHIR history reference.
Otherwise point to an immutable, protected evidence record owned by Kleio
using a logical Reference.identifier. Prefer the existing linked Parameters
representation where it faithfully carries the evidence. Require a real,
recoverable binding. A relative Parameters path alone supplies no such proof.
Do not construct a FHIR history URL from an IU Managed Revision.

Keep the stable event and evidence identities, authoritative source, exact
source identifier, IU UUID and Managed Revision where applicable, native
version where present, temporal context, provenance, representation metadata,
markings and payload digest bound together. Verify authorised retrieval and
actual bytes at capture. Require a demonstrated guarantee covering retention,
non-replacement and governed retrieval for the entire obligation. Preserve
evidence of that guarantee. Recheck authorisation, revision and integrity
on retrieval. No current-version substitution or hidden availability dependency
on Mneme or Mnemosyne is acceptable.

If that guarantee is absent but the necessary verified bytes are available,
retain them once under Kleio authority. Otherwise withhold confirmation.
Distinguish loss of access after establishment from a new capture failure.
Keep history immutable and report unresolved evidence integrity or availability.

**Decision needed.** Accept the native-reference and protected-evidence
alternatives with this admission rule. Physical schema and resolver mechanics
remain engineering within the accepted boundaries.

## DR-3 · Compartment assignment and protection

### Vocabulary and native labels

**Recommendation.** Use the existing [Calliope Information.Compartments
ValueSet][calliope] for both accepted membership meanings. Use concrete,
version-qualified requirement Topics in the parcel. Keep separate
Information.Classification and source markings. Calliope-Models defines
the structure, Calliope-DataSets governs release-bounded contents and Themis
binds policy to those contents. Retain exact entry versions for replay even
where [Topic runtime identity][topic] ignores version. Keep TopicMasks on
the policy side.

**Decision needed.** Identify or authorise allocation of the two complete
canonical Topic paths and entry versions for AuditCompartment and
AssuranceCompartment. No such released entries were found in the reviewed
sources. The [software-0.0.2 dictionary input][dict] has 15 Topics and 30
infrastructure operations. Its Confidential requirement is explicitly a
synthetic example. The conceptual [ServiceAssurance Topic][service] concerns
healthcare service provision. Neither supplies a compartment binding.
No production privilege follows from adding vocabulary.

For the native event, recommend the following distinction.

* Put governed labels for the **whole AuditEvent** in AuditEvent.meta.security
  where an exact mapping exists. R5 uses an extensible binding. Use applicable
  standard concepts when available. The inspected direct children of v3 COMPT
  supplied no exact Audit or Assurance member. Do not equate records management
  with audit or use a confidentiality level to imply compartment membership.
* Use entity.securityLabel for applicable security labels of the identified
  entity. Preserve original native labels on the corresponding source entity.
  When entity.what denotes supporting evidence, do not misattribute the
  underlying source's labels to that evidence. Keep full source restrictions
  separately bound in Context.
* Retain authoritative requirements in protected Context regardless of label
  projection. Missing or unknown translation never relaxes them. Never put
  credentials, security context or ungoverned Topic strings into a Coding.

**Decision needed.** For these two internal compartments, recommend a governed
one-to-one mapping to approved local security Codings if no applicable standard
concept exists. Reuse approved underlying compartment codings where available.
Require the exact mapping and version policy before dependent implementation.
Do not infer a system URI from a Topic. Block disclosure that requires a
translation which cannot be made faithfully. This internal mapping supplies
no external publication authority.

### Assignment and verification policy

**Recommendation.** Apply a deterministic rule at capture, with separate
policy authority, assignment and enforcement. The [Themis contract][themis]
distinguishes effective attributes from persistent assignment. The
[IU metadata contract][iu] reserves Krites decisions about changes to IU
metadata. Creating a parcel must not modify its source IU.

| Responsibility | Proposed rule |
| --- | --- |
| Authority | Themis governs permission to assign under the applicable approved policy. The host supplies the authenticated operation and producer, verified exact IU revision or trusted IU-less facts. Calliope supplies vocabulary without deciding access. |
| Trusted assigner | The originating Kleio Audit Agent constructs and binds the immutable markings before dispatch. The caller cannot supply its own grant. Satellite preserves the protected assertion without adding or dropping markings. |
| Trigger | Always require Audit membership. Add Assurance only when a governed capture rule for the verified operation and evidence purpose requires assurance use and Themis authorises it. Neither MANDATORY priority, membership, a later read request nor Dokimasia interest triggers assignment. |
| Persistence | Central independently verifies origin, policy basis, required set, full versions, source markings and original assertion before atomic establishment. Preserve the applicable assignment basis in protected Context. Withhold confirmation on missing, substituted, conflicting or unverifiable requirements. |
| Later use | Independently authorise resend, reconciliation, import, metadata, Value, reference, indexing and disclosure as applicable. Recheck current operation authority without rewriting historical markings. [Dokimasia][dok] retains independent assessment responsibility. |

**Decision needed.** Accept the Agent as initial assigner and Central as
independent verifier. For essential journal import, recommend Central perform
the initial parcel assignment only where no bound parcel exists and protected
original facts establish the applicable requirements. Keep import authorisation
and persistence verification distinct. If attribution or the applicable
assignment basis cannot be verified, preserve the occurrence unconfirmed for
reconciliation. Never reconstruct missing facts from today's defaults.

Accept a positive, release-governed designation of assurance purpose as the
trigger. No specific producer operation was established as requiring dual
membership in the inspected vocabulary. Require explicit policy registration
for such operations. A verified rule indicating no assurance requirement
permits Audit-only membership. An unknown requirement or denied required
assignment cannot be downgraded to Audit-only.

Evaluate **all** applicable parcel and source restrictions. For each Themis
request item require one complete concern covering every effective requirement,
with a complete granting privilege in that item. Do not combine fragments
across items. Require PERMIT for every member of a grouped request. Preserve
DENY versus INDETERMINATE. When reconciling an uncertain write, determine the
authoritative outcome without blindly retrying or treating changed policy
as permission to relabel or duplicate evidence.

## Evidence and review boundary

[Source checks](binding-source-checks.json) record the R5 definitions,
value-set composition, package digests, compartment candidates and repository
search scope. Sources include [FHIR R5 AuditEvent][r5], [Meta][meta],
[Reference][ref], the local HL7 R5 core 5.0.0 and terminology 5.1.0 packages,
[1.1.43 DR-3][capture], [1.1.29 DR-6][authority], [representation][representation]
and [longitudinal evidence][history]. Package coverage does not establish
absence from every external terminology. The [mapper][mapper] and [store][store]
are engineering observations. AX-03, AX-06–08, AX-14, AX-15 and AX-17 require
native fidelity, attributable authority, separate outcomes and explicit gaps.

No reconsideration of the six dispositions is requested. Concrete literals
still require controlled entries and explicit acceptance. A decision to allocate
is distinct from accepting the resulting entries. Once all bindings are
resolved, consolidate the remaining incorporation and release authorisations
in one closure request. No closure, Stage B or implementation authority is sought here.

[task]: ../before/ai-agent-tasks/20261219T083103Z-summary-confirmation-and-binding-investigation.md
[hcrl]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md
[calliope]: ../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#authorisation-nomenclature
[themis]: ../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[journal]: ../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#themis-kleio-reconciliation
[kleio]: ../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time
[history]: ../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#audit-history-and-evidence
[iu]: ../../../../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md
[representation]: ../../../../../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md
[service]: ../../../../../continuum/application/data-object/topic/07a1f83c9b4e462eaef1595c2a50d560.md
[dok]: ../../../../../continuum/application/application-component/d739c75dffe2453081735710b285f03b.md
[topic]: ../../../../register/1.1.28/hcrl-1.1.28-001.complete.md
[capture]: ../../../../register/1.1.43/hcrl-1.1.43-001.complete.md#dr-3
[authority]: ../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6
[dict]: ../../../../../../themis/themis-api/src/main/resources/net/fhirfactory/harmonia/themis/api/vocabulary/themis-foundation-vocabulary.json
[instance]: ../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/SoftwareComponentInstanceReference.java
[mapper]: ../../../../../../kleio/kleio-fhir/src/main/java/net/fhirfactory/harmonia/kleio/fhir/AuditEventMapper.java
[store]: ../../../../../../kleio/kleio-persistence/src/main/java/net/fhirfactory/harmonia/kleio/persistence/PostgreSqlAuditEventStore.java
[r5]: https://hl7.org/fhir/R5/auditevent-definitions.html
[meta]: https://hl7.org/fhir/R5/resource-definitions.html#Meta.security
[ref]: https://hl7.org/fhir/R5/references-definitions.html#Reference.identifier
