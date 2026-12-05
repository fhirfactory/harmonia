---
{
  "schemaVersion": 1,
  "canonicalId": "e01dc2cb39e94febac2f525ab54aca18",
  "archimateType": "Capability",
  "specialization": null,
  "displayName": "[CT3] Operational Passport Currency",
  "friendlyName": "IdentityTrustAndInformationProtection.SecurityContextAndPassportPropagation.OperationalPassportCurrency",
  "canonicalName": "CT1-EC-IdentityTrustAndInformationProtection.CT2-EC-SecurityContextAndPassportPropagation.CT3-EC-OperationalPassportCurrency",
  "standing": {
    "semantic": "Architecture 1.1.29 scoped infrastructure reconciliation accepted; other assertions retain their prior standing",
    "currentness": "current",
    "incorporationReview": "Accepted by Solution Architect — 1.1.20 closure disposition"
  },
  "identity": {
    "authority": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
    "sourceIdentity": "E05.04.03",
    "allocation": "UUIDv4 allocated once by explicit create"
  },
  "naming": {
    "authority": "enterprise-architecture/governance/canonical-identity-and-naming.md",
    "inputs": [
      {
        "key": "E05",
        "type": "capability",
        "name": "Identity, Trust & Information Protection",
        "tier": "CT1",
        "category": "enterprise"
      },
      {
        "key": "E05.04",
        "type": "capability",
        "name": "Security Context & Passport Propagation",
        "tier": "CT2",
        "category": "enterprise"
      },
      {
        "key": "E05.04.03",
        "type": "capability",
        "name": "Operational Passport Currency",
        "tier": "CT3",
        "category": "enterprise"
      }
    ],
    "categoryInterpretation": "Accepted combined Business/Business Enabling hierarchy uses existing business CTn vocabulary; Enterprise uses CTn-EC. No artificial BEC split."
  },
  "catalogue": {
    "id": "E05.04.03",
    "parent": "E05.04",
    "tier": "CT3",
    "sourceName": "Operational Passport Currency",
    "hierarchy": "Enterprise"
  },
  "provenance": [
    {
      "source": "enterprise-architecture/design/evidence/1.1.20/001/after/pass3-fr-reconciliation/Harmonia_1.1.20_Candidate_017_Pass3_014_FR_Reconciled_Catalogue.md",
      "selector": "E05.04.03",
      "role": "Accepted Pass3/014 source definition, now incorporated into this canonical resource",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.20/001/after/pass3-fr-reconciliation/Harmonia_1.1.20_Candidate_017_Pass3_014_FR_Reconciled_Catalogue.md",
      "sha256": "83aa0a696e057a4d1cb63177269d6c613554fea86189b9c5a8578472f09272a4"
    },
    {
      "source": "enterprise-architecture/design/evidence/1.1.20/001/after/pass3-fr-reconciliation/capability-reconciliation.json",
      "selector": "/566",
      "role": "Exact source contributions, original wording/criteria/status and accepted adjudication correspondence; historical assurance evidence",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.20/001/after/pass3-fr-reconciliation/capability-reconciliation.json"
    },
    {
      "source": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
      "selector": "Authorised Activity / Scope / B",
      "role": "Explicit canonical incorporation and UUID allocation authority",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Authentication-Authorisation-Framework.Draft.000.010.md",
      "selector": "§6.1",
      "role": "Solution Architect-accepted design input for proposed Continuum incorporation",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Authentication-Authorisation-Framework.Draft.000.010.md"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md",
      "selector": "§3.5",
      "role": "Solution Architect-accepted design input for proposed Continuum incorporation",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Authentication-Authorisation-Framework.Draft.000.010.md",
      "selector": "§6.1",
      "role": "Solution Architect Passport lifecycle and Identity amendment",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md",
      "authority": "enterprise-architecture/design/evidence/1.1.29/001/before/ai-agent-tasks/unresolved-themis-passport-lifecycle-and-identity.md"
    },
    {
      "source": "enterprise-architecture/design/offline-design/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md",
      "selector": "§3.5",
      "role": "Solution Architect Passport lifecycle and Identity amendment",
      "retainedAt": "enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md",
      "authority": "enterprise-architecture/design/evidence/1.1.29/001/before/ai-agent-tasks/unresolved-themis-passport-lifecycle-and-identity.md"
    }
  ],
  "sourceBindings": [
    {
      "source": "enterprise-architecture/design/evidence/1.1.20/001/after/pass3-fr-reconciliation/Harmonia_1.1.20_Candidate_017_Pass3_014_FR_Reconciled_Catalogue.md",
      "selector": "E05.04.03"
    }
  ],
  "relationships": [
    {
      "identifier": "id-4342fd44a2ff5c97bd843369892a1ef0",
      "archimateType": "Composition",
      "source": "id-da5e96715444530da346ce33caa6db56",
      "target": "id-f9f7c992c6195a63bc96118ffb150475",
      "standing": {
        "semantic": "Accepted Pass3/014 containment",
        "currentness": "current"
      },
      "provenance": {
        "source": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
        "selector": "B",
        "hcrl": "enterprise-architecture/design/review/1.1.20/hcrl-1.1.20-001.pending.md#dr-5"
      },
      "properties": [
        {
          "ref": "propid-7",
          "values": [
            {
              "text": "current",
              "attributes": {}
            }
          ]
        },
        {
          "ref": "propid-6",
          "values": [
            {
              "text": "Accepted",
              "attributes": {}
            }
          ]
        }
      ]
    },
    {
      "identifier": "id-6c8c1ef550cf50e5afccf29431f3befe",
      "archimateType": "Composition",
      "source": "id-da5e96715444530da346ce33caa6db56",
      "target": "id-7f7e7096bd8859af9668608029063ed1",
      "standing": {
        "semantic": "Accepted Pass3/014 containment",
        "currentness": "current"
      },
      "provenance": {
        "source": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
        "selector": "B",
        "hcrl": "enterprise-architecture/design/review/1.1.20/hcrl-1.1.20-001.pending.md#dr-5"
      },
      "properties": [
        {
          "ref": "propid-7",
          "values": [
            {
              "text": "current",
              "attributes": {}
            }
          ]
        },
        {
          "ref": "propid-6",
          "values": [
            {
              "text": "Accepted",
              "attributes": {}
            }
          ]
        }
      ]
    },
    {
      "identifier": "id-fcfe69d31d835281af2a9c1fd7f9d0a0",
      "archimateType": "Composition",
      "source": "id-da5e96715444530da346ce33caa6db56",
      "target": "id-8d5945022bb750e18bd491da0e17e25d",
      "standing": {
        "semantic": "Accepted Pass3/014 containment",
        "currentness": "current"
      },
      "provenance": {
        "source": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
        "selector": "B",
        "hcrl": "enterprise-architecture/design/review/1.1.20/hcrl-1.1.20-001.pending.md#dr-5"
      },
      "properties": [
        {
          "ref": "propid-7",
          "values": [
            {
              "text": "current",
              "attributes": {}
            }
          ]
        },
        {
          "ref": "propid-6",
          "values": [
            {
              "text": "Accepted",
              "attributes": {}
            }
          ]
        }
      ]
    },
    {
      "identifier": "id-9bf408f621ef5f3b9fb7364e385a07b8",
      "archimateType": "Composition",
      "source": "id-da5e96715444530da346ce33caa6db56",
      "target": "id-871cdcbb209f5deaafafa7518ae43033",
      "standing": {
        "semantic": "Accepted Pass3/014 containment",
        "currentness": "current"
      },
      "provenance": {
        "source": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
        "selector": "B",
        "hcrl": "enterprise-architecture/design/review/1.1.20/hcrl-1.1.20-001.pending.md#dr-5"
      },
      "properties": [
        {
          "ref": "propid-7",
          "values": [
            {
              "text": "current",
              "attributes": {}
            }
          ]
        },
        {
          "ref": "propid-6",
          "values": [
            {
              "text": "Accepted",
              "attributes": {}
            }
          ]
        }
      ]
    },
    {
      "identifier": "id-7915ef8069d55d5a80a0c45699892fb2",
      "archimateType": "Composition",
      "source": "id-da5e96715444530da346ce33caa6db56",
      "target": "id-da61bb0931415211825cbb006355bc3c",
      "standing": {
        "semantic": "Accepted Pass3/014 containment",
        "currentness": "current"
      },
      "provenance": {
        "source": "enterprise-architecture/design/evidence/1.1.20/001/before/CapabilityReplacementTask.md",
        "selector": "B",
        "hcrl": "enterprise-architecture/design/review/1.1.20/hcrl-1.1.20-001.pending.md#dr-5"
      },
      "properties": [
        {
          "ref": "propid-7",
          "values": [
            {
              "text": "current",
              "attributes": {}
            }
          ]
        },
        {
          "ref": "propid-6",
          "values": [
            {
              "text": "Accepted",
              "attributes": {}
            }
          ]
        }
      ]
    }
  ],
  "unresolvedProperties": {},
  "exchange": {
    "identifier": "id-da5e96715444530da346ce33caa6db56",
    "properties": [
      {
        "ref": "propid-25",
        "values": [
          {
            "text": "E05.04.03",
            "attributes": {}
          }
        ]
      },
      {
        "ref": "propid-24",
        "values": [
          {
            "text": "CT3",
            "attributes": {}
          }
        ]
      },
      {
        "ref": "propid-5",
        "values": [
          {
            "text": "CT3",
            "attributes": {}
          }
        ]
      },
      {
        "ref": "propid-7",
        "values": [
          {
            "text": "current",
            "attributes": {}
          }
        ]
      },
      {
        "ref": "propid-6",
        "values": [
          {
            "text": "Accepted",
            "attributes": {}
          }
        ]
      }
    ]
  }
}
---

# [CT3] Operational Passport Currency

## Architectural content

Satellite verification, startup, revision recovery and heartbeat loss follow the [Themis authority and replication contract](../../application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation). Central communicates authoritative Passport validity and revocation changes even with unchanged policy definitions. A Satellite immediately withholds affected grants upon known revocation and withholds them when necessary authority is unavailable. Established disconnected use remains bounded by the heartbeat timeout.

Make current effective authority available to distributed consumers while preventing use of invalid or expired manifestations.

### Incorporation standing

Catalogue identity `E05.04.03`. The accepted definition is preserved above. Migration verification and source measurements do not establish implementation satisfaction. Existing source qualifications remain in force.
