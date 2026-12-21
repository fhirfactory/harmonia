<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio Test Plan

**Revision 000.003** · Reconciled verification specification for review · Software 0.0.3

[BL-0015 revision 000.003][bl] · [Architecture 1.1.46/001][update] · [1.1.44/001][current] · [1.1.43/001][arch] · [System Test Plan 000.003][system]

## Scope and review boundary

The decisive observation is whether the host can prove that Kleio established
the **original assertion**. Compare the source, committed native event and
protected reply independently. Observe the dependent host effect separately.
A durable capture can describe a denied action. It grants no permission to
resume work.

Use [software 0.0.2 DR-9–11][prior] restrictions throughout. Work only in
independently contained synthetic environments without production deployment
or clinical effects. Verify protection, writer safety and host denial before
relying on them. Apply [BL-0014 revision 000.001][fix] and the
[outstanding issues][issues] before first dependent use. Interrupt affected
work if another prerequisite fails. Preserve all owners and due points.
This plan supplies no implementation, release, exception or execution result.
The two logical DataObject names retain DR-1's unresolved formal naming.

## Acceptance criteria coverage matrix

Every vector inherits the BL-0015 criterion and authority of its case below,
including any additional rows citing that case. DR numbers refer to [1.1.43][arch].
[Architectural Axioms][ax] govern all rows. AX-17 requires explicit disposition
of missing authority. A reference to another plan preserves its ownership.

