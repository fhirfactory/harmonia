# Proposed Kleio 000.002 · AC-14

[Exact patch](test-plan.patch) against [000.001](../../../../../../testing/plans/kleio-test-plan.md). No execution authority.

<a id="kleio-context-0001"></a>
### KLEIO-CONTEXT-0001 · Context and Value integrity

AC-14 supplements AC-1, AC-2 and AC-5–7 under the proposed 1.1.44/001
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

Use the exact [Calliope entries](vocabulary.md)
after approval. Report subcases separately under their parent ID and profile.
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
