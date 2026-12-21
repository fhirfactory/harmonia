# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Check that only the two reviewed elements differ at the unchanged release identity."""
from pathlib import Path
from lxml import etree
import hashlib
root=Path(__file__).resolve().parent
before=Path('enterprise-architecture/design/archimate/published/1.1.46/Harmonia-Architecture.xml')
expected={'899d34ec491948b68aad09e507dea6d1','ab05af1086b44ee3a866ff1beff76a5a'}
for path in (before,root/'candidate.xml'):
    doc=etree.parse(str(path))
    changed={}
    for e in doc.findall('{*}elements/{*}element'):
        key=next((v.text for v in e.iter('{*}value') if v.text in expected),None)
        if key in expected:
            data=etree.tostring(e)
            assert (b'kybernetes.themis-integrity.report' in data)==(path!=before)
            changed[key]=hashlib.sha256(data).hexdigest()
            e.getparent().remove(e)
    print(path.name,changed)
    assert set(changed)==expected
    rest=hashlib.sha256(etree.tostring(doc)).hexdigest()
    print('Remaining model',rest)
    if path==before:
        original=rest
    else:
        assert rest==original
print('PASS only two reviewed elements changed')
