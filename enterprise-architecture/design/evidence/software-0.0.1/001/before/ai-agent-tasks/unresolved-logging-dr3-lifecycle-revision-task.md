<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Incorporate the Logging DR-3 lifecycle and recovery decisions

Task-Issued-At: UNRESOLVED

The interaction exposes the instruction but no attributable instruction-entry
timestamp. The original event time and filename prefix require Solution
Architect treatment.

**Target and iteration** · [software-0.0.1/001][hcrl]. Originating HEAD
`131240d49d6782917bb6b639db694c255d66b1d9`, accepted RAD 1.1.40 and
software 0.0.0. Draft 000.008 and BL-0012 revision 000.005 are preserved
at their source paths. The [reviewed Test Plan revision 000.003][plan]
and [previous pending HCRL][prior] are recoverable from their exact
addition patches. Prior Task, Report and evidence records remain in place.

## Operative instruction

```markdown
Please update the Logging architecture, implementation backlog, Test Plan and pending HCRL to incorporate the Solution Architect's decisions resolving **DR-3 — Blocked-call lifecycle and exhausted persistence recovery**.

### 1. Documents

Prepare governed successors to:

1. `DRP-Harmonia-Logging-Architecture.Draft.000.008.md` → **Draft 000.009**
2. `BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.005.md` → **v000.006**
3. `enterprise-architecture/testing/plans/logging-test-plan.md` → next revision
4. `enterprise-architecture/design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md` → update the existing review iteration

Preserve all reviewed predecessors, provenance, established test identifiers and existing architectural decisions.

### 2. DR-3A — Synchronous Logging during shutdown

The Solution Architect has agreed to the following contract:

**Orderly application shutdown SHALL provide a configurable, bounded grace period for completing outstanding synchronous LogEvents.**

During this period:

- Outstanding WARN/ERROR LogEvents may complete normally only upon receipt of their valid, correlated Log-Central application acceptance acknowledgement.
- Shutdown must not manufacture successful delivery.
- Transport acknowledgement, console output or expiration of the shutdown period cannot establish successful acceptance.
- When the grace period expires, outstanding synchronous operations terminate with an explicitly **unconfirmed** outcome.
- Forced termination provides no guarantee of delivery or completion.
- PHI-safe essential shutdown diagnostics remain available through the independent Local-Logger path.

Distinguish normal operation from the explicitly bounded shutdown lifecycle.

The shutdown contract must not introduce arbitrary timeouts or silent abandonment during ordinary synchronous Logging operation.

Junie retains discretion over the internal lifecycle, cancellation and concurrency mechanisms.

### 3. DR-3B — Exhausted persistence recovery

The Solution Architect has agreed that **permanent loss of an already-acknowledged LogEvent is permissible following an unrecoverable infrastructure failure**, subject to explicit reporting and accurate outcome classification.

The required contract is:

- Log-Central assumes responsibility for an accepted event before acknowledging it.
- Log-Central retains responsibility throughout recoverable persistence failures.
- Recovery and retransmission continue while recovery remains feasible, subject to bounded capacity and backpressure.
- Exhaustion of bounded capacity must propagate pressure to upstream producers.
- Permanent loss is permissible only when the event cannot be recovered following an unrecoverable failure.
- Permanent loss SHALL NOT be silent.
- Confirmed loss must be reported through available, PHI-safe diagnostic channels and exposed as qualified operational evidence for later Kybernetes integration.
- Log-Central acceptance must never be represented as confirmed PostgreSQL persistence.
- An indeterminate transaction outcome must not be classified as confirmed loss or confirmed commit without supporting evidence.
- Duplicate-tolerant replay remains permissible where the event contract supports safe recovery.

Preserve the distinction between:

1. Log-Central acceptance.
2. Pending persistence.
3. Confirmed commit.
4. Confirmed rollback.
5. Indeterminate persistence outcome.
6. Confirmed permanent loss.

Do not introduce mandatory durable local satellite journals, exactly-once delivery or new persistence infrastructure without separate architectural authority.

### 4. Update the Test Plan

Preserve all existing stable test identifiers and vector bindings.

Extend or refine the maintained Test Plan to verify the new lifecycle and recovery contracts.

**Shutdown verification**

Cover:

- Graceful shutdown with outstanding synchronous LogEvents.
- Valid acknowledgement during the grace period.
- No acknowledgement before grace-period expiry.
- Interrupted synchronous calls.
- Forced termination.
- Independence of PHI-safe shutdown diagnostics.
- No false delivery success or ordinary-operation timeout regression.

**Persistence verification**

Cover:

- Recoverable PostgreSQL write impairment.
- Recovery following database HA failover.
- Sustained impairment and bounded backpressure.
- Unrecoverable persistence failure.
- Explicit reporting of confirmed permanent loss.
- Indeterminate commit outcomes.
- Duplicate-tolerant replay where applicable.
- Accurate distinction between receipt, commit, uncertainty and loss.

Tests must verify observable outcomes rather than implementation-specific methods.

Use actual PostgreSQL HA infrastructure where necessary to establish integration behaviour. Controlled fixtures may exercise otherwise difficult failure conditions, but must be identified as fixture evidence.

Do not claim that an artificial failure proves an actual unrecoverable PostgreSQL condition.

### 5. Preserve existing architectural decisions

Do not reopen or weaken:

- Structured, explicitly permitted PHI-safe operational Logging.
- Zero-PHI enforcement before console output and distributed admission.
- Independent PHI-exclusion validation at retrieval.
- The Logging Retrieval API as the Themis-enforcing Grafana PEP.
- No direct Grafana access to authoritative Logging PostgreSQL tables.
- Separate JGroups synchronous and asynchronous delivery domains.
- Log-Central application ACK semantics.
- JDBC-batched PostgreSQL persistence.
- Foundational subsystem independence.
- Kybernetes operational-control authority.
- Kleio Audit authority.
- Junie's implementation autonomy.

### 6. HCRL and governance

Update DR-3 to record both Solution Architect decisions and the exact candidate revisions implementing them.

Retain the other Decision Reviews and unresolved governance matters.

Do not silently declare acceptance of DR-1, DR-2, DR-4, DR-5 or DR-6, or complete the HCRL.

Identify any genuine architectural conflicts introduced by the new contracts.

Follow the established Software Development Praxis and Architecture review requirements.

**Do not begin implementation. Do not stage, commit, merge, tag or push.**

Return the revised DRP, Backlog Item, Test Plan and pending HCRL for Solution Architect review.
```

[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[plan]: ../logging-test-plan-000.003-reviewed-source.patch
[prior]: ../hcrl-software-0.0.1-001-before-lifecycle-direction.patch
