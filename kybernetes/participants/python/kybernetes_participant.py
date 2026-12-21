#!/usr/bin/env python3
"""Small, standard-library CP-Mesh HTTPS participant for deployment and interoperability checks.

This client is an integration example, not a replacement for a host-local Themis PEP. It admits only a normal,
current CP-Mesh grant and never executes application work itself. A real host must also run its operation-level Themis
authorization before protected work, as the Java Agent does.
"""

from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import re
import signal
import ssl
import stat
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid
import xml.etree.ElementTree as ET
from types import MappingProxyType
from dataclasses import dataclass
from pathlib import Path
from typing import Any


MAX_DOCUMENT_BYTES = 64 * 1024
MAX_PASSPORT_BYTES = 128 * 1024
MAX_ROWS = 512
MAX_TEXT_LENGTH = 512
def load_timing(path: Path):
    """Read a complete, closed deployment profile before constructing any client."""
    durations = set(("heartbeat grantCeiling poll observe observationLife readinessAge connect interaction renewal "
                     "heartbeatSend observationSend centralNoticeAge register settle handshake controlBody "
                     "controlIdle controlExchange").split())
    counts = {"endpoints", "evidenceQueue"}
    with path.open("rb") as stream:
        raw = stream.read(65537)
    if len(raw) > 65536 or b"<!" in raw or not raw.isascii() or b"\x00" in raw:
        raise ValueError("invalid temporal profile")
    root = ET.fromstring(raw)
    if root.tag != "temporal-defaults" or root.attrib != {"module": "kybernetes-agent", "revision": "001"}:
        raise ValueError("wrong temporal module")
    values = {}
    for item in root:
        name = item.get("name")
        value = item.get("value", "")
        if (item.tag != "parameter" or len(item) or item.text or name in values
                or set(item.attrib) != {"name", "unit", "value", "basis"}
                or item.get("unit") != ("count" if name in counts else "ms")
                or not re.fullmatch(r"[1-9][0-9]{0,8}", value)):
            raise ValueError("invalid temporal parameter")
        values[name] = int(value)
    if (values.keys() != durations | counts
            or values["endpoints"] * values["interaction"] + values["settle"] >
            min(values[k] for k in ("renewal", "register", "heartbeatSend", "observationSend"))
            or values["observe"] + values["observationSend"] >= values["observationLife"]
            or values["poll"] + values["renewal"] >= values["grantCeiling"]
            or values["handshake"] > values["connect"]
            or values["connect"] + values["controlExchange"] + values["controlBody"] > values["interaction"]
            or values["controlIdle"] > values["controlBody"]):
        raise ValueError("incompatible temporal profile")
    return MappingProxyType(values)


TIMING = load_timing(Path(__file__).with_name("kybernetes-agent-temporal-startup.xml"))
MAX_LOCAL_GRANT_LIFETIME = dt.timedelta(milliseconds=TIMING["grantCeiling"])

STATE_FIELDS = frozenset({
    "sourceCentralId", "targetRevision", "targetId", "readiness", "operationalStatus", "controlState",
    "controlEpoch", "stateEpoch", "currentStateAuthoritative", "recoveryVerified", "readAt", "validUntil",
    "requirements", "essentialServices", "participantIncarnation", "permissionGrant",
})
GRANT_FIELDS = frozenset({
    "grantId", "solutionName", "componentConcept", "instanceId", "incarnation", "scope", "targetRevision",
    "controlEpoch", "issuedAt", "validUntil", "essentialDesignated",
})
REQUIREMENT_FIELDS = frozenset({
    "requirementId", "componentId", "outcome", "requiredInstances", "verifiedAvailableInstances",
})
SERVICE_FIELDS = frozenset({
    "serviceId", "condition", "functionalMembers", "expectedMembers", "evidenceAuthoritative", "observerCount",
    "observedAt", "validUntil", "reasonCode",
})
READINESS_VALUES = frozenset({"NO_TARGET", "STARTING", "OPERATIONAL", "NOT_OPERATIONAL", "INDETERMINATE"})
OPERATIONAL_VALUES = frozenset({
    "NO_TARGET", "STARTING", "OPERATIONAL", "DEGRADED", "NOT_OPERATIONAL", "DOWN", "INDETERMINATE",
})
CONTROL_VALUES = frozenset({"NONE", "HOLD_GLOBAL", "SYSTEM_HALT"})
REQUIREMENT_OUTCOMES = frozenset({"SATISFIED", "MISSING", "UNAVAILABLE", "INSUFFICIENT", "UNVERIFIED"})
SERVICE_CONDITIONS = frozenset({"AVAILABLE", "DEGRADED", "UNAVAILABLE", "INDETERMINATE"})
PERMISSION_SCOPES = frozenset({"WITHHELD", "INGRESS_ONLY", "ESSENTIAL", "NORMAL"})
REASON_PATTERN = re.compile(r"[A-Z][A-Z0-9_]{0,63}\Z")
IDENTIFIER_PATTERN = re.compile(r"[A-Za-z0-9][A-Za-z0-9._-]{0,127}\Z")
COMPONENT_PATTERN = re.compile(r"[a-z][A-Za-z0-9._-]{0,127}\Z")


class ParticipantFailure(Exception):
    """Safe failure with a bounded reason code that contains no response or credential text."""

    def __init__(self, reason: str):
        super().__init__(reason)
        self.reason = reason


class AuthenticationDenied(ParticipantFailure):
    """Themis explicitly denied a request; any cached local permission must be withdrawn."""


class NetworkUnavailable(ParticipantFailure):
    """No configured Central returned an HTTP response within the request bound."""


class RemoteUnavailable(ParticipantFailure):
    """Configured Central endpoints returned only retryable service/state-unavailable outcomes."""


class ProtocolFailure(ParticipantFailure):
    """An HTTP response did not conform to the closed CP-Mesh document contract."""


