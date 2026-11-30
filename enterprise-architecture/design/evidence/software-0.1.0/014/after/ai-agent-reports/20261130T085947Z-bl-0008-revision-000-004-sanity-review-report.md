Report-Produced-At: 2026-11-30T08:59:47.096271Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 revision 000.004 sanity review

**Verdict · CHANGES REQUIRED.** The version-qualified Digest keys, named criteria, same-entry selection and revised inheritance are compatible with the baseline. The exact ingress vocabulary binding and the TopicMask evaluation failure contract need resolution before handoff. Clarify the projection and edit contracts in the same correction. [Revision 000.004][spec] · [Issued Task][task] · [Pending HCRL][hcrl]

**Reviewed input** · SHA-256 `22ff00aa23e304085a1b093a5f563ce2fa1bd17d35ea9920ebf2b0504ecc121d`. Branch `feature/BL-0008-Calliope-InformationUnit-Digest`, HEAD `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, Architecture `1.1.26`. Reconciled revisions 000.001–000.003 and the earlier design review against the current clauses. Candidate 001 served as historical implementation evidence. [Prior design review][prior]

## Ranked findings

1. **High · The required evaluator failure behavior contradicts accepted TopicMask semantics.** “DigestMask criteria and semantics” requires TopicMask evaluation failures to propagate, “IU Digest revision and derivation” distinguishes evaluation failure from a known no-match, and AC-9 requires error propagation. Topic Final.003 returns `false` on unexpected evaluator failure. The optional diagnostics are internal to Naming and disabled for the public Boolean API. A Calliope Digest selector calling that API cannot distinguish an internal evaluator failure from a non-match. Preserve the accepted fail-closed Boolean behavior in this increment and state which observable input or outward failures are rejected or propagated. Preserve denial, unavailable input and write outcomes at their owning boundaries. If an explicit evaluator-error result is essential here, return that requirement for architectural disposition because changing TopicMask is outside BL-0008. State the `matches()`/nonempty-`filter()` invariant for normal results, since short-circuit matching may skip evaluations that filtering visits. [Selection clause][selection] · [IU revision clause][revision] · [AC-9][criteria] · [Accepted TopicMask design §6][mask-evaluation] · [TopicMask API][mask-java]
2. **High · The standard enum binding is incomplete.** “Digest vocabulary and lookup” mandates one exact, fully qualified, versioned Topic for `Harmonia.Ingress.Interface` but gives only the designation. Qualified paths and version values cannot be derived from that designation. The repository review record still shows the binding as pending. Candidate 001 contains a historical unversioned mapping. Record or cite the Solution Architect's exact release binding, including version placement and spelling, so an independently constructed key passes AC-2 and a different version misses. Junie can choose how to construct the agreed Topic. [Vocabulary clause][vocabulary] · [AC-2][criteria] · [Topic naming contract][topic-names] · [DR-2][dr2] · [DR-7][dr7]
3. **Medium · A canonical expression alone cannot satisfy the readable Mask projection.** The last bullet of “DigestMask criteria and semantics” calls for canonical mask expressions. TopicMask's canonical-expression accessor rejects an explicit universal mask. For ordinary masks the expression excludes the separately held containment flag. Both are relevant to the data-preservation promise in AC-11. Specify a readable projection for each named criterion and both sides, using an explicit universal marker, or the ordinary canonical expression plus its containment setting. The exact display form is an engineering choice. [Projection clause][selection] · [AC-11][criteria] · [TopicMask kinds][mask-kinds] · [TopicMask API][mask-java]
4. **Medium · Digest edit results need an explicit detached/IU boundary.** “IU Digest revision and derivation” names Digest-owned `add` and `remove` while describing their effects as IU snapshots. A detached Digest has no IU identity or expected Managed Revision. Clarify that any detached edits yield Digest values, while applying an effective edit or batch to an IU yields one same-UUID candidate with its expected revision. A no-op yields no new IU candidate and failure exposes no partial result. State whether “replace” is the existing-key effect of `add` or a separate operation with an additional precondition. The memo does not require a separate API. Confirm whether caller population of a minimum-metadata successor is allowed during its construction or only through a subsequent revision if that distinction is intended to be observable. The empty starting Digest and lack of inherited entries are clear. [Revision and derivation clause][revision] · [AC-3 and AC-7][criteria] · [Accepted IU derivation][iu-derivation]
5. **Low · Strict Mask preconditions and coverage need matching language.** “Immutable mask updates” says the strict overloads “can reject,” while AC-10 treats them as strict. State the rejection condition and precedence, including an existing identical mapping with `overwrite=false` and an absent name with `mustExist=true`. After valid input and preconditions, unchanged content returns the existing mask. The default upserts and atomic batch behavior are otherwise coherent. [Mask update clause][mask-updates] · [AC-10][criteria]

## Reconciliation and architectural compatibility

| Matter | Specification resolution | Remaining action |
| --- | --- | --- |
| [DR-7][dr7] | Version-qualified canonical strings allow versions of one Topic path to coexist. Exact lookup, duplicate detection and complete-entry value equality preserve the existing version-independent Topic equality. | Supply the precise release-defined enum binding. |
| [DR-8][dr8] | Named criteria resolve equal-qualifier map collisions. Names identify map slots and the pair of masks determines criterion equality. Same-entry AND, OR across criteria, deduplicated full-union filtering, reciprocal parity and the supplied-pair-only receiver behavior are defined. | Reconcile evaluator failures and complete the readable projection contract. The representation and selection API direction can stand. |
| [DR-9][dr9] | Clone copies the full Digest. Minimum-metadata derivation begins empty, preserving origin, security, provenance and lifecycle reset. Detached results carry no durable authority. | Clarify edit ownership and observable outcomes. Inheritance policy itself is resolved in the specification. |

The accepted IU identity and Managed Revision contracts continue to fit the intended model. Deltion validates detached transition facts and Pragma references the exact IU revision. Mneme coordinates governed access and Mnemosyne establishes durable progression. Themis and the owning access boundary govern disclosure. The proposed selection methods operate only on supplied information, leaving Pub/Sub interpretation, Praxis eligibility and Kleio audit with their owners. No new persistence, transport, policy or forwarding dependency is required for this increment. [IU authority and revisions][iu-identity] · [IU selection responsibilities][iu-selection] · [AX-05][ax05] · [AX-07][ax07] · [Pragma/Deltion acceptance][pragma]

The pending HCRL records the earlier decisions as awaiting attributable disposition. Record the Solution Architect's confirmation against the corrected exact specification. This review supplies neither implementation verification nor acceptance. Earlier Candidate 001 tests and verification qualifications concern their original scope.

## Acceptance criteria and recommendation

AC-1 through AC-11 cover the major surfaces and meaningful failures, including version-distinct keys, exact duplicates, detached input, optional misses, both derivation paths, preservation of the expected revision, invalid-after-valid batches, repeated key masks, cross-entry false positives and rule overlap. Apply the corrections above to AC-2, AC-7 and AC-9 through AC-11. For AC-9, explicitly exercise the supplied pair against receivers with different stored criteria, and check independent immutable results for zero and all matches. For AC-11, cover universal criteria and two ordinary criteria that differ only by containment. AC-4 concerns later implementation verification and any documented limitations under the Software Development Praxis. [Acceptance criteria][criteria] · [Software Development Praxis][software-praxis]

**Recommendation.** Obtain the exact vocabulary binding and resolve the accepted TopicMask contract conflict. Make the bounded projection and edit clarifications without changing the settled model. Present the corrected exact specification for Solution Architect disposition before a separate Junie assignment.

**Review checks.** Read the relevant architecture, current Calliope sources, prior versions and HCRL records. Verified the working branch, exact input hash and Candidate 001 patch correspondence. The work concerns the specification and governed review evidence. The earlier backlog and Candidate 001 remain intact. No build or runtime results are claimed for revision 000.004.

[task]: ../../before/ai-agent-tasks/20261130T085631Z-bl-0008-revision-000-004-sanity-review-task.md
[prior]: 20261130T040428Z-bl-0008-independent-design-review-report.md
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[dr2]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-2
[dr7]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-7
[dr8]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-8
[dr9]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-9
[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[vocabulary]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md#digest-vocabulary-and-lookup
[selection]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md#digestmask-criteria-and-semantics
[mask-updates]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md#immutable-mask-updates
[revision]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md#iu-digest-revision-and-derivation
[criteria]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md#acceptance-criteria
[topic-names]: ../../../../../offline-design/DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[mask-kinds]: ../../../../../offline-design/DRP-Topic-and-TopicMask.Final.003.md#4-topicmask-kinds-and-matching
[mask-evaluation]: ../../../../../offline-design/DRP-Topic-and-TopicMask.Final.003.md#diagnostic-handler
[mask-java]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/TopicMask.java
[iu-derivation]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-011.pending.md#dr-13
[iu-identity]: ../../../../../offline-design/DRP-Information-Unit-Framework.Final.002.md#2-identity-and-distinct-revisions
[iu-selection]: ../../../../../offline-design/DRP-Information-Unit-Framework.Final.002.md#6-selection-and-shared-mask-composition
[ax05]: ../../../../../../continuum/motivation/principle/0412a2084f0145babc4f022c71fea65f.md#architectural-content
[ax07]: ../../../../../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#architectural-content
[pragma]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[software-praxis]: ../../../../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
