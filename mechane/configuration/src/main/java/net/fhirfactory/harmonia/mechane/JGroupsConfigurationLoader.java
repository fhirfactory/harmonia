/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

/**
 * Provides the core namespace for Harmonia Mechane components.
 *
 * This package is intended to contain classes and interfaces that support
 * the Harmonia mechanics layer within the FHIR Factory ecosystem.
 */
package net.fhirfactory.harmonia.mechane;

import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.AUTHConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.FD_ALL3Configuration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.GMSConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.SYM_ENCRYPTConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.TCPConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.TCPPINGConfiguration;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Reads the transport settings represented by {@link MechaneJGroupsConfigurationRecord} from a JGroups stack XML file.
 *
 * <p>The document must have a {@code config} root and one direct child for each supported protocol: {@code TCP},
 * {@code TCPPING}, {@code FD_ALL3}, {@code SYM_ENCRYPT}, {@code AUTH}, and {@code pbcast.GMS}. Protocol names are
 * matched by their local XML name, so a namespace prefix or default namespace does not change the match. Required
 * attributes are looked up by their unqualified names. Other direct protocol elements are ignored. Numeric fields
 * and TCPPING host entries are parsed and validated before the record is created.
 *
 * <p>DTD processing, XInclude, and external entity access are disabled. The loader reports invalid or unsafe XML
 * without propagating parser diagnostics that could disclose configuration values.
 */
public class JGroupsConfigurationLoader {

    private static final Set<String> REQUIRED_PROTOCOLS = Set.of(
            "TCP", "TCPPING", "FD_ALL3", "SYM_ENCRYPT", "AUTH", "pbcast.GMS");

    private JGroupsConfigurationLoader() {
    }

    /**
     * Loads a JGroups stack XML file into the immutable configuration record.
     *
     * <p>Each supported protocol must occur exactly once as a direct child of {@code config}. Required attributes
     * must be present and non-blank; TCP and host ports must be in the range 1–65535, port ranges must be
     * non-negative, and timeout values must be valid {@code long} integers.
     *
     * @param path path to the XML configuration
     * @return the parsed JGroups configuration
     * @throws NullPointerException if {@code path} is {@code null}
     * @throws IOException if the file cannot be read, the XML is malformed or unsafe, or required configuration
     *                     values are missing or invalid
     */
    public static MechaneJGroupsConfigurationRecord load(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        Document document;
        try (InputStream input = Files.newInputStream(path)) {
            document = createDocumentBuilder().parse(input);
        } catch (ParserConfigurationException | SAXException | IllegalArgumentException exception) {
            throw new IOException("Unable to safely parse JGroups configuration XML");
        }

        Element root = document.getDocumentElement();
        if (root == null || !"config".equals(elementName(root))) {
            throw new IOException("JGroups configuration XML must have a config root element");
        }

        Map<String, Element> protocols = new HashMap<>();
        NodeList children = root.getChildNodes();
        for (int index = 0; index < children.getLength(); index++) {
            Node child = children.item(index);
            if (child.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element protocol = (Element) child;
            String name = elementName(protocol);
            if (REQUIRED_PROTOCOLS.contains(name) && protocols.putIfAbsent(name, protocol) != null) {
                throw new IOException("Duplicate JGroups protocol element: " + name);
            }
        }

        Element tcp = requiredProtocol(protocols, "TCP");
        Element tcpPing = requiredProtocol(protocols, "TCPPING");
        Element fdAll3 = requiredProtocol(protocols, "FD_ALL3");
        Element symEncrypt = requiredProtocol(protocols, "SYM_ENCRYPT");
        Element auth = requiredProtocol(protocols, "AUTH");
        Element gms = requiredProtocol(protocols, "pbcast.GMS");

        return new MechaneJGroupsConfigurationRecord(
                new TCPConfiguration(
                        requiredAttribute(tcp, "bind_addr"),
                        portAttribute(tcp),
                        nonNegativeIntegerAttribute(tcp)),
                new TCPPINGConfiguration(
                        hostsAttribute(tcpPing),
                        nonNegativeIntegerAttribute(tcpPing)),
                new FD_ALL3Configuration(
                        longAttribute(fdAll3, "timeout"),
                        longAttribute(fdAll3, "interval")),
                new SYM_ENCRYPTConfiguration(
                        requiredAttribute(symEncrypt, "keystore_name"),
                        requiredAttribute(symEncrypt, "keystore_type"),
                        requiredAttribute(symEncrypt, "store_password"),
                        requiredAttribute(symEncrypt, "key_password"),
                        requiredAttribute(symEncrypt, "alias"),
                        requiredAttribute(symEncrypt, "sym_algorithm")),
                new AUTHConfiguration(requiredAttribute(auth, "auth_class")),
                new GMSConfiguration(longAttribute(gms, "join_timeout")));
    }

    /** Creates a namespace-aware parser with DTD, XInclude, and external resource access disabled. */
    private static DocumentBuilder createDocumentBuilder() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setEntityResolver((publicId, systemId) -> {
            throw new SAXException("External entities are disabled");
        });
        builder.setErrorHandler(new org.xml.sax.ErrorHandler() {
            @Override
            public void warning(SAXParseException exception) throws SAXException {
                throw new SAXException("Invalid JGroups configuration XML");
            }

            @Override
            public void error(SAXParseException exception) throws SAXException {
                throw new SAXException("Invalid JGroups configuration XML");
            }

            @Override
            public void fatalError(SAXParseException exception) throws SAXException {
                throw new SAXException("Invalid JGroups configuration XML");
            }
        });
        return builder;
    }