@dataclass(frozen=True)
class CentralEndpoint:
    """One trusted HTTPS listener and its configured Central identity."""

    central_id: str
    base_url: str

    @classmethod
    def parse(cls, value: str) -> CentralEndpoint:
        if "=" not in value:
            raise ParticipantFailure("CENTRAL_ENDPOINT_INVALID")
        central_id, base_url = value.split("=", 1)
        if not IDENTIFIER_PATTERN.fullmatch(central_id):
            raise ParticipantFailure("CENTRAL_ID_INVALID")
        parsed = urllib.parse.urlsplit(base_url)
        if (parsed.scheme.lower() != "https" or not parsed.hostname or parsed.username or parsed.password
                or parsed.path not in ("", "/") or parsed.query or parsed.fragment):
            raise ParticipantFailure("HTTPS_ENDPOINT_REQUIRED")
        try:
            port = parsed.port
        except ValueError as invalid:
            raise ParticipantFailure("CENTRAL_ENDPOINT_INVALID") from invalid
        if port is not None and not 1 <= port <= 65535:
            raise ParticipantFailure("CENTRAL_ENDPOINT_INVALID")
        return cls(central_id, base_url.rstrip("/"))


@dataclass(frozen=True)
class ParticipantIdentity:
    """Configured component identity plus the Central-assigned process incarnation."""

    solution_name: str
    component_concept: str
    instance_id: str
    component_id: str
    incarnation: int | None = None

    def document(self) -> dict[str, Any]:
        if self.incarnation is None:
            raise ParticipantFailure("PARTICIPANT_NOT_REGISTERED")
        return {
            "solutionName": self.solution_name,
            "componentConcept": self.component_concept,
            "instanceId": self.instance_id,
            "incarnation": self.incarnation,
        }


class _NoRedirectHandler(urllib.request.HTTPRedirectHandler):
    """Disables automatic redirects so Passport headers cannot follow an untrusted Location value."""

    def redirect_request(self, request: Any, file_pointer: Any, code: int, message: str,
                         headers: Any, new_url: str) -> None:
        return None


def _unique_object(pairs: list[tuple[str, Any]]) -> dict[str, Any]:
    result: dict[str, Any] = {}
    for key, value in pairs:
        if key in result:
            raise ValueError("duplicate JSON key")
        result[key] = value
    return result


def _reject_json_constant(value: str) -> None:
    raise ValueError("non-finite JSON number")


def _decode_json(body: bytes) -> dict[str, Any]:
    if not body or len(body) > MAX_DOCUMENT_BYTES:
        raise ProtocolFailure("RESPONSE_SIZE_INVALID")
    try:
        value = json.loads(body.decode("utf-8"), object_pairs_hook=_unique_object,
                           parse_constant=_reject_json_constant)
    except (UnicodeDecodeError, json.JSONDecodeError, ValueError) as invalid:
        raise ProtocolFailure("RESPONSE_JSON_INVALID") from invalid
    if not isinstance(value, dict) or any(not isinstance(key, str) for key in value):
        raise ProtocolFailure("RESPONSE_OBJECT_REQUIRED")
    return value


def _exact_keys(value: dict[str, Any], expected: frozenset[str], reason: str) -> None:
    if value.keys() != expected:
        raise ProtocolFailure(reason)


def _text(value: Any, reason: str, *, allow_empty: bool = False) -> str:
    if not isinstance(value, str) or len(value) > MAX_TEXT_LENGTH or (not allow_empty and not value.strip()):
        raise ProtocolFailure(reason)
    return value


def _integer(value: Any, reason: str, *, minimum: int = 0) -> int:
    if type(value) is not int or value < minimum or value > 9_223_372_036_854_775_807:
        raise ProtocolFailure(reason)
    return value


def _boolean(value: Any, reason: str) -> bool:
    if type(value) is not bool:
        raise ProtocolFailure(reason)
    return value


def _instant(value: Any, reason: str) -> dt.datetime:
    text = _text(value, reason)
    try:
        parsed = dt.datetime.fromisoformat(text.replace("Z", "+00:00"))
    except ValueError as invalid:
        raise ProtocolFailure(reason) from invalid
    if parsed.tzinfo is None or parsed.utcoffset() is None:
        raise ProtocolFailure(reason)
    return parsed.astimezone(dt.timezone.utc)


def _validate_requirement_rows(value: Any) -> None:
    if not isinstance(value, list) or len(value) > MAX_ROWS:
        raise ProtocolFailure("REQUIREMENTS_INVALID")
    for row in value:
        if not isinstance(row, dict):
            raise ProtocolFailure("REQUIREMENT_ROW_INVALID")
        _exact_keys(row, REQUIREMENT_FIELDS, "REQUIREMENT_FIELDS_INVALID")
        _text(row["requirementId"], "REQUIREMENT_ID_INVALID")
        _text(row["componentId"], "REQUIREMENT_COMPONENT_INVALID")
        if _text(row["outcome"], "REQUIREMENT_OUTCOME_INVALID") not in REQUIREMENT_OUTCOMES:
            raise ProtocolFailure("REQUIREMENT_OUTCOME_INVALID")
        _integer(row["requiredInstances"], "REQUIREMENT_COUNT_INVALID", minimum=1)
        available = _integer(row["verifiedAvailableInstances"], "REQUIREMENT_COUNT_INVALID")
        if row["outcome"] == "SATISFIED" and available < row["requiredInstances"]:
            raise ProtocolFailure("REQUIREMENT_OUTCOME_INCONSISTENT")
        if row["outcome"] == "MISSING" and available >= row["requiredInstances"]:
            raise ProtocolFailure("REQUIREMENT_OUTCOME_INCONSISTENT")


