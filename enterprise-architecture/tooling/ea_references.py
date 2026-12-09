# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Resolve explicit governance succession; leave historical provenance intact."""
from pathlib import Path
import json
import re
from urllib.parse import quote, unquote

HISTORY_INDEX = Path('enterprise-architecture/design/legacy-rad-history.json')
SUCCESSORS = Path('enterprise-architecture/governance/authority-successors.json')


def successors(root):
    return json.loads((root / SUCCESSORS).read_text())['successors']


def load_routes(root):
    authority = json.loads((root / SUCCESSORS).read_text())
    history = root / HISTORY_INDEX
    return authority, json.loads(history.read_text()) if history.is_file() else None


def current_target(root, target, mapping):
    """No Legacy-RAD file access: succession is explicit maintained configuration."""
    try:
        relative = target.relative_to(root).as_posix()
    except ValueError:
        return target
    successor = mapping.get(relative)
    return root / successor if successor else target


def historical_target(root, target):
    try:
        relative = target.relative_to(root)
    except ValueError:
        return False
    return relative.is_relative_to('docs') or relative.is_relative_to('scripts')


def anchors(text):
    result = set(re.findall(r'<a (?:id|name)="([^"]+)"', text))
    result.update(re.sub(r'[^\w\- ]', '', heading.lower()).replace(' ', '-')
                  for heading in re.findall(r'^#+ (.+)$', text, re.M))
    return result


def route(root, target, fragment, authority, history):
    """Return a maintained path or a commit-pinned reader URL without reading RAD."""
    if not target.is_relative_to(root):
        return target, fragment
    path = target.relative_to(root).as_posix()
    anchor = unquote(fragment)
    key = path + ('#' + anchor if anchor else '')
    selected = authority.get('sectionSuccessors', {}).get(key)
    if selected:
        dest, _, section = selected.partition('#')
        return root / dest, section
    maintained = current_target(root, target, authority['successors'])
    if maintained != target and (not anchor or
                                 (maintained.is_file() and anchor in anchors(maintained.read_text()))):
        return maintained, fragment
    if not path.startswith('docs/markdown/'):
        return target, fragment
    if history is None:
        raise ValueError('Legacy history index is missing for: ' + key)
    source = history['sources'].get(path)
    if source is None:
        raise ValueError('Legacy path is missing from the history index: ' + path)
    suffix = ''
    if anchor:
        if anchor not in source.get('anchors', {}):
            raise ValueError('Legacy section is missing from the history index: ' + key)
        suffix = '#L' + str(source['anchors'][anchor])
    return history['browser'] + '/blob/' + history['browseRevision'] + '/' + quote(path) + suffix, ''
