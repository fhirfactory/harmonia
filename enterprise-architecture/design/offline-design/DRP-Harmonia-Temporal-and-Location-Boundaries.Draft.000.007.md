<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Harmonia Temporal and Location Boundaries — Draft 000.007

| Review field | Value |
| --- | --- |
| Standing | Offline architectural model proposal for Codex review |
| Predecessor | [Draft.000.006](DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.006.md) |
| Architecture baseline | 1.1.26 — current accepted baseline; this draft is not incorporated |
| Intended consumers | Themis, Ergon, DigitalTwin, Assurance, other governed capabilities |
| Related | [Policy Encapsulation Draft.000.007](DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.007.md) and [Candidate 002 reconciliation report](Themis-Authorisation-and-Boundaries-Candidate-002-Reconciliation-Report.md) |

## 1. Purpose

Define reusable, **domain-independent boundary descriptions** for temporal and
location constraints. These are Core Object concepts, not Themis-owned models.
They describe the boundary, but do **not** apply inclusion/exclusion,
adjudicate a policy, or determine which observed occurrence is compared.

The following forms are the Solution Architect's agreed conceptual coverage.
This DRP does not prescribe a specific Java class hierarchy, recurrence
algorithm, geospatial engine, encoding or data store.

## 2. TemporalBoundary — required representable forms

| Form | Conceptual constraint |
| --- | --- |
| One-off start/end TimeOfDay | A single occurrence with specified clock-time bounds and a resolvable occurrence/calendar anchor |
| One-off start/end DayOfWeek | A single day-of-week window with a resolvable week or occurrence anchor |
| Ongoing TimeOfDay/DayOfWeek | Recurring weekly clock-time window |
| One-off Date-Range | Calendar date start/end interval |
| Ongoing Date-Range/DayOfWeek/TimeOfDay | A recurrence restricted by a date range, days of week and clock time |
| Ongoing Date-Range/TimeOfDay | A daily clock-time recurrence limited to a date range |
| Duration: EffectiveStart/EffectiveEnd | Effective interval with explicit start and end instants |
| Duration: EffectiveStart/Period | Effective interval with start and a duration/period |

The Solution Architect described seven grouped forms; the two duration
representations are shown as separate rows for clarity. This list is a
**representational requirement**, not a claim that all temporal matching
semantics must be built in `software-0.0.0` or R1/R2.

Distinguish calendar day, day of week, local wall-clock time and absolute
instant when representing a form. **One-off TimeOfDay and DayOfWeek forms
need an occurrence/calendar anchor** to distinguish a single occurrence from
a recurrence; the anchor may be carried by the referring context but must be
resolvable without ambiguity. Define endpoint inclusion, interval ordering,
and how intervals spanning midnight or a week boundary retain their meaning.
The Date-Range constrains calendar days, not automatically absolute instants.
`EffectiveStart/Period` must distinguish elapsed duration from calendar-relative
periods (e.g. 24 hours versus one calendar day across daylight-saving changes).

The model must be capable of preserving correct meaning through interchange.
Recurrence evaluation, DST gaps/overlaps, leap-day handling and scheduling
engines may be deferred; a consumer must never treat unsupported or ambiguous
required temporal constraints as unrestricted matches.

## 3. Temporal reference is external

Two distinct reference choices are **not fields of TemporalBoundary**:

1. **Which time is tested?** Event time, observation time, execution time,
   request time or another relevant occurrence is selected by the containing
   or referencing object/consumer.
2. **Which time-zone frame interprets calendar/clock constraints?** The
   containing or referencing context supplies a `LOCAL` or `CENTRAL` flag.
   The governing consuming contract must identify the trusted source of the
   applicable locality or central clock/zone definition, not infer it from
   a JVM host default. If that source or the tested time fact is unavailable,
   an authorisation consumer must not grant on the unverified condition.
   Neither selection belongs in `TemporalBoundary`.

`TemporalBoundary` therefore describes *when* relative to supplied reference
values, rather than choosing its own subject, timezone or clock authority.

## 4. LocationBoundary — conceptual coverage

| Dimension | Meaning |
| --- | --- |
| Physical location | Geographic point, area or region |
| Logical location | Facility, site, node, deployment domain or equivalent logical place |
| Location provenance | How a location assertion was established, its source and trust/accuracy qualification; distinguish provenance of boundary definition from evidence of the observed location |
| Uncertainty/precision | Known at varying precision, uncertain, or unavailable — not silently equivalent to a match |

The containing/referencing context decides **which** location is tested:
client origin, information origin, execution location or other governed
location. `LocationBoundary` describes a constraint; it does not choose the
subject whose location is evaluated.

Reuse existing `Place`, `Location`, `Geolocation`, `LocationIdentity` and
`LocationClassification` concepts where their authority and meaning fit.
`InformationCoordinates.InformationLocation` and `OriginMetadata` do not
implicitly establish a requester's physical whereabouts or a runtime node's
geographic location. A runtime node/deployment domain requires a governed
mapping to any logical location used in a boundary. The **boundary
constraint** is distinct from **observed location evidence**, including its
subject, source, observation time, precision, provenance and reliability.
An unknown, stale or untrusted observation is not the same as a known
out-of-scope position.

Location provenance is an applicable representational concern, not an
instruction to select GPS, IP geolocation, a particular geospatial technology,
or a trust model in this draft.

## 4A. Request-side observed facts

The agreed `AuthorisationRequestItem` has `associatedInstant: Instant` and `associatedLocation: Location`, as well as `dataSecurityRequirements: List<Topic>` for IU security-requirement evaluation. These are **request facts**, not a replacement for the reusable `TemporalBoundary` or `LocationBoundary` constraint model. The owning caller or runtime context supplies the intended observation/event reference and trusted source; Themis verifies required authority. The local/central time-frame choice remains in the containing/referencing context, **not** in `TemporalBoundary`. An IU reference does not itself establish trustworthy physical location or event time. Likewise, IU `SecurityMetadata.requirements` are separately bound or verified by Themis; their inclusion in a request does not change the reusable boundary objects or transfer authorisation responsibility to them. No geographic/recurrence engine is required by including these fields; unsupported required predicates cannot authorise.

See [Authentication and Authorisation Framework Draft.000.006](DRP-Authentication-Authorisation-Framework.Draft.000.006.md) for request composition and its AND semantics. Those semantics belong to the request, **not** to the boundary objects.

## 5. Exclusion/inclusion and ownership

Neither boundary carries a universal `INCLUDE`/`EXCLUDE` policy role.
**The consuming logic** decides whether a boundary is applied as an inclusion,
exclusion or other domain-specific constraint and decides how multiple
boundaries combine. A Themis scoped block is a property of the
`AuthorisationProfileItem` adjudication strategy, not an intrinsic negative
`TemporalBoundary` or `LocationBoundary`.

These boundaries are suitable for reuse by Themis authorisation envelopes,
Ergon checkpoints/execution, DigitalTwin behavioural models and Assurance
logic. Ownership and applicability of a particular evaluation remain with
the consumer and the governing architecture.

### Subsequent cross-model clarification — 2026-12-02

For the proposed policy-envelope `SecurityContext`, default construction
requires **explicit wildcard/unrestricted constraints** for both temporal
and location envelopes, alongside explicit universal `TopicMask` defaults
for information/function. This describes a constraint that does not narrow
a match, **not an authorisation grant**. Do not use `null`, omitted values,
empty collections or invalid representations as an implicit wildcard.

For R1/R2 Themis, **only explicit universal temporal and location policy boundaries are executable**. The shared objects remain representable for wider consumers, but non-universal temporal/location authorisation predicates and contextual Client Policy Filtering are deferred to R3. The precise interoperable universal representation must remain explicit, never inferred from absent or malformed data. In particular, do not invent an
executable recurring-time or geographic matcher to supply that default.
The containing/referencing object remains responsible for the tested
occurrence or place and the LOCAL/CENTRAL interpretation. Consuming logic
retains inclusion/exclusion responsibility. An unsupported required
constraint cannot yield a security PERMIT.


### Solution Architect H4 disposition — 2026-12-03

The [independent Themis reconciliation review](Themis-Architecture-Reconciliation-Independent-Review.md) raised H4. The Solution Architect determined that `TemporalBoundary` and `LocationBoundary` remain reusable Core Object descriptions, **but R1/R2 Themis policy evaluation supports explicit universal boundaries only**. All non-universal temporal/location authorisation predicates and contextual Client Policy Filtering (including client-trust/location/time correlations) are **R3 concerns**. This does not defer independent checks using trusted current time for Passport/policy expiry and offline-validity limits. Request-associated time and location remain descriptive facts, not automatically trusted freshness sources. Malformed/unsupported predicates never grant. This is a proposed baseline change awaiting architecture reconciliation, not an implementation instruction.

## 6. Progressive delivery and open questions

The model should make these forms representable from the foundation, without
introducing **any non-universal temporal or location policy predicate** into Themis R1/R2 or `software-0.0.0`. Relationship-graph authorisation
remains explicitly R3, separately from the boundaries here.

Codex should reconcile:

- Existing canonical time/location concepts in the Continuum and Calliope
  rather than duplicating them;
- Representation versus executable matching scope across releases;
- Meaning and authority of `LOCAL`/`CENTRAL` in consuming contexts;
- Unknown, ambiguous or untrusted reference values and appropriate
  consumer-side outcomes;
- Representation of the already-required occurrence anchor for one-off DayOfWeek and TimeOfDay cases in the referencing object;
- How to preserve boundary meaning without prescribing implementation
  details to Junie.

### Codex reconciliation and operational use

The proposed allocation gives Calliope reusable boundary representation
and validation. Each consumer identifies the subject and trusted reference
facts and owns the domain-specific meaning of the match. Themis supplies
authorisation semantics for any supported policy condition. At the existing
Ergon Checkpoints and additional READs in `Ergon.process()`, the framework
and processing code supply the required facts to Themis-governed checks.
DigitalTwin and Assurance may apply supported boundary descriptions under
their own contracts. Representation adds no executable temporal or
geographic predicate to R1/R2.

For a security-relevant constraint, unknown, unsupported or insufficiently
precise required facts cannot yield a grant. **Trusted current time** governs Passport expiry, policy validity and disconnected-authority freshness; an `AuthorisationRequestItem.associatedInstant` may be an event time and is not necessarily that trusted clock. R1/R2 permits only explicit universal location/temporal *policy* boundaries; runtime expiry remains operative. A consumer must distinguish
policy DENY, unavailable or indeterminate determination, and operational
failure as required by its behavioural contract. Representation alone does
not constitute authorisation capability. Core-object delivery is distinct
from future recurrence/geospatial evaluation engines.

This is a proposal for independent review, not an instruction to implement
additional engines, new middleware, or changes to accepted historical
architecture.
