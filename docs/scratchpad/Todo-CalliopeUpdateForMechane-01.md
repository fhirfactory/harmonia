# BL-0016 — Increment 2A Corrective Design and Assignment Preparation

The Solution Architect has completed the review of the independent Increment 2A findings and agreed the following corrective decisions.

These decisions supersede the previously proposed test-and-documentation-only corrective scope.

## 1. Heartbeat model refinement

Retain the existing Heartbeat model with the following changes:

- Introduce mandatory Duration maxChallengeResponseWait.
- Initialise lastAssessment using Instant.now().
- Include maxChallengeResponseWait in HeartbeatSnapshot.

The resulting Heartbeat attributes are:

```java
private final Topic topic;
private Duration minWaitForNext;
private Duration maxWaitForNext;
private Duration maxChallengeResponseWait;
private Instant lastHeartbeat;
private Instant challengeIssued;
private Instant lastAssessment = Instant.now();
private String challenge;
private String response;
private HeartbeatStatusEnum status = HeartbeatStatusEnum.UNKNOWN;
private boolean awaitingResponse;
```

### Duration invariants

- All three durations are mandatory.
- minWaitForNext must be non-negative.
- maxWaitForNext must be strictly positive.
- maxWaitForNext must be greater than or equal to minWaitForNext.
- maxChallengeResponseWait must be strictly positive.
- No relationship is imposed between maxChallengeResponseWait and the other durations.
- Rejected changes preserve the previous valid values.

### Timing semantics

- minWaitForNext and maxWaitForNext are relative to lastAssessment.
- maxChallengeResponseWait is relative to challengeIssued.
- The initial lastAssessment establishes the initial scheduling reference without implying a completed assessment.
- UNKNOWN remains the initial assessment status.
- The first challenge follows the same scheduling rules as subsequent challenges.

### Assessment semantics

A scheduling delay exceeding maxWaitForNext is distinct from response expiry. It does not itself change the heartbeat assessment status.

A correlated invalid response completes an INVALID assessment.

An outstanding challenge reaching its response deadline without a completed assessment completes an EXPIRED assessment.

Both INVALID and EXPIRED assessments:

- Clear awaitingResponse.
- Advance lastAssessment to the actual assessment time.
- Preserve lastHeartbeat.

Unrelated, duplicate and obsolete responses must not modify the current assessment.

Only a verified valid response advances lastHeartbeat.

Challenge and response values are opaque, component-specific, transient information. Their generation, interpretation, validation and retention policies are determined by the specialised component.

Exclude both values from generic snapshots and diagnostics.

Heartbeat remains externally protected by its owner. Do not introduce internal locking.

## 2. Future Mechane heartbeat metrics

Capture the following agreed metric semantics in the applicable downstream design artefacts:

- internal-component-heartbeat-extended-delay
- internal-component-heartbeat-failure

Extended delay identifies a scheduling violation exceeding maxWaitForNext without issuance of the next challenge.

Failure identifies a completed INVALID or EXPIRED assessment.

Emit one observation per scheduling violation or failed assessment, independently of watchdog polling frequency.

Observations must be attributable to the owning SoftwareComponent instance and Heartbeat Topic.

These observations inform operational assessment. They do not directly modify OperationalState.

Metric capture belongs to the Mechane heartbeat management behaviour, not the Calliope Heartbeat data model.

Do not implement metric capture or heartbeat scheduling behaviour in Increment 2A.

## 3. ProtectedResource timeout refinement

Introduce:

```java
public static final Duration MINIMUM_DURATION = Duration.ofMillis(100);
public static final Duration DEFAULT_DURATION = Duration.ofMillis(1000);
```

Apply the minimum duration to constructor-supplied default acquisition timeouts and explicit per-operation overrides.

Reject durations below MINIMUM_DURATION with IllegalArgumentException, including zero and negative durations.

Retain existing null rejection, interruptible acquisition, checked timeout handling, ownership and callback semantics.

Retain the supplied precision of valid durations and safe handling of conversion overflow.

The earlier zero-duration acquisition contract is explicitly superseded.

## 4. ProtectedResource verification correction

Use practical acquisition timeout intervals, including:

- 500 ms explicit shorter override.
- 1,000 ms default.
- 2,000 ms explicit longer override.

Measure elapsed duration using System.nanoTime().

Round measured elapsed durations down to the nearest 100 milliseconds for the timing assertions.

Verify the complete default timeout following an explicit override.

Test the 100 ms minimum boundary and rejection of unsupported durations independently.

Retain separate verification of duration conversion precision and overflow handling without requiring sub-millisecond scheduler accuracy.

Retain appropriate upper timing bounds and the routine scenario execution limit.

## 5. Environmental property verification correction

Retain the existing production contract and implementation.

Strengthen verification by exercising all applicable valid and invalid inputs through both mandatory and optional accessor paths.

Include:

- Distinguishable valid defaults.
- Numeric overflow.
- Multiple Enum classes with overridden rendering.
- Sensitive-value non-disclosure through both accessor paths.
- Both output stream controls.
- Unsafe nested exception chains.

Boolean parsing remains case-insensitive and whitespace-sensitive.

Do not introduce trimming or fallback on malformed input.

## 6. Heartbeat test ownership correction

Correct all identified violations of ProtectedResource ownership discipline.

Perform mutable observations, updates, invalid setter tests, diagnostic rendering and snapshot capture through the owning ProtectedResource.

Do not retain or access mutable aliases following ownership transfer.

Verify diagnostic non-disclosure using both original and current challenge and response markers.

## 7. Semantic JavaDoc correction

Correct the identified documentation deficiencies in Heartbeat, HeartbeatSnapshot, OperationalState and ProtectedResource.

Document the revised contracts, applicable invariants, preconditions and exceptional outcomes.

Distinguish framework-enforced invariants from caller obligations.

Explicitly document mutable alias restrictions, callback restrictions and disjoint-buffer exchange.

Include a disjoint-buffer exchange example.

## 8. Architecture and governance reconciliation

Assess the agreed refinements against Architecture 1.1.50 and the registered architectural decisions.

Identify any required Enterprise Continuum amendments, architecture review, backlog revisions and downstream design changes.

Preserve the distinction between:

- Increment 2A Calliope data and utility implementation.
- Later Mechane heartbeat management behaviour.
- Later metric capture and operational assessment.

Prepare the necessary governance artefacts, revised Engineering Design Note, Test Plans and corrective Junie implementation Task.

Preserve previous candidate inventories, verification evidence, independent review findings and outstanding qualifications.

Explicitly identify superseded test-vector requirements rather than silently altering their historical meaning.

Retain all outstanding System, Kleio and provenance obligations.

Use a minimum 1,200-second execution budget for subsequent full reactor verification.

Submit the revised artefacts and architecture impact assessment for Solution Architect review.

Do not issue the revised implementation Task, modify production source, record acceptance, commence Increment 2B, allocate a software release, close the HCRL, commit, push or perform Git branch transitions.