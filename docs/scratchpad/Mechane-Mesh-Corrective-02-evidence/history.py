"""Map the sequential fixture launches to logged JGroups UUIDs without treating order as proof."""
import csv
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parent.parent
domains = 'METRICS CONFIGURATION LOGGING AUTHORISATION AUDIT USER_SPACE_RMI'.split()
out = csv.writer(sys.stdout,lineterminator='\n')
out.writerow(['run','source_line','launch_line','inferred_fixture','inferred_pid',
              'inferred_domain','member','channel_uuid','reported_event_lines'])
for label,folder,filename in [('O','Increment-02','bridged'),('C','Corrective-01','bridge-final')]:
    source=root/f'Mechane-Mesh-{folder}-evidence'/f'{filename}.txt'
    lines=source.read_text().splitlines()
    rows=[]
    for line_no,line in enumerate(lines,1):
        if line.startswith('START '):
            if rows: assert not remaining
            _,fixture,pid=line.split()
            launch=line_no
            remaining=domains.copy() if fixture!='a' else domains[-1:]
        m=re.fullmatch(r'INFO: local_addr: ([a-f0-9-]+), name: (\S+)',line)
        if m:
            uuid,member=m.groups()
            events=[str(i) for i,record in enumerate(lines,1)
                    if record.startswith('WARNING: '+member+': ') and
                    ('too many JOIN' in record or 'failed to validate AuthHeader' in record)]
            rows.append((label,line_no,launch,fixture,pid,remaining.pop(0),member,uuid,' '.join(events)))
    assert not remaining and len(rows)==31 and len({r[7] for r in rows})==31
    out.writerows(rows)
