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

import org.junit.jupiter.api.Test;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Numerals;

public class Numerals_Test {

	@Test
	public void testAlkaneStems() throws NamingException {

		assertEquals("meth", Numerals.alkaneStem(1));
		assertEquals("but", Numerals.alkaneStem(4));
		assertEquals("undec", Numerals.alkaneStem(11));
		assertEquals("icos", Numerals.alkaneStem(20));
		assertEquals("henicos", Numerals.alkaneStem(21));
		assertEquals("triacont", Numerals.alkaneStem(30));
	}

	@Test
	public void testMultipliers() throws NamingException {

		assertEquals("", Numerals.multiplier(1));
		assertEquals("tri", Numerals.multiplier(3));
		assertEquals("bis", Numerals.complexMultiplier(2));
		assertEquals("tetrakis", Numerals.complexMultiplier(4));
	}
}