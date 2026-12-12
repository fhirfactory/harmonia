/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

/** Captures actual parked JDBC pool borrowers without changing the Stage 2 pool or JDBC path. */
final class Stage2DParks implements AutoCloseable {
    private static final String PARK = "jdk.ThreadPark";
    private final Path output;
    private final Recording recording = new Recording();

    Stage2DParks(Path output) {
        this.output = output;
        recording.enable(PARK).withThreshold(Duration.ofNanos(10_000)).withStackTrace();
        recording.start();
    }

    /** A queue poll parked inside the adapter indicates a borrower waiting to acquire a connection. */
    private static boolean poolPoll(RecordedEvent event) {
        if (!event.getEventType().getName().equals(PARK) || event.getStackTrace() == null) { return false; }
        return event.getStackTrace().getFrames().stream().anyMatch(frame ->
                frame.getMethod().getType().getName().equals("java.util.concurrent.ArrayBlockingQueue")
                        && frame.getMethod().getName().equals("poll"));
    }

    static long epochNs(Instant instant) {
        return instant.getEpochSecond() * 1_000_000_000L + instant.getNano();
    }

    /** Keeps matching event timestamps and thread ids in compressed, directly inspectable evidence. */
    @Override
    public void close() throws IOException {
        Path dump = Files.createTempFile(output.getParent(), "stage2d-", ".jfr");
        try (recording) {
            recording.stop();
            recording.dump(dump);
            try (var events = new RecordingFile(dump); var rows = Stage2DEvidence.csv(output)) {
                rows.println("start_utc_ns,end_utc_ns,thread_id");
                while (events.hasMoreEvents()) {
                    RecordedEvent event = events.readEvent();
                    if (poolPoll(event)) {
                        Stage2DEvidence.line(rows, epochNs(event.getStartTime()), epochNs(event.getEndTime()),
                                event.getThread().getJavaThreadId());
                    }
                }
                if (rows.checkError()) { throw new IOException("Cannot write pool park evidence"); }
            }
        } finally {
            Files.deleteIfExists(dump);
        }
    }
}
