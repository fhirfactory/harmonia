# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Replay CONFIG and DEPLOY through the standalone CLI. Docker only parses Compose."""
import csv
import hashlib
import json
from pathlib import Path
import subprocess
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]/'scenarios'))
from reference import inputs, write

SENTINEL = b'FIXTURE-SECRET-71'


def inventory(directory):
    return {str(p.relative_to(directory)): hashlib.sha256(p.read_bytes()).hexdigest()
            if p.is_file() else None for p in directory.rglob('*')}


def invoke(*args, reason=None):
    """A rejected command must explain itself without altering any file."""
    before = inventory(run)
    result = subprocess.run(command + list(args), capture_output=True, timeout=15)
    assert SENTINEL not in result.stdout + result.stderr
    if reason:
        assert result.returncode==1 and reason in result.stderr.decode(), result.stderr
        assert before == inventory(run)
    else:
        assert result.returncode==0, result.stderr
    return result.stderr.decode().strip()


def config():
    """Vary one condition per invocation. Each starts with fresh reference documents."""
    reasons = ['schemaVersion','duplicate key','missing domain','trust reference','collision',
               'population','nonparticipant','byte range','capacity','interval','deadline','overlap']
    invoke('validate',run/'R')
    print('CONFIG-0001.01 PASS')
    for i, reason in enumerate(reasons,2):
        docs = inputs()
        deployment, workload, scenario = docs.values()
        owners = {o['key']:o for o in deployment['owners']}
        match i:
            case 2: deployment['schemaVersion'] = 99
            case 4: del owners['J1']['bindings']['AU']
            case 5: owners['B1']['trust'] = 'missing-01'
            case 6:
                owners['B2']['bindings']['AU']['host'] = owners['B1']['mesh']
            case 7:
                deployment['owners'].pop()
                for o in deployment['owners']:
                    if o['gateways']:
                        o['gateways'].remove('B3')
            case 8: workload['edges'][0]['destination'] = 'C'
            case 9: workload['minBytes'] = workload['maxBytes'] = -1
            case 10: workload['outstanding'] = deployment['capacity']+1
            case 11: workload['intervalMs'] = 0
            case 12: workload['deadlineMs'] = -1
            case 13:
                scenario['faults'].append(dict(category='BRIDGE',target='B2',domain='',startSeconds=5,durationSeconds=1))
        directory = run/str(i)
        write(directory,docs)
        if i==3:
            f = directory/'workload.json'
            f.write_text('{"id":"reference",'+f.read_text()[1:])
        diagnostic = invoke('render',directory,run/'forbidden',reason=reason)
        print(f'CONFIG-0001.{i:02} PASS', diagnostic)
    invoke('validate',run/'R')
    invoke('launch',run/'R',reason='offline only')
    # Additional controls protect cross-plane isolation and canonical interaction IDs.
    for label, reason in [('mesh','network address'), ('peer','interaction ownership'),
                          ('type','invalid document'), ('fault','fault target')]:
        docs = inputs()
        if label=='mesh':
            docs['deployment']['owners'][0]['mesh']='172.29.0.11'
        elif label=='peer':
            docs['workload']['edges'].pop(3)
            docs['workload']['edges'][0]['destination']='J3'
        elif label=='type':
            docs['scenario']['id']=42
        else:
            docs['scenario']['faults'].append(dict(category='DISCONNECT',target='mesh',
                                                   domain='',startSeconds=20,durationSeconds=5))
        write(run/label,docs)
        invoke('render',run/label,run/'forbidden',reason=reason)


