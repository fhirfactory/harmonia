# Dokimasia — Assurance Framework Orientation

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [C20 — Dokimasia](../../enterprise-architecture/continuum/application/application-component/d739c75dffe2453081735710b285f03b.md)

```text
---------------------------------------------------------
```

Dokimasia is Harmonia's independent assurance framework responsible for coordinating governed assurance activity over a subject in accordance with the authoritative assurance architecture. It provides an orientation for downstream realisation of Health Service Assurance; detailed solution architecture and responsibility allocation remain to be derived.


```text
------- Legacy Content - Superseded ------- Finish ----
```

This page is an orientation/navigation artefact. Motivation, Strategy, the approved Business Architecture and later approved architecture remain authoritative over it. Under [AX-17](../../enterprise-architecture/governance/architectural-axioms.md#ax-17), a conceptual framework is not an established Application Component, deployable module or implementation allocation.

## Canonical Assurance Architecture

The [approved Health Service Assurance Strategy](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/02-strategy/capability-maps/health-service-assurance-derivation.md) traces the Motivation basis and capability realisation. The [approved Business Architecture](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/behaviours/health-service-assurance.md) defines the assurance semantics. Navigate there for:

- [Service Assurance Modeller](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/actors-roles/roles.md#L477) and [Service Guardian](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/actors-roles/roles.md#L503).
- [Approved assurance Functions](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/behaviours/health-service-assurance.md#L63).
- [Assurance Process Design, Assurance Process Execution and Assurance Process Reporting / Communication](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/processes/business-processes.md#L544).
- [Approved assurance Services](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/behaviours/health-service-assurance.md#L159) and [Interactions](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/collaborations-interactions/interactions.md#L982).

Dokimasia is associated with the downstream realisation of this architecture. This does not establish that Dokimasia owns or implements every Role, Function, Process, Service or Interaction. It may coordinate its own assurance activity without acquiring operational management of the subject being assured; the [approved conceptual finding](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/04-information-architecture/reviews/dokimasia-assurance-architectural-finding.md) records that boundary. Current Strategy and Business Architecture govern the subsequently reconciled assurance semantics.

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [C20 — Dokimasia](../../enterprise-architecture/continuum/application/application-component/d739c75dffe2453081735710b285f03b.md)
- [Domain05 — specialisation and reuse](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/candidate-system-map.md#L206)
- [C19 — DigitalTwin](../../enterprise-architecture/continuum/application/application-component/3f64d339648246e99e8866c8089f8960.md)

```text
---------------------------------------------------------
```

## Digital Twins and Execution

Dokimasia is associated with Harmonia's assurance / Digital Twin design space. The [general Digital Twin definition](../../enterprise-architecture/continuum/strategy/course-of-action/f601fe1f39a3447f8e9fb2cc4ffe9dee.md#entity-specific-operational-coordination) remains independent of AI, assurance, Dokimasia and any particular implementation mechanism. The [approved finding](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/04-information-architecture/reviews/dokimasia-assurance-architectural-finding.md#L113) explicitly does not establish Dokimasia as a Digital Twin or subtype. Detailed Dokimasia/Digital-Twin allocation remains to be derived.

[Praxis](../concepts/praxis.md), [Ergon / Ergo](../concepts/ergon.md) and [Ponos](../concepts/ponos.md) document general execution concepts. The [Dokimasia / Assurance Praxis / Ponos execution relationship](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/04-information-architecture/reviews/dokimasia-assurance-architectural-finding.md#L126) remains architecturally unresolved; these links supply no execution allocation.


```text
------- Legacy Content - Superseded ------- Finish ----
```

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [C27 — AI Assurance Ergon](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/component-register.md#L902)
- [Domain05 — Dokimasia terminal-boundary constraints](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/component-register.md#L1755)
- [CDG-35 — Dokimasia AI discovery](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L81)

```text
---------------------------------------------------------
```

## Runtime AI

Dokimasia is expected to be a major consumer of Harmonia runtime AI because assurance commonly requires reasoning over criteria, patterns, context and evidence. The [canonical runtime-AI execution position](../architecture/execution-model.md#6-runtime-ai-as-adjunct-ergo-execution-capability) treats AI as adjunct capability, distinct from AI-assisted development. AI is not intrinsic to Dokimasia's identity: governed execution must remain possible regardless of whether a particular assurance activity uses AI.

AI does not become Service Guardian or independently acquire assurance authority. Potential uses are examples, not prescriptions or approval of assessment/adjudication allocation. The [assurance non-recursion boundary](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/03-business-architecture/behaviours/health-service-assurance.md#L284) remains controlling; AI use introduces no recursive assurance obligation.


```text
------- Legacy Content - Superseded ------- Finish ----
```

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
```

- [C20 — Dokimasia](../../enterprise-architecture/continuum/application/application-component/d739c75dffe2453081735710b285f03b.md)
- [C28 — Mneme Pragma Management](../../enterprise-architecture/continuum/application/application-component/1af8a56358f7429fabfb57be66542a99.md)
- [CDG-35 — Dokimasia AI discovery](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/gaps.md#L81)
- [Domain05 — candidate Data Objects and unresolved semantics](https://github.com/fhirfactory/harmonia/blob/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown/05-information-systems-architecture/data-and-persistence.md#L458)

```text
---------------------------------------------------------
```

## Open Downstream Architecture

Detailed responsibility allocation, the Digital Twin relationship, execution independence and the AI execution model remain downstream architecture. Application components, APIs, information models, persistence, AI orchestration and deployment are not defined here. Any AI-specific governance, safety, provenance or controls require separate derivation if needed.

```text
------- Legacy Content - Superseded ------- Finish ----
```
