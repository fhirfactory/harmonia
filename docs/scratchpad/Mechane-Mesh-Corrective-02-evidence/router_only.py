# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Separate router interruption from JVM loss. Reuse run 3 fixture instrumentation."""
from pathlib import Path
src = Path(__file__).with_name("run.py").read_text()
# Keep baseline driver bytes intact. Run a separate bounded scenario at the fixture entry.
setup, execution = src.split("logdir = out/sys.argv[1]")
exec(compile(setup, "fixture_setup", "exec"))
fixture = fixture.replace("d.ordinal()==0", "d.ordinal()==2")
fixture = insert(fixture, '                        if (parts[0].equals("announce"))', '''
                        if (d.ordinal()==2) {
                            var tunnel = (org.jgroups.protocols.TUNNEL)field(field(e,"channel"),"transport");
                            System.err.printf("OBS %d %s %s %s links=%d clients=%d retry=%s missing=%s%n",
                                System.currentTimeMillis(),name,d,ch.getAddress(),e.connections(),
                                r.clients(),tunnel.isReconnectorTaskRunning(),tunnel.printReconnectList());
                        }
''')
base=insert(base, 'if __name__ == "__main__":', '''
async def isolated(root):
    try:
        for name in ("b0","b1","b2","a"):
            await launch(name)
        await asyncio.sleep(3)
        await assess("control")
        for duration in (3,48):
            tag="loss"+str(duration)
            await sample(tag+"-stop",("b0",),"router off")
            deadline=time.monotonic()+duration
            while time.monotonic()<deadline:
                await asyncio.sleep(min(4,deadline-time.monotonic()))
                await sample(tag+"-offline")
            await sample(tag+"-start",("b0",),"router on")
            for i in (1,4,10):
                await asyncio.sleep(i)
                await assess(tag+"-wait"+str(i))
        for name in ("a","b2","b1","b0"):
            await stop(name)
    finally:
        for p in children.values():
            if p.returncode is None:
                p.kill()
        await asyncio.wait_for(asyncio.gather(*(p.wait() for p in children.values())),8)

exercise=isolated
''')
exec(compile("logdir = out/sys.argv[1]"+execution,"fixture_run","exec"))
