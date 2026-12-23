/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core.transport;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.kleio.core.AuditParcelCodec;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditSatellite;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import org.jgroups.Address;

/**
 * Protected per-occurrence request and reply. The signed request contains a fresh
 * correlation nonce, a host-verified operation binding and one canonical parcel.
 * A receipt attests to the entire request digest and the original established
 * database time and occurrence. Neither a missing reply nor a transport ACK confirms.
 */
public final class JGroupsAuditExchange implements AuditSatellite.Exchange {
    private static final int DIGEST_BYTES = 32;
    private static final AuditParcelCodec CODEC = new AuditParcelCodec(Integer.MAX_VALUE - 64);
    private final ProtectedAuditChannel channel;
    private final Host host;
    private final AuditFrames frames;
    private final Map<UUID, Waiting> waiting = new ConcurrentHashMap<>();

    /** Host chooses a current authorised destination and independently binds exact operation facts. */
    public interface Host {
        /** Withhold on absent permission. Digest covers operation, actor, purpose and exact revision where applicable. */
        byte[] authorisedBinding(AuditSatellite.Submission submission);
        /** An ordinary host cannot acquire import privileges through a new wire flag. */
        default byte[] authorisedImport(AuditSatellite.Submission submission) {
            throw new SecurityException("Journal import not authorised");
        }
        /**
         * Reconcile a verified result with protected producer custody. This callback may run
         * after caller timeout. A host without custody must leave the obligation outstanding.
         */
        default void verified(VerifiedReceipt receipt) { }

        /** Protected custody may outlive the caller and the in-memory correlation cache. */
        default AuditSatellite.Submission outstanding(UUID occurrence) throws java.io.IOException { return null; }

        /** Select a current Central by deployment identity and view, never a broadcast. */
        Address destination();
        /** Recheck current responder authority and exact binding before releasing a waiting call. */
        boolean accepts(UUID central, AuditSatellite.Submission submission, byte[] binding);
    }

    /** Central implementation must independently verify original facts and persist their binding atomically. */
    @FunctionalInterface
    public interface Provider {
        /** Authenticate the origin behind the Satellite and check establishment and the correlated response within that interaction. */
        AuditPersistenceResult establish(UUID satellite, byte[] binding, AuditParcel source);

        /** Only a provider with independently governed journal verification may accept import. */
        default AuditPersistenceResult importJournal(UUID satellite, byte[] binding, AuditParcel source) {
            throw new SecurityException("Journal import unavailable");
        }
    }

    /** Start the sending endpoint. The host owns channel shutdown after draining its Satellite. */
    public JGroupsAuditExchange(ProtectedAuditChannel channel, String cluster, Host host) {
        this.channel = Objects.requireNonNull(channel);
        frames = new AuditFrames(channel.timing);
        this.host = Objects.requireNonNull(host);
        channel.join(cluster, false, this::receive);
    }

    /** Install the provider on a separately keyed Central channel. No success is sent before verified commit. */
    public static void serve(ProtectedAuditChannel channel, String cluster, Provider provider) {
        serve(channel, cluster, provider, 1);
    }

