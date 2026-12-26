# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Generate an isolated fixture overlay from the unchanged Corrective 01 drivers."""
from pathlib import Path
import subprocess, tempfile, os, sys
import live, bridge_live

out = Path(__file__).resolve().parent
base = Path(bridge_live.__file__).read_text()
fixture = next((live.bridge.parent/'src/test').rglob('BridgeFixture.java')).read_text()

def insert(text, marker, extra):
    assert text.count(marker)==1, marker
    return text.replace(marker, extra + marker)

fixture = insert(fixture, '    public static void main', '''
    // Read only fixture-owned objects. No production accessors or transport changes.
    static Object field(Object owner, String name) throws Exception {
        var f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(owner);
    }
''')
fixture = insert(fixture, '                var gateway =', '''
                if (parts[0].equals("sample") || parts[0].equals("announce")
                        || parts[0].equals("probe") || parts[0].equals("router")) {
                    var result = new java.util.StringJoiner(";");
                    for (Domain d : Domain.values()) {
                        var e = (net.fhirfactory.harmonia.mechane.mesh.node.MeshNodeEndpoint)
                                ((Map<?,?>)field(resources,"endpoints")).get(d);
                        var r = (MeshRepeater)((Map<?,?>)field(resources,"routers")).get(d);
                        var ch = (org.jgroups.JChannel)field(field(e,"channel"),"channel");
                        if (parts[0].equals("announce")) e.announce();
                        if (parts[0].equals("router") && d.ordinal()==0) {
                            if (parts[1].equals("off")) r.stop(); else r.start();
                        }
                        if (parts[0].equals("probe")) {
                            try {
                                result.add(d+"="+e.heartbeat(Topic.fromCanonicalName(parts[1+d.ordinal()])).status());
                            } catch (RuntimeException ex) { result.add(d+"="+ex.getClass().getSimpleName()); }
                        } else result.add(d+"|"+ch.getAddress()+"|"+ch.getView()+"|"+e.connections()
                                 +"|"+r.clients()+"|"+e.getComponentInstance().getCanonicalName());
                    }
                    System.out.println("@"+result);
                    continue;
                }
''')
base = insert(base, '    children[name] = p', '')
base = base.replace('stdin=asyncio.subprocess.PIPE, stdout=', 'stderr=open(logdir/f"{name}-{len(starts)}.log","xb"), stdin=asyncio.subprocess.PIPE, stdout=')
base = insert(base, '    children[name] = p','    starts.append(p.pid)\n    print(time.time(), name, p.pid, "log", len(starts)-1)\n')
base = insert(base, 'async def more', '''
async def sample(tag, names=("b0","b1","b2"), cmd="sample"):
    replies = await asyncio.gather(*(ask(n,cmd) for n in names))
    for n,v in zip(names,replies):
        print(time.time(),tag,n,children[n].pid,v)
    return [[row.split("|") for row in v.split(";")] for v in replies]

async def assess(tag):
    rows = await sample(tag+"-announce",cmd="announce")
    await asyncio.sleep(1)
    for source,dest in [(0,1),(1,0),(2,0),(0,2)]:
        cmd="probe "+" ".join(r[-1] for r in rows[dest])
        print(time.time(),tag,"probe",source,dest,await ask("b"+str(source),cmd))
    await sample(tag+"-after")

async def active(e,target):
    for i in range(45):
        try:
            reply = await e.rmi(target,OP,OP,DATA,1)
            print(time.time(),"active",i,reply==DATA)
        except Exception as ex:
            print(time.time(),"active",i,type(ex).__name__)
        await asyncio.sleep(.65)

''')
base = insert(base,'    await stop("b0", True)\n    await until', '    await sample("baseline")\n')
base = insert(base,'    for name in ("b0", "b2", "b1"):', '''
    await sample("return1")
    for i in range(6):
        await asyncio.sleep(5)
        await sample(f"return1-{i}")
    await assess("return1")
    await stop("b0", True)
    await sample("survivors",("b1","b2"))
    task = asyncio.create_task(active(e,target))
    await launch("b0")
    await sample("return2")
    await task
    await assess("return2")
    await sample("router-down",("b0",),"router off")
    await asyncio.sleep(3)
    await sample("interrupted")
    await sample("router-up",("b0",),"router on")
    await asyncio.sleep(5)
    await assess("router-restored")
''')
base = insert(base, '    live.credentials(True)\n' if False else '        for i in range(6):\n            (root/', '''
        for identity in ["b0","b1","b2","a","group","py"]:
            print(identity, subprocess.check_output(["openssl","x509","-in",root/(identity+".pem"),
                "-noout","-subject","-fingerprint","-sha256"],text=True).strip())
''')
logdir = out/sys.argv[1]
logdir.mkdir()
starts=[]
import time
with tempfile.TemporaryDirectory(dir=out) as tmp:
    src = Path(tmp)/'BridgeFixture.java'
    src.write_text(fixture)
    subprocess.run(['javac','-proc:none','-cp',live.classpath,'-d',tmp,src],check=True,timeout=25)
    live.classpath=tmp+os.pathsep+live.classpath
    exec(compile(base,'overlay','exec'))
