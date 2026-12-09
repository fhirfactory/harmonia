Task-Issued-At: 2026-12-04T02:08:34.156Z

Event source: Codex system rollout 01a23e6e-e291-7302-a2c0-38c2c9cc4aac, user response_item carrying the operative Solution Architect instruction

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Allocate and verify Architecture 1.1.28 Stage 2

The Solution Architect accepts the Stage 1 result with its recorded
qualifications and authorises a single 1.1.27 → 1.1.28 patch increment and the
three governed publication destinations. This continues the existing
[pending HCRL 1.1.28/001](../../../../../review/1.1.28/hcrl-1.1.28-001.pending.md)
and the [Stage 1 result](../../after/stage-1/validation-results.json). The
registered predecessor is [Architecture 1.1.27/002](../../../../../register/1.1.27/hcrl-1.1.27-002.complete.md)
at `b9f93574f73d0758f56917a648de3e8c0c51ad0e`. The operative instruction follows.

`````text
````
# Codex Task — Architecture 1.1.28/001, Stage 2

## Authorisation

The Solution Architect explicitly authorises the **single Architecture release increment from 1.1.27 to 1.1.28**, together with generation of the governed 1.1.28 publications.

Stage 1 has been accepted with its recorded qualifications.

## Required actions

1. Verify the accepted Stage 1 changes remain unchanged and match their approved postimages.

2. Confirm that Architecture 1.1.27 is the current release and that HCRL 1.1.27/002 is registered as complete.

3. Execute the governed release increment exactly once:

   ```bash
   python3 -B enterprise-architecture/tooling/architecture_release.py bump --expect 1.1.27
   ```

4. Verify the resulting release metadata:
   - `version: 1.1.28`
   - `previous_version: 1.1.27`

5. Regenerate the root Continuum Manifest and the governed Architecture 1.1.28 publications:
   - ArchiMate Exchange.
   - Continuum reader and associated catalogue.
   - Continuum RAD narrative.

6. Publish only to the governed Architecture 1.1.28 destinations specified in the accepted incorporation proposal.

7. Verify:
   - Canonical Markdown authority and source bindings.
   - Exchange schema, references and deterministic generation.
   - Architectural identities, relationships, endpoints and Views.
   - Navigation, reader and narrative integrity.
   - Release and publication correspondence.
   - Preservation of the frozen Architecture 1.1.25 publications.
   - Preservation of both Final.003 source versions and their accepted provenance.

8. Retain the accepted qualifications:
   - Previously characterised strict Archi transport differences.
   - Broader tooling timeout.
   - Inherited historical-identity diagnostic failure.
   - Historical ArchUnit zero-test outcome.
   - Original Task provenance qualifications and supplementary recovered timestamps.

## Stop conditions

Stop and report any unexpected changes, failed mandatory validation, release identity conflicts or deviations from the authorised scope.

## Explicit restrictions

- Do not perform another release increment.
- Do not introduce additional architectural changes.
- Do not complete HCRL 1.1.28/001.
- Do not commit, push or merge.
- Do not begin Architecture 1.1.29 incorporation.

## Deliverable

Return the exact resulting Architecture 1.1.28 release state, publication inventory, validation evidence and changed-file inventory.

**Stop at the HCRL closure approval boundary.**
````
`````
