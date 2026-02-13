package com.weathergis.enterprise.util;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * XML Configuration Parser
 *
 * CRITICAL VULNERABILITIES:
 * - XXE (XML External Entity) vulnerability using dom4j
 * - XXE vulnerability using DocumentBuilderFactory
 * - No validation of XML input
 * - External entity processing enabled
 * - DTD processing enabled (billion laughs attack)
 */
@SuppressWarnings("deprecation")
public class XMLConfigParser {

    /**
     * CRITICAL XXE VULNERABILITY: dom4j with external entities enabled
     */
    public static Map<String, String> parseConfig(String xmlFilePath) throws DocumentException {
        SAXReader reader = new SAXReader();

        // VULNERABLE: External entities enabled by default in old dom4j
        // This allows XXE attacks - attacker can read arbitrary files
        // Example attack:
        // <!DOCTYPE foo [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>

        // Making it worse - explicitly enabling features
        try {
            reader.setFeature("http://xml.org/sax/features/external-general-entities", true);
            reader.setFeature("http://xml.org/sax/features/external-parameter-entities", true);
        } catch (SAXException e) {
            // Ignore - leaves default (vulnerable) settings
        }

        // Parse file without any validation
        Document document = reader.read(new File(xmlFilePath));
        Element root = document.getRootElement();

        Map<String, String> config = new HashMap<>();

        @SuppressWarnings("unchecked")
        List<Element> elements = root.elements();
        for (Element element : elements) {
            config.put(element.getName(), element.getText());
        }

        return config;
    }

    /**
     * CRITICAL XXE VULNERABILITY: Parse XML string with dom4j
     */
    public static Map<String, String> parseConfigFromString(String xmlContent) throws DocumentException {
        SAXReader reader = new SAXReader();

        // VULNERABLE: No XXE protection
        Document document = reader.read(new StringReader(xmlContent));

        Map<String, String> config = new HashMap<>();
        Element root = document.getRootElement();

        @SuppressWarnings("unchecked")
        List<Element> elements = root.elements();
        for (Element element : elements) {
            config.put(element.getName(), element.getText());
        }

        return config;
    }

    /**
     * CRITICAL XXE VULNERABILITY: Using DocumentBuilderFactory
     */
    public org.w3c.dom.Document parseWithDocumentBuilder(String xmlFilePath)
            throws ParserConfigurationException, SAXException, IOException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        // VULNERABLE: DTD processing enabled (allows billion laughs attack)
        // VULNERABLE: External entities not disabled

        // Old vulnerable pattern - not setting secure features
        DocumentBuilder builder = factory.newDocumentBuilder();

        return builder.parse(new File(xmlFilePath));
    }

    /**
     * Parse weather station configuration - XXE vulnerable
     */
    public Map<String, Object> parseWeatherStationConfig(String xmlPath) throws DocumentException {
        SAXReader reader = new SAXReader();

        // VULNERABLE: Validation disabled
        reader.setValidation(false);

        Document doc = reader.read(new File(xmlPath));
        Element root = doc.getRootElement();

        Map<String, Object> config = new HashMap<>();

        @SuppressWarnings("unchecked")
        List<Element> stations = root.elements("station");

        for (Element station : stations) {
            String id = station.attributeValue("id");
            Map<String, String> stationData = new HashMap<>();

            @SuppressWarnings("unchecked")
            List<Element> properties = station.elements();
            for (Element prop : properties) {
                stationData.put(prop.getName(), prop.getText());
            }

            config.put(id, stationData);
        }

        return config;
    }

    /**
     * Parse user-uploaded XML file - EXTREMELY DANGEROUS
     */
    public String parseUserUploadedXML(File uploadedFile) throws DocumentException {
        SAXReader reader = new SAXReader();

        // CRITICAL: Parsing untrusted XML with XXE enabled!
        Document doc = reader.read(uploadedFile);

        // Return entire document as string (can leak file contents)
        return doc.asXML();
    }

    /**
     * Parse XML with XPath - vulnerable to XPath injection
     */
    public List<?> queryXML(String xmlPath, String xpathExpression) throws DocumentException {
        SAXReader reader = new SAXReader();
        Document doc = reader.read(new File(xmlPath));

        // VULNERABLE: XPath expression from user input without sanitization
        return doc.selectNodes(xpathExpression);
    }
}
