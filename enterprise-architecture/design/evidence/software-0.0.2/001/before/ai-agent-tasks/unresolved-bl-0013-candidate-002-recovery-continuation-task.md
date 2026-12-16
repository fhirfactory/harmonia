Task-Issued-At: UNRESOLVED

Event source: The instruction-entry timestamp was not exposed in attributable system evidence. The filename prefix is preserved as unresolved for Solution Architect treatment before closure (DR-6); no replacement time is inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie — Kybernetes Implementation Recovery and Continuation

**Issuer** · User instruction entering this interaction; role not stated in the operative message.  
**Target** · `software-0.0.2`, HCRL iteration `001`, continuing BL-0013 Candidate 002 ([Candidate 002 Task](unresolved-bl-0013-candidate-002-implementation-task.md)).  
**Standing** · Continuation of the existing authorised Candidate 002 activity after an unexpected power loss. Not a new assignment. No acceptance, iteration advance, commit, push, merge, tag, reset, clean or stash.

## Operative instruction (verbatim)

~~~~markdown
# Junie — Kybernetes Implementation Recovery and Continuation

**Project:** Harmonia\
**Workstream:** software-0.0.2 — Kybernetes Control Plane\
**Purpose:** Recover and continue interrupted implementation following unexpected power loss.

## 1. Context

The development machine experienced an unexpected power loss while implementation and verification were underway.

The previous session's final activity was:

> The Central-loss endpoint and schema path are already removed, but I need to verify whether the old source/response classes still exist as untracked Candidate 001 artifacts before cleaning them up. I'm checking their exact paths and live references so no historical evidence is deleted accidentally.

The implementation was progressing against the accepted Kybernetes architecture and the outstanding Candidate 001 corrective obligations.

**This is a continuation of existing work, not a new implementation assignment.**

## 2. First priority — Recover the existing working state

Before making changes:

1. Inspect the current Git branch, HEAD, working tree and index.
2. Identify tracked, modified, staged and untracked files.
3. Check for incomplete or corrupted source files resulting from the interruption.
4. Identify any surviving build artifacts, test reports and logs.
5. Compare the current implementation against the existing Candidate 001 corrective requirements.
6. Establish which changes were actually persisted before the power failure.

Do not assume that a change mentioned in the previous session log was successfully saved.

Preserve all existing implementation work and review evidence.

**Do not reset, clean, stash, revert or otherwise discard working-tree changes.**

Do not commit, push, merge or tag.

## 3. Re-establish the implementation baseline

Read the existing Kybernetes architecture, Candidate 001 independent review and accepted Solution Architect dispositions.

In particular, recover the accepted decisions concerning:

- DR-1 — Required Candidate 001 corrections.
- DR-2 — AC-7 completion.
- DR-3 — Rejection of CentralEngine-loss quorum.
- DR-4 — Outstanding integration and verification obligations.
- DR-5 — Themis contexts and Passport requirements.
- DR-6 — Preservation of unresolved timestamps.

Use the repository's authoritative records rather than reconstructing requirements from the interrupted log.

Do not reopen accepted architectural decisions.

## 4. Verify work completed before the interruption

The previous session reported progress in several areas.

Inspect and verify each against the actual source.

### 4.1 Echo integration

The log indicates that typed, payload-free Echo observations were introduced.

Verify:

- Persistence and delivery outcomes use their respective accepted vocabularies.
- A persistence commit is not incorrectly equated with a delivery ACK.
- Viewer failure remains advisory and cannot cause an essential-service `DOWN`.
- Echo observations use the existing Agent Passport and registration lease.
- Typed observation adapters are connected to the appropriate runtime entry points.

Preserve the accepted separation between operational observations and business payloads.

### 4.2 PostgreSQL operational probes

The previous session introduced or modified:

- Direct PostgreSQL service probes.
- Registration-lease verification.
- `kybernetes_writer_probe`.
- Transactional insert-and-rollback write verification.

Verify that the write probe:

1. Uses the existing authoritative PostgreSQL infrastructure.
2. Executes a bounded transaction.
3. Rolls back its probe write.
4. Does not establish another durable authority.
5. Provides meaningful evidence of database write capability.

Verify the normal schema initialization path.

### 4.3 Themis control integration

The log reports implementation of `KybernetesThemisControlSink`.

Verify that:

- Themis can request `HOLD_GLOBAL` through the accepted control boundary.
- The control state is durably persisted.
- Cache-invalidation notification occurs only after successful persistence.
- Themis cannot request `SYSTEM_HALT` through this interface.
- No new privileges or competing authorization authority were introduced.

Preserve the distinction between Themis authorization decisions and Kybernetes operational control.

### 4.4 Central authorization boundary

The previous session identified a potentially unresolved issue involving `LocalAuthoriser`.

Investigate the existing:

- `CentralAssembly`
- `CentralRuntime`
- Central management authorization services
- `PolicyAdjudicator`
- Passport verification contracts

