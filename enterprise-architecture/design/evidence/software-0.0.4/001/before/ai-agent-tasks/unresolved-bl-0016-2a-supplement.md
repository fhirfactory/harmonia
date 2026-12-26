Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Codex preparation Task · software-0.0.4/001

User instruction to Codex in this interaction, reproduced below. Applies to
[BL-0016 000.004](../../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md)
and the [returned assignment](../../after/junie-bl-0016-2a.v000.002.md) on
feature/BL-0016-Mechane-Foundation at 7b5073e505461dc4eb7ab3a1b560ed18fd5da037
plus the existing DR-7 candidate and working documentation. Preparation only.

# BL-0016 — Increment 2A Supplementary Configuration Foundation

The Solution Architect has approved an extension to the scope of Increment 2A.

Prepare the revised implementation Task, Design Note and applicable Test Plan revisions incorporating the following decisions.

## 1. Configuration model

Introduce the following extensible classes within `net.fhirfactory.harmonia.model.configuration`.

```
public class ConfigurationFile {
    private String configurationFileName;
    private String version;
    private String checksum;
}
```

```
public class SolutionOwner {
    private String organisationName;
    private String contactName;
    private String contactDetail;
}
```

```
public class SoftwareComponentConfigurationFile
        extends ConfigurationFile {

    private SolutionOwner solutionOwner;
    private String solutionName;
    private Topic componentConcept;
    private Topic componentRole;
    private String componentDescription;
}
```

Requirements:

- Conventional no-argument constructors, getters and setters.
- Complete class-level and attribute-level semantic JavaDoc.
- ConfigurationFile and its specialisations represent supplied configuration declarations and are not subject to the immutability requirements of effective ConfigurationObjects.
- Configuration version identifies the revision of the configuration declaration independently of the software version.
- The checksum provides a configuration-content integrity identifier.
- SHA-256 is the intended checksum algorithm. Canonicalisation, calculation and verification are deferred until ConfigurationLoader implementation.
- Configuration authenticity and authorisation are future Themis integration responsibilities.
- Do not impose a universal Topic RDN structure.
- Retain the existing ConfigurationObject implementation and its effective-configuration semantics unchanged.

## 2. Environmental property access

Introduce:

`net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentProperties`

This utility shall provide:

- Normalisation of property names into environment variable names using locale-independent uppercase conversion and replacement of periods and hyphens with underscores.
- Optional property retrieval with explicit default values.
- Mandatory property retrieval.
- Typed Boolean, Integer and Enum retrieval.
- Strict validation of supplied typed values.
- Distinction between absent and explicitly empty environmental values.
- Type-safe Enum handling.
- JDK-only implementation dependencies.

Environmental property values must not be indiscriminately logged.

The utility shall not implement configuration-file overrides, configuration reconciliation, infrastructure-specific behaviour or configuration authorisation.

## 3. Scope exclusions

Do not introduce:

- Specialised SoftwareComponent configuration-file classes.
- ConfigurationLoader or ConfigurationManager implementations.
- XML serialisation or deserialisation infrastructure.
- Checksum calculation or signature verification.
- Runtime instance identity resolution.
- HA or replication configuration.
- Kubernetes-specific dependencies.
- Dynamic configuration reconciliation.

## 4. Verification

Extend the applicable Calliope Test Plan to cover:

- Configuration model construction and attribute access.
- Inheritance and specialisation.
- Configuration version and checksum representation.
- Concept and Role Topic preservation.
- Environmental property-name normalisation.
- Mandatory and optional property retrieval.
- Default-value handling.
- Absent and explicitly empty values.
- Valid and invalid Boolean, Integer and Enum values.
- Prevention of environmental property-value disclosure through logging.
- Regression verification of the existing Increment 2A capabilities.

Retain the existing verification and acceptance obligations.

## 5. Governance

Review the approved architecture and existing BL-0016 governance artefacts against these supplementary decisions.

Identify any required architecture or backlog amendments and present them for Solution Architect consideration.

Preserve all existing implementation and verification evidence.

Prepare the revised assignment artefacts for Solution Architect review before issuing the implementation Task to Junie.

Do not modify production source code, record formal acceptance, commit, push or perform Git branch transitions.
