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

import org.junit.Test;
import org.verapdf.xmp.XMPConst;
import org.verapdf.xmp.XMPError;
import org.verapdf.xmp.XMPException;
import org.verapdf.xmp.impl.VeraPDFMeta;
import org.verapdf.xmp.impl.VeraPDFXMPNode;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Items of an XMP array share one name, all other nodes of a level have names of their own.
 */
public class VeraPDFMetaArrayItemsTest {

    @Test
    public void allItemsOfAnArrayAreKeptInTheirOrder() throws Exception {
        VeraPDFXMPNode subject = parse("<dc:subject><rdf:Bag><rdf:li>one</rdf:li><rdf:li>two</rdf:li>" +
                "<rdf:li>one</rdf:li></rdf:Bag></dc:subject>").getProperty(XMPConst.NS_DC, "subject");

        assertEquals(3, subject.getChildren().size());
        assertEquals("one", subject.getChildren().get(0).getValue());
        assertEquals("two", subject.getChildren().get(1).getValue());
        assertEquals("one", subject.getChildren().get(2).getValue());
    }

    @Test
    public void anItemOutsideAnArrayIsRejected() {
        assertRejected("<dc:format rdf:parseType=\"Resource\"><rdf:li>one</rdf:li></dc:format>", XMPError.BADRDF);
    }

    @Test
    public void aPropertyThatOccursTwiceIsRejected() {
        assertRejected("<dc:format>one</dc:format><dc:format>two</dc:format>", XMPError.BADXMP);
    }

    private static void assertRejected(String properties, int errorCode) {
        try {
            parse(properties);
            fail("Accepted: " + properties);
        } catch (XMPException e) {
            assertEquals(e.getMessage(), errorCode, e.getErrorCode());
        }
    }

    private static VeraPDFMeta parse(String properties) throws XMPException {
        String packet = "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\">" +
                "<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\">" +
                "<rdf:Description rdf:about=\"\" xmlns:dc=\"" + XMPConst.NS_DC + "\">" + properties +
                "</rdf:Description></rdf:RDF></x:xmpmeta>";
        return VeraPDFMeta.parse(new ByteArrayInputStream(packet.getBytes(StandardCharsets.UTF_8)));
    }
}