Determine whether these provide a supported composition path for Kybernetes Central authorization.

**Do not reuse the Satellite authorizer as a Central PEP merely to make the runtime executable.**

Do not introduce:

- Mock production authorization.
- Authorization bypasses.
- New privilege vocabulary.
- A competing policy authority.

If the existing contracts cannot satisfy DR-5, record a specific implementation blocker with supporting evidence.

Do not invent an alternative authorization architecture.

### 4.5 Removed Central-loss functionality

The accepted architecture rejects CentralEngine-loss quorum as an independent authority.

Verify that obsolete functionality remains removed.

The previous session indicated:

- Central-loss endpoint removed.
- Central-loss schema path removed.
- Report endpoint removed.
- Quorum workflow removed.
- `SYSTEM_HALT_REPORT` retained as an inert vocabulary/context definition.
- Accepted operation-context inventory restored to 13.

Preserve the inert `SYSTEM_HALT_REPORT` definition and its count assertion.

Do not restore an endpoint, reporting workflow or authority for it.

Inspect any remaining Candidate 001 source/response classes and references.

Do not delete files merely because they appear obsolete. First establish whether they remain active, historical evidence, or unrelated working-tree artifacts.

## 5. Resume outstanding implementation

After recovery and verification, continue the accepted Candidate 001 corrective implementation.

The previous log identified the principal remaining gaps as:

1. Active/active Central HA failover evidence.
2. Direct service evidence production.
3. Independent multi-process verification.
4. Production Central authorization integration.
5. Executable Central runtime wiring.
6. Reproducible deployment configuration.

Address these against the existing acceptance criteria.

Do not reinterpret successful unit tests as proof of runtime integration or HA behaviour.

Where functionality can be implemented within accepted contracts, proceed.

Where an accepted contract is genuinely insufficient, report the blocker rather than designing around it.

## 6. Testing and verification

Re-establish the build and test baseline after the power interruption.

Use the existing Maven Surefire/Failsafe configuration.

The previous session encountered test-selection issues involving `*LiveIT` and upstream Maven modules.

Use the repository's configured test conventions.

Avoid repeatedly executing a known-stalling reactor command without investigating the cause.

Verification should distinguish:

**Unit/component tests**

- Typed Echo outcome mappings.
- Advisory viewer failure.
- Themis control boundaries.
- Operation-context inventory.
- Authorization integration.
- Registration and lease behaviour.

**Live PostgreSQL tests**

- Direct read/write probes.
- Transactional rollback.
- Durable `HOLD_GLOBAL`.
- Rejection of `SYSTEM_HALT`.
- Registration-lease expiry.

**Multi-process and HA tests**

- Central member failure.
- PostgreSQL replication and promotion.
- PostgreSQL pair loss.
- Independent evidence production.
- Recovery and re-registration.
- Relevant bootstrap and authorization behaviour.

Clearly distinguish tests executed successfully from those blocked, deferred or not executed.

Do not claim active/active or failover assurance from single-primary PostgreSQL tests.

## 7. Engineering constraints

Continue using the established Harmonia architecture and implementation approach.

- Java 21.
- Maven.
- Jakarta EE/CDI where appropriate.
- Existing JGroups infrastructure.
- Existing replicated PostgreSQL authority.
- Existing Themis authorization contracts.
- No unnecessary frameworks.
- No duplicate operational authority.
- No unapproved architectural redesign.

Exercise normal engineering discretion within accepted contracts.

Avoid unnecessary refactoring outside the corrective scope.

## 8. Completion requirements

Before reporting completion:

1. Verify the surviving implementation after power loss.
2. Complete the outstanding authorised corrections where possible.
3. Run the relevant test suites.
4. Record reproducible test commands and results.
5. Identify any remaining acceptance gaps.
6. Preserve the existing Candidate 001 review and governance history.

Do not declare Candidate 001 accepted.

Acceptance remains with the Solution Architect following independent review.

## 9. Git restrictions

No Git release operations are authorised.

Specifically:

- Do not commit.
- Do not push.
- Do not merge.
- Do not tag.
- Do not reset or clean the repository.
- Do not discard staged or untracked work.

Preserve the existing index and working tree unless specific changes are required by the authorised implementation.

## 10. Completion report

Provide a concise engineering report covering:

1. **Recovery findings:** What survived the interruption?
2. **Implementation completed:** What was corrected or integrated?
3. **Tests:** Exact successful, failed, blocked and deferred verification.
4. **Architecture compliance:** Any outstanding contract concerns.
5. **Acceptance gaps:** What remains before independent review?
6. **Files changed:** Summary of implementation changes.
7. **Git status:** Confirm no unauthorised repository operations.

Continue implementation where authorised and technically possible.

**Do not stop merely because the previous session was interrupted. Recover the state, continue the work, and report genuine blockers only when they cannot be resolved within the accepted architecture.**
~~~~
