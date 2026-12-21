<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio capture and historical evidence

This working implementation targets [BL-0015](../enterprise-architecture/backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.003.md).
It runs on Java 21. The [pending review](../enterprise-architecture/design/review/software-0.0.3/hcrl-software-0.0.3-001.pending.md)
tracks operation registration, production assembly and deployment gaps. Do not enable
production processing on the strength of the synthetic tests.

## Run the isolated example

Run from the repository root with Maven, Docker and disposable PostgreSQL 16.
The following command uses the repository workspace for scratch files. The
test creates loopback peers, ephemeral keys and a database, verifies an exact
receipt and replay, withholds a receipt and closes the peers and database.

```bash
mkdir -p target/kleio-work
export TMPDIR="$PWD/target/kleio-work"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
timeout -k 10s 180s mvn -B -pl kleio/kleio-persistence -am \
    -Dtest=ProtectedAuditDeliveryTest,ProcessAuditDeliveryTest,AuditEnforcementTest,AuditStoreBoundaryTest \
    -Dsurefire.failIfNoSpecifiedTests=false test
```

[ProtectedAuditDeliveryTest](kleio-persistence/src/test/java/net/fhirfactory/harmonia/kleio/persistence/ProtectedAuditDeliveryTest.java)
is the executable configuration example. It uses controlled policy decisions.
[AuditStoreBoundaryTest](kleio-persistence/src/test/java/net/fhirfactory/harmonia/kleio/persistence/AuditStoreBoundaryTest.java)
uses separate reader, ledger, writer and verification credentials. Run only with
synthetic data. Keep test output private. Never copy host configuration,
payloads, signed messages or credential material into diagnostic logs.

## Host assembly and start order

1. Establish the current fenced writer and synchronous replication for a single
   Kleio database on the core pair before enabling production delivery. Apply the
   [schema](kleio-persistence/src/main/resources/db/kleio-audit-schema.sql)
   transactionally as the owner, for example with
   `psql -X -v ON_ERROR_STOP=1 -1 -f kleio/kleio-persistence/src/main/resources/db/kleio-audit-schema.sql`
   against a provisioned disposable database. Supply connection parameters out of
   band. On incompatibility stop and preserve existing evidence. This script
   installs fresh synthetic schemas and provides no migration or HA fencing.
2. Grant runtime schema usage. Grant the writer SELECT and INSERT on
   audit_context, audit_value, audit_context_route, audit_context_security and
   audit_context_source_label. Grant the reader SELECT on these relations.
   Grant the ledger account only INSERT on audit_access columns access_id,
   event_id, reader_id and access_kind. Reserve DDL and trigger control to the
   owner. Restrict access to the reader pool to the governed service. Bound pool
   acquisition, socket, statement and lock waits at the host.
3. Bind the writer identity, AuditEventMapper, pool, startup limits and
   HistoricalEvidence provider to PostgreSqlAuditEventStore. The
   [startup XML](kleio-persistence/src/main/resources/kleio-persistence-startup.xml)
   defaults to zero additional inline byte limit. A positive value is inclusive.
   Validate [the complete timing profile](kleio-core/src/main/resources/kleio-timing.xml)
   before opening channels or starting workers. Use AuditTiming.read with a
   deployment stream or AuditTiming.supplied with the packaged XML. Share
   the result across both channel and writer, and use dispatch() for the
   Satellite. Missing values prevent activation. Each protected body defaults
   to at most 8 MiB including its fragment header. Larger submissions use
   multiple signed frames. The current codec materialises complete assertions
   in memory, so resource pressure can still withhold confirmation.
   Reject missing retention proof for reference-only input. Never fetch a
   producer locator directly. Use AuditHistory with separate grants for native
   reads and derived summary disclosure.
4. Configure fixed JGroups member addresses, discovery endpoints, group encryption
   keystore and distinct Ed25519 signing keys for each instance. Pin only the
   opposite role's approved signing identities. Keep passwords and keys outside
   the repository. Start an AuditCentral provider with JGroupsAuditExchange.serve
   before joining sending channels. Supply authenticated host authority for
   submission and receipt within one interaction. Require an authorised destination
   and exact operation digest at the sender.
5. Construct AuditSatellite with bounded per-priority queues. Supplied limits
   are 64 per lane, 128 MiB queued inline content across lanes, batch size 16,
   MEDIUM and LOW delays of 25 and 250 ms, 5 seconds for submission and
   3 seconds for shutdown. Use separate AuditAgent instances per
   authenticated component. A MEDIUM default with NORMAL threshold permits NORMAL,
   COARSE and ANECDOTAL optional calls. Mandatory calls bypass deferred batching
   and filtering. Neither priority nor classification confers permission.
