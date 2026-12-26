# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Calliope canonical Topics. Versions survive transport but do not distinguish keys."""
import base64
import re
import unicodedata
import uuid
from dataclasses import dataclass, field
from urllib.parse import quote

CONTEXT = ("Site", "Node", "Platform", "Pod")


def _escape(text):
    return re.sub(r'([.:=\\])', r'\\\1', text)


@dataclass(frozen=True, slots=True)
class Entry:
    """One unescaped field pair and optional rendering metadata."""
    qualifier: str
    value: str
    version: str | None = field(default=None, compare=False)

    def __post_init__(self):
        for text in (self.qualifier, self.version) if self.version is not None else (self.qualifier,):
            if type(text) is not str or not re.fullmatch("[ -~]{1,64}", text) or text != text.strip():
                raise ValueError("invalid qualifier or version")
        text = self.value
        if type(text) is not str or not 1 <= len(text) <= 256 or text.strip() != text or any(
                c != " " and unicodedata.category(c)[0] not in "LNPSM" for c in text):
            raise ValueError("invalid value")

    def render(self, versions):
        version = ":" + _escape(self.version) if versions and self.version else ""
        return _escape(self.qualifier) + version + "=" + _escape(self.value)


@dataclass(frozen=True, slots=True)
class Topic:
    """Immutable ordered identity, including escaped punctuation in field values."""
    entries: tuple[Entry, ...]

    def __post_init__(self):
        object.__setattr__(self, "entries", tuple(self.entries))
        if not 1 <= len(self.entries) <= 16 or not all(isinstance(e, Entry) for e in self.entries):
            raise ValueError("invalid path")
        if len(str(self).encode()) > 32768:
            raise ValueError("topic too long")

    def __str__(self):
        return ".".join(e.render(True) for e in self.entries)

    def uri(self):
        """Match the Java URI scheme-specific part and ASCII rendering."""
        name = ".".join(e.render(False) for e in self.entries)
        return "urn:harmonia:" + quote(unicodedata.normalize("NFC", name), safe=";/?:@&=+$,[]!'()*")

    @classmethod
    def parse(cls, text):
        if type(text) is not str or len(text.encode()) > 32768:
            raise ValueError("invalid topic")
        entries = []
        fields = [""]
        escaped = False
        for char in text + ".":
            if escaped:
                if char not in ".:=\\":
                    raise ValueError("invalid escape")
                fields[-1] += char
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == ":" and len(fields) == 1:
                fields.append("")
            elif char == "=" and len(fields) <= 2:
                if len(fields) == 1:
                    fields.append(None)
                fields.append("")
            elif char == "." and len(fields) == 3:
                entries.append(Entry(fields[0], fields[2], fields[1]))
                fields = [""]
            elif char in ".:=":
                raise ValueError("invalid delimiter")
            else:
                fields[-1] += char
        if fields != [""]:
            raise ValueError("unfinished path")
        return cls(tuple(entries))


def topic(text):
    """Validate at text boundaries without projecting away versions."""
    return str(Topic.parse(text))


def instance(role, site=None, node=None, platform=None, pod=None):
    """Append present context in Calliope order and a fresh network-order UUID."""
    context = tuple(Entry(key, value) for key, value in zip(CONTEXT, (site, node, platform, pod))
                    if value is not None)
    token = base64.urlsafe_b64encode(uuid.uuid4().bytes).decode()[:-2]
    return str(Topic(Topic.parse(role).entries + context + (Entry("Instance", token),)))


def belongs(identity, role):
    """Check a complete Role prefix, ordered optional context and canonical UUID."""
    try:
        path = Topic.parse(identity).entries
        prefix = Topic.parse(role).entries
        if len(path) <= len(prefix) or path[:len(prefix)] != prefix:
            return False
        remaining = iter(CONTEXT)
        for entry in path[len(prefix):-1]:
            if entry.qualifier not in remaining or entry.version is not None:
                return False
        last = path[-1]
        return (last.qualifier == "Instance" and last.version is None
                and bool(re.fullmatch(r"[\w-]{21}[AQgw]", last.value, re.ASCII)))
    except ValueError:
        return False


def endpoint_role(text):
    """Validate the endpoint Concept carried by discovery without constraining plant Roles."""
    entries = Topic.parse(text).entries
    if (len(entries) < 2 or entries[0] != Entry("Concept", "MeshNodeEndpoint")
            or any(e.qualifier in ("Concept", "Instance") for e in entries[1:])):
        raise ValueError("incorrect endpoint Concept or Role")
    return text
