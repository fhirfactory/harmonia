# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Offline DR-4 review checks. No production settings or clocks are changed."""

import csv
import json
import re
import sys
from collections import Counter, defaultdict
from pathlib import Path
from types import SimpleNamespace
from xml.etree import ElementTree as ET

ROOT = Path(__file__).resolve().parent
HCRL = ROOT.parents[4] / 'review/1.1.46/hcrl-1.1.46-001.pending.md'
CONFIG = ROOT / 'configuration'
IMMEDIATE = {'kleio-satellite.mandatoryDelay', 'kleio-satellite.highDelay'}


def require(condition, explanation):
    """Reject inconsistent candidates, including when Python optimisation is enabled."""
    if not condition:
        raise ValueError(explanation)


def load():
    """Read explicit defaults and preserve each parameter's owner and unit."""
    with (ROOT / 'catalogue.csv').open(encoding='utf-8', newline='') as stream:
        rows = list(csv.DictReader(stream))
    values = {}
    for row in rows:
        key = row['owner'] + '.' + row['parameter']
        require(key not in values and re.fullmatch(r'[a-z-]+\.[a-zA-Z]+', key), key)
        require(row['unit'] in ('ms', 'count', 'factor', 'MiB'), key)
        require(re.fullmatch('0|[1-9][0-9]*', row['value']), key)
        require(row['responsibility_and_effect'].strip(), key)
        require(row['basis'] in ('E', 'F') or re.fullmatch(r'4\.([3-9]|1[0-35])', row['basis']), key)
        values[key] = int(row['value'])
    return rows, values


def decisions(rows):
    """Compare ordered numerical tables in the reviewed section to their catalogue rows."""
    text = HCRL.read_text(encoding='utf-8')
    for section in range(3, 14):
        header = 'disposition · DR-4 §4.' + str(section) + ' ·'
        part = text.split(header, 1)[1].split('**Solution Architect disposition', 1)[0]
        expected = []
        for line in part.splitlines():
            if not line.startswith('| '):
                continue
            value = line.split('|')[2].strip().replace(',', '').split('–')[-1]
            if value[0].isdigit():
                unit = 'ms' if section <= 10 or value.endswith(' ms') else (
                    'MiB' if value.endswith(' MiB') else 'factor' if 'multiplier' in line else 'count')
                expected.append((int(value.split()[0]), unit))
        actual = [(int(r['value']), r['unit']) for r in rows if r['basis'] == '4.' + str(section)]
        require(expected and expected == actual, header)
    require('frame body maximum 8 MiB' in text, '§4.15')
    require([(r['value'], r['unit']) for r in rows if r['basis'] == '4.15'] == [('8', 'MiB')], 'frame')


def render(rows):
    """Project release defaults as module XML and compatible property fragments."""
    roots = {}
    properties = defaultdict(dict)
    files = {}
    for row in rows:
        owner = row['owner']
        root = roots.setdefault(owner, ET.Element('temporal-defaults', module=owner,
                                                 revision='001', standing='review'))
        ET.SubElement(root, 'parameter', name=row['parameter'], unit=row['unit'],
                      value=row['value'], basis=row['basis'])
        for alias in row['existing_properties'].split():
            module, prop = alias.split(':')
            value = int(row['value'])
            require(prop not in properties[module], 'duplicate property ' + prop)
            if prop.endswith('Seconds'):
                require(row['unit'] == 'ms' and value % 1000 == 0, prop)
                value //= 1000
            if prop.endswith('Millis'):
                require(row['unit'] == 'ms', prop)
            properties[module][prop] = value
    for owner, root in roots.items():
        ET.indent(root)
        files[owner + '-temporal-startup.xml'] = ET.tostring(root, encoding='unicode') + '\n'
    for module, props in properties.items():
        files[module + '.properties'] = '# Pending DR-4 defaults only. Merge by key after authorisation.\n' + ''.join(
            f'{k}={v}\n' for k, v in sorted(props.items()))
    seconds = {}
    for row in rows:
        if row['owner'] in ('kybernetes-agent', 'kybernetes-central') and row['unit'] == 'ms':
            key = row['owner'] + '.' + row['parameter']
            seconds[key] = int(row['value']) / 1000
            require(round(seconds[key]*1000) == int(row['value']), key)
    files['python-participation-seconds.json'] = json.dumps(seconds, indent=2, sort_keys=True) + '\n'
    return files


