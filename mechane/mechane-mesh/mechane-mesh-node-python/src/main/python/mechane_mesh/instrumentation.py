# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Loop-local observations. Fixed counters are MetricsBroker inputs, samples are Echo context.

Security rejection samples still require policy evaluation for Kleio. These volatile observations
provide no delivery or persistence guarantee. Retain only the latest sample per event. Use the
same opaque Instance fingerprints as Java and never use them as labels or security decisions.
"""
import hashlib
import logging
import re
from collections import Counter
from dataclasses import dataclass
from types import MappingProxyType

from .configuration import DOMAINS
from .topics import Topic

LOG = logging.getLogger("harmonia.mesh")


def fingerprint(value):
    """Exclude arbitrary Topic content, including apparently benign Role and context names."""
    if not value:
        return "-"
    entry = Topic.parse(value).entries[-1]
    if entry.qualifier != "Instance" or not re.fullmatch(r"[a-zA-Z0-9_-]{21}[AQgw]", entry.value):
        return "-"
    return hashlib.sha256(entry.value.encode("ascii")).hexdigest()[:24]


@dataclass(frozen=True, slots=True)
class Diagnostic:
    """Only closed operation names and fingerprints may cross the diagnostic boundary."""
    owner: str
    domain: str
    generation: int
    event: str
    operation: str
    source: str
    target: str
    parcel: str
    correlation: str


class Observations:
    """One writer per endpoint. Readers see immutable samples and live read-only counts."""

    def __init__(self, owner, domain):
        self._owner = fingerprint(owner)
        self._domain = str(DOMAINS[DOMAINS.index(domain)]) if domain is not None else "-"
        self._counts = Counter()
        self._samples = {}
        self.counts = MappingProxyType(self._counts)
        self.samples = MappingProxyType(self._samples)

    def record(self, event, generation, parcel=None):
        """Use only internal event constants and validated envelopes, never exception details."""
        self._counts[event] += 1
        sample = Diagnostic(self._owner, self._domain, generation, event,
                            parcel.interactionType if parcel else "-",
                            fingerprint(parcel.sourceId) if parcel else "-",
                            fingerprint(parcel.targetId) if parcel else "-",
                            fingerprint(parcel.parcelId) if parcel else "-",
                            fingerprint(parcel.correlationId) if parcel else "-")
        self._samples[event] = sample
        if event in ("identity_denied", "ineligible", "tls_denied", "bridge_role_denied", "invalid"):
            try:
                LOG.warning("%s", sample)
            except Exception:
                # A broken local handler must not mask policy denial or abort cleanup.
                self._counts["local_diagnostic_failure"] += 1

    def invocation(self, kind, status):
        """Count the aggregate local listener outcome independently of reply submission."""
        self._counts[kind, status] += 1
