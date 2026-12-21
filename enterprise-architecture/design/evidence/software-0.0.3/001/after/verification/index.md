# Software 0.0.3 verification

Each run name links to the actual bounded command, environment and Maven
summary. The counts cover tests with reported class results, including the classes in the failure diagnostics. Repeat runs
overlap. Environment snapshots include the postgres:16-alpine image ID even
where a suite selected a different image or used no database. Kleio uses
postgres:16-alpine, Themis and Kybernetes also exercise postgres:16.5 and
quay.io/keycloak/keycloak:26.0.0. The fixtures supply the actual topology.
Times in the logs have their stated offsets. They do not date the assignment.

| Maven run | Result | Reported tests | Scope and diagnostics | Inputs |
| --- | --- | ---: | --- | --- |
| [focused-1](focused-1/run.txt) | PASS | 471 | Persistence and precommit safety | [SHA-256](focused-1/inputs.sha256) |
| [focused-2](focused-2/run.txt) | PASS | 475 | Agent and configuration | [SHA-256](focused-2/inputs.sha256) |
| [focused-3](focused-3/run.txt) | PASS | 476 | Historical binding and native reference | [SHA-256](focused-3/inputs.sha256) |
| [focused-4](focused-4/run.txt) | PASS | 481 | Codec and checksum | [SHA-256](focused-4/inputs.sha256) |
| [protected-1](protected-1/run.txt) | PASS | 577 | Signed loopback delivery and PostgreSQL | [SHA-256](protected-1/inputs.sha256) |
| [reactor-1](reactor-1/run.txt) | PASS | 951 | Two Echo tests excluded due to temporary paths | [SHA-256](reactor-1/inputs.sha256) |
| [eligibility-1](eligibility-1/run.txt) | PASS | 1 | Repository observation and racing eligibility | [SHA-256](eligibility-1/inputs.sha256) |
| [control-1](control-1/run.txt) | FAIL | 0 | [Duplicate factory](control-1/diagnostic.md) | [SHA-256](control-1/inputs.sha256) |
| [control-2](control-2/run.txt) | FAIL | 22 | [Diagnostic assertion](control-2/diagnostic.md) | [SHA-256](control-2/inputs.sha256) |
| [control-3](control-3/run.txt) | PASS | 22 | Corrected control suites | [SHA-256](control-3/inputs.sha256) |
| [clearance-1](clearance-1/run.txt) | PASS | 15 | Verifier and live PostgreSQL store | [SHA-256](clearance-1/inputs.sha256) |
| [reactor-2](reactor-2/run.txt) | PASS | 964 | All 61 projects, no prior test exclusions | [SHA-256](reactor-2/inputs.sha256) |
| [live-1](live-1/run.txt) | PASS | 50 | Seven selected live and isolated integration classes | [SHA-256](live-1/inputs.sha256) |
| [source-1](source-1/run.txt) | FAIL | 27 | [Validator classpath error](source-1/diagnostic.md) | [SHA-256](source-1/inputs.sha256) |
| [reactor-3](reactor-3/run.txt) | PASS | 975 | First run including host audit adapter · [cases](reactor-3/observations.csv) | [SHA-256](reactor-3/inputs.sha256) |
| [integrated-1](integrated-1/run.txt) | TIMEOUT | 7 | [Fork timeout](integrated-1/diagnostic.md), seven class results · [cases](integrated-1/observations.csv) | [SHA-256](integrated-1/inputs.sha256) |
| [integrated-2](integrated-2/run.txt) | PASS | 63 | Failsafe and explicitly selected Surefire tests · [cases](integrated-2/observations.csv) | [SHA-256](integrated-2/source-and-resources.sha256) |
| [reactor-4](reactor-4/run.txt) | PASS | 980 | Final solution-wide test phase · [cases](reactor-4/observations.csv) | [SHA-256](reactor-4/source-and-resources.sha256) |

## Scope of evidence

The extension-based input sets include untracked files but omit extensionless
provider descriptors. [Correspondence to HEAD](service-providers.txt) is a
subsequent observation. Source-and-resources inventories include all files in
the reactor modules, deployment, scripts, root POM and architecture release
identity. Library checksums and classpath lists come from available Maven XML
reports and omit runtime credentials. Per-test times are seconds. JGroups
timeouts from the deliberate incompatible group key in ThemisCentralSatelliteLiveIT
are part of a negative test. They are distinct from the integrated-1 fork timeout.

* [Changed implementation](implementation.sha256) and [direct boundary review](boundaries.txt)
* [Python participant](python-participant/run.txt) and [source hashes](python-participant/inputs.sha256)
* [Experimental consumer](iu-consumer/run.txt), [command](iu-consumer/check.sh) and [source hashes](iu-consumer/inputs.sha256)
* [Plan vectors](../kleio-vector-results.csv) and [run log](../development-run-log.md)

The run log records the additional five-case preflight and fixture failure.
A preflight is not used as positive evidence. The authoritative test methods
and independent oracles for the isolated checks are in the referenced test
sources. No deployed Kleio profile or full effective configuration attestation
is inferred from this index.

