/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Lab request and receipt shared by the JDBC driver, facade and transport. */
final class Stage2Protocol {
    static final UUID NO_KEY = new UUID(0, 0);
    static final int MAX_ROWS = 256;
    static final int MAX_BODY = 2_200_000;
    private static final ThreadMXBean THREADS = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);

    private Stage2Protocol() {}

    enum Op {
        NOOP, SELECT, INSERT, UPDATE, WRITE_READ, APPEND, APPEND_SEQUENTIAL, FETCH, FETCH_BATCH,
        READ_RECORD, ADVANCE_RECORD
    }

    enum Status { OK, LOCAL_COMMIT, CONFLICT, MISSING, FAILED, TIMEOUT, INDETERMINATE, PARTIAL_LOCAL }

    /** For measured writes the input bytes are caller-owned and treated as immutable. */
    record Row(UUID id, byte[] body) {
        Row {
            Objects.requireNonNull(id);
            Objects.requireNonNull(body);
        }
    }

    /** Expected is the comparator's ordinary SQL version, independent of any IU revision. */
    record Request(Op op, UUID key, long expected, List<Row> rows, List<UUID> references) {
        Request {
            Objects.requireNonNull(op);
            Objects.requireNonNull(key);
            rows = List.copyOf(rows);
            references = List.copyOf(references);
        }

        static Request of(Op op, UUID key) {
            return new Request(op, key, 0, List.of(), List.of());
        }

        static Request write(Op op, Row row) {
            return new Request(op, row.id(), 0, List.of(row), List.of());
        }

        static Request append(Op op, List<Row> rows) {
            return new Request(op, NO_KEY, 0, rows, List.of());
        }

        static Request fetch(Op op, List<UUID> ids) {
            return new Request(op, NO_KEY, 0, List.of(), ids);
        }
    }

    /** Result and factual local commit count. A partial result preserves earlier commits. */
    record Reply(Status status, long version, List<Row> rows, Trace trace) {
        Reply {
            rows = List.copyOf(rows);
        }
    }

    /** Disjoint local JDBC operation timings and facade observations for one request. */
    static final class Trace {
        long validation;
        long acquire;
        long select;
        long insert;
        long update;
        long commit;
        long serviceWall;
        long cpu;
        long allocation;
        int statements;
        int transactions;
        int commits;

        void merge(Trace other) {
            validation += other.validation;
            acquire += other.acquire;
            select += other.select;
            insert += other.insert;
            update += other.update;
            commit += other.commit;
            serviceWall += other.serviceWall;
            cpu += other.cpu;
            allocation += other.allocation;
            statements += other.statements;
            transactions += other.transactions;
            commits += other.commits;
        }
    }

    /** Monotonic per-thread CPU/allocation counters for platform-thread lab workers. */
    static long cpu() {
        return THREADS.getCurrentThreadCpuTime();
    }

    static long allocation() {
        return THREADS.getThreadAllocatedBytes(Thread.currentThread().threadId());
    }
}
