"""Closed CP-Mesh document and local grant-expiry checks for the Python participant."""

import datetime as dt
from contextlib import redirect_stdout
from io import StringIO
from pathlib import Path
import unittest
import uuid
from unittest.mock import Mock, patch

import kybernetes_participant as participant


NOW = dt.datetime(2026, 12, 15, 12, 0, tzinfo=dt.timezone.utc)
IDENTITY = participant.ParticipantIdentity(
    "Harmonia", "Domain=Health.Owner=Harmonia.Service:000\\.001=Echo",
    "123e4567-e89b-42d3-a456-426614174987", "echo-participant", 7,
)


def state_document() -> dict:
    issued_at = NOW - dt.timedelta(milliseconds=500)
    return {
        "sourceCentralId": "central-a",
        "targetRevision": 1,
        "targetId": "target-1",
        "readiness": "OPERATIONAL",
        "operationalStatus": "OPERATIONAL",
        "controlState": "NONE",
        "controlEpoch": 3,
        "stateEpoch": 9,
        "currentStateAuthoritative": True,
        "recoveryVerified": False,
        "readAt": participant._format_instant(NOW),
        "validUntil": participant._format_instant(NOW + dt.timedelta(seconds=60)),
        "requirements": [{
            "requirementId": "echo-minimum",
            "componentId": "echo-participant",
            "outcome": "SATISFIED",
            "requiredInstances": 1,
            "verifiedAvailableInstances": 1,
        }],
        "essentialServices": [{
            "serviceId": "echo-sync",
            "condition": "AVAILABLE",
            "functionalMembers": 1,
            "expectedMembers": 1,
            "evidenceAuthoritative": True,
            "observerCount": 2,
            "observedAt": participant._format_instant(NOW - dt.timedelta(seconds=1)),
            "validUntil": participant._format_instant(NOW + dt.timedelta(seconds=30)),
            "reasonCode": "AVAILABLE",
        }],
        "participantIncarnation": IDENTITY.incarnation,
        "permissionGrant": {
            "grantId": str(uuid.UUID("123e4567-e89b-42d3-a456-426614174999")),
            "solutionName": IDENTITY.solution_name,
            "componentConcept": IDENTITY.component_concept,
            "instanceId": IDENTITY.instance_id,
            "incarnation": IDENTITY.incarnation,
            "scope": "NORMAL",
            "targetRevision": 1,
            "controlEpoch": 3,
            "issuedAt": participant._format_instant(issued_at),
            "validUntil": participant._format_instant(NOW + dt.timedelta(seconds=2)),
            "essentialDesignated": False,
        },
    }