def _validate_service_rows(value: Any, now: dt.datetime) -> None:
    if not isinstance(value, list) or len(value) > MAX_ROWS:
        raise ProtocolFailure("ESSENTIAL_SERVICES_INVALID")
    for row in value:
        if not isinstance(row, dict):
            raise ProtocolFailure("ESSENTIAL_SERVICE_ROW_INVALID")
        _exact_keys(row, SERVICE_FIELDS, "ESSENTIAL_SERVICE_FIELDS_INVALID")
        service_id = _text(row["serviceId"], "SERVICE_ID_INVALID")
        if not re.fullmatch(r"[a-z][a-z0-9-]{0,63}", service_id):
            raise ProtocolFailure("SERVICE_ID_INVALID")
        condition = _text(row["condition"], "SERVICE_CONDITION_INVALID")
        if condition not in SERVICE_CONDITIONS:
            raise ProtocolFailure("SERVICE_CONDITION_INVALID")
        functional = _integer(row["functionalMembers"], "SERVICE_MEMBER_COUNT_INVALID")
        expected = _integer(row["expectedMembers"], "SERVICE_MEMBER_COUNT_INVALID", minimum=1)
        authoritative = _boolean(row["evidenceAuthoritative"], "SERVICE_AUTHORITY_INVALID")
        observers = _integer(row["observerCount"], "SERVICE_OBSERVER_COUNT_INVALID")
        observed_at = _instant(row["observedAt"], "SERVICE_TIME_INVALID")
        valid_until = _instant(row["validUntil"], "SERVICE_TIME_INVALID")
        reason = _text(row["reasonCode"], "SERVICE_REASON_INVALID")
        if (functional > expected or not REASON_PATTERN.fullmatch(reason) or not valid_until > observed_at
                or condition == "AVAILABLE" and functional != expected
                or condition == "AVAILABLE" and (not authoritative or not observed_at <= now < valid_until)
                or condition == "DEGRADED" and (functional == 0 or functional == expected)
                or condition == "UNAVAILABLE" and (functional != 0 or observers < 2)):
            raise ProtocolFailure("SERVICE_EVIDENCE_INCONSISTENT")


def validate_state_document(document: dict[str, Any], identity: ParticipantIdentity,
                            central_ids: set[str], now: dt.datetime | None = None,
                            expected_source_central_id: str | None = None) -> dict[str, Any]:
    """Validates the Java producer's exact 16-field state schema and any exact 11-field permission grant."""
    _exact_keys(document, STATE_FIELDS, "STATE_FIELDS_INVALID")
    evaluated_at = (now or dt.datetime.now(dt.timezone.utc)).astimezone(dt.timezone.utc)
    central_id = _text(document["sourceCentralId"], "STATE_CENTRAL_ID_INVALID")
    if central_id not in central_ids:
        raise ProtocolFailure("STATE_CENTRAL_ID_UNTRUSTED")
    if expected_source_central_id is not None and central_id != expected_source_central_id:
        raise ProtocolFailure("STATE_SOURCE_MISMATCH")
    target_revision_value = document["targetRevision"]
    target_id = document["targetId"]
    if target_revision_value is None:
        if target_id is not None:
            raise ProtocolFailure("STATE_TARGET_INVALID")
    else:
        _integer(target_revision_value, "STATE_TARGET_INVALID", minimum=1)
        if not isinstance(target_id, str) or not target_id or len(target_id) > MAX_TEXT_LENGTH:
            raise ProtocolFailure("STATE_TARGET_INVALID")
    if _text(document["readiness"], "STATE_READINESS_INVALID") not in READINESS_VALUES:
        raise ProtocolFailure("STATE_READINESS_INVALID")
    if _text(document["operationalStatus"], "STATE_OPERATIONAL_STATUS_INVALID") not in OPERATIONAL_VALUES:
        raise ProtocolFailure("STATE_OPERATIONAL_STATUS_INVALID")
    if _text(document["controlState"], "STATE_CONTROL_INVALID") not in CONTROL_VALUES:
        raise ProtocolFailure("STATE_CONTROL_INVALID")
    _integer(document["controlEpoch"], "STATE_EPOCH_INVALID", minimum=1)
    _integer(document["stateEpoch"], "STATE_EPOCH_INVALID")
    authoritative = _boolean(document["currentStateAuthoritative"], "STATE_AUTHORITY_INVALID")
    recovery_verified = _boolean(document["recoveryVerified"], "STATE_RECOVERY_INVALID")
    read_at = _instant(document["readAt"], "STATE_TIME_INVALID")
    valid_until = _instant(document["validUntil"], "STATE_TIME_INVALID")
    state_fresh = authoritative and read_at <= evaluated_at and valid_until > evaluated_at
    _validate_requirement_rows(document["requirements"])
    _validate_service_rows(document["essentialServices"], evaluated_at)
    if _integer(document["participantIncarnation"], "STATE_INCARNATION_INVALID", minimum=1) != identity.incarnation:
        raise ProtocolFailure("STATE_IDENTITY_MISMATCH")
    if recovery_verified and (not state_fresh or document["controlState"] != "NONE"
                              or document["readiness"] != "OPERATIONAL"):
        raise ProtocolFailure("STATE_RECOVERY_INCONSISTENT")

    grant = document["permissionGrant"]
    if grant is not None:
        if not isinstance(grant, dict):
            raise ProtocolFailure("GRANT_OBJECT_INVALID")
        _exact_keys(grant, GRANT_FIELDS, "GRANT_FIELDS_INVALID")
        try:
            grant_id = _text(grant["grantId"], "GRANT_ID_INVALID")
            grant_instance_id = _text(grant["instanceId"], "GRANT_IDENTITY_INVALID")
            if str(uuid.UUID(grant_id)) != grant_id or str(uuid.UUID(grant_instance_id)) != grant_instance_id:
                raise ValueError("non-canonical UUID")
        except ValueError as invalid:
            raise ProtocolFailure("GRANT_ID_INVALID") from invalid
        if (_text(grant["solutionName"], "GRANT_IDENTITY_INVALID") != identity.solution_name
                or _text(grant["componentConcept"], "GRANT_IDENTITY_INVALID") != identity.component_concept
                or grant_instance_id != identity.instance_id
                or _integer(grant["incarnation"], "GRANT_INCARNATION_INVALID", minimum=1) != identity.incarnation):
            raise ProtocolFailure("GRANT_IDENTITY_MISMATCH")
        if _text(grant["scope"], "GRANT_SCOPE_INVALID") not in PERMISSION_SCOPES:
            raise ProtocolFailure("GRANT_SCOPE_INVALID")
        if (target_revision_value is None
                or _integer(grant["targetRevision"], "GRANT_REVISION_INVALID", minimum=1) != target_revision_value
                or _integer(grant["controlEpoch"], "GRANT_EPOCH_INVALID", minimum=1) != document["controlEpoch"]):
            raise ProtocolFailure("GRANT_EPOCH_OR_TARGET_MISMATCH")
        issued_at = _instant(grant["issuedAt"], "GRANT_TIME_INVALID")
        grant_valid_until = _instant(grant["validUntil"], "GRANT_TIME_INVALID")
        _boolean(grant["essentialDesignated"], "GRANT_ESSENTIAL_INVALID")
        if not grant_valid_until > issued_at or issued_at > evaluated_at:
            raise ProtocolFailure("GRANT_TIME_INVALID")

    # These instants are consumed by localAdmission; keeping them parsed here also rejects naive timestamps.
    if authoritative and not state_fresh:
        document = dict(document)
        document["currentStateAuthoritative"] = False
    return document


