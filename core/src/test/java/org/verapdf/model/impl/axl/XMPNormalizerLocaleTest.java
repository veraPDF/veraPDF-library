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
import org.verapdf.xmp.XMPMeta;
import org.verapdf.xmp.XMPMetaFactory;

import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class XMPNormalizerLocaleTest {

    @Test
    public void normalizesUppercaseUuidPrefixWithTurkishDefaultLocale() throws Exception {
        Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            String packet = "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\" xmlns:rdf=\""
                    + XMPConst.NS_RDF + "\"><rdf:RDF><rdf:Description "
                    + "rdf:about=\"UUID:bac965c4-9d87-11d9-9a30-000d936b79c4\"/>"
                    + "</rdf:RDF></x:xmpmeta>";

            XMPMeta metadata = XMPMetaFactory.parseFromString(packet);

            assertNotNull(metadata.getProperty(XMPConst.NS_XMP_MM, "InstanceID"));
            assertEquals("uuid:bac965c4-9d87-11d9-9a30-000d936b79c4",
                    metadata.getProperty(XMPConst.NS_XMP_MM, "InstanceID").getValue());
        } finally {
            Locale.setDefault(originalLocale);
        }
    }
}
