Task-Issued-At: 2026-11-30T09:41:01.788Z

Event source: Junie session index lastPromptAt for the operative BL-0008 implementation instruction entering this interaction

# Junie Task — BL-0008 Calliope InformationUnit Digest Implementation

**Assigned agent** · Junie

**Working branch** · `feature/BL-0008-Calliope-InformationUnit-Digest`

**Originating source** · `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`; Architecture `1.1.26`; software line `0.1.0-SNAPSHOT`.

**Accepted specification** · [BL-0008 revision 000.004](../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md), SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`.

**Governance boundary** · [Pending software HCRL 014](../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md). Candidate 001 is historical, unaccepted evidence and is not the implementation baseline.

## Operative instruction (verbatim)

# Junie Task — BL-0008 Calliope InformationUnit Digest Implementation

## 1. Authority

**Working branch:** `feature/BL-0008-Calliope-InformationUnit-Digest`

**Accepted specification:** `docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md`

**Accepted SHA-256:**
`49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`

**Governance:** `hcrl-software-0.1.0-014.pending.md`

**Architecture baseline:** `1.1.26`

**Software development line:** `0.1.0-SNAPSHOT`

The Solution Architect has formally accepted BL-0008 revision `000.004` as the implementation specification.

You are authorised to implement the accepted scope and prepare a candidate for review.

**Candidate 001 is historical, unaccepted evidence. Do not treat it as the implementation baseline.**

## 2. Objective

Implement the Calliope InformationUnit Digest and DigestMask contracts defined in the accepted BL-0008 specification.

The implementation must satisfy **AC-1 through AC-11** without extending the architecture or introducing unnecessary API functionality.

Use the accepted specification as the governing functional contract. Existing implementation conventions may inform how that contract is realised but must not override it.

## 3. Implementation scope

Implement the following coherent capabilities:

1. Immutable `DigestEntry` and `InformationUnitDigest`, including version-qualified keys, exact lookup, equality, immutable projections and defensive construction.
2. Immutable `DigestMaskCriterion` and `InformationUnitDigestMask`, including named criteria, paired mask matching, union filtering and reciprocal selection operations.
3. Fluent immutable modification methods and atomic batch operations, respecting strict preconditions and no-op behaviour.
4. InformationUnit integration, including detached Digest edits, same-UUID revision candidates, clone inheritance and empty minimum-metadata inheritance.
5. `InformationUnitDigestEntryNames`, initially supporting `Harmonia.Ingress.Interface`.
6. API documentation and focused automated tests covering the accepted contracts.

Preserve the existing InformationUnit identity, Managed Revision, provenance, lifecycle and security boundaries.

## 4. AC-2 implementation obligation

Establish and document a deterministic, fully qualified, version-sensitive Topic binding for `Harmonia.Ingress.Interface`.

The binding must be stable within the software release and independently testable.

Verify enum-to-Topic correspondence, exact lookup, absent values and version mismatch behaviour.

The actual qualified path and version are implementation choices delegated by the Solution Architect under DR-7. Record the selected binding in the implementation report.

## 5. Engineering requirements

- Target JDK 21 and the existing Maven module structure.
- Follow the Harmonia Implementation Guide and existing Calliope conventions.
- Preserve accepted `Topic` and `TopicMask` behaviour, including Boolean fail-closed matching.
- Preserve immutability and reject invalid construction or atomic updates without partial results.
- Avoid unnecessary convenience methods, duplicate selection APIs or unrelated model abstractions.
- Ensure potentially sensitive Digest values are not exposed through diagnostic `toString()` output.
- Keep information selection separate from Themis authorisation, Petasos subscription matching and Praxis forwarding decisions.

## 6. Verification

Provide automated tests demonstrating AC-1 through AC-11, including unhappy paths and edge cases.

Run:

- Relevant Calliope module tests.
- The applicable Maven reactor verification.
- Required architecture verification under the existing Software Development Praxis, reporting any coverage limitations explicitly.

Do not report unexecuted integration tests or unavailable architecture checks as passed.

Document the commands executed, results and any outstanding qualifications.

## 7. Deliverables

Produce a reviewable implementation candidate containing:

- Implementation source changes.
- Automated tests.
- Updated relevant API documentation.
- An implementation report mapping AC-1 through AC-11 to evidence.
- The chosen AC-2 Topic binding and its verification.
- A concise list of changed files and any known deviations or limitations.

Preserve the candidate and associated Task/Report evidence according to the repository's established development governance.

## 8. Restrictions

- Do not change the accepted BL-0008 specification.
- Do not modify accepted Topic/TopicMask semantics.
- Do not implement downstream subscription, Praxis forwarding, ingress-adapter population or unrelated features.
- Do not reopen settled architecture decisions.
- Do not silently resolve a genuine architectural contradiction through implementation.
- Do not commit or push without explicit authorisation.
- Do not mark the candidate, HCRL or software release accepted.

## 9. Completion condition

Present the implementation candidate, verification evidence and implementation report for independent review and Solution Architect disposition.

**Implementation is authorised. Acceptance, closure, commit and push are not authorised.**
