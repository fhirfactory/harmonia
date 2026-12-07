# Concept: Calliope `[IMPLEMENTED]`

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Calliope Models / DataSets](../../enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#architectural-content)
- [Deferred contracts and repository-rule reconciliation](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L454)

```text
---------------------------------------------------------
```

Calliope is Harmonia's foundational canonical data modeling, schema definition, and conversion library, responsible for establishing a uniform vocabulary and type-safe translations across all clinical integration domains.


```text
------- Legacy Content - Superseded ------- Finish ----
```

---

## 1. Classical Metaphor & Etymology `[IMPLEMENTED]`

- **Greek Term**: *Καλλιόπη* (Calliope)
- **Etymology**: Derived from *κάλλος* (kallos - beauty) and *ὄψ* (ops - voice), translating literally to "she of the beautiful voice."
- **Mythological Context**: In Greek mythology, Calliope is the eldest and most distinguished of the nine Olympian Muses (daughters of Zeus and Mnemosyne). She presided over eloquence, rhetorical beauty, and epic poetry (inspiring Homer's *Iliad* and *Odyssey*). In Hesiod's *Theogony*, she holds the highest rank among the Muses because she attends upon kings, granting them the gift of fair, persuasive, and authoritative speech that settles fierce disputes with gentle, clear words.
```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Calliope Models / DataSets](../../enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#architectural-content)
- [Deferred contracts and repository-rule reconciliation](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L454)

```text
---------------------------------------------------------
```

- **Architectural Rationale**: Healthcare integration is plagued by a "Tower of Babel" problem: PAS speaks HL7 v2.3, LMS speaks HL7 v2.5.1, modern EMRs speak FHIR R5 JSON, and legacy billing engines speak custom delimited files. Calliope is the "eloquent voice" that brings structural beauty, clarity, and canonical consensus to this disparate discourse, translating heterogeneous dialects into an authoritative, elegant common tongue.

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Calliope Models / DataSets](../../enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#architectural-content)
- [Deferred contracts and repository-rule reconciliation](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L454)

```text
---------------------------------------------------------
```

## 2. Architectural Definition `[IMPLEMENTED]`

Calliope serves as the foundational data contract library at the base of the Harmonia dependency hierarchy:

```
+---------------------------------------------------------------------------------------+
|                                  CALLIOPE FOUNDATION                                  |
+---------------------------------------------------------------------------------------+
|                                                                                       |
|   +---------------------------------------+   +------------------------------------+  |
|   |         CANONICAL ENVELOPES           |   |       HL7 v2 <-> FHIR CONVERTERS   |  |
|   |                                       |   |                                    |  |
|   | * ErgonEvent                          |   | * Adt2FhirMapper (ADT -> Patient)  |  |
|   | * ErgonPayload                        |   | * Mfn2FhirBundle (MFN -> Master)   |  |
|   | * ErgonReasonEnum                     |   | * Orm2FhirMapper (ORM -> Order)    |  |
|   | * HarmoniaTopics                      |   | * Oru2FhirMapper (ORU -> Results)  |  |
|   +---------------------------------------+   +------------------------------------+  |
|                        |                                         |                    |
|                        +====================+====================+                    |
|                                             |                                         |
|                                             v                                         |
|                   +---------------------------------------------------+               |
|                   |           PURE JAVA 21 DOMAIN CONTRACTS           |               |
|                   |   - Zero dependencies on higher Harmonia layers   |               |
|                   |   - Consumed by Pylai, Energeia, Themis, Hestia   |               |
|                   +---------------------------------------------------+               |
|                                                                                       |
+---------------------------------------------------------------------------------------+
```

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

## 3. Ownership Boundaries `[IMPLEMENTED]`

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Calliope Models / DataSets](../../enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#architectural-content)
- [Deferred contracts and repository-rule reconciliation](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L454)

```text
---------------------------------------------------------
```

### What Calliope Owns
- Canonical event envelopes and metadata structures (`ErgonEvent`, `ErgonPayload`, `ErgonReasonEnum`).
- Centralized Petasos topic and queue naming constants (`HarmoniaTopics`).
- Bi-directional conversion utilities between HL7 v2.x messages and FHIR R5 resources (`Adt2FhirMapper`, `Mfn2FhirBundle`, `Orm2FhirMapper`, `Oru2FhirMapper`).
- Shared domain models and DTOs utilized across multiple subprojects.


```text
------- Legacy Content - Superseded ------- Finish ----
```

### What Calliope Explicitly Does NOT Own (Anti-Responsibilities)
- Network sockets, MLLP framing, or HTTP endpoints (owned by Pylai).
```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Calliope nomenclature versus Themis semantics](../../enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#authorisation-nomenclature)
- [Externally provided authentication](../../enterprise-architecture/continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation)

```text
---------------------------------------------------------
```

- Security policy evaluation or identity assertions (owned by Themis).

```text
------- Legacy Content - Superseded ------- Finish ----
```

- Cache grid clustering or database connections (owned by Hestia).
- Task sequence orchestration or worker loops (owned by Energeia).
- Message broker connections (owned by Petasos).

---

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [Calliope Models / DataSets](../../enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#architectural-content)
- [Deferred contracts and repository-rule reconciliation](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L454)

```text
---------------------------------------------------------
```

## 4. Key Architectural Invariant: Pure Model Isolation `[IMPLEMENTED]`

Calliope sits at the absolute foundation of the codebase. It must remain pure and free from higher-level architectural dependencies:
- **Zero Inbound Harmonia Dependencies**: Calliope depends strictly on JDK 21, HAPI FHIR Structures R5 (`hapi-fhir-structures-r5`), Jackson Core/Databind, and Slf4j.
- It must **never** declare a dependency on Themis, Hestia, Petasos, Energeia, Pylai, Iris, Agora, or Paradeigma.

```text
------- Legacy Content - Superseded ------- Finish ----
```


---

## 5. Key Classes & Converters `[IMPLEMENTED]`

| Class Name | Target Standard | Transformation Mapping | Status |
| :--- | :--- | :--- | :--- |
| `Adt2FhirMapper` | HL7 v2 ADT $\leftrightarrow$ FHIR R5 | Maps PID/PV1 segments into `Patient` and `Encounter` resources | `[IMPLEMENTED]` |
| `Mfn2FhirBundle` | HL7 v2 MFN $\leftrightarrow$ FHIR R5 | Maps Master File Notifications into `Practitioner` / `Organization` | `[IMPLEMENTED]` |
| `Orm2FhirMapper` | HL7 v2 ORM $\leftrightarrow$ FHIR R5 | Maps pharmacy/lab orders into `ServiceRequest` resources | `[IMPLEMENTED]` |
| `Oru2FhirMapper` | HL7 v2 ORU $\leftrightarrow$ FHIR R5 | Maps pathology/lab results into `DiagnosticReport` / `Observation` | `[IMPLEMENTED]` |
| `HarmoniaTopics` | Petasos Addressing | Constant definitions for platform queues and topics | `[IMPLEMENTED]` |
| `ErgonEvent` | Canonical Envelope | Standardized event container carrying payload, reason, and sender info | `[IMPLEMENTED]` |
