/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlStateRecoveryMonitor;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;

/**
 * Themis-governed OAM routes for global hold and operator-initiated recovery reassessment.
 *
 * <p>{@code /oam/v1/control/recover} does not clear by operator assertion. It asks the
 * {@link ControlStateRecoveryMonitor} to verify the accepted recovery contract now, against a fresh snapshot, and to
 * clear at that snapshot's epoch only if verification succeeds. Automatic recovery runs without this route where
 * matching evidence exists; causes with no resolution contract (including audit-capture causes) remain restricted.
 * The {@code GLOBAL_RECOVERY} privilege only allows an operator to request an earlier verification.</p>
 */
public final class KybernetesControlOamRoutes {
    private final JdbcControlStateStore controls;
    private final ControlStateRecoveryMonitor recoveryMonitor;
    private final ControlPlaneSnapshotReader snapshotReader;
    private final KybernetesThemisAuthorizer authorizer;
    private final PassportCodec passportCodec;
    private final CanonicalJsonCodec jsonCodec;

    /**
     * Binds the authoritative store, current source and the shared verified-recovery path.
     *
     * @param controls durable control-state store
     * @param recoveryMonitor shared cause-aware recovery verifier
     * @param snapshotReader source of a fresh committed authority snapshot
     * @param authorizer Themis policy enforcement point
     * @param passportCodec canonical Themis Passport claims decoder
     * @param jsonCodec canonical JSON codec
     * @throws NullPointerException if a dependency is null
     */
    public KybernetesControlOamRoutes(JdbcControlStateStore controls, ControlStateRecoveryMonitor recoveryMonitor,
                                      ControlPlaneSnapshotReader snapshotReader,
                                      KybernetesThemisAuthorizer authorizer,
                                      PassportCodec passportCodec, CanonicalJsonCodec jsonCodec) {
        this.controls = java.util.Objects.requireNonNull(controls, "controls");
        this.recoveryMonitor = java.util.Objects.requireNonNull(recoveryMonitor, "recoveryMonitor");
        this.snapshotReader = java.util.Objects.requireNonNull(snapshotReader, "snapshotReader");
        this.authorizer = java.util.Objects.requireNonNull(authorizer, "authorizer");
        this.passportCodec = java.util.Objects.requireNonNull(passportCodec, "passportCodec");
        this.jsonCodec = java.util.Objects.requireNonNull(jsonCodec, "jsonCodec");
    }

    /**
     * Requests a global hold only after an affirmative Themis decision and idempotent, expected-epoch check.
     *
     * @param exchange request/response context
     * @throws Exception if current authorization or persistence cannot be established
     */
    public void hold(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/oam/v1/control/hold", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.GLOBAL_HOLD);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 16 * 1024);
        KybernetesHttpSupport.requireExactKeys(input, Set.of("expectedEpoch"));
        long expectedEpoch = KybernetesHttpSupport.positiveLong(input.get("expectedEpoch"));
        UUID operationId = KybernetesHttpSupport.requiredUuidHeader(exchange, "Idempotency-Key");
        ControlStateResult result = controls.holdGlobal(operationId, expectedEpoch,
                "passport-" + passport.passport().passportId(), true);
        respond(exchange, result);
    }

    /**
     * Reassesses recovery now; clears only when the shared verifier establishes the complete contract.
     *
     * @param exchange request/response context
     * @throws Exception if authorization or fresh authoritative snapshot acquisition fails
     */
    public void recover(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/oam/v1/control/recover", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.GLOBAL_RECOVERY);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 16 * 1024);
        KybernetesHttpSupport.requireExactKeys(input, Set.of("expectedEpoch"));
        long expectedEpoch = KybernetesHttpSupport.positiveLong(input.get("expectedEpoch"));
        UUID operationId = KybernetesHttpSupport.requiredUuidHeader(exchange, "Idempotency-Key");
        var source = snapshotReader.read();
        ControlStateResult result = recoveryMonitor.reassess(operationId, expectedEpoch,
                "passport-" + passport.passport().passportId(), source);
        respond(exchange, result);
    }

    private SignedPassport authorize(HttpExchange exchange, KybernetesOperation operation) throws IOException {
        String header;
        try {
            header = KybernetesHttpSupport.singleHeader(exchange.getRequestHeaders(), "X-Harmonia-Passport");
        } catch (IllegalArgumentException duplicate) {
            KybernetesHttpSupport.respondError(exchange, 401, "PASSPORT_INVALID", jsonCodec);
            return null;
        }
        if (header == null) {
            KybernetesHttpSupport.respondError(exchange, 401, "PASSPORT_REQUIRED", jsonCodec);
            return null;
        }
        SignedPassport passport;
        try {
            passport = SignedPassportHeaderCodec.decode(header, passportCodec::decode);
        } catch (RuntimeException invalid) {
            KybernetesHttpSupport.respondError(exchange, 401, "PASSPORT_INVALID", jsonCodec);
            return null;
        }
        if (!authorizer.permits(passport, operation)) {
            KybernetesHttpSupport.respondError(exchange, 403, "THEMIS_DENIED", jsonCodec);
            return null;
        }
        return passport;
    }

    private void respond(HttpExchange exchange, ControlStateResult result) throws IOException {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("operationId", result.operationId().toString());
        document.put("status", result.status().name());
        document.put("state", result.state() == null ? null : result.state().name());
        document.put("controlEpoch", result.controlEpoch());
        document.put("reasonCode", result.reasonCode());
        int status = switch (result.status()) {
            case APPLIED -> 200;
            case REJECTED -> 409;
            case UNRESOLVED -> 503;
            case NOT_FOUND -> 404;
        };
        KybernetesHttpSupport.respondJson(exchange, status, document, jsonCodec);
    }
}