    /** Returns the namespace-independent element name used when matching the root and protocol elements. */
    private static String elementName(Element element) {
        String localName = element.getLocalName();
        return localName == null ? element.getNodeName() : localName;
    }

    /** Finds the required protocol element or reports its absence. */
    private static Element requiredProtocol(Map<String, Element> protocols, String name) throws IOException {
        Element protocol = protocols.get(name);
        if (protocol == null) {
            throw new IOException("Missing required JGroups protocol element: " + name);
        }
        return protocol;
    }

    /** Reads an unqualified attribute that must exist and contain non-whitespace text. */
    private static String requiredAttribute(Element element, String name) throws IOException {
        if (!element.hasAttribute(name)) {
            throw new IOException("Missing required JGroups attribute: " + name);
        }
        String value = element.getAttribute(name);
        if (value.isBlank()) {
            throw new IOException("Empty required JGroups attribute: " + name);
        }
        return value;
    }

    /** Parses a required integer attribute, trimming surrounding whitespace before conversion. */
    private static int integerAttribute(Element element, String name) throws IOException {
        String value = requiredAttribute(element, name).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid integer in JGroups attribute: " + name);
        }
    }

    /** Parses the protocol's {@code port_range} attribute and rejects negative values. */
    private static int nonNegativeIntegerAttribute(Element element) throws IOException {
        String name = "port_range";
        int value = integerAttribute(element, name);
        if (value < 0) {
            throw new IOException("Negative value in JGroups attribute: " + name);
        }
        return value;
    }

    /** Parses the TCP {@code bind_port} attribute and enforces the valid TCP port range. */
    private static int portAttribute(Element element) throws IOException {
        int value = integerAttribute(element, "bind_port");
        if (value < 1 || value > 65_535) {
            throw new IOException("Invalid TCP port in JGroups attribute: bind_port");
        }
        return value;
    }

    /** Parses a required long-integer attribute, trimming surrounding whitespace before conversion. */
    private static long longAttribute(Element element, String name) throws IOException {
        String value = requiredAttribute(element, name).trim();
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid long integer in JGroups attribute: " + name);
        }
    }

    /**
     * Parses comma-separated {@code host[port]} entries, preserving their order and trimming surrounding whitespace.
     * Each host must be non-empty and contain no whitespace; each port must be in the range 1–65535.
     */
    private static List<String> hostsAttribute(Element element) throws IOException {
        String name = "initial_hosts";
        String value = requiredAttribute(element, name);
        String[] entries = value.split(",", -1);
        List<String> hosts = new ArrayList<>(entries.length);
        for (String entry : entries) {
            String host = entry.trim();
            int portStart = host.lastIndexOf('[');
            if (portStart <= 0 || !host.endsWith("]") || host.substring(0, portStart).isBlank()
                    || host.substring(0, portStart).chars().anyMatch(Character::isWhitespace)) {
                throw new IOException("Invalid host entry in JGroups attribute: " + name);
            }
            String portText = host.substring(portStart + 1, host.length() - 1);
            try {
                int port = Integer.parseInt(portText);
                if (port < 1 || port > 65_535) {
                    throw new IOException("Invalid host port in JGroups attribute: " + name);
                }
            } catch (NumberFormatException exception) {
                throw new IOException("Invalid host port in JGroups attribute: " + name);
            }
            hosts.add(host);
        }
        if (hosts.isEmpty()) {
            throw new IOException("Empty host list in JGroups attribute: " + name);
        }
        return List.copyOf(hosts);
    }
}
