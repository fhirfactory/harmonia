# Corrective 06 verification guide

Run from the repository root with assertions enabled on Linux. The environment
used Maven 3.8.7 offline, OpenJDK 21.0.13, OpenSSL, Python 3.12.3, cbor2 5.6.5
and websockets 10.4. The Python path below includes the existing local cbor2
installation. The fixtures need local socket permission. They allocate temporary
test credentials and ports. No production provider or deployment is required.

```bash
M=mechane/mechane-mesh
N=$M/mechane-mesh-node
B=$M/mechane-mesh-bridge
P=$N-python/src
D=docs/scratchpad/Mechane-Mesh-Corrective-04-evidence
E=docs/scratchpad/Mechane-Mesh-Corrective-06-evidence
C=calliope/src/main/java/net/fhirfactory/harmonia/model
F=mechane/mechane-foundation/src/main/java/net/fhirfactory/harmonia/mechane/foundation
export PYTHONDONTWRITEBYTECODE=1
export PYTHONPATH="$P/main/python:$P/test/python:/tmp/correct01-python"
timeout -k 5 150 mvn -o -B -pl :mechane-mesh-bridge,:mechane-moirai -am test
timeout 25 python3 -m unittest discover -v -s "$P/test/python"
timeout 25 python3 "$D/../Mechane-Mesh-Corrective-03-evidence/cbor_boundary.py"
timeout 35 python3 "$D/checks.py"
timeout 25 python3 "$E/assurance.py"
timeout 50 javadoc -quiet --release 21 -Xdoclint:all -Werror \
  -classpath "$(cat "$B/target/live-classpath.txt")" -d "$(mktemp -d)" \
  $(find "$N/src/main" "$B/src/main" "$C/core/messaging/mesh" -name '*.java') \
  "$C"/configuration/Mesh*.java "$F/services/MeshManagement.java" "$F/components/Workshop.java"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$P/test/python/live.py"
timeout -k 8 360 python3 -u "$P/test/python/bridge_live.py"
timeout -k 5 260 python3 "$D/lifecycle.py"
timeout -k 5 115 python3 "$D/replacement.py"
timeout -k 5 115 python3 "$D/cleanup.py"
git diff --check
```

## Evidence selection

[Exit statuses](outcomes.txt) use the transcript stem and process exit code.
The final source corresponds to [checks-reviewed](checks-reviewed.txt) and
[assurance-reviewed](assurance-reviewed.txt). The latter lists selected Surefire
cases and checks component placement, Java file size, package documentation,
explicit imports and Python syntax. The former checks direct POM edges,
hierarchy, test totals and selected digests. These checks complement source
review. They cannot establish runtime isolation on their own.

- [Java](reactor-final.txt), [Python](python-reviewed.txt), [CBOR](cbor-final.txt)
  and [strict JavaDoc](doclint-final.txt) use the final source. Quiet JavaDoc
  emits no output on success. Weld destruction errors occur in deliberate
  failure cases. The Bridge live fixtures are separate from Surefire.
- [Native](native-verified.txt) and [Bridge](bridge-verified.txt) use independent
  JVMs. [Lifecycle](lifecycle-final.txt), [replacement](replacement.txt) and
  [interrupted cleanup](cleanup.txt) reuse 04 probes. Runs overlapped on
  independent ports. SIGSTOP, SIGCONT, SIGKILL and mismatched group admission
  are deliberate test stimuli. Ordered output across JVMs is approximate.
- The initial build and unsuffixed runs precede final changes to lifetime
  capture, classification, Python state protection and assertions. Keep the
  [initial Bridge observations](bridge.txt) separate. The [intermediate
  build](regression.txt) failed compilation when the nested recorder invoked
  an instance warning helper without its counter receiver. The corrected
  call uses the owning counter. The full affected reactor then passed.
- [Bridge launcher](bridge-final.txt) and [native launcher](native-final.txt)
  returned 127 before either driver started. A command variable had been
  overwritten with a completed session number. Distinct command and session
  keys corrected the harness. Use the **verified** transcripts above.
- Text transcripts retain warnings. Trailing whitespace and console colour
  escapes are removed for repository hygiene. All identifiers in fixture
  traces refer to synthetic test participants.

## Final source review

The live runs used [these source digests](checks-final.txt). Subsequent review
found that the new Python ineligible classification needed the existing warning
severity. The only subsequent Mesh edits added that warning selection in
instrumentation.py and an endpoint test in test_lifetime.py. The test feeds
a valid frame before assessment and checks warning severity, content exclusion,
distinct classification and zero dispatch. The [16-case rerun](python-reviewed.txt)
and [source checks](checks-reviewed.txt) cover that adjustment. The live
drivers were not repeated for the warning-only change. No transport logic changed.

Run `timeout 30 python3 "$E/hygiene.py"` from the original working tree for
[correspondence and whitespace checks](hygiene.txt). The first check compared
absolute documentation paths with repository-relative Git paths. The corrected
checker normalises its own path before comparing. It intentionally verifies
the original HEAD and index, so it will not certify a different snapshot.
