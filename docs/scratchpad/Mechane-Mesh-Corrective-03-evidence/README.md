# Corrective 03 verification

The current package layout uses the [updated checks and Weld probe](component-layout/).
The original files here preserve the earlier Increment 03 candidate.
[Intermediate package checks](package-review/) cover the first reorganisation,
before the Solution Architect specified the final internal package boundaries.
Use component-layout for the current verification and fixture imports.

Run from the repository root on Linux with loopback sockets, signals, the
[recorded toolchain](environment.txt), cached Maven artifacts and Python
packages from the Node-Python requirements. The observed interpreter used
the system websockets 10.4 and cbor2 5.6.5 from /tmp/correct01-python.
Keep Python assertions enabled. Each live driver owns temporary credentials
and sockets. Run them sequentially.

```sh
M=mechane/mechane-mesh
P=$M/mechane-mesh-node-python
E=docs/scratchpad/Mechane-Mesh-Corrective-03-evidence
C=calliope/src/main/java/net/fhirfactory/harmonia/model
export PYTHONDONTWRITEBYTECODE=1
export PYTHONPATH="$P/src/main/python:$P/src/test/python${PYTHONPATH:+:$PYTHONPATH}"
timeout -k 5 120 mvn -o -B -pl :mechane-mesh-bridge,:mechane-moirai -am test
timeout 20 python3 -m unittest discover -v -s "$P/src/test/python"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$P/src/test/python/live.py"
timeout -k 8 360 python3 -u "$P/src/test/python/bridge_live.py"
timeout 20 python3 "$E/cbor_boundary.py"
timeout -k 5 110 python3 "$E/component-layout/replacement.py"
timeout 45 mvn -o -B -pl :mechane-mesh-node -am validate
timeout 65 mvn -o -B -pl :mechane-mesh-bridge -am org.apache.maven.plugins:maven-dependency-plugin:3.7.0:tree
timeout 40 javadoc -quiet --release 21 -Xdoclint:all -Werror \
  -classpath "$(cat "$M/mechane-mesh-bridge/target/live-classpath.txt")" \
  -d "$(mktemp -d)" $(find "$M"/mechane-mesh-{node,bridge}/src/main -name '*.java') \
  "$C"/core/messaging/mesh/*.java "$C"/core/messaging/mesh/valuesets/*.java \
  "$C"/configuration/Mesh*.java "$C"/operations/ComponentInstanceTopics.java
timeout 25 python3 "$E/component-layout/checks.py"
```

[Checks](component-layout/checks.txt) report source digests and Surefire totals for the affected
reactor. The module graph examines direct Maven declarations, including test
edges, across the six named projects. For the package review both Mesh Java target directories were moved aside before test compilation.
The checks also inspect the test jar and compiled helper visibility with javap.
The JavaDoc transcript records the
exit status of the strict invocation. The independent [Weld probe](component-layout/ReplacementProbe.java)
is compiled in a disposable directory by [replacement.py](component-layout/replacement.py).
[cbor_boundary.py](cbor_boundary.py) uses the existing Java wire fixture.

[Initial compilation](compile.txt) exposed a fixture parenthesis error.
Additional compile iterations corrected a map constructor and a missing
Duration import. Strict JavaDoc initially reported missing method descriptions.
[Sandbox run](sandbox.txt) failed during JGroups socket creation. Both
TransportRejectionTest cases ran successfully with local socket permission.
[First reactor](regression-first.txt), [native](native-first.txt) and
[Bridge](bridge-first.txt) are intermediate runs before the extended
replacement assertions and final component bindings. Keep their observations
separate from the final transcripts, including the JOIN warnings. No production
credential material was retained.
