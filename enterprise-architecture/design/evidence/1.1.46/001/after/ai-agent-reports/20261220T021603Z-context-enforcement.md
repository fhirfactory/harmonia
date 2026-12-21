Report-Produced-At: 2026-12-20T02:16:03.233612Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Operational context enforcement · DR-1 §11.2

[Direction](../../before/ai-agent-tasks/UNRESOLVED-sequential-review.md) · [Pending DR-1](../../../../../review/1.1.46/hcrl-1.1.46-001.pending.md#dr-1).
Architecture 1.1.45, e8563a76a6ca10dcd55f17a1534619ad98e5aaf9 plus existing working changes.
Separate architecture expenditure. BL-0015 remains paused with 70 preserved.

## Finding

The [accepted Themis model](../../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation)
distinguishes the policy envelope from operating context. The [source inspection](../inspection.md)
and renewed inspection of PolicyAdjudicator, RegisteredRequestContextFactsProvider,
RequestValidator and CompleteItemAdjudicator show registration validates context facts.
The grant matcher compares information and function within complete profile items.
Thus distinct valid registrations with equivalent facts do not by themselves establish different rights.
The following shared pairs in the release inventory are review candidates. A shared pair alone
does not prove a policy defect or establish that rights must differ.

| Consumer | Examples sharing information and action | Compatibility and verification |
| --- | --- | --- |
| Themis 0.0.0 | Passport issue, renewal, revocation, selected Role change and Role eligibility grant/revoke share roleEligibility CHANGE. Satellite poll and heartbeat share authorityCurrency ACCESS. | Review CentralOperationPolicy and Bootstrap bindings, generator, snapshots, policy validation and Central/Satellite adjudication. Preserve restricted bootstrap and authenticated host facts. Test permitted recovery with ordinary administration withheld, including revision transitions. |
| Echo 0.0.1 | Sync admission, async admission and acknowledgement share echoOperationalEvent CHANGE. Retrieval uses ACCESS. | Review Satellite ThemisOperationAuthoriser and Central ThemisOperationGate against actual invocation and direction. Retain correlated ACK, ordinary backpressure, scoped retrieval and privacy. Prove an admission grant cannot independently confer a restricted ACK right. |
| Kybernetes 0.0.2 | Target activation/rollback, global hold/recovery, registration/deregistration/heartbeat/observation, and metrics/state reads share pairs within each group. | Reconcile all 13 registrations, HostLocalThemisSatellite and KybernetesHostRequestFacts with OAM and both mesh bindings. Verify actual route, participant and scope independently of freshness/location. Test read, control and recovery separation with Java and Python. Retain existing K03 restrictions. |
| Kleio 0.0.3 pending | Exact resubmission is the same submission purpose. | Remove artificial purpose targets from proposed vocabulary at incorporation. Map each actual information/resource concept and action to trusted operation facts. Recheck all permissions on retry. Verify source-specific restrictions and destination independently. |

## Material proposal returned for explicit disposition · unresolved

Should Themis policy be able to constrain a complete profile item's applicability
to an explicitly governed set of registered interaction contexts where rights differ?
Recommend this additional restrictive condition on the same complete item, with no
independent grant. Registration alone authenticates no intent. Bind the actual host
operation, recipient and provider to the release context. Validate that binding
before evaluation and recheck at enforcement. An identity, context string or a
different profile item cannot supply a missing component. Preserve every existing
information, action, exact IU, temporal, location and grouped-decision constraint.
Where existing checks already distinguish all required rights, retain them.

This would extend the policy model. A host-only check cannot represent differing
policy grants for the same information and function across all providers.
No extension has been accepted. Seek Solution Architect disposition under DR-1
before implementation. §11.2 resolves semantic separation only.

## Migration and assurance if approved

Inventory current policies and actual intended grants per consumer. Preserve
unchanged behaviour on the existing baseline. Explicitly map legacy items to
approved contexts for a revised baseline. Missing context restrictions cannot
silently become universal. Bind policy and dictionary revisions to supported
evaluators. An older reader ignoring the new restriction could widen access.
Withhold affected activation on mixed unsupported versions, unknown terms or
unsafe rollback. Verify signed snapshot validation, restart, stale caches,
revocation and Central/Satellite parity. No automatic grant for a newly registered
operation.

For each differentiated pair keep identity, concept, action and other facts fixed.
Permit one context and deny the other, then invert. Test swapped valid context,
unregistered context, missing evidence, cross-item pooling and independent provider
denial. Demonstrate unchanged access for unaffected approved profiles. Trace to
BL-0010–0015 and the [existing test and gate mapping](../inspection.md#impact).
Static review only. No runtime verification, policy migration, incorporation or
publication. The exact consumer rights matrix requires owner evidence and disposition.
