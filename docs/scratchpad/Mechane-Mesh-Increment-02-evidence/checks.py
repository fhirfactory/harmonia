# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Bounded source and Maven evidence checks. Supply candidate paths from the project root."""
import sys,re
from pathlib import Path
import xml.etree.ElementTree as ET
paths=list(map(Path,sys.argv[1:]))
for p in paths:
 text=p.read_text()
 assert not any(l.rstrip()!=l or l.startswith(('<<<<<<<','=======','>>>>>>>')) for l in text.splitlines()),p
 assert not re.search('BE' + 'GIN .*PRIVATE KEY',text),p
 if p.suffix=='.java':
  assert len(text.splitlines())<500,p
  if 'calliope' in p.parts:assert not re.search('import .*?(jgroups|jackson|harmonia.mechane)',text)
print('PASS whitespace, conflict markers, private key markers, source lengths:',len(paths))
graph={}
for m in ('calliope','mechane/mechane-foundation','mechane/mechane-moirai','mechane/mechane-mesh'):
 doc=ET.parse(m+'/pom.xml')
 graph[doc.findtext('{*}artifactId')]=[a.findtext('{*}artifactId') for a in doc.findall('{*}dependencies/{*}dependency') if a.findtext('{*}groupId')=='net.fhirfactory.harmonia']
print(graph)
def walk(node,visited):
 assert node not in visited
 for child in graph[node]:walk(child,visited|{node})
for n in graph:walk(n,set())
print('PASS Maven module DAG')
