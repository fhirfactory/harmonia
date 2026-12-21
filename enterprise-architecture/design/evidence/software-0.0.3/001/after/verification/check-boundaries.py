import re
import xml.etree.ElementTree as xml
from pathlib import Path
from collections import Counter
import subprocess
root = Path('.')
modules = {}
def load(pom):
 doc=xml.parse(pom)
 def name(s): return doc.findtext('{*}'+s)
 if name('artifactId') in modules: raise ValueError('Ambiguous reactor module')
 deps={node.findtext('{*}artifactId') for node in doc.findall('{*}dependencies/{*}dependency') if node.findtext('{*}scope') != 'test'}
 modules[name('artifactId')]=(pom.parent,deps)
 for node in doc.findall('{*}modules/{*}module'):
  load(pom.parent/node.text/'pom.xml')
load(Path('pom.xml'))
print('Direct declared non-test Maven dependencies and Java imports')
print('Reactor projects',len(modules))
for a in ['calliope','themis-api','themis-core','themis-central','themis-satellite','kleio-core','kleio-fhir','kleio-persistence','kybernetes-central']:
 print(a,', '.join(sorted(modules[a][1])))
patterns={
 'production Paradeigma':r'import\s+(?:static\s+)?net\.fhirfactory\.harmonia\.paradeigma\.|\b(?:paradeigmaMode|simulationMode|syntheticRequest|isParadeigmaGenerated)\b',
 'Petasos API':r'import\s+(?:static\s+)?(?:org\.apache\.activemq|jakarta\.jms|javax\.jms)\.',
 'Iris':r'import\s+(?:static\s+)?(?:jakarta\.persistence|org\.hibernate|org\.postgresql|ca\.uhn\.fhir\.jpa)\.',
 'Agora Ponos':r'import\s+(?:static\s+)?net\.fhirfactory\.harmonia\.energeia\.ponos\.',
 'Calliope':r'import\s+(?:static\s+)?net\.fhirfactory\.harmonia\.(?:kleio|kybernetes|themis|iris|hestia|energeia|petasos|agora|pylai)\.',
 'Kleio common capture':r'import\s+(?:static\s+)?(?:ca\.uhn\.fhir|org\.hl7\.fhir|java\.sql|javax\.sql|org\.postgresql)\.'}
counts=Counter()
issues=[]
for a,(base,deps) in modules.items():
 if a.startswith('paradeigma'): continue
 if any(d.startswith('paradeigma') for d in deps):issues.append((a,'dependency on Paradeigma'))
 for p in (base/'src/main/java').rglob('*.java'):
  groups=['production Paradeigma']
  if a=='petasos-api':groups+=['Petasos API']
  if a=='calliope':groups+=['Calliope']
  if a.startswith('iris'):groups+=['Iris']
  if a.startswith('agora'):groups+=['Agora Ponos']
  if a=='kleio-core':groups+=['Kleio common capture']
  for group in groups:
   counts[group]+=1
   if re.search(patterns[group],p.read_text()):issues.append((str(p),group))
for k in patterns: print(k, counts[k], 'source files')
print('Matches',len(issues))
for issue in issues: print(*issue)
files=[Path(p) for p in subprocess.check_output(['git','ls-files','-mo','--exclude-standard','--','*.java']).decode().splitlines() if not p.startswith('enterprise-architecture/')]
print('Changed Java files',len(files),'max lines',max(len(p.read_text().splitlines()) for p in files))
print('Public classes and interfaces without immediately preceding type documentation')
for p in files:
 s=p.read_text()
 for decl in re.finditer(r'^public (?:final |abstract |sealed )?(?:class|interface|record|enum) ',s,re.M):
  if not re.search(r'\*/\s*(?:@[^\n]+\s*)*$',s[:decl.start()]):print(p)
