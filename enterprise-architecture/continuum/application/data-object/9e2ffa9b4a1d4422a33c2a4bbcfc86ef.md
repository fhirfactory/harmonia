---
{
  "schemaVersion": 1,
  "canonicalId": "9e2ffa9b4a1d4422a33c2a4bbcfc86ef",
  "archimateType": "DataObject",
  "specialization": null,
  "displayName": "Topic",
  "friendlyName": "model.core.information.Topic",
  "canonicalName": null,
  "standing": {
    "semantic": "Accepted Final.003 design semantics",
    "currentness": "current",
    "reconciliation": "Predecessor Architecture 1.1.22 and 1.1.25 incorporated contracts and qualifications remain in history",
    "incorporation151": "1.1.51/001 accepted identification decisions applied within scope. Candidate pending confirmation. Prior qualifications outside this scope remain."
  },
  "identity": {
    "authority": "enterprise-architecture/design/evidence/1.1.22/001/before/ai-agent-tasks/20261111T025829Z-information-unit-framework-incorporation.md",
    "allocation": "UUIDv4 allocated once by explicit create"
  },
  "naming": {
    "authority": "enterprise-architecture/governance/canonical-identity-and-naming.md",
    "mode": "Explicit logical information structure with recorded Composition context; no Class or named-Topic classification inferred",
    "expected": {
      "displayName": "Topic",
      "friendlyName": "model.core.information.Topic",
      "canonicalName": null
    }
  },
  "provenance": [
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Information-Unit-Framework.Final.001.md",
      "selector": "§§3–5,8,12,21 — common logical Topic model",
      "role": "Accepted whole DRP; IU-01–IU-13 adjudications; ADD authorised by operative Task",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.22/001/before/accepted-input/DRP-Information-Unit-Framework.Final.001.md",
      "sha256": "98abd39feea66f5f9d5c5a9540d2053b7a340864e68b22d3ac415028f4c42775"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.001.000.md",
      "selector": "§§1–2,4–6 — immutable Topic model; explicit sequencing and distinct name roles",
      "role": "Solution Architect-approved conceptual input; bounded ADD authorised by operative Task; actual incorporated result awaiting review",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.25/001/before/accepted-input/DRP-Topic-and-TopicMask.Final.001.md",
      "sha256": "1690ca87200db65d2254acfb5af68b7b960fb044934682b6ed89eb77ce9c5e40",
      "authority": "enterprise-architecture/design/evidence/1.1.25/001/before/ai-agent-tasks/unresolved-information-unit-final002-reconciliation.md"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md",
      "selector": "§§1–3, 5, 7–8 — Topic identity, construction, opaque versions, names and supported contracts",
      "role": "Accepted Final.003 design source for the Naming correspondence",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.28/001/before/accepted-input/DRP-Topic-and-TopicMask.Final.003.md",
      "sha256": "3902908dbffec9b35c15f3d31bf05b9b3a3e885dabecc71780c51fe4d9886043",
      "authority": "enterprise-architecture/design/evidence/1.1.28/001/before/ai-agent-tasks/20261124T222614Z-topic-drp-final-003-acceptance.md"
    },
    {
      "source": "enterprise-architecture/design/evidence/1.1.51/001/before/ai-agent-tasks/unresolved-normative-application.md",
      "selector": "1.1.51/001 DR-1 and DR-2 including DR-2.01, DR-2.02, DR-2.03 and DR-2.03.01 · Topic",
      "role": "Solution Architect authorisation of identification and naming decisions",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.51/001/before/ai-agent-tasks/unresolved-normative-application.md",
      "sha256": "c93d6db85ffe7846cef65803eb7a2b97e4310e98bf207d952d6381a195b90457"
    }
  ],
  "sourceBindings": [
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Information-Unit-Framework.Final.001.md",
      "selector": "§§3–5,8,12,21 — common logical Topic model"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.001.000.md",
      "selector": "§§1–2,4–6 — immutable Topic model; explicit sequencing and distinct name roles"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md",
      "selector": "§§1–3, 5, 7–8 — Topic identity, construction, opaque versions, names and supported contracts"
    }
  ],
  "relationships": [],
  "unresolvedProperties": {
    "canonicalName": "No governed formal qualifier for an unspecialised logical DataObject; do not infer Class or Topic specialisation to populate a name. HCRL 1.1.22/001 DR-4. Identity, type and definition are established."
  },
  "exchange": {
    "identifier": "id-7b1ba31cbae65d08ab37f788cbbd4812",
    "properties": []
  }
}
---

# Topic

## Architectural content

A Topic identifies or classifies a named concept by an immutable, ordered,
root-to-leaf path of one or more typed TopicEntries. It can name a gateway,
endpoint, location, owner, content structure, compartment, action or other
concept. The Topic describes the named concept. Implementation, configuration
and broker destination remain governed by their respective contracts.

### Runtime identity and entry structure

