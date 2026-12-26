# CD-17 operational evidence

Read the [investigation](../Investigation-MechaneMesh-AuthenticationRecovery-02.md)
for the scope and interpretation of these observations. All experiments
ran from the repository root against the existing Java 21 test outputs and
Maven live classpath. No reactor rebuild or dependency change. The inventory
records files present during the investigation, without claiming historical
source-to-binary correspondence.

- run1.txt records the loopback permission error. No Bridge started.
- initial.py was the overlay used for runs 1 and 2. Run 2 timed out at a
  composite direct Heartbeat probe. Preserve that trace. Use run.py for
  the revised experiment.
- Each launch line gives Unix seconds, fixture name, PID and log index.
  For example, b0 with log index 4 emits stderr to b0-4.log. Java logs
  use Australia/Sydney local time. The separate log files preserve the
  original severity, source and ordering within each JVM.
- The view summaries record the timestamp of the last sampled Bridge.
  AGREE requires the same view identifier and ordered members plus exactly
  the expected sampled addresses. During joining and before2 only survivors
  are sampled. DIFF can therefore include agreement on a view still containing
  a retired or newly joined b0. Read the member lists before interpreting.
  Link and client counts follow in sample order. Single-Bridge router
  commands appear only in the raw transcript.
- Route probes compare all six native destination addresses with the
  contemporaneously observed members. True indicates six exact matches.
  The driver prints these observations, so its exit status alone cannot
  establish success. Check each line, crossing identity and active call.

## Reproduction

Linux loopback, CPython 3.12, websockets 10.4, cbor2 5.6.5, OpenSSL,
Java and javac 21. The run used the existing cbor2 installation at
/tmp/correct01-python. Use the equivalent pinned environment if that
temporary location has expired. Use a fresh output name for each run.
Allow loopback and adequate resources for four concurrent JVMs. Do not
run with Python assertions disabled.

```sh
E=docs/scratchpad/Mechane-Mesh-Corrective-02-evidence
P=mechane/mechane-mesh/mechane-mesh-node-python
export PYTHONPATH="$P/src/main/python:$P/src/test/python:/tmp/correct01-python"
export PYTHONDONTWRITEBYTECODE=1
ulimit -c 0
set -C
timeout -k 8 330 python3 -u "$E/run.py" repeat > "$E/repeat.txt" 2>&1
timeout 10 python3 "$E/views.py" repeat > "$E/repeat-views.txt"
```

The first two runs used the same outer limit and initial.py. Inner driver
bounds include 110 s for fixture readiness, 10 s for an ordinary control
command and 100 s for discovery. Test material is generated in a temporary
directory for one run only. No persistence of private keys, admission files
or passwords is required. Diagnostic reads use private fixture and routing
fields and are specific to the recorded build.

Run `timeout 10 python3 "$E/check.py" repeat` after generating the view
summary. The archived run3 driver exited 0. The additional checker exited
1 for the missing LOGGING route at the second return. Its later observations
do not erase this failure. The archived run2 driver exited 1 on its inner
command timeout and never reached the second restart. No outer timeout fired.
