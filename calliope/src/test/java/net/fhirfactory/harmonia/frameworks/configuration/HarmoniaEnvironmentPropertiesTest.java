/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.tools.DiagnosticCollector;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies strict environment parsing, absence semantics, subprocess boundaries, and safe failures. */
class HarmoniaEnvironmentPropertiesTest {
    private static final String PROBE_CLASS =
            "net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentProbe";

    @Test
    @DisplayName("CALLIOPE-ENV-0001.01")
    void env0001_01_turkishDefaultLocaleDoesNotChangeEnvironmentKeyNormalization() throws Exception {
        ProbeResult result = runProbe("turkish", Map.of("I_SITE_ID", "site-probe"));
        assertEquals(0, result.exitCode());
        assertTrue(result.stdout().contains(HarmoniaEnvironmentProbe.CONTROL));
        assertTrue(result.stderr().contains(HarmoniaEnvironmentProbe.CONTROL));
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0001.02")
    void env0001_02_eachPeriodAndHyphenBecomesAnUnderscore() {
        AtomicReference<String> requestedKey = new AtomicReference<>();
        HarmoniaEnvironmentProperties properties = new HarmoniaEnvironmentProperties(key -> {
            requestedKey.set(key);
            return "present";
        });

        assertEquals("present", properties.getMandatoryString("a.-b_c"));
        assertEquals("A__B_C", requestedKey.get());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.01")
    void env0002_01_absentMandatoryValuesHaveDistinctMissingOutcomes() throws Exception {
        ProbeResult result = runProbe("missing", Map.of());
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.02")
    void env0002_02_absentOptionalValuesReturnExplicitTypedDefaults() throws Exception {
        ProbeResult result = runProbe("defaults", Map.of());
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.03")
    void env0002_03_paddedStringsArePreservedForMandatoryAndOptionalReads() throws Exception {
        String value = "  supplied with padding \t";
        ProbeResult result = runProbe("padded", Map.of("PADDED_STRING", value));
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.05")
    void env0002_05_emptyTypedValuesAreInvalidRatherThanMissingOrDefaulted() throws Exception {
        ProbeResult result = runProbe("empty-typed", Map.of(
                "EMPTY_BOOLEAN", "", "EMPTY_INTEGER", "", "EMPTY_ENUM", ""));
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.06")
    void env0002_06_presentEmptyMandatoryStringIsInvalid() throws Exception {
        ProbeResult result = runProbe("empty-mandatory", Map.of("EMPTY_STRING", ""));
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.07")
    void env0002_07_presentEmptyOptionalStringIsNotReplacedByItsDefault() throws Exception {
        ProbeResult result = runProbe("empty-optional", Map.of("EMPTY_STRING", ""));
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.08")
    void env0002_08_whitespaceOnlyMandatoryStringIsInvalid() throws Exception {
        ProbeResult result = runProbe("blank-mandatory", Map.of("BLANK_STRING", " \t  "));
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0002.09")
    void env0002_09_whitespaceOnlyOptionalStringIsPreservedVerbatim() throws Exception {
        ProbeResult result = runProbe("blank-optional", Map.of("BLANK_STRING", " \t  "));
        assertEquals(0, result.exitCode());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0003.01")
    void env0003_01_booleanParserAcceptsMixedAsciiCaseTokens() {
        Map<String, String> values = Map.of("FIRST", "TrUe", "SECOND", "FALSE");
        HarmoniaEnvironmentProperties properties = properties(values);
        assertEquals(Boolean.TRUE, properties.getOptionalBoolean("first", false));
        assertEquals(Boolean.FALSE, properties.getMandatoryBoolean("second"));
        assertEquals(Boolean.TRUE, properties.getMandatoryBoolean("first"));
        assertEquals(Boolean.FALSE, properties.getOptionalBoolean("second", Boolean.TRUE));
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0003.02")
    void env0003_02_booleanParserRejectsAliasesAndPaddingWithoutFallback() {
        for (String token : List.of("yes", "1", " false ", " true", "true ", "FALSE\t", "0", "no")) {
            var properties = properties(Map.of("VALUE", token));
            assertInvalid(() -> properties.getMandatoryBoolean("value"));
            assertInvalid(() -> properties.getOptionalBoolean("value", false));
        }
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0004.01")
    void integerBoundaries() {
        for (String token : List.of("+17", "0", "-2147483648", "2147483647")) {
            var properties = properties(Map.of("VALUE", token));
            assertEquals(Integer.valueOf(token), properties.getMandatoryInteger("value"));
            assertEquals(Integer.valueOf(token), properties.getOptionalInteger("value", 42));
        }
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0004.02")
    void overflowFailsBothWays() {
        for (String token : List.of("-2147483649", "2147483648")) {
            assertInvalidInteger(token);
        }
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0004.03")
    void malformedIntegersFailBothWays() {
        for (String token : List.of("1.5", "0x10", "+", "-", " 17", "17 ", "１２")) {
            assertInvalidInteger(token);
        }
    }

    private static void assertInvalidInteger(String token) {
        var properties = properties(Map.of("VALUE", token));
        assertInvalid(() -> properties.getMandatoryInteger("value"));
        assertInvalid(() -> properties.getOptionalInteger("value", 42));
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0005.01")
    void env0005_01_enumNamesUseTheRequestedClassNotConstantRendering() {
        HarmoniaEnvironmentProperties properties = properties(Map.of("READINESS", "READY"));
        assertSame(OtherReadiness.READY, properties.getMandatoryEnum("readiness", OtherReadiness.class));
        assertSame(Readiness.READY, properties.getOptionalEnum("readiness", Readiness.class, Readiness.BUSY));
        assertSame(Readiness.READY, properties.getMandatoryEnum("readiness", Readiness.class));
        assertSame(OtherReadiness.READY,
                properties.getOptionalEnum("readiness", OtherReadiness.class, OtherReadiness.BUSY));
        assertEquals("safe-rendering", Readiness.READY.toString());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0005.02")
    void env0005_02_enumParserRejectsUnknownCasePaddingAndOrdinalTokens() {
        for (String token : List.of("UNKNOWN", "ready", " READY ", "0", "safe-rendering", "other-rendering")) {
            HarmoniaEnvironmentProperties properties = properties(Map.of("STATE", token));
            assertInvalid(() -> properties.getMandatoryEnum("state", Readiness.class));
            assertInvalid(() -> properties.getMandatoryEnum("state", OtherReadiness.class));
            assertInvalid(() -> properties.getOptionalEnum("state", OtherReadiness.class, OtherReadiness.READY));
            assertInvalid(() -> properties.getOptionalEnum("state", Readiness.class, Readiness.BUSY));
        }
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0005.03")
    void env0005_03_enumConsumerIsTypeSafeAtCompileTime() {
        String imports = "import net.fhirfactory.harmonia.frameworks.configuration.HarmoniaEnvironmentProperties;\n"
                + "enum Ready { READY } enum Other { READY } ";
        String matching = imports + "class TypedConsumer { Ready value = new HarmoniaEnvironmentProperties()"
                + ".getOptionalEnum(\"state\", Ready.class, Ready.READY); }";
        String mismatched = imports + "class MismatchedConsumer { Ready value = new HarmoniaEnvironmentProperties()"
                + ".getOptionalEnum(\"state\", Other.class, Ready.READY); }";

        assertTrue(compiles("TypedConsumer", matching));
        assertFalse(compiles("MismatchedConsumer", mismatched));
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0006.01")
    void env0006_01_successfulValuesAndDefaultsNeverReachCapturedProcessStreams() throws Exception {
        String suppliedMarker = "SUCCESS_SECRET_MARKER_6A1";
        String defaultMarker = "DEFAULT_SECRET_MARKER_6A2";
        ProbeResult result = runProbe("privacy-success", Map.of(
                "SAFE_SUCCESS", suppliedMarker, "SAFE_DEFAULT", defaultMarker));
        assertEquals(0, result.exitCode());
        assertTrue(result.stdout().contains(HarmoniaEnvironmentProbe.CONTROL));
        assertTrue(result.stderr().contains(HarmoniaEnvironmentProbe.CONTROL));
        assertFalse(result.stdout().contains(suppliedMarker));
        assertFalse(result.stdout().contains(defaultMarker));
        assertFalse(result.stderr().contains(suppliedMarker));
        assertFalse(result.stderr().contains(defaultMarker));
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0006.02")
    void env0006_02_malformedValuesNeverReachExceptionChainsOrCapturedStreams() throws Exception {
        Map<String, String> markers = Map.of(
                "MALFORMED_BOOLEAN", "BOOLEAN_SECRET_MARKER_6B1",
                "MALFORMED_INTEGER", "INTEGER_SECRET_MARKER_6B2",
                "MALFORMED_ENUM", "ENUM_SECRET_MARKER_6B3");
        ProbeResult result = runProbe("privacy-invalid", markers);
        assertEquals(0, result.exitCode());
        assertTrue(result.stdout().contains(HarmoniaEnvironmentProbe.CONTROL));
        assertTrue(result.stderr().contains(HarmoniaEnvironmentProbe.CONTROL));
        for (String marker : markers.values()) {
            assertFalse(result.stdout().contains(marker));
            assertFalse(result.stderr().contains(marker));
        }
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0007.01")
    void env0007_01_nullAndBlankNamesFailBeforeLookup() {
        AtomicReference<Boolean> accessed = new AtomicReference<>(false);
        HarmoniaEnvironmentProperties properties = new HarmoniaEnvironmentProperties(key -> {
            accessed.set(true);
            return null;
        });
        for (String key : new String[] {null, "", "  ", "\t"}) {
            assertThrows(IllegalArgumentException.class, () -> properties.getMandatoryString(key));
            assertThrows(IllegalArgumentException.class, () -> properties.getOptionalString(key, "default"));
            assertThrows(IllegalArgumentException.class, () -> properties.getMandatoryBoolean(key));
            assertThrows(IllegalArgumentException.class, () -> properties.getOptionalBoolean(key, true));
            assertThrows(IllegalArgumentException.class, () -> properties.getMandatoryInteger(key));
            assertThrows(IllegalArgumentException.class, () -> properties.getOptionalInteger(key, 42));
            assertThrows(IllegalArgumentException.class, () -> properties.getMandatoryEnum(key, Readiness.class));
            assertThrows(IllegalArgumentException.class, () -> properties.getOptionalEnum(key, Readiness.class, Readiness.READY));
        }
        assertFalse(accessed.get());
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0007.02")
    void env0007_02_missingEnumTypeFailsEvenWhenAnOptionalDefaultExists() {
        HarmoniaEnvironmentProperties properties = properties(Map.of());
        assertThrows(IllegalArgumentException.class, () -> properties.getMandatoryEnum("state", null));
        assertThrows(IllegalArgumentException.class,
                () -> properties.getOptionalEnum("state", null, Readiness.READY));
    }

    @Test
    @DisplayName("CALLIOPE-ENV-0007.03")
    void env0007_03_accessFailureRemainsDistinctSafeAndCannotUseAnOptionalDefault() {
        String marker = "ACCESS_SECRET_MARKER_7C1";
        HarmoniaEnvironmentProperties properties = new HarmoniaEnvironmentProperties(key -> {
            var unsafe = new SecurityException(marker, new RuntimeException(marker));
            unsafe.addSuppressed(new IllegalStateException(marker));
            throw unsafe;
        });
        for (Runnable operation : List.<Runnable>of(
                () -> properties.getMandatoryString("key"), () -> properties.getOptionalString("key", "fallback"),
                () -> properties.getMandatoryBoolean("key"), () -> properties.getOptionalBoolean("key", true),
                () -> properties.getMandatoryInteger("key"), () -> properties.getOptionalInteger("key", 13),
                () -> properties.getMandatoryEnum("key", Readiness.class),
                () -> properties.getOptionalEnum("key", Readiness.class, Readiness.READY))) {
            var failure = assertThrows(HarmoniaEnvironmentProperties.EnvironmentAccessException.class, operation::run);
            assertNotNull(failure.getMessage());
            assertFalse(failure.toString().contains(marker));
            assertNull(failure.getCause());
            assertEquals(0, failure.getSuppressed().length);
        }
    }

    private static HarmoniaEnvironmentProperties properties(Map<String, String> normalizedValues) {
        return new HarmoniaEnvironmentProperties(normalizedValues::get);
    }

    private static void assertInvalid(Runnable operation) {
        HarmoniaEnvironmentProperties.InvalidEnvironmentPropertyException failure = assertThrows(
                HarmoniaEnvironmentProperties.InvalidEnvironmentPropertyException.class, operation::run);
        assertNull(failure.getCause());
        assertEquals(0, failure.getSuppressed().length);
    }

    private static ProbeResult runProbe(String mode, Map<String, String> environment) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        ProcessBuilder builder = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"),
                PROBE_CLASS, mode);
        builder.environment().clear();
        builder.environment().putAll(environment);
        Process process = builder.start();
        if (!process.waitFor(5, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            process.waitFor(5, TimeUnit.SECONDS);
            throw new AssertionError("environment probe exceeded its five-second bound");
        }
        String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
        return new ProbeResult(process.exitValue(), stdout, stderr);
    }

    private static boolean compiles(String className, String source) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "compile-time type-safety vector requires the JDK compiler");
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        JavaFileObject unit = new SourceUnit(className, source);
        try (StandardJavaFileManager standard = compiler.getStandardFileManager(
                diagnostics, null, StandardCharsets.UTF_8);
                JavaFileManager manager = new MemoryFileManager(standard)) {
            return Boolean.TRUE.equals(compiler.getTask(new java.io.StringWriter(), manager, diagnostics,
                    List.of("-proc:none", "-classpath", System.getProperty("java.class.path")),
                    null, List.of(unit)).call());
        } catch (IOException failure) {
            throw new AssertionError("in-memory enum compilation could not be completed");
        }
    }

    private enum Readiness {
        READY,
        BUSY;

        @Override
        public String toString() {
            return "safe-rendering";
        }
    }

    private enum OtherReadiness {
        READY,
        BUSY;

        @Override
        public String toString() {
            return "other-rendering";
        }
    }

    private record ProbeResult(int exitCode, String stdout, String stderr) {
    }

    private static final class SourceUnit extends SimpleJavaFileObject {
        private final String source;

        private SourceUnit(String className, String source) {
            super(URI.create("string:///" + className + JavaFileObject.Kind.SOURCE.extension),
                    JavaFileObject.Kind.SOURCE);
            this.source = source;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    }

    private static final class MemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
        private MemoryFileManager(StandardJavaFileManager delegate) {
            super(delegate);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(
                JavaFileManager.Location location,
                String className,
                JavaFileObject.Kind kind,
                FileObject sibling) {
            return new SimpleJavaFileObject(
                    URI.create("memory:///" + className.replace('.', '/') + kind.extension), kind) {
                @Override
                public OutputStream openOutputStream() {
                    return new ByteArrayOutputStream();
                }
            };
        }
    }
}