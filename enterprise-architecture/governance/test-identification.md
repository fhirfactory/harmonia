<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Test Identification Convention

**Standing** · Part of the [accepted Architecture 1.1.30/001](../design/register/1.1.30/hcrl-1.1.30-001.complete.md#dr-2).

## Identifier format and ownership

A Test Case uses `<SUBSYSTEM>-<FUNCTIONAL-AREA>-<SEQUENCE>`. Use stable
uppercase subsystem and functional-area codes and a zero-padded four-digit
decimal sequence. Examples include `THEMIS-AUTHZ-0001` for authorisation,
`THEMIS-PASS-0001` for Passport lifecycle, `THEMIS-CENT-0001` for Central
operations, `THEMIS-SATL-0001` for Satellite operations and
`HARMONIA-AVAIL-0001` for solution-wide availability.

The owning Test Plan manages its sequences and checks the full identifiers for
uniqueness across maintained plans. Retain identifiers across plan revisions and
software releases. Retain retired identifiers in the owning plan's history so
they cannot be reused. A case reference in another plan cites the owned case.
Functional areas describe the behaviour being verified. Software releases,
execution runs and test levels do not form part of an identifier.

A parameterised Test Vector uses `<TEST-ID>.<VECTOR>`, for example
`THEMIS-AUTHZ-0001.01`. Use decimal vector numbers padded to at least two
digits. The owning plan records the full identifier and the single defined test
condition it denotes before execution. The binding is permanent across plan
revisions and independent of presentation order. Assign each new condition a
previously unused number under its case. Retain retired vector identifiers with
their original conditions in the owning specification or its recorded history,
and never reassign them. Report each executed vector individually using the
full identifier from the binding.

## Specification and execution identity

| Record | Identity and use |
| --- | --- |
| Test Plan | Cite the maintained plan and its exact revision. The [System Test Plan](../testing/plans/system-test-plan.md) references subsystem plans. |
| Test Case | Cite its stable case identifier. The owning subsystem plan retains component-specific cases that contribute to solution-wide verification. |
| Test Vector | Cite its parent case and the dot-separated number bound to its defined condition. |
| Test execution and result | Record the exact candidate, plan revision, case or vector identifier, execution reference and observed result in the applicable HCRL iteration. For software apply the [software preservation boundary](software-development-praxis.md#software-preservation-boundary) to implementations and execution artefacts. Repeated runs create separate execution observations under the same case or vector identity. |

Apply the [Software Development Praxis](software-development-praxis.md#engineering-artefact-locations)
for the maintained specification and candidate evidence locations. The
[Themis historical case correspondence](../testing/plans/themis-test-plan.md#historical-case-correspondence)
preserves the original Foundation identifiers and their maintained successors.