6. Resolve current host processing permission and local Themis decisions on each
   protected path. The ThemisAuditCapture adapter requires a durable original
   assignment and a verified SourceJournal for import. No default service registration
   is provided. Missing authority, legacy attribution or exact source facts must
   leave dependent progression withheld.

## Protected unicast and receipt

Use coordinated peer upgrades. The capture signature domain is
`kleio.capture.v3`. All integers are big endian. Each body has the 32-byte
SHA-256 digest of the complete request, 32-bit total size and offset, then
one contiguous chunk. The request contains a fresh UUID nonce, 32 bytes of
operation digest, one purpose byte (0 submission, 1 protected journal import)
and the canonical AuditParcelCodec representation. Authorise the purpose
independently. Keep dispatch and establishment proof references in protected
Context. The database writer rechecks admission before sending COMMIT.

The signed `kleio.receipt.v2` body is 77 bytes. It carries nonce and occurrence
UUIDs, outcome byte 1, request digest, original 64-bit epoch seconds and
32-bit nanoseconds. The receiver checks responder authority, operation and
correlation. No payload or route is sent back. A journal retry may confirm a
matching existing assertion but cannot change its original proof references.

## Failure, stop and recovery

Stop producer admission first. Close the Satellite with its shared grace period,
then close protected channels and host pools. The queues are volatile. A timeout,
interruption, peer failure or lost commit acknowledgement can leave a committed
event. Preserve the original occurrence, operation, source time, capture time,
component, revision and bytes before dispatch. A new Agent call allocates a new
UUID and cannot reconcile the prior one.

After restart or failover re-establish writer authority, check replication and
restore current trust and policy before reconciling. Resubmit only the retained
exact assertion through an authorised path. Check the original route, persistence
time, native content, digest and operation. Withhold progression on conflict,
uncertain commit, missing history or corruption. Preserve the source for owner
investigation. Never delete or edit an accepted event to resolve a conflict.
Issue corrections as separately authorised linked events. Check access history
independently. Only Themis may make a revision eligible and only Kybernetes may
clear a hold.

The executable example does not provision WildFly, Python, dual Central HA,
production policy bindings, a durable general retry queue or deployed System
witnesses. See the [verification ledger](../enterprise-architecture/design/evidence/software-0.0.3/001/after/verification/revision-003/vectors.csv)
for the exact verification boundary.

## Hosted Themis Central

Start the local protected exchange and AuditSatellite before calling
`CentralAssembly.startHosted`. The hosting code supplies the result of
`ThemisAuditCapture.bindings(deployment, satellite, permission, signals)`.
The deployment must resolve the configured node to its authenticated
identity, check import access per occurrence and recover the original
assignment independently of the calling actor. Supply the live host
processing gate and Kybernetes control sink. Keep the Satellite alive
until Central has stopped. Never substitute the test service descriptors.

Themis constructs its own SourceJournal and passes it to the adapter
factory. A newly observed completion uses ordinary capture. A previously
journalled Bootstrap completion goes through importConfirmed. This checks
read authority, verifies the journal chain and requires exact correspondence
with the selected record before attempting separately authorised import.
Ordinary-only providers withhold confirmation by default on that path.
A repository release must match the assignment's operation and revision.
Only Themis can turn its committed revision into an eligible revision.

The standalone launcher still uses service discovery. The supplied repository
does not contain a production deployment identity and permission configuration
that activates these bindings. The Bootstrap witness supplies controlled
host decisions and exercises the loader directly. It cannot establish
runtime registration, independent Satellite policy or deployed clearance.

## Protected producer custody and capacity

For hosted delivery use `AuditProducerHost`. Provide a producer-specific
owner-only directory (0700), a stable deployment-protected AES key, the
current host authority, local clock and an unjoined sending channel with
the selected timing profile. `HostedThemisCentral` takes this route before
Bootstrap. Deployment code must supply the actual local Satellite,
identity and operational decisions. Constructor injection alone establishes
no authority. Keep the earlier direct bindings for owners managing their
own recovery.

Only independently established mandatory work enters protected custody.
An exclusive directory lock protects one writer. Each forced atomic file
contains the exact original request and its attempt schedule. Loss of the
key or authentication failure prevents startup with that custody. Restore
the protected originals before retrying. Do not initialise an empty
directory to bypass a failed check. Themis retains its own journal and
owns eligibility after a verified receipt. Late receipts use the original
protected submission to reproduce the digest even after volatile
correlation expires. An explicit signed outcome byte 2 indicates admission
pressure and carries zero time fields. It cannot confirm establishment.

