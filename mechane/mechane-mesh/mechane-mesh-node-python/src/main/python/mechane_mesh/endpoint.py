# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Single-domain transport, admission and listener dispatch on the plant event loop."""
import asyncio
import math
import ssl
import time
from urllib.parse import urlparse

import websockets

from .instrumentation import Observations
from .topics import Topic, belongs, instance
from .wire import NS, REPLIES, Parcel, instant, stamp

PROBE = "Kind=Heartbeat"


class _Credential:
    """Identity-only local component proof. No reconstructible or transferable state."""
    __slots__ = ()

    def __reduce_ex__(self, protocol):
        raise TypeError("local credential")


class Endpoint:
    """One connection per domain on the plant event loop.

    A confirmed lease gates dispatch independently of socket state. Retirement invalidates
    outstanding replies before yielding. Listener callbacks may have irreversible effects
    before cancellation, so the endpoint never replays a functional operation.
    """
    concept = "Concept=MeshNodeEndpoint"

    def __init__(self, plant, config, urls, domain=None):
        urls = tuple(urls)
        if any(urlparse(u).scheme != "wss" for u in urls):
            raise ValueError("mutual TLS required")
        self.plant, self.config, self.urls = plant, config, urls
        self.role = config.role
        self.instance = instance(self.role)
        self._observations = Observations(self.instance, domain)
        self.events = self._observations.counts
        self.diagnostics = self._observations.samples
        self._listeners = {}
        self._generation = 0
        self._pending = {}
        self._jobs = set()
        self._socket = self.address = self.crossing = None
        self._renewal = False
        self.valid_until = 0

    @property
    def pending(self):
        """Snapshot outstanding identifiers without exposing writable futures or request bytes."""
        return frozenset(self._pending)

    @property
    def connected(self):
        """Authenticated transport alone carries no routing authority."""
        return self._socket is not None and self._socket.open

    @property
    def eligible(self):
        """The Bridge must have confirmed this crossing within the current lease."""
        return self.connected and self.crossing is not None and self.valid_until > time.time_ns()

    def _require(self, owner):
        if type(owner) is not _Credential or owner not in self.plant._owners:
            raise PermissionError("unknown component")

    def register(self, owner, kind, operation, callback):
        """Bind a listener to a live component and return a local removal handle."""
        self._require(owner)
        if kind not in ("RMI_REQUEST", "MESSAGE", "NOTIFICATION") or not callable(callback):
            raise ValueError("invalid listener")
        targets = self._listeners.setdefault((kind, Topic.parse(operation)), {})
        if kind == "RMI_REQUEST" and targets:
            raise ValueError("duplicate RMI")
        handle = object()
        targets[handle] = owner, callback
        return handle

    def deregister(self, owner, handle):
        """A handle alone confers no authority over the binding."""
        self._require(owner)
        for key, targets in self._listeners.items():
            if handle in targets:
                if targets[handle][0] is not owner:
                    raise PermissionError("unowned listener")
                del targets[handle]
                if not targets:
                    del self._listeners[key]
                return
        raise KeyError("unknown listener")

    def _withdraw(self, owner):
        for key, targets in tuple(self._listeners.items()):
            for handle, (bound, _) in tuple(targets.items()):
                if bound is owner:
                    del targets[handle]
            if not targets:
                del self._listeners[key]

    def retire(self):
        """Fail admitted requests synchronously before another socket can acquire slots."""
        self._observations.record("retired", self._generation)
        self._generation += 1
        self.valid_until = 0
        self._socket = self.address = self.crossing = None
        self.plant.changed.set()
        pending, self._pending = self._pending, {}
        for _, future, _ in pending.values():
            if not future.done():
                future.set_exception(ConnectionError("transport retired"))

    def parcel(self, kind, target, operation, encoding, data, window):
        """Snapshot bytes and the absolute deadline before scheduling any transport work."""
        now = time.time_ns()
        return Parcel(instance("Kind=Parcel"), None, self.instance, target, kind, operation,
                      stamp(now), stamp(now + int(window*NS)), encoding, bytes(data))

    async def run(self):
        """Try preferred addresses in order only when disconnected. Never migrate a healthy socket."""
        while True:
            for url in self.urls:
                generation = self._generation
                try:
                    async with websockets.connect(url, ssl=self.plant.context, compression=None,
                                                  max_size=self.config.frames.frame,
                                                  open_timeout=self.config.open_timeout,
                                                  close_timeout=self.config.close_timeout,
                                                  ping_interval=self.config.ping_interval,
                                                  ping_timeout=self.config.ping_timeout) as ws:
                        cert = ws.transport.get_extra_info("ssl_object").getpeercert()
                        roles = [v for k, v in cert.get("subjectAltName", ()) if k == "URI"]
                        if roles != [Topic.parse(self.plant.router_role).uri()]:
                            self._observations.record("bridge_role_denied", generation)
                            raise ValueError("bridge role denied")
                        generation = self._generation + 1
                        try:
                            await self.serve(ws, url)
                        finally:
                            # Fail calls before the potentially slow WebSocket close handshake.
                            if self._socket is ws:
                                self.retire()
                except ssl.SSLCertVerificationError:
                    self._observations.record("tls_denied", generation)
                except (OSError, TimeoutError, websockets.WebSocketException):
                    self._observations.record("connection_failure", generation)
                except ValueError:
                    self._observations.record("protocol_rejected", generation)
                if self._renewal:
                    self._renewal = False
                    break
            await asyncio.sleep(self.config.reconnect)

    async def serve(self, ws, url):
        """Renew independently of application traffic. Bind both Bridge IDs to this socket."""
        loop = asyncio.get_running_loop()
        next_ad = 0
        pending_ad = None
        self._generation += 1
        generation = self._generation
        self._observations.record("connected", generation)
        self._socket = ws
        challenged = False
        while generation == self._generation:
            if loop.time() >= next_ad:
                if pending_ad is not None and not challenged:
                    self._observations.record("challenge_timeout", generation, pending_ad)
                    raise TimeoutError("announcement unconfirmed")
                if pending_ad is not None:
                    self._observations.record("unconfirmed", generation, pending_ad)
                    self.valid_until = 0
                    self.address = None
                    self.plant.changed.set()
                challenged = False
                pending_ad = self.parcel("ENDPOINT_ANNOUNCEMENT", self.instance, self.role,
                                         self.plant.role, self.plant.instance.encode(), self.config.lease)
                await asyncio.wait_for(self._write(generation, ws, pending_ad), self.config.send_timeout)
                next_ad = loop.time() + self.config.lease/3
            try:
                data = await asyncio.wait_for(ws.recv(), max(.001, next_ad-loop.time()))
            except TimeoutError:
                continue
            if generation != self._generation:
                self._observations.record("stale_callback", generation)
                return
            try:
                p = Parcel.decode(data, self.config.frames)
            except Exception:
                self._observations.record("invalid", generation)
                raise ValueError("invalid parcel") from None
            if p.expired:
                self._observations.record("expired", generation, p)
                if p.correlationId:
                    self._observations.record("late", generation, p)
                continue
            pair = (p.bridgeWebSocketId, p.bridgeJGroupsId)
            if None in pair or self.crossing and tuple(map(Topic.parse, pair)) != tuple(map(Topic.parse, self.crossing)):
                self.deny(p)
            # A Bridge challenge establishes identity only. Routing additionally
            # requires a proof tied to the current announcement after controller review.
            if p.interactionType == "HEARTBEAT_CHALLENGE" and p.sourceId == pair[1]:
                if (not pending_ad or challenged or not belongs(pair[0], self.config.websocket_role)
                        or not belongs(pair[1], self.config.bridge_role)
                        or p.targetId != self.instance or p.interactionTopic != PROBE or p.payloadType != PROBE):
                    self.deny(p)
                self.crossing = pair
                challenged = True
                response = Parcel(instance("Kind=Parcel"), p.parcelId, self.instance, p.sourceId,
                                  "HEARTBEAT_RESPONSE", PROBE, stamp(time.time_ns()), p.expiryInstant,
                                  PROBE, p.payload)
                await asyncio.wait_for(self._write(generation, ws, response), self.config.send_timeout)
                continue
            if p.interactionType == "ENDPOINT_ANNOUNCEMENT":
                if (not challenged or pending_ad is None or pending_ad.expired
                        or p.interactionTopic != "Action=Eligible" or p.payloadType != pending_ad.parcelId
                        or p.sourceId != self.instance or p.targetId != self.instance or p.payload):
                    self._observations.record("unconfirmed", generation, p)
                    continue
                self.address = url
                self.valid_until = min(instant(p.expiryInstant), instant(pending_ad.expiryInstant))
                self._renewal = True
                self._observations.record("announced", generation, p)
                pending_ad = None
                self.plant.changed.set()
                continue
            if not self.eligible:
                self._observations.record("ineligible", generation, p)
                raise ValueError("unconfirmed crossing")
            if Topic.parse(p.targetId) != Topic.parse(self.instance) or not self.allowed(p.sourceId):
                self.deny(p)
            self._observations.record("received", generation, p)
            if p.correlationId:
                self.complete(generation, p)
            elif self.plant.started and self.plant.ready and len(self._jobs) < self.config.workers:
                job = asyncio.create_task(self.dispatch(generation, ws, p))
                self._jobs.add(job)
                job.add_done_callback(self._jobs.discard)
            else:
                self._observations.record("worker_capacity" if len(self._jobs) >= self.config.workers
                                          else "unavailable", generation, p)

    def deny(self, p):
        """Terminate inconsistent provenance without rendering peer content."""
        self._observations.record("identity_denied", self._generation, p)
        raise ValueError("inconsistent provenance")

    def allowed(self, target):
        """Match the complete native Role and ordered context before functional dispatch."""
        return any(belongs(target, r) for r in self.config.native_roles)

    @staticmethod
    def _matches(request, reply):
        """Compare semantic Topics and the original deadline. Notifications admit no reply."""
        if REPLIES.get(request.interactionType) != reply.interactionType:
            return False
        if (Topic.parse(request.targetId) != Topic.parse(reply.sourceId)
                or Topic.parse(request.sourceId) != Topic.parse(reply.targetId)
                or Topic.parse(request.interactionTopic) != Topic.parse(reply.interactionTopic)
                or instant(request.expiryInstant) != instant(reply.expiryInstant)):
            return False
        status = Topic.parse(reply.payloadType)
        if reply.interactionType == "HEARTBEAT_RESPONSE":
            return status == Topic.parse(PROBE)
        return status in (Topic.parse("Result=SUCCESS"), Topic.parse("Result=FAILURE"))

    def complete(self, generation, reply):
        """Only an exact, live peer response can complete the local slot."""
        if generation != self._generation:
            self._observations.record("stale_response", generation, reply)
            return
        item = self._pending.get(Topic.parse(reply.correlationId))
        if reply.expired:
            self._observations.record("late", generation, reply)
            return
        if item:
            request, future, admitted = item
            if generation == admitted and not future.done() and self._matches(request, reply):
                future.set_result(reply)
                if reply.interactionType != "HEARTBEAT_RESPONSE":
                    success = Topic.parse(reply.payloadType) == Topic.parse("Result=SUCCESS")
                    self._observations.record("remote_success" if success else "remote_failure", generation, reply)
                self._observations.record("completed", generation, reply)
                return
        self._observations.record("unmatched", generation, reply)

    async def dispatch(self, generation, ws, p):
        """Snapshot fan-out and aggregate failures. Expiry cannot cancel started work."""
        if generation != self._generation:
            self._observations.record("stale_callback", generation, p)
            return
        if p.expired:
            self._observations.record("expired", generation, p)
            self._observations.record("skipped", generation, p)
            return
        if ws is not self._socket or not self.plant.started or not self.plant.ready:
            self._observations.record("skipped", generation, p)
            return
        kind = p.interactionType
        result = b""
        if kind == "HEARTBEAT_CHALLENGE":
            if Topic.parse(p.payloadType) != Topic.parse(PROBE) or Topic.parse(p.interactionTopic) != Topic.parse(PROBE):
                self._observations.record("invalid_probe", generation, p)
                return
            status, result = PROBE, p.payload
        else:
            bindings = self._listeners.get((kind, Topic.parse(p.interactionTopic)), {})
            targets = tuple(bindings.items())
            success = bool(targets)
            if not targets:
                self._observations.record("no_listener", generation, p)
            for handle, (owner, callback) in targets:
                if generation != self._generation or p.expired:
                    self._observations.record("stale_callback" if not p.expired else "expired", generation, p)
                    return
                if handle not in bindings or owner not in self.plant._owners:
                    success = False
                    continue
                try:
                    self._observations.record("invoked", generation, p)
                    value = await callback(p)
                    if kind == "RMI_REQUEST":
                        if type(value) is not bytes:
                            raise ValueError("binary return required")
                        result = value
                except Exception:
                    self._observations.record("listener_failure", generation, p)
                    success = False
            status = "Result=SUCCESS" if success else "Result=FAILURE"
            self._observations.invocation(kind, status)
        if kind == "NOTIFICATION":
            return
        now = time.time_ns()
        if generation != self._generation or ws is not self._socket:
            self._observations.record("stale_callback", generation, p)
            return
        if now >= instant(p.expiryInstant):
            self._observations.record("late_completion", generation, p)
            return
        reply = Parcel(instance("Kind=Parcel"), p.parcelId, self.instance, p.sourceId,
                       REPLIES[kind], p.interactionTopic, stamp(now), p.expiryInstant, status, result)
        try:
            await asyncio.wait_for(self._write(generation, ws, reply), self.config.send_timeout)
        except (OSError, TimeoutError, ValueError, websockets.WebSocketException):
            return  # The transport failure was recorded at submission.

    async def drain(self):
        """Cancel this endpoint’s jobs and bound the wait for cooperative listener cleanup."""
        jobs = list(self._jobs)
        for job in jobs:
            job.cancel()
        await asyncio.wait_for(asyncio.gather(*jobs, return_exceptions=True), self.config.drain_timeout)

    async def _submit(self, generation, ws, parcel):
        """Recheck admission when the scheduled sender actually gets the event loop."""
        if not self.plant.ready:
            self._observations.record("stale_callback", generation, parcel)
            raise ConnectionError("retired send")
        await self._write(generation, ws, parcel, check_expiry=True)

    async def _write(self, generation, ws, parcel, check_expiry=False):
        """Observe local acceptance even when a correlated reply wins the exchange race."""
        if generation != self._generation or ws is not self._socket:
            self._observations.record("stale_callback", generation, parcel)
            raise ConnectionError("retired send")
        try:
            wire = parcel.encode(self.config.frames)
        except ValueError:
            self._observations.record("encoding_failure", generation, parcel)
            raise
        if check_expiry and parcel.expired:
            self._observations.record("expired", generation, parcel)
            raise TimeoutError("expired before submission")
        self._observations.record("send_attempt", generation, parcel)
        try:
            await ws.send(wire)
        except asyncio.CancelledError:
            self._observations.record("send_unconfirmed", generation, parcel)
            raise
        except (OSError, TimeoutError, ValueError, websockets.WebSocketException):
            self._observations.record("send_failure", generation, parcel)
            raise
        self._observations.record("sent", generation, parcel)

    async def exchange(self, kind, target, operation, encoding, data, timeout):
        """An expired wait leaves remote execution uncertain. Never resubmit on another socket."""
        if not self.plant.started or not self.plant.ready or not self.eligible:
            self._observations.record("unreachable", self._generation)
            raise ConnectionError("unavailable destination")
        if not self.allowed(target):
            self._observations.record("target_denied", self._generation)
            raise ConnectionError("unavailable destination")
        budget = self.config.timeout if timeout is None else timeout
        if not math.isfinite(budget) or budget <= 0:
            raise ValueError("invalid timeout")
        p = self.parcel(kind, target, operation, encoding, data, budget)
        if len(self._pending) >= self.config.capacity:
            self._observations.record("capacity_rejected", self._generation, p)
            raise ConnectionError("exchange capacity exhausted")
        future = asyncio.get_running_loop().create_future()
        generation, ws, pending = self._generation, self._socket, self._pending
        pending[Topic.parse(p.parcelId)] = (p, future, generation)
        send = None
        try:
            async with asyncio.timeout(budget):
                send = asyncio.create_task(self._submit(generation, ws, p))
                # Retirement can win even while a send is blocked by backpressure.
                await asyncio.wait((send, future), return_when=asyncio.FIRST_COMPLETED)
                if future.done():
                    return future.result()
                await send
                if generation != self._generation:
                    raise ConnectionError("retired send")
                if kind != "NOTIFICATION":
                    return await future
        except asyncio.CancelledError:
            self._observations.record("interrupted", generation, p)
            raise
        except TimeoutError:
            self._observations.record("timeout", generation, p)
            raise
        finally:
            pending.pop(Topic.parse(p.parcelId), None)
            if future.done() and not future.cancelled():
                future.exception()
            if send is not None:
                if not send.done():
                    send.cancel()
                await asyncio.gather(send, return_exceptions=True)

    async def rmi(self, target, operation, encoding, data, timeout=None):
        """Return bytes on success or None on functional rejection."""
        p = await self.exchange("RMI_REQUEST", target, operation, encoding, data, timeout)
        return p.payload if Topic.parse(p.payloadType) == Topic.parse("Result=SUCCESS") else None

    async def message(self, target, operation, encoding, data, timeout=None):
        """True requires every remote listener to have succeeded."""
        p = await self.exchange("MESSAGE", target, operation, encoding, data, timeout)
        return Topic.parse(p.payloadType) == Topic.parse("Result=SUCCESS")

    async def notify(self, target, operation, encoding, data):
        """Complete on local send. There is no functional acknowledgement."""
        await self.exchange("NOTIFICATION", target, operation, encoding, data, self.config.lifetime)

    async def heartbeat(self, target):
        """A matching challenge indicates wellbeing only."""
        challenge = instance(PROBE).encode()
        p = await self.exchange("HEARTBEAT_CHALLENGE", target, PROBE, PROBE, challenge, self.config.heartbeat)
        return p.payload == challenge
