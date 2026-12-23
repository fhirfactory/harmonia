/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.management;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus;
import net.fhirfactory.harmonia.themis.core.signature.SignedDeploymentIdentityAssertion;

/**
 * Strict canonical wire codec for Central management messages. A fixed prefix distinguishes these unicast requests
 * from Satellite control JSON before protocol dispatch; all nested policy and cryptographic bytes remain bounded.
 */
public final class CentralManagementMessageCodec {
    private static final byte[] PREFIX = "HARMONIA-CENTRAL-MGMT-1\n".getBytes(StandardCharsets.US_ASCII);
    private static final int MAX_MESSAGE_BYTES = 12 * 1024 * 1024;
    private final CanonicalJsonCodec json;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PassportCodec passportCodec;

    /**
     * Configures canonical encoding for repository content, Passport claims and the outer typed envelope.
     *
     * @param json strict bounded JSON codec
     * @param repositoryCodec complete policy repository codec
     * @param passportCodec exact Passport claim codec
     * @throws NullPointerException if a required codec is absent
     */
    public CentralManagementMessageCodec(CanonicalJsonCodec json, PolicyRepositoryCodec repositoryCodec,
                                         PassportCodec passportCodec) {
        this.json = Objects.requireNonNull(json, "json");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.passportCodec = Objects.requireNonNull(passportCodec, "passportCodec");
    }