def projections(files, emit):
    """Emit only with explicit local option. Default operation verifies without writes."""
    if emit:
        for name, body in files.items():
            (CONFIG / name).write_text(body, encoding='utf-8')
    require({p.name for p in CONFIG.iterdir()} == set(files), 'configuration inventory')
    for name, body in files.items():
        actual = (CONFIG / name).read_text(encoding='utf-8')
        require(actual == body, 'configuration drift ' + name)
        if name.endswith('.xml'):
            ET.fromstring(actual)


def deployment_keys(files):
    """Check existing native timing and capacity names without adopting deployed values."""
    for owner, path in [('echo-central', 'echo/echo-central'), ('kybernetes-agent', 'kybernetes/agent'),
                        ('kybernetes-central', 'kybernetes/central')]:
        example = ROOT.parents[6] / 'deployment' / (path + '.properties.example')
        keys = {line.partition('=')[0].strip() for line in example.read_text().splitlines()
                if '=' in line and not line.startswith('#')}
        selected = {key for key in keys if key.lower().endswith(
            ('seconds', 'millis', 'capacity', 'batchsize', 'writers'))}
        mapped = {line.partition('=')[0] for line in files[owner + '.properties'].splitlines() if '=' in line}
        require(mapped == selected, owner + str(mapped ^ selected))


