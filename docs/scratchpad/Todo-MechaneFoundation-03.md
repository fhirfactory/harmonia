# Workshop composition within a ProcessingPlant

The Solution Architect approved these principles for branch engineering.
Retain them for consolidated reconciliation into the authoritative architecture.
This record authorises no further Workshop implementation or framework refactoring.

Workshop is the fundamental unit of functional capability composition within
a ProcessingPlant. Framework capabilities including MeshNode, Moirai,
ThemisSatellite, KleioSatellite, EchoSatellite and KybernetesSatellite are
realised as Workshops. Each Workshop has its own identity, configuration,
registration, lifecycle and operational state.

Constituent components realise functional capabilities and expose CDI service
interfaces. A consumer can use a CDI service independently of architectural
containment. Workshops need not act as functional service façades. Introduce
a separate Controller component only where coordination complexity warrants one.

Keep architectural containment, lifecycle management, resource ownership and
functional service consumption distinct. A service dependency alone establishes
none of the other three relationships.
