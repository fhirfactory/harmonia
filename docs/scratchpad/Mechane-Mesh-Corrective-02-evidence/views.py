"""Summarise actual top-level JGroups views, excluding MergeView subgroup history."""
from pathlib import Path
import re,sys
from collections import defaultdict

folder=Path(__file__).parent
name=sys.argv[1]
peer=re.search(r'name: (\S+)',(folder/name/'a-3.log').read_text())[1]
observations=defaultdict(dict)
for line in (folder/(name+'.txt')).read_text().splitlines():
    if ' METRICS|' not in line: continue
    t,phase,bridge,pid,data=line.split(' ',4)
    domains={}
    for record in data.split(';'):
        domain,member,rest=record.split('|',2)
        view,links,clients,instance=rest.rsplit('|',3)
        main=re.search(r'\[([^\]]+)\] \((\d+)\) \[([^\]]+)\]',view)
        members=main[3].split(', ')
        assert len(members)==int(main[2])
        domains[domain]=(member,main[1],members,links,clients)
    assert len(domains)==6
    observations[t,phase,bridge]=domains
print("epoch phase domain view-id ordered-members links clients")
group={}
for (t,phase,b),domains in observations.items():
    if b in group: group={}
    group[b]=domains
    if b!='b2': continue
    for d in domains:
        entries=[v[d] for v in group.values()]
        expected={v[0] for v in entries}
        if d=='USER_SPACE_RMI': expected.add(peer)
        agreed=all(v[1:3]==entries[0][1:3] and set(v[2])==expected for v in entries)
        print(t,phase,d,'AGREE' if agreed else 'DIFF',
              '/'.join(v[1]+':'+','.join(v[2]) for v in (entries[:1] if agreed else entries)),
              ','.join(v[3] for v in entries),','.join(v[4] for v in entries))
    group={}
