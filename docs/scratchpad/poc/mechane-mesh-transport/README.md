# Single-domain Mechane-Mesh transport experiment

Read the [results and limits](../../Investigation-MechaneMesh-Transport-PoC-01.md)
before interpreting the output. This is an isolated loopback harness. It has no
production parent, reactor entry, runtime integration or production credentials.

## Run

Use x86-64 Linux with glibc, Bash, coreutils, curl, unzip, JDK 21, CPython 3.12
and the packages in [requirements.txt](requirements.txt). If those packages
are absent, install them into a disposable Python environment first.

```bash
cd docs/scratchpad/poc/mechane-mesh-transport
timeout -k 5 240 bash run.sh
```

Leave eight consecutive loopback TCP ports free starting at 24620. Set
`MESH_PORT` to change the base. Offsets 0–2 serve routers, 3–4 direct TCP
and 5–7 WSS in preference order. Use an isolated host with no untrusted
processes competing for those ports. Never point the harness at deployed services.

The build reads [dependencies.txt](dependencies.txt), prefers the local Maven
cache and fetches missing jars from Maven Central. The SHA-256 checked cbor2
5.6.5 wheel comes from PyPI. Public artifacts are cached under
`$HOME/.cache/mesh-poc` or `MESH_CACHE`. No Maven lifecycle is invoked.
The measured run used a pre-populated temporary cache. No download is needed
once dependencies are present. Each external download has a 30-second limit.

[run.sh](run.sh) compiles into a private temporary directory.
[fixtures.py](fixtures.py) creates new disposable certificates, keys, trust
files and a random store password there. The shell removes the directory on
normal exit or a handled failure. After a hard host interruption check for
orphaned private `/tmp/mesh-test.*` directories belonging to the run.

## Reading the run

- [exercise.py](exercise.py) coordinates three [Router](Router.java) JVMs,
  their replacements and one [Lab](Lab.java) JVM. The latter hosts independent
  JChannels and three [Bridge](Bridge.java) listeners. Commands travel over
  process pipes. Parcel bytes travel over loopback sockets.
- [Identity](Identity.java) delegates certificate validation to JSSE and
  checks URI SAN roles. [Parcel](Parcel.java) uses Jackson streaming CBOR.
  Topic strings, permission files, route markers and the acknowledgement
  of an announcement are fixture conventions only.
- The driver asserts on unexpected results. A zero exit means the experiment
  completed, **including the expected AD-06 failures**. Review `OBSERVE`,
  `ORIGIN`, `FAIL` and the [recorded output](evidence.txt). An unexpected
  receiver surface aborts the experiment for review. No missing result counts
  as a pass. Do not run Python with assertions disabled.
- Router counts include protocol traffic. Send times measure local submission.
  TLS alerts, closed sockets from handshake-only checks and transient missing
  destinations can appear on stderr. Keep stderr separately when diagnosing
  failures. Synthetic identifiers, timings and router counts vary by run.
- The driver bounds command waits and stops its child JVMs. The shell also
  bounds compilation, fixture creation and the entire Python exercise. The
  final test binds every configured port again after JVM exit.
