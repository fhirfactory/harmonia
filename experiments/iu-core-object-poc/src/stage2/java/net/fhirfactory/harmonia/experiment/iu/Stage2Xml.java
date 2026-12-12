/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitRelationship;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipRole;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipType;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.IuCodec.Kind;
import static net.fhirfactory.harmonia.experiment.iu.ObjectCodec.Fact;
import static net.fhirfactory.harmonia.experiment.iu.ObjectCodec.StatePart;

/**
 * Version 1 of the lab XML document format. Typed fields, exact references and
 * link roles are XML values. Only the opaque fixture payload uses base64.
 */
final class Stage2Xml {
    private static final ThreadLocal<DocumentBuilder> PARSER = ThreadLocal.withInitial(Stage2Xml::parser);
    private static final ThreadLocal<Transformer> WRITER = ThreadLocal.withInitial(Stage2Xml::writer);
    private static final InformationUnit PROFILE = IuCodec.unit(Stage2Protocol.NO_KEY, Kind.WHOLE,
            new byte[] { 0 }, List.of());

    private Stage2Xml() {}

    /** Encodes the typed comparator without an IU envelope. */
    static byte[] encodeTyped(CoreObject value) {
        Element root = root();
        writeValue(root, value);
        return wire(root);
    }

    static CoreObject decodeTyped(byte[] wire) {
        Object result = readValue(onlyValue(read(wire)));
        if (result instanceof CoreObject object) { return object; }
        throw bad("Expected a complete typed object");
    }

    /** Converts the Stage 1 inline payload to explicit XML fields and keeps the IU metadata profile. */
    static byte[] encodeUnit(InformationUnit unit) {
        Kind kind = kind(unit);
        verifyProfile(unit, kind);
        byte[] payload = IuCodec.body(unit, kind);
        Object value = switch (kind) {
            case WHOLE -> ObjectCodec.decodeObject(payload);
            case STABLE -> ObjectCodec.decodeStable(payload);
            case STATE -> ObjectCodec.decodeStatePart(payload);
            case FACT -> ObjectCodec.decodeFact(payload);
        };
        Element root = root();
        Element envelope = add(root, "iu");
        attr(envelope, "id", unit.getId());
        attr(envelope, "kind", kind);
        for (InformationUnitRelationship link : unit.getMetadata().getRelationships().getRelationships()) {
            if (link.getType() != RelationshipType.INTERNAL_IU) { throw bad("Unsupported relationship type"); }
            Element node = add(envelope, "link");
            attr(node, "role", role(link.getRole().name()));
            attr(node, "target", link.getTargetInformationUnitId().orElseThrow());
        }
        writeValue(add(envelope, "value"), value);
        return wire(root);
    }

    /** Restores the same Stage 1 Calliope representation, including its original binary Content. */
    static InformationUnit decodeUnit(byte[] bytes) {
        Element envelope = named(onlyValue(read(bytes)), "iu");
        Kind kind = Kind.valueOf(required(envelope, "kind"));
        List<InformationUnitRelationship> links = new ArrayList<>();
        for (Element link : children(envelope, "link")) {
            links.add(InformationUnitRelationship.toInformationUnit(role(required(link, "role")), uuid(link, "target")));
        }
        Object value = readValue(onlyValue(one(envelope, "value")));
        byte[] content = switch (kind) {
            case WHOLE -> ObjectCodec.encodeObject(type(value, CoreObject.class));
            case STABLE -> ObjectCodec.encodeStable(type(value, Stable.class));
            case STATE -> ObjectCodec.encodeStatePart(type(value, StatePart.class));
            case FACT -> ObjectCodec.encodeFact(type(value, Fact.class));
        };
        return IuCodec.unit(uuid(envelope, "id"), kind, content, links);
    }

