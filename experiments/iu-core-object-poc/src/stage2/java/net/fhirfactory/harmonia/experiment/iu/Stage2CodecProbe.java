/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.zip.GZIPOutputStream;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Fixtures.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;

/** Dedicated codec-only samples with the same materialised input and exact output in both formats. */
final class Stage2CodecProbe {
    private static volatile Object consumed;

    private record Sample(long duration, long cpu, long allocation) {}

    private Stage2CodecProbe() {}

    static void run(Path output) throws IOException {
        try (var raw = new PrintWriter(new OutputStreamWriter(new GZIPOutputStream(Files.newOutputStream(output)),
                StandardCharsets.UTF_8))) {
            raw.println("representation,format,operation,trial,sample,encoded_b,elapsed_ns,cpu_ns,alloc_b");
            for (Representation shape : Representation.values()) {
                Material input = history(shape, 4096, 1, 1, Fixtures.SEED).current().additions().getFirst();
                for (int trial = 1; trial <= 3; trial++) {
                    for (int i = 0; i < Format.values().length; i++) {
                        Format format = Format.values()[(i + trial - 1) % Format.values().length];
                        byte[] encoded = input.encode(format).body();
                        Supplier<Object> decoder = input.unit() == null ? () -> format.typed(encoded) : () -> format.unit(encoded);
                        if (!decoder.get().equals(input.unit() == null ? input.typed() : input.unit())) {
                            throw new IllegalStateException("Codec probe changed the represented value");
                        }
                        measure(raw, shape, format, "ENCODE", trial, encoded.length, () -> input.encode(format).body());
                        measure(raw, shape, format, "DECODE", trial, encoded.length, decoder);
                    }
                }
            }
            if (raw.checkError()) { throw new IOException("Stage 2 codec evidence write failed"); }
        }
    }

    private static void measure(PrintWriter output, Representation shape, Format format, String operation,
                                int trial, int size, Supplier<Object> task) {
        for (int i = 0; i < 1200; i++) { consumed = task.get(); }
        Sample[] samples = new Sample[2000];
        for (int i = 0; i < samples.length; i++) {
            long cpuStart = cpu();
            long allocations = allocation();
            long started = System.nanoTime();
            Object result = task.get();
            long ended = System.nanoTime();
            long cpuElapsed = cpu() - cpuStart;
            long allocated = allocation() - allocations;
            consumed = result;
            samples[i] = new Sample(ended - started, cpuElapsed, allocated);
        }
        for (int i = 0; i < samples.length; i++) {
            Sample s = samples[i];
            output.printf(Locale.ROOT, "%s,%s,%s,%d,%d,%d,%d,%d,%d%n", shape, format, operation, trial, i,
                    size, s.duration(), s.cpu(), s.allocation());
        }
    }
}
