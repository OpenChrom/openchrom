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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.openchrom.xxd.identifier.supplier.orthonym.model.Orthonym;
import net.openchrom.xxd.identifier.supplier.orthonym.model.OrthonymResult;

/**
 * The engine declines instead of guessing.
 */
public class OrthonymDecline_Test {

	private static final Orthonym ORTHONYM = new Orthonym();

	private static void assertDecline(String smiles, String reason) {

		OrthonymResult result = ORTHONYM.getName(smiles);
		assertFalse(result.isVerified(), smiles);
		assertEquals("", result.getName(), smiles);
		assertNotNull(result.getReason(), smiles);
		assertTrue(result.getReason().contains(reason), smiles + " -> " + result.getReason());
	}

	@Test
	public void testUnsupportedElement() {

		assertDecline("C[Pt]C", "Element not supported");
	}

	@Test
	public void testIsotope() {

		assertDecline("[13CH4]", "Isotope");
	}

	@Test
	public void testInorganic() {

		assertDecline("O", "Inorganic");
	}

	@Test
	public void testImine() {

		assertDecline("CC(=N)C", "not supported");
	}

	@Test
	public void testMultiComponent() {

		assertDecline("c1ccccc1.CCO", "Multi-component");
	}

	@Test
	public void testInvalidSmiles() {

		assertDecline("C1CC", "SMILES could not be parsed");
	}

	@Test
	public void testSiliconInRing() {

		assertDecline("C[Si]1(C)CCCC1", "Ring heteroatom not supported");
	}

	@Test
	public void testSiliconNitrogen() {

		assertDecline("CN[Si](C)(C)C", "Si-");
	}
}