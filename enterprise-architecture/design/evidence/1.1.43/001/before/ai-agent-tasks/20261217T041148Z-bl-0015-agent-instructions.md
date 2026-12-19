<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — BL-0015 Audit Agent instructions and configuration

Task-Issued-At: 2026-12-17T04:11:48.845Z

Codex recorded this user message entering interaction 01a28201-b0c2-7fc3-bfda-e5e9a753bb32
at the UTC time above. This direction refines the [initial Task](20261217T031819Z-bl-0015-kleio-scope.md)
within pending Architecture 1.1.43/001. Branch `feature/BL-0015-Kleio-Implementation` at
`57ebcbdb8e02d57c4c24133886cf323cdd648884`. The operative wording follows verbatim.

```
Revise DR-1, DR-2 and proposed BL-0015 to incorporate
the following agreed Solution Architect refinements:

1. Explicitly incorporate AuditPriority, AuditGranularity
   and AuditLevelAssignment, including their established
   values and dispatch, filtering and batching semantics.

2. At instantiation, each Audit Agent obtains its
   component/module-specific configuration, including
   defaultPriority and granularityThreshold.

3. Extend each of the three agreed auditContent methods
   to accept AuditGranularity and AuditPriority.

4. Provide convenience overloads omitting AuditPriority,
   using the configured component-wide default.

5. The configured default is a fallback, not a minimum.
   Explicit invocation priority overrides that default,
   subject to governed mandatory capture obligations.

6. Evaluate invocation granularity against the configured
   threshold. A filtered optional capture is a no-op,
   not a failure.

7. MANDATORY capture bypasses granularity filtering,
   but never bypasses Themis.

8. Priority and granularity remain capture instructions,
   not AuditParcel attributes.

Preserve the existing agreed AuditParcel model, subsystem
boundaries and authoritative persistence semantics.

Update the pending HCRL, Architecture Review and proposed
Backlog Item. Preserve Draft 004 unchanged as review input.

Return the revised review for Solution Architect
adjudication. Do not commence implementation or modify
Git state.
```

## Prior reviewed material

The three untracked proposals are preserved byte for byte as historical inputs.
The following paths are relative to enterprise-architecture. Resolve embedded links
from the original paths. These copies confer no disposition.

- [design/review/1.1.43/hcrl-1.1.43-001.pending.md](../prior-to-agent-refinement/hcrl-1.1.43-001.pending.md.txt) · SHA-256 `2cca34133f9e616c755615c4fbcd170e104b2af5963695d6b3434510cc53abd1`
- [design/evidence/1.1.43/001/after/bl-0015-architecture-review.md](../prior-to-agent-refinement/bl-0015-architecture-review.md.txt) · SHA-256 `0590c82662c4c0f09160ba8897e08fdb16006ef6743bf7c51417451298109297`
- [backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md](../prior-to-agent-refinement/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md.txt) · SHA-256 `431b450fba4ddb375963098952abed4849559339ce13834cf573a6a3c75a9ccd`
