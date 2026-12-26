"""Verify the bounded return observations separately from the driver exit code."""
from pathlib import Path
import sys, re

root=Path(__file__).parent
name=sys.argv[1]
lines=(root/(name+".txt")).read_text().splitlines()
views=(root/(name+"-views.txt")).read_text().splitlines()
failures=[]
def require(condition,what):
    if not condition:
        failures.append(what)
        print("FAIL",what)
        return
    print("PASS",what)

starts=[s.split()[-1] for s in lines if s.startswith('START b0 ')]
for n,phase in enumerate(('return1','return2','router-restored')):
    index=min(n+1,2)
    pid=starts[index]
    final=[s for s in views if s.split()[1]==phase+'-after']
    require(len(final)==6 and all(s.split()[3]=='AGREE' for s in final),phase+' views')
    routes=[s for s in lines if ' '+phase+' probe ' in s]
    require(len(routes)==4 and all(s.endswith(' True') for s in routes),phase+' routes')
    if n==1: continue
    line=next(s for s in lines if ' '+phase+'-after b0 '+pid+' ' in s)
    crossing=line.rsplit('|',1)[1]
    begin=lines.index(line)
    end=lines.index('EXIT b0 '+pid+' -9')
    during=lines[begin:end]
    require('reconnect b0 '+pid+' '+str([True]*6) in during and any(
        s.startswith('crossing ') and crossing in s for s in during),pid+' crossing')
    require('RMI through return True' in during and 'heartbeat through return VALID' in during,
            pid+' RMI and heartbeat')
    require(any(s.startswith('PASS credential, role') for s in during),pid+' driver controls')
calls=[s for s in lines if re.match(r'^[0-9.]+ active ',s)]
require(len(calls)==88 and all(s.endswith(' True') for s in calls),'88 independent calls')
require(lines[-1].startswith('PASS bounded shutdown'),'final port check')
if failures: raise SystemExit(1)
