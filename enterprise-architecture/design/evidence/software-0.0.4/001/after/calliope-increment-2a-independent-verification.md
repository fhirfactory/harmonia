<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Independent 2A verification evidence

Software-0.0.4/001 · BL-0016 000.005 · Codex review. These are review observations on the submitted bytes. They confer no acceptance.

## Binding the two executions

The [original inventory](calliope-increment-2a-candidate-inventory.md) and [supplement](calliope-increment-2a-supplement-candidate-inventory.md) give the complete file paths. The base is Git commit 7b5073e505461dc4eb7ab3a1b560ed18fd5da037. The following SHA-256 list covers the working software delta and verification inputs. The first 14 paths reproduce the original addition. The next seven complete the candidate. The pending HCRL digest identifies the input before the review finding.

```text
b3578d40ac9087d0efa6c369a6aceea56ae8776693b87fa595c711633f37e8d1  calliope/src/main/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResource.java
4cc0ecfa66a81e2852d758ccb95b0e0724836fc572abcf83cc0487c02d421a69  calliope/src/main/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceTimeoutException.java
040e271a1671a987ee3d859d7514ab11b9d9c8868fb5a7de2110c82c7af81f24  calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/ConfigurationObject.java
3101963b3b3de4565695c9426af904750bcc4c7f7442b758aafa9fec60a579b8  calliope/src/main/java/net/fhirfactory/harmonia/model/operations/OperationalState.java
454dab34e4d04f5462bffba843fe04bc7d8dba24066d50043f54078e15276da1  calliope/src/main/java/net/fhirfactory/harmonia/model/operations/OperationalStatusEnum.java
3a090df92188dd8abadbe52a6b0a190bab7661b023e3097178a8ec100d8a2b09  calliope/src/main/java/net/fhirfactory/harmonia/model/operations/Heartbeat.java
673555abcb200a0af772c4a78840dc7b26c47afe341d21d37a79c54cff1affd1  calliope/src/main/java/net/fhirfactory/harmonia/model/operations/HeartbeatSnapshot.java
2f34eb9373fa732334dd967b0d2821eb170f748cef70129a3e1a7619327ba0c5  calliope/src/main/java/net/fhirfactory/harmonia/model/operations/HeartbeatStatusEnum.java
7f5d3c8b9c119e5377978d116ab7d755c4ef2eb218f87c7e66bc3aed911bc781  calliope/src/test/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceTestSupport.java
1c3727ec7fbb6a832599b6972bb7933882d94dfe8d0808f10feb3df39f1f3e47  calliope/src/test/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceContractTest.java
1c9fa0876d4e262a5bafa4934b3e1a1b9536476be3900d2c48cbd7177ca2cdf3  calliope/src/test/java/net/fhirfactory/harmonia/frameworks/concurrent/ProtectedResourceConcurrencyTest.java
f0a62ba562d27881d96ab2df7930dfc563d7edc645444a45a4761e66a228009d  calliope/src/test/java/net/fhirfactory/harmonia/model/configuration/ConfigurationObjectTest.java
df67641195d40f9a73ba8ffaad7061b0afdc0edd6bf6338dcd01b2ab6c51dad4  calliope/src/test/java/net/fhirfactory/harmonia/model/operations/OperationalStateTest.java
7c51283340f0f4164eb2df56952c658ef97824f9adb81cc0aa93c691044ebe60  calliope/src/test/java/net/fhirfactory/harmonia/model/operations/HeartbeatTest.java
8970a33832f597efc6ee5d400b02edcb88fcf27bc98fcdf86da7f85fb8948299  calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/ConfigurationFile.java
472b51357ab91f878e5434ad95d0f890ea14e65279dcde238dc478af769f0cb8  calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/SolutionOwner.java
4756ed938cc6a605f896211cc8de2a85987c788d4b1c09c84ef46b85891e7e18  calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/SoftwareComponentConfigurationFile.java
5627f296dab3e62a89ac27f7265b09a87f0bf7493a00e3b9da4484b717dfbd42  calliope/src/main/java/net/fhirfactory/harmonia/frameworks/configuration/HarmoniaEnvironmentProperties.java
f0e230442aaaf4311c4decb7c2407defad9ad357f227180d0da7eaf0fc048157  calliope/src/test/java/net/fhirfactory/harmonia/model/configuration/ConfigurationDeclarationsTest.java
709aaebb4449cc56a915d65da33796a200d253225e9954e309f10b70f4f9c6ab  calliope/src/test/java/net/fhirfactory/harmonia/frameworks/configuration/HarmoniaEnvironmentPropertiesTest.java
30c4f55a7e3da11995c9768e12651eeedda440c9d73892be8fbdee3f21e2be2e  calliope/src/test/java/net/fhirfactory/harmonia/frameworks/configuration/HarmoniaEnvironmentProbe.java
13daa8bde32d52a5f888ae20783edacbd30ef1b663f50f52ae45acdbe105744b architecture-release.json
66a88347dd858ecbad2e67e37530dc456d0031689bd764e786d973d62715c5f1 pom.xml
fed4d4c9038320e0bbd4733967bb6893f785ffa6c155b2990d25ae9dd726368b calliope/pom.xml
cbd3819d1804f7f8cdf7c545df475e57514af299b817b5692ae723f25186690a enterprise-architecture/backlog/BacklogItem-0016-Mechane-Foundation.v000.005.md
750a7b95db6660846b34864c77810413199540937f141cf27ccc193e44cb975c enterprise-architecture/implementation/bl-0016-increment-2-design-note.v000.005.md
150ae90a442dd40b64b47110ee6f8c76ccc40cf7c5b0be670d3fb1a003b1b02d enterprise-architecture/implementation/Harmonia-Implementation-Guide-Philosophy.md
ae3bc88727b47486b0796e2c33ea90395e1a7c33f7b3f25daad1c397458f2ff4 enterprise-architecture/testing/plans/calliope-test-plan.v000.005.md
4b04bdb30c895a195cd41c7aa270f89fdfcc7d2c7e911baf68c84bd2d95df527 enterprise-architecture/testing/plans/system-test-plan.md
eb1ede11a42ae4b2cf66408dbc1fb54dac2350b79720868903d3a89ffbbbe358 enterprise-architecture/design/evidence/software-0.0.4/001/after/junie-bl-0016-2a.v000.004.md
682eecde653081353ba3e666ef6d0b5a4f0318c9794ea3fe29029df52d61546d enterprise-architecture/design/review/software-0.0.4/hcrl-software-0.0.4-001.pending.md
147275b5aac412f4f126f11063e14e50131339fb8d5e20c069781d9f7cf64af0 enterprise-architecture/design/evidence/software-0.0.4/001/after/calliope-increment-2a-candidate-inventory.md
16b2a4f4b5fce39d2d99b506e117f82fe8a34b2ecd71544e020e60d0975399b6 enterprise-architecture/design/evidence/software-0.0.4/001/after/calliope-increment-2a-supplement-candidate-inventory.md
879d097a6c07142773f74734e1aac3972306284aa39adb05cd3c2ed18f78b278 enterprise-architecture/design/evidence/software-0.0.4/001/after/calliope-increment-2a-supplement-test-report.md
af6b04b9427e2bd878f1bbf2cd6f4c92944321420c2dfe5bc92ef8c9435c0dd7 enterprise-architecture/design/evidence/software-0.0.4/001/after/calliope-increment-2a-test-report.md
```

## Earlier TIMEOUT · retained observations before clean

These are output file times in UTC from the surviving kleio-persistence Surefire directory. They indicate relative progress only. They do not identify task issuance, a termination instant or the next test. XML hashes identify the captured reports without republishing process properties. The original governed Test Reports and implementation reports remain unchanged.

| Last write UTC | File | Cases | Failures/errors/skips | Suite seconds | SHA-256 |
| --- | --- | ---: | --- | ---: | --- |
| 2026-12-26T03:14:47.293247+00:00 | TEST-net.fhirfactory.harmonia.kleio.persistence.AuditResourceBoundaryTest.xml | 3 | 0/0/0 | 0.621 | `56b9a7c99e925e90f13e1049b20e8ad974332cf65391896beb7530992168cdb7` |
| 2026-12-26T03:14:47.324249+00:00 | TEST-net.fhirfactory.harmonia.kleio.persistence.KleioPersistenceStartupConfigurationTest.xml | 4 | 0/0/0 | 0.028 | `313403cfe46aa65679165d1332ec137385ad65e846411c25128c752b661f4689` |
| 2026-12-26T03:14:55.687567+00:00 | TEST-net.fhirfactory.harmonia.kleio.persistence.AuditEnforcementTest.xml | 4 | 0/0/0 | 8.361 | `34d22c7c54fbe495a23511911a63a37b188d259a52ef30df92a69d3e197bbbf7` |
| 2026-12-26T03:14:56.605601+00:00 | TEST-net.fhirfactory.harmonia.kleio.persistence.CentralCapacityTest.xml | 4 | 0/0/0 | 0.919 | `112a6dc106776857089fe5d7a96f0ef8bf927a1029ec567f4855f3d12045ea7d` |
| 2026-12-26T03:14:59.011693+00:00 | 2026-12-26T14-05-03_491-jvmRun1.dumpstream | empty | — | — | `e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855` |

## Independent additional probes

These bounded review fixtures exercise the submitted JAR without altering candidate tests. Save each block under its indicated filename in a private temporary directory. From that directory use the following commands with JAR pointing to the submitted or content-equivalent packaged Calliope JAR. Each compilation and execution exited zero. The paired probe ran in an empty environment. Only the two indicated control lines appeared on their respective streams. No raw failure output is required.

```sh
timeout 15 javac -cp "$JAR" -d . Probe.java
timeout 10 env -i java -cp "$JAR:." net.fhirfactory.harmonia.frameworks.configuration.Probe >out 2>err
timeout 15 javac -cp "$JAR" -d . Timing.java
timeout -k 2 30 java -cp "$JAR:." Timing
timeout 15 javac -cp "$JAR" -d . HeartbeatReview.java
timeout 10 java -cp "$JAR:." HeartbeatReview
```

Probe stdout was `control out 84` and stderr was `control err`. HeartbeatReview completed silently. Timing output records minimum positive observed nanoTime step over 100,000 samples, followed by requested and observed nanoseconds. Measurements include method dispatch and timeout propagation. Conversion was checked separately.

```text
tick 20
read 1000000000 1000892741
update 120000000 120446638
override 80000000 80342828
default 2000000000 2000354065
read20 20000000 20304044
update20 20000000 20508613
replace20 20000000 20200722
exchange20 20000000 20222390
sub 750001 1133644
converted
```