    private static void writeValue(Element root, Object value) {
        switch (value) {
            case Pragma p -> {
                Element node = add(root, "pragma");
                attr(node, "id", p.id());
                writeProvenance(node, p.provenance());
                writeBody(node, p.inputs(), p.payload());
            }
            case Pragmatosis p -> {
                Element node = add(root, "pragmatosis");
                writeValue(node, p.stable());
                writeState(node, p.state());
            }
            case PetasosParcel p -> {
                Element node = add(root, "parcel");
                attr(node, "id", p.id());
                attr(node, "correlation", p.correlation());
                attr(node, "destination", p.destination());
                attr(node, "delivery", p.delivery());
                writeBody(node, p.references(), p.payload());
            }
            case Stable stable -> {
                Element node = add(root, "stable");
                attr(node, "id", stable.id());
                attr(node, "originatingPragma", stable.originatingPragma());
                attr(node, "receiver", stable.receiver());
                writeProvenance(node, stable.provenance());
                writeBody(node, stable.inputs(), stable.payload());
            }
            case StatePart state -> {
                Element node = add(root, "statePart");
                attr(node, "object", state.objectId());
                attr(node, "stableIU", state.stableUnitId());
                writeState(node, state.state());
            }
            case Fact fact -> {
                Element node = add(root, "fact");
                attr(node, "object", fact.objectId());
                attr(node, "predecessor", fact.predecessor());
                attr(node, "expected", fact.expectedSequence());
                attr(node, "operation", fact.change().operation());
                attr(node, "recordTransition", fact.change().recordTransition());
                for (Edit edit : fact.change().edits()) {
                    Element entry = add(node, "edit");
                    attr(entry, "index", edit.index());
                    attr(entry, "v", HexFormat.of().toHexDigits(edit.value()));
                }
            }
            default -> throw bad("Unsupported lab value");
        }
    }

    private static Object readValue(Element node) {
        return switch (node.getTagName()) {
            case "pragma" -> new Pragma(uuid(node, "id"), readProvenance(node), references(node), payload(node));
            case "pragmatosis" -> new Pragmatosis(readStable(one(node, "stable")), readState(one(node, "state")));
            case "parcel" -> new PetasosParcel(uuid(node, "id"), uuid(node, "correlation"),
                    required(node, "destination"), references(node), payload(node),
                    Delivery.valueOf(required(node, "delivery")));
            case "stable" -> readStable(node);
            case "statePart" -> new StatePart(uuid(node, "object"), uuid(node, "stableIU"),
                    readState(one(node, "state")));
            case "fact" -> {
                List<Edit> edits = new ArrayList<>();
                for (Element entry : children(node, "edit")) {
                    edits.add(new Edit(Integer.parseInt(required(entry, "index")), hex(entry)));
                }
                boolean record = switch (required(node, "recordTransition")) {
                    case "true" -> true;
                    case "false" -> false;
                    default -> throw bad("Invalid recordTransition");
                };
                yield new Fact(uuid(node, "object"), uuid(node, "predecessor"),
                        Long.parseLong(required(node, "expected")), new Change(uuid(node, "operation"), edits, record));
            }
            default -> throw bad("Unsupported lab XML element: " + node.getTagName());
        };
    }

    private static void writeState(Element parent, State state) {
        Element node = add(parent, "state");
        attr(node, "sequence", state.sequence());
        attr(node, "operation", state.operation());
        for (int i = 0; i < state.attributes().size(); i++) {
            attr(add(node, "a"), "v", HexFormat.of().toHexDigits(state.attributes().at(i)));
        }
    }

    private static State readState(Element node) {
        List<Element> elements = children(node, "a");
        int[] values = new int[elements.size()];
        for (int i = 0; i < values.length; i++) { values[i] = hex(elements.get(i)); }
        return new State(Long.parseLong(required(node, "sequence")), uuid(node, "operation"), Attributes.copyOf(values));
    }

    private static int hex(Element node) {
        String value = required(node, "v");
        if (value.length() != 8) { throw bad("Expected a fixed-width attribute"); }
        return HexFormat.fromHexDigits(value);
    }

    private static void writeProvenance(Element parent, Provenance provenance) {
        Element node = add(parent, "provenance");
        attr(node, "source", provenance.source());
        attr(node, "observedAt", provenance.observedAt());
    }

    private static Provenance readProvenance(Element parent) {
        Element node = one(parent, "provenance");
        return new Provenance(uuid(node, "source"), Instant.parse(required(node, "observedAt")));
    }

    private static Stable readStable(Element node) {
        return new Stable(uuid(node, "id"), readProvenance(node), uuid(node, "originatingPragma"),
                required(node, "receiver"), references(node), payload(node));
    }

    private static void writeBody(Element node, List<ExactReference> references, Payload payload) {
        for (ExactReference ref : references) {
            Element child = add(node, "ref");
            attr(child, "iu", ref.iuId());
            attr(child, "version", ref.version());
        }
        add(node, "payload").setTextContent(Base64.getEncoder().encodeToString(payload.bytes()));
    }

    private static List<ExactReference> references(Element node) {
        List<ExactReference> refs = new ArrayList<>();
        for (Element ref : children(node, "ref")) {
            refs.add(new ExactReference(uuid(ref, "iu"), Long.parseLong(required(ref, "version"))));
        }
        return refs;
    }

    private static Payload payload(Element node) {
        byte[] bytes = Base64.getDecoder().decode(one(node, "payload").getTextContent());
        if (bytes.length > Wire.MAX_PAYLOAD) { throw bad("Oversized fixture payload"); }
        return new Payload(bytes);
    }