def local_normal_admission(document: dict[str, Any] | None, identity: ParticipantIdentity,
                           now: dt.datetime | None = None,
                           maximum_grant_lifetime: dt.timedelta = MAX_LOCAL_GRANT_LIFETIME) -> bool:
    """Admits only NORMAL work under a current, operational NORMAL grant; recovery flags never grant permission."""
    if document is None or identity.incarnation is None or document.get("currentStateAuthoritative") is not True:
        return False
    evaluated_at = (now or dt.datetime.now(dt.timezone.utc)).astimezone(dt.timezone.utc)
    try:
        _exact_keys(document, STATE_FIELDS, "STATE_FIELDS_INVALID")
        state_valid_until = _instant(document["validUntil"], "STATE_TIME_INVALID")
        target_revision = _integer(document["targetRevision"], "STATE_TARGET_INVALID", minimum=1)
        control_epoch = _integer(document["controlEpoch"], "STATE_EPOCH_INVALID", minimum=1)
        grant = document["permissionGrant"]
        if not isinstance(grant, dict):
            return False
        _exact_keys(grant, GRANT_FIELDS, "GRANT_FIELDS_INVALID")
        if (grant.get("scope") != "NORMAL" or grant.get("solutionName") != identity.solution_name
                or grant.get("componentConcept") != identity.component_concept
                or grant.get("instanceId") != identity.instance_id
                or grant.get("incarnation") != identity.incarnation
                or grant.get("targetRevision") != target_revision or grant.get("controlEpoch") != control_epoch):
            return False
        issued_at = _instant(grant["issuedAt"], "GRANT_TIME_INVALID")
        grant_valid_until = _instant(grant["validUntil"], "GRANT_TIME_INVALID")
        _boolean(grant["essentialDesignated"], "GRANT_ESSENTIAL_INVALID")
        if maximum_grant_lifetime <= dt.timedelta(0):
            return False
        requirements = document["requirements"]
        essential_services = document["essentialServices"]
        requirements_satisfied = all(row["outcome"] == "SATISFIED"
                                     and row["verifiedAvailableInstances"] >= row["requiredInstances"]
                                     for row in requirements)
        services_available = all(row["condition"] == "AVAILABLE" and row["evidenceAuthoritative"] is True
                                 and _instant(row["observedAt"], "SERVICE_TIME_INVALID") <= evaluated_at
                                 < _instant(row["validUntil"], "SERVICE_TIME_INVALID")
                                 for row in essential_services)
        return (document.get("controlState") == "NONE" and document.get("readiness") == "OPERATIONAL"
                and document.get("operationalStatus") == "OPERATIONAL"
                and issued_at <= evaluated_at < grant_valid_until and grant_valid_until > issued_at
                and grant_valid_until - issued_at <= maximum_grant_lifetime
                and evaluated_at < state_valid_until and requirements_satisfied and services_available)
    except (KeyError, ParticipantFailure, TypeError):
        return False


def _read_passport(path: Path) -> str:
    """Reads the latest owner-only Passport header without following symlinks or logging credential contents."""
    flags = os.O_RDONLY | getattr(os, "O_NOFOLLOW", 0)
    try:
        descriptor = os.open(path, flags)
    except OSError as unavailable:
        raise ParticipantFailure("PASSPORT_FILE_UNAVAILABLE") from unavailable
    try:
        file_stat = os.fstat(descriptor)
        if (not stat.S_ISREG(file_stat.st_mode) or file_stat.st_uid != os.geteuid()
                or file_stat.st_mode & 0o077 or file_stat.st_size < 1
                or file_stat.st_size > MAX_PASSPORT_BYTES):
            raise ParticipantFailure("PASSPORT_FILE_PERMISSIONS_INVALID")
        chunks = bytearray()
        while len(chunks) <= MAX_PASSPORT_BYTES:
            chunk = os.read(descriptor, min(4096, MAX_PASSPORT_BYTES + 1 - len(chunks)))
            if not chunk:
                break
            chunks.extend(chunk)
        if not chunks or len(chunks) > MAX_PASSPORT_BYTES:
            raise ParticipantFailure("PASSPORT_FILE_SIZE_INVALID")
        try:
            passport = bytes(chunks).decode("utf-8").strip()
        except UnicodeDecodeError as invalid:
            raise ParticipantFailure("PASSPORT_ENCODING_INVALID") from invalid
        if not passport:
            raise ParticipantFailure("PASSPORT_FILE_EMPTY")
        return passport
    finally:
        os.close(descriptor)