### Probe.java

```java
// Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
package net.fhirfactory.harmonia.frameworks.configuration;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentProperties.*;

/** Review-only paired lookup checks. No raw input or underlying failure is printed. */
public final class Probe {
    enum First { READY, OTHER; public String toString() { return "display1"; } }
    enum Second { READY, OTHER; public String toString() { return "display2"; } }
    static int calls;

    static void check(Supplier<?> read, Object expected, String token) {
        calls++;
        Object value;
        try {
            value = read.get();
        } catch (RuntimeException ex) {
            StringWriter rendering = new StringWriter();
            ex.printStackTrace(new PrintWriter(rendering));
            if (ex.getClass() != expected || ex.getCause() != null || ex.getSuppressed().length != 0
                    || rendering.toString().contains("privateMarker")
                    || (token.length() > 5 && rendering.toString().contains(token))) {
                throw new AssertionError("unsafe or unexpected outcome");
            }
            return;
        }
        if (!Objects.equals(value, expected)) throw new AssertionError("wrong lookup outcome");
    }

    /** Exercise both accessors with a default distinct from any valid result. */
    public static void main(String[] args) {
        Object invalid = InvalidEnvironmentPropertyException.class;
        for (String s : List.of("TrUe","FALSE","yes","1"," false ","falſe","","privateMarkerB")) {
            var p = new HarmoniaEnvironmentProperties(k -> s);
            Object expected = switch (s) {
                case "TrUe" -> Boolean.TRUE;
                case "FALSE" -> Boolean.FALSE;
                default -> invalid;
            };
            check(() -> p.getMandatoryBoolean("test"), expected, s);
            check(() -> p.getOptionalBoolean("test", expected != Boolean.TRUE), expected, s);
        }
        for (String s : List.of("+17","0","-2147483648","2147483647","-2147483649","2147483648",
                "1.5","0x10","+","-"," 17","17 ","１７","","privateMarkerI")) {
            var p = new HarmoniaEnvironmentProperties(k -> s);
            Object expected = switch (s) {
                case "+17" -> 17;
                case "0" -> 0;
                case "-2147483648" -> Integer.MIN_VALUE;
                case "2147483647" -> Integer.MAX_VALUE;
                default -> invalid;
            };
            check(() -> p.getMandatoryInteger("test"), expected, s);
            check(() -> p.getOptionalInteger("test", 83), expected, s);
        }
        for (String s : List.of("READY","UNKNOWN","ready"," READY ","0","display1","display2","","privateMarkerE")) {
            var p = new HarmoniaEnvironmentProperties(k -> s);
            Object one = s.equals("READY") ? First.READY : invalid;
            Object two = s.equals("READY") ? Second.READY : invalid;
            check(() -> p.getMandatoryEnum("test", First.class), one, s);
            check(() -> p.getOptionalEnum("test", First.class, First.OTHER), one, s);
            check(() -> p.getMandatoryEnum("test", Second.class), two, s);
            check(() -> p.getOptionalEnum("test", Second.class, Second.OTHER), two, s);
        }
        var denied = new HarmoniaEnvironmentProperties(k -> {
            var e = new SecurityException("privateMarker", new Exception("privateMarker"));
            e.addSuppressed(new Exception("privateMarker"));
            throw e;
        });
        check(() -> denied.getOptionalString("test","privateMarker"),EnvironmentAccessException.class,"privateMarker");
        check(() -> denied.getMandatoryInteger("test"),EnvironmentAccessException.class,"privateMarker");
        System.out.println("control out " + calls);
        System.err.println("control err");
    }
}
```

### Timing.java

```java
// Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.frameworks.concurrent.*;

/** Review-only monotonic deadlines measured around the acquisition calls. */
public final class Timing {
    interface Op { void run() throws Exception; }
    static long resolution = Long.MAX_VALUE;
    static final AtomicInteger calls = new AtomicInteger();

    static void timed(String label, long budget, Op op) throws Exception {
        var ready = new CyclicBarrier(2);
        var task = new FutureTask<Long>(() -> {
            ready.await(5,TimeUnit.SECONDS);
            long start = System.nanoTime();
            try { op.run(); throw new AssertionError("unexpected entry"); }
            catch (ProtectedResourceTimeoutException ok) { return System.nanoTime() - start; }
        });
        Thread worker = new Thread(task);
        worker.start();
        try {
            ready.await(5,TimeUnit.SECONDS);
            long elapsed = task.get(5,TimeUnit.SECONDS);
            System.out.println(label + " " + budget + " " + elapsed);
            if (elapsed < budget-resolution || elapsed > budget+500000000L) throw new AssertionError();
        } finally {
            worker.join(5000);
            if (worker.isAlive()) throw new AssertionError();
        }
    }

    static void held(ProtectedResource<Integer> resource, Op test) throws Exception {
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var holder = new FutureTask<Void>(() -> {
            resource.update(i -> {
                entered.countDown();
                try { if (!release.await(5, TimeUnit.SECONDS)) throw new AssertionError(); }
                catch (InterruptedException e) { throw new AssertionError(e); }
            });
            return null;
        });
        Thread worker = new Thread(holder);
        worker.start();
        try {
            if (!entered.await(5,TimeUnit.SECONDS)) throw new AssertionError();
            test.run();
        } finally {
            release.countDown();
            worker.join(5000);
            if (worker.isAlive()) throw new AssertionError();
            holder.get(1,TimeUnit.SECONDS);
        }
        if (resource.read(i -> i) != 1 || calls.get() != 0) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        long last = System.nanoTime();
        for(int i=0;i<100000;i++) {
            long now = System.nanoTime();
            if(now > last) resolution=Math.min(resolution,now-last);
            last=now;
        }
        System.out.println("tick " + resolution);
        var a = new ProtectedResource<>(1);
        var b = new ProtectedResource<>(1,Duration.ofMillis(120));
        var c = new ProtectedResource<>(1,Duration.ofSeconds(2));
        held(a, () -> timed("read",1000000000L,() -> a.read(i -> calls.incrementAndGet())));
        held(b, () -> timed("update",120000000L,() -> b.update(i -> calls.incrementAndGet())));
        held(c, () -> {
            timed("override",80000000L,() -> c.read(i -> calls.incrementAndGet(),Duration.ofMillis(80)));
            timed("default",2000000000L,() -> c.read(i -> calls.incrementAndGet()));
        });
        held(a, () -> {
            var d = Duration.ofMillis(20);
            timed("read20",d.toNanos(),() -> a.read(i -> calls.incrementAndGet(),d));
            timed("update20",d.toNanos(),() -> a.update(i -> calls.incrementAndGet(),d));
            timed("replace20",d.toNanos(),() -> a.replace(2,d));
            timed("exchange20",d.toNanos(),() -> a.getAndReplace(2,d));
            timed("sub",750001L,() -> a.read(i -> calls.incrementAndGet(),Duration.ofNanos(750001)));
        });
        var converter = ProtectedResource.class.getDeclaredMethod("toNanosSaturated",Duration.class);
        converter.setAccessible(true);
        if (!converter.invoke(null,Duration.ofNanos(750001)).equals(750001L)
                || !converter.invoke(null,Duration.ofSeconds(Long.MAX_VALUE)).equals(Long.MAX_VALUE))
            throw new AssertionError();
        System.out.println("converted");
    }
}
```

### HeartbeatReview.java

```java
// Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
import java.time.*;
import java.util.function.Consumer;
import net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.*;

/** All access after construction goes through the owner's wrapper. */
public final class HeartbeatReview {
    static final Duration ZERO = Duration.ZERO, TWO = Duration.ofSeconds(2), EIGHT = Duration.ofSeconds(8);
    static final Instant START = Instant.EPOCH;
    static final Topic TOPIC = Topic.builder().addEntry("Owner","Mixed","2").addEntry("Activity","Opaque","7").build();

    static void require(boolean value) {
        if (!value) throw new AssertionError("heartbeat invariant");
    }

    static void reject(ProtectedResource<Heartbeat> owner, Consumer<Heartbeat> operation,
                       Class<? extends RuntimeException> expected) throws Exception {
        var before = owner.read(Heartbeat::snapshot);
        try { owner.update(operation); throw new AssertionError("accepted invalid update"); }
        catch (RuntimeException ex) { require(ex.getClass() == expected); }
        require(before.equals(owner.read(Heartbeat::snapshot)));
    }

    public static void main(String[] args) throws Exception {
        var owner = new ProtectedResource<>(new Heartbeat(TOPIC,ZERO,EIGHT));
        var first = owner.read(Heartbeat::snapshot);
        require(first.topic()==TOPIC && first.lastHeartbeat()==null && first.challengeIssued()==null
                && first.lastAssessment()==null && !first.awaitingResponse() && first.status()==HeartbeatStatusEnum.UNKNOWN);
        reject(owner,h -> h.setMinWaitForNext(null),NullPointerException.class);
        reject(owner,h -> h.setMaxWaitForNext(null),NullPointerException.class);
        reject(owner,h -> h.setMinWaitForNext(Duration.ofNanos(-1)),IllegalArgumentException.class);
        reject(owner,h -> h.setMaxWaitForNext(Duration.ofNanos(-1)),IllegalArgumentException.class);
        reject(owner,h -> h.setWaitBounds(ZERO,ZERO),IllegalArgumentException.class);
        reject(owner,h -> h.setWaitBounds(EIGHT,TWO),IllegalArgumentException.class);
        owner.update(h -> {
            h.setWaitBounds(TWO,EIGHT);
            h.recordValidResponse("syntheticReply",START,START.plusSeconds(1));
            h.issueChallenge("syntheticRequest",START.plusSeconds(3));
        });
        var snapshot = owner.read(Heartbeat::snapshot);
        require(owner.read(h -> "syntheticRequest".equals(h.getChallenge()) && "syntheticReply".equals(h.getResponse())
                && !h.toString().contains("synthetic")));
        require(!snapshot.toString().contains("synthetic") && snapshot.status()==HeartbeatStatusEnum.VALID
                && snapshot.awaitingResponse() && snapshot.minWaitForNext().equals(TWO)
                && snapshot.maxWaitForNext().equals(EIGHT) && snapshot.topic()==TOPIC);
        reject(owner,h -> h.recordValidResponse("new",START.plusSeconds(4),null),NullPointerException.class);
        reject(owner,h -> h.recordInvalidResponse("new",null),NullPointerException.class);
        reject(owner,h -> h.issueChallenge("new",null),NullPointerException.class);
        require(owner.read(h -> "syntheticRequest".equals(h.getChallenge()) && "syntheticReply".equals(h.getResponse())));
        owner.update(h -> h.recordInvalidResponse("invalid",START.plusSeconds(5)));
        var invalid = owner.read(Heartbeat::snapshot);
        require(invalid.status()==HeartbeatStatusEnum.INVALID && invalid.lastHeartbeat().equals(START)
                && !invalid.awaitingResponse() && invalid.lastAssessment().equals(START.plusSeconds(5)));
        owner.update(h -> h.issueChallenge("next",START.plusSeconds(7)));
        owner.update(h -> h.recordExpiredAssessment(START.plusSeconds(16)));
        var expired = owner.read(Heartbeat::snapshot);
        require(expired.status()==HeartbeatStatusEnum.EXPIRED && expired.lastHeartbeat().equals(START)
                && !expired.awaitingResponse() && expired.lastAssessment().equals(START.plusSeconds(16)));
        require(snapshot.awaitingResponse() && snapshot.status()==HeartbeatStatusEnum.VALID);
    }
}
```