Topic is the common identification type. The attribute name establishes its semantic role.
RDN composition determines identifying context and granularity. An instance may reuse
concept entries and add Site, Platform or instance UUID context. Each owning contract
sets its path structure. No universal composition or ordering applies. Use TopicMask for
matching. Do not add a subtype, compound key or supplementary attribute merely to express
a role that Topic already represents.

The complete ordered qualifier/value path supplies runtime identity, equality
and hashing. Entry versions are independent of identity. Distinct qualified
paths can share the same unqualified value path. Changing a qualifier, value
or position so that the path differs establishes a different runtime identity
and can affect matching. The applicable naming and consumer contracts govern
the change. Versions can change between immutable snapshots of the same identity. Runtime
Topics carry no UUID property or architecture `canonicalId`. A UUID encoded by an
owner is an opaque entry value. Existing specialised architectural
Topic elements retain their governed identifiers, names, classification and
relationships. Correspondence between an architectural element and a runtime
Topic requires an explicit mapping.

Each completed entry has a qualifier, a nonempty value and an optional
opaque version string. Qualifiers may repeat at different positions. Qualifiers and present
versions are nonblank printable ASCII with no boundary whitespace. Values
permit Unicode letters, numbers, punctuation, symbols and marks, plus internal
U+0020 space. Reject malformed Unicode and other categories, including controls,
format, private-use, unassigned and surrogate code points. Preserve allowed
text with its original case and code points. Enforce the release-defined depth
and decoded field limits, counting code points before escaping. Apply any
UTF-8 byte limits independently.

### Construction and hierarchy

Sequential and explicitly indexed assembly are equivalent for the same
completed ordered records. The first successful add fixes the mode. Indexed
assembly accepts nonnegative positions in any order and requires a contiguous
zero-based path at build. A valid add to an occupied index replaces that input
without growing the path. Validate additions before changing any assembly state.
At assembly only, a null or empty qualifier becomes `N<position>` using the final
zero-based position. The corresponding explicit qualifier has identical
identity, matching, ordering and interchange semantics. A null or empty entry
version means absence. Failed adds and builds preserve builder state and
previous snapshots. Builders remain reusable. Completed Topics and their
entries are immutable.

Literal ancestry compares whole qualifier/value entries in order. A strict
ancestor is a proper prefix, independently of versions. Depth counts entries.
A root has depth one and no parent. Parent and ancestor projections preserve
versions for retained entries. Valid ancestor depths range from one through
the full depth. Reject invalid depths. A null candidate has no ancestry.
Natural order compares qualifier and then value at each
position, using case-sensitive locale-independent lexical order and putting
the shorter path first when it is a proper prefix. Comparison returns zero
exactly for equal Topics.

### Representation and interchange

The canonical name joins qualified entries `qualifier=value` with unescaped
periods. The versioned canonical name uses `qualifier:version=value` when a
version is present and omits the version segment when absent. Both forms
escape literal periods, equals signs, colons and backslashes in fields with a
backslash. Canonical parsers require valid explicit qualifiers and values.
They reject malformed separators and escapes and explicit empty version
segments. The unversioned parser rejects version-bearing syntax. Parsing
reproduces the identity projection or all ordered field data, respectively.

The unqualified name joins raw values with periods. The friendly name is the
raw leaf value. The display name is the leaf value at depth one and the last
two raw values joined by a hyphen at greater depths. The relative name is the
escaped last qualified entry without version. The unqualified, friendly and
display projections are for their defined non-identity uses and can be
ambiguous. Logical interchange preserves ordered completed entries and
optional versions, reconstructs validated immutable values, and preserves that
order independently of the encoding. Assembly indices supply ordering and
have no independent identity or mandatory interchange field. Field validation
and meaning are independent of the selected serializer.
[NFR-099](../../motivation/principle/6973441f2d62448188af9bfce5ad9d9f.md)
continues to prefer XML where practical for structured encapsulation.

### Governed references and registry scope

Calliope-Models defines the shared model. Apply current registry rules at
their governed boundaries. Reference consumers and persisted representations
must preserve the complete Id required by the owning contract. For InformationUnit
and Element, the common object contract below supersedes the IU designation and
identity wording of Final.003 §7. Registry services and downstream boundary
mappings retain their own authority.

The accepted [Naming API](../../../design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#8-supported-java-api)
provides strict completed-record reconstruction, Topic builder operations
and read-only entry access. The XML codec preserves ordered fields and
opaque optional versions. Numeric version interpretation belongs to TopicMask
evaluation.

The Id Topic identifies the InformationUnit under the
[common Calliope object contract](../application-component/466ad8f75a954c0581b5bba090443849.md#object-identification).
Its unqualified name is the ordered raw value projection. Topic treats the
terminal value as opaque. Coordinate, Content Structure and
SecurityContext Topic references retain their own meanings. IU authoritative
revision, Mneme operational revision and active generation, Content Structure
Version and content-native versions remain independent of TopicEntry version.
