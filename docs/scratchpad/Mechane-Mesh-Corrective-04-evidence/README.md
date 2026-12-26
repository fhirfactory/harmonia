# Corrective 04 engineering evidence

Use the repository root, a Linux JVM with loopback networking, the pinned Python
dependencies and the [recorded environment](environment.txt). The observed
Python process found cbor2 in /tmp/correct01-python. Substitute the appropriate
installed location. Keep assertions enabled. The live drivers generate their
own temporary test credentials. Run them sequentially. No production services
or external networks are needed.

```sh
M=mechane/mechane-mesh
P=$M/mechane-mesh-node-python
E=docs/scratchpad/Mechane-Mesh-Corrective-04-evidence
F=mechane/mechane-foundation/src/main/java/net/fhirfactory/harmonia/mechane/foundation
C=calliope/src/main/java/net/fhirfactory/harmonia/model/configuration
export PYTHONDONTWRITEBYTECODE=1
export PYTHONPATH="$P/src/main/python:$P/src/test/python:/tmp/correct01-python"
timeout -k 5 150 mvn -o -B -pl :mechane-mesh-bridge,:mechane-moirai -am test
timeout 25 python3 -m unittest discover -v -s "$P/src/test/python"
timeout 25 python3 "$E/../Mechane-Mesh-Corrective-03-evidence/cbor_boundary.py"
timeout 35 python3 "$E/checks.py"
timeout 50 javadoc -quiet --release 21 -Xdoclint:all -Werror \
  -classpath "$(cat "$M/mechane-mesh-bridge/target/live-classpath.txt")" \
  -d "$(mktemp -d)" $(find "$M"/mechane-mesh-{node,bridge}/src/main -name '*.java') \
  "$C"/Mesh*.java "$F/services/MeshManagement.java" "$F/components/Workshop.java"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$P/src/test/python/live.py"
timeout -k 8 360 python3 -u "$P/src/test/python/bridge_live.py"
timeout -k 5 260 python3 "$E/lifecycle.py"
timeout -k 5 115 python3 "$E/replacement.py"
timeout -k 5 115 python3 "$E/cleanup.py"
timeout -k 8 360 python3 -u "$E/peer_policy.py"
```

[Exit statuses](outcomes.txt) cover the six live invocations. The
[case list](test-cases.txt) extracts test names and verifies absence of failure,
error and skipped elements from the Foundation, Moirai and Node Surefire XML.

## Scope of the recordings

- [Regression](regression.txt), [Python](python.txt), [CBOR](cbor.txt),
  [structure, Surefire counts and source digests](checks.txt) and
  [JavaDoc](doclint.txt) cover the affected Java reactor and Mesh software.
  Maven builds the Java fixtures and classpath. The live cases run separately.
- [Native](native.txt) and [Bridge](bridge.txt) run the existing Python
  drivers. SIGKILL exits are deliberate outage stimuli. A sample reports the
  controller aggregate separately from per-endpoint local link and view counts.
  The fixture reports the current view size, without recording the complete
  ordered view or proving convergence.
- [Lifecycle](lifecycle.txt) runs the Java test fixture LifecycleProbe with
  assertions in separate JVMs. Its init, join, bind, release and remote cases
  inject failures or start a second Weld deployment. The release case traces
  failed registry confirmations. Weld logs a destruction error when it sees
  the deliberately retained failure again. The stage 06 check submits an
  announcement locally. It does not wait for a remote acknowledgement.
- [Restart](replacement.txt) runs [ReplacementProbe](ReplacementProbe.java).
  [Cleanup](cleanup.txt) runs [CleanupProbe](CleanupProbe.java) with a CDI
  test subclass that interrupts the Audit repeater before its ordinary close.
  Both compile into disposable directories against the reactor outputs.
- [Explicit peer requirements](peer-policy.txt) use the same application
  binaries and live driver. [The runner](peer_policy.py) compiles a temporary
  test host changing just the discovery requirements in its synthetic
  configuration. The unmodified host has no mandatory remote peers.
- [Initial regression](first.txt) exposed an ordering problem. Mesh now starts
  after Camel instrumentation, preserving the existing instrumentation failure
  gate. [Sandbox](sandbox.txt) records unavailable loopback permission. Reruns
  with socket permission exercised the actual transports.
  [Earlier controller allocation](before-workshop/) predates the additional
  Workshop instruction. [Intermediate Workshop probes](workshop-intermediate/)
  precede the final assessment and cleanup checks. These runs preserve
  observations including unexpected authentication diagnostics. Use the
  top-level transcripts for the submission.
