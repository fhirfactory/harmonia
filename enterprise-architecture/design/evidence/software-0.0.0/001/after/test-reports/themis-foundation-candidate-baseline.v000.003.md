# Themis Foundation candidate baseline — software-0.0.0/001

- Source-state date: `2026-12-09` (date only; exact measurement and file-generation event times were not retained and are not inferred)
- Git `HEAD`: `823fec9aa6586037aa03e97395628831f5cd0eb2` (source state of reviewed baseline v000.001; no staging, commit, push or merge performed)
- Candidate definition: `HEAD` plus the 35 working-tree paths below (Git status code, path, SHA-256 of exact file bytes); `target/`, this manifest, separate pending HCRL and other Report evidence are excluded.
- Source changes: 32 Central Java source/test paths, `themis/themis-central/pom.xml`, the prior corrective Task record and this closure Task record.
- Aggregate fingerprint: `60cff59bbc50023c2bf1e30f1e079768894f3b724d01d9e87143fe6e761a2816` = SHA-256 over lexically sorted `path\0sha256\n` lines.
- Parent baseline: [`themis-foundation-candidate-baseline.v000.002.md`](themis-foundation-candidate-baseline.v000.002.md), aggregate SHA-256 `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`; original evidence is unchanged.
- Standing: corrective implementation and verification candidate submitted for independent review; not accepted. The HCRL remains pending.

| Status | Path | SHA-256 |
|---|---|---|
| `??` | `enterprise-architecture/design/evidence/software-0.0.0/001/before/ai-agent-tasks/20261209T0033Z-themis-foundation-corrective-implementation-task.md` | `e97ac910953301201a2bd6827f58dd04784298a3e52bc88b1e9479ec40a8d7c0` |
| `??` | `enterprise-architecture/design/evidence/software-0.0.0/001/before/ai-agent-tasks/unresolved-themis-foundation-v000003-corrective-closure-task.md` | `5eeffec8ff6062939eba720ebc5263610a676c24aa41288718fd3b7bff8fe1e8` |
| `M` | `themis/themis-central/pom.xml` | `90891ee07ea43150f88270ff792260a41ac7f15ed07999506aa547cc69906f0c` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/bootstrap/ThemisBootstrapRepositoryLoader.java` | `90a2f61b5a0a1786f39ecef41028b856f078fab7d658e111aa5c0c74fbb5b7e0` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/distribution/JdbcCentralAuthoritySnapshotReader.java` | `9f7f0208e11b22718d4b47bbc4500efb86257ec8dce1a5401de0fd7f68307a29` |
| `??` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/launch/BootstrapEligibilityUnresolvedException.java` | `b1a40e1fc3a2b293b9c9074d87d547b7c84cab149492b7a7621c3af5b56b191f` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/launch/CentralAssembly.java` | `8f4ac733454243b0936c812323466d58021949b7561bae90da6a5c29a10d44a3` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/launch/CentralConfiguration.java` | `f9657c2ad785ae90d41270729b5ef5691800516083f7fb85a43b15e39aa3407f` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/management/CentralManagementEndpoint.java` | `e4444ed45da9ab60e8c4ab179c457a54dbd374aa219ff5984e54fe4b0af08ae2` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/operation/CentralOperationalGate.java` | `c395656770c8b00abdf704efe60bbc8d13eb87c2988eecd27cc88e06c48144e8` |
| `??` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/operation/PostgresMemberProbe.java` | `afa87cdef74857cd9198e966cbc3a13f1d3847881ca83fc3846774df55d3cdea` |
| `??` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/operation/RepositoryAuthorityProbe.java` | `257e5d0e578285efba374a96e400ba071521d970089578f913c31f5f6cacb917` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/operation/valuesets/CentralRepositoryHealth.java` | `c6b2ca23afab6349d0370121cea98c43b2998cdee927a32154751100b6df39b3` |
| `??` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/EligibilityConfirmationResult.java` | `61e72845665056f3d11b4337a7c5106f0acedefa098d2859f205b7180bd65afd` |
| `??` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/EligibilityCorrelationException.java` | `31fcb67967ef245de62321ef3a3821dc4766420b0ca847a5d81ead0018b4650f` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/JdbcPolicyRepositoryStore.java` | `8ed14b46a9aad15e4f2f429a8fdb6caa1d446bfd6b61179d355be8ffd6d6d80f` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/PolicyRepositoryManagementService.java` | `974ae8ab112881932c55de1244180ca80c170cf81d6e1d285bcc077fa1108a0f` |
| `M` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/PolicyRepositoryStore.java` | `7ce0c9b2d3559987edb947b4744a9746d552275d3176a918a370b3772d2d8a71` |
| `??` | `themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/RevisionEligibilityPendingException.java` | `85cecae0714f1ea12d62e84b7b0596cb871f83d5436420ee2aa5b8ba2897c0bf` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/bootstrap/BootstrapAuthorityTest.java` | `fb53f68af27ba7c74a44887a51e397c7f10159ca621a233a371b7a5ca13e9dd2` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/bootstrap/BootstrapJournalReconciliationLiveIT.java` | `a5a6f8589a2c741d63ce4c1abb4e72afa9ded57088c2b0d898fb8aa7b807ef67` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/CentralBootstrapProcessSupport.java` | `5e015f9d51e69d513bbdc652fa9b24fad92bfb22895eba12ac064cdb9acb2660` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/CentralProcessHaSupport.java` | `100d19af168b640349f518402f86551833dbc5c6f58821fa51a57bb39a6e1397` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/CentralProcessPlanLiveIT.java` | `d8366737811d26251616164c8f92bc147f199b0a4c9af3ba2ef98e3387460463` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/ThemisCentralManagementTestSupport.java` | `9cd7326b38346c91035e30fce88af696da956ce72d272456e65ea9af750a8b71` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/ThemisCentralSatelliteLiveIT.java` | `25ccc56bf820e2f59c1acac3dccede40bf5c8c0be7cf310d12f5bc5fa40279b0` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/distribution/ThemisCentralSatelliteSupport.java` | `40f2a2980d2a78dd80f1d75c7bda760c472114ca414575f225d62bf7fa8977b6` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/identity/KeycloakAuthenticationLiveIT.java` | `6d0b4754f6580b86199919195b81b617710bc93f0f3630081461052c70ed5a49` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/launch/CentralConfigurationTest.java` | `a167c61f17e3099a97bbe9a9dcb2bc4195a3f68ac413e1d9afe63e6682a0adf7` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/launch/support/CentralTestServices.java` | `3723e7fdd5726e7a718a59aeadeadc991cc45f7509d4a2030c415c4459ea2476` |
| `??` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/operation/CentralOperationalGateTest.java` | `167e514f8c228be05a7742cad7e3267edd9e18ce99fdc576dfc02c2bb3ddf74a` |
| `??` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/operation/PostgresMemberProbeLiveIT.java` | `4a69f216cbf5c3a9faec4d0067da0a5725399db86012daef000a7a20429ee324` |
| `??` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/operation/PostgresMemberProbeTest.java` | `9ee19a44c1aba0d5e5890a9c48df0fb6201e33e7ab2de80a3b8ea8b523ccbcbf` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/repository/RepositoryCommitFailurePlan.java` | `2195ad727de9a70a5af03a215ef153e5fb0509b7172088e2e46dab898f2c67df` |
| `M` | `themis/themis-central/src/test/java/net/fhirfactory/harmonia/themis/central/repository/ThemisPostgresHaLiveIT.java` | `e26965b4b0b6094bf2fbe6f5b6fb46a87af81d3e126cf997fcb62f435055ed3d` |