/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Owns the transport-bound HTTP response read: a caller deadline, interruptible cancellation, stream closure and a
 * strict byte ceiling are enforced before protocol decoding can allocate a response tree.
 */
final class BoundedHttpResponseBodyReader {
    private BoundedHttpResponseBodyReader() {
    }

    /** Reads one response within a positive deadline and always closes its input stream. */
    static byte[] read(InputStream input, Duration timeout, int maximumBytes)
            throws IOException, InterruptedException {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(timeout, "timeout");
        if (maximumBytes < 1) {
            throw new IllegalArgumentException("maximumBytes must be positive");
        }
        if (timeout.isZero() || timeout.isNegative()) {
            try (input) {
                throw new IOException("CP_MESH_RESPONSE_BODY_TIMEOUT");
            }
        }
        FutureTask<byte[]> readTask = new FutureTask<>(() -> readResponseBody(input, maximumBytes));
        Thread reader = Thread.ofVirtual().name("kybernetes-http-response-reader").unstarted(readTask);
        try (input) {
            reader.start();
            try {
                return readTask.get(timeout.toNanos(), TimeUnit.NANOSECONDS);
            } catch (TimeoutException expired) {
                readTask.cancel(true);
                throw new IOException("CP_MESH_RESPONSE_BODY_TIMEOUT", expired);
            } catch (ExecutionException failed) {
                Throwable cause = failed.getCause();
                if (cause instanceof IOException ioFailure) {
                    throw ioFailure;
                }
                if (cause instanceof RuntimeException runtimeFailure) {
                    throw runtimeFailure;
                }
                throw new IOException("CP_MESH_RESPONSE_BODY_FAILED", cause);
            } catch (InterruptedException interrupted) {
                readTask.cancel(true);
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
    }

    /** Rejects an over-limit body before protocol decoding. */
    private static byte[] readResponseBody(InputStream input, int maximumBytes) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > maximumBytes) {
                throw new IOException("CP_MESH_RESPONSE_TOO_LARGE");
            }
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }
}