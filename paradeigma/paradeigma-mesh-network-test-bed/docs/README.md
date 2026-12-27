<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Mesh Network Test Bed · offline foundation

The Java 21 Conductor validates three version 1 UTF-8 JSON documents, renders a fresh Compose project and checks it for drift. No command starts a process in Docker. The participant and Bridge JARs establish build boundaries only. Production providers, live configuration, admission, discovery and recovery are outside this increment.

From the repository root, use a new working directory. Keep input and output separate. Maven compiles upstream test fixtures needed by Bridge.

```sh
P=paradeigma/paradeigma-mesh-network-test-bed
D=$(mktemp -d)
timeout 180 mvn -B -ntp -pl :paradeigma-mesh-conductor -am -DskipTests package org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath -DincludeScope=runtime -Dmdep.outputFile=target/runtime.txt
C=$P/paradeigma-mesh-conductor/target
conductor() {
    timeout 15 java -cp "$C/classes:$(cat "$C/runtime.txt")" net.fhirfactory.harmonia.paradeigma.mesh.conductor.Conductor "$@"
}
python3 -B "$P/scenarios/reference.py" R "$D/inputs"
conductor validate "$D/inputs"
conductor render "$D/inputs" "$D/project"
docker compose -f "$D/project/compose.json" config --quiet
conductor check "$D/inputs" "$D/project"
```

Select R-small for seven owners. Each command returns zero on success and one on rejection. Never reuse an incomplete output directory. Preserve it for diagnosis and render to a fresh path. After review, dispose only of your own temporary files. No network or container cleanup is required.

## Inputs

The reference generator produces complete examples. [Inputs.java](../paradeigma-mesh-common/src/main/java/net/fhirfactory/harmonia/paradeigma/mesh/common/Inputs.java) specifies required fields and types. Each file has schemaVersion 1, id and positive revision. Each is limited to 8 MiB. Unknown fields, duplicate keys, trailing values and missing required properties are errors.

* **deployment.json** declares project, owner keys, distinct synthetic Role names, kind, resources, references and six domain bindings. A non-Bridge declares no listeners. Each Bridge supplies two distinct sockets per domain on its Mesh address. Native router lists use stable Bridge order. Python uses each owner's ordered gateway preferences. The peer allow-list must be mutual.
* **workload.json** selects directed domain and function subjects with positive weights, independent participant seeds and bounded byte, interval, deadline and outstanding settings. All functions sharing an interaction number must share its endpoints and domain. The reference expands 540 directed pairs into 1,620 subjects. R-small retains the original numbers. No operation is submitted.
* **scenario.json** binds both document IDs and revisions, fault seed, sampling period and observation windows. Offsets and durations are seconds within the active window. ROUTER selects a Bridge and domain, BRIDGE selects a Bridge with empty domain, DISCONNECT selects mesh alone with empty domain in a separate run. The example outage tests validation only. It supplies no execution schedule or authority.

Keep the three approved source files immutable. The manifest binds the rendered owner files and Compose document to the workload and scenario. The checker regenerates expected bytes from trusted inputs and rejects missing, changed or extra files. It cannot establish the authenticity of supplied inputs. See [deployment boundaries](../deployment/README.md).

## Verification

The [offline suite](../tests/offline.py) takes the built test-bed directory, a new scratch path and the accepted vector CSV. Use Python 3.10+ with assertions enabled. The [isolation checker](../tests/isolation.py) takes a production-only build root, reactor effective POM and separately built test-bed directory without clinical siblings. See the Increment 001 evidence for build commands. These checks cannot demonstrate live isolation or justify advancing to participant implementation.
