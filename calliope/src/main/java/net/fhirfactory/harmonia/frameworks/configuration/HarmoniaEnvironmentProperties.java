/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.configuration;

import java.io.Serial;
import java.util.Locale;
import java.util.function.Function;

/**
 * Reads explicitly requested values from the process environment without creating runtime policy.
 *
 * <p>Names are uppercased with {@link Locale#ROOT}; every period and hyphen independently becomes
 * an underscore. The utility has no system-property fallback, file override, reconciliation,
 * authorisation, or loader behavior. Supplied values and defaults are never rendered by this class.
 * Mandatory missing values, invalid values, bad arguments, and failed environment access remain
 * distinct outcomes.</p>
 *
 * <p>Optional defaults are used only when the environment key is absent. String input is otherwise
 * preserved verbatim, including padding and (for optional access) empty or whitespace-only text.
 * Boolean, Integer, and enum values use strict token rules and are never silently defaulted after a
 * parsing or access failure.</p>
 */
public final class HarmoniaEnvironmentProperties {
    private final Function<String, String> environmentLookup;

    /** Creates an accessor that reads directly from {@link System#getenv(String)}. */
    public HarmoniaEnvironmentProperties() {
        this(System::getenv);
    }

    /** Package-private lookup seam for deterministic tests; it is not an application override API. */
    HarmoniaEnvironmentProperties(Function<String, String> environmentLookup) {
        if (environmentLookup == null) {
            throw new IllegalArgumentException("Environment lookup must not be null");
        }
        this.environmentLookup = environmentLookup;
    }

    /**
     * Reads a required nonblank String, preserving all padding around its content.
     *
     * @param propertyName logical property name to normalise and read
     * @return the exact supplied environment value
     * @throws IllegalArgumentException if the name is null or blank
     * @throws MissingEnvironmentPropertyException if the normalised key is absent
     * @throws InvalidEnvironmentPropertyException if the supplied String is empty or blank
     * @throws EnvironmentAccessException if environment access fails
     */
    public String getMandatoryString(String propertyName) {
        String value = requiredValue(propertyName);
        if (value.isBlank()) {
            throw new InvalidEnvironmentPropertyException();
        }
        return value;
    }

    /**
     * Reads an optional String, using the explicit default only when its key is absent.
     *
     * @param propertyName logical property name to normalise and read
     * @param defaultValue non-null value returned only when the key is absent
     * @return the exact supplied value, including empty text, or the default on absence
     * @throws IllegalArgumentException if the name is null or blank or the default is null
     * @throws EnvironmentAccessException if environment access fails
     */
    public String getOptionalString(String propertyName, String defaultValue) {
        String key = normalizeName(propertyName);
        requireDefault(defaultValue);
        String value = lookup(key);
        return value == null ? defaultValue : value;
    }

    /**
     * Reads a required Boolean, accepting only ASCII {@code true} or {@code false} ignoring case.
     *
     * @param propertyName logical property name to normalise and read
     * @return the parsed Boolean value
     * @throws IllegalArgumentException if the name is null or blank
     * @throws MissingEnvironmentPropertyException if the key is absent
     * @throws InvalidEnvironmentPropertyException if the value is not a supported token
     * @throws EnvironmentAccessException if environment access fails
     */
    public Boolean getMandatoryBoolean(String propertyName) {
        return parseBoolean(requiredValue(propertyName));
    }

    /**
     * Reads an optional Boolean, applying its non-null default only when the key is absent.
     *
     * @param propertyName logical property name to normalise and read
     * @param defaultValue value returned only when the key is absent
     * @return the parsed value or the supplied default
     * @throws IllegalArgumentException if the name is null or blank or the default is null
     * @throws InvalidEnvironmentPropertyException if a present value is malformed
     * @throws EnvironmentAccessException if environment access fails
     */
    public Boolean getOptionalBoolean(String propertyName, Boolean defaultValue) {
        String key = normalizeName(propertyName);
        requireDefault(defaultValue);
        String value = lookup(key);
        return value == null ? defaultValue : parseBoolean(value);
    }

    /**
     * Reads a required signed decimal Integer using ASCII digits only.
     *
     * @param propertyName logical property name to normalise and read
     * @return the parsed Integer value
     * @throws IllegalArgumentException if the name is null or blank
     * @throws MissingEnvironmentPropertyException if the key is absent
     * @throws InvalidEnvironmentPropertyException if syntax or range is invalid
     * @throws EnvironmentAccessException if environment access fails
     */
    public Integer getMandatoryInteger(String propertyName) {
        return parseInteger(requiredValue(propertyName));
    }

    /**
     * Reads an optional signed decimal Integer, defaulting only when its key is absent.
     *
     * @param propertyName logical property name to normalise and read
     * @param defaultValue value returned only when the key is absent
     * @return the parsed value or the supplied default
     * @throws IllegalArgumentException if the name is null or blank or the default is null
     * @throws InvalidEnvironmentPropertyException if present syntax or range is invalid
     * @throws EnvironmentAccessException if environment access fails
     */
    public Integer getOptionalInteger(String propertyName, Integer defaultValue) {
        String key = normalizeName(propertyName);
        requireDefault(defaultValue);
        String value = lookup(key);
        return value == null ? defaultValue : parseInteger(value);
    }