    /** The provisioned target count remains fixed through network partitions and failover. */
    public static void serve(ProtectedAuditChannel channel, String cluster, Provider provider, int members) {
        Objects.requireNonNull(provider);
        var assembler = new AuditFrames(channel.timing, members);
        channel.join(cluster, true, request -> {
            byte[] complete = null;
            try {
                try {
                    complete = assembler.accept(request, System.nanoTime());
                } catch (AuditFrames.Full pressure) {
                    channel.send(request.address(), refusal(request));
                    return;
                }
                if (complete == null) {
                    return;
                }
                var body = ByteBuffer.wrap(complete);
                UUID nonce = new UUID(body.getLong(), body.getLong());
                byte[] binding = new byte[DIGEST_BYTES];
                body.get(binding);
                byte purpose = body.get();
                if (purpose != 0 && purpose != 1) {
                    return;
                }
                byte[] encoded = new byte[body.remaining()];
                body.get(encoded);
                var source = CODEC.decode(encoded);
                var result = purpose == 1 ? provider.importJournal(request.signer(), binding, source)
                        : provider.establish(request.signer(), binding, source);
                if (result.failureCode().orElse(null) == AuditPersistenceResult.FailureCode.DISPATCH_FULL) {
                    var occurrence = source.getIdentifier();
                    var refusal = ByteBuffer.allocate(RECEIPT_BYTES)
                            .putLong(nonce.getMostSignificantBits()).putLong(nonce.getLeastSignificantBits())
                            .putLong(occurrence.getMostSignificantBits()).putLong(occurrence.getLeastSignificantBits())
                            .put(BUSY).put(digest(complete)).putLong(0).putInt(0);
                    channel.send(request.address(), refusal.array());
                    return;
                }
                var persisted = result.persistedParcel().orElseThrow();
                if (!source.sameAssertion(persisted)) {
                    return;
                }
                Instant recorded = persisted.getTimePersisted().orElseThrow();
                // Only a verified authoritative commit can emit this fixed-width, signed v2 response.
                UUID occurrence = source.getIdentifier();
                var response = ByteBuffer.allocate(RECEIPT_BYTES)
                        .putLong(nonce.getMostSignificantBits()).putLong(nonce.getLeastSignificantBits())
                        .putLong(occurrence.getMostSignificantBits()).putLong(occurrence.getLeastSignificantBits())
                        .put(COMMITTED).put(digest(complete))
                        .putLong(recorded.getEpochSecond()).putInt(recorded.getNano());
                channel.send(request.address(), response.array());
            } catch (Exception unavailable) {
                // Withhold confirmation. No untrusted parser, store or transport diagnostics escape.
            } finally {
                if (complete != null) assembler.release(complete);
            }
        });
        channel.supervise(assembler);
    }

    /** Echo only the authenticated request correlation. The zero timestamp cannot assert a write. */
    static byte[] refusal(ProtectedAuditChannel.Frame opening) {
        var input = ByteBuffer.wrap(opening.body());
        var digest = new byte[DIGEST_BYTES];
        input.get(digest);
        input.position(AuditFrames.HEADER);
        long high = input.getLong();
        long low = input.getLong();
        input.position(input.position() + DIGEST_BYTES);
        byte purpose = input.get();
        if (purpose != 0 && purpose != 1) throw new IllegalArgumentException("Invalid purpose");
        UUID occurrence = AuditParcelCodec.refusalIdentifier(input);
        return ByteBuffer.allocate(RECEIPT_BYTES).putLong(high).putLong(low)
                .putLong(occurrence.getMostSignificantBits()).putLong(occurrence.getLeastSignificantBits())
                .put(BUSY).put(digest).putLong(0).putInt(0).array();
    }

    /** Select the locally verified purpose on every attempt, including each frame. */
    private byte[] authorise(AuditSatellite.Submission submission) {
        return submission.journalImport() ? host.authorisedImport(submission) : host.authorisedBinding(submission);
    }

    /** Stream each batch member independently within one shared deadline, preserving partial outcomes. */
    @Override
    public Map<UUID, AuditPersistenceResult> send(List<AuditSatellite.Submission> batch, Duration remaining)
            throws InterruptedException {
        Map<UUID, AuditPersistenceResult> results = new ConcurrentHashMap<>();
        deliver(batch, remaining, reply -> results.put(reply.identifier(), reply));
        return Map.copyOf(results);
    }

    /** Publish validated receipts immediately, even while another request is still awaiting its reply. */
    @Override
    public void deliver(List<AuditSatellite.Submission> batch, Duration remaining,
                        java.util.function.Consumer<AuditPersistenceResult> completed) throws InterruptedException {
        long deadline = System.nanoTime() + remaining.toNanos();
        Map<UUID, Long> deadlines = new HashMap<>();
        batch.forEach(item -> deadlines.put(item.parcel().getIdentifier(), deadline));
        deliverUntil(batch, deadlines, completed);
    }

