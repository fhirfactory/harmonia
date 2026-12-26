# Harmonia architectural security principle

**Reasonably Hard Shell, Early Detection & Reporting, Defence-in-Depth.**

The Solution Architect has accepted this principle across Harmonia. This
scratchpad records it under the branch-scoped engineering dispensation for
`feature/BL-0016-Mechane-Foundation`. **Formal incorporation into the Enterprise
Architecture is pending the consolidated architecture reconciliation exercise.**

## Reasonably Hard Shell

Establish a robust perimeter using standards-based authentication and
encryption, deployment isolation, network access controls and credential
protection. Use the security capabilities of the target deployment
infrastructure wherever they meet the identified need. Avoid duplicating
those controls inside Harmonia without a risk-based justification.

## Early Detection & Reporting

Continuously assess infrastructure membership, identity, operational wellbeing
and behaviour. Detect and promptly report unexpected, inconsistent, unauthorised
or potentially malicious activity. Reject it where possible. An inability to
reject an event does not remove the obligation to report it.

| Responsibility | Operational purpose |
| --- | --- |
| Kybernetes | Monitor membership, topology and wellbeing so operators can identify unexpected changes and affected components. |
| Echo | Provide actionable operational diagnostics without exposing PHI or credentials. |
| Kleio | Retain durable audit evidence where required by policy. |

Logging and auditing have distinct purposes. An Echo diagnostic does not
discharge a Kleio audit obligation.

## Defence-in-Depth

Apply independent controls throughout the architecture to limit the effects
of failure or compromise of any one control. Enforce component ownership and
access boundaries to limit a compromised component’s reach into other
components and information assets. Themis retains functional authorisation.
Authentication at one boundary never grants unrestricted authority at another.

## Architectural consequences

Kubernetes is the target product deployment model. Standalone and
container-based engineering deployments shall retain applicable security
controls. Select controls in proportion to identified risks, the operational
environment and the capabilities of the available infrastructure.

Identify and assess residual risks explicitly, including the consequences of
compromise and the limits of detection. No individual security mechanism
provides absolute protection. The [Mechane-Mesh trust model](Todo-MechaneMesh-01.md#mesh-trust)
records one application of this principle and the residual risk it retains.
