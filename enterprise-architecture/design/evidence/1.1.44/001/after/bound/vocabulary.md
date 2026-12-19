# Proposed 1.1.44/001 · Exact extract from the Calliope candidate

#### Calliope audit vocabulary

Calliope-DataSets governs these case-sensitive entries. Calliope-Models
defines their structure. Use Coding.version `000.001` for each system.
Retain the captured edition and exact Topic entry versions across replay
and recovery. Version changes require governance even where runtime Topic
identity is unchanged. No code or display confers authority.

The Coding.system for the following two meanings is
`urn:harmonia:calliope:audit-evidence`.

* `Capture` (display **Point-in-time capture**) identifies the Kleio act
  of capturing information at a point in time, independent of storage form,
  subject action, subject outcome and delivery priority. Use in AuditEvent.code.
* `CapturedContent` (display **Exact captured content**) identifies the
  exact original Content octets in the payload detail. Use in
  AuditEvent.entity.detail.type only for locally retained payload.
  This code describes neither media type nor transport encoding.

Within Information.Compartments the following concrete requirement Topics
map one-to-one to AuditEvent.meta.security using Coding.system
`urn:harmonia:calliope:information-compartments` and the codes below.
Paths use canonical escaping. Each backslash before a period protects
a literal period in an entry version.

* `AuditCompartment` (display **Audit compartment**) requires audit protection for every AuditParcel constituent.
  Exact Topic
  `Domain=Health.Owner=Harmonia.Standard:000\.001=Calliope.Information:000\.001=Compartment.SecurityRequirement:000\.001=AuditCompartment`
* `AssuranceCompartment` (display **Assurance compartment**) additionally restricts the whole parcel when governed assurance use is required and permitted.
  Exact Topic
  `Domain=Health.Owner=Harmonia.Standard:000\.001=Calliope.Information:000\.001=Compartment.SecurityRequirement:000\.001=AssuranceCompartment`

Emit each applicable compartment Coding once. These internal labels
supplement applicable standard labels under the R5 extensible binding.
Preserve source markings independently. Map applicable original entity
labels to entity.securityLabel on the actual source entity only. Do not
attach them to a supporting evidence entity by substitution. Protect full
requirements in Context. Block disclosure requiring an unavailable faithful
translation. This mapping supplies no external publication authority.
