/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.synkrisis;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentRequirement;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Validates and decodes the administrator's bounded XML target without resolving external entities, schemas or DTDs.
 * Error messages never echo document content. XSD validation establishes the closed document vocabulary before DOM
 * conversion, while the domain records enforce semantic identity and dependency constraints.
 */
public final class TargetXmlCodec {
    /** Maximum accepted XML document size, limiting parser and validation resource use. */
    public static final int MAX_DOCUMENT_BYTES = 1_048_576;
    private static final String NAMESPACE = "urn:harmonia:kybernetes:operational-target-state:v1";
    private final Schema schema;

    /**
     * Loads the bundled XSD with all external schema and DTD access disabled.
     *
     * @throws IllegalStateException if the classpath schema is absent, invalid, or the secure XML configuration is
     *                               unavailable
     */
    public TargetXmlCodec() {
        try (InputStream input = TargetXmlCodec.class.getResourceAsStream("operational-target-state.xsd")) {
            if (input == null) {
                throw new IllegalStateException("target schema resource is missing");
            }
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            schema = factory.newSchema(new StreamSource(input));
        } catch (IOException | SAXException exception) {
            throw new IllegalStateException("target schema could not be loaded", exception);
        }
    }

    /**
     * Validates and decodes one complete target document.
     *
     * @param document untrusted XML bytes
     * @return immutable administrator-declared target content
     * @throws TargetDocumentValidationException for malformed, oversized, unsafe or semantically invalid XML
     * @throws NullPointerException if document is {@code null}
     */
    public OperationalTargetState decode(byte[] document) throws TargetDocumentValidationException {
        Objects.requireNonNull(document, "document");
        if (document.length == 0 || document.length > MAX_DOCUMENT_BYTES) {
            throw new TargetDocumentValidationException("TARGET_DOCUMENT_SIZE_INVALID");
        }
        try {
            Validator validator = schema.newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.validate(new StreamSource(new ByteArrayInputStream(document)));
            var builderFactory = DocumentBuilderFactory.newInstance();
            builderFactory.setNamespaceAware(true);
            builderFactory.setXIncludeAware(false);
            builderFactory.setExpandEntityReferences(false);
            builderFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            builderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            builderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            builderFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            builderFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            builderFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            Element root = builderFactory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(document)).getDocumentElement();
            return target(root);
        } catch (ParserConfigurationException | SAXException | IOException | IllegalArgumentException exception) {
            throw new TargetDocumentValidationException("TARGET_DOCUMENT_INVALID");
        }
    }

    /** Converts only validated namespace-qualified requirements into immutable domain records. */
    private static OperationalTargetState target(Element root) {
        List<ComponentRequirement> requirements = new ArrayList<>();
        NodeList declarations = root.getElementsByTagNameNS(NAMESPACE, "requirement");
        for (int index = 0; index < declarations.getLength(); index++) {
            Element declaration = (Element) declarations.item(index);
            String requirementId = declaration.getAttribute("id");
            String componentId = declaration.getAttribute("componentId");
            String capability = childText(declaration, "capability");
            int minimum = Integer.parseInt(declaration.getAttribute("minimumInstances"));
            Set<String> dependencies = dependencies(declaration);
            requirements.add(new ComponentRequirement(requirementId, componentId, capability, minimum, dependencies));
        }
        return new OperationalTargetState(root.getAttribute("targetId"), requirements);
    }

    /** Requires exactly one named child so ambiguous/collapsed XML content cannot silently change target meaning. */
    private static String childText(Element parent, String localName) {
        NodeList nodes = parent.getElementsByTagNameNS(NAMESPACE, localName);
        if (nodes.getLength() != 1) {
            throw new IllegalArgumentException("target element cardinality is invalid");
        }
        return nodes.item(0).getTextContent().trim();
    }

    /** Reads unique declared dependency IDs; target-level validation later checks existence and acyclicity. */
    private static Set<String> dependencies(Element component) {
        Set<String> values = new HashSet<>();
        NodeList nodes = component.getElementsByTagNameNS(NAMESPACE, "dependency");
        for (int index = 0; index < nodes.getLength(); index++) {
            Node node = nodes.item(index);
            if (!(node instanceof Element dependency) || !values.add(dependency.getAttribute("requirement"))) {
                throw new IllegalArgumentException("target dependency is invalid");
            }
        }
        return values;
    }
}