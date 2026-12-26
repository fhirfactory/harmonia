# BL-0016 consolidated Foundation engineering notes

Branch `feature/BL-0016-Mechane-Foundation`. Intermediate engineering under the
Solution Architect's branch dispensation. Formal reconciliation and independent
acceptance remain open. The third Calliope Todo supersedes the second on identity.
The assignment supersedes the first Todo's preparation-only boundary.

## Reconcile against [Architecture 1.1.50](../../enterprise-architecture/design/register/1.1.50/hcrl-1.1.50-001.complete.md)

- **DR-1 and DR-2.** Calliope now owns concrete SoftwareComponent with one
  atomic Concept, Role and Instance tuple. Mechane Foundation owns the abstract
  runtime base. Instance Topics extend the version-preserving Role with optional
  Site, Node, Platform and Pod entries and a terminal Instance entry containing
  a locally generated UUID. Reconcile this with solution namespace and versioned
  SoftwareComponentInstanceReference semantics before crossing that boundary.
  The existing reference and its consumers are unchanged. Topic equality ignores
  versions, so replacement checks the full versioned Role.
- **DR-3 through DR-5.** The six architecture capabilities had no corresponding
  Java interfaces in the checkout. The Solution Architect directed minimal
  ConfigurationServer and ComponentRegistry interfaces and Role from configuration.
  SoftwareComponentConfiguration extends the generic ConfigurationObject.
  Subtypes must ensure deep immutability. Resolve by Concept and optional Name.
  Apply before publishing. An unsuccessful update retains the prior snapshot.
  Specialisations must inhibit dependent work when runtime effects are uncertain.
  Dynamic updates are allowed in INITIALISED and STARTED on opt-in and always
  in STOPPED. Role changes require a new identity.
- **Composition.** Keep final methods. Use application-scoped beans restricted
  with `@Typed` to real business interfaces. Weld SE verified this with a test
  ConfigurationServer. The local registry owns containment independently of CDI.
  Bootstrap requires available providers and fails closed on lookup or registration
  failure. Real plant bootstrap, Kybernetes self-registration and reconciliation,
  child-first shutdown, managed deployment and the four unused ports remain open.
  No infrastructure migration or Mesh implementation was attempted.
- **DR-6 and DR-7.** Replace zero and sub-100 ms acquisition vectors with a
  100 ms minimum and 500/1000/2000 ms timing checks. Heartbeat scheduling starts
  at construction and subsequently uses actual assessment time. Response expiry
  uses issue time and an independent positive window. The owner correlates
  responses and drives assessment. Future Mechane supervision should emit
  `internal-component-heartbeat-extended-delay` once when a scheduling maximum
  is exceeded without issuance and `internal-component-heartbeat-failure` once
  per INVALID or EXPIRED assessment. Attribute each to Instance and heartbeat
  Topic independently of polling frequency. Neither metric changes health directly.

AX-04 and AX-14 keep lifecycle, CDI ownership, containment and operational health
distinct. AX-15 and AX-17 require uncertain effects and pending architecture
decisions to remain visible. Preserve System, Kleio and provenance obligations
for later review, including the full-reactor budget of at least 1,200 seconds.

## Engineering verification

JDK 21, Maven 3.8.7, Weld SE 5.1.2.Final.
`mvn -o -pl mechane/mechane-foundation -am clean test` passed 619 Calliope
and 13 Foundation tests with no skips. Initial placement failed two structural
checks. Moving the new component and its naming utility into model.operations
preserved the closed naming API and model.core dependency boundary.
Strict JavaDoc checks passed for the affected production sources.
Solution-wide regression, formal Test Plan and backlog reconciliation, HCRL
processing and independent acceptance remain deferred.
