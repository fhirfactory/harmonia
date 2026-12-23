<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task Details — BL-0016 Increment 1 Documentation-only Corrective Activity

**Target:** prospective `software-0.0.4/001`, the development and evidence-management boundary designated for all three BL-0016 increments. This task covers only the separately authorized documentation correction to Increment 1; it is not a software release allocation or acceptance.

**Task-Issued-At:** UNRESOLVED. The issue context supplied local date/time `2026-12-23 19:15` without an offset or attributable system event timestamp. It is not substituted for the governed Task-Issued-At event; retain the unresolved filename prefix for Solution Architect treatment before closure.

**Authority and context:** the preceding [Increment 1 Task Details](UNRESOLVED-bl-0016-increment-1.md), the pending [software-0.0.4/001 HCRL](../../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md), BL-0016 revision 000.002, and the explicit corrective instruction below. The earlier limitation is recorded in DR-2; this task supplies implementation authority only for its documentation-only correction and verification.

**Originating state:** Architecture baseline `23065613a01afa858908926723505eb9e1c043af` on `feature/BL-0016-Mechane-Foundation`; source revision `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf` remains in the read-only HCIM repository. The exact Git index state at instruction entry was not captured; the first state inspection during this activity showed 169 staged additions. No staging command or other Git operation was performed by this corrective activity, and the observed index state was left unchanged.

## Operative instruction

````text
Undertake a documentation-only corrective increment for BL-0016 Increment 1.

### 1. Copyright and licensing

Ensure every imported Java source file, including test classes, carries the appropriate Harmonia copyright and SPDX licence header:

/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */

Preserve any existing copyright, attribution and licensing obligations.

### 2. JavaDoc

Complete JavaDoc across all imported production classes, interfaces, enumerations and records, including applicable:

- Class-level semantic descriptions.
- Attribute and enumeration-value semantics.
- Constructor and method documentation.
- Parameter, return-value and exception documentation.
- Constraints, invariants and relationships.

For ArchiMate types, document the architectural concept represented, grounded in the ArchiMate specification and the accepted Harmonia representation model.

For HCIM datatypes and supporting classes, document their established semantic purpose and constraints.

Avoid boilerplate, speculative semantics and documentation that simply restates identifiers.

### 3. Verification

Verify copyright header coverage, JavaDoc completeness and successful JavaDoc generation.

Confirm that all changes are strictly documentation-related and that executable Java semantics remain unchanged.

Re-execute the affected module tests and retain the results.

Update the Increment 1 implementation evidence and reconciliation register accordingly.

Do not modify executable code, change public contracts, commence Increment 2 or perform any Git staging, commit, push or branch transition.

Return a concise corrective implementation report.
````

**Application boundary:** comply with the Harmonia Implementation Guide, especially §§4.1–4.2, 4.5 and 7.5. Modify Java comments only; preserve declarations, method bodies, tests' assertions, source provenance and release/architecture state. Generate JavaDoc for the Calliope CIM production packages, rerun the Calliope module suite, and report any remaining verification or governance limitation. Do not commence Increment 2 or perform a Git operation.