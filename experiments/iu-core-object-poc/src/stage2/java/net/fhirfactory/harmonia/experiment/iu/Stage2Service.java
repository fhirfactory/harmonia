/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;

/** The experiment-only PersistenceService facade. Both placements invoke this implementation. */
final class Stage2Service {
    private final Stage2Database database;

    Stage2Service(Stage2Database database) {
        this.database = database;
    }

    /** Caller and server spans retain their own clocks. Bytes include only lab TCP framing. */
    record Call(Reply reply, long clientEncode, long clientDecode, long roundTrip,
                long serverDecode, long serverEncode, int requestBytes, int responseBytes) {
        static Call local(Reply reply) { return new Call(reply, 0, 0, 0, 0, 0, 0, 0); }
    }

    interface Client extends AutoCloseable {
        Call request(Request request);
        default void close() {}
    }

    static Client direct(Stage2Database database) {
        return request -> Call.local(measured(database, request, false));
    }

    Client inProcess() {
        return request -> Call.local(invoke(request));
    }

    Reply invoke(Request request) {
        return measured(database, request, true);
    }

    private static Reply measured(Stage2Database database, Request request, boolean validate) {
        long cpuBefore = cpu();
        long allocated = allocation();
        long started = System.nanoTime();
        Trace trace = new Trace();
        Reply reply;
        if (validate) {
            long start = System.nanoTime();
            boolean valid = valid(request);
            trace.validation = System.nanoTime() - start;
            reply = valid ? database.execute(request, trace)
                    : new Reply(Status.FAILED, 0, java.util.List.of(), trace);
        } else {
            reply = database.execute(request, trace);
        }
        trace.serviceWall = System.nanoTime() - started;
        trace.cpu = cpu() - cpuBefore;
        trace.allocation = allocation() - allocated;
        return reply;
    }

    /** Validates the supported operation shape before the database acquires a connection. */
    private static boolean valid(Request r) {
        if (r.expected() < 0 || r.expected() == Long.MAX_VALUE
                || r.rows().size() > MAX_ROWS || r.references().size() > MAX_ROWS) {
            return false;
        }
        int rows = r.rows().size();
        int refs = r.references().size();
        boolean shape = switch (r.op()) {
            case NOOP, SELECT, READ_RECORD -> rows == 0 && refs == 0;
            case FETCH, FETCH_BATCH -> rows == 0 && refs > 0;
            case APPEND, APPEND_SEQUENTIAL -> rows > 0 && refs == 0;
            case INSERT, UPDATE, WRITE_READ, ADVANCE_RECORD ->
                    rows == 1 && refs == 0 && r.key().equals(r.rows().getFirst().id());
        };
        if (!shape) { return false; }
        for (Row row : r.rows()) {
            if (row.body().length == 0 || row.body().length > MAX_BODY) { return false; }
        }
        return true;
    }
}
