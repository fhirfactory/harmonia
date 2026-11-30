<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | BL-0008 exact implementation candidate | Not recorded | Review Candidate 001 as a bounded Calliope development increment. |
| [DR-2](#dr-2) | Standard ingress-interface Digest entry | Not recorded | Confirm the candidate key and adapter Topic representation. |
| [DR-3](#dr-3) | Digest entry inheritance during minimum-metadata derivation | Not recorded | Decide whether any entry should be inherited automatically. |
| [DR-4](#dr-4) | Digest modification after initial construction | Not recorded | Decide applicable mutation policy and authority before dependent implementation. |
| [DR-5](#dr-5) | Integrated verification and continuing qualifications | Not recorded | ArchUnit coverage and runtime integration are unresolved. |
| [DR-6](#dr-6) | Bounded Minutiae | Not recorded | Candidate recovery, Backlog Item and Task/Report correspondence. |
| [DR-7](#dr-7) | Specification review · Digest key identity, lookup and vocabulary | Architecturally resolved. Exact release binding delegated to implementation. | Junie must document the deterministic version-qualified Topic and verify it under AC-2. |
| [DR-8](#dr-8) | Specification review · DigestMask representation and selection API | Architecturally resolved for revision `000.004`. | Boolean failure handling, readable projections and strict Mask updates reconciled. Implementation verification pending. |
| [DR-9](#dr-9) | Specification review · governed revisions, inheritance and disclosure | Architecturally resolved for revision `000.004`. | Detached edits and IU revision boundaries clarified. Implementation verification pending. |
| [DR-10](#dr-10) | BL-0008 Candidate 002 implementation candidate | Historical, unaccepted | Candidate 003 is the accepted successor candidate under DR-14. |
| [DR-11](#dr-11) | AC-2 standard ingress Topic binding | Confirmed within Candidate 003 acceptance | Candidate 003 carries the documented version-qualified binding forward with strengthened verification. |
| [DR-12](#dr-12) | Implementation verification and qualifications | Carried forward under Candidate 003 qualified acceptance | ArchUnit coverage remains unresolved. Runtime integration remains unexecuted. |
| [DR-13](#dr-13) | Candidate 002 bounded Minutiae | Historical supporting record | Candidate 002 Task, Report, patch and checksum retain their own provenance. |
| [DR-14](#dr-14) | Candidate 003 bounded corrections | Accepted with qualifications | Exact patch accepted and additive Task-time correction authorised. HCRL closure remains pending. |

# HCRL software-0.1.0 / 014 — BL-0008 Calliope InformationUnit Digest

**Status** · Pending closure. The Solution Architect accepted exact Candidate 003 with qualifications under DR-12 and DR-14. Candidates 001 and 002 retain their historical, unaccepted standing. DR-7 through DR-9 preserve the specification review and correction history. [Acceptance instruction][candidate-003-acceptance-task] · [Historical specification review][design-report]

**Subsequent sanity review** · **CHANGES REQUIRED** for the exact [revision 000.004][sanity-input], SHA-256 `22ff00aa23e304085a1b093a5f563ce2fa1bd17d35ea9920ebf2b0504ecc121d`. DR-7 through DR-9 record the findings as they stood before correction. [Sanity review Task][sanity-task] · [Sanity review report][sanity-report]

**Subsequent corrections** · The [earlier corrected revision 000.004][prior-corrected-spec], SHA-256 `df289e117376077ce589b1cf74c805452e871409a8b9fec776b099f44a525c9f`, incorporated the bounded correction directives and recorded the exact ingress Topic binding as a handoff blocker at that stage. [Correction instruction][corrections-task] · [Correction report][corrections-report]

**Specification presented for acceptance** · [Revision 000.004][corrected-spec], SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`, was presented for formal acceptance following the final DR-7 disposition. [Final DR-7 instruction][final-dr7-task] · [Disposition report][final-dr7-report]

<a id="specification-acceptance"></a>
**Solution Architect specification acceptance** · The [issued acceptance][spec-acceptance-task] formally accepts those exact revision `000.004` bytes as the implementation specification for BL-0008. The workspace checksum matches the accepted SHA-256. Revision `000.004` supersedes revisions `000.001` through `000.003` for implementation, with the prior revisions retained as review history. DR-7, DR-8 and DR-9 are architecturally resolved, and there are no outstanding architectural blockers for the separate Junie implementation assignment. [Acceptance recording report][spec-acceptance-report]

Junie established, documented and verified the deterministic, fully qualified, version-sensitive ingress Topic binding under AC-2. DR-10 through DR-13 retain the Candidate 002 record. DR-14 records Candidate 003 and its acceptance.

**Candidate 002 implementation evidence** · The separate authorised implementation assignment produced the exact [Candidate 002 patch][candidate-002] against the originating commit. Its SHA-256 is recorded in the [checksum sidecar][candidate-002-hash]. The [implementation report][candidate-002-report] maps AC-1 through AC-11 to the implementation and executed evidence. Candidate 002 is the historical implementation baseline for Candidate 003's bounded delta.

**Candidate 002 independent review** · **PASS WITH QUALIFICATIONS** against the exact patch. DR-10 through DR-13 record the review recommendations for Solution Architect assessment. [Review task][candidate-002-review-task] · [Independent review report][candidate-002-review-report]

<a id="candidate-003-acceptance"></a>
**Candidate 003 qualified acceptance** · The [Solution Architect's instruction][candidate-003-acceptance-task] accepts the exact Calliope development increment, SHA-256 `f25edef83e567bf7b5614f1136bb494a86a5ccf66ccfc1900d2dcd5e38cacffd`, against accepted BL-0008 revision `000.004`. All 14 worktree paths match a fresh replay of the patch. Acceptance covers the detached Calliope model on the `0.1.0-SNAPSHOT` development line. The recorded verification limitations continue under DR-12. DR-14 records the additive provenance correction and the pending closure boundary. [Candidate 003 patch][candidate-003] · [Independent delta review][candidate-003-review-report] · [Acceptance and provenance report][candidate-003-acceptance-report]

**Target** · `software-0.1.0`, iteration `014`, on the `0.1.0-SNAPSHOT` development line. The immediate accepted development increment is [BL-0007, HCRL 013][predecessor]. The required [BL-0006 Pragma/Deltion increment, HCRL 012][pragma] and its closure are ancestors of the starting commit. The formal software release path remains separately governed.

**Originating state** · Clean `mainline`, matching its `origin/mainline` tracking ref at `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree `9ab957315a48719c63588bb8098bfd4546c76652`. The [root release authority][release] identifies [Architecture 1.1.26][architecture]. The implementation is uncommitted. The issued authority covers the bounded candidate and evidence.

**Candidate 001 review basis** · [BL-0008 revision 000.001][backlog], the [issued Task][task], the [accepted InformationUnit software decisions][iu], the [accepted Topic design][topic] and the [Implementation Report][report]. The [publication/subscription proposal][subscription] and [Undertaking and Execution Framework proposal][framework] inform R1/R2 use with their recorded standing.

<a id="dr-1"></a>
## DR-1 — BL-0008 exact implementation candidate

Review the [Candidate 001 patch][candidate] against the originating commit above. Its SHA-256 is `5fbce501a9d1db09a0ac8e09acf79622460cdebd1e10d490eeff2b647c59133e`. Forward replay reproduced all eight changed files byte-for-byte. The patch covers the Calliope model, builders, valueset, tests, API documentation and originating Backlog Item. [Candidate checksum][hash]

The candidate adds a top-level immutable `Map<Topic, Topic>` with optional entries. Both builder paths validate and defensively copy the supplied map. Lookups use qualified Topic identity, and snapshots compare and hash the full Topic entry data for keys and values. Existing revisions preserve the Digest under the same UUID and clone derivation carries it to the new IU with source provenance. The candidate applies the bounded treatment in DR-3 for minimum-metadata derivation.

AX-12 supports direct access to selected characteristics within the managed IU. AX-14 preserves the distinctions between IU UUID, Topic identity, Topic version and raw designation. AX-05 and AX-06 retain Mneme and Mnemosyne state progression and explicit information authority. AX-07 and AX-13 retain the existing governed access, disclosure and publication boundaries. AX-17 applies to DR-2 through DR-4. The [Implementation Report][report] maps AC-1 through AC-4 to the observed conformance and verification, including the limits in DR-5. [Architectural Axioms][axioms]

**Requested disposition** · Assess the exact candidate as a bounded development increment, subject to disposition of DR-2 through DR-5. Scope is the detached Calliope model only. Downstream ingress population, Pragma subscriptions, TopicMask behavior, Praxis forwarding, transport and storage are separate work. Any adoption that changes maintained architectural authority requires the applicable Architecture-target decision and release treatment.

<a id="dr-2"></a>
## DR-2 — Standard ingress-interface Digest entry

The assignment names `Harmonia.Ingress.Interface` as the first standard entry. Under the [Topic contract][topic], that string is the unqualified `getName()` projection. The candidate's enum defines one canonical key, `System=Harmonia.Scope=Ingress.Entity=Interface`, which projects to the assigned name. Search of the applicable Calliope and architecture sources found no accepted qualified path for this new key. The stored value is the caller-supplied adapter Topic, so `getName()` yields its existing designation and qualifiers and versions remain available through Topic APIs. Raw designations may be ambiguous.

**Requested disposition** · Confirm the qualified key and value representation for the model candidate, and identify any Architecture-target incorporation required before dependent implementation. The candidate provides evidence for review of that mapping.

<a id="dr-3"></a>
## DR-3 — Digest entry inheritance during minimum-metadata derivation

Accepted [IU DR-13][iu-derivation] gives this operation inherited origin and security plus a source-provenance link, with other data supplied for the successor. Candidate 001 follows this boundary by accepting an explicit optional Digest under the successor's new UUID and using an empty map when omitted. The candidate makes no entry-specific inheritance choice.

**Requested disposition** · Confirm the bounded candidate behavior and decide whether automatic carry-forward of any Digest entries is needed for minimum-metadata derivation. Identify any applicable rules or expressly defer them before relying on inheritance in downstream work.

<a id="dr-4"></a>
## DR-4 — Digest modification after initial construction

The assignment leaves later modification undecided. The candidate accepts Digest input during construction for a new IU and preserves it during existing same-UUID operations. This keeps current revision entry points within their accepted authority. No API for Digest modification is introduced in the candidate.

**Requested disposition** · Decide or defer whether particular entries may be established, replaced, removed or recomputed on the same IU. Identify the authorised update and revision conditions before implementing such a path.

<a id="dr-5"></a>
## DR-5 — Integrated verification and continuing qualifications

Calliope passed 414 tests, including nine Digest tests, on OpenJDK 21. The 50-module Maven reactor passed `verify` and ran those same tests. The required Paradeigma architecture selector ran and discovered zero tests. Cross-module runtime integration was unexecuted, and there is no in-scope ingress population or other runtime Digest consumer in this candidate. The [Implementation Report][report] records commands, scope, results and conformance evidence.

**Requested disposition** · Determine whether to carry ArchUnit and integration coverage as explicit qualifications for this development increment or require further verification before acceptance. [HCRL 013 DR-3][prior-qualifications] carries the earlier ArchUnit, integration, raw carrier duplicate-key rejection and managed authorisation obligations. The candidate establishes local Digest guarantees while those obligations remain at their recorded boundaries.

<a id="dr-6"></a>
## DR-6 — Bounded Minutiae

The candidate patch and SHA-256 sidecar, the [Backlog Item][backlog] recorded from the issued scope, the [formal Task][task] and [Implementation Report][report] preserve the candidate, assignment, event timestamps and verification correspondence. The bounded group covers their supporting provenance. Decisions on implementation meaning remain in DR-1 through DR-5.

```text
Minutiae-Accepted: [awaiting Solution Architect entry: Yes | No]
Comment: [awaiting Solution Architect / ARB comment]
```

<a id="dr-7"></a>
## DR-7 — Specification review · Digest key identity, lookup and vocabulary

The [independent review Task][design-task] uses [revision 000.002][review-input] as the starting specification and produced [revision 000.003][review-candidate]. The reviewed source SHA-256 is `ad861a9d33d9f205e74dfd3f2ebb97189009776f76e28114f4b290619f349076`. The review distinguishes ordinary `Map<Topic, Topic>` key identity from exact complete-entry lookup. A bounded probe confirmed that inserting equal Topic paths at different versions can leave the original key with a replacement value before Calliope receives the map. The original DR-2 concerns the Candidate 001 vocabulary depiction. The revised design uses the ingress designation as developer-facing vocabulary and requires explicit correspondence to the lookup key. [Independent review report][design-report]

**Requested disposition** · Decide the cardinality of version variants per qualified path and the corresponding view, construction, duplicate-target and version-change contracts. Confirm the version-sensitive equality and exact lookup semantics and the enum binding, including absent or different versions. The review recommends one stored value per qualified path and complete-entry comparison for exact lookup and Digest equality unless simultaneous variants are required. A requirement for simultaneous variants changes the ordinary typed-map view.

**Revision 000.004 finding** · Version-qualified canonical string keys now support simultaneous versions and exact duplicate checks while preserving Topic equality. The enum requires one exact versioned Topic, and the specification gives only its designation. Record or cite the approved qualified path and version binding needed by AC-2. [Sanity review report][sanity-report]

**Earlier correction and application** · The [correction instruction][corrections-task] retained `InformationUnitDigestEntryNames` as release-specific, developer-defined vocabulary. It required exact deterministic version-qualified Topic lookup and left the construction mechanism to Junie. The resulting specification used `Harmonia.Ingress.Interface` as the standard designation and recorded the exact path and entry versions as a handoff blocker at that stage. [Earlier corrected specification][prior-corrected-spec]

**Final Solution Architect disposition and application** · The [final DR-7 instruction][final-dr7-task] resolves DR-7 architecturally and delegates the exact qualified path and entry versions for `Harmonia.Ingress.Interface` to implementation. Junie must establish and document a deterministic, fully qualified, version-sensitive Topic binding and verify it under AC-2. The specification preserves exact version-aware lookup, the standard designation and AC-2's correspondence, presence, absence and version-mismatch cases. The documented binding supplies the expected key for verification. [Specification presented for acceptance][corrected-spec]

<a id="dr-8"></a>
## DR-8 — Specification review · DigestMask representation and selection API

The candidate retains the recorded `Map<TopicMask, TopicMask>` proposal and makes its one-value-per-structurally-equal-key limitation visible. A bounded probe reproduced the loss of one value alternative when two equal key masks were inserted. A collection of immutable key/value criterion pairs can express repeated qualifiers while retaining same-entry conjunction, OR across pairs, and the existing TopicMask semantics. The current mask receiver methods carry explicit arguments alongside stored receiver criteria, and the specification leaves their interaction open. [Independent review report][design-report]

**Requested disposition** · Confirm the restricted map or choose a criteria representation for repeated qualifiers. Decide the minimum R1/R2 selector API, which receiver and explicit criteria apply, correspondence of the two filter entry points, null behavior and result identity. Confirm generic value selection as an information operation within the existing security and consumer boundaries. The review recommends one whole-mask operation and an explicit singleton operation only if needed, with shared evaluation.

**Revision 000.004 finding** · Named criteria and explicit receiver behavior address the earlier selection concerns. The specification's evaluator-error propagation conflicts with the accepted public TopicMask Boolean behavior, which returns `false` on unexpected evaluator failure. The readable projection also needs to account for universal masks and ordinary containment. Align the clauses and AC-9/AC-11 with the accepted TopicMask contract, and clarify strict update preconditions under AC-10. [Sanity review report][sanity-report]

**Solution Architect disposition and application** · The [correction instruction][corrections-task] directs Digest and DigestMask selection to treat `false` from `TopicMask.matches()` as a non-match, including internal evaluator failures represented by `false`. The corrected clauses and AC-9 preserve observable exceptions and argument validation at their applicable boundaries, short-circuit matching and full-union filtering. The readable projection and AC-11 distinguish qualifier and value masks, represent universality explicitly and preserve ordinary containment, with presentation syntax delegated. AC-10 now requires `overwrite=false` to reject an existing name even for an identical criterion, and `mustExist=true` to reject an absent name. Valid no-ops return the source mask and atomic batches retain their prescribed behavior. These specification findings are resolved. Implementation evidence remains pending. [Corrected specification][corrected-spec]

<a id="dr-9"></a>
## DR-9 — Specification review · governed revisions, inheritance and disclosure

Revision `000.002` labels entry modification, atomic batches and both full inheritance paths adjudicated. Existing DR-3 and DR-4 retain open disposition fields from Candidate 001 review. The independent review found no attributable repository disposition that reconciles these records. Revision `000.003` preserves the direction and keeps this standing question explicit under AX-17. It distinguishes detached validation and expected Managed Revision from durable authority. Full inheritance on minimum-metadata transformation may retain characteristics of a source representation. The accepted [IU derivation contract][iu-derivation] and existing access and disclosure controls govern the reconciliation. [Independent review report][design-report] · [Architectural Axioms][axioms]

**Requested disposition** · Confirm or link the recorded direction, add/replace/remove preconditions and no-op return behavior. Reconcile the validity of inherited entries on a transformed IU and the applicable conditions for governed disclosure, audit and revision correspondence. Identify any separate Architecture-target adoption needed before dependent application. Assessment of the specification is separate from Candidate 001 acceptance and implementation authorisation.

**Revision 000.004 finding** · Full Digest cloning and an empty minimum-metadata starting Digest address the inheritance concern. Clarify the distinction between detached Digest values and same-UUID IU revision candidates, including existing-key replacement, no-op and whole-batch outcomes. The existing authoritative persistence and disclosure boundaries continue to govern implementation. [Sanity review report][sanity-report]

**Solution Architect disposition and application** · The [correction instruction][corrections-task] directs effective Digest edits to produce detached immutable Digest values. Applying an effective edit or batch to an IU produces one same-UUID candidate with the expected source Managed Revision. A no-op produces no revision candidate, and a rejected batch exposes no partial result. The corrected clauses and AC-7 state that `add` replaces a differing value at the exact existing key. Clone inheritance and an empty starting Digest for minimum-metadata derivation retain their specified behavior. Mneme coordinates governed access and writes, and Mnemosyne establishes authoritative durable state and revision progression. The specification boundary finding is resolved. Implementation evidence remains pending. [Corrected specification][corrected-spec]

<a id="dr-10"></a>
## DR-10 — BL-0008 Candidate 002 implementation candidate

The [implementation Task][candidate-002-task] records the operative assignment and exact accepted specification. The [Candidate 002 patch][candidate-002] is based on `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, contains the 14 Calliope source, test and API-documentation changes listed in the [implementation report][candidate-002-report], and has SHA-256 `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d`. Its sidecar is [here][candidate-002-hash]. The candidate implements the accepted revision `000.004` scope, including the delegated AC-2 binding, without changing accepted Topic/TopicMask semantics or extending the architecture. It is not committed or accepted.

**Requested disposition** · Independently review this exact Candidate 002 patch, the AC mapping and the stated qualifications. Record acceptance or required correction only through the applicable Solution Architect disposition and Software Development Praxis. This HCRL entry does not supply acceptance, closure, commit, push or release authority.

**Independent review and recommendation** · All 14 patch paths replayed byte-for-byte on the committed base and matched the Calliope worktree and implementation report. The review found conformance within the supported detached-model scope across AC-1 through AC-11, with AC-4 verification qualified under DR-12. Recommend acceptance of the exact increment once the Solution Architect explicitly dispositions DR-12. The low-severity README wording, focused regression assertions and reference-key map caveat are recorded for disposition or bounded follow-up. [Independent review report][candidate-002-review-report]

**Historical standing after Candidate 003 acceptance** · Candidate 002 is unaccepted and is retained as the implementation predecessor for Candidate 003. DR-14 records acceptance of the corrected candidate, with the three low-severity findings addressed by its delta. DR-1 through DR-6 continue to document the separate, unaccepted Candidate 001. [Acceptance instruction][candidate-003-acceptance-task]

<a id="dr-11"></a>
## DR-11 — AC-2 standard ingress Topic binding

The selected binding is `Harmonia.Ingress.Interface` → `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface`. The version `1` qualifies the `DigestEntry` path element. `InformationUnitDigestEntryNames` stores the canonical versioned path as JDK-only text; `DigestEntry.standardQualifier` resolves it deterministically through `Topic.fromCanonicalNameWithVersion`. The Candidate 002 test evidence verifies the designation, enum-to-Topic correspondence, exact enum and Topic lookup, absence, qualifier-version mismatch and retained value Topic version. The binding does not change `Topic.equals` or any `TopicMask` behavior. Details and commands are in the [implementation report][candidate-002-report].

**Requested disposition** · Review the implementation-selected binding and its AC-2 evidence under the delegation in DR-7. Record any qualification or correction; implementation has not self-accepted this choice.

**Independent review and recommendation** · Confirm the binding for AC-2. Independent replay verified the complete resolved Topic against the documented literal, preserved the original adapter Topic version and rejected a version-2-only Digest as an enum match. The review recommends adding the literal-based check to the regression test. [Independent review report][candidate-002-review-report]

**Disposition in the accepted increment** · Candidate 003 retains `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface` and verifies it against the documented literal, including exact enum lookup and a version-mismatch miss. This is the AC-2 binding of the exact accepted implementation. [Candidate 003 delta review][candidate-003-review-report] · [Acceptance instruction][candidate-003-acceptance-task]

<a id="dr-12"></a>
## DR-12 — Implementation verification and qualifications

The [implementation report][candidate-002-report] records actual commands, scope and outcomes. Calliope tests passed (423 tests, zero failures/errors/skips); the offline Maven reactor passed all 50 modules. Javadoc doclint exited successfully with two pre-existing missing-comment warnings on `InformationModelException` fields. The prescribed Paradeigma architecture selector built successfully but found no test sources and reported “No tests to run”; this is **UNRESOLVED**, not an architecture-test pass. No separate cross-module runtime integration or deployed-service integration tests were executed.

**Requested disposition** · Determine the treatment of the unavailable architecture coverage and unexecuted integration checks before Candidate 002 acceptance. No unexecuted check is represented as passing, and no substitute architecture evidence is inferred.

**Independent review and recommendation** · The clean replay passed 423 Calliope tests and the 50-module reactor. Both the committed predecessor and the replay discovered zero architecture tests, confirming the inherited **UNRESOLVED** coverage gap. The reactor supplied build and available model regression evidence. Cross-module runtime integration remains unexecuted and no changed runtime interaction is within BL-0008's detached scope. Recommend an explicit Solution Architect disposition carrying both verification qualifications, with the outstanding coverage addressed in its existing owning work. [Prior qualifications][prior-qualifications] · [Independent review report][candidate-002-review-report]

**Candidate 003 delta review** · The exact replay passed all 50 reactor modules and 423 Calliope tests. The predecessor and Candidate 003 selectors again discovered zero ArchUnit tests. Cross-module runtime integration remains unexecuted. Recommend carrying both qualifications for the detached Calliope increment through explicit Solution Architect disposition, with coverage following its existing owning scope. [Candidate 003 delta review][candidate-003-review-report]

**Solution Architect disposition for Candidate 003** · The [qualified acceptance][candidate-003-acceptance-task] carries the following verification limits for the detached-model increment.

| Qualification | Accepted scope and continuing treatment |
| --- | --- |
| Inherited ArchUnit coverage · **UNRESOLVED** | The designated selector discovered zero tests on the predecessor and Candidate 003. The 50-module reactor and 423 Calliope tests establish build and available model-regression evidence. Record actual architecture-suite coverage at the applicable architecture or runtime acceptance review when the suite is available. |
| Cross-module runtime integration · **UNEXECUTED** | Accepted evidence covers the detached Calliope model. Deployed behavior and managed runtime interactions require verification in the owning components' integration work before acceptance of those interactions. |

The continuing treatment follows the [prior accepted qualifications][prior-qualifications]. Both coverage limits remain visible for closure and downstream review.

<a id="dr-13"></a>
## DR-13 — Candidate 002 bounded Minutiae

The exact [Task][candidate-002-task] records `Task-Issued-At: 2026-11-30T09:41:01.788Z`, sourced from the Junie session index `lastPromptAt` for the operative instruction. The [implementation Report][candidate-002-report] records `Report-Produced-At: 2026-11-30T10:22:43.880915Z` from the evidence emitter's system UTC clock. The patch and checksum sidecar are retained at their evidence-local [Candidate 002][candidate-002] destinations. The Report's relative links, event record, candidate patch checksum and reverse-application check were verified. `architecture_review_evidence.py --version software-0.1.0 --iteration 014` returned **PASS** for seven Task and seven Report records with no layout or event-prefix errors; its result is limited to recorded event and layout correspondence. This Minutiae group preserves Task/Report/candidate correspondence; it does not determine implementation meaning or acceptance.

**Independent review and recommendation** · The independent review verified the exact specification checksum, patch and sidecar, replayed files, implementation report inventory and evidence correspondence. Recommend accepting the bounded supporting group if satisfied, with Candidate 002 implementation acceptance considered under DR-10 through DR-12. [Review task][candidate-002-review-task] · [Independent review report][candidate-002-review-report]

**Historical standing** · The supporting group remains associated with Candidate 002. Its Task, Report, patch and prior review retain their identities. Candidate 003 acceptance is recorded in DR-14. [Acceptance instruction][candidate-003-acceptance-task]

```text
Minutiae-Accepted: [awaiting Solution Architect entry: Yes | No]
Comment: [awaiting Solution Architect / ARB comment]
```

<a id="dr-14"></a>
## DR-14 — Candidate 003 bounded corrections

The [bounded-corrections Task][candidate-003-task] addresses the three low-severity findings in the [Candidate 002 independent review][candidate-002-review-report]. The exact operative instruction-entry time was unavailable; its Task record preserves the timestamp and filename prefix as explicitly unresolved for Solution Architect treatment rather than guessing.

The [Candidate 003 patch][candidate-003] is based on `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, contains the full 14-path Calliope candidate and has SHA-256 `f25edef83e567bf7b5614f1136bb494a86a5ccf66ccfc1900d2dcd5e38cacffd`; its [checksum sidecar][candidate-003-hash] is retained. Candidate 002 patch, checksum and evidence remain unchanged.

The [Candidate 003 report][candidate-003-report] records the findings and evidence: (1) README whole-mask reciprocal signatures are corrected without adding an API; (2) focused assertions cover literal/version-sensitive binding, version-qualified values, Managed Revision retention, same-entry selection and receiver-independent explicit-pair filtering; and (3) visible duplicate textual names in reference-equality maps are rejected by construction and batch add/replace before result publication. Such an `IdentityHashMap` is a valid `Map`, and both duplicate names reach the public API; silently collapsing them violates the named-criterion uniqueness contract. This bounded rejection does not change architecture or add API behavior.

The focused regression suite, Calliope module suite and Maven reactor passed. `architecture_review_evidence.py --version software-0.1.0 --iteration 014` returned **UNRESOLVED** without layout or link errors; the sole unresolved item is the Task event and filename prefix recorded above. The designated architecture selector again found no test sources; architecture coverage therefore remains **UNRESOLVED** under DR-12, and no separate cross-module runtime integration tests were run. DR-12 remains Not recorded and is not closed or resolved by Candidate 003. Candidate 003 is submitted for independent Codex review; no acceptance, release closure, commit or push is recorded.

**Independent delta review and recommendation** · **PASS WITH QUALIFICATIONS** for exact Candidate 003. All 14 paths replayed byte-for-byte to the worktree, and the five-path delta matches the correction report. The three Candidate 002 findings are resolved. The replay reproduced two expected test failures when running the 18 focused Candidate 003 tests on Candidate 002 code. The same 18 tests pass on Candidate 003, and both the full Calliope module and reactor runs execute 423 tests. The corrections add assertions to existing tests. Recommend acceptance following explicit DR-12 disposition and treatment of the temporal provenance qualification. [Review Task][candidate-003-review-task] · [Candidate 003 delta review][candidate-003-review-report]

**Temporal provenance finding** · The independent review recovered the operative Junie `UserPromptEvent` at `2026-11-30T10:39:11.899Z`. The event request ID links directly to the bounded-corrections task. Recommend authorised additive provenance maintenance using prefix `20261130T103911Z-` and the exact operative wording, with the original Task and Report retained. The historical record still has an unresolved field and prefix, and its treatment remains for Solution Architect disposition. [Candidate 003 delta review][candidate-003-review-report]

**Solution Architect disposition and application** · The [issued acceptance][candidate-003-acceptance-task] accepts Candidate 003 with the DR-12 qualifications and authorises additive recovery of the Junie Task provenance. The [recovered Task record][candidate-003-task-recovered] records the operative prompt at `2026-11-30T10:39:11.899Z` under prefix `20261130T103911Z-`, with its attributable source and exact prompt wording. The [original Task][candidate-003-task] and [original Report][candidate-003-report] retain their bytes, filenames and event fields. The layout checker continues to report the preserved original Task's unresolved field and prefix. The recovered record establishes the operative time and passes its event/prefix check. Carry the historical checker result and this disposition into closure verification.

**Remaining closure work** · HCRL 014 remains pending. Later closure requires its own authorised action, rechecking the exact accepted result and qualification treatment, and any separately authorised Git or release steps.

```text
Minutiae-Accepted: [awaiting Solution Architect entry: Yes | No]
Comment: [awaiting Solution Architect / ARB comment]
```

[backlog]: ../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.001.md
[task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T030846Z-bl-0008-information-unit-digest-task.md
[report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T031428Z-bl-0008-information-unit-digest-implementation-report.md
[candidate]: ../../evidence/software-0.1.0/014/after/candidate-001/bl-0008-candidate-001.patch
[hash]: ../../evidence/software-0.1.0/014/after/candidate-001/bl-0008-candidate-001.patch.sha256
[architecture]: ../../register/1.1.26/hcrl-1.1.26-001.complete.md
[release]: ../../../../architecture-release.json
[predecessor]: ../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md
[prior-qualifications]: ../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md#dr-3
[pragma]: ../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[iu]: ../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-derivation]: hcrl-software-0.1.0-011.pending.md#dr-13
[topic]: ../../offline-design/DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[subscription]: ../../offline-design/DRP-Pragma-Publication-and-Subscription.draft.000.003.md
[framework]: ../../offline-design/DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md
[axioms]: ../../../governance/architectural-axioms.md
[review-input]: ../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.002.md
[review-candidate]: ../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.003.md
[design-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T040010Z-bl-0008-independent-design-review-task.md
[design-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T040428Z-bl-0008-independent-design-review-report.md
[sanity-input]: ../../evidence/software-0.1.0/014/before/sanity-reviewed-input/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md.gz
[sanity-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T085631Z-bl-0008-revision-000-004-sanity-review-task.md
[sanity-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T085947Z-bl-0008-revision-000-004-sanity-review-report.md
[corrected-spec]: ../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[prior-corrected-spec]: ../../evidence/software-0.1.0/014/before/dr-7-reviewed-input/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md.gz
[corrections-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T092550Z-bl-0008-revision-000-004-corrections-task.md
[corrections-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T093002Z-bl-0008-revision-000-004-corrections-report.md
[final-dr7-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T093213Z-bl-0008-final-dr-7-disposition-task.md
[final-dr7-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T093416Z-bl-0008-final-dr-7-disposition-report.md
[spec-acceptance-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T093713Z-bl-0008-specification-acceptance-task.md
[spec-acceptance-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T093901Z-bl-0008-specification-acceptance-report.md
[candidate-002-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T094101Z-bl-0008-digest-implementation-task.md
[candidate-002-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T102243Z-bl-0008-candidate-002-implementation-report.md
[candidate-002]: ../../evidence/software-0.1.0/014/after/candidate-002/bl-0008-candidate-002.patch
[candidate-002-hash]: ../../evidence/software-0.1.0/014/after/candidate-002/bl-0008-candidate-002.patch.sha256
[candidate-002-review-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T102804Z-bl-0008-candidate-002-independent-review-task.md
[candidate-002-review-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T103454Z-bl-0008-candidate-002-independent-review-report.md
[candidate-003-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/unresolved-bl-0008-candidate-002-bounded-corrections-task.md
[candidate-003-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T104648Z-bl-0008-candidate-003-implementation-report.md
[candidate-003]: ../../evidence/software-0.1.0/014/after/candidate-003/bl-0008-candidate-003.patch
[candidate-003-hash]: ../../evidence/software-0.1.0/014/after/candidate-003/bl-0008-candidate-003.patch.sha256
[candidate-003-review-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T105356Z-bl-0008-candidate-003-independent-delta-review-task.md
[candidate-003-review-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T105957Z-bl-0008-candidate-003-independent-delta-review-report.md
[candidate-003-acceptance-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T110607Z-bl-0008-candidate-003-acceptance-task.md
[candidate-003-task-recovered]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T103911Z-bl-0008-candidate-002-bounded-corrections-task-recovered.md
[candidate-003-acceptance-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T110934Z-bl-0008-candidate-003-acceptance-and-provenance-report.md
