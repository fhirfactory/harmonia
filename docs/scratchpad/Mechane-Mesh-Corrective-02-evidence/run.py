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
                            var routes = field(e,"controller");
                            var lookup = routes.getClass().getDeclaredMethod("nativeDestination",Topic.class);
                            lookup.setAccessible(true);
                            result.add(d+"="+lookup.invoke(routes,Topic.fromCanonicalName(parts[1+d.ordinal()])));
                        } else result.add(d+"|"+ch.getAddress()+"|"+ch.getView()+"|"+e.connections()
                                 +"|"+r.clients()+"|"+e.getComponentInstance().getCanonicalName());
                    }
                    System.out.println("@"+result);
                    continue;
                }
''')

base = base.replace('stdin=asyncio.subprocess.PIPE, stdout=', 'stderr=open(logdir/f"{name}-{len(starts)}.log","xb"), stdin=asyncio.subprocess.PIPE, stdout=')
base = insert(base, '    children[name] = p','    starts.append(p.pid)\n    print(time.time(), name, p.pid, "log", len(starts)-1)\n')
base = insert(base, 'async def more', '''
async def sample(tag, names=("b0","b1","b2"), cmd="sample"):
    replies = await asyncio.gather(*(ask(n,cmd) for n in names))
    for n,v in zip(names,replies):
        print(time.time(),tag,n,children[n].pid,v)
    return [[row.split("|",2)[:2]+row.split("|",2)[2].rsplit("|",3) for row in v.split(";")] for v in replies]

async def returning():
    pending=asyncio.create_task(launch("b0"))
    while not pending.done():
        await sample("joining",("b1","b2"))
        await asyncio.wait([pending],timeout=3)
    await pending

async def assess(tag):
    rows = await sample(tag+"-announce",cmd="announce")
    await asyncio.sleep(1)
    for source,dest in [(0,1),(1,0),(2,0),(0,2)]:
        cmd="probe "+" ".join(r[-1] for r in rows[dest])
        response = await ask("b"+str(source),cmd)
        expected = ";".join(r[0]+"="+r[1] for r in rows[dest])
        print(time.time(),tag,"probe",source,dest,response,response==expected)
    await sample(tag+"-after")

async def check_path(plant,e,endpoints,root,target):
    await plant.close()
    await asyncio.wait_for(plant.start(),15)
    print("reconnect b0",children["b0"].pid,[x.address == x.urls[0] for x in endpoints])
    await discover(e)
    print("crossing",e.crossing)
    print("RMI through return",await e.rmi(target,OP,OP,DATA)==DATA)
    await ask("a","heartbeat","VALID")
    print("heartbeat through return VALID")
    globals()["recheck"]=True
    await negatives(root,plant,e,target)

async def active(e,target):
    for i in range(88):
        if i%8==0: await ask("a","resolve")
        try:
            reply = await e.rmi(target,OP,OP,DATA,1)
            print(time.time(),"active",i,reply==DATA)
        except Exception as ex:
            print(time.time(),"active",i,type(ex).__name__)
        await asyncio.sleep(.65)

''')
base = base.replace('    await launch("b0")\n    await asyncio.sleep(2)', '    await returning()\n    await asyncio.sleep(2)')
# Keep original negatives. Also run the invalid-claim checks on the restarted gateway.
base = insert(base,'    for name in ("wrong",', '    if globals().get("recheck"): url=e.urls[0]\n')
base = insert(base,'    ad = e.parcel(', '    url=e.urls[2]\n')
base = insert(base,'    original = (root/"seen-NOTIFICATION")', '    if globals().get("recheck"): url=e.urls[0]\n')
base = insert(base,'    await stop("b0", True)\n    await until', '    await sample("baseline")\n')
base = insert(base,'    for name in ("b0", "b2", "b1"):', '''
    await sample("return1")
    for i in range(6):
        await asyncio.sleep(5)
        await sample(f"return1-{i}")
    await assess("return1")
    # Only restart the Python client after the original non-preemption check.
    await check_path(plant,e,endpoints,root,target)
    await stop("b0", True)
    await until(lambda: all(x.address == x.urls[1] for x in endpoints))
    await discover(e)
    await sample("survivors",("b1","b2"))
    task = asyncio.create_task(active(e,target))
    # Hold the second restart until the surviving pair has installed a view without b0.
    for i in range(24):
        views=await sample("before2",("b1","b2"))
        if all(x[2]==y[2] and ("(3)" if j==5 else "(2)") in x[2]
               for j,(x,y) in enumerate(zip(*views))): break
        await asyncio.sleep(2)
    await returning()
    await sample("return2")
    await task
    await asyncio.sleep(3)
    await assess("return2")
    await sample("router-down",("b0",),"router off")
    await asyncio.sleep(3)
    await sample("interrupted")
    await sample("router-up",("b0",),"router on")
    await asyncio.sleep(5)
    await assess("router-restored")
    await check_path(plant,e,endpoints,root,target)
''')
base = insert(base, '        for i in range(6):\n            (root/', '''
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