    private static Kind kind(InformationUnit unit) {
        for (Kind kind : Kind.values()) {
            if (kind.concept.getCanonicalNameWithVersion().equals(unit.getInformationConcept().getCanonicalNameWithVersion())) {
                return kind;
            }
        }
        throw bad("Unknown IU kind");
    }

    private static void verifyProfile(InformationUnit unit, Kind kind) {
        var metadata = unit.getMetadata();
        var defaults = PROFILE.getMetadata();
        if (!unit.getDescription().equals(PROFILE.getDescription()) || !unit.getQuality().equals(PROFILE.getQuality())
                || !unit.getRepresentation().getContainerMetadata().equals(PROFILE.getRepresentation().getContainerMetadata())
                || !unit.getRepresentation().getContentMetadata().equals(kind.contentMetadata)
                || !metadata.getInformationAuthority().getCanonicalNameWithVersion().equals(
                        defaults.getInformationAuthority().getCanonicalNameWithVersion())
                || !metadata.getPersistenceLifecycle().equals(defaults.getPersistenceLifecycle())
                || !metadata.getOrigin().equals(defaults.getOrigin()) || !metadata.getCoordinates().equals(defaults.getCoordinates())
                || !metadata.getCacheLifecycle().equals(defaults.getCacheLifecycle())
                || !metadata.getSecurity().equals(defaults.getSecurity())) {
            throw bad("IU metadata outside the lab XML profile");
        }
    }

    private static RelationshipRole role(String role) {
        return switch (role) {
            case "BASED_ON" -> RelationshipRole.BASED_ON;
            case "DERIVED_FROM" -> RelationshipRole.DERIVED_FROM;
            default -> throw bad("Unsupported relationship role");
        };
    }

    private static Element root() {
        Document document = PARSER.get().newDocument();
        Element root = document.createElement("stage2");
        document.appendChild(root);
        attr(root, "version", 1);
        return root;
    }

    private static byte[] wire(Element root) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            WRITER.get().transform(new DOMSource(root.getOwnerDocument()), new StreamResult(out));
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot encode lab XML", e);
        }
    }

    private static Element read(byte[] bytes) {
        if (bytes.length > Stage2Protocol.MAX_BODY) { throw bad("Oversized lab document"); }
        try {
            Element root = named(PARSER.get().parse(new ByteArrayInputStream(bytes)).getDocumentElement(), "stage2");
            if (!required(root, "version").equals("1")) { throw bad("Unknown lab XML version"); }
            return root;
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot decode lab XML", e);
        }
    }

    private static DocumentBuilder parser() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler() {
                @Override public void error(SAXParseException error) throws SAXParseException { throw error; }
                @Override public void fatalError(SAXParseException error) throws SAXParseException { throw error; }
            });
            return builder;
        } catch (Exception e) {
            throw new IllegalStateException("Cannot configure lab XML parser", e);
        }
    }

    private static Transformer writer() {
        try {
            TransformerFactory factory = TransformerFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
            return factory.newTransformer();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot configure lab XML writer", e);
        }
    }

    private static Element add(Element parent, String name) {
        Element child = parent.getOwnerDocument().createElement(name);
        parent.appendChild(child);
        return child;
    }

    private static void attr(Element node, String name, Object value) {
        node.setAttribute(name, value.toString());
    }

    private static String required(Element node, String name) {
        if (!node.hasAttribute(name)) { throw bad("Missing XML attribute: " + name); }
        return node.getAttribute(name);
    }

    private static UUID uuid(Element node, String name) { return UUID.fromString(required(node, name)); }

    private static Element named(Element node, String name) {
        if (!node.getTagName().equals(name)) { throw bad("Expected XML element: " + name); }
        return node;
    }

    private static List<Element> children(Element parent, String name) {
        List<Element> found = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element e && (name == null || e.getTagName().equals(name))) { found.add(e); }
        }
        if (found.size() > Wire.MAX_ITEMS + 1) { throw bad("Too many XML elements"); }
        return found;
    }

    private static Element one(Element parent, String name) {
        List<Element> found = children(parent, name);
        if (found.size() != 1) { throw bad("Expected one XML element: " + name); }
        return found.getFirst();
    }

    private static Element onlyValue(Element parent) { return one(parent, null); }

    private static <T> T type(Object value, Class<T> expected) {
        if (!expected.isInstance(value)) { throw bad("Unexpected XML value type"); }
        return expected.cast(value);
    }

    private static IllegalArgumentException bad(String message) { return new IllegalArgumentException(message); }
}