Use a fixed `CentralCapacity` share and the same provisioned member count
for the receiving exchange on each writer. The one-member convenience
constructors are for isolated targets. A live ownership check must fence
duplicate holders and remain valid through commit. Losing contact with
a peer never increases an instance's credits. The primary's transaction
lock provides an additional conflict check on the numbered execution slot.
Recovering the same member after promotion requires fencing the old writer.

Direct handoff avoids queue size as a content policy. Transport still
assembles whole requests, and the current three-copy execution estimate
does not establish a bound on R5 or JDBC allocations. Validate throughput,
peak memory and overload refusal against the actual payload distribution
before deployment.

## Choosing a host and interpreting results

Bind a separate `NormalAuditHost` per authenticated producer for ordinary
capture. Its permission supplier must evaluate that producer's current
processing gate and registered submission purpose. The source owner
provides the actual revision, security restrictions and original facts.
An accepted call to the Agent starts one submission clock. Raw encoding,
classification, owner lookup and protected preparation consume it. A
caller timeout leaves any mandatory obligation with the producer. A new
call to the Agent cannot act as a retry.

Register `AuditInvocationAuthority` on the host-local Themis Satellite
before starting it. Supply the same invocation source to
`AuditPolicySession` with the resolver for the authenticated component's
current Passport. Themis Central uses `HostedThemisCentral.Deployment`
to supply that session. The producer also verifies the exact assignment,
the current participation permission and the response destination. A
missing decision cannot stand in for a Kybernetes determination.

At Kleio Central, bind `GovernedCentralAuthority.Host` to independent
member-to-credential resolution, immutable operation assignments, protected
evidence records and current operational state. Keep the same assessment
identities through the transaction. Re-evaluate applicability on each
check. Changing a reference at the last check withholds commitment.
The current implementation checks eligibility immediately before issuing
COMMIT. Measure the remaining validity margin across the actual database
commit interval before relying on exceptional capture in deployment.

An authorised history read uses the configured lookup budget for the
event and its owner. The separate access-recording allowance starts before
connection acquisition. It includes the ledger insert and commitment.
Late or uncertain recording withholds disclosure even if the ledger entry
eventually commits. Always recheck the authenticated reader before release.

## Reproducing the bounded deployment exercises

From the repository root, after the Maven component and integration runs,
use the [verification directory](../enterprise-architecture/design/evidence/software-0.0.3/001/after/verification/revision-003/README.md).
The scripts obtain the actual Maven test classpaths, use local Docker
fixtures and keep temporary data below the workspace. Use isolated
synthetic data only. The restart witness terminates its own sender child
at the postcommit barrier. Do not direct these exercises at an operating
installation. The [maintained templates](../deployment/synthetic/README.md)
are separate from the test topology.

### Provisioning the receiving host

Use `AuditCentral.start` with an unopened protected Central channel.
The channel provides one validated temporal profile for frame accounting,
admission and the store. The member count determines both the receiving
share and the available writer credits. Bind the share index to an exclusive
deployment assignment on the specific persistence target. The host must
prevent two live members from claiming it. The SQL lock alone cannot fence
a former primary. Withdraw admission and drain outstanding transactions
before releasing the pool, authority sources or the member assignment.

A signed capacity refusal reaches mandatory producers as an unconfirmed
result with reason `DISPATCH_FULL`. Keep the original pending file. An
earlier attempt may still have committed. Storage preparation encrypts KAP1
incrementally and forces the authenticated file before dispatch. The model
still supplies a defensive copy. Reassembly reserves simultaneous chunk
and contiguous body storage. A 300 MiB payload exceeded the default
preparation budget and cannot fit that reservation at supplied defaults.
Treat this as an unresolved engineering limit. Preserve the evidence
without truncation or substitution.

### Historical owner memory and backpressure

An independently resolved locator can represent far more data than its wire
length. Implement `HistoricalEvidence.length` using the protected pinned
revision when authoritative sizing exists. When it is unknown the worker
reserves the available member's entire execution share for that resolution.
Competing work can therefore cause refusal before any owner payload read.
The owner should implement the bounded `resolve` overload and stop before
materialising excess data. The legacy resolver can only be checked on return.
Kleio checks actual size again before copying and validating bytes. A timed-out
worker retains its reservation until the owner exits. The multiplier models
three resident copies, without measuring JVM, codec or database overhead.

### Themis reporting under Architecture 1.1.47

Bind `HostedThemisCentral.Deployment.control()` to `ThemisIntegritySender`
using `ProvisionedIntegrityHost`, the independent protected observation owner,
a dedicated `IntegrityCustody` volume, the local reporting policy and validated
retry settings. Keep the original occurrence and expiry across replacement.
Use a configured Central destination and pass the selected reporting Passport
through that attempt. Recover the stored outcome before normal service. See
[Kybernetes provisioning](../kybernetes/README.md#bl-0015-control-plane-changes).