class ParticipantClient:
    """Bounded HTTPS CP-Mesh client with active-Central retry and a local grant-expiry gate."""

    def __init__(self, endpoints: list[CentralEndpoint], passport_file: Path, ca_file: Path | None,
                 timeout: float, identity: ParticipantIdentity, capabilities: list[str], availability: str,
                 observation_lifetime: float):
        if (len(endpoints) < 2 or len({endpoint.central_id for endpoint in endpoints}) != len(endpoints)
                or len({endpoint.base_url for endpoint in endpoints}) != len(endpoints)):
            raise ParticipantFailure("TWO_DISTINCT_CENTRALS_REQUIRED")
        self.endpoints = tuple(endpoints)
        self.passport_file = passport_file
        self.timeout = timeout
        self.identity = identity
        self.capabilities = tuple(sorted(set(capabilities)))
        self.availability = availability
        self.observation_lifetime = observation_lifetime
        self.central_ids = {endpoint.central_id for endpoint in endpoints}
        self._next_endpoint = 0
        self._registration_operation_id: str | None = None
        self._state: dict[str, Any] | None = None
        self._authority_tuple: tuple[int, int] | None = None
        self._negative_fence: tuple[int, int] | None = None
        self._permission_outcome = "NO_CURRENT_AUTHORITY"
        self._state_lock = threading.RLock()
        self._processed_work = 0
        self._permission_deadline = 0.0
        self._requests = threading.BoundedSemaphore(TIMING["endpoints"])
        if not COMPONENT_PATTERN.fullmatch(identity.component_id) or not identity.solution_name.strip():
            raise ParticipantFailure("COMPONENT_IDENTITY_INVALID")
        try:
            if str(uuid.UUID(identity.instance_id)) != identity.instance_id:
                raise ValueError("non-canonical UUID")
        except ValueError as invalid:
            raise ParticipantFailure("INSTANCE_ID_INVALID") from invalid
        if not self.capabilities or any(not re.fullmatch(r"[a-z][A-Za-z0-9._-]{0,127}", item)
                                        for item in self.capabilities):
            raise ParticipantFailure("COMPONENT_CAPABILITIES_INVALID")
        if availability not in {"AVAILABLE", "DEGRADED", "UNAVAILABLE", "UNKNOWN"}:
            raise ParticipantFailure("COMPONENT_AVAILABILITY_INVALID")
        if (not 0 < timeout <= TIMING["interaction"] / 1000
                or not (TIMING["observe"] + TIMING["observationSend"]) / 1000 < observation_lifetime
                <= TIMING["observationLife"] / 1000):
            raise ParticipantFailure("RUNTIME_BOUND_INVALID")
        try:
            tls_context = ssl.create_default_context(cafile=str(ca_file) if ca_file else None)
        except (OSError, ssl.SSLError) as invalid:
            raise ParticipantFailure("TLS_TRUST_CONFIGURATION_INVALID") from invalid
        self._opener = urllib.request.build_opener(_NoRedirectHandler(), urllib.request.HTTPSHandler(context=tls_context))

    def register(self) -> ParticipantIdentity:
        if self._registration_operation_id is None:
            self._registration_operation_id = str(uuid.uuid4())
        body = {
            "operationId": self._registration_operation_id,
            "solutionName": self.identity.solution_name,
            "componentConcept": self.identity.component_concept,
            "instanceId": self.identity.instance_id,
            "componentId": self.identity.component_id,
        }
        status, response = self._request_json("POST", "/mesh/v1/register", body, {200, 409})
        _text(_required(response, "status"), "REGISTRATION_STATUS_INVALID")
        reason = _text(_required(response, "reasonCode"), "REGISTRATION_REASON_INVALID")
        if not REASON_PATTERN.fullmatch(reason):
            raise ProtocolFailure("REGISTRATION_REASON_INVALID")
        registration_status = response["status"]
        if registration_status == "ACCEPTED":
            _exact_keys(response, frozenset({"status", "reasonCode", "instanceId", "incarnation"}),
                        "REGISTRATION_FIELDS_INVALID")
            if response["instanceId"] != self.identity.instance_id:
                raise ProtocolFailure("REGISTRATION_IDENTITY_MISMATCH")
            incarnation = _integer(response["incarnation"], "REGISTRATION_INCARNATION_INVALID", minimum=1)
            if status != 200:
                raise RemoteUnavailable("REGISTRATION_OUTCOME_UNRESOLVED")
            self.identity = ParticipantIdentity(self.identity.solution_name, self.identity.component_concept,
                                                self.identity.instance_id, self.identity.component_id, incarnation)
            return self.identity
        _exact_keys(response, frozenset({"status", "reasonCode"}), "REGISTRATION_FIELDS_INVALID")
        if registration_status == "UNRESOLVED" or registration_status not in {"REJECTED"}:
            raise RemoteUnavailable("REGISTRATION_OUTCOME_UNRESOLVED")
        raise ParticipantFailure("REGISTRATION_REJECTED")

    def heartbeat(self) -> None:
        status, response = self._request_json("POST", "/mesh/v1/heartbeat", self.identity.document(), {200, 202, 409})
        self._validate_update(status, response)

    def observe(self) -> None:
        now = dt.datetime.now(dt.timezone.utc)
        body = self.identity.document()
        body.update({
            "componentId": self.identity.component_id,
            "capabilities": list(self.capabilities),
            "availability": self.availability,
            "observedAt": _format_instant(now),
            "validUntil": _format_instant(now + dt.timedelta(seconds=self.observation_lifetime)),
        })
        status, response = self._request_json("POST", "/mesh/v1/observation", body, {200, 202, 409})
        self._validate_update(status, response)

    def poll(self) -> dict[str, Any]:
        with self._state_lock:
            query = urllib.parse.urlencode({
                "solutionName": self.identity.solution_name,
                "componentConcept": self.identity.component_concept,
                "instanceId": self.identity.instance_id,
                "incarnation": str(self.identity.incarnation),
            })
            status, response, responding_central = self._request_json(
                "GET", "/mesh/v1/state?" + query, None, {200}, set(range(500, 600)) | {409},
                include_source=True)
            if status != 200:
                raise RemoteUnavailable("CENTRAL_STATE_UNAVAILABLE")
            now = dt.datetime.now(dt.timezone.utc)
            try:
                validated = validate_state_document(response, self.identity, self.central_ids, now,
                                                    expected_source_central_id=responding_central)
            except ProtocolFailure as rejected:
                self._record_rejected_state(response, rejected, now)
                raise
            return self._apply_authoritative_state(validated, now)

    def deregister(self) -> None:
        body = self.identity.document()
        body.update({"operationId": str(uuid.uuid4()), "componentId": self.identity.component_id})
        status, response = self._request_json("POST", "/mesh/v1/deregister", body, {200, 409})
        self._validate_registration_update(status, response)

    def admitted(self, now: dt.datetime | None = None) -> bool:
        with self._state_lock:
            return (time.monotonic() < self._permission_deadline
                    and local_normal_admission(self._state, self.identity, now))

    def admit_operation(self, now: dt.datetime | None = None) -> int | None:
        """Applies the local processing PEP and returns a monotonic work number only when admitted."""
        with self._state_lock:
            if not self.admitted(now):
                return None
            self._processed_work += 1
            return self._processed_work

    @property
    def processed_work_count(self) -> int:
        """Returns the number of normal operations admitted by this process incarnation."""
        with self._state_lock:
            return self._processed_work

    @property
    def permission_outcome(self) -> str:
        """Returns a bounded reason distinguishing permission, withdrawal, expiry and rejection."""
        with self._state_lock:
            return self._permission_outcome

    def _apply_authoritative_state(self, document: dict[str, Any], now: dt.datetime) -> dict[str, Any]:
        if document["currentStateAuthoritative"] is not True:
            self._state = document
            self._permission_outcome = "CURRENT_STATE_UNVERIFIED"
            if document["controlState"] != "NONE":
                self._negative_fence = (document["controlEpoch"], document["stateEpoch"])
            return document

        decision = (document["controlEpoch"], document["stateEpoch"])
        if self._authority_tuple is not None and (decision[0] < self._authority_tuple[0]
                                                  or decision[1] < self._authority_tuple[1]):
            self._permission_outcome = "STALE_AUTHORITY_DECISION"
            return self._state if self._state is not None else document

        permitted = local_normal_admission(document, self.identity, now)
        if permitted and self._negative_fence is not None and not _strictly_after(decision, self._negative_fence):
            self._permission_outcome = "STALE_POSITIVE_DECISION"
            return self._state if self._state is not None else document

        self._authority_tuple = decision
        self._state = document
        if not permitted:
            self._negative_fence = decision
            self._permission_outcome = self._denial_reason(document, now)
        else:
            # A local wall-clock step cannot renew a previously received permission.
            latest = min(_instant(row["validUntil"], "STATE_TIME_INVALID")
                         for row in (document, document["permissionGrant"], *document["essentialServices"]))
            self._permission_deadline = time.monotonic() + max(0.0, (latest - now).total_seconds())
            self._permission_outcome = "PERMITTED"
        return document

    def _record_rejected_state(self, document: dict[str, Any], rejected: ProtocolFailure,
                               now: dt.datetime) -> None:
        self._state = None
        self._permission_outcome = "STATE_REJECTED"
        if not rejected.reason.startswith("GRANT_") or document.get("currentStateAuthoritative") is not True:
            return
        control_epoch = document.get("controlEpoch")
        state_epoch = document.get("stateEpoch")
        try:
            state_current = (_instant(document.get("readAt"), "STATE_TIME_INVALID") <= now
                             < _instant(document.get("validUntil"), "STATE_TIME_INVALID"))
        except ProtocolFailure:
            return
        if (type(control_epoch) is not int or control_epoch < 1 or type(state_epoch) is not int or state_epoch < 0
                or document.get("sourceCentralId") not in self.central_ids or not state_current):
            return
        decision = (control_epoch, state_epoch)
        if self._authority_tuple is None or (decision[0] >= self._authority_tuple[0]
                                             and decision[1] >= self._authority_tuple[1]):
            self._authority_tuple = decision
            self._negative_fence = decision
            self._permission_outcome = "GRANT_REJECTED"

    @staticmethod
    def _denial_reason(document: dict[str, Any], now: dt.datetime) -> str:
        if document["controlState"] == "HOLD_GLOBAL":
            return "GLOBAL_HOLD"
        if document["controlState"] == "SYSTEM_HALT":
            return "SYSTEM_HALT"
        grant = document["permissionGrant"]
        if grant is None:
            return "AUTHORITATIVE_WITHDRAWAL"
        if _instant(grant["validUntil"], "GRANT_TIME_INVALID") <= now:
            return "GRANT_EXPIRED"
        if document["readiness"] != "OPERATIONAL" or document["operationalStatus"] != "OPERATIONAL":
            return "OPERATIONAL_STATE_NOT_READY"
        return "GRANT_REJECTED"

    def _prepare_for_reregistration(self) -> None:
        with self._state_lock:
            self._state = None
            self.identity = ParticipantIdentity(self.identity.solution_name, self.identity.component_concept,
                                                self.identity.instance_id, self.identity.component_id)
            self._registration_operation_id = None
            self._permission_outcome = "REGISTRATION_NOT_CURRENT"

    def _withdraw_cached_permission(self, outcome: str, *, fence_current: bool = False) -> None:
        with self._state_lock:
            self._state = None
            self._permission_outcome = outcome
            if fence_current and self._authority_tuple is not None:
                self._negative_fence = self._authority_tuple

    def run(self, interval: float, once: bool) -> None:
        registered = False
        try:
            while not registered:
                try:
                    self.register()
                    registered = True
                except (NetworkUnavailable, RemoteUnavailable):
                    if once:
                        raise
                    print("PARTICIPANT_STATUS=REGISTRATION_UNRESOLVED")
                    time.sleep(interval)
            next_heartbeat = next_observation = 0.0
            while True:
                cycle_started = time.monotonic()
                try:
                    if cycle_started >= next_heartbeat:
                        self.heartbeat()
                        next_heartbeat = cycle_started + TIMING["heartbeat"] / 1000
                    if time.monotonic() >= next_observation:
                        self.observe()
                        next_observation = cycle_started + TIMING["observe"] / 1000
                    state = self.poll()
                    work_number = self.admit_operation()
                    admitted = work_number is not None
                    service_states = ",".join(sorted(
                        row["serviceId"] + ":" + row["condition"] for row in state["essentialServices"]))
                    print("PARTICIPANT_STATUS=" + ("ADMITTED" if admitted else "ADMISSION_DENIED")
                          + " central=" + state["sourceCentralId"] + " essential=" + service_states
                          + " work=" + str(self.processed_work_count) + " decision=" + self.permission_outcome)
                except AuthenticationDenied:
                    self._withdraw_cached_permission("THEMIS_DENIED", fence_current=True)
                    raise
                except ProtocolFailure as rejected:
                    self._withdraw_cached_permission(rejected.reason)
                    raise
                except (NetworkUnavailable, RemoteUnavailable):
                    work_number = self.admit_operation()
                    admitted = work_number is not None
                    print("PARTICIPANT_STATUS=" + ("ADMITTED_LEASED" if admitted else "CENTRAL_UNAVAILABLE")
                          + " work=" + str(self.processed_work_count) + " decision=" + self.permission_outcome)
                except ParticipantFailure as failure:
                    if failure.reason != "REGISTRATION_NOT_CURRENT":
                        self._withdraw_cached_permission(failure.reason)
                        raise
                    self._prepare_for_reregistration()
                    registered = False
                    while not registered:
                        try:
                            self.register()
                            next_heartbeat = next_observation = 0.0
                            registered = True
                        except (NetworkUnavailable, RemoteUnavailable):
                            if once:
                                raise
                            print("PARTICIPANT_STATUS=REGISTRATION_UNRESOLVED")
                            time.sleep(interval)
                    continue
                if once:
                    return
                remaining = interval - (time.monotonic() - cycle_started)
                time.sleep(max(0, remaining))
        finally:
            if registered:
                try:
                    self.deregister()
                    print("PARTICIPANT_STATUS=DEREGISTERED")
                except ParticipantFailure:
                    print("PARTICIPANT_STATUS=DEREGISTRATION_UNRESOLVED")

    def _request_json(self, method: str, path: str, document: dict[str, Any] | None,
                      accepted_statuses: set[int], retry_statuses: set[int] | None = None,
                      *, include_source: bool = False) -> tuple[int, dict[str, Any]] | tuple[int, dict[str, Any], str]:
        stage = {"/mesh/v1/register": "register", "/mesh/v1/heartbeat": "heartbeatSend",
                 "/mesh/v1/observation": "observationSend"}.get(path, "renewal")
        deadline = time.monotonic() + TIMING[stage] / 1000
        retry = retry_statuses if retry_statuses is not None else set(range(500, 600))
        encoded = None
        if document is not None:
            try:
                encoded = json.dumps(document, ensure_ascii=True, separators=(",", ":"), sort_keys=True,
                                     allow_nan=False).encode("utf-8")
            except (TypeError, ValueError) as invalid:
                raise ProtocolFailure("REQUEST_ENCODING_INVALID") from invalid
            if len(encoded) > MAX_DOCUMENT_BYTES:
                raise ProtocolFailure("REQUEST_SIZE_INVALID")

        start = self._next_endpoint % len(self.endpoints)
        self._next_endpoint += 1
        last_retry_status: int | None = None
        saw_network_failure = False
        saw_protocol_failure = False
        for offset in range(min(len(self.endpoints), TIMING["endpoints"])):
            started = time.monotonic()
            attempt_end = min(deadline, started + self.timeout)
            if started >= attempt_end:
                raise NetworkUnavailable("CONTROL_BUDGET_EXPIRED")
            endpoint = self.endpoints[(start + offset) % len(self.endpoints)]
            try:
                status, body, content_type = self._bounded_request(endpoint, method, path, encoded, attempt_end)
                if time.monotonic() >= attempt_end:
                    raise NetworkUnavailable("CONTROL_BUDGET_EXPIRED")
            except NetworkUnavailable:
                saw_network_failure = True
                continue
            if status in (401, 403):
                raise AuthenticationDenied("THEMIS_DENIED")
            if status in retry:
                last_retry_status = status
                continue
            if status not in accepted_statuses:
                raise ParticipantFailure("HTTP_STATUS_REJECTED")
            if content_type != "application/json":
                saw_protocol_failure = True
                continue
            try:
                decoded = _decode_json(body)
                if time.monotonic() >= attempt_end:
                    raise NetworkUnavailable("CONTROL_BUDGET_EXPIRED")
                if include_source:
                    return status, decoded, endpoint.central_id
                return status, decoded
            except ProtocolFailure:
                saw_protocol_failure = True
        if saw_protocol_failure:
            raise ProtocolFailure("CENTRAL_RESPONSE_INVALID")
        if last_retry_status is not None:
            raise RemoteUnavailable("CENTRAL_RESPONSE_UNAVAILABLE")
        if saw_network_failure:
            raise NetworkUnavailable("CENTRAL_ENDPOINTS_UNAVAILABLE")
        raise NetworkUnavailable("CENTRAL_ENDPOINTS_UNAVAILABLE")

    def _bounded_request(self, endpoint, method, path, encoded, deadline):
        """Bound DNS, TLS and body reads together. A late worker cannot update permission state."""
        if not self._requests.acquire(blocking=False):
            raise NetworkUnavailable("CONTROL_CAPACITY_EXHAUSTED")
        done = threading.Event()
        result = []

        def exchange():
            try:
                result.append(self._request_once(endpoint, method, path, encoded, deadline))
            except ParticipantFailure as failure:
                result.append(failure)
            except Exception:
                result.append(ProtocolFailure("CONTROL_EXCHANGE_FAILED"))
            finally:
                self._requests.release()
                done.set()

        try:
            threading.Thread(target=exchange, daemon=True).start()
        except RuntimeError as failed:
            self._requests.release()
            raise NetworkUnavailable("CONTROL_CAPACITY_EXHAUSTED") from failed
        if not done.wait(max(0, deadline - time.monotonic())):
            raise NetworkUnavailable("CONTROL_BUDGET_EXPIRED")
        if isinstance(result[0], ParticipantFailure):
            raise result[0]
        return result[0]

    def _request_once(self, endpoint: CentralEndpoint, method: str, path: str,
                      encoded: bytes | None, deadline: float) -> tuple[int, bytes, str | None]:
        headers = {
            "X-Harmonia-Passport": _read_passport(self.passport_file),
            "Accept": "application/json",
        }
        if encoded is not None:
            headers["Content-Type"] = "application/json; charset=utf-8"
        request = urllib.request.Request(endpoint.base_url + path, data=encoded, headers=headers, method=method)
        try:
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                raise NetworkUnavailable("CONTROL_BUDGET_EXPIRED")
            response = self._opener.open(request, timeout=remaining)
        except urllib.error.HTTPError as error:
            try:
                body = error.read(MAX_DOCUMENT_BYTES + 1)
                if len(body) > MAX_DOCUMENT_BYTES:
                    raise ProtocolFailure("RESPONSE_SIZE_INVALID")
                return error.code, body, error.headers.get_content_type() if error.headers else None
            finally:
                error.close()
        except (urllib.error.URLError, TimeoutError, OSError, ssl.SSLError) as unavailable:
            raise NetworkUnavailable("CENTRAL_ENDPOINT_UNAVAILABLE") from unavailable
        try:
            body = response.read(MAX_DOCUMENT_BYTES + 1)
            if len(body) > MAX_DOCUMENT_BYTES:
                raise ProtocolFailure("RESPONSE_SIZE_INVALID")
            content_type = response.headers.get_content_type()
            return response.status, body, content_type
        finally:
            response.close()

    @staticmethod
    def _validate_update(status: int, response: dict[str, Any]) -> None:
        _exact_keys(response, frozenset({"status", "reasonCode"}), "UPDATE_FIELDS_INVALID")
        response_status = _text(response["status"], "UPDATE_STATUS_INVALID")
        reason = _text(response["reasonCode"], "UPDATE_REASON_INVALID")
        if not REASON_PATTERN.fullmatch(reason) or response_status not in {"ACCEPTED", "REJECTED", "UNRESOLVED"}:
            raise ProtocolFailure("UPDATE_RESPONSE_INVALID")
        if response_status == "UNRESOLVED":
            raise RemoteUnavailable("UPDATE_OUTCOME_UNRESOLVED")
        if response_status != "ACCEPTED" or status not in {200, 202}:
            raise ParticipantFailure(reason if response_status == "REJECTED" else "UPDATE_REJECTED")

    @staticmethod
    def _validate_registration_update(status: int, response: dict[str, Any]) -> None:
        response_status = _text(_required(response, "status"), "DEREGISTRATION_STATUS_INVALID")
        reason = _text(_required(response, "reasonCode"), "DEREGISTRATION_REASON_INVALID")
        if not REASON_PATTERN.fullmatch(reason):
            raise ProtocolFailure("DEREGISTRATION_REASON_INVALID")
        if response_status == "ACCEPTED":
            _exact_keys(response, frozenset({"status", "reasonCode", "instanceId", "incarnation"}),
                        "DEREGISTRATION_FIELDS_INVALID")
            if status != 200:
                raise RemoteUnavailable("DEREGISTRATION_OUTCOME_UNRESOLVED")
            return
        _exact_keys(response, frozenset({"status", "reasonCode"}), "DEREGISTRATION_FIELDS_INVALID")
        if response_status == "UNRESOLVED" or response_status not in {"REJECTED"}:
            raise RemoteUnavailable("DEREGISTRATION_OUTCOME_UNRESOLVED")
        raise ParticipantFailure("DEREGISTRATION_REJECTED")


