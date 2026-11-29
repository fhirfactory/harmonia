/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static net.fhirfactory.harmonia.experiment.iu.Stage2DIntent.Position;
import static net.fhirfactory.harmonia.experiment.iu.Stage2DWave.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.Status;

/** Checks the comparator directly, outside timing and with its own database connection. */
final class Stage2DOracle {
    private Stage2DOracle() {}

    record Accepted(Stage2DIntent intent, long version, int round) {}
    record Verification(Map<UUID, Position> heads, int accepted, int initialAccepted, int historyRows) {}

    static Map<UUID, Position> heads(Connection connection) throws SQLException {
        Map<UUID, Position> result = new LinkedHashMap<>();
        try (var query = connection.createStatement();
             var rows = query.executeQuery("SELECT id, version, body FROM heads ORDER BY id")) {
            while (rows.next()) {
                UUID id = rows.getObject(1, UUID.class);
                result.put(id, Position.decode(id, rows.getLong(2), rows.getBytes(3)));
            }
        }
        return result;
    }

    /** Replays every accepted logical intent in committed version order and compares all history and heads. */
    static Verification verify(Connection connection, Map<UUID, Position> before,
                               Result wave, Scenario scenario) throws SQLException {
        Map<UUID, Accepted> pending = new HashMap<>();
        int initialAccepted = 0;
        for (var worker : wave.activities()) {
            Activity activity = worker.activity();
            Stage2DIntent intent = activity.plan().intent();
            check(intent.original().equals(before.get(intent.key())), "Initial predecessor does not match the head");
            Attempt previous = null;
            int commits = 0;
            for (Attempt attempt : activity.attempts()) {
                var reply = attempt.call().reply();
                if (attempt.kind() == Kind.RELOAD) {
                    check(previous != null && previous.call().reply().status() == Status.CONFLICT,
                            "A reload followed something other than a confirmed rejection");
                }
                if (attempt.kind() == Kind.RETRY) {
                    check(!intent.predecessorBound() && previous != null && previous.kind() == Kind.RELOAD
                                    && previous.call().reply().status() == Status.OK
                                    && previous.call().reply().version() == attempt.expected(),
                            "A retry did not use its reloaded predecessor");
                }
                if (reply.status() == Status.LOCAL_COMMIT) {
                    check(attempt.kind() != Kind.RELOAD && reply.version() == attempt.expected() + 1,
                            "Incorrect version in local receipt");
                    check(pending.put(intent.operation(), new Accepted(intent, reply.version(), attempt.round())) == null,
                            "Duplicate accepted operation identity");
                    commits++;
                    if (attempt.kind() == Kind.INITIAL) { initialAccepted++; }
                }
                previous = attempt;
            }
            check(commits == (activity.end() == End.ACCEPTED ? 1 : 0), "Activity receipt count differs from outcome");
            check(activity.end() != End.UNRESOLVED, "A transition receipt is indeterminate");
        }
        if (scenario != Scenario.INDEPENDENT) {
            check(initialAccepted <= 1, "Multiple accepted transitions from the same initial predecessor");
        }
        int accepted = pending.size();
        int counted = 0;
        Map<UUID, Position> after = new HashMap<>(before);
        long minimum = before.values().stream().mapToLong(Position::version).min().orElseThrow();
        try (var query = connection.prepareStatement(
                "SELECT id, version, body FROM history WHERE version > ? ORDER BY id, version")) {
            query.setLong(1, minimum);
            try (var history = query.executeQuery()) {
                while (history.next()) {
                    UUID key = history.getObject(1, UUID.class);
                    Position previous = after.get(key);
                    check(previous != null, "Unexpected identity appeared in history");
                    long version = history.getLong(2);
                    if (version <= before.get(key).version()) { continue; }
                    Position stored = Position.decode(key, version, history.getBytes(3));
                    Accepted receipt = pending.remove(stored.value().state().operation());
                    check(receipt != null && receipt.intent().key().equals(key) && receipt.version() == version,
                            "History contains a change without a matching local receipt");
                    check(version == previous.version() + 1
                                    && receipt.intent().applyTo(previous).equals(stored.value()),
                            "History sequence or reconstructed intent differs from the stored image");
                    after.put(key, stored);
                    counted++;
                }
            }
        }
        check(pending.isEmpty(), "A local receipt is missing from immutable history");
        check(after.equals(heads(connection)), "The authoritative heads differ from replayed history");
        return new Verification(after, accepted, initialAccepted, counted);
    }

    static void check(boolean passed, String message) {
        if (!passed) { throw new IllegalStateException(message); }
    }
}
