/*
 * This file is part of veraPDF Library core, a module of the veraPDF project.
 * Copyright (c) 2015-2026, veraPDF Consortium <info@verapdf.org>
 * All rights reserved.
 *
 * veraPDF Library core is free software: you can redistribute it and/or modify
 * it under the terms of either:
 *
 * The GNU General public license GPLv3+.
 * You should have received a copy of the GNU General Public License
 * along with veraPDF Library core as the LICENSE.GPL file in the root of the source
 * tree.  If not, see http://www.gnu.org/licenses/ or
 * https://www.gnu.org/licenses/gpl-3.0.en.html.
 *
 * The Mozilla Public License MPLv2+.
 * You should have received a copy of the Mozilla Public License along with
 * veraPDF Library core as the LICENSE.MPL file in the root of the source tree.
 * If a copy of the MPL was not distributed with this file, you can obtain one at
 * http://mozilla.org/MPL/2.0/.
 */
package org.verapdf.model.impl.axl;

import org.junit.After;
import org.junit.Test;
import org.verapdf.containers.StaticCoreContainers;
import org.verapdf.model.xmplayer.XMPProperty;
import org.verapdf.pdfa.flavours.PDFAFlavour;
import org.verapdf.xmp.XMPException;
import org.verapdf.xmp.impl.VeraPDFMeta;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * XMP packages of objects other than the document, such as pages and images.
 */
public class XMPObjectPackageTest {

    private static final String NAMESPACE = "http://example.org/ns/";
    private static final String TEXT_PROPERTY = property("text", "Text");
    private static final String VALUE_TYPE = "<pdfaSchema:valueType><rdf:Seq><rdf:li rdf:parseType=\"Resource\">"
            + "<pdfaType:type>Item</pdfaType:type><pdfaType:namespaceURI>" + NAMESPACE + "</pdfaType:namespaceURI>"
            + "<pdfaType:prefix>c</pdfaType:prefix><pdfaType:description>Item</pdfaType:description>"
            + "<pdfaType:field><rdf:Seq><rdf:li rdf:parseType=\"Resource\"><pdfaField:name>name</pdfaField:name>"
            + "<pdfaField:valueType>Text</pdfaField:valueType><pdfaField:description>Name</pdfaField:description>"
            + "</rdf:li></rdf:Seq></pdfaType:field></rdf:li></rdf:Seq></pdfaSchema:valueType>";

    @After
    public void tearDown() {
        StaticCoreContainers.clearAllContainers();
    }

    private static String property(String name, String valueType) {
        return "<rdf:li rdf:parseType=\"Resource\"><pdfaProperty:name>" + name + "</pdfaProperty:name>"
                + "<pdfaProperty:valueType>" + valueType + "</pdfaProperty:valueType>"
                + "<pdfaProperty:category>external</pdfaProperty:category>"
                + "<pdfaProperty:description>" + name + "</pdfaProperty:description></rdf:li>";
    }

    private static VeraPDFMeta parse(String properties, String valueType, String content) throws XMPException {
        String packet = "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"><rdf:RDF"
                + " xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"><rdf:Description rdf:about=\"\""
                + " xmlns:c=\"" + NAMESPACE + "\" xmlns:pdfaExtension=\"http://www.aiim.org/pdfa/ns/extension/\""
                + " xmlns:pdfaSchema=\"http://www.aiim.org/pdfa/ns/schema#\""
                + " xmlns:pdfaProperty=\"http://www.aiim.org/pdfa/ns/property#\""
                + " xmlns:pdfaType=\"http://www.aiim.org/pdfa/ns/type#\""
                + " xmlns:pdfaField=\"http://www.aiim.org/pdfa/ns/field#\">" + content
                + "<pdfaExtension:schemas><rdf:Bag><rdf:li rdf:parseType=\"Resource\">"
                + "<pdfaSchema:schema>Example</pdfaSchema:schema><pdfaSchema:namespaceURI>" + NAMESPACE
                + "</pdfaSchema:namespaceURI><pdfaSchema:prefix>c</pdfaSchema:prefix><pdfaSchema:property><rdf:Seq>"
                + properties + "</rdf:Seq></pdfaSchema:property>" + valueType
                + "</rdf:li></rdf:Bag></pdfaExtension:schemas></rdf:Description></rdf:RDF></x:xmpmeta>";
        return VeraPDFMeta.parse(new ByteArrayInputStream(packet.getBytes(StandardCharsets.UTF_8)));
    }

    private static XMPProperty getProperty(AXLXMPPackage xmpPackage, String name) {
        for (Object object : xmpPackage.getLinkedObjects(AXLXMPPackage.PROPERTIES)) {
            if (((XMPProperty) object).getExtraContext().endsWith("c:" + name)) {
                return (XMPProperty) object;
            }
        }
        throw new AssertionError("There is no property " + name);
    }

    private static AXLXMPPackage createObjectPackage(String name) throws XMPException {
        VeraPDFMeta main = parse(TEXT_PROPERTY, "", "<c:text>one</c:text>");
        VeraPDFMeta meta = parse(property("list", "Seq Item"), VALUE_TYPE, "<c:list><rdf:Seq>"
                + "<rdf:li rdf:parseType=\"Resource\"><c:" + name + ">two</c:" + name + "></rdf:li></rdf:Seq></c:list>");
        return new AXLXMPPackage(meta, true, main.getExtensionSchemasNode());
    }

    /**
     * The main package describes the same namespace: the package of the object extends that description and can use a
     * value type of its own as the type of array items.
     */
    @Test
    public void arrayItemsHaveTheValueTypeOfTheObjectPackage() throws XMPException {
        StaticCoreContainers.setFlavour(PDFAFlavour.PDFA_2_B);

        XMPProperty property = getProperty(createObjectPackage("name"), "list");

        assertEquals(Boolean.TRUE, property.getisDefinedInCurrentPackage());
        assertEquals(Boolean.TRUE, property.getisValueTypeCorrect());
    }

    @Test
    public void arrayItemsOfAnotherTypeAreNotAccepted() throws XMPException {
        StaticCoreContainers.setFlavour(PDFAFlavour.PDFA_2_B);

        assertEquals(Boolean.FALSE, getProperty(createObjectPackage("other"), "list").getisValueTypeCorrect());
    }

    /** An object with an ID is validated once in a document, but every package has its own properties. */
    @Test
    public void propertiesHaveNoId() throws XMPException {
        XMPProperty property = getProperty(createObjectPackage("name"), "list");

        assertNull(property.getID());
        assertEquals(NAMESPACE + " - c:list", property.getExtraContext());
    }
}
