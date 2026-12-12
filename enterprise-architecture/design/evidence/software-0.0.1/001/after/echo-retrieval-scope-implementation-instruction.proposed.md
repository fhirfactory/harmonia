<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Proposed implementation instruction — Echo Retrieval Role scope (B2)

**Standing** · PROPOSED for Solution Architect confirmation. This is not an issued Task and authorises no implementation. It becomes operative only when the Solution Architect confirms [HCRL DR-8][dr-8] and issues it, with any amendments, as a formal Task under this iteration's `before/ai-agent-tasks/`. Work that depends on referrals **R-1** or **R-2** in DR-8 must not start until those referrals are dispositioned.

**Originating direction** · [Solution Architect Direction — Echo Retrieval Scope (B2)][task]. **Candidate baseline** · the unstaged corrective working tree at HEAD `074dc04a120a5bff83d166931df834b02f3f028b`, captured as the [corrective candidate patch][patch] (SHA-256 `e0fe0403ab08610be0939830ba0dbc263330a90327d3303545a28b6b440c6c07`).

## 1. Mandatory entry condition

Before writing code, actually open and read the following. Record each document opened in the Task/Report chronology. Do not merely assert that you have read them; HCRL DR-5 records two prior breaches of this condition.

1. `AGENTS.md` (including §§1.4–1.5, §2 Themis module ownership, Invariants 3, 6, 7 and 8) and `.junie/guidelines.md`.
2. The [Software Development Praxis][praxis] and the [Harmonia Implementation Guide][guide].
3. [HCRL `software-0.0.1/001`][hcrl], in particular DR-2, DR-5, DR-7 and DR-8.
4. The accepted [Themis component, Foundational infrastructure authorisation][themis], and [Architecture 1.1.41 DR-2][a-dr2].
5. [BL-0012 revision 000.006][bl] AC-6 and AC-11, [Draft 000.009 §5.1][draft] and [Test Plan revision 000.005][plan] for LOGGING-VIEW-0001–0003, LOGGING-AUTH-0002 and LOGGING-PRIVACY-0003.

## 2. Objective and boundary

Replace Retrieval's post-permit `OPERATOR_SCOPE_UNRESOLVED` fail-closed branch with enforcement of the Themis-supplied Role scope, as DR-8 specifies. Retrieval must release only committed, disclosure-validated records inside the **intersection** of the operator's active Role scope and the requested filters.

**In scope:**

- The minimum Calliope, `themis-api`, `themis-core` and `themis-satellite` changes listed in §3.
- The Echo changes listed in §4.
- Tests and evidence (§5).

**Out of scope:**

- Operator-specific scope or overrides.
- Any Echo policy store, configuration-defined scope, or artificial Information Unit.
- New Themis Topics, control messages or Passport fields.
- Changes to Passport issuance, Role eligibility or Central/Satellite responsibilities.
- Non-universal `TemporalBoundary`/`LocationBoundary` evaluation.
- Grafana-side scope logic.
- Any other blocker work beyond what is needed to execute the affected vectors.
- Git staging, commit, merge, tag or push.

The Maven dependency direction stays Calliope → `themis-api` → `themis-core` → `themis-satellite`/`themis-central`, and Echo depends only on modules it already uses. Junie retains package, class and algorithm design within these contracts.

## 3. Themis contract changes (minimum)

| ID | Module | Required contract |
| --- | --- | --- |
| T1 | Calliope policy model | An immutable Role retrieval-scope value. It holds a non-empty, bounded, deterministically ordered set of opaque UUIDv4 Echo originating-node identities, plus one absolute historical interval: start inclusive, end exclusive, start strictly before end. It has no null, wildcard, open-ended or relative ("now") form. Missing or malformed data never means universal. |
| T2 | Calliope repository content | A Role-keyed section of `PolicyRepositoryContent` holding at most one scope per Role, keyed by Role identifier. It is part of the signed full replica and its revision digest. Scope binds to the Role root only and is not composed through `AuthorisationProfile`s, so no merge or union semantics arise and the "one continuous interval" rule cannot be violated. |
| T3 | `themis-core` `PolicyRepositoryCodec` | When the section is empty it is **omitted**, so every existing scope-less revision keeps byte-identical canonical content and an unchanged `content_sha256`. Decoding treats an absent section as empty. A present-but-empty section, unknown fields or non-canonical ordering is rejected. No PostgreSQL schema change: `themis_policy_revision.canonical_content` already stores the bytes. |
| T4 | `themis-core` `PolicyValidator` | The scope must reference an existing Role and must not attach to the bootstrap Role or bootstrap policy. T1 constraints and size bounds are enforced. An invalid scope invalidates the whole revision through the existing non-activation path, with no partial activation. |
| T5 | Calliope `ReasonCode` | Add exactly one code for "selected Role has no retrieval scope" (outcome `DENY`). Stale, unverifiable, expired, revoked, unregistered or unavailable authority keep their existing codes and outcomes. |
| T6 | `themis-api` | An **additive** scoped local-authorisation contract. The existing `LocalAuthoriser.authorise` is unchanged. Given a `SignedPassport` and an `AuthorisationRequest`, it returns the `GroupedAuthorisationDecision` together with an optional Role scope. **Invariant:** scope is present only when the aggregate outcome is `PERMIT`. The scope, `repositoryRevision` and `selectedRoleId` come from the same captured authority snapshot that produced the decision. |
| T7 | `themis-satellite` | `SatelliteLocalAuthoriser` implements T6 with the unchanged registration, OPERATIONAL, Passport-verification, heartbeat-currency and revocation gates. The scope is read from the one `activeAuthority()` capture used for adjudication. If there is no scope for the selected Role, the result is a T5 `DENY`. There is no Central round trip and no cache beyond the call. |