def check(values):
    """Test compatibility of the proposed profile, including stricter design headroom."""
    groups = defaultdict(dict)
    for key, number in values.items():
        module, parameter = key.split('.')
        require(type(number) is int and 0 <= number <= 2147483647, key)
        require((number == 0) == (key in IMMEDIATE), key)
        groups[module][parameter] = number

    def group(name):
        return SimpleNamespace(**groups[name])

    s, db = group('solution'), group('database')
    t, u = group('themis-central'), group('themis-satellite')
    c, a = group('kybernetes-central'), group('kybernetes-agent')
    k, q, w = group('kleio-agent'), group('kleio-satellite'), group('kleio-transport')
    h, p = group('kleio-central'), group('kleio-persistence')
    e, l = group('echo-central'), group('echo-satellite')
    tests = {}

    def rule(name, valid):
        require(valid, name)
        tests[name] = True

    rule('Themis timing', 100 <= t.heartbeat <= 300000 and max(t.heartbeat, u.poll) < u.disconnected
         and u.heartbeatAge <= u.disconnected and u.revocationAge <= u.disconnected)
    rule('Themis publication and refresh',
         t.heartbeat + t.publication + s.scheduling + u.futureSkew < u.heartbeatAge
         and u.poll + u.refresh + s.scheduling + u.futureSkew < u.disconnected)
    rule('passport and management', t.discoveryPoll < t.management <= 30000
         and t.management < u.renewLead < e.viewerPassport <= min(t.passportLife, 3600000)
         and t.passportLife <= 31536000000 and t.deploymentSkew < t.deploymentAge)
    rule('journal', t.journalLock < min(t.journalAppend, t.journalReplay) and t.importAttempt <= k.submission)
    rule('registration', a.heartbeat + a.heartbeatSend + c.skew + s.scheduling < c.registration
         and max(c.authority, c.grant, c.probeLife) <= c.registration)
    rule('grant ceilings', c.grant <= min(a.grantCeiling, c.authority, a.observationLife, a.readinessAge))
    grant_margin = c.grant - (a.poll + a.renewal + c.skew + s.scheduling)
    rule('renewal headroom on full grant', grant_margin > 0)
    rule('control interaction', a.handshake <= a.connect and a.controlIdle <= a.controlBody
         and a.connect + a.controlExchange + c.controlStore + a.controlBody <= a.interaction)
    rule('control failover', a.endpoints * a.interaction + a.settle <= min(
        a.renewal, a.heartbeatSend, a.observationSend, a.register, c.haltDelivery))
    rule('authority evidence', c.confirmationWait <= c.haltDelivery and c.clearance < c.authority
         and c.notify + c.reconcile + c.skew + s.scheduling < a.centralNoticeAge)
    rule('observation bounds', a.observe < a.observationLife <= min(2*a.heartbeat, c.observationCeiling)
         and c.observationCeiling <= 4*c.registration)
    observation_margin = a.observationLife - (a.observe + a.observationSend + c.skew + s.scheduling)
    rule('observation refresh headroom', observation_margin > 0)
    rule('exceptional validity', c.exceptionalRecheck < c.exceptionalAge <= c.serviceAge
         and c.servicePoll + c.serviceProbe + s.clockError + s.scheduling < c.exceptionalAge)
    rule('refresh and startup', c.reconcile < min(c.authority, c.grant, c.probeLife)
         and c.startupGrace <= s.startup and c.httpStop <= s.stopAdmission)
    rule('HA parallelism', c.probeWorkers >= 2 and c.probeOutstanding == 1
         and c.probeAcquire + c.probeSql + c.probeCleanup <= c.memberProbe
         and c.memberProbe + c.probeCollect <= c.probeCycle)
    rule('HA sample headroom', c.probeInterval < c.probeLife // 2
         and c.probeCycle + c.probeInterval + c.probeCadenceSlip + s.clockError < c.probeLife)
    rule('Kleio pipeline', k.prepare + q.lowDelay + w.transfer + h.admission + h.validate
         + p.overall + w.receipt <= k.submission)
    rule('Satellite', q.batch <= q.queue and q.mediumDelay <= q.lowDelay < k.submission
         and q.shutdown <= min(k.submission, s.drain) and q.idlePoll < q.shutdown)
    rule('transport', w.open + w.frameIdle + w.dispose <= w.transfer
         and w.frame <= q.queueBytes and w.bufferedFrames >= 1)
    rule('persistence', p.acquire + p.transaction + p.commit + p.cleanup <= p.overall
         and p.lock <= p.statement <= p.transaction and p.replication <= p.commit)
    rule('retry bounds', k.retryInitial <= k.retryCap and k.cycleInitial <= k.cycleCap
         and k.attempts <= 100 and k.retryCycle <= k.escalation
         and k.perAssertion == 1 and k.recoveryJitter <= k.cycleInitial)
    retry_time, delay = 0, k.retryInitial
    for _ in range(k.attempts):
        retry_time += delay + k.retryJitter + k.submission
        delay = min(k.retryCap, delay*k.retryFactor)
    rule('retry fit', retry_time <= k.retryCycle)
    rule('Central reservations', h.liveReserve + h.retryReserve + h.optionalCap <= h.active
         and h.active <= h.connections and h.fairWait + h.retrySignal <= h.admission)
    rule('Central memory', w.frame*w.bufferedFrames <= w.streamWindow
         and h.streams*w.streamWindow + h.overhead <= h.ingressMemory
         and h.queuedContent + h.overhead <= h.queueMemory
         and h.active*h.bufferPerWorker <= h.executionMemory
         and h.ingressMemory + h.queueMemory + h.executionMemory <= h.workingSet)
    rule('Echo', e.batch <= e.queue <= 65536 and e.writers <= min(32, db.pool)
         and e.retry <= 300000 and e.acceptance <= l.ackAttempt < l.supervision
         and l.retry <= l.supervision and e.range <= 31622400000)
    rule('shutdown', s.stopAdmission + s.drain + s.workerStop + s.deregister
         + s.resourceClose + s.shutdownReserve <= s.terminate
         and max(l.shutdown, e.persistenceGrace) <= s.drain and e.httpClose <= s.workerStop)
    rule('stages', s.resolve + s.secure <= s.connect and s.processing <= s.firstResponse
         and s.idle <= s.body and s.admission + s.connect + s.send + max(
             s.ack, s.firstResponse + s.body) + s.settle <= s.request and s.sessionIdle <= s.sessionLife)
    rule('general persistence', db.lock <= db.statement <= db.transaction
         and db.acquire + db.transaction + db.commit + db.cleanup <= db.total <= s.request)
    rule('general recovery', s.rejoin + s.failover + s.readiness <= s.recover <= s.startup
         and s.reassess < s.recover and s.reconcileCount*s.reconcileAttempt
         + (s.reconcileCount-1)*s.reconcileEvery <= s.reconcileWindow <= s.escalate)
    rule('general retries', s.retryDelay <= s.retryCap and (s.retryCount+1)*s.request
         + s.retryCount*(s.retryCap+s.retryJitter) <= s.retryHorizon)
    m, b, n = group('pylai'), group('petasos'), group('ponos')
    rule('protocol', m.mllpConnect + m.mllpIo + m.mllpAck + s.settle <= m.mllpTotal
         and m.mllpIo < m.mllpIdle and b.publish <= m.mllpAck)
    rule('work ownership', b.redeliveryCount*(b.redelivery + b.consumerAck) <= b.redeliveryWindow
         and n.supervision + n.renew < n.lease <= n.execution
         and group('hestia').durable >= db.total)
    rule('nested stages', s.poolWait <= s.admission and s.accept + s.processing <= min(s.firstResponse, s.ack)
         and s.batchResidence + s.flush <= s.request and s.flush <= s.send and db.replication <= db.commit)
    rule('mesh supervision', s.meshInterval < s.meshSuspicion and s.meshJoin <= s.rejoin
         and c.servicePoll <= c.exceptionalRecheck)
    rule('worker bounds', l.synchronous + l.asynchronous <= 65536 and l.sendWorkers <= l.synchronous
         and e.viewerWorkers <= e.viewerQueue and c.httpWorkers <= c.httpQueue)
    rule('recovery', c.stability <= s.recover and e.viewerRecovery <= s.recover
         and max(t.snapshot, t.journalReplay) <= s.startup and t.importAttempt <= t.journalReplay)
    rule('specialised deadlines', h.lookup + h.accessHistory <= s.request and h.backlogCheck <= k.escalation
         and max(m.rest, group('agora').operation, e.retrieval) <= s.request)
    return len(tests), grant_margin, observation_margin, retry_time


