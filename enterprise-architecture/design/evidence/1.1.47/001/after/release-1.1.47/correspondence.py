# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Check the confirmed decision against both immutable releases, reader and PDF."""
import hashlib,json,subprocess
from pathlib import Path
root=Path('enterprise-architecture')
after=Path(__file__).resolve().parent.parent
def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()
key=b'kybernetes.themis-integrity.report'
o=root/'documentation/continuum-manifest/published'
q=root/'documentation/continuum-rad/published'
j=root/'design/archimate/published'
for version in ('1.1.46','1.1.47'):
    for folder in (o/version,q/version):
        entries=json.loads((folder/'publication.json').read_text())['sha256']
        for name,expected in entries.items():
            assert sha(folder/name)==expected,name
        print(folder,len(entries),'verified')
    assert sha(o/version/'Harmonia-Architecture.xml')==sha(j/version/'Harmonia-Architecture.xml')
candidate=(after/'candidate/candidate.xml').read_bytes()
xml=(o/'1.1.47/Harmonia-Architecture.xml').read_bytes()
assert candidate.replace(b'>1.1.46</value>', b'>1.1.47</value>',1)==xml
assert xml.count(key)==2
assert key in (o/'1.1.47/continuum.html').read_bytes()
for line in (after/'candidate/result.sha256').read_text().splitlines():
    digest,name=line.split('  ',1)
    if name.endswith('/MANIFEST.md'):
        continue
    assert sha(Path(name))==digest
pdf=q/'1.1.47/continuum-rad.pdf'
text=subprocess.check_output(['pdftotext',str(pdf),'-'],timeout=60)
for marker in (b'1.1.47',b'Attributable Themis integrity reporting',b'Themis integrity reporting.'):
    assert marker in b' '.join(text.split()),marker
print('PASS confirmed candidate plus release identity only, canonical inputs, published XML copies, reader and RAD PDF')
for f in (o/'1.1.47/Harmonia-Architecture.xml',o/'1.1.47/continuum.html',pdf,root/'continuum/MANIFEST.md'):
    print(sha(f),f)