    /** An expired sibling cannot terminate the batch or donate its remaining time to another occurrence. */
    @Override
    public void deliverUntil(List<AuditSatellite.Submission> batch, Map<UUID, Long> deadlines,
                             java.util.function.Consumer<AuditPersistenceResult> completed) throws InterruptedException {
        long duplicateWindow = channel.timing.duration("transport.duplicateWindow").toNanos();
        Map<UUID, Waiting> pending = new HashMap<>();
        try {
            for (var submission : batch) {
                Long deadline = deadlines.get(submission.parcel().getIdentifier());
                if (deadline == null || deadline - System.nanoTime() <= 0) {
                    continue;
                }
                try {
                    long start = System.nanoTime();
                    byte[] binding = authorise(submission).clone();
                    if (binding.length != DIGEST_BYTES || submission.operation() != null
                            && !MessageDigest.isEqual(binding, submission.operation().binding())) {
                        continue;
                    }
                    UUID nonce = UUID.randomUUID();
                    byte[] frame = CODEC.encode(submission.parcel());
                    var body = ByteBuffer.allocate(49 + frame.length)
                            .putLong(nonce.getMostSignificantBits()).putLong(nonce.getLeastSignificantBits())
                            .put(binding).put((byte) (submission.journalImport() ? 1 : 0)).put(frame).array();
                    var entry = new Waiting(submission, binding, digest(body), completed, new CompletableFuture<>(),
                            deadline, deadline + duplicateWindow);
                    if (waiting.putIfAbsent(nonce, entry) == null) {
                        pending.put(nonce, entry);
                        Address target = host.destination();
                        if (System.nanoTime() - start >= channel.timing.duration("transport.open").toNanos()) {
                            waiting.remove(nonce, entry);
                            pending.remove(nonce);
                            continue;
                        }
                        long transfer = channel.timing.duration("transport.transfer").toNanos();
                        for (int offset = 0; offset < body.length;) {
                            if (entry.reply().isDone() || !MessageDigest.isEqual(binding, authorise(submission))) break;
                            long now = System.nanoTime();
                            if (deadline - now <= channel.timing.duration("transport.receipt").toNanos()
                                    || now - start >= transfer) {
                                break;
                            }
                            channel.send(target, frames.part(body, entry.digest(), offset));
                            offset += Math.min(frames.payload(), body.length - offset);
                        }
                    }
                } catch (InterruptedException interrupted) {
                    throw interrupted;
                } catch (Exception unavailable) {
                    // The remaining independently authorised submissions can still proceed.
                }
            }
            for (var entry : pending.values()) {
                try {
                    entry.reply().get(Math.max(0, entry.deadline() - System.nanoTime()), TimeUnit.NANOSECONDS);
                } catch (java.util.concurrent.TimeoutException | java.util.concurrent.ExecutionException unavailable) {
                    // Only verified, completed entries appear in the result map.
                }
            }
        } finally {
            // A timed-out call cannot acquire retrospective success. Keep a bounded number
            // of original submissions solely for authenticated, late custody reconciliation.
            pending.forEach((nonce, entry) -> retainLate(nonce, entry));
        }
    }

    private long lateBytes;
    private int lateCount;

    /** Charge retained payloads to a finite local correlation budget until expiry. */
    private synchronized void retainLate(UUID nonce, Waiting entry) {
        if (waiting.get(nonce) != entry) {
            return;
        }
        long size = entry.submission().parcel().getInformation().getContent().getInlineByteLength().orElse(0);
        long remaining = entry.expires() - System.nanoTime();
        if (remaining <= 0 || lateCount >= channel.timing.values().get("satellite.queue")
                || size > channel.timing.bytes("satellite.queueBytes") - lateBytes) {
            waiting.remove(nonce, entry);
            return;
        }
        lateCount++;
        lateBytes += size;
        CompletableFuture.delayedExecutor(remaining, TimeUnit.NANOSECONDS).execute(() -> {
            synchronized (this) {
                waiting.remove(nonce, entry);
                lateCount--;
                lateBytes -= size;
            }
        });
    }

    private static final byte BUSY = 2;
    private static final byte COMMITTED = 1;
    private static final int RECEIPT_BYTES = 16 + 16 + 1 + DIGEST_BYTES + 12;

    /**
     * Local proof created only by the authenticated receipt path. Keep a reference to the
     * immutable submitted assertion for the final caller check. No authoritative route,
     * writer details or payload are returned by the remote peer.
     */
    public static final class VerifiedReceipt {
        private final AuditParcel submitted;
        private final Instant recorded;

        private final byte[] operation;
        private final boolean importing;

        private VerifiedReceipt(AuditParcel submitted, Instant recorded, byte[] binding, boolean importing) {
            this.operation = binding.clone();
            this.importing = importing;
            this.submitted = submitted;
            this.recorded = recorded;
        }

        /** Require the same independently verified operation, revision and invocation purpose. */
        public boolean matchesOperation(byte[] binding, boolean journalImport) {
            return journalImport == importing && MessageDigest.isEqual(operation, binding);
        }

        /** Original immutable occurrence identity. */
        public UUID identifier() { return submitted.getIdentifier(); }