def examples(values):
    """Exercise boundary arithmetic without simulating deployed services."""
    get = values.__getitem__
    remaining = min(get('kybernetes-central.grant'), 700, 1200) - get('solution.clockError')
    require(0 < remaining < get('kybernetes-agent.renewal'), 'short authority requires earlier action')
    require(min(get('kybernetes-central.exceptionalAge'), 100, 0) == 0, 'expired support')
    payload = 300
    frame = get('kleio-transport.frame')
    frames = (payload + frame - 1) // frame
    require(payload > get('kleio-central.queuedContent') and frames > get('kleio-transport.bufferedFrames'),
            'large direct example')
    transfer = get('kleio-transport.transfer')
    opening = get('kleio-transport.open')
    print('Illustrative shortened validity', remaining, 'ms. Expired support leaves zero validity.')
    print(payload, 'MiB example,', frames, 'frames. Payload MiB/s for full transfer and after opening:',
          payload*1000/transfer, payload*1000/(transfer-opening))


def main():
    """Return failure on drift, violated constraints or a missed negative control."""
    require(sys.argv[1:] in ([], ['--emit']), 'usage: verify.py [--emit]')
    rows, values = load()
    decisions(rows)
    tests, grant, observation, retry = check(values)
    files = render(rows)
    deployment_keys(files)
    projections(files, bool(sys.argv[1:]))
    invalid = {
        'solution.connect': 0, 'themis-satellite.heartbeatAge': 8000,
        'kybernetes-agent.observationLife': 30000, 'kybernetes-agent.interaction': 4000,
        'kybernetes-central.grant': 3001, 'kybernetes-central.probeWorkers': 1,
        'kybernetes-central.probeInterval': 1500, 'kybernetes-central.exceptionalRecheck': 4000,
        'kleio-central.optionalCap': 9, 'kleio-central.ingressMemory': 256,
        'kleio-central.workingSet': 1024, 'kleio-persistence.transaction': 1251,
        'kleio-agent.attempts': 5, 'kleio-satellite.highDelay': 1,
        'solution.drain': 16000, 'echo-satellite.shutdown': 20000,
        'kleio-transport.frame': -1, 'themis-central.heartbeat': 2147483648,
        'kleio-central.queue': None, 'kleio-transport.streamWindow': 15,
        'solution.meshJoin': 11000, 'solution.reconcileWindow': 34000, 'database.replication': 1501,
        'kybernetes-central.controlStore': 76, 'kleio-central.fairWait': 151,
        'echo-satellite.asynchronous': 65536, 'solution.poolWait': '250',
    }
    for key, value in invalid.items():
        changed = values.copy()
        if value is None:
            del changed[key]
        else:
            changed[key] = value
        try:
            require(changed.keys() == values.keys(), 'missing parameter')
            check(changed)
        except ValueError:
            continue
        raise ValueError('missed negative case ' + key)
    examples(values)
    print('PASS', len(values), 'parameters,', len(files), 'projections,', tests, 'relationship groups,',
          len(invalid), 'rejected mutations')
    print('Origins', dict(Counter(r['basis'] for r in rows)))
    print('Nominal full-grant margin', grant, 'ms, observation margin', observation, 'ms')
    print('Maximum retry schedule', retry, 'ms excluding scheduling overhead')
    print('Offline consistency only. No live performance, parser adoption or distributed result asserted.')


if __name__ == '__main__':
    main()
