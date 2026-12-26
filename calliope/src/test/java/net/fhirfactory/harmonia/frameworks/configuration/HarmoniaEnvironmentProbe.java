/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.configuration;

import java.util.Locale;

/** Child-JVM probe for controlled process environments and diagnostic-stream privacy vectors. */
public final class HarmoniaEnvironmentProbe {
    static final String CONTROL = "ENVIRONMENT_PROBE_CONTROL";

    private HarmoniaEnvironmentProbe() {
    }

    /** Runs one fixed scenario; only a non-sensitive control marker is ever written to output. */
    public static void main(String[] arguments) {
        if (arguments.length != 1) {
            throw new AssertionError("invalid environment probe invocation");
        }
        HarmoniaEnvironmentProperties properties = new HarmoniaEnvironmentProperties();
        switch (arguments[0]) {
            case "turkish" -> turkishLocale(properties);
            case "missing" -> missing(properties);
            case "defaults" -> defaults(properties);
            case "padded" -> padded(properties);
            case "empty-typed" -> emptyTyped(properties);
            case "empty-mandatory" -> expectInvalid(
                    () -> properties.getMandatoryString("empty-string"));
            case "empty-optional" -> require("", properties.getOptionalString("empty-string", "fallback"));
            case "blank-mandatory" -> expectInvalid(
                    () -> properties.getMandatoryString("blank-string"));
            case "blank-optional" -> require(" \t  ", properties.getOptionalString("blank-string", "fallback"));
            case "privacy-success" -> privacySuccess(properties);
            case "privacy-invalid" -> privacyInvalid(properties);
            default -> throw new AssertionError("unknown environment probe scenario");
        }
        System.out.println(CONTROL);
        System.err.println(CONTROL);
    }

    private static void turkishLocale(HarmoniaEnvironmentProperties properties) {
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        require("site-probe", properties.getMandatoryString("i.site-id"));
    }

    private static void missing(HarmoniaEnvironmentProperties properties) {
        expectMissing(() -> properties.getMandatoryString("missing-string"));
        expectMissing(() -> properties.getMandatoryBoolean("missing-boolean"));
        expectMissing(() -> properties.getMandatoryInteger("missing-integer"));
        expectMissing(() -> properties.getMandatoryEnum("missing-enum", ProbeState.class));
    }

    private static void defaults(HarmoniaEnvironmentProperties properties) {
        require("string-default", properties.getOptionalString("missing-string", "string-default"));
        require(Boolean.FALSE, properties.getOptionalBoolean("missing-boolean", Boolean.FALSE));
        require(0, properties.getOptionalInteger("missing-integer", 0));
        require(ProbeState.READY,
                properties.getOptionalEnum("missing-enum", ProbeState.class, ProbeState.READY));
    }

    private static void padded(HarmoniaEnvironmentProperties properties) {
        String expected = "  supplied with padding \t";
        require(expected, properties.getMandatoryString("padded-string"));
        require(expected, properties.getOptionalString("padded-string", "ignored-default"));
    }

    private static void emptyTyped(HarmoniaEnvironmentProperties properties) {
        expectInvalid(() -> properties.getMandatoryBoolean("empty-boolean"));
        expectInvalid(() -> properties.getOptionalBoolean("empty-boolean", Boolean.TRUE));
        expectInvalid(() -> properties.getMandatoryInteger("empty-integer"));
        expectInvalid(() -> properties.getOptionalInteger("empty-integer", 12));
        expectInvalid(() -> properties.getMandatoryEnum("empty-enum", ProbeState.class));
        expectInvalid(() -> properties.getOptionalEnum("empty-enum", ProbeState.class, ProbeState.READY));
    }

    private static void privacySuccess(HarmoniaEnvironmentProperties properties) {
        String supplied = System.getenv("SAFE_SUCCESS");
        String defaultValue = System.getenv("SAFE_DEFAULT");
        require(supplied, properties.getMandatoryString("safe-success"));
        require(supplied, properties.getOptionalString("safe-success", defaultValue));
        require(defaultValue, properties.getOptionalString("absent-default", defaultValue));
    }

    private static void privacyInvalid(HarmoniaEnvironmentProperties properties) {
        expectSafeInvalid(() -> properties.getOptionalBoolean("malformed-boolean", true));
        expectSafeInvalid(() -> properties.getOptionalInteger("malformed-integer", 42));
        expectSafeInvalid(() -> properties.getOptionalEnum("malformed-enum", ProbeState.class, ProbeState.READY));
        expectSafeInvalid(() -> properties.getMandatoryBoolean("malformed-boolean"));
        expectSafeInvalid(() -> properties.getMandatoryInteger("malformed-integer"));
        expectSafeInvalid(() -> properties.getMandatoryEnum("malformed-enum", ProbeState.class));
    }

    private static void expectMissing(Runnable operation) {
        try {
            operation.run();
        } catch (HarmoniaEnvironmentProperties.MissingEnvironmentPropertyException expected) {
            require(expected.getCause() == null && expected.getSuppressed().length == 0,
                    "missing failure contains no diagnostic chain");
            return;
        }
        throw new AssertionError("expected a missing environment key");
    }

    private static void expectInvalid(Runnable operation) {
        try {
            operation.run();
        } catch (HarmoniaEnvironmentProperties.InvalidEnvironmentPropertyException expected) {
            return;
        }
        throw new AssertionError("expected invalid environment input");
    }

    private static void expectSafeInvalid(Runnable operation) {
        String[] markers = {
            System.getenv("MALFORMED_BOOLEAN"), System.getenv("MALFORMED_INTEGER"),
            System.getenv("MALFORMED_ENUM")
        };
        try {
            operation.run();
        } catch (HarmoniaEnvironmentProperties.InvalidEnvironmentPropertyException failure) {
            String rendering = failure.toString() + failure.getMessage();
            require(failure.getCause() == null && failure.getSuppressed().length == 0,
                    "parser failure contains no diagnostic chain");
            for (String marker : markers) {
                require(!rendering.contains(marker), "parser failure rendering is value-free");
            }
            return;
        }
        throw new AssertionError("expected invalid environment input");
    }

    private static void require(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("environment probe assertion failed");
        }
    }

    private static void require(boolean condition, String safeFailureMessage) {
        if (!condition) {
            throw new AssertionError(safeFailureMessage);
        }
    }

    private enum ProbeState {
        READY,
        BUSY
    }
}