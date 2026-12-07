# Concept: Pylai `[IMPLEMENTED]`

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Pylai External Interoperability Service](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)

```text
---------------------------------------------------------
```

Pylai is Harmonia's protocol gateway subsystem, managing the external network boundary, protocol adapters, wire framing, and message translation between external hospital protocols (HL7 v2.x MLLP, FHIR R5 REST) and internal canonical task streams.


```text
------- Legacy Content - Superseded ------- Finish ----
```

---

## 1. Classical Metaphor & Etymology `[IMPLEMENTED]`

- **Greek Term**: *Πύλαι* (Pylai, plural of *πύλη*)
- **Etymology**: Ancient Greek noun referring to the great gates of a city, fortress, or mountain pass (e.g., *Thermopylae* — the Hot Gates).
- **Mythological & Historical Context**: In the Greek world, the *pylai* were the vital checkpoints where visitors, merchants, and messengers entered a polis. The gates were heavily guarded; sentinels verified the traveler's identity, collected duties, and ensured that hostile forces or pestilence were barred from the civic interior.
```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Pylai External Interoperability Service](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)
- [Identity carriage, Themis enforcement and separate evidence responsibilities](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)

```text
---------------------------------------------------------
```

- **Architectural Rationale**: Pylai guards the perimeter of the Harmonia cluster. It is the sole entry and exit point for external clinical systems. Like the ancient gatekeepers, Pylai enforces perimeter security (via Themis), strips away external framing, verifies payload integrity, and ensures that no message passes into the internal messaging backbone without proper registration and guaranteed delivery acceptance.

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Pylai External Interoperability Service](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)
- [Ingress Context and semantic processing](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)
- [Protocol progress versus authoritative acceptance](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)
- [Server READ/SEARCH and governed change](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-broker-and-server)

```text
---------------------------------------------------------
```

## 2. Architectural Definition `[IMPLEMENTED]`

Pylai comprises three primary functional gateways:

```
+---------------------------------------------------------------------------------------+
|                                    PYLAI SUBSYSTEM                                    |
+---------------------------------------------------------------------------------------+
|                                                                                       |
|   +---------------------------------------+   +------------------------------------+  |
|   |         INBOUND MLLP GATEWAY          |   |       OUTBOUND MLLP GATEWAY        |  |
|   |            (pylai-mllp-in)            |   |          (pylai-mllp-out)          |  |
|   |                                       |   |                                    |  |
|   | * TCP Listener on Port 2575           |   | * Dedicated Egress Queue Consumers |  |
|   | * Netty MLLP Byte Framing (\x0b..\x1c)|   | * Dynamic Destination Registry     |  |
|   | * HL7 v2 Parser (ADT, ORU, ORM, MFN)  |   | * Remote MLLP Socket Dispatchers   |  |
|   | * Dual-Write Safety (REC-001)         |   | * Fan-Out Telemetry (REC-002)      |  |
|   | * Synchronous AA/AE ACK Generation    |   | * Remote ACK Validation            |  |
|   +---------------------------------------+   +------------------------------------+  |
|                        |                                         ^                    |
|                        v                                         |                    |
|   +--------------------------------------------------------------------------------+  |
|   |                           FHIR REST REGISTRY GATEWAY                           |  |
|   |                             (pylai-fhir-registry)                              |  |
|   |                                                                                |  |
|   | * High-Throughput HTTP REST API Gateway on Port 8080                           |  |
|   | * Provider Registry Lifecycle Operations (Practitioner, Organization)          |  |
|   | * Themis Ingress Policy Evaluation Gate                                        |  |
|   +--------------------------------------------------------------------------------+  |
|                                                                                       |
+---------------------------------------------------------------------------------------+
```

1. **Inbound MLLP Gateway (`pylai-mllp-in`)**: Terminates incoming TCP connections, parses HL7 v2 messages, verifies authorization via Themis, writes initial state to Mneme, and enqueues tasks to Petasos before emitting an `AA` acknowledgment.
2. **Outbound MLLP Gateway (`pylai-mllp-out`)**: Consumes dispatch events from dedicated per-destination Petasos queues (`petasos.queue.mllp.outbound.<endpoint-id>`), establishes outbound MLLP connections to downstream hospital systems, transmits messages, and awaits synchronous remote acknowledgments.
3. **FHIR REST Registry Gateway (`pylai-fhir-registry`)**: Exposes RESTful endpoints for Provider Registry master entities, evaluating Themis authorization before querying or mutating clinical storage.

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

## 3. Ownership Boundaries `[IMPLEMENTED]`

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Pylai External Interoperability Service](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)
- [Ingress Context and semantic processing](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)
- [Protocol progress versus authoritative acceptance](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)

```text
---------------------------------------------------------
```

### What Pylai Owns
- TCP socket binding, connection lifecycle, and Netty channel management on MLLP port `2575`.
- MLLP byte framing (`0x0B` start block, `0x1C 0x0D` end block).
- HL7 v2.x parsing and mapping into FHIR `Communication` resources and `Task`/`Pragma` models.
- Upstream MLLP acknowledgment generation (`AA`, `AE`, `AR`).
- Outbound MLLP connection pooling, remote socket management, and delivery timeout handling.
- Egress queue bindings and destination-specific dispatchers (`pylai-mllp-out`).
- Ingress REST API endpoints for Provider Registry search and lifecycle operations (`pylai-fhir-registry`; see ADR-020).
- Synthetic HL7 v2 CLI load generation and testing tool (`pylai-mllp-cli`).


```text
------- Legacy Content - Superseded ------- Finish ----
```

### What Pylai Explicitly Does NOT Own (Anti-Responsibilities)
- Durable relational database schema management or direct SQL queries (owned by Mnemosyne).
- Long-running multi-stage workflow sequence orchestration (owned by Energeia).
- Security policy definition or authority resolution logic (delegated to Themis).
- Internal cluster message queue broker management (owned by Petasos).

---

## 4. Key Architectural Guarantees `[IMPLEMENTED]`

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Ingress Context and semantic processing](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)
- [Protocol progress versus authoritative acceptance](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)

```text
---------------------------------------------------------
```

### Ingress Dual-Write Safety (REC-001) `[IMPLEMENTED]`
Pylai guarantees that no HL7 `AA` (Application Accept) acknowledgment is returned to an external sender until the message has been successfully accepted by the downstream Petasos queue and Mneme cache. If publishing fails (e.g., broker disconnect), Pylai catches the exception, rolls back ephemeral state, and returns an `AE` (Application Error) NACK, instructing the sender to retry.

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Identity carriage, Themis enforcement and separate evidence responsibilities](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)
- [EgressHoros return before Context unloading](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-egress-handover)
- [Deferred protocol and outcome contracts](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L479)

```text
---------------------------------------------------------
```


```text
------- Legacy Content - Superseded ------- Finish ----
```

### Destination Fan-Out Telemetry (REC-002) `[IMPLEMENTED]`
When messages are fanned out to multiple outbound systems, `pylai-mllp-out` reports granular per-destination delivery status (`SENT`, `ACKED`, `FAILED`, `TIMEOUT`) into `Task.output` extensions, ensuring full end-to-end auditability.

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

## 5. Key Classes & Modules `[IMPLEMENTED]`

| Component | Module Name | Technology | Key Classes | Status |
| :--- | :--- | :--- | :--- | :--- |
| **MLLP Foundation** | `pylai-mllp-base` | Java 21, Netty | `MllpFrameDecoder`, `MllpFrameEncoder`, `MllpDestinationRegistry` | `[IMPLEMENTED]` |
| **Inbound Gateway** | `pylai-mllp-in` | Spring Boot 3.2.5, Netty, Camel | `IncomingAdtMessageProcessor`, `PylaiMllpInApplication` | `[IMPLEMENTED]` |
| **Outbound Dispatcher** | `pylai-mllp-out` | Spring Boot 3.2.5, Netty, Camel | `OutboundMllpDispatcher`, `OutboundTaskResourceBuilder` | `[IMPLEMENTED]` |
| **FHIR REST Gateway** | `pylai-fhir-registry` | Spring Boot 3.2.5, HAPI FHIR | `FhirRegistryRestGateway`, `ProviderRegistryEndpoint` | `[IMPLEMENTED]` |
| **MLLP Testing CLI** | `pylai-mllp-cli` | Java 21 CLI (Picocli) | `MllpTestClientCommand`, `SyntheticAdtSender` | `[IMPLEMENTED]` |