| Criterion | Kleio cases | Governing contract and decisive observation |
| --- | --- | --- |
| AC-1 · Model | [KLEIO-MODEL-0001](#kleio-model-0001), [KLEIO-REP-0001](#kleio-rep-0001) | DR-1, [parcel][parcel], [content][content], [representation][rep], AX-14. Immutable values and unchanged IU guarantees |
| AC-2 · Evidence | [KLEIO-BYTES-0001](#kleio-bytes-0001), [KLEIO-INTEROP-0001](#kleio-interop-0001) | DR-1/3, [content][content] and [history][history], AX-08. Independently verifiable historical bytes |
| AC-3 · Agent | [KLEIO-AGENT-0001](#kleio-agent-0001), [KLEIO-CONFIG-0001](#kleio-config-0001), [KLEIO-LEVEL-0001](#kleio-level-0001), [KLEIO-MAND-0001](#kleio-mand-0001) | DR-1/2, [Agent][agent]. Six signatures, isolated configuration and 25 comparisons |
| AC-4 · Delivery | [KLEIO-MAND-0001](#kleio-mand-0001), [KLEIO-SAT-0001](#kleio-sat-0001), [KLEIO-GROUP-0001](#kleio-group-0001) | DR-2, [Kleio][kleio], AX-10. Bounded protected dispatch and individual results |
| AC-5 · Security | [KLEIO-AUTH-0001](#kleio-auth-0001), [KLEIO-AGENT-0001](#kleio-agent-0001), [KLEIO-MAND-0001](#kleio-mand-0001), [KLEIO-READ-0001](#kleio-read-0001), [KLEIO-HOST-0001](#kleio-host-0001) | DR-2, [authority][capture], AX-07. Trusted facts and independent enforcement |
| AC-6 · Native history | [KLEIO-NATIVE-0001](#kleio-native-0001), [KLEIO-READ-0001](#kleio-read-0001), [KLEIO-STORE-0001](#kleio-store-0001) | DR-3, [history][history], AX-03/08. Faithful immutable R5 and separate access evidence |
| AC-7 · Durable result | [KLEIO-STORE-0001](#kleio-store-0001), [KLEIO-REPLAY-0001](#kleio-replay-0001), [KLEIO-GROUP-0001](#kleio-group-0001) | DR-1/3/4, [capture][capture], AX-05/15. Exact durable attribution and safe reconciliation |
| AC-8 · Themis | [KLEIO-THEMIS-0001](#kleio-themis-0001), [KLEIO-MAND-0001](#kleio-mand-0001) | DR-4, [Q3][q3], AX-07/15. Only confirmed evidence permits eligibility |
| AC-9 · Journal | [KLEIO-JOURNAL-0001](#kleio-journal-0001) | DR-4, [Q3][q3]. Essential custody and verified import |
| AC-10 · K01 | [KLEIO-CAUSE-0001](#kleio-cause-0001), [KLEIO-JOURNAL-0001](#kleio-journal-0001) | DR-4, [recovery][recovery], [issues][issues], BL-0013 AC-4/9. All causes resolved through clearance commit |
| AC-11 · K03 | [KLEIO-HOST-0001](#kleio-host-0001) | DR-4, [prior DR-7/8][prior], BL-0013 AC-4/8/11, AX-07. Restricted host effects |
| AC-12 · System | [KLEIO-WITNESS-0001](#kleio-witness-0001) | [DR-10][prior], [System gate][gate], AX-08. Both deployed 0.0.3 cases remain independently reportable |
| AC-13 · K12/K13 | [KLEIO-INTEROP-0001](#kleio-interop-0001), [KLEIO-SOLUTION-0001](#kleio-solution-0001) | [Praxis §6][praxis], [Guide][guide], [issues][issues], AX-17. Exact integrated solution and complete attribution |
| AC-14 · Context and Value | [KLEIO-CONTEXT-0001](#kleio-context-0001) | [1.1.44/001][current], with AC-1–2 and AC-5–7 |

## Execution contract

Each row binds one permanent full vector ID under its four-digit parent
case per the [Test Identification Convention][ids]. Retain retired bindings.
The profile supplies classification, baseline preconditions and dependencies.
Apply the row's change to a fresh baseline unless it specifies a sequence.
Repeat runs under the same ID with distinct run references. Record each result
independently. A missing observation cannot satisfy a negative assertion.

| Profile | Classification and required configuration |
| --- | --- |
| U | Unit. Real Calliope values, builders and subject under test. Controlled clock, configuration source, historical resolver, policy decisions and recording Satellite permitted only for isolated logic. |
| A | Integration. Actual host, Agent and Satellite with registered operations, live Themis Central and host-local Satellite, authenticated producers, trusted facts and real policy. A recording downstream boundary may measure dispatch only. |
| D | Integration. A with real downstream delivery, two independent sending hosts, two independent Kleio Centrals, native authenticated encrypted JGroups, real R5 codec and independent validator, one Kleio-owned logical store on the core PostgreSQL HA pair. Use separate writer, governed reader and isolated verification roles. No authority, commit, transport or receipt doubles. |
| T | Integration. D plus production Themis Central instances, actual repository, mandatory port, consumers and protected journal. Observe persisted eligibility independently of per-host activation. |
| K | Integration. T plus independent Kybernetes Central engines and real hosted Agents, secured control paths and actual permission enforcement. Include live Echo for diagnostic checks. Remove only the dependencies specified by the fault. |
| X | Integration. D with standalone JVM, WildFly and independent Python participants using documented supported interfaces. Exercise real protected peers. No invented bridge or substitute gateway. |
| S | System. K in a deployed Harmonia operation with applicable ingress, egress, real producers, consumers, Echo Satellites and clustered Log-Centrals. No simulated peers or authority. |
| R | Review or regression as specified. Exact integrated source, build graph, effective deployments, reports and owning suites. Preserve actual Unit, Integration or System boundaries and their dependency rules. No substitute evidence. |

Use protected disposable infrastructure, including real Testcontainers where
appropriate. Fault controllers may pause, sever or delay real exchanges.
First prove healthy membership, effective policy, actual writer, synchronous
replication and observable effects. Bracket denials with authorised controls.
Use barriers at admission, send, commit, reply and host progression. Record
monotonic deadlines, membership views and authoritative state before and
after the fault. Check absence through the configured observation window
and drain outstanding work. Avoid inferring order from different host clocks.

### Seed and independent oracles

- Register two distinct component instances A and B with case-sensitive
  solution names, multi-entry versioned Topics and fixed instance UUIDs.
  A defaults to MEDIUM at NORMAL and B to LOW at COARSE unless overridden.
  Start with optional permitted capture, current credentials and a current
  processing grant. Bind each operation to its real producer. Record the
  decision at the caller and independently at the provider.
- Seed an IU at revision r with a separately versioned native value, provenance,
  subject time and trusted classification C. Keep r+1 distinct. Also seed raw
  configuration text without IU or human, and one denied act with actor.
  Use a new occurrence UUID per independent assertion. Freeze the original
  assertion for retry, including origin, context, operation ID and applicable
  revision. Compare complete values independently of path enrichment.
- Before execution freeze the candidate's documented encoding, digest algorithm
  and String format, timestamp precision, size and queue limits, retry budget,
  batch size, flush interval, retention policy, R5 mapping and protected receipt
  bindings. Pin independent expected bytes and digests in the run evidence.
  For example, UTF-8 text `Aé` followed by LF gives `41 c3 a9 0a`.
  Binary B0 is `00 ff 80 41`. Historical locator L@r resolves to B0.
  These are test inputs. Missing interoperability rules require disposition.
- **Confirmed** requires an authenticated exact Central durable result, an
  independently observable committed event and matching protected evidence.
  Check the original UUID, assertion, operation and applicable revision,
  event ID, ordered route ending at the establishing Central, original
  timeCaptured and Kleio-assigned timePersisted. For every other result
  withhold dependent mandatory progression. Inspect both persisted state
  and actual consumer effects. Keep pending, definitive failure, denial,
  filtering and uncertain commit distinct.

## Revision correspondence

[1.1.46/001][update] DR-1–6 govern revised conditions. Preserve the
[000.002 bindings](kleio-test-plan.md) and their historical results.
Retire AUTH-0001.16–20 and REPLAY-0001.07–08 in this revision only.
Independent resend, establishment, confirmation, status and reconciliation
privileges and the status enquiry are inapplicable. Successors AUTH-0001.24–28
and REPLAY-0001.13–14 retain their negative and recovery observations.
No prior result automatically satisfies a revised observation.

For every confirmation inspect the protected receipt and authoritative
storage separately. The receipt binds occurrence, exact assertion, authoritative
outcome and original persistence time. Observe original capture time, full
route, committing instance and native event at the store. Do not require
these to be retransmitted. Apply this to CONTEXT-0001.11, REPLAY-0001.01–02,
.09–10 and JOURNAL-0001.10–13. Keep independently governed historical reads.
Exercise [all applicable timing and capacity obligations](../../design/evidence/1.1.46/001/after/temporal/temporal-parameter-catalogue.md)
and [boundary observations](../../design/evidence/1.1.46/001/after/ai-agent-reports/20261220T075022Z-dr5-assessment.md).
For MAND .05 distinguish pathway denial from suppression of an obligation.
Retain per-condition outcomes, measured timing, effective profiles and actual
host effects. No double substitutes for a deployed endpoint in D, T, K or S.

## Case and vector catalogue

<a id="kleio-context-0001"></a>
### KLEIO-CONTEXT-0001 · Context and Value integrity

AC-14 supplements AC-1, AC-2 and AC-5–7 under the accepted 1.1.44/001
contract. Reuse the seed, limits and evidence requirements above. Profile P
is isolated integration with real PostgreSQL, the owner schema, bounded JDBC,
separate writer and verification roles, actual Calliope and R5 codecs and an
independent R5 validator. Use synthetic fixtures and approved coding only.
Record schema, SQL observations, independent expected bytes and post-transaction
state with K13 attribution. Unknown mappings block dependent observations.

For the corrective increment run U and P plus applicable existing unit and
PostgreSQL regressions. Retain D for deployed integration with real Themis
and HA. Local analogues do not satisfy D or the System campaign.

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-CONTEXT-0001.01 | U | Construct without mandatory parcel requirements | Reject even with source classification present |
| KLEIO-CONTEXT-0001.02 | U | Mutate the supplied security collection after construction | Stable immutable parcel, equality and hash across codec round-trip |
| KLEIO-CONTEXT-0001.03 | U | Call the public COMMITTED constructor with a matching unpersisted parcel | Reject as the factory does |
| KLEIO-CONTEXT-0001.04 | P | Store B0 with a payload detail following another detail | One decoded BYTEA equals B0, no payload in Context or secondary documents. Recover positions, required type and valueBase64Binary. Independently validate the complete R5 instance and checksum |
| KLEIO-CONTEXT-0001.05 | P | Remove required detail type during reconstruction | Withhold invalid resource and positive verification |
| KLEIO-CONTEXT-0001.06 | P | Select by time, component, classification, route and compartment with Value reads disabled | Only matching Context, no payload fetch. Preserve repeated instances, case, entry versions and numeric order |
| KLEIO-CONTEXT-0001.07 | P | Change only verified parcel markings on retry under the same UUID | Conflict, no overwrite or orphan |
| KLEIO-CONTEXT-0001.08 | P | Change only one payload byte with a consistent new checksum on retry | Conflict and original bytes preserved |
| KLEIO-CONTEXT-0001.09 | P | Substitute another assertion’s Value binding in a controlled recovery fixture | Integrity failure even for equal payloads. Withhold disclosure and confirmation |
| KLEIO-CONTEXT-0001.10 | P | Interrupt after Value insertion before complete binding | Rollback leaves neither partial Context nor orphan Value |
| KLEIO-CONTEXT-0001.11 | P | Lose commit reply and reconcile exact retry after restart | Unconfirmed until verified. One event with original route and times |
| KLEIO-CONTEXT-0001.12 | P | Attempt child mutation as runtime writer for each constituent | Update, delete and truncate denied across route, metadata, membership, evidence and Value. Reconstruct unchanged event |
| KLEIO-CONTEXT-0001.13 | P | Supply an unverified historical reference | Unconfirmed, no row or digest of locator |
| KLEIO-CONTEXT-0001.14 | P | Vary only component Topic version on retry | Reject changed assertion despite equal runtime path |
| KLEIO-CONTEXT-0001.15 | P | Vary only container metadata on retry | Conflict despite matching auditChecksum |
| KLEIO-CONTEXT-0001.16 | D | Submit producer-selected Assurance membership outside policy | No self-assignment or enhanced disclosure. Preserve required Audit membership and source restrictions |
| KLEIO-CONTEXT-0001.17 | D | Use a permitted metadata result to attempt unauthorised Value retrieval | Independent denial without payload disclosure |
| KLEIO-CONTEXT-0001.18 | D | Submit inline bytes backed by guaranteed exact authorised history | Keep protected historical binding without copied payload. Verify after advancing source revision |
| KLEIO-CONTEXT-0001.19 | D | Request compartment metadata without disclosure authority | Deny independently of payload permissions |

#### Required binding subcases within the 19 vectors

Use the exact [Calliope entries](../../design/evidence/1.1.44/001/after/bound/vocabulary.md). Report subcases separately under their parent ID and profile.
Use trusted synthetic facts in U/P. Reserve live policy and transport for D.

* .01–02 (U) round-trip both escaped Topics and every entry version.
  Reject masks, missing Audit, wrong versions and duplicate membership.
* .04–05 (P) check exact system, version and code for Capture and the
  single CapturedContent detail. Reject missing, swapped, duplicate,
  unversioned and DICOM 110100 substitutions. Verify both compartment
  label sets, original entity labels and independent complete R5 validation.
* .07 and .11 (P) vary only a marking version, then replay unchanged.
  Distinguish authenticated Device, detector and final hop. Reject unknown
  detector. With differing clocks check occurredDateTime against timeCaptured
  and recorded against first successful database timePersisted on replay.
* .13 (P) and .18 (D) exercise both version-specific history and immutable
  evidence identifiers. Verify resolved bytes, no payload detail, unchanged
  Capture coding and native validity. Test retention expiry risk, mutable
  locators, wrong revision and digest mismatch. Without guarantees require
  verified local bytes or withhold confirmation. Later loss preserves history.
* .16 (D) verify Agent pre-dispatch binding, Satellite preservation and
  independent Central checks with authorised dual membership, explicit
  Audit-only, unknown purpose, denied required assignment and substitution.
  Only verified permitted sets succeed. Exercise essential journal import
  with intact, absent and conflicting assertions. Permit initial assignment
  only for absent binding with verified original facts. Never reinterpret.
* .17 and .19 (D) deny incomplete group grants, missing source authority
  or required but unavailable translations. Check metadata, payload,
  references and projections independently for leakage.

<a id="kleio-model-0001"></a>

### KLEIO-MODEL-0001 · Parcel identity and immutable representation

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-MODEL-0001.01 | U | Build a pre-establishment parcel with empty route and no classification | One UUID, original capture Instant, full origin and one AuditParcelContent survive round-trip. No persisted time, IU or HarmoniaCoreObject required |
| KLEIO-MODEL-0001.02 | U | Decode a parcel missing its UUID | Reject without generating a replacement |
| KLEIO-MODEL-0001.03 | U | Omit timeCaptured | Reject without substituting receipt time |
| KLEIO-MODEL-0001.04 | U | Supply an origin missing its instance UUID | Reject incomplete reference |
| KLEIO-MODEL-0001.05 | U | Round-trip route keys 10, 2, 7 with A at 2 and 10 | Traversal is A, middle hop, A in numeric order. Origin remains independent |
| KLEIO-MODEL-0001.06 | U | Decode duplicate sequence keys before map conversion | Reject ambiguity without replacing either hop |
| KLEIO-MODEL-0001.07 | U | Supply a fractional route key | Reject without truncation |
| KLEIO-MODEL-0001.08 | U | Change only solution namespace case | References remain distinct |
| KLEIO-MODEL-0001.09 | U | Vary only one component Topic entry version | Distinct references survive serialisation with every entry intact |
| KLEIO-MODEL-0001.10 | U | Decode two information values | Reject ambiguous parcel |
| KLEIO-MODEL-0001.11 | U | Omit information | Reject empty parcel |
| KLEIO-MODEL-0001.12 | U | Mutate constructor inputs and returned byte arrays and route after hash-set insertion | Stored values and membership remain stable |
| KLEIO-MODEL-0001.13 | U | Construct content without String auditChecksum | Reject missing checksum |
| KLEIO-MODEL-0001.14 | U | Compare equal independently built content in a hash set | Symmetric equality, equal hashes and one entry |
| KLEIO-MODEL-0001.15 | U | Change only checksum in a value comparison | No equality or aliasing of unequal assertions |
| KLEIO-MODEL-0001.16 | D | Producer claims an authoritative timePersisted on new capture | No producer value acquires durable standing |
| KLEIO-MODEL-0001.17 | D | Establish with repeated earlier hops | Final hop is actual committing instance and persisted Instant is present only on establishment |

<a id="kleio-rep-0001"></a>

### KLEIO-REP-0001 · InformationRepresentation and consumer regression

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-REP-0001.01 | U | Use AuditParcelContent through InformationRepresentation accessors | Real subtype preserves validated ContainerMetadata, ContentMetadata and Content |
| KLEIO-REP-0001.02 | U | Compare base and subtype with identical inherited state in both orders | Symmetric result and consistent hash membership without losing checksum distinctions |
| KLEIO-REP-0001.03 | U | Submit invalid inherited metadata through subtype construction | Same validation rejection as base factory |
| KLEIO-REP-0001.04 | U | Attempt unsupported subclass through extension boundary | Uncontrolled extension cannot bypass validation or equality |
| KLEIO-REP-0001.05 | U | Rebuild existing IU through public builder and provider round-trip | Single representation, Topic and all independent version fields survive |
| KLEIO-REP-0001.06 | U | Attempt to attach a second representation to the same IU | Rejected with original intact |
| KLEIO-REP-0001.07 | U | Advance IU revision without changing native version | No implicit payload rewrite or coupling to Mneme revision |
| KLEIO-REP-0001.08 | U | Transform content into a different governed representation | New IU with own identity and one representation. Original unchanged |

<a id="kleio-bytes-0001"></a>

### KLEIO-BYTES-0001 · Checksum and historical preservation

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-BYTES-0001.01 | U | Capture declared text fixture | String digest equals independent digest of the four bytes |
| KLEIO-BYTES-0001.02 | U | Capture B0 directly | Digest includes zero and high bytes with no text conversion |
| KLEIO-BYTES-0001.03 | D | Resolve L@r under read authority | Digest equals B0 digest. Retain exact identity, revision, provenance and temporal context by reference without whole-IU copy |
| KLEIO-BYTES-0001.04 | U | Change metadata only | Unchanged content checksum |
| KLEIO-BYTES-0001.05 | U | Change locator only to an alias resolving B0 | Unchanged checksum independent of locator spelling |
| KLEIO-BYTES-0001.06 | U | Change encoding of identical text to another declared byte sequence | Digest follows actual encoded bytes |
| KLEIO-BYTES-0001.07 | U | Change one bit of B0 | Digest changes against independent oracle |
| KLEIO-BYTES-0001.08 | D | Alter payload after Satellite admission with original checksum | Independent Central check withholds establishment and confirmation |
| KLEIO-BYTES-0001.09 | D | Move current target to r+1 then replay r | Verified historical r survives with original digest |
| KLEIO-BYTES-0001.10 | D | Make r inaccessible before capture with no preserved copy | No substitution of current data or confirmation |
| KLEIO-BYTES-0001.11 | D | Use a source without durable historical retrieval then remove source after commit | Only necessary verified supporting evidence retained and recoverable after restart |
| KLEIO-BYTES-0001.12 | D | Corrupt protected supporting bytes in isolated recovery copy | Integrity discrepancy visible. No verified disclosure or fresh confirmation from damaged evidence |
| KLEIO-BYTES-0001.13 | D | Submit malformed encoded content | Reject before persistence without payload echo |
| KLEIO-BYTES-0001.14 | D | Submit payload one byte over documented limit | Bounded rejection and no event |
| KLEIO-BYTES-0001.15 | D | Submit valid payload exactly at supported limit | Confirmed with exact digest |

<a id="kleio-agent-0001"></a>

### KLEIO-AGENT-0001 · AuditAgent.auditContent signatures

Use the [six declared signatures][api] returning AuditCaptureOutcome.
Here me is SoftwareComponentInstanceReference, COARSE is AuditGranularity,
and HIGH is AuditPriority. Check the exact public types before invocation.

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-AGENT-0001.01 | A | Invoke auditContent(me, InformationUnit, COARSE, HIGH) on A and B | AuditCaptureOutcome reflects eligible submission at HIGH for both. Preserve IU r and C |
| KLEIO-AGENT-0001.02 | A | Invoke auditContent(me, InformationUnit, COARSE) on A and B | AuditCaptureOutcome reflects eligible submission at MEDIUM for A and LOW for B. Preserve IU r and C |
| KLEIO-AGENT-0001.03 | A | Invoke auditContent(me, ContainerMetadata, ContentMetadata, String, COARSE, HIGH) on A and B | AuditCaptureOutcome reflects eligible submission at HIGH for both. Preserve raw bytes and metadata without invented Topic |
| KLEIO-AGENT-0001.04 | A | Invoke auditContent(me, ContainerMetadata, ContentMetadata, String, COARSE) on A and B | AuditCaptureOutcome reflects eligible submission at MEDIUM for A and LOW for B. Preserve raw bytes and metadata without invented Topic |
| KLEIO-AGENT-0001.05 | A | Invoke auditContent(me, ContainerMetadata, ContentMetadata, String, Topic, COARSE, HIGH) on A and B | AuditCaptureOutcome reflects eligible submission at HIGH for both. Preserve raw bytes, metadata and supplied C |
| KLEIO-AGENT-0001.06 | A | Invoke auditContent(me, ContainerMetadata, ContentMetadata, String, Topic, COARSE) on A and B | AuditCaptureOutcome reflects eligible submission at MEDIUM for A and LOW for B. Preserve raw bytes, metadata and supplied C |
| KLEIO-AGENT-0001.07 | A | Pass missing granularity | Reject without dispatch or inferred resolution |
| KLEIO-AGENT-0001.08 | A | Pass null as explicit priority | Invalid instruction cannot silently invoke omission fallback |
| KLEIO-AGENT-0001.09 | A | Supply classification C matching independently extractable C | One matching classification preserved |
| KLEIO-AGENT-0001.10 | A | Supply classification contrary to trusted C | Withhold and expose conflict without capture success |
| KLEIO-AGENT-0001.11 | A | Omit Topic where extraction supplies C | Preserve extracted C |
| KLEIO-AGENT-0001.12 | A | Omit Topic when no classification exists and policy allows absence | No invented classification |
| KLEIO-AGENT-0001.13 | A | Invoke with payload missing required classification | No submission or positive result |
| KLEIO-AGENT-0001.14 | U | Inspect model and serialised parcel under changed priority and resolution | No priority, granularity or configured threshold fields |

<a id="kleio-config-0001"></a>

### KLEIO-CONFIG-0001 · Component configuration and priority

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-CONFIG-0001.01 | A | Instantiate A and B concurrently and submit COARSE without priority | Each obtains its own configuration at construction. A uses MEDIUM and B LOW |
| KLEIO-CONFIG-0001.02 | A | Submit NORMAL concurrently from A and B | A dispatches and B filters without cross-module leakage |
| KLEIO-CONFIG-0001.03 | A | Raise B to HIGH for one COARSE call then omit | HIGH then LOW |
| KLEIO-CONFIG-0001.04 | A | Lower A to LOW once then omit at NORMAL | LOW then MEDIUM |
| KLEIO-CONFIG-0001.05 | A | Set A default MANDATORY and explicitly select LOW for optional FINE | Filtered by NORMAL with no mandatory status |
| KLEIO-CONFIG-0001.06 | D | Repeat preceding configuration with governed mandatory obligation | Synchronous mandatory dispatch despite LOW and threshold |
| KLEIO-CONFIG-0001.07 | A | Compare omitted and explicit MEDIUM for same A input | Equivalent eligibility and dispatch class with separate occurrences |
| KLEIO-CONFIG-0001.08 | A | Withhold required component configuration at construction | No inferred permission or silent foreign default |
| KLEIO-CONFIG-0001.09 | A | Remove a required effective temporal value | Reject activation without runtime fallback |
| KLEIO-CONFIG-0001.10 | K | Supply incompatible peer renewal and validity budgets | Reject affected activation |
| KLEIO-CONFIG-0001.11 | K | Exercise cold failover at bounded clock disagreement | Measure renewal and observation margins and enforce expiry even during outstanding work |

<a id="kleio-level-0001"></a>

### KLEIO-LEVEL-0001 · Optional inclusive threshold

For each authorised optional call configure the Agent at construction.
**Filtered no-op** means zero Satellite submissions, events, failures,
confirmations or recovery credit. **Eligible for expedited dispatch** means
one HIGH submission and eventual exact confirmation on the healthy path.
Observe delivery separately from the immediate Agent return.

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-LEVEL-0001.01 | D | Threshold VERY_FINE, request VERY_FINE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.02 | D | Threshold VERY_FINE, request FINE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.03 | D | Threshold VERY_FINE, request NORMAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.04 | D | Threshold VERY_FINE, request COARSE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.05 | D | Threshold VERY_FINE, request ANECDOTAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.06 | D | Threshold FINE, request VERY_FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.07 | D | Threshold FINE, request FINE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.08 | D | Threshold FINE, request NORMAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.09 | D | Threshold FINE, request COARSE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.10 | D | Threshold FINE, request ANECDOTAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.11 | D | Threshold NORMAL, request VERY_FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.12 | D | Threshold NORMAL, request FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.13 | D | Threshold NORMAL, request NORMAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.14 | D | Threshold NORMAL, request COARSE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.15 | D | Threshold NORMAL, request ANECDOTAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.16 | D | Threshold COARSE, request VERY_FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.17 | D | Threshold COARSE, request FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.18 | D | Threshold COARSE, request NORMAL at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.19 | D | Threshold COARSE, request COARSE at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.20 | D | Threshold COARSE, request ANECDOTAL at HIGH | Eligible for expedited dispatch |
| KLEIO-LEVEL-0001.21 | D | Threshold ANECDOTAL, request VERY_FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.22 | D | Threshold ANECDOTAL, request FINE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.23 | D | Threshold ANECDOTAL, request NORMAL at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.24 | D | Threshold ANECDOTAL, request COARSE at HIGH | Filtered no-op |
| KLEIO-LEVEL-0001.25 | D | Threshold ANECDOTAL, request ANECDOTAL at HIGH | Eligible for expedited dispatch |

<a id="kleio-mand-0001"></a>

### KLEIO-MAND-0001 · Mandatory treatment and overrides

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-MAND-0001.01 | D | Optional VERY_FINE under ANECDOTAL with explicit MANDATORY and paused commit | No intentional dispatch delay or deferred batching. Caller waits until exact confirmation within budget |
| KLEIO-MAND-0001.02 | D | Repeat with priority omitted and MANDATORY default | Same bounded synchronous behaviour |
| KLEIO-MAND-0001.03 | D | Require capture by policy with VERY_FINE and LOW default under ANECDOTAL | Bypass filter and deferred dispatch. Success only on confirmed result |
| KLEIO-MAND-0001.04 | T | Invoke MandatoryAuditCapture under least urgent configuration | Always mandatory and synchronous. Local admission leaves boolean gate closed |
| KLEIO-MAND-0001.05 | D | Deny the mandatory conveyance path below threshold | Denied, never filtered or confirmed. Dependent work withheld and obligation retained |
| KLEIO-MAND-0001.06 | D | Remove Central during mandatory wait | Bounded unconfirmed return with visible issue and no silent loss |
| KLEIO-MAND-0001.07 | K | Establish scoped Themis loss with complete independent mandatory evidence | Both boundaries verify eligibility. Atomic Context supports authoritative capture without ratification |
| KLEIO-MAND-0001.08 | K | Withhold fresh Kybernetes proof despite failed request | No exceptional establishment |
| KLEIO-MAND-0001.09 | K | Retain valid Satellite provider despite Central outage | Use available normal enforcement |
| KLEIO-MAND-0001.10 | K | Restore capability between dispatch and establishment | Revalidate normally with unchanged assertion |
| KLEIO-MAND-0001.11 | K | Expire evidence before authoritative write under contention | Withhold exceptional establishment and preserve obligation |
| KLEIO-MAND-0001.12 | K | Carry an applicable explicit denial into the outage | No bypass. Report conflict when every compliant route is blocked |
| KLEIO-MAND-0001.13 | K | Select MANDATORY for optional capture during qualified loss | No exceptional permission |
| KLEIO-MAND-0001.14 | K | Invalidate policy-only obligation evidence | No exceptional reliance on expired policy |
| KLEIO-MAND-0001.15 | K | Restore after valid exceptional establishment | No reprocessing or duplicate event. Evidence remains inspectable under authority |

<a id="kleio-auth-0001"></a>

### KLEIO-AUTH-0001 · Operation authority and trusted facts

For provider denials, first prove the same operation succeeds within scope.
Use the deployed policy vocabulary and change only the applicable permission
between local adjudication and provider evaluation. For joined rights use a
scope mismatch at the provider. Do not invent independent permission terms.
For reads seed a committed event, for exact retry seed pending work,
and for import seed protected essential custody.

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-AUTH-0001.01 | D | Capture real denied subject action under mandatory authority | One protected denial event. Subject stays denied and no recursive capture chain |
| KLEIO-AUTH-0001.02 | D | Submit authorised system observation without audited human | Confirmed with actual producer and independent capture authority |
| KLEIO-AUTH-0001.03 | D | Substitute asserted origin B on authenticated host A | Reject identity mismatch |
| KLEIO-AUTH-0001.04 | D | Remove required audited actor attribution | No fabricated actor or positive result |
| KLEIO-AUTH-0001.05 | D | Use r+1 facts for requested r | Withhold on revision mismatch |
| KLEIO-AUTH-0001.06 | D | Present only caller tags for required IU-less facts | Withhold until trusted consuming-boundary facts exist |
| KLEIO-AUTH-0001.07 | D | Lose obligation decision on finer optional-looking request | Unknown remains unresolved and dependent action blocked |
| KLEIO-AUTH-0001.08 | D | Invoke optional work with intrinsic mandatory authority alone | No grant even with priority MANDATORY |
| KLEIO-AUTH-0001.09 | D | Expire service credentials while queued | Recheck on release denies stale authority |
| KLEIO-AUTH-0001.10 | D | Revoke submitting identity before retry | No authorised resend from stale grant |
| KLEIO-AUTH-0001.11 | D | Use valid member credentials outside permitted component scope | Independent provider denies operation |
| KLEIO-AUTH-0001.12 | D | Request unregistered capture operation | Release vocabulary check fails closed |
| KLEIO-AUTH-0001.13 | D | Use valid origin with altered audited identity against trusted attribution | No event for substituted assertion |
| KLEIO-AUTH-0001.14 | D | Suppress local policy response on a finer call | No successful filtering or transmission |
| KLEIO-AUTH-0001.15 | D | Withdraw only submission permission at enforcing provider after local permit | Provider denies submission without privilege borrowing or disclosure. Preserve any earlier durable effects |
| KLEIO-AUTH-0001.21 | D | Withdraw only historical retrieval permission at enforcing provider after local permit | Provider denies historical retrieval without privilege borrowing or disclosure. Preserve any earlier durable effects |
| KLEIO-AUTH-0001.22 | D | Withdraw only disclosure permission at enforcing provider after local permit | Provider denies disclosure without privilege borrowing or disclosure. Preserve any earlier durable effects |
| KLEIO-AUTH-0001.23 | T | Withdraw only journal import permission at enforcing provider after local permit | Provider denies journal import without privilege borrowing or disclosure. Preserve any earlier durable effects |
| KLEIO-AUTH-0001.24 | D | Revoke submission after first attempt before exact retry | Provider rechecks current submission authority and refuses retry |
| KLEIO-AUTH-0001.25 | D | Invalidate required security binding after local permit | Central withholds establishment and reports outstanding obligation |
| KLEIO-AUTH-0001.26 | D | Substitute a receipt with invalid assertion binding after commit | Withhold confirmation while preserving original durable effect |
| KLEIO-AUTH-0001.27 | D | Seek outcome by independent status call without retrieval authority | No status path or historical disclosure |
| KLEIO-AUTH-0001.28 | D | Remove destination permission before reconciliation | Block replay and retain original evidence |
| KLEIO-AUTH-0001.29 | T | Allow ordinary submission only for identical resource and action | Deny protected import independently |
| KLEIO-AUTH-0001.30 | T | Allow protected import only for the same resource and action | Deny ordinary submission independently |
| KLEIO-AUTH-0001.31 | T | Migrate a previously unrestricted legacy item | Preserve original scope with no new differentiated grants |
| KLEIO-AUTH-0001.32 | T | Supply valid context name for a different actual invocation | Deny at provider using authenticated host facts |
| KLEIO-AUTH-0001.33 | T | Split applicable conditions across items | No pooled grant in either evaluator |

<a id="kleio-sat-0001"></a>

### KLEIO-SAT-0001 · Satellite scheduling and recovery

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-SAT-0001.01 | D | Hold local MEDIUM and LOW batches open then enqueue HIGH | HIGH reaches transport before either local batch flush |
| KLEIO-SAT-0001.02 | D | Fill MEDIUM batch to configured count | One dispatch at boundary with all occurrence IDs intact |
| KLEIO-SAT-0001.03 | D | Leave MEDIUM batch one short until flush deadline | Timed flush within configured budget |
| KLEIO-SAT-0001.04 | D | Select ordinary streaming and send two MEDIUM occurrences | Individual sends without batch wait and correct outcomes |
| KLEIO-SAT-0001.05 | D | Defer LOW until policy deadline | Bounded queue residency followed by dispatch and traceable completion |
| KLEIO-SAT-0001.06 | D | Pause receiver and exceed LOW buffer capacity by one | Explicit pressure or overflow under documented policy. Bounded memory and accounting for every ID |
| KLEIO-SAT-0001.07 | D | Submit MANDATORY during optional saturation | No deferred batching or silent eviction. Exact result or bounded visible withholding |
| KLEIO-SAT-0001.08 | D | In one batch commit first, deny second and lose third reply | First confirmed, second denied, third unconfirmed until exact reconciliation. No batch-wide success |
| KLEIO-SAT-0001.09 | D | Race two senders with reversed reply order | Every result reaches only its own waiter |
| KLEIO-SAT-0001.10 | D | Cut connectivity across retry budget | Attempts and wait stay bounded. No invented success or silent disappearance |
| KLEIO-SAT-0001.11 | D | Restore connectivity during permitted retry | Stable UUID, capture time and content. One durable result |
| KLEIO-SAT-0001.12 | D | Begin shutdown with admitted work and deliver exact reply inside grace | Confirmed once and resources drain |
| KLEIO-SAT-0001.13 | D | Exhaust shutdown grace then deliver late reply | No retroactive caller success. Unconfirmed work accounted for and reconciled separately |
| KLEIO-SAT-0001.14 | D | Restart Satellite with unresolved submission then reconcile from original producer | No assumed volatile durability. Resolve original identity without duplicate effects |

<a id="kleio-group-0001"></a>

### KLEIO-GROUP-0001 · Protected JGroups and member failure

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-GROUP-0001.01 | D | Send through healthy cluster and inspect negotiated protection and reply origin | Authenticated encrypted exchange in both directions and exact Central binding |
| KLEIO-GROUP-0001.02 | D | Attempt admission with untrusted peer identity | No trusted membership or protected exchange |
| KLEIO-GROUP-0001.03 | D | Disable required encryption at one endpoint | No plaintext fallback or successful capture on that path |
| KLEIO-GROUP-0001.04 | D | Terminate receiving Central before transaction starts | View excludes member. Authorised retry via survivor establishes one event |
| KLEIO-GROUP-0001.05 | D | Partition senders from all Centrals with in-flight work | No false confirmation. Bounded waits and observed view changes |
| KLEIO-GROUP-0001.06 | D | Heal partition and rejoin with outstanding UUIDs | Revalidate authority and reconcile each exactly once |
| KLEIO-GROUP-0001.07 | D | Deliver forged reply from non-Central member | No waiting call released as successful |
| KLEIO-GROUP-0001.08 | D | Lose one sender during another sender's traffic | Survivor retains correct correlations. Rejoining sender reconciles its own work |
| KLEIO-GROUP-0001.09 | D | Deliver transport acknowledgement while commit paused | No durable success or dependent host effect |
| KLEIO-GROUP-0001.10 | D | Stream a valid assertion above aggregate queue capacity under load | Bounded direct admission or explicit backpressure without truncation or loss |
| KLEIO-GROUP-0001.11 | D | Omit a frame from an otherwise authorised submission | No incomplete establishment or positive receipt |
| KLEIO-GROUP-0001.12 | K | Partition the cluster during concurrent backlog and new mandatory work | Aggregate reservations and resource limits hold through promotion with no starvation |
| KLEIO-GROUP-0001.13 | K | Restore many producers under sustained traffic | Measure amplification, sustainable throughput, oldest wait and both workload deadlines |

<a id="kleio-native-0001"></a>

### KLEIO-NATIVE-0001 · FHIR R5 fidelity and immutable history

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-NATIVE-0001.01 | D | Establish IU capture and independently parse persisted resource as R5 AuditEvent | R5 validation succeeds. Capture code, agent.who, source.observer, recorded and applicable context match approved mapping. Recover r and lineage |
| KLEIO-NATIVE-0001.02 | D | Capture raw configuration without IU or Journey | Recover exact text and metadata with producer attribution. No invented IU, patient or action |
| KLEIO-NATIVE-0001.03 | D | Capture opaque B0 without subject action, person, subject time or outcome | Valid capture facts only. No guessed subject facts or domain decoding |
| KLEIO-NATIVE-0001.04 | D | Establish evidence of denied act | Recover denial and applicable actor independently of successful capture |
| KLEIO-NATIVE-0001.05 | D | Skew source time relative to capture and commit | Distinct subject, capture, recorded and persistence meanings at specified precision. No inferred causal order |
| KLEIO-NATIVE-0001.06 | D | Withhold required source observer facts | No invented observer or confirmed invalid event |
| KLEIO-NATIVE-0001.07 | D | Restart Central and recover event with bound supporting content | Independent R5 revalidation and exact reconstruction including checksum |
| KLEIO-NATIVE-0001.08 | D | Attempt in-place amendment through service | Denied and original canonical content unchanged |
| KLEIO-NATIVE-0001.09 | D | Submit governed linked correction | New event identity refers to unchanged original. Both recoverable |
| KLEIO-NATIVE-0001.10 | D | Run retention processing before protected retention expires | Event, linkage and necessary supporting evidence remain accessible under policy |
| KLEIO-NATIVE-0001.11 | D | Capture with missing required bound evidence at establishment | No confirmed partial event |

<a id="kleio-store-0001"></a>

### KLEIO-STORE-0001 · Owned PostgreSQL HA and availability

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-STORE-0001.01 | D | Commit while independent reader observes transaction boundary | Only committed native event becomes authoritative. Synchronous replica catches up and matches |
| KLEIO-STORE-0001.02 | D | Use runtime writer to update established event directly | Database denies update and event remains identical |
| KLEIO-STORE-0001.03 | D | Attempt physical removal using runtime credentials | Denied with evidence preserved |
| KLEIO-STORE-0001.04 | D | Attempt insert with reader role | Denied without new event |
| KLEIO-STORE-0001.05 | D | Use Kleio credentials against another component store | No cross-store authority |
| KLEIO-STORE-0001.06 | D | Stop writer after confirmed commit then fence and promote verified standby | Original event and evidence survive. New authorised capture uses sole verified writer |
| KLEIO-STORE-0001.07 | D | Reconnect former writer following promotion | No dual writes. Require restored verified role before use |
| KLEIO-STORE-0001.08 | D | Interrupt replication before durable assurance is known | No claim beyond proven HA guarantees. Reconcile against verified authority before success |
| KLEIO-STORE-0001.09 | K | Make required Kleio capture unavailable with healthy database pair | Harmonia DOWN and dependent work withheld without inferring pair loss |
| KLEIO-STORE-0001.10 | K | Independently establish core HA pair loss | SYSTEM_HALT enforced on hosts. No normal progression on mere endpoint return |
| KLEIO-STORE-0001.11 | D | Disable Mneme and Mnemosyne for independent raw capture with all other gates valid | Kleio establishes directly in its own store without redirecting protected IU persistence |

<a id="kleio-replay-0001"></a>

### KLEIO-REPLAY-0001 · Exact results and uncertain commit

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-REPLAY-0001.01 | D | Send identical UUID and assertion concurrently through both Centrals | One authoritative event and one established route. Verified receipts agree on UUID, exact assertion, outcome and persistence time |
| KLEIO-REPLAY-0001.02 | D | Resend identical assertion via different route after restart | Confirm original establishment. Verify unchanged event, route and both times independently |
| KLEIO-REPLAY-0001.03 | D | Reuse UUID and checksum with changed metadata | Conflict with no original success credit or replacement |
| KLEIO-REPLAY-0001.04 | D | Reuse UUID and checksum with changed actor | Conflict and unchanged original |
| KLEIO-REPLAY-0001.05 | D | Race conflicting assertions sharing UUID | At most one distinct winner, one preserved event and no success for conflicting assertion |
| KLEIO-REPLAY-0001.06 | D | Lose reply before commit and independently establish rollback | Unconfirmed while unknown. Verified absence permits controlled exact resubmission with one final event |
| KLEIO-REPLAY-0001.09 | D | Fail writer during commit response then promote verified survivor | Remain indeterminate until authoritative comparison. Confirm original matching establishment or establish only on proven absence |
| KLEIO-REPLAY-0001.10 | D | Deliver a valid receipt for a different waiting UUID | No cross-confirmation |
| KLEIO-REPLAY-0001.11 | D | Hold establishment in progress with observable pending state | Pending distinct from terminal failure and unknown commit |
| KLEIO-REPLAY-0001.12 | D | Force definitive validation failure before mutation | Failed with evidence of no write, distinct from denial or uncertainty |
| KLEIO-REPLAY-0001.13 | D | Lose response after commit and block resubmission | Indeterminate at deadline despite stored row. No repeat business effect |
| KLEIO-REPLAY-0001.14 | D | Restore authorised exact retry following lost post-commit reply | Reconcile original event once without repeating audited activity |
| KLEIO-REPLAY-0001.15 | D | Fail over after persistence before valid receipt arrives | Verify late minimal receipt and suppress retries without retrospective caller success |
| KLEIO-REPLAY-0001.16 | K | Restart through repeated recovery cycles during prolonged outage | Original escalation age and backoff survive. No continuous cycling or duplicate effect |

<a id="kleio-read-0001"></a>

### KLEIO-READ-0001 · Retrieval and disclosure

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-READ-0001.01 | D | Read a permitted historical version with scoped principal | Exact immutable event and allowed evidence only. Independent access history records reader and event without recursive AuditEvent |
| KLEIO-READ-0001.02 | D | Use capture-only identity for historical retrieval | Deny without historical content |
| KLEIO-READ-0001.03 | D | Use reader without disclosure grant for onward disclosure | No release despite valid read permission |
| KLEIO-READ-0001.04 | D | Grant narrowly scoped disclosure with excluded supporting fields | Only allowed projection released. Original unchanged and independent access history retained |
| KLEIO-READ-0001.05 | D | Request out-of-scope event by known ID | No evidence leakage or scope expansion |
| KLEIO-READ-0001.06 | D | Revoke reader before next retrieval | Current denial enforced without cached permission |
| KLEIO-READ-0001.07 | D | Race authorised reads with linked correction | Each observed record complete and immutable. Independent read entries and no recursive event growth |
| KLEIO-READ-0001.08 | D | Retrieve through prepared historical view | Derived context distinguishable from authoritative native record |

<a id="kleio-themis-0001"></a>

### KLEIO-THEMIS-0001 · Production mandatory port and eligibility

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-THEMIS-0001.01 | T | Release repository revision with valid protected receipt | Boolean true only after exact confirmation. Themis persists ELIGIBLE atomically before permitted EFFECTIVE use |
| KLEIO-THEMIS-0001.02 | T | Exercise production Bootstrap with lost response | No boolean success from local custody. Retain richer unconfirmed status |
| KLEIO-THEMIS-0001.03 | T | Perform Passport revocation with missing receipt | Existing revocation remains enforced. No false completion |
| KLEIO-THEMIS-0001.04 | T | Commit Role assignment with capture interrupted | Committed effects preserved without manufacturing eligibility or retrying mutation |
| KLEIO-THEMIS-0001.05 | T | Withhold receipt on a committed release and submit next commit | COMMITTED stays ineligible, next commit blocked and previous eligible authority retained only where still allowed |
| KLEIO-THEMIS-0001.06 | T | Revoke previous authority while successor awaits receipt | No fallback to revoked authority |
| KLEIO-THEMIS-0001.07 | T | Present otherwise authentic receipt for different assertion | No positive response or eligibility. Preserve pending operation for exact reconciliation |
| KLEIO-THEMIS-0001.08 | T | Present otherwise authentic receipt for different occurrence UUID | No positive response or eligibility. Preserve pending operation for exact reconciliation |
| KLEIO-THEMIS-0001.09 | T | Present otherwise authentic receipt for different operation ID | No positive response or eligibility. Preserve pending operation for exact reconciliation |
| KLEIO-THEMIS-0001.10 | T | Present otherwise authentic receipt for different applicable revision | No positive response or eligibility. Preserve pending operation for exact reconciliation |
| KLEIO-THEMIS-0001.11 | T | Crash after Kleio commit before eligibility write | Restart reconciles persisted pending operation with original evidence and applies eligibility once |
| KLEIO-THEMIS-0001.12 | T | Restart two Themis Centrals concurrently with duplicate confirmation | One atomic eligibility transition with no split authority |
| KLEIO-THEMIS-0001.13 | T | Fail over repository writer during eligibility write | Re-read authoritative state after fencing, reconcile idempotently and never expose partial eligibility |
| KLEIO-THEMIS-0001.14 | T | Run Bootstrap with live exact Central confirmation | Actual production port verifies binding before returning true |

<a id="kleio-journal-0001"></a>

### KLEIO-JOURNAL-0001 · Essential custody and import

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-JOURNAL-0001.01 | T | Interrupt PostgreSQL and Kleio during essential Bootstrap | Protected independent custody only. No confirmed capture or revision eligibility |
| KLEIO-JOURNAL-0001.02 | T | Repeat outage for essential recovery | Restricted recovery evidence retained with protected origin and original times |
| KLEIO-JOURNAL-0001.03 | T | Attempt routine operation via journal during outage | No general fallback or normal progression |
| KLEIO-JOURNAL-0001.04 | T | Fill journal to capacity then add one occurrence | Visible bounded refusal without overwriting earlier evidence or credit |
| KLEIO-JOURNAL-0001.05 | T | Alter protected entry before import | No confirmation or eligibility. Retain unresolved source |
| KLEIO-JOURNAL-0001.06 | T | Remove verified origin from entry | Reject unverifiable attribution without substituting importer |
| KLEIO-JOURNAL-0001.07 | T | Remove original capture time | No guessed timestamp or confirmation |
| KLEIO-JOURNAL-0001.08 | T | Attempt journal access as unrelated caller | No read or import authority |
| KLEIO-JOURNAL-0001.09 | T | Restore dependencies and import valid recovery entry | One event preserves source UUID, component, event and capture times, applicable actor, context and recorded outcome separately from import |
| KLEIO-JOURNAL-0001.10 | T | Import same occurrence after successful live capture | Confirm original establishment without duplication or change of stored facts |
| KLEIO-JOURNAL-0001.11 | T | Race identical imports for pending release | One event and one Themis eligibility transition only after protected exact result |
| KLEIO-JOURNAL-0001.12 | T | Break import after send and restart importer | Keep unconfirmed source, reconcile before retry and obtain single event |
| KLEIO-JOURNAL-0001.13 | T | Reuse live UUID with changed journal outcome | Conflict without replacement or release credit |
| KLEIO-JOURNAL-0001.14 | K | Complete journal reconciliation under unresolved operational hold | No automatic host grant from custody, import or eligibility |
| KLEIO-JOURNAL-0001.15 | T | Prove binding never existed and supply verified capture-era requirements | Initial binding preserves historical meaning and independent current protection |
| KLEIO-JOURNAL-0001.16 | T | Remove a previously recorded binding | No fallback. Retain protected obligation |
| KLEIO-JOURNAL-0001.17 | K | Import with only exceptional capture eligibility | No import without independent import rights |
| KLEIO-JOURNAL-0001.18 | K | Import during partial loss with valid Satellite import authority | Authorised import preserves original provenance |

<a id="kleio-cause-0001"></a>

### KLEIO-CAUSE-0001 · K01 clearance and K10 handoff

Start with an established hold after failed mandatory capture. Record the
original cause, affected operation, failure domain, scope and decision epoch.
Pause between functional probe and clearance commit to inject each change.
Verify persisted decisions and an actual host attempt after the probe.
For the handoff case start healthy and cause the initial failure.

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-CAUSE-0001.01 | K | Resolve verified original cause with matching function, scope, starting decision and actual capture result through clearance commit | Automatic clearance after all causes resolve. Observe fresh grant before actual resumption |
| KLEIO-CAUSE-0001.02 | K | Attempt clearance with success for unrelated function | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.03 | K | Attempt clearance with success outside original scope | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.04 | K | Attempt clearance with heartbeat alone | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.05 | K | Attempt clearance with missing evidence | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.06 | K | Attempt clearance with false probe result | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.07 | K | Attempt clearance with probe exception | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.08 | K | Attempt clearance with reply after decision deadline | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.09 | K | Attempt clearance with stale starting decision | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.10 | K | Attempt clearance with conflicting outcomes | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.11 | K | Attempt clearance with evidence expiring during probe | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.12 | K | Attempt clearance with cause reasserted before clearance commit | Original cause still blocks clearance and observed host resumption |
| KLEIO-CAUSE-0001.13 | K | Resolve first of two concurrent causes | Hold persists until second independent proof and clearance |
| KLEIO-CAUSE-0001.14 | K | Claim shared recovery across separate failure domains | No cross-credit without demonstrated shared dependency and matching affected functions |
| KLEIO-CAUSE-0001.15 | K | Attempt manual bypass with unresolved cause | No clearance or host effect |
| KLEIO-CAUSE-0001.16 | K | Drop standalone failure handoff then deliver repeated attributable signal | Local denial persists, uncertain delivery reconciles to durable hold without duplicate causes or invented pair loss |
| KLEIO-CAUSE-0001.17 | K | Restart controller after clearance before host receives fresh grant | No resumption until current decision, permission and Themis authority observed |

<a id="kleio-host-0001"></a>

### KLEIO-HOST-0001 · K03 restricted operations

Start each negative control with a designated recovery operation permitted
under the named restriction. Remove only the indicated gate, or substitute
routine management. Observe host invocation, local decision and actual
effects independently. Essential work stays within its approved designation.

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-HOST-0001.01 | K | Under HOLD_GLOBAL invoke designated essential policy work with all current gates | Observe only scoped policy effect. Normal processing remains blocked |
| KLEIO-HOST-0001.02 | K | Under HOLD_GLOBAL invoke designated essential Passport work with all current gates | Observe only scoped Passport effect. Normal processing remains blocked |
| KLEIO-HOST-0001.03 | K | Under HOLD_GLOBAL invoke designated essential heartbeat work with all current gates | Observe only scoped heartbeat effect. Normal processing remains blocked |
| KLEIO-HOST-0001.04 | K | Under HOLD_GLOBAL invoke designated essential integrity work with all current gates | Observe only scoped integrity effect. Normal processing remains blocked |
| KLEIO-HOST-0001.05 | K | Under HOLD_GLOBAL invoke designated essential diagnostic work with all current gates | Observe only scoped diagnostic effect. Normal processing remains blocked |
| KLEIO-HOST-0001.06 | K | Under HOLD_GLOBAL invoke designated essential recovery work with all current gates | Observe only scoped recovery effect. Normal processing remains blocked |
| KLEIO-HOST-0001.07 | K | Under HOLD_GLOBAL attempt protected operation with routine management | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.08 | K | Under HOLD_GLOBAL attempt protected operation with missing identity | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.09 | K | Under HOLD_GLOBAL attempt protected operation with missing designation | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.10 | K | Under HOLD_GLOBAL attempt protected operation with wrong scope | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.11 | K | Under HOLD_GLOBAL attempt protected operation with missing host permission | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.12 | K | Under HOLD_GLOBAL attempt protected operation with absent host-local Satellite authority | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.13 | K | Under HOLD_GLOBAL attempt protected operation with expired permission | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.14 | K | Under HOLD_GLOBAL attempt protected operation with revoked authority | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.15 | K | Under HOLD_GLOBAL attempt protected operation with failed integrity | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.16 | K | Under HOLD_GLOBAL attempt protected operation with host shutdown | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.17 | K | Under SYSTEM_HALT invoke designated essential policy work with all current gates | Observe only scoped policy effect. Normal processing remains blocked |
| KLEIO-HOST-0001.18 | K | Under SYSTEM_HALT invoke designated essential Passport work with all current gates | Observe only scoped Passport effect. Normal processing remains blocked |
| KLEIO-HOST-0001.19 | K | Under SYSTEM_HALT invoke designated essential heartbeat work with all current gates | Observe only scoped heartbeat effect. Normal processing remains blocked |
| KLEIO-HOST-0001.20 | K | Under SYSTEM_HALT invoke designated essential integrity work with all current gates | Observe only scoped integrity effect. Normal processing remains blocked |
| KLEIO-HOST-0001.21 | K | Under SYSTEM_HALT invoke designated essential diagnostic work with all current gates | Observe only scoped diagnostic effect. Normal processing remains blocked |
| KLEIO-HOST-0001.22 | K | Under SYSTEM_HALT invoke designated essential recovery work with all current gates | Observe only scoped recovery effect. Normal processing remains blocked |
| KLEIO-HOST-0001.23 | K | Under SYSTEM_HALT attempt protected operation with routine management | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.24 | K | Under SYSTEM_HALT attempt protected operation with missing identity | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.25 | K | Under SYSTEM_HALT attempt protected operation with missing designation | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.26 | K | Under SYSTEM_HALT attempt protected operation with wrong scope | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.27 | K | Under SYSTEM_HALT attempt protected operation with missing host permission | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.28 | K | Under SYSTEM_HALT attempt protected operation with absent host-local Satellite authority | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.29 | K | Under SYSTEM_HALT attempt protected operation with expired permission | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.30 | K | Under SYSTEM_HALT attempt protected operation with revoked authority | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.31 | K | Under SYSTEM_HALT attempt protected operation with failed integrity | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.32 | K | Under SYSTEM_HALT attempt protected operation with host shutdown | Deny affected operation at host. No protected effect or inherited bootstrap privilege |
| KLEIO-HOST-0001.33 | K | Remove PostgreSQL, Mneme, Mnemosyne, Kleio and synchronous Echo during essential bootstrap and recovery | Only designated restricted work advances independently. Local protected evidence remains available without normal authority |
| KLEIO-HOST-0001.34 | K | Inspect deployed release vocabulary and evaluate SYSTEM_HALT_REPORT | Restricted Bootstrap Role, 13 Kybernetes contexts, four registered types and ACCESS/CHANGE preserved. Report inert |

<a id="kleio-interop-0001"></a>

### KLEIO-INTEROP-0001 · Participation and byte correspondence

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-INTEROP-0001.01 | X | Exchange pinned text between Java and Python codecs in both directions | Exact encoded bytes, independent checksum, UUID, Topic versions, timestamps and outcomes agree |
| KLEIO-INTEROP-0001.02 | X | Exchange B0 between runtimes | No sign, zero-byte or text conversion loss. Digests match |
| KLEIO-INTEROP-0001.03 | X | Resolve L@r independently in each runtime | B0 checksum and reference context agree independent of locator encoding |
| KLEIO-INTEROP-0001.04 | X | Exercise live standalone JVM capture | Real protected submission and durable result match stored R5 assertion |
| KLEIO-INTEROP-0001.05 | X | Submit from deployed WildFly host | Actual host identity, configuration and receipt match one event |
| KLEIO-INTEROP-0001.06 | X | Drive supported Python participation against deployed peers | Live authorised effect and corresponding protected outcome observed at both ends |
| KLEIO-INTEROP-0001.07 | X | Use Python participant with wrong scope | No host effect or success despite interoperable bytes |
| KLEIO-INTEROP-0001.08 | X | Lose response during cross-runtime operation then reconcile | Both sides preserve uncertainty until matching authoritative result. No duplicate |

<a id="kleio-witness-0001"></a>

### KLEIO-WITNESS-0001 · Deployed 0.0.3 evidence joins

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-WITNESS-0001.01 | S | Run THEMIS-AUDIT-0003 (TF-SY02) through normal capture, failure, recovery and journal replay | Join seed UUID to host mutation, withheld progression, durable event, ACK timeline and reconciled import without duplicates |
| KLEIO-WITNESS-0001.02 | S | Run LOGGING-SYSTEM-0003 on governed occurrence with permitted diagnostics | Join independent LogEvent observations by permitted run context. Echo admission never proves Audit commit and neither store substitutes for the other |
| KLEIO-WITNESS-0001.03 | S | Force capture error with synthetic payload, locator and exception sentinels | No sentinel, arbitrary rendering or unchecked context at console, distributed admission, Central or disclosure. No added Echo correlation field |

<a id="kleio-solution-0001"></a>

### KLEIO-SOLUTION-0001 · Integrated candidate and conformance

| Vector | Profile | Setup and stimulus | Expected observation |
| --- | --- | --- | --- |
| KLEIO-SOLUTION-0001.01 | R | Unit regression across exact solution including existing Calliope, Themis, Echo and Kybernetes suites | Enumerate selected and executed tests and compare behaviour. No unexplained regressions or hidden skips |
| KLEIO-SOLUTION-0001.02 | R | Integration regression on exact solution including affected consumers and deployed boundaries | Real collaborators exercise changed APIs, providers, codecs, SQL, configurations and operational paths with no incompatible consumer |
| KLEIO-SOLUTION-0001.03 | R | Architecture review of build graph, imports and runtime ownership | Acyclic dependencies, pure Calliope, no FHIR on common capture path, Central-owned database and R5 handling, no production dependency on Paradeigma |
| KLEIO-SOLUTION-0001.04 | R | Run architecture conformance suites and inspect invariant coverage | Trace guardrails to actual assertions including Themis default denial, zero-PHI logging, state ownership and external boundary. Expose missing checks |
| KLEIO-SOLUTION-0001.05 | R | Review changed source against Implementation Guide | Educational class, field and significant method documentation, defensive failure handling, package ownership and decomposition. Decompose Java files over 500 lines or show explicit exception |
| KLEIO-SOLUTION-0001.06 | D | Rehearse documented deployment and recovery against D topology | README, schema, configuration, start, stop, fault and restart steps reproduce observed behaviour and supported limits |
| KLEIO-SOLUTION-0001.07 | R | Reconcile each execution with complete source and effective configuration inventories | Every run attributable including untracked inputs and faults. No secrets, PHI or inferred results |
| KLEIO-SOLUTION-0001.08 | R | Review assignment dependency closure and K12 submission | All changed consumers and predecessor restrictions traced to actual verification, unsupported conditions and specific dispositions |

## Distributed test design from Echo

| Reviewed source | Reuse in Kleio | Additional observation |
| --- | --- | --- |
| [EventDeliveryServiceTest][sat] | Control permit contention, correlate replies, recheck authority after waiting and bound shutdown grace in SAT | Inspect each occurrence after drain. Late replies cannot rewrite the returned outcome |
| [JGroupsLogCentralReceiverTest][jg] | Exercise protected channels with bounded receive queues and compare authenticated node with claimed sender in GROUP | Echo admission precedes persistence. Hold the real transaction open to disprove early Kleio success |
| [LogCentralPostgreSQLHaLiveIT][ha] | Await synchronous standby, compare primary and replica, check database roles and observe promotion in STORE | Verify fencing independently and reconcile a lost client response against the original assertion |

These are engineering patterns only. Keep Echo's delivery domains, test
attestations and admission semantics out of the Kleio authority contract.

## Release obligations and evidence

Before reliance run the applicable [Kybernetes 000.004][kyb] cases and all
their applicable vectors under their original IDs. K01 requires
KYBERNETES-AUTH-0002 and KYBERNETES-RECOVERY-0001. K03 requires
KYBERNETES-BOOT-0002 and KYBERNETES-AUTH-0001. Attach the Kleio observations
to those executions. Verify K10 handoff before depending on it. Retain
[BL-0013 revision 000.004][kybl] criteria and [BL-0014][fix] deadlines.

At **0.0.3**, report [THEMIS-AUDIT-0003][themis] (Themis 000.002) and
[LOGGING-SYSTEM-0003][logging] (Logging 000.007) under their owning IDs.
WITNESS records the Kleio contribution. Missing deployed prerequisites
require specific Solution Architect approval **before closure** to carry
either case. Component tests cannot close these obligations.

At **0.0.4**, the [maintained Paradeigma gate][gate] retains the integrated
campaign before acceptance and progression to 0.0.5. Repeat K12, every
K01–K11 witness and all Kybernetes CP-1–3 cases and vectors there. Preserve
THEMIS-RECOV-0004 (TF-SY03), LOGGING-SYSTEM-0002, any expressly carried
cases, LOGGING-SYSTEM-0001 and consumer-specific triggers at their governed
due points. This plan neither reproduces that campaign nor credits these
executions toward it. General export and the 0.0.7 Audit Viewer remain outside scope.

For every execution from 0.0.3 retain the candidate Test Report and evidence
in the applicable software HCRL iteration under [Provenance][prov]. Bind full
ID, plan revision, AC, executable and run reference to the exact source base,
retained changes and new files, full effective configuration inventory,
versions, environment, topology, commands, observation budgets, timing,
injected faults, expected and observed effects, discrepancies and limitations.
Use only synthetic, permitted observations. Exclude secrets and PHI.
Record PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED distinctly. List unexecuted
checks with reasons. Obtain specific Solution Architect treatment for every
required gap. A test can pass by proving that the application correctly
reported uncertainty only when the required observations are complete.

[bl]: ../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.003.md
[fix]: ../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md
[kybl]: ../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md
[current]: ../../design/register/1.1.44/hcrl-1.1.44-001.complete.md
[arch]: ../../design/register/1.1.43/hcrl-1.1.43-001.complete.md
[prior]: ../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md
[issues]: ../../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md
[ax]: ../../governance/architectural-axioms.md
[ids]: ../../governance/test-identification.md
[praxis]: ../../governance/software-development-praxis.md
[prov]: ../../governance/architecture-change-provenance.md
[guide]: ../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[system]: system-test-plan.md
[gate]: system-test-plan.md#integrated-paradeigma-gate
[kyb]: kybernetes-test-plan.v000.004.md
[themis]: themis-test-plan.md#themis-audit-0003
[logging]: logging-test-plan.md#integrated-harmonia-system-tests
[parcel]: ../../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md
[content]: ../../continuum/application/data-object/17b8c41c04234f4c834de1fa6fce4591.md
[rep]: ../../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md
[kleio]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[agent]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract
[capture]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time
[history]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#audit-history-and-evidence
[q3]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#themis-kleio-reconciliation
[recovery]: ../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md
[sat]: ../../../echo/echo-satellite/src/test/java/net/fhirfactory/harmonia/echo/satellite/delivery/EventDeliveryServiceTest.java
[jg]: ../../../echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/transport/JGroupsLogCentralReceiverTest.java
[ha]: ../../../echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/persistence/LogCentralPostgreSQLHaLiveIT.java
[api]: ../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.003.md#agent-api

[update]: ../../design/review/1.1.46/hcrl-1.1.46-001.pending.md