def deploy(name, small):
    """Compare independently computed bindings with both raw and normalised files."""
    folder = run/name
    out = run/(name+'-output')
    invoke('render',folder,out)
    invoke('check',folder,out)
    assert all(SENTINEL not in p.read_bytes() for p in out.iterdir())
    compose = out/'compose.json'
    normalized = subprocess.run(['docker','compose','-f',compose,'config','--format','json'],
                                timeout=20,capture_output=True,check=True)
    assert SENTINEL not in normalized.stdout+normalized.stderr
    model = json.loads(normalized.stdout)
    manifest = json.loads((out/'manifest.json').read_bytes())
    assert manifest['offlineOnly'] and not manifest['publishedPorts']
    assert set(model['networks'])=={'mesh','management'}
    for plane, subnet in [('mesh',28),('management',29)]:
        network = model['networks'][plane]
        assert network['internal'] and network['driver']=='bridge'
        assert network['ipam']['config']==[dict(subnet=f'172.{subnet}.0.0/24',gateway=f'172.{subnet}.0.1')]
    assert manifest['routes']==['172.28.0.0/24','172.29.0.0/24']
    expected = {f'j{i}':10+i for i in range(1,3 if small else 9)}
    expected.update(p1=19,p2=20,b1=21,b2=22,b3=23)
    assert model['services'].keys()==expected.keys()
    counts = [0,0,0]
    for key, last in expected.items():
        service = model['services'][key]
        assert not service.get('ports') and service['restart']=='no'
        assert len(service['volumes'])==8 and all(m['read_only'] and 'docker.sock' not in m['source']
                                                   for m in service['volumes'])
        mesh, control = f'172.28.0.{last}', f'172.29.0.{last}'
        assert service['networks']==dict(mesh=dict(aliases=[key+'-mesh'],ipv4_address=mesh),
                                          management=dict(aliases=[key+'-control'],ipv4_address=control))
        config = json.loads((out/(key+'.json')).read_bytes())
        assert config['management']==dict(bind=control,port=9443)
        for i, d in enumerate(['AU','AZ','LG','MT','CF','RM'],1):
            ep = config['domains'][d]
            counts[0] += 1
            assert ep['bind']==mesh
            assert any(Path(m['source']).name==key.upper()+'-'+d and m['target']=='/credentials/'+d
                       for m in service['volumes'])
            if key.startswith('p'):
                order = [22,21,23] if key=='p1' else [23,21,22]
                assert ep['gateways']==[f'wss://172.28.0.{ip}:{13000+i}' for ip in order]
            else:
                assert ep['routers']==[f'172.28.0.{ip}:{12000+i}' for ip in [21,22,23]]
            for j, kind in enumerate(['repeater','gateway'],1):
                if kind in ep:
                    counts[j] += 1
                    assert key.startswith('b') and ep[kind]['host']==mesh and ep[kind]['port']==11000+j*1000+i
    assert counts==[42 if small else 78,18,18]
    if not small:
        reversed_docs = inputs()
        reversed_docs['deployment']['owners'].reverse()
        reversed_docs['workload']['edges'].reverse()
        write(run/'reverse', reversed_docs)
        invoke('render',run/'reverse',run/'reverse-output')
        assert inventory(out)==inventory(run/'reverse-output')
    print('DEPLOY-0001.0'+('2' if small else '1'),'PASS',len(expected),*counts)
    return out


if __name__=='__main__':
    if not __debug__:
        sys.exit('Assertions are required')
    bed, run, vectors = map(Path, sys.argv[1:])
    target = bed/'paradeigma-mesh-conductor/target'
    cp = str(target/'classes')+':'+(target/'runtime.txt').read_text().strip()
    command = ['java','-cp',cp,'net.fhirfactory.harmonia.paradeigma.mesh.conductor.Conductor']
    run.mkdir()
    (run/'credentials').mkdir()
    (run/'credentials/B1-AU').write_bytes(SENTINEL)
    with vectors.open() as f:
        mapped = {r['subject']:(r['source'],r['destination']) for r in csv.DictReader(f)
                  if r['scenario']=='N' and r['case']=='PARADEIGMA-TRAFFIC-0001'}
    docs = inputs()
    edges = docs['workload']['edges']
    assert len(edges)==len(mapped)==1620
    assert mapped=={e['subject']:(e['source']+'.'+e['domain'],e['destination']+'.'+e['domain']) for e in edges}
    write(run/'R',docs)
    write(run/'R-small',inputs(True))
    config()
    out = deploy('R',False)
    deploy('R-small',True)
    edited = out/'b1.json'
    original = edited.read_bytes()
    assert original.count(b'9443')==1
    edited.write_bytes(original.replace(b'9443',b'9444'))
    invoke('check',run/'R',out,reason='drift')
    edited.write_bytes(original)
    invoke('check',run/'R',out)
    print('DEPLOY-0001.03 PASS rejected port drift')
    print('DEPLOY-0001.04 PASS no sentinel disclosure')
    print('DEPLOY-0001.05 PASS static two-plane bindings')