## Reactor execution ledger

Measured elapsed seconds are approximate, from the independent monitor polling Maven output every 250 ms. Plugin and suite transitions establish progress. POM inputs are the Git versions at the reported base. Effective POM SHA-256 per project uses Python ElementTree.tostring with UTF-8 encoding, in the root help:effective-pom output. These identify local effective configuration, including absolute paths. Reproduce with the same checkout location and toolchain. No process properties or captured streams are included.

| Module | Effective POM SHA-256 | Surefire suites/cases | Failsafe suites/cases |
| --- | --- | ---: | ---: |
| . | `5546c9a5fddb86047efa9e7cb49dcf3689412dcceb7f109ff7ed9a4541c9c8f0` | 0/0 | 0/0 |
| calliope | `22aa788cbb8fa956f7712738509bb8b80ba3850f14a950f2111f77e6417494ce` | 76/615 | 0/0 |
| themis | `898f66581102b5cab28ace5d84918a7d879f6a6cc1d43215ada6166dff57e921` | 0/0 | 0/0 |
| themis/themis-api | `0cb2000d9709818a500b55b0fe87f569143cb7f21b4c74c8feb47a83451c62e2` | 3/7 | 0/0 |
| themis/themis-core | `7b69a8448d8a6db6d5c1d7e8534706146e2df172c2dc08f0f069544403173d63` | 13/90 | 0/0 |
| themis/themis-satellite | `91c3da0bc269ba115ab28b8651f237fd5679a9b2aacb2ef229d4b74416633e2f` | 3/34 | 0/0 |
| themis/themis-central | `347fea988a5c38cd963864ea46013d96f5632508710a72d1b987814140fb465e` | 8/67 | 7/7 |
| echo | `2f7fadf9d1bb1b2982f5a090ddd582eb8099b0fd2afe8a4275b35c7c38f6f8ce` | 0/0 | 0/0 |
| echo/echo-api | `3f846e74f2eadbaef4ce828012e929129ecee44afac9f08badec3e98752c13c3` | 4/12 | 0/0 |
| echo/echo-satellite | `94e39a52786c7648f9bdab7b1f4b2ee77243342fd56bd9737d202743df5a6a01` | 5/28 | 0/0 |
| echo/echo-central | `13902382d9c4f2f60533c4773f0a9bffb55a4ded25be6e61debccf2c290c2b19` | 20/112 | 0/0 |
| kybernetes | `77b349292eedfec8594daef56a45e5c6920e31261f448413a1987120d9db6849` | 0/0 | 0/0 |
| kybernetes/kybernetes-api | `7db054d48e680b891881809e8eb8e84b95fdb8d58ba24936fb96d9d46bde6816` | 4/10 | 0/0 |
| kybernetes/kybernetes-host | `4e01b177cc71e9925e665ee94900103f41905541349834002f79d63ff9493f39` | 3/11 | 0/0 |
| kybernetes/kybernetes-agent | `c24c71dd35066c305e6633875f81b91a6d43a6a031b5d482202b44943974324e` | 9/50 | 0/0 |
| kleio | `d98b5a05e48f9c467eeb6bd6434b3b9b04e241279d549dbf8ea81fa334e43504` | 0/0 | 0/0 |
| kleio/kleio-core | `8e9d935accddc5328da51bc796cacbd1ff234840e513a87c70ed0136687b613e` | 5/21 | 0/0 |
| kybernetes/kybernetes-central | `01953cc27ebb6710030775b51a88dd35f2b7edeb8aae8cde42b53819b7d5d398` | 18/69 | 6/22 |
| hestia | `448aeca936bf818d42a57fea7655e315f31d926d226a4dc79dbc9e95d839ec8d` | 0/0 | 0/0 |
| hestia/mnemosyne-api | `8ea7849d533cce8ea8da271753a45c2947e88d10eedbb51f2ea52ce8fab64570` | 0/0 | 0/0 |
| hestia/mnemosyne-clinical | `f2f8b78f6a1fe9cd7ee421816b90e734386fa1fe9944b3483ba32e003f46404d` | 0/0 | 0/0 |
| hestia/mnemosyne-operations | `83ad2c5135180250d60b1870f0c22a1a96c8a04a25f9f2e8b439ca7370ae4e7a` | 0/0 | 0/0 |
| hestia/mnemosyne-operations-cli | `de072fa27806caeed38b9e7c92bbc367699746e2f9d023df24b0b96829631e17` | 0/0 | 0/0 |
| hestia/mneme-persistence | `2233388de675f9641cc2ba5c581335038952db5808a588a9ade1e43fcd64311b` | 0/0 | 0/0 |
| hestia/mneme-cluster | `c2dcc059fd13bab68b3d84e9b3fdc3c27f5ed051f84b1d75c2b5b05ce9d959ef` | 0/0 | 0/0 |
| iris | `2cfa01c4b259bf787dbced191b5653e54557f3c1c8981b6c71f60eb153f62648` | 0/0 | 0/0 |
| iris/iris-befe | `8e115f3e09f8e975720f15dd7552f4dbb4e2e057383021e9dfd7377bdabae64f` | 0/0 | 0/0 |
| iris/iris-clinical | `6685e4ccb0812b6e96ebb7b123d774eb3b2b061027b25c57a8fd1f63122ce834` | 0/0 | 0/0 |
| iris/iris-console | `4dea904d7c7e263279fd928bd730d542ec8bda7f5b96b483ef1a3b29e737efdb` | 0/0 | 0/0 |
| iris/iris-administration | `3b7effb976641d0d486867d68675db2d275194160a7cc2043ccfcac53e372d46` | 0/0 | 0/0 |
| pylai | `2a199872faf58e81d20ae8145915cd092d6cadf441dc0b287bd5d784e4ecae06` | 0/0 | 0/0 |
| pylai/pylai-mllp-base | `d496c06045f36ad2c6a1c6fdf689a25b1ca6d6b6eb0564a05abe10813dcd4891` | 0/0 | 0/0 |
| pylai/pylai-mllp-in | `c80010da40d159700e418a1fa5fb34ed92ce78f9bd3abf84cbcd432463f3d7de` | 0/0 | 0/0 |
| pylai/pylai-mllp-out | `31a151445e51ca7a3e1305a85cb84c6640c7f7a6e0828c9f16d4fa88c3531577` | 0/0 | 0/0 |
| pylai/pylai-mllp-cli | `6a55a2f95f08a0465d7c83e3c0ffbbe09e5f93934810074451193471a5289d2c` | 0/0 | 0/0 |
| pylai/pylai-fhir-registry | `cd525f849c5f0da4e7b608c521ac97fde84e2a199f4dade53c5cafcc2877be74` | 0/0 | 0/0 |
| energeia | `8da842ad63dba4dcc09c1a909b4123e9cc9973dd5cfcb56773d114ea5a9c1a68` | 0/0 | 0/0 |
| energeia/erga | `bce2f9ebd5c70b1c556af3e00c5d69b1b90290486b8f5cdb618280cc4e35c347` | 0/0 | 0/0 |
| energeia/praxis | `7ea512472e8aafae3f95f9dfeaf5deb2d7cb385834c7034d2ef0ae018ca411a6` | 0/0 | 0/0 |
| energeia/ponos | `3aafcc2d867a813340f865ad0a7dd82f6fe16caef16bac50eb14c8dd1ee9f771` | 0/0 | 0/0 |
| energeia/ponos-cli | `6f73b069cf41cf164e57bcf05933990fa51cadf65bd3cd7e1ae901e1c0ef6571` | 0/0 | 0/0 |
| petasos | `3b99eb854fffdb0a6d34585448bfa4ef01548203e8bd5728a60d7189c3e8130f` | 0/0 | 0/0 |
| petasos/petasos-api | `3274def7bf7d9919d178decd9305cc1cf1265fe65f5a9c26a4fa37379e276be9` | 0/0 | 0/0 |
| petasos/petasos-core | `279cbac6508603d310a1a1b51518636acb0451686d871a583604d81ee2e9342e` | 0/0 | 0/0 |
| petasos/petasos-artemis | `d25d3fa4261890a0346b740efb49cd6d825e45b0f87dac5462163b1762ae8bd9` | 0/0 | 0/0 |
| petasos/petasos-test | `6408c83d2a784f2b4e86c853d9cd2a178dcfe14121f5c247e76a3e33f9043d7d` | 0/0 | 0/0 |
| agora | `4fe73f66aa05eebc78d2295748abca3683a353ec4318d942b55f951f587f210b` | 0/0 | 0/0 |
| agora/agora-api | `519e660082e36cece6678fc4cb4d57fc369afbb516b49cfca705df1ae736203c` | 0/0 | 0/0 |
| agora/agora-matrix | `2ef3a1545d111cf14cd2f7054ca33fbb5b3f8ba0ebfd010f3a1c87bbce37080e` | 0/0 | 0/0 |
| agora/agora-core | `5a0608b84a9282f7ef1d76f91492dbf0f3fb7a38cb8ae0ee3a93784a01c4eca9` | 0/0 | 0/0 |
| agora/agora-service | `2595d1f33b995564f27a0278893da8ba498f5a82326155c686d2882655d8cb28` | 0/0 | 0/0 |
| kleio/kleio-fhir | `66bfd483566a9f9c0f5472aa379eeb5f74c78aae466ea69d56de120b0d4dc930` | 1/7 | 0/0 |
| kleio/kleio-persistence | `19ba83e03b1de0be44fc82195555dab444e9a3e16cfadfc3ffdcb6378da142f3` | 10/35 | 0/0 |
| paradeigma | `5f11ee0573603a316d55592192b75bda27c17badd191ad378b77d905a23a41af` | 0/0 | 0/0 |
| paradeigma/paradeigma-common | `a079baabe5dc382172c366bb68eb02e4912648ab353731c69b4340006252a558` | 0/0 | 0/0 |
| paradeigma/paradeigma-pas | `b0aa32627ad2ca475d1a02985df189c5628b5fb85794d50740b2cd39e762dbf7` | 0/0 | 0/0 |
| paradeigma/paradeigma-emr | `12f7c64555f9147f6d23eb666399c341d110652d552c4c207c360337331a3470` | 0/0 | 0/0 |
| paradeigma/paradeigma-lms | `3acc0fea1511dc77f8b151ac0ddcdd8f87df804d1a51452fbb87bc3f82d996d6` | 0/0 | 0/0 |
| paradeigma/paradeigma-rispac | `15ef9fd02fd20b92a1bf60257db0fe35f7b0b45930aa0dcf984afe5dc36092ba` | 0/0 | 0/0 |
| paradeigma/paradeigma-scenarios | `90accc604356ed3e79bd53e5d131d3eae166d0533be4c359a22d341574248d38` | 0/0 | 0/0 |
| paradeigma/paradeigma-test | `50a5ce33a74cdadcd6440c1f1fd00c901f40f6a1651bb43d6cdf4f27c09b0715` | 0/0 | 0/0 |

