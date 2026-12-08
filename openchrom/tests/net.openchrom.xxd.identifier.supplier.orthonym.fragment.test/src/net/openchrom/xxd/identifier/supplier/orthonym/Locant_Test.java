/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * SPDX-License-Identifier: MIT
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package net.openchrom.xxd.identifier.supplier.orthonym;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.openchrom.xxd.identifier.supplier.orthonym.rules.Locant;

public class Locant_Test {

	@Test
	public void testParseAndFormat() {

		assertEquals("4a", Locant.parse("4a").toString());
		assertEquals("2'", Locant.parse("2'").toString());
		assertEquals("N", Locant.parse("N").toString());
		assertEquals(Locant.primed(4, 1), Locant.parse("4'"));
		assertEquals("1(6)", Locant.of(1).withSecondary(Locant.of(6)).toString());
	}

	@Test
	public void testOrder() {

		assertTrue(Locant.N.compareTo(Locant.of(1)) < 0);
		assertTrue(Locant.of(4).compareTo(Locant.of(4, 'a')) < 0);
		assertTrue(Locant.of(4, 'a').compareTo(Locant.of(5)) < 0);
		assertTrue(Locant.of(2).compareTo(Locant.primed(2, 1)) < 0);
		assertTrue(Locant.primed(2, 1).compareTo(Locant.of(3)) < 0);
	}

	@Test
	public void testFirstPointOfDifference() {

		List<Locant> a = List.of(Locant.of(1), Locant.of(2), Locant.of(4));
		List<Locant> b = List.of(Locant.of(1), Locant.of(3), Locant.of(3));
		assertTrue(Locant.compareLists(a, b) < 0);
		assertEquals(0, Locant.compareLists(a, List.of(Locant.of(1), Locant.of(2), Locant.of(4))));
	}
}