<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Calliope Test Plan · BL-0016 Increment 2

Revision 000.005 · DR-9.03 corrected 2A extension against Architecture 1.1.50/001 · execution pending

[Previous bindings](calliope-test-plan.v000.004.md) · [System gate](system-test-plan.md#integrated-paradeigma-gate) ·
[Design](../../implementation/bl-0016-increment-2-design-note.v000.005.md) ·
[BL-0016](../../backlog/BacklogItem-0016-Mechane-Foundation.v000.005.md) ·
[Review](../../design/register/1.1.50/hcrl-1.1.50-001.complete.md)

## Decision coverage

All 72 original bindings remain. CALLIOPE-HB-0001.02 is retired in 000.003 and preserved in revision 000.002.
Its 8 s minimum and 2 s maximum now fail validation. Use .03 for the valid snapshot
and .04 for the reversed bounds. Active population is 76 in 2A (26 PR, 4 OS, 2 CO,
13 HB, 8 CF, 23 ENV) and 47 SC in 2B, 123 total. Historical case ownership
stays here. The [Mechane plan](mechane-test-plan.v000.001.md) consumes the SC cases
against Foundation. Retain SC-24 and SC-25.03. Any changed condition requires a fresh vector.

| Aliases | Execution allocation | Review |
| --- | --- | --- |
| PR-01–15, OS-01–04, CO-01–02, HB-0001 | 2A Calliope, all retained | DR-1–3, AC-6/11 |
| CF-01–04, ENV-01–07 | 2A Calliope supplement | [Software DR-9](../../design/review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-9), AC-19/20, AC-11 |
| SC-01–07,17–22 | 2B Foundation, explicit assembly and plant namespace fixture | DR-1–2, AC-4/5 |
| SC-08–16,23–29 | 2B Foundation, ordinary owner and deferred assessment probe | DR-2–4, AC-6/11 |
| SC-30–31 | 2B Foundation, real container | DR-4, AC-6/10/11 |
| MC-01–06 | Deferred to Mechane System cases | DR-9, AC-8/11/15 |

Each full [vector ID](../../governance/test-identification.md) binds one scenario permanently.
The portion before the dot identifies the owned case. Outcome aliases preserve the assignment.
U means Unit, I means component Integration with ordinary Java collaborators, CDI means Integration
with an actual Jakarta CDI container. A row passes only if every stated observation holds.
Use the adjudicated contracts and resolve remaining API choices before execution. Update affected bindings before
execution if necessary, retiring changed conditions and assigning fresh numbers.

## Harness

Use Java 21, synthetic values and separate workers. For contention signal entry from inside the
holder's callback, start the contender at a barrier and confirm attempted acquisition with a bounded
worker stack or wait-state observation before interrupting or asserting exclusion. Release in finally,
join every worker and propagate failures. No sleep-based ordering or same-thread reentrant probes.
Use monotonic elapsed time at the acquisition call. For positive budgets require at least the budget
minus measured clock resolution and completion within budget plus 500 ms on an unloaded runner.
For immediate attempts require return before owner release within 250 ms. Bound barriers and joins
at 5 s and scenarios at 30 s. Distinguish scheduler or harness uncertainty from contract failure.
A requested exception inside a vector can satisfy its oracle. Harness expiry is TIMEOUT.

## 2A · Exclusive access

Use distinct owned mutable buffers, inspect only copied values and identify writes with unique tokens.
Exercise both signatures of each operation. Review ownership examples, private per-wrapper non-fair lock,
immutable default, absence of lock exposure and absence of alternate access interfaces.

| Vector | Outcome | Level | Stimulus → required observation |
| --- | --- | --- | --- |
| CALLIOPE-PR-0001.01 | PR-01 | U | Read sum of [2,3] → 5 once, second read still [2,3]. |
| CALLIOPE-PR-0002.01 | PR-02 | U | Append 4 to [2], read [2,4], replace with [8] using 1 s override → only [8]. |
| CALLIOPE-PR-0003.01 | PR-03 | U | Barrier-start four writers each doing 500 protected read/increment/write operations → exactly 2,000 from zero. |
| CALLIOPE-PR-0004.01 | PR-04 | U | Pause update of (0,0) at (1,0), queue reader, finish (1,1) → no early completion and only (1,1). |
| CALLIOPE-PR-0005.01 | PR-05 | U | Hold factory-default resource through read → dedicated checked timeout near 1,000 ms. |
| CALLIOPE-PR-0005.02 | PR-05 | U | Hold resource constructed with 120 ms through update → timeout near 120 ms. |
| CALLIOPE-PR-0006.01 | PR-06 | U | On 2 s default, contend with 80 ms override → timeout near 80 ms, subsequent default still 2 s under contention. |
| CALLIOPE-PR-0006.02 | PR-06 | U | Zero default, explicit 2 s read → wait until confirmed queued then release, read succeeds. |
| CALLIOPE-PR-0007.01 | PR-07 | U | Throw marker in update → identical exception reaches caller and another worker replaces successfully. |
| CALLIOPE-PR-0007.02 | PR-07 | U | Throw marker in read → original exception and subsequent cross-thread update succeeds. |
| CALLIOPE-PR-0008.01 | PR-08 | U | Interrupt queued 4 s update → InterruptedException before release, zero callbacks, original value intact. |
| CALLIOPE-PR-0009.01 | PR-09 | U | Race append B against exchange of [A] for [] → detached/current exactly [A,B]/[] or [A]/[B]. No omission or duplication. |
| CALLIOPE-PR-0010.01 | PR-10 | U | Hold X, update Y and read result on another worker before releasing X → both Y calls succeed. |
| CALLIOPE-PR-0011.01 | PR-11 | U | Keep two aliases to wrapper, replace through first then exchange through second → same wrapper and latest contents visible through both. |
| CALLIOPE-PR-0012.01 | PR-12 | U | Hold [A], attempt read, update, replace and exchange sequentially with 20 ms each → four timeouts, no callback, no returned buffer, still [A]. |
| CALLIOPE-PR-0013.01 | PR-13 | U | Exchange [A] for [] with 1 s override, pause detached processing, append C concurrently → detached [A], installed [C] before processing resumes. |
| CALLIOPE-PR-0014.01 | PR-14 | U | Construct with −1 ns → immediate argument rejection. |
| CALLIOPE-PR-0014.02 | PR-14 | U | Supply −1 ns to each overload on free resource → all rejected, no callback or change. |
| CALLIOPE-PR-0015.01 | PR-15 | U | Zero default on free resource → first update succeeds exactly once. |
| CALLIOPE-PR-0015.02 | PR-15 | U | Explicit zero on held resource → immediate checked timeout, no mutation. |

## 2A · Supporting values

| Vector | Outcome | Level | Stimulus → required observation |
| --- | --- | --- | --- |
| CALLIOPE-OS-0001.01 | OS-01 | U | Compare enum set exactly to UNKNOWN, INITIALISING, OPERATIONAL, DEGRADED, FAILED, STOPPING, STOPPED. Construct and read each unchanged. |
| CALLIOPE-OS-0002.01 | OS-02 | U | Create two (DEGRADED, D1, slow) records and one differing only in description → equal pair with equal hashes, third unequal, fields private final and original tuple unchanged. |
| CALLIOPE-OS-0003.01 | OS-03 | U | Pass null status to both constructors → both reject before publication. |
| CALLIOPE-OS-0004.01 | OS-04 | U | Status-only UNKNOWN yields two nulls. Supply reason alone then description alone → each preserves the other null. |
| CALLIOPE-CO-0001.01 | CO-01 | U | Construct base directly twice → independent usable objects with no required fields. |
| CALLIOPE-CO-0002.01 | CO-02 | U | Create Limits with nested input [[3]], mutate source to [[9]], try editing exposed nested list → typed read still [[3]], no writable alias. |

## Additional 2A vectors

| Vector | Level | Stimulus → required observation |
| --- | --- | --- |
| CALLIOPE-PR-0014.03 | U | Supply null value, callback, replacement and timeout individually while access is blocked where applicable → reject before entry and preserve contents. |
| CALLIOPE-PR-0014.04 | U | Request Long.MAX_VALUE seconds while held → confirm queued and release, success without overflow. |
| CALLIOPE-PR-0015.03 | U | Hold beyond 500 µs → positive timed wait and timeout under harness bounds. Verify nanosecond conversion separately. |
| CALLIOPE-PR-0009.02 | U | Exchange same object → rejection, no ownership transfer. Mutate independent detached copy after valid exchange → current buffer unchanged. |
| CALLIOPE-PR-0001.02 | U | Return frozen nested values then update source → unchanged snapshot, all mutation attempts refused. |
| CALLIOPE-PR-0015.04 | U | Enter zero attempt with interrupt set → InterruptedException without callback. |
| CALLIOPE-HB-0001.01 | U | Construct component and activity data → independent UNKNOWN records, pending false, optional times absent. Verify exactly UNKNOWN, VALID, INVALID, EXPIRED. |
| CALLIOPE-HB-0001.03 | U | Use 2 s minimum and 8 s maximum. Snapshot a pending heartbeat with prior VALID, all three times and both secrets set. Mutate the source. Verify an immutable detached snapshot retaining only the same Topic, bounds, times, status and pending flag. Neither secret appears in the snapshot or diagnostic rendering of either object. |
| CALLIOPE-HB-0001.04 | U | Minimum 8 s and maximum 2 s → reject the reversed pair. |
| CALLIOPE-HB-0001.05 | U | Both bounds 2 s → accept and retain both. |
| CALLIOPE-HB-0001.06 | U | Null minimum with positive maximum → reject. |
| CALLIOPE-HB-0001.07 | U | Zero minimum with null maximum → reject. |
| CALLIOPE-HB-0001.08 | U | Minimum −1 ns with positive maximum → reject. |
| CALLIOPE-HB-0001.09 | U | Both bounds zero → reject. |
| CALLIOPE-HB-0001.10 | U | Zero minimum and maximum −1 ns → reject. |
| CALLIOPE-HB-0001.11 | U | Null heartbeat Topic with valid bounds → reject. |
| CALLIOPE-HB-0001.12 | U | Use a zero minimum and positive maximum with unrelated owner-supplied Topic shapes, including a single opaque value and a mixed-case multi-entry path. Retain each Topic unchanged in data and snapshot without parsing, a second identifier or a UUID field. |
| CALLIOPE-HB-0001.13 | U | After VALID, represent INVALID with a later assessment → preserve lastHeartbeat and expose the new assessment independently of pending. |
| CALLIOPE-HB-0001.14 | U | After VALID, represent EXPIRED with a later assessment → preserve lastHeartbeat and expose the new assessment independently of pending. |

Use the owner’s ProtectedResource for mutable data and snapshot capture. Inspect for
redundant internal locking and verify the assigned packages. Exercise zero minimum
with positive maximum as a valid control. Check construction and any supported changes,
including preservation of the previous valid pair on rejection. Supply data directly,
without scheduling, transport, activity hooks or a UUID codec.

## 2A · Supplementary configuration

The [supplement](../../implementation/bl-0016-increment-2-design-note.v000.005.md#2a--supplementary-configuration-foundation)
defines the corrected parsing rules. CF covers AC-19 and ENV covers AC-20.
CALLIOPE-ENV-0002.04 is retired. Its original both-empty outcome remains in
[000.004](calliope-test-plan.v000.004.md). Use .06–.09 for the distinct outcomes. Apply AC-11 to the complete candidate.
Use synthetic fixtures only. Run each typed input through mandatory and optional
access with a distinct valid default. Assert the indicated result for both.
Run environment integration probes in bounded child JVMs with controlled keys,
no inherited test keys, separate captured streams and no process-wide mutation.
Unit probes may substitute a deterministic lookup. Keep raw captured values out
of assertion messages and retained evidence.

| Vector | Alias | Level | Stimulus → required observation |
| --- | --- | --- | --- |
| CALLIOPE-CF-0001.01 | CF-01 | U | Construct ConfigurationFile without arguments, set and replace configurationFileName → latest name returned without file access. |
| CALLIOPE-CF-0001.02 | CF-01 | U | Construct SolutionOwner without arguments, set distinct organisationName, contactName and contactDetail → all read independently and remain writable. |
| CALLIOPE-CF-0001.03 | CF-01 | U | Construct SoftwareComponentConfigurationFile without arguments, set solutionOwner, solutionName and componentDescription → all round-trip and owner replacement leaves other fields intact. |
| CALLIOPE-CF-0002.01 | CF-02 | U | Compile test subclasses of all three classes and use a component file through its direct ConfigurationFile base → inherited name, version and checksum share one writable state. |
| CALLIOPE-CF-0002.02 | CF-02 | U | Compare declaration types against ConfigurationObject → no effective-object ancestry, CO-01/02 still pass and existing base source hash is unchanged. |
| CALLIOPE-CF-0003.01 | CF-03 | U | Change version from draft-A to draft-B with fixed software and Topic versions → exact declaration revision changes independently. |
| CALLIOPE-CF-0003.02 | CF-03 | U | Supply and replace mixed-case checksum text including an opaque placeholder → exact text preserved without calculation, format enforcement or verification. |
| CALLIOPE-CF-0004.01 | CF-04 | U | Supply distinct versioned Concept and Role Topics with different valid path depths, then replace only Role → ordered entries and versions preserved independently without a common RDN schema. |
| CALLIOPE-ENV-0001.01 | ENV-01 | I | Under Turkish default locale read i.site-id from I_SITE_ID → supplied value recovered. |
| CALLIOPE-ENV-0001.02 | ENV-01 | U | Normalise a.-b_c → A__B_C with each separator retained. |
| CALLIOPE-ENV-0002.01 | ENV-02 | I | Absent mandatory key for each supported type → missing-property failure. |
| CALLIOPE-ENV-0002.02 | ENV-02 | I | Absent optional key for each type → exact explicit default including false, zero and a typed enum. |
| CALLIOPE-ENV-0002.03 | ENV-02 | I | Present padded string → both accessors preserve whitespace and ignore any default. |
| CALLIOPE-ENV-0002.05 | ENV-02 | I | Present empty typed input → Boolean, Integer and Enum report invalid value, distinct from missing. |
| CALLIOPE-ENV-0002.06 | ENV-02 | I | Mandatory String with a present empty value → invalid value, distinct from missing. |
| CALLIOPE-ENV-0002.07 | ENV-02 | I | Optional String with a present empty value and nonempty default → empty String. |
| CALLIOPE-ENV-0002.08 | ENV-02 | I | Mandatory String with only spaces and tabs → invalid value, distinct from missing. |
| CALLIOPE-ENV-0002.09 | ENV-02 | I | Optional String with only spaces and tabs and a nonblank default → exact supplied whitespace sequence. |
| CALLIOPE-ENV-0003.01 | ENV-03 | U | TrUe and FALSE → corresponding Boolean values. |
| CALLIOPE-ENV-0003.02 | ENV-03 | U | yes, 1 and padded false → invalid Boolean without silent false or fallback. |
| CALLIOPE-ENV-0004.01 | ENV-04 | U | +17, 0, -2147483648 and 2147483647 → exact Integer values. |
| CALLIOPE-ENV-0004.02 | ENV-04 | U | -2147483649 and 2147483648 → range rejection without wrapping. |
| CALLIOPE-ENV-0004.03 | ENV-04 | U | 1.5, 0x10, sign alone and padded digits → invalid Integer. |
| CALLIOPE-ENV-0005.01 | ENV-05 | U | Two enum classes share READY and override toString → exact name returns the requested class's constant. |
| CALLIOPE-ENV-0005.02 | ENV-05 | U | Unknown, lower-case, padded and ordinal tokens → invalid Enum. |
| CALLIOPE-ENV-0005.03 | ENV-05 | U | Compile typed consumer and negative mismatched default fixture without raw types → correct binding compiles, wrong enum type fails compilation. |
| CALLIOPE-ENV-0006.01 | ENV-06 | I | Distinct synthetic markers in successful String reads and defaults → no marker in logs, stdout or stderr. |
| CALLIOPE-ENV-0006.02 | ENV-06 | I | Unique malformed markers for each typed parser → no marker in logs, streams, thrown text, causes or suppressed exceptions. |
| CALLIOPE-ENV-0007.01 | ENV-07 | U | Null or blank property name → invalid argument before lookup. |
| CALLIOPE-ENV-0007.02 | ENV-07 | U | Missing enum class → invalid argument even when a default is supplied. |
| CALLIOPE-ENV-0007.03 | ENV-07 | U | Simulate denied environment access → distinct safe failure even with a default. |

For ENV-06 prove capture is active with an unrelated control message and inspect
logging and exception paths for bypasses. Review JavaDoc for every declaration
field and type. Verify the JDK-only dependency boundary and absence of loader,
override, identity, authorisation and reconciliation behaviour. Rerun all 45 original
active 2A vectors against the combined candidate. Record fresh observations for
each alongside the 31 additions. Earlier focused results cannot cover this revision.

## 2B · Realised component

Use a minimal concrete probe with constructor marker, specification counters, hook event journal,
controllable failures and a typed consumer. Use existing valid versioned Topic fixtures, solution
Demo and distinct Role. Limits A=(1,[10]), B=(2,[20]), C=(3,[30]) are immutable. Other is an unrelated
configuration subtype. Inspect wrapper identity or induce contention via test-only inspection of
the private wrappers, without exposing locks or adding production test APIs. Set up negative graph
conditions in a controlled fixture when public construction precludes them. Review these fixtures
against the actual association phase. No fabricated successful CDI association.

| Vector | Outcome | Level | Stimulus → required observation |
| --- | --- | --- | --- |
| CALLIOPE-SC-0001.01 | SC-01 | I | Pass probe to ApplicationComponent consumer, add valid identifier, resolve and validate. Register runtime child → native digest and traversal unchanged, direct non-generic ancestry preserved. |
| CALLIOPE-SC-0002.01 | SC-02 | I | Construct original and replica, terminate original, create restart and replacement → four distinct stable UUIDs, original reference readable, restart of old object refused. Review no restart UUID storage. |
| CALLIOPE-SC-0002.02 | SC-02 | I | Round-trip canonical reference. Hold UUID fixed in value fixtures and vary one entry version then namespace case → both references distinct, all versions preserved, getConcept derives from reference. |
| CALLIOPE-SC-0003.01 | SC-03 | U | Omit Concept with valid Role → failed start before specialised work. |
| CALLIOPE-SC-0003.02 | SC-03 | U | Omit Role with valid Concept → failed start without readiness. |
| CALLIOPE-SC-0003.03 | SC-03 | U | Change specification suppliers after start → retained Role, Concept and reference unchanged, no setters. |
| CALLIOPE-SC-0004.01 | SC-04 | U | Inspect five counters before start, initialise then repeatedly read all attributes → zero before, constructor marker present at evaluation, one each thereafter. |
| CALLIOPE-SC-0005.01 | SC-05 | U | Override only mandatory specifications and hooks → base token retrieves same non-null default snapshot twice. |
| CALLIOPE-SC-0006.01 | SC-06 | U | Specify Limits and A → typed read returns A with nested 10, no caller cast or generic component needed. |
| CALLIOPE-SC-0007.01 | SC-07 | U | Request Other from Limits component → type rejection, A unchanged. |
| CALLIOPE-SC-0007.02 | SC-07 | U | Declare Limits but supply Other initially → FAILED before additional initialisation. |
| CALLIOPE-SC-0007.03 | SC-07 | U | Propose Other to enabled Limits owner → rejected before application, A remains. |
| CALLIOPE-SC-0008.01 | SC-08 | I | Observe UNKNOWN, INITIALISING with reference and configuration in hook, null return, default finalisation once → OPERATIONAL. |
| CALLIOPE-SC-0009.01 | SC-09 | I | Return INIT-1 after registration → FAILED retaining INIT-1, no finalisation, partial membership unwound. |
| CALLIOPE-SC-0010.01 | SC-10 | I | Throw marker from initialisation → first cause retained, FAILED, no successful finalisation or later restart. |
| CALLIOPE-SC-0010.02 | SC-10 | I | Interrupt blocked lifecycle publication, release for recovery → no leaked checked exception or readiness, interruption restored, primary failure retained. |
| CALLIOPE-SC-0011.01 | SC-11 | U | Override finalisation to record pending assessment → invoked once, INITIALISING remains, no watchdog or automatic promotion. |
| CALLIOPE-SC-0012.01 | SC-12 | I | Alternate (DEGRADED,D,slow) and (OPERATIONAL,O,ready) during barrier-coordinated reads → only whole tuples and unchanged earlier snapshots. |
| CALLIOPE-SC-0012.02 | SC-12 | I | Expire a copied observation and change external permission/request fixtures → unchanged local state. Inspect absence of external setter, permission inference and generic transition engine. |
| CALLIOPE-SC-0013.01 | SC-13 | I | Hold state wrapper across getter then owner setter → distinct timeout per call and no write. |
| CALLIOPE-SC-0013.02 | SC-13 | I | Hold configuration wrapper through typed read → timeout without fallback snapshot. |
| CALLIOPE-SC-0013.03 | SC-13 | I | Interrupt separate queued state read, owner write and configuration read under respective holds → each propagates InterruptedException without changes. |
| CALLIOPE-SC-0014.01 | SC-14 | I | Terminate healthy probe twice → hook observes STOPPING once, cleanup precedes STOPPED, further operational writes and restart refused. |
| CALLIOPE-SC-0015.01 | SC-15 | I | Return TERM-1 → FAILED with reason, never STOPPED, later work refused. |
| CALLIOPE-SC-0016.01 | SC-16 | I | Throw TERM-2 from attached child termination → inverse links cleared, FAILED with original cause. |
| CALLIOPE-SC-0016.02 | SC-16 | I | Fail hook then induce cleanup failure with live child → primary hook error retained, cleanup problem separately visible, no success. |
| CALLIOPE-SC-0017.01 | SC-17 | I | Assemble root, two same-Concept siblings and grandchild → root parent null, direct unordered sets and inverse references exact before each child hook. |
| CALLIOPE-SC-0018.01 | SC-18 | I | Attempt second registration and distinct fixture with duplicated UUID → original sole member, no new inverse. |
| CALLIOPE-SC-0018.02 | SC-18 | I | Race two parents for one initialising child → exactly one matching pair, loser unchanged. |
| CALLIOPE-SC-0019.01 | SC-19 | I | Attempt self-registration during start → no edge. |
| CALLIOPE-SC-0019.02 | SC-19 | I | With A→B→C attempt C→A while otherwise eligible → reject, original tree unchanged. |
| CALLIOPE-SC-0020.01 | SC-20 | I | Save set, try clear and iterator removal then add sibling legitimately → edits rejected, old snapshot unchanged, fresh set includes sibling. |
| CALLIOPE-SC-0021.01 | SC-21 | I | Try removing live child and moving it to second parent → both routes refused, original pair intact. |
| CALLIOPE-SC-0022.01 | SC-22 | I | Terminate one sibling → both active directions removed only for it, history retained, reattachment refused. |
| CALLIOPE-SC-0023.01 | SC-23 | U | Submit B with capability false → unsupported, hook counter zero, A retained. With only flag enabled default hook returns “Dynamic configuration is not supported”. |
| CALLIOPE-SC-0024.01 | SC-24 | I | Enable both overrides, pause application of B → read A, return null, read complete B, retained A unchanged. |
| CALLIOPE-SC-0025.01 | SC-25 | I | Hook returns BAD after restoring effective A → error visible, identical A installed and effective. |
| CALLIOPE-SC-0025.02 | SC-25 | I | Throw after partial effect without restoration → installed A, operational failure reported, no false recovery. |
| CALLIOPE-SC-0025.03 | SC-25 | I | Hold wrapper after hook entry through publication timeout → A still installed after release, mismatch reported, normal work blocked. |
| CALLIOPE-SC-0026.01 | SC-26 | I | Pause B in hook, queue C, release B → peak active hooks one, C sees B installed, final C. |
| CALLIOPE-SC-0026.02 | SC-26 | I | Hold B at an external wait, submit C, read A and probe shared resources independently → reads and probes finish before B resumes, no overlapping application, then publish B before C. Race termination separately and exclude late admission. |
| CALLIOPE-SC-0027.01 | SC-27 | I | Race repeated A/B swaps with readers across barriers → only (1,[10]) or (2,[20]), no mixed or mutated retained values. |
| CALLIOPE-SC-0028.01 | SC-28 | I | Pause in STOPPING and submit B, repeat after termination → no application or publication in either phase. |
| CALLIOPE-SC-0028.02 | SC-28 | I | Admit B first, queue termination then release B → publication before STOPPING, no post-close mutation. |
| CALLIOPE-SC-0029.01 | SC-29 | I | Capture both wrapper identities at construction, initialise, update state, reconfigure and terminate → same two distinct objects throughout. |
| CALLIOPE-SC-0030.01 | SC-30 | CDI | Bootstrap real provider, resolve dependent bean, destroy via container then close → one initialisation and one termination in order, OPERATIONAL then STOPPED in external journal. No manual callbacks. |
| CALLIOPE-SC-0031.01 | SC-31 | CDI | Inject container-created unique token collaborator into fresh dependent probe with no fallback → additionalInitialisation records matching token before readiness. Unsatisfied injection control must never reach ready. |

Use a test-only CDI SE provider with explicit bean registration, dependent scope to avoid normal-scope
proxy restrictions and a separately retained journal. Record provider/API versions, discovery mode,
resolution, injected token, callback counts and destruction evidence. Missing provider leaves both
cases unexecuted. Reflection, mocks and direct invocation cannot satisfy either case.

## Integrated checks

For AC-11 compare exact candidate to established prior results. Plan bounded Java 21
`mvn -pl calliope -am clean test`, `mvn -pl calliope -am dependency:tree`, `mvn test` and
`mvn verify` with applicable integration profiles and actual harnesses identified at execution.
Add focused Foundation and consumer builds when present. Inventory suites and skips. Exercise existing Topic, component reference, InformationUnit, Pragma,
native model and affected consumer behaviour. Inspect packaged classes, signatures and transitive
edges for no core reversal, changed native types, service dependencies or production CDI provider.
Review Javadoc, defensive paths and safe diagnostics. Apply [solution gates](system-test-plan.md#integrated-paradeigma-gate)
including K12/K13 and separately due Paradeigma witnesses. Local tests cannot establish System coverage.

Record each vector's executable locator, exact source and effective configuration inventories,
commands, environment, observations, timings, adverse diagnostics and PASS, FAIL, TIMEOUT, STALLED
or UNRESOLVED in software-0.0.4/001. Identify unexecuted checks separately with reason and seek
Solution Architect treatment for every missing or adverse gate. A plan supplies no verification result.

<a id="downstream"></a>
## Downstream

See the Mechane System plan cases for these retained aliases. No Increment 2 credit.

| Scenario | Future observation |
| --- | --- |
| MC-01 | Two eligible instances fulfil one Concept → an eligible instance can serve it. |
| MC-02 | Actor fails in healthy plant → host health cannot confer actor availability. |
| MC-03 | Plant receives work for failed actor → receipt cannot count as processing. |
| MC-04 | Actor fails mid-request → neither silent loss nor false completion. |
| MC-05 | Failed actor reinstantiated → fresh lifetime identity, old reference historical. |
| MC-06 | All providers unavailable with healthy plants → capability unavailable. |