### Test reports

Each digest identifies one XML report generated by the independent reactor. The counts are executions. Module summaries are excluded. Every listed suite had zero failures, errors and skips.

| Module | Runner | Suite | Cases | Seconds | Report SHA-256 |
| --- | --- | --- | ---: | ---: | --- |
| calliope | surefire | net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceConcurrencyTest | 6 | 0.012 | 70e49f2332bad1ef8f0baba4140834be36f151f7ab398fd68abba2c8e4524dd9 |
| calliope | surefire | net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceContractTest | 20 | 1.565 | c88933879284028aee2a4498418689d4acf568d6e888a3b8f7d38c13d233ba49 |
| calliope | surefire | net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentPropertiesTest | 23 | 0.755 | 488546e10485b8d0c3c2439f9e5187b518a2c118b9665c0f2836864fad57a10f |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.ArchiMateModelIncorporationInvariantTest | 2 | 0.002 | 9ce960978be13a1a313417cdb39ccaed61b6fd2ce9cbdadefe693af22b1a8662 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.DataConceptAspectTest | 4 | 0.002 | 8362ec9acc5d69c87b6e30512d6b89d21042dc48f4b04ae9d70dfddbcc32369d |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.DatatypesTest | 2 | 0.006 | 380e7ac58cff9cdbd9dbdbf98f7b869acc567a427596304b5a2c98ea34062ddf |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.ElementDigestEntryTest | 4 | 0.004 | 3f86ff9dacc78a7b719f98dda3fa56f6ba373e963c6db9740ea80dbf74fb89a0 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.ElementDigestIntegrationTest | 5 | 0.005 | 1f99fdf814191218b1ac96b4453bf71f025d4143eea06253e784ab147ca89856 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.ElementDigestMatchingTest | 4 | 0.004 | d6677805d7dc5f8a699ba8d94e27adde6f687509d3a2dcc3db942ff126cd95cf |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.ElementDigestTest | 5 | 0.002 | a58985c71060009249e1738fe631c390143aed1cefa05efff21b4194b1938b9d |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.ElementInspectionTest | 6 | 0.002 | 55b3644c133c0b995e9ac7845d03a401fb6c86e3a7ed1203d11863d41bb9e6d5 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.HierarchyTest | 4 | 0.01 | c9dda945dba4ee48251281618c5d6cc7af947a959dddb20c9adac81045d65c24 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.InternalReferenceTest | 3 | 0.003 | 2686edc4569c2f7fb7dfc57a9ce66af0ab25488e0452ae3ebae09e7eb1711fec |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.RelationshipTest | 3 | 0.005 | 0c4a12708d39bd07d838e496206b25afd5da59f06672dcae98dc7b1cbb15f3f4 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_01CodingTest | 1 | 0.001 | 9bcaaf1580e5a1531e09ae9dd666786586d19a5661e7ca6d54ff1805bbb30a77 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_02ContactNameTest | 2 | 0.001 | 300f019ae23deef9c988002496cb78f316baca7875e2e687dc7ebdc664e427b7 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_03ReferenceTest | 1 | 0.001 | da7cc87bec273d9228f9bc21c6371c9567d88dfe45d5e9dccfd44613c548352b |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_04MetadataTest | 3 | 0.006 | 6bc95d260e93910bdeaf1713abac6e706af769def94df218fa7dede3eecdc99a |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_05QuantityRangeTest | 2 | 0.003 | ea6bb66894cba9d679fa29e952745075ea294954eda5a260871b3cf54e663cf1 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_05RangePrecisionTest | 3 | 0.003 | 49d56aa6c9397ee11d7e2559f3f29cd1597d6f5e46d0f0d8e95fbb54d8eea6ee |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_06LeapPrecisionTest | 4 | 0.004 | 552d0fef021c623d07c201f3707dff3bff0b952ed31482844e84c906c2388c07 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_06TemporalTest | 2 | 0.001 | fd530924cad628a9f23c08df61a5657348007551f16fda94bb1474cb92736db8 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_07PositiveIntLexicalTest | 3 | 0.001 | d20594d2e2fb85a99315338c0602b4c0973262cd8eec6bd4691a01b2577c1c9d |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.CorrectiveI2_07PrimitiveFidelityTest | 2 | 0.001 | f5c3de1cd11e4ba98b1aa74c09dc316e55f3a12c03f89d8987b9b44865dbcac4 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.FhirR5CorrespondenceTest | 3 | 0.007 | 3b89d68daac8ebdca4573f34552b552399eac817499ec55f61d4d1775fc5a3e8 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.HealthcareDirectoryFixtureTest | 2 | 0.005 | a00d5f03775e90ce4ca589c707482ed32e76c43f58f4522a4a08b1392ec840c5 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.LaboratoryObservationFixtureTest | 1 | 0.001 | 71673a18939b074af4f6e81401aa6fedc3c37f187cbe64b6bbe52a8a43bbd80d |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.MetadataTest | 2 | 0.001 | 24c483f901136bbf91f415dc959430598a8d276a1f1bfb04b94e0cd2ba5ae58e |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.NamesContactsTest | 2 | 0.002 | 4766b44290de570712b0489f63a5bb5804fa7257111e5be235c7e3a202dccad9 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.PrimitiveValueTest | 3 | 0.002 | c0b1aaea2e983985ff9c48da1c2bace907150b178a805c6a86d347d551087640 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.QuantityTest | 2 | 0.004 | 43d5960e5882916bc7afda187ae14b72c4bb6bdef2bd557e308db32c35e2beee |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.ReferenceTest | 2 | 0.001 | 2c67cd806c74b804f3147383e74d76bfd48854a4d9ad89e338635315b3d4ce2b |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.TemporalTest | 3 | 0.003 | 844b45775c8e09deae67147c3abb2edca7818455ec90e18174a88a455869fa72 |
| calliope | surefire | net.fhirfactory.harmonia.model.cim.datatypes.TerminologyTest | 2 | 0.001 | b133e680a713017154bd3aa36a5ccdc8b70b4bfa216fac5ac7ec2779fcbc88e3 |
| calliope | surefire | net.fhirfactory.harmonia.model.configuration.ConfigurationDeclarationsTest | 8 | 0.006 | 4e1928398aabe4af4fe3223e56a2b787fa944e5f6d59876f6ae817ebb02019d5 |
| calliope | surefire | net.fhirfactory.harmonia.model.configuration.ConfigurationObjectTest | 2 | 0.002 | 3d2a9595f05867402179834be68ab75263f43112f9b33a2e58ff015c6d61ba9d |
| calliope | surefire | net.fhirfactory.harmonia.model.core.CalliopePackageBoundaryTest | 4 | 0.022 | da49d327c683cdf8322e0aa552b3d992ed752c8554988775121930b513517b5c |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.AuditParcelContentTest | 8 | 0.004 | 4c1131484f37106ba3dddb497d8e5b1fb00f9896cfeebfcb3eeb470cf1afe38c |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.AuditParcelTest | 8 | 0.008 | 6552ea348b8140d6d08296adcaf5bc84787d8dbda96ef869d048f92a6359fc14 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationMetadataTest | 10 | 0.007 | b852533628008ca517797b5f36d2ce08bc31b63f10f137526f09a34637e55c98 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationQualityTest | 8 | 0.004 | 99eec417287d6784916dc474d9bd9b39dc4daa10bd88058c8f95464ce2ef9a9e |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationRepresentationTest | 12 | 0.007 | b5965e2d747eb7ec525ed5e4dfc85c9d3e3a35c8b574fbba6c13647252b0957c |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationStructureTest | 4 | 0.038 | 15f37a29dfefd0353916078d47314b1f3be86d2928305467378cebc9e74bb548 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationUnitDigestMaskTest | 6 | 0.008 | 36d1b2985442e22bef6bb1d297e5b0f8d3a60c54f062bfb03127f68acb4d6dcd |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationUnitDigestRevisionTest | 5 | 0.003 | d94d8ed8e6c28456219ce9603ccfe026aa91a0231a786f842ec175e16cc94de1 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationUnitDigestTest | 7 | 0.005 | 37e66b790a7fb2075b056417afd07c4d7b8b474ff4847336b49a5206881c309b |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationUnitIdentityTest | 15 | 0.008 | 44492227ee0c5f44136d3197327e10e60fd0958d030081d0648780f31379f12f |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationUnitRelationshipTest | 12 | 0.009 | f63a242d4a5aa7ecbb22c68451d976f90f1b8f5f164d5909a474dedc1374df49 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationUnitRevisionTest | 9 | 0.012 | 7a0555b6d1ef14cefe28e92ad34f0a67903319f50b13b778e309b726dd2f79c5 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.InformationVocabularyTest | 156 | 0.059 | 93d947341f00f8ded47e3e4240ea1ed63b4ab24dceccccdbf89fcd9438cd823f |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.PragmaAdapterCompatibilityTest | 3 | 0.003 | 5fed2a4b5ae7b7fc933862132b1aad609f401d2f021046e75c73a008e034e65d |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.SingleRepresentationTest | 3 | 0.002 | 9397e4ce8d9ec8dbd16efc21fcea366d0cac4c531f3fc64f5d1633ef5dd65f37 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.information.entity.StandardDefinedTopicHierarchyTest | 1 | 0.001 | f144fefbe9d6ec1641603e1b20245f9df48ac7805002c055113892af8b58cf51 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.ConcurrencyTest | 1 | 0.007 | 03144dfe5a57a18f503bfbb2f4a4afa734a7b04dfc93897135ac058116926780 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.MaskCanonicalExpressionTest | 5 | 0.004 | d2e2531a8a19914904846108775c9b01153138c99f20c3f5fff91c3dfe803730 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.MatchDiagnosticsTest | 6 | 0.013 | ad6a47fd63cf1cc82b323511f17a276bf97a272b8629ad81796fcf4ada3a9706 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.NamingBoundaryTest | 3 | 0.004 | a3abb12664f1a618d5a9c32f152f6c696edf277677db743df2b29cf516006be5 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.NamingStructureTest | 8 | 0.029 | c4fa69e99bffc615f2bdf89e094de39b963cb41c6f47d4d69685912676906c26 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.NamingXmlCodecTest | 10 | 0.07 | 1ae9a067d0595fcfc6a89b13f5ab23929345552fd5b7c51c72b463f6c9737a77 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.ResourceBoundsTest | 8 | 0.038 | 2621f490d2b9077e137f411c40f84b60e6d1cdbc8b83d30f5436f7c8e24d5dfb |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.SerializationTest | 6 | 0.042 | 55c3efa458cc3d469fd0bee2bbcad166f124ca28cb7ad47140d91017fb4d9fe3 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.TopicBuilderTest | 9 | 0.012 | 768ec30830fb78ebe5e14f3d0f1e3666205ac45753ae8b553b103424b7b692e1 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.TopicCanonicalParserTest | 6 | 0.015 | 2cd0d3feb2540a25ef1d5994e3538dd4302f9f76e59e64906eae0b23f02f4cf5 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.TopicMaskTest | 7 | 0.013 | 674d75c7245389e6e20788cca106fec9eebd956a8ceabb7da879eaa786dbac98 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.TopicTest | 7 | 0.006 | 9930e7aa3eedfa6e37fe98819647e4b11ada3e2abdf20e463759c39c490065b2 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.VersionConstraintTest | 6 | 0.005 | 61c05d0895d3fef1ece449c96614983e13cc403a1cb71e5122a49b9f9c05d448 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.canonical.CanonicalParserTest | 4 | 0.01 | 468a9eb044c53c00b11630d74e528d7f83ed7a2de8ca3767fbfbcdc4f2b243c5 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.naming.matching.FieldPatternTest | 5 | 0.005 | d61b1d1eebdfb918bca767c8ce954b331f5ebab1e7f32241e63e6a2200d4430c |
| calliope | surefire | net.fhirfactory.harmonia.model.core.operations.entity.DeltionContractTest | 3 | 0.001 | bf616ccbd2975964438957b303f981b6b84926caa436b102843c96dd0ea4379c |
| calliope | surefire | net.fhirfactory.harmonia.model.core.operations.entity.datatypes.OperationalReferenceTest | 39 | 0.021 | 47f11ce3b40749f606aee489f0c18ce1af39c218af612f5bafe835185a4337d4 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.security.RoleRetrievalScopeTest | 3 | 0.004 | 0040057f2c2e2231050c8b16dfb02a8f6fe239bf242d1d79e417ae3ac9c21b18 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.security.ThemisSecurityModelTest | 6 | 0.008 | b9095b4400115d0cf7baf168d8aa7cd6e97cb9709e4c3632c598715cfcabb7d4 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.workflow.entity.DeltionMetadataTransitionTest | 13 | 0.059 | 6e11a58058684bbcf3e384c279f13b56e47c9eba4289f9e2ab8c58b66e329e53 |
| calliope | surefire | net.fhirfactory.harmonia.model.core.workflow.entity.PragmaAssemblyTest | 26 | 0.045 | 6097eab8e9a886a3f3561fed21a9e1414467bbfd212da9536e1732feb7c5b08f |
| calliope | surefire | net.fhirfactory.harmonia.model.operations.HeartbeatTest | 13 | 0.005 | b542e234f632492bba6e97ea494e7af12dfeaa2357d2976bae699475a3218be4 |
| calliope | surefire | net.fhirfactory.harmonia.model.operations.OperationalStateTest | 4 | 0.002 | 2f4ced46ba3d2b20226a08956d3af21b4d9bca02bf45abdbe6c2e59110680570 |
| themis/themis-api | surefire | net.fhirfactory.harmonia.themis.api.ThemisApiPackageBoundaryTest | 3 | 0.035 | 6407816d32656f32491cd2c948a0ba5a2a036c921d3e473f06c35c7e214bedd5 |
| themis/themis-api | surefire | net.fhirfactory.harmonia.themis.api.authorisation.GovernedOperationEnforcerTest | 2 | 0.016 | 92f986cba834c0a4c91c94ae7a081ce6caf194963fba9ae6bd8f9d89b1dae1cb |
| themis/themis-api | surefire | net.fhirfactory.harmonia.themis.api.authorisation.HostGuardPlanTest | 2 | 0.005 | 679726c231c462677497982def476e7d30abecde8ebb457ab835c04aee06a310 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.adjudication.InteractionContextEnforcementTest | 2 | 0.015 | 33231d6d584acd6a276a202a8c51038fe4a51b02bac7b46e3ff0e5f44e1110c5 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicationPlanTest | 27 | 0.018 | 1e25f29ed0eebea5ab2b22dc6d0d7cd2fff9881305fdd2ecc1f5dd79629975ae |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest | 13 | 0.011 | 6ca0f926770ded816e7519fb2222d4fb17521ba328e421edc1487f35613f7b2f |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.adjudication.TrustedFactsPlanTest | 21 | 0.013 | d3ee0551acdf86b0fc09ee6dafb53663bc8dd18108a07eb40df16a5a8fc0d408 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProviderTest | 2 | 0.015 | 2627c6fa38d9d4227efcba07a0968a50b5d2b768ac6a01559aaec73876490450 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodecTest | 1 | 0.045 | c08f38772e276e03608366cb3653b0c1ab420d7a5fe9b546d1d6fbaafa522048 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodecTest | 7 | 0.016 | 92119b94725e011cb7b65180ee945ddc8b68b41302e6e71d44b87e99dcbf9e45 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionTest | 1 | 0.032 | 668c4f28461cad162ff6ad355e7eaa75765dda6f4d3316627c96f7c5cda51bd9 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.snapshot.CryptographicAuthorityTest | 4 | 0.133 | 9a2443817aee59ea7a7a1f0d8982595b46be5bac3e890f66aedc5303bd0a347b |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGeneratorTest | 3 | 0.256 | dc93cc6538c310ddcbe593d811c699ef9d450cae0a86af604fa305d034ed1581 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.vocabulary.DictionaryRequestPlanTest | 7 | 0.025 | d7e6a9e20f0ab34d258d6a79cafe52e6029c80d15641c54bfebc5c223d128402 |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.vocabulary.ModuleBoundaryPlanTest | 1 | 0.005 | 1dd276f075309fca818e38aa5765986db1738e8be6231514916565b87092d4ca |
| themis/themis-core | surefire | net.fhirfactory.harmonia.themis.core.vocabulary.VocabularyPlanTest | 1 | 0.022 | 28faf9ae4d7337452378ab0b1388da02f66d6782f583cbf4eb531032fe6a7198 |
| themis/themis-satellite | surefire | net.fhirfactory.harmonia.themis.satellite.authority.RepresentativeGovernedHostTest | 8 | 0.061 | 055a8a5683b7d80da830f45b27f3735bd7385ca3643a36c5de763d6e7a8a201a |
| themis/themis-satellite | surefire | net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityPlanTest | 21 | 0.297 | f63c3e749663856e22433291d7b2610e6960263e7453f36a2afefae205aeeb27 |
| themis/themis-satellite | surefire | net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityStateTest | 5 | 0.057 | b818b86cf061028a5ab6139a109d9e45f8751d3bd69d5aabd013eb395d3ed58b |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthorityTest | 9 | 0.076 | 076c021817712cc4bdf61cc7d8ac68930aeadb751c2bcd688e7268e574443cb5 |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.distribution.JGroupsControlChannelTest | 1 | 5.634 | 653bca59c1460c8304ab3353308bb29029080eb8aa31fc8236acd3eea70a6b75 |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.identity.OidcJwtVerifierTest | 2 | 0.65 | 3f6b4037e8ca31cf03968133f8fecf2f837ddfde1d0170cceb19a9099c9f7261 |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournalTest | 6 | 0.025 | 1dd9d17427f412782580587a4f26930a06c471489716e17ab413f05aa8039943 |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.launch.CentralConfigurationTest | 39 | 0.151 | adc402066cfbd8f494aaa240e291280ab0b52e08cf440547f1add2abfeb80d9b |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGateTest | 5 | 0.04 | 7fe8bd552c8adc89407a16e2b968a10c1a9cd3ed35484abbd3f28b1d9e61fc68 |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbeTest | 4 | 2.559 | 90c70e5f98cbb78f14a402d882273a84e6c92e9a2c2f781848ae6311022d6e57 |
| themis/themis-central | surefire | net.fhirfactory.harmonia.themis.central.repository.ReleaseOccurrenceTest | 1 | 2.49 | b45771bbf87e48fe35ee660e88ca50528c4c73cd3e0c4c8182a0d4a6c1892665 |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapJournalReconciliationLiveIT | 1 | 21.351 | 240cbc9ea7957323f41c80c2ef93cad96ec8fbb5aca2a9b83597f155ec0fb581 |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.distribution.BootstrapBoundaryLiveIT | 1 | 25.049 | decc1a8cf6843b3a5a43c32284d5731f9a50d2eaab85eb9c071d6d0920384b9b |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.distribution.CentralProcessPlanLiveIT | 1 | 116.51 | 6541b644cc7471ded3732710c9b9e090f036a276836b72f6178eb4a3a2da1382 |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteLiveIT | 1 | 91.096 | 273850c9095df0e22a28a1e84a6362954ecfedb6a6cddf941ff2ac6e52ec6b80 |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.identity.KeycloakAuthenticationLiveIT | 1 | 23.17 | 4548a1e07819c7ea12dcbc63d31e07c334627e5ad947c47ccc64c32aa4ac6d95 |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbeLiveIT | 1 | 3.045 | d8896ec968435f141954080e86b69d59718dd9b8e24ad56fd2312ddeb30b86d1 |
| themis/themis-central | failsafe | net.fhirfactory.harmonia.themis.central.repository.ThemisPostgresHaLiveIT | 1 | 4.634 | 5d576172303943c69a4384ea2f7b58f76e5c5ed142b391ab190e23166cd999f9 |
| echo/echo-api | surefire | net.fhirfactory.harmonia.echo.api.event.LogEventFactoryTest | 2 | 0.004 | 3b5706e54509b9d5a9027d145face47b5c497d1b07b7ede9d08c0875d9383a7a |
| echo/echo-api | surefire | net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicyTest | 2 | 0.017 | 4f0fc40550e24ea00a0025e8effbf2895fec89a3e7fb8c5edc3f797d165c66d4 |
| echo/echo-api | surefire | net.fhirfactory.harmonia.echo.api.valuesets.LogSeverityTest | 1 | 0.025 | 1e30448d071df42acb9c3232570905b3838da91b32c1670b4c4926be1fc36c35 |
| echo/echo-api | surefire | net.fhirfactory.harmonia.echo.api.wire.LogWireCodecTest | 7 | 0.033 | bfca688011c44fabc390a630648acc16901a50a12b05ffe3ee150c3dac53d098 |
| echo/echo-satellite | surefire | net.fhirfactory.harmonia.echo.satellite.EchoSatelliteRuntimeTest | 1 | 0.006 | 4b627ae88758f864d74db82ff08e4706479865b810e84e1beaad5136e48b279f |
| echo/echo-satellite | surefire | net.fhirfactory.harmonia.echo.satellite.delivery.EventDeliveryServiceTest | 15 | 0.873 | 03ea0a0e7461d68eba4f680bbf86f0f4bbb81bea9c680761231782f2819ffa7f |
| echo/echo-satellite | surefire | net.fhirfactory.harmonia.echo.satellite.logging.LocalLoggerAppenderTest | 7 | 0.072 | a714e2694912ada0b439514eb09e97d8790121fd644be61f76aabd77710bc312 |
| echo/echo-satellite | surefire | net.fhirfactory.harmonia.echo.satellite.security.ThemisOperationAuthoriserTest | 2 | 0.051 | 18135c3681823861a8561b2836a1860c877ec5429907eaf808fd2038cf28055d |
| echo/echo-satellite | surefire | net.fhirfactory.harmonia.echo.satellite.transport.SatelliteLogMessageProvenanceTest | 3 | 0.045 | 6cdb6f25b292cbf96636582ac62212318b5dfdc2479dd472062080b799c99452 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.LogCentralRuntimeTest | 5 | 0.003 | e6b16bb17648d2d060154e74063c522594f48bd0f30db48a2818f53a4ee71101 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.launch.LogCentralConfigurationTest | 5 | 0.127 | 65929008645f1c1b5a476a86d5d4efa14b7b2e5c3f9b11e98525f73390844ff9 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.launch.LogCentralViewerStartupIsolationTest | 5 | 0.145 | 8b7ee3504c22573eff4a7b830db0ccbf868bafa85a3d23aac8ffa2e5d2354eb0 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.persistence.BoundedLossReportRegisterTest | 2 | 0.003 | 22313dc608a46da48883465cd69e76d7e488545e4afac8a8c5d907ce22b95383 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.persistence.LogCentralDuplicateReplayTest | 1 | 0.106 | 5af6ad122544ed3ac41a4848cce1d8ec064539eba0dfa0d5704396c6beeaf75a |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.persistence.LogCentralPermanentLossTest | 3 | 3.309 | dfc51fefd1bc500ddb0b30d484432148bbab56477c7c2d8e2873845d72445afc |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceServiceTest | 6 | 1.56 | 4710ff9cfdf20bf3871465f3260afe172e685125fd4104da7f8b0af8664a1527 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.persistence.LogCentralProductionLossReportingTest | 13 | 2.857 | c08aa3b7a405a4fa5c88e3e96942b58e115b29a71c440770a5c78fef3cd79b63 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.persistence.PermanentLossCoordinatorTest | 2 | 0.004 | 1c13134a886c0cd5e69db6c851ed95e2add8ff45f5a2874735cef40cb646ca51 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.privacy.ContextualOpaqueIdentifierPrivacyTest | 23 | 0.044 | 6de58477ca88cac39340346134de047d19b6cbad918adf7c3d2c04f043296ee6 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.provenance.LegacyLogEventSignedContentTest | 1 | 0.002 | 2f272ecf67f8236fbe3e324c6ec931c3e3c65c84d125604c9ca72e92aba61af2 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.retrieval.LogCentralReaderCredentialRecoveryTest | 1 | 23.718 | e53d9176b02540863636eba27fcc4b07502419d87c76cb59a000fc2e6999c9ce |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.retrieval.LogEventGrafanaDashboardTest | 1 | 0.007 | 61d0b837248332b21de985227f99b81fd556f9da770a958c7dfb80e2c4e0aa51 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.retrieval.LogEventQueryServicePostgreSQLBoundaryTest | 8 | 2.91 | 2763a21a517073332499ea024a6175c809d404b5de8550cb009bd2f8542f9b54 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.retrieval.LogEventQueryServiceTest | 11 | 0.035 | aafade4f378a08c6c5d4463a281602e3b38e66259a19dda86fd23d37d1bedfa4 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.retrieval.LogRetrievalHttpServerTest | 12 | 0.353 | 42ebd8d529faeaf56dde5cdf15454259462b02e2d5e8b34cceeee22195b1145f |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.retrieval.RetrievalScopeIntersectionTest | 4 | 0.004 | 4f75d2521fff296656e2f234a191274f1905460e819624cce3c4f7458a61c025 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.transport.CentralLogMessageProvenanceTest | 2 | 0.006 | 26ef55f5a3873763294a30ebb5a511f6f24876d29680f0959d4d90f544fbf6e4 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.transport.JGroupsLogCentralReceiverTest | 1 | 11.601 | 12598fa438a564422e5b010b1bbba4ebc1bf5f72d873c954bdaa082b8e3a8160 |
| echo/echo-central | surefire | net.fhirfactory.harmonia.echo.central.transport.LogCentralEventAdmissionTest | 6 | 1.428 | 24e760dd7a0470376dd7461cc5817e03f2f06b10c2ca2bb7a3cc01484c472546 |
| kybernetes/kybernetes-api | surefire | net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirectiveTest | 2 | 0.008 | 9335fcf170b5ae52e14b857216ddc60d990d9c46e439949231e0f1be30cd4fd5 |
| kybernetes/kybernetes-api | surefire | net.fhirfactory.harmonia.kybernetes.api.domain.KybernetesContractTest | 5 | 0.008 | bc2f84d6751d4f79a3761b92aee5fd8935bfc1351512cb60d4ecf996ae5cba62 |
| kybernetes/kybernetes-api | surefire | net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogueTest | 1 | 0.009 | 86f9d1a8f59c4ff32770c5b7822e2c0a66d44c4dcef3e11bafbd1a12fb3bce4e |
| kybernetes/kybernetes-api | surefire | net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodecTest | 2 | 0.052 | c0ec3b1922a477d5a97448cda20f6a56c6315758c8cdd89c99660606abd7869c |
| kybernetes/kybernetes-host | surefire | net.fhirfactory.harmonia.kybernetes.host.launch.KybernetesHostLaunchSupportTest | 3 | 0.042 | a672ff4fe81f92311749a2e88fe0b0567872d4ff138e211b9ff0bd21f3a8b3f6 |
| kybernetes/kybernetes-host | surefire | net.fhirfactory.harmonia.kybernetes.host.themis.HostThemisCompositionTest | 5 | 0.025 | c2d216abda2df101e029ae847027a35c37c49308e1fccf654ec16503fd7017de |
| kybernetes/kybernetes-host | surefire | net.fhirfactory.harmonia.kybernetes.host.themis.KybernetesPolicyCorrespondenceTest | 3 | 0.045 | cb5e37c7330eeda87e4052a9c717286f44d51f28305186254798f3324dfc6fc4 |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.AuditCaptureOutcomeObserverTest | 4 | 0.007 | 7e6d2d1ff2548ec650b2885ebb6f523c14735f65835a8a07b7e45b6d212bfeb5 |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.KybernetesAgentCentralLossTest | 1 | 0.003 | 904993b315f281c77e620def7a3d4053a02ffb0f6919b07ec37a579b9cc4a70e |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.KybernetesAgentTest | 4 | 0.037 | bd7c743942ad51f40537124529e499b2cf37dbef0fd64c45e1f250b25693ab49 |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGateTest | 22 | 0.07 | 9a0bcdcee3f87b817d4214b8a50978ee22438b35dd8c5be0344dd2ebc3e41f2d |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentConfigurationTest | 3 | 0.029 | 5d0dc1e6ef8e30fedc07ce4db703cf49c0043132e56100f837aa48387f2e57c6 |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.mesh.JGroupsAgentStateListenerTest | 1 | 5.646 | e4975546e76624cc20918fa0518a9d6cecaa0750e06515d57b81691e234140ae |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesEchoOperationalObserverTest | 4 | 0.114 | 3687f6dd2a4479fb95443602f39fe53b40796da168877ff1ce9f0bdf8387ec2b |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesHttpStateClientTest | 6 | 0.064 | 386c25da625c74d09254d15e220c9f4c8d48014906ca7818aba56a4a9c3a3ba8 |
| kybernetes/kybernetes-agent | surefire | net.fhirfactory.harmonia.kybernetes.agent.mesh.MultiCentralAgentControlClientTest | 5 | 0.075 | a0e8c028db91f2b87dd344eb078ea9716449f5a569b57f26a4fea89bf9cde9e8 |
| kleio/kleio-core | surefire | net.fhirfactory.harmonia.kleio.core.AuditAgentTest | 8 | 0.062 | 3e9ea62865c48ddd947c6ea200c2bcd30a2afbeb5df96adf0bb74339fd1e44e2 |
| kleio/kleio-core | surefire | net.fhirfactory.harmonia.kleio.core.AuditParcelCodecTest | 8 | 0.11 | d71f9b5cb837b55f3253bdd13bf38bf448fcfbb5318fa5d1c33cfc4cf364df71 |
| kleio/kleio-core | surefire | net.fhirfactory.harmonia.kleio.core.AuditPersistenceResultTest | 2 | 0.004 | db78e496a59c6b60bfa4832ef7f9120b0562bbc8111a8a99dc4d573d58aff200 |
| kleio/kleio-core | surefire | net.fhirfactory.harmonia.kleio.core.AuditTimingTest | 1 | 0.017 | ae75f1fb57bc05d6cf8ec64250857e27a811d3c14fb420b84b5a5e0d4f8ad923 |
| kleio/kleio-core | surefire | net.fhirfactory.harmonia.kleio.core.transport.AuditFramesTest | 2 | 0.111 | f047114f88cac4dd7892a3a8a63f87e664006a4bcac2473e1770c2191daa647f |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.DatabaseIndependentHaltRecoveryTest | 2 | 0.009 | e7e1e224a90ed1afd6ac2f232b234d7edad212c10837578a2c5ec85fe4235d6f |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.control.CompositeRecoveryVerifierTest | 9 | 0.089 | 81ba4866c2519b111174ddfca3cdeb22d1b4be03f6f3a420fb29f65fa5445d62 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.control.IntegrityMeshTest | 1 | 6.002 | 94911892ed892b93cf56ff26760dfe00219fa668c0d748bcf3e6dcb4a054f21d |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.control.PermissionAuthorityTest | 5 | 0.021 | 6c296e4af0fdc35cb480305d977d173e32eed661462daf12fd0351bf6d8598ef |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseIndependentHaltCoordinatorTest | 4 | 0.011 | ded77fb363a1c10ee8b56dfef39f67a3628c943273f0d5142aa534cbc50d07f6 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.halt.PairLossQualifierTest | 5 | 0.003 | c43afc4667d680d9a7faf625c2cc84981f204adfe3cbf638562761d4b7c4c800 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.halt.PostgresMemberProbeTest | 2 | 0.007 | afc9ed780cb5568698b27ab1bd4a40bef7d30206cce3dab05d36a2a7d4eeac1c |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.halt.PostgresProbeEvidenceRegistryTest | 2 | 0.009 | 462fe9cb4cc6526fce62f68f7e24f77a4ef5a6df5618e62bc11271c420a2e684 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.halt.PostgresTimelineFenceTest | 4 | 0.005 | b17a680e412f2b84eb5631f80bd87afb8369ad9e854f6405cce8521aed6700cb |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.http.KybernetesHttpStateContractTest | 4 | 0.07 | 04efa8ff994901129adda08d09e97ac918fc3463206832b4e556118f5c208793 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.http.KybernetesMetricsRoutesTest | 1 | 0.008 | edb48ec39ab8d398a5b4bab21c08b06c7f439b786345c8cc0f0070c35a88ff58 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralConfigurationTest | 2 | 0.012 | bd19a364da40da05b94bf05bd211ffa00057222d9364d6512478d6718bb7f228 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.launch.ThemisAuditCaptureTest | 2 | 0.075 | c5cfb459dc2f5fc63fa4081256cfbf416d560a56c4a3d7dec457869f669f8541 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessorTest | 10 | 0.007 | 78a7990cb880c7cbf188efaaa379fa79014a4cebec62f25ee9251cb02dd3961c |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceRegistryTest | 6 | 0.015 | 1098d82010f99b11bbaa107bbba57abc209f17aca44024f01694b6ee0c2ac4f9 |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.state.StateCacheTest | 1 | 0.002 | e1d8646f348b7ee2679315174b99860b38eca130ff53f4840b019690bfeacbfc |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconcilerTest | 6 | 0.008 | c108c2e81a16990020d3b24c87ea32104dd0501da093e915c60d0cb9a8241f9a |
| kybernetes/kybernetes-central | surefire | net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodecTest | 3 | 0.044 | 6966783703168a567406c451f4ae83bd9eb882df5174f7692a0997870ba3b79d |
| kybernetes/kybernetes-central | failsafe | net.fhirfactory.harmonia.kybernetes.central.halt.PostgresHaFailoverLiveIT | 4 | 3.267 | 1b9fda938cba5f2c21b188f5779cf5089ee63ac6299b29dd27e0a29b654b81ec |
| kybernetes/kybernetes-central | failsafe | net.fhirfactory.harmonia.kybernetes.central.repository.TargetRevisionStoreLiveIT | 7 | 2.137 | ce000308374adecd61296f5acd2f5dfca29a45ef349192d1686b4d4e177daece |
| kybernetes/kybernetes-central | failsafe | net.fhirfactory.harmonia.kybernetes.central.security.HostLocalThemisAuthorisationLiveIT | 7 | 52.835 | 198bb689a80f47aac1ef43357e0f0ad205670a2651eaf7047357c96325bfc11a |
| kybernetes/kybernetes-central | failsafe | net.fhirfactory.harmonia.kybernetes.central.security.KleioInvocationLiveIT | 2 | 23.272 | 78cf13761003855ad6138a9f1b5729fb584886b099d9f2cba763bac8ea3d4621 |
| kybernetes/kybernetes-central | failsafe | net.fhirfactory.harmonia.themis.central.distribution.KleioAgentAuthorityLiveIT | 1 | 30.918 | 65c1d0c3ea445fcca4c212378f981548467fbd7f3be9805f06805135146cc4e9 |
| kybernetes/kybernetes-central | failsafe | net.fhirfactory.harmonia.themis.central.distribution.KybernetesDistributedControlPlaneLiveIT | 1 | 66.744 | 9059bbf98f53f14ba6c7c506c0430fadc702381cef34e3e659c0fe8a0d7d10dc |
| kleio/kleio-fhir | surefire | net.fhirfactory.harmonia.kleio.fhir.AuditEventMapperTest | 7 | 7.244 | 6c8e36b3300fb6c5172997dc0ddc2dbd272f0df52cd7a18d12fc1c85f3752e67 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.AuditCustodyTest | 1 | 4.07 | 207683965b4bd1cd9dc1044d06f55a6f6554322af58a244d768fedbe66df9d3a |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.AuditEnforcementTest | 4 | 8.511 | 4e6f1db5b7ce108ff80ff49d0f5af2256531cf88d761fc1607f5866b9cc4f9e7 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.AuditReconstructionTest | 2 | 9.511 | a0f41a778d7f470490c51810e47fa369121600c0193f26db03a834801e63939d |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.AuditResourceBoundaryTest | 3 | 0.604 | 35db2e035e055d42ac435d9bd890b190689521bc17ad94b5fe679609425963a6 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.AuditStoreBoundaryTest | 4 | 1.967 | 82ab362e456744965e2aefb25f78dcca7521429798100f01744f015b46c2dcc6 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.CentralCapacityTest | 4 | 0.915 | c8a134a3cb49aad1560c7705776a042ef7404d6446f14ab016f6de3376072913 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.KleioPersistenceStartupConfigurationTest | 4 | 0.018 | 41175bd608661a3656afa7388a87bcc2c89f8b9d73e2e11b261d27e711bdbb85 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditEventStoreIntegrationTest | 11 | 2.971 | fcde9e296218f9a822be1b4252377bc3d1a187aa0b9c22d562b4751c3c0ab387 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.ProcessAuditDeliveryTest | 1 | 8.727 | fae563b482ba3e44a00fe1ae9f73fb93faa83d80a2c5f0ae0dc2a9ae59f0f5f1 |
| kleio/kleio-persistence | surefire | net.fhirfactory.harmonia.kleio.persistence.ProtectedAuditDeliveryTest | 1 | 13.141 | dbc43af0574409e52cc089c93dd421694a02c683a3f0490130a5f40980fc3346 |

