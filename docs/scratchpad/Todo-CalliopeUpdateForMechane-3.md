# Calliope — SoftwareComponent Identity Refinement

## Objective

Refine the SoftwareComponent design described in Todo-CalliopeUpdateforMechane-02.md to accommodate CDI-managed descendants and consistent Topic-based component identification.

Where the two Todo items conflict, this item takes precedence.

## 1. Component identity

Replace the separately maintained instance UUID attribute with an Instance Topic.

The three mandatory identity attributes are:

```java
Topic componentConcept;
Topic componentRole;
Topic componentInstance;
```

SoftwareComponent remains concrete, extensible and runtime-independent.

All three identity attributes are immutable once established.

## 2. Deferred identity establishment

Support both:

- Direct construction with all three identity attributes.
- Protected construction supporting deferred identity establishment by specialised components.

Use an internal immutable ComponentIdentity record and AtomicReference to establish the complete identity atomically.

Provide a protected final establishIdentity() method.

Reject null identity attributes.

Reject repeated identity establishment with IllegalStateException.

Reject attempts to retrieve identity before establishment with IllegalStateException.

Retain conventional public getters.

Do not introduce CDI or other runtime framework dependencies into SoftwareComponent.

## 3. Instance Topic construction

Introduce a reusable Calliope utility supporting component Instance Topic construction.

The default construction extends the Role Topic with an RDN containing a locally generated UUID encoded as unpadded URL-safe Base64.

The encoded UUID is 22 characters.

Provide an additional construction mechanism supporting optional deployment context:

- Site
- Node
- Platform
- Pod

Each contextual element is independently optional.

Include only applicable contextual elements, retaining the UUID as the terminal RDN.

Review existing Topic construction utilities and conventions before implementation. Reuse existing capabilities where appropriate.

Do not introduce separate specialised Topic types.

Do not impose this construction pattern upon unrelated Harmonia Topics or migrate existing identifiers.

## 4. Verification

Provide focused verification of:

- Direct identity establishment.
- Deferred identity establishment.
- Atomic, one-time establishment.
- Null rejection.
- Access before establishment.
- Repeated establishment rejection.
- Default Instance Topic construction.
- Contextual Instance Topic construction.
- Omission of optional contextual elements.
- UUID encoding and identity uniqueness.
- Compatibility with inherited ApplicationComponent semantics.

Execute appropriate Calliope regression tests.

## 5. Engineering boundaries

Maintain complete semantic JavaDoc.

Preserve existing architectural and governance evidence.

Subject to the branch-scoped engineering dispensation, defer formal architecture reconciliation and acceptance until completion of the broader Mechane engineering activity.

Do not commit, push, merge, tag or transition branches without explicit Solution Architect authorisation.