    /**
     * Reads a required enum by exact constant name using the supplied enum class.
     *
     * @param <E> enum type selected by the caller
     * @param propertyName logical property name to normalise and read
     * @param enumType exact enum class used to resolve the supplied name
     * @return the named constant of {@code enumType}
     * @throws IllegalArgumentException if the name or enum type is invalid
     * @throws MissingEnvironmentPropertyException if the key is absent
     * @throws InvalidEnvironmentPropertyException if the value is not an exact constant name
     * @throws EnvironmentAccessException if environment access fails
     */
    public <E extends Enum<E>> E getMandatoryEnum(String propertyName, Class<E> enumType) {
        String key = normalizeName(propertyName);
        requireEnumType(enumType);
        return parseEnum(requiredValueForKey(key), enumType);
    }

    /**
     * Reads an optional enum, applying a same-type non-null default only when its key is absent.
     *
     * @param <E> enum type selected by the caller
     * @param propertyName logical property name to normalise and read
     * @param enumType exact enum class used to resolve the supplied name
     * @param defaultValue constant returned only when the key is absent
     * @return the named constant or supplied default
     * @throws IllegalArgumentException if the name, enum type, or default is invalid
     * @throws InvalidEnvironmentPropertyException if a present value is not an exact constant name
     * @throws EnvironmentAccessException if environment access fails
     */
    public <E extends Enum<E>> E getOptionalEnum(
            String propertyName, Class<E> enumType, E defaultValue) {
        String key = normalizeName(propertyName);
        requireEnumType(enumType);
        requireDefault(defaultValue);
        String value = lookup(key);
        return value == null ? defaultValue : parseEnum(value, enumType);
    }

    /** Reads one required key after normalising its logical name. */
    private String requiredValue(String propertyName) {
        return requiredValueForKey(normalizeName(propertyName));
    }

    /** Separates absent required keys from present-but-invalid values. */
    private String requiredValueForKey(String normalizedKey) {
        String value = lookup(normalizedKey);
        if (value == null) {
            throw new MissingEnvironmentPropertyException();
        }
        return value;
    }

    /** Performs environment access without retaining an unsafe platform exception as a cause. */
    private String lookup(String normalizedKey) {
        try {
            return environmentLookup.apply(normalizedKey);
        } catch (RuntimeException failure) {
            throw new EnvironmentAccessException();
        }
    }

    /** Normalises a logical property name without consulting the process locale. */
    private static String normalizeName(String propertyName) {
        if (propertyName == null || propertyName.isBlank()) {
            throw new IllegalArgumentException("Property name must be non-null and nonblank");
        }
        return propertyName.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    /** Requires an explicit non-null optional default, including for String values. */
    private static void requireDefault(Object defaultValue) {
        if (defaultValue == null) {
            throw new IllegalArgumentException("Optional default must not be null");
        }
    }

    /** Rejects a missing or non-enum class before any environment access. */
    private static <E extends Enum<E>> void requireEnumType(Class<E> enumType) {
        if (enumType == null || !enumType.isEnum()) {
            throw new IllegalArgumentException("Enum type must identify an enum class");
        }
    }

    /** Parses strict ASCII Boolean tokens without trimming or echoing invalid input. */
    private static Boolean parseBoolean(String value) {
        String token = asciiLowerCase(value);
        if ("true".equals(token)) {
            return Boolean.TRUE;
        }
        if ("false".equals(token)) {
            return Boolean.FALSE;
        }
        throw new InvalidEnvironmentPropertyException();
    }

    /** Parses an optional sign and ASCII decimal digits, translating syntax and range failures. */
    private static Integer parseInteger(String value) {
        if (value.isEmpty()) {
            throw new InvalidEnvironmentPropertyException();
        }
        int firstDigit = value.charAt(0) == '+' || value.charAt(0) == '-' ? 1 : 0;
        if (firstDigit == value.length()) {
            throw new InvalidEnvironmentPropertyException();
        }
        for (int index = firstDigit; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character < '0' || character > '9') {
                throw new InvalidEnvironmentPropertyException();
            }
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException failure) {
            throw new InvalidEnvironmentPropertyException();
        }
    }

    /** Resolves exact enum names without exposing the value-bearing JDK exception. */
    private static <E extends Enum<E>> E parseEnum(String value, Class<E> enumType) {
        try {
            return Enum.valueOf(enumType, value);
        } catch (IllegalArgumentException failure) {
            throw new InvalidEnvironmentPropertyException();
        }
    }

    /** Converts only ASCII upper-case letters so Boolean tokens remain strictly ASCII. */
    private static String asciiLowerCase(String value) {
        StringBuilder result = new StringBuilder(value.length());
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character > 0x7f) {
                return null;
            }
            result.append(character >= 'A' && character <= 'Z'
                    ? (char) (character + ('a' - 'A')) : character);
        }
        return result.toString();
    }

    /** Base type for safe environment failures; it never stores a cause or supplied value. */
    public abstract static class EnvironmentPropertyException extends RuntimeException {
        @Serial
        private static final long serialVersionUID = 1L;

        private EnvironmentPropertyException(String message) {
            super(message);
        }
    }

    /** Indicates that a required environment key was absent. */
    public static final class MissingEnvironmentPropertyException extends EnvironmentPropertyException {
        @Serial
        private static final long serialVersionUID = 1L;

        private MissingEnvironmentPropertyException() {
            super("Required environment property is absent");
        }
    }

    /** Indicates malformed or otherwise invalid supplied environment input. */
    public static final class InvalidEnvironmentPropertyException extends EnvironmentPropertyException {
        @Serial
        private static final long serialVersionUID = 1L;

        private InvalidEnvironmentPropertyException() {
            super("Environment property value is invalid");
        }
    }

    /** Indicates that environment access failed; the underlying exception is deliberately omitted. */
    public static final class EnvironmentAccessException extends EnvironmentPropertyException {
        @Serial
        private static final long serialVersionUID = 1L;

        private EnvironmentAccessException() {
            super("Environment property access failed");
        }
    }
}