# Corrective 05 verification

Run from the repository root with assertions enabled, loopback sockets available
and OpenSSL on PATH. The live fixtures allocate temporary ports, certificates
and test admission material. No production providers participate. Java 21,
Maven 3.8.7 and the [recorded Python environment](checks.txt) were used.
The local cbor2 installation was in /tmp/correct01-python. Substitute the
installed location for the pinned Python requirements if needed.

```bash
N=mechane/mechane-mesh/mechane-mesh-node
B=mechane/mechane-mesh/mechane-mesh-bridge
P=$N-python/src
C=calliope/src/main/java/net/fhirfactory/harmonia/model/configuration
F=mechane/mechane-foundation/src/main/java/net/fhirfactory/harmonia/mechane/foundation
D=docs/scratchpad/Mechane-Mesh-Corrective-04-evidence
export PYTHONDONTWRITEBYTECODE=1
export PYTHONPATH="$P/main/python:$P/test/python:/tmp/correct01-python"
timeout -k 5 150 mvn -o -B -pl :mechane-mesh-bridge,:mechane-moirai -am test
timeout 25 python3 -m unittest discover -v -s "$P/test/python"
timeout 25 python3 "$D/../Mechane-Mesh-Corrective-03-evidence/cbor_boundary.py"
timeout 35 python3 "$D/checks.py"
timeout 50 javadoc -quiet --release 21 -Xdoclint:all -Werror \
  -classpath "$(cat "$B/target/live-classpath.txt")" -d "$(mktemp -d)" \
  $(find "$N/src/main" "$B/src/main" -name '*.java') "$C"/Mesh*.java \
  "$F/services/MeshManagement.java" "$F/components/Workshop.java"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$P/test/python/live.py"
timeout -k 8 360 python3 -u "$P/test/python/bridge_live.py"
timeout -k 5 260 python3 "$D/lifecycle.py"
timeout -k 5 115 python3 "$D/replacement.py"
timeout -k 5 115 python3 "$D/cleanup.py"
```

## Evidence selection

- [Reactor](regression.txt), [Python](python.txt), [CBOR boundary](cbor-final.txt),
  [structural checks and source SHA-256](checks.txt), [JavaDoc](doclint.txt)
  and [exit codes](outcomes.txt) identify the verification scope. Quiet JavaDoc
  produces empty output on success. The Bridge module builds fixtures for
  separate live runs. Its tests are outside the Surefire count.
- [Native](native-final.txt) includes three ordinary restarts and the forced
  retired reader barrier. [Bridge](bridge.txt) exercises live Python and Java.
  SIGSTOP, SIGCONT and selected negative exits are driver-controlled failure stimuli.
  These two independent drivers overlapped on separate ports. The lifecycle,
  replacement and cleanup drivers ran in sequence after the native run.
- [Lifecycle](lifecycle-final.txt), [replacement](replacement-final.txt) and
  [cleanup](cleanup-final.txt) reuse 04 drivers against this build. Intentional
  failure paths can log Weld destruction errors. Check assertions and process
  exits alongside the warnings.
- [Sandbox](first.txt) recorded an environment failure during JGroups socket
  creation. The identical reactor command passed with local socket access
  ([first unrestricted build](reactor.txt)). [First Bridge](bridge-first.txt)
  reached conflict restoration, then hit **TIMEOUT** at the three-second
  receive in the negative fixture. It reused a withdrawn announcement.
  The driver cancelled the receive and cleaned up the child JVMs. A new
  claim per session lets that test reach its intended invalid frame.
- [Second build](second.txt) added deterministic Java cases.
  [Second Bridge](bridge-second.txt) **FAIL** at the new race assertion.
  Both test claims used the original participant source and a new target.
  The gateway rejected both. The fixture now constructs matching identities.
  [Third build](third.txt) and [third Bridge](bridge-third.txt) passed.
  [Initial Python](python-first.txt), [CBOR](cbor.txt), [native](native.txt)
  and [lifecycle](lifecycle.txt) preserve intermediate observations.
  Final checks include the subsequent changes to withdrawal ordering,
  proactive gateway release, Python submission and disconnect timing, and
  proof of successor ownership before renewal. No earlier failed run was
  relabelled or replaced.