        /** Original authoritative establishment instant, including across later retries. */
        public Instant recorded() { return recorded; }

        /** Disallow using a successful receipt for another assertion sharing its UUID. */
        public boolean matches(AuditParcel source) { return submitted.sameAssertion(source); }
    }

    /** Check the exact signed request digest including its attempt, operation and payload. */
    private void receive(ProtectedAuditChannel.Frame frame) {
        if (frame.body().length != RECEIPT_BYTES) {
            return;
        }
        var body = ByteBuffer.wrap(frame.body());
        var nonce = new UUID(body.getLong(), body.getLong());
        var occurrence = new UUID(body.getLong(), body.getLong());
        var entry = waiting.get(nonce);
        if (entry == null || entry.expires() - System.nanoTime() <= 0) {
            reconcileLate(frame, nonce, occurrence, body);
            return;
        }
        byte status = body.get();
        if ((status != COMMITTED && status != BUSY)
                || !occurrence.equals(entry.submission().parcel().getIdentifier())) {
            return;
        }
        byte[] digest = new byte[DIGEST_BYTES];
        body.get(digest);
        long seconds = body.getLong();
        int nanos = body.getInt();
        if (nanos < 0 || nanos >= 1_000_000_000 || !MessageDigest.isEqual(entry.digest(), digest)
                || !host.accepts(frame.signer(), entry.submission(), entry.binding().clone())) {
            return;
        }
        if (status == BUSY) {
            if (seconds == 0 && nanos == 0 && entry.deadline() - System.nanoTime() > 0 && waiting.remove(nonce, entry)) {
                var refusal = AuditPersistenceResult.unresolved(occurrence, AuditPersistenceResult.FailureCode.DISPATCH_FULL);
                entry.completed().accept(refusal);
                entry.reply().complete(refusal);
            }
            return;
        }
        var result = AuditPersistenceResult.confirmed(new VerifiedReceipt(entry.submission().parcel(),
                Instant.ofEpochSecond(seconds, nanos), entry.binding(), entry.submission().journalImport()));
        long now = System.nanoTime();
        if (entry.expires() - now > 0 && waiting.remove(nonce, entry)) {
            if (entry.deadline() - now > 0) {
                entry.completed().accept(result);
                entry.reply().complete(result);
            }
            host.verified(result.receipt().orElseThrow());
        }
    }

    /**
     * Recompute the exact signed request from durable custody and the returned nonce.
     * Only an independently accepted Central signature and complete matching digest
     * can release custody. This path cannot complete a timed-out caller.
     */
    private void reconcileLate(ProtectedAuditChannel.Frame frame, UUID nonce, UUID occurrence, ByteBuffer body) {
        try {
            if (body.get() != COMMITTED) return;
            var request = host.outstanding(occurrence);
            if (request == null || !request.parcel().getIdentifier().equals(occurrence)) return;
            byte[] binding = request.operation().binding();
            if (!host.accepts(frame.signer(), request, binding.clone())) return;
            var hash = MessageDigest.getInstance("SHA-256");
            hash.update(ByteBuffer.allocate(49).putLong(nonce.getMostSignificantBits())
                    .putLong(nonce.getLeastSignificantBits()).put(binding)
                    .put((byte) (request.journalImport() ? 1 : 0)).array());
            byte[] expected = hash.digest(CODEC.encode(request.parcel()));
            byte[] received = new byte[DIGEST_BYTES];
            body.get(received);
            long seconds = body.getLong();
            int nanos = body.getInt();
            if (nanos >= 0 && nanos < 1_000_000_000 && MessageDigest.isEqual(expected, received)) {
                host.verified(new VerifiedReceipt(request.parcel(), Instant.ofEpochSecond(seconds, nanos),
                        binding, request.journalImport()));
            }
        } catch (java.io.IOException | java.security.NoSuchAlgorithmException unavailable) {
            // Unavailable custody or digest provider leaves the obligation outstanding.
        }
    }

    private static byte[] digest(byte[] body) throws java.security.NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256").digest(body);
    }

    /** Separate the original caller deadline from the late correlation window. */
    private record Waiting(AuditSatellite.Submission submission, byte[] binding, byte[] digest,
                           java.util.function.Consumer<AuditPersistenceResult> completed,
                           CompletableFuture<AuditPersistenceResult> reply, long deadline, long expires) { }
}
