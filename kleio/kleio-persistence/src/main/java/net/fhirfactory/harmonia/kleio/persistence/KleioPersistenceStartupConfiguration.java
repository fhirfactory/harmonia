/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXParseException;
import org.xml.sax.SAXException;

/**
 * Validated Kleio persistence startup options sourced from {@code kleio-persistence-startup.xml}.
 *
 * <p>The inline byte limit is operational, not architectural. Zero means no additional application-level cap;
 * PostgreSQL {@code BYTEA} and the JVM byte-array representation retain their inherent limits. A positive value
 * rejects a new larger capture before a write transaction, with an explicit result and no truncation, fallback
 * reference, or partial Context/Value write. An existing UUID is reconciled read-only before applying a newly lowered
 * limit so operational policy changes cannot invalidate an earlier exact commit.</p>
 */
public final class KleioPersistenceStartupConfiguration {
    /** Classpath resource following the owning Maven module's startup configuration convention. */
    private static final String DEFAULT_RESOURCE = "/kleio-persistence-startup.xml";

    /** Root element accepted by schema version 1. */
    private static final String ROOT_ELEMENT = "kleio-persistence-startup";

    /** Parameter name for an optional maximum number of inline payload bytes; zero means unlimited by application. */
    private static final String MAXIMUM_INLINE_CONTENT_BYTES = "maximumInlineContentBytes";

    /** Explicitly authorised default: no additional application-level Content size bound. */
    public static final long DEFAULT_MAXIMUM_INLINE_CONTENT_BYTES = 0L;

    /** Maximum byte count configured for one inline Content value; zero disables this extra application limit. */
    private final long maximumInlineContentBytes;

    /** Creates a validated immutable setting from the XML parser or an explicit host configuration. */
    private KleioPersistenceStartupConfiguration(long maximumInlineContentBytes) {
        if (maximumInlineContentBytes < 0) {
            throw new IllegalArgumentException("maximumInlineContentBytes must be zero or a positive byte count");
        }
        this.maximumInlineContentBytes = maximumInlineContentBytes;
    }

    /**
     * Loads the module resource packaged with Kleio persistence.
     *
     * @return validated startup options
     * @throws IllegalStateException when the resource is missing or invalid; persistence must not start ambiguously
     */
    public static KleioPersistenceStartupConfiguration loadDefault() {
        InputStream resource = KleioPersistenceStartupConfiguration.class.getResourceAsStream(DEFAULT_RESOURCE);
        if (resource == null) {
            throw new IllegalStateException("Kleio persistence startup configuration is missing");
        }
        try (resource) {
            return fromXml(resource);
        } catch (IOException unavailable) {
            throw new IllegalStateException("Kleio persistence startup configuration could not be read", unavailable);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalStateException("Kleio persistence startup configuration is invalid", invalid);
        }
    }

    /**
     * Parses a versioned startup XML document with external entity and DTD access disabled.
     *
     * @param input XML stream owned by the caller; parsing does not close it
     * @return immutable validated configuration
     * @throws IllegalArgumentException when XML, version, parameter names or byte values are invalid
     */
    public static KleioPersistenceStartupConfiguration fromXml(InputStream input) {
        Objects.requireNonNull(input, "input");
        try {
            DocumentBuilderFactory factory = secureFactory();
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
                @Override
                public void error(SAXParseException failure) throws SAXException {
                    throw failure;
                }

                @Override
                public void fatalError(SAXParseException failure) throws SAXException {
                    throw failure;
                }
            });
            Element root = builder.parse(input).getDocumentElement();
            if (!ROOT_ELEMENT.equals(root.getTagName()) || !"1".equals(root.getAttribute("version"))
                    || root.getAttributes().getLength() != 1) {
                throw new IllegalArgumentException("Unsupported Kleio persistence startup XML root or version");
            }
            return parseParameters(root);
        } catch (ParserConfigurationException | SAXException | IOException | IllegalArgumentException invalid) {
            throw new IllegalArgumentException("Invalid Kleio persistence startup configuration", invalid);
        }
    }

    /** @return configured application-level byte limit, where zero denotes no additional limit */
    public long maximumInlineContentBytes() {
        return maximumInlineContentBytes;
    }

    /**
     * Determines whether an inline byte-array length is allowed without changing or truncating its bytes.
     *
     * @param byteLength exact in-memory byte-array length
     * @return true when no cap is configured or the complete value fits
     * @throws IllegalArgumentException when a caller supplies a negative length
     */
    public boolean allowsInlineContentBytes(int byteLength) {
        if (byteLength < 0) {
            throw new IllegalArgumentException("inline Content byte length must not be negative");
        }
        return maximumInlineContentBytes == DEFAULT_MAXIMUM_INLINE_CONTENT_BYTES
                || byteLength <= maximumInlineContentBytes;
    }

    /**
     * Builds a parser that refuses DTDs, external entities, XInclude and external schema access.
     *
     * @return securely configured DOM factory
     * @throws ParserConfigurationException when the runtime cannot enforce the required XML security settings
     */
    private static DocumentBuilderFactory secureFactory() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory;
    }

    /**
     * Applies the single approved option, defaulting omission to no additional application limit.
     *
     * @param root validated root element from schema version 1
     * @return immutable parsed settings
     * @throws IllegalArgumentException when a parameter is unknown, duplicated, malformed or outside long range
     */
    private static KleioPersistenceStartupConfiguration parseParameters(Element root) {
        long limit = DEFAULT_MAXIMUM_INLINE_CONTENT_BYTES;
        boolean foundLimit = false;
        NodeList children = root.getChildNodes();
        for (int index = 0; index < children.getLength(); index++) {
            Node node = children.item(index);
            if (node.getNodeType() == Node.COMMENT_NODE
                    || node.getNodeType() == Node.TEXT_NODE && node.getTextContent().isBlank()) {
                continue;
            }
            if (!(node instanceof Element element)) {
                throw new IllegalArgumentException("Unexpected node in Kleio persistence startup configuration");
            }
            if (!MAXIMUM_INLINE_CONTENT_BYTES.equals(element.getTagName()) || foundLimit) {
                throw new IllegalArgumentException("Unknown or duplicate Kleio persistence startup parameter");
            }
            if (element.hasAttributes()) {
                throw new IllegalArgumentException("maximumInlineContentBytes does not accept XML attributes");
            }
            for (int childIndex = 0; childIndex < element.getChildNodes().getLength(); childIndex++) {
                if (element.getChildNodes().item(childIndex) instanceof Element) {
                    throw new IllegalArgumentException("maximumInlineContentBytes must contain only a byte count");
                }
            }
            foundLimit = true;
            String value = element.getTextContent().trim();
            if (!value.matches("[0-9]+")) {
                throw new IllegalArgumentException("maximumInlineContentBytes must be a non-negative integer");
            }
            try {
                limit = Long.parseLong(value);
            } catch (NumberFormatException outsideRange) {
                throw new IllegalArgumentException("maximumInlineContentBytes is outside the supported numeric range",
                        outsideRange);
            }
        }
        return new KleioPersistenceStartupConfiguration(limit);
    }
}