class KybernetesParticipantTest(unittest.TestCase):
    def test_exact_16_field_state_and_11_field_grant_are_accepted(self) -> None:
        document = state_document()

        validated = participant.validate_state_document(document, IDENTITY, {"central-a", "central-b"}, NOW)

        self.assertEqual(16, len(validated))
        self.assertEqual(11, len(validated["permissionGrant"]))
        self.assertTrue(participant.local_normal_admission(validated, IDENTITY, NOW))

    def test_missing_or_additional_top_level_fields_are_rejected(self) -> None:
        missing = state_document()
        del missing["recoveryVerified"]
        additional = state_document()
        additional["legacyField"] = True

        with self.assertRaises(participant.ProtocolFailure):
            participant.validate_state_document(missing, IDENTITY, {"central-a"}, NOW)
        with self.assertRaises(participant.ProtocolFailure):
            participant.validate_state_document(additional, IDENTITY, {"central-a"}, NOW)

    def test_untrusted_central_and_wrong_incarnation_are_rejected(self) -> None:
        untrusted = state_document()
        untrusted["sourceCentralId"] = "central-c"
        wrong_incarnation = state_document()
        wrong_incarnation["permissionGrant"]["incarnation"] = 8

        with self.assertRaises(participant.ProtocolFailure):
            participant.validate_state_document(untrusted, IDENTITY, {"central-a", "central-b"}, NOW)
        with self.assertRaises(participant.ProtocolFailure):
            participant.validate_state_document(wrong_incarnation, IDENTITY, {"central-a"}, NOW)

    def test_expired_authority_or_grant_never_admits_normal_work(self) -> None:
        expired_authority = state_document()
        expired_authority["validUntil"] = participant._format_instant(NOW - dt.timedelta(seconds=1))
        expired_grant = state_document()
        expired_grant["permissionGrant"]["issuedAt"] = participant._format_instant(NOW - dt.timedelta(seconds=2))
        expired_grant["permissionGrant"]["validUntil"] = participant._format_instant(
            NOW - dt.timedelta(seconds=1))

        authority = participant.validate_state_document(expired_authority, IDENTITY, {"central-a"}, NOW)
        grant = participant.validate_state_document(expired_grant, IDENTITY, {"central-a"}, NOW)

        self.assertFalse(participant.local_normal_admission(authority, IDENTITY, NOW))
        self.assertFalse(participant.local_normal_admission(grant, IDENTITY, NOW))

    def test_authoritative_normal_grant_expires_without_a_new_http_response(self) -> None:
        validated = participant.validate_state_document(state_document(), IDENTITY, {"central-a"}, NOW)
        after_expiry = NOW + dt.timedelta(seconds=26)

        self.assertTrue(participant.local_normal_admission(validated, IDENTITY, NOW))
        self.assertFalse(participant.local_normal_admission(validated, IDENTITY, after_expiry))

    def test_restricted_scope_does_not_admit_normal_work(self) -> None:
        restricted = state_document()
        restricted["controlState"] = "HOLD_GLOBAL"
        restricted["permissionGrant"]["scope"] = "ESSENTIAL"
        restricted["permissionGrant"]["essentialDesignated"] = True
        validated = participant.validate_state_document(restricted, IDENTITY, {"central-a"}, NOW)

        self.assertFalse(participant.local_normal_admission(validated, IDENTITY, NOW))

    def test_same_tuple_positive_state_cannot_clear_a_previously_observed_hold(self) -> None:
        client = participant_client()
        hold = current_poll_document(state_document())
        hold["controlState"] = "HOLD_GLOBAL"
        hold["permissionGrant"]["scope"] = "ESSENTIAL"
        hold["permissionGrant"]["essentialDesignated"] = True
        positive = current_poll_document(state_document())
        responses = iter(((200, hold, "central-a"), (200, positive, "central-a")))

        with patch.object(client, "_request_json", side_effect=lambda *args, **kwargs: next(responses)):
            client.poll()
            self.assertFalse(client.admitted(NOW))
            client.poll()

        self.assertFalse(client.admitted(), "a positive replay at the restricted epoch must remain fenced")

    def test_newer_positive_authority_can_restore_permission_after_hold(self) -> None:
        client = participant_client()
        hold = current_poll_document(state_document())
        hold["controlState"] = "HOLD_GLOBAL"
        hold["permissionGrant"]["scope"] = "ESSENTIAL"
        hold["permissionGrant"]["essentialDesignated"] = True
        recovered = current_poll_document(state_document())
        recovered["controlEpoch"] = 4
        recovered["stateEpoch"] = 10
        recovered["permissionGrant"]["controlEpoch"] = 4
        responses = iter(((200, hold, "central-a"), (200, recovered, "central-a")))

        with patch.object(client, "_request_json", side_effect=lambda *args, **kwargs: next(responses)):
            client.poll()
            client.poll()

        self.assertTrue(client.admitted())

    def test_python_processing_pep_counts_only_admitted_work(self) -> None:
        client = participant_client()
        normal = participant.validate_state_document(state_document(), IDENTITY, {"central-a"}, NOW)
        hold = state_document()
        hold["controlState"] = "HOLD_GLOBAL"
        hold["permissionGrant"]["scope"] = "ESSENTIAL"
        hold["permissionGrant"]["essentialDesignated"] = True
        restricted = participant.validate_state_document(hold, IDENTITY, {"central-a"}, NOW)
        client._apply_authoritative_state(normal, NOW)

        self.assertEqual(1, client.admit_operation(NOW))
        client._apply_authoritative_state(restricted, NOW)
        self.assertIsNone(client.admit_operation(NOW))
        self.assertEqual(1, client.processed_work_count)

    def test_registration_rejection_rejoins_without_discarding_restriction_fence(self) -> None:
        client = participant_client()
        client._authority_tuple = (3, 9)
        client._negative_fence = (3, 9)
        registrations = 0

        def register() -> participant.ParticipantIdentity:
            nonlocal registrations
            registrations += 1
            incarnation = 6 + registrations
            client.identity = participant.ParticipantIdentity(
                IDENTITY.solution_name, IDENTITY.component_concept, IDENTITY.instance_id,
                IDENTITY.component_id, incarnation)
            return client.identity

        def poll() -> dict:
            now = dt.datetime.now(dt.timezone.utc)
            document = state_document()
            document["participantIncarnation"] = client.identity.incarnation
            document["readAt"] = participant._format_instant(now)
            document["validUntil"] = participant._format_instant(now + dt.timedelta(seconds=60))
            document["permissionGrant"]["incarnation"] = client.identity.incarnation
            document["permissionGrant"]["issuedAt"] = participant._format_instant(now - dt.timedelta(milliseconds=500))
            document["permissionGrant"]["validUntil"] = participant._format_instant(
                now + dt.timedelta(seconds=2))
            document["essentialServices"][0]["observedAt"] = participant._format_instant(
                now - dt.timedelta(seconds=1))
            document["essentialServices"][0]["validUntil"] = participant._format_instant(
                now + dt.timedelta(seconds=30))
            validated = participant.validate_state_document(document, client.identity,
                                                              client.central_ids, now)
            return client._apply_authoritative_state(validated, now)

        client.register = Mock(side_effect=register)
        client.heartbeat = Mock(side_effect=[participant.ParticipantFailure("REGISTRATION_NOT_CURRENT"), None])
        client.observe = Mock()
        client.poll = Mock(side_effect=poll)
        client.deregister = Mock()

        with redirect_stdout(StringIO()):
            client.run(1.0, once=True)

        self.assertEqual(2, registrations)
        self.assertEqual(0, client.processed_work_count,
                         "a same-tuple positive response cannot clear the restriction retained through rejoin")

    def test_rejected_and_expired_grants_are_distinct_from_authoritative_withdrawal(self) -> None:
        client = participant_client()
        withdrawn = current_poll_document(state_document())
        withdrawn["permissionGrant"] = None
        expired = current_poll_document(state_document())
        poll_now = dt.datetime.now(dt.timezone.utc)
        expired["permissionGrant"]["issuedAt"] = participant._format_instant(
            poll_now - dt.timedelta(seconds=2))
        expired["permissionGrant"]["validUntil"] = participant._format_instant(
            poll_now - dt.timedelta(seconds=1))
        responses = iter(((200, withdrawn, "central-a"), (200, expired, "central-a")))

        with patch.object(client, "_request_json", side_effect=lambda *args, **kwargs: next(responses)):
            client.poll()
            self.assertEqual("AUTHORITATIVE_WITHDRAWAL", client.permission_outcome)
            client.poll()

        self.assertEqual("GRANT_EXPIRED", client.permission_outcome)
        rejected = current_poll_document(state_document())
        rejected["permissionGrant"]["scope"] = "INVALID"
        with patch.object(client, "_request_json", return_value=(200, rejected, "central-a")):
            with self.assertRaises(participant.ProtocolFailure):
                client.poll()
        self.assertEqual("GRANT_REJECTED", client.permission_outcome)

    def test_state_source_must_match_the_endpoint_that_answered(self) -> None:
        with self.assertRaises(participant.ProtocolFailure):
            participant.validate_state_document(state_document(), IDENTITY, {"central-a", "central-b"}, NOW,
                                                expected_source_central_id="central-b")

    def test_server_grant_cannot_exceed_the_local_permission_lease(self) -> None:
        long_lease = state_document()
        long_lease["validUntil"] = participant._format_instant(NOW + dt.timedelta(seconds=180))
        long_lease["permissionGrant"]["validUntil"] = participant._format_instant(
            NOW + dt.timedelta(seconds=120))
        validated = participant.validate_state_document(long_lease, IDENTITY, {"central-a"}, NOW)

        self.assertFalse(participant.local_normal_admission(
            validated, IDENTITY, NOW + dt.timedelta(seconds=31)))

    def test_deadline_survives_wall_clock_rollback(self):
        client = participant_client()
        with patch.object(participant.time, "monotonic", return_value=10):
            client._apply_authoritative_state(state_document(), NOW)
            self.assertTrue(client.admitted(NOW))
        with patch.object(participant.time, "monotonic", return_value=12):
            self.assertFalse(client.admitted(NOW))
            self.assertIsNone(client.admit_operation(NOW))

    def test_release_profile_rejects_old_observation_and_overlong_grant(self):
        self.assertEqual(4000, participant.TIMING["observationLife"])
        self.assertEqual(3000, participant.TIMING["grantCeiling"])
        with self.assertRaises(participant.ParticipantFailure):
            participant.ParticipantClient(list(participant_client().endpoints), Path("unused"), None, 0.4,
                                          IDENTITY, ["echo.read"], "AVAILABLE", 30.0)
        document = state_document()
        document["permissionGrant"]["validUntil"] = participant._format_instant(NOW + dt.timedelta(seconds=3))
        self.assertFalse(participant.local_normal_admission(document, IDENTITY, NOW))

    def test_duplicate_json_keys_are_rejected(self) -> None:
        with self.assertRaises(participant.ProtocolFailure):
            participant._decode_json(b'{"status":"ACCEPTED","status":"REJECTED"}')


def participant_client() -> participant.ParticipantClient:
    return participant.ParticipantClient(
        [participant.CentralEndpoint.parse("central-a=https://central-a.example"),
         participant.CentralEndpoint.parse("central-b=https://central-b.example")],
        Path("/nonexistent/passport"), None, 0.4, IDENTITY, ["echo.read"], "AVAILABLE", 4.0)


def current_poll_document(document: dict) -> dict:
    now = dt.datetime.now(dt.timezone.utc)
    document["readAt"] = participant._format_instant(now)
    document["validUntil"] = participant._format_instant(now + dt.timedelta(seconds=60))
    for service in document["essentialServices"]:
        service["observedAt"] = participant._format_instant(now - dt.timedelta(seconds=1))
        service["validUntil"] = participant._format_instant(now + dt.timedelta(seconds=30))
    grant = document["permissionGrant"]
    if grant is not None:
        grant["issuedAt"] = participant._format_instant(now - dt.timedelta(milliseconds=500))
        grant["validUntil"] = participant._format_instant(now + dt.timedelta(seconds=2))
    return document


if __name__ == "__main__":
    unittest.main()