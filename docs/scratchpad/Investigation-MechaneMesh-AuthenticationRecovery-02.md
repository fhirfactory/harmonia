# Mechane-Mesh authentication and recovery investigation 02

Submitted for Solution Architect review under [CD-17](Todo-MechaneMesh-Corrective-02.md#cd-17--authentication-and-recovery-investigation)
and the BL-0016 branch engineering dispensation. Architecture 1.1.50.
Original Increment 1 and Corrective 01 retain qualified acceptance.
Original Increment 2 remains on hold.

**Root cause of the unexpected authentication rejections — UNRESOLVED.**
Both historical splits precede the reported rejections. The historical
drivers preserved participant affinity, killed the returning JVM and tested
a different process after total outage. Neither record proves permanent
failure of the returning member. The new observations below separate
transport connectivity, membership, endpoint discovery and actual delivery.

## 1. Incident reconstruction

Times are 26 December 2026, Australia/Sydney (+11). Member numbers omit
the common `mhasus18-` prefix. The two source transcripts are
[Original 2](Mechane-Mesh-Increment-02-evidence/bridged.txt) (O) and
[Corrective 01](Mechane-Mesh-Corrective-01-evidence/bridge-final.txt) (C).
See also the [earlier assessment §7](Investigation-MechaneMesh-EngineeringQuality-01.md#7-security-and-concurrency-assessment).

| Event | O | C |
| --- | --- | --- |
| Initial b0, b1, b2 and Java peer a PIDs, lines 1, 51, 88, 125 | 102610, 103071, 103264, 103586 | 157820, 158306, 158793, 159037 |
| Initial first-domain member names in Bridge order, lines 9, 59, 96 | 43195, 48901, 23907 | 24702, 50419, 5169 |
| Preferred b0 killed at line 161. New PID and first member | 104240, 695 at 22:23:16 (233–241) | 159515, 21039 at 22:44:21 (235–245) |
| Ten join rounds exhausted. Returning view 0 contains only itself. Survivors still report view 2 headed by the departed b0 | 22:23:32, 258–265 | 22:44:37, 262–269 |
| Two BadPaddingException diagnostics and two rejected X509Token headers at the returning member, attributed senders | 22:23:49, 48901 and 23907 (312–319) | 22:44:55, 5169 and 50419 (322–329) |
| Further divergent second-channel view and third-channel exhausted joins | 20547 and 32307 (267–331) | 46461 and 37404 (271–339) |
| Non-preemption check, all three killed, fresh b0 and eventual functional result | 410–414, PID 106159, singleton 664 at 444, success 471 | 426–430, PID 161184, singleton 59572 at 462, success 487 |

O's returning first channel UUID was `ccc39458-3168-481e-b159-4c80c384d201`.
C's was `7d4119b4-badb-4243-a269-57cc57a74d0c`. Startup order suggests
METRICS, CONFIGURATION and LOGGING respectively for channels one to three.
This mapping is inferred from ordered bindings, channel allocation and router
messages. The AUTH records lack domain and message type. The apparent
sender names are log observations. There is no per-message pairing with
the exceptions or independently established certificate attribution.

GossipRouter logged missing destinations during restart, including the
old O first-channel UUID (O 247) and old C member 24702 (C 259–261).
These show failed routing attempts. They do not identify every live
connection or the contents of a join request. Both survivors still named
the old coordinator during the initial split. Subsequent coordinator
succession and all-domain convergence were not captured conclusively.
Neither historical transcript supplies leaf fingerprints or proof of
per-process loaded material. The fixture design uses per-plant leaves
sharing Router Role for Bridges, a separate group store and domain-specific
admission files. The earlier WSS negatives and separate native refusal
control cannot account for the later timestamps by mere association.

## 2. Source and lifecycle review

Both current Mesh child POMs and the resolved fixture classpath select
`org.jgroups:jgroups:5.4.4.Final`. The [input inventory](Mechane-Mesh-Corrective-02-evidence/inputs.sha256)
identifies the local binary, source archive and fixture inputs. Source
locations below are relative to org/jgroups in that source archive.
This review concerns operational behaviour and intended control flow.

- **Discovery and joins.** NativeChannel configures TUNNEL, PING with
  three discovery runs, MERGE3, FD_ALL3, reliable delivery, AUTH immediately
  below GMS and a 1,500 ms join timeout. ClientGmsImpl.java 78–126,
  143–181 and 221–258 checks late responses, discovers coordinators,
  sends join requests and tries to install a valid response. GMS.java
  870–881 dispatches requests and responses. A discovery round without a
  coordinator can enter firstOfAllClients. Ten rounds do not establish ten
  transmitted requests or ten authentication failures. Exhaustion installs
  a local singleton. Empty discovery can also create a singleton directly.
- **Admission.** MeshTrust.admission validates provisioned inputs and creates
  a stock AUTH with coordinator checks and X509Token per configured endpoint.
  AUTH.java 108–189 attaches headers to applicable outbound GMS traffic,
  checks incoming messages and batches through the configured token and
  rejects failed checks. Local token verification and adjacent mTLS have
  distinct roles. The historical logs omit the verification call timeline.
  The [prior review](Investigation-MechaneMesh-EngineeringQuality-01.md#recovery-reconstruction)
  records mutable state as a question. No concurrent cryptographic test or
  vulnerability analysis was performed. No attribution to overlapping calls
  or a particular cryptographic operation is established.
- **Convergence.** MERGE3.java around 499 raises a merge event on differing
  views. GMS.java 770 queues it. pbcast/Merger.java 78–103, 299 and 563
  coordinates leader selection and dissemination of a combined view.
  A member can join a later common view without restarting. A subgroup in
  MergeView history is distinct from its current member list.
- **Transport.** TUNNEL.java 206–250 builds and connects router stubs on
  connect and disconnects on departure. RouterStubManager.java 160–225
  tracks failed links and reconnects. Mesh sets the interval to 400 ms.
  GossipRouter.java 235–250, 332–381 and 480 handles lifecycle and
  registration changes. Registration and link counts cannot prove common
  membership, renewed announcements or eligibility.
- **Retirement.** MeshNodeEndpoint 130–208 retains initialised admission
  across ordinary stop/start, creates a new NativeChannel on start, detaches
  and closes it on release and clears admission on shutdown. JChannel.java
  357–391 and 846–863 distinguish disconnect and stack stop from final
  destruction. SIGKILL skips orderly cleanup. A restarted JVM constructs
  new objects and member addresses. Reusing fixture files does not preserve
  the killed JVM's in-memory state.

## 3. Method and bounds

[Evidence directory](Mechane-Mesh-Corrective-02-evidence/). The scratchpad
overlays compile a temporary BridgeFixture ahead of existing test classes.
The existing Python driver supplies three independent Weld SE Bridge JVMs,
six loopback domains, an independent Java USER_SPACE_RMI peer and a Python
participant. Each experiment uses fresh synthetic material. The same
provisioned files remain in place across process restarts within a run.
Transcripts give public certificate subjects and SHA-256 fingerprints,
launch epochs, PIDs and separate JVM logs. A log suffix is the launch
index in that run. No private material is retained as evidence.

Each snapshot lists domain, member, view, connected stubs, local router
client count and Endpoint Instance. [views.py](Mechane-Mesh-Corrective-02-evidence/views.py)
compares top-level view IDs, ordered membership and expected current
addresses, including peer a only for USER_SPACE_RMI. Samples across
processes are near-contemporaneous, not atomic. Announcements are submitted
concurrently across Bridges. The follow-up checks inspect native destination
resolution in both directions between the returned Bridge and each survivor.
These observations do not imply successful payload delivery on six domains.

## 4. Reproduction and same-process recovery

- **Run 1 — environment blocked.** [Transcript](Mechane-Mesh-Corrective-02-evidence/run1.txt).
  Sandbox socket creation failed before launch. No semantic result.
- **Run 2 — membership PASS, direct probe TIMEOUT.**
  [Driver](Mechane-Mesh-Corrective-02-evidence/initial.py),
  [transcript](Mechane-Mesh-Corrective-02-evidence/run2.txt),
  [views](Mechane-Mesh-Corrective-02-evidence/run2-views.txt),
  [returning JVM](Mechane-Mesh-Corrective-02-evidence/run2/b0-4.log).
  After b0 PID 187960 was killed, PID 191869 returned with survivors
  188981 and 189455. METRICS 51740 and CONFIGURATION 57096 exhausted
  joins. METRICS subsequently shared merge view 6708|3. CONFIGURATION
  still showed 57096 alone versus 2810|3 on the survivors despite three
  links and three clients at each Bridge. At the +15 s sample all agreed
  on 2810|4 and all six domains agreed through the announcement sample.
  No corresponding AUTH rejection was logged in this run.
  The first composite direct Bridge Heartbeat command exceeded the driver's
  10 s bound after announcements. The driver terminated its children.
  The endpoint window can itself be 30 s. MeshNodeEndpoint.receive forwards
  gateway-bound traffic before its local Heartbeat handler and
  WebSocketGateway.deliver looks for a participant session. Direct Bridge
  self-service is an open design question. The timeout does not establish
  a cluster failure. The next run separates discovery checks from a supported
  participant-to-peer exchange.
- **Run 3 — repeated recovery.** [Overlay](Mechane-Mesh-Corrective-02-evidence/run.py),
  [transcript](Mechane-Mesh-Corrective-02-evidence/run3.txt),
  [view comparison](Mechane-Mesh-Corrective-02-evidence/run3-views.txt) and
  [per-process logs](Mechane-Mesh-Corrective-02-evidence/run3/).
  PID 200274 was killed. PID 203231 returned alongside unchanged b1
  201144, b2 201639 and peer 202147. At 23:00:52 METRICS 47662 exhausted
  joins and at 23:01:08 CONFIGURATION 63243 did likewise. Both survivors
  still listed departed coordinator 48283 in METRICS view 2 at 23:01:14.
  The first post-start sample showed METRICS merged under 12571 in view 3.
  CONFIGURATION was split between singleton 63243 and survivor view 19186|3.
  By the +10 s sample it agreed under 63243 in view 4. All six views then
  contained the expected current members. This is direct evidence of
  coordinator succession and same-process convergence.

### Same-process traffic and identity

Run 3 lines 91–104 show **PASS for PID 203231 within the tested scope**.
All 24 native destination comparisons matched after announcements. Healthy
Python sessions had remained on the survivor as required. The experiment
then closed and restarted only the Python participant's connections to
exercise preferred b0 deliberately. All six chose b0. The observed crossing
Bridge5 Instance `WcSqpLRYR-q7kBjQrU0EZQ` matches member 63760 on PID
203231 at line 95. Python received the expected RMI bytes from Java and
the Java-initiated Heartbeat returned VALID. Invalid credential, Role,
entitlement, source and injected provenance checks passed through the
returned gateway. The duplicate claim on b2 was excluded and withdrawal
restored unique routing. Only then did the next failure scenario kill
203231. A rejected connection in this driver can include a generic socket
or handshake error, so individual certificate rejection reasons remain
unverified.

### Repeat during traffic

After the second b0 loss, the survivor pair retained the departed member
temporarily. About 40 seconds after the first survivor sample all six
survivor views excluded it. The second launch, PID 216934, took place
during independent Python RMI calls via a survivor. It joined under
METRICS coordinator 12571 in view 5 without logging join exhaustion.
The experiment deliberately changed restart timing. The traffic workload,
previous coordinator history and generated addresses also differed between
the two scenarios. The comparison is observational and cannot isolate a
single cause. The wait was a fixture observation, not a proposed startup
delay or automatic functional retry.

All 88 independent calls returned the expected bytes. The second return
had agreed views but **FAIL for immediate all-domain route resolution**.
Of 24 comparisons, b2 reported LOGGING=null for b0 member 56050.
The second return also had reduced redundancy across all six domains.
b0 had three stubs, b1 and b2 only two each. Each b0 router saw one
client. [b0 log](Mechane-Mesh-Corrective-02-evidence/run3/b0-5.log)
includes missing destinations on several domains. No message identifier
links these warnings to the missing route.

### Isolated GossipRouter interruption

Only b0's METRICS repeater was stopped for three seconds. Connected
stubs went from 3/2/2 to 2/2/2, with zero local registrations at b0.
View 12571|5 held. Five seconds after restarting the repeater the counts
returned to 3/2/2 and the router to one client. **PASS for restoration
of the pre-interruption link count. Full redundancy remains UNRESOLVED.**
All 24 comparisons matched after a fresh round of announcements.
LOGGING used a different repeater, so the later match cannot be attributed
to restarting METRICS. No bounded maximum time to convergence follows.

The participant then reconnected through the same PID 216934, with
Bridge5 Instance `AcO47iQCTiqTwE_gXcKPLg` on member 48190. Six preferred
connections, RMI, Heartbeat and the repeated negative controls passed.
The subsequent total-outage regression used a different JVM and contributes
no evidence to either same-process result. PID 220658 logged a singleton
on USER_SPACE_RMI before the driver reported stable identities, seven
expected Python dispatches, zero duplicates, both final exits 0 and 36
successful port rebinds (run 3 lines 282–287). The driver exited 0.
The independent checker exited 1 for the earlier LOGGING route failure.

## 5. Hypotheses and determination

| Hypothesis | Evidence and judgement |
| --- | --- |
| The logged AUTH failures caused initial singleton formation | Contradicted for those events. They followed singleton formation by 17 and 18 seconds. Both experimental first returns also formed singletons without those diagnostics. |
| Coordinator loss during discovery contributes to the split | Probable contributor. Surviving views retained a dead coordinator through join exhaustion. The later return after view turnover joined promptly. Discovery responses and coordinator choices were not traced per round. |
| A singleton proves that the JVM must be replaced | Contradicted by 191869 and 203231 installing common views. Neither reproduced the historical authentication errors, so recovery after those specific errors remains unproven. |
| Wrong credentials, renewal or admission configuration | Unresolved historically. Reuse within experimental runs and successful subsequent joins weigh against a persistent mismatch in these runs. Historical loaded certificates and admission state cannot be compared. |
| Concurrent verification or a library defect explains the rejections | Unresolved. Paired log messages do not establish overlap. No isolated cryptographic experiment, authenticated message trace or library comparison establishes causality. |
| Link recovery or membership alone establishes endpoint recovery | Contradicted. Connected stubs coexisted with split views, and a common view coexisted with a missing LOGGING route. |
| Harmonia integration or the driver obscures recovery | Confirmed observation gap. The old non-preemption check exercised survivor sockets and then killed b0. It never required a shared view or traffic through that PID. This explains missing evidence, not the authentication failure. |

**Overall classification — UNRESOLVED.** The observed join exhaustion path
is established. An underlying cause common to the historical authentication
rejections and the earlier split has not been established.

## 6. Security, limits and proposed disposition

Retain **Reasonably Hard Shell, Early Detection & Reporting, Defence-in-Depth**
and [revised AD-06](Todo-MechaneMesh-01.md#revised-ad-06). No unauthorised
admission was established. Missing route observations can affect availability
and must remain visible. A trusted admitted member can still assert plausible
false origin. Functional authorisation, component ownership and audit remain
independent obligations. No certificate validation, authentication,
diagnostics, retry policy or dependency was changed.

**Recommendation for Solution Architect review.** Keep Q15 open and
Original 2 on hold. Retain the existing stack pending attributable evidence.
Separately authorise a regression gate that records PID and member continuity,
requires each expected view and bidirectional route, records redundancy
separately and verifies a supported exchange through the returning Bridge
before teardown. Preserve non-preemption by using a deliberate client
reconnection only after the affinity assertion. Keep a failed sample even
if later observations pass. Agree the observation window and degraded
readiness criteria before turning these samples into acceptance thresholds.

An alternative is to seek upstream support for the historical diagnostics
with sanitised version and event records. A configuration correction,
library change or workaround would require independent evidence, separate
approval and renewed security controls. None is recommended on this evidence.

The scope is loopback with synthetic credentials and existing compiled test
outputs. No production providers, WildFly, certificate rotation, long-duration
load or full solution regression was exercised. The investigation does not
attest to historical binary equivalence. The two successful returns establish
bounded operational recovery without reproducing the paired AUTH rejections.
They do not close the specific post-rejection recovery question.

The [reproduction notes](Mechane-Mesh-Corrective-02-evidence/README.md)
and [independent checks](Mechane-Mesh-Corrective-02-evidence/run3-checks.txt)
retain mixed outcomes. This branch investigation preserves AX-07 security,
AX-14 outcome distinctions and AX-15/17 uncertainty. No production remediation,
next increment, formal publication or Git operation was performed.

## 7. Supplement for Solution Architect review

**Cryptographic concurrency hypothesis — UNRESOLVED.** Of the three
possibilities raised in review, the applicable one is **insufficient
investigation to determine whether concurrent verification is possible**.
The earlier word “excluded” describes the experiments omitted from the
work. It does not classify the hypothesis as EXCLUDED.

CD-17 and the assignment explicitly authorised concurrency analysis and
isolated tests. The investigating assistant restricted the work because
it cannot conduct targeted vulnerability discovery or reproduce a suspected
weakness in cryptographic verification. That restriction was independent
of the Solution Architect's authority. No technical obstacle to compiling
a harness was established. No such harness was built or run. The socket
permission issue and Heartbeat timeout in §4 concerned other experiments.

The source review in §2 identifies the configured admission mechanism.
It does not establish verification-object lifetime, reuse, synchronisation
or concurrent reachability in JGroups 5.4.4.Final. It supports neither
a claim of enforced serialisation nor a claim of concurrent access.
The [retained extracts](Mechane-Mesh-Corrective-02-evidence/supplement-evidence.txt)
show the historical exceptions and header rejections within the same
logged second in each incident. They contain no verification thread or
object identities and no operation intervals. Their timing cannot show
overlap or identify the cause of BadPaddingException. The operational runs
without these exceptions provide no basis to exclude the hypothesis.

### Verification obligations carried forward

| Obligation | Evidence and outstanding verification |
| --- | --- |
| Membership convergence | Compare expected live addresses, view ID and ordered membership across all surviving and returning Bridges per domain. Keep this result distinct from discovery and redundancy. |
| Endpoint discovery and routing eligibility | Run 3 showed LOGGING view agreement before and after a missing b2-to-b0 route (view summary lines 298 and 304, transcript line 252). Line 267 shows a later match. Under CD-11 and CD-18, measure the interval from view agreement to valid bidirectional reachability, preserve intermediate misses and verify supported exchanges through the same PID. |
| Full GossipRouter redundancy | Run 3 view summary line 320 shows METRICS links 3/2/2 and registrations 1/3/3 despite view agreement. Under CD-07 and CD-18, verify every configured router connection and expected registration per domain after Bridge loss and router interruption. Record reduced redundancy separately from capability loss and verify restoration over an agreed observation window. |

These obligations remain open for separately authorised corrective work.
Q15 remains qualified. No corrective implementation or acceptance is implied.

The [router-only control](Mechane-Mesh-Corrective-02-evidence/router4-views.txt)
already running before this supplement finished with all four JVMs exiting 0.
The same LOGGING view 11133|2 persisted. All three Bridges regained three
links after a three-second interruption. After a later 48-second interruption,
the final sample about 18 seconds after router start still showed two links
per Bridge and zero registrations at b0. All three [JVM logs](Mechane-Mesh-Corrective-02-evidence/router4/)
reported the same missing router and an inactive reconnector at that sample.
This is a bounded failure to restore full redundancy. It establishes neither
a permanent failure nor a cause for the historical authentication errors.
No new Bridge run was started for this clarification.

## 8. Solution Architect disposition at Corrective Increment 03 assignment

**ACCEPTED WITH QUALIFICATIONS** as an investigation outcome. The original
Q15 finding remains unresolved. Track three subordinate obligations separately.

- **Q15-A** Determine the historical authentication rejection cause. The
  cryptographic concurrency hypothesis remains unresolved. Agent constraints
  restricted that investigation. No technical impediment was established.
- **Q15-B** Verify endpoint discovery and routing eligibility convergence
  following membership changes.
- **Q15-C** Verify restoration of configured GossipRouter redundancy and
  accurate operational-state reporting during recovery.

Further investigation and verification may resume when corrected component
management, lifecycle, wellbeing and instrumentation provide a more
representative environment. Regression success cannot close these obligations.
No authentication workaround or dependency upgrade is authorised.