Themis Central needs no new protocol. Existing repository load and migration through the Themis API carry the T2 section. Passport issuance, Role eligibility and the `passportIssue` path are unchanged. No new Topics are required; the existing Echo retrieval operation identifier is reused.

## 4. Echo changes

| ID | Component | Required behaviour |
| --- | --- | --- |
| E1 | `ThemisOperationGate` | Add a scoped evaluation that uses T6. It returns PERMITTED-with-scope, DENIED or UNAVAILABLE. A permit without a scope is treated as UNAVAILABLE (defensive). |
| E2 | `LogRetrievalHttpServer` | Keep the existing fail-closed controls: rejection of forwarded identity headers and unknown parameters, the Passport `selectedRoleId` = requested Role check, and expiry and not-yet-valid rejection. Replace the post-permit `OPERATOR_SCOPE_UNRESOLVED` response with intersection enforcement. Map T5 to the existing denial class, and stale/unavailable authority to the existing unavailable class. Never echo scope, Role or token content. |
| E3 | Intersection semantics | **Origin:** a requested node outside the authorised set contributes nothing; with no requested origin, use the authorised set. **Time:** intersect half-open intervals as [max(start), min(end)); with no requested interval, use the Role interval. An empty intersection returns a successful empty result without a store query (subject to DR-8 Q-1). Existing breadth, page and response bounds apply to the intersected query. |
| E4 | `LogEventQuery` / `LogEventQueryService` | Represent the authorised node set in the parameterised query (no string-built SQL). After the query, re-check that every returned row lies within the scope (defence in depth) before the existing raw-candidate and PHI disclosure validation. Any violation produces `SAFE_RESPONSE_VALIDATION_FAILED` and releases no rows. |
| E5 | Grafana provisioning | No scope variables or defaults. Grafana supplies requested filters only. |

## 5. Verification obligations

Record every execution with its command, environment, real or substituted dependencies, and its outcome as PASS, FAIL, TIMEOUT, STALLED or UNRESOLVED (AGENTS.md §5.1). Bound every command. Do not promote Component evidence to Integration or System PASS.

**Component (required)**

- **T3 digest preservation:** an existing fixture revision's canonical bytes and SHA-256 are unchanged. Also round-trip encode/decode with scopes present, and reject a present-but-empty section and unknown fields.
- **T4 negatives:**
  - unknown Role;
  - bootstrap Role;
  - empty node set;
  - non-v4 UUID;
  - inverted or empty interval;
  - oversize set.
- **T6/T7 outcomes:**
  - permit with scope;
  - Role without scope → T5 `DENY`;
  - stale or heartbeat-expired authority → `INDETERMINATE`;
  - expired, revoked or invalid Passport;
  - unregistered context;
  - atomic revision replacement mid-call (decision and scope from one revision);
  - two distinct identities holding the same Role receive identical scope.
- **E2/E3/E4 behaviour:**
  - inclusive-start and exclusive-end edges;
  - partial and disjoint origin and time requests;
  - no-filter request;
  - widening attempts through query parameters, forwarded headers and client-supplied claims;
  - post-query out-of-scope row → no release.

**Integration (required where infrastructure exists; otherwise UNRESOLVED with the exact missing dependency)**

- **Real Themis distribution:** a real Themis Central distributes a scope-bearing signed revision to a real Satellite over secured JGroups, extending the existing Themis live support. The Satellite enforces the scope, and narrowing takes effect only after verified activation.
- **Governed retrieval:** an Echo governed-retrieval live IT with Keycloak OIDC, a real `PassportService`, PostgreSQL and the in-process Retrieval API. Execute LOGGING-VIEW-0001.01–.04, VIEW-0002.01–.06, AUTH-0002.01 and .03, and PRIVACY-0003.01–.04 at the API boundary.
- **Grafana:** live Grafana-mediated execution of the same vectors and of VIEW-0003. If no deployed Grafana with OAuth pass-through and TLS ingress is available, these remain UNRESOLVED.

**Regression (required)**

- Full `mvn -B verify` on JDK 21, including the Themis Failsafe live ITs and the existing Echo suites.

**Candidate vectors (not applied)**

DR-8 proposes these for a Test Plan revision that requires separate Solution Architect acceptance:

- a Role without scope;
- a scope revision narrowing, and stale-replica fail-closed behaviour;
- same-Role operator equivalence;
- partial-overlap truncation;
- Grafana-originated widening attempts.

Until that acceptance, record them as supplementary evidence, not as maintained vectors.

## 6. Deliverables and reporting

- **Candidate:** a new candidate patch with SHA-256, applied against the stated HEAD.
- **Implementation Report:** must address functional correctness, defensive and unhappy-path handling, educational documentation, test evidence and limitations.
- **Reconciliation and status:** an updated reconciliation for the affected cases and vectors, and the actual AC-6 and AC-11 status.
- **HCRL facts:** recorded in the applicable DR of the pending HCRL. Do not declare acceptance or complete the HCRL.
- **Stop conditions:** stop the affected work and refer it under AGENTS.md §1.5 if implementation shows that the contract requires any of the following:
  - a Passport, Topic or control-protocol change;
  - Central participation per decision;
  - operator-specific data;
  - any departure from DR-8.

[dr-8]: ../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-8
[hcrl]: ../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[task]: ../before/ai-agent-tasks/unresolved-bl-0012-echo-retrieval-scope-direction-task.md
[patch]: 20261210T033714Z-bl-0012-echo-corrective-candidate.patch
[praxis]: ../../../../../governance/software-development-praxis.md
[guide]: ../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[themis]: ../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[a-dr2]: ../../../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-2
[bl]: ../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[draft]: ../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#51-governed-grafana-retrieval
[plan]: ../../../../../testing/plans/logging-test-plan.md
