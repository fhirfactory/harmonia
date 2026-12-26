# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Closed domain allocation and immutable endpoint policy shared by all starts."""
import math
from dataclasses import dataclass

from .topics import Topic, endpoint_role, topic
from .wire import Frames

DOMAINS = (
    Topic.parse("Mesh=Communications.Domain=ControlPlaneMetrics"),
    Topic.parse("Mesh=Communications.Domain=ControlPlaneConfiguration"),
    Topic.parse("Mesh=Communications.Domain=Logging"),
    Topic.parse("Mesh=Communications.Domain=Authorisation"),
    Topic.parse("Mesh=Communications.Domain=Audit"),
    Topic.parse("Mesh=Communications.Domain=UserSpaceRMI"),
)


@dataclass(frozen=True)
class EndpointConfig:
    """Per-domain role policy and positive timing windows in seconds."""
    role: str
    bridge_role: str
    websocket_role: str
    native_roles: frozenset[str]
    timeout: float = 2
    lifetime: float = 3
    lease: float = 6
    heartbeat: float = 4
    reconnect: float = .25
    open_timeout: float = 2
    close_timeout: float = .5
    ping_interval: float = 2
    ping_timeout: float = 2
    send_timeout: float = 2
    drain_timeout: float = 3
    capacity: int = 128
    workers: int = 128
    frames: Frames = Frames()

    def __post_init__(self):
        object.__setattr__(self, "native_roles", frozenset(self.native_roles))
        topic(self.websocket_role)
        for role in (self.role, self.bridge_role, *self.native_roles):
            endpoint_role(role)
        if (not isinstance(self.frames, Frames) or type(self.capacity) is not int
                or type(self.workers) is not int or min(self.capacity, self.workers) <= 0):
            raise ValueError("invalid endpoint capacity")
        if not self.native_roles or not all(math.isfinite(d) and d > 0 for d in (
                self.timeout, self.lifetime, self.lease, self.heartbeat, self.reconnect,
                self.open_timeout, self.close_timeout, self.ping_interval, self.ping_timeout,
                self.send_timeout, self.drain_timeout)):
            raise ValueError("invalid endpoint configuration")
