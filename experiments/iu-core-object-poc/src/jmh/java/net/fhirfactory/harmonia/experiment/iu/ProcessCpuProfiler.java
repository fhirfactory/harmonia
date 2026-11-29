/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.util.Collection;
import java.util.List;
import org.openjdk.jmh.infra.BenchmarkParams;
import org.openjdk.jmh.infra.IterationParams;
import org.openjdk.jmh.profile.InternalProfiler;
import org.openjdk.jmh.results.AggregationPolicy;
import org.openjdk.jmh.results.IterationResult;
import org.openjdk.jmh.results.Result;
import org.openjdk.jmh.results.ScalarResult;

/** Reports fork-wide CPU per completed operation, including concurrent JVM work during the window. */
public class ProcessCpuProfiler implements InternalProfiler {
    private final OperatingSystemMXBean operatingSystem =
            ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
    private long start;

    @Override
    public String getDescription() {
        return "JVM process CPU per operation";
    }

    @Override
    public void beforeIteration(BenchmarkParams benchmark, IterationParams iteration) {
        start = operatingSystem.getProcessCpuTime();
    }

    @Override
    @SuppressWarnings("rawtypes") // JMH 1.37's interface uses its raw Result type.
    public Collection<? extends Result> afterIteration(BenchmarkParams benchmark, IterationParams iteration,
                                                       IterationResult result) {
        long elapsed = operatingSystem.getProcessCpuTime() - start;
        long operations = result.getMetadata().getAllOps();
        if (start < 0 || elapsed < 0 || operations == 0) {
            return List.of();
        }
        return List.of(new ScalarResult("jvm.cpu", (double) elapsed / operations, "ns/op", AggregationPolicy.AVG));
    }
}
