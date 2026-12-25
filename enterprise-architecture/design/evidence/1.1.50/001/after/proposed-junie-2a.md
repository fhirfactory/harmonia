<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Proposed Junie assignment · BL-0016 · 2A only

Unissued. Replace the [earlier draft](../../../software-0.0.4/001/after/proposed-junie-increment-2.md)
for future planning only. Obtain applicable architecture adoption and explicit software
assignment identifying exact base, preserved I1 candidate, approved package/API and heartbeat
data decisions, accepted revisions of [000.004](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md),
[Note 000.002](../../../../../implementation/bl-0016-increment-2-design-note.v000.002.md)
and [Calliope 000.002](../../../../../testing/plans/calliope-test-plan.v000.002.md).
Confirm software-0.0.4/001 evidence boundary or its expressly authorised successor.
Record the actual issued Task and recheck drift. Preserve existing working changes.

Implement only JDK ProtectedResource with its checked timeout and eight operations,
then OperationalState, OperationalStatusEnum, ConfigurationObject and approved generic
heartbeat data in Calliope. Keep native/core packages unchanged. No CDI, component,
scheduler, provider, service, transport, loader or deployment work. Apply the
[Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md),
including newcomer explanations of ownership, failure and interruption and the
500-line exception rule. Preserve I1 and test adverse paths.

Run all PR, OS, CO and HB vectors and the plan's integrated gates with bounded waits.
Inspect dependencies and packaged classes. Map AC-6 value coverage and AC-11,
record exact source, configuration, commands, environment, executable observations,
limitations and outstanding criteria in software evidence and pending review.
Apply [Software Development Praxis](../../../../../governance/software-development-praxis.md).
Escalate missing authority and verification. Stop before 2B. No self-acceptance,
release, publication, deployment or Git transition.
