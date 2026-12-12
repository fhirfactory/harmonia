# PHI-Sanitized Logging & Diagnostic Formatting

Harmonia enforces strict, platform-wide privacy standards to prevent Protected Health Information (PHI) from appearing in log streams.

---

## 1. Zero-PHI Logging Invariants

1. **Payload Suppression**: Raw HL7 messages, FHIR JSON resource bodies, clinical observation values, diagnosis texts, patient names, and addresses must **never** be emitted into standard loggers (`INFO`, `WARN`, `ERROR`, `DEBUG`, `TRACE`).
2. **Correlation-Only Logging**: Logs emit only transaction IDs, correlation IDs, message types, and masked identifiers:
   ```json
   {
     "timestamp": "2026-09-17T08:00:00.000Z",
     "level": "INFO",
     "logger": "net.fhirfactory.harmonia.pylai.mllp.IncomingAdtMessageProcessor",
     "message": "Processed inbound ADT^A01 message",
     "correlationId": "c8a45e90-f0e2-4b3d-b4b1-9f939e0d720b",
     "messageType": "ADT_A01",
     "sourceSystem": "PARADEIGMA_PAS",
     "targetTask": "Task/10042",
     "durationMs": 42
   }
   ```

------- Legacy Content - Superseded ------- Start ------
Superseded by:
- [Kleio foundational capture authority](../../enterprise-architecture/continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture)

The historical ThemisAuditService capture assignment is superseded by Kleio’s authoritative AuditEvent capture boundary. Audit remains separate from operational Logging.
---------------------------------------------------------

3. **Audit Stream Separation**: Authorized audit entries are sent exclusively via `ThemisAuditService` as non-PHI `ThemisAuditEvent` records tagged with the `AUDIT` security label.

------- Legacy Content - Superseded ------- Finish ----


---

## 2. Sanitization Helpers


------- Legacy Content - Superseded ------- Start ------
Superseded by:
- [Invariant 7](../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging)
- [LoggingPrivacyConformance](../../enterprise-architecture/continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md#architectural-content)

These named helpers are historical descriptions of supporting controls. Structured safe construction and independent safeguards govern current enforcement.
---------------------------------------------------------

- **`FhirSanitizer`**: Strips clinical payload attributes before generating operational telemetry.
- **`PhiLogRouting`**: Custom Logback filter that detects and suppresses accidental payload logging attempts.

------- Legacy Content - Superseded ------- Finish ----
