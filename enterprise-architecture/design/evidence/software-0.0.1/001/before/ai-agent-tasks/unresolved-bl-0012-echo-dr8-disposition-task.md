Task-Issued-At: UNRESOLVED

Event source: The attributable system timestamp of this instruction entering
the agent interaction was unavailable in the supplied interaction context.
The timestamp and filename prefix remain unresolved for Solution Architect
treatment before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Record the Solution Architect’s DR-8 Echo retrieval scope dispositions

**Boundary** · Pending [software-0.0.1/001 DR-8][dr8], [BL-0012 revision
000.006][bl]. This Solution Architect follow-up dispositions the referrals and
questions raised after the [original B2 instruction][original] and directs
preparation for final review.

## Full operative instruction

````markdown
# Solution Architect Direction — DR-8 Echo Retrieval Scope

Record the following dispositions in pending Software HCRL `software-0.0.1/001`.

**R-1 — ACCEPTED AS COMPATIBLE**

The fixed, Role-defined Echo retrieval scope is not the deferred R3 Contextual Client Policy Filtering capability.

It is a static constraint on authorised historical records.

The R3 deferral remains unchanged. Do not introduce dynamic client-context filtering or additional contextual authorisation mechanisms.

**R-2 — ACCEPTED WITH QUALIFICATION**

The Role retrieval-scope property is a bounded extension of the existing Themis policy representation, not a separate Logging authorisation model.

Preserve the existing Themis Role, policy repository, signature, replication and adjudication authority.

Do not introduce a new policy model, repository or architectural component.

If exact-source verification identifies an explicit contradiction with accepted Architecture 1.1.41 or the accepted Themis model, refer that contradiction for Architecture-level review before implementation.

**Q-1 — ACCEPTED**

A valid, authorised query whose requested filters have no intersection with the Role's authorised retrieval scope returns an empty result.

Missing, invalid, expired, stale or unverifiable authorisation or scope must fail closed with an appropriate denial.

An empty result must not conceal an authorisation failure.

**Q-2 — ACCEPTED**

The Echo retrieval scope attaches directly to the root Themis Role. It is not inherited through AuthorisationProfiles.

**Q-3 — ACCEPTED**

Any change to a Role's authorised origin set or absolute historical interval requires a new governed Themis policy revision.

### Additional requirements

1. Authorisation and retrieval scope must originate from the same verified Themis policy revision.
2. Preserve the established policy-currency, Passport, revocation and fail-closed contracts.
3. Preserve existing policy revisions and their stored representations unless an explicitly authorised migration is necessary.
4. Maintain the absolute start-inclusive, end-exclusive interval semantics.
5. Update the maintained Logging Test Plan with the necessary verification obligations, following its revision and stable-identifier conventions.
6. Finalise the bounded Junie implementation instruction for DR-8.
7. Preserve the original instruction and provenance qualifications.

Do not implement software or declare BL-0012 accepted.

No Git staging, commit, merge, tag or push is authorised.

Return the completed DR-8 disposition and implementation instruction for final review.
````

[dr8]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-8
[bl]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[original]: unresolved-bl-0012-echo-retrieval-scope-direction-task.md
