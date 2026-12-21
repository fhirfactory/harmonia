/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
import java.net.URI;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditParcelCodec;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.*;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/** Offline conformance witness, synthetic test-plan bytes only. No operational authority. */
public final class ParcelWitness {
    /** Independently construct each Java assertion before examining the Python result. */
    public static void main(String[] args) {
        var codec = new AuditParcelCodec(65536);
        var hex = HexFormat.of();
        var topic = Topic.builder().addEntry("Component", "Probe", "000.001").build();
        var instance = new SoftwareComponentInstanceReference("Synthetic", topic, new UUID(0, 1));
        var media = args[0].equals("text") ? "text/plain" : "application/octet-stream";
        var bytes = args[0].equals("text") ? "Aé\n".getBytes(java.nio.charset.StandardCharsets.UTF_8)
                : hex.parseHex("00ff8041");
        var content = args[0].equals("reference") ? Content.reference(URI.create("urn:example:L:r")) : Content.inline(bytes);
        var information = AuditParcelContent.of(ContainerMetadata.of(topic, topic, media),
                ContentMetadata.of(topic, topic, media, ContentDetail.empty()), content, AuditParcelContent.checksum(bytes));
        var parcel = AuditParcel.captured(new UUID(0, 2), Instant.parse("2026-01-02T03:04:05.123456789Z"),
                instance, Map.of(), topic, SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic())), information);
        if (args.length > 1 && !parcel.equals(codec.decode(hex.parseHex(args[1])))) {
            throw new AssertionError("Unexpected cross-runtime parcel");
        }
        System.out.println(hex.formatHex(codec.encode(parcel)));
    }
}
