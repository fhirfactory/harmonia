Task-Issued-At: UNRESOLVED
Event source: the operative issue supplied local date/time `2026-12-09 15:01` only; the attributable system event instant, seconds and explicit offset were not retained. The filename prefix is explicitly unresolved; no time is inferred.

# Themis Foundation v000.002 corrective closure — formal Task Detail

- Target / HCRL iteration: `software-0.0.0/001`, pending DR-11.
- Originating Backlog Items: `BL-0010/000.003` and `BL-0011/000.003`.
- Parent candidate: [`themis-foundation-candidate-baseline.v000.002.md`](../../after/test-reports/themis-foundation-candidate-baseline.v000.002.md), aggregate SHA-256 `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`.
- Governing authority: pending HCRL DR-11 and corrective dispositions; the Solution Architect's bounded supplemental-vector waiver; maintained Themis Test Plan revision `000.001`; corrective implementation request; applicable Architecture and Software Development Praxes.
- Standing: correct one confirmed member-probe defect and add the specified missing restart/failover verification only. The Solution Architect retains candidate acceptance and HCRL closure authority.

## Issued assignment

Continue the bounded Themis Foundation corrective work on candidate v000.002. Correct the PostgreSQL HA-pair failure-classification defect and close the verification gap for a committed-but-ineligible revision across Central restart and supported PostgreSQL HA failover. Preserve the existing Bootstrap correction and eligibility mechanism; do not reopen or redesign them.

## Correction A — PostgreSQL HA-pair failure classification

The production `PostgresMemberProbe` must distinguish established member unreachability, reachable connection rejection, authentication failure, TLS verification/negotiation failure, indeterminate connectivity and confirmed authoritative repository corruption. A broad non-timeout SQLState class `08` must not establish unreachability.

Required observable behavior:

1. Both independently configured members positively established as unavailable may produce `HA_PAIR_LOST` and request `SYSTEM_HALT` through the existing Themis control boundary.
2. One unavailable member with a reachable peer does not establish pair loss.
3. Connection rejection, authentication failure, TLS verification failure, timeout, DNS/route uncertainty or other insufficient observations cannot establish member loss; affected operations remain locally withheld.
4. Two rejected or indeterminate observations do not produce `SYSTEM_HALT`.
5. Confirmed authoritative repository corruption remains distinct and requests `HOLD_GLOBAL`.
6. Use realistic JDBC/connection outcomes where practical; do not require production Kybernetes integration or introduce new HA coordination.

## Verification B — ineligible revision across restart and failover

Extend the existing real-PostgreSQL and independent-Central process infrastructure without changing eligibility semantics unless a genuine implementation defect is established. Demonstrate that eligible revision N is effective; N+1 commits durably but remains ineligible while mandatory acknowledgement is withheld; a Central restarts during that state; supported synchronous PostgreSQL promotion occurs before acknowledgement; N remains effective and is the only authority signed, advertised and distributed; another revision cannot commit; the exact original N+1 operation is reconciled; N+1 is eligible exactly once; and both Centrals subsequently recognize N+1 as effective.

## Verification and evidence requirements

- Run focused unit/wire checks for the production member probe and existing control gate.
- Run the real-PostgreSQL probe scenario, the independent-Central restart/promotion scenario, the full `mvn test -B` reactor and the Central `mvn verify -pl themis/themis-central -am -B` Failsafe suite with bounded execution.
- Check the changed behavior against the established architecture/module contracts and run applicable evidence/layout/conformance checks.
- Report actual executable test identifiers, commands, environments, test totals, outcomes, warnings, failures and limitations. Count unique test executions without double-counting rerun Maven summaries.
- Preserve the accepted Test Plan unchanged. Under the existing Solution Architect waiver, report supplemental assertions against their existing parent cases, identify them as unregistered supplemental checks, and do not claim independent stable-vector PASS.
- Produce a new exact candidate manifest and Test/Implementation Reports. Preserve v000.001/v000.002 manifests and all prior reports unchanged. Update pending DR-11 only with actual application/evidence status; do not close it.
- Carry Q1–Q5, the unreproduced `AUTHORITY_UNAVAILABLE` observation, limited/partial audit vectors, fixture-based disaster recovery, and five deferred System Tests with their existing qualifications. Do not claim production Kleio or Kybernetes behavior.

## Scope and exclusions

No Bootstrap reconciliation redesign, eligibility mechanism redesign, Test Plan change, accepted architectural authority modification, downstream implementation, new architecture, new software increment, Logging, release allocation, staging, commit, push, merge, branch switch, HCRL completion or architectural acceptance is authorized. If verification establishes a genuine additional architectural defect, preserve evidence and report it rather than broadening implementation.

## Completion

Stop when the HA-pair classification defect and pending-revision restart/failover verification are corrected and demonstrated, full reactor and live Central verification pass, and the exact v000.003 candidate and evidence are ready for independent review. HCRL `software-0.0.0/001` remains pending Solution Architect acceptance.