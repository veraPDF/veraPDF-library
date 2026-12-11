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
 * If a copy of the MPL was not distributed with this file, You can obtain one at
 * http://mozilla.org/MPL/2.0/.
 */
package org.verapdf.pdfa.validation.validators;

import org.junit.Test;
import org.verapdf.model.baselayer.Object;
import org.verapdf.pdfa.flavours.PDFAFlavour;
import org.verapdf.pdfa.validation.profiles.Profiles;
import org.verapdf.pdfa.validation.profiles.Rule;
import org.verapdf.pdfa.validation.profiles.ValidationProfile;

import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class BaseValidatorTest {

	@Test
	public void testMaxJobFailuresDisplayed() {
		assertRecordedAssertions(2, 3, 2);
	}

	@Test
	public void testUnlimitedMaxJobFailuresDisplayed() {
		assertRecordedAssertions(-1, 3, 3);
	}

	@Test
	public void testFiveArgumentFactoryUsesDefaultMaxJobFailuresDisplayed() {
		BaseValidator validator = (BaseValidator) ValidatorFactory.createValidator(
				PDFAFlavour.ARLINGTON1_4, 100, false, false, false);

		assertEquals(BaseValidator.DEFAULT_MAX_NUMBER_OF_DISPLAYED_JOB_FAILURES,
				validator.maxJobFailuresDisplayed);
	}

	private void assertRecordedAssertions(int maxJobFailuresDisplayed, int assertionsToProcess, int expectedCount) {
		BaseValidator validator = new BaseValidator(Collections.<ValidationProfile>emptyList(), -1, true, false,
				false, maxJobFailuresDisplayed);
		FlavourValidator flavourValidator = new FlavourValidator(null);
		Rule rule = testRule();
		Object object = testObject();

		for (int i = 0; i < assertionsToProcess; i++) {
			validator.processAssertionResult(flavourValidator, true, "context", rule, object);
		}

		assertEquals(expectedCount, flavourValidator.results.size());
	}

	private Rule testRule() {
		return (Rule) Proxy.newProxyInstance(Rule.class.getClassLoader(), new Class<?>[] { Rule.class },
				(proxy, method, args) -> {
					if ("getRuleId".equals(method.getName())) {
						return Profiles.defaultRuleId();
					}
					if ("getDescription".equals(method.getName())) {
						return "test";
					}
					return null;
				});
	}

	private Object testObject() {
		return (Object) Proxy.newProxyInstance(Object.class.getClassLoader(), new Class<?>[] { Object.class },
				(proxy, method, args) -> "getContext".equals(method.getName()) ? "context" : null);
	}
}