### Selected elapsed observations

```text
1.0 [INFO] Building Harmonia Platform Parent 0.1.0-SNAPSHOT                  [1/61]
1.0 [INFO] Building Harmonia :: Calliope (Canonical Model & Schema Library) 0.1.0-SNAPSHOT [2/61]
7.76 [INFO] Building Harmonia :: Themis (Policy & Authorisation Subsystem) 0.1.0-SNAPSHOT [3/61]
7.76 [INFO] Building Harmonia :: Themis API (Contracts & Domain Model) 0.1.0-SNAPSHOT [4/61]
8.26 [INFO] Building Harmonia :: Themis Core (Policy Evaluator & Engine) 0.1.0-SNAPSHOT [5/61]
9.51 [INFO] Building Harmonia :: Themis Satellite (Local Policy Enforcement) 0.1.0-SNAPSHOT [6/61]
10.51 [INFO] Building Harmonia :: Themis Central (Authoritative Policy Repository) 0.1.0-SNAPSHOT [7/61]
23.51 [INFO] Running net.fhirfactory.harmonia.themis.central.distribution.BootstrapBoundaryLiveIT
48.53 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 25.05 s -- in net.fhirfactory.harmonia.themis.central.distribution.BootstrapBoundaryLiveIT
48.53 [INFO] Running net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteLiveIT
139.83 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 91.10 s -- in net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteLiveIT
139.83 [INFO] Running net.fhirfactory.harmonia.themis.central.distribution.CentralProcessPlanLiveIT
256.14 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 116.5 s -- in net.fhirfactory.harmonia.themis.central.distribution.CentralProcessPlanLiveIT
256.14 [INFO] Running net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapJournalReconciliationLiveIT
277.66 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 21.35 s -- in net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapJournalReconciliationLiveIT
277.66 [INFO] Running net.fhirfactory.harmonia.themis.central.identity.KeycloakAuthenticationLiveIT
300.67 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 23.17 s -- in net.fhirfactory.harmonia.themis.central.identity.KeycloakAuthenticationLiveIT
300.67 [INFO] Running net.fhirfactory.harmonia.themis.central.repository.ThemisPostgresHaLiveIT
305.42 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.634 s -- in net.fhirfactory.harmonia.themis.central.repository.ThemisPostgresHaLiveIT
305.42 [INFO] Running net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbeLiveIT
308.42 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.045 s -- in net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbeLiveIT
308.92 [INFO] Building Harmonia :: Echo Logging 0.1.0-SNAPSHOT                  [8/61]
308.92 [INFO] Building Harmonia :: Echo API 0.1.0-SNAPSHOT                      [9/61]
309.17 [INFO] Building Harmonia :: Echo Satellite 0.1.0-SNAPSHOT               [10/61]
310.67 [INFO] Building Harmonia :: Echo Central 0.1.0-SNAPSHOT                 [11/61]
359.96 [INFO] Building Harmonia :: Kybernetes Operational Management 0.1.0-SNAPSHOT [12/61]
359.96 [INFO] Building Harmonia :: Kybernetes API 0.1.0-SNAPSHOT               [13/61]
360.46 [INFO] Building Harmonia :: Kybernetes :: Host Composition 0.1.0-SNAPSHOT [14/61]
360.96 [INFO] Building Harmonia :: Kybernetes Deployment Agent 0.1.0-SNAPSHOT  [15/61]
367.96 [INFO] Building Harmonia :: Kleio (Audit & Provenance Subsystem) 0.1.0-SNAPSHOT [16/61]
367.96 [INFO] Building Harmonia :: Kleio Core (Audit & Provenance Foundation) 0.1.0-SNAPSHOT [17/61]
368.96 [INFO] Building Harmonia :: Kybernetes Central Engine 0.1.0-SNAPSHOT    [18/61]
377.22 [INFO] Running net.fhirfactory.harmonia.themis.central.distribution.KleioAgentAuthorityLiveIT
408.24 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 30.92 s -- in net.fhirfactory.harmonia.themis.central.distribution.KleioAgentAuthorityLiveIT
408.24 [INFO] Running net.fhirfactory.harmonia.themis.central.distribution.KybernetesDistributedControlPlaneLiveIT
474.78 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 66.74 s -- in net.fhirfactory.harmonia.themis.central.distribution.KybernetesDistributedControlPlaneLiveIT
474.78 [INFO] Running net.fhirfactory.harmonia.kybernetes.central.halt.PostgresHaFailoverLiveIT
478.03 [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.267 s -- in net.fhirfactory.harmonia.kybernetes.central.halt.PostgresHaFailoverLiveIT
478.03 [INFO] Running net.fhirfactory.harmonia.kybernetes.central.security.KleioInvocationLiveIT
501.54 [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 23.27 s -- in net.fhirfactory.harmonia.kybernetes.central.security.KleioInvocationLiveIT
501.54 [INFO] Running net.fhirfactory.harmonia.kybernetes.central.security.HostLocalThemisAuthorisationLiveIT
554.32 [INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 52.83 s -- in net.fhirfactory.harmonia.kybernetes.central.security.HostLocalThemisAuthorisationLiveIT
554.32 [INFO] Running net.fhirfactory.harmonia.kybernetes.central.repository.TargetRevisionStoreLiveIT
556.32 [INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.137 s -- in net.fhirfactory.harmonia.kybernetes.central.repository.TargetRevisionStoreLiveIT
556.82 [INFO] Building Harmonia :: Hestia :: Data Services (Mnemosyne & Mneme) 0.1.0-SNAPSHOT [19/61]
556.82 [INFO] Building Harmonia :: Hestia :: Mnemosyne API (Authoritative Persistence Port & Models) 0.1.0-SNAPSHOT [20/61]
556.82 [INFO] Building Harmonia :: Mnemosyne :: Clinical JPA Server (FHIR R5) 0.1.0-SNAPSHOT [21/61]
556.82 [INFO] Building Harmonia :: Mnemosyne :: Operations JPA Server 0.1.0-SNAPSHOT [22/61]
556.82 [INFO] Building Harmonia :: Mnemosyne :: Operations CLI 0.1.0-SNAPSHOT  [23/61]
556.82 [INFO] Building Harmonia :: Mneme :: Persistence (Store SPI) 0.1.0-SNAPSHOT [24/61]
556.82 [INFO] Building Harmonia :: Mneme :: Cluster (In-Memory Data Grid) 0.1.0-SNAPSHOT [25/61]
556.82 [INFO] Building Harmonia :: Iris :: Presentation Services 0.1.0-SNAPSHOT [26/61]
556.82 [INFO] Building Harmonia :: Iris :: Iris BEFE (Backend-For-Frontend) 0.1.0-SNAPSHOT [27/61]
556.82 [INFO] Building Harmonia :: Iris :: Iris Clinical (Vue 3 + TypeScript) 0.1.0-SNAPSHOT [28/61]
556.82 [INFO] Building Harmonia :: Iris :: Iris Console (Vue 3 + TypeScript) 0.1.0-SNAPSHOT [29/61]
556.82 [INFO] Building Harmonia :: Iris :: Iris Administration (Vue 3 + TypeScript) 0.1.0-SNAPSHOT [30/61]
556.82 [INFO] Building Harmonia :: Pylai (Interface / Gateway Services) 0.1.0-SNAPSHOT [31/61]
556.82 [INFO] Building Harmonia :: Pylai :: MLLP Gateway Base 0.1.0-SNAPSHOT   [32/61]
556.82 [INFO] Building Harmonia :: Pylai :: MLLP Gateway Inbound 0.1.0-SNAPSHOT [33/61]
556.82 [INFO] Building Harmonia :: Pylai :: MLLP Gateway Outbound 0.1.0-SNAPSHOT [34/61]
556.82 [INFO] Building Harmonia :: Pylai :: MLLP Gateway CLI 0.1.0-SNAPSHOT    [35/61]
556.82 [INFO] Building Harmonia :: Pylai :: FHIR Provider Registry Gateway 0.1.0-SNAPSHOT [36/61]
556.82 [INFO] Building Harmonia :: Energeia (Workflow Services) 0.1.0-SNAPSHOT [37/61]
556.82 [INFO] Building Harmonia :: Energeia :: Erga (Task Processing Activities) 0.1.0-SNAPSHOT [38/61]
556.82 [INFO] Building Harmonia :: Energeia :: Praxis (Task Sequence Definitions & Structure) 0.1.0-SNAPSHOT [39/61]
556.82 [INFO] Building Harmonia :: Energeia :: Ponos (WorkEngine Execution Framework) 0.1.0-SNAPSHOT [40/61]
557.07 [INFO] Building Harmonia :: Energeia :: Ponos CLI 0.1.0-SNAPSHOT        [41/61]
557.07 [INFO] Building Harmonia :: Petasos (Messaging & Event Transport) 0.1.0-SNAPSHOT [42/61]
557.07 [INFO] Building Harmonia :: Petasos :: API 0.1.0-SNAPSHOT               [43/61]
557.07 [INFO] Building Harmonia :: Petasos :: Core 0.1.0-SNAPSHOT              [44/61]
557.07 [INFO] Building Harmonia :: Petasos :: Artemis Adapter 0.1.0-SNAPSHOT   [45/61]
557.07 [INFO] Building Harmonia :: Petasos :: Test Suite 0.1.0-SNAPSHOT        [46/61]
557.07 [INFO] Building Harmonia :: Agora (Matrix & Synapse Collaboration Gateway) 0.1.0-SNAPSHOT [47/61]
557.07 [INFO] Building Harmonia :: Agora :: API 0.1.0-SNAPSHOT                 [48/61]
557.07 [INFO] Building Harmonia :: Agora :: Matrix 0.1.0-SNAPSHOT              [49/61]
557.07 [INFO] Building Harmonia :: Agora :: Core 0.1.0-SNAPSHOT                [50/61]
557.08 [INFO] Building Harmonia :: Agora :: Service 0.1.0-SNAPSHOT             [51/61]
557.08 [INFO] Building Harmonia :: Kleio (FHIR Mapper) 0.1.0-SNAPSHOT          [52/61]
565.08 [INFO] Building Harmonia :: Kleio (Durable Persistence) 0.1.0-SNAPSHOT  [53/61]
565.08 [INFO] --- maven-clean-plugin:2.5:clean (default-clean) @ kleio-persistence ---
565.08 [INFO] --- maven-resources-plugin:2.6:resources (default-resources) @ kleio-persistence ---
565.08 [INFO] --- maven-compiler-plugin:3.13.0:compile (default-compile) @ kleio-persistence ---
565.33 [INFO] --- maven-resources-plugin:2.6:testResources (default-testResources) @ kleio-persistence ---
565.33 [INFO] --- maven-compiler-plugin:3.13.0:testCompile (default-testCompile) @ kleio-persistence ---
565.33 [INFO] --- maven-surefire-plugin:3.2.5:test (default-test) @ kleio-persistence ---
565.83 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.AuditResourceBoundaryTest
566.33 [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.604 s -- in net.fhirfactory.harmonia.kleio.persistence.AuditResourceBoundaryTest
566.33 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.KleioPersistenceStartupConfigurationTest
566.33 [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in net.fhirfactory.harmonia.kleio.persistence.KleioPersistenceStartupConfigurationTest
566.33 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.AuditEnforcementTest
574.83 [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.511 s -- in net.fhirfactory.harmonia.kleio.persistence.AuditEnforcementTest
574.83 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.CentralCapacityTest
575.84 [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.915 s -- in net.fhirfactory.harmonia.kleio.persistence.CentralCapacityTest
575.84 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.AuditReconstructionTest
585.34 [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 9.511 s -- in net.fhirfactory.harmonia.kleio.persistence.AuditReconstructionTest
585.34 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.ProtectedAuditDeliveryTest
598.6 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 13.14 s -- in net.fhirfactory.harmonia.kleio.persistence.ProtectedAuditDeliveryTest
598.6 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.AuditCustodyTest
602.6 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.070 s -- in net.fhirfactory.harmonia.kleio.persistence.AuditCustodyTest
602.6 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditEventStoreIntegrationTest
605.6 [INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.971 s -- in net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditEventStoreIntegrationTest
605.6 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.ProcessAuditDeliveryTest
614.36 [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.727 s -- in net.fhirfactory.harmonia.kleio.persistence.ProcessAuditDeliveryTest
614.36 [INFO] Running net.fhirfactory.harmonia.kleio.persistence.AuditStoreBoundaryTest
616.36 [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.967 s -- in net.fhirfactory.harmonia.kleio.persistence.AuditStoreBoundaryTest
616.61 [INFO] --- maven-jar-plugin:3.4.1:jar (default-jar) @ kleio-persistence ---
616.61 [INFO] Building Harmonia :: Paradeigma (HL7 v2 Reference Exemplar) 0.1.0-SNAPSHOT [54/61]
616.61 [INFO] Building Harmonia :: Paradeigma :: Common 0.1.0-SNAPSHOT         [55/61]
616.61 [INFO] Building Harmonia :: Paradeigma :: PAS Simulator 0.1.0-SNAPSHOT  [56/61]
unclocked [INFO] Building Harmonia :: Paradeigma :: EMR Simulator 0.1.0-SNAPSHOT  [57/61]
unclocked [INFO] Building Harmonia :: Paradeigma :: LMS Simulator 0.1.0-SNAPSHOT  [58/61]
unclocked [INFO] Building Harmonia :: Paradeigma :: RIS-PAC Simulator 0.1.0-SNAPSHOT [59/61]
unclocked [INFO] Building Harmonia :: Paradeigma :: Scenario Engine 0.1.0-SNAPSHOT [60/61]
unclocked [INFO] Building Harmonia :: Paradeigma :: Test Suite 0.1.0-SNAPSHOT     [61/61]
```
