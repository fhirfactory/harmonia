# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Inspect disposable production and leaf builds. No repository POM is edited."""
from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
import re
import sys
import xml.etree.ElementTree as ET


def graph(xml):
    """Inspect every effective module, including inherited edges."""
    root = ET.fromstring(xml)
    projects = root.findall('{*}project') if root.tag.endswith("projects") else [root]
    assert projects
    for project in projects:
        for d in project.findall('.//{*}dependency'):
            name = d.findtext('{*}artifactId')
            if name.lower().startswith("paradeigma"):
                raise ValueError(name)
    return len(projects)


def source(text):
    forbidden = re.search(r'net\.fhirfactory\.harmonia\.paradeigma\b|\b(simulationMode|syntheticRequest|isParadeigmaGenerated)\b', text)
    if forbidden:
        raise ValueError(forbidden.group())


def archive(data):
    """Inspect embedded libraries as well as application classes."""
    with ZipFile(data) as jar:
        for name in jar.namelist():
            if 'paradeigma' in name.lower():
                raise ValueError(name)
            if name.endswith(('.jar', '.war')):
                archive(BytesIO(jar.read(name)))


def check(production, effective, bed):
    count = graph(effective.read_bytes())
    archives = sorted(f for f in production.rglob('*') if f.parent.name=='target'
                      and f.suffix in ('.jar','.war') and not f.name.endswith('-tests.jar'))
    assert archives and count > 1
    trees = sorted(production.glob('**/target/resolved.txt'))
    assert len(trees)==count
    for file in trees:
        tree = file.read_text()
        assert tree.strip() and ':paradeigma' not in tree.lower(), file
    for f in archives:
        archive(f)
        print(f.relative_to(production))
    print("ISOLATION-0001.01 PASS", count, "projects", len(archives), "archives")
    files = list(production.glob('**/src/main/java/**/*.java'))
    assert files
    for f in files:
        source(f.read_text())
    print("ISOLATION-0001.02 PASS", len(files), "Java sources")
    cp = (bed/'paradeigma-mesh-conductor/target/runtime.txt').read_text().strip().split(':')
    names = [Path(p).name for p in cp]
    assert len(names)==4 and all(any(n.startswith(prefix) for n in names)
                                 for prefix in ('paradeigma-mesh-common-', 'jackson-core-', 'jackson-annotations-', 'jackson-databind-'))
    print("ISOLATION-0001.03 PASS", names)
    # Inject violations only in fresh in-memory copies of real build inputs.
    copy = ET.parse(production/'calliope/pom.xml').getroot()
    dep = ET.SubElement(ET.SubElement(copy,'dependencies'),'dependency')
    ET.SubElement(dep,'groupId').text = 'net.fhirfactory.harmonia'
    ET.SubElement(dep,'artifactId').text = 'paradeigma-common'
    for number, function, fixture, expected in (
        ('04', graph, ET.tostring(copy), 'paradeigma-common'),
        ('05', source, files[0].read_text()+'\nclass Bad { boolean simulationMode; }', 'simulationMode')):
        try:
            function(fixture)
        except ValueError as e:
            assert str(e)==expected
            print("ISOLATION-0001."+number,"PASS rejected", expected)
        else:
            raise AssertionError(expected)
    assert not (bed.parent/'paradeigma-common').exists()
    modules = ET.parse(bed/'pom.xml').findall('{*}modules/{*}module')
    assert {e.text for e in modules}=={'paradeigma-mesh-'+m for m in ('common','participant-java','bridge','conductor')}
    for module in modules:
        assert list((bed/module.text/'target').glob('*.jar'))
    print("ISOLATION-0001.06 PASS four Java modules, Python excluded")


if __name__ == '__main__':
    if not __debug__:
        sys.exit('Assertions are required')
    check(*map(Path, sys.argv[1:]))
