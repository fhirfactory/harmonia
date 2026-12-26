# Mechane-Mesh Corrective Increment 01

26 December 2026 · Solution Architect assignment · BL-0016 branch engineering

The Solution Architect authorised this structural refactoring under the continuing
[Mesh engineering scope](Todo-MechaneMesh-01.md). Increment 1 retains its
[qualified engineering acceptance](Mechane-Mesh-Increment-01-engineering-notes.md).
[Increment 2](Mechane-Mesh-Increment-02-engineering-notes.md) remains on hold.
Submit the result for Solution Architect review and stop.

## Allocation

Replace the Java monolith at [mechane-mesh](../../mechane/mechane-mesh/)
with a packaging-only Maven aggregator and two child jars. Keep the native
Python participant alongside them, outside the Maven reactor. Java packages
share the prefix `net.fhirfactory.harmonia.mechane.mesh`.

| Directory | Package | Responsibilities and direct dependencies |
| --- | --- | --- |
| `mechane-mesh-node` | `.node` | MeshNodeController, MeshNodeEndpoint, DomainRoutes, Exchanges, Listeners, MeshEvents, MeshListener, MeshTrust, NativeChannel, NativeParcels and ParcelCodec. Use Mechane-Foundation, JGroups and Jackson CBOR. |
| `mechane-mesh-bridge` | `.bridge` | MeshBridge, BridgeResources, MeshRepeater and WebSocketGateway. Depend on Node, declare JGroups for router use and keep Undertow exclusive to Bridge. |
| `mechane-mesh-node-python` | `mechane_mesh` | Native participant and wire codec under `src/main/python`, tests and live drivers under `src/test/python`, pinned `requirements.txt` at module root. No Java runtime dependency for participation. |

Keep configuration and messaging models in Calliope. Preserve acyclic
dependencies. Replace cross-package access with documented operations for
forwarding, shared trust and observations. Keep route mutation and native
transport internals private to Node. Keep gateway sessions, repeater operation
and plant composition in Bridge. Reuse the existing codec. Refer changes to
behaviour or substantive design to the Solution Architect before proceeding.

## Preservation and verification

Preserve the existing lifecycle including known deficiencies, functional
behaviour, security checks, CBOR, configuration and identity semantics, test
assertions and historical evidence. Leave [Q01–Q20](Investigation-MechaneMesh-EngineeringQuality-01.md#8-classified-findings-register)
open. No MeshManagement, lifecycle realignment, functional remediation,
Increment 3 or Git operations.

Relocate fixtures and update classpaths. Run the 685 Java cases, Python
unit tests, both live drivers including interoperability, authentication,
negative identity, recovery and shutdown, strict JavaDoc and dependency
and cycle checks. Distinguish new failures from existing qualifications in
the [engineering submission](Mechane-Mesh-Corrective-01-engineering-notes.md).