def _required(document: dict[str, Any], key: str) -> Any:
    if key not in document:
        raise ProtocolFailure("RESPONSE_FIELD_MISSING")
    return document[key]


def _format_instant(value: dt.datetime) -> str:
    return value.astimezone(dt.timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")


def _strictly_after(candidate: tuple[int, int], baseline: tuple[int, int]) -> bool:
    """Requires both authority counters to be nondecreasing and at least one to advance."""
    return candidate[0] >= baseline[0] and candidate[1] >= baseline[1] and candidate != baseline


def _parse_central(value: str) -> CentralEndpoint:
    return CentralEndpoint.parse(value)


def _handle_sigterm(_signum: int, _frame: Any) -> None:
    raise KeyboardInterrupt


def _arguments() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--central", action="append", required=True, metavar="ID=HTTPS_URL",
                        help="active Central endpoint; provide at least two distinct IDs")
    parser.add_argument("--passport-file", required=True, type=Path,
                        help="owner-only file containing the current opaque Themis Passport header")
    parser.add_argument("--ca-file", type=Path, help="optional PEM CA bundle; system trust is used when omitted")
    parser.add_argument("--solution-name", required=True)
    parser.add_argument("--component-concept", required=True)
    parser.add_argument("--instance-id", required=True)
    parser.add_argument("--component-id", required=True)
    parser.add_argument("--capability", action="append", required=True)
    parser.add_argument("--availability", choices=("AVAILABLE", "DEGRADED", "UNAVAILABLE", "UNKNOWN"),
                        default="AVAILABLE")
    parser.add_argument("--timeout", type=float, default=TIMING["interaction"] / 1000)
    parser.add_argument("--interval", type=float, default=TIMING["poll"] / 1000)
    parser.add_argument("--observation-lifetime", type=float, default=TIMING["observationLife"] / 1000)
    parser.add_argument("--once", action="store_true", help="register, report, poll once, then deregister")
    arguments = parser.parse_args()
    if not 0 < arguments.interval <= TIMING["poll"] / 1000:
        parser.error("--interval exceeds the configured poll budget")
    return arguments


def main() -> int:
    """Runs one bounded participant loop and reports only non-sensitive status codes."""
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(line_buffering=True)
        except (AttributeError, OSError, ValueError):
            pass
    args = _arguments()
    signal.signal(signal.SIGTERM, _handle_sigterm)
    try:
        endpoints = [_parse_central(value) for value in args.central]
        identity = ParticipantIdentity(args.solution_name, args.component_concept, args.instance_id,
                                       args.component_id)
        client = ParticipantClient(endpoints, args.passport_file, args.ca_file, args.timeout, identity,
                                   args.capability, args.availability, args.observation_lifetime)
        print("PARTICIPANT_STATUS=STARTING", flush=True)
        client.run(args.interval, args.once)
        return 0
    except KeyboardInterrupt:
        print("PARTICIPANT_STATUS=STOPPING", flush=True)
        return 0
    except ParticipantFailure as failure:
        print("PARTICIPANT_STATUS=FAILED reason=" + failure.reason, file=sys.stderr, flush=True)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())