# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
from pathlib import Path
from lxml import etree as et
import hashlib,sys,json,re,csv
O,Q,J,R,TP,BL,Z,T,C=map(Path,sys.argv[1:10])
def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest()
def audit(p):
    for name,digest in json.loads((p/'publication.json').read_text())['sha256'].items():
        assert sha(p/name)==digest,name
for p in (O,Q):
    audit(p)
    audit(p.with_name('1.1.45'))
docs,refs={},{}
def xml(p):
    docs[p.name]={}
    refs[p.name]={}
    f=p/'Harmonia-Architecture.xml'
    assert f.read_bytes()==(J.with_name(p.name)/f.name).read_bytes()
    root=et.parse(str(f)).getroot()
    out={}
    for node in root:
        if node.tag.endswith('}elements'):
            for el in node:
                identifier=el.get('identifier')
                docs[p.name][identifier]=el.findtext('{*}documentation')
                for prop in el.findall('{*}properties/{*}property'):
                    if prop.get('propertyDefinitionRef')=='continuum-navigation-references':
                        value=prop[0].text
                        refs[p.name][identifier]=value
                        prop[0].text=value.replace('"incorporation146": "Architecture 1.1.46/001 DR-1–3 accepted for this scope. Prior qualifications preserved. Software conformance unverified.", ','')
            out['elements']={el.attrib['identifier']:hashlib.sha256(et.tostring(el)).hexdigest() for el in node}
        elif not node.tag.endswith('}properties'):
            out[node.tag]=hashlib.sha256(et.tostring(node)).hexdigest()
        else:
            out[node.tag]=et.tostring(node).replace(p.name.encode(),b'RELEASE')
    return out
a,b=xml(O.with_name('1.1.45')),xml(O)
old,new=a.pop('elements'),b.pop('elements')
assert a==b and old.keys()==new.keys(),[k for k in a if a[k]!=b[k]]
changed=[k for k in old if old[k]!=new[k]]
assert set(changed)=={k for k in old if docs['1.1.45'][k]!=docs['1.1.46'][k]}
refdelta=[k for k in refs['1.1.46'] if refs['1.1.46'][k]!=refs['1.1.45'][k]]
print('documentation',len(changed),'reference standing',len(refdelta))
def ids(path):
    values=re.findall(r'^\| (KLEIO-[A-Z]+-\d{4}\.\d+) \|',path.read_text(),re.M)
    assert len(set(values))==len(values)
    return set(values)
newplan=TP.with_name('kleio-test-plan.v000.003.md')
v1,v2=ids(TP),ids(newplan)
print(len(v1),len(v2),sorted(v1-v2))
assert len(v1-v2)==7 and len(v1)==298
files=[C/'MANIFEST.md']+sorted(f for f in C.rglob('*.md') if '"incorporation146":' in f.read_text())
edits=[f for f in files if f.name!='MANIFEST.md']
assert len(edits)==len(changed)==8
for f in edits:
    meta=json.loads(f.read_text().split('---\n',2)[1])
    assert meta['exchange']['identifier'] in changed
    for row in meta['provenance']:
        if '1.1.46/001' in row['source']:
            assert sha(Path(row['retainedAt']))==row['sha256']
    assert meta['canonicalId']==f.stem and 'incorporation146' in meta['standing']
text=Z.read_text()
data=list(csv.DictReader((T/'catalogue.csv').open()))
for r in data:
    group=text.split('**'+r['owner']+'**',1)[1].split('\n**',1)[0]
    assert '* {parameter} = {value} {unit} ('.format(**r) in group,r
    assert r['responsibility_and_effect'] in group
assert len(data)==241
catalogue='Temporal Parameter Catalogue'
for f in [O/'continuum.html',O/'Harmonia-Architecture.xml',Q/'parts/strategy.tex',Path(sys.argv[10])]:
    assert catalogue in f.read_text(),f
files.extend([newplan,BL.with_name(BL.name.replace('000.002','000.003')),TP.with_name('system-test-plan.md'),Path('architecture-release.json')])
pub=sorted(f for p in (O,Q,J) for f in p.rglob('*') if f.is_file())
out={'status':'PASS','source':{str(f):sha(f) for f in files},'published':{str(f):sha(f) for f in pub},'verifiedPublicationManifests':['1.1.45','1.1.46'],'xmlChangedDocumentation':changed,'derivedReferenceStanding':refdelta,'xmlNonElementSections':'unchanged except release','parameters':len(data),'previousVectors':len(v1),'currentVectors':len(v2),'retired':sorted(v1-v2),'added':sorted(v2-v1)}
assert out == json.loads((R/'correspondence.json').read_text())
print('PASS published and source correspondence')