    /**
     * Identifies the fixed management prefix without parsing or accepting the body.
     *
     * @param bytes received JGroups payload
     * @return true only when the payload begins with this protocol's exact prefix
     */
    public static boolean isManagementEnvelope(byte[] bytes) {
        if (bytes == null || bytes.length <= PREFIX.length || bytes.length > MAX_MESSAGE_BYTES) {
            return false;
        }
        for (int index = 0; index < PREFIX.length; index++) {
            if (bytes[index] != PREFIX[index]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Encodes one closed management message as a prefixed canonical JSON document.
     *
     * @param message request or response with a bounded typed schema
     * @return prefixed canonical bytes for authenticated unicast transport
     * @throws NullPointerException if message is {@code null}
     * @throws IllegalArgumentException if the envelope exceeds its total byte bound
     */
    public byte[] encode(CentralManagementMessage message) {
        Objects.requireNonNull(message, "message");
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("targetCentralId", message.targetCentralId());
        fields.put("requestId", message.requestId().toString());
        if (message instanceof CentralManagementMessage.LoadRepository request) {
            fields.put("type", "LOAD_REPOSITORY");
            fields.put("operationId", request.operationId().toString());
            fields.put("expectedCurrentRevision", request.expectedCurrentRevision());
            fields.put("content", base64(repositoryCodec.encode(request.content())));
            fields.put("actor", encodePassport(request.actor()));
        } else if (message instanceof CentralManagementMessage.ReadSnapshot request) {
            fields.put("type", "READ_SNAPSHOT");
            fields.put("requester", encodePassport(request.requester()));
        } else if (message instanceof CentralManagementMessage.IssuePassport request) {
            fields.put("type", "ISSUE_PASSPORT");
            fields.put("identityEvidence", request.identityEvidence());
            fields.put("selectedRoleId", request.selectedRoleId());
            fields.put("lifetimeSeconds", request.lifetimeSeconds());
        } else if (message instanceof CentralManagementMessage.RenewPassport request) {
            fields.put("type", "RENEW_PASSPORT");
            fields.put("current", encodePassport(request.current()));
            fields.put("identityEvidence", request.identityEvidence());
            fields.put("lifetimeSeconds", request.lifetimeSeconds());
        } else if (message instanceof CentralManagementMessage.ChangeSelectedRole request) {
            fields.put("type", "CHANGE_SELECTED_ROLE");
            fields.put("current", encodePassport(request.current()));
            fields.put("identityEvidence", request.identityEvidence());
            fields.put("selectedRoleId", request.selectedRoleId());
            fields.put("lifetimeSeconds", request.lifetimeSeconds());
        } else if (message instanceof CentralManagementMessage.RevokePassport request) {
            fields.put("type", "REVOKE_PASSPORT");
            fields.put("passport", encodePassport(request.passport()));
            fields.put("identityEvidence", request.identityEvidence());
            fields.put("reasonCode", request.reasonCode());
        } else if (message instanceof CentralManagementMessage.AssignRole request) {
            fields.put("type", "ASSIGN_ROLE");
            fields.put("administrator", encodePassport(request.administrator()));
            fields.put("targetIdentityId", request.targetIdentityId());
            fields.put("roleId", request.roleId());
        } else if (message instanceof CentralManagementMessage.WithdrawRole request) {
            fields.put("type", "WITHDRAW_ROLE");
            fields.put("administrator", encodePassport(request.administrator()));
            fields.put("targetIdentityId", request.targetIdentityId());
            fields.put("roleId", request.roleId());
            fields.put("reasonCode", request.reasonCode());
        } else if (message instanceof CentralManagementMessage.Readiness request) {
            fields.put("type", "READINESS");
            if (request.requester() != null) {
                fields.put("requester", encodePassport(request.requester()));
            } else {
                fields.put("deploymentIdentity", encodeDeploymentIdentity(request.deploymentIdentity()));
            }
        } else if (message instanceof CentralManagementMessage.RevisionResult result) {
            fields.put("type", "REVISION_RESULT");
            fields.put("revision", encodeRevision(result.revision()));
        } else if (message instanceof CentralManagementMessage.SnapshotResult result) {
            fields.put("type", "SNAPSHOT_RESULT");
            fields.put("snapshot", encodeSnapshot(result.snapshot()));
        } else if (message instanceof CentralManagementMessage.PassportResult result) {
            fields.put("type", "PASSPORT_RESULT");
            fields.put("passport", encodePassport(result.passport()));
        } else if (message instanceof CentralManagementMessage.StatusResult result) {
            fields.put("type", "STATUS_RESULT");
            fields.put("status", result.status().status().name());
            fields.put("localHold", result.status().localHold());
            fields.put("readinessFacts", result.status().readinessFacts());
        } else if (message instanceof CentralManagementMessage.RoleAssignmentResult result) {
            fields.put("type", "ROLE_ASSIGNMENT_RESULT");
            fields.put("authorityEpoch", result.authorityEpoch());
        } else if (message instanceof CentralManagementMessage.CommandResult result) {
            fields.put("type", "COMMAND_RESULT");
            fields.put("completed", result.completed());
        } else if (message instanceof CentralManagementMessage.Failure failure) {
            fields.put("type", "FAILURE");
            fields.put("safeReasonCode", failure.safeReasonCode());
        } else {
            throw new IllegalArgumentException("unsupported Central management message");
        }
        byte[] body = json.encode(fields);
        if (PREFIX.length + body.length > MAX_MESSAGE_BYTES) {
            throw new IllegalArgumentException("Central management message exceeds its size bound");
        }
        byte[] encoded = Arrays.copyOf(PREFIX, PREFIX.length + body.length);
        System.arraycopy(body, 0, encoded, PREFIX.length, body.length);
        return encoded;
    }

    /**
     * Decodes the exact prefixed schema and reconstructs signed values without trusting or activating them.
     *
     * @param bytes prefixed payload received from an authenticated transport member
     * @return typed request or response; callers still enforce target identity and policy
     * @throws IllegalArgumentException if the prefix, bytes, type, fields or nested values are invalid
     */
    public CentralManagementMessage decode(byte[] bytes) {
        if (!isManagementEnvelope(bytes)) {
            throw new IllegalArgumentException("Central management prefix or message size is invalid");
        }
        byte[] body = Arrays.copyOfRange(bytes, PREFIX.length, bytes.length);
        Map<String, Object> fields = object(json.decodeCanonical(body));
        String type = text(fields.get("type"));
        String target = text(fields.get("targetCentralId"));
        UUID requestId = uuid(fields.get("requestId"));
        return switch (type) {
            case "LOAD_REPOSITORY" -> {
                keys(fields, "type", "targetCentralId", "requestId", "operationId", "expectedCurrentRevision",
                        "content", "actor");
                yield new CentralManagementMessage.LoadRepository(target, requestId, uuid(fields.get("operationId")),
                        number(fields.get("expectedCurrentRevision")),
                        repositoryCodec.decode(unbase64(text(fields.get("content")))),
                        decodePassport(object(fields.get("actor"))));
            }
            case "READ_SNAPSHOT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "requester");
                yield new CentralManagementMessage.ReadSnapshot(target, requestId,
                        decodePassport(object(fields.get("requester"))));
            }
            case "ISSUE_PASSPORT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "identityEvidence", "selectedRoleId",
                        "lifetimeSeconds");
                yield new CentralManagementMessage.IssuePassport(target, requestId, text(fields.get("identityEvidence")),
                        text(fields.get("selectedRoleId")), number(fields.get("lifetimeSeconds")));
            }
            case "RENEW_PASSPORT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "current", "identityEvidence",
                        "lifetimeSeconds");
                yield new CentralManagementMessage.RenewPassport(target, requestId,
                        decodePassport(object(fields.get("current"))), text(fields.get("identityEvidence")),
                        number(fields.get("lifetimeSeconds")));
            }
            case "CHANGE_SELECTED_ROLE" -> {
                keys(fields, "type", "targetCentralId", "requestId", "current", "identityEvidence",
                        "selectedRoleId", "lifetimeSeconds");
                yield new CentralManagementMessage.ChangeSelectedRole(target, requestId,
                        decodePassport(object(fields.get("current"))), text(fields.get("identityEvidence")),
                        text(fields.get("selectedRoleId")), number(fields.get("lifetimeSeconds")));
            }
            case "REVOKE_PASSPORT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "passport", "identityEvidence", "reasonCode");
                yield new CentralManagementMessage.RevokePassport(target, requestId,
                        decodePassport(object(fields.get("passport"))), text(fields.get("identityEvidence")),
                        text(fields.get("reasonCode")));
            }
            case "ASSIGN_ROLE" -> {
                keys(fields, "type", "targetCentralId", "requestId", "administrator", "targetIdentityId", "roleId");
                yield new CentralManagementMessage.AssignRole(target, requestId,
                        decodePassport(object(fields.get("administrator"))), text(fields.get("targetIdentityId")),
                        text(fields.get("roleId")));
            }
            case "WITHDRAW_ROLE" -> {
                keys(fields, "type", "targetCentralId", "requestId", "administrator", "targetIdentityId", "roleId",
                        "reasonCode");
                yield new CentralManagementMessage.WithdrawRole(target, requestId,
                        decodePassport(object(fields.get("administrator"))), text(fields.get("targetIdentityId")),
                        text(fields.get("roleId")), text(fields.get("reasonCode")));
            }
            case "READINESS" -> {
                if (fields.containsKey("requester")) {
                    keys(fields, "type", "targetCentralId", "requestId", "requester");
                    yield new CentralManagementMessage.Readiness(target, requestId,
                            decodePassport(object(fields.get("requester"))));
                }
                keys(fields, "type", "targetCentralId", "requestId", "deploymentIdentity");
                yield new CentralManagementMessage.Readiness(target, requestId,
                        decodeDeploymentIdentity(object(fields.get("deploymentIdentity"))));
            }
            case "REVISION_RESULT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "revision");
                yield new CentralManagementMessage.RevisionResult(target, requestId,
                        decodeRevision(object(fields.get("revision"))));
            }
            case "SNAPSHOT_RESULT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "snapshot");
                yield new CentralManagementMessage.SnapshotResult(target, requestId,
                        decodeSnapshot(object(fields.get("snapshot"))));
            }
            case "PASSPORT_RESULT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "passport");
                yield new CentralManagementMessage.PassportResult(target, requestId,
                        decodePassport(object(fields.get("passport"))));
            }
            case "STATUS_RESULT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "status", "localHold", "readinessFacts");
                yield new CentralManagementMessage.StatusResult(target, requestId,
                        new CentralManagementStatusReport(CentralManagementStatus.valueOf(text(fields.get("status"))),
                                bool(fields.get("localHold")), booleanMap(object(fields.get("readinessFacts")))));
            }
            case "ROLE_ASSIGNMENT_RESULT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "authorityEpoch");
                yield new CentralManagementMessage.RoleAssignmentResult(target, requestId,
                        number(fields.get("authorityEpoch")));
            }
            case "COMMAND_RESULT" -> {
                keys(fields, "type", "targetCentralId", "requestId", "completed");
                yield new CentralManagementMessage.CommandResult(target, requestId, bool(fields.get("completed")));
            }
            case "FAILURE" -> {
                keys(fields, "type", "targetCentralId", "requestId", "safeReasonCode");
                yield new CentralManagementMessage.Failure(target, requestId, text(fields.get("safeReasonCode")));
            }
            default -> throw new IllegalArgumentException("unknown Central management message type");
        };
    }

    private Map<String, Object> encodePassport(SignedPassport passport) {
        byte[] claims = passportCodec.encode(passport.passport());
        if (!Arrays.equals(claims, passport.canonicalClaims())) {
            throw new IllegalArgumentException("Passport claims do not match their signed canonical bytes");
        }
        return Map.of("keyId", passport.keyId(), "canonicalClaims", base64(claims),
                "signature", base64(passport.signature()));
    }

    private SignedPassport decodePassport(Map<String, Object> fields) {
        keys(fields, "keyId", "canonicalClaims", "signature");
        byte[] claims = unbase64(text(fields.get("canonicalClaims")));
        return new SignedPassport(passportCodec.decode(claims), text(fields.get("keyId")), claims,
                unbase64(text(fields.get("signature"))));
    }

    private static Map<String, Object> encodeDeploymentIdentity(SignedDeploymentIdentityAssertion assertion) {
        return Map.of("keyId", assertion.keyId(), "canonicalClaims", base64(assertion.canonicalClaims()),
                "signature", base64(assertion.signature()));
    }

    private static SignedDeploymentIdentityAssertion decodeDeploymentIdentity(Map<String, Object> fields) {
        keys(fields, "keyId", "canonicalClaims", "signature");
        return new SignedDeploymentIdentityAssertion(text(fields.get("keyId")),
                unbase64(text(fields.get("canonicalClaims"))), unbase64(text(fields.get("signature"))));
    }

    private static Map<String, Object> encodeRevision(RepositoryRevision revision) {
        return Map.of("number", revision.number(), "contentSha256", revision.contentSha256());
    }

    private static RepositoryRevision decodeRevision(Map<String, Object> fields) {
        keys(fields, "number", "contentSha256");
        return new RepositoryRevision(number(fields.get("number")), text(fields.get("contentSha256")));
    }

    private static Map<String, Object> encodeSnapshot(SignedSnapshot snapshot) {
        return Map.of("revision", encodeRevision(snapshot.revision()), "keyId", snapshot.keyId(),
                "canonicalContent", base64(snapshot.canonicalContent()), "signature", base64(snapshot.signature()));
    }

    private static SignedSnapshot decodeSnapshot(Map<String, Object> fields) {
        keys(fields, "revision", "keyId", "canonicalContent", "signature");
        return new SignedSnapshot(decodeRevision(object(fields.get("revision"))), text(fields.get("keyId")),
                unbase64(text(fields.get("canonicalContent"))), unbase64(text(fields.get("signature"))));
    }

    private static String base64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] unbase64(String value) {
        try {
            byte[] decoded = Base64.getDecoder().decode(value);
            if (decoded.length > MAX_MESSAGE_BYTES) {
                throw new IllegalArgumentException("nested Central management data exceeds its bound");
            }
            return decoded;
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("Central management byte field is malformed", invalid);
        }
    }

    private static Map<String, Boolean> booleanMap(Map<String, Object> values) {
        Map<String, Boolean> result = new LinkedHashMap<>();
        values.forEach((key, value) -> result.put(key, bool(value)));
        return Map.copyOf(result);
    }

    private static Map<String, Object> object(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("Central management field must be an object");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        map.forEach((key, child) -> {
            if (!(key instanceof String text)) {
                throw new IllegalArgumentException("Central management object key is not a string");
            }
            result.put(text, child);
        });
        return result;
    }

    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("Central management field must be text");
        }
        return text;
    }

    private static UUID uuid(Object value) {
        try {
            return UUID.fromString(text(value));
        } catch (RuntimeException invalid) {
            throw new IllegalArgumentException("Central management UUID is malformed", invalid);
        }
    }

    private static long number(Object value) {
        if (!(value instanceof BigDecimal decimal)) {
            throw new IllegalArgumentException("Central management field must be numeric");
        }
        try {
            return decimal.longValueExact();
        } catch (ArithmeticException invalid) {
            throw new IllegalArgumentException("Central management number must be an integer", invalid);
        }
    }

    private static boolean bool(Object value) {
        if (!(value instanceof Boolean result)) {
            throw new IllegalArgumentException("Central management field must be Boolean");
        }
        return result;
    }

    private static void keys(Map<String, Object> fields, String... required) {
        if (fields.size() != required.length || !fields.keySet().containsAll(Arrays.asList(required))) {
            throw new IllegalArgumentException("Central management message has missing or unknown fields");
        }
    }
}