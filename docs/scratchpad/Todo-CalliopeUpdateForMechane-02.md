# Calliope — SoftwareComponent Foundation

## Objective

Introduce a generic, runtime-independent SoftwareComponent class within Calliope.

This supersedes the previously envisaged broader scope of BL-0016 Increment 2B.

SoftwareComponent must be reusable throughout Harmonia, including for representing software components that do not participate in the Mechane runtime framework.

## 1. Agreed design

```java
public class SoftwareComponent extends ApplicationComponent {

    private final Topic componentConcept;
    private final Topic componentRole;
    private final UUID componentInstanceId;

}
```

The class must:

- Be concrete and directly instantiable.
- Extend the existing ApplicationComponent class.
- Be allocated to Calliope.
- Remain extensible through inheritance.
- Establish all three identity attributes through construction.
- Reject null identity attributes.
- Provide conventional public getters.
- Preserve the immutability of the established identity attributes.
- Provide complete semantic class, constructor, attribute and method JavaDoc.

### Identity semantics

- **componentConcept:** Identifies what the software component is.
- **componentRole:** Identifies the role performed by the software component within the solution.
- **componentInstanceId:** Uniquely identifies the individual software component instance.

Multiple software component instances may share the same Concept and Role Topics while possessing distinct instance UUIDs.

Use the existing Calliope Topic implementation and java.util.UUID.

## 2. Review existing implementation

Before implementation, examine:

- The existing ApplicationComponent class and its inheritance hierarchy.
- Inherited constructor and identity requirements.
- Existing Calliope package and module allocation conventions.
- Existing component reference representations.

Identify any duplication, semantic conflict or incompatible inherited behaviour.

Where a material design conflict exists, raise it with the Solution Architect before resolving it.

Do not introduce additional abstractions or attributes merely to accommodate hypothetical future requirements.

## 3. Explicit exclusions

SoftwareComponent must not introduce:

- Runtime configuration or configuration management.
- Operational state management.
- Heartbeat or watchdog management.
- Metrics management.
- Runtime lifecycle management.
- Runtime containment management.
- CDI dependencies or lifecycle annotations.
- Camel, JGroups or Mechane dependencies.
- Themis, Echo, Kleio or Kybernetes agent integration.

These capabilities will be addressed through MechaneSoftwareComponent and its specialisations.

Do not remove or redefine existing inherited architectural semantics merely because runtime management is excluded.

## 4. Implementation and verification

Implement the agreed SoftwareComponent class and focused unit tests.

Verify:

- Direct instantiation.
- Identity attribute initialisation and retrieval.
- Rejection of each null identity attribute.
- Identity immutability.
- Multiple instances sharing Concept and Role Topics but possessing distinct UUIDs.
- Compatibility with the ApplicationComponent inheritance contract.
- Absence of newly introduced runtime dependencies.

Execute appropriate Calliope module regression tests.

Do not require a complete solution-wide reactor execution solely for this intermediate engineering activity unless a specific dependency or regression concern warrants it.

## 5. Engineering scope

Keep the implementation proportionate to the simplicity of the agreed design.

This is an intermediate engineering activity within the Mechane foundation branch, not a standalone software release or formal candidate acceptance exercise.

Subject to the governing branch-scoped engineering dispensation, defer formal architecture reconciliation, backlog reconciliation, HCRL updates and consolidated acceptance verification until the broader Mechane engineering activity is complete.

If that dispensation has not yet been established, identify the governing restriction rather than initiating another formal change-management cycle.

Preserve existing governance artefacts and historical evidence.

Provide a concise implementation summary, identifying:

- Files introduced or modified.
- Tests executed and their results.
- Any design conflicts or deviations requiring subsequent reconciliation.

Do not commit, push, merge, tag or transition Git branches without explicit Solution Architect authorisation.