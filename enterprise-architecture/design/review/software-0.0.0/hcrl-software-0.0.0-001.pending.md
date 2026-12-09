<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Implementation authority and software increment identity | Backlog acceptance now recorded; implementation candidate pending | BL-0010/BL-0011 revision 000.003 are accepted work specifications; the first software implementation candidate and release remain unaccepted. |
| [DR-2](#dr-2) | BL-0010 revision 000.003 | ACCEPTED for implementation | The Solution Architect accepted the exact nine-criterion work specification; the implementation candidate remains pending review. |
| [DR-3](#dr-3) | BL-0011 revision 000.003 | ACCEPTED for implementation | The Solution Architect accepted the exact five-criterion vocabulary work specification; the implementation candidate remains pending review. |
| [DR-4](#dr-4) | Accepted roadmap amendment | Accepted by instruction; application recorded | Roadmap result awaits review in this pending HCRL. |
| [DR-5](#dr-5) | Verification directive and carried qualifications | Live infrastructure evidence recorded; carried obligations remain | Keycloak, synchronous PostgreSQL HA/failover and active Central/Satellite JGroups paths were exercised; source/cross-language/Kleio/Kybernetes qualifications remain open. |
| [DR-6](#dr-6) | Residual roadmap and proposal discrepancies | Minimum administrative corrections directed; corrections prepared for review | Roadmap baseline labels corrected to `1.1.29`; proposal body preserved with an administrative-correction note. Delivery sequence and substantive proposal unchanged. |
| [DR-7](#dr-7) | Bounded Minutiae | Implementation evidence checks recorded; Solution Architect entry pending | Evidence layout and local link checks passed; `Minutiae-Accepted` remains awaiting Solution Architect entry. |
| [DR-8](#dr-8) | Themis module ownership and dependency boundaries | Directed by Solution Architect; `AGENTS.md` application recorded | Record only; no module, POM or production code is created before BL-0010/BL-0011 acceptance. JGroups extended to `themis-satellite` under DR-9. |
| [DR-9](#dr-9) | Module-boundary residual matters and provenance correction | 1 APPROVED; 2 NOT REQUIRED; 3 ACCEPTED | Satellite JGroups authorised and applied to `AGENTS.md`; no Architecture increment; corrected Task timestamp accepted with amendment provenance and the original Report preserved. |
| [DR-10](#dr-10) | Themis Foundation implementation candidate | Corrected package organization and verification submitted for Solution Architect review | BL-0010/0011 are accepted work specifications; the integrated implementation and software release remain unaccepted. Live infrastructure results, fixture boundaries, remaining AC qualifications and package-refactor evidence are reported. |
| [DR-11](#dr-11) | Maintained Test Plan execution against a fixed candidate baseline | Pending Solution Architect review | 59 PASS, 5 DEFERRED System Tests, 0 FAIL/BLOCKED; Q1–Q5 and listed qualifications open. |

# HCRL software-0.0.0 / 001 — Themis Foundation authority and implementation readiness

**Status** · Pending Solution Architect review and acceptance of the integrated implementation candidate. BL-0010 and BL-0011 revision 000.003 are accepted work specifications; their acceptance does not accept the implementation candidate or software release. This iteration now records implementation activity and evidence under the authorised commencement Task. No new commit, push or merge is authorized; the subsequent DR-10 disposition authorizes only the already-existing commit `d09e9a03`. Prior authority assessment, roadmap, module-boundary and provenance decisions remain recorded below. [Implementation assignment Task][assignment-task] · [Authority disposition Task][authority-task] · [Module ownership Task][module-task] · [Module dependency disposition Task][module-disposition-task] · [Governance finalisation Task][governance-task] · [Implementation commencement Task][implementation-task] · [Implementation Report][implementation-report] · [Package encapsulation review Task][package-review-task] · [Package encapsulation review Report][package-review-report]

**Target** · Software `software-0.0.0` — Themis Foundation, iteration `001`. The Solution Architect explicitly established this as the first foundational delivery increment with **no asserted software-release predecessor**. The target identity and the execution task do not constitute an accepted software release. Retain Maven `0.1.0-SNAPSHOT` and all previously accepted software HCRLs and implementation evidence. The accepted Architecture baseline is `1.1.29`, as recorded by the root release authority and [completed Architecture HCRL 1.1.29/001][architecture-hcrl].

**Originating state** · Branch `feature/BL-0010-Themis-Policy-Repository-Framework`, commit `93f62651c52751219c43b13a9684e6f01895c2fd`, tree `50f2c9c7b690b7421c237fe4f31418771b5f709b`. This is the source baseline for the authorised activity; it is not asserted as a previously accepted software release. The assignment's exact initial backlog sources were [BL-0010 revision 000.002][bl0010-002] and [BL-0011 revision 000.002][bl0011-002].

**Review basis** · The operative assignment entered the session at `2026-12-05T23:37:33.121Z`, the `timestampMs` of UserPromptEvent `prompt-261206-103733-1lwt`. This corrects the earlier `lastPromptAt`-derived `23:37:33.124Z`; see DR-9. The five clarification responses were issued in UserAsyncResponseEvent at `2026-12-05T23:43:48.952Z`. Both exact records are retained in this iteration's `before/ai-agent-tasks/`. The response authorised revised backlog candidates, the roadmap amendment, and Task/Report/HCRL records, while withholding implementation authority pending backlog acceptance. [Task Details][assignment-task] · [Clarification and dispositions][authority-task]

The accepted architectural authority remains the Architectural Axioms, Architecture 1.1.29 and the completed HCRL 1.1.29/001, including DR-1 and DR-2 acceptance and DR-6 ACCEPTED WITH QUALIFICATIONS. This activity does not change those decisions, allocate an Architecture release or introduce new architectural meaning. Review is proportionate to the authority gap, software-scope boundary, traceability and residual discrepancies identified below.

<a id="dr-1"></a>
## DR-1 — Implementation authority and software increment identity

The assignment requested verification that BL-0010 and BL-0011 were accepted before implementation. At issuance, both revision `000.002` files were candidates for Solution Architect review. The attributable response states **“Accept, revise first”** for BL-0010 and **“Accept in principle”** for BL-0011, requiring administrative revision to `000.003` and Solution Architect acceptance before implementation. Accordingly, the new revisions remain candidates, and this HCRL requests their acceptance; no agent has granted it.

The same response accepts the roadmap amendment and establishes `software-0.0.0` as the first foundational delivery increment with no asserted software-release predecessor. It directs use of the current source baseline, retention of Maven `0.1.0-SNAPSHOT`, and preservation of prior accepted software HCRLs and implementation evidence. This instruction establishes planning and assignment scope, not an accepted software baseline, implementation result or release. The originating branch, commit and tree are recorded above; the branch name and source commit do not establish predecessor acceptance. [Clarification and dispositions][authority-task] · [Software Development Praxis §2][software-praxis]

The relevant accepted architecture preserves Harmonia's policy authority and explicit information/security authority, distinguishes active and authoritative state, requires fail-closed handling and preserves uncertainty. The work remains bounded by AX-04, AX-05, AX-06, AX-07, AX-08, AX-09, AX-10, AX-14, AX-15, AX-17 and AX-18 as applicable through Architecture 1.1.29 and the repository guardrails. No axiom or accepted design contract is amended here. [Architectural Axioms][axioms] · [Architecture 1.1.29/001 DR-1, DR-2 and DR-6][architecture-hcrl] · [Repository guardrails][agents]

<a id="dr-2"></a>
## DR-2 — BL-0010 revision 000.003

BL-0010 revision `000.003` was submitted as an administratively corrected candidate for Solution Architect acceptance. It identifies Architecture `1.1.29` as baseline; records HCRL 1.1.29/001 as complete with DR-1 and DR-2 ACCEPTED and DR-6 ACCEPTED WITH QUALIFICATIONS; removes the obsolete “awaiting baseline reconciliation” and pending/unallocated statements; updates its companion BL-0011 reference; and links this pending software HCRL and roadmap. Its associated requirement now cites direct Themis persistence as accepted in Architecture HCRL DR-2. It also changes the existing Themis component link label from the stale “Themis in 1.1.26” wording to “Themis component element” while retaining the same target. The pre-acceptance candidate SHA-256 was `b3436b545260f43281d1547e3712ab5b4e207375d2ba838e1c5408548a1c89f7`.

The source-to-candidate comparison confirms that revision metadata, standing, baseline, accepted-decision context, outdated status statements and references changed. BL-0010's scope, activities, exclusions and AC-1 through AC-9 remain unchanged in substance. The exact revision is [BL-0010 000.003][bl0010-003]. The Solution Architect accepted it for implementation in the commencement instruction recorded at `2026-12-06T02:08:23.735Z`; the accepted standing and resulting content hash are recorded in the implementation Report. This accepts the work specification only, not the implementation result. [Original assignment][assignment-task] · [Revision comparison and assessment Report][reports] · [Implementation commencement Task][implementation-task]

**Solution Architect disposition** · **ACCEPTED for implementation** at `2026-12-06T02:08:23.735Z` by the explicit instruction: “The Solution Architect explicitly accepts: BL-0010 revision 000.003 — Themis Policy Repository Framework.” The exact instruction is retained in the [Implementation commencement Task][implementation-task]. The standing line is the only backlog content changed after acceptance; the work scope and AC-1 through AC-9 are unchanged. Implementation candidate and software release acceptance remain pending.

**Accepted standing fingerprint** · SHA-256 `a8b8122de86c356eb0af4830fd291884459b1bcfd7378b503d98ae14449d32c7` after applying the authorised standing correction. The pre-acceptance candidate fingerprint is preserved above.

<a id="dr-3"></a>
## DR-3 — BL-0011 revision 000.003

BL-0011 revision `000.003` was submitted as an administratively corrected candidate consistent with BL-0010. It identifies Architecture `1.1.29` as baseline; records the completed Architecture HCRL dispositions and remaining DR-6 qualifications; updates its BL-0010 reference; and links this pending HCRL and roadmap. It retains BL-0011's responsibility for release-specific governed vocabulary, named policies, Role compositions and generated dictionary content. The pre-acceptance candidate SHA-256 was `141d58503e5f4b495970a8713296411c2bb8405dd2670b782e9e48200ba70712`.

The source-to-candidate comparison confirms that revision metadata, standing, baseline, accepted-decision context, outdated status statements and references changed. BL-0011's scope, activities, exclusions and AC-1 through AC-5 remain unchanged in substance. The exact revision is [BL-0011 000.003][bl0011-003]. No release-specific semantics have been embedded in the generic framework. The Solution Architect accepted it for implementation in the commencement instruction recorded at `2026-12-06T02:08:23.735Z`; the accepted standing and resulting content hash are recorded in the implementation Report. This accepts the work specification only, not the implementation result. [Original assignment][assignment-task] · [Revision comparison and assessment Report][reports] · [Implementation commencement Task][implementation-task]

**Solution Architect disposition** · **ACCEPTED for implementation** at `2026-12-06T02:08:23.735Z` by the explicit instruction: “The Solution Architect explicitly accepts: BL-0011 revision 000.003 — Themis Policy Vocabulary.” The exact instruction is retained in the [Implementation commencement Task][implementation-task]. The standing line is the only backlog content changed after acceptance; scope and AC-1 through AC-5 are unchanged. Implementation candidate and software release acceptance remain pending.

**Accepted standing fingerprint** · SHA-256 `2fe1a480d41f739ceb85c982cf50b79d911bdf2401524de919aa59645e324bca` after applying the authorised standing correction. The pre-acceptance candidate fingerprint is preserved above.

<a id="dr-4"></a>
## DR-4 — Accepted roadmap amendment

The Solution Architect accepted the amendment in the attributable response. It is applied without changing the amendment's stated scope: add the `software-0.0.0` Themis Foundation row before Logging; make Solution Architect acceptance of BL-0010 and BL-0011 revision `000.003` the next review; replace the Logging paragraph's BL-0010 reference with BL-0012 revision `000.001`; and add the proposed Themis foundation scope text. No other roadmap row, sequencing or substantive proposal-body change was made. The [software delivery roadmap][roadmap] records the resulting row and links, and the [proposal standing][proposal] records the acceptance timestamp and application. The proposal body remains unchanged, including its residual next-review reference to revision `000.002`; see DR-6. [Clarification and dispositions][authority-task]

This is roadmap application only. It does not accept BL-0010 or BL-0011, authorise production implementation, establish an accepted software predecessor, increment Architecture, alter the Maven version or allocate a release.

<a id="dr-5"></a>
## DR-5 — Verification directive and carried Architecture 1.1.29 qualifications

The Solution Architect directed that verification of the live infrastructure relied on by AC-1 and AC-5 use Testcontainers with real Keycloak and a genuine two-instance PostgreSQL HA configuration, exercising actual active/active Themis Central operation, coherent repository revisions, failover and recovery. Simulated HA is insufficient for final AC-5 acceptance. Fixtures MAY support incremental development, but every reported result must distinguish verified implementation behaviour, live infrastructure exercised, fixture-only evidence and deferred capabilities. Any infrastructure acceptance criterion not demonstrated must remain incomplete. This directive is required evidence for the implementation increment; it is not work performed in this authority-assessment activity. [Verification instruction][authority-task] · [BL-0010 AC-1–AC-9][bl0010-003] · [BL-0011 AC-1–AC-5][bl0011-003]

Carry Architecture HCRL 1.1.29/001 DR-6 qualifications to the owners and affected verification: resolve trusted InformationUnit facts for in-scope IU-less or pre-persistence boundaries, any mask-to-concrete-Topic migration, and governed `ACCESS`, `CHANGE` and `FORWARD` vocabulary correspondence without inventing conversion or authority; preserve Themis-Krites authority over metadata changes; retain Kybernetes evidence for control exclusivity/reconciliation during partitions, freshness/rejoin and qualified automatic-clearance signals; preserve the stated Python participation and cross-language Audit Satellite standing; and keep Kleio authoritative for AuditEvent capture and replay reconciliation. The protected Themis journal is not Kleio capture. These obligations remain explicit and are not resolved by synthetic fixtures or this report. [Architecture HCRL 1.1.29/001 DR-6][architecture-hcrl] · [Assessment Report and AC-to-verification plan][reports]

No production code, tests, builds, Testcontainers, Keycloak or database infrastructure were run in this activity. This is an administrative authority-preparation result, not a verification result for AC-1 through AC-9.

**Subsequent implementation evidence** · The later authorised commencement produced the Themis Foundation candidate and the live/fixture verification recorded in DR-10 and the [Implementation Report][implementation-report]. The preceding sentence is preserved as the outcome of the original authority-preparation activity; it is not the status of the later implementation work.

<a id="dr-6"></a>
## DR-6 — Residual roadmap and proposal discrepancies

Two stale statements remain intentionally visible pending Solution Architect disposition:

1. The accepted [software delivery roadmap][roadmap] still labels Architecture `1.1.26` as the current baseline in its header and delivery-identities table, while root `architecture-release.json` and the accepted Architecture HCRL establish `1.1.29`. The accepted roadmap amendment expressly adds no other roadmap change, so this administrative activity did not alter those baseline labels.
2. The accepted [roadmap proposal][proposal] body still identifies BL-0010 and BL-0011 revision `000.002` as the next Solution Architect review target. The applied roadmap instead points to revision `000.003`; the proposal body was preserved unchanged as directed.

Neither discrepancy is silently resolved by the new backlog revision, roadmap application or HCRL. **Requested disposition** · Confirm whether these two historical/planning statements should be corrected or explicitly retained with qualification before subsequent work relies on them. Do not infer that either discrepancy changes the accepted Architecture baseline, software predecessor decision or implementation authority.

**Solution Architect disposition** · At `2026-12-06T01:59:42.006Z` the Solution Architect directed: *“For the two existing roadmap/proposal discrepancies in DR-6, prepare the minimum administrative corrections needed to reflect Architecture 1.1.29 and the current backlog revisions. Do not alter the delivery sequence or substantive proposal.”* [Governance finalisation Task][governance-task]

**Corrections prepared for review**

1. **Roadmap.** In the [software delivery roadmap][roadmap], the header's current Architecture baseline and the delivery-identities row now read `1.1.29` instead of `1.1.26`. The header link target is unchanged: it is the root release authority, which records `1.1.29`. No delivery row, order, scope text, next-review statement or other link changed.
2. **Proposal.** The [roadmap proposal][proposal] gains one **Administrative correction** header line after its standing. The line states that Architecture `1.1.29` is now the accepted baseline, links the completed HCRL 1.1.29/001, and gives BL-0010 and BL-0011 revision `000.003` as the current review target in place of `000.002`. The proposal body is preserved unchanged, because it records the amendment exactly as it was reviewed and accepted. Its statements about 1.1.26, the then-pending 1.1.29 transition and revision `000.002` remain readable as dated proposal content. Rewriting them would alter the accepted proposal text, which the direction excludes.

The two corrections change no delivery sequence, scope, Architecture decision, software predecessor or implementation authority. They remain subject to Solution Architect review in this pending HCRL. [Governance finalisation Report][reports]

<a id="dr-7"></a>
## DR-7 — Bounded Minutiae

The bounded supporting group comprises the two source-preserving Task records, revision and link correspondence, the two checksums above, the roadmap/proposal standing update, and report-level verification details. The read-only `architecture_review_evidence.py` layout/event-prefix check returned PASS for all three records with no errors or unresolved findings. A bounded local path check returned PASS for 114 relative links across the eight changed documents; it verified local targets, not Markdown fragment semantics. `verify_continuum_links.py` could not start because Python `markdown` is unavailable. These records support the material authority and scope decisions in DR-1 through DR-6; directory placement supplies no acceptance. No code candidate or implementation verification evidence was produced. [Assessment Report][report]

The later module-ownership and governance-finalisation activities added these supporting items:
- their Task and Report records;
- an `architecture_review_evidence.py` layout/event-prefix check;
- a bounded relative-link check over `AGENTS.md`, this HCRL, both roadmap documents, both backlog revision `000.003` files and every Task and Report in this iteration;
- a re-verification of the two backlog checksums above, which are unchanged.

The link check found five unresolvable link definitions in the module-ownership Report. Only those paths were corrected, with an explicit amendment note; the Report's content and production timestamp are unchanged. [Governance finalisation Report][reports]

**Subsequent implementation evidence checks** · `architecture_review_evidence.py
--version software-0.0.0 --iteration 001` returned PASS for all 10 formal records
(6 Tasks, 4 Reports), with no errors or unresolved findings. A bounded local
relative-path/fragment check over 17 HCRL, Task, Report, backlog, roadmap,
`AGENTS.md` and `themis/README.md` documents returned PASS for 202 relative links
and 67 fragments, with no missing targets or unmatched fragments. This check
does not replace the repository Continuum-link validator; its earlier invocation
remains UNRESOLVED because the environment lacks the Python `markdown` package.
`git diff --check` identifies only the existing two trailing spaces that form
the retained Markdown hard break on roadmap line 7; they are preserved under the
bounded roadmap direction. `Minutiae-Accepted` and its comment remain for
Solution Architect treatment, not agent acceptance. [Implementation Report][implementation-report]

```text
Minutiae-Accepted: [awaiting Solution Architect entry: Yes | No]
Comment: [awaiting Solution Architect / ARB comment]
```

<a id="dr-8"></a>
## DR-8 — Themis module ownership and dependency boundaries

The Solution Architect directed the Themis module ownership at `2026-12-06T00:02:02.512Z` and answered the agent's clarification at `2026-12-06T00:05:43.130Z`. [Module ownership Task][module-task] · [Module dependency disposition Task][module-disposition-task]

- **Calliope** holds the reusable Themis information and domain models. **`themis-api`** exposes the Themis integration contracts. Both remain infrastructure-independent.
- **`themis-core`** is reused as the shared Themis implementation library. It owns common policy validation, Role composition, adjudication and snapshot verification. It stays independent of Central-specific persistence and Satellite-specific operational responsibilities.
- **`themis-central`** and **`themis-satellite`** are separate implementation modules, carrying the responsibilities that Architecture 1.1.29 assigns to Central and Satellite. Shared policy and adjudication logic is not duplicated between them.
- Maven dependencies remain acyclic. The layout presented for review, which preserves the agreed Calliope/Themis API boundaries, runs Calliope → `themis-api` → `themis-core` → `themis-central` or `themis-satellite`.
- **Dependencies:**
  - The PostgreSQL JDBC driver and the accepted JGroups infrastructure are authorised for `themis-central`, consistent with [Architecture HCRL 1.1.29/001 DR-2][architecture-dr2].
  - `themis-satellite` receives no PostgreSQL persistence responsibility.
  - Keycloak remains an external OIDC/OAuth identity provider reached through provider-independent contracts. A direct Keycloak Java dependency is not authorised.
  - Testcontainers is authorised for integration testing, including PostgreSQL HA and Keycloak.
- Internal package structure, class design and algorithms remain agent discretion. Any departure from these boundaries requires Solution Architect review.

As directed, the [repository guardrails][agents] were updated before implementation. A Themis module-ownership paragraph now precedes the §2 subproject table, and the Themis row's allowed dependencies record the Central-only PostgreSQL JDBC and JGroups dependencies and test-scope Testcontainers. No other row, invariant or rule was changed. The existing empty `themis-api` and `themis-core` POMs were not modified, and no `themis-central` or `themis-satellite` module was created; those are implementation activities.

This direction is recorded only. BL-0010 and BL-0011 revision `000.003` remain pending explicit acceptance under DR-2 and DR-3, and production implementation must not begin before that acceptance. Placement and dependency direction do not change Architecture 1.1.29 meaning, allocate a release or accept any implementation. [Module ownership Report][reports]

**Subsequent amendment** · The Central-only JGroups authorisation recorded above is extended to `themis-satellite` by the [DR-9](#dr-9) item 1 disposition. The direction above is preserved as given; `AGENTS.md` now reflects the combined result.

<a id="dr-9"></a>
## DR-9 — Module-boundary residual matters and provenance correction

1. **Satellite transport dependency.** Under [Architecture HCRL 1.1.29/001 DR-2][architecture-dr2], Themis authorises Satellite registration, heartbeat, revision polling and retrieval over natively secured JGroups. The disposition authorises JGroups for `themis-central` only, so `themis-satellite` would need a JGroups dependency to take part in that exchange. The agent has not inferred that authority, and the updated guardrail does not grant it. **Requested disposition** · Confirm whether `themis-satellite` may depend on the accepted JGroups infrastructure, or identify the intended transport allocation, for example a JGroups-free Satellite with a transport adapter in another module.
2. **Release classification of the guardrail amendment.** The `AGENTS.md` change records an authorised software module/dependency boundary within the existing repository guardrails. Under [the release policy][release-policy], accepted normative governance changes take an Architecture patch increment, while software-only changes do not. The agent has not classified this change or allocated a release. **Requested disposition** · Confirm that the amendment is a software-boundary record that needs no Architecture increment, or direct the applicable governance path.
3. **Task timestamp correction.** The assignment Task record and this HCRL first gave `2026-12-05T23:37:33.124Z`, taken from the session index `lastPromptAt`, and wrongly said the UserPromptEvent had no timestamp. The UserPromptEvent carries `timestampMs` `1796513853121`, which is `2026-12-05T23:37:33.121Z`. The Task record and the review basis were corrected, with an explicit amendment note preserving the original value. The earlier assessment Report is preserved unchanged and still states the original value. The filename prefix is unaffected. **Requested disposition** · Confirm the correction.

None of these matters authorises implementation or changes BL-0010/BL-0011 scope.

**Solution Architect dispositions** · Issued at `2026-12-06T01:59:42.006Z`. [Governance finalisation Task][governance-task]

1. **Satellite JGroups — APPROVED.** *“Authorise JGroups dependencies for both `themis-central` and `themis-satellite`, consistent with Architecture 1.1.29 DR-2. Update `AGENTS.md` accordingly. Preserve the infrastructure-independent Calliope and `themis-api` boundaries. Themis Satellite must not acquire Central's PostgreSQL persistence responsibilities.”*
   **Application** · In the [repository guardrails][agents]:
   - The Themis module-ownership paragraph now limits the PostgreSQL JDBC driver to `themis-central`. It allows both `themis-central` and `themis-satellite` to use the accepted JGroups infrastructure of Architecture HCRL 1.1.29/001 DR-2, and cites this DR.
   - The Themis row's allowed dependencies now list `themis-central` with PostgreSQL JDBC and JGroups, and `themis-satellite` with JGroups only, plus test-scope Testcontainers. The fixed-width columns are preserved.
   - The Calliope and `themis-api` infrastructure independence, the absence of PostgreSQL persistence responsibility in `themis-satellite`, the Keycloak provider-independence rule, and every other row, invariant and rule are unchanged. No POM or module was changed.
2. **Architecture increment — NOT REQUIRED.** *“The `AGENTS.md` amendment is software implementation governance consistent with accepted Architecture 1.1.29. No architecture release increment is necessary.”*
   **Application** · Root `architecture-release.json` was not changed and no release was allocated. The amendment is software implementation governance under the [Software Development Praxis][software-praxis]; it does not take an Architecture increment under the [release policy][release-policy].
3. **Assignment timestamp — ACCEPTED.** *“Accept the corrected `2026-12-05T23:37:33.121Z` timestamp, based on the recorded prompt event. Preserve the amendment provenance and original Report.”*
   **Application** · The [assignment Task][assignment-task] keeps its corrected `Task-Issued-At` and its amendment note recording the original value. The [assessment Report][report] is preserved unchanged.

<a id="dr-10"></a>
## DR-10 — Themis Foundation implementation candidate

**Solution Architect disposition** · At `2026-12-06T02:08:23.735Z`, the Solution Architect explicitly accepted BL-0010 revision `000.003` and BL-0011 revision `000.003` and authorised implementation under `software-0.0.0/001`. The attributable instruction is preserved in the [Implementation commencement Task][implementation-task]. The acceptance is of the work specifications only; the integrated implementation candidate and software release remain pending review and acceptance. The backlog standing lines record the acceptance while preserving each item's revision identity and substantive scope. [BL-0010][bl0010-003] · [BL-0011][bl0011-003]

**Authorised module boundaries** · Calliope owns reusable information/domain models; `themis-api` owns infrastructure-independent contracts; `themis-core` owns shared policy validation, composition, adjudication and verification; `themis-central` owns authoritative repository persistence, Passport lifecycle, signing and bootstrap/recovery; `themis-satellite` owns JVM-local registration, snapshot activation, local adjudication, Passport currency and disconnected bounds. Central and Satellite may use JGroups. PostgreSQL remains Central-only. Keycloak is external and provider-independent. The Maven dependency graph must remain acyclic. These are the previously recorded DR-8/DR-9 boundaries, not a new architectural decision.

**Implementation and evidence status** · The implementation task required evidence for BL-0010 AC-1 through AC-9 and BL-0011 AC-1 through AC-5, including live Keycloak, genuine two-instance PostgreSQL HA, active/active Central, coherent revision/recovery behaviour, Satellite Passport validity/revocation, restricted bootstrap and the protected occurrence journal. Fixtures establish fixture-only behaviour and SHALL NOT be described as live integration. Carry all accepted Architecture 1.1.29/001 DR-6 qualifications and their assigned ownership from DR-5; in particular, Themis's local journal does not become Kleio AuditEvent capture, and unresolved IU-fact, vocabulary, Krites, Kybernetes and cross-language obligations must remain qualified. The Implementation Report records exact commands, environments, outcomes, changed paths and limitations. [Implementation commencement Task][implementation-task] · [Verification directive and qualifications](#dr-5)

**Implementation outcome** · The candidate adds the agreed acyclic `calliope` → `themis-api` → `themis-core` → Central/Satellite implementation. Local adjudication, canonical serialization, Ed25519 snapshot/Passport/heartbeat verification, PostgreSQL revision/Passport/Role-eligibility persistence, OIDC verification, restricted bootstrap/journalling and JGroups registration/polling are implemented. The BL-0011 definition source generates the checked-in dictionary; its Themis-native `ACCESS` function has no generated CRUD, REST or transport mapping. The [Implementation Report][implementation-report] preserves the initial candidate inventory; the subsequent package relocations and resulting concept boundaries are recorded in the [Package encapsulation review Report][package-review-report].

**Subsequent package encapsulation correction** · The Solution Architect's implementation review directed correction to the established Harmonia Implementation Guide, specifically cohesive Calliope/Themis packages and separation of application-facing contracts from internal middleware. The corrective activity is recorded in the [Package encapsulation review Task][package-review-task]. Calliope security values now reside in policy, repository, authorisation and Passport concepts; `themis-api` contains only application-facing conceptual contracts; and shared algorithm, snapshot/trust, distribution, Central repository/Passport/bootstrap/journal/audit/control and Satellite authority/distribution responsibilities are separately organized within their owning modules. Package documentation and structural boundary tests were added, and affected imports and the generated dictionary source template were updated. The existing module ownership, acyclic dependency direction, policy semantics, persistence schema and infrastructure responsibilities are unchanged. The corrective package map and specific encapsulation decisions are in the [Package encapsulation review Report][package-review-report].

**Subsequent package correction verification** · The JDK-21 full reactor `mvn test -B` passed across all 52 modules with 467 tests and no failures, errors or skips. `mvn verify -pl themis/themis-central -am -B` passed with 470 test executions, including the three live PostgreSQL HA/failover, Keycloak authentication and Central/Satellite JGroups integration scenarios. These runs re-exercised the full unit suite before the live scenarios; fixtures and carried Architecture HCRL 1.1.29/001 DR-6 qualifications remain as previously recorded. The iteration evidence-layout check passed for all 12 Task/Report records with no errors or unresolved findings. A scoped link/fragment check passed for 170 links and 58 anchors across 10 documents, with no missing targets or unmatched fragments; `git diff --check` reported no findings. A source-package audit found only `package-info.java` in the Calliope security and Themis API umbrella packages and no Central `service`/`persistence` package declarations. Exact commands, outcomes and the resolved generated-source mismatch are documented in the [Package encapsulation review Report][package-review-report]. This is a corrected implementation candidate, not Solution Architect acceptance.

**Subsequent educational documentation correction** · The follow-on [Task][educational-doc-task] directs completion of the existing Harmonia Implementation Guide's educational documentation requirements across the full Themis Foundation, including Calliope models. Class and public/protected operation documentation was expanded to explain responsibilities, architectural boundaries, invariants, collaborator roles, behavior and failure conditions; generated dictionary documentation was synchronized between its generator and checked-in output. No method body, signature, visibility, persistence schema, Maven descriptor, dependency, module boundary, policy semantics or release identity was changed. The scoped audit passed for 129 Java files, 138 types and 268 public/protected members, with zero thin type descriptions, undocumented members, missing parameter/return tags or missing `@throws` tags for declared exceptions. `mvn test -B` passed across all 52 modules (467 tests, zero failures/errors/skips), and `mvn verify -pl themis/themis-central -am -B` passed with 470 tests including the three live integration scenarios; detailed results and the exact 129-source inventory are in the [Educational documentation correction Report][educational-doc-report]. No standalone Javadoc generation/doclint command was run. This remains an implementation candidate and does not change any carried DR-6 qualification.

**Observed Git-state discrepancy (recorded at discovery)** · Earlier in this DR-10, the authorized transition explicitly recorded that no commit, push or merge had been performed or authorized. At discovery, HEAD was `d09e9a03` (`Themis Refactor and Documentation Update`), authored and committed by Mark Hunter at `2026-12-07T08:54:49+11:00`, and the branch was one commit ahead of origin. Junie did not initiate that commit and has not amended, reverted or otherwise altered it. The final worktree contains one uncommitted source Javadoc correction in `JGroupsCentralNode.java`, this pending HCRL update, the untracked Report, the staged educational-documentation Task, and the untracked commit-disposition Task. The commit's existence was not treated as a disposition or implementation acceptance; the subsequent Solution Architect response below now authorizes that exact existing commit as repository state only. No push or merge was performed by Junie. [Educational documentation correction Report][educational-doc-report]

**Subsequent Solution Architect disposition — existing commit authorized only** · In `UserAsyncResponseEvent` at `2026-12-06T22:22:17.416Z`, the Solution Architect selected **Authorize existing** for `d09e9a03`. This authorizes that exact existing commit as repository state and resolves the preceding commit-authority discrepancy for that commit only. It does not accept the Themis Foundation implementation, close HCRL `software-0.0.0/001`, or authorize any new commit, push or merge. Preserve the earlier no-commit instruction as history; do not extend this disposition beyond the named commit. [Commit authority disposition Task][commit-authority-task]

**Verification outcome** · The JDK-21 Themis reactor tests passed (463 unit/component tests, zero failures/errors/skips; exact result and command in the Report). The separate live Failsafe runs passed: Testcontainers PostgreSQL primary plus synchronous streaming standby with failover/revision recovery; Keycloak 26 authentication and Passport issue/renew/revoke against a separate PostgreSQL database; and two active Central JGroups nodes with a Satellite, full-snapshot revision activation and known Passport revocation. Live Central services in the HA test are two instances in one JVM; the JGroups integration uses fixture registration and operation facts. These boundaries are reported as such, not as separate-process or downstream consumer integration.

**Acceptance-criteria status and qualifications** · See the Implementation Report and Package encapsulation review Report for BL-0010 AC-1–AC-9 and BL-0011 AC-1–AC-5 verification correspondence. AC-1, AC-5, AC-6 and AC-7 have live infrastructure paths as stated, but Role eligibility and JGroups registration/operation policy use controlled authorization sources in their integration scenarios. AC-2–AC-4 and dictionary build-time correspondence have automated component evidence. AC-8/AC-9 have protected journal/bootstrap fixture and failure-path tests; loss-of-both-HA-members, actual Kleio capture/import, Kybernetes distribution/clearance, live consumer-side IU metadata, Themis-Krites transitions, approved FHIR/ACCESS correspondence, and cross-language participation remain incomplete or deferred under the accepted DR-6 authority. The implementation is therefore submitted as a qualified candidate, not claimed to satisfy those integrations or to have Solution Architect acceptance.

No Architecture or software release was allocated or incremented. Architecture remains `1.1.29`; Maven remains `0.1.0-SNAPSHOT`. Junie performed no commit, push or merge; the existing `d09e9a03` commit is authorized only as specified above, and no new Git transition is authorized. This HCRL remains pending for Solution Architect review and acceptance of the exact integrated implementation candidate and its evidence. [Implementation commencement Task][implementation-task] · [Implementation Report][implementation-report] · [Accepted work specifications][bl0010-003] · [BL-0011][bl0011-003]

<a id="dr-11"></a>
## DR-11 — Maintained Test Plan execution against a fixed candidate baseline

**Proposal / activity** · Implement and execute the maintained [Themis Test Plan][themis-test-plan] under the [Test Plan Task][test-plan-task], then fix a candidate baseline and report per scenario.

**Recorded facts** · Baseline [manifest][candidate-baseline] (HEAD `321f7601` + 90 paths; aggregate SHA-256 `b1f7ecff…63bf`). [Test Report][test-report]: 59 PASS, 5 DEFERRED (FACT-0004, FLOW-0001, AUDIT-0003, RECOV-0004, INTEROP-0001), 0 FAIL, 0 BLOCKED. `mvn test -B` 1,196 tests PASS; Central `mvn verify` 6/6 live scenarios PASS. Production corrections are traced to acceptance criteria in Test Report §4. [Report][test-plan-report].

**Qualifications carried** · Q1–Q5 unresolved; one UNRESOLVED live intermittency observation (not reproduced); RECOV-0002 restoration via Plan-permitted provided fixture; AUDIT-0001/0002 one operation each; PASS-0001/SATL-0009 display-label omission; Kleio, Kybernetes, Krites and consumer integration deferred; Architecture 1.1.29 DR-6 obligations retained.

**Solution Architect disposition** · Pending. No acceptance, release allocation or Git transition is claimed.

[assignment-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261205T233733Z-themis-foundation-implementation-assignment-task.md
[module-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T000202Z-themis-module-ownership-direction-task.md
[module-disposition-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T000543Z-themis-module-dependency-disposition-task.md
[governance-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T015942Z-themis-foundation-governance-finalisation-task.md
[architecture-dr2]: ../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2
[release-policy]: ../../../governance/architecture-release-policy.md
[authority-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261205T234348Z-themis-foundation-authority-disposition-task.md
[reports]: ../../evidence/software-0.0.0/001/after/ai-agent-reports/
[report]: ../../evidence/software-0.0.0/001/after/ai-agent-reports/20261205T235701Z-themis-foundation-authority-assessment-report.md
[architecture-hcrl]: ../../register/1.1.29/hcrl-1.1.29-001.complete.md
[bl0010-002]: ../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.002.md
[bl0011-002]: ../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.002.md
[bl0010-003]: ../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011-003]: ../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[roadmap]: ../../../implementation/harmonia-software-delivery-roadmap.md#roadmap
[proposal]: ../../../../docs/implementation/harmonia-themis-foundation-roadmap-proposal.md
[software-praxis]: ../../../../enterprise-architecture/governance/software-development-praxis.md#2-baselines-and-release-identities
[axioms]: ../../../../enterprise-architecture/governance/architectural-axioms.md
[agents]: ../../../../AGENTS.md
[implementation-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T020823Z-themis-foundation-implementation-commencement-task.md
[implementation-report]: ../../evidence/software-0.0.0/001/after/ai-agent-reports/20261206T063153Z-themis-foundation-implementation-report.md
[package-review-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T110428Z-themis-foundation-package-encapsulation-review-task.md
[package-review-report]: ../../evidence/software-0.0.0/001/after/ai-agent-reports/20261206T203414Z-themis-foundation-package-encapsulation-review-report.md
[educational-doc-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T204058Z-themis-foundation-educational-documentation-task.md
[educational-doc-report]: ../../evidence/software-0.0.0/001/after/ai-agent-reports/20261206T215818Z-themis-foundation-educational-documentation-report.md
[commit-authority-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T222217Z-themis-existing-commit-authority-disposition-task.md
[themis-test-plan]: ../../../testing/plans/themis-test-plan.md
[test-plan-task]: ../../evidence/software-0.0.0/001/before/ai-agent-tasks/20261207T000302Z-themis-maintained-test-plan-implementation-task.md
[candidate-baseline]: ../../evidence/software-0.0.0/001/after/test-reports/themis-foundation-candidate-baseline.v000.001.md
[test-report]: ../../evidence/software-0.0.0/001/after/test-reports/20261209T000319Z-themis-foundation-test-report.md
[test-plan-report]: ../../evidence/software-0.0.0/001/after/ai-agent-reports/20261209T000424Z-themis-maintained-test-plan-report.md
