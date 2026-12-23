/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.encoding;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
/**
 * Bounded, dependency-free JSON codec for signed policy data and Themis protocol values. It accepts only the
 * supported JSON tree types, orders object keys, normalizes numbers, rejects duplicate keys and invalid Unicode,
 * and enforces byte, depth and node limits so attacker-controlled payloads cannot cause unbounded parsing work.
 *
 * <p>Encoding sorts object keys and emits no insignificant whitespace.
 * Decoding accepts JSON syntax only when its input bytes exactly equal the
 * canonical re-encoding, which rejects alternate spellings before signature
 * validation or repository activation.</p>
 */
public final class CanonicalJsonCodec {
    private static final int MAX_BYTES = 12 * 1024 * 1024;
    private static final int MAX_DEPTH = 64;
    private static final int MAX_NODES = 100_000;

    /**
     * Encodes a supported JSON tree as canonical UTF-8 with sorted object keys and no insignificant whitespace.
     *
     * @param value null, string, boolean, decimal/integer number, list or string-keyed map to encode
     * @return canonical UTF-8 bytes within the configured maximum size
     * @throws IllegalArgumentException if the value tree contains unsupported types, invalid Unicode, excessive
     *         nesting, or exceeds configured size limits
     */
    public byte[] encode(Object value) {
        StringBuilder output = new StringBuilder();
        write(value, output, 0);
        byte[] bytes = output.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("canonical JSON exceeds the configured size limit");
        }
        return bytes;
    }

    /**
     * Parses bounded UTF-8 JSON and requires the original bytes to equal canonical re-encoding. This rejects
     * alternate numeric, whitespace, key-order or escape spellings before bytes are used for signature trust.
     *
     * @param bytes non-empty UTF-8 JSON document to parse and canonicality-check
     * @return immutable parsed maps/lists and scalar values
     * @throws NullPointerException if bytes is {@code null}
     * @throws IllegalArgumentException if input is malformed, oversized, has duplicate keys, or is not canonical
     */
    public Object decodeCanonical(byte[] bytes) {
        Object parsed = decode(bytes);
        if (!Arrays.equals(bytes, encode(parsed))) {
            throw new IllegalArgumentException("JSON document is not in canonical form");
        }
        return parsed;
    }

    /**
     * Parses a bounded UTF-8 JSON document while rejecting duplicate keys, but does not require canonical byte
     * representation; use {@link #decodeCanonical(byte[])} when bytes participate in signatures or revisions.
     *
     * @param bytes non-empty UTF-8 JSON document
     * @return immutable parsed maps/lists and scalar values
     * @throws NullPointerException if bytes is {@code null}
     * @throws IllegalArgumentException if input is malformed UTF-8/JSON, duplicated, empty, or oversized
     */
    public Object decode(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        if (bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("JSON document is empty or exceeds the configured size limit");
        }
        String document;
        try {
            document = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException failure) {
            throw new IllegalArgumentException("JSON document is not valid UTF-8", failure);
        }
        return new Parser(document).parse();
    }

    private static void write(Object value, StringBuilder output, int depth) {
        if (depth > MAX_DEPTH) {
            throw new IllegalArgumentException("JSON nesting exceeds the configured limit");
        }
        if (value == null) {
            output.append("null");
        } else if (value instanceof String text) {
            writeString(text, output);
        } else if (value instanceof Boolean bool) {
            output.append(bool);
        } else if (value instanceof BigDecimal decimal) {
            writeNumber(decimal, output);
        } else if (value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long) {
            writeNumber(BigDecimal.valueOf(((Number) value).longValue()), output);
        } else if (value instanceof List<?> list) {
            writeArray(list, output, depth);
        } else if (value instanceof Map<?, ?> map) {
            writeObject(map, output, depth);
        } else {
            throw new IllegalArgumentException("unsupported JSON value type");
        }
        if (output.length() > MAX_BYTES) {
            throw new IllegalArgumentException("canonical JSON exceeds the configured size limit");
        }
    }

    private static void writeArray(List<?> values, StringBuilder output, int depth) {
        output.append('[');
        for (int index = 0; index < values.size(); index++) {
            if (index > 0) {
                output.append(',');
            }
            write(values.get(index), output, depth + 1);
        }
        output.append(']');
    }

    private static void writeObject(Map<?, ?> values, StringBuilder output, int depth) {
        TreeMap<String, Object> sorted = new TreeMap<>();
        values.forEach((key, value) -> {
            if (!(key instanceof String text)) {
                throw new IllegalArgumentException("JSON object keys must be strings");
            }
            if (sorted.containsKey(text)) {
                throw new IllegalArgumentException("JSON object contains a duplicate key");
            }
            sorted.put(text, value);
        });
        output.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> entry : sorted.entrySet()) {
            if (!first) {
                output.append(',');
            }
            first = false;
            writeString(entry.getKey(), output);
            output.append(':');
            write(entry.getValue(), output, depth + 1);
        }
        output.append('}');
    }

    /** Removes representational scale differences before output so equal decimal values have one byte form. */
    private static void writeNumber(BigDecimal number, StringBuilder output) {
        BigDecimal normalized = number.stripTrailingZeros();
        long estimatedLength = normalized.signum() == 0
                ? 1
                : normalized.scale() <= 0
                ? (long) normalized.precision() - normalized.scale()
                : Math.max(normalized.precision(), (long) normalized.scale() + 2);
        if (estimatedLength > MAX_BYTES) {
            throw new IllegalArgumentException("JSON number exceeds the configured size limit");
        }
        output.append(normalized.signum() == 0 ? "0" : normalized.toPlainString());
    }

    private static void writeString(String text, StringBuilder output) {
        requireUnicodeScalars(text);
        output.append('"');
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            switch (character) {
                case '"' -> output.append("\\\"");
                case '\\' -> output.append("\\\\");
                case '\b' -> output.append("\\b");
                case '\f' -> output.append("\\f");
                case '\n' -> output.append("\\n");
                case '\r' -> output.append("\\r");
                case '\t' -> output.append("\\t");
                default -> {
                    if (character < 0x20) {
                        output.append("\\u00");
                        output.append(Character.forDigit((character >> 4) & 0x0f, 16));
                        output.append(Character.forDigit(character & 0x0f, 16));
                    } else {
                        output.append(character);
                    }
                }
            }
        }
        output.append('"');
    }

    private static void requireUnicodeScalars(String value) {
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (Character.isHighSurrogate(character)) {
                if (index + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(++index))) {
                    throw new IllegalArgumentException("JSON string contains an unpaired surrogate");
                }
            } else if (Character.isLowSurrogate(character)) {
                throw new IllegalArgumentException("JSON string contains an unpaired surrogate");
            }
        }
    }

    /** Recursive-descent parser with explicit depth/node bounds and immutable container results. */
    private static final class Parser {
        private final String input;
        private int offset;
        private int nodes;

        private Parser(String input) {
            this.input = input;
        }

        /** Parses exactly one JSON value and rejects any non-whitespace suffix. */
        private Object parse() {
            skipWhitespace();
            Object value = value(0);
            skipWhitespace();
            if (offset != input.length()) {
                throw error("trailing JSON content");
            }
            return value;
        }

        /** Counts each value node before dispatch to keep deeply nested and wide inputs bounded. */
        private Object value(int depth) {
            if (depth > MAX_DEPTH || ++nodes > MAX_NODES) {
                throw error("JSON structure exceeds the configured limit");
            }
            if (offset >= input.length()) {
                throw error("unexpected end of JSON document");
            }
            return switch (input.charAt(offset)) {
                case '{' -> object(depth);
                case '[' -> array(depth);
                case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> number();
            };
        }

        private Map<String, Object> object(int depth) {
            offset++;
            skipWhitespace();
            Map<String, Object> values = new LinkedHashMap<>();
            if (consume('}')) {
                return Collections.unmodifiableMap(values);
            }
            while (true) {
                if (offset >= input.length() || input.charAt(offset) != '"') {
                    throw error("object key must be a string");
                }
                String key = string();
                skipWhitespace();
                require(':');
                skipWhitespace();
                Object value = value(depth + 1);
                if (values.containsKey(key)) {
                    throw error("duplicate object key");
                }
                values.put(key, value);
                skipWhitespace();
                if (consume('}')) {
                    return Collections.unmodifiableMap(values);
                }
                require(',');
                skipWhitespace();
            }
        }

        private List<Object> array(int depth) {
            offset++;
            skipWhitespace();
            List<Object> values = new ArrayList<>();
            if (consume(']')) {
                return Collections.unmodifiableList(values);
            }
            while (true) {
                values.add(value(depth + 1));
                skipWhitespace();
                if (consume(']')) {
                    return Collections.unmodifiableList(values);
                }
                require(',');
                skipWhitespace();
            }
        }

        private String string() {
            require('"');
            StringBuilder value = new StringBuilder();
            while (offset < input.length()) {
                char character = input.charAt(offset++);
                if (character == '"') {
                    String result = value.toString();
                    requireUnicodeScalars(result);
                    return result;
                }
                if (character < 0x20) {
                    throw error("unescaped control character in JSON string");
                }
                if (character != '\\') {
                    value.append(character);
                    continue;
                }
                if (offset >= input.length()) {
                    throw error("incomplete JSON escape");
                }
                char escape = input.charAt(offset++);
                switch (escape) {
                    case '"', '\\', '/' -> value.append(escape);
                    case 'b' -> value.append('\b');
                    case 'f' -> value.append('\f');
                    case 'n' -> value.append('\n');
                    case 'r' -> value.append('\r');
                    case 't' -> value.append('\t');
                    case 'u' -> value.append(unicodeEscape());
                    default -> throw error("invalid JSON escape");
                }
            }
            throw error("unterminated JSON string");
        }

        private char unicodeEscape() {
            if (offset + 4 > input.length()) {
                throw error("incomplete Unicode escape");
            }
            int value = 0;
            for (int index = 0; index < 4; index++) {
                int digit = Character.digit(input.charAt(offset++), 16);
                if (digit < 0) {
                    throw error("invalid Unicode escape");
                }
                value = value * 16 + digit;
            }
            return (char) value;
        }

        private Object number() {
            int start = offset;
            consume('-');
            if (consume('0')) {
                if (offset < input.length() && isAsciiDigit(input.charAt(offset))) {
                    throw error("leading zero in JSON number");
                }
            } else {
                requireDigits();
            }
            if (consume('.')) {
                requireDigits();
            }
            if (consume('e') || consume('E')) {
                if (!consume('+')) {
                    consume('-');
                }
                requireDigits();
            }
            try {
                return new BigDecimal(input.substring(start, offset));
            } catch (NumberFormatException failure) {
                throw error("invalid JSON number");
            }
        }

        private void requireDigits() {
            int start = offset;
            while (offset < input.length() && isAsciiDigit(input.charAt(offset))) {
                offset++;
            }
            if (offset == start) {
                throw error("JSON number requires digits");
            }
        }

        private Object literal(String literal, Object value) {
            if (!input.startsWith(literal, offset)) {
                throw error("invalid JSON literal");
            }
            offset += literal.length();
            return value;
        }

        private void skipWhitespace() {
            while (offset < input.length()) {
                char character = input.charAt(offset);
                if (character == ' ' || character == '\n' || character == '\r' || character == '\t') {
                    offset++;
                } else {
                    return;
                }
            }
        }

        private boolean consume(char expected) {
            if (offset < input.length() && input.charAt(offset) == expected) {
                offset++;
                return true;
            }
            return false;
        }

        private void require(char expected) {
            if (!consume(expected)) {
                throw error("unexpected JSON token");
            }
        }

        private IllegalArgumentException error(String safeMessage) {
            return new IllegalArgumentException(safeMessage + " at offset " + offset);
        }

        private static boolean isAsciiDigit(char value) {
            return value >= '0' && value <= '9';
        }
    }
}