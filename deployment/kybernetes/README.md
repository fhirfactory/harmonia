# Kybernetes process deployment examples

These files are deployment templates for the runnable Java process entry points and the representative Python HTTP
participant. They are not a Kubernetes/Ansible deployment, do not create infrastructure, and do not provide
credentials. Replace every example address, identity, component reference, certificate, password-file path, and
membership list with the deployment's explicitly provisioned values before starting a process.

## Runtime boundaries

- Start one `KybernetesCentralApplication` per configured Central identity and one `KybernetesAgentApplication` per
  independent host. Each Central configuration lists the same two Central identities and the same PostgreSQL HA pair.
- Centrals and Agents exchange CP-Mesh state over the existing authenticated/encrypted JGroups channel and use verified
  HTTPS for registration, observations, authority reads, and service evidence. The HTTPS endpoints must match the
  certificate SANs; hostname verification is not disabled.
- Each Central uses an existing HA-selected PostgreSQL writer URL and two direct member URLs. The member
  `serverAddress` values must exactly match `inet_server_addr()` returned by each direct database endpoint. No proxy,
  database, identity provider, or service process is started by these templates.
- Themis Central identities, management members, and host-local Satellite identities are independent of Kybernetes
  Central IDs. Provision each Satellite node ID in Themis Central's `satellite.identityBindings` with the exact OIDC
  identity that owns its protected identity-evidence file. Configure Themis Central membership to admit the Satellite
  and management-client JGroups addresses.
- Provision Themis policy and Passports through existing governed Themis operations. The central and Agent processes
  never mint roles or grants. An Agent without a host-packaged `KybernetesAgentProcessingPolicy` provider denies all
  hosted work. The host provider must use existing host-owned contexts; it must not add Kybernetes operations,
  privileges, or Roles.
- Echo evidence mappings are limited to the established synchronous delivery, asynchronous admission, and persistence
  paths. The host must pass the optional observer returned by `AgentRuntime.echoOperationalObserver()` into its
  existing Echo runtime. `VIEWER_ADVISORY` is deliberately not treated as an essential-service report.
- The standalone Central launcher connects to Themis management channels for current readiness evidence, and exposes
  the pre-existing `ControlSignalSink` for same-process composition. It does not create an inter-process Themis signal
  protocol; a separate Themis process cannot forward global-control signals through this launcher without an existing
  authorised integration.

## Build and launch

Use the repository's Java 21 toolchain. The `install` phase places reactor dependencies in the local Maven repository;
it also runs tests and does not change repository source or Git state.

```bash
mvn -pl kybernetes/kybernetes-central,kybernetes/kybernetes-agent -am install
mvn -pl kybernetes/kybernetes-central dependency:build-classpath \
  -Dmdep.outputFile=kybernetes/kybernetes-central/target/runtime-classpath.txt
mvn -pl kybernetes/kybernetes-agent dependency:build-classpath \
  -Dmdep.outputFile=kybernetes/kybernetes-agent/target/runtime-classpath.txt
```

Run the two Central processes in separate supervised terminals or service units:

```bash
java -cp "kybernetes/kybernetes-central/target/classes:$(<kybernetes/kybernetes-central/target/runtime-classpath.txt)" \
  net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralApplication \
  /etc/harmonia/kybernetes/central-a.properties

java -cp "kybernetes/kybernetes-central/target/classes:$(<kybernetes/kybernetes-central/target/runtime-classpath.txt)" \
  net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralApplication \
  /etc/harmonia/kybernetes/central-b.properties
```

Run each independent Agent with its host-specific properties file:

```bash
java -cp "kybernetes/kybernetes-agent/target/classes:$(<kybernetes/kybernetes-agent/target/runtime-classpath.txt)" \
  net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentApplication \
  /etc/harmonia/kybernetes/agent-a.properties
```

The launchers print only bounded `KYBERNETES_CENTRAL_STATUS` / `KYBERNETES_AGENT_STATUS` state markers and safe
failure categories. Supervision must stop the process gracefully first so owned listeners and channels close. No
deployment cleanup or data-purge command is supplied; the Central owns only its normal local listeners and does not
own PostgreSQL, Themis Central, or Echo data.

## Protected files

Secret, credential, trust-anchor, TLS-store, and JGroups-store files must be absolute regular files owned and readable
only by the process owner (for example mode `0600` on Linux). Do not put secret values in properties files or command
arguments. Themis trust-anchor files contain one Base64-encoded X.509 Ed25519 public key, without PEM markers. TLS
trust stores contain the configured Central certificates; server stores contain the corresponding private keys.
Identity-evidence and Passport files contain the opaque current credential/header and are re-read for each operation
where renewal is supported. `agent.echo.passportFile` is a distinct Echo-operation Passport for the existing Echo PEP;
do not reuse the CP-Mesh participation Passport unless the governed role and host policy explicitly permit both.

The Agent's readiness marker is a protected file containing exactly `AVAILABLE` or `UNAVAILABLE`. The host supervisor
must refresh its modification time within `agent.readinessMaximumAgeMillis`; absent, malformed, future-dated, or stale
markers are `UNKNOWN` and deny normal work. A marker is evidence only for the host component named by the deployment,
not a Themis grant.

## Example files

- `central.properties.example` shows the complete property vocabulary for one Central member. Copy it for member B and
  change the node ID, HTTPS port, mesh bind address/port, and the per-Themis management member IDs/ports.
- `agent.properties.example` shows the complete property vocabulary for one host. Copy it for other hosts and change
  node IDs, instance references, local addresses, Satellite identity evidence, and Echo member IDs.

The example `agent.identity.<alias>.identityId` values are intentionally placeholders; replace them with exact current
Themis Passport identity IDs. Alias keys avoid Java `.properties` delimiter problems with OIDC IDs containing `:`.
Each `agent.identity.<alias>.instance.N` value is also a placeholder; replace it with the exact canonical
`SoftwareComponentInstanceReference` string used by the accepted deployment. Service observer lists use the exact
Passport identity IDs, not the configuration aliases.

## Python participant

The standard-library client demonstrates HTTPS contract interoperability. It validates the exact 16-field state
document, refuses extra/missing fields, verifies the source Central identity against the configured pair, and keeps a
normal grant only until the earlier of grant or state expiry.

```bash
python3 kybernetes/participants/python/kybernetes_participant.py \
  --central central-a=https://central-a.example.org:8443 \
  --central central-b=https://central-b.example.org:8443 \
  --passport-file /run/harmonia/python-agent.passport \
  --ca-file /etc/harmonia/kybernetes/central-ca.pem \
  --solution-name Harmonia \
  --component-concept 'Domain=Health.Owner=Harmonia.Service:000\.001=Echo' \
  --instance-id 123e4567-e89b-42d3-a456-426614174987 \
  --component-id python-echo-participant \
  --capability echo-service \
  --interval 5
```

This participant reports a configured availability value and uses a local normal-work gate to count admitted operations;
it does not execute application work. The host's own Themis operation PEP remains required before protected processing.
The Python client rejects stale/replayed positive decisions after a restriction and caps the server lease at 30 seconds.
Its contract tests can be run with:

```bash
python3 -B kybernetes/participants/python/test_kybernetes_participant.py
```