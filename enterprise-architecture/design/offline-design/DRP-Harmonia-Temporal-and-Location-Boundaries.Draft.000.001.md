<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Harmonia Temporal and Location Boundaries — Draft 000.001

| Review field | Value |
| --- | --- |
| Standing | Offline architectural model proposal for Codex review |
| Architecture baseline | 1.1.26 — current accepted baseline; this draft is not incorporated |
| Intended consumers | Themis, Ergon, DigitalTwin, Assurance, other governed capabilities |
| Related | `DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.001.md` |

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
| One-off start/end TimeOfDay | A single occurrence with specified clock-time bounds; a calendar anchor may be required in the referencing context |
| One-off start/end DayOfWeek | A single day-of-week window; the referencing context determines the actual week/occurrence |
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
instant when representing a form. How ambiguous local times, crossed-midnight
windows, recurrence validity and calendar anomalies are evaluated remains a
consumer-specific and future conformance matter; these must not be silently
assumed away by a false unconditional match.

## 3. Temporal reference is external

Two distinct reference choices are **not fields of TemporalBoundary**:

1. **Which time is tested?** Event time, observation time, execution time,
   request time or another relevant occurrence is selected by the containing
   or referencing object/consumer.
2. **Which time-zone frame interprets calendar/clock constraints?** The
   containing or referencing context supplies a `LOCAL` or `CENTRAL` flag.
   The meaning of the applicable locality/central reference must be established
   by the governing consumer/deployment context, not embedded in
   `TemporalBoundary`.

`TemporalBoundary` therefore describes *when* relative to supplied reference
values, rather than choosing its own subject, timezone or clock authority.

## 4. LocationBoundary — conceptual coverage

| Dimension | Meaning |
| --- | --- |
| Physical location | Geographic point, area or region |
| Logical location | Facility, site, node, deployment domain or equivalent logical place |
| Location provenance | How the location assertion was established, its source and trust/accuracy qualification |
| Uncertainty/precision | Known at varying precision, uncertain, or unavailable — not silently equivalent to a match |

The containing/referencing context decides **which** location is tested:
client origin, information origin, execution location or other governed
location. `LocationBoundary` describes a constraint; it does not choose the
subject whose location is evaluated.

Location provenance is an applicable representational concern, not an
instruction to select GPS, IP geolocation, a particular geospatial technology,
or a trust model in this draft.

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

## 6. Progressive delivery and open questions

The model should make these forms representable from the foundation, without
silently introducing full temporal recurrence evaluation or geographic
adjudication into R1/R2 or `software-0.0.0`. Relationship-graph authorisation
remains explicitly R3, separately from the boundaries here.

Codex should reconcile:

- Existing canonical time/location concepts in the Continuum and Calliope
  rather than duplicating them;
- Representation versus executable matching scope across releases;
- Meaning and authority of `LOCAL`/`CENTRAL` in consuming contexts;
- Unknown, ambiguous or untrusted reference values and appropriate
  consumer-side outcomes;
- Whether one-off DayOfWeek and TimeOfDay cases require a calendar anchor
  in the referencing object;
- How to preserve boundary meaning without prescribing implementation
  details to Junie.

This is a proposal for independent review, not an instruction to implement
additional engines, new middleware, or changes to accepted historical
architecture.
