<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Echo Central deployment inputs

`echo-central.properties.example` documents the current `LogCentralApplication` configuration surface for the existing
Echo Central runtime. It is an example only: copy it to a deployment-controlled absolute path, replace all endpoints,
identities and file paths, and supply owner-only password files and a PKCS#12 Ed25519 signing identity. No credentials,
private keys, or trust anchors are included in this repository.

Start the host with:

```text
net.fhirfactory.harmonia.echo.central.launch.LogCentralApplication /absolute/path/to/echo-central.properties
```

The host requires exactly one `LogCentralThemisProvider` supplied through the Java `ServiceLoader` mechanism. That
existing Themis integration must provide a local `LocalAuthoriser`, a Central-issued service `SignedPassport`, and an
independent `LossEvidenceVerifier`, and own/close its local authority lifecycle. There is intentionally no permissive
or mock fallback provider. The operator-facing `JGroupsCentralManagementClient` is a separate viewer dependency; its
failure does not stop essential event receipt or persistence.

The Retrieval listener binds only to the configured internal address and must be reached through an existing trusted
HTTPS ingress. Every request obtains a Themis decision and the Role retrieval scope bound to that same verified policy
revision. Optional client origin/time filters are intersected with that scope; omitting origin selects all origins the
Role is authorised to retrieve, and omitting time uses the authorised historical interval. The API checks each stored
record against the effective query and scope before disclosure. Grafana is provisioned separately under `grafana/` and
never receives database credentials. This template and host assembly do not establish live Grafana retrieval, secured
JGroups deployment, PostgreSQL HA recovery, OIDC/Passport issuance, or software acceptance; those remain unresolved
until verified against the actual integrated environment.