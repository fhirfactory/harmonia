Report-Produced-At: 2026-12-09T02:48:26.071955Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Amendment — Themis Foundation corrective Test Report

- Target: `software-0.0.0/001`, pending HCRL DR-11
- Original Test Report: [`20261209T024558Z-themis-foundation-corrective-test-report.md`](../test-reports/20261209T024558Z-themis-foundation-corrective-test-report.md)
- Current candidate manifest: [`themis-foundation-candidate-baseline.v000.002.md`](../test-reports/themis-foundation-candidate-baseline.v000.002.md)
- Current aggregate SHA-256: `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`
- Task: [formal corrective implementation Task](../../before/ai-agent-tasks/20261209T0033Z-themis-foundation-corrective-implementation-task.md)

## Amendment scope

This subsequent Test Report record supersedes only the v000.002 candidate fingerprint printed in the original Test Report. The Task record's `Task-Issued-At` field was normalized from code-formatted text to the conventional unquoted ISO 8601 field; the event remains at the user-supplied minute precision `2026-12-09T11:33+11:00`, with seconds unavailable and not inferred. No implementation or test source bytes changed in this metadata normalization, and no functional tests were rerun. The earlier Test Report remains unchanged and is historical evidence for the preceding candidate fingerprint `522ca6de3f3042af7dcc2a9203dd70a9634ef6be1e8f846611f48cbbfee79c41`.

The final v000.002 candidate fingerprint is now `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`. The final Test Report remains the original report together with this amendment. Its case outcomes are unchanged: 605 unique unit/component tests and six live integration scenarios passed; 59 executable Test Plan cases PASS; five System Tests remain DEFERRED; supplemental assertions are reported under existing parent cases without stable-vector PASS under the Solution Architect's waiver. See the [original Test Report](../test-reports/20261209T024558Z-themis-foundation-corrective-test-report.md) for all detailed commands, environments, results and qualifications.

The accepted Test Plan revision `000.001`, the reviewed v000.001 baseline, source code and test code are unchanged by this amendment. HCRL DR-11 remains pending independent review and Solution Architect acceptance.