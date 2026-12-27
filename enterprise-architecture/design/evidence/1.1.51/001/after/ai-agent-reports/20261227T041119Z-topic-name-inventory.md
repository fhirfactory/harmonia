Report-Produced-At: 2026-12-27T04:11:19.962607Z

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.51/001 · Topic naming inventory

[Task](../../before/ai-agent-tasks/unresolved-topic-name-inventory.md) · [Topic](../../../../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md#representation-and-interchange)

Repository source declaration and usage searches, historical HCRLs, Topic and TopicMask Final.003 naming table and Continuum inspection. Scope is Topic-based name projections. Topic-valued getters provide access to the same methods. Pinned experiment copies excluded as additional definitions.

Calliope Topic.java lines 122–176 implements getName (raw path), getFriendlyName (leaf), getDisplayName (last two joined by hyphen or sole value), getRelativeName (escaped qualified leaf), getCanonicalName (escaped qualified path) and getCanonicalNameWithVersion (including present versions). TopicTest exercises the projections. Historical map-based rendering in software 0.1.0/008 history is superseded.

InformationUnit.getName appends the UUID directly to the concept name per software 0.1.0/011 DR-1. Preserve the separate IU Topic designation. InformationUnitDigestEntryNames provides fixed getName and getCanonicalNameWithVersion. InformationUnitReference and SoftwareComponentInstanceReference expose name() for concept text and toCanonicalString() for exact references. No universal forwarding API found.

Static inspection only. No test execution, Git operation, normative change, decision or transition work.
