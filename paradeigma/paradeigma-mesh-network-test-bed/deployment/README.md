<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Render-only network and trust boundaries

The Conductor writes compose.json, one JSON configuration per owner and manifest.json. Synthetic image digests use offline.invalid. Never launch these fixtures. No credentials are generated. Synthetic trust reference resolution checks declarations only.

Each subject has static addresses on separate internal bridge networks. Mesh uses 172.28.0.0/24 and management uses 172.29.0.0/24. Both reserve gateway .1. Embedded DNS uses separate aliases. Management binds only to its own address on port 9443. Mesh routes and discovery use only explicit Mesh addresses. No published ports, host networking, Docker socket, implicit restart or Conductor container. Dual attachment alone cannot guarantee enforcement. Live checks must verify routing, socket binding, absence of management fallback and independent management during every interruption and restoration.

The project expects sibling credentials and trust directories. Each owner receives read-only references for its six domain credentials, its trust authority and its own configuration. Bind sources are never automatically created. Do not put key material in input documents. Pins, permissions, certificates, actual image and provider compatibility, per-domain security, resource preflight and runtime identity require separate verification. Regenerate from trusted inputs on drift. Never derive authority from a generated file.
