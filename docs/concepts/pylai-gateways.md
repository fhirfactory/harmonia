# Pylai Protocol Gateways Architecture

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Pylai External Interoperability Service](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)

```text
---------------------------------------------------------
```

Pylai represents the external boundary and protocol adaptation tier for the Harmonia platform.


```text
------- Legacy Content - Superseded ------- Finish ----
```

---

## 1. Subsystem Overview

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Pylai External Interoperability Service](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)
- [Server READ/SEARCH and governed change](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-broker-and-server)

```text
---------------------------------------------------------
```

Pylai translates external clinical messaging protocols (HL7 v2.x MLLP and FHIR R5 REST) into canonical Harmonia events and tasks:

```
[ External Systems ]
  ├── Inbound HL7 v2 (EMR/PAS)   ──► pylai-mllp-in   (:2575) ──► Petasos Queue
  ├── Outbound HL7 v2 (HIS/LIS)  ◄── pylai-mllp-out  (:8087) ◄── Petasos Queue
  └── External FHIR REST Clients ──► pylai-fhir-reg  (:8080) ──► Mnemosyne Clinical
```


```text
------- Legacy Content - Superseded ------- Finish ----
```

### Module Breakdown
- **`pylai-mllp-base`**: Core MLLP framing utilities, destination registries (`MllpDestinationRegistry`), Petasos event producers, and FHIR resource construction helpers.
- **`pylai-mllp-in`**: Spring Boot / Netty / Apache Camel MLLP server on port `2575` ingesting HL7 v2.4/v2.5 ADT, MFN, ORM, and ORU messages.
- **`pylai-mllp-out`**: Spring Boot / Netty / Apache Camel outbound dispatcher with synchronous HL7 ACK validation and independent destination egress queues (`petasos.queue.mllp.outbound.<endpoint-id>`).
- **`pylai-fhir-registry`**: Direct FHIR REST API gateway exposing canonical endpoints for clinical and provider registry resources.
- **`pylai-mllp-cli`**: CLI diagnostic utility for generating and transmitting synthetic HL7 v2 MLLP trigger events.

---

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Ingress Context and semantic processing](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)
- [Protocol progress versus authoritative acceptance](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance)

```text
---------------------------------------------------------
```

## 2. Inbound Gateway Pipeline & Ingress Dual-Write Handling (REC-001)

```mermaid
graph TD
    MLLP_REQ[1. External MLLP Request :2575] --> NETTY[Netty MLLP Frame Decoder]
    NETTY --> PARSE[HL7 Parser & Message Type Detection]
    PARSE --> SEC[Themis Ingress Authorization Gate]
    SEC --> BUILD[Build FHIR Communication & Task / Pragma]
    BUILD --> CACHE[Put Task into Mneme Cache]
    CACHE --> PUBLISH[Publish TaskEvent to Petasos Queue]
    
    PUBLISH -->|Success| ACK[Send HL7 AA ACK to Upstream Sender]
    PUBLISH -->|Failure / Exception| NACK[Send HL7 AE NACK to Upstream Sender]
    SEC -->|Deny / Unauth| REJ[Send HL7 AR Reject to Upstream Sender]
```

- **Guaranteed Durability Before ACK**: As remediated in REC-001, `IncomingAdtMessageProcessor` propagates Petasos publish exceptions to ensure an `AE` NACK is sent if the queue write fails, preventing silent message loss.

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [EgressHoros return before Context unloading](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-egress-handover)
- [Deferred protocol and outcome contracts](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L479)
- [Identity carriage, Themis enforcement and separate evidence responsibilities](../../enterprise-architecture/continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#architectural-content)

```text
---------------------------------------------------------
```

## 3. Outbound Gateway Pipeline & Granular Fan-Out Delivery (REC-002)

- **Dedicated Per-Destination Queues**: Prevents head-of-line blocking if one downstream system is offline.
- **Synchronous Remote ACK Validation**: Awaits remote MLLP ACK (`AA`, `AE`, `AR`) before completing egress task.
- **Destination Delivery Status Tracking**: Populates `Task.output` with structured `http://example.org/hie/destination-delivery-status` extensions capturing `destinationId`, `status`, `ackCode`, `timestamp`, and `errorMessage`.

```text
------- Legacy Content - Superseded ------- Finish ----
```
