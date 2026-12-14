<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 002 final documentation corrections

Report-Produced-At: 2026-12-14T21:25:55.419070Z (UTC system clock at completed Report emission by Codex)

**ACCEPT DOCUMENTATION CHECKPOINT** · D2 and D3 pass. The [previous verification](20261214T093844Z-bl-0013-candidate-002-documentation-checkpoint-verification.md) established D1, D4 and D5, which are unchanged. No material documentation findings remain within this checkpoint. I recommend that the Solution Architect close it. The development hold and software acceptance remain separate decisions.

[Issued Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-final-documentation-corrections.md) · [Pending software-0.0.2/001](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md) · BL-0013 revision 000.004 · Architecture 1.1.42 · HEAD `a8a4436a83f05727d61859a57ed8a4223dc03f69`

Applied the accepted corrections under AGENTS.md, Architecture Governance, Review Praxis §§1/5, Change Provenance, Software Development Praxis §5 and Implementation Guide §§4.5/7.5. The wording preserves the distinct outcomes required by AX-14/15. No architecture or decision changed.

## Focused verification

Rechecked the source branches and exercised the previously verified Candidate 002 classes in memory with Java 21, a fixed clock and synthetic inputs.

- **D2 PASS** · Updated `kybernetes/README.md` 162–172 and `KybernetesHttpStateClient.java` 286–299. With compatible 14-field input, expiry returned `NO_GRANT / GRANT_EXPIRED` and host rejection returned `UNVERIFIED / GRANT_REJECTED_BY_HOST`. Both retained authority and cleared recovery proof. A latched SYSTEM_HALT preserved proof only on the accepted no-grant path. Successful installation preserved proof with an integrity hold alone. Clearing integrity removed permission, and the Agent source confirms an immediate repoll. See client 348–355, 387–396, HostProcessingGate 302–318, 419–425 and KybernetesAgent 261–274. The real 16-field response remains incompatible.
- **D3 PASS** · Updated `EssentialServiceAssessor.java` 44–48 and 145–150 against lines 93–132 and 163–185. One observer covering two members yielded INDETERMINATE, DEGRADED and AVAILABLE for zero, one and two functional members. Missing evidence alone yielded INDETERMINATE. Confirmed current loss yielded DOWN with another service missing or stale. NO_TARGET and duplicate-ID validation retained precedence.

## Integrity and scope

The JDK 21 compiler scanner produced identical before/after token counts and SHA-256 digests over token kinds and source lexemes. The first scanner launch combined incompatible release and module-export options. Running the same scanner with the JDK 21 default source level resolved the invocation issue.

| Java class | Tokens | SHA-256 before and after |
| --- | ---: | --- |
| KybernetesHttpStateClient | 4,218 | `074fc144abf1e0e54d2338793c44f33d0f7ed4799b680cf516acfc0412dd8005` |
| EssentialServiceAssessor | 1,448 | `f25434919e999e81f4725c1a2a79e00f3dddc63cef23ff81ebd783497208e835` |

Both files also matched byte-for-byte outside Javadoc. Targeted `javadoc --release 21 -private -Xdoclint:all,-missing` rendered both corrected classes successfully. No Maven, infrastructure or full review rerun.

Only the four specified passages changed across the 156 candidate paths. The prior report's manifest method yielded `2d30d0c51eea748b2b8f46b4f12209618d0737cb56ac6ef9d6604ac4f9879918` after correction. All 45 existing iteration evidence and review files, including DR-1–8, and the Git index matched their starting hashes. Only this Task and Report were added. No staging, commit, push or development resumption. Task issuance time and filename prefix remain **UNRESOLVED** for Solution Architect treatment before closure of the governed transition. Historical provenance is unchanged.
