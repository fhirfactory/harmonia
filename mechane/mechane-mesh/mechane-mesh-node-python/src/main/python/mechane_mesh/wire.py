# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Version-one Mesh maps. Preserve original timestamp spelling, including Java nanoseconds."""
import calendar
import io
import re
import time
from dataclasses import asdict, dataclass, replace
from datetime import datetime, timezone

import cbor2

from .topics import Topic, topic

@dataclass(frozen=True, slots=True)
class Frames:
    """Encoded base map and transport ceiling including two maximum crossing Topics."""
    parcel: int = 1048576
    frame: int = 1048576 + 69632

    def __post_init__(self):
        if (type(self.parcel) is not int or type(self.frame) is not int
                or self.parcel <= 0 or self.frame - self.parcel < 69632 or self.frame > 2147483647):
            raise ValueError("insufficient provenance budget")



REPLIES = {"RMI_REQUEST": "RMI_RESPONSE", "MESSAGE": "MESSAGE_RESPONSE",
           "HEARTBEAT_CHALLENGE": "HEARTBEAT_RESPONSE"}
KINDS = set(REPLIES) | set(REPLIES.values()) | {"NOTIFICATION", "ENDPOINT_ANNOUNCEMENT"}
NS = 10**9


def stamp(ns):
    """Render an absolute UTC deadline without losing fractional nanoseconds."""
    seconds, fraction = divmod(ns, NS)
    prefix = datetime.fromtimestamp(seconds, timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
    return f"{prefix}.{fraction:09d}Z"


def instant(text):
    """Compare Java and Python UTC renderings as integer nanoseconds."""
    match = re.fullmatch(r"(\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d)(?:\.(\d{1,9}))?Z", text)
    if not match:
        raise ValueError("invalid UTC instant")
    return calendar.timegm(datetime.fromisoformat(match[1]).timetuple()) * NS + int(
        (match[2] or "").ljust(9, "0"))


@dataclass(frozen=True, slots=True, repr=False, eq=False)
class Parcel:
    """Opaque immutable delivery. Optional crossing fields must always travel as a pair."""
    parcelId: str
    correlationId: str | None
    sourceId: str
    targetId: str
    interactionType: str
    interactionTopic: str
    sendInstant: str
    expiryInstant: str
    payloadType: str
    payload: bytes
    bridgeWebSocketId: str | None = None
    bridgeJGroupsId: str | None = None
    parcelVersion: int = 1

    def __post_init__(self):
        if type(self.parcelVersion) is not int or self.parcelVersion != 1 or self.interactionType not in KINDS:
            raise ValueError("unsupported envelope")
        if (self.bridgeJGroupsId is None) != (self.bridgeWebSocketId is None):
            raise ValueError("incomplete crossing")
        if (self.interactionType in REPLIES.values()) != (self.correlationId is not None):
            raise ValueError("invalid correlation")
        if self.correlationId is not None and Topic.parse(self.parcelId) == Topic.parse(self.correlationId) or instant(self.expiryInstant) <= instant(self.sendInstant):
            raise ValueError("invalid lifetime or identifier")
        for field in (self.sourceId, self.targetId, self.parcelId, self.interactionTopic, self.payloadType):
            topic(field)
        for field in (self.bridgeJGroupsId, self.bridgeWebSocketId, self.correlationId):
            if field is not None:
                topic(field)
        if type(self.payload) is not bytes:
            raise ValueError("binary payload required")

    def _identity(self):
        names = ("parcelId", "correlationId", "sourceId", "targetId", "interactionTopic",
                 "payloadType", "bridgeWebSocketId", "bridgeJGroupsId")
        return (self.interactionType, self.payload, instant(self.sendInstant), instant(self.expiryInstant),
                *(Topic.parse(value) if value else None for value in map(self.__getattribute__, names)))

    def __eq__(self, other):
        return isinstance(other, Parcel) and self._identity() == other._identity()

    def __hash__(self):
        return hash(self._identity())

    def matches_announcement(self, original):
        """Java may trim fractional zeroes. Compare instants at nanosecond precision."""
        return (instant(self.sendInstant) == instant(original.sendInstant)
                and instant(self.expiryInstant) == instant(original.expiryInstant)
                and replace(self, bridgeWebSocketId=None, bridgeJGroupsId=None,
                            sendInstant=original.sendInstant, expiryInstant=original.expiryInstant)
                == original)

    @property
    def expired(self):
        return time.time_ns() >= instant(self.expiryInstant)

    def encode(self, limits=Frames()):
        """Enforce the base budget before crossing and the larger frame ceiling after enrichment."""
        fields = asdict(self)
        if self.bridgeJGroupsId is None:
            del fields["bridgeJGroupsId"], fields["bridgeWebSocketId"]
        wire = cbor2.dumps(fields)
        if len(wire) > (limits.frame if self.bridgeJGroupsId else limits.parcel):
            raise ValueError("oversize parcel")
        return wire

    @classmethod
    def decode(cls, wire, limits=Frames()):
        """Read scalar pairs individually to reject duplicate keys before dict construction."""
        if not isinstance(wire, bytes) or not wire or len(wire) > limits.frame:
            raise ValueError("invalid framing")
        try:
            parcel = cls._read(wire)
            if parcel.bridgeJGroupsId is None and len(wire) > limits.parcel:
                raise ValueError("oversize parcel")
            return parcel
        except (TypeError, IndexError, ValueError, OverflowError, cbor2.CBORDecodeError):
            raise ValueError("invalid Mesh parcel") from None

    @classmethod
    def _read(cls, wire):
        stream = io.BytesIO(wire)
        start = stream.read(1)[0]
        if start not in (0xab, 0xad, 0xbf):
            raise ValueError("expected v1 map")
        fields = {}
        while len(fields) < (13 if start == 0xbf else start & 31):
            if start == 0xbf and wire[stream.tell():stream.tell()+1] == b"\xff":
                break
            if wire[stream.tell()] >> 5 != 3:
                raise ValueError("expected text key")
            key = cbor2.load(stream)
            if key in fields or key not in cls.__dataclass_fields__:
                raise ValueError("duplicate or unknown key")
            marker = wire[stream.tell()]
            if marker >> 5 not in (0, 2, 3) and not (key == "correlationId" and marker == 246):
                raise ValueError("invalid scalar")
            fields[key] = cbor2.load(stream)
        if stream.read() != (b"\xff" if start == 0xbf else b"") or len(fields) not in (11, 13):
            raise ValueError("incomplete or trailing data")
        if not {"parcelVersion", "correlationId"} <= fields.keys():
            raise ValueError("missing metadata")
        return cls(**fields